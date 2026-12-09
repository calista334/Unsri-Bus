package com.example.buskampus.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// ====================== KONSTANTA ======================

object Role {
    const val MAHASISWA = "MAHASISWA"
    const val PEGAWAI = "PEGAWAI"   // dosen, staf, dll
    const val ADMIN = "ADMIN"
    const val SOPIR = "SOPIR"

    fun label(role: String): String = when (role) {
        MAHASISWA -> "Mahasiswa"
        PEGAWAI -> "Pegawai/Dosen"
        ADMIN -> "Admin"
        SOPIR -> "Sopir"
        else -> role
    }
}

object StatusBooking {
    const val MENUNGGU = "MENUNGGU"
    const val DISETUJUI = "DISETUJUI"
    const val DITOLAK = "DITOLAK"
    const val DIBATALKAN = "DIBATALKAN"

    fun label(s: String): String = when (s) {
        MENUNGGU -> "Menunggu persetujuan"
        DISETUJUI -> "Disetujui"
        DITOLAK -> "Ditolak"
        DIBATALKAN -> "Dibatalkan"
        else -> s
    }
}

object StatusBayar {
    const val BELUM_BAYAR = "BELUM_BAYAR"
    const val MENUNGGU_VERIFIKASI = "MENUNGGU_VERIFIKASI"
    const val LUNAS = "LUNAS"

    fun label(s: String): String = when (s) {
        BELUM_BAYAR -> "Belum bayar"
        MENUNGGU_VERIFIKASI -> "Menunggu verifikasi"
        LUNAS -> "Lunas"
        else -> s
    }
}

object StatusJadwal {
    const val TERJADWAL = "TERJADWAL"
    const val BERJALAN = "BERJALAN"
    const val SELESAI = "SELESAI"

    fun label(s: String): String = when (s) {
        TERJADWAL -> "Terjadwal"
        BERJALAN -> "Sedang berjalan"
        SELESAI -> "Selesai"
        else -> s
    }
}

object Metode {
    const val TUNAI = "TUNAI"
    const val TRANSFER = "TRANSFER"
    const val GRATIS = "GRATIS"

    fun label(s: String): String = when (s) {
        TUNAI -> "Tunai"
        TRANSFER -> "Transfer"
        GRATIS -> "Gratis"
        else -> s
    }
}

// ====================== TABEL ======================

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val email: String,
    val passwordHash: String,
    val role: String,
    val noHp: String = ""
)

@Entity(tableName = "bus")
data class Bus(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val platNomor: String,
    val kapasitas: Int
)

@Entity(tableName = "rute")
data class Rute(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nama: String,
    val tarif: Int            // 0 = gratis
)

@Entity(tableName = "jadwal")
data class Jadwal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ruteId: Int,
    val busId: Int,
    val sopirId: Int,
    val tanggal: String,      // format yyyy-MM-dd
    val jam: String,          // format HH:mm
    val status: String = StatusJadwal.TERJADWAL
)

@Entity(tableName = "booking")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val jadwalId: Int,
    val userId: Int,
    val status: String = StatusBooking.MENUNGGU,
    val metodeBayar: String,
    val statusBayar: String,
    val referensiBayar: String = "",
    val dibuatPada: Long = System.currentTimeMillis()
)

// ====================== HASIL QUERY GABUNGAN (bukan tabel) ======================

data class JadwalDetail(
    val id: Int,
    val tanggal: String,
    val jam: String,
    val status: String,
    val ruteNama: String,
    val tarif: Int,
    val busNama: String,
    val platNomor: String,
    val kapasitas: Int,
    val sopirNama: String,
    val terisi: Int
)

data class BookingDetail(
    val id: Int,
    val jadwalId: Int,
    val userId: Int,
    val status: String,
    val metodeBayar: String,
    val statusBayar: String,
    val referensiBayar: String,
    val namaUser: String,
    val roleUser: String,
    val noHpUser: String,
    val ruteNama: String,
    val tarif: Int,
    val tanggal: String,
    val jam: String,
    val statusJadwal: String
)
