package com.kodepos.kecamatan.data.repository

import com.kodepos.kecamatan.data.local.SearchHistoryDao
import com.kodepos.kecamatan.data.local.SearchHistoryEntity
import com.kodepos.kecamatan.domain.model.SearchHistory
import com.kodepos.kecamatan.mapper.toDomain
import com.kodepos.kecamatan.util.SearchNormalizer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class SearchHistoryRepository(
    private val dao: SearchHistoryDao
) {
    fun observeRecent(limit: Int = 10): Flow<List<SearchHistory>> =
        dao.observeRecent(limit)
            .map { list -> list.map { it.toDomain() } }
            .catch { emit(emptyList()) }

    suspend fun save(rawQuery: String) {
        val query = SearchNormalizer.normalize(rawQuery)
        if (query.length >= 2) {
            runCatching {
                dao.insert(SearchHistoryEntity(query = query))
            }
        }
    }

    suspend fun delete(id: Long) {
        runCatching {
            dao.deleteById(id)
        }
    }

    suspend fun clear() {
        runCatching {
            dao.clear()
        }
    }
}
