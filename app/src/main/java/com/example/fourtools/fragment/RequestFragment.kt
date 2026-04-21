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
import com.example.fourtools.repository.PinjamRequestRepository
import com.example.fourtools.repository.UserRepository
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
        lifecycleScope.launch {
            try {
                val guruList = UserRepository.getAllGuru()
                adapter = AdminRequestAdapter(
                    requestList = listOf(),
                    guruList = guruList,
                    onApproveWithGuru = { request, guruId, guruNama ->
                        handleApproveWithGuru(request.id, guruId, guruNama)
                    },
                    onActionClick = { request, action ->
                        handleRequestAction(request.id, action)
                    },
                    onCompleteClick = { request ->
                        handleCompleteAction(request.id)
                    }
                )
                rvRequests.layoutManager = LinearLayoutManager(context)
                rvRequests.adapter = adapter
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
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
                    "approved" -> allRequests.filter { it.status == "admin_approved" }
                    "taken" -> allRequests.filter { it.status == "taken" || it.status == "guru_approved" }
                    "history" -> allRequests.filter { it.status == "rejected" || it.status == "returned" }
                    else -> allRequests
                }

                adapter.updateList(filteredList)

                if (filteredList.isEmpty()) {
                    rvRequests.visibility = View.GONE
                    tvEmpty.visibility = View.VISIBLE
                    tvEmpty.text = when (currentFilter) {
                        "pending" -> "Tidak ada permintaan pending"
                        "approved" -> "Menunggu persetujuan guru"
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

    private fun handleApproveWithGuru(requestId: String, guruId: String, guruNama: String) {
        lifecycleScope.launch {
            val result = PinjamRequestRepository.approveByAdminWithGuru(requestId, guruId, guruNama)
            if (result.isSuccess) {
                Toast.makeText(context, "Disetujui! Ke $guruNama", Toast.LENGTH_SHORT).show()
                loadData()
            } else {
                Toast.makeText(context, "Gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleRequestAction(requestId: String, status: String) {
        lifecycleScope.launch {
            val result = PinjamRequestRepository.updateRequestStatus(requestId, status)
            if (result.isSuccess) {
                val message = if (status == "approved") "Disetujui" else "Ditolak"
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                loadData()
            } else {
                Toast.makeText(context, "Gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleCompleteAction(requestId: String) {
        lifecycleScope.launch {
            val result = PinjamRequestRepository.updateRequestStatus(requestId, "returned")
            if (result.isSuccess) {
                Toast.makeText(context, "Dikembalikan", Toast.LENGTH_SHORT).show()
                loadData()
            } else {
                Toast.makeText(context, "Gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}