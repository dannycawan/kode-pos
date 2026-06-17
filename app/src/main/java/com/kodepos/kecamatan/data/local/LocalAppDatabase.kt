package com.kodepos.kecamatan.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [FavoriteEntity::class, SearchHistoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LocalAppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun searchHistoryDao(): SearchHistoryDao

    companion object {
        @Volatile private var instance: LocalAppDatabase? = null

        fun getInstance(context: Context): LocalAppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LocalAppDatabase::class.java,
                    "kodepos_user_data.sqlite"
                ).build().also { instance = it }
            }
    }
}
