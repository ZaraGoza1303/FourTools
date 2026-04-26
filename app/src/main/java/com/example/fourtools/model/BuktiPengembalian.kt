package com.example.fourtools.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BuktiPengembalian(
    val id: String = "",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("request_id") val requestId: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("bukti_foto_url") val buktiFotoUrl: String = "",
    @SerialName("kondisi_barang") val kondisiBarang: String = "",
    @SerialName("catatan_pengembalian") val catatanPengembalian: String? = null
)