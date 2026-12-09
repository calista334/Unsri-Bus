package com.example.buskampus.ui

import android.content.Intent
import android.os.Bundle
import android.text.InputType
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
import com.example.buskampus.data.Metode
import com.example.buskampus.data.Role
import com.example.buskampus.logic.BookingService
import com.example.buskampus.logic.Pengaturan
import com.example.buskampus.logic.Session
import com.example.buskampus.logic.Util
import kotlinx.coroutines.launch

/** Beranda mahasiswa dan pegawai/dosen: lihat jadwal dan booking kursi. */
class UserHomeActivity : AppCompatActivity() {

    private var daftar: List<JadwalDetail> = emptyList()
    private lateinit var kartuAdapter: KartuAdapter
    private lateinit var tvKosong: TextView
    private lateinit var tvStatJadwal: TextView
    private lateinit var tvStatAktif: TextView

    private val dao: AppDao by lazy { AppDatabase.get(this).dao() }
    private val atur: Pengaturan by lazy { Pengaturan(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_home)

        findViewById<TextView>(R.id.tvSapaan).text =
            "Halo, ${Session.nama(this)} (${Role.label(Session.role(this))})"

        tvKosong = findViewById(R.id.tvKosong)
        tvStatJadwal = findViewById(R.id.tvStatJadwal)
        tvStatAktif = findViewById(R.id.tvStatAktif)

        val lvData = findViewById<RecyclerView>(R.id.lvData)
        kartuAdapter = KartuAdapter(emptyList()) { posisi ->
            val jadwal = daftar.getOrNull(posisi)
            if (jadwal != null) mulaiBooking(jadwal)
        }
        lvData.layoutManager = LinearLayoutManager(this)
        lvData.adapter = kartuAdapter

        findViewById<Button>(R.id.btnBookingSaya).setOnClickListener {
            startActivity(Intent(this, BookingSayaActivity::class.java))
        }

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
            val userId = Session.userId(this@UserHomeActivity)
            daftar = dao.jadwalMendatang(Util.hariIni(), Util.jamSekarang())
            val aktif = dao.hitungBookingAktifUser(userId)

            tvStatJadwal.text = daftar.size.toString()
            tvStatAktif.text = aktif.toString()

            kartuAdapter.ganti(daftar.map { KartuFormat.jadwal(it, tampilSopir = false) })
            tvKosong.visibility = if (daftar.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun mulaiBooking(j: JadwalDetail) {
        if (j.kapasitas - j.terisi <= 0) {
            toast("Kursi sudah penuh")
            return
        }

        if (j.tarif <= 0) {
            Dialogs.konfirmasi(this, "Booking kursi", "Booking ${j.ruteNama}\n${j.tanggal} ${j.jam} (gratis)?") {
                kirim(j, Metode.GRATIS, "")
            }
        } else {
            val opsi = listOf("Tunai (bayar langsung)", "Transfer")
            Dialogs.pilih(this, "Metode bayar (${Util.rupiah(j.tarif)})", opsi) { indeks ->
                if (indeks == 0) {
                    kirim(j, Metode.TUNAI, "")
                } else {
                    Dialogs.form(
                        this,
                        "Transfer",
                        listOf(Field("No. referensi transfer (boleh kosong, bisa diisi nanti)", InputType.TYPE_CLASS_TEXT))
                    ) { isi ->
                        kirim(j, Metode.TRANSFER, isi[0])
                    }
                }
            }
        }
    }

    private fun kirim(j: JadwalDetail, metode: String, referensi: String) {
        lifecycleScope.launch {
            val hasil = BookingService.buatBooking(
                dao, atur, Session.userId(this@UserHomeActivity), j.id, metode, referensi
            )
            toast(hasil.pesan)
            muat()
        }
    }
}
