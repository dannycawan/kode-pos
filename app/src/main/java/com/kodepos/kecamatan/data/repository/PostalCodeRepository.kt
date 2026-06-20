package com.kodepos.kecamatan.data.repository

import androidx.sqlite.db.SimpleSQLiteQuery
import com.kodepos.kecamatan.data.local.PostalCodeDao
import com.kodepos.kecamatan.domain.model.PostalCode
import com.kodepos.kecamatan.mapper.toDomain
import com.kodepos.kecamatan.util.SearchNormalizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class PostalCodeRepository(
    private val dao: PostalCodeDao
) {
    suspend fun search(query: String, limit: Int = 100): List<PostalCode> {
        val normalized = query.trim().lowercase()
        if (normalized.length < 2) return emptyList()
        return runCatching {
            if (SearchNormalizer.isPostalCode(normalized)) {
                // Exact 5-digit postal code — pakai index idx_postal_code
                dao.searchByPostalCode(normalized).take(limit).map { it.toDomain() }
            } else {
                // Coba FTS5 dulu (cepat, O log n)
                val ftResults = runCatching {
                    val sqliteQuery = SimpleSQLiteQuery(
                        "SELECT * FROM postal_codes WHERE id IN (SELECT rowid FROM postal_codes_fts WHERE postal_codes_fts MATCH ?) LIMIT ?",
                        arrayOf(normalized, limit)
                    )
                    dao.searchFtsRaw(sqliteQuery)
                }.getOrElse { emptyList() }
                
                if (ftResults.isNotEmpty()) {
                    ftResults.map { it.toDomain() }
                } else {
                    // Fallback ke LIKE (full scan, lebih toleran)
                    dao.searchLike(normalized, limit).map { it.toDomain() }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun observeById(id: Int): Flow<PostalCode?> = dao.observeById(id)
        .map { it?.toDomain() }
        .catch { emit(null) }

    suspend fun getById(id: Int): PostalCode? = runCatching {
        dao.getById(id)?.toDomain()
    }.getOrNull()

    fun observeRelated(postalCode: PostalCode): Flow<List<PostalCode>> =
        dao.observeRelated(
            district = postalCode.district,
            city = postalCode.city,
            province = postalCode.province,
            currentId = postalCode.id
        )
            .map { entities -> entities.map { it.toDomain() } }
            .catch { emit(emptyList()) }

    fun observeInitialData(): Flow<List<PostalCode>> =
        dao.observeInitialData()
            .map { entities -> entities.map { it.toDomain() } }
            .catch { emit(emptyList()) }

    suspend fun countTotal(): Int = runCatching { dao.countTotal() }.getOrDefault(0)
}
