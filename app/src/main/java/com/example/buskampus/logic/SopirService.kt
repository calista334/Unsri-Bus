package com.example.buskampus.logic

import com.example.buskampus.data.AppDao
import com.example.buskampus.data.StatusJadwal

/** Aksi yang boleh dilakukan sopir pada jadwalnya sendiri. */
object SopirService {

    suspend fun mulaiTrip(dao: AppDao, sopirId: Int, jadwalId: Int): Hasil {
        val jadwal = dao.cariJadwal(jadwalId) ?: return Hasil(false, "Jadwal tidak ditemukan")
        if (jadwal.sopirId != sopirId) return Hasil(false, "Ini bukan jadwal kamu")
        if (jadwal.status != StatusJadwal.TERJADWAL) return Hasil(false, "Trip ini sudah dimulai atau selesai")
        dao.ubahStatusJadwal(jadwalId, StatusJadwal.BERJALAN)
        return Hasil(true, "Trip dimulai")
    }

    suspend fun selesaiTrip(dao: AppDao, sopirId: Int, jadwalId: Int): Hasil {
        val jadwal = dao.cariJadwal(jadwalId) ?: return Hasil(false, "Jadwal tidak ditemukan")
        if (jadwal.sopirId != sopirId) return Hasil(false, "Ini bukan jadwal kamu")
        if (jadwal.status != StatusJadwal.BERJALAN) return Hasil(false, "Trip belum dimulai")
        dao.ubahStatusJadwal(jadwalId, StatusJadwal.SELESAI)
        return Hasil(true, "Trip selesai")
    }
}
