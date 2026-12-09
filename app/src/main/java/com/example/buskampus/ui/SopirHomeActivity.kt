package com.example.buskampus.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.buskampus.R
import com.example.buskampus.data.AppDao
import com.example.buskampus.data.AppDatabase
import com.example.buskampus.data.JadwalDetail
import com.example.buskampus.data.StatusJadwal
import com.example.buskampus.logic.Session
import kotlinx.coroutines.launch

/** Beranda sopir: daftar jadwal tugas miliknya. */
class SopirHomeActivity : AppCompatActivity() {

    private var daftar: List<JadwalDetail> = emptyList()
    private lateinit var kartuAdapter: KartuAdapter
    private lateinit var tvKosong: TextView
    private lateinit var tvStatTugas: TextView
    private lateinit var tvStatAktif: TextView

    private val dao: AppDao by lazy { AppDatabase.get(this).dao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sopir_home)

        findViewById<TextView>(R.id.tvSapaan).text = "Halo, ${Session.nama(this)}"
        tvKosong = findViewById(R.id.tvKosong)
        tvStatTugas = findViewById(R.id.tvStatTugas)
        tvStatAktif = findViewById(R.id.tvStatAktif)

        val lvData = findViewById<RecyclerView>(R.id.lvData)
        kartuAdapter = KartuAdapter(emptyList()) { posisi ->
            val jadwal = daftar.getOrNull(posisi)
            if (jadwal != null) {
                val intent = Intent(this, SopirPenumpangActivity::class.java)
                intent.putExtra(SopirPenumpangActivity.EXTRA_JADWAL_ID, jadwal.id)
                startActivity(intent)
            }
        }
        lvData.layoutManager = LinearLayoutManager(this)
        lvData.adapter = kartuAdapter

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            Session.keluar(this)
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        muat()
    }

    private fun muat() {
        lifecycleScope.launch {
            daftar = dao.jadwalDetailBySopir(Session.userId(this@SopirHomeActivity))
            val aktif = daftar.count {
                it.status == StatusJadwal.TERJADWAL || it.status == StatusJadwal.BERJALAN
            }

            tvStatTugas.text = daftar.size.toString()
            tvStatAktif.text = aktif.toString()

            kartuAdapter.ganti(daftar.map { KartuFormat.jadwal(it, tampilSopir = false) })
            tvKosong.visibility = if (daftar.isEmpty()) View.VISIBLE else View.GONE
        }
    }
}
