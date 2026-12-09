package com.example.buskampus.logic

import com.example.buskampus.data.AppDao
import com.example.buskampus.data.Bus
import com.example.buskampus.data.Jadwal
import com.example.buskampus.data.Role
import com.example.buskampus.data.Rute
import com.example.buskampus.data.User

/** Mengisi data contoh saat aplikasi pertama kali dijalankan (database masih kosong). */
object Seeder {

    suspend fun seedIfEmpty(dao: AppDao) {
        if (dao.hitungUser() > 0) return

        // ---- Akun demo ----
        dao.insertUser(User(nama = "Admin Bus", email = "admin@unsri.ac.id", passwordHash = Util.hash("admin123"), role = Role.ADMIN, noHp = "081200000001"))
        val sopir1 = dao.insertUser(User(nama = "Sopir Satu", email = "sopir1@unsri.ac.id", passwordHash = Util.hash("sopir123"), role = Role.SOPIR, noHp = "081200000002")).toInt()
        val sopir2 = dao.insertUser(User(nama = "Sopir Dua", email = "sopir2@unsri.ac.id", passwordHash = Util.hash("sopir123"), role = Role.SOPIR, noHp = "081200000003")).toInt()
        dao.insertUser(User(nama = "Mahasiswa Contoh", email = "mhs@unsri.ac.id", passwordHash = Util.hash("mhs123"), role = Role.MAHASISWA, noHp = "081200000004"))
        dao.insertUser(User(nama = "Dosen Contoh", email = "dosen@unsri.ac.id", passwordHash = Util.hash("dosen123"), role = Role.PEGAWAI, noHp = "081200000005"))

        // ---- Bus ----
        val bus1 = dao.insertBus(Bus(nama = "Bus Kampus 1", platNomor = "BG 1001 XX", kapasitas = 30)).toInt()
        val bus2 = dao.insertBus(Bus(nama = "Bus Kampus 2", platNomor = "BG 1002 XX", kapasitas = 20)).toInt()

        // ---- Rute (contoh, silakan diubah admin) ----
        val rute1 = dao.insertRute(Rute(nama = "Palembang (Bukit Besar) - Indralaya", tarif = 0)).toInt()
        val rute2 = dao.insertRute(Rute(nama = "Indralaya - Palembang (Bukit Besar)", tarif = 5000)).toInt()

        // ---- Jadwal contoh: besok dan lusa ----
        val besok = Util.tanggalOffset(1)
        val lusa = Util.tanggalOffset(2)
        dao.insertJadwal(Jadwal(ruteId = rute1, busId = bus1, sopirId = sopir1, tanggal = besok, jam = "07:00"))
        dao.insertJadwal(Jadwal(ruteId = rute2, busId = bus1, sopirId = sopir1, tanggal = besok, jam = "16:00"))
        dao.insertJadwal(Jadwal(ruteId = rute1, busId = bus2, sopirId = sopir2, tanggal = lusa, jam = "07:00"))
    }
}
