package com.example.clase04

import android.content.ActivityNotFoundException
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButton
import com.example.clase04.data.repository.DestinoTuristico
import com.example.clase04.data.repository.FuenteBusquedaDestinos
import com.example.clase04.ui.destinos.DestinosViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class ContactosFragment : Fragment() {

    private var mapView: MapView? = null
    private var scrollContactos: ScrollView? = null
    private var cardMapa: View? = null
    private var contenedorDestinos: LinearLayout? = null
    private var btnComoLlegar: MaterialButton? = null
    private var etBuscarDestino: EditText? = null
    private var btnBuscarDestino: MaterialButton? = null
    private var btnDestinosGuardados: MaterialButton? = null
    private var progressBuscarDestino: ProgressBar? = null
    private var contenedorResultadosGeoapify: LinearLayout? = null

    private lateinit var destinosViewModel: DestinosViewModel

    private var fuenteBusqueda: FuenteBusquedaDestinos? = null
    private var mensajeBusqueda: String? = null

    // Marcadores permanentes del catálogo turístico.
    private val marcadores = mutableMapOf<String, Marker>()

    // Único marcador dinámico de Geoapify.
    private var marcadorGeoapify: Marker? = null

    // Destino actualmente seleccionado para navegación.
    private var destinoSeleccionado: String = ""
    private var latitudSeleccionada: Double? = null
    private var longitudSeleccionada: Double? = null
    private var descripcionSeleccionada: String = ""

    // =====================================================
    // CATÁLOGO DE DESTINOS TURÍSTICOS
    // =====================================================

    private val destinos = listOf(

        Destino(
            nombre = "Lima",
            departamento = "Lima",
            descripcion = "Descubre la capital del Perú y su riqueza cultural, histórica y gastronómica.",
            latitud = -12.0464,
            longitud = -77.0428,
            icono = "🏙️",
            imagenRes = R.drawable.destino_lima,
            descripcionDetallada = "Lima es la capital del Perú y una ciudad que combina historia, arquitectura colonial, tradición y modernidad. Sus museos, plazas históricas, zonas costeras y gastronomía la convierten en un destino atractivo para los visitantes.",
            atractivos = listOf(
                "Plaza Mayor de Lima",
                "Centro Histórico de Lima",
                "Parque del Amor",
                "Circuito Mágico del Agua",
                "Museo Larco"
            ),
            mejorEpoca = "Durante todo el año. La temporada de verano suele ofrecer días más soleados.",
            duracionRecomendada = "Entre 2 y 4 días.",
            recomendaciones = listOf(
                "Visita el Centro Histórico durante el día.",
                "Prueba la gastronomía peruana.",
                "Utiliza transporte formal.",
                "Lleva ropa ligera durante el verano."
            )
        ),

        Destino(
            nombre = "Cusco",
            departamento = "Cusco",
            descripcion = "Explora la antigua capital del Imperio inca y sus impresionantes paisajes andinos.",
            latitud = -13.5319,
            longitud = -71.9675,
            icono = "🏛️",
            imagenRes = R.drawable.destino_cusco,
            descripcionDetallada = "Cusco es uno de los destinos culturales más importantes del Perú. Su legado inca y colonial, sus calles históricas y sus paisajes andinos permiten conocer una parte fundamental de la historia del país.",
            atractivos = listOf(
                "Plaza de Armas de Cusco",
                "Sacsayhuamán",
                "Valle Sagrado de los Incas",
                "Machu Picchu",
                "Barrio de San Blas"
            ),
            mejorEpoca = "De mayo a septiembre suele ser la temporada seca.",
            duracionRecomendada = "Entre 4 y 6 días, según las excursiones elegidas.",
            recomendaciones = listOf(
                "Aclimátate a la altura antes de realizar caminatas exigentes.",
                "Reserva con anticipación las visitas más solicitadas.",
                "Lleva ropa abrigadora.",
                "Consulta las condiciones de acceso a los atractivos."
            )
        ),

        Destino(
            nombre = "Arequipa",
            departamento = "Arequipa",
            descripcion = "Conoce la Ciudad Blanca, su arquitectura de sillar y sus paisajes volcánicos.",
            latitud = -16.4090,
            longitud = -71.5375,
            icono = "🏔️",
            imagenRes = R.drawable.destino_arequipa,
            descripcionDetallada = "Arequipa destaca por su arquitectura construida con sillar, sus casonas coloniales y sus paisajes dominados por volcanes. Es un destino que combina patrimonio histórico, naturaleza y gastronomía regional.",
            atractivos = listOf(
                "Plaza de Armas de Arequipa",
                "Monasterio de Santa Catalina",
                "Mirador de Yanahuara",
                "Cañón del Colca",
                "Volcán Misti"
            ),
            mejorEpoca = "De abril a noviembre suele haber condiciones favorables para visitar la región.",
            duracionRecomendada = "Entre 3 y 5 días.",
            recomendaciones = listOf(
                "Lleva protección solar.",
                "Considera la altura al realizar excursiones.",
                "Consulta las condiciones de las rutas al Colca.",
                "Prueba la gastronomía arequipeña."
            )
        ),

        Destino(
            nombre = "Puno",
            departamento = "Puno",
            descripcion = "Vive la experiencia del lago Titicaca y descubre las tradiciones del altiplano peruano.",
            latitud = -15.8402,
            longitud = -70.0219,
            icono = "⛵",
            imagenRes = R.drawable.destino_puno,
            descripcionDetallada = "Puno es reconocido por su riqueza cultural y su ubicación junto al lago Titicaca. Sus comunidades, expresiones artísticas y paisajes del altiplano ofrecen una experiencia cultural y natural singular.",
            atractivos = listOf(
                "Lago Titicaca",
                "Islas flotantes de los Uros",
                "Isla Taquile",
                "Chucuito",
                "Plaza de Armas de Puno"
            ),
            mejorEpoca = "De mayo a octubre suele ser la temporada seca.",
            duracionRecomendada = "Entre 2 y 4 días.",
            recomendaciones = listOf(
                "Lleva ropa abrigadora.",
                "Aclimátate a la altura.",
                "Consulta las condiciones climáticas antes de realizar paseos en bote.",
                "Respeta las costumbres de las comunidades locales."
            )
        ),

        Destino(
            nombre = "Tarapoto",
            departamento = "San Martín",
            descripcion = "Disfruta de la naturaleza amazónica, cataratas, lagunas y paisajes tropicales.",
            latitud = -6.4889,
            longitud = -76.3722,
            icono = "🌴",
            imagenRes = R.drawable.destino_tarapoto,
            descripcionDetallada = "Tarapoto es un destino de la región San Martín conocido por sus paisajes tropicales, cataratas, lagunas y biodiversidad. Es una excelente alternativa para quienes buscan naturaleza y aventura.",
            atractivos = listOf(
                "Laguna Azul de Sauce",
                "Catarata de Ahuashiyacu",
                "Catarata de Huacamaillo",
                "Lamas",
                "Mirador de la Cordillera Escalera"
            ),
            mejorEpoca = "De mayo a octubre suele haber menos lluvias.",
            duracionRecomendada = "Entre 3 y 5 días.",
            recomendaciones = listOf(
                "Lleva repelente de insectos.",
                "Utiliza ropa ligera.",
                "Lleva calzado adecuado para caminatas.",
                "Consulta el estado de las rutas antes de visitar cataratas."
            )
        )
    )

    // =====================================================
    // CREACIÓN DE LA VISTA
    // =====================================================

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        return inflater.inflate(
            R.layout.fragment_contactos,
            container,
            false
        )
    }

    // =====================================================
    // CONFIGURACIÓN DEL FRAGMENT
    // =====================================================

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        scrollContactos =
            view.findViewById(R.id.scrollContactos)

        cardMapa =
            view.findViewById(R.id.cardMapa)

        contenedorDestinos =
            view.findViewById(R.id.contenedorDestinos)

        btnComoLlegar =
            view.findViewById(R.id.btnComoLlegar)

        configurarCatalogo()
        configurarMapa(view)
        configurarBotonComoLlegar()
        configurarBuscadorGeoapify(view)

        procesarDestinoSolicitado()
    }

    // =====================================================
    // BUSCADOR REST DE GEOAPIFY (MVVM)
    // =====================================================

    private fun configurarBuscadorGeoapify(view: View) {

        etBuscarDestino =
            view.findViewById(R.id.etBuscarDestino)

        btnBuscarDestino =
            view.findViewById(R.id.btnBuscarDestino)

        btnDestinosGuardados =
            view.findViewById(R.id.btnDestinosGuardados)

        progressBuscarDestino =
            view.findViewById(R.id.progressBuscarDestino)

        contenedorResultadosGeoapify =
            view.findViewById(R.id.contenedorResultadosGeoapify)

        destinosViewModel =
            ViewModelProvider(this)[DestinosViewModel::class.java]

        btnBuscarDestino?.setOnClickListener {

            fuenteBusqueda = null
            mensajeBusqueda = null
            mostrarResultadosGeoapify(emptyList())

            destinosViewModel.buscarDestinos(
                etBuscarDestino?.text?.toString().orEmpty()
            )
        }

        // Consulta todos los destinos almacenados en Room/SQLite.
        btnDestinosGuardados?.setOnClickListener {
            fuenteBusqueda = null
            mensajeBusqueda = null
            mostrarResultadosGeoapify(emptyList())
            destinosViewModel.verDestinosGuardados()
        }

        destinosViewModel.cargando.observe(viewLifecycleOwner) { cargando ->

            progressBuscarDestino?.visibility =
                if (cargando) View.VISIBLE else View.GONE

            btnBuscarDestino?.isEnabled = !cargando
            btnDestinosGuardados?.isEnabled = !cargando

            btnBuscarDestino?.text =
                if (cargando) "Buscando..." else "Buscar destino"
            btnDestinosGuardados?.text =
                if (cargando) "Consultando..." else "Ver destinos guardados"
        }

        destinosViewModel.error.observe(viewLifecycleOwner) { mensaje ->

            if (!mensaje.isNullOrBlank()) {

                Toast.makeText(
                    requireContext(),
                    mensaje,
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        destinosViewModel.destinos.observe(viewLifecycleOwner) { resultados ->

            mostrarResultadosGeoapify(resultados)
        }

        destinosViewModel.fuente.observe(viewLifecycleOwner) { fuente ->

            fuenteBusqueda = fuente

            mostrarResultadosGeoapify(
                destinosViewModel.destinos.value.orEmpty()
            )
        }

        destinosViewModel.mensaje.observe(viewLifecycleOwner) { mensaje ->
            mensajeBusqueda = mensaje
            mostrarResultadosGeoapify(
                destinosViewModel.destinos.value.orEmpty()
            )
        }
    }

    /**
     * Renderiza el indicador de procedencia y los resultados
     * de Geoapify o Room/SQLite.
     */
    private fun mostrarResultadosGeoapify(
        resultados: List<DestinoTuristico>
    ) {

        val contenedor = contenedorResultadosGeoapify ?: return

        if (!isAdded) return

        contenedor.removeAllViews()

        val fuente = fuenteBusqueda

        if (resultados.isEmpty() && fuente == null && mensajeBusqueda.isNullOrBlank()) {

            contenedor.visibility = View.GONE

            return
        }

        contenedor.visibility = View.VISIBLE

        val contexto = requireContext()

        val densidad = resources.displayMetrics.density

        // Indicador del origen de los resultados.
        if (fuente != null) {

            val (fondo, texto) = when (fuente) {

                FuenteBusquedaDestinos.EN_LINEA ->

                    android.graphics.Color.rgb(225, 245, 232) to
                            android.graphics.Color.rgb(22, 120, 65)

                FuenteBusquedaDestinos.SIN_CONEXION ->

                    android.graphics.Color.rgb(225, 235, 255) to
                            android.graphics.Color.rgb(35, 85, 160)

                FuenteBusquedaDestinos.ALMACEN_LOCAL ->

                    android.graphics.Color.rgb(255, 243, 220) to
                            android.graphics.Color.rgb(150, 95, 15)

                FuenteBusquedaDestinos.SIN_RESULTADOS ->

                    android.graphics.Color.rgb(255, 230, 230) to
                            android.graphics.Color.rgb(170, 45, 45)
            }

            val indicador = TextView(contexto).apply {

                text = fuente.etiqueta

                textSize = 12f

                setTypeface(
                    null,
                    android.graphics.Typeface.BOLD
                )

                setTextColor(texto)

                setBackgroundColor(fondo)

                setPadding(
                    (12 * densidad).toInt(),
                    (10 * densidad).toInt(),
                    (12 * densidad).toInt(),
                    (10 * densidad).toInt()
                )
            }

            val parametrosIndicador = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {

                bottomMargin = (8 * densidad).toInt()
            }

            contenedor.addView(
                indicador,
                parametrosIndicador
            )
        }

        if (resultados.isEmpty()) {

            val textoMensaje = mensajeBusqueda ?: when (fuente) {
                FuenteBusquedaDestinos.SIN_RESULTADOS ->
                    "No se encontraron destinos guardados o coincidentes."
                else -> "No hay destinos para mostrar."
            }

            val mensajeVista = TextView(contexto).apply {
                text = textoMensaje
                textSize = 13f
                setTextColor(android.graphics.Color.rgb(80, 80, 80))
                setPadding(
                    (12 * densidad).toInt(),
                    (12 * densidad).toInt(),
                    (12 * densidad).toInt(),
                    (12 * densidad).toInt()
                )
            }

            contenedor.addView(mensajeVista)
            return
        }

        resultados.forEach { destino ->

            val item = TextView(contexto).apply {

                text = buildString {

                    append(destino.nombre)

                    append("\n")

                    append(destino.direccion)

                    append("\n")

                    append(
                        "Lat: ${destino.latitud} | Lon: ${destino.longitud}"
                    )

                    append("\n")

                    append("Toca para mostrar en el mapa")
                }

                textSize = 13f

                setTextColor(
                    android.graphics.Color.rgb(38, 59, 86)
                )

                setPadding(
                    24,
                    20,
                    24,
                    20
                )

                setBackgroundResource(
                    android.R.drawable.list_selector_background
                )

                isClickable = true

                isFocusable = true

                setOnClickListener {

                    mostrarDestinoGeoapifyEnMapa(destino)
                }
            }

            val parametros = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {

                bottomMargin = (8 * densidad).toInt()
            }

            contenedor.addView(
                item,
                parametros
            )
        }
    }

    // =====================================================
    // CONTROL DEL MARCADOR GEOAPIFY
    // =====================================================

    /**
     * Elimina exclusivamente el marcador dinámico de Geoapify.
     *
     * No elimina los cinco marcadores permanentes del catálogo.
     */
    private fun limpiarMarcadorGeoapify() {

        val mapa = mapView ?: return

        marcadorGeoapify?.let { marcador ->

            marcador.closeInfoWindow()

            mapa.overlays.remove(marcador)
        }

        marcadorGeoapify = null

        mapa.invalidate()
    }

    // =====================================================
    // MOSTRAR DESTINO GEOAPIFY EN EL MAPA
    // =====================================================

    private fun mostrarDestinoGeoapifyEnMapa(
        destino: DestinoTuristico
    ) {

        val mapa = mapView ?: return

        // 1. Retirar el marcador Geoapify anterior.
        limpiarMarcadorGeoapify()

        // 2. Registrar el destino para la navegación.
        seleccionarDestino(
            nombre = destino.nombre,
            latitud = destino.latitud,
            longitud = destino.longitud,
            descripcion = destino.direccion
        )

        // 3. Crear la posición geográfica.
        val posicion = GeoPoint(
            destino.latitud,
            destino.longitud
        )

        // 4. Crear el nuevo marcador.
        val marcador = Marker(mapa).apply {

            position = posicion

            title = destino.nombre

            snippet = destino.direccion

            setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            setOnMarkerClickListener { marker, map ->

                seleccionarDestino(
                    nombre = destino.nombre,
                    latitud = destino.latitud,
                    longitud = destino.longitud,
                    descripcion = destino.direccion
                )

                marker.showInfoWindow()

                map.controller.animateTo(marker.position)

                true
            }
        }

        // 5. Guardar la referencia del marcador.
        marcadorGeoapify = marcador

        // 6. Agregar el marcador al mapa.
        mapa.overlays.add(marcador)

        // 7. Desplazar la pantalla hacia el mapa.
        cardMapa?.let { tarjetaMapa ->

            scrollContactos?.smoothScrollTo(
                0,
                tarjetaMapa.top
            )
        }

        // 8. Centrar y ampliar el mapa.
        mapa.controller.setZoom(14.0)

        mapa.controller.animateTo(posicion)

        // 9. Mostrar la información del marcador.
        marcador.showInfoWindow()

        mapa.invalidate()

        Toast.makeText(
            requireContext(),
            "${destino.nombre} seleccionado en el mapa.",
            Toast.LENGTH_SHORT
        ).show()
    }

    // =====================================================
    // CREAR LAS CINCO TARJETAS DEL CATÁLOGO
    // =====================================================

    private fun configurarCatalogo() {

        val contenedor = contenedorDestinos ?: return

        contenedor.removeAllViews()

        val inflater = LayoutInflater.from(requireContext())

        destinos.forEach { destino ->

            val tarjeta = inflater.inflate(
                R.layout.item_destino,
                contenedor,
                false
            )

            val imagen = tarjeta.findViewById<ImageView>(
                R.id.imgDestino
            )

            val nombre = tarjeta.findViewById<TextView>(
                R.id.txtNombreDestino
            )

            val departamento = tarjeta.findViewById<TextView>(
                R.id.txtDepartamentoDestino
            )

            val descripcion = tarjeta.findViewById<TextView>(
                R.id.txtDescripcionDestino
            )

            val boton = tarjeta.findViewById<MaterialButton>(
                R.id.btnVerDestino
            )

            imagen.setImageResource(destino.imagenRes)

            imagen.contentDescription =
                "Fotografía turística de ${destino.nombre}"

            nombre.text = destino.nombre

            departamento.text =
                "Departamento de ${destino.departamento}"

            descripcion.text = destino.descripcion

            boton.setOnClickListener {

                abrirDetalleDestino(destino)
            }

            tarjeta.setOnClickListener {

                abrirDetalleDestino(destino)
            }

            contenedor.addView(tarjeta)
        }
    }

    // =====================================================
    // ABRIR FICHA TURÍSTICA
    // =====================================================

    private fun abrirDetalleDestino(destino: Destino) {

        val intent = Intent(
            requireContext(),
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

            putExtra(
                DetalleDestinoActivity.EXTRA_IMAGEN_RES,
                destino.imagenRes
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
        }

        startActivity(intent)
    }

    // =====================================================
    // CONFIGURACIÓN DEL MAPA GEOAPIFY
    // =====================================================

    private fun configurarMapa(view: View) {

        val mapa = view.findViewById<MapView>(
            R.id.mapView
        )

        mapView = mapa

        Configuration.getInstance().userAgentValue =
            requireContext().packageName

        mapa.setMultiTouchControls(true)

        val apiKey = BuildConfig.GEOAPIFY_API_KEY

        if (apiKey.isBlank()) {

            Toast.makeText(
                requireContext(),
                "No se encontró la clave API de Geoapify.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val fuenteGeoapify = object : OnlineTileSourceBase(
            "Geoapify",
            1,
            20,
            256,
            ".png",
            arrayOf(
                "https://maps.geoapify.com/v1/tile/osm-carto/"
            )
        ) {

            override fun getTileURLString(
                pMapTileIndex: Long
            ): String {

                val zoom = MapTileIndex.getZoom(pMapTileIndex)

                val x = MapTileIndex.getX(pMapTileIndex)

                val y = MapTileIndex.getY(pMapTileIndex)

                return "https://maps.geoapify.com/v1/tile/osm-carto/$zoom/$x/$y.png?apiKey=$apiKey"
            }
        }

        mapa.setTileSource(fuenteGeoapify)

        // Centro inicial de Perú.
        val centroPeru = GeoPoint(
            -9.19,
            -75.0152
        )

        mapa.controller.setZoom(5.0)

        mapa.controller.setCenter(centroPeru)

        agregarMarcadores(mapa)
    }

    // =====================================================
    // AGREGAR LOS CINCO MARCADORES DEL CATÁLOGO
    // =====================================================

    private fun agregarMarcadores(mapa: MapView) {

        marcadores.clear()

        destinos.forEach { destino ->

            val marcador = Marker(mapa)

            marcador.position = GeoPoint(
                destino.latitud,
                destino.longitud
            )

            marcador.title = destino.nombre

            marcador.snippet = destino.descripcion

            marcador.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Seleccionar destino al pulsar su marcador.
            marcador.setOnMarkerClickListener { marker, mapView ->

                limpiarMarcadorGeoapify()

                seleccionarDestino(
                    nombre = destino.nombre,
                    latitud = destino.latitud,
                    longitud = destino.longitud,
                    descripcion = destino.descripcion
                )

                marker.showInfoWindow()

                mapView.controller.animateTo(marker.position)

                Toast.makeText(
                    requireContext(),
                    "${destino.nombre} seleccionado para navegación.",
                    Toast.LENGTH_SHORT
                ).show()

                true
            }

            mapa.overlays.add(marcador)

            marcadores[destino.nombre] = marcador
        }

        mapa.invalidate()
    }

    // =====================================================
    // SELECCIONAR DESTINO PARA NAVEGACIÓN
    // =====================================================

    private fun seleccionarDestino(
        nombre: String,
        latitud: Double,
        longitud: Double,
        descripcion: String
    ) {

        destinoSeleccionado = nombre

        latitudSeleccionada = latitud

        longitudSeleccionada = longitud

        descripcionSeleccionada = descripcion

        btnComoLlegar?.isEnabled = true

        btnComoLlegar?.alpha = 1f
    }

    // =====================================================
    // CONFIGURAR BOTÓN CÓMO LLEGAR
    // =====================================================

    private fun configurarBotonComoLlegar() {

        btnComoLlegar?.isEnabled = false

        btnComoLlegar?.alpha = 0.5f

        btnComoLlegar?.setOnClickListener {

            abrirNavegacionExterna()
        }
    }

    // =====================================================
    // ABRIR GOOGLE MAPS CON LAS COORDENADAS EXACTAS
    // =====================================================

    private fun abrirNavegacionExterna() {

        val latitud = latitudSeleccionada
        val longitud = longitudSeleccionada

        if (latitud == null || longitud == null) {
            Toast.makeText(
                requireContext(),
                "Primero selecciona un destino en el mapa.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val coordenadasValidas =
            latitud in -90.0..90.0 &&
                    longitud in -180.0..180.0 &&
                    (latitud != 0.0 || longitud != 0.0)

        if (!coordenadasValidas) {
            Toast.makeText(
                requireContext(),
                "Las coordenadas seleccionadas no son válidas.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Machu Picchu requiere una ruta turística por etapas.
        // No se debe pedir a Google Maps una ruta directa en automóvil
        // desde Lima hasta el santuario, porque no existe acceso vial directo.
        if (esDestinoMachuPicchu(destinoSeleccionado)) {
            mostrarItinerarioMachuPicchu()
            return
        }

        // Para el resto de destinos se conservan las indicaciones habituales.
        val destinoCoordenadas = "$latitud,$longitud"
        val uriNavegacion = Uri.parse(
            "https://www.google.com/maps/dir/"
        ).buildUpon()
            .appendQueryParameter("api", "1")
            .appendQueryParameter("destination", destinoCoordenadas)
            .appendQueryParameter("travelmode", "driving")
            .build()

        abrirEnGoogleMaps(uriNavegacion)
    }

    /** Reconoce variantes del nombre devuelto por Geoapify o el catálogo. */
    private fun esDestinoMachuPicchu(nombre: String): Boolean {
        val nombreNormalizado = nombre
            .trim()
            .lowercase(java.util.Locale.ROOT)
            .replace("á", "a")
            .replace("é", "e")
            .replace("í", "i")
            .replace("ó", "o")
            .replace("ú", "u")

        return nombreNormalizado.contains("machu picchu") ||
                nombreNormalizado.contains("santuario historico")
    }

    /**
     * Presenta el acceso a Machu Picchu como cuatro tramos independientes.
     * La primera etapa abre una búsqueda web de vuelos; las etapas terrestres
     * consultan Google Maps y el acceso final muestra información de buses.
     */
    private fun mostrarItinerarioMachuPicchu() {
        if (!isAdded) return

        val contexto = requireContext()
        val densidad = resources.displayMetrics.density
        val etapas = listOf(
            "1. Lima → Cusco\nVuelo o transporte interprovincial",
            "2. Cusco → Ollantaytambo\nTransporte terrestre",
            "3. Ollantaytambo → Aguas Calientes\nTren turístico",
            "4. Aguas Calientes → Santuario\nBus autorizado e información de ingreso"
        )
        val consultas = listOf(
            "vuelos Lima Cusco aerolineas horarios Peru",
            "ruta de Cusco a Ollantaytambo Peru",
            "tren turístico Ollantaytambo a Machu Picchu Pueblo Aguas Calientes PeruRail Inca Rail horarios boletos"
        )

        // Se usa una vista personalizada porque combinar setMessage() y
        // setItems() en un AlertDialog estándar puede ocultar la lista.
        val contenido = LinearLayout(contexto).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                (24 * densidad).toInt(),
                (8 * densidad).toInt(),
                (24 * densidad).toInt(),
                (8 * densidad).toInt()
            )
        }

        val introduccion = TextView(contexto).apply {
            text = "El santuario no tiene acceso directo por carretera desde Lima. " +
                    "Organiza el viaje por estos tramos y selecciona una etapa para " +
                    "consultar opciones de transporte e información de acceso.\n\n" +
                    "Verifica horarios, disponibilidad, boletos de tren, transporte " +
                    "autorizado y condiciones de ingreso antes de viajar."
            textSize = 14f
            setTextColor(android.graphics.Color.rgb(45, 45, 45))
            setPadding(0, 0, 0, (12 * densidad).toInt())
        }
        contenido.addView(
            introduccion,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        lateinit var dialogo: AlertDialog
        dialogo = AlertDialog.Builder(contexto)
            .setTitle("Cómo llegar a Machu Picchu")
            .setView(contenido)
            .setNegativeButton("Cerrar", null)
            .create()

        etapas.forEachIndexed { indice, etapa ->
            val botonEtapa = MaterialButton(contexto).apply {
                text = etapa
                isAllCaps = false
                textSize = 13f
                gravity = android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL
                setPadding(
                    (16 * densidad).toInt(),
                    (8 * densidad).toInt(),
                    (16 * densidad).toInt(),
                    (8 * densidad).toInt()
                )
                setOnClickListener {
                    dialogo.dismiss()
                    when (indice) {
                        0 -> abrirBusquedaWeb(consultas[indice], "Buscar vuelos Lima–Cusco")
                        1 -> abrirBusquedaGoogleMaps(consultas[indice])
                        2 -> abrirBusquedaWeb(
                            consultas[indice],
                            "Consultar tren Ollantaytambo–Aguas Calientes"
                        )
                        3 -> mostrarOpcionesAccesoSantuario()
                    }
                }
            }
            val parametros = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = (8 * densidad).toInt()
            }
            contenido.addView(botonEtapa, parametros)
        }

        dialogo.show()
    }

    /**
     * Abre una búsqueda web de vuelos en un navegador.
     * Se añade CATEGORY_BROWSABLE para evitar que Google Maps interprete
     * la consulta como una ruta por carretera.
     */
    private fun abrirBusquedaWeb(consulta: String, tituloChooser: String) {
        if (!isAdded) return

        // Google Search utiliza /search?q=... (sin una barra adicional
        // después de search). Uri.Builder codifica correctamente la consulta.
        val uri = Uri.Builder()
            .scheme("https")
            .authority("www.google.com")
            .appendPath("search")
            .appendQueryParameter("q", consulta.trim())
            .build()

        val intentWeb = Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
        }

        try {
            startActivity(Intent.createChooser(intentWeb, tituloChooser))
        } catch (error: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                "No se encontró un navegador para consultar los vuelos.",
                Toast.LENGTH_LONG
            ).show()
        } catch (error: Exception) {
            Toast.makeText(
                requireContext(),
                "No fue posible abrir la búsqueda: ${error.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * El último tramo no ofrece una ruta peatonal genérica porque Google Maps
     * puede proponer recorridos de trekking que no representan el acceso
     * turístico habitual. Se ofrecen consultas informativas diferenciadas.
     */
    private fun mostrarOpcionesAccesoSantuario() {
        if (!isAdded) return

        val contexto = requireContext()
        val densidad = resources.displayMetrics.density
        val contenido = LinearLayout(contexto).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                (24 * densidad).toInt(),
                (8 * densidad).toInt(),
                (24 * densidad).toInt(),
                (8 * densidad).toInt()
            )
        }

        val mensaje = TextView(contexto).apply {
            text = "El acceso turístico habitual se realiza mediante buses " +
                    "autorizados desde Machu Picchu Pueblo. Consulta horarios, " +
                    "tarifas, puntos de embarque y condiciones vigentes. " +
                    "No utilices una ruta peatonal genérica como indicación oficial " +
                    "de ingreso al santuario."
            textSize = 14f
            setTextColor(android.graphics.Color.rgb(45, 45, 45))
            setPadding(0, 0, 0, (14 * densidad).toInt())
        }
        contenido.addView(mensaje)

        val dialogo = AlertDialog.Builder(contexto)
            .setTitle("Aguas Calientes → Santuario")
            .setView(contenido)
            .setNegativeButton("Cerrar", null)
            .create()

        val acciones = listOf(
            "Consultar bus oficial Consettur" to {
                abrirBusquedaWeb(
                    "Consettur sitio oficial bus Machu Picchu horarios tarifas",
                    "Consultar bus oficial Consettur"
                )
            },
            "Consultar información oficial de ingreso" to {
                abrirBusquedaWeb(
                    "sitio oficial Machu Picchu acceso visitantes transporte bus ingreso",
                    "Información oficial de ingreso"
                )
            }
        )

        acciones.forEach { (texto, accion) ->
            val boton = MaterialButton(contexto).apply {
                text = texto
                isAllCaps = false
                textSize = 13f
                setOnClickListener {
                    dialogo.dismiss()
                    accion()
                }
            }
            contenido.addView(
                boton,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = (8 * densidad).toInt()
                }
            )
        }

        dialogo.show()
    }

    /** Abre una búsqueda de un tramo cuando no corresponde una ruta vial directa. */
    private fun abrirBusquedaGoogleMaps(consulta: String) {
        val uri = Uri.parse("https://www.google.com/maps/search/")
            .buildUpon()
            .appendQueryParameter("api", "1")
            .appendQueryParameter("query", consulta)
            .build()

        abrirEnGoogleMaps(uri)
    }

    /** Abre Google Maps y gestiona dispositivos que no tengan una app compatible. */
    private fun abrirEnGoogleMaps(uri: Uri) {
        val intentNavegacion = Intent(Intent.ACTION_VIEW, uri)

        try {
            startActivity(intentNavegacion)
        } catch (error: ActivityNotFoundException) {
            Toast.makeText(
                requireContext(),
                "No se encontró una aplicación para abrir Google Maps.",
                Toast.LENGTH_LONG
            ).show()
        } catch (error: Exception) {
            Toast.makeText(
                requireContext(),
                "No fue posible abrir Google Maps: ${error.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // =====================================================
    // PROCESAR DESTINO ENVIADO POR MAINACTIVITY
    // =====================================================

    private fun procesarDestinoSolicitado() {

        val argumentos = arguments ?: return

        val mostrarMapa = argumentos.getBoolean(
            "arg_mostrar_mapa",
            false
        )

        if (!mostrarMapa) return

        val nombre = argumentos.getString(
            "arg_destino_nombre"
        ) ?: return

        val latitud = argumentos.getDouble(
            "arg_destino_latitud",
            0.0
        )

        val longitud = argumentos.getDouble(
            "arg_destino_longitud",
            0.0
        )

        val descripcion = argumentos.getString(
            "arg_destino_descripcion"
        ) ?: ""

        if (
            latitud !in -90.0..90.0 ||
            longitud !in -180.0..180.0 ||
            (latitud == 0.0 && longitud == 0.0)
        ) {

            Toast.makeText(
                requireContext(),
                "Las coordenadas del destino no son válidas.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        // Seleccionar también el punto recibido desde una reserva.
        seleccionarDestino(
            nombre = nombre,
            latitud = latitud,
            longitud = longitud,
            descripcion = descripcion
        )

        val destino = destinos.find {
            it.nombre.equals(
                nombre,
                ignoreCase = true
            )
        }

        val mapa = mapView ?: return

        mapa.post {

            if (!isAdded) return@post

            val posicion = GeoPoint(
                latitud,
                longitud
            )

            // Cerrar ventanas informativas de los marcadores del catálogo.
            marcadores.values.forEach {
                it.closeInfoWindow()
            }

            // Si es un destino del catálogo, reutilizar su marcador.
            // Si no, crear un marcador dinámico.
            val marcador = destino?.let {
                marcadores[it.nombre]
            } ?: Marker(mapa).apply {

                this.position = posicion

                title = nombre

                snippet = descripcion

                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )

                mapa.overlays.add(this)
            }

            marcador.position = posicion

            marcador.title = nombre

            marcador.snippet = descripcion

            // Desplazarse hasta el mapa.
            cardMapa?.let { tarjetaMapa ->

                scrollContactos?.smoothScrollTo(
                    0,
                    tarjetaMapa.top
                )
            }

            // Centrar y ampliar el mapa.
            mapa.controller.setZoom(15.0)

            mapa.controller.animateTo(posicion)

            marcador.showInfoWindow()

            mapa.invalidate()

            Toast.makeText(
                requireContext(),
                "Mostrando ubicación de $nombre",
                Toast.LENGTH_SHORT
            ).show()

            argumentos.putBoolean(
                "arg_mostrar_mapa",
                false
            )
        }
    }

    // =====================================================
    // ENFOCAR DESTINO DESDE EL CATÁLOGO
    // =====================================================

    private fun enfocarDestinoEnMapa(destino: Destino) {

        val mapa = mapView ?: return

        // Retirar el marcador dinámico de Geoapify.
        limpiarMarcadorGeoapify()

        seleccionarDestino(
            nombre = destino.nombre,
            latitud = destino.latitud,
            longitud = destino.longitud,
            descripcion = destino.descripcion
        )

        val marcador = marcadores[destino.nombre]

        val posicion = GeoPoint(
            destino.latitud,
            destino.longitud
        )

        cardMapa?.let { tarjetaMapa ->

            scrollContactos?.smoothScrollTo(
                0,
                tarjetaMapa.top
            )
        }

        mapa.controller.setZoom(15.0)

        mapa.controller.animateTo(posicion)

        marcador?.showInfoWindow()

        mapa.invalidate()
    }

    // =====================================================
    // CICLO DE VIDA DEL MAPA
    // =====================================================

    override fun onResume() {

        super.onResume()

        mapView?.onResume()
    }

    override fun onPause() {

        mapView?.onPause()

        super.onPause()
    }

    override fun onDestroyView() {

        mapView?.onPause()

        mapView?.onDetach()

        // Liberar referencia al marcador Geoapify.
        marcadorGeoapify = null

        mapView = null

        scrollContactos = null

        cardMapa = null

        contenedorDestinos = null

        btnComoLlegar = null

        etBuscarDestino = null

        btnBuscarDestino = null

        btnDestinosGuardados = null

        progressBuscarDestino = null

        contenedorResultadosGeoapify = null

        fuenteBusqueda = null
        mensajeBusqueda = null

        marcadores.clear()

        super.onDestroyView()
    }
}
