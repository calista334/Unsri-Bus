package com.example.buskampus.logic

import com.example.buskampus.data.AppDao
import com.example.buskampus.data.Booking
import com.example.buskampus.data.Metode
import com.example.buskampus.data.StatusBayar
import com.example.buskampus.data.StatusBooking
import com.example.buskampus.data.StatusJadwal

/** Semua aturan booking: dari mahasiswa/pegawai sampai persetujuan admin. */
object BookingService {

    // ---------------- Mahasiswa / Pegawai ----------------

    suspend fun buatBooking(
        dao: AppDao,
        atur: Pengaturan,
        userId: Int,
        jadwalId: Int,
        metode: String,
        referensi: String
    ): Hasil {
        val jadwal = dao.jadwalDetailById(jadwalId) ?: return Hasil(false, "Jadwal tidak ditemukan")

        if (jadwal.status != StatusJadwal.TERJADWAL) {
            return Hasil(false, "Jadwal ini sudah tidak menerima booking")
        }

        val batasBooking = Util.waktuMillis(jadwal.tanggal, jadwal.jam) - atur.tutupJam * 3_600_000L
        if (System.currentTimeMillis() > batasBooking) {
            return Hasil(false, "Booking sudah ditutup (${atur.tutupJam} jam sebelum berangkat)")
        }

        if (dao.hitungBookingUserDiJadwal(jadwalId, userId) > 0) {
            return Hasil(false, "Kamu sudah punya booking aktif di jadwal ini")
        }

        if (dao.hitungBookingAktifUser(userId) >= atur.maksBookingAktif) {
            return Hasil(false, "Batas booking aktif tercapai (maksimal ${atur.maksBookingAktif})")
        }

        if (dao.hitungTerisi(jadwalId) >= jadwal.kapasitas) {
            return Hasil(false, "Kursi sudah penuh")
        }

        val statusBayar = when {
            jadwal.tarif <= 0 -> StatusBayar.LUNAS
            metode == Metode.TRANSFER && referensi.isNotBlank() -> StatusBayar.MENUNGGU_VERIFIKASI
            else -> StatusBayar.BELUM_BAYAR
        }
        val metodeFinal = if (jadwal.tarif <= 0) Metode.GRATIS else metode

        dao.insertBooking(
            Booking(
                jadwalId = jadwalId,
                userId = userId,
                metodeBayar = metodeFinal,
                statusBayar = statusBayar,
                referensiBayar = referensi.trim()
            )
        )
        return Hasil(true, "Booking terkirim, menunggu persetujuan admin")
    }

    suspend fun batalkan(dao: AppDao, userId: Int, bookingId: Int): Hasil {
        val b = dao.bookingDetailById(bookingId) ?: return Hasil(false, "Booking tidak ditemukan")
        if (b.userId != userId) return Hasil(false, "Ini bukan booking kamu")
        val aktif = b.status == StatusBooking.MENUNGGU || b.status == StatusBooking.DISETUJUI
        if (!aktif) return Hasil(false, "Booking ini tidak bisa dibatalkan")
        if (b.statusJadwal != StatusJadwal.TERJADWAL) return Hasil(false, "Bus sudah berangkat, booking tidak bisa dibatalkan")
        dao.ubahStatusBooking(bookingId, StatusBooking.DIBATALKAN)
        return Hasil(true, "Booking dibatalkan")
    }

    /** Pengguna mengirim / mengubah nomor referensi transfer. */
    suspend fun kirimReferensi(dao: AppDao, userId: Int, bookingId: Int, referensi: String): Hasil {
        val b = dao.bookingDetailById(bookingId) ?: return Hasil(false, "Booking tidak ditemukan")
        if (b.userId != userId) return Hasil(false, "Ini bukan booking kamu")
        if (referensi.isBlank()) return Hasil(false, "Referensi transfer tidak boleh kosong")
        if (b.statusBayar == StatusBayar.LUNAS) return Hasil(false, "Pembayaran sudah lunas")
        val aktif = b.status == StatusBooking.MENUNGGU || b.status == StatusBooking.DISETUJUI
        if (!aktif) return Hasil(false, "Booking ini sudah tidak aktif")
        dao.ubahPembayaran(bookingId, Metode.TRANSFER, StatusBayar.MENUNGGU_VERIFIKASI, referensi.trim())
        return Hasil(true, "Bukti pembayaran terkirim, menunggu verifikasi admin")
    }

    // ---------------- Admin ----------------

    suspend fun setujui(dao: AppDao, atur: Pengaturan, bookingId: Int): Hasil {
        val b = dao.bookingDetailById(bookingId) ?: return Hasil(false, "Booking tidak ditemukan")
        if (b.status != StatusBooking.MENUNGGU) return Hasil(false, "Booking ini sudah diproses")
        if (atur.wajibLunas && b.tarif > 0 && b.statusBayar != StatusBayar.LUNAS) {
            return Hasil(false, "Aturan aktif: pembayaran harus lunas sebelum disetujui")
        }
        dao.ubahStatusBooking(bookingId, StatusBooking.DISETUJUI)
        return Hasil(true, "Booking disetujui")
    }

    suspend fun tolak(dao: AppDao, bookingId: Int): Hasil {
        val b = dao.bookingDetailById(bookingId) ?: return Hasil(false, "Booking tidak ditemukan")
        if (b.status != StatusBooking.MENUNGGU) return Hasil(false, "Booking ini sudah diproses")
        dao.ubahStatusBooking(bookingId, StatusBooking.DITOLAK)
        return Hasil(true, "Booking ditolak")
    }

    suspend fun tandaiLunas(dao: AppDao, bookingId: Int): Hasil {
        val b = dao.bookingDetailById(bookingId) ?: return Hasil(false, "Booking tidak ditemukan")
        if (b.statusBayar == StatusBayar.LUNAS) return Hasil(false, "Sudah lunas")
        dao.ubahPembayaran(bookingId, b.metodeBayar, StatusBayar.LUNAS, b.referensiBayar)
        return Hasil(true, "Pembayaran ditandai lunas")
    }
}
