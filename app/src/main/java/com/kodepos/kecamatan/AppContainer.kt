package com.kodepos.kecamatan

import android.content.Context
import com.kodepos.kecamatan.ads.InterstitialAdManager
import com.kodepos.kecamatan.data.local.AppDatabase
import com.kodepos.kecamatan.data.local.LocalAppDatabase
import com.kodepos.kecamatan.data.repository.FavoriteRepository
import com.kodepos.kecamatan.data.repository.PostalCodeRepository
import com.kodepos.kecamatan.data.repository.SearchHistoryRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val postalDatabase = AppDatabase.getInstance(appContext)
    private val localDatabase = LocalAppDatabase.getInstance(appContext)

    val postalCodeRepository = PostalCodeRepository(postalDatabase.postalCodeDao())
    val favoriteRepository = FavoriteRepository(localDatabase.favoriteDao())
    val searchHistoryRepository = SearchHistoryRepository(localDatabase.searchHistoryDao())
    val interstitialAdManager = InterstitialAdManager(appContext)
}
