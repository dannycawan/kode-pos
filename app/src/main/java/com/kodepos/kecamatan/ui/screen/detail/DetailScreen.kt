package com.kodepos.kecamatan.ui.screen.detail

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kodepos.kecamatan.AppContainer
import com.kodepos.kecamatan.ads.AdUnitIds
import com.kodepos.kecamatan.ui.component.BannerAdView
import com.kodepos.kecamatan.ui.component.EmptyState
import com.kodepos.kecamatan.ui.component.LoadingState
import com.kodepos.kecamatan.ui.component.NativeAdCard
import com.kodepos.kecamatan.ui.component.PostalCodeCard
import com.kodepos.kecamatan.ui.component.PostalCodeDetailCard
import com.kodepos.kecamatan.ui.component.PrimaryActionButton
import com.kodepos.kecamatan.ui.component.SectionTitle
import com.kodepos.kecamatan.ui.screen.SimpleViewModelFactory
import com.kodepos.kecamatan.util.AppFormatter
import com.kodepos.kecamatan.util.ClipboardUtil
import com.kodepos.kecamatan.util.ShareUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    id: Int,
    container: AppContainer,
    onBack: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    onAddress: (Int) -> Unit
) {
    val context = LocalContext.current
    val viewModel: DetailViewModel = viewModel(
        factory = SimpleViewModelFactory {
            DetailViewModel(
                id = id,
                postalCodeRepository = container.postalCodeRepository,
                favoriteRepository = container.favoriteRepository,
                interstitialAdManager = container.interstitialAdManager
            )
        }
    )
    val state by viewModel.uiState.collectAsState()
    val postalCode = state.postalCode

    LaunchedEffect(Unit) {
        (context as? Activity)?.let { container.interstitialAdManager.showIfEligible(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Kode Pos") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        },
        bottomBar = { BannerAdView(AdUnitIds.BANNER_DETAIL) }
    ) { padding ->
        if (state.isLoading) {
            LoadingState()
        } else if (postalCode == null) {
            EmptyState(state.errorMessage ?: "Detail kode pos tidak ditemukan.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { PostalCodeDetailCard(postalCode) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                ClipboardUtil.copy(context, "Kode Pos", postalCode.postalCode, "Kode pos berhasil disalin.")
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Salin Kode") }
                        OutlinedButton(
                            onClick = {
                                ClipboardUtil.copy(context, "Alamat Lengkap", AppFormatter.fullAddress(postalCode), "Alamat lengkap berhasil disalin.")
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Salin Alamat") }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { ShareUtil.share(context, AppFormatter.fullAddress(postalCode)) }, modifier = Modifier.weight(1f)) {
                            Text("Bagikan")
                        }
                        OutlinedButton(onClick = viewModel::toggleFavorite, modifier = Modifier.weight(1f)) {
                            Text(if (state.isFavorite) "Hapus Favorit" else "Simpan Favorit")
                        }
                    }
                }
                item { PrimaryActionButton(text = "Buat Format Alamat", onClick = { onAddress(postalCode.id) }) }
                item { NativeAdCard() }
                item { SectionTitle("Kode Pos Terkait") }
                if (state.related.isEmpty()) {
                    item { Text("Tidak ada data terkait di kecamatan yang sama.") }
                } else {
                    items(state.related.size) { index ->
                        val item = state.related[index]
                        PostalCodeCard(item, onClick = { onOpenDetail(item.id) })
                    }
                }
            }
        }
    }
}
