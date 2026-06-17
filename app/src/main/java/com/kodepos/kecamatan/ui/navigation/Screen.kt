package com.kodepos.kecamatan.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Home : Screen("home")
    data object Result : Screen("result/{query}") {
        fun createRoute(query: String) = "result/${Uri.encode(query)}"
    }
    data object Detail : Screen("detail/{id}") {
        fun createRoute(id: Int) = "detail/$id"
    }
    data object Address : Screen("address?id={id}") {
        fun createRoute(id: Int? = null) = if (id == null) "address" else "address?id=$id"
    }
    data object Favorite : Screen("favorite")
    data object History : Screen("history")
    data object About : Screen("about")
}
