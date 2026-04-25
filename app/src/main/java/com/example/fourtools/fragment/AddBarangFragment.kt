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
import com.example.fourtools.databinding.FragmentAddBarangBinding
import com.example.fourtools.model.Barang
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.supabase.SupabaseImageManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

class AddBarangFragment(private val onBarangAdded: () -> Unit) : BottomSheetDialogFragment() {

    private var _binding: FragmentAddBarangBinding? = null
    private val binding get() = _binding!!
    private var selectedImageUri: Uri? = null

    private val getImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.ivPreview.apply {
                visibility = View.VISIBLE
                setImageURI(it)
                binding.placeholderImage.visibility = View.GONE
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddBarangBinding.inflate(inflater, container, false)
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
            it.layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.peekHeight = screenHeight
            behavior.isHideable = true
            behavior.isFitToContents = true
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
        binding.btnSelectImage.setOnClickListener { getImage.launch("image/*") }
        binding.btnSimpan.setOnClickListener { saveBarang() }
    }

    private fun setupKategoriSpinner() {
        val kategoriList = arrayOf("Elektronik", "Olahraga", "Lab", "Seni", "Umum")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, kategoriList)
        binding.spinnerKategori.setAdapter(adapter)
        binding.spinnerKategori.setText(kategoriList[0], false)
    }

    private fun saveBarang() {
        val nama = binding.etNamaBarang.text.toString().trim()
        val jmlStr = binding.etJumlah.text.toString().trim()
        val lok = binding.etLokasi.text.toString().trim()
        val kategori = binding.spinnerKategori.text.toString()
        val deskripsi = binding.etDeskripsi.text.toString().trim()

        var isValid = true

        if (nama.isEmpty()) {
            binding.tilNamaBarang.error = "Nama harus diisi"
            isValid = false
        } else {
            binding.tilNamaBarang.error = null
        }

        if (jmlStr.isEmpty()) {
            binding.tilJumlah.error = "Jumlah harus diisi"
            isValid = false
        } else {
            binding.tilJumlah.error = null
        }

        if (lok.isEmpty()) {
            binding.tilLokasi.error = "Lokasi harus diisi"
            isValid = false
        } else {
            binding.tilLokasi.error = null
        }

        if (!isValid) return

        lifecycleScope.launch {
            try {
                val jml = jmlStr.toInt()
                var imageUrl: String? = null

                selectedImageUri?.let { uri ->
                    imageUrl = SupabaseImageManager.uploadImage(requireContext(), uri)
                }

                val barang = Barang(
                    id = "",
                    gambar = imageUrl,
                    nama = nama,
                    lokasi = lok,
                    jumlahTotal = jml,
                    jumlahTersedia = jml,
                    status = "tersedia",
                    kategori = kategori,
                    deskripsi = deskripsi
                )

                val result = BarangRepository.insertBarang(barang)
                if (result.isSuccess) {
                    Toast.makeText(context, "Berhasil menambah $nama", Toast.LENGTH_SHORT).show()
                    onBarangAdded()
                    dismiss()
                } else {
                    Toast.makeText(context, "Gagal menyimpan", Toast.LENGTH_SHORT).show()
                }
            } catch (e: NumberFormatException) {
                Toast.makeText(context, "Jumlah harus angka!", Toast.LENGTH_SHORT).show()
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