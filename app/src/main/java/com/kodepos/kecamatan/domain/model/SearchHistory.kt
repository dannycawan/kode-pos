package com.kodepos.kecamatan.domain.model

data class SearchHistory(
    val id: Long,
    val query: String,
    val createdAt: Long
)
