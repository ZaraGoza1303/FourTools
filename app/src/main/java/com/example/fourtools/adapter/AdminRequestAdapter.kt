package com.example.fourtools.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest

class AdminRequestAdapter(
    private var requestList: List<PinjamRequest>,
    private val onActionClick: (PinjamRequest, String) -> Unit, // Callback: request, action ("approve"/"reject")
    private val onCompleteClick: (PinjamRequest) -> Unit // Callback tombol complete
) : RecyclerView.Adapter<AdminRequestAdapter.RequestViewHolder>() {

    inner class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvItemName: TextView = itemView.findViewById(R.id.tv_item_name)
        val tvBorrower: TextView = itemView.findViewById(R.id.tv_borrower_name)
        val tvDates: TextView = itemView.findViewById(R.id.tv_dates)
        val tvReason: TextView = itemView.findViewById(R.id.tv_reason)
        val tvStatus: TextView = itemView.findViewById(R.id.tv_status_badge)
        val layoutActions: LinearLayout = itemView.findViewById(R.id.layout_actions)
        val btnApprove: Button = itemView.findViewById(R.id.btn_approve)
        val btnReject: Button = itemView.findViewById(R.id.btn_reject)
        val btnCompletePinjam: CardView = itemView.findViewById(R.id.btn_complete_borrow)


        fun bind(request: PinjamRequest) {
            tvItemName.text = "${request.barangNama} (${request.jumlah} Unit)"
            tvBorrower.text = "${request.username} - ${request.jurusanPeminjam}"
            tvDates.text = "${request.tanggalPinjam} s/d ${request.tanggalKembali}"
            tvReason.text = "\"${request.alasan}\""
            tvStatus.text = request.status.capitalize()

            // Styling berdasarkan status
            when (request.status.lowercase()) {
                "pending" -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#F59E0B")) // Orange
                    layoutActions.visibility = View.VISIBLE
                    btnCompletePinjam.visibility = View.GONE
                }
                "approved" -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#10B981")) // Green
                    layoutActions.visibility = View.GONE
                    btnCompletePinjam.visibility = View.VISIBLE
                }
                "rejected" -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#EF4444")) // Red
                    layoutActions.visibility = View.GONE
                    btnCompletePinjam.visibility = View.GONE
                }
                else -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#64748B")) // Grey
                    layoutActions.visibility = View.GONE
                    btnCompletePinjam.visibility = View.GONE
                }
            }

            // Click Listeners
            btnApprove.setOnClickListener { onActionClick(request, "approved") }
            btnReject.setOnClickListener { onActionClick(request, "rejected") }
            btnCompletePinjam.setOnClickListener { onCompleteClick(request) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_request_admin, parent, false)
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