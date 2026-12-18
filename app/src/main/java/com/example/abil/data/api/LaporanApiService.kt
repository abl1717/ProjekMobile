
package com.example.abil.data.api

import com.example.abil.data.model.Laporan
import com.example.abil.data.model.Vote
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface LaporanApiService {

    @Headers("Accept-Profile: mobile")
    @GET("tabel_laporan")
    suspend fun getLaporan(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Laporan>

    @Headers("Content-Profile: mobile")
    @POST("tabel_laporan")
    suspend fun addLaporan(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("tabel_laporan")
    suspend fun voteLaporan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    // Mengubah status laporan dari halaman Admin
    @Headers("Content-Profile: mobile")
    @PATCH("tabel_laporan")
    suspend fun updateStatusLaporan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    // Menghapus laporan berdasarkan ID
    @Headers("Content-Profile: mobile")
    @DELETE("tabel_laporan")
    suspend fun hapusLaporan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Header("Prefer") prefer: String = "return=representation"
    ): Response<List<Laporan>>

    @Headers("Accept-Profile: mobile")
    @GET("tabel_vote")
    suspend fun getUserVotes(
        @Header("apikey") apiKey: String,
        @Query("nik") nikFilter: String,
        @Query("select") columns: String = "*"
    ): List<Vote>

    @Headers("Content-Profile: mobile")
    @POST("tabel_vote")
    suspend fun addVote(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>
}
