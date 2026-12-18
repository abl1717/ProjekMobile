
package com.example.abil.data.api

import com.example.abil.data.model.Informasi
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface InformasiApiService {

    @Headers("Accept-Profile: mobile")
    @GET("tabel_informasi")
    suspend fun getInformasi(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<Informasi>

    @Headers(
        "Content-Profile: mobile",
        "Prefer: return=minimal"
    )
    @POST("tabel_informasi")
    suspend fun tambahInformasi(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers(
        "Content-Profile: mobile",
        "Prefer: return=minimal"
    )
    @PATCH("tabel_informasi")
    suspend fun ubahInformasi(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers(
        "Content-Profile: mobile",
        "Prefer: return=representation"
    )
    @DELETE("tabel_informasi")
    suspend fun hapusInformasi(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<List<Informasi>>
}
