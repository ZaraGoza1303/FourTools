package com.example.fourtools.fragment

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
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
import com.example.fourtools.model.User
import com.example.fourtools.util.DatabaseHelper
import com.example.fourtools.util.ImageHelper
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class EditBarangFragment(private val onBarangUpdated: () -> Unit) : BottomSheetDialogFragment() {
    private var _binding: FragmentEditBarangBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private var selectedImageUri: Uri? = null
    private var currentBarang: Barang? = null
    private var guruList: List<User> = emptyList()
    private var selectedGuruId: Int = 0
    private var selectedGuruNama: String = ""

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

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEditBarangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setDimAmount(0.5f)
        }
        return dialog
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as? BottomSheetDialog
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)

        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            val displayMetrics = resources.displayMetrics
            val screenHeight = displayMetrics.heightPixels
            val maxHeight = (screenHeight * 0.95).toInt()

            // Wrap content untuk allow scroll, dengan max height 95%
            it.layoutParams.height = maxHeight
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.peekHeight = maxHeight
            behavior.isHideable = true

            behavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
                override fun onSlide(bottomSheet: View, slideOffset: Float) {
                    if (slideOffset < 0) {
                        val alpha = 1f + slideOffset
                        dialog?.window?.setDimAmount(0.5f * alpha)
                    }
                }

                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                        dismiss()
                    }
                }
            })
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        setupKategoriSpinner()
        setupGuruSpinner()
        displayExistingData()

        binding.btnSelectImage.setOnClickListener { getImage.launch("image/*") }
        binding.btnSimpan.setOnClickListener { updateDataBarang() }
    }

    private fun setupGuruSpinner() {
        guruList = dbHelper.getAllGuru()
        
        if (guruList.isEmpty()) {
            binding.spinnerGuru.isEnabled = false
            return
        }
        
        val guruNames = guruList.map { it.nama }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, guruNames)
        binding.spinnerGuru.setAdapter(adapter)
        
        // Set nilai awal dari currentBarang di sini, setelah adapter ready
        currentBarang?.let { barang ->
            if (!barang.guruNama.isNullOrEmpty()) {
                binding.spinnerGuru.setText(barang.guruNama, false)
            }
            selectedGuruId = barang.guruId
            selectedGuruNama = barang.guruNama ?: ""
        }
        
        binding.spinnerGuru.setOnItemClickListener { _, _, position, _ ->
            val selectedGuru = guruList[position]
            selectedGuruId = selectedGuru.id
            selectedGuruNama = selectedGuru.nama
        }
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
        val guruDipilih = binding.spinnerGuru.text.toString().trim()

        if (nama.isEmpty() || jmlStr.isEmpty() || lok.isEmpty() || guruDipilih.isEmpty()) {
            Toast.makeText(context, "Lengkapi data yang kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        // Cari guru dari list berdasarkan teks yang ada di box
        val guruObject = guruList.find { it.nama == guruDipilih }
        
        // Gunakan ID dari guru yang ditemukan, atau tetap gunakan yang lama
        val finalGuruId = guruObject?.id ?: selectedGuruId
        val finalGuruNama = guruObject?.nama ?: selectedGuruNama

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
                jumlahTersedia = jml,
                status = status,
                kategori = kategori,
                deskripsi = deskripsi,
                gambar = newImageFileName ?: currentBarang?.gambar,
                guruId = finalGuruId,
                guruNama = finalGuruNama
            )

            if (updatedBarang != null && dbHelper.updateBarang(updatedBarang)) {
                Toast.makeText(context, "Berhasil update barang", Toast.LENGTH_SHORT).show()
                onBarangUpdated()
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