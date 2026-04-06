package com.example.fourtools.fragment

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.util.DatabaseHelper
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class GuruScanFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private var onQrScanned: ((String) -> Unit)? = null
    private var barcodeView: DecoratedBarcodeView? = null
    private var isScannerReady = false

    companion object {
        fun newInstance(onQrScanned: (String) -> Unit): GuruScanFragment {
            val fragment = GuruScanFragment()
            fragment.onQrScanned = onQrScanned
            return fragment
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startScanner()
        } else {
            Toast.makeText(context, "Camera permission diperlukan untuk scan QR", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_guru_scan, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        barcodeView = view.findViewById(R.id.barcode_view)

        // Check camera permission first
        checkCameraPermission()
    }

    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                startScanner()
            }
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun startScanner() {
        if (barcodeView == null) return
        
        isScannerReady = true
        barcodeView?.resume()
        barcodeView?.decodeSingle(object : BarcodeCallback {
            override fun barcodeResult(result: BarcodeResult?) {
                result?.let {
                    val scannedText = it.text
                    handleQrScan(scannedText)
                    barcodeView?.pause()
                }
            }

            override fun possibleResultPoints(resultPoints: MutableList<com.google.zxing.ResultPoint>?) {}
        })
    }

    private fun handleQrScan(qrCode: String) {
        // Direct query by QR code - more reliable
        val request = dbHelper.getRequestByQrCode(qrCode)
        
        if (request != null && request.status == "guru_approved") {
            showConfirmationDialog(request)
        } else if (request != null) {
            Toast.makeText(context, 
                "Request found but status: ${request.status}", 
                Toast.LENGTH_LONG).show()
        } else {
            // Debug - check what QR was scanned
            Toast.makeText(context, 
                "QR tidak ditemukan di database!\nScanned: $qrCode", 
                Toast.LENGTH_LONG).show()
        }
    }

    private fun showConfirmationDialog(request: PinjamRequest) {
        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Pengambilan")
            .setMessage("Barang: ${request.barangNama}\nPeminjam: ${request.username}\n\nApakah barang sudah diambil?")
            .setPositiveButton("Ya, Sudah Diambil") { _, _ ->
                konfirmasiPengambilan(request)
            }
            .setNegativeButton("Batal") { _, _ ->
                // Resume scanner after dialog dismissed
                if (isScannerReady) barcodeView?.resume()
            }
            .setOnDismissListener {
                // Resume scanner when dialog dismissed
                if (isScannerReady) barcodeView?.resume()
            }
            .show()
    }

    private fun konfirmasiPengambilan(request: PinjamRequest) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
        
        val success = dbHelper.updateStatusDiambil(request.id, today)
        
        if (success) {
            Toast.makeText(context, "Barang berhasil dikonfirmasi diambil!", Toast.LENGTH_SHORT).show()
            onQrScanned?.invoke(request.qrCode)
        } else {
            Toast.makeText(context, "Gagal mengkonfirmasi pengambilan", Toast.LENGTH_SHORT).show()
        }
        
        // Resume scanner after confirmation
        if (isScannerReady) barcodeView?.resume()
    }

    override fun onResume() {
        super.onResume()
        if (isScannerReady && ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED) {
            barcodeView?.resume()
        }
    }

    override fun onPause() {
        super.onPause()
        barcodeView?.pause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        barcodeView = null
    }
}