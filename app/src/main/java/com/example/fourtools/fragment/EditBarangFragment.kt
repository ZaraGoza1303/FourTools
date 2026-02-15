package com.example.fourtools.fragment

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.example.fourtools.R
import com.example.fourtools.databinding.FragmentEditBarangBinding
import com.example.fourtools.model.Barang
import com.example.fourtools.util.DatabaseHelper
import com.example.fourtools.util.ImageHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class EditBarangFragment(private val onBarangUpdated: () -> Unit) : BottomSheetDialogFragment() {
    private var _binding: FragmentEditBarangBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private var selectedImageUri: Uri? = null
    private var currentBarang: Barang? = null

    private val getImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.ivPreview.visibility = View.VISIBLE
            binding.ivPreview.setImageURI(it)
            binding.placeholderImage.visibility = View.GONE
        }
    }

    fun setBarangData(barang: Barang) {
        this.currentBarang = barang
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialogTheme)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditBarangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        setupKategoriSpinner()
        displayExistingData()

        binding.btnSelectImage.setOnClickListener { getImage.launch("image/*") }
        binding.btnSimpan.setOnClickListener { updateDataBarang() }
    }

    private fun displayExistingData() {
        currentBarang?.let { barang ->
            binding.etNamaBarang.setText(barang.nama)
            binding.etJumlah.setText(barang.jumlahTotal.toString())
            binding.etLokasi.setText(barang.lokasi)
            binding.etDeskripsi.setText(barang.deskripsi)
            binding.spinnerKategori.setText(barang.kategori, false)

            // Jika ada gambar, tampilkan preview-nya
            if (!barang.gambar.isNullOrEmpty()) {
                val bitmap = ImageHelper.loadImageFromInternalStorage(requireContext(), barang.gambar!!)
                binding.ivPreview.setImageBitmap(bitmap)
                binding.ivPreview.visibility = View.VISIBLE
                binding.placeholderImage.visibility = View.GONE
            }
        }
    }

    private fun setupKategoriSpinner() {
        val kategoriList = arrayOf("Elektronik", "Olahraga", "Lab", "Seni", "Umum")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, kategoriList)
        binding.spinnerKategori.setAdapter(adapter)
    }

    private fun updateDataBarang() {
        val nama = binding.etNamaBarang.text.toString().trim()
        val jmlStr = binding.etJumlah.text.toString().trim()
        val lok = binding.etLokasi.text.toString().trim()
        val kategori = binding.spinnerKategori.text.toString()
        val deskripsi = binding.etDeskripsi.text.toString().trim()

        if (nama.isEmpty() || jmlStr.isEmpty() || lok.isEmpty()) {
            Toast.makeText(context, "Lengkapi data yang kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val jml = jmlStr.toInt()
            var status = "Tersedia"
            if (jml == 0){
                status = "Tidak Tersedia"
            }

            val newImageFileName = selectedImageUri?.let { uri ->
                // Hapus gambar lama jika user ganti gambar
                currentBarang?.gambar?.let { ImageHelper.deleteImageFromInternalStorage(requireContext(), it) }
                ImageHelper.saveImageToInternalStorage(requireContext(), uri)
            }

            val updatedBarang = currentBarang?.copy(
                nama = nama,
                lokasi = lok,
                jumlahTotal = jml,
                jumlahTersedia = jml, // Atau sesuaikan logika ketersediaan Anda
                status = status,
                kategori = kategori,
                deskripsi = deskripsi,
                gambar = newImageFileName ?: currentBarang?.gambar // Pake yang baru atau tetap yang lama
            )

            if (updatedBarang != null && dbHelper.updateBarang(updatedBarang)) {
                Toast.makeText(context, "Berhasil update barang", Toast.LENGTH_SHORT).show()
                onBarangUpdated() // Panggil callback untuk refresh dashboard
                dismiss()
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}