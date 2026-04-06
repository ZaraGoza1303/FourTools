package com.example.fourtools.model
//Model Barang.jt
data class Barang(
    val id: Int = 0,
    val gambar: String? = "",
    val nama: String,
    val lokasi: String,
    val jumlahTotal: Int,
    val jumlahTersedia: Int,
    val status: String,
    val kategori: String,
    val deskripsi: String,
    val guruId: Int = 0,
    val guruNama: String = ""
)