package com.example.buskampus.ui

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.buskampus.data.JadwalDetail
import com.example.buskampus.logic.AdminService
import com.example.buskampus.logic.Util
import kotlinx.coroutines.launch

/** Admin: membuat jadwal (rute + bus + sopir + tanggal + jam), menghapus jadwal, melihat penumpang. */
class AdminJadwalActivity : BaseListActivity() {

    private var daftar: List<JadwalDetail> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tvJudul.text = "Kelola Jadwal"
        tvInfo.visibility = View.VISIBLE
        tvInfo.text = "Ketuk jadwal untuk melihat penumpang atau menghapus."

        btnTambah.visibility = View.VISIBLE
        btnTambah.text = "Tambah Jadwal"
        btnTambah.setOnClickListener { dialogTambah() }

        setOnItemClick { posisi ->
            val jadwal = daftar.getOrNull(posisi)
            if (jadwal != null) tampilkanAksi(jadwal)
        }
    }

    override fun onResume() {
        super.onResume()
        muat()
    }

    private fun muat() {
        lifecycleScope.launch {
            daftar = dao.semuaJadwalDetail()
            isiKartu(daftar.map { KartuFormat.jadwal(it, tampilSopir = true) })
        }
    }

    private fun tampilkanAksi(j: JadwalDetail) {
        val opsi = listOf("Lihat daftar penumpang", "Hapus jadwal")
        Dialogs.pilih(this, "Jadwal ${j.tanggal} ${j.jam}", opsi) { indeks ->
            if (indeks == 0) {
                val intent = Intent(this, SopirPenumpangActivity::class.java)
                intent.putExtra(SopirPenumpangActivity.EXTRA_JADWAL_ID, j.id)
                startActivity(intent)
            } else {
                Dialogs.konfirmasi(
                    this,
                    "Hapus jadwal",
                    "Jadwal beserta semua bookingnya akan dihapus. Lanjutkan?"
                ) {
                    lifecycleScope.launch {
                        val hasil = AdminService.hapusJadwal(dao, j.id)
                        toast(hasil.pesan)
                        muat()
                    }
                }
            }
        }
    }

    private fun buatSpinner(items: List<String>): Spinner {
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, items)
        return spinner
    }

    private fun buatLabel(teks: String): TextView {
        val tv = TextView(this)
        tv.text = teks
        return tv
    }

    private fun dialogTambah() {
        lifecycleScope.launch {
            val ruteList = dao.semuaRute()
            val busList = dao.semuaBus()
            val sopirList = dao.semuaSopir()

            if (ruteList.isEmpty() || busList.isEmpty() || sopirList.isEmpty()) {
                toast("Isi dulu data rute, bus, dan sopir")
                return@launch
            }

            val padding = (20 * resources.displayMetrics.density).toInt()
            val wadah = LinearLayout(this@AdminJadwalActivity)
            wadah.orientation = LinearLayout.VERTICAL
            wadah.setPadding(padding, padding / 2, padding, 0)

            val spRute = buatSpinner(ruteList.map { it.nama })
            val spBus = buatSpinner(busList.map { "${it.nama} (${it.platNomor}, ${it.kapasitas} kursi)" })
            val spSopir = buatSpinner(sopirList.map { it.nama })

            val etTanggal = EditText(this@AdminJadwalActivity)
            etTanggal.hint = "Tanggal (yyyy-MM-dd)"
            etTanggal.inputType = InputType.TYPE_CLASS_TEXT
            etTanggal.setText(Util.tanggalOffset(1))

            val etJam = EditText(this@AdminJadwalActivity)
            etJam.hint = "Jam (HH:mm)"
            etJam.inputType = InputType.TYPE_CLASS_TEXT
            etJam.setText("07:00")

            val lebar = ViewGroup.LayoutParams.MATCH_PARENT
            val tinggi = ViewGroup.LayoutParams.WRAP_CONTENT
            wadah.addView(buatLabel("Rute"), LinearLayout.LayoutParams(lebar, tinggi))
            wadah.addView(spRute, LinearLayout.LayoutParams(lebar, tinggi))
            wadah.addView(buatLabel("Bus"), LinearLayout.LayoutParams(lebar, tinggi))
            wadah.addView(spBus, LinearLayout.LayoutParams(lebar, tinggi))
            wadah.addView(buatLabel("Sopir"), LinearLayout.LayoutParams(lebar, tinggi))
            wadah.addView(spSopir, LinearLayout.LayoutParams(lebar, tinggi))
            wadah.addView(etTanggal, LinearLayout.LayoutParams(lebar, tinggi))
            wadah.addView(etJam, LinearLayout.LayoutParams(lebar, tinggi))

            val scroll = ScrollView(this@AdminJadwalActivity)
            scroll.addView(wadah)

            AlertDialog.Builder(this@AdminJadwalActivity)
                .setTitle("Tambah Jadwal")
                .setView(scroll)
                .setPositiveButton("Simpan") { _, _ ->
                    val rute = ruteList[spRute.selectedItemPosition]
                    val bus = busList[spBus.selectedItemPosition]
                    val sopir = sopirList[spSopir.selectedItemPosition]
                    lifecycleScope.launch {
                        val hasil = AdminService.tambahJadwal(
                            dao,
                            rute.id,
                            bus.id,
                            sopir.id,
                            etTanggal.text.toString(),
                            etJam.text.toString()
                        )
                        toast(hasil.pesan)
                        muat()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}
