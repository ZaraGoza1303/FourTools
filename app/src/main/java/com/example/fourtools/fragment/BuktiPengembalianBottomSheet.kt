package com.example.fourtools.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.example.fourtools.R
import com.example.fourtools.databinding.BottomSheetBuktiPengembalianBinding
import com.example.fourtools.model.BuktiPengembalian
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.PinjamRequestRepository
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import coil.load
import kotlinx.coroutines.launch

class BuktiPengembalianBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetBuktiPengembalianBinding? = null
    private val binding get() = _binding!!
    private var currentRequest: PinjamRequest? = null
    private var currentBukti: BuktiPengembalian? = null
    var onConfirmed: (() -> Unit)? = null

    companion object {
        private const val ARG_REQUEST = "request"

        fun newInstance(request: PinjamRequest): BuktiPengembalianBottomSheet {
            val fragment = BuktiPengembalianBottomSheet()
            val args = Bundle().apply {
                putString(ARG_REQUEST, request.id)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialogTheme)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = BottomSheetBuktiPengembalianBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.getString(ARG_REQUEST)?.let { requestId ->
            lifecycleScope.launch {
                try {
                    val request = PinjamRequestRepository.getPinjamRequestById(requestId)
                    currentRequest = request

                    val bukti = PinjamRequestRepository.getBuktiPengembalianByRequestId(requestId)
                    currentBukti = bukti

                    displayData(request, bukti)
                } catch (e: Exception) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnKonfirmasi.setOnClickListener {
            confirmReturn()
        }
    }

    private fun displayData(request: PinjamRequest?, bukti: BuktiPengembalian?) {
        if (request == null) return

        binding.tvBarangNama.text = request.barangNama
        binding.tvPeminjam.text = request.username
        binding.tvJumlah.text = "${request.jumlah} Unit"

        if (bukti != null) {
            binding.ivBuktiFoto.load(bukti.buktiFotoUrl)
            binding.tvKondisi.text = if (bukti.kondisiBarang == "baik") "Baik" else "Rusak"

            if (!bukti.catatanPengembalian.isNullOrBlank()) {
                binding.layoutCatatan.visibility = View.VISIBLE
                binding.tvCatatan.text = bukti.catatanPengembalian
            }
        } else {
            binding.ivBuktiFoto.setImageResource(R.drawable.smkn4)
            binding.tvKondisi.text = "-"
        }
    }

    private fun confirmReturn() {
        val request = currentRequest ?: return

        binding.progressBar.visibility = View.VISIBLE
        binding.btnKonfirmasi.isEnabled = false

        lifecycleScope.launch {
            try {
                val result = PinjamRequestRepository.confirmReturnByAdmin(request.id)

                if (result.isSuccess) {
                    Toast.makeText(context, "Pengembalian berhasil dikonfirmasi!", Toast.LENGTH_SHORT).show()
                    onConfirmed?.invoke()
                    dismiss()
                } else {
                    Toast.makeText(context, "Gagal: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnKonfirmasi.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}