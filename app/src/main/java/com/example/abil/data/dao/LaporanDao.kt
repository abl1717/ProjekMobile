package com.example.abil.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.abil.data.entity.LaporanEntity

@Dao
interface LaporanDao {
    @Query("SELECT * FROM tabel_laporan ORDER BY date DESC")
    suspend fun getAllLaporan(): List<LaporanEntity>

    @Insert
    suspend fun insertLaporan(laporan: LaporanEntity)

    @Delete
    suspend fun deleteLaporan(laporan: LaporanEntity)

    @Query("UPDATE tabel_laporan SET dukungan = dukungan + 1, isVoted = 1 WHERE id = :laporanId")
    suspend fun voteLaporan(laporanId: Int)
}