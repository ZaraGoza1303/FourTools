package com.example.fourtools.fragment

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.GuruActivity
import com.example.fourtools.R
import com.example.fourtools.adapter.GuruRequestAdapter
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import kotlinx.coroutines.launch

class GuruRequestFragment : Fragment() {

    private lateinit var rvRequests: RecyclerView
    private lateinit var adapter: GuruRequestAdapter
    private lateinit var tvEmpty: LinearLayout
    private lateinit var chipPending: TextView
    private lateinit var chipApproved: TextView
    private lateinit var chipHistory: TextView

    private var currentFilter: String = "pending"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_guru_request, container, false)
        initViews(view)
        setupRecyclerView()
        setupChips()
        loadData()
        return view
    }

    private fun initViews(view: View) {
        rvRequests = view.findViewById(R.id.rv_requests)
        tvEmpty = view.findViewById(R.id.tv_empty)
        chipPending = view.findViewById(R.id.chip_pending)
        chipApproved = view.findViewById(R.id.chip_approved)
        chipHistory = view.findViewById(R.id.chip_history)
    }

    private fun setupRecyclerView() {
        val guruActivity = activity as GuruActivity
        val guruName = guruActivity.getGuruName()
        val guruJurusan = guruActivity.getGuruJurusan()

        adapter = GuruRequestAdapter(
            requestList = listOf(),
            onApproveClick = { request -> handleApprove(request) },
            onRejectClick = { request -> handleReject(request) },
            onReturnClick = { request -> handleReturn(request) },
            onItemClick = { request -> showRequestDetail(request) }
        )

        rvRequests.layoutManager = LinearLayoutManager(context)
        rvRequests.adapter = adapter

        (view?.findViewById(R.id.tv_jurusan) as? TextView)?.text = "$guruName - $guruJurusan"
    }

    private fun setupChips() {
        chipPending.setOnClickListener {
            currentFilter = "pending"
            updateChipUI()
            loadData()
        }
        chipApproved.setOnClickListener {
            currentFilter = "approved"
            updateChipUI()
            loadData()
        }
        chipHistory.setOnClickListener {
            currentFilter = "history"
            updateChipUI()
            loadData()
        }
    }

    private fun updateChipUI() {
        val selectedBg = Color.parseColor("#3B82F6")
        val unselectedBg = Color.parseColor("#F1F5F9")
        val selectedText = Color.WHITE
        val unselectedText = Color.parseColor("#64748B")

        listOf(chipPending, chipApproved, chipHistory).forEach { chip ->
            chip.setBackgroundColor(unselectedBg)
            chip.setTextColor(unselectedText)
        }

        val selectedChip = when (currentFilter) {
            "pending" -> chipPending
            "approved" -> chipApproved
            "history" -> chipHistory
            else -> chipPending
        }
        selectedChip.setBackgroundColor(selectedBg)
        selectedChip.setTextColor(selectedText)
    }

    private fun loadData() {
        val guruActivity = activity as GuruActivity
        val guruId = guruActivity.getGuruId()

        lifecycleScope.launch {
            try {
                val allRequests = PinjamRequestRepository.getRequestsByGuruId(guruId)

                val filteredList = when (currentFilter) {
                    "pending" -> allRequests.filter { it.status == "pending" && it.guruId == guruId }
                    "approved" -> allRequests.filter { it.status == "guru_approved" || it.status == "taken" }
                    "history" -> allRequests.filter { it.status == "rejected" || it.status == "returned" }
                    else -> allRequests
                }

                adapter.updateList(filteredList)

                if (filteredList.isEmpty()) {
                    rvRequests.visibility = View.GONE
                    tvEmpty.visibility = View.VISIBLE
                } else {
                    rvRequests.visibility = View.VISIBLE
                    tvEmpty.visibility = View.GONE
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleApprove(request: PinjamRequest) {
        val guruActivity = activity as GuruActivity
        val guruId = guruActivity.getGuruId()
        val guruName = guruActivity.getGuruName()
        val qrCode = "FOURTOOLS-${request.id}"

        lifecycleScope.launch {
            val result = PinjamRequestRepository.approveByGuruWithToken(request.id, guruId, guruName, qrCode)
            if (result.isSuccess) {
                Toast.makeText(context, "Disetujui! Token aktif 24 jam.", Toast.LENGTH_SHORT).show()
                loadData()
            } else {
                Toast.makeText(context, "Gagal: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleReject(request: PinjamRequest) {
        lifecycleScope.launch {
            val result = PinjamRequestRepository.updateRequestStatus(request.id, "rejected")
            if (result.isSuccess) {
                Toast.makeText(context, "Ditolak", Toast.LENGTH_SHORT).show()
                loadData()
            } else {
                Toast.makeText(context, "Gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun handleReturn(request: PinjamRequest) {
        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Pengembalian")
            .setMessage("Apakah barang ${request.barangNama} sudah dikembalikan?")
            .setPositiveButton("Ya") { _, _ ->
                prosesReturn(request)
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .show()
    }

    private fun prosesReturn(request: PinjamRequest) {
        lifecycleScope.launch {
            val result = PinjamRequestRepository.confirmReturn(request.id)
            if (result.isSuccess) {
                Toast.makeText(context, "Dikembalikan!", Toast.LENGTH_SHORT).show()
                loadData()
            } else {
                Toast.makeText(context, "Gagal: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showRequestDetail(request: PinjamRequest) {
        lifecycleScope.launch {
            val barang = BarangRepository.getBarangById(request.barangId)
            val gambar = barang?.gambar
            val lokasi = barang?.lokasi

            val bottomSheet = RequestDetailBottomSheet.newInstance(request, gambar, lokasi)
            bottomSheet.show(parentFragmentManager, "RequestDetailSheet")
        }
    }

    override fun onResume() {
        super.onResume()
        updateChipUI()
        loadData()
    }
}