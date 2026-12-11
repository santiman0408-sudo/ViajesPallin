package com.example.clase04.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DestinoDao {

    /**
     * Inserta una lista de destinos turísticos.
     * Si un destino ya existe, reemplaza sus datos.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(
        destinos: List<DestinoEntity>
    )

    /**
     * Inserta un destino turístico individual.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(
        destino: DestinoEntity
    )

    /**
     * Busca destinos ubicados en Perú.
     *
     * Reconoce:
     * - Lago Titicaca / Lake Titicaca.
     * - Montaña de Siete Colores / Montaña Arcoíris / Vinicunca.
     */
    @Query(
        """
        SELECT * FROM destinos_turisticos
        WHERE
            REPLACE(
                REPLACE(LOWER(TRIM(pais)), 'ú', 'u'),
                'á', 'a'
            ) = 'peru'

            AND (
                LOWER(nombre) LIKE '%' || LOWER(:texto) || '%'

                OR LOWER(ciudad) LIKE '%' || LOWER(:texto) || '%'

                OR (
                    LOWER(direccion) LIKE '%' || LOWER(:texto) || '%'
                    AND LOWER(TRIM(ciudad)) = 'ciudad no especificada'
                )

                -- Lago Titicaca / Lake Titicaca
                OR (
                    (
                        LOWER(:texto) LIKE '%lago titicaca%'
                        OR LOWER(:texto) LIKE '%lake titicaca%'
                    )
                    AND (
                        LOWER(nombre) LIKE '%titicaca%'
                        OR LOWER(direccion) LIKE '%titicaca%'
                    )
                )

                -- Montaña de Siete Colores / Vinicunca
                OR (
                    (
                        REPLACE(
                            REPLACE(
                                REPLACE(LOWER(:texto), 'ñ', 'n'),
                                'á', 'a'
                            ),
                            'í', 'i'
                        ) LIKE '%montana de siete colores%'

                        OR REPLACE(
                            REPLACE(
                                REPLACE(LOWER(:texto), 'ñ', 'n'),
                                'á', 'a'
                            ),
                            'í', 'i'
                        ) LIKE '%montana arcoiris%'

                        OR LOWER(:texto) LIKE '%vinicunca%'
                    )
                    AND (
                        LOWER(nombre) LIKE '%vinicunca%'
                        OR LOWER(direccion) LIKE '%vinicunca%'
                        OR LOWER(nombre) LIKE '%siete colores%'
                        OR LOWER(direccion) LIKE '%siete colores%'
                        OR LOWER(nombre) LIKE '%arcoiris%'
                        OR LOWER(direccion) LIKE '%arcoiris%'
                    )
                )
            )

        ORDER BY nombre ASC
        """
    )
    suspend fun buscarPorTexto(
        texto: String
    ): List<DestinoEntity>

    /**
     * Recupera exclusivamente los destinos turísticos de Perú.
     */
    @Query(
        """
        SELECT * FROM destinos_turisticos
        WHERE
            REPLACE(
                REPLACE(LOWER(TRIM(pais)), 'ú', 'u'),
                'á', 'a'
            ) = 'peru'
        ORDER BY nombre ASC
        """
    )
    suspend fun obtenerTodos(): List<DestinoEntity>

    /**
     * Cuenta los destinos registrados de Perú.
     */
    @Query(
        """
        SELECT COUNT(*) FROM destinos_turisticos
        WHERE
            REPLACE(
                REPLACE(LOWER(TRIM(pais)), 'ú', 'u'),
                'á', 'a'
            ) = 'peru'
        """
    )
    suspend fun contarDestinos(): Int

    /**
     * Elimina exclusivamente los destinos que no pertenecen a Perú.
     *
     * Conserva los registros cuyo país sea Perú o Perú sin tilde.
     */
    @Query(
        """
        DELETE FROM destinos_turisticos
        WHERE
            REPLACE(
                REPLACE(LOWER(TRIM(pais)), 'ú', 'u'),
                'á', 'a'
            ) != 'peru'
        """
    )
    suspend fun eliminarDestinosNoPeruanos()

    /**
     * Elimina todos los destinos almacenados.
     */
    @Query("DELETE FROM destinos_turisticos")
    suspend fun eliminarTodos()
}
