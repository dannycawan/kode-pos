package com.kodepos.kecamatan.ui.screen.address

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kodepos.kecamatan.AppContainer
import com.kodepos.kecamatan.ads.AdUnitIds
import com.kodepos.kecamatan.ui.component.BannerAdView
import com.kodepos.kecamatan.ui.component.PrimaryActionButton
import com.kodepos.kecamatan.ui.screen.SimpleViewModelFactory
import com.kodepos.kecamatan.util.ClipboardUtil
import com.kodepos.kecamatan.util.ShareUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressFormatScreen(
    id: Int?,
    container: AppContainer,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: AddressFormatViewModel = viewModel(
        factory = SimpleViewModelFactory {
            AddressFormatViewModel(id = id, postalCodeRepository = container.postalCodeRepository)
        }
    )
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Format Alamat") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        },
        bottomBar = { BannerAdView(AdUnitIds.BANNER_ADDRESS) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Field("Nama penerima", state.name) { viewModel.update { s -> s.copy(name = it) } } }
            item { Field("Nomor HP", state.phone) { viewModel.update { s -> s.copy(phone = it) } } }
            item { Field("Alamat jalan/detail", state.address) { viewModel.update { s -> s.copy(address = it) } } }
            item { Field("Kelurahan/Desa", state.village) { viewModel.update { s -> s.copy(village = it) } } }
            item { Field("Kecamatan", state.district) { viewModel.update { s -> s.copy(district = it) } } }
            item { Field("Kabupaten/Kota", state.city) { viewModel.update { s -> s.copy(city = it) } } }
            item { Field("Provinsi", state.province) { viewModel.update { s -> s.copy(province = it) } } }
            item { Field("Kode Pos", state.postalCode) { viewModel.update { s -> s.copy(postalCode = it) } } }
            item { Field("Catatan", state.note) { viewModel.update { s -> s.copy(note = it) } } }
            item {
                PrimaryActionButton(text = "Salin Format Alamat", onClick = {
                    ClipboardUtil.copy(context, "Format Alamat", state.formatted(), "Alamat lengkap berhasil disalin.")
                })
            }
            item {
                OutlinedButton(onClick = { ShareUtil.share(context, state.formatted()) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Bagikan")
                }
            }
            item {
                OutlinedButton(onClick = viewModel::reset, modifier = Modifier.fillMaxWidth()) {
                    Text("Reset Form")
                }
            }
        }
    }
}

@Composable
private fun Field(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth()
    )
}
