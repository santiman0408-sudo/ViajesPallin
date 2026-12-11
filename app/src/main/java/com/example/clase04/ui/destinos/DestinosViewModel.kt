package com.example.clase04.ui.destinos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.clase04.data.local.DestinoDatabase
import com.example.clase04.data.repository.DestinoTuristico
import com.example.clase04.data.repository.FuenteBusquedaDestinos
import com.example.clase04.data.repository.GeoapifyRepository
import com.example.clase04.data.repository.ResultadoBusquedaDestinos
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class DestinosViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DestinoDatabase.getDatabase(application)

    private val repository = GeoapifyRepository(
        database.destinoDao()
    )

    private var operacionJob: Job? = null

    // Identificador para controlar las operaciones más recientes.
    private var identificadorOperacion = 0L

    private val _destinos = MutableLiveData<List<DestinoTuristico>>()
    val destinos: LiveData<List<DestinoTuristico>> = _destinos

    private val _fuente = MutableLiveData<FuenteBusquedaDestinos?>()
    val fuente: LiveData<FuenteBusquedaDestinos?> = _fuente

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje

    /**
     * Busca destinos mediante Geoapify.
     * Si no hay conexión, el repositorio consulta Room.
     */
    fun buscarDestinos(texto: String) {

        val consulta = texto.trim()

        if (consulta.isBlank()) {
            cancelarOperacionActual()

            _destinos.value = emptyList()
            _fuente.value = null
            _cargando.value = false
            _error.value = null
            _mensaje.value = "Escribe el nombre de un destino turístico."

            return
        }

        ejecutarOperacion {
            repository.buscarDestinos(consulta)
        }
    }

    /**
     * Recupera todos los destinos almacenados en Room / SQLite.
     * No necesita conexión a Internet.
     */
    fun verDestinosGuardados() {

        ejecutarOperacion {
            repository.obtenerDestinosGuardados()
        }
    }

    /**
     * Cancela la operación anterior e inicia una nueva.
     */
    private fun ejecutarOperacion(
        operacion: suspend () -> Result<ResultadoBusquedaDestinos>
    ) {

        operacionJob?.cancel()

        val idOperacion = ++identificadorOperacion

        _cargando.value = true
        _error.value = null
        _mensaje.value = null
        _fuente.value = null
        _destinos.value = emptyList()

        operacionJob = viewModelScope.launch {

            try {

                val resultado = operacion()

                if (idOperacion != identificadorOperacion) {
                    return@launch
                }

                resultado
                    .onSuccess { respuesta ->

                        _destinos.value = respuesta.destinos
                        _fuente.value = respuesta.fuente

                        if (respuesta.destinos.isEmpty()) {

                            _mensaje.value =
                                "No se encontraron destinos o todavía no existen destinos guardados."
                        }
                    }
                    .onFailure { excepcion ->

                        _error.value = excepcion.message
                            ?: "No fue posible completar la operación."
                    }

            } catch (excepcion: CancellationException) {

                throw excepcion

            } catch (excepcion: Exception) {

                if (idOperacion == identificadorOperacion) {

                    _error.value = excepcion.message
                        ?: "Ocurrió un error al consultar los destinos."
                }

            } finally {

                if (idOperacion == identificadorOperacion) {

                    _cargando.value = false
                    operacionJob = null
                }
            }
        }
    }

    /**
     * Cancela la consulta activa e invalida su identificador.
     */
    private fun cancelarOperacionActual() {

        identificadorOperacion++

        operacionJob?.cancel()
        operacionJob = null
    }

    override fun onCleared() {

        cancelarOperacionActual()

        super.onCleared()
    }
}
