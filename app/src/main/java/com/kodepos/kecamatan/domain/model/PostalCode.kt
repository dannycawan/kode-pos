package com.kodepos.kecamatan.domain.model

data class PostalCode(
    val id: Int,
    val kemendagriCode: String,
    val postalCode: String,
    val village: String,
    val district: String,
    val city: String,
    val province: String,
    val searchText: String
)
