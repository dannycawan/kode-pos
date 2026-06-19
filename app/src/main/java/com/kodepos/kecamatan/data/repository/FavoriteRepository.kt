package com.kodepos.kecamatan.data.repository

import com.kodepos.kecamatan.data.local.FavoriteDao
import com.kodepos.kecamatan.domain.model.Favorite
import com.kodepos.kecamatan.domain.model.PostalCode
import com.kodepos.kecamatan.mapper.toDomain
import com.kodepos.kecamatan.mapper.toFavoriteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class FavoriteRepository(
    private val dao: FavoriteDao
) {
    fun observeAll(): Flow<List<Favorite>> = dao.observeAll()
        .map { list -> list.map { it.toDomain() } }
        .catch { emit(emptyList()) }

    fun observeRecent(limit: Int = 5): Flow<List<Favorite>> =
        dao.observeRecent(limit)
            .map { list -> list.map { it.toDomain() } }
            .catch { emit(emptyList()) }

    fun observeIsFavorite(postalCodeId: Int): Flow<Boolean> =
        dao.observeByPostalCodeId(postalCodeId)
            .map { it != null }
            .catch { emit(false) }

    suspend fun toggle(postalCode: PostalCode, isFavorite: Boolean) {
        runCatching {
            if (isFavorite) {
                dao.deleteByPostalCodeId(postalCode.id)
            } else {
                dao.insert(postalCode.toFavoriteEntity())
            }
        }
    }

    suspend fun delete(postalCodeId: Int) {
        runCatching {
            dao.deleteByPostalCodeId(postalCodeId)
        }
    }
}
