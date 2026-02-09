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
import com.example.fourtools.databinding.FragmentAddBarangBinding
import com.example.fourtools.model.Barang
import com.example.fourtools.util.DatabaseHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddBarangFragment(private val onBarangAdded: () -> Unit) : BottomSheetDialogFragment() {

    private var _binding: FragmentAddBarangBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private var selectedImageUri: Uri? = null

    // Launcher untuk buka Galeri
    private val getImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.ivPreview.visibility = View.VISIBLE
            binding.ivPreview.setImageURI(it)
            binding.placeholderImage.visibility = View.GONE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialogTheme)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddBarangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        setupKategoriSpinner()

        binding.btnSelectImage.setOnClickListener { getImage.launch("image/*") }
        binding.btnSimpan.setOnClickListener { saveBarang() }
    }

    private fun setupKategoriSpinner() {
        val kategoriList = arrayOf("Elektronik", "Olahraga", "Lab", "Seni", "Umum")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, kategoriList)
        binding.spinnerKategori.setAdapter(adapter)
        // Set default value
        binding.spinnerKategori.setText(kategoriList[0], false)
    }

    private fun saveBarang() {
        val nama = binding.etNamaBarang.text.toString().trim()
        val jmlStr = binding.etJumlah.text.toString().trim()
        val lok = binding.etLokasi.text.toString().trim()
        val kategori = binding.spinnerKategori.text.toString()

        if (nama.isNotEmpty() && jmlStr.isNotEmpty() && lok.isNotEmpty()) {
            val jml = jmlStr.toInt()
            val barang = Barang(
                id = 0,
                gambar = selectedImageUri?.toString(), // Simpan URI sebagai String
                nama = nama,
                lokasi = lok,
                jumlahTotal = jml,
                jumlahTersedia = jml,
                status = "tersedia",
                kategori = kategori,
                deskripsi = ""
            )

            val success = dbHelper.insertBarang(barang)
            if (success != -1L) {
                Toast.makeText(context, "Berhasil menambah $nama", Toast.LENGTH_SHORT).show()
                onBarangAdded()
                dismiss()
            }
        } else {
            Toast.makeText(context, "Lengkapi data yang kosong!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}