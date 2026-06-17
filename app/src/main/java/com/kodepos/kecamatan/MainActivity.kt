package com.kodepos.kecamatan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.kodepos.kecamatan.ui.KodePosApp
import com.kodepos.kecamatan.ui.theme.KodePosTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as KodePosApplication).container
        setContent {
            KodePosTheme {
                KodePosApp(container = container)
            }
        }
    }
}
