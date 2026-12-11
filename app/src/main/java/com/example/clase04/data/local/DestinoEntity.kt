package com.example.clase04.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.clase04.data.repository.DestinoTuristico

@Entity(tableName = "destinos_turisticos")
data class DestinoEntity(

    @PrimaryKey
    val id: String,

    val nombre: String,
    val direccion: String,
    val ciudad: String,
    val pais: String,
    val latitud: Double,
    val longitud: Double,
    val tipoResultado: String
)

// Convierte un resultado de Geoapify en una entidad Room.
fun DestinoTuristico.toEntity(): DestinoEntity {

    val identificador = listOf(
        nombre.trim().lowercase(),
        latitud.toString(),
        longitud.toString()
    ).joinToString("|")

    return DestinoEntity(
        id = identificador,
        nombre = nombre,
        direccion = direccion,
        ciudad = ciudad,
        pais = pais,
        latitud = latitud,
        longitud = longitud,
        tipoResultado = tipoResultado
    )
}

// Convierte una entidad Room en un destino de la aplicación.
fun DestinoEntity.toDestinoTuristico(): DestinoTuristico {

    return DestinoTuristico(
        nombre = nombre,
        direccion = direccion,
        ciudad = ciudad,
        pais = pais,
        latitud = latitud,
        longitud = longitud,
        tipoResultado = tipoResultado
    )
}
