package com.example.clase04

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReservaDetalleActivity : AppCompatActivity() {

    companion object {

        private const val TAG = "ReservaDetalleActivity"

        const val EXTRA_ID = "reserva_id"
        const val EXTRA_USUARIO_UID = "reserva_usuario_uid"
        const val EXTRA_CLIENTE = "reserva_cliente"
        const val EXTRA_TELEFONO = "reserva_telefono"
        const val EXTRA_DESTINO = "reserva_destino"
        const val EXTRA_DEPARTAMENTO = "reserva_departamento"
        const val EXTRA_LATITUD = "reserva_latitud"
        const val EXTRA_LONGITUD = "reserva_longitud"
        const val EXTRA_FECHA_VIAJE = "reserva_fecha_viaje"
        const val EXTRA_CANTIDAD = "reserva_cantidad"
        const val EXTRA_PUNTO_ENCUENTRO = "reserva_punto_encuentro"
        const val EXTRA_ESTADO = "reserva_estado"
        const val EXTRA_FECHA_REGISTRO = "reserva_fecha_registro"
    }

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var txtCodigoReserva: TextView
    private lateinit var txtEstadoDetalle: TextView
    private lateinit var txtClienteDetalle: TextView
    private lateinit var txtTelefonoDetalle: TextView
    private lateinit var txtDestinoDetalle: TextView
    private lateinit var txtDepartamentoDetalle: TextView
    private lateinit var txtFechaViajeDetalle: TextView
    private lateinit var txtCantidadDetalle: TextView
    private lateinit var txtPuntoEncuentroDetalle: TextView
    private lateinit var txtCoordenadasDetalle: TextView
    private lateinit var txtFechaRegistroDetalle: TextView

    private lateinit var btnVolverDetalleReserva: MaterialButton
    private lateinit var btnVerPuntoEncuentro: MaterialButton

    private var reservaId: String = ""
    private var latitudReserva: Double = 0.0
    private var longitudReserva: Double = 0.0
    private var destinoReserva: String = ""
    private var puntoEncuentroReserva: String = ""

    private var estadoReservaActual: String =
        Reserva.ESTADO_PENDIENTE

    private var rolUsuarioActual: String = ""

    private var esAdministrador: Boolean = false


    // =================================================
    // CICLO DE VIDA
    // =================================================

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_detalle_reserva)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        inicializarVistas()

        configurarBotonVolver()

        mostrarDatosReserva()

        configurarBotonMapa()

        verificarRolUsuario()
    }


    // =================================================
    // INICIALIZAR COMPONENTES
    // =================================================

    private fun inicializarVistas() {

        txtCodigoReserva =
            findViewById(R.id.txtCodigoReserva)

        txtEstadoDetalle =
            findViewById(R.id.txtEstadoDetalle)

        txtClienteDetalle =
            findViewById(R.id.txtClienteDetalle)

        txtTelefonoDetalle =
            findViewById(R.id.txtTelefonoDetalle)

        txtDestinoDetalle =
            findViewById(R.id.txtDestinoDetalle)

        txtDepartamentoDetalle =
            findViewById(R.id.txtDepartamentoDetalle)

        txtFechaViajeDetalle =
            findViewById(R.id.txtFechaViajeDetalle)

        txtCantidadDetalle =
            findViewById(R.id.txtCantidadDetalle)

        txtPuntoEncuentroDetalle =
            findViewById(R.id.txtPuntoEncuentroDetalle)

        txtCoordenadasDetalle =
            findViewById(R.id.txtCoordenadasDetalle)

        txtFechaRegistroDetalle =
            findViewById(R.id.txtFechaRegistroDetalle)

        btnVolverDetalleReserva =
            findViewById(R.id.btnVolverDetalleReserva)

        btnVerPuntoEncuentro =
            findViewById(R.id.btnVerPuntoEncuentro)
    }


    // =================================================
    // MOSTRAR DATOS DE LA RESERVA
    // =================================================

    private fun mostrarDatosReserva() {

        val id = intent.getStringExtra(EXTRA_ID)

        val cliente =
            intent.getStringExtra(EXTRA_CLIENTE)

        val telefono =
            intent.getStringExtra(EXTRA_TELEFONO)

        val destino =
            intent.getStringExtra(EXTRA_DESTINO)

        val departamento =
            intent.getStringExtra(EXTRA_DEPARTAMENTO)

        val fechaViaje =
            intent.getStringExtra(EXTRA_FECHA_VIAJE)

        val puntoEncuentro =
            intent.getStringExtra(EXTRA_PUNTO_ENCUENTRO)

        val estado =
            intent.getStringExtra(EXTRA_ESTADO)

        val cantidad =
            intent.getIntExtra(EXTRA_CANTIDAD, 1)

        latitudReserva =
            intent.getDoubleExtra(EXTRA_LATITUD, 0.0)

        longitudReserva =
            intent.getDoubleExtra(EXTRA_LONGITUD, 0.0)

        destinoReserva = destino ?: ""

        puntoEncuentroReserva = puntoEncuentro ?: ""

        reservaId = id ?: ""

        val fechaRegistro =
            intent.getLongExtra(EXTRA_FECHA_REGISTRO, 0L)

        if (reservaId.isBlank()) {

            Toast.makeText(
                this,
                "No se recibió la información de la reserva.",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        txtCodigoReserva.text = reservaId

        txtClienteDetalle.text =
            cliente?.takeIf { it.isNotBlank() }
                ?: "No especificado"

        txtTelefonoDetalle.text =
            telefono?.takeIf { it.isNotBlank() }
                ?: "No especificado"

        txtDestinoDetalle.text =
            destino?.takeIf { it.isNotBlank() }
                ?: "No especificado"

        txtDepartamentoDetalle.text =
            departamento?.takeIf { it.isNotBlank() }
                ?: "No especificado"

        txtFechaViajeDetalle.text =
            formatearFechaViaje(fechaViaje)

        txtCantidadDetalle.text =
            "$cantidad ${if (cantidad == 1) "persona" else "personas"}"

        txtPuntoEncuentroDetalle.text =
            puntoEncuentro?.takeIf { it.isNotBlank() }
                ?: "No especificado"

        txtCoordenadasDetalle.text =
            "Latitud: $latitudReserva\nLongitud: $longitudReserva"

        txtFechaRegistroDetalle.text =
            formatearFechaRegistro(fechaRegistro)

        estadoReservaActual =
            estado?.uppercase(Locale.ROOT)
                ?: Reserva.ESTADO_PENDIENTE

        mostrarEstadoActual()
    }


    // =================================================
    // VERIFICAR ROL DEL USUARIO
    // =================================================

    private fun verificarRolUsuario() {

        val usuario = auth.currentUser

        if (usuario == null) {

            esAdministrador = false

            configurarPermisosEstado()

            return
        }

        db.collection("usuarios")
            .document(usuario.uid)
            .get()

            .addOnSuccessListener { documento ->

                if (isFinishing || isDestroyed) {
                    return@addOnSuccessListener
                }

                if (!documento.exists()) {

                    esAdministrador = false

                    configurarPermisosEstado()

                    return@addOnSuccessListener
                }

                rolUsuarioActual =
                    documento.getString("rol") ?: ""

                esAdministrador =
                    rolUsuarioActual == "admin"

                configurarPermisosEstado()

                Log.d(
                    TAG,
                    "Rol verificado: $rolUsuarioActual"
                )
            }

            .addOnFailureListener { error ->

                esAdministrador = false

                configurarPermisosEstado()

                Log.e(
                    TAG,
                    "Error al verificar el rol del usuario.",
                    error
                )

                Toast.makeText(
                    this,
                    "No se pudieron verificar tus permisos.",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }


    // =================================================
    // CONFIGURAR PERMISOS DEL ESTADO
    // =================================================

    private fun configurarPermisosEstado() {

        if (esAdministrador) {

            txtEstadoDetalle.isClickable = true

            txtEstadoDetalle.isFocusable = true

            txtEstadoDetalle.contentDescription =
                "Estado actual: $estadoReservaActual. " +
                        "Pulsa para modificar la reserva."

            txtEstadoDetalle.setOnClickListener {

                mostrarDialogoCambiarEstado()
            }

        } else {

            txtEstadoDetalle.isClickable = false

            txtEstadoDetalle.isFocusable = false

            txtEstadoDetalle.setOnClickListener(null)

            txtEstadoDetalle.contentDescription =
                "Estado de la reserva: $estadoReservaActual"
        }
    }


    // =================================================
    // MOSTRAR ESTADO ACTUAL
    // =================================================

    private fun mostrarEstadoActual() {

        txtEstadoDetalle.text =
            estadoReservaActual

        configurarColorEstado(
            estadoReservaActual
        )

        if (esAdministrador) {
            configurarPermisosEstado()
        }
    }


    // =================================================
    // SELECTOR DE ESTADO
    // SOLO ADMINISTRADOR
    // =================================================

    private fun mostrarDialogoCambiarEstado() {

        if (!esAdministrador) {

            mostrarMensaje(
                "No tienes permisos para modificar esta reserva."
            )

            return
        }

        val estados = arrayOf(
            Reserva.ESTADO_PENDIENTE,
            Reserva.ESTADO_CONFIRMADO,
            Reserva.ESTADO_FINALIZADO
        )

        val posicionActual =
            estados.indexOf(estadoReservaActual)

        var estadoSeleccionado =
            if (posicionActual >= 0) posicionActual else 0

        AlertDialog.Builder(this)

            .setTitle(
                "Cambiar estado: $destinoReserva"
            )

            .setSingleChoiceItems(
                estados,
                estadoSeleccionado
            ) { _, posicion ->

                estadoSeleccionado = posicion
            }

            .setPositiveButton("Guardar") { _, _ ->

                val nuevoEstado =
                    estados[estadoSeleccionado]

                if (nuevoEstado == estadoReservaActual) {

                    mostrarMensaje(
                        "La reserva ya tiene ese estado."
                    )

                } else {

                    actualizarEstadoFirestore(
                        nuevoEstado
                    )
                }
            }

            .setNegativeButton(
                "Cancelar",
                null
            )

            .show()
    }


    // =================================================
    // ACTUALIZAR ESTADO EN FIRESTORE
    // =================================================

    private fun actualizarEstadoFirestore(
        nuevoEstado: String
    ) {

        if (!esAdministrador) {

            mostrarMensaje(
                "Operación no autorizada."
            )

            return
        }

        val estadosPermitidos = listOf(
            Reserva.ESTADO_PENDIENTE,
            Reserva.ESTADO_CONFIRMADO,
            Reserva.ESTADO_FINALIZADO
        )

        if (nuevoEstado !in estadosPermitidos) {

            mostrarMensaje(
                "El estado seleccionado no es válido."
            )

            return
        }

        if (reservaId.isBlank()) {

            mostrarMensaje(
                "No se encontró el identificador de la reserva."
            )

            return
        }

        db.collection(Reserva.COLECCION_FIRESTORE)
            .document(reservaId)
            .update(
                "estadoReserva",
                nuevoEstado
            )

            .addOnSuccessListener {

                if (isFinishing || isDestroyed) {
                    return@addOnSuccessListener
                }

                estadoReservaActual = nuevoEstado

                mostrarEstadoActual()

                mostrarMensaje(
                    "Reserva actualizada a $nuevoEstado."
                )

                Log.d(
                    TAG,
                    "Estado de la reserva $reservaId actualizado: $nuevoEstado"
                )
            }

            .addOnFailureListener { error ->

                if (isFinishing || isDestroyed) {
                    return@addOnFailureListener
                }

                Log.e(
                    TAG,
                    "Error al actualizar la reserva.",
                    error
                )

                mostrarMensaje(
                    obtenerMensajeError(error)
                )
            }
    }


    // =================================================
    // FORMATEAR FECHA DEL VIAJE
    // =================================================

    private fun formatearFechaViaje(
        fecha: String?
    ): String {

        if (fecha.isNullOrBlank()) {
            return "No especificada"
        }

        return try {

            val formatoOriginal = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            )

            formatoOriginal.isLenient = false

            val formatoVisible = SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.getDefault()
            )

            val fechaConvertida =
                formatoOriginal.parse(fecha)

            fechaConvertida?.let {
                formatoVisible.format(it)
            } ?: fecha

        } catch (error: Exception) {

            fecha
        }
    }


    // =================================================
    // FORMATEAR FECHA DE REGISTRO
    // =================================================

    private fun formatearFechaRegistro(
        fecha: Long
    ): String {

        if (fecha <= 0L) {
            return "No disponible"
        }

        return try {

            val formato = SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
            )

            formato.format(Date(fecha))

        } catch (error: Exception) {

            "No disponible"
        }
    }


    // =================================================
    // COLOR DEL ESTADO
    // =================================================

    private fun configurarColorEstado(
        estado: String
    ) {

        val color = when (
            estado.uppercase(Locale.ROOT)
        ) {

            Reserva.ESTADO_PENDIENTE ->
                android.R.color.holo_orange_dark

            Reserva.ESTADO_CONFIRMADO ->
                android.R.color.holo_green_dark

            Reserva.ESTADO_FINALIZADO ->
                android.R.color.holo_blue_dark

            else ->
                android.R.color.darker_gray
        }

        txtEstadoDetalle.setTextColor(
            getColor(color)
        )
    }


    // =================================================
    // BOTÓN VOLVER
    // =================================================

    private fun configurarBotonVolver() {

        btnVolverDetalleReserva.setOnClickListener {
            finish()
        }
    }


    // =================================================
    // BOTÓN VER PUNTO DE ENCUENTRO EN EL MAPA
    // =================================================

    private fun configurarBotonMapa() {

        btnVerPuntoEncuentro.setOnClickListener {

            val coordenadasValidas =
                latitudReserva in -90.0..90.0 &&
                        longitudReserva in -180.0..180.0 &&
                        (latitudReserva != 0.0 ||
                                longitudReserva != 0.0)

            if (!coordenadasValidas) {

                Toast.makeText(
                    this,
                    "La reserva no contiene coordenadas geográficas válidas.",
                    Toast.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }

            val descripcionMapa =
                "Punto de encuentro: $puntoEncuentroReserva"

            val intentMapa = Intent(
                this,
                MainActivity::class.java
            ).apply {

                flags =
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP

                putExtra(
                    MainActivity.EXTRA_MOSTRAR_MAPA,
                    true
                )

                putExtra(
                    MainActivity.EXTRA_DESTINO_NOMBRE,
                    destinoReserva
                )

                putExtra(
                    MainActivity.EXTRA_DESTINO_LATITUD,
                    latitudReserva
                )

                putExtra(
                    MainActivity.EXTRA_DESTINO_LONGITUD,
                    longitudReserva
                )

                putExtra(
                    MainActivity.EXTRA_DESTINO_DESCRIPCION,
                    descripcionMapa
                )
            }

            startActivity(intentMapa)
        }
    }


    // =================================================
    // MOSTRAR MENSAJE
    // =================================================

    private fun mostrarMensaje(
        mensaje: String
    ) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }


    // =================================================
    // MENSAJES DE ERROR
    // =================================================

    private fun obtenerMensajeError(
        error: Exception
    ): String {

        return when (
            (error as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
        ) {

            com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "No tienes permisos para actualizar esta reserva."

            com.google.firebase.firestore.FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                "Tu sesión ha expirado. Inicia sesión nuevamente."

            else ->
                "No se pudo actualizar la reserva. Inténtalo nuevamente."
        }
    }
}