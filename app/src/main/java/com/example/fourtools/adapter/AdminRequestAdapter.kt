package com.example.fourtools.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest

class AdminRequestAdapter(
    private var requestList: List<PinjamRequest>,
    private val onItemClick: (PinjamRequest) -> Unit
) : RecyclerView.Adapter<AdminRequestAdapter.RequestViewHolder>() {

    inner class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tv_status_badge)
        val tvDate: TextView = itemView.findViewById(R.id.tv_date)
        val tvBarangName: TextView = itemView.findViewById(R.id.tv_barang_name)
        val tvPeminjam: TextView = itemView.findViewById(R.id.tv_peminjam)
        val tvJumlah: TextView = itemView.findViewById(R.id.tv_jumlah)

        fun bind(request: PinjamRequest) {
            tvBarangName.text = request.barangNama
            tvPeminjam.text = "Peminjam: ${request.username}"
            tvJumlah.text = "Jumlah: ${request.jumlah}"
            tvDate.text = request.tanggalPinjam

            val (statusText, statusBg) = when (request.status.lowercase()) {
                "pending" -> "Menunggu" to R.drawable.bg_status_pending
                "approved" -> "Disetujui" to R.drawable.bg_status_approved
                "rejected" -> "Ditolak" to R.drawable.bg_status_rejected
                "taken" -> "Diambil" to R.drawable.bg_status_taken
                "returned" -> "Dikembalikan" to R.drawable.bg_status_returned
                else -> request.status.replaceFirstChar { it.uppercase() } to R.drawable.bg_status_pending
            }

            tvStatusBadge.text = statusText
            tvStatusBadge.setBackgroundResource(statusBg)

            itemView.setOnClickListener { onItemClick(request) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_request, parent, false)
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