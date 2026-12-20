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
  private val coinChimePcm: ShortArray by lazy { generateCoinChimePcm() }
  private val whistlePcm: ShortArray by lazy { generateWhistlePcm() }
  private val crashThudPcm: ShortArray by lazy { generateCrashThudPcm() }
  private val diceRollPcm: ShortArray by lazy { generateDiceRollPcm() }
  private val crowdRoarPcm: ShortArray by lazy { generateCrowdRoarPcm() }
  private val postClangPcm: ShortArray by lazy { generatePostClangPcm() }
  private val fanfarePcm: ShortArray by lazy { generateFanfarePcm() }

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

  fun playCardDrop() = playPcm(cardDropPcm, 60L)
  fun playCoinChime() = playPcm(coinChimePcm, 120L)
  fun playGoalWhistle() = playPcm(whistlePcm, 190L)
  fun playCrashThud() = playPcm(crashThudPcm, 180L)
  fun playDiceRoll() = playPcm(diceRollPcm, 150L)
  fun playCrowdRoar() = playPcm(crowdRoarPcm, 520L)
  fun playPostClang() = playPcm(postClangPcm, 280L)
  fun playFanfare() = playPcm(fanfarePcm, 320L)

  private fun playPcm(pcm: ShortArray, sleepMs: Long) {
    if (!soundEnabled) return
    audioExecutor.execute {
      runCatching {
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
              .setSampleRate(SAMPLE_RATE)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setBufferSizeInBytes(pcm.size * 2)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        Thread.sleep(sleepMs)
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
    val durationSamples = (SAMPLE_RATE * 0.045).toInt()
    return ShortArray(durationSamples) { i ->
      val t = i.toDouble() / SAMPLE_RATE
      val envelope = exp(-t * 95.0)
      val tone = sin(2.0 * PI * 320.0 * t) * 0.55 + sin(2.0 * PI * 780.0 * t) * 0.35
      (tone * envelope * Short.MAX_VALUE * 0.35).toInt().toSafeShort()
    }
  }

  private fun generateCoinChimePcm(): ShortArray {
    val durationSamples = (SAMPLE_RATE * 0.11).toInt()
    return ShortArray(durationSamples) { i ->
      val t = i.toDouble() / SAMPLE_RATE
      val freq = if (t < 0.045) 880.0 else 1318.5
      val envelope = exp(-t * 28.0)
      val tone = sin(2.0 * PI * freq * t)
      (tone * envelope * Short.MAX_VALUE * 0.28).toInt().toSafeShort()
    }
  }

  private fun generateWhistlePcm(): ShortArray {
    val durationSamples = (SAMPLE_RATE * 0.18).toInt()
    return ShortArray(durationSamples) { i ->
      val t = i.toDouble() / SAMPLE_RATE
      val vibrato = sin(2.0 * PI * 38.0 * t) * 90.0
      val envelope = if (t < 0.14) 1.0 else exp(-(t - 0.14) * 60.0)
      val tone = sin(2.0 * PI * (2400.0 + vibrato) * t)
      (tone * envelope * Short.MAX_VALUE * 0.22).toInt().toSafeShort()
    }
  }

  private fun generateCrashThudPcm(): ShortArray {
    val durationSamples = (SAMPLE_RATE * 0.17).toInt()
    return ShortArray(durationSamples) { i ->
      val t = i.toDouble() / SAMPLE_RATE
      val envelope = exp(-t * 18.0)
      val tone = sin(2.0 * PI * (120.0 - t * 350.0).coerceAtLeast(45.0) * t) * 0.8 +
        sin(2.0 * PI * 68.0 * t) * 0.4
      (tone * envelope * Short.MAX_VALUE * 0.42).toInt().toSafeShort()
    }
  }

  private fun generateDiceRollPcm(): ShortArray {
    val durationSamples = (SAMPLE_RATE * 0.14).toInt()
    return ShortArray(durationSamples) { i ->
      val t = i.toDouble() / SAMPLE_RATE
      val pulse = when {
        t < 0.035 -> exp(-t * 90.0) * sin(2.0 * PI * 520.0 * t)
        t in 0.05..0.085 -> exp(-(t - 0.05) * 90.0) * sin(2.0 * PI * 640.0 * t)
        t >= 0.10 -> exp(-(t - 0.10) * 85.0) * sin(2.0 * PI * 740.0 * t)
        else -> 0.0
      }
      (pulse * Short.MAX_VALUE * 0.30).toInt().toSafeShort()
    }
  }

  private fun generateCrowdRoarPcm(): ShortArray {
    val durationSamples = (SAMPLE_RATE * 0.50).toInt()
    var last = 0.0
    var seed = 1337
    return ShortArray(durationSamples) { i ->
      val t = i.toDouble() / SAMPLE_RATE
      seed = seed * 1103515245 + 12345
      val white = ((seed ushr 16) and 0x7FFF).toDouble() / 16384.0 - 1.0
      // Smooth white noise into a warm stadium crowd roar + rising cheer envelope
      last = last * 0.84 + white * 0.16
      val envelope = if (t < 0.12) t / 0.12 else exp(-(t - 0.12) * 3.2)
      val shimmer = 0.78 + 0.22 * sin(2.0 * PI * 9.0 * t)
      (last * envelope * shimmer * Short.MAX_VALUE * 0.65).toInt().toSafeShort()
    }
  }

  private fun generatePostClangPcm(): ShortArray {
    val durationSamples = (SAMPLE_RATE * 0.26).toInt()
    return ShortArray(durationSamples) { i ->
      val t = i.toDouble() / SAMPLE_RATE
      val env = exp(-t * 14.0)
      val clang = sin(2.0 * PI * 980.0 * t) * 0.45 +
        sin(2.0 * PI * 1475.0 * t) * 0.35 +
        sin(2.0 * PI * 2120.0 * t) * 0.20
      (clang * env * Short.MAX_VALUE * 0.36).toInt().toSafeShort()
    }
  }

  private fun generateFanfarePcm(): ShortArray {
    val durationSamples = (SAMPLE_RATE * 0.30).toInt()
    return ShortArray(durationSamples) { i ->
      val t = i.toDouble() / SAMPLE_RATE
      val freq = when {
        t < 0.09 -> 523.25
        t < 0.18 -> 659.25
        else -> 783.99
      }
      val localT = when {
        t < 0.09 -> t
        t < 0.18 -> t - 0.09
        else -> t - 0.18
      }
      val env = exp(-localT * 12.0)
      val tone = sin(2.0 * PI * freq * t) * 0.75 + sin(2.0 * PI * freq * 1.5 * t) * 0.25
      (tone * env * Short.MAX_VALUE * 0.30).toInt().toSafeShort()
    }
  }

  private fun Int.toSafeShort(): Short =
    coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()

  private companion object {
    const val SAMPLE_RATE = 22050
  }
}
