package com.example.fourtools.adapter
//adapter BarangAdapter.kt
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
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
        val cardIcon: androidx.cardview.widget.CardView = view.findViewById(R.id.card_icon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_barang, parent, false)
        return BarangViewHolder(view)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        val barang = barangList[position]

        holder.tvNama.text = barang.nama
        holder.tvTersedia.text = "Tersedia: ${barang.jumlahTersedia}/${barang.jumlahTotal}"
        holder.tvKategori.text = barang.kategori

        // Load gambar
        val gambarFileName = barang.gambar

        android.util.Log.d("BarangAdapter", "=== BINDING ITEM ===")
        android.util.Log.d("BarangAdapter", "Nama: ${barang.nama}")
        android.util.Log.d("BarangAdapter", "Gambar: '$gambarFileName'")
        android.util.Log.d("BarangAdapter", "IsEmpty: ${gambarFileName.isNullOrEmpty()}")

        if (!gambarFileName.isNullOrEmpty() && gambarFileName != "null") {
            // Ada gambar, coba load
            val bitmap = ImageHelper.loadImageFromInternalStorage(
                holder.itemView.context,
                gambarFileName
            )

            if (bitmap != null) {
                // BERHASIL LOAD GAMBAR
                android.util.Log.d("BarangAdapter", "✅ BITMAP LOADED, setting to ImageView")

                holder.ivIcon.setImageBitmap(bitmap)
                holder.ivIcon.scaleType = ImageView.ScaleType.CENTER_CROP
                holder.ivIcon.clearColorFilter()

                // Background putih biar keliatan
                holder.cardIcon.setCardBackgroundColor(0xFFFFFFFF.toInt())

            } else {
                android.util.Log.e("BarangAdapter", "❌ BITMAP NULL, using default icon")
                setIconDefault(holder, barang.kategori)
            }
        } else {
            android.util.Log.d("BarangAdapter", "ℹ️ NO IMAGE, using default icon")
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
        val iconRes = when (kategori) {
            "Elektronik" -> android.R.drawable.ic_menu_myplaces
            "Olahraga" -> android.R.drawable.ic_menu_compass
            "Lab" -> android.R.drawable.ic_menu_info_details
            else -> android.R.drawable.ic_menu_gallery
        }

        val iconColor = when (kategori) {
            "Elektronik" -> 0xFF3B82F6.toInt()
            "Olahraga" -> 0xFF10B981.toInt()
            "Lab" -> 0xFF8B5CF6.toInt()
            else -> 0xFF64748B.toInt()
        }

        holder.ivIcon.setImageResource(iconRes)
        holder.ivIcon.setColorFilter(iconColor)
        holder.ivIcon.scaleType = ImageView.ScaleType.FIT_CENTER

        // Set background color
        val bgColor = when (kategori) {
            "Elektronik" -> 0xFFEFF6FF.toInt()
            "Olahraga" -> 0xFFF0FDF4.toInt()
            "Lab" -> 0xFFF5F3FF.toInt()
            else -> 0xFFF1F5F9.toInt()
        }
        holder.cardIcon.setCardBackgroundColor(bgColor)
    }

    override fun getItemCount(): Int = barangList.size

    fun updateList(newList: List<Barang>) {
        barangList = newList
        notifyDataSetChanged()
    }
}