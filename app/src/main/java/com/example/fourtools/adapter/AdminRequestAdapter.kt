package com.example.fourtools.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest

class AdminRequestAdapter(
    private var requestList: List<PinjamRequest>,
    private var isSelectionMode: Boolean = false,
    private var selectedIds: MutableSet<String> = mutableSetOf(),
    private val onItemClick: (PinjamRequest) -> Unit,
    private val onItemLongClick: (PinjamRequest) -> Unit,
    private val onSelectionChanged: (Int) -> Unit
) : RecyclerView.Adapter<AdminRequestAdapter.RequestViewHolder>() {

    inner class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkboxSelect: CheckBox = itemView.findViewById(R.id.checkbox_select)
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
                "waiting_confirmation" -> "Waiting Confirmation" to R.drawable.bg_status_pending
                "returned" -> "Returned" to R.drawable.bg_status_returned
                else -> request.status.replaceFirstChar { it.uppercase() } to R.drawable.bg_status_pending
            }

            tvStatusBadge.text = statusText
            tvStatusBadge.setBackgroundResource(statusBg)

            checkboxSelect.visibility = if (isSelectionMode) View.VISIBLE else View.GONE
            checkboxSelect.isChecked = selectedIds.contains(request.id)

            itemView.setOnClickListener {
                if (isSelectionMode) {
                    toggleSelection(request.id)
                } else {
                    onItemClick(request)
                }
            }

            itemView.setOnLongClickListener {
                if (!isSelectionMode) {
                    onItemLongClick(request)
                }
                true
            }

            checkboxSelect.setOnClickListener {
                if (isSelectionMode) {
                    toggleSelection(request.id)
                }
            }
        }

        private fun toggleSelection(id: String) {
            if (selectedIds.contains(id)) {
                selectedIds.remove(id)
            } else {
                selectedIds.add(id)
            }
            checkboxSelect.isChecked = selectedIds.contains(id)
            onSelectionChanged(selectedIds.size)
            notifyDataSetChanged()
        }

        fun selectItem(id: String) {
            if (!selectedIds.contains(id)) {
                selectedIds.add(id)
                onSelectionChanged(selectedIds.size)
                notifyDataSetChanged()
            }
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

    fun setSelectionMode(enabled: Boolean) {
        isSelectionMode = enabled
        if (!enabled) {
            selectedIds.clear()
        }
        notifyDataSetChanged()
    }

    fun isSelectionModeEnabled(): Boolean = isSelectionMode

    fun getSelectedIds(): Set<String> = selectedIds.toSet()

    fun selectAll() {
        selectedIds.clear()
        selectedIds.addAll(requestList.map { it.id })
        onSelectionChanged(selectedIds.size)
        notifyDataSetChanged()
    }

    fun clearSelection() {
        selectedIds.clear()
        onSelectionChanged(0)
        notifyDataSetChanged()
    }

    fun isItemDeletable(request: PinjamRequest): Boolean = true

    fun selectItemById(id: String) {
        if (!selectedIds.contains(id)) {
            selectedIds.add(id)
            onSelectionChanged(selectedIds.size)
            notifyDataSetChanged()
        }
    }
}