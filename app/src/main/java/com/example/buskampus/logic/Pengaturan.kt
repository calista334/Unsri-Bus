package com.example.buskampus.logic

import android.content.Context

/** Aturan sistem booking yang bisa diubah admin. */
class Pengaturan(context: Context) {

    private val pref = context.getSharedPreferences("pengaturan_bus_kampus", Context.MODE_PRIVATE)

    /** Booking ditutup sekian jam sebelum bus berangkat. */
    var tutupJam: Int
        get() = pref.getInt("tutup_jam", 1)
        set(nilai) {
            pref.edit().putInt("tutup_jam", nilai).apply()
        }

    /** Maksimal booking aktif (menunggu/disetujui) per pengguna. */
    var maksBookingAktif: Int
        get() = pref.getInt("maks_booking_aktif", 3)
        set(nilai) {
            pref.edit().putInt("maks_booking_aktif", nilai).apply()
        }

    /** Jika true, booking berbayar baru boleh disetujui setelah pembayaran lunas. */
    var wajibLunas: Boolean
        get() = pref.getBoolean("wajib_lunas", false)
        set(nilai) {
            pref.edit().putBoolean("wajib_lunas", nilai).apply()
        }
}
