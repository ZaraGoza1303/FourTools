package com.example.fourtools.fragment

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fourtools.adapter.AdminNotificationAdapter
import com.example.fourtools.databinding.FragmentAdminNotificationBinding
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import kotlinx.coroutines.launch

class AdminNotificationFragment : Fragment() {
    private var _binding: FragmentAdminNotificationBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: AdminNotificationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminNotificationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        loadNotifications()
    }

    private fun setupRecyclerView() {
        adapter = AdminNotificationAdapter(
            requestList = emptyList(),
            onItemClick = { request -> showRequestDetail(request) },
            onApproveClick = { request -> showApproveDialog(request) },
            onRejectClick = { request -> rejectRequest(request) }
        )
        binding.rvNotifications.layoutManager = LinearLayoutManager(context)
        binding.rvNotifications.adapter = adapter
    }

    private fun loadNotifications() {
        lifecycleScope.launch {
            try {
                val allRequests = mutableListOf<PinjamRequest>()
                allRequests.addAll(PinjamRequestRepository.getPinjamRequestsByStatus("pending"))
                allRequests.addAll(PinjamRequestRepository.getPinjamRequestsByStatus("approved"))
                allRequests.addAll(PinjamRequestRepository.getPinjamRequestsByStatus("rejected"))
                allRequests.addAll(PinjamRequestRepository.getPinjamRequestsByStatus("taken"))
                allRequests.addAll(PinjamRequestRepository.getPinjamRequestsByStatus("returned"))

                val pendingCount = PinjamRequestRepository.getPinjamRequestsByStatus("pending").size
                binding.tvNotificationCount.text = pendingCount.toString()

                if (allRequests.isEmpty()) {
                    binding.rvNotifications.visibility = View.GONE
                    binding.tvEmpty.visibility = View.VISIBLE
                } else {
                    binding.rvNotifications.visibility = View.VISIBLE
                    binding.tvEmpty.visibility = View.GONE
                    adapter.updateList(allRequests)
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showRequestDetail(request: PinjamRequest) {
        lifecycleScope.launch {
            try {
                val lokasiAmbil = try {
                    val barang = BarangRepository.getBarangById(request.barangId)
                    barang?.lokasi ?: ""
                } catch (e: Exception) { "" }

                val detailMessage = buildString {
                    appendLine("Barang: ${request.barangNama}")
                    appendLine("Peminjam: ${request.username}")
                    appendLine("Jurusan: ${request.jurisdictionPeminjam}")
                    appendLine("Jumlah: ${request.jumlah}")
                    appendLine("Tanggal Pinjam: ${request.tanggalPinjam}")
                    appendLine("Tanggal Kembali: ${request.tanggalKembali}")
                    appendLine("Status: ${request.status}")
                    appendLine("Alasan: ${request.alasan}")

                    if (request.status == "approved" || request.status == "taken" || request.status == "returned") {
                        appendLine("")
                        appendLine("=== Info Pengambilan ===")
                        appendLine("Lokasi Ambil: $lokasiAmbil")
                        if (!request.penanggungJawab.isNullOrEmpty()) {
                            appendLine("Penanggung Jawab: ${request.penanggungJawab}")
                        }
                        if (request.statusDiambil == "sudah_ambil" && !request.tanggalDiambil.isNullOrEmpty()) {
                            appendLine("Tanggal Diambil: ${request.tanggalDiambil}")
                        }
                    }
                }

                val dialog = AlertDialog.Builder(requireContext())
                    .setTitle("Detail Permintaan")
                    .setMessage(detailMessage)
                    .setPositiveButton("Tutup", null)

                if (request.status == "pending") {
                    dialog.setNeutralButton("Setuju") { _, _ -> showApproveDialog(request) }
                    dialog.setNegativeButton("Tolak") { _, _ -> rejectRequest(request) }
                } else if (request.status == "taken") {
                    dialog.setNeutralButton("Konfirmasi Kembali") { _, _ -> updateRequestStatus(request.id, "returned") }
                }

                dialog.create().show()
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showApproveDialog(request: PinjamRequest) {
        val editText = EditText(requireContext()).apply {
            hint = "Nama guru penanggung jawab"
            setPadding(48, 32, 48, 32)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Setuju & Tambah Penanggung Jawab")
            .setMessage("Masukkan nama guru:")
            .setView(editText)
            .setPositiveButton("Setuju") { _, _ ->
                val guru = editText.text.toString().trim()
                if (guru.isNotEmpty()) {
                    approveRequest(request.id, guru)
                } else {
                    Toast.makeText(context, "Nama guru tidak boleh kosong", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun approveRequest(requestId: String, guru: String) {
        lifecycleScope.launch {
            try {
                val result = PinjamRequestRepository.approveRequestWithGuru(requestId, guru)
                if (result.isSuccess) {
                    Toast.makeText(context, "Disetujui: $guru", Toast.LENGTH_SHORT).show()
                    loadNotifications()
                } else {
                    Toast.makeText(context, "Gagal", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun rejectRequest(request: PinjamRequest) {
        AlertDialog.Builder(requireContext())
            .setTitle("Tolak Permintaan")
            .setMessage("Tolak ${request.barangNama}?")
            .setPositiveButton("Tolak") { _, _ ->
                updateRequestStatus(request.id, "rejected")
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateRequestStatus(requestId: String, status: String) {
        lifecycleScope.launch {
            try {
                val result = PinjamRequestRepository.updateRequestStatus(requestId, status)
                if (result.isSuccess) {
                    Toast.makeText(context, "Status diperbarui", Toast.LENGTH_SHORT).show()
                    loadNotifications()
                } else {
                    Toast.makeText(context, "Gagal", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}