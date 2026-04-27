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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.KmRequestAdapter
import com.example.fourtools.adapter.RequestSelectionAdapter
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import com.example.fourtools.repository.TakeResult
import com.example.fourtools.util.DateTimeUtils
import com.example.fourtools.util.PreferenceHelper
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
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
    private lateinit var chipMenungguKonfirmasi: TextView
    private lateinit var btnScanQr: com.google.android.material.button.MaterialButton

    private var currentFilter: String? = null
    private var barcodeView: DecoratedBarcodeView? = null
    private var isScannerReady = false

    companion object {
        const val QR_TRIGGER = "FOURTOOLS-AMBIL"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_km_request, container, false)
        initViews(view)
        setupRecyclerView()
        setupListeners()
        updateChipUI()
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
        chipMenungguKonfirmasi = view.findViewById(R.id.chip_waiting_confirmation)
        btnScanQr = view.findViewById(R.id.btn_scan_qr)
        currentUserId = PreferenceHelper.getUser(requireContext()).id
    }

    private fun setupRecyclerView() {
        adapter = KmRequestAdapter(
            requestList = emptyList(),
            lokasiMap = emptyMap(),
            gambarMap = emptyMap(),
            onItemClick = { request ->
                lifecycleScope.launch {
                    try {
                        val allBarang = BarangRepository.getAllBarang()
                        val lokasiMap = allBarang.associate { it.id to it.lokasi }
                        val gambarMap = allBarang.associate { it.id to (it.gambar ?: "") }
                        val bottomSheet = RequestDetailBottomSheet.newInstance(
                            request = request,
                            gambar = gambarMap[request.barangId],
                            lokasi = lokasiMap[request.barangId],
                            isAdmin = false,
                            isKmMode = true,
                            onCancel = { req -> showCancelConfirmation(req) }
                        )
                        bottomSheet.show(parentFragmentManager, "RequestDetailSheet")
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onKembalikanClick = { request ->
                val bottomSheet = FormKembalikanBottomSheet.newInstance(request)
                bottomSheet.onSubmitted = {
                    loadData()
                }
                bottomSheet.show(parentFragmentManager, "FormKembalikanSheet")
            }
        )
        rvRequests.layoutManager = LinearLayoutManager(context)
        rvRequests.adapter = adapter

        lifecycleScope.launch {
            try {
                val allBarang = BarangRepository.getAllBarang()
                val lokasiMap = allBarang.associate { it.id to it.lokasi }
                val gambarMap = allBarang.associate { it.id to (it.gambar ?: "") }
                adapter.updateLokasiMap(lokasiMap)
                adapter.updateGambarMap(gambarMap)
            } catch (e: Exception) {
                // Handle silently
            }
        }
    }

    private fun setupListeners() {
        chipAll.setOnClickListener { setFilter(null) }
        chipPending.setOnClickListener { setFilter("pending") }
        chipApproved.setOnClickListener { setFilter("approved") }
        chipTaken.setOnClickListener { setFilter("taken") }
        chipMenungguKonfirmasi.setOnClickListener { setFilter("waiting_confirmation") }

        btnScanQr.setOnClickListener {
            showScanDialog()
        }
    }

    private fun showScanDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_qr_scanner, null)
        barcodeView = dialogView.findViewById(R.id.barcode_view)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(true)
            .create()

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) 
            == PackageManager.PERMISSION_GRANTED) {
            startScanner { scanned ->
                dialog.dismiss()
                handleQrScan(scanned)
            }
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        dialog.setOnDismissListener {
            barcodeView?.pause()
        }

        dialog.show()
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showScanDialog()
        } else {
            Toast.makeText(context, "Camera permission diperlukan", Toast.LENGTH_LONG).show()
        }
    }

    private fun startScanner(onResult: (String) -> Unit) {
        if (barcodeView == null) return
        
        isScannerReady = true
        barcodeView?.resume()
        barcodeView?.decodeSingle(object : BarcodeCallback {
            override fun barcodeResult(result: BarcodeResult?) {
                result?.let {
                    onResult(it.text)
                    barcodeView?.pause()
                }
            }

            override fun possibleResultPoints(resultPoints: MutableList<com.google.zxing.ResultPoint>?) {}
        })
    }

    private fun handleQrScan(scanned: String) {
        if (scanned == QR_TRIGGER || scanned.startsWith("FOURTOOLS")) {
            lifecycleScope.launch {
                try {
                    val allBarang = BarangRepository.getAllBarang()
                    val gambarMap = allBarang.associate { it.id to (it.gambar ?: "") }
                    
                    val requests = PinjamRequestRepository.getPinjamRequestsByUserId(currentUserId)
                        .filter { 
                            it.status == "approved" && 
                            !it.tokenExpiresAt.isNullOrEmpty() && 
                            !DateTimeUtils.isExpired(it.tokenExpiresAt) 
                        }

                    if (requests.isEmpty()) {
                        Toast.makeText(context, "Tidak ada request yang siap diambil", Toast.LENGTH_LONG).show()
                        return@launch
                    }

                    showRequestSelectionDialog(requests, gambarMap)
                } catch (e: Exception) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            Toast.makeText(context, "QR tidak valid", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showRequestSelectionDialog(requests: List<PinjamRequest>, gambarMap: Map<String, String>) {
        val bottomSheetView = layoutInflater.inflate(R.layout.bottom_sheet_request_selection, null)
        val rvSelection = bottomSheetView.findViewById<RecyclerView>(R.id.rv_request_selection)
        
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(requireContext())
        dialog.setContentView(bottomSheetView)
        
        val adapter = RequestSelectionAdapter(requests, gambarMap) { request ->
            dialog.dismiss()
            showAmbilConfirmation(request)
        }
        
        rvSelection.layoutManager = LinearLayoutManager(context)
        rvSelection.adapter = adapter
        
        dialog.show()
    }

    private fun showAmbilConfirmation(request: PinjamRequest) {
        if (DateTimeUtils.isExpired(request.tokenExpiresAt)) {
            Toast.makeText(context, "Token sudah expired, silakan hubungi admin", Toast.LENGTH_LONG).show()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Pengambilan")
            .setMessage("Barang: ${request.barangNama}\nJumlah: ${request.jumlah} Unit\n\nApakah Anda yakin ingin mengambil barang ini?")
            .setPositiveButton("Ya, Ambil") { _, _ ->
                prosesAmbil(request)
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .show()
    }

    private fun prosesAmbil(request: PinjamRequest) {
        lifecycleScope.launch {
            try {
                val result = PinjamRequestRepository.validateAndTake(request.id, currentUserId)
                
                when (result) {
                    is TakeResult.Success -> {
                        Toast.makeText(context, "Berhasil diambil!", Toast.LENGTH_SHORT).show()
                        loadData()
                    }
                    is TakeResult.Error -> {
                        Toast.makeText(context, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showCancelConfirmation(request: PinjamRequest) {
        AlertDialog.Builder(requireContext())
            .setTitle("Batalkan Pengajuan")
            .setMessage("Apakah Anda yakin ingin membatalkan pengajuan ini?\n\nBarang: ${request.barangNama}\nJumlah: ${request.jumlah} Unit")
            .setPositiveButton("Ya, Batalkan") { _, _ ->
                cancelRequest(request.id)
            }
            .setNegativeButton("Tidak") { d, _ -> d.dismiss() }
            .show()
    }

    private fun cancelRequest(requestId: String) {
        lifecycleScope.launch {
            try {
                val result = PinjamRequestRepository.deletePinjamRequest(requestId)
                if (result.isSuccess) {
                    Toast.makeText(context, "Pengajuan berhasil dibatalkan", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(context, "Gagal membatalkan pengajuan", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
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

        listOf(chipAll, chipPending, chipApproved, chipTaken, chipMenungguKonfirmasi).forEach { chip ->
            chip.setBackgroundColor(unselectedBg)
            chip.setTextColor(unselectedText)
        }

        val selectedChip = when (currentFilter) {
            null -> chipAll
            "pending" -> chipPending
            "approved" -> chipApproved
            "taken" -> chipTaken
            "waiting_confirmation" -> chipMenungguKonfirmasi
            else -> chipAll
        }
        selectedChip.setBackgroundColor(selectedBg)
        selectedChip.setTextColor(selectedText)
    }

    private fun loadData() {
        val shimmerRequests = view?.findViewById<com.facebook.shimmer.ShimmerFrameLayout>(R.id.shimmer_requests_km)
        shimmerRequests?.visibility = View.VISIBLE
        shimmerRequests?.startShimmer()
        rvRequests.visibility = View.GONE
        llEmptyState.visibility = View.GONE
        
        lifecycleScope.launch {
            try {
                val allRequests = PinjamRequestRepository.getPinjamRequestsByUserId(currentUserId)
                    .sortedByDescending { it.createdAt }

                val list = when (currentFilter) {
                    null -> allRequests.filter { it.status != "rejected" && it.status != "returned" }
                    "pending" -> allRequests.filter { it.status == "pending" }
                    "approved" -> allRequests.filter { it.status == "approved" }
                    "taken" -> allRequests.filter { it.status == "taken" }
                    "waiting_confirmation" -> allRequests.filter { it.status == "waiting_confirmation" }
                    else -> allRequests.filter { it.status == currentFilter }
                }

                shimmerRequests?.stopShimmer()
                shimmerRequests?.visibility = View.GONE

                adapter.updateList(list)

                if (list.isEmpty()) {
                    rvRequests.visibility = View.GONE
                    llEmptyState.visibility = View.VISIBLE
                } else {
                    rvRequests.visibility = View.VISIBLE
                    llEmptyState.visibility = View.GONE
                }
            } catch (e: Exception) {
                shimmerRequests?.stopShimmer()
                shimmerRequests?.visibility = View.GONE
                rvRequests.visibility = View.VISIBLE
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