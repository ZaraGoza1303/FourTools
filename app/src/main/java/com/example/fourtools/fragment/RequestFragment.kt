package com.example.fourtools.fragment

import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.AdminRequestAdapter
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import kotlinx.coroutines.launch

class RequestFragment : Fragment() {

    private lateinit var rvRequests: RecyclerView
    private lateinit var adapter: AdminRequestAdapter
    private lateinit var btnFilterPending: TextView
    private lateinit var btnFilterApproved: TextView
    private lateinit var btnFilterTaken: TextView
    private lateinit var btnFilterHistory: TextView
    private lateinit var tvEmpty: TextView

    private var currentFilter: String = "pending"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_request, container, false)

        rvRequests = view.findViewById(R.id.rv_requests)
        btnFilterPending = view.findViewById(R.id.filter_pending)
        btnFilterApproved = view.findViewById(R.id.filter_approved)
        btnFilterTaken = view.findViewById(R.id.filter_taken)
        btnFilterHistory = view.findViewById(R.id.filter_history)
        tvEmpty = view.findViewById(R.id.tv_empty)

        setupRecyclerView()
        setupFilters()
        loadData()

        return view
    }

    private fun setupRecyclerView() {
        adapter = AdminRequestAdapter(
            requestList = emptyList(),
            onItemClick = { request -> showRequestDetail(request) }
        )
        rvRequests.layoutManager = LinearLayoutManager(context)
        rvRequests.adapter = adapter
    }

    private fun setupFilters() {
        btnFilterPending.setOnClickListener {
            currentFilter = "pending"
            updateFilterUI()
            loadData()
        }
        btnFilterApproved.setOnClickListener {
            currentFilter = "approved"
            updateFilterUI()
            loadData()
        }
        btnFilterTaken.setOnClickListener {
            currentFilter = "taken"
            updateFilterUI()
            loadData()
        }
        btnFilterHistory.setOnClickListener {
            currentFilter = "history"
            updateFilterUI()
            loadData()
        }
    }

    private fun updateFilterUI() {
        val selectedBg = Color.parseColor("#3B82F6")
        val unselectedBg = Color.parseColor("#E2E8F0")
        val selectedText = Color.WHITE
        val unselectedText = Color.parseColor("#64748B")

        listOf(btnFilterPending, btnFilterApproved, btnFilterTaken, btnFilterHistory).forEach { chip ->
            chip.setBackgroundColor(unselectedBg)
            chip.setTextColor(unselectedText)
        }

        val selectedChip = when (currentFilter) {
            "pending" -> btnFilterPending
            "approved" -> btnFilterApproved
            "taken" -> btnFilterTaken
            "history" -> btnFilterHistory
            else -> btnFilterPending
        }
        selectedChip.setBackgroundColor(selectedBg)
        selectedChip.setTextColor(selectedText)
    }

    private fun loadData() {
        lifecycleScope.launch {
            try {
                val allRequests = PinjamRequestRepository.getAllPinjamRequests()

                val filteredList = when (currentFilter) {
                    "pending" -> allRequests.filter { it.status == "pending" }
                    "approved" -> allRequests.filter { it.status == "approved" }
                    "taken" -> allRequests.filter { it.status == "taken" }
                    "history" -> allRequests.filter { it.status == "rejected" || it.status == "returned" }
                    else -> allRequests
                }

                adapter.updateList(filteredList)

                if (filteredList.isEmpty()) {
                    rvRequests.visibility = View.GONE
                    tvEmpty.visibility = View.VISIBLE
                    tvEmpty.text = when (currentFilter) {
                        "pending" -> "Tidak ada permintaan pending"
                        "approved" -> "Tidak ada permintaan disetujui"
                        "taken" -> "Tidak ada barang diambil"
                        "history" -> "Belum ada riwayat"
                        else -> "Tidak ada data"
                    }
                } else {
                    rvRequests.visibility = View.VISIBLE
                    tvEmpty.visibility = View.GONE
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showRequestDetail(request: PinjamRequest) {
        lifecycleScope.launch {
            try {
                val barang = BarangRepository.getBarangById(request.barangId)
                val gambar = barang?.gambar
                val lokasiAmbil = barang?.lokasi ?: ""

                val bottomSheet = RequestDetailBottomSheet.newInstance(
                    request = request,
                    gambar = gambar,
                    lokasi = lokasiAmbil,
                    isAdmin = true,
                    onApprove = { req -> showApproveDialog(req) },
                    onReject = { req -> rejectRequest(req) }
                )
                bottomSheet.show(parentFragmentManager, "RequestDetail")
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showApproveDialog(request: PinjamRequest) {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Setujui Permintaan")
            .setMessage("Barang: ${request.barangNama}\nPeminjam: ${request.username}\nJumlah: ${request.jumlah}\n\nQR Token akan di-generate dan berlaku 24 jam.")
            .setPositiveButton("Setuju") { _, _ -> approveRequest(request.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun approveRequest(requestId: String) {
        lifecycleScope.launch {
            try {
                val qrCode = "QR-${requestId.substring(0, 8)}-${System.currentTimeMillis()}"
                val result = PinjamRequestRepository.approveRequest(requestId, qrCode)
                if (result.isSuccess) {
                    Toast.makeText(context, "Disetujui. QR Token di-generate.", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(context, "Gagal", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun rejectRequest(request: PinjamRequest) {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Tolak Permintaan")
            .setMessage("Tolak ${request.barangNama}?")
            .setPositiveButton("Tolak") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val result = PinjamRequestRepository.rejectRequest(request.id)
                        if (result.isSuccess) {
                            Toast.makeText(context, "Ditolak", Toast.LENGTH_SHORT).show()
                            loadData()
                        } else {
                            Toast.makeText(context, "Gagal", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}