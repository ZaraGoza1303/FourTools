package com.example.fourtools.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.KmRequestAdapter
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.util.DatabaseHelper

class KmRequestFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvRequests: RecyclerView
    private lateinit var adapter: KmRequestAdapter
    private lateinit var llEmptyState: LinearLayout

    // Filter chips
    private lateinit var chipAll: TextView
    private lateinit var chipPending: TextView
    private lateinit var chipApproved: TextView
    private lateinit var chipRejected: TextView

    private var currentFilter: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_km_request, container, false)

        dbHelper = DatabaseHelper(requireContext())
        initViews(view)
        setupRecyclerView()
        setupListeners()
        loadData()

        return view
    }

    private fun initViews(view: View) {
        rvRequests = view.findViewById(R.id.rv_requests_km)
        llEmptyState = view.findViewById(R.id.tv_empty_state)

        chipAll = view.findViewById(R.id.chip_all)
        chipPending = view.findViewById(R.id.chip_pending)
        chipApproved = view.findViewById(R.id.chip_approved)
        chipRejected = view.findViewById(R.id.chip_rejected)
    }

    private fun setupRecyclerView() {
        adapter = KmRequestAdapter(
            requestList = listOf(),
            onItemClick = { request ->
                showRequestDetail(request)
            }
        )
        rvRequests.layoutManager = LinearLayoutManager(context)
        rvRequests.adapter = adapter
    }

    private fun setupListeners() {
        chipAll.setOnClickListener { setFilter(null) }
        chipPending.setOnClickListener { setFilter("pending") }
        chipApproved.setOnClickListener { setFilter("approved") }
        chipRejected.setOnClickListener { setFilter("rejected") }
    }

    private fun setFilter(status: String?) {
        currentFilter = status
        updateChipUI()
        loadData()
    }

    // =====================================================================
    // TASK 2 & 4: Fix warna chip saat dipilih — background biru + teks putih
    // =====================================================================
    private fun updateChipUI() {
        val selectedBg = Color.parseColor("#3B82F6")
        val unselectedBg = Color.parseColor("#F1F5F9")
        val selectedText = Color.WHITE
        val unselectedText = Color.parseColor("#64748B")

        // Reset semua chip ke unselected
        listOf(chipAll, chipPending, chipApproved, chipRejected).forEach { chip ->
            chip.setBackgroundColor(unselectedBg)
            chip.setTextColor(unselectedText)
        }

        // Set chip yang terpilih
        val selectedChip = when (currentFilter) {
            null -> chipAll
            "pending" -> chipPending
            "approved" -> chipApproved
            "rejected" -> chipRejected
            else -> chipAll
        }
        selectedChip.setBackgroundColor(selectedBg)
        selectedChip.setTextColor(selectedText)
    }

    private fun loadData() {
        val list = if (currentFilter == null) {
            dbHelper.getAllPinjamRequests()
        } else {
            dbHelper.getPinjamRequestsByStatus(currentFilter!!)
        }

        // Filter agar hanya tampil request milik user yang sedang login
        adapter.updateList(list)

        if (list.isEmpty()) {
            rvRequests.visibility = View.GONE
            llEmptyState.visibility = View.VISIBLE
        } else {
            rvRequests.visibility = View.VISIBLE
            llEmptyState.visibility = View.GONE
        }
    }

    private fun showRequestDetail(request: PinjamRequest) {
        android.app.AlertDialog.Builder(context)
            .setTitle("Detail Permintaan")
            .setMessage("""
                Barang: ${request.barangNama}
                Peminjam: ${request.username}
                Jurusan: ${request.jurusanPeminjam}
                Jumlah: ${request.jumlah}
                Tanggal Pinjam: ${request.tanggalPinjam}
                Tanggal Kembali: ${request.tanggalKembali}
                Status: ${request.status}
                Alasan: ${request.alasan}
            """.trimIndent())
            .setPositiveButton("Tutup", null)
            .create()
            .show()
    }

    override fun onResume() {
        super.onResume()
        // Re-apply chip UI state saat kembali ke fragment ini
        updateChipUI()
        loadData()
    }
}