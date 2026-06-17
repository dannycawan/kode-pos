package com.kodepos.kecamatan.ui.screen.favorite

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
fun FavoriteScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenDetail: (Int) -> Unit
) {
    val viewModel: FavoriteViewModel = viewModel(
        factory = SimpleViewModelFactory { FavoriteViewModel(container.favoriteRepository) }
    )
    val favorites by viewModel.favorites.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Favorit") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        },
        bottomBar = { BannerAdView(AdUnitIds.BANNER_FAVORITE) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (favorites.isEmpty()) {
                item { EmptyState("Belum ada kode pos favorit.") }
            } else {
                items(favorites.size) { index ->
                    if (index == 5) NativeAdCard()
                    val favorite = favorites[index]
                    Card(onClick = { onOpenDetail(favorite.postalCodeId) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${favorite.postalCode} - ${favorite.village}", fontWeight = FontWeight.SemiBold)
                            Text("${favorite.district}, ${favorite.city}, ${favorite.province}")
                            OutlinedButton(onClick = { viewModel.delete(favorite.postalCodeId) }) {
                                Text("Hapus Favorit")
                            }
                        }
                    }
                }
            }
        }
    }
}
