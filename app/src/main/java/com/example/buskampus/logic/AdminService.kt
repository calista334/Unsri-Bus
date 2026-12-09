package com.example.buskampus.logic

import com.example.buskampus.data.AppDao
import com.example.buskampus.data.Bus
import com.example.buskampus.data.Jadwal
import com.example.buskampus.data.Rute
import com.example.buskampus.data.StatusJadwal

/** Pengelolaan data master oleh admin: bus, rute, sopir, dan jadwal. */
object AdminService {

    // ---------------- BUS ----------------
    suspend fun tambahBus(dao: AppDao, nama: String, plat: String, kapasitasTeks: String): Hasil {
        val kapasitas = kapasitasTeks.trim().toIntOrNull()
        if (nama.isBlank()) return Hasil(false, "Nama bus wajib diisi")
        if (plat.isBlank()) return Hasil(false, "Plat nomor wajib diisi")
        if (kapasitas == null || kapasitas < 1) return Hasil(false, "Kapasitas harus angka minimal 1")
        dao.insertBus(Bus(nama = nama.trim(), platNomor = plat.trim().uppercase(), kapasitas = kapasitas))
        return Hasil(true, "Bus ditambahkan")
    }

    suspend fun hapusBus(dao: AppDao, id: Int): Hasil {
        if (dao.hitungJadwalBus(id) > 0) return Hasil(false, "Bus masih dipakai di jadwal, hapus jadwalnya dulu")
        dao.hapusBus(id)
        return Hasil(true, "Bus dihapus")
    }

    // ---------------- RUTE ----------------
    suspend fun tambahRute(dao: AppDao, nama: String, tarifTeks: String): Hasil {
        val tarif = tarifTeks.trim().toIntOrNull()
        if (nama.isBlank()) return Hasil(false, "Nama rute wajib diisi")
        if (tarif == null || tarif < 0) return Hasil(false, "Tarif harus angka (0 = gratis)")
        dao.insertRute(Rute(nama = nama.trim(), tarif = tarif))
        return Hasil(true, "Rute ditambahkan")
    }

    suspend fun hapusRute(dao: AppDao, id: Int): Hasil {
        if (dao.hitungJadwalRute(id) > 0) return Hasil(false, "Rute masih dipakai di jadwal, hapus jadwalnya dulu")
        dao.hapusRute(id)
        return Hasil(true, "Rute dihapus")
    }

    // ---------------- SOPIR ----------------
    suspend fun hapusSopir(dao: AppDao, id: Int): Hasil {
        if (dao.hitungJadwalSopir(id) > 0) return Hasil(false, "Sopir masih punya jadwal, hapus jadwalnya dulu")
        dao.hapusUser(id)
        return Hasil(true, "Sopir dihapus")
    }

    // ---------------- JADWAL ----------------
    suspend fun tambahJadwal(
        dao: AppDao,
        ruteId: Int,
        busId: Int,
        sopirId: Int,
        tanggal: String,
        jam: String
    ): Hasil {
        val tgl = tanggal.trim()
        val jm = jam.trim()
        if (!Util.tanggalValid(tgl)) return Hasil(false, "Tanggal harus berformat yyyy-MM-dd, contoh 2026-12-10")
        if (!Util.jamValid(jm)) return Hasil(false, "Jam harus berformat HH:mm, contoh 07:30")
        if (dao.hitungBentrokBus(busId, tgl, jm) > 0) return Hasil(false, "Bus ini sudah dipakai di tanggal dan jam yang sama")
        if (dao.hitungBentrokSopir(sopirId, tgl, jm) > 0) return Hasil(false, "Sopir ini sudah bertugas di tanggal dan jam yang sama")
        dao.insertJadwal(Jadwal(ruteId = ruteId, busId = busId, sopirId = sopirId, tanggal = tgl, jam = jm))
        return Hasil(true, "Jadwal ditambahkan")
    }

    suspend fun hapusJadwal(dao: AppDao, id: Int): Hasil {
        val jadwal = dao.cariJadwal(id) ?: return Hasil(false, "Jadwal tidak ditemukan")
        if (jadwal.status == StatusJadwal.BERJALAN) return Hasil(false, "Bus sedang berjalan, jadwal tidak bisa dihapus")
        dao.hapusBookingByJadwal(id)
        dao.hapusJadwal(id)
        return Hasil(true, "Jadwal dan booking terkait dihapus")
    }
}
