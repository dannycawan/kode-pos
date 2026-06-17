package com.kodepos.kecamatan.data.repository

import com.kodepos.kecamatan.data.local.PostalCodeDao
import com.kodepos.kecamatan.domain.model.PostalCode
import com.kodepos.kecamatan.mapper.toDomain
import com.kodepos.kecamatan.util.SearchNormalizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PostalCodeRepository(
    private val dao: PostalCodeDao
) {
    suspend fun search(rawQuery: String, limit: Int = 100): List<PostalCode> {
        val query = SearchNormalizer.normalize(rawQuery)
        if (query.length < 2) return emptyList()
        val result = if (SearchNormalizer.isPostalCode(query)) {
            dao.searchByPostalCode(query)
        } else {
            dao.search(query, limit)
        }
        return result.take(limit).map { it.toDomain() }
    }

    fun observeById(id: Int): Flow<PostalCode?> = dao.observeById(id).map { it?.toDomain() }

    suspend fun getById(id: Int): PostalCode? = dao.getById(id)?.toDomain()

    fun observeRelated(postalCode: PostalCode): Flow<List<PostalCode>> =
        dao.observeRelated(
            district = postalCode.district,
            city = postalCode.city,
            province = postalCode.province,
            currentId = postalCode.id
        ).map { entities -> entities.map { it.toDomain() } }

    fun observeInitialData(): Flow<List<PostalCode>> =
        dao.observeInitialData().map { entities -> entities.map { it.toDomain() } }

    suspend fun countTotal(): Int = dao.countTotal()
}
