package com.kodepos.kecamatan.util

object SearchNormalizer {
    private val whitespace = Regex("\\s+")

    fun normalize(input: String): String =
        input.trim().lowercase().replace(whitespace, " ")

    fun isPostalCode(input: String): Boolean = input.length == 5 && input.all { it.isDigit() }
}
