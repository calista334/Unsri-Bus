package com.example.buskampus.ui

import com.example.buskampus.data.BookingDetail
import com.example.buskampus.data.JadwalDetail
import com.example.buskampus.data.Metode
import com.example.buskampus.data.Role
import com.example.buskampus.logic.Util

/** Mengubah data jadwal/booking menjadi kartu berwarna untuk ditampilkan. */
object KartuFormat {

    fun jadwal(j: JadwalDetail, tampilSopir: Boolean): Kartu {
        val sisa = j.kapasitas - j.terisi
        val sb = StringBuilder()
        sb.append("${j.tanggal}  pukul ${j.jam}\n")
        sb.append("Bus: ${j.busNama} (${j.platNomor})\n")
        if (tampilSopir) sb.append("Sopir: ${j.sopirNama}\n")
        sb.append("Tarif: ${Util.rupiah(j.tarif)}\n")
        sb.append("Kursi terisi ${j.terisi}/${j.kapasitas} (sisa $sisa)")
        return Kartu(
            judul = j.ruteNama,
            isi = sb.toString(),
            badge1 = Warna.jadwal(j.status)
        )
    }

    fun booking(b: BookingDetail, untukAdmin: Boolean): Kartu {
        val sb = StringBuilder()
        if (untukAdmin) {
            sb.append("${b.namaUser} (${Role.label(b.roleUser)})\n")
            if (b.noHpUser.isNotBlank()) sb.append("HP: ${b.noHpUser}\n")
        }
        sb.append("${b.tanggal}  pukul ${b.jam}\n")
        sb.append("Bayar: ${Util.rupiah(b.tarif)} - ${Metode.label(b.metodeBayar)}")
        if (b.referensiBayar.isNotBlank()) sb.append("\nReferensi: ${b.referensiBayar}")
        return Kartu(
            judul = "#${b.id}  ${b.ruteNama}",
            isi = sb.toString(),
            badge1 = Warna.booking(b.status),
            badge2 = Warna.bayar(b.statusBayar)
        )
    }

    fun penumpang(nomor: Int, b: BookingDetail): Kartu {
        val sb = StringBuilder()
        sb.append(Role.label(b.roleUser))
        if (b.noHpUser.isNotBlank()) sb.append("\nHP: ${b.noHpUser}")
        return Kartu(
            judul = "$nomor. ${b.namaUser}",
            isi = sb.toString(),
            badge1 = Warna.bayar(b.statusBayar)
        )
    }
}
