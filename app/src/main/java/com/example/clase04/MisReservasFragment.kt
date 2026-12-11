package com.example.clase04

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query

class MisReservasFragment : Fragment() {

    companion object {
        private const val TAG = "MisReservasFragment"

        private const val ROL_ADMIN = "admin"
        private const val ROL_TRABAJADOR = "trabajador"
        private const val ROL_CLIENTE = "cliente"
    }

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    private var rvMisReservas: RecyclerView? = null
    private var txtTotalReservas: TextView? = null
    private var progressMisReservas: ProgressBar? = null
    private var layoutSinReservas: LinearLayout? = null

    private lateinit var reservaAdapter: ReservaAdapter

    private var rolUsuarioActual: String? = null
    private var uidUsuarioActual: String? = null


    // =====================================================
    // CICLO DE VIDA
    // =====================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_mis_reservas,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        inicializarVistas(view)
        configurarRecyclerView()

        // La primera consulta se realiza en onResume().
    }

    // =====================================================
    // ACTUALIZAR AUTOMÁTICAMENTE AL REGRESAR
    // =====================================================

    override fun onResume() {
        super.onResume()

        if (vistaDisponible()) {
            Log.d(
                TAG,
                "Pantalla activa: actualizando reservas desde Firestore."
            )

            cargarReservasSegunRol()
        }
    }


    // =====================================================
    // INICIALIZAR VISTAS
    // =====================================================

    private fun inicializarVistas(view: View) {

        rvMisReservas =
            view.findViewById(R.id.rvMisReservas)

        txtTotalReservas =
            view.findViewById(R.id.txtTotalReservas)

        progressMisReservas =
            view.findViewById(R.id.progressMisReservas)

        layoutSinReservas =
            view.findViewById(R.id.layoutSinReservas)
    }


    // =====================================================
    // CONFIGURAR RECYCLERVIEW
    // =====================================================

    private fun configurarRecyclerView() {

        reservaAdapter = ReservaAdapter { reserva ->
            mostrarDialogoCambiarEstado(reserva)
        }

        rvMisReservas?.apply {

            layoutManager =
                LinearLayoutManager(requireContext())

            adapter = reservaAdapter

            setHasFixedSize(true)
        }
    }


    // =====================================================
    // CARGAR RESERVAS SEGÚN EL ROL
    // =====================================================

    private fun cargarReservasSegunRol() {

        val usuario = auth.currentUser

        if (usuario == null) {
            mostrarError(
                "Debes iniciar sesión para consultar las reservas."
            )
            return
        }

        uidUsuarioActual = usuario.uid
        mostrarCarga(true)

        db.collection("usuarios")
            .document(usuario.uid)
            .get()
            .addOnSuccessListener { perfil ->

                if (!vistaDisponible()) {
                    return@addOnSuccessListener
                }

                if (!perfil.exists()) {
                    mostrarError(
                        "No se encontró tu perfil en el sistema."
                    )
                    return@addOnSuccessListener
                }

                when (perfil.getString("rol")) {

                    ROL_ADMIN -> {

                        rolUsuarioActual = ROL_ADMIN

                        reservaAdapter
                            .configurarModoAdministrador(true)

                        consultarTodasLasReservas()
                    }

                    ROL_TRABAJADOR -> {

                        rolUsuarioActual = ROL_TRABAJADOR

                        reservaAdapter
                            .configurarModoAdministrador(false)

                        consultarReservasPropias(usuario.uid)
                    }

                    ROL_CLIENTE -> {

                        rolUsuarioActual = ROL_CLIENTE

                        reservaAdapter
                            .configurarModoAdministrador(false)

                        consultarReservasPropias(usuario.uid)
                    }

                    else -> {

                        rolUsuarioActual = null

                        mostrarError(
                            "Tu perfil no tiene un rol válido."
                        )
                    }
                }
            }
            .addOnFailureListener { error ->

                if (!vistaDisponible()) {
                    return@addOnFailureListener
                }

                Log.e(
                    TAG,
                    "Error al consultar el perfil.",
                    error
                )

                mostrarError(
                    "No se pudo verificar tu rol. Inténtalo nuevamente."
                )
            }
    }


    // =====================================================
    // CONSULTAR TODAS LAS RESERVAS
    // ADMINISTRADOR
    // =====================================================

    private fun consultarTodasLasReservas() {

        db.collection(Reserva.COLECCION_FIRESTORE)
            .orderBy(
                "fechaRegistro",
                Query.Direction.DESCENDING
            )
            .get()
            .addOnSuccessListener { documentos ->

                if (!vistaDisponible()) {
                    return@addOnSuccessListener
                }

                procesarReservas(documentos)
            }
            .addOnFailureListener { error ->

                if (!vistaDisponible()) {
                    return@addOnFailureListener
                }

                manejarErrorConsulta(error)
            }
    }


    // =====================================================
    // CONSULTAR RESERVAS PROPIAS
    // CLIENTE Y TRABAJADOR
    // =====================================================

    private fun consultarReservasPropias(
        usuarioUid: String
    ) {

        db.collection(Reserva.COLECCION_FIRESTORE)
            .whereEqualTo(
                "usuarioUid",
                usuarioUid
            )
            .orderBy(
                "fechaRegistro",
                Query.Direction.DESCENDING
            )
            .get()
            .addOnSuccessListener { documentos ->

                if (!vistaDisponible()) {
                    return@addOnSuccessListener
                }

                procesarReservas(documentos)
            }
            .addOnFailureListener { error ->

                if (!vistaDisponible()) {
                    return@addOnFailureListener
                }

                manejarErrorConsulta(error)
            }
    }


    // =====================================================
    // PROCESAR RESERVAS
    // =====================================================

    private fun procesarReservas(
        documentos: com.google.firebase.firestore.QuerySnapshot
    ) {

        val reservas = mutableListOf<Reserva>()

        for (documento in documentos.documents) {

            try {

                val reserva = documento.toObject(
                    Reserva::class.java
                )

                if (reserva != null) {

                    reservas.add(
                        reserva.copy(
                            id = documento.id
                        )
                    )
                }

            } catch (error: Exception) {

                Log.e(
                    TAG,
                    "Error al convertir la reserva ${documento.id}",
                    error
                )
            }
        }

        mostrarCarga(false)
        actualizarPantalla(reservas)

        Log.d(
            TAG,
            "Reservas recuperadas: ${reservas.size}"
        )
    }


    // =====================================================
    // SELECTOR DE ESTADO
    // EXCLUSIVO PARA ADMINISTRADOR
    // =====================================================

    private fun mostrarDialogoCambiarEstado(
        reserva: Reserva
    ) {

        if (rolUsuarioActual != ROL_ADMIN) {

            mostrarMensaje(
                "No tienes permisos para cambiar el estado."
            )

            return
        }

        if (reserva.id.isBlank()) {

            mostrarMensaje(
                "No se encontró el identificador de la reserva."
            )

            return
        }

        val estados = arrayOf(
            Reserva.ESTADO_PENDIENTE,
            Reserva.ESTADO_CONFIRMADO,
            Reserva.ESTADO_FINALIZADO
        )

        val posicionActual = estados.indexOf(
            reserva.estadoReserva
        )

        var estadoSeleccionado =
            if (posicionActual >= 0) posicionActual else 0

        AlertDialog.Builder(requireContext())
            .setTitle(
                "Cambiar estado: ${reserva.destino}"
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

                if (nuevoEstado == reserva.estadoReserva) {

                    mostrarMensaje(
                        "La reserva ya tiene ese estado."
                    )

                } else {

                    actualizarEstadoReserva(
                        reserva,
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


    // =====================================================
    // ACTUALIZAR ESTADO EN FIRESTORE
    // =====================================================

    private fun actualizarEstadoReserva(
        reserva: Reserva,
        nuevoEstado: String
    ) {

        if (rolUsuarioActual != ROL_ADMIN) {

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

        if (reserva.id.isBlank()) {

            mostrarMensaje(
                "El identificador de la reserva no es válido."
            )

            return
        }

        mostrarCarga(true)

        db.collection(Reserva.COLECCION_FIRESTORE)
            .document(reserva.id)
            .update(
                "estadoReserva",
                nuevoEstado
            )
            .addOnSuccessListener {

                if (!vistaDisponible()) {
                    return@addOnSuccessListener
                }

                mostrarMensaje(
                    "Reserva actualizada a $nuevoEstado."
                )

                // Recargar los datos desde Firestore.
                recargarReservasActuales()
            }
            .addOnFailureListener { error ->

                if (!vistaDisponible()) {
                    return@addOnFailureListener
                }

                mostrarCarga(false)

                Log.e(
                    TAG,
                    "Error al actualizar el estado.",
                    error
                )

                mostrarMensaje(
                    obtenerMensajeError(error)
                )
            }
    }


    // =====================================================
    // RECARGAR RESERVAS
    // =====================================================

    private fun recargarReservasActuales() {

        when (rolUsuarioActual) {

            ROL_ADMIN -> {
                consultarTodasLasReservas()
            }

            ROL_TRABAJADOR,
            ROL_CLIENTE -> {

                val uid = uidUsuarioActual

                if (uid != null) {

                    consultarReservasPropias(uid)

                } else {

                    mostrarError(
                        "No se pudo recuperar el usuario actual."
                    )
                }
            }

            else -> {
                cargarReservasSegunRol()
            }
        }
    }


    // =====================================================
    // ACTUALIZAR INTERFAZ
    // =====================================================

    private fun actualizarPantalla(
        reservas: List<Reserva>
    ) {

        if (!vistaDisponible()) {
            return
        }

        txtTotalReservas?.text =
            reservas.size.toString()

        reservaAdapter.actualizarReservas(reservas)

        if (reservas.isEmpty()) {

            rvMisReservas?.visibility =
                View.GONE

            layoutSinReservas?.visibility =
                View.VISIBLE

        } else {

            layoutSinReservas?.visibility =
                View.GONE

            rvMisReservas?.visibility =
                View.VISIBLE
        }
    }


    // =====================================================
    // MOSTRAR CARGA
    // =====================================================

    private fun mostrarCarga(
        cargando: Boolean
    ) {

        if (!vistaDisponible()) {
            return
        }

        progressMisReservas?.visibility =
            if (cargando) View.VISIBLE else View.GONE

        if (cargando) {

            rvMisReservas?.visibility =
                View.GONE

            layoutSinReservas?.visibility =
                View.GONE
        }
    }


    // =====================================================
    // MANEJAR ERRORES
    // =====================================================

    private fun manejarErrorConsulta(
        error: Exception
    ) {

        Log.e(
            TAG,
            "Error al consultar las reservas.",
            error
        )

        mostrarError(
            obtenerMensajeError(error)
        )
    }


    // =====================================================
    // OBTENER MENSAJE DE ERROR
    // =====================================================

    private fun obtenerMensajeError(
        error: Exception
    ): String {

        return when (
            (error as? FirebaseFirestoreException)?.code
        ) {

            FirebaseFirestoreException.Code.FAILED_PRECONDITION ->
                "La consulta necesita un índice de Firestore."

            FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "No tienes permisos para realizar esta operación."

            FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                "Tu sesión ha expirado. Inicia sesión nuevamente."

            else ->
                "No se pudo completar la operación. Inténtalo nuevamente."
        }
    }


    // =====================================================
    // MOSTRAR ERROR
    // =====================================================

    private fun mostrarError(
        mensaje: String
    ) {

        mostrarCarga(false)

        rvMisReservas?.visibility =
            View.GONE

        layoutSinReservas?.visibility =
            View.GONE

        mostrarMensaje(mensaje)
    }


    // =====================================================
    // MOSTRAR MENSAJE
    // =====================================================

    private fun mostrarMensaje(
        mensaje: String
    ) {

        context?.let { contexto ->

            Toast.makeText(
                contexto,
                mensaje,
                Toast.LENGTH_LONG
            ).show()
        }
    }


    // =====================================================
    // VERIFICAR DISPONIBILIDAD DE LA VISTA
    // =====================================================

    private fun vistaDisponible(): Boolean {

        return isAdded &&
                rvMisReservas != null &&
                txtTotalReservas != null
    }


    // =====================================================
    // DESTRUIR VISTA
    // =====================================================

    override fun onDestroyView() {

        rvMisReservas?.adapter = null

        rvMisReservas = null
        txtTotalReservas = null
        progressMisReservas = null
        layoutSinReservas = null

        super.onDestroyView()
    }
}