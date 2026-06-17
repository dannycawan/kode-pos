package com.kodepos.kecamatan.domain.model

data class Favorite(
    val id: Long,
    val postalCodeId: Int,
    val postalCode: String,
    val village: String,
    val district: String,
    val city: String,
    val province: String,
    val createdAt: Long
)
