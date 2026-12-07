package com.example.abil.data.model

import com.google.gson.annotations.SerializedName

data class Vote(
    val id: Long = 0,
    @SerializedName("laporan_id")
    val laporanId: Long,
    val nik: String
)