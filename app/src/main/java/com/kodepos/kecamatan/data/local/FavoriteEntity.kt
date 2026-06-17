package com.kodepos.kecamatan.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "favorites", indices = [Index(value = ["postalCodeId"], unique = true)])
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postalCodeId: Int,
    val postalCode: String,
    val village: String,
    val district: String,
    val city: String,
    val province: String,
    val createdAt: Long = System.currentTimeMillis()
)
