package com.kodepos.kecamatan.mapper

import com.kodepos.kecamatan.data.local.FavoriteEntity
import com.kodepos.kecamatan.data.local.PostalCodeEntity
import com.kodepos.kecamatan.data.local.SearchHistoryEntity
import com.kodepos.kecamatan.domain.model.Favorite
import com.kodepos.kecamatan.domain.model.PostalCode
import com.kodepos.kecamatan.domain.model.SearchHistory

fun PostalCodeEntity.toDomain() = PostalCode(
    id = id,
    kemendagriCode = kemendagriCode.orEmpty(),
    postalCode = postalCode,
    village = village,
    district = district,
    city = city,
    province = province,
    searchText = searchText
)

fun PostalCode.toFavoriteEntity() = FavoriteEntity(
    postalCodeId = id,
    postalCode = postalCode,
    village = village,
    district = district,
    city = city,
    province = province
)

fun FavoriteEntity.toDomain() = Favorite(
    id = id,
    postalCodeId = postalCodeId,
    postalCode = postalCode,
    village = village,
    district = district,
    city = city,
    province = province,
    createdAt = createdAt
)

fun SearchHistoryEntity.toDomain() = SearchHistory(
    id = id,
    query = query,
    createdAt = createdAt
)
