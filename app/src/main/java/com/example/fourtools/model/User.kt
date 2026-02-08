package com.example.fourtools.model

data class User(
    val id: Int = 0,
    val nis: String,
    val password: String = "",
    val nama: String,
    val role: String,
    val jurusan: String
)