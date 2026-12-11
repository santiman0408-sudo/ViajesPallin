package com.example.clase04

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class DestinoAdapter(
    private val destinos: List<Destino>,
    private val onVerDestino: (Destino) -> Unit
) : RecyclerView.Adapter<DestinoAdapter.DestinoViewHolder>() {

    // =================================================
    // REFERENCIAS DE LOS COMPONENTES DE CADA TARJETA
    // =================================================

    class DestinoViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val imagen: ImageView =
            itemView.findViewById(R.id.imgDestino)

        val nombre: TextView =
            itemView.findViewById(R.id.txtNombreDestino)

        val departamento: TextView =
            itemView.findViewById(R.id.txtDepartamentoDestino)

        val descripcion: TextView =
            itemView.findViewById(R.id.txtDescripcionDestino)

        val boton: MaterialButton =
            itemView.findViewById(R.id.btnVerDestino)
    }

    // =================================================
    // CREAR TARJETA
    // =================================================

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DestinoViewHolder {

        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_destino, parent, false)

        return DestinoViewHolder(vista)
    }

    // =================================================
    // MOSTRAR INFORMACIÓN Y FOTOGRAFÍA
    // =================================================

    override fun onBindViewHolder(
        holder: DestinoViewHolder,
        position: Int
    ) {

        val destino = destinos[position]

        holder.nombre.text = destino.nombre

        holder.departamento.text =
            "Departamento de ${destino.departamento}"

        holder.descripcion.text = destino.descripcion

        // Cargar fotografía local del destino
        if (destino.imagenRes != 0) {
            holder.imagen.setImageResource(destino.imagenRes)
        } else {
            holder.imagen.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }

        // Descripción accesible de la fotografía
        holder.imagen.contentDescription =
            "Fotografía turística de ${destino.nombre}"

        // Botón para abrir la ficha turística
        holder.boton.setOnClickListener {
            abrirDetalle(holder.itemView, destino)
        }

        // También permite seleccionar la tarjeta completa
        holder.itemView.setOnClickListener {
            abrirDetalle(holder.itemView, destino)
        }
    }

    // =================================================
    // ABRIR DETALLE Y ENVIAR INFORMACIÓN
    // =================================================

    private fun abrirDetalle(
        vista: View,
        destino: Destino
    ) {

        // Mantener el comportamiento del mapa
        onVerDestino(destino)

        val intent = Intent(
            vista.context,
            DetalleDestinoActivity::class.java
        ).apply {

            putExtra(
                DetalleDestinoActivity.EXTRA_NOMBRE,
                destino.nombre
            )

            putExtra(
                DetalleDestinoActivity.EXTRA_DEPARTAMENTO,
                destino.departamento
            )

            putExtra(
                DetalleDestinoActivity.EXTRA_DESCRIPCION,
                destino.descripcion
            )

            putExtra(
                DetalleDestinoActivity.EXTRA_DESCRIPCION_DETALLADA,
                destino.descripcionDetallada
            )

            putExtra(
                DetalleDestinoActivity.EXTRA_LATITUD,
                destino.latitud
            )

            putExtra(
                DetalleDestinoActivity.EXTRA_LONGITUD,
                destino.longitud
            )

            putExtra(
                DetalleDestinoActivity.EXTRA_ICONO,
                destino.icono
            )

            putStringArrayListExtra(
                DetalleDestinoActivity.EXTRA_ATRACTIVOS,
                ArrayList(destino.atractivos)
            )

            putExtra(
                DetalleDestinoActivity.EXTRA_MEJOR_EPOCA,
                destino.mejorEpoca
            )

            putExtra(
                DetalleDestinoActivity.EXTRA_DURACION,
                destino.duracionRecomendada
            )

            putStringArrayListExtra(
                DetalleDestinoActivity.EXTRA_RECOMENDACIONES,
                ArrayList(destino.recomendaciones)
            )

            // Enviar también el recurso fotográfico
            putExtra(
                "extra_imagen_res",
                destino.imagenRes
            )
        }

        vista.context.startActivity(intent)
    }

    // =================================================
    // CANTIDAD DE DESTINOS
    // =================================================

    override fun getItemCount(): Int {
        return destinos.size
    }
}
