package com.example.buskampus.ui

import android.os.Bundle
import android.text.InputType
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.example.buskampus.data.User
import com.example.buskampus.logic.AdminService
import com.example.buskampus.logic.AuthService
import kotlinx.coroutines.launch

class AdminSopirActivity : BaseListActivity() {

    private var daftar: List<User> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tvJudul.text = "Kelola Sopir"
        tvInfo.visibility = View.VISIBLE
        tvInfo.text = "Admin membuat akun sopir. Ketuk sopir untuk menghapus."

        btnTambah.visibility = View.VISIBLE
        btnTambah.text = "Tambah Sopir"
        btnTambah.setOnClickListener {
            Dialogs.form(
                this,
                "Tambah Akun Sopir",
                listOf(
                    Field("Nama sopir"),
                    Field("Email", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS),
                    Field("Nomor HP", InputType.TYPE_CLASS_PHONE),
                    Field("Password (minimal 6 karakter)", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
                )
            ) { isi ->
                lifecycleScope.launch {
                    val hasil = AuthService.tambahSopir(dao, isi[0], isi[1], isi[2], isi[3])
                    toast(hasil.pesan)
                    muat()
                }
            }
        }

        setOnItemClick { posisi ->
            val sopir = daftar.getOrNull(posisi)
            if (sopir != null) {
                Dialogs.konfirmasi(this, "Hapus sopir", "Hapus akun ${sopir.nama}?") {
                    lifecycleScope.launch {
                        val hasil = AdminService.hapusSopir(dao, sopir.id)
                        toast(hasil.pesan)
                        muat()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        muat()
    }

    private fun muat() {
        lifecycleScope.launch {
            daftar = dao.semuaSopir()
            isiList(daftar.map { "${it.nama}\n${it.email}\nHP: ${it.noHp}" })
        }
    }
}
