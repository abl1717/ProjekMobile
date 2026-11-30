package com.example.abil.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tabel_laporan")
data class LaporanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val judul: String,
    val messageText: String,
    val avatarUrl: String,
    val date: String,
    val status: String = "Diterima",
    val dukungan: Int = 0,
    @ColumnInfo(defaultValue = "0")
    val isVoted: Boolean = false
)