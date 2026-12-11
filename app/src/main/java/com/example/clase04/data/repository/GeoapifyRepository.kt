package com.example.clase04.data.repository

import com.example.clase04.BuildConfig
import com.example.clase04.data.local.DestinoDao
import com.example.clase04.data.local.toDestinoTuristico
import com.example.clase04.data.local.toEntity
import com.example.clase04.data.remote.GeoapifyProperties
import com.example.clase04.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException
import java.text.Normalizer
import java.util.Locale

/**
 * Indica de dónde proceden los resultados de una búsqueda.
 */
enum class FuenteBusquedaDestinos(val etiqueta: String) {
    EN_LINEA("EN LÍNEA · Geoapify"),
    SIN_CONEXION("SIN CONEXIÓN · Room / SQLite"),
    ALMACEN_LOCAL("GUARDADO LOCALMENTE · Room / SQLite"),
    SIN_RESULTADOS("SIN RESULTADOS")
}

/**
 * Resultado de búsqueda junto con la fuente que lo proporcionó.
 */
data class ResultadoBusquedaDestinos(
    val destinos: List<DestinoTuristico>,
    val fuente: FuenteBusquedaDestinos
)

/**
 * Modelo de destino turístico utilizado por la aplicación.
 */
data class DestinoTuristico(
    val nombre: String,
    val direccion: String,
    val ciudad: String,
    val pais: String,
    val latitud: Double,
    val longitud: Double,
    val tipoResultado: String
)

/**
 * Repositorio encargado de consultar Geoapify y gestionar
 * el almacenamiento local de destinos mediante Room / SQLite.
 *
 * La aplicación trabaja exclusivamente con destinos de Perú.
 */
class GeoapifyRepository(
    private val destinoDao: DestinoDao
) {

    private val api = RetrofitClient.geoapifyApi

    /**
     * Busca destinos turísticos en Perú.
     *
     * 1. Consulta Geoapify cuando existe una API Key.
     * 2. Descarta resultados que no pertenezcan a Perú.
     * 3. Elimina duplicados.
     * 4. Guarda los resultados válidos en Room.
     * 5. Si Geoapify falla o no encuentra resultados,
     *    consulta la base de datos local.
     */
    suspend fun buscarDestinos(
        texto: String
    ): Result<ResultadoBusquedaDestinos> {

        if (texto.isBlank()) {
            return Result.failure(
                IllegalArgumentException(
                    "Debes escribir un destino para buscar."
                )
            )
        }

        val consulta = texto.trim()
        val apiKey = BuildConfig.GEOAPIFY_API_KEY

        // Depura registros antiguos de otros países antes de consultar SQLite.
        try {
            destinoDao.eliminarDestinosNoPeruanos()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // La búsqueda en línea puede continuar aunque falle la depuración local.
        }

        // Sin API Key se utiliza directamente SQLite.
        if (apiKey.isBlank()) {
            return buscarEnBaseLocal(
                texto = consulta,
                errorOriginal = IllegalStateException(
                    "No se encontró la clave GEOAPIFY_API_KEY."
                )
            )
        }

        // Consulta en línea a Geoapify.
        val destinosEnLinea = try {

            val respuesta = api.buscarDestinos(
                texto = consulta,
                apiKey = apiKey
            )

            respuesta.features
                .mapNotNull { feature ->
                    convertirDestino(feature.properties)
                }
                .filter { destino ->
                    esDestinoDePeru(destino.pais, destino.direccion)
                }
                .distinctBy { destino ->
                    crearClaveUnica(destino)
                }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            // Si falla Geoapify, se intenta recuperar información local.
            return buscarEnBaseLocal(
                texto = consulta,
                errorOriginal = e
            )
        }

        // Geoapify respondió y encontró destinos válidos de Perú.
        if (destinosEnLinea.isNotEmpty()) {

            try {
                // Mantiene la base local libre de registros extranjeros antiguos.
                destinoDao.eliminarDestinosNoPeruanos()

                destinoDao.insertarTodos(
                    destinosEnLinea.map { destino ->
                        destino.toEntity()
                    }
                )

            } catch (e: CancellationException) {
                throw e

            } catch (_: Exception) {
                // Se conservan los resultados obtenidos en línea.
            }

            return Result.success(
                ResultadoBusquedaDestinos(
                    destinos = destinosEnLinea,
                    fuente = FuenteBusquedaDestinos.EN_LINEA
                )
            )
        }

        // No hubo resultados válidos de Perú.
        // Se comprueba si existen coincidencias guardadas.
        return try {

            val destinosGuardados = destinoDao.buscarPorTexto(consulta)
                .map { entidad ->
                    entidad.toDestinoTuristico()
                }
                .distinctBy { destino ->
                    crearClaveUnica(destino)
                }

            if (destinosGuardados.isNotEmpty()) {

                Result.success(
                    ResultadoBusquedaDestinos(
                        destinos = destinosGuardados,
                        fuente = FuenteBusquedaDestinos.ALMACEN_LOCAL
                    )
                )

            } else {

                Result.success(
                    ResultadoBusquedaDestinos(
                        destinos = emptyList(),
                        fuente = FuenteBusquedaDestinos.SIN_RESULTADOS
                    )
                )
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    "No se encontraron destinos de Perú y no fue posible consultar la base de datos local.",
                    e
                )
            )
        }
    }

    /**
     * Recupera todos los destinos peruanos almacenados en SQLite.
     */
    suspend fun obtenerDestinosGuardados():
            Result<ResultadoBusquedaDestinos> {

        return try {
            destinoDao.eliminarDestinosNoPeruanos()

            val destinosGuardados = destinoDao.obtenerTodos()
                .map { entidad ->
                    entidad.toDestinoTuristico()
                }
                .distinctBy { destino ->
                    crearClaveUnica(destino)
                }

            if (destinosGuardados.isNotEmpty()) {

                Result.success(
                    ResultadoBusquedaDestinos(
                        destinos = destinosGuardados,
                        fuente = FuenteBusquedaDestinos.ALMACEN_LOCAL
                    )
                )

            } else {

                Result.success(
                    ResultadoBusquedaDestinos(
                        destinos = emptyList(),
                        fuente = FuenteBusquedaDestinos.SIN_RESULTADOS
                    )
                )
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {

            Result.failure(
                Exception(
                    "No fue posible recuperar los destinos peruanos guardados en SQLite.",
                    e
                )
            )
        }
    }

    /**
     * Busca coincidencias en Room cuando Geoapify no está disponible.
     */
    private suspend fun buscarEnBaseLocal(
        texto: String,
        errorOriginal: Exception
    ): Result<ResultadoBusquedaDestinos> {

        return try {
            destinoDao.eliminarDestinosNoPeruanos()

            val destinosGuardados = destinoDao.buscarPorTexto(texto)
                .map { entidad ->
                    entidad.toDestinoTuristico()
                }
                .distinctBy { destino ->
                    crearClaveUnica(destino)
                }

            if (destinosGuardados.isNotEmpty()) {

                Result.success(
                    ResultadoBusquedaDestinos(
                        destinos = destinosGuardados,
                        fuente = FuenteBusquedaDestinos.SIN_CONEXION
                    )
                )

            } else {

                Result.failure(
                    Exception(
                        "No se pudo consultar Geoapify y no existen destinos de Perú guardados que coincidan con \"$texto\".",
                        errorOriginal
                    )
                )
            }

        } catch (e: CancellationException) {
            throw e

        } catch (errorBaseDatos: Exception) {

            Result.failure(
                Exception(
                    "No fue posible consultar Geoapify ni recuperar los destinos peruanos de SQLite.",
                    errorBaseDatos
                )
            )
        }
    }

    /**
     * Convierte las propiedades recibidas desde Geoapify
     * en un objeto DestinoTuristico.
     */
    private fun convertirDestino(
        propiedades: GeoapifyProperties
    ): DestinoTuristico? {

        val latitud = propiedades.latitude ?: return null
        val longitud = propiedades.longitude ?: return null

        // Validación de coordenadas geográficas.
        if (
            !latitud.isFinite() ||
            !longitud.isFinite() ||
            latitud !in -90.0..90.0 ||
            longitud !in -180.0..180.0
        ) {
            return null
        }

        val nombre = propiedades.name
            ?: propiedades.formatted
            ?: return null

        val direccion = propiedades.formatted
            ?: "Dirección no disponible"

        val pais = propiedades.country
            ?: if (contienePaisPeru(direccion)) {
                "Perú"
            } else {
                ""
            }

        return DestinoTuristico(
            nombre = nombre,
            direccion = direccion,
            ciudad = propiedades.city
                ?: "Ciudad no especificada",
            pais = pais,
            latitud = latitud,
            longitud = longitud,
            tipoResultado = propiedades.resultType
                ?: "No especificado"
        )
    }

    /**
     * Comprueba que el destino pertenece a Perú.
     *
     * Si Geoapify no proporciona el país, solamente se acepta
     * el resultado cuando la dirección identifica expresamente Perú.
     */
    private fun esDestinoDePeru(
        pais: String,
        direccion: String
    ): Boolean {

        if (normalizarTexto(pais) == "peru") {
            return true
        }

        return pais.isBlank() && contienePaisPeru(direccion)
    }

    private fun contienePaisPeru(
        direccion: String
    ): Boolean {

        val direccionNormalizada = normalizarTexto(direccion)

        return Regex("""\bperu\b""")
            .containsMatchIn(direccionNormalizada)
    }

    /**
     * Normaliza texto eliminando tildes y diferencias de mayúsculas.
     */
    private fun normalizarTexto(
        texto: String
    ): String {

        return Normalizer.normalize(
            texto.trim().lowercase(Locale.ROOT),
            Normalizer.Form.NFD
        ).replace(
            Regex("\\p{Mn}+"),
            ""
        )
    }

    /**
     * Genera una clave para evitar duplicados por nombre
     * y coordenadas geográficas.
     */
    private fun crearClaveUnica(
        destino: DestinoTuristico
    ): String {

        val nombreNormalizado = normalizarTexto(destino.nombre)

        val latitud = String.format(
            Locale.ROOT,
            "%.4f",
            destino.latitud
        )

        val longitud = String.format(
            Locale.ROOT,
            "%.4f",
            destino.longitud
        )

        return "$nombreNormalizado|$latitud|$longitud"
    }
}
