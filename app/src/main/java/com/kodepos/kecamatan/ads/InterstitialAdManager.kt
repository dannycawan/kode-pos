package com.kodepos.kecamatan.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class InterstitialAdManager(private val context: Context) {
    private val appOpenAt = System.currentTimeMillis()
    private var lastShownAt = 0L
    private var successfulSearchCount = 0
    private var detailOpenCount = 0
    private var ad: InterstitialAd? = null

    fun trackSuccessfulSearch() {
        successfulSearchCount++
    }

    fun trackDetailOpen() {
        detailOpenCount++
    }

    fun loadInterstitial(adUnitId: String = AdUnitIds.INTERSTITIAL_SEARCH_FLOW) {
        if (ad != null) return
        InterstitialAd.load(
            context,
            adUnitId,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(interstitialAd: InterstitialAd) {
                    ad = interstitialAd
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    ad = null
                }
            }
        )
    }

    fun shouldShowInterstitial(): Boolean {
        val now = System.currentTimeMillis()
        val secondsSinceOpen = (now - appOpenAt) / 1000
        val secondsSinceLast = if (lastShownAt == 0L) Long.MAX_VALUE else (now - lastShownAt) / 1000
        val enoughActions = successfulSearchCount >= 4 || detailOpenCount >= 3
        return secondsSinceOpen >= AdMobManager.MIN_SECONDS_BEFORE_INTERSTITIAL &&
            secondsSinceLast >= AdMobManager.MIN_SECONDS_BETWEEN_INTERSTITIAL &&
            enoughActions &&
            ad != null
    }

    fun showIfEligible(activity: Activity) {
        val loadedAd = ad ?: return
        if (!shouldShowInterstitial()) return
        loadedAd.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                ad = null
                loadInterstitial()
            }
        }
        lastShownAt = System.currentTimeMillis()
        successfulSearchCount = 0
        detailOpenCount = 0
        loadedAd.show(activity)
    }
}
