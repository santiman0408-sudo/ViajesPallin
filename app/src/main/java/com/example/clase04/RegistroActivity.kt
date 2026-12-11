package com.example.clase04

import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class RegistroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        val nombre = findViewById<EditText>(R.id.txtNombres)
        val correo = findViewById<EditText>(R.id.txtCorreo)
        val password = findViewById<EditText>(R.id.txtPassword)
        val confirmar = findViewById<EditText>(R.id.txtConfirmarPassword)
        val registrar = findViewById<Button>(R.id.cmdRegistrar)
        val volver = findViewById<TextView>(R.id.txtVolver)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        volver.setOnClickListener {
            finish()
        }

        registrar.setOnClickListener {

            val nombreUsuario = nombre.text.toString().trim()
            val email = correo.text.toString().trim()
            val clave = password.text.toString()
            val confirmarClave = confirmar.text.toString()

            if (nombreUsuario.isEmpty()) {
                nombre.error = "Ingrese su nombre"
                nombre.requestFocus()
                return@setOnClickListener
            }

            if (email.isEmpty() ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()
            ) {
                correo.error = "Ingrese un correo válido"
                correo.requestFocus()
                return@setOnClickListener
            }

            if (clave.length < 6) {
                password.error =
                    "La contraseña debe tener al menos 6 caracteres"
                password.requestFocus()
                return@setOnClickListener
            }

            if (confirmarClave.isEmpty()) {
                confirmar.error = "Confirme su contraseña"
                confirmar.requestFocus()
                return@setOnClickListener
            }

            if (clave != confirmarClave) {
                confirmar.error = "Las contraseñas no coinciden"
                confirmar.requestFocus()
                return@setOnClickListener
            }

            registrar.isEnabled = false

            auth.createUserWithEmailAndPassword(email, clave)
                .addOnCompleteListener { task ->

                    if (!task.isSuccessful) {
                        registrar.isEnabled = true

                        Toast.makeText(
                            this,
                            "Error de registro: ${task.exception?.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()

                        return@addOnCompleteListener
                    }

                    val usuario = auth.currentUser

                    if (usuario == null) {
                        registrar.isEnabled = true

                        Toast.makeText(
                            this,
                            "No se pudo recuperar el usuario",
                            Toast.LENGTH_LONG
                        ).show()

                        return@addOnCompleteListener
                    }

                    // Todos los registros públicos comienzan como cliente.
                    // Nunca se recibe el rol desde un campo del formulario.
                    val datos = hashMapOf(
                        "uid" to usuario.uid,
                        "nombre" to nombreUsuario,
                        "correo" to email,
                        "fechaRegistro" to FieldValue.serverTimestamp(),
                        "rol" to "cliente"
                    )

                    db.collection("usuarios")
                        .document(usuario.uid)
                        .set(datos)
                        .addOnSuccessListener {

                            Toast.makeText(
                                this,
                                "Cuenta y perfil de cliente creados correctamente",
                                Toast.LENGTH_LONG
                            ).show()

                            registrar.isEnabled = true
                            finish()
                        }
                        .addOnFailureListener { error ->

                            registrar.isEnabled = true

                            Toast.makeText(
                                this,
                                "La cuenta fue creada, pero falló el perfil: ${error.localizedMessage}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                }
        }
    }
}
