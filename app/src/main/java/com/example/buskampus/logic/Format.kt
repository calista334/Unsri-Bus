package com.example.buskampus.logic

import com.example.buskampus.data.BookingDetail
import com.example.buskampus.data.JadwalDetail
import com.example.buskampus.data.Metode
import com.example.buskampus.data.Role
import com.example.buskampus.data.StatusBayar
import com.example.buskampus.data.StatusBooking
import com.example.buskampus.data.StatusJadwal

/** Mengubah data menjadi teks untuk ditampilkan di daftar. */
object Format {

    fun jadwal(j: JadwalDetail, tampilSopir: Boolean = true): String {
        val sisa = j.kapasitas - j.terisi
        val sb = StringBuilder()
        sb.append("${j.tanggal} ${j.jam}  |  ${StatusJadwal.label(j.status)}\n")
        sb.append("${j.ruteNama}\n")
        sb.append("Bus: ${j.busNama} (${j.platNomor})\n")
        if (tampilSopir) sb.append("Sopir: ${j.sopirNama}\n")
        sb.append("Tarif: ${Util.rupiah(j.tarif)}\n")
        sb.append("Kursi terisi: ${j.terisi}/${j.kapasitas} (sisa $sisa)")
        return sb.toString()
    }

    /** untukAdmin = true menambahkan nama penumpang dan nomor HP. */
    fun booking(b: BookingDetail, untukAdmin: Boolean): String {
        val sb = StringBuilder()
        sb.append("Booking #${b.id}  |  ${StatusBooking.label(b.status)}\n")
        if (untukAdmin) {
            sb.append("${b.namaUser} (${Role.label(b.roleUser)})\n")
            if (b.noHpUser.isNotBlank()) sb.append("HP: ${b.noHpUser}\n")
        }
        sb.append("${b.ruteNama}\n")
        sb.append("${b.tanggal} ${b.jam}\n")
        sb.append("Bayar: ${Util.rupiah(b.tarif)} - ${Metode.label(b.metodeBayar)} - ${StatusBayar.label(b.statusBayar)}")
        if (b.referensiBayar.isNotBlank()) sb.append("\nReferensi: ${b.referensiBayar}")
        return sb.toString()
    }

    fun penumpang(nomor: Int, b: BookingDetail): String {
        val sb = StringBuilder()
        sb.append("$nomor. ${b.namaUser} (${Role.label(b.roleUser)})")
        if (b.noHpUser.isNotBlank()) sb.append("\n    HP: ${b.noHpUser}")
        return sb.toString()
    }
}
