package com.example.buskampus.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface AppDao {

    // ---------------- USER ----------------
    @Insert
    suspend fun insertUser(user: User): Long

    @Query("SELECT COUNT(*) FROM users")
    suspend fun hitungUser(): Int

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun cariUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun cariUserById(id: Int): User?

    @Query("SELECT * FROM users WHERE role = 'SOPIR' ORDER BY nama")
    suspend fun semuaSopir(): List<User>

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun hapusUser(id: Int)

    // ---------------- BUS ----------------
    @Insert
    suspend fun insertBus(bus: Bus): Long

    @Query("SELECT * FROM bus ORDER BY nama")
    suspend fun semuaBus(): List<Bus>

    @Query("DELETE FROM bus WHERE id = :id")
    suspend fun hapusBus(id: Int)

    @Query("SELECT COUNT(*) FROM jadwal WHERE busId = :busId")
    suspend fun hitungJadwalBus(busId: Int): Int

    // ---------------- RUTE ----------------
    @Insert
    suspend fun insertRute(rute: Rute): Long

    @Query("SELECT * FROM rute ORDER BY nama")
    suspend fun semuaRute(): List<Rute>

    @Query("DELETE FROM rute WHERE id = :id")
    suspend fun hapusRute(id: Int)

    @Query("SELECT COUNT(*) FROM jadwal WHERE ruteId = :ruteId")
    suspend fun hitungJadwalRute(ruteId: Int): Int

    // ---------------- JADWAL ----------------
    @Insert
    suspend fun insertJadwal(jadwal: Jadwal): Long

    @Query("SELECT * FROM jadwal WHERE id = :id LIMIT 1")
    suspend fun cariJadwal(id: Int): Jadwal?

    @Query("UPDATE jadwal SET status = :status WHERE id = :id")
    suspend fun ubahStatusJadwal(id: Int, status: String)

    @Query("DELETE FROM jadwal WHERE id = :id")
    suspend fun hapusJadwal(id: Int)

    @Query("SELECT COUNT(*) FROM jadwal WHERE sopirId = :sopirId")
    suspend fun hitungJadwalSopir(sopirId: Int): Int

    @Query("SELECT COUNT(*) FROM jadwal WHERE busId = :busId AND tanggal = :tanggal AND jam = :jam")
    suspend fun hitungBentrokBus(busId: Int, tanggal: String, jam: String): Int

    @Query("SELECT COUNT(*) FROM jadwal WHERE sopirId = :sopirId AND tanggal = :tanggal AND jam = :jam")
    suspend fun hitungBentrokSopir(sopirId: Int, tanggal: String, jam: String): Int

    @Query(
        """
        SELECT j.id AS id, j.tanggal AS tanggal, j.jam AS jam, j.status AS status,
               r.nama AS ruteNama, r.tarif AS tarif,
               b.nama AS busNama, b.platNomor AS platNomor, b.kapasitas AS kapasitas,
               u.nama AS sopirNama,
               (SELECT COUNT(*) FROM booking k
                  WHERE k.jadwalId = j.id AND k.status IN ('MENUNGGU','DISETUJUI')) AS terisi
        FROM jadwal j
        JOIN rute r ON r.id = j.ruteId
        JOIN bus b ON b.id = j.busId
        JOIN users u ON u.id = j.sopirId
        ORDER BY j.tanggal, j.jam
        """
    )
    suspend fun semuaJadwalDetail(): List<JadwalDetail>

    @Query(
        """
        SELECT j.id AS id, j.tanggal AS tanggal, j.jam AS jam, j.status AS status,
               r.nama AS ruteNama, r.tarif AS tarif,
               b.nama AS busNama, b.platNomor AS platNomor, b.kapasitas AS kapasitas,
               u.nama AS sopirNama,
               (SELECT COUNT(*) FROM booking k
                  WHERE k.jadwalId = j.id AND k.status IN ('MENUNGGU','DISETUJUI')) AS terisi
        FROM jadwal j
        JOIN rute r ON r.id = j.ruteId
        JOIN bus b ON b.id = j.busId
        JOIN users u ON u.id = j.sopirId
        WHERE j.id = :id
        LIMIT 1
        """
    )
    suspend fun jadwalDetailById(id: Int): JadwalDetail?

    @Query(
        """
        SELECT j.id AS id, j.tanggal AS tanggal, j.jam AS jam, j.status AS status,
               r.nama AS ruteNama, r.tarif AS tarif,
               b.nama AS busNama, b.platNomor AS platNomor, b.kapasitas AS kapasitas,
               u.nama AS sopirNama,
               (SELECT COUNT(*) FROM booking k
                  WHERE k.jadwalId = j.id AND k.status IN ('MENUNGGU','DISETUJUI')) AS terisi
        FROM jadwal j
        JOIN rute r ON r.id = j.ruteId
        JOIN bus b ON b.id = j.busId
        JOIN users u ON u.id = j.sopirId
        WHERE j.sopirId = :sopirId
        ORDER BY j.tanggal, j.jam
        """
    )
    suspend fun jadwalDetailBySopir(sopirId: Int): List<JadwalDetail>

    @Query(
        """
        SELECT j.id AS id, j.tanggal AS tanggal, j.jam AS jam, j.status AS status,
               r.nama AS ruteNama, r.tarif AS tarif,
               b.nama AS busNama, b.platNomor AS platNomor, b.kapasitas AS kapasitas,
               u.nama AS sopirNama,
               (SELECT COUNT(*) FROM booking k
                  WHERE k.jadwalId = j.id AND k.status IN ('MENUNGGU','DISETUJUI')) AS terisi
        FROM jadwal j
        JOIN rute r ON r.id = j.ruteId
        JOIN bus b ON b.id = j.busId
        JOIN users u ON u.id = j.sopirId
        WHERE j.status = 'TERJADWAL'
          AND (j.tanggal > :hariIni OR (j.tanggal = :hariIni AND j.jam > :jamSekarang))
        ORDER BY j.tanggal, j.jam
        """
    )
    suspend fun jadwalMendatang(hariIni: String, jamSekarang: String): List<JadwalDetail>

    // ---------------- BOOKING ----------------
    @Insert
    suspend fun insertBooking(booking: Booking): Long

    @Query("UPDATE booking SET status = :status WHERE id = :id")
    suspend fun ubahStatusBooking(id: Int, status: String)

    @Query("UPDATE booking SET metodeBayar = :metode, statusBayar = :statusBayar, referensiBayar = :referensi WHERE id = :id")
    suspend fun ubahPembayaran(id: Int, metode: String, statusBayar: String, referensi: String)

    @Query("DELETE FROM booking WHERE jadwalId = :jadwalId")
    suspend fun hapusBookingByJadwal(jadwalId: Int)

    @Query("SELECT COUNT(*) FROM booking WHERE jadwalId = :jadwalId AND status IN ('MENUNGGU','DISETUJUI')")
    suspend fun hitungTerisi(jadwalId: Int): Int

    @Query("SELECT COUNT(*) FROM booking WHERE jadwalId = :jadwalId AND userId = :userId AND status IN ('MENUNGGU','DISETUJUI')")
    suspend fun hitungBookingUserDiJadwal(jadwalId: Int, userId: Int): Int

    @Query(
        """
        SELECT COUNT(*) FROM booking k
        JOIN jadwal j ON j.id = k.jadwalId
        WHERE k.userId = :userId AND k.status IN ('MENUNGGU','DISETUJUI') AND j.status = 'TERJADWAL'
        """
    )
    suspend fun hitungBookingAktifUser(userId: Int): Int

    @Query(
        """
        SELECT k.id AS id, k.jadwalId AS jadwalId, k.userId AS userId, k.status AS status,
               k.metodeBayar AS metodeBayar, k.statusBayar AS statusBayar, k.referensiBayar AS referensiBayar,
               u.nama AS namaUser, u.role AS roleUser, u.noHp AS noHpUser,
               r.nama AS ruteNama, r.tarif AS tarif,
               j.tanggal AS tanggal, j.jam AS jam, j.status AS statusJadwal
        FROM booking k
        JOIN users u ON u.id = k.userId
        JOIN jadwal j ON j.id = k.jadwalId
        JOIN rute r ON r.id = j.ruteId
        WHERE k.id = :id
        LIMIT 1
        """
    )
    suspend fun bookingDetailById(id: Int): BookingDetail?

    @Query(
        """
        SELECT k.id AS id, k.jadwalId AS jadwalId, k.userId AS userId, k.status AS status,
               k.metodeBayar AS metodeBayar, k.statusBayar AS statusBayar, k.referensiBayar AS referensiBayar,
               u.nama AS namaUser, u.role AS roleUser, u.noHp AS noHpUser,
               r.nama AS ruteNama, r.tarif AS tarif,
               j.tanggal AS tanggal, j.jam AS jam, j.status AS statusJadwal
        FROM booking k
        JOIN users u ON u.id = k.userId
        JOIN jadwal j ON j.id = k.jadwalId
        JOIN rute r ON r.id = j.ruteId
        ORDER BY k.dibuatPada DESC
        """
    )
    suspend fun semuaBookingDetail(): List<BookingDetail>

    @Query(
        """
        SELECT k.id AS id, k.jadwalId AS jadwalId, k.userId AS userId, k.status AS status,
               k.metodeBayar AS metodeBayar, k.statusBayar AS statusBayar, k.referensiBayar AS referensiBayar,
               u.nama AS namaUser, u.role AS roleUser, u.noHp AS noHpUser,
               r.nama AS ruteNama, r.tarif AS tarif,
               j.tanggal AS tanggal, j.jam AS jam, j.status AS statusJadwal
        FROM booking k
        JOIN users u ON u.id = k.userId
        JOIN jadwal j ON j.id = k.jadwalId
        JOIN rute r ON r.id = j.ruteId
        WHERE k.userId = :userId
        ORDER BY k.dibuatPada DESC
        """
    )
    suspend fun bookingByUser(userId: Int): List<BookingDetail>

    @Query(
        """
        SELECT k.id AS id, k.jadwalId AS jadwalId, k.userId AS userId, k.status AS status,
               k.metodeBayar AS metodeBayar, k.statusBayar AS statusBayar, k.referensiBayar AS referensiBayar,
               u.nama AS namaUser, u.role AS roleUser, u.noHp AS noHpUser,
               r.nama AS ruteNama, r.tarif AS tarif,
               j.tanggal AS tanggal, j.jam AS jam, j.status AS statusJadwal
        FROM booking k
        JOIN users u ON u.id = k.userId
        JOIN jadwal j ON j.id = k.jadwalId
        JOIN rute r ON r.id = j.ruteId
        WHERE k.jadwalId = :jadwalId AND k.status = 'DISETUJUI'
        ORDER BY u.nama
        """
    )
    suspend fun penumpangJadwal(jadwalId: Int): List<BookingDetail>
}
