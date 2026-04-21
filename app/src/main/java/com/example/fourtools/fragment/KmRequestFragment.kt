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
import com.example.fourtools.R
import com.example.fourtools.adapter.KmRequestAdapter
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import com.example.fourtools.util.PreferenceHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class KmRequestFragment : Fragment() {

    private lateinit var rvRequests: RecyclerView
    private lateinit var adapter: KmRequestAdapter
    private lateinit var llEmptyState: LinearLayout
    private var currentUserId: String = ""
    private lateinit var chipAll: TextView
    private lateinit var chipPending: TextView
    private lateinit var chipApproved: TextView
    private lateinit var chipTaken: TextView
    private lateinit var chipRejected: TextView

    private var currentFilter: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_km_request, container, false)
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
        chipTaken = view.findViewById(R.id.chip_taken)
        chipRejected = view.findViewById(R.id.chip_rejected)
        currentUserId = PreferenceHelper.getUser(requireContext()).id
    }

    private fun setupRecyclerView() {
        lifecycleScope.launch {
            try {
                val allBarang = BarangRepository.getAllBarang()
                val lokasiMap = allBarang.associate { it.id to it.lokasi }
                val gambarMap = allBarang.associate { it.id to (it.gambar ?: "") }

                adapter = KmRequestAdapter(
                    requestList = listOf(),
                    lokasiMap = lokasiMap,
                    onItemClick = { request ->
                        val bottomSheet = RequestDetailBottomSheet.newInstance(request, gambarMap[request.barangId], lokasiMap[request.barangId])
                        bottomSheet.show(parentFragmentManager, "RequestDetailSheet")
                    },
                    onShowQrClick = { request -> showQrModal(request) },
                    onAmbilBarangClick = { request ->
                        Toast.makeText(context, "Tunjukkan QR ke Guru", Toast.LENGTH_LONG).show()
                    }
                )
                rvRequests.layoutManager = LinearLayoutManager(context)
                rvRequests.adapter = adapter
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showQrModal(request: PinjamRequest) {
        val qrBitmap = generateQrCode(request.qrCode ?: "")
        if (qrBitmap == null) {
            Toast.makeText(context, "Gagal generate QR", Toast.LENGTH_SHORT).show()
            return
        }
        val dialogView = layoutInflater.inflate(R.layout.dialog_qr_modal, null)
        val ivQr = dialogView.findViewById<android.widget.ImageView>(R.id.iv_qr_modal)
        val tvTitle = dialogView.findViewById<android.widget.TextView>(R.id.tv_qr_title)
        ivQr.setImageBitmap(qrBitmap)
        tvTitle.text = "QR: ${request.barangNama}"
        
        AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Tutup") { d, _ -> d.dismiss() }
            .create()
            .show()
    }

    private fun generateQrCode(content: String): android.graphics.Bitmap? {
        return try {
            val writer = com.google.zxing.qrcode.QRCodeWriter()
            val bitMatrix = writer.encode(content, com.google.zxing.BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                }
            }
            bitmap
        } catch (e: Exception) { null }
    }

    private fun setupListeners() {
        chipAll.setOnClickListener { setFilter(null) }
        chipPending.setOnClickListener { setFilter("pending") }
        chipApproved.setOnClickListener { setFilter("approved") }
        chipTaken.setOnClickListener { setFilter("taken") }
        chipRejected.setOnClickListener { setFilter("rejected") }
    }

    private fun setFilter(status: String?) {
        currentFilter = status
        updateChipUI()
        loadData()
    }

    private fun updateChipUI() {
        val selectedBg = Color.parseColor("#1D4ED8")
        val unselectedBg = Color.parseColor("#DBEAFE")
        val selectedText = Color.WHITE
        val unselectedText = Color.parseColor("#475569")

        listOf(chipAll, chipPending, chipApproved, chipTaken, chipRejected).forEach { chip ->
            chip.setBackgroundColor(unselectedBg)
            chip.setTextColor(unselectedText)
        }

        val selectedChip = when (currentFilter) {
            null -> chipAll
            "pending" -> chipPending
            "approved" -> chipApproved
            "taken" -> chipTaken
            "rejected" -> chipRejected
            else -> chipAll
        }
        selectedChip.setBackgroundColor(selectedBg)
        selectedChip.setTextColor(selectedText)
    }

    private fun loadData() {
        lifecycleScope.launch {
            try {
                val allRequests = PinjamRequestRepository.getPinjamRequestsByUserId(currentUserId)

                val list = if (currentFilter == null) {
                    allRequests
                } else {
                    when (currentFilter) {
                        "approved" -> allRequests.filter { it.status == "admin_approved" || it.status == "guru_approved" }
                        "taken" -> allRequests.filter { it.status == "taken" }
                        else -> allRequests.filter { it.status == currentFilter }
                    }
                }

                adapter.updateList(list)

                if (list.isEmpty()) {
                    rvRequests.visibility = View.GONE
                    llEmptyState.visibility = View.VISIBLE
                } else {
                    rvRequests.visibility = View.VISIBLE
                    llEmptyState.visibility = View.GONE
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun konfirmasiAmbilBarang(request: PinjamRequest, fromQr: Boolean) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
        
        lifecycleScope.launch {
            try {
                val result = PinjamRequestRepository.updateStatusDiambil(request.id, today)
                if (result.isSuccess) {
                    val message = if (fromQr) "Berhasil diambil! (via QR)" else "Berhasil diambil!"
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    loadData()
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
        updateChipUI()
        loadData()
    }
}