package com.example.abil.data.model

import com.google.gson.annotations.SerializedName

data class Informasi(
    val id: Long = 0,
    val judul: String,
    val deskripsi: String,
    val tanggal: String,
    val gambar: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)
