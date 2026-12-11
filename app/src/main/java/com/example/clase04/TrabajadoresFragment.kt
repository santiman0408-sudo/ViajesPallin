package com.example.clase04

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class TrabajadoresFragment : Fragment() {

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private lateinit var uid: EditText
    private lateinit var nombre: EditText
    private lateinit var correo: EditText
    private lateinit var cargo: EditText
    private lateinit var fecha: EditText
    private lateinit var resultado: TextView
    private lateinit var botonGuardar: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val contexto = requireContext()

        val contenido = LinearLayout(contexto).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(24))
        }

        contenido.addView(TextView(contexto).apply {
            text = "Gestión de trabajadores"
            textSize = 24f
            setTextColor(Color.BLACK)
        })

        contenido.addView(TextView(contexto).apply {
            text = "Registra los datos laborales de los trabajadores."
            textSize = 15f
            setPadding(0, dp(8), 0, dp(16))
        })

        uid = crearCampo("UID de Firebase Authentication")
        nombre = crearCampo("Nombre completo")
        correo = crearCampo("Correo electrónico")
        cargo = crearCampo("Cargo")
        fecha = crearCampo("Fecha de contratación (AAAA-MM-DD)")

        contenido.addView(uid)
        contenido.addView(nombre)
        contenido.addView(correo)
        contenido.addView(cargo)
        contenido.addView(fecha)

        botonGuardar = Button(contexto).apply {
            text = "REGISTRAR TRABAJADOR"

            setOnClickListener {
                registrarTrabajador()
            }
        }

        contenido.addView(botonGuardar)

        contenido.addView(TextView(contexto).apply {
            text = "Trabajadores registrados"
            textSize = 20f
            setTextColor(Color.BLACK)
            setPadding(0, dp(24), 0, dp(10))
        })

        resultado = TextView(contexto).apply {
            textSize = 14f
        }

        contenido.addView(resultado)

        val scroll = ScrollView(contexto)
        scroll.addView(contenido)

        cargarTrabajadores()

        return scroll
    }

    private fun crearCampo(texto: String): EditText {
        return EditText(requireContext()).apply {
            hint = texto
            textSize = 15f
            setSingleLine(true)

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(58)
            ).apply {
                bottomMargin = dp(8)
            }
        }
    }

    private fun registrarTrabajador() {

        val usuarioActual = auth.currentUser

        if (usuarioActual == null) {
            mostrarMensaje("No hay una sesión activa.")
            return
        }

        val uidTexto = uid.text.toString().trim()
        val nombreTexto = nombre.text.toString().trim()
        val correoTexto = correo.text.toString().trim()
        val cargoTexto = cargo.text.toString().trim()
        val fechaTexto = fecha.text.toString().trim()

        if (
            uidTexto.isBlank() ||
            nombreTexto.length < 2 ||
            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(correoTexto)
                .matches() ||
            cargoTexto.isBlank() ||
            !fechaTexto.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))
        ) {
            mostrarMensaje("Completa correctamente todos los campos.")
            return
        }

        botonGuardar.isEnabled = false

        val datos = hashMapOf(
            "uid" to uidTexto,
            "nombre" to nombreTexto,
            "correo" to correoTexto,
            "cargo" to cargoTexto,
            "fechaContratacion" to fechaTexto,
            "estado" to "ACTIVO",
            "fechaRegistro" to FieldValue.serverTimestamp()
        )

        db.collection("trabajadores")
            .document(uidTexto)
            .set(datos)
            .addOnSuccessListener {

                if (!isAdded || view == null) {
                    return@addOnSuccessListener
                }

                botonGuardar.isEnabled = true

                mostrarMensaje("Datos del trabajador registrados.")

                uid.text.clear()
                nombre.text.clear()
                correo.text.clear()
                cargo.text.clear()
                fecha.text.clear()

                cargarTrabajadores()
            }
            .addOnFailureListener { error ->

                if (!isAdded || view == null) {
                    return@addOnFailureListener
                }

                botonGuardar.isEnabled = true

                mostrarMensaje(
                    "Error al registrar: ${error.localizedMessage}"
                )
            }
    }

    private fun cargarTrabajadores() {

        db.collection("trabajadores")
            .get()
            .addOnSuccessListener { documentos ->

                if (!isAdded || view == null || !::resultado.isInitialized) {
                    return@addOnSuccessListener
                }

                if (documentos.isEmpty) {
                    resultado.text =
                        "Todavía no hay trabajadores registrados."
                    return@addOnSuccessListener
                }

                // Agrupar documentos por UID de Firebase.
                val gruposPorUid = documentos.documents.groupBy { documento ->

                    documento.getString("uid")
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?: documento.id
                }

                // Contar documentos adicionales con UID repetido.
                val cantidadDuplicados = gruposPorUid.values.sumOf { grupo ->
                    (grupo.size - 1).coerceAtLeast(0)
                }

                // Seleccionar un documento por trabajador.
                val trabajadoresUnicos = gruposPorUid.map { (uidGrupo, grupo) ->

                    grupo.maxByOrNull { documento ->
                        calcularPuntajeDocumento(documento, uidGrupo)
                    }!!
                }.sortedBy { documento ->

                    documento.getString("nombre")
                        ?.lowercase(Locale.ROOT)
                        .orEmpty()
                }

                val texto = StringBuilder()

                texto.append("Total de trabajadores: ")
                    .append(trabajadoresUnicos.size)
                    .append("\n\n")

                if (cantidadDuplicados > 0) {
                    texto.append("ATENCIÓN: Se detectaron ")
                        .append(cantidadDuplicados)
                        .append(" documento(s) adicional(es) asociado(s) a UID repetidos.")
                        .append("\n")
                        .append("No se eliminó ningún dato de Firestore.")
                        .append("\n\n")
                }

                for (documento in trabajadoresUnicos) {

                    val uidTrabajador = documento.getString("uid")
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?: documento.id

                    val nombreTrabajador =
                        documento.getString("nombre") ?: "Sin nombre"

                    val correoTrabajador =
                        documento.getString("correo") ?: "Sin correo"

                    val cargoTrabajador =
                        documento.getString("cargo") ?: "Sin cargo"

                    val estadoTrabajador =
                        documento.getString("estado")
                            ?.uppercase(Locale.ROOT)
                            ?: "SIN ESTADO"

                    texto.append("Nombre: ")
                        .append(nombreTrabajador)
                        .append("\nCargo: ")
                        .append(cargoTrabajador)
                        .append("\nCorreo: ")
                        .append(correoTrabajador)
                        .append("\nEstado: ")
                        .append(estadoTrabajador)
                        .append("\nUID: ")
                        .append(uidTrabajador)
                        .append("\n")
                        .append("------------------------------")
                        .append("\n\n")
                }

                resultado.text = texto.toString()
            }
            .addOnFailureListener { error ->

                if (!isAdded || view == null || !::resultado.isInitialized) {
                    return@addOnFailureListener
                }

                resultado.text =
                    "No se pudieron cargar los trabajadores."

                mostrarMensaje(
                    error.localizedMessage ?: "Error de Firestore"
                )
            }
    }

    private fun calcularPuntajeDocumento(
        documento: DocumentSnapshot,
        uidGrupo: String
    ): Int {

        var puntaje = 0

        // Priorizar el documento cuyo ID coincida con el UID.
        if (documento.id == uidGrupo) {
            puntaje += 1000
        }

        // Priorizar documentos con información completa.
        val campos = listOf(
            "nombre",
            "correo",
            "cargo",
            "fechaContratacion",
            "estado"
        )

        for (campo in campos) {
            if (!documento.getString(campo).isNullOrBlank()) {
                puntaje += 10
            }
        }

        return puntaje
    }

    private fun mostrarMensaje(texto: String) {
        if (!isAdded) return

        Toast.makeText(
            requireContext(),
            texto,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }
}
