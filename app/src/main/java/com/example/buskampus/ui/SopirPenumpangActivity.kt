package com.example.buskampus.ui

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.example.buskampus.data.Role
import com.example.buskampus.data.StatusJadwal
import com.example.buskampus.logic.Format
import com.example.buskampus.logic.Hasil
import com.example.buskampus.logic.Session
import com.example.buskampus.logic.SopirService
import kotlinx.coroutines.launch

/**
 * Daftar penumpang (booking yang sudah disetujui) untuk satu jadwal.
 * Sopir melihat tombol Mulai/Selesai Trip. Admin hanya melihat daftar.
 */
class SopirPenumpangActivity : BaseListActivity() {

    companion object {
        const val EXTRA_JADWAL_ID = "jadwal_id"
    }

    private var jadwalId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        jadwalId = intent.getIntExtra(EXTRA_JADWAL_ID, -1)
        if (jadwalId < 0) {
            toast("Jadwal tidak valid")
            finish()
            return
        }

        tvJudul.text = "Daftar Penumpang"
        tvInfo.visibility = View.VISIBLE
        btnKembali.text = "Kembali"

        if (Session.role(this) == Role.SOPIR) {
            btnAksi1.visibility = View.VISIBLE
            btnAksi1.text = "Mulai Trip"
            btnAksi1.setOnClickListener {
                jalankan { SopirService.mulaiTrip(dao, Session.userId(this), jadwalId) }
            }

            btnAksi2.visibility = View.VISIBLE
            btnAksi2.text = "Selesai Trip"
            btnAksi2.setOnClickListener {
                jalankan { SopirService.selesaiTrip(dao, Session.userId(this), jadwalId) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (jadwalId >= 0) muat()
    }

    private fun muat() {
        lifecycleScope.launch {
            val jadwal = dao.jadwalDetailById(jadwalId)
            if (jadwal != null) {
                tvInfo.text = Format.jadwal(jadwal, tampilSopir = true)
                btnAksi1.isEnabled = jadwal.status == StatusJadwal.TERJADWAL
                btnAksi2.isEnabled = jadwal.status == StatusJadwal.BERJALAN
            }
            val penumpang = dao.penumpangJadwal(jadwalId)
            isiKartu(penumpang.mapIndexed { indeks, b -> KartuFormat.penumpang(indeks + 1, b) })
        }
    }

    private fun jalankan(aksi: suspend () -> Hasil) {
        lifecycleScope.launch {
            val hasil = aksi()
            toast(hasil.pesan)
            muat()
        }
    }
}
