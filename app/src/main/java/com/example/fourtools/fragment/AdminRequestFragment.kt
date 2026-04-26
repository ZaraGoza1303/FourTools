package com.example.fourtools.fragment

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fourtools.R
import com.example.fourtools.adapter.AdminRequestAdapter
import com.example.fourtools.databinding.FragmentAdminRequestBinding
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import kotlinx.coroutines.launch

class AdminRequestFragment : Fragment() {
    private var _binding: FragmentAdminRequestBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: AdminRequestAdapter
    private var currentFilter: String? = null
    private var isSelectionMode = false
    private var allRequests: List<PinjamRequest> = emptyList()
    private lateinit var chipAll: TextView
    private lateinit var chipPending: TextView
    private lateinit var chipApproved: TextView
    private lateinit var chipTaken: TextView
    private lateinit var chipRejected: TextView
    private lateinit var chipReturned: TextView
    private lateinit var chipMenungguKonfirmasi: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminRequestBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        setupRecyclerView()
        setupChipListeners()
        setupSelectionListeners()
        loadRequests()
    }

    private fun initViews(view: View) {
        chipAll = view.findViewById(R.id.chip_all)
        chipPending = view.findViewById(R.id.chip_pending)
        chipApproved = view.findViewById(R.id.chip_approved)
        chipTaken = view.findViewById(R.id.chip_taken)
        chipRejected = view.findViewById(R.id.chip_rejected)
        chipReturned = view.findViewById(R.id.chip_returned)
        chipMenungguKonfirmasi = view.findViewById(R.id.chip_waiting_confirmation)
    }

    private fun setupRecyclerView() {
        adapter = AdminRequestAdapter(
            requestList = emptyList(),
            isSelectionMode = false,
            selectedIds = mutableSetOf(),
            onItemClick = { request -> showRequestDetail(request) },
            onItemLongClick = { request -> onItemLongPressed(request) },
            onSelectionChanged = { count -> updateSelectionUI(count) }
        )
        binding.rvRequests.layoutManager = LinearLayoutManager(context)
        binding.rvRequests.adapter = adapter
    }

    private fun setupChipListeners() {
        chipAll.setOnClickListener { setFilter(null) }
        chipPending.setOnClickListener { setFilter("pending") }
        chipApproved.setOnClickListener { setFilter("approved") }
        chipTaken.setOnClickListener { setFilter("taken") }
        chipRejected.setOnClickListener { setFilter("rejected") }
        chipReturned.setOnClickListener { setFilter("returned") }
        chipMenungguKonfirmasi.setOnClickListener { setFilter("waiting_confirmation") }
    }

    private fun setupSelectionListeners() {
        binding.btnCancelSelection.setOnClickListener {
            exitSelectionMode()
        }

        binding.btnSelectAll.setOnClickListener {
            adapter.selectAll()
        }

        binding.btnDeleteSelected.setOnClickListener {
            val selectedIds = adapter.getSelectedIds()
            if (selectedIds.isNotEmpty()) {
                showDeleteConfirmation(selectedIds.toList())
            }
        }
    }

    private fun enterSelectionMode(requestId: String? = null) {
        isSelectionMode = true
        binding.tvTitle.text = "Pilih Request"
        binding.layoutSelectionHeader.visibility = View.VISIBLE
        adapter.setSelectionMode(true)
        requestId?.let { adapter.selectItemById(it) }
    }

    private fun exitSelectionMode() {
        isSelectionMode = false
        binding.tvTitle.text = "Requests"
        binding.layoutSelectionHeader.visibility = View.GONE
        adapter.setSelectionMode(false)
        adapter.clearSelection()
    }

    private fun updateSelectionUI(count: Int) {
        binding.tvSelectedCount.text = "$count dipilih"
    }

    private fun onItemLongPressed(request: PinjamRequest) {
        enterSelectionMode(request.id)
    }

    private fun showDeleteConfirmation(requestIds: List<String>) {
        val count = requestIds.size
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Request")
            .setMessage("Hapus $count request yang dipilih?")
            .setPositiveButton("Hapus") { _, _ -> deleteRequests(requestIds) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteSingleRequest(requestId: String) {
        lifecycleScope.launch {
            try {
                val result = PinjamRequestRepository.deletePinjamRequest(requestId)
                if (result.isSuccess) {
                    Toast.makeText(context, "Request dihapus", Toast.LENGTH_SHORT).show()
                    loadRequests()
                } else {
                    Toast.makeText(context, "Gagal hapus", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteRequests(requestIds: List<String>) {
        lifecycleScope.launch {
            try {
                var successCount = 0
                requestIds.forEach { id ->
                    val result = PinjamRequestRepository.deletePinjamRequest(id)
                    if (result.isSuccess) successCount++
                }
                Toast.makeText(context, "$successCount request dihapus", Toast.LENGTH_SHORT).show()
                exitSelectionMode()
                loadRequests()
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setFilter(status: String?) {
        currentFilter = status
        updateChipUI()
        loadRequests()
    }

    private fun updateChipUI() {
        listOf(chipAll, chipPending, chipApproved, chipTaken, chipRejected, chipMenungguKonfirmasi, chipReturned).forEach { chip ->
            chip.setBackgroundResource(R.drawable.bg_chip_unselected)
            chip.setTextColor(Color.parseColor("#64748B"))
        }

        val selectedChip = when (currentFilter) {
            null -> chipAll
            "pending" -> chipPending
            "approved" -> chipApproved
            "taken" -> chipTaken
            "rejected" -> chipRejected
            "waiting_confirmation" -> chipMenungguKonfirmasi
            "returned" -> chipReturned
            else -> chipAll
        }
        selectedChip.setBackgroundResource(R.drawable.bg_chip_selected)
        selectedChip.setTextColor(Color.WHITE)
    }

    private fun loadRequests() {
        binding.shimmerRequests.visibility = View.VISIBLE
        binding.shimmerRequests.startShimmer()
        binding.rvRequests.visibility = View.GONE
        binding.tvEmpty.visibility = View.GONE
        
        lifecycleScope.launch {
            try {
                allRequests = PinjamRequestRepository.getAllPinjamRequests()
                    .sortedByDescending { it.createdAt }

                val filteredList = when (currentFilter) {
                    null -> allRequests
                    "pending" -> allRequests.filter { it.status == "pending" }
                    "approved" -> allRequests.filter { it.status == "approved" }
                    "taken" -> allRequests.filter { it.status == "taken" }
                    "rejected" -> allRequests.filter { it.status == "rejected" }
                    "waiting_confirmation" -> allRequests.filter { it.status == "waiting_confirmation" }
                    "returned" -> allRequests.filter { it.status == "returned" }
                    else -> allRequests
                }

                binding.shimmerRequests.stopShimmer()
                binding.shimmerRequests.visibility = View.GONE

                if (filteredList.isEmpty()) {
                    binding.rvRequests.visibility = View.GONE
                    binding.tvEmpty.visibility = View.VISIBLE
                } else {
                    binding.rvRequests.visibility = View.VISIBLE
                    binding.tvEmpty.visibility = View.GONE
                    adapter.updateList(filteredList)
                }
            } catch (e: Exception) {
                binding.shimmerRequests.stopShimmer()
                binding.shimmerRequests.visibility = View.GONE
                binding.rvRequests.visibility = View.VISIBLE
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showRequestDetail(request: PinjamRequest) {
        if (request.status == "waiting_confirmation") {
            showReturnProofDetail(request)
            return
        }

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
                    onReject = { req -> rejectRequest(req) },
                    onDelete = { req -> 
                    android.app.AlertDialog.Builder(requireContext())
                        .setTitle("Hapus Request")
                        .setMessage("Hapus request ${req.barangNama}?")
                        .setPositiveButton("Hapus") { _, _ -> deleteSingleRequest(req.id) }
                        .setNegativeButton("Batal", null)
                        .show() 
                }
                )
                bottomSheet.show(parentFragmentManager, "RequestDetail")
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showReturnProofDetail(request: PinjamRequest) {
        lifecycleScope.launch {
            try {
                val bottomSheet = BuktiPengembalianBottomSheet.newInstance(request)
                bottomSheet.onConfirmed = {
                    loadRequests()
                }
                bottomSheet.show(parentFragmentManager, "BuktiPengembalian")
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
                    loadRequests()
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
                            loadRequests()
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
        if (!isSelectionMode) {
            updateChipUI()
            loadRequests()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}