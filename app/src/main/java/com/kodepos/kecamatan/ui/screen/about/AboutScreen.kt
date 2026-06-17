package com.kodepos.kecamatan.ui.screen.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kodepos.kecamatan.util.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tentang") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Kode Pos Kecamatan Indonesia", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Versi 1.0.0")
            Text("Kode Pos Kecamatan Indonesia membantu Anda mencari kode pos berdasarkan kelurahan, desa, kecamatan, kabupaten/kota, provinsi, atau nomor kode pos secara cepat dan praktis.")
            Text("Sumber data: dataset kode pos Indonesia yang sudah dibersihkan dan divalidasi.")
            Text("Tanggal update data: ${Constants.DATA_UPDATED_AT}")
            Text("Privacy Policy: ${Constants.PRIVACY_POLICY_URL}")
            Text("Kontak developer: developer@example.com")
            Text(
                "Data kode pos disediakan untuk membantu pencarian alamat dan pengiriman. Untuk kebutuhan resmi atau administrasi penting, harap lakukan pengecekan ulang melalui sumber resmi terkait.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
