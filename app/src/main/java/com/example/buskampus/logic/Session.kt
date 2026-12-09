package com.example.buskampus.logic

import android.content.Context
import com.example.buskampus.data.User

/** Menyimpan siapa yang sedang login (SharedPreferences). */
object Session {
    private const val NAMA_PREF = "sesi_bus_kampus"

    private fun pref(context: Context) =
        context.getSharedPreferences(NAMA_PREF, Context.MODE_PRIVATE)

    fun simpan(context: Context, user: User) {
        pref(context).edit()
            .putInt("user_id", user.id)
            .putString("nama", user.nama)
            .putString("role", user.role)
            .apply()
    }

    fun userId(context: Context): Int = pref(context).getInt("user_id", 0)

    fun nama(context: Context): String = pref(context).getString("nama", "") ?: ""

    fun role(context: Context): String = pref(context).getString("role", "") ?: ""

    fun keluar(context: Context) {
        pref(context).edit().clear().apply()
    }
}
