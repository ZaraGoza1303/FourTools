package com.example.fourtools.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Barang(
    val id: String = "",
    @SerialName("gambar") val gambar: String? = null,
    @SerialName("nama") val nama: String = "",
    @SerialName("lokasi") val lokasi: String = "",
    @SerialName("jumlah_total") val jumlahTotal: Int = 0,
    @SerialName("jumlah_tersedia") val jumlahTersedia: Int = 0,
    @SerialName("status") val status: String = "",
    @SerialName("kategori") val kategori: String = "",
    @SerialName("deskripsi") val deskripsi: String? = null,
    @SerialName("guru_id") val guruId: String? = null,
    @SerialName("guru_nama") val guruNama: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)
