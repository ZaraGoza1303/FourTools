package com.example.fourtools.adapter
//adapter BarangAdapter.kt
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
import com.example.fourtools.util.ImageHelper

class BarangAdapter(
    private var barangList: List<Barang> = emptyList(),
    private val onItemClick: (Barang) -> Unit,
    private val onMoreClick: (Barang, View) -> Unit
) : RecyclerView.Adapter<BarangAdapter.BarangViewHolder>() {

    class BarangViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cardView: androidx.cardview.widget.CardView = view.findViewById(R.id.card_barang)
        val tvNama: TextView = view.findViewById(R.id.tv_nama_barang)
        val tvTersedia: TextView = view.findViewById(R.id.tv_tersedia)
        val tvKategori: TextView = view.findViewById(R.id.tv_kategori)
        val ivIcon: ImageView = view.findViewById(R.id.iv_barang_icon)
        val btnMore: ImageView = view.findViewById(R.id.btn_more)
        val tvStatus: TextView = view.findViewById(R.id.tv_status)
        val pbTersedia: ProgressBar = view.findViewById(R.id.pb_tersedia)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_barang, parent, false)
        return BarangViewHolder(view)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        val barang = barangList[position]

        holder.tvNama.text = barang.nama
        holder.tvKategori.text = barang.kategori

        // Hitung persentase availability
        val total = barang.jumlahTotal
        val tersedia = barang.jumlahTersedia
        val percent = if (total > 0) (tersedia * 100) / total else 0

        // Set status badge
        if (tersedia > 0) {
            holder.tvStatus.text = "IN STOCK"
            holder.tvStatus.setTextColor(Color.parseColor("#16A34A"))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_green)
        } else {
            holder.tvStatus.text = "OUT OF STOCK"
            holder.tvStatus.setTextColor(Color.parseColor("#DC2626"))
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_red)
        }

        // Set availability percentage dan progress bar
        holder.tvTersedia.text = "$percent%"
        holder.pbTersedia.progress = percent

        // Load gambar
        val gambarFileName = barang.gambar

        if (!gambarFileName.isNullOrEmpty() && gambarFileName != "null") {
            val bitmap = ImageHelper.loadImageFromInternalStorage(
                holder.itemView.context,
                gambarFileName
            )

            if (bitmap != null) {
                holder.ivIcon.setImageBitmap(bitmap)
                holder.ivIcon.scaleType = ImageView.ScaleType.CENTER_CROP
                holder.ivIcon.clearColorFilter()
            } else {
                setIconDefault(holder, barang.kategori)
            }
        } else {
            setIconDefault(holder, barang.kategori)
        }

        holder.cardView.setOnClickListener {
            onItemClick(barang)
        }

        holder.btnMore.setOnClickListener {
            onMoreClick(barang, it)
        }
    }

    private fun setIconDefault(holder: BarangViewHolder, kategori: String) {
        val bgColor = Color.parseColor("#E2E8F0")
        holder.ivIcon.setImageDrawable(null)
        holder.ivIcon.setBackgroundColor(bgColor)
        holder.ivIcon.scaleType = ImageView.ScaleType.CENTER_CROP
    }

    override fun getItemCount(): Int = barangList.size

    fun updateList(newList: List<Barang>) {
        barangList = newList
        notifyDataSetChanged()
    }
}
