package com.example.buskampus.ui

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.buskampus.R
import com.example.buskampus.data.StatusBayar
import com.example.buskampus.data.StatusBooking
import com.example.buskampus.data.StatusJadwal

/** Satu badge kecil berwarna (contoh: "Disetujui" hijau). */
data class Badge(val teks: String, val warna: Int)

/** Satu kartu di daftar: judul, sampai dua badge, dan isi teks. */
data class Kartu(
    val judul: String,
    val isi: String,
    val badge1: Badge? = null,
    val badge2: Badge? = null
)

/** Warna badge untuk setiap status. */
object Warna {
    private val ABU = Color.parseColor("#757575")
    private val HIJAU = Color.parseColor("#2E7D32")
    private val KUNING = Color.parseColor("#EF6C00")
    private val MERAH = Color.parseColor("#C62828")
    private val BIRU = Color.parseColor("#1565C0")

    fun booking(status: String): Badge = Badge(
        StatusBooking.label(status),
        when (status) {
            StatusBooking.DISETUJUI -> HIJAU
            StatusBooking.MENUNGGU -> KUNING
            StatusBooking.DITOLAK -> MERAH
            else -> ABU
        }
    )

    fun bayar(status: String): Badge = Badge(
        StatusBayar.label(status),
        when (status) {
            StatusBayar.LUNAS -> HIJAU
            StatusBayar.MENUNGGU_VERIFIKASI -> BIRU
            else -> KUNING
        }
    )

    fun jadwal(status: String): Badge = Badge(
        StatusJadwal.label(status),
        when (status) {
            StatusJadwal.BERJALAN -> BIRU
            StatusJadwal.SELESAI -> ABU
            else -> HIJAU
        }
    )
}

class KartuAdapter(
    private var data: List<Kartu>,
    private val onKlik: (Int) -> Unit
) : RecyclerView.Adapter<KartuAdapter.Holder>() {

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val judul: TextView = view.findViewById(R.id.tvKartuJudul)
        val wadahBadge: View = view.findViewById(R.id.wadahBadge)
        val badge1: TextView = view.findViewById(R.id.tvBadge1)
        val badge2: TextView = view.findViewById(R.id.tvBadge2)
        val isi: TextView = view.findViewById(R.id.tvKartuIsi)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_kartu, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int = data.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val kartu = data[position]
        holder.judul.text = kartu.judul
        holder.isi.text = kartu.isi
        isiBadge(holder.badge1, kartu.badge1)
        isiBadge(holder.badge2, kartu.badge2)
        holder.wadahBadge.visibility =
            if (kartu.badge1 == null && kartu.badge2 == null) View.GONE else View.VISIBLE
        holder.itemView.setOnClickListener {
            val posisi = holder.bindingAdapterPosition
            if (posisi != RecyclerView.NO_POSITION) onKlik(posisi)
        }
    }

    private fun isiBadge(tv: TextView, badge: Badge?) {
        if (badge == null) {
            tv.visibility = View.GONE
            return
        }
        tv.visibility = View.VISIBLE
        tv.text = badge.teks
        val latar = tv.background.mutate() as GradientDrawable
        latar.setColor(badge.warna)
    }

    fun ganti(dataBaru: List<Kartu>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}
