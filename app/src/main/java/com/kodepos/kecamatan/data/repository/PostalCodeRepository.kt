package com.kodepos.kecamatan.data.repository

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
    suspend fun search(rawQuery: String, limit: Int = 100): List<PostalCode> {
        val query = SearchNormalizer.normalize(rawQuery)
        if (query.length < 2) return emptyList()
        return runCatching {
            val result = if (SearchNormalizer.isPostalCode(query)) {
                dao.searchByPostalCode(query)
            } else {
                dao.search(query, limit)
            }
            result.take(limit).map { it.toDomain() }
        }
            .getOrDefault(emptyList())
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
