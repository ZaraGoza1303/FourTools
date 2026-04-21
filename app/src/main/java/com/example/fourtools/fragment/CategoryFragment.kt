package com.example.fourtools.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.fourtools.R
import com.example.fourtools.adapter.CategoryAdapter
import com.example.fourtools.databinding.FragmentCategoryBinding
import com.example.fourtools.model.Category
import com.example.fourtools.repository.BarangRepository
import kotlinx.coroutines.launch

class CategoryFragment : Fragment() {
    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
    }

    private fun setupRecyclerView() {
        lifecycleScope.launch {
            try {
                val elektronikCount = BarangRepository.getCountBarangByCategory("Elektronik")
                val olahragaCount = BarangRepository.getCountBarangByCategory("Olahraga")
                val labCount = BarangRepository.getCountBarangByCategory("Lab")
                val alatTulisCount = BarangRepository.getCountBarangByCategory("Alat Tulis")

                val categories = listOf(
                    Category("Elektronik", R.drawable.ic_electronics, elektronikCount),
                    Category("Olahraga", R.drawable.ic_sports, olahragaCount),
                    Category("Lab", R.drawable.ic_lab, labCount),
                    Category("Alat Tulis", R.drawable.ic_pencil, alatTulisCount)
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

                binding.rvCategories.layoutManager = GridLayoutManager(context, 2)
                binding.rvCategories.adapter = adapter
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}