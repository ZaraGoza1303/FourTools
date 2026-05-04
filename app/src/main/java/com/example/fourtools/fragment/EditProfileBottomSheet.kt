package com.example.fourtools.fragment

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import coil.load
import coil.transform.CircleCropTransformation
import com.example.fourtools.R
import com.example.fourtools.databinding.BottomSheetEditProfileBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class EditProfileBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetEditProfileBinding? = null
    private val binding get() = _binding!!

    private var currentName: String = ""
    private var currentPhotoUrl: String? = null
    private var selectedImageUri: Uri? = null
    private var onSaveListener: ((String, Uri?) -> Unit)? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            binding.ivProfilePreview.load(it) {
                crossfade(true)
                transformations(CircleCropTransformation())
            }
        }
    }

    companion object {
        private const val ARG_NAME = "arg_name"
        private const val ARG_PHOTO = "arg_photo"

        fun newInstance(name: String, photoUrl: String?, onSave: (String, Uri?) -> Unit): EditProfileBottomSheet {
            val fragment = EditProfileBottomSheet()
            val args = Bundle()
            args.putString(ARG_NAME, name)
            args.putString(ARG_PHOTO, photoUrl)
            fragment.arguments = args
            fragment.onSaveListener = onSave
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentName = arguments?.getString(ARG_NAME) ?: ""
        currentPhotoUrl = arguments?.getString(ARG_PHOTO)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.etName.setText(currentName)
        
        // Load current photo if available
        if (!currentPhotoUrl.isNullOrEmpty()) {
            binding.ivProfilePreview.load(currentPhotoUrl) {
                crossfade(true)
                placeholder(R.drawable.ic_launcher_background)
                error(R.drawable.ic_launcher_background)
                transformations(CircleCropTransformation())
            }
        }

        binding.btnChangePhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            val newName = binding.etName.text.toString().trim()
            if (newName.isNotEmpty()) {
                onSaveListener?.invoke(newName, selectedImageUri)
                dismiss()
            } else {
                binding.tilName.error = "Nama tidak boleh kosong"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
