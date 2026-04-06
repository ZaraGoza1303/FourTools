package com.example.fourtools.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest
import com.google.android.material.button.MaterialButton

class AdminNotificationAdapter(
    private var requestList: List<PinjamRequest>,
    private val onItemClick: (PinjamRequest) -> Unit,
    private val onApproveClick: (PinjamRequest) -> Unit,
    private val onRejectClick: (PinjamRequest) -> Unit
) : RecyclerView.Adapter<AdminNotificationAdapter.NotificationViewHolder>() {

    inner class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tv_status_badge)
        val tvDate: TextView = itemView.findViewById(R.id.tv_date)
        val tvBarangName: TextView = itemView.findViewById(R.id.tv_barang_name)
        val tvPeminjam: TextView = itemView.findViewById(R.id.tv_peminjam)
        val tvJumlah: TextView = itemView.findViewById(R.id.tv_jumlah)
        val layoutActions: View = itemView.findViewById(R.id.layout_actions)
        val btnApprove: MaterialButton = itemView.findViewById(R.id.btn_approve)
        val btnReject: MaterialButton = itemView.findViewById(R.id.btn_reject)

        fun bind(request: PinjamRequest) {
            tvBarangName.text = request.barangNama
            tvPeminjam.text = "Peminjam: ${request.username}"
            tvJumlah.text = "Jumlah: ${request.jumlah}"
            tvDate.text = request.tanggalPinjam

            val (statusText, statusBg) = when (request.status.lowercase()) {
                "pending" -> "Pending" to R.drawable.bg_status_pending
                "approved" -> "Approved" to R.drawable.bg_status_approved
                "rejected" -> "Rejected" to R.drawable.bg_status_rejected
                "taken" -> "Taken" to R.drawable.bg_status_taken
                "returned" -> "Returned" to R.drawable.bg_status_returned
                else -> request.status.replaceFirstChar { it.uppercase() } to R.drawable.bg_status_pending
            }

            tvStatusBadge.text = statusText
            tvStatusBadge.setBackgroundResource(statusBg)

            if (request.status.lowercase() == "pending") {
                layoutActions.visibility = View.VISIBLE
                btnApprove.setOnClickListener { onApproveClick(request) }
                btnReject.setOnClickListener { onRejectClick(request) }
            } else {
                layoutActions.visibility = View.GONE
            }

            itemView.setOnClickListener { onItemClick(request) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(requestList[position])
    }

    override fun getItemCount(): Int = requestList.size

    fun updateList(newList: List<PinjamRequest>) {
        requestList = newList
        notifyDataSetChanged()
    }
}