package com.example.fourtools.fragment

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.example.fourtools.databinding.FragmentBottomSheetFormKembalikanBinding
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.PinjamRequestRepository
import com.example.fourtools.supabase.SupabaseImageManager
import com.example.fourtools.util.PreferenceHelper
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import coil.load
import java.io.File
import java.io.FileOutputStream

class FormKembalikanBottomSheet : BottomSheetDialogFragment() {

    private var _binding: FragmentBottomSheetFormKembalikanBinding? = null
    private val binding get() = _binding!!
    private var currentRequest: PinjamRequest? = null
    private var selectedImageUri: Uri? = null
    private var tempCameraFile: File? = null
    var onSubmitted: (() -> Unit)? = null

    companion object {
        private const val ARG_REQUEST = "request"

        fun newInstance(request: PinjamRequest): FormKembalikanBottomSheet {
            val fragment = FormKembalikanBottomSheet()
            val args = Bundle().apply {
                putString(ARG_REQUEST, request.id)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, com.example.fourtools.R.style.BottomSheetDialogTheme)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBottomSheetFormKembalikanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.getString(ARG_REQUEST)?.let { requestId ->
            lifecycleScope.launch {
                val request = PinjamRequestRepository.getPinjamRequestById(requestId)
                currentRequest = request
            }
        }

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnUploadFoto.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnCamera.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) 
                == PackageManager.PERMISSION_GRANTED) {
                launchCamera()
            } else {
                requestPermissionCamera.launch(Manifest.permission.CAMERA)
            }
        }

        binding.btnKirim.setOnClickListener {
            handleSubmission()
        }
    }

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedImageUri = it
            binding.layoutPreviewContainer.visibility = View.VISIBLE
            binding.cardPreview.visibility = View.VISIBLE
            binding.ivPreview.load(it)
            binding.layoutPhotoButtons.visibility = View.GONE
        }
    }

    private val takeImage = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && tempCameraFile != null) {
            selectedImageUri = Uri.fromFile(tempCameraFile)
            binding.layoutPreviewContainer.visibility = View.VISIBLE
            binding.cardPreview.visibility = View.VISIBLE
            binding.ivPreview.load(tempCameraFile)
            binding.layoutPhotoButtons.visibility = View.GONE
        }
    }

    private val requestPermissionCamera = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            launchCamera()
        } else {
            Toast.makeText(context, "Camera permission diperlukan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchCamera() {
        val cacheDir = requireContext().cacheDir
        tempCameraFile = File.createTempFile("camera_", ".jpg", cacheDir)
        
        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            tempCameraFile!!
        )
        takeImage.launch(uri)
    }

    private fun handleSubmission() {
        if (selectedImageUri == null) {
            Toast.makeText(requireContext(), "Silakan pilih foto bukti!", Toast.LENGTH_SHORT).show()
            return
        }

        val kondisi = if (binding.rbBaik.isChecked) "baik" else "rusak"
        val catatan = binding.etCatatan.text.toString().takeIf { it.isNotBlank() }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnKirim.isEnabled = false

        lifecycleScope.launch {
            try {
                val request = currentRequest
                if (request == null) {
                    Toast.makeText(requireContext(), "Data request tidak ditemukan", Toast.LENGTH_SHORT).show()
                    binding.progressBar.visibility = View.GONE
                    binding.btnKirim.isEnabled = true
                    return@launch
                }

                val userId = PreferenceHelper.getUser(requireContext()).id
                val buktiFotoUrl = SupabaseImageManager.uploadImage(requireContext(), selectedImageUri!!)

                val result = PinjamRequestRepository.submitReturnProof(
                    requestId = request.id,
                    userId = userId,
                    buktiFotoUrl = buktiFotoUrl,
                    kondisiBarang = kondisi,
                    catatan = catatan
                )

                if (result.isSuccess) {
                    Toast.makeText(requireContext(), "Bukti berhasil dikirim!", Toast.LENGTH_SHORT).show()
                    onSubmitted?.invoke()
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Gagal mengirim bukti: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnKirim.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}