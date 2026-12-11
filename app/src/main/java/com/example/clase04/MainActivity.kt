package com.example.clase04

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.fragment.app.Fragment
import com.example.clase04.databinding.ActivityMainBinding
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity(),
    NavigationView.OnNavigationItemSelectedListener {

    companion object {
        const val EXTRA_MOSTRAR_MAPA = "extra_mostrar_mapa"
        const val EXTRA_DESTINO_NOMBRE = "extra_destino_nombre"
        const val EXTRA_DESTINO_LATITUD = "extra_destino_latitud"
        const val EXTRA_DESTINO_LONGITUD = "extra_destino_longitud"
        const val EXTRA_DESTINO_DESCRIPCION = "extra_destino_descripcion"
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var txtUsuario: TextView
    private lateinit var txtRol: TextView

    private var rolUsuario: String = ""
    private var perfilVerificado = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        if (auth.currentUser == null) {
            regresarLogin()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configurarBarrasSistema()
        setSupportActionBar(binding.toolbar)
        configurarNavigationDrawer()
        configurarWindowInsets()

        configurarMenuInicial()

        cargarNombreUsuario()

        if (savedInstanceState == null) {
            if (intent.getBooleanExtra(EXTRA_MOSTRAR_MAPA, false)) {
                mostrarMapaSolicitado(intent)
            } else {
                replaceFragment(HomeFragment())
                binding.navigationView.setCheckedItem(R.id.nav_home)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        if (intent.getBooleanExtra(EXTRA_MOSTRAR_MAPA, false)) {
            if (perfilVerificado) {
                mostrarMapaSolicitado(intent)
            } else {
                Toast.makeText(
                    this,
                    "Espera la verificación de tu perfil.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun mostrarMapaSolicitado(intent: Intent) {
        val nombre = intent.getStringExtra(EXTRA_DESTINO_NOMBRE)
            ?: "Destino turístico"

        val latitud = intent.getDoubleExtra(EXTRA_DESTINO_LATITUD, 0.0)
        val longitud = intent.getDoubleExtra(EXTRA_DESTINO_LONGITUD, 0.0)

        val descripcion = intent.getStringExtra(
            EXTRA_DESTINO_DESCRIPCION
        ) ?: ""

        if (latitud == 0.0 && longitud == 0.0) {
            Toast.makeText(
                this,
                "No se recibieron coordenadas válidas.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val argumentos = Bundle().apply {
            putBoolean("arg_mostrar_mapa", true)
            putString("arg_destino_nombre", nombre)
            putDouble("arg_destino_latitud", latitud)
            putDouble("arg_destino_longitud", longitud)
            putString("arg_destino_descripcion", descripcion)
        }

        val fragment = ContactosFragment().apply {
            arguments = argumentos
        }

        replaceFragment(fragment)
        binding.navigationView.setCheckedItem(R.id.nav_contactos)
        intent.removeExtra(EXTRA_MOSTRAR_MAPA)
    }

    private fun configurarBarrasSistema() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        val controller = WindowInsetsControllerCompat(
            window,
            binding.drawerLayout
        )

        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
    }

    private fun configurarWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(
            binding.drawerLayout
        ) { _, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            binding.mainContent.setPadding(
                0,
                systemBars.top,
                0,
                systemBars.bottom
            )

            binding.navigationView.setPadding(
                0,
                systemBars.top,
                0,
                systemBars.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(binding.drawerLayout)
    }

    private fun configurarNavigationDrawer() {
        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.nav_open,
            R.string.nav_close
        )

        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        binding.navigationView.setNavigationItemSelectedListener(this)
    }

    private fun configurarMenuInicial() {
        val menu = binding.navigationView.menu

        menu.findItem(R.id.nav_contactos_empresa).isVisible = false
        menu.findItem(R.id.nav_trabajadores).isVisible = false
        menu.findItem(R.id.nav_salarios).isVisible = false
    }

    private fun cargarNombreUsuario() {

        if (binding.navigationView.headerCount == 0) {
            bloquearAcceso("No existe el encabezado del usuario.")
            return
        }

        val headerView = binding.navigationView.getHeaderView(0)

        txtUsuario = headerView.findViewById(R.id.txtUsuario)
        txtRol = headerView.findViewById(R.id.txtEmpresa)

        val usuario = auth.currentUser

        if (usuario == null) {
            regresarLogin()
            return
        }

        txtUsuario.text = "Verificando perfil..."
        txtRol.text = "Verificando rol..."

        db.collection("usuarios")
            .document(usuario.uid)
            .get()
            .addOnSuccessListener { documento ->

                if (!documento.exists()) {
                    bloquearAcceso(
                        "Tu perfil no existe en la base de datos."
                    )
                    return@addOnSuccessListener
                }

                val nombre = documento.getString("nombre")
                val rol = documento.getString("rol")

                val rolValido = when (rol) {
                    "admin" -> "admin"
                    "trabajador" -> "trabajador"
                    "cliente" -> "cliente"
                    else -> null
                }

                if (rolValido == null) {
                    bloquearAcceso(
                        "Tu perfil no tiene un rol válido."
                    )
                    return@addOnSuccessListener
                }

                rolUsuario = rolValido
                perfilVerificado = true

                txtUsuario.text = if (!nombre.isNullOrBlank()) {
                    nombre
                } else {
                    usuario.email ?: "Usuario"
                }

                // Mostrar el rol correspondiente en el encabezado.
                txtRol.text = when (rolUsuario) {
                    "admin" -> "ADMINISTRADOR"
                    "trabajador" -> "TRABAJADOR"
                    "cliente" -> "CLIENTE"
                    else -> "ROL NO DEFINIDO"
                }

                configurarMenuPorRol()

                Log.d(
                    "MainActivity",
                    "Perfil verificado. Rol: $rolUsuario"
                )

                // Procesa un mapa recibido mientras se verificaba el perfil.
                if (intent.getBooleanExtra(EXTRA_MOSTRAR_MAPA, false)) {
                    mostrarMapaSolicitado(intent)
                }
            }
            .addOnFailureListener { error ->

                Log.e(
                    "MainActivity",
                    "Error al verificar el perfil",
                    error
                )

                bloquearAcceso(
                    "No se pudo verificar tu perfil. Intenta nuevamente."
                )
            }
    }

    private fun configurarMenuPorRol() {
        val menu = binding.navigationView.menu

        menu.findItem(R.id.nav_contactos_empresa).isVisible =
            rolUsuario == "admin" || rolUsuario == "cliente"

        menu.findItem(R.id.nav_trabajadores).isVisible =
            rolUsuario == "admin"

        menu.findItem(R.id.nav_salarios).isVisible =
            rolUsuario == "admin" || rolUsuario == "trabajador"

        menu.findItem(R.id.nav_salarios).title =
            if (rolUsuario == "trabajador") {
                "Mi salario"
            } else {
                "Salarios y planilla"
            }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {

        if (!perfilVerificado) {
            Toast.makeText(
                this,
                "Espera la verificación de tu perfil.",
                Toast.LENGTH_SHORT
            ).show()
            return false
        }

        when (item.itemId) {

            R.id.nav_home -> {
                replaceFragment(HomeFragment())
            }

            R.id.nav_nosotros -> {
                replaceFragment(NosotrosFragment())
            }

            R.id.nav_contactos -> {
                replaceFragment(ContactosFragment())
            }

            R.id.nav_reservas -> {
                replaceFragment(MisReservasFragment())
            }

            R.id.nav_contactos_empresa -> {
                if (rolUsuario == "admin" || rolUsuario == "cliente") {
                    replaceFragment(ContactosEmpresaFragment())
                } else {
                    mostrarAccesoDenegado()
                }
            }

            R.id.nav_trabajadores -> {
                if (rolUsuario == "admin") {
                    replaceFragment(TrabajadoresFragment())
                } else {
                    mostrarAccesoDenegado()
                }
            }

            R.id.nav_salarios -> {
                if (rolUsuario == "admin" || rolUsuario == "trabajador") {
                    replaceFragment(SalariosFragment())
                } else {
                    mostrarAccesoDenegado()
                }
            }

            R.id.nav_logout -> {
                cerrarSesion()
                return true
            }

            else -> return false
        }

        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun mostrarAccesoDenegado() {
        Toast.makeText(
            this,
            "No tienes permisos para acceder a este módulo.",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun bloquearAcceso(mensaje: String) {
        perfilVerificado = false
        rolUsuario = ""

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()

        Log.w("MainActivity", mensaje)

        auth.signOut()
        regresarLogin()
    }

    private fun cerrarSesion() {
        auth.signOut()

        Toast.makeText(
            this,
            "Sesión cerrada correctamente",
            Toast.LENGTH_SHORT
        ).show()

        regresarLogin()
    }

    private fun regresarLogin() {
        val ventana = Intent(this, LoginActivity::class.java)

        ventana.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(ventana)
        finish()
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager
            .beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::binding.isInitialized &&
            binding.drawerLayout.isDrawerOpen(GravityCompat.START)
        ) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
