package com.kodepos.kecamatan.util

import android.content.Context
import android.content.Intent

object ShareUtil {
    fun share(context: Context, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan alamat"))
    }
}
