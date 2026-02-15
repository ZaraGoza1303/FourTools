package com.example.fourtools.fragment

import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.AdminRequestAdapter
import com.example.fourtools.util.DatabaseHelper

class RequestFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvRequests: RecyclerView
    private lateinit var adapter: AdminRequestAdapter
    private lateinit var btnFilterPending: TextView
    private lateinit var btnFilterHistory: TextView

    // Default filter
    private var isShowPending = true

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_request, container, false)

        // Init Views
        rvRequests = view.findViewById(R.id.rv_requests)
        btnFilterPending = view.findViewById(R.id.filter_pending)
        btnFilterHistory = view.findViewById(R.id.filter_history)

        // Init DB
        dbHelper = DatabaseHelper(requireContext())

        setupRecyclerView()
        setupFilters()
        loadData()

        return view
    }

    private fun setupRecyclerView() {
        adapter = AdminRequestAdapter(
            requestList = listOf(),
            onActionClick = { request, action ->
                handleRequestAction(request.id, action)
            },
            onCompleteClick = { request ->
                handleCompleteAction(request.id)
            }
        )

        rvRequests.layoutManager = LinearLayoutManager(context)
        rvRequests.adapter = adapter
    }

    private fun setupFilters() {
        btnFilterPending.setOnClickListener {
            isShowPending = true
            updateFilterUI()
            loadData()
        }

        btnFilterHistory.setOnClickListener {
            isShowPending = false
            updateFilterUI()
            loadData()
        }
    }

    private fun updateFilterUI() {
        if (isShowPending) {
            btnFilterPending.setBackgroundColor(Color.parseColor("#3B82F6")) // Blue
            btnFilterPending.setTextColor(Color.WHITE)
            btnFilterHistory.setBackgroundColor(Color.parseColor("#E2E8F0")) // Gray
            btnFilterHistory.setTextColor(Color.parseColor("#64748B"))
        } else {
            btnFilterHistory.setBackgroundColor(Color.parseColor("#3B82F6"))
            btnFilterHistory.setTextColor(Color.WHITE)
            btnFilterPending.setBackgroundColor(Color.parseColor("#E2E8F0"))
            btnFilterPending.setTextColor(Color.parseColor("#64748B"))
        }
    }

    private fun loadData() {
        val allRequests = dbHelper.getAllPinjamRequests() // Sesuaikan nama method di DB Helper kamu

        val filteredList = if (isShowPending) {
            allRequests.filter { it.status == "pending" }
        } else {
            allRequests.filter { it.status != "pending" }
        }

        adapter.updateList(filteredList)

    }

    private fun handleRequestAction(requestId: Int, status: String) {
        val success = dbHelper.updateRequestStatus(requestId, status)

        if (success) {
            val message = if(status == "approved") "Permintaan disetujui" else "Permintaan ditolak"
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            loadData() // Refresh list
        } else {
            Toast.makeText(context, "Gagal memproses permintaan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleCompleteAction(requestId: Int){
        val success = dbHelper.updateRequestStatus(requestId, "returned")

        if (success) {
            val statusDelete = dbHelper.deletePinjamRequest(requestId)
            if (!statusDelete) {
                Toast.makeText(context, "Gagal menghapus data", Toast.LENGTH_SHORT).show()
                return
            }

            val message = "Barang telah dikembalikan"
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            loadData() // Refresh list
        } else {
            Toast.makeText(context, "Gagal memproses permintaan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadData() // Refresh data when returning to this tab
    }
}