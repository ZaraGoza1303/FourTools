package com.example.fourtools.adapter

import android.app.AlertDialog
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.ArrayAdapter
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.model.User
import com.example.fourtools.util.DatabaseHelper

class AdminRequestAdapter(
    private var requestList: List<PinjamRequest>,
    private var guruList: List<User>,
    private val onApproveWithGuru: (PinjamRequest, Int, String) -> Unit,
    private val onActionClick: (PinjamRequest, String) -> Unit,
    private val onCompleteClick: (PinjamRequest) -> Unit
) : RecyclerView.Adapter<AdminRequestAdapter.RequestViewHolder>() {

    fun updateGuruList(newGuruList: List<User>) {
        guruList = newGuruList
    }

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
        val layoutPenanggungJawab: LinearLayout = itemView.findViewById(R.id.layout_penanggung_jawab)
        val tvPenanggungJawab: TextView = itemView.findViewById(R.id.tv_penanggung_jawab)


        fun bind(request: PinjamRequest) {
            tvItemName.text = "${request.barangNama} (${request.jumlah} Unit)"
            tvBorrower.text = "${request.username} - ${request.jurisdictionPeminjam}"
            tvDates.text = "${request.tanggalPinjam} s/d ${request.tanggalKembali}"
            tvReason.text = "\"${request.alasan}\""

            val displayStatus = when {
                request.status == "taken" -> "Diambil"
                request.status == "returned" -> "Dikembalikan"
                else -> request.status.replaceFirstChar { it.uppercase() }
            }
            tvStatus.text = displayStatus

            // Tampilkan info penanggung jawab jika ada
            if (request.penanggungJawab.isNotEmpty()) {
                layoutPenanggungJawab.visibility = View.VISIBLE
                tvPenanggungJawab.text = "Guru: ${request.penanggungJawab}"
            } else {
                layoutPenanggungJawab.visibility = View.GONE
            }

            // Styling berdasarkan status
            when (request.status.lowercase()) {
                "pending" -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#F59E0B"))
                    layoutActions.visibility = View.VISIBLE
                    btnCompletePinjam.visibility = View.GONE
                }
                "admin_approved" -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#3B82F6"))
                    layoutActions.visibility = View.GONE
                    btnCompletePinjam.visibility = View.GONE
                }
                "guru_approved" -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#10B981"))
                    layoutActions.visibility = View.GONE
                    btnCompletePinjam.visibility = View.VISIBLE
                }
                "taken" -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#8B5CF6"))
                    layoutActions.visibility = View.GONE
                    btnCompletePinjam.visibility = View.VISIBLE
                }
                "rejected" -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#EF4444"))
                    layoutActions.visibility = View.GONE
                    btnCompletePinjam.visibility = View.GONE
                }
                "returned" -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#64748B"))
                    layoutActions.visibility = View.GONE
                    btnCompletePinjam.visibility = View.GONE
                }
                else -> {
                    tvStatus.setBackgroundColor(Color.parseColor("#64748B"))
                    layoutActions.visibility = View.GONE
                    btnCompletePinjam.visibility = View.GONE
                }
            }

            // Click Listeners
            btnApprove.setOnClickListener {
                showApproveDialog(request)
            }
            btnReject.setOnClickListener { onActionClick(request, "rejected") }
            btnCompletePinjam.setOnClickListener { onCompleteClick(request) }
        }

        private fun showApproveDialog(request: PinjamRequest) {
            val context = itemView.context
            val spinner = Spinner(context)
            
            val filteredGuru = if (guruList.isNotEmpty()) {
                guruList.filter { it.jurusan == request.jurisdictionPeminjam }
            } else {
                guruList
            }
            
            if (filteredGuru.isEmpty()) {
                android.widget.Toast.makeText(context, "Tidak ada guru untuk jurisdiction ${request.jurisdictionPeminjam}", android.widget.Toast.LENGTH_SHORT).show()
                return
            }
            
            val guruNames = filteredGuru.map { it.nama }
            val adapter = ArrayAdapter(context, android.R.layout.simple_spinner_item, guruNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinner.adapter = adapter

            val layout = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(50, 30, 50, 10)
            }
            layout.addView(TextView(context).apply {
                text = "Pilih guru penanggung jawab:"
                setPadding(0, 0, 0, 20)
            })
            layout.addView(spinner)

            AlertDialog.Builder(context)
                .setTitle("Pilih Guru Penanggung Jawab")
                .setMessage("Barang: ${request.barangNama}\nPeminjam: ${request.username} (${request.jurisdictionPeminjam})")
                .setView(layout)
                .setPositiveButton("Setuju") { _, _ ->
                    val selectedPosition = spinner.selectedItemPosition
                    val selectedGuru = filteredGuru[selectedPosition]
                    onApproveWithGuru(request, selectedGuru.id, selectedGuru.nama)
                }
                .setNegativeButton("Batal", null)
                .show()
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