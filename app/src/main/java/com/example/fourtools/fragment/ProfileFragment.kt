package com.example.fourtools.fragment

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import coil.load
import coil.transform.CircleCropTransformation
import com.example.fourtools.LoginActivity
import com.example.fourtools.R
import com.example.fourtools.databinding.FragmentProfileBinding
import com.example.fourtools.repository.UserRepository
import com.example.fourtools.util.PreferenceHelper
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Show shimmer for premium feel on entry
        setShimmer(true)
        lifecycleScope.launch {
            kotlinx.coroutines.delay(800) // Brief delay for shimmer effect
            displayUserData()
            setShimmer(false)
        }
        
        setupClickListeners()
    }

    private fun setShimmer(show: Boolean) {
        if (show) {
            binding.shimmerProfile.visibility = View.VISIBLE
            binding.shimmerProfile.startShimmer()
            binding.layoutProfileContent.visibility = View.GONE
        } else {
            binding.shimmerProfile.stopShimmer()
            binding.shimmerProfile.visibility = View.GONE
            binding.layoutProfileContent.visibility = View.VISIBLE
        }
    }

    private fun displayUserData() {
        val user = PreferenceHelper.getUser(requireContext())
        binding.tvName.text = user.nama
        binding.tvNis.text = user.nis

        // Update label PIN button
        val hasPin = PreferenceHelper.hasPin(requireContext())
        binding.btnAddPin.text = if (hasPin) "Ganti PIN" else "Add Pin"

        if (!user.foto.isNullOrEmpty()) {
            val photoUrl = if (user.foto.contains("?")) "${user.foto}&t=${System.currentTimeMillis()}"
                          else "${user.foto}?t=${System.currentTimeMillis()}"
            binding.ivProfile.load(photoUrl) {
                crossfade(true)
                placeholder(R.drawable.bg_profile_placeholder)
                error(R.drawable.bg_profile_placeholder)
                transformations(CircleCropTransformation())
            }
        } else {
            binding.ivProfile.setImageResource(R.drawable.bg_profile_placeholder)
        }
    }

    private fun setupClickListeners() {
        // Tombol edit foto di profil juga buka bottom sheet
        binding.ivEditPhoto.setOnClickListener {
            showEditProfileDialog()
        }

        binding.btnAddPin.setOnClickListener {
            showPinDialog()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }

        binding.btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }
    }

    private fun showEditProfileDialog() {
        val user = PreferenceHelper.getUser(requireContext())
        EditProfileBottomSheet.newInstance(user.nama, user.foto) { newName, newPhotoUri ->
            updateProfile(newName, newPhotoUri)
        }.show(parentFragmentManager, "EditProfileBottomSheet")
    }

    private fun showPinDialog() {
        val hasPin = PreferenceHelper.hasPin(requireContext())
        PinBottomSheet.newInstance(hasPin) {
            // PIN berhasil diset/diubah — refresh label tombol
            displayUserData()
        }.show(parentFragmentManager, "PinBottomSheet")
    }
    private fun updateProfile(newName: String, newPhotoUri: Uri?) {
        val context = requireContext()
        val user = PreferenceHelper.getUser(context)

        lifecycleScope.launch {
            setShimmer(true) // Start shimmer while updating
            try {
                var finalFotoUrl: String? = user.foto

                // 1. Upload foto baru jika ada
                if (newPhotoUri != null) {
                    Toast.makeText(context, "Mengunggah foto...", Toast.LENGTH_SHORT).show()

                    val inputStream = context.contentResolver.openInputStream(newPhotoUri)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream?.close()

                    if (bitmap == null) {
                        Toast.makeText(context, "Gagal membaca gambar", Toast.LENGTH_SHORT).show()
                        return@launch
                    }

                    val outputStream = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
                    val byteArray = outputStream.toByteArray()

                    val uploadResult = UserRepository.uploadProfileImage(user.id, byteArray)
                    if (uploadResult.isSuccess) {
                        finalFotoUrl = uploadResult.getOrNull()
                        android.util.Log.d("ProfileFragment", "Upload OK: $finalFotoUrl")
                    } else {
                        val errMsg = uploadResult.exceptionOrNull()?.message ?: "Unknown"
                        Toast.makeText(context, "Gagal upload foto: $errMsg", Toast.LENGTH_LONG).show()
                        return@launch
                    }
                }

                // 2. Update nama dan foto ke database
                Toast.makeText(context, "Memperbarui profil...", Toast.LENGTH_SHORT).show()
                val result = UserRepository.updateNamaAndFoto(user.id, newName, finalFotoUrl)

                if (result.isSuccess) {
                    // Simpan ke SharedPreferences
                    val updatedUser = user.copy(nama = newName, foto = finalFotoUrl)
                    PreferenceHelper.saveUser(context, updatedUser, PreferenceHelper.isRemembered(context))
                    displayUserData()
                    Toast.makeText(context, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                } else {
                    val errMsg = result.exceptionOrNull()?.message ?: "Unknown error"
                    Toast.makeText(context, "Gagal memperbarui: $errMsg", Toast.LENGTH_LONG).show()
                    android.util.Log.e("ProfileFragment", "updateNamaAndFoto FAILED: $errMsg")
                }

            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                android.util.Log.e("ProfileFragment", "updateProfile exception", e)
            } finally {
                setShimmer(false) // Always stop shimmer
            }
        }
    }

    private fun showLogoutDialog() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Logout")
            .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
            .setPositiveButton("Logout") { _, _ ->
                PreferenceHelper.logout(requireContext())
                Toast.makeText(requireContext(), "Berhasil keluar", Toast.LENGTH_SHORT).show()
                val intent = Intent(requireActivity(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                activity?.finish()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}