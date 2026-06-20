package com.kodepos.kecamatan.ui.screen.result

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kodepos.kecamatan.AppContainer
import com.kodepos.kecamatan.ads.AdUnitIds
import com.kodepos.kecamatan.ui.component.BannerAdView
import com.kodepos.kecamatan.ui.component.EmptyState
import com.kodepos.kecamatan.ui.component.LoadingState
import com.kodepos.kecamatan.ui.component.NativeAdCard
import com.kodepos.kecamatan.ui.component.PostalCodeCard
import com.kodepos.kecamatan.ui.component.SearchBarComponent
import com.kodepos.kecamatan.ui.screen.SimpleViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    initialQuery: String,
    container: AppContainer,
    onBack: () -> Unit,
    onOpenDetail: (Int) -> Unit
) {
    val context = LocalContext.current
    val viewModel: ResultViewModel = viewModel(
        factory = SimpleViewModelFactory {
            ResultViewModel(
                initialQuery = initialQuery,
                postalCodeRepository = container.postalCodeRepository,
                historyRepository = container.searchHistoryRepository,
                interstitialAdManager = container.interstitialAdManager
            )
        }
    )
    val state by viewModel.uiState.collectAsState()
    val resultErrorMessage = state.errorMessage

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hasil Pencarian") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        },
        bottomBar = { BannerAdView(AdUnitIds.BANNER_RESULT) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SearchBarComponent(
                    query = state.query,
                    onQueryChange = viewModel::onQueryChange,
                    onSearch = { viewModel.onQueryChange(state.query) }
                )
            }
            if (!state.isLoading && state.errorMessage == null && state.results.isNotEmpty()) {
                item {
                    Text("${state.results.size} hasil ditemukan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
            if (state.isLoading) {
                item { LoadingState() }
            } else if (resultErrorMessage != null) {
                item { EmptyState(resultErrorMessage) }
            } else if (state.query.trim().length < 2) {
                item { EmptyState("Masukkan minimal 2 karakter untuk mulai mencari.") }
            } else if (state.results.isEmpty()) {
                item { EmptyState() }
            } else {
                items(state.results.size) { index ->
                    if (index == 3 || (index == 10 && state.results.size > 12)) {
                        NativeAdCard()
                    }
                    val item = state.results[index]
                    PostalCodeCard(
                        postalCode = item,
                        onClick = {
                            onOpenDetail(item.id)
                            (context as? Activity)?.let { container.interstitialAdManager.showIfEligible(it) }
                        }
                    )
                }
            }
        }
    }
}
