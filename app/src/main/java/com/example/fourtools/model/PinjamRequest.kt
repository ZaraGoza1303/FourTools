package com.example.fourtools.model

data class PinjamRequest(
    val id: Int = 0,
    val barangId: Int,
    val userId: Int,
    val barangNama: String,
    val username: String,
    val jurisdictionPeminjam: String = "",
    val jumlah: Int,
    val tanggalPinjam: String,
    val tanggalKembali: String,
    val status: String,
    val alasan: String,
    val penanggungJawab: String = "",
    val tanggalDiambil: String = "",
    val statusDiambil: String = "belum_ambil",
    val adminApproved: Boolean = false,
    val guruApproved: Boolean = false,
    val guruId: Int = 0,
    val guruNama: String = "",
    val qrCode: String = ""
)