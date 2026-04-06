package com.example.fourtools.fragment

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fourtools.adapter.AdminNotificationAdapter
import com.example.fourtools.databinding.FragmentAdminNotificationBinding
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.util.DatabaseHelper

class AdminNotificationFragment : Fragment() {
    private var _binding: FragmentAdminNotificationBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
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
        dbHelper = DatabaseHelper(requireContext())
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
        val allRequests = mutableListOf<PinjamRequest>()
        allRequests.addAll(dbHelper.getPinjamRequestsByStatus("pending"))
        allRequests.addAll(dbHelper.getPinjamRequestsByStatus("approved"))
        allRequests.addAll(dbHelper.getPinjamRequestsByStatus("rejected"))
        allRequests.addAll(dbHelper.getPinjamRequestsByStatus("taken"))
        allRequests.addAll(dbHelper.getPinjamRequestsByStatus("returned"))

        val pendingCount = dbHelper.getPinjamRequestsByStatus("pending").size
        binding.tvNotificationCount.text = pendingCount.toString()

        if (allRequests.isEmpty()) {
            binding.rvNotifications.visibility = View.GONE
            binding.tvEmpty.visibility = View.VISIBLE
        } else {
            binding.rvNotifications.visibility = View.VISIBLE
            binding.tvEmpty.visibility = View.GONE
            adapter.updateList(allRequests)
        }
    }

    private fun showRequestDetail(request: PinjamRequest) {
        val lokasiAmbil = dbHelper.getBarangLokasi(request.barangId)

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
                if (request.penanggungJawab.isNotEmpty()) {
                    appendLine("Penanggung Jawab: ${request.penanggungJawab}")
                }
                if (request.statusDiambil == "sudah_ambil" && request.tanggalDiambil.isNotEmpty()) {
                    appendLine("Tanggal Diambil: ${request.tanggalDiambil}")
                }
            }
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Detail Permintaan")
            .setMessage(detailMessage)
            .setPositiveButton("Tutup", null)

        if (request.status == "pending") {
            dialog.setNeutralButton("Setuju") { _, _ ->
                showApproveDialog(request)
            }
            dialog.setNegativeButton("Tolak") { _, _ ->
                rejectRequest(request)
            }
        } else if (request.status == "taken") {
            dialog.setNeutralButton("Konfirmasi Kembali") { _, _ ->
                updateRequestStatus(request.id, "returned")
            }
        }

        dialog.create().show()
    }

    private fun showApproveDialog(request: PinjamRequest) {
        val editText = EditText(requireContext()).apply {
            hint = "Nama guru penanggung jawab"
            setPadding(48, 32, 48, 32)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Setuju & Tambah Penanggung Jawab")
            .setMessage("Masukkan nama guru yang bertanggung jawab untuk pengambilan barang ini:")
            .setView(editText)
            .setPositiveButton("Setuju") { _, _ ->
                val guru = editText.text.toString().trim()
                if (guru.isNotEmpty()) {
                    val success = dbHelper.approveRequestWithGuru(request.id, guru)
                    if (success) {
                        Toast.makeText(context, "Permintaan disetujui dengan penanggung jawab: $guru", Toast.LENGTH_SHORT).show()
                        loadNotifications()
                    } else {
                        Toast.makeText(context, "Gagal memproses permintaan", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Nama guru tidak boleh kosong", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun rejectRequest(request: PinjamRequest) {
        AlertDialog.Builder(requireContext())
            .setTitle("Tolak Permintaan")
            .setMessage("Apakah Anda yakin ingin menolak permintaan ${request.barangNama}?")
            .setPositiveButton("Tolak") { _, _ ->
                if (dbHelper.updateRequestStatus(request.id, "rejected")) {
                    Toast.makeText(context, "Permintaan ditolak", Toast.LENGTH_SHORT).show()
                    loadNotifications()
                } else {
                    Toast.makeText(context, "Gagal menolak permintaan", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateRequestStatus(requestId: Int, status: String) {
        if (dbHelper.updateRequestStatus(requestId, status)) {
            Toast.makeText(context, "Status diperbarui", Toast.LENGTH_SHORT).show()
            loadNotifications()
        } else {
            Toast.makeText(context, "Gagal memperbarui status", Toast.LENGTH_SHORT).show()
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