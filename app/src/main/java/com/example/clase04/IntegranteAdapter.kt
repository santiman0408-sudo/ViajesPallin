package com.example.clase04

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class IntegranteAdapter(
    private val lista: List<Integrante>
) : RecyclerView.Adapter<IntegranteAdapter.IntegranteViewHolder>() {

    // Referencias de los elementos visuales
    class IntegranteViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val txtNombre: TextView =
            itemView.findViewById(R.id.txtNombre)

        val txtCargo: TextView =
            itemView.findViewById(R.id.txtCargo)

        val imgIntegrante: ImageView =
            itemView.findViewById(R.id.imgIntegrante)
    }

    // Crear cada elemento de la lista
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): IntegranteViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_integrante, parent, false)

        return IntegranteViewHolder(view)
    }

    // Asignar información a cada integrante
    override fun onBindViewHolder(
        holder: IntegranteViewHolder,
        position: Int
    ) {

        val integrante = lista[position]

        holder.txtNombre.text = integrante.nombre

        holder.txtCargo.text = integrante.cargo

        holder.imgIntegrante.setImageResource(
            integrante.imagen
        )
    }

    // Cantidad de integrantes
    override fun getItemCount(): Int {
        return lista.size
    }
}
