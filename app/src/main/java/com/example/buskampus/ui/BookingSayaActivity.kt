package com.example.buskampus.ui

import android.os.Bundle
import android.text.InputType
import androidx.lifecycle.lifecycleScope
import com.example.buskampus.data.BookingDetail
import com.example.buskampus.data.StatusBayar
import com.example.buskampus.data.StatusBooking
import com.example.buskampus.data.StatusJadwal
import com.example.buskampus.logic.BookingService
import com.example.buskampus.logic.Session
import kotlinx.coroutines.launch

/** Riwayat booking milik pengguna yang sedang login. */
class BookingSayaActivity : BaseListActivity() {

    private var daftar: List<BookingDetail> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tvJudul.text = "Booking Saya"
        btnKembali.text = "Kembali"

        setOnItemClick { posisi ->
            val booking = daftar.getOrNull(posisi)
            if (booking != null) tampilkanAksi(booking)
        }
    }

    override fun onResume() {
        super.onResume()
        muat()
    }

    private fun muat() {
        lifecycleScope.launch {
            daftar = dao.bookingByUser(Session.userId(this@BookingSayaActivity))
            isiKartu(daftar.map { KartuFormat.booking(it, untukAdmin = false) })
        }
    }

    private fun tampilkanAksi(b: BookingDetail) {
        val aktif = b.status == StatusBooking.MENUNGGU || b.status == StatusBooking.DISETUJUI
        val opsi = mutableListOf<String>()
        if (aktif && b.statusJadwal == StatusJadwal.TERJADWAL) opsi.add("Batalkan booking")
        if (aktif && b.tarif > 0 && b.statusBayar != StatusBayar.LUNAS) opsi.add("Kirim / ubah referensi transfer")

        if (opsi.isEmpty()) {
            toast("Tidak ada aksi untuk booking ini")
            return
        }

        Dialogs.pilih(this, "Booking #${b.id}", opsi) { indeks ->
            if (opsi[indeks] == "Batalkan booking") {
                Dialogs.konfirmasi(this, "Batalkan booking", "Yakin batalkan booking #${b.id}?") {
                    batalkan(b)
                }
            } else {
                Dialogs.form(
                    this,
                    "Referensi transfer",
                    listOf(Field("No. referensi / keterangan transfer", InputType.TYPE_CLASS_TEXT, b.referensiBayar))
                ) { isi ->
                    kirimReferensi(b, isi[0])
                }
            }
        }
    }

    private fun batalkan(b: BookingDetail) {
        lifecycleScope.launch {
            val hasil = BookingService.batalkan(dao, Session.userId(this@BookingSayaActivity), b.id)
            toast(hasil.pesan)
            muat()
        }
    }

    private fun kirimReferensi(b: BookingDetail, referensi: String) {
        lifecycleScope.launch {
            val hasil = BookingService.kirimReferensi(dao, Session.userId(this@BookingSayaActivity), b.id, referensi)
            toast(hasil.pesan)
            muat()
        }
    }
}
