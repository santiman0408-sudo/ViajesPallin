package com.example.clase04.data.remote

import com.google.gson.annotations.SerializedName

data class GeoapifyResponse(
    @SerializedName("features")
    val features: List<GeoapifyFeature> = emptyList()
)

data class GeoapifyFeature(
    @SerializedName("properties")
    val properties: GeoapifyProperties
)

data class GeoapifyProperties(
    @SerializedName("name")
    val name: String?,

    @SerializedName("formatted")
    val formatted: String?,

    @SerializedName("city")
    val city: String?,

    @SerializedName("country")
    val country: String?,

    @SerializedName("lat")
    val latitude: Double?,

    @SerializedName("lon")
    val longitude: Double?,

    @SerializedName("result_type")
    val resultType: String?
)
