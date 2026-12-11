package com.example.clase04

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    private lateinit var correo: EditText
    private lateinit var password: EditText
    private lateinit var ingresar: Button
    private lateinit var registrar: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        // Inicializar Firebase Authentication
        auth = FirebaseAuth.getInstance()

        // Vincular componentes
        correo = findViewById(R.id.txtCorreo)
        password = findViewById(R.id.txtPassword)
        ingresar = findViewById(R.id.cmdIngresar)
        registrar = findViewById(R.id.txtRegistrarte)

        // Abrir pantalla de registro
        registrar.setOnClickListener {
            val ventana = Intent(this, RegistroActivity::class.java)
            startActivity(ventana)
        }

        // Iniciar sesión
        ingresar.setOnClickListener {

            val email = correo.text.toString().trim()
            val clave = password.text.toString()

            // Validar correo vacío
            if (email.isEmpty()) {
                correo.error = "Ingrese su correo"
                correo.requestFocus()
                return@setOnClickListener
            }

            // Validar formato del correo
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                correo.error = "Ingrese un correo válido"
                correo.requestFocus()
                return@setOnClickListener
            }

            // Validar contraseña
            if (clave.isEmpty()) {
                password.error = "Ingrese su contraseña"
                password.requestFocus()
                return@setOnClickListener
            }

            // Evitar múltiples solicitudes
            ingresar.isEnabled = false
            ingresar.text = "VERIFICANDO..."

            auth.signInWithEmailAndPassword(email, clave)
                .addOnCompleteListener { task ->

                    ingresar.isEnabled = true
                    ingresar.text = "INGRESAR"

                    if (task.isSuccessful) {

                        Toast.makeText(
                            this,
                            "Bienvenido a ViajesPallin",
                            Toast.LENGTH_SHORT
                        ).show()

                        abrirPantallaPrincipal()

                    } else {

                        Toast.makeText(
                            this,
                            "Error al iniciar sesión: ${task.exception?.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }

    // Comprobar si existe una sesión activa
    override fun onStart() {
        super.onStart()

        if (::auth.isInitialized && auth.currentUser != null) {
            abrirPantallaPrincipal()
        }
    }

    // Abrir MainActivity y eliminar Login del historial
    private fun abrirPantallaPrincipal() {

        val ventana = Intent(this, MainActivity::class.java)

        ventana.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(ventana)
        finish()
    }
}
