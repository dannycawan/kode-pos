package com.kodepos.kecamatan.ui.screen.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kodepos.kecamatan.AppContainer
import com.kodepos.kecamatan.ads.AdUnitIds
import com.kodepos.kecamatan.ui.component.BannerAdView
import com.kodepos.kecamatan.ui.component.EmptyState
import com.kodepos.kecamatan.ui.component.LoadingState
import com.kodepos.kecamatan.ui.component.SearchBarComponent
import com.kodepos.kecamatan.ui.component.SectionTitle
import com.kodepos.kecamatan.ui.screen.SimpleViewModelFactory

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    container: AppContainer,
    onSearch: (String) -> Unit,
    onOpenDetail: (Int) -> Unit,
    onFavorite: () -> Unit,
    onHistory: () -> Unit,
    onAddress: () -> Unit,
    onAbout: () -> Unit
) {
    val viewModel: HomeViewModel = viewModel(
        factory = SimpleViewModelFactory {
            HomeViewModel(
                postalCodeRepository = container.postalCodeRepository,
                favoriteRepository = container.favoriteRepository,
                historyRepository = container.searchHistoryRepository
            )
        }
    )
    val uiState by viewModel.uiState.collectAsState()
    val homeErrorMessage = uiState.errorMessage
    val favorites by viewModel.favorites.collectAsState()
    val histories by viewModel.histories.collectAsState()
    var query by remember { mutableStateOf("") }

    Scaffold(
        bottomBar = { BannerAdView(AdUnitIds.BANNER_HOME) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Kode Pos Kecamatan Indonesia", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(
                    "Cari kode pos kecamatan dan kelurahan seluruh Indonesia secara cepat dan offline.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                SearchBarComponent(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = { if (query.trim().length >= 2) onSearch(query) }
                )
            }
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    listOf("Kelurahan", "Kecamatan", "Kab/Kota", "Provinsi").forEach { label ->
                        AssistChip(onClick = { }, label = { Text(label) })
                    }
                }
            }
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(onClick = onFavorite) { Text("Favorit") }
                    OutlinedButton(onClick = onHistory) { Text("Riwayat") }
                    OutlinedButton(onClick = onAddress) { Text("Alamat") }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onAbout, modifier = Modifier.fillMaxWidth()) { Text("Tentang Aplikasi") }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Statistik Data", fontWeight = FontWeight.SemiBold)
                        when {
                            uiState.isLoading -> LoadingState()
                            homeErrorMessage != null -> EmptyState(homeErrorMessage)
                            else -> Text("${uiState.totalData} data kode pos")
                        }
                        Text("38 Provinsi - 514 Kabupaten/Kota - 6.907 Kecamatan - 63.699 Kelurahan/Desa")
                    }
                }
            }
            item { SectionTitle("Riwayat Terakhir") }
            if (histories.isEmpty()) {
                item { Text("Belum ada riwayat pencarian.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                items(histories.size) { index ->
                    val history = histories[index]
                    Text(
                        text = history.query,
                        modifier = Modifier.fillMaxWidth().clickable { onSearch(history.query) }.padding(12.dp)
                    )
                }
            }
            item { SectionTitle("Favorit Terakhir") }
            if (favorites.isEmpty()) {
                item { Text("Belum ada kode pos favorit.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                items(favorites.size) { index ->
                    val favorite = favorites[index]
                    Card(Modifier.fillMaxWidth().clickable { onOpenDetail(favorite.postalCodeId) }) {
                        Column(Modifier.padding(14.dp)) {
                            Text("${favorite.postalCode} - ${favorite.village}", fontWeight = FontWeight.SemiBold)
                            Text("${favorite.district}, ${favorite.city}, ${favorite.province}")
                        }
                    }
                }
            }
        }
    }
}
