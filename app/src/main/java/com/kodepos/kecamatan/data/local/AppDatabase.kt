package com.kodepos.kecamatan.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room database untuk data kode pos (read-only dari asset SQLite).
 *
 * Skema SQLite asset [postal_codes_clean.sqlite] berisi:
 * - Tabel [postal_codes]: data utama 83.746 baris
 * - Tabel [postal_codes_fts]: FTS5 virtual table untuk pencarian cepat (O log n)
 * - Index [idx_postal_code]: pencarian exact kode pos
 * - Index [idx_village]: pencarian per kelurahan
 * - Index [idx_related]: composite (district, city, province) untuk observeRelated
 *
 * Version 2: tambah FTS5, idx_related, ANALYZE + VACUUM (optimasi 20 Juni 2026)
 */
@Database(
    entities = [PostalCodeEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postalCodeDao(): PostalCodeDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        // Nama baru memaksa Room copy ulang asset yang sudah dioptimasi ke storage device
        private const val DATABASE_NAME = "postal_codes_asset_v3.sqlite"

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .createFromAsset("database/postal_codes_clean.sqlite")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
