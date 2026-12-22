package com.example.zacky_3tic.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // GANTI dengan Project URL dan publishable key milik Supabase Anda.
    const val BASE_URL = "https://cwrjqdwpngmggtpopjri.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_P1DxN8kcSwu2hdoPnqh-aA_43LUzVhv"

    val service: CompostApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CompostApiService::class.java)
    }
}
