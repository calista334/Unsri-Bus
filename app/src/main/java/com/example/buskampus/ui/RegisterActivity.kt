package com.example.buskampus.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.buskampus.R
import com.example.buskampus.data.AppDatabase
import com.example.buskampus.data.Role
import com.example.buskampus.logic.AuthService
import com.example.buskampus.logic.Seeder
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etNama = findViewById<EditText>(R.id.etNama)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etNoHp = findViewById<EditText>(R.id.etNoHp)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val rgRole = findViewById<RadioGroup>(R.id.rgRole)
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)
        val btnKembali = findViewById<Button>(R.id.btnKembali)

        val dao = AppDatabase.get(this).dao()

        btnKembali.setOnClickListener { finish() }

        btnSimpan.setOnClickListener {
            val role = if (rgRole.checkedRadioButtonId == R.id.rbPegawai) Role.PEGAWAI else Role.MAHASISWA
            lifecycleScope.launch {
                // Pastikan akun admin/sopir contoh sudah ada sebelum akun pertama dibuat
                Seeder.seedIfEmpty(dao)
                val hasil = AuthService.daftar(
                    dao,
                    etNama.text.toString(),
                    etEmail.text.toString(),
                    etPassword.text.toString(),
                    etNoHp.text.toString(),
                    role
                )
                toast(hasil.pesan)
                if (hasil.ok) finish()
            }
        }
    }
}
