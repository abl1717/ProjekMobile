package com.example.abil.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Long = 0,
    val nik: String,
    val nama: String,
    val password: String,
    val role: String = "Warga",
    @SerializedName("created_at")
    val createdAt: String? = null
)