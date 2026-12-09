package com.example.buskampus.ui

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import com.example.buskampus.R
import com.example.buskampus.logic.Pengaturan

/** Admin: mengatur aturan sistem booking. */
class AdminPengaturanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan)

        val atur = Pengaturan(this)
        val etTutupJam = findViewById<EditText>(R.id.etTutupJam)
        val etMaks = findViewById<EditText>(R.id.etMaks)
        val cbWajibLunas = findViewById<CheckBox>(R.id.cbWajibLunas)
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)
        val btnKembali = findViewById<Button>(R.id.btnKembali)

        etTutupJam.setText(atur.tutupJam.toString())
        etMaks.setText(atur.maksBookingAktif.toString())
        cbWajibLunas.isChecked = atur.wajibLunas

        btnKembali.setOnClickListener { finish() }

        btnSimpan.setOnClickListener {
            val tutupJam = etTutupJam.text.toString().trim().toIntOrNull()
            val maks = etMaks.text.toString().trim().toIntOrNull()

            if (tutupJam == null || tutupJam < 0) {
                toast("Jam penutupan harus angka 0 atau lebih")
                return@setOnClickListener
            }
            if (maks == null || maks < 1) {
                toast("Maksimal booking harus angka minimal 1")
                return@setOnClickListener
            }

            atur.tutupJam = tutupJam
            atur.maksBookingAktif = maks
            atur.wajibLunas = cbWajibLunas.isChecked
            toast("Aturan disimpan")
        }
    }
}
