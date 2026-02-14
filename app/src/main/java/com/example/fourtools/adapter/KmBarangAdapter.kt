package com.example.fourtools.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.model.Barang
import com.example.fourtools.util.ImageHelper

class KmBarangAdapter(
    private var barangList: List<Barang>,
    private val onItemClick: (Barang) -> Unit,
    private val onBorrowClick: (Barang) -> Unit
) : RecyclerView.Adapter<KmBarangAdapter.BarangViewHolder>() {

    inner class BarangViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardIcon: CardView = itemView.findViewById(R.id.card_icon)
        val ivIcon: ImageView = itemView.findViewById(R.id.iv_barang_icon)
        val tvNama: TextView = itemView.findViewById(R.id.tv_nama_barang)
        val tvKategori: TextView = itemView.findViewById(R.id.tv_kategori)
        val tvLokasi: TextView = itemView.findViewById(R.id.tv_lokasi)
        val tvStok: TextView = itemView.findViewById(R.id.tv_stok_count)
        val progressStok: ProgressBar = itemView.findViewById(R.id.progress_stok)
        val btnBorrow: CardView = itemView.findViewById(R.id.btn_borrow)

        fun bind(barang: Barang) {
            tvNama.text = barang.nama
            tvKategori.text = barang.kategori
            tvLokasi.text = barang.lokasi
            tvStok.text = "${barang.jumlahTersedia}/${barang.jumlahTotal} Unit"

            // Progress bar logic
            val percentage = if (barang.jumlahTotal > 0) {
                (barang.jumlahTersedia.toFloat() / barang.jumlahTotal.toFloat() * 100).toInt()
            } else {
                0
            }
            progressStok.progress = percentage

            // Change progress bar color based on stock
            if (percentage < 20) {
                progressStok.progressTintList = ColorStateList.valueOf(Color.parseColor("#EF4444"))
            } else {
                progressStok.progressTintList = ColorStateList.valueOf(Color.parseColor("#3B82F6"))
            }

            // Load image
            val gambarFileName = barang.gambar

            if (!gambarFileName.isNullOrEmpty() && gambarFileName != "null" && gambarFileName != "") {
                val bitmap = ImageHelper.loadImageFromInternalStorage(
                    itemView.context,
                    gambarFileName
                )

                if (bitmap != null) {
                    ivIcon.setImageBitmap(bitmap)
                    ivIcon.scaleType = ImageView.ScaleType.CENTER_CROP
                    ivIcon.clearColorFilter()
                    cardIcon.setCardBackgroundColor(Color.WHITE)
                } else {
                    setDefaultIcon(barang.kategori)
                }
            } else {
                setDefaultIcon(barang.kategori)
            }

            // Disable borrow button if stock is 0
            if (barang.jumlahTersedia <= 0) {
                btnBorrow.isEnabled = false
                btnBorrow.alpha = 0.5f
            } else {
                btnBorrow.isEnabled = true
                btnBorrow.alpha = 1.0f
            }

            // Click listeners
            itemView.setOnClickListener { onItemClick(barang) }
            btnBorrow.setOnClickListener { 
                if (barang.jumlahTersedia > 0) {
                    onBorrowClick(barang) 
                }
            }
        }

        private fun setDefaultIcon(kategori: String) {
            val iconRes = when (kategori) {
                "Elektronik" -> android.R.drawable.ic_menu_myplaces
                "Olahraga" -> android.R.drawable.ic_menu_compass
                "Lab" -> android.R.drawable.ic_menu_info_details
                else -> android.R.drawable.ic_menu_gallery
            }

            val iconColor = when (kategori) {
                "Elektronik" -> Color.parseColor("#3B82F6")
                "Olahraga" -> Color.parseColor("#10B981")
                "Lab" -> Color.parseColor("#8B5CF6")
                else -> Color.parseColor("#64748B")
            }

            val bgColor = when (kategori) {
                "Elektronik" -> Color.parseColor("#EFF6FF")
                "Olahraga" -> Color.parseColor("#F0FDF4")
                "Lab" -> Color.parseColor("#F5F3FF")
                else -> Color.parseColor("#F1F5F9")
            }

            ivIcon.setImageResource(iconRes)
            ivIcon.setColorFilter(iconColor)
            ivIcon.scaleType = ImageView.ScaleType.FIT_CENTER
            cardIcon.setCardBackgroundColor(bgColor)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_barang_km, parent, false)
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
