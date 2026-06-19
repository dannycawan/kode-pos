package com.kodepos.kecamatan.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kodepos.kecamatan.domain.model.PostalCode

@Composable
fun PostalCodeDetailCard(postalCode: PostalCode, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row {
                Text(postalCode.postalCode, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
            }
            Text("Kelurahan/Desa: ${postalCode.village}")
            Text("Kecamatan: ${postalCode.district}")
            Text("Kabupaten/Kota: ${postalCode.city}")
            Text("Provinsi: ${postalCode.province}")
            Text("Kode Kemendagri: ${postalCode.kemendagriCode}")
        }
    }
}
