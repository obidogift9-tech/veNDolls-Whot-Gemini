package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class WhotSoundManager(context: Context) : TextToSpeech.OnInitListener {

  private val appContext = context.applicationContext
  private var tts: TextToSpeech? = null
  private var isTtsReady = false
  @Volatile
  private var soundEnabled = true
  private var pendingUtterance: Pair<String, Float>? = null

  private val audioExecutor = Executors.newSingleThreadExecutor()
  private val cardDropPcm: ShortArray by lazy { generateCardTapPcm() }

  init {
    runCatching {
      tts = TextToSpeech(appContext, this)
    }
  }

  override fun onInit(status: Int) {
    if (status != TextToSpeech.SUCCESS) {
      isTtsReady = false
      return
    }
    val engine = tts ?: return
    val nigeriaLocale = Locale("en", "NG")
    val chosenLocale = when {
      engine.isLanguageAvailable(nigeriaLocale) >= TextToSpeech.LANG_AVAILABLE -> nigeriaLocale
      engine.isLanguageAvailable(Locale.UK) >= TextToSpeech.LANG_AVAILABLE -> Locale.UK
      engine.isLanguageAvailable(Locale.ENGLISH) >= TextToSpeech.LANG_AVAILABLE -> Locale.ENGLISH
      else -> Locale.getDefault()
    }
    runCatching {
      engine.language = chosenLocale
      engine.setPitch(1.0f)
      engine.setSpeechRate(0.92f)
    }
    isTtsReady = true

    val pending = pendingUtterance
    pendingUtterance = null
    if (pending != null && soundEnabled) {
      speak(pending.first, rate = pending.second)
    }
  }

  fun setSoundEnabled(enabled: Boolean) {
    soundEnabled = enabled
    if (!enabled) {
      pendingUtterance = null
      runCatching { tts?.stop() }
    }
  }

  fun speak(text: String, rate: Float = 0.92f) {
    if (!soundEnabled || text.isBlank()) return
    val engine = tts
    if (engine == null || !isTtsReady) {
      pendingUtterance = text to rate
      return
    }
    runCatching {
      engine.setSpeechRate(rate)
      engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "whot_${System.nanoTime()}")
    }
  }

  fun playCardDrop() {
    if (!soundEnabled) return
    audioExecutor.execute {
      runCatching {
        val sampleRate = SAMPLE_RATE
        val bufferBytes = cardDropPcm.size * 2
        val track = AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(bufferBytes)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

        track.write(cardDropPcm, 0, cardDropPcm.size)
        track.play()
        Thread.sleep(60L)
        track.stop()
        track.release()
      }
    }
  }

  fun shutdown() {
    pendingUtterance = null
    runCatching {
      tts?.stop()
      tts?.shutdown()
    }
    tts = null
    isTtsReady = false
    runCatching { audioExecutor.shutdownNow() }
  }

  private fun generateCardTapPcm(): ShortArray {
    // 45ms soft crisp card snap (no external mp3 required)
    val durationSamples = (SAMPLE_RATE * 0.045).toInt()
    return ShortArray(durationSamples) { i ->
      val t = i.toDouble() / SAMPLE_RATE
      val envelope = exp(-t * 95.0)
      val tone = sin(2.0 * PI * 320.0 * t) * 0.55 + sin(2.0 * PI * 780.0 * t) * 0.35
      (tone * envelope * Short.MAX_VALUE * 0.35).toInt()
        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
        .toShort()
    }
  }

  private companion object {
    const val SAMPLE_RATE = 22050
  }
}
