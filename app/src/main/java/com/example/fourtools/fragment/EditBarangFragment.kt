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
import androidx.lifecycle.lifecycleScope
import com.example.fourtools.R
import com.example.fourtools.databinding.FragmentEditBarangBinding
import com.example.fourtools.model.Barang
import com.example.fourtools.model.User
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.UserRepository
import com.example.fourtools.supabase.SupabaseImageManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import coil.ImageLoader
import coil.request.ImageRequest

class EditBarangFragment(private val onBarangUpdated: () -> Unit) : BottomSheetDialogFragment() {
    private var _binding: FragmentEditBarangBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null
    private var currentBarang: Barang? = null
    private var guruList: List<User> = emptyList()
    private var selectedGuruId: String = ""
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
                    if (newState == BottomSheetBehavior.STATE_HIDDEN) dismiss()
                }
            })
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupKategoriSpinner()
        setupGuruSpinner()
        displayExistingData()
        binding.btnSelectImage.setOnClickListener { getImage.launch("image/*") }
        binding.btnSimpan.setOnClickListener { updateDataBarang() }
    }

    private fun setupGuruSpinner() {
        lifecycleScope.launch {
            try {
                guruList = UserRepository.getAllGuru()
                if (guruList.isEmpty()) {
                    binding.spinnerGuru.isEnabled = false
                    return@launch
                }
                val guruNames = guruList.map { it.nama }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, guruNames)
                binding.spinnerGuru.setAdapter(adapter)

                currentBarang?.let { barang ->
                    if (!barang.guruNama.isNullOrEmpty()) {
                        binding.spinnerGuru.setText(barang.guruNama, false)
                    }
                    selectedGuruId = barang.guruId ?: ""
                    selectedGuruNama = barang.guruNama ?: ""
                }

                binding.spinnerGuru.setOnItemClickListener { _, _, position, _ ->
                    val selectedGuru = guruList[position]
                    selectedGuruId = selectedGuru.id
                    selectedGuruNama = selectedGuru.nama
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error loading guru: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun displayExistingData() {
        currentBarang?.let { barang ->
            binding.etNamaBarang.setText(barang.nama)
            binding.etJumlah.setText(barang.jumlahTotal.toString())
            binding.etLokasi.setText(barang.lokasi)
            binding.etDeskripsi.setText(barang.deskripsi)
            binding.spinnerKategori.setText(barang.kategori, false)

            if (!barang.gambar.isNullOrEmpty()) {
                val imageLoader = ImageLoader(requireContext())
                val request = ImageRequest.Builder(requireContext())
                    .data(barang.gambar)
                    .target(binding.ivPreview)
                    .build()
                imageLoader.enqueue(request)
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

        val guruObject = guruList.find { it.nama == guruDipilih }
        val finalGuruId = guruObject?.id ?: selectedGuruId
        val finalGuruNama = guruObject?.nama ?: selectedGuruNama

        lifecycleScope.launch {
            try {
                val jml = jmlStr.toInt()
                val status = if (jml == 0) "Tidak Tersedia" else "Tersedia"

                var imageUrl = currentBarang?.gambar

                selectedImageUri?.let { uri ->
                    imageUrl = SupabaseImageManager.uploadImage(requireContext(), uri)
                }

                val updatedBarang = currentBarang?.copy(
                    nama = nama,
                    lokasi = lok,
                    jumlahTotal = jml,
                    jumlahTersedia = jml,
                    status = status,
                    kategori = kategori,
                    deskripsi = deskripsi,
                    gambar = imageUrl,
                    guruId = finalGuruId,
                    guruNama = finalGuruNama
                )

                if (updatedBarang != null) {
                    val result = BarangRepository.updateBarang(updatedBarang)
                    if (result.isSuccess) {
                        Toast.makeText(context, "Berhasil update", Toast.LENGTH_SHORT).show()
                        onBarangUpdated()
                        dismiss()
                    } else {
                        Toast.makeText(context, "Gagal update", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}