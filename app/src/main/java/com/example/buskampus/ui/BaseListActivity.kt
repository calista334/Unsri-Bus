package com.example.buskampus.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.buskampus.R
import com.example.buskampus.data.AppDao
import com.example.buskampus.data.AppDatabase
import com.example.buskampus.logic.Pengaturan
import com.example.buskampus.logic.Session

/**
 * Kerangka layar "judul + daftar kartu" yang dipakai banyak halaman.
 * Layout-nya: res/layout/activity_list.xml, tampilan kartu: res/layout/item_kartu.xml
 */
abstract class BaseListActivity : AppCompatActivity() {

    protected lateinit var tvJudul: TextView
    protected lateinit var tvInfo: TextView
    protected lateinit var btnTambah: Button
    protected lateinit var btnAksi1: Button
    protected lateinit var btnAksi2: Button
    protected lateinit var lvData: RecyclerView
    protected lateinit var btnKembali: Button
    private lateinit var tvKosong: TextView

    private var aksiKlik: (Int) -> Unit = {}
    private lateinit var kartuAdapter: KartuAdapter

    protected val dao: AppDao by lazy { AppDatabase.get(this).dao() }
    protected val atur: Pengaturan by lazy { Pengaturan(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list)

        tvJudul = findViewById(R.id.tvJudul)
        tvInfo = findViewById(R.id.tvInfo)
        btnTambah = findViewById(R.id.btnTambah)
        btnAksi1 = findViewById(R.id.btnAksi1)
        btnAksi2 = findViewById(R.id.btnAksi2)
        lvData = findViewById(R.id.lvData)
        btnKembali = findViewById(R.id.btnKembali)
        tvKosong = findViewById(R.id.tvKosong)

        kartuAdapter = KartuAdapter(emptyList()) { posisi -> aksiKlik(posisi) }
        lvData.layoutManager = LinearLayoutManager(this)
        lvData.adapter = kartuAdapter

        btnKembali.setOnClickListener { finish() }
    }

    /** Dipanggil saat sebuah kartu diketuk. posisi = nomor urut kartu (mulai 0). */
    protected fun setOnItemClick(aksi: (Int) -> Unit) {
        aksiKlik = aksi
    }

    /** Tampilkan daftar kartu. */
    protected fun isiKartu(items: List<Kartu>) {
        kartuAdapter.ganti(items)
        tvKosong.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }

    /** Tampilkan daftar teks biasa: baris pertama jadi judul kartu, sisanya isi. */
    protected fun isiList(items: List<String>) {
        isiKartu(items.map {
            val baris = it.split("\n", limit = 2)
            Kartu(judul = baris[0], isi = baris.getOrElse(1) { "" })
        })
    }

    protected fun logout() {
        Session.keluar(this)
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
