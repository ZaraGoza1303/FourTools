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
import androidx.lifecycle.lifecycleScope
import com.example.fourtools.R
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.PinjamRequestRepository
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class GuruScanFragment : Fragment() {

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
            Toast.makeText(context, "Camera permission diperlukan", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        return inflater.inflate(R.layout.fragment_guru_scan, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        barcodeView = view.findViewById(R.id.barcode_view)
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
        lifecycleScope.launch {
            try {
                val request = PinjamRequestRepository.getRequestByQrCode(qrCode)
                
                if (request != null && request.status == "guru_approved") {
                    showConfirmationDialog(request)
                } else if (request != null) {
                    Toast.makeText(context, 
                        "Request found but status: ${request.status}", 
                        Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, 
                        "QR tidak ditemukan!\nScanned: $qrCode", 
                        Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showConfirmationDialog(request: PinjamRequest) {
        AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Pengambilan")
            .setMessage("Barang: ${request.barangNama}\nPeminjam: ${request.username}\n\nApakah barang sudah diambil?")
            .setPositiveButton("Ya") { _, _ ->
                konfirmasiPengambilan(request)
            }
            .setNegativeButton("Batal") { _, _ ->
                if (isScannerReady) barcodeView?.resume()
            }
            .setOnDismissListener {
                if (isScannerReady) barcodeView?.resume()
            }
            .show()
    }

    private fun konfirmasiPengambilan(request: PinjamRequest) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().time)
        
        lifecycleScope.launch {
            try {
                val result = PinjamRequestRepository.updateStatusDiambil(request.id, today)
                if (result.isSuccess) {
                    Toast.makeText(context, "Berhasil dikonfirmasi!", Toast.LENGTH_SHORT).show()
                    onQrScanned?.invoke(request.qrCode ?: "")
                } else {
                    Toast.makeText(context, "Gagal mengkonfirmasi", Toast.LENGTH_SHORT).show()
                }
                
                if (isScannerReady) barcodeView?.resume()
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                if (isScannerReady) barcodeView?.resume()
            }
        }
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