package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.FunModeCoins
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

object WhotAdManager {

  // Live AdMob IDs — do not modify any digit
  const val APP_ID = "ca-app-pub-2915550937953858~5512696333"
  const val BANNER_HOME_AD_UNIT_ID = "ca-app-pub-2915550937953858/9738203182"
  const val INTERSTITIAL_GAME_OVER_AD_UNIT_ID = "ca-app-pub-2915550937953858/7850406442"
  const val REWARDED_COINS_AD_UNIT_ID = "ca-app-pub-2915550937953858/3283962127"

  private val initialized = AtomicBoolean(false)
  private val initExecutor = Executors.newSingleThreadExecutor()
  private val mainHandler = Handler(Looper.getMainLooper())

  private val _isSdkInitialized = MutableStateFlow(false)
  val isSdkInitialized: StateFlow<Boolean> = _isSdkInitialized.asStateFlow()

  @Volatile
  private var interstitialAd: InterstitialAd? = null
  @Volatile
  private var isLoadingInterstitial = false

  @Volatile
  private var rewardedAd: RewardedAd? = null
  @Volatile
  private var isLoadingRewarded = false

  private val _isRewardedReady = MutableStateFlow(false)
  val isRewardedReady: StateFlow<Boolean> = _isRewardedReady.asStateFlow()

  /**
   * Initializes Google Mobile Ads strictly off the main UI thread so app launch
   * and Preview rendering never block, freeze, or crash.
   */
  fun initialize(context: Context) {
    if (!initialized.compareAndSet(false, true)) return
    val appContext = context.applicationContext
    initExecutor.execute {
      runCatching {
        MobileAds.initialize(appContext) {
          mainHandler.post {
            _isSdkInitialized.value = true
            loadInterstitial(appContext)
            loadRewarded(appContext)
          }
        }
      }.onFailure {
        _isSdkInitialized.value = false
      }
    }
  }

  fun loadInterstitial(context: Context) {
    if (!_isSdkInitialized.value || isLoadingInterstitial || interstitialAd != null) return
    val appContext = context.applicationContext
    isLoadingInterstitial = true
    runCatching {
      InterstitialAd.load(
        appContext,
        INTERSTITIAL_GAME_OVER_AD_UNIT_ID,
        AdRequest.Builder().build(),
        object : InterstitialAdLoadCallback() {
          override fun onAdLoaded(ad: InterstitialAd) {
            interstitialAd = ad
            isLoadingInterstitial = false
          }

          override fun onAdFailedToLoad(error: LoadAdError) {
            interstitialAd = null
            isLoadingInterstitial = false
          }
        },
      )
    }.onFailure {
      interstitialAd = null
      isLoadingInterstitial = false
    }
  }

  /**
   * Shows the Game Over interstitial only when ready.
   * Guarantees [onComplete] executes exactly once whether shown, dismissed, failed, or unavailable.
   */
  fun showInterstitialAfterGameOver(
    activity: Activity?,
    onComplete: () -> Unit,
  ) {
    val completed = AtomicBoolean(false)
    fun finishOnce() {
      if (completed.compareAndSet(false, true)) {
        mainHandler.post { onComplete() }
      }
    }

    val ad = interstitialAd
    if (activity == null || activity.isFinishing || activity.isDestroyed || ad == null) {
      if (activity != null) {
        loadInterstitial(activity.applicationContext)
      }
      finishOnce()
      return
    }

    interstitialAd = null
    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
      override fun onAdDismissedFullScreenContent() {
        loadInterstitial(activity.applicationContext)
        finishOnce()
      }

      override fun onAdFailedToShowFullScreenContent(error: AdError) {
        loadInterstitial(activity.applicationContext)
        finishOnce()
      }
    }

    runCatching {
      ad.show(activity)
    }.onFailure {
      loadInterstitial(activity.applicationContext)
      finishOnce()
    }
  }

  fun loadRewarded(context: Context) {
    if (!_isSdkInitialized.value || isLoadingRewarded || rewardedAd != null) return
    val appContext = context.applicationContext
    isLoadingRewarded = true
    runCatching {
      RewardedAd.load(
        appContext,
        REWARDED_COINS_AD_UNIT_ID,
        AdRequest.Builder().build(),
        object : RewardedAdLoadCallback() {
          override fun onAdLoaded(ad: RewardedAd) {
            rewardedAd = ad
            isLoadingRewarded = false
            _isRewardedReady.value = true
          }

          override fun onAdFailedToLoad(error: LoadAdError) {
            rewardedAd = null
            isLoadingRewarded = false
            _isRewardedReady.value = false
          }
        },
      )
    }.onFailure {
      rewardedAd = null
      isLoadingRewarded = false
      _isRewardedReady.value = false
    }
  }

  /**
   * Shows the rewarded ad ONLY when user explicitly taps the Watch Ad button.
   * Grants virtual coins ONLY inside OnUserEarnedRewardListener.
   */
  fun showRewardedForCoins(
    activity: Activity?,
    onRewardEarned: (Int) -> Unit,
    onUnavailable: (String) -> Unit,
  ) {
    val ad = rewardedAd
    if (activity == null || activity.isFinishing || activity.isDestroyed || ad == null) {
      if (activity != null) {
        loadRewarded(activity.applicationContext)
      }
      onUnavailable("Ad not ready right now. Please try again shortly.")
      return
    }

    rewardedAd = null
    _isRewardedReady.value = false
    val rewardGranted = AtomicBoolean(false)

    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
      override fun onAdDismissedFullScreenContent() {
        loadRewarded(activity.applicationContext)
        if (!rewardGranted.get()) {
          onUnavailable("Watch the full ad to earn +${FunModeCoins.REWARDED_AD_COINS} free coins.")
        }
      }

      override fun onAdFailedToShowFullScreenContent(error: AdError) {
        loadRewarded(activity.applicationContext)
        if (!rewardGranted.get()) {
          onUnavailable("Could not show ad right now. Keep playing!")
        }
      }
    }

    runCatching {
      ad.show(activity) {
        if (rewardGranted.compareAndSet(false, true)) {
          onRewardEarned(FunModeCoins.REWARDED_AD_COINS)
        }
      }
    }.onFailure {
      loadRewarded(activity.applicationContext)
      if (!rewardGranted.get()) {
        onUnavailable("Could not show ad right now. Keep playing!")
      }
    }
  }
}

fun Context.findActivity(): Activity? {
  var current: Context? = this
  while (current is ContextWrapper) {
    if (current is Activity) return current
    current = current.baseContext
  }
  return null
}

@Composable
fun HomeBannerAd(
  modifier: Modifier = Modifier,
) {
  if (LocalInspectionMode.current) return
  val isSdkInitialized by WhotAdManager.isSdkInitialized.collectAsStateWithLifecycle()
  if (!isSdkInitialized) return

  val context = LocalContext.current
  var isAdFailed by remember { mutableStateOf(false) }

  val adView = remember(context) {
    runCatching {
      AdView(context).apply {
        adUnitId = WhotAdManager.BANNER_HOME_AD_UNIT_ID
        setAdSize(AdSize.BANNER)
        adListener = object : AdListener() {
          override fun onAdFailedToLoad(error: LoadAdError) {
            isAdFailed = true
          }

          override fun onAdLoaded() {
            isAdFailed = false
          }
        }
      }
    }.getOrNull()
  }

  if (adView != null && !isAdFailed) {
    DisposableEffect(adView) {
      val handler = Handler(Looper.getMainLooper())
      val loadRunnable = Runnable {
        runCatching { adView.loadAd(AdRequest.Builder().build()) }
          .onFailure { isAdFailed = true }
      }
      handler.post(loadRunnable)
      onDispose {
        handler.removeCallbacks(loadRunnable)
        runCatching { adView.destroy() }
      }
    }

    Box(
      modifier = modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .clipToBounds()
        .padding(top = 2.dp, bottom = 2.dp)
        .height(50.dp)
        .testTag("home_banner_ad"),
      contentAlignment = Alignment.Center,
    ) {
      AndroidView(
        factory = { ctx ->
          FrameLayout(ctx).apply {
            clipChildren = true
            clipToPadding = true
            isFocusable = false
            isFocusableInTouchMode = false
            runCatching {
              addView(
                adView,
                FrameLayout.LayoutParams(
                  FrameLayout.LayoutParams.WRAP_CONTENT,
                  FrameLayout.LayoutParams.WRAP_CONTENT,
                  Gravity.CENTER,
                ),
              )
            }
          }
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .clipToBounds(),
      )
    }
  }
}
