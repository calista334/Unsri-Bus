package com.example.buskampus.logic

import java.security.MessageDigest
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** Hasil sebuah operasi: ok = berhasil/tidak, pesan = untuk ditampilkan ke pengguna. */
data class Hasil(val ok: Boolean, val pesan: String)

object Util {

    /** Password disimpan dalam bentuk hash SHA-256, bukan teks asli. */
    fun hash(teks: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(teks.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hariIni(): String = tanggalOffset(0)

    /** Jam sekarang berformat HH:mm. */
    fun jamSekarang(): String = SimpleDateFormat("HH:mm", Locale.US).format(Date())

    fun tanggalOffset(hari: Int): String {
        val kal = Calendar.getInstance()
        kal.add(Calendar.DAY_OF_YEAR, hari)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(kal.time)
    }

    fun tanggalValid(teks: String): Boolean {
        if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(teks)) return false
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        format.isLenient = false
        return try {
            format.parse(teks) != null
        } catch (e: ParseException) {
            false
        }
    }

    fun jamValid(teks: String): Boolean {
        if (!Regex("""\d{2}:\d{2}""").matches(teks)) return false
        val format = SimpleDateFormat("HH:mm", Locale.US)
        format.isLenient = false
        return try {
            format.parse(teks) != null
        } catch (e: ParseException) {
            false
        }
    }

    /** Ubah "2026-12-10" + "07:30" menjadi milidetik, untuk membandingkan dengan waktu sekarang. */
    fun waktuMillis(tanggal: String, jam: String): Long {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val tanggalJam: Date? = try {
            format.parse("$tanggal $jam")
        } catch (e: ParseException) {
            null
        }
        return tanggalJam?.time ?: 0L
    }

    fun rupiah(nilai: Int): String {
        if (nilai <= 0) return "Gratis"
        return "Rp " + String.format(Locale("id", "ID"), "%,d", nilai)
    }
}
