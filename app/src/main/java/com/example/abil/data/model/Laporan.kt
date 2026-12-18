
package com.example.abil.data.model

import com.google.gson.annotations.SerializedName

data class Laporan(
    val id: Long,
    val judul: String,
    val messageText: String,
    val avatarUrl: String,
    val date: String,
    val status: String = "Diterima",
    val dukungan: Int = 0,
    val isVoted: Boolean = false,
    val nik: String? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)
