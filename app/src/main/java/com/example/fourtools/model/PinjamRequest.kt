package com.example.fourtools.model

data class PinjamRequest(
    val id: Int = 0,
    val barangId: Int,
    val userId: Int,
    val barangNama: String,
    val username: String,
    val jurusanPeminjam: String,
    val jurusanBarang: String,
    val jumlah: Int,
    val tanggalPinjam: String,
    val tanggalKembali: String,
    val status: String,
    val alasan: String
)