package com.example.fourtools.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.model.Barang

class AdminBarangAdapter(
    private var barangList: List<Barang>,
    private val onItemClick: (Barang) -> Unit, // Klik pada item (detail)
    private val onOptionClick: (Barang, View) -> Unit // Klik titik tiga (edit/delete)
) : RecyclerView.Adapter<AdminBarangAdapter.BarangViewHolder>() {

    inner class BarangViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNama: TextView = itemView.findViewById(R.id.tv_nama_barang)
        val tvKategori: TextView = itemView.findViewById(R.id.tv_kategori)
        val tvLokasi: TextView = itemView.findViewById(R.id.tv_lokasi)
        val tvStok: TextView = itemView.findViewById(R.id.tv_stok_count)
        val progressStok: ProgressBar = itemView.findViewById(R.id.progress_stok)
        val btnOptions: ImageView = itemView.findViewById(R.id.btn_options)

        fun bind(barang: Barang) {
            tvNama.text = barang.nama
            tvKategori.text = barang.kategori
            tvLokasi.text = barang.lokasi

            // Format Stok: "5/10 Unit"
            tvStok.text = "${barang.jumlahTersedia}/${barang.jumlahTotal} Unit"

            // Logika Progress Bar
            val percentage = if (barang.jumlahTotal > 0) {
                (barang.jumlahTersedia.toFloat() / barang.jumlahTotal.toFloat() * 100).toInt()
            } else {
                0
            }
            progressStok.progress = percentage

            // Ubah warna progress bar jika stok menipis (dibawah 20%)
            if (percentage < 20) {
                progressStok.progressTintList = ColorStateList.valueOf(Color.parseColor("#EF4444")) // Merah
            } else {
                progressStok.progressTintList = ColorStateList.valueOf(Color.parseColor("#3B82F6")) // Biru
            }

            // Click Listeners
            itemView.setOnClickListener { onItemClick(barang) }

            btnOptions.setOnClickListener { view ->
                onOptionClick(barang, view)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_barang_admin, parent, false)
        return BarangViewHolder(view)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        holder.bind(barangList[position])
    }

    override fun getItemCount(): Int = barangList.size

    fun updateList(newList: List<Barang>) {
        barangList = newList
        notifyDataSetChanged()
    }
}