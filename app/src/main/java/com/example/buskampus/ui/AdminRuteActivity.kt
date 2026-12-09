package com.example.buskampus.ui

import android.os.Bundle
import android.text.InputType
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.example.buskampus.data.Rute
import com.example.buskampus.logic.AdminService
import com.example.buskampus.logic.Util
import kotlinx.coroutines.launch

class AdminRuteActivity : BaseListActivity() {

    private var daftar: List<Rute> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tvJudul.text = "Kelola Rute dan Tarif"
        tvInfo.visibility = View.VISIBLE
        tvInfo.text = "Tarif 0 berarti gratis. Ketuk rute untuk menghapus."

        btnTambah.visibility = View.VISIBLE
        btnTambah.text = "Tambah Rute"
        btnTambah.setOnClickListener {
            Dialogs.form(
                this,
                "Tambah Rute",
                listOf(
                    Field("Nama rute (contoh: Kampus A - Kampus B)"),
                    Field("Tarif dalam rupiah (0 = gratis)", InputType.TYPE_CLASS_NUMBER)
                )
            ) { isi ->
                lifecycleScope.launch {
                    val hasil = AdminService.tambahRute(dao, isi[0], isi[1])
                    toast(hasil.pesan)
                    muat()
                }
            }
        }

        setOnItemClick { posisi ->
            val rute = daftar.getOrNull(posisi)
            if (rute != null) {
                Dialogs.konfirmasi(this, "Hapus rute", "Hapus rute ${rute.nama}?") {
                    lifecycleScope.launch {
                        val hasil = AdminService.hapusRute(dao, rute.id)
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
            daftar = dao.semuaRute()
            isiList(daftar.map { "${it.nama}\nTarif: ${Util.rupiah(it.tarif)}" })
        }
    }
}
