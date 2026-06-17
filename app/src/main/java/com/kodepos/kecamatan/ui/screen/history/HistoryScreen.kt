package com.kodepos.kecamatan.ui.screen.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kodepos.kecamatan.AppContainer
import com.kodepos.kecamatan.ads.AdUnitIds
import com.kodepos.kecamatan.ui.component.BannerAdView
import com.kodepos.kecamatan.ui.component.EmptyState
import com.kodepos.kecamatan.ui.component.NativeAdCard
import com.kodepos.kecamatan.ui.screen.SimpleViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onSearch: (String) -> Unit
) {
    val viewModel: HistoryViewModel = viewModel(
        factory = SimpleViewModelFactory { HistoryViewModel(container.searchHistoryRepository) }
    )
    val histories by viewModel.histories.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Pencarian") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = { TextButton(onClick = viewModel::clear) { Text("Hapus Semua") } }
            )
        },
        bottomBar = { BannerAdView(AdUnitIds.BANNER_HISTORY) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (histories.isEmpty()) {
                item { EmptyState("Belum ada riwayat pencarian.") }
            } else {
                items(histories.size) { index ->
                    if (index == 5) NativeAdCard()
                    val history = histories[index]
                    Card(onClick = { onSearch(history.query) }, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(history.query, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            OutlinedButton(onClick = { viewModel.delete(history.id) }) {
                                Text("Hapus")
                            }
                        }
                    }
                }
            }
        }
    }
}
