package com.example.fourtools.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PinjamRequest(
    val id: String = "",
    @SerialName("barang_id") val barangId: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("barang_nama") val barangNama: String = "",
    @SerialName("username") val username: String = "",
    @SerialName("jurusan_peminjam") val jurisdictionPeminjam: String = "",
    @SerialName("jumlah") val jumlah: Int = 0,
    @SerialName("tanggal_peminjam") val tanggalPinjam: String = "",
    @SerialName("tanggal_kembali") val tanggalKembali: String? = null,
    @SerialName("status") val status: String = "",
    @SerialName("alasan") val alasan: String? = null,
    @SerialName("penanggung_jawab") val penanggungJawab: String? = null,
    @SerialName("tanggal_diambil") val tanggalDiambil: String? = null,
    @SerialName("status_diambil") val statusDiambil: String? = null,
    @SerialName("admin_approved") val adminApproved: Boolean? = null,
    @SerialName("guru_approved") val guruApproved: Boolean? = null,
    @SerialName("guru_id") val guruId: String? = null,
    @SerialName("guru_nama") val guruNama: String? = null,
    @SerialName("qr_code") val qrCode: String? = null,
    @SerialName("token_expires_at") val tokenExpiresAt: String? = null,
    @SerialName("taken_at") val takenAt: String? = null,
    @SerialName("taken_by") val takenBy: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)
