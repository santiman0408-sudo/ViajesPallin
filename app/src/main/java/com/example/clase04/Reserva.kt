package com.example.clase04

data class Reserva(
    val id: String = "",
    val usuarioUid: String = "",
    val clienteNombre: String = "",
    val telefono: String = "",
    val destino: String = "",
    val departamento: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val fechaViaje: String = "",
    val cantidadPersonas: Int = 1,
    val puntoEncuentro: String = "",
    val estadoReserva: String = ESTADO_PENDIENTE,
    val fechaRegistro: Long = 0L
) {
    companion object {
        const val ESTADO_PENDIENTE = "PENDIENTE"
        const val ESTADO_CONFIRMADO = "CONFIRMADO"
        const val ESTADO_FINALIZADO = "FINALIZADO"
        const val COLECCION_FIRESTORE = "reservas"
    }
}