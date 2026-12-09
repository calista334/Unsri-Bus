package com.example.buskampus.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.buskampus.R
import com.example.buskampus.data.AppDatabase
import com.example.buskampus.logic.Session
import kotlinx.coroutines.launch

class AdminHomeActivity : AppCompatActivity() {

    private lateinit var tvStatBooking: TextView
    private lateinit var tvStatJadwal: TextView
    private lateinit var tvStatArmada: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_home)

        findViewById<TextView>(R.id.tvSapaan).text = "Halo, ${Session.nama(this)}"
        tvStatBooking = findViewById(R.id.tvStatBooking)
        tvStatJadwal = findViewById(R.id.tvStatJadwal)
        tvStatArmada = findViewById(R.id.tvStatArmada)

        findViewById<View>(R.id.btnBooking).setOnClickListener {
            startActivity(Intent(this, AdminBookingActivity::class.java))
        }
        findViewById<View>(R.id.btnJadwal).setOnClickListener {
            startActivity(Intent(this, AdminJadwalActivity::class.java))
        }
        findViewById<View>(R.id.btnBus).setOnClickListener {
            startActivity(Intent(this, AdminBusActivity::class.java))
        }
        findViewById<View>(R.id.btnSopir).setOnClickListener {
            startActivity(Intent(this, AdminSopirActivity::class.java))
        }
        findViewById<View>(R.id.btnRute).setOnClickListener {
            startActivity(Intent(this, AdminRuteActivity::class.java))
        }
        findViewById<View>(R.id.btnAturan).setOnClickListener {
            startActivity(Intent(this, AdminPengaturanActivity::class.java))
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
        val dao = AppDatabase.get(this).dao()
        lifecycleScope.launch {
            tvStatBooking.text = dao.semuaBookingDetail().size.toString()
            tvStatJadwal.text = dao.semuaJadwalDetail().size.toString()
            tvStatArmada.text = dao.semuaBus().size.toString()
        }
    }
}
