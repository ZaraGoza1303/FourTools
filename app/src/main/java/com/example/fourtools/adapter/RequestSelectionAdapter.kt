package com.example.fourtools.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest

class RequestSelectionAdapter(
    private val requests: List<PinjamRequest>,
    private val gambarMap: Map<String, String>,
    private val onItemClick: (PinjamRequest) -> Unit
) : RecyclerView.Adapter<RequestSelectionAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivGambar: ImageView = itemView.findViewById(R.id.iv_gambar_barang)
        val tvNama: TextView = itemView.findViewById(R.id.tv_nama_barang)
        val tvJumlah: TextView = itemView.findViewById(R.id.tv_jumlah)
        val cardItem: CardView = itemView.findViewById(R.id.card_item)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_request_selection, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val request = requests[position]
        
        holder.tvNama.text = request.barangNama
        holder.tvJumlah.text = "${request.jumlah} Unit"
        
        val gambarUrl = gambarMap[request.barangId]
        if (!gambarUrl.isNullOrEmpty()) {
            holder.ivGambar.load(gambarUrl) {
                placeholder(R.drawable.ic_box)
                error(R.drawable.ic_box)
            }
        } else {
            holder.ivGambar.setImageResource(R.drawable.ic_box)
        }
        
        holder.cardItem.setOnClickListener {
            onItemClick(request)
        }
    }

    override fun getItemCount() = requests.size
}