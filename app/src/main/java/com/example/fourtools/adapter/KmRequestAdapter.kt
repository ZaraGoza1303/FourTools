package com.example.fourtools.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest

class KmRequestAdapter(
    private var requestList: List<PinjamRequest>,
    private val onItemClick: (PinjamRequest) -> Unit
) : RecyclerView.Adapter<KmRequestAdapter.RequestViewHolder>() {

    inner class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvBarangNama: TextView = itemView.findViewById(R.id.tv_barang_nama)
        val tvUsername: TextView = itemView.findViewById(R.id.tv_username)
        val tvJurusan: TextView = itemView.findViewById(R.id.tv_jurusan)
        val tvJumlah: TextView = itemView.findViewById(R.id.tv_jumlah)
        val tvTanggal: TextView = itemView.findViewById(R.id.tv_tanggal)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_status)
        val cardStatus: CardView = itemView.findViewById(R.id.card_status)

        fun bind(request: PinjamRequest) {
            tvBarangNama.text = request.barangNama
            tvUsername.text = request.username
            tvJurusan.text = request.jurusanPeminjam
            tvJumlah.text = "${request.jumlah} Unit"
            tvTanggal.text = "${request.tanggalPinjam} - ${request.tanggalKembali}"
            tvStatus.text = when (request.status) {
                "pending" -> "Pending"
                "approved" -> "Disetujui"
                "rejected" -> "Ditolak"
                else -> request.status
            }

            // Set status badge color
            val (bgColor, textColor) = when (request.status) {
                "pending" -> Pair("#FEF3C7", "#92400E")
                "approved" -> Pair("#D1FAE5", "#065F46")
                "rejected" -> Pair("#FEE2E2", "#991B1B")
                else -> Pair("#F1F5F9", "#64748B")
            }

            cardStatus.setCardBackgroundColor(Color.parseColor(bgColor))
            tvStatus.setTextColor(Color.parseColor(textColor))

            // Click listener
            itemView.setOnClickListener { onItemClick(request) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_request_km, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        holder.bind(requestList[position])
    }

    override fun getItemCount(): Int = requestList.size

    fun updateList(newList: List<PinjamRequest>) {
        requestList = newList
        notifyDataSetChanged()
    }
}
