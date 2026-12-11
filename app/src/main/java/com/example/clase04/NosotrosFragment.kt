package com.example.clase04

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class NosotrosFragment : Fragment(R.layout.fragment_nosotros) {

    private lateinit var recyclerNosotros: RecyclerView

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Inicializar RecyclerView
        recyclerNosotros = view.findViewById(R.id.recycleNosotros)

        // Configurar distribución vertical
        recyclerNosotros.layoutManager = LinearLayoutManager(
            requireContext()
        )

        // Crear lista de integrantes
        val integrantes = listOf(
            Integrante(
                nombre = "Miguel Pallin",
                cargo = "Desarrollador de Página WEB",
                imagen = R.drawable.miguel
            ),
            Integrante(
                nombre = "Jorge Lopez",
                cargo = "Desarrollador de Aplicaciones Web",
                imagen = R.drawable.miguel
            ),
            Integrante(
                nombre = "Mary Lopez",
                cargo = "Desarrollador de Página WEB",
                imagen = R.drawable.miguel
            ),
            Integrante(
                nombre = "Claudia Lopez",
                cargo = "Desarrollador de Aplicaciones Web",
                imagen = R.drawable.miguel
            )
        )

        // Conectar adaptador
        recyclerNosotros.adapter = IntegranteAdapter(integrantes)

        // Registrar cantidad de integrantes
        Log.d(
            "NosotrosFragment",
            "Integrantes cargados: ${integrantes.size}"
        )
    }
}
