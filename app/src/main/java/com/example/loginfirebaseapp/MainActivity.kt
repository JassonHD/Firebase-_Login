package com.example.loginfirebaseapp

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicialización obligatoria
        FirebaseApp.initializeApp(this)
        auth = Firebase.auth

        // Referencias
        val etEmail = findViewById<EditText>(R.id.et_email)
        val etPass = findViewById<EditText>(R.id.et_password)
        val btnLogin = findViewById<Button>(R.id.btn_login)
        val btnRegistrar = findViewById<Button>(R.id.btn_registrar)
        val btnRecuperar = findViewById<Button>(R.id.btn_recuperar)
        progressBar = findViewById(R.id.progressBar)

        // REQUISITO: Sesión activa
        if (auth.currentUser != null) {
            irAHome()
        }

        // --- BOTÓN INICIAR SESIÓN ---
        btnLogin.setOnClickListener {
            if (validarDatos(etEmail, etPass)) {
                mostrarCarga(true)
                auth.signInWithEmailAndPassword(etEmail.text.toString(), etPass.text.toString())
                    .addOnCompleteListener { task ->
                        mostrarCarga(false)
                        if (task.isSuccessful) {
                            irAHome()
                        } else {
                            val mensajeError = when (task.exception) {
                                is FirebaseAuthInvalidUserException -> "Este correo no existe."
                                is FirebaseAuthInvalidCredentialsException -> "Correo o contraseña incorrectos."
                                else -> "Error al iniciar sesión."
                            }
                            Toast.makeText(this, mensajeError, Toast.LENGTH_SHORT).show()
                        }
                    }
            }
        }

        // --- BOTÓN REGISTRARSE (Mejorado) ---
        btnRegistrar.setOnClickListener {
            if (validarDatos(etEmail, etPass)) {
                mostrarCarga(true)
                auth.createUserWithEmailAndPassword(etEmail.text.toString(), etPass.text.toString())
                    .addOnCompleteListener { task ->
                        mostrarCarga(false)
                        if (task.isSuccessful) {
                            irAHome()
                        } else {
                            val mensajeError = when (task.exception) {
                                is FirebaseAuthUserCollisionException -> "Este correo ya está registrado."
                                is FirebaseAuthInvalidCredentialsException -> "El formato del correo es inválido."
                                else -> "No se pudo crear la cuenta."
                            }
                            Toast.makeText(this, mensajeError, Toast.LENGTH_SHORT).show()
                        }
                    }
            }
        }

        // --- BOTÓN RECUPERAR CONTRASEÑA ---
        btnRecuperar.setOnClickListener {
            val email = etEmail.text.toString()
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.error = "Ingresa tu correo para enviarte el enlace"
            } else {
                mostrarCarga(true)
                auth.sendPasswordResetEmail(email).addOnCompleteListener { task ->
                    mostrarCarga(false)
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Enlace enviado. Revisa tu correo (y Spam).", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, "No se pudo enviar el correo.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun mostrarCarga(estaCargando: Boolean) {
        progressBar.visibility = if (estaCargando) View.VISIBLE else View.GONE
        findViewById<Button>(R.id.btn_login).isEnabled = !estaCargando
        findViewById<Button>(R.id.btn_registrar).isEnabled = !estaCargando
    }

    private fun validarDatos(etEmail: EditText, etPass: EditText): Boolean {
        val email = etEmail.text.toString()
        val pass = etPass.text.toString()
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Email no válido"
            return false
        }
        if (pass.length < 6) {
            etPass.error = "Mínimo 6 caracteres"
            return false
        }
        return true
    }

    private fun irAHome() {
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)
        finish()
    }
}