package com.example.fourtools.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String = "",
    @SerialName("nis") val nis: String = "",
    @SerialName("password") val password: String = "",
    @SerialName("nama") val nama: String = "",
    @SerialName("role") val role: String = "",
    @SerialName("jurusan") val jurisdiction: String = "",
    @SerialName("foto") val foto: String? = null,
    @SerialName("pin") val pin: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)
