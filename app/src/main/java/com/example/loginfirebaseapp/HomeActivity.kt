package com.example.loginfirebaseapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser

        val tvEmail = findViewById<TextView>(R.id.tv_usuario_email)
        val btnLogout = findViewById<Button>(R.id.btn_logout)

        // Mostrar el email del usuario logueado
        tvEmail.text = user?.email ?: "Sin correo"

        // REQUISITO: Cerrar sesión de forma segura
        btnLogout.setOnClickListener {
            auth.signOut()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish() // Evita que el usuario regrese con el botón "atrás"
        }
    }
}