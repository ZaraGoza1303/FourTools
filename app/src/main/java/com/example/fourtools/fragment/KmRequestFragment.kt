package com.example.fourtools.fragment

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.KmRequestAdapter
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.util.DatabaseHelper
import com.example.fourtools.util.PreferenceHelper
import com.google.zxing.ResultPoint
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class KmRequestFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvRequests: RecyclerView
    private lateinit var adapter: KmRequestAdapter
    private lateinit var llEmptyState: LinearLayout
    private var currentUserId: Int = 0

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
        chipTaken = view.findViewById(R.id.chip_taken)
        chipRejected = view.findViewById(R.id.chip_rejected)

        currentUserId = PreferenceHelper.getUser(requireContext()).id
    }

    private fun setupRecyclerView() {
        val allBarang = dbHelper.getAllBarang()
        val lokasiMap = allBarang.associate { it.id to it.lokasi }
        
        adapter = KmRequestAdapter(
            requestList = listOf(),
            lokasiMap = lokasiMap,
            onItemClick = { request ->
                showRequestDetail(request)
            },
            onShowQrClick = { request ->
                showQrModal(request)
            },
            onAmbilBarangClick = { request ->
                // KM doesn't need to scan anymore, guru will scan
                Toast.makeText(context, "Tunjukkan QR Code kepada Guru untuk scan", Toast.LENGTH_LONG).show()
            }
        )
        rvRequests.layoutManager = LinearLayoutManager(context)
        rvRequests.adapter = adapter
    }

    private fun showQrModal(request: PinjamRequest) {
        val qrBitmap = generateQrCode(request.qrCode)
        
        if (qrBitmap == null) {
            Toast.makeText(context, "Gagal generate QR Code", Toast.LENGTH_SHORT).show()
            return
        }
        
        val dialogView = layoutInflater.inflate(R.layout.dialog_qr_modal, null)
        val ivQr = dialogView.findViewById<android.widget.ImageView>(R.id.iv_qr_modal)
        val tvTitle = dialogView.findViewById<android.widget.TextView>(R.id.tv_qr_title)
        
        ivQr.setImageBitmap(qrBitmap)
        tvTitle.text = "QR Code: ${request.barangNama}"
        
        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setPositiveButton("Tutup") { d, _ -> d.dismiss() }
            .create()
        
        dialog.show()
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
        } catch (e: Exception) {
            null
        }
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
        val selectedBg = Color.parseColor("#3B82F6")
        val unselectedBg = Color.parseColor("#F1F5F9")
        val selectedText = Color.WHITE
        val unselectedText = Color.parseColor("#64748B")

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
        val allRequests = dbHelper.getPinjamRequestsByUserId(currentUserId)
        
        val list = if (currentFilter == null) {
            allRequests
        } else {
            when (currentFilter) {
                "approved" -> allRequests.filter { it.status == "admin_approved" }
                "taken" -> allRequests.filter { it.status == "guru_approved" }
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
    }

    private fun showQrScannerDialog(request: PinjamRequest) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_qr_scanner, null)
        val barcodeView = dialogView.findViewById<DecoratedBarcodeView>(R.id.barcode_view)
        
        var currentDialog: android.app.AlertDialog? = null
        
        // Start barcode view before showing dialog
        barcodeView.resume()
        barcodeView.decodeSingle(object : BarcodeCallback {
            override fun barcodeResult(result: BarcodeResult?) {
                result?.let {
                    val scannedText = it.text
                    val expectedText = request.qrCode
                    
                    if (scannedText == expectedText) {
                        currentDialog?.dismiss()
                        konfirmasiAmbilBarang(request, true)
                    } else {
                        Toast.makeText(context, "QR Code tidak valid! Coba lagi.", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun possibleResultPoints(resultPoints: MutableList<ResultPoint>?) {}
        })
        
        currentDialog = AlertDialog.Builder(requireContext())
            .setTitle("Scan QR Code")
            .setMessage("Scan QR Code untuk konfirmasi pengambilan barang: ${request.barangNama}")
            .setView(dialogView)
            .setNegativeButton("Batal") { d, _ ->
                barcodeView.pause()
                d.dismiss()
            }
            .setPositiveButton("Lewati QR") { d, _ ->
                barcodeView.pause()
                konfirmasiAmbilBarang(request, false)
                d.dismiss()
            }
            .create()

        currentDialog.setOnDismissListener {
            barcodeView.pause()
        }

        currentDialog.show()
    }

    private fun konfirmasiAmbilBarang(request: PinjamRequest, fromQr: Boolean) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
        
        val success = dbHelper.updateStatusDiambil(request.id, today)
        if (success) {
            val message = if (fromQr) "Barang berhasil diambil! (via QR)" else "Barang berhasil diambil!"
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            loadData()
        } else {
            Toast.makeText(context, "Gagal mengkonfirmasi pengambilan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showRequestDetail(request: PinjamRequest) {
        val lokasiAmbil = dbHelper.getBarangLokasi(request.barangId)
        
        val detailMessage = buildString {
            appendLine("Barang: ${request.barangNama}")
            appendLine("Jumlah: ${request.jumlah} Unit")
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

        android.app.AlertDialog.Builder(context)
            .setTitle("Detail Permintaan")
            .setMessage(detailMessage)
            .setPositiveButton("Tutup", null)
            .create()
            .show()
    }

    override fun onResume() {
        super.onResume()
        updateChipUI()
        loadData()
    }
}