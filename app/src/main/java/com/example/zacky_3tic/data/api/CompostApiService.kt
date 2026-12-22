package com.example.zacky_3tic.data.api

import com.example.zacky_3tic.data.model.CompostCreateRequest
import com.example.zacky_3tic.data.model.CompostModel
import com.example.zacky_3tic.data.model.PerawatanCreateRequest
import com.example.zacky_3tic.data.model.PerawatanModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface CompostApiService {

    // --- COMPOST ENDPOINTS ---
    @Headers("Accept-Profile: mobile", "Content-Profile: mobile")
    @GET("compost")
    suspend fun getComposts(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<CompostModel>

    @Headers("Accept-Profile: mobile", "Content-Profile: mobile")
    @POST("compost")
    suspend fun addCompost(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Body body: CompostCreateRequest
    ): Response<Unit>

    @Headers("Accept-Profile: mobile", "Content-Profile: mobile")
    @PATCH("compost")
    suspend fun editCompost(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("nama_kompos") namaFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Accept-Profile: mobile", "Content-Profile: mobile")
    @DELETE("compost")
    suspend fun deleteCompost(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("nama_kompos") namaFilter: String
    ): Response<Unit>

    // --- PERAWATAN ENDPOINTS ---
    @Headers("Accept-Profile: mobile", "Content-Profile: mobile")
    @GET("perawatan")
    suspend fun getPerawatan(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("select") columns: String = "*",
        @Query("compost_id") compostIdFilter: String,
        @Query("order") order: String = "id.desc"
    ): List<PerawatanModel>

    @Headers("Accept-Profile: mobile", "Content-Profile: mobile")
    @POST("perawatan")
    suspend fun addPerawatan(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Body body: PerawatanCreateRequest
    ): Response<Unit>

    @Headers("Accept-Profile: mobile", "Content-Profile: mobile")
    @DELETE("perawatan")
    suspend fun deletePerawatan(
        @Header("apikey") apiKey: String,
        @Header("Authorization") auth: String,
        @Query("catatan") catatanFilter: String
    ): Response<Unit>
}
