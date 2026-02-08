package com.example.fourtools.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.fourtools.databinding.FragmentProfileBinding
import com.example.fourtools.util.PreferenceHelper
// Pastikan import LoginActivity kamu benar di sini
// import com.example.fourtools.LoginActivity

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

        // 1. Tampilkan data dari SharedPreferences
        displayUserData()

        // 2. Setup tombol-tombol
        setupClickListeners()
    }

    private fun displayUserData() {
        val user = PreferenceHelper.getUser(requireContext())
        binding.tvName.text = user.nama
        binding.tvNis.text = user.nis
    }

    private fun setupClickListeners() {
        binding.ivEditPhoto.setOnClickListener {
            Toast.makeText(requireContext(), "Fitur ganti foto belum tersedia", Toast.LENGTH_SHORT).show()
        }

        binding.btnAddPin.setOnClickListener {
            Toast.makeText(requireContext(), "Fitur PIN akan segera hadir", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }

        binding.btnEditProfile.setOnClickListener {
            Toast.makeText(requireContext(), "Edit Profil: ${binding.tvName.text}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLogoutDialog() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Konfirmasi Logout")
            .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
            .setPositiveButton("Logout") { _, _ ->
                PreferenceHelper.logout(requireContext())

                Toast.makeText(requireContext(), "Berhasil keluar", Toast.LENGTH_SHORT).show()

                // Arahkan kembali ke Login dan hapus tumpukan Activity
                // val intent = Intent(requireActivity(), LoginActivity::class)
                // intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                // startActivity(intent)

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