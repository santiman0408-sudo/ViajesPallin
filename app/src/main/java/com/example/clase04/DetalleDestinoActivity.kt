package com.example.clase04

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DetalleDestinoActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NOMBRE = "extra_nombre"
        const val EXTRA_DEPARTAMENTO = "extra_departamento"
        const val EXTRA_DESCRIPCION = "extra_descripcion"
        const val EXTRA_DESCRIPCION_DETALLADA =
            "extra_descripcion_detallada"
        const val EXTRA_LATITUD = "extra_latitud"
        const val EXTRA_LONGITUD = "extra_longitud"
        const val EXTRA_ICONO = "extra_icono"
        const val EXTRA_IMAGEN_RES = "extra_imagen_res"
        const val EXTRA_ATRACTIVOS = "extra_atractivos"
        const val EXTRA_MEJOR_EPOCA = "extra_mejor_epoca"
        const val EXTRA_DURACION = "extra_duracion"
        const val EXTRA_RECOMENDACIONES = "extra_recomendaciones"
    }

    private lateinit var imgImagenDetalle: ImageView
    private lateinit var txtIcono: TextView
    private lateinit var txtNombre: TextView
    private lateinit var txtDepartamento: TextView
    private lateinit var txtDescripcion: TextView
    private lateinit var txtAtractivos: TextView
    private lateinit var txtMejorEpoca: TextView
    private lateinit var txtDuracion: TextView
    private lateinit var txtRecomendaciones: TextView

    private var latitud: Double = 0.0
    private var longitud: Double = 0.0

    private var nombreDestino: String = ""
    private var departamentoDestino: String = ""
    private var descripcionDestino: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_detalle_destino)

        inicializarVistas()
        cargarInformacionDestino()
        configurarBotones()
    }

    // =================================================
    // INICIALIZAR COMPONENTES
    // =================================================

    private fun inicializarVistas() {

        imgImagenDetalle =
            findViewById(R.id.imgImagenDetalle)

        txtIcono =
            findViewById(R.id.txtIconoDetalle)

        txtNombre =
            findViewById(R.id.txtNombreDetalle)

        txtDepartamento =
            findViewById(R.id.txtDepartamentoDetalle)

        txtDescripcion =
            findViewById(R.id.txtDescripcionDetalle)

        txtAtractivos =
            findViewById(R.id.txtAtractivosDetalle)

        txtMejorEpoca =
            findViewById(R.id.txtMejorEpocaDetalle)

        txtDuracion =
            findViewById(R.id.txtDuracionDetalle)

        txtRecomendaciones =
            findViewById(R.id.txtRecomendacionesDetalle)
    }

    // =================================================
    // CARGAR INFORMACIÓN DEL DESTINO
    // =================================================

    private fun cargarInformacionDestino() {

        nombreDestino =
            intent.getStringExtra(EXTRA_NOMBRE)
                ?: "Destino turístico"

        departamentoDestino =
            intent.getStringExtra(EXTRA_DEPARTAMENTO)
                ?: "Perú"

        descripcionDestino =
            intent.getStringExtra(EXTRA_DESCRIPCION_DETALLADA)
                ?: intent.getStringExtra(EXTRA_DESCRIPCION)
                        ?: "Información turística no disponible."

        latitud = intent.getDoubleExtra(
            EXTRA_LATITUD,
            0.0
        )

        longitud = intent.getDoubleExtra(
            EXTRA_LONGITUD,
            0.0
        )

        // Recuperar fotografía
        val imagenRes = intent.getIntExtra(
            EXTRA_IMAGEN_RES,
            0
        )

        if (imagenRes != 0) {
            imgImagenDetalle.setImageResource(imagenRes)
        } else {
            imgImagenDetalle.setImageResource(
                R.drawable.destino_cusco
            )
        }

        imgImagenDetalle.contentDescription =
            "Fotografía turística de $nombreDestino"

        // Recuperar listas
        val atractivos = intent.getStringArrayListExtra(
            EXTRA_ATRACTIVOS
        ) ?: arrayListOf()

        val mejorEpoca =
            intent.getStringExtra(EXTRA_MEJOR_EPOCA)
                ?: "Consultar disponibilidad"

        val duracion =
            intent.getStringExtra(EXTRA_DURACION)
                ?: "Por definir"

        val recomendaciones =
            intent.getStringArrayListExtra(
                EXTRA_RECOMENDACIONES
            ) ?: arrayListOf()

        // Mostrar información principal
        txtIcono.text = "DESTINO TURÍSTICO"
        txtNombre.text = nombreDestino

        txtDepartamento.text =
            "Departamento de $departamentoDestino"

        txtDescripcion.text = descripcionDestino

        // Mostrar atractivos
        txtAtractivos.text =
            if (atractivos.isNotEmpty()) {
                atractivos.joinToString("\n") {
                    "• $it"
                }
            } else {
                "Información de atractivos próximamente."
            }

        // Información del viajero
        txtMejorEpoca.text = mejorEpoca
        txtDuracion.text = duracion

        // Recomendaciones
        txtRecomendaciones.text =
            if (recomendaciones.isNotEmpty()) {
                recomendaciones.joinToString("\n") {
                    "• $it"
                }
            } else {
                "Consulta las recomendaciones antes de viajar."
            }
    }

    // =================================================
    // CONFIGURAR BOTONES
    // =================================================

    private fun configurarBotones() {

        val btnVolver = findViewById<Button>(
            R.id.btnVolverDetalle
        )

        val btnVerMapa = findViewById<Button>(
            R.id.btnVerMapaDetalle
        )

        val btnReservar = findViewById<Button>(
            R.id.btnReservarDetalle
        )

        // Volver al catálogo
        btnVolver.setOnClickListener {
            finish()
        }

        // Navegar al mapa
        btnVerMapa.setOnClickListener {

            if (latitud == 0.0 && longitud == 0.0) {

                Toast.makeText(
                    this,
                    "No hay coordenadas disponibles para este destino.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val intentMapa = Intent(
                this,
                MainActivity::class.java
            ).apply {

                putExtra(
                    MainActivity.EXTRA_MOSTRAR_MAPA,
                    true
                )

                putExtra(
                    MainActivity.EXTRA_DESTINO_NOMBRE,
                    nombreDestino
                )

                putExtra(
                    MainActivity.EXTRA_DESTINO_LATITUD,
                    latitud
                )

                putExtra(
                    MainActivity.EXTRA_DESTINO_LONGITUD,
                    longitud
                )

                putExtra(
                    MainActivity.EXTRA_DESTINO_DESCRIPCION,
                    descripcionDestino
                )

                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

            startActivity(intentMapa)
        }

        // Abrir formulario de reservas
        btnReservar.setOnClickListener {

            if (nombreDestino.isBlank()) {

                Toast.makeText(
                    this,
                    "No se pudo identificar el destino.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val intentReserva = Intent(
                this,
                ReservaActivity::class.java
            ).apply {

                putExtra(
                    ReservaActivity.EXTRA_NOMBRE,
                    nombreDestino
                )

                putExtra(
                    ReservaActivity.EXTRA_DEPARTAMENTO,
                    departamentoDestino
                )

                putExtra(
                    ReservaActivity.EXTRA_LATITUD,
                    latitud
                )

                putExtra(
                    ReservaActivity.EXTRA_LONGITUD,
                    longitud
                )
            }

            startActivity(intentReserva)
        }
    }
}
