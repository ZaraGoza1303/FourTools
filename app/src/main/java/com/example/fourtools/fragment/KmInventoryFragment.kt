package com.example.fourtools.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.KmBarangAdapter
import com.example.fourtools.model.Barang
import com.example.fourtools.repository.BarangRepository
import kotlinx.coroutines.launch

class KmInventoryFragment : Fragment() {

    private lateinit var rvBarang: RecyclerView
    private lateinit var adapter: KmBarangAdapter
    private lateinit var llEmptyState: LinearLayout
    private var currentCategory: String? = null

    companion object {
        private const val ARG_CATEGORY = "category"

        fun newInstance(category: String?): KmInventoryFragment {
            val fragment = KmInventoryFragment()
            val args = Bundle()
            args.putString(ARG_CATEGORY, category)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        currentCategory = arguments?.getString(ARG_CATEGORY)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_km_inventory, container, false)
        initViews(view)
        setupRecyclerView()
        loadData()
        return view
    }

    private fun initViews(view: View) {
        rvBarang = view.findViewById(R.id.rv_barang_km)
        llEmptyState = view.findViewById(R.id.tv_empty_state)
    }

    private fun setupRecyclerView() {
        adapter = KmBarangAdapter(
            barangList = listOf(),
            onItemClick = { barang -> showBarangDetailBottomSheet(barang) },
            onBorrowClick = { barang -> showFormPinjam(barang) }
        )
        rvBarang.layoutManager = LinearLayoutManager(context)
        rvBarang.adapter = adapter
    }

    private fun loadData(query: String = "") {
        val shimmerKm = view?.findViewById<com.facebook.shimmer.ShimmerFrameLayout>(R.id.shimmer_barang_km)
        shimmerKm?.visibility = View.VISIBLE
        shimmerKm?.startShimmer()
        rvBarang.visibility = View.GONE
        llEmptyState.visibility = View.GONE

        lifecycleScope.launch {
            try {
                var list = if (query.isEmpty()) {
                    if (currentCategory != null) {
                        BarangRepository.getBarangByCategory(currentCategory!!)
                    } else {
                        BarangRepository.getAllBarang()
                    }
                } else {
                    BarangRepository.searchBarang(query)
                }

                if (currentCategory != null && query.isNotEmpty()) {
                    list = list.filter { it.kategori.equals(currentCategory, ignoreCase = true) }
                }

                shimmerKm?.stopShimmer()
                shimmerKm?.visibility = View.GONE

                adapter.updateList(list)

                if (list.isEmpty()) {
                    rvBarang.visibility = View.GONE
                    llEmptyState.visibility = View.VISIBLE
                } else {
                    rvBarang.visibility = View.VISIBLE
                    llEmptyState.visibility = View.GONE
                }
            } catch (e: Exception) {
                shimmerKm?.stopShimmer()
                shimmerKm?.visibility = View.GONE
                rvBarang.visibility = View.VISIBLE
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun performSearch(query: String) {
        loadData(query)
    }

    private fun showBarangDetailBottomSheet(barang: Barang) {
        val bottomSheet = BarangDetailBottomSheet.newInstance(barang)
        bottomSheet.show(childFragmentManager, "BarangDetailSheet")
    }

    private fun showFormPinjam(barang: Barang) {
        val formPinjam = FormPinjamFragment()
        formPinjam.setBarangData(barang)
        formPinjam.show(childFragmentManager, "FormPinjamSheet")
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}