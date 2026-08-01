package com.example.adsdemo

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds
import com.unity3d.ads.UnityAdsShowOptions
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize

/**
 * إعدادات Unity Ads — القيم مأخوذة من الـ Placements في لوحة تحكم Unity.
 */
object AdsConfig {
    const val GAME_ID = "6043972"
    const val BANNER_PLACEMENT = "Banner_Android"
    const val INTERSTITIAL_PLACEMENT = "Interstitial_Android"
    const val REWARDED_PLACEMENT = "Rewarded_Android"

    // false = إعلانات حقيقية (production). خليها true مؤقتاً فقط إذا حابب تختبر بدون عرض إعلانات حقيقية.
    const val TEST_MODE = false

    var isInitialized = false
}

/** الصفحة الأولى: خلفية بيضاء + أزرار الإعلانات + بانر + زر تنقل للصفحة الثانية */
class MainActivity : Activity() {

    private var bannerView: BannerView? = null
    private val tag = "UnityAdsDemo"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!AdsConfig.isInitialized) {
            UnityAds.initialize(
                applicationContext,
                AdsConfig.GAME_ID,
                AdsConfig.TEST_MODE,
                object : IUnityAdsInitializationListener {
                    override fun onInitializationComplete() {
                        Log.d(tag, "Unity Ads initialized")
                        AdsConfig.isInitialized = true
                    }

                    override fun onInitializationFailed(
                        error: UnityAds.UnityAdsInitializationError?,
                        message: String?
                    ) {
                        Log.e(tag, "Init failed: $error - $message")
                    }
                }
            )
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val title = TextView(this).apply {
            text = "الصفحة الأولى"
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 60)
        }

        val interstitialBtn = Button(this).apply {
            text = "عرض إعلان Interstitial"
            setOnClickListener { loadAndShowAd(AdsConfig.INTERSTITIAL_PLACEMENT) }
        }

        val rewardedBtn = Button(this).apply {
            text = "عرض إعلان Rewarded"
            setOnClickListener { loadAndShowAd(AdsConfig.REWARDED_PLACEMENT) }
        }

        val nextBtn = Button(this).apply {
            text = "الصفحة التالية ←"
            setOnClickListener {
                startActivity(Intent(this@MainActivity, SecondActivity::class.java))
            }
        }

        val bannerContainer = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 60 }
        }

        root.addView(title)
        root.addView(interstitialBtn)
        root.addView(rewardedBtn)
        root.addView(nextBtn)
        root.addView(bannerContainer)

        setContentView(root)

        loadBanner(bannerContainer)
    }

    private fun loadBanner(container: LinearLayout) {
        val banner = BannerView(this, AdsConfig.BANNER_PLACEMENT, UnityBannerSize(320, 50))
        banner.listener = object : BannerView.IListener {
            override fun onBannerLoaded(bannerAdView: BannerView?) {
                Log.d(tag, "Banner loaded")
            }

            override fun onBannerClick(bannerAdView: BannerView?) {}

            override fun onBannerFailedToLoad(bannerAdView: BannerView?, errorInfo: BannerErrorInfo?) {
                Log.e(tag, "Banner failed: ${errorInfo?.errorMessage}")
            }

            override fun onBannerLeftApplication(bannerAdView: BannerView?) {}
        }
        bannerView = banner
        container.addView(banner)
        banner.load()
    }

    private fun loadAndShowAd(placementId: String) {
        UnityAds.load(placementId, object : IUnityAdsLoadListener {
            override fun onUnityAdsAdLoaded(loadedPlacementId: String) {
                UnityAds.show(
                    this@MainActivity,
                    loadedPlacementId,
                    UnityAdsShowOptions(),
                    object : IUnityAdsShowListener {
                        override fun onUnityAdsShowFailure(
                            placementId: String,
                            error: UnityAds.UnityAdsShowError?,
                            message: String?
                        ) {
                            Log.e(tag, "Show failed: $message")
                        }

                        override fun onUnityAdsShowStart(placementId: String) {}
                        override fun onUnityAdsShowClick(placementId: String) {}

                        override fun onUnityAdsShowComplete(
                            placementId: String,
                            state: UnityAds.UnityAdsShowCompletionState?
                        ) {
                            Log.d(tag, "Show complete: $state")
                        }
                    }
                )
            }

            override fun onUnityAdsFailedToLoad(
                placementId: String,
                error: UnityAds.UnityAdsLoadError?,
                message: String?
            ) {
                Log.e(tag, "Load failed ($placementId): $message")
            }
        })
    }

    override fun onDestroy() {
        bannerView?.destroy()
        super.onDestroy()
    }
}

/** الصفحة الثانية: خلفية بيضاء + زر رجوع */
class SecondActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        val title = TextView(this).apply {
            text = "الصفحة الثانية"
            textSize = 22f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 60)
        }

        val backBtn = Button(this).apply {
            text = "→ رجوع"
            setOnClickListener { finish() }
        }

        root.addView(title)
        root.addView(backBtn)

        setContentView(root)
    }
}
