package com.example.clase04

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
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class SalariosFragment : Fragment() {

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private lateinit var contenido: LinearLayout
    private lateinit var resultado: TextView

    private var rolUsuario: String? = null

    private lateinit var uidTrabajador: EditText
    private lateinit var monto: EditText
    private lateinit var periodo: EditText
    private lateinit var detalle: EditText
    private lateinit var botonGuardar: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        contenido = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(24))
        }

        contenido.addView(
            TextView(requireContext()).apply {
                text = "Salarios y planilla"
                textSize = 24f
                setTextColor(android.graphics.Color.BLACK)
            }
        )

        resultado = TextView(requireContext()).apply {
            text = "Verificando permisos..."
            textSize = 15f
            setPadding(0, dp(16), 0, dp(16))
        }

        contenido.addView(resultado)

        val scroll = ScrollView(requireContext())
        scroll.addView(contenido)

        cargarRolYMostrarPantalla()

        return scroll
    }

    /**
     * Verifica el perfil del usuario autenticado.
     * No concede permisos si el documento no existe
     * o si el rol no está definido correctamente.
     */
    private fun cargarRolYMostrarPantalla() {

        val usuario = auth.currentUser

        if (usuario == null) {
            mostrarMensaje("Debes iniciar sesión.")
            return
        }

        db.collection("usuarios")
            .document(usuario.uid)
            .get()
            .addOnSuccessListener { documento ->

                if (!isAdded || view == null) return@addOnSuccessListener

                if (!documento.exists()) {
                    resultado.text = "No existe un perfil registrado."
                    mostrarMensaje(
                        "No se encontró tu perfil de usuario."
                    )
                    return@addOnSuccessListener
                }

                val uidFirestore = documento.getString("uid")
                val rol = documento.getString("rol")

                if (uidFirestore != usuario.uid) {
                    resultado.text = "Perfil no válido."
                    mostrarMensaje(
                        "El UID del perfil no coincide con tu cuenta."
                    )
                    return@addOnSuccessListener
                }

                if (rol !in listOf("admin", "trabajador", "cliente")) {
                    resultado.text = "Rol no válido."
                    mostrarMensaje(
                        "Tu cuenta no tiene un rol autorizado."
                    )
                    return@addOnSuccessListener
                }

                rolUsuario = rol

                when (rolUsuario) {

                    "admin" -> {
                        mostrarFormularioAdministrador()
                    }

                    "trabajador" -> {
                        cargarMisPagos()
                    }

                    "cliente" -> {
                        resultado.text =
                            "No tienes permisos para consultar esta sección."
                    }

                    else -> {
                        resultado.text = "Acceso no autorizado."
                    }
                }
            }
            .addOnFailureListener { error ->

                if (!isAdded || view == null) return@addOnFailureListener

                resultado.text = "No se pudo verificar tu perfil."

                mostrarMensaje(
                    "Error al verificar el rol: " +
                            (error.localizedMessage ?: "Error desconocido")
                )
            }
    }

    /**
     * Formulario disponible exclusivamente para administradores.
     */
    private fun mostrarFormularioAdministrador() {

        if (rolUsuario != "admin" || !isAdded) return

        resultado.text = "Registrar un pago para un trabajador."

        uidTrabajador = crearCampo("UID del trabajador")
        monto = crearCampo("Monto del pago (ejemplo: 1500.00)")
        periodo = crearCampo("Periodo (ejemplo: Diciembre 2026)")
        detalle = crearCampo("Detalle del pago")

        contenido.addView(uidTrabajador)
        contenido.addView(monto)
        contenido.addView(periodo)
        contenido.addView(detalle)

        botonGuardar = Button(requireContext()).apply {
            text = "Registrar pago"

            setOnClickListener {
                registrarPago()
            }
        }

        contenido.addView(botonGuardar)
    }

    /**
     * Valida al trabajador antes de registrar el pago.
     *
     * Estructura utilizada:
     * trabajadores/{uid}/pagos/{pagoId}
     */
    private fun registrarPago() {

        if (rolUsuario != "admin") {
            mostrarMensaje("No tienes permisos para registrar pagos.")
            return
        }

        val trabajadorUid = uidTrabajador.text.toString().trim()
        val montoTexto = monto.text.toString().trim()
        val periodoTexto = periodo.text.toString().trim()
        val detalleTexto = detalle.text.toString().trim()

        val montoNumerico = montoTexto.toDoubleOrNull()

        if (
            trabajadorUid.isBlank() ||
            montoNumerico == null ||
            !montoNumerico.isFinite() ||
            montoNumerico <= 0.0 ||
            periodoTexto.isBlank() ||
            detalleTexto.isBlank()
        ) {
            mostrarMensaje(
                "Completa correctamente todos los campos. " +
                        "El monto debe ser mayor que cero."
            )
            return
        }

        botonGuardar.isEnabled = false
        resultado.text = "Verificando trabajador..."

        val referenciaTrabajador = db.collection("trabajadores")
            .document(trabajadorUid)

        referenciaTrabajador.get()
            .addOnSuccessListener { trabajador ->

                if (!isAdded || view == null) return@addOnSuccessListener

                if (!trabajador.exists()) {
                    habilitarFormulario()
                    resultado.text = "Trabajador no encontrado."

                    mostrarMensaje(
                        "No existe un trabajador con ese UID."
                    )
                    return@addOnSuccessListener
                }

                val uidRegistrado = trabajador.getString("uid")

                if (uidRegistrado != trabajadorUid) {
                    habilitarFormulario()
                    resultado.text = "UID del trabajador no válido."

                    mostrarMensaje(
                        "El UID del documento del trabajador no coincide."
                    )
                    return@addOnSuccessListener
                }

                val estado = trabajador.getString("estado")

                if (estado != "ACTIVO") {
                    habilitarFormulario()
                    resultado.text = "Trabajador no activo."

                    mostrarMensaje(
                        "Solo puedes registrar pagos a trabajadores activos."
                    )
                    return@addOnSuccessListener
                }

                // Verifica también que el perfil de usuario tenga
                // el rol trabajador.
                db.collection("usuarios")
                    .document(trabajadorUid)
                    .get()
                    .addOnSuccessListener { perfil ->

                        if (!isAdded || view == null) {
                            return@addOnSuccessListener
                        }

                        if (!perfil.exists()) {
                            habilitarFormulario()
                            resultado.text =
                                "El perfil del trabajador no existe."

                            mostrarMensaje(
                                "No se encontró el perfil del trabajador en usuarios."
                            )
                            return@addOnSuccessListener
                        }

                        val uidPerfil = perfil.getString("uid")
                        val rolPerfil = perfil.getString("rol")

                        if (
                            uidPerfil != trabajadorUid ||
                            rolPerfil != "trabajador"
                        ) {
                            habilitarFormulario()
                            resultado.text =
                                "El perfil del trabajador no es válido."

                            mostrarMensaje(
                                "El usuario indicado no tiene el rol trabajador."
                            )
                            return@addOnSuccessListener
                        }

                        guardarPago(
                            trabajadorUid,
                            montoNumerico,
                            periodoTexto,
                            detalleTexto
                        )
                    }
                    .addOnFailureListener { error ->

                        if (!isAdded || view == null) {
                            return@addOnFailureListener
                        }

                        habilitarFormulario()
                        resultado.text =
                            "No se pudo verificar el perfil."

                        mostrarMensaje(
                            "Error al verificar el perfil: " +
                                    (error.localizedMessage
                                        ?: "Error desconocido")
                        )
                    }
            }
            .addOnFailureListener { error ->

                if (!isAdded || view == null) return@addOnFailureListener

                habilitarFormulario()
                resultado.text = "Error al consultar trabajador."

                mostrarMensaje(
                    "Error al verificar trabajador: " +
                            (error.localizedMessage ?: "Error desconocido")
                )
            }
    }

    /**
     * Guarda el pago en la subcolección del trabajador.
     */
    private fun guardarPago(
        trabajadorUid: String,
        montoNumerico: Double,
        periodoTexto: String,
        detalleTexto: String
    ) {

        val datosPago = hashMapOf(
            "trabajadorUid" to trabajadorUid,
            "monto" to montoNumerico,
            "periodo" to periodoTexto,
            "detalle" to detalleTexto,
            "fechaRegistro" to FieldValue.serverTimestamp()
        )

        db.collection("trabajadores")
            .document(trabajadorUid)
            .collection("pagos")
            .add(datosPago)
            .addOnSuccessListener {

                if (!isAdded || view == null) return@addOnSuccessListener

                botonGuardar.isEnabled = true

                resultado.text = "Pago registrado correctamente."

                uidTrabajador.text.clear()
                monto.text.clear()
                periodo.text.clear()
                detalle.text.clear()

                mostrarMensaje(
                    "Pago registrado correctamente."
                )
            }
            .addOnFailureListener { error ->

                if (!isAdded || view == null) return@addOnFailureListener

                habilitarFormulario()

                resultado.text = "No se pudo registrar el pago."

                mostrarMensaje(
                    "Error al registrar el pago: " +
                            (error.localizedMessage ?: "Error desconocido")
                )
            }
    }

    /**
     * El trabajador consulta exclusivamente su propia subcolección.
     */
    private fun cargarMisPagos() {

        val usuario = auth.currentUser

        if (usuario == null) {
            resultado.text = "Debes iniciar sesión."
            return
        }

        if (rolUsuario != "trabajador") {
            resultado.text = "No tienes permisos para consultar pagos."
            return
        }

        resultado.text = "Cargando historial de mis pagos..."

        db.collection("trabajadores")
            .document(usuario.uid)
            .get()
            .addOnSuccessListener { trabajador ->

                if (!isAdded || view == null) return@addOnSuccessListener

                if (!trabajador.exists()) {
                    resultado.text =
                        "No existe un registro de trabajador asociado a tu cuenta."
                    return@addOnSuccessListener
                }

                val uidTrabajador = trabajador.getString("uid")

                if (uidTrabajador != usuario.uid) {
                    resultado.text =
                        "El registro del trabajador no coincide con tu cuenta."
                    return@addOnSuccessListener
                }

                consultarPagosPropios(usuario.uid)
            }
            .addOnFailureListener { error ->

                if (!isAdded || view == null) return@addOnFailureListener

                resultado.text =
                    "No se pudo verificar tu registro de trabajador."

                mostrarMensaje(
                    error.localizedMessage
                        ?: "Error al consultar el trabajador."
                )
            }
    }

    /**
     * No recibe un UID externo: utiliza el UID autenticado
     * que ha sido validado previamente.
     */
    private fun consultarPagosPropios(uid: String) {

        db.collection("trabajadores")
            .document(uid)
            .collection("pagos")
            .get()
            .addOnSuccessListener { documentos ->

                if (!isAdded || view == null) return@addOnSuccessListener

                if (documentos.isEmpty) {
                    resultado.text =
                        "Todavía no tienes pagos registrados."
                    return@addOnSuccessListener
                }

                val texto = StringBuilder("HISTORIAL DE PAGOS\n\n")

                for (documento in documentos) {

                    val trabajadorUid =
                        documento.getString("trabajadorUid")

                    // Comprueba que cada pago pertenezca
                    // al trabajador autenticado.
                    if (trabajadorUid != uid) {
                        continue
                    }

                    val cantidad =
                        documento.getDouble("monto") ?: 0.0

                    val periodoTexto =
                        documento.getString("periodo") ?: "Sin periodo"

                    val detalleTexto =
                        documento.getString("detalle") ?: "Sin detalle"

                    texto.append("Periodo: ")
                        .append(periodoTexto)
                        .append("\nMonto: S/ ")
                        .append(
                            String.format(
                                Locale.US,
                                "%.2f",
                                cantidad
                            )
                        )
                        .append("\nDetalle: ")
                        .append(detalleTexto)
                        .append("\n\n")
                }

                if (texto.toString() == "HISTORIAL DE PAGOS\n\n") {
                    resultado.text =
                        "No se encontraron pagos asociados a tu cuenta."
                } else {
                    resultado.text = texto.toString()
                }
            }
            .addOnFailureListener { error ->

                if (!isAdded || view == null) return@addOnFailureListener

                resultado.text =
                    "No se pudo cargar tu historial de pagos."

                mostrarMensaje(
                    error.localizedMessage
                        ?: "Error al consultar Firestore."
                )
            }
    }

    private fun habilitarFormulario() {
        if (isAdded && view != null && ::botonGuardar.isInitialized) {
            botonGuardar.isEnabled = true
        }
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

    private fun mostrarMensaje(texto: String) {
        val contexto = context ?: return

        Toast.makeText(
            contexto,
            texto,
            Toast.LENGTH_LONG
        ).show()
    }

    private fun dp(valor: Int): Int {
        return (
                valor * resources.displayMetrics.density
                ).toInt()
    }
}
