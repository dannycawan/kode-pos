package com.kodepos.kecamatan.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "postal_codes")
data class PostalCodeEntity(
    @PrimaryKey val id: Int,
    @ColumnInfo(name = "kemendagri_code") val kemendagriCode: String?,
    @ColumnInfo(name = "postal_code") val postalCode: String,
    val village: String,
    val district: String,
    val city: String,
    val province: String,
    @ColumnInfo(name = "search_text") val searchText: String
)
