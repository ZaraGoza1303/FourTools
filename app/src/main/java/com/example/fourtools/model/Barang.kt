package com.example.fourtools.model

data class Barang(
    val id: Int = 0,
    val gambar: String? = null,
    val nama: String,
    val lokasi: String,
    val jumlahTotal: Int,
    val jumlahTersedia: Int,
    val status: String,
    val kategori: String,
    val deskripsi: String
)