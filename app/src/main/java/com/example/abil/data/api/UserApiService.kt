
package com.example.abil.data.api

import com.example.abil.data.model.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface UserApiService {

    // Model sederhana untuk menyimpan identitas pelapor.
    // Data yang diambil hanya NIK dan nama, tanpa password.
    data class Pelapor(
        val nik: String,
        val nama: String
    )

    // Mencari data pengguna berdasarkan NIK untuk proses login.
    @Headers("Accept-Profile: mobile")
    @GET("tabel_user")
    suspend fun getUserByNik(
        @Header("apikey") apiKey: String,
        @Query("nik") nikFilter: String,
        @Query("select") columns: String = "*"
    ): List<User>

    // Mengambil daftar warga untuk mencocokkan NIK dengan nama pelapor.
    @Headers("Accept-Profile: mobile")
    @GET("tabel_user")
    suspend fun getAllWarga(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "nik,nama",
        @Query("role") roleFilter: String = "eq.Warga"
    ): List<Pelapor>

    // Mengirim data pendaftaran pengguna baru ke Supabase.
    @Headers("Content-Profile: mobile")
    @POST("tabel_user")
    suspend fun registerUser(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>
}
