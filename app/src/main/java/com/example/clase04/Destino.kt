package com.example.clase04

import androidx.annotation.DrawableRes

data class Destino(

    // Información básica
    val nombre: String,
    val departamento: String,
    val descripcion: String,

    // Coordenadas geográficas
    val latitud: Double,
    val longitud: Double,

    // Icono del destino
    val icono: String,

    // Fotografía almacenada en res/drawable
    @DrawableRes
    val imagenRes: Int = 0,

    // Información ampliada
    val descripcionDetallada: String = descripcion,
    val atractivos: List<String> = emptyList(),
    val mejorEpoca: String = "Consultar disponibilidad",
    val duracionRecomendada: String = "Por definir",
    val recomendaciones: List<String> = emptyList()
)
