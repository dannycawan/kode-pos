package com.kodepos.kecamatan.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE postalCodeId = :postalCodeId LIMIT 1")
    fun observeByPostalCodeId(postalCodeId: Int): Flow<FavoriteEntity?>

    @Query("SELECT * FROM favorites ORDER BY createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Delete
    suspend fun delete(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE postalCodeId = :postalCodeId")
    suspend fun deleteByPostalCodeId(postalCodeId: Int)
}
