package com.example.buskampus.ui

import android.os.Bundle
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.example.buskampus.data.BookingDetail
import com.example.buskampus.data.StatusBayar
import com.example.buskampus.data.StatusBooking
import com.example.buskampus.logic.BookingService
import kotlinx.coroutines.launch

/** Admin: melihat semua booking dan pembayaran, lalu menyetujui/menolak/menandai lunas. */
class AdminBookingActivity : BaseListActivity() {

    private var semua: List<BookingDetail> = emptyList()
    private var tampil: List<BookingDetail> = emptyList()
    private var hanyaMenunggu = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tvJudul.text = "Daftar Booking"
        tvInfo.visibility = View.VISIBLE
        tvInfo.text = "Ketuk booking untuk menyetujui, menolak, atau tandai lunas."

        btnAksi1.visibility = View.VISIBLE
        btnAksi1.text = "Filter: Semua"
        btnAksi1.setOnClickListener {
            hanyaMenunggu = !hanyaMenunggu
            btnAksi1.text = if (hanyaMenunggu) "Filter: Menunggu" else "Filter: Semua"
            terapkanFilter()
        }

        setOnItemClick { posisi ->
            val booking = tampil.getOrNull(posisi)
            if (booking != null) tampilkanAksi(booking)
        }
    }

    override fun onResume() {
        super.onResume()
        muat()
    }

    private fun muat() {
        lifecycleScope.launch {
            semua = dao.semuaBookingDetail()
            terapkanFilter()
        }
    }

    private fun terapkanFilter() {
        tampil = if (hanyaMenunggu) semua.filter { it.status == StatusBooking.MENUNGGU } else semua
        isiKartu(tampil.map { KartuFormat.booking(it, untukAdmin = true) })
    }

    private fun tampilkanAksi(b: BookingDetail) {
        val opsi = mutableListOf<String>()
        if (b.status == StatusBooking.MENUNGGU) {
            opsi.add("Setujui booking")
            opsi.add("Tolak booking")
        }
        if (b.tarif > 0 && b.statusBayar != StatusBayar.LUNAS) {
            opsi.add("Tandai pembayaran LUNAS")
        }

        if (opsi.isEmpty()) {
            toast("Tidak ada aksi untuk booking ini")
            return
        }

        Dialogs.pilih(this, "Booking #${b.id} - ${b.namaUser}", opsi) { indeks ->
            when (opsi[indeks]) {
                "Setujui booking" -> jalankan { BookingService.setujui(dao, atur, b.id) }
                "Tolak booking" -> Dialogs.konfirmasi(this, "Tolak booking", "Tolak booking #${b.id}?") {
                    jalankan { BookingService.tolak(dao, b.id) }
                }
                else -> jalankan { BookingService.tandaiLunas(dao, b.id) }
            }
        }
    }

    private fun jalankan(aksi: suspend () -> com.example.buskampus.logic.Hasil) {
        lifecycleScope.launch {
            val hasil = aksi()
            toast(hasil.pesan)
            muat()
        }
    }
}
