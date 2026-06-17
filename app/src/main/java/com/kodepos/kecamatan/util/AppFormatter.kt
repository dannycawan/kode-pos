package com.kodepos.kecamatan.util

import com.kodepos.kecamatan.domain.model.PostalCode

object AppFormatter {
    fun fullAddress(postalCode: PostalCode): String = """
        Kelurahan/Desa: ${postalCode.village}
        Kecamatan: ${postalCode.district}
        Kabupaten/Kota: ${postalCode.city}
        Provinsi: ${postalCode.province}
        Kode Pos: ${postalCode.postalCode}
    """.trimIndent()

    fun shippingAddress(
        name: String,
        phone: String,
        address: String,
        village: String,
        district: String,
        city: String,
        province: String,
        postalCode: String,
        note: String
    ): String = """
        Nama: $name
        No. HP: $phone
        Alamat: $address
        Kelurahan/Desa: $village
        Kecamatan: $district
        Kabupaten/Kota: $city
        Provinsi: $province
        Kode Pos: $postalCode
        Catatan: $note
    """.trimIndent()
}
