package com.example.abil.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val BASE_URL = "https://stmiipmgteyjpyruyxal.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_7ziz08uFp-L5vc0RvK1JYw_MreKwFgy"

    val service: LaporanApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LaporanApiService::class.java)
    }

    val userService: UserApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UserApiService::class.java)
    }
    val informasiService: InformasiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(InformasiApiService::class.java)
    }
}
