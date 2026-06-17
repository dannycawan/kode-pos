package com.kodepos.kecamatan.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.kodepos.kecamatan.AppContainer
import com.kodepos.kecamatan.ui.navigation.AppNavGraph

@Composable
fun KodePosApp(container: AppContainer) {
    AppNavGraph(
        navController = rememberNavController(),
        container = container
    )
}
