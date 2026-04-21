package com.example.fourtools.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.fourtools.R
import com.example.fourtools.databinding.FragmentFormPinjamBinding
import com.example.fourtools.model.Barang
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import com.example.fourtools.util.PreferenceHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import coil.ImageLoader
import coil.request.ImageRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FormPinjamFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentFormPinjamBinding? = null
    private val binding get() = _binding!!
    private var currentBarang: Barang? = null

    fun setBarangData(barang: Barang) {
        this.currentBarang = barang
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFormPinjamBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        currentBarang?.let { barang ->
            binding.tvNamaBarang.text = barang.nama
            binding.tvKategoriBarang.text = barang.kategori

            if (!barang.gambar.isNullOrEmpty()) {
                val imageLoader = ImageLoader(requireContext())
                val request = ImageRequest.Builder(requireContext())
                    .data(barang.gambar)
                    .target(binding.ivPreviewBarang)
                    .build()
                imageLoader.enqueue(request)
            } else {
                binding.ivPreviewBarang.setImageResource(R.drawable.smkn4)
            }
        }

        binding.btnSubmitPinjam.setOnClickListener {
            handleSubmission()
        }
    }

    private fun handleSubmission() {
        val jumlahInput = binding.etJumlah.text.toString()
        val alasanInput = binding.etKeperluan.text.toString()

        if (jumlahInput.isEmpty() || alasanInput.isEmpty()) {
            Toast.makeText(requireContext(), "Lengkapi semua data!", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val barang = currentBarang ?: return@launch
                val jumlahTersedia = barang.jumlahTersedia

                if (jumlahInput.toInt() > jumlahTersedia) {
                    Toast.makeText(requireContext(), "Jumlah tidak mencukupi!", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val savedUser = PreferenceHelper.getUser(requireContext())

                if (barang.id.isEmpty() || barang.id == "0") {
                    Toast.makeText(requireContext(), "Data barang tidak valid", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                if (savedUser.id.isEmpty() || savedUser.id == "0") {
                    Toast.makeText(requireContext(), "Sesi login tidak valid. Silakan login ulang.", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                val tanggalSekarang = sdf.format(Date())

                val request = PinjamRequest(
                    barangId = barang.id,
                    userId = savedUser.id,
                    barangNama = barang.nama,
                    username = savedUser.nama,
                    jurisdictionPeminjam = savedUser.jurisdiction,
                    jumlah = jumlahInput.toInt(),
                    tanggalPinjam = tanggalSekarang,
                    tanggalKembali = null,
                    status = "pending",
                    statusDiambil = "belum_ambil",
                    alasan = alasanInput,
                    guruId = barang.guruId,
                    guruNama = barang.guruNama,
                    penanggungJawab = barang.guruNama
                )

                val result = PinjamRequestRepository.insertPinjamRequest(request)
                if (result.isSuccess) {
                    Toast.makeText(requireContext(), "Dikirim ke ${barang.guruNama}!", Toast.LENGTH_LONG).show()
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Gagal", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}