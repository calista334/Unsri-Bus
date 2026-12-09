package com.example.buskampus.ui

import android.os.Bundle
import android.text.InputType
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.example.buskampus.data.Bus
import com.example.buskampus.logic.AdminService
import kotlinx.coroutines.launch

class AdminBusActivity : BaseListActivity() {

    private var daftar: List<Bus> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tvJudul.text = "Kelola Bus"
        tvInfo.visibility = View.VISIBLE
        tvInfo.text = "Ketuk bus untuk menghapus."

        btnTambah.visibility = View.VISIBLE
        btnTambah.text = "Tambah Bus"
        btnTambah.setOnClickListener {
            Dialogs.form(
                this,
                "Tambah Bus",
                listOf(
                    Field("Nama bus (contoh: Bus Kampus 3)"),
                    Field("Plat nomor (contoh: BG 1003 XX)"),
                    Field("Kapasitas kursi", InputType.TYPE_CLASS_NUMBER)
                )
            ) { isi ->
                lifecycleScope.launch {
                    val hasil = AdminService.tambahBus(dao, isi[0], isi[1], isi[2])
                    toast(hasil.pesan)
                    muat()
                }
            }
        }

        setOnItemClick { posisi ->
            val bus = daftar.getOrNull(posisi)
            if (bus != null) {
                Dialogs.konfirmasi(this, "Hapus bus", "Hapus ${bus.nama}?") {
                    lifecycleScope.launch {
                        val hasil = AdminService.hapusBus(dao, bus.id)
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
            daftar = dao.semuaBus()
            isiList(daftar.map { "${it.nama}\nPlat: ${it.platNomor}\nKapasitas: ${it.kapasitas} kursi" })
        }
    }
}
