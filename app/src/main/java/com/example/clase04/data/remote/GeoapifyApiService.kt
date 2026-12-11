package com.example.clase04.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface GeoapifyApiService {

    @GET("v1/geocode/search")
    suspend fun buscarDestinos(
        @Query("text") texto: String,
        @Query("apiKey") apiKey: String
    ): GeoapifyResponse
}
