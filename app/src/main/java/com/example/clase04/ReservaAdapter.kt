package com.example.clase04

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class ReservaAdapter(
    private val onCambiarEstado: ((Reserva) -> Unit)? = null
) : RecyclerView.Adapter<ReservaAdapter.ReservaViewHolder>() {

    private val listaReservas = mutableListOf<Reserva>()

    private var modoAdministrador = false


    // =====================================================
    // VIEW HOLDER
    // =====================================================

    inner class ReservaViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imgDestino: ImageView =
            itemView.findViewById(R.id.imgDestinoReservaItem)

        val txtDestino: TextView =
            itemView.findViewById(R.id.txtDestinoReservaItem)

        val txtDepartamento: TextView =
            itemView.findViewById(R.id.txtDepartamentoReservaItem)

        val txtFecha: TextView =
            itemView.findViewById(R.id.txtFechaReservaItem)

        val txtCantidadPersonas: TextView =
            itemView.findViewById(R.id.txtCantidadPersonasItem)

        val txtPuntoEncuentro: TextView =
            itemView.findViewById(R.id.txtPuntoEncuentroItem)

        val txtEstado: TextView =
            itemView.findViewById(R.id.txtEstadoReservaItem)
    }


    // =====================================================
    // CREAR VIEW HOLDER
    // =====================================================

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ReservaViewHolder {

        val vista = LayoutInflater.from(parent.context).inflate(
            R.layout.item_reserva,
            parent,
            false
        )

        return ReservaViewHolder(vista)
    }


    // =====================================================
    // VINCULAR DATOS
    // =====================================================

    override fun onBindViewHolder(
        holder: ReservaViewHolder,
        position: Int
    ) {

        val reserva = listaReservas[position]

        holder.txtDestino.text = reserva.destino

        holder.txtDepartamento.text =
            "Departamento de ${reserva.departamento}"

        holder.txtFecha.text =
            "Fecha: ${formatearFecha(reserva.fechaViaje)}"

        holder.txtCantidadPersonas.text =
            "Personas: ${reserva.cantidadPersonas}"

        holder.txtPuntoEncuentro.text =
            "Encuentro: ${reserva.puntoEncuentro}"

        configurarImagenDestino(
            holder.imgDestino,
            reserva.destino
        )

        configurarColorEstado(
            holder.txtEstado,
            reserva.estadoReserva
        )


        // -------------------------------------------------
        // TOQUE NORMAL: ABRIR DETALLE
        // -------------------------------------------------

        holder.itemView.setOnClickListener {

            val contexto = holder.itemView.context

            val intent = Intent(
                contexto,
                ReservaDetalleActivity::class.java
            ).apply {

                putExtra(
                    ReservaDetalleActivity.EXTRA_ID,
                    reserva.id
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_USUARIO_UID,
                    reserva.usuarioUid
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_CLIENTE,
                    reserva.clienteNombre
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_TELEFONO,
                    reserva.telefono
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_DESTINO,
                    reserva.destino
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_DEPARTAMENTO,
                    reserva.departamento
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_LATITUD,
                    reserva.latitud
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_LONGITUD,
                    reserva.longitud
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_FECHA_VIAJE,
                    reserva.fechaViaje
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_CANTIDAD,
                    reserva.cantidadPersonas
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_PUNTO_ENCUENTRO,
                    reserva.puntoEncuentro
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_ESTADO,
                    reserva.estadoReserva
                )

                putExtra(
                    ReservaDetalleActivity.EXTRA_FECHA_REGISTRO,
                    reserva.fechaRegistro
                )
            }

            contexto.startActivity(intent)
        }


        // -------------------------------------------------
        // TOQUE PROLONGADO: GESTIÓN ADMINISTRATIVA
        // -------------------------------------------------

        holder.itemView.setOnLongClickListener {

            if (!modoAdministrador || onCambiarEstado == null) {

                false

            } else {

                onCambiarEstado.invoke(reserva)

                true
            }
        }
    }


    // =====================================================
    // CONFIGURAR PERMISOS DEL ADAPTADOR
    // =====================================================

    fun configurarModoAdministrador(
        habilitado: Boolean
    ) {

        modoAdministrador = habilitado

        notifyDataSetChanged()
    }


    // =====================================================
    // CANTIDAD DE ELEMENTOS
    // =====================================================

    override fun getItemCount(): Int {

        return listaReservas.size
    }


    // =====================================================
    // ACTUALIZAR LISTA
    // =====================================================

    fun actualizarReservas(
        nuevasReservas: List<Reserva>
    ) {

        listaReservas.clear()

        listaReservas.addAll(nuevasReservas)

        notifyDataSetChanged()
    }


    // =====================================================
    // CONFIGURAR IMAGEN DEL DESTINO
    // =====================================================

    private fun configurarImagenDestino(
        imagen: ImageView,
        destino: String
    ) {

        val recurso = when (
            destino.trim().lowercase(Locale.ROOT)
        ) {

            "lima" -> R.drawable.destino_lima

            "cusco" -> R.drawable.destino_cusco

            "arequipa" -> R.drawable.destino_arequipa

            "puno" -> R.drawable.destino_puno

            "tarapoto" -> R.drawable.destino_tarapoto

            else -> R.drawable.ic_reservas
        }

        imagen.setImageResource(recurso)

        imagen.contentDescription =
            "Imagen del destino $destino"
    }


    // =====================================================
    // FORMATEAR FECHA
    // =====================================================

    private fun formatearFecha(
        fecha: String
    ): String {

        return try {

            val formatoOriginal = SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
            ).apply {
                isLenient = false
            }

            val formatoVisible = SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.getDefault()
            )

            val fechaConvertida =
                formatoOriginal.parse(fecha)

            if (fechaConvertida != null) {

                formatoVisible.format(fechaConvertida)

            } else {

                fecha
            }

        } catch (error: Exception) {

            fecha
        }
    }


    // =====================================================
    // CONFIGURAR COLOR DEL ESTADO
    // =====================================================

    private fun configurarColorEstado(
        vista: TextView,
        estado: String
    ) {

        val estadoNormalizado =
            estado.trim().uppercase(Locale.ROOT)

        val (texto, colorTexto, colorFondo) =
            when (estadoNormalizado) {

                Reserva.ESTADO_PENDIENTE -> {

                    Triple(
                        "PENDIENTE",
                        android.R.color.holo_orange_dark,
                        android.R.color.holo_orange_light
                    )
                }

                Reserva.ESTADO_CONFIRMADO -> {

                    Triple(
                        "CONFIRMADO",
                        android.R.color.holo_green_dark,
                        android.R.color.holo_green_light
                    )
                }

                Reserva.ESTADO_FINALIZADO -> {

                    Triple(
                        "FINALIZADO",
                        android.R.color.holo_blue_dark,
                        android.R.color.holo_blue_light
                    )
                }

                else -> {

                    Triple(
                        estadoNormalizado.ifBlank {
                            "SIN ESTADO"
                        },
                        android.R.color.darker_gray,
                        android.R.color.background_light
                    )
                }
            }

        vista.text = texto

        vista.setTextColor(
            ContextCompat.getColor(
                vista.context,
                colorTexto
            )
        )

        val fondo = GradientDrawable().apply {

            shape = GradientDrawable.RECTANGLE

            cornerRadius = 24f

            setColor(
                ContextCompat.getColor(
                    vista.context,
                    colorFondo
                )
            )
        }

        vista.background = fondo
    }
}