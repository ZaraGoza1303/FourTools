package com.example.fourtools.fragment

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.example.fourtools.R
import com.example.fourtools.databinding.FragmentFormPinjamBinding
import com.example.fourtools.model.Barang
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.util.DatabaseHelper
import com.example.fourtools.util.ImageHelper
import com.example.fourtools.util.PreferenceHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class FormPinjamFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentFormPinjamBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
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

        dbHelper = DatabaseHelper(requireContext())

        // Tampilkan data ke UI
        currentBarang?.let { barang ->
            binding.tvNamaBarang.text = barang.nama
            binding.tvKategoriBarang.text = barang.kategori

            // Preview Foto (Jika ada URI fotonya)
            if (!barang.gambar.isNullOrEmpty()) {
                val bitmap = ImageHelper.loadImageFromInternalStorage(requireContext(), barang.gambar)

                if (bitmap != null) {
                    binding.ivPreviewBarang.setImageBitmap(bitmap)
                } else {
                    binding.ivPreviewBarang.setImageResource(R.drawable.smkn4)
                }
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

        val barang = dbHelper.getBarangById(currentBarang?.id ?: 0)
        val jumlahTersedia = barang?.jumlahTersedia

        // Validasi
        if (jumlahInput.isEmpty() || alasanInput.isEmpty()) {
            Toast.makeText(requireContext(), "Lengkapi semua data!", Toast.LENGTH_SHORT).show()
            return
        }

        if (jumlahTersedia != null) {
            if (jumlahInput.toInt() > jumlahTersedia){
                Toast.makeText(requireContext(), "Jumlah barang tidak mencukupi!", Toast.LENGTH_SHORT).show()
                return
            }
        }

        // 2. Ambil data User dari SharedPreferences
        val savedUser = PreferenceHelper.getUser(requireContext())
        val userId = savedUser.id
        val username = savedUser.nama
        val jurusanPeminjam = savedUser.jurusan

        // 3. Ambil Tanggal Hari Ini
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val tanggalSekarang = sdf.format(Date())

        // 4. Susun Objek PinjamRequest
        currentBarang?.let { barang ->
            val request = PinjamRequest(
                barangId = barang.id,
                userId = userId,
                barangNama = barang.nama,
                username = username,
                jurisdictionPeminjam = savedUser.jurusan,
                jumlah = jumlahInput.toInt(),
                tanggalPinjam = tanggalSekarang,
                tanggalKembali = "",
                status = "pending",
                statusDiambil = "belum_ambil",
                alasan = alasanInput,
                guruId = barang.guruId,
                guruNama = barang.guruNama,
                penanggungJawab = barang.guruNama
            )

            // 5. Eksekusi Insert
            val result = dbHelper.insertPinjamRequest(request)

            if (result != -1L) {
                Toast.makeText(requireContext(), "Permohonan Berhasil Dikirim ke ${barang.guruNama}!", Toast.LENGTH_LONG).show()
                dismiss() // Tutup BottomSheet
            } else {
                Toast.makeText(requireContext(), "Gagal memproses peminjaman", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}