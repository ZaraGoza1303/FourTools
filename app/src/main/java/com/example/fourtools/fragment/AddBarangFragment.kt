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
import com.example.fourtools.util.ImageHelper
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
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
            binding.ivPreview.apply {
                visibility = View.VISIBLE
                setImageURI(it)
                binding.placeholderImage.visibility = View.GONE
                animate()
                    .alpha(1f)
                    .setDuration(300)
                    .setListener(null)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as? BottomSheetDialog
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)

        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            val desiredHeightInDp = 800
            val displayMetrics = requireContext().resources.displayMetrics
            val heightInPixels = (desiredHeightInDp * displayMetrics.density).toInt()

            // Terapkan ke layoutParams
            it.layoutParams.height = heightInPixels

            // Paksa agar behavior selalu expanded dan tidak bisa di-collapse (mencegah glitch)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            behavior.peekHeight = heightInPixels // Supaya area geser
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
        val deskripsi = binding.etDeskripsi.text.toString().trim()

        if (nama.isEmpty() || jmlStr.isEmpty() || lok.isEmpty()) {
            Toast.makeText(context, "Lengkapi data yang kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val jml = jmlStr.toInt()

            // Simpan gambar ke internal storage (jika ada)
            val savedFileName = selectedImageUri?.let { uri ->
                android.util.Log.d("AddBarang", "URI selected: $uri")
                val fileName = ImageHelper.saveImageToInternalStorage(requireContext(), uri)
                android.util.Log.d("AddBarang", "Saved as: $fileName")
                fileName
            }

            android.util.Log.d("AddBarang", "Final gambar value: $savedFileName")

            val barang = Barang(
                id = 0,
                gambar = savedFileName, // Simpan nama file, bukan URI
                nama = nama,
                lokasi = lok,
                jumlahTotal = jml,
                jumlahTersedia = jml,
                status = "tersedia",
                kategori = kategori,
                deskripsi = deskripsi
            )

            val success = dbHelper.insertBarang(barang)
            if (success != -1L) {
                Toast.makeText(context, "Berhasil menambah $nama${if(savedFileName != null) " dengan gambar" else ""}", Toast.LENGTH_SHORT).show()
                onBarangAdded()
                dismiss()
            } else {
                Toast.makeText(context, "Gagal menyimpan barang", Toast.LENGTH_SHORT).show()
            }
        } catch (e: NumberFormatException) {
            Toast.makeText(context, "Jumlah harus berupa angka!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            android.util.Log.e("AddBarang", "Error saving: ${e.message}", e)
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}