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

    // Cek apakah NIK sudah terdaftar sekaligus dipakai saat Login
    @Headers("Accept-Profile: mobile")
    @GET("tabel_user")
    suspend fun getUserByNik(
        @Header("apikey") apiKey: String,
        @Query("nik") nikFilter: String,
        @Query("select") columns: String = "*"
    ): List<User>

    // Daftarkan akun warga baru
    @Headers("Content-Profile: mobile")
    @POST("tabel_user")
    suspend fun registerUser(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>
}