package com.example.fourtools.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.fourtools.R
import com.example.fourtools.adapter.CategoryAdapter
import com.example.fourtools.databinding.FragmentCategoryBinding
import com.example.fourtools.model.Category
import com.example.fourtools.util.DatabaseHelper

class CategoryFragment : Fragment() {
    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        val categories = listOf(
            Category("Elektronik", R.drawable.ic_electronics, dbHelper.getCountBarangByCategory("Elektronik")),
            Category("Olahraga", R.drawable.ic_sports, dbHelper.getCountBarangByCategory("Olahraga")),
            Category("Lab", R.drawable.ic_lab, dbHelper.getCountBarangByCategory("Lab")),
            Category("Alat Tulis", R.drawable.ic_pencil, dbHelper.getCountBarangByCategory("Alat Tulis"))
        )

        val adapter = CategoryAdapter(categories) { category ->
            val fragment = InventoryFragment()
            val bundle = Bundle()

            bundle.putString("category_name", category.name)
            fragment.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment, fragment)
                .addToBackStack(null)
                .commit()
        }

        binding.rvCategories.layoutManager = GridLayoutManager(context, 2) // 2 kolom
        binding.rvCategories.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}