package com.example.buskampus.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.buskampus.R
import com.example.buskampus.data.AppDatabase
import com.example.buskampus.data.Role
import com.example.buskampus.logic.AuthService
import com.example.buskampus.logic.Seeder
import com.example.buskampus.logic.Session
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sudah login sebelumnya? Langsung ke beranda sesuai peran.
        if (Session.userId(this) > 0) {
            bukaBeranda(Session.role(this))
            return
        }

        setContentView(R.layout.activity_login)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        val btnMasuk = findViewById<Button>(R.id.btnMasuk)
        val btnDaftar = findViewById<Button>(R.id.btnDaftar)

        val dao = AppDatabase.get(this).dao()


        btnMasuk.setOnClickListener {
            val email = etEmail.text.toString()
            val password = etPassword.text.toString()
            if (email.isBlank() || password.isEmpty()) {
                toast("Email dan password wajib diisi")
                return@setOnClickListener
            }
            lifecycleScope.launch {
                // Isi data contoh saat database masih kosong (hanya pertama kali)
                Seeder.seedIfEmpty(dao)
                val user = AuthService.login(dao, email, password)
                if (user == null) {
                    toast("Email atau password salah")
                } else {
                    Session.simpan(this@LoginActivity, user)
                    bukaBeranda(user.role)
                }
            }
        }

        btnDaftar.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun bukaBeranda(role: String) {
        val tujuan = when (role) {
            Role.ADMIN -> AdminHomeActivity::class.java
            Role.SOPIR -> SopirHomeActivity::class.java
            else -> UserHomeActivity::class.java
        }
        startActivity(Intent(this, tujuan))
        finish()
    }
}
