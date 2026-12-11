package com.example.clase04

import android.os.Bundle
import android.text.InputFilter
import android.view.Gravity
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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class ContactosEmpresaFragment : Fragment() {

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private lateinit var nombre: EditText
    private lateinit var correo: EditText
    private lateinit var telefono: EditText
    private lateinit var asunto: EditText
    private lateinit var mensaje: EditText
    private lateinit var botonEnviar: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val contexto = requireContext()

        // Contenedor principal.
        val contenido = LinearLayout(contexto).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                dp(20),
                dp(20),
                dp(20),
                dp(24)
            )
        }

        // Título.
        val titulo = TextView(contexto).apply {
            text = "Contactos de la empresa"
            textSize = 24f
            setTextColor(android.graphics.Color.BLACK)
        }

        contenido.addView(titulo)

        // Descripción.
        val descripcion = TextView(contexto).apply {
            text = "Envíanos tus consultas, sugerencias o solicitudes. " +
                    "Nuestro equipo se pondrá en contacto contigo."
            textSize = 15f
            setPadding(0, dp(8), 0, dp(16))
        }

        contenido.addView(descripcion)

        // Campos del formulario.
        nombre = crearCampo(
            texto = "Nombre completo",
            maxLength = 100
        )

        correo = crearCampo(
            texto = "Correo electrónico",
            maxLength = 150
        )

        telefono = crearCampo(
            texto = "Teléfono",
            maxLength = 25
        )

        asunto = crearCampo(
            texto = "Asunto",
            maxLength = 80
        )

        mensaje = crearCampo(
            texto = "Escribe tu mensaje",
            multilinea = true,
            maxLength = 2000
        )

        contenido.addView(nombre)
        contenido.addView(correo)
        contenido.addView(telefono)
        contenido.addView(asunto)
        contenido.addView(mensaje)

        // Botón para enviar la consulta.
        botonEnviar = Button(contexto).apply {
            text = "Enviar consulta"

            setOnClickListener {
                enviarContacto()
            }
        }

        contenido.addView(
            botonEnviar,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(16)
            }
        )

        // Desplazamiento vertical.
        val scroll = ScrollView(contexto)
        scroll.addView(contenido)

        // Cargar los datos del usuario autenticado.
        cargarDatosUsuario()

        return scroll
    }

    // ==========================================
    // 1. CREAR CAMPOS DEL FORMULARIO
    // ==========================================

    private fun crearCampo(
        texto: String,
        multilinea: Boolean = false,
        maxLength: Int
    ): EditText {

        return EditText(requireContext()).apply {

            hint = texto
            textSize = 15f
            setSingleLine(!multilinea)

            // Limitar la cantidad máxima de caracteres.
            filters = arrayOf(
                InputFilter.LengthFilter(maxLength)
            )

            if (multilinea) {
                minLines = 4
                gravity = Gravity.TOP
            }

            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                if (multilinea) dp(130) else dp(58)
            ).apply {
                bottomMargin = dp(10)
            }
        }
    }

    // ==========================================
    // 2. CARGAR DATOS DEL USUARIO
    // ==========================================

    private fun cargarDatosUsuario() {

        val usuario = auth.currentUser ?: return

        db.collection("usuarios")
            .document(usuario.uid)
            .get()
            .addOnSuccessListener { documento ->

                if (!isAdded || view == null) {
                    return@addOnSuccessListener
                }

                if (!documento.exists()) {
                    mostrarMensaje(
                        "No se encontró tu perfil de usuario."
                    )
                    return@addOnSuccessListener
                }

                // Recuperar el nombre desde Firestore.
                nombre.setText(
                    documento.getString("nombre") ?: ""
                )

                // Recuperar el correo desde Firebase Authentication.
                correo.setText(
                    usuario.email
                        ?: documento.getString("correo")
                        ?: ""
                )
            }
            .addOnFailureListener { error ->

                if (!isAdded || view == null) {
                    return@addOnFailureListener
                }

                mostrarMensaje(
                    "No se pudieron cargar tus datos: " +
                            "${error.localizedMessage}"
                )
            }
    }

    // ==========================================
    // 3. ENVIAR CONSULTA A FIRESTORE
    // ==========================================

    private fun enviarContacto() {

        val usuario = auth.currentUser

        // Verificar autenticación.
        if (usuario == null) {
            mostrarMensaje("Debes iniciar sesión.")
            return
        }

        // Obtener valores del formulario.
        val nombreTexto = nombre.text.toString().trim()
        val correoTexto = correo.text.toString().trim()
        val telefonoTexto = telefono.text.toString().trim()
        val asuntoTexto = asunto.text.toString().trim()
        val mensajeTexto = mensaje.text.toString().trim()

        // --------------------------------------
        // VALIDACIÓN DEL NOMBRE
        // --------------------------------------

        if (nombreTexto.length !in 2..100) {
            nombre.error =
                "El nombre debe tener entre 2 y 100 caracteres"
            nombre.requestFocus()
            return
        }

        // --------------------------------------
        // VALIDACIÓN DEL CORREO
        // --------------------------------------

        if (
            correoTexto.length !in 5..150 ||
            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(correoTexto)
                .matches()
        ) {
            correo.error =
                "Ingresa un correo electrónico válido"
            correo.requestFocus()
            return
        }

        // --------------------------------------
        // VALIDACIÓN DEL TELÉFONO
        // --------------------------------------

        if (telefonoTexto.length > 25) {
            telefono.error =
                "El teléfono no puede superar 25 caracteres"
            telefono.requestFocus()
            return
        }

        // --------------------------------------
        // VALIDACIÓN DEL ASUNTO
        // --------------------------------------

        if (
            asuntoTexto.isBlank() ||
            asuntoTexto.length > 80
        ) {
            asunto.error =
                "Ingresa un asunto de máximo 80 caracteres"
            asunto.requestFocus()
            return
        }

        // --------------------------------------
        // VALIDACIÓN DEL MENSAJE
        // --------------------------------------

        if (mensajeTexto.length !in 5..2000) {
            mensaje.error =
                "El mensaje debe tener entre 5 y 2000 caracteres"
            mensaje.requestFocus()
            return
        }

        // Evitar múltiples envíos simultáneos.
        botonEnviar.isEnabled = false

        // --------------------------------------
        // CONSTRUIR DOCUMENTO DE FIRESTORE
        // --------------------------------------

        val datos = hashMapOf<String, Any>(
            "usuarioUid" to usuario.uid,
            "nombre" to nombreTexto,
            "correo" to correoTexto,
            "telefono" to telefonoTexto,
            "asunto" to asuntoTexto,
            "mensaje" to mensajeTexto,
            "estado" to "PENDIENTE",
            "fechaRegistro" to FieldValue.serverTimestamp()
        )

        // --------------------------------------
        // GUARDAR CONSULTA
        // --------------------------------------

        db.collection("contactos_empresa")
            .add(datos)
            .addOnSuccessListener {

                if (!isAdded || view == null) {
                    return@addOnSuccessListener
                }

                mostrarMensaje(
                    "Tu consulta se envió correctamente."
                )

                // Limpiar los campos que debe completar nuevamente.
                telefono.text.clear()
                asunto.text.clear()
                mensaje.text.clear()

                botonEnviar.isEnabled = true
            }
            .addOnFailureListener { error ->

                if (!isAdded || view == null) {
                    return@addOnFailureListener
                }

                botonEnviar.isEnabled = true

                mostrarMensaje(
                    "No se pudo enviar la consulta: " +
                            "${error.localizedMessage}"
                )
            }
    }

    // ==========================================
    // 4. MENSAJES AL USUARIO
    // ==========================================

    private fun mostrarMensaje(texto: String) {

        if (!isAdded) return

        Toast.makeText(
            requireContext(),
            texto,
            Toast.LENGTH_LONG
        ).show()
    }

    // ==========================================
    // 5. CONVERSIÓN DE DP
    // ==========================================

    private fun dp(valor: Int): Int {
        return (
                valor * resources.displayMetrics.density
                ).toInt()
    }
}
