package com.kodepos.kecamatan.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.RawQuery
import androidx.sqlite.db.SupportSQLiteQuery
import kotlinx.coroutines.flow.Flow

@Dao
interface PostalCodeDao {

    /**
     * Pencarian utama via FTS5 (Full-Text Search) — O(log n), sangat cepat.
     * Menggunakan @RawQuery untuk bypass validasi compile-time Room KSP,
     * karena [postal_codes_fts] adalah FTS5 virtual table di asset SQLite
     * yang tidak di-register sebagai Room entity.
     *
     * Query dibentuk di PostalCodeRepository.searchFts() menggunakan SimpleSQLiteQuery.
     */
    @RawQuery
    suspend fun searchFtsRaw(query: SupportSQLiteQuery): List<PostalCodeEntity>

    /**
     * Fallback pencarian LIKE — full table scan, tapi lebih toleran terhadap
     * partial match di tengah kata (misal "ung" match "bandung").
     * Dipakai saat FTS5 tidak menemukan hasil atau melempar exception.
     */
    @Query(
        """
        SELECT * FROM postal_codes
        WHERE search_text LIKE '%' || :query || '%'
        ORDER BY
        CASE
            WHEN postal_code = :query THEN 1
            WHEN lower(village) = :query THEN 2
            WHEN lower(village) LIKE :query || '%' THEN 3
            WHEN lower(district) LIKE :query || '%' THEN 4
            WHEN lower(city) LIKE :query || '%' THEN 5
            WHEN lower(province) LIKE :query || '%' THEN 6
            ELSE 7
        END ASC,
        province ASC,
        city ASC,
        district ASC,
        village ASC
        LIMIT :limit
        """
    )
    suspend fun searchLike(query: String, limit: Int): List<PostalCodeEntity>

    @Query("SELECT * FROM postal_codes WHERE id = :id LIMIT 1")
    fun observeById(id: Int): Flow<PostalCodeEntity?>

    @Query("SELECT * FROM postal_codes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): PostalCodeEntity?

    /**
     * Pencarian exact match kode pos 5 digit — menggunakan idx_postal_code index.
     */
    @Query(
        """
        SELECT * FROM postal_codes
        WHERE postal_code = :postalCode
        ORDER BY province ASC, city ASC, district ASC, village ASC
        """
    )
    suspend fun searchByPostalCode(postalCode: String): List<PostalCodeEntity>

    /**
     * Data terkait dalam satu kecamatan — menggunakan composite index
     * idx_related (district, city, province) → SEARCH bukan SCAN.
     */
    @Query(
        """
        SELECT * FROM postal_codes
        WHERE district = :district
        AND city = :city
        AND province = :province
        AND id != :currentId
        ORDER BY village ASC
        LIMIT 20
        """
    )
    fun observeRelated(district: String, city: String, province: String, currentId: Int): Flow<List<PostalCodeEntity>>

    @Query(
        """
        SELECT * FROM postal_codes
        ORDER BY province ASC, city ASC, district ASC, village ASC
        LIMIT 20
        """
    )
    fun observeInitialData(): Flow<List<PostalCodeEntity>>

    @Query("SELECT COUNT(*) FROM postal_codes")
    suspend fun countTotal(): Int
}
