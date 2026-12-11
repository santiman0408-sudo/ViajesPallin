package com.example.clase04

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReservaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NOMBRE = "extra_nombre"
        const val EXTRA_DEPARTAMENTO = "extra_departamento"
        const val EXTRA_LATITUD = "extra_latitud"
        const val EXTRA_LONGITUD = "extra_longitud"
    }

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private lateinit var tilClienteNombre: TextInputLayout
    private lateinit var tilTelefono: TextInputLayout
    private lateinit var tilFechaViaje: TextInputLayout
    private lateinit var tilCantidadPersonas: TextInputLayout
    private lateinit var tilPuntoEncuentro: TextInputLayout

    private lateinit var edtClienteNombre: TextInputEditText
    private lateinit var edtTelefono: TextInputEditText
    private lateinit var edtFechaViaje: TextInputEditText
    private lateinit var edtCantidadPersonas: TextInputEditText
    private lateinit var edtPuntoEncuentro: TextInputEditText

    private lateinit var btnRegistrarReserva: MaterialButton
    private lateinit var btnCancelarReserva: MaterialButton

    private var nombreDestino: String = ""
    private var departamento: String = ""
    private var latitud: Double = 0.0
    private var longitud: Double = 0.0
    private var fechaSeleccionada: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reserva)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        inicializarVistas()
        recuperarDestino()
        configurarSelectorFecha()
        configurarBotones()
    }

    // --------------------------------------------------
    // INICIALIZAR COMPONENTES
    // --------------------------------------------------

    private fun inicializarVistas() {

        tilClienteNombre = findViewById(R.id.tilClienteNombre)
        tilTelefono = findViewById(R.id.tilTelefono)
        tilFechaViaje = findViewById(R.id.tilFechaViaje)
        tilCantidadPersonas = findViewById(R.id.tilCantidadPersonas)
        tilPuntoEncuentro = findViewById(R.id.tilPuntoEncuentro)

        edtClienteNombre = findViewById(R.id.edtClienteNombre)
        edtTelefono = findViewById(R.id.edtTelefono)
        edtFechaViaje = findViewById(R.id.edtFechaViaje)
        edtCantidadPersonas = findViewById(R.id.edtCantidadPersonas)
        edtPuntoEncuentro = findViewById(R.id.edtPuntoEncuentro)

        btnRegistrarReserva = findViewById(R.id.btnRegistrarReserva)
        btnCancelarReserva = findViewById(R.id.btnCancelarReserva)
    }

    // --------------------------------------------------
    // RECUPERAR DESTINO SELECCIONADO
    // --------------------------------------------------

    private fun recuperarDestino() {

        nombreDestino = intent.getStringExtra(EXTRA_NOMBRE)
            ?: intent.getStringExtra(DetalleDestinoActivity.EXTRA_NOMBRE)
                    ?: ""

        departamento = intent.getStringExtra(EXTRA_DEPARTAMENTO)
            ?: intent.getStringExtra(DetalleDestinoActivity.EXTRA_DEPARTAMENTO)
                    ?: ""

        latitud = intent.getDoubleExtra(
            EXTRA_LATITUD,
            intent.getDoubleExtra(
                DetalleDestinoActivity.EXTRA_LATITUD,
                0.0
            )
        )

        longitud = intent.getDoubleExtra(
            EXTRA_LONGITUD,
            intent.getDoubleExtra(
                DetalleDestinoActivity.EXTRA_LONGITUD,
                0.0
            )
        )

        findViewById<TextView>(R.id.txtDestinoReserva).text =
            if (nombreDestino.isNotBlank()) {
                nombreDestino
            } else {
                "Destino por seleccionar"
            }

        findViewById<TextView>(R.id.txtDepartamentoReserva).text =
            if (departamento.isNotBlank()) {
                "Departamento de $departamento"
            } else {
                "Perú"
            }
    }

    // --------------------------------------------------
    // SELECTOR DE FECHA
    // --------------------------------------------------

    private fun configurarSelectorFecha() {

        edtFechaViaje.setOnClickListener {
            abrirSelectorFecha()
        }
    }

    private fun abrirSelectorFecha() {

        val calendario = Calendar.getInstance()

        val selector = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->

                val fecha = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }

                val formatoVisible = SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale.getDefault()
                )

                val formatoBaseDatos = SimpleDateFormat(
                    "yyyy-MM-dd",
                    Locale.US
                )

                fechaSeleccionada = formatoBaseDatos.format(fecha.time)

                edtFechaViaje.setText(
                    formatoVisible.format(fecha.time)
                )

                tilFechaViaje.error = null
            },
            calendario.get(Calendar.YEAR),
            calendario.get(Calendar.MONTH),
            calendario.get(Calendar.DAY_OF_MONTH)
        )

        // Impedir seleccionar fechas anteriores al día actual.
        selector.datePicker.minDate = System.currentTimeMillis() - 1000

        selector.show()
    }

    // --------------------------------------------------
    // CONFIGURAR BOTONES
    // --------------------------------------------------

    private fun configurarBotones() {

        btnRegistrarReserva.setOnClickListener {
            registrarReserva()
        }

        btnCancelarReserva.setOnClickListener {
            finish()
        }
    }

    // --------------------------------------------------
    // VALIDAR FORMULARIO
    // --------------------------------------------------

    private fun validarFormulario(): Boolean {

        var valido = true

        val nombre = edtClienteNombre.text.toString().trim()
        val telefono = edtTelefono.text.toString().trim()
        val cantidadTexto = edtCantidadPersonas.text.toString().trim()
        val puntoEncuentro = edtPuntoEncuentro.text.toString().trim()

        // Validar nombre completo.
        if (nombre.isBlank()) {

            tilClienteNombre.error = "Ingresa el nombre completo"
            valido = false

        } else if (nombre.length < 5) {

            tilClienteNombre.error = "Ingresa un nombre válido"
            valido = false

        } else {

            tilClienteNombre.error = null
        }

        // Validar teléfono.
        if (telefono.isBlank()) {

            tilTelefono.error = "Ingresa tu número de teléfono"
            valido = false

        } else if (!telefono.matches(Regex("^[0-9]{7,15}$"))) {

            tilTelefono.error = "Ingresa un teléfono válido"
            valido = false

        } else {

            tilTelefono.error = null
        }

        // Validar fecha.
        if (fechaSeleccionada.isBlank()) {

            tilFechaViaje.error = "Selecciona la fecha del viaje"
            valido = false

        } else {

            tilFechaViaje.error = null
        }

        // Validar cantidad de personas.
        val cantidad = cantidadTexto.toIntOrNull()

        if (cantidad == null || cantidad !in 1..50) {

            tilCantidadPersonas.error =
                "Ingresa una cantidad entre 1 y 50"

            valido = false

        } else {

            tilCantidadPersonas.error = null
        }

        // Validar punto de encuentro.
        if (puntoEncuentro.isBlank()) {

            tilPuntoEncuentro.error =
                "Ingresa el punto de encuentro"

            valido = false

        } else if (puntoEncuentro.length < 4) {

            tilPuntoEncuentro.error =
                "Ingresa un punto de encuentro válido"

            valido = false

        } else {

            tilPuntoEncuentro.error = null
        }

        // Validar destino.
        if (nombreDestino.isBlank()) {

            Toast.makeText(
                this,
                "No se recibió el destino seleccionado.",
                Toast.LENGTH_LONG
            ).show()

            valido = false
        }

        return valido
    }

    // --------------------------------------------------
    // REGISTRAR RESERVA EN FIRESTORE
    // --------------------------------------------------

    private fun registrarReserva() {

        if (!validarFormulario()) {
            return
        }

        // Verificar que exista un usuario autenticado.
        val usuario = auth.currentUser

        if (usuario == null) {

            Toast.makeText(
                this,
                "Tu sesión ha expirado. Inicia sesión nuevamente.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val cantidad = edtCantidadPersonas.text
            .toString()
            .trim()
            .toIntOrNull()

        if (cantidad == null) {
            tilCantidadPersonas.error = "Cantidad no válida"
            return
        }

        // Crear una referencia única para el documento.
        val referencia = db.collection(
            Reserva.COLECCION_FIRESTORE
        ).document()

        // Construir el objeto de reserva.
        val reserva = Reserva(

            id = referencia.id,

            // UID del usuario autenticado.
            usuarioUid = usuario.uid,

            clienteNombre = edtClienteNombre.text
                .toString()
                .trim(),

            telefono = edtTelefono.text
                .toString()
                .trim(),

            destino = nombreDestino,

            departamento = departamento,

            latitud = latitud,

            longitud = longitud,

            fechaViaje = fechaSeleccionada,

            cantidadPersonas = cantidad,

            puntoEncuentro = edtPuntoEncuentro.text
                .toString()
                .trim(),

            estadoReserva = Reserva.ESTADO_PENDIENTE,

            fechaRegistro = System.currentTimeMillis()
        )

        // Evitar pulsaciones repetidas durante el registro.
        btnRegistrarReserva.isEnabled = false
        btnRegistrarReserva.text = "Registrando..."

        // Guardar documento en Firestore.
        referencia.set(reserva)

            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "¡Solicitud de reserva registrada correctamente!",
                    Toast.LENGTH_LONG
                ).show()

                finish()
            }

            .addOnFailureListener { error ->

                btnRegistrarReserva.isEnabled = true
                btnRegistrarReserva.text = "Registrar reserva"

                Toast.makeText(
                    this,
                    "No se pudo registrar la reserva: ${error.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}
