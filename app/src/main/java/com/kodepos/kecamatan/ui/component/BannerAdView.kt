package com.kodepos.kecamatan.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kodepos.kecamatan.ads.BannerAdComposable

@Composable
fun BannerAdView(adUnitId: String, modifier: Modifier = Modifier) {
    BannerAdComposable(adUnitId = adUnitId, modifier = modifier)
}
