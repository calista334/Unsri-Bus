package com.example.buskampus.ui

import android.content.Context
import android.text.InputType
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

/** Satu kolom isian di dalam dialog form. */
data class Field(
    val hint: String,
    val inputType: Int = InputType.TYPE_CLASS_TEXT,
    val nilaiAwal: String = ""
)

fun Context.toast(pesan: String) {
    Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
}

object Dialogs {

    /** Dialog berisi beberapa EditText. onSimpan menerima isi tiap kolom (urutannya sama dengan fields). */
    fun form(context: Context, judul: String, fields: List<Field>, onSimpan: (List<String>) -> Unit) {
        val padding = (20 * context.resources.displayMetrics.density).toInt()
        val wadah = LinearLayout(context)
        wadah.orientation = LinearLayout.VERTICAL
        wadah.setPadding(padding, padding / 2, padding, 0)

        val inputs = mutableListOf<EditText>()
        for (f in fields) {
            val et = EditText(context)
            et.hint = f.hint
            et.inputType = f.inputType
            et.setText(f.nilaiAwal)
            wadah.addView(
                et,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
            inputs.add(et)
        }

        val scroll = ScrollView(context)
        scroll.addView(wadah)

        AlertDialog.Builder(context)
            .setTitle(judul)
            .setView(scroll)
            .setPositiveButton("Simpan") { _, _ ->
                onSimpan(inputs.map { it.text.toString().trim() })
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    fun konfirmasi(context: Context, judul: String, pesan: String, onYa: () -> Unit) {
        AlertDialog.Builder(context)
            .setTitle(judul)
            .setMessage(pesan)
            .setPositiveButton("Ya") { _, _ -> onYa() }
            .setNegativeButton("Batal", null)
            .show()
    }

    /** Dialog daftar pilihan. onPilih menerima nomor urut pilihan (mulai 0). */
    fun pilih(context: Context, judul: String, opsi: List<String>, onPilih: (Int) -> Unit) {
        AlertDialog.Builder(context)
            .setTitle(judul)
            .setItems(opsi.toTypedArray()) { _, which -> onPilih(which) }
            .setNegativeButton("Batal", null)
            .show()
    }
}
