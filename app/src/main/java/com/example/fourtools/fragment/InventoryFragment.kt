package com.example.fourtools.fragment

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.AdminBarangAdapter
import com.example.fourtools.model.Barang
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.supabase.SupabaseImageManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class InventoryFragment : Fragment() {

    private lateinit var rvBarang: RecyclerView
    private lateinit var adapter: AdminBarangAdapter
    private lateinit var etSearch: EditText
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var tvEmpty: TextView
    private lateinit var chipAll: TextView
    private lateinit var chipElektronik: TextView
    private lateinit var chipOlahraga: TextView
    private lateinit var chipLab: TextView

    private var currentFilterCategory: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_inventory, container, false)
        initViews(view)
        setupRecyclerView()
        setupListeners()
        loadData()
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val category = arguments?.getString("category_name")
        category?.let { setFilter(it) }
    }

    private fun initViews(view: View) {
        rvBarang = view.findViewById(R.id.rv_barang)
        etSearch = view.findViewById(R.id.et_search_barang)
        fabAdd = view.findViewById(R.id.fab_add_barang)
        tvEmpty = view.findViewById(R.id.tv_empty)
        chipAll = view.findViewById(R.id.chip_all)
        chipElektronik = view.findViewById(R.id.chip_elektronik)
        chipOlahraga = view.findViewById(R.id.chip_olahraga)
        chipLab = view.findViewById(R.id.chip_lab)
    }

    private fun setupRecyclerView() {
        adapter = AdminBarangAdapter(
            barangList = listOf(),
            onItemClick = { barang -> showDetailDialog(barang) },
            onOptionClick = { barang, view -> showPopupMenu(barang, view) }
        )
        rvBarang.layoutManager = LinearLayoutManager(context)
        rvBarang.adapter = adapter
    }

    private fun setupListeners() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { loadData(s.toString()) }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        fabAdd.setOnClickListener {
            val addSheet = AddBarangFragment(onBarangAdded = { loadData() })
            addSheet.show(childFragmentManager, "AddBarangSheet")
        }

        chipAll.setOnClickListener { setFilter(null) }
        chipElektronik.setOnClickListener { setFilter("Elektronik") }
        chipOlahraga.setOnClickListener { setFilter("Olahraga") }
        chipLab.setOnClickListener { setFilter("Lab") }

        updateChipUI(null)
    }

    private fun setFilter(category: String?) {
        currentFilterCategory = category
        updateChipUI(category)
        loadData(etSearch.text.toString())
    }

    private fun updateChipUI(activeCategory: String?) {
        listOf(chipAll, chipElektronik, chipOlahraga, chipLab).forEach { chip ->
            chip.setBackgroundResource(R.drawable.bg_chip_unselected)
            chip.setTextColor(android.graphics.Color.parseColor("#64748B"))
        }

        val selectedChip = when (activeCategory) {
            null -> chipAll
            "Elektronik" -> chipElektronik
            "Olahraga" -> chipOlahraga
            "Lab" -> chipLab
            else -> chipAll
        }
        selectedChip.setBackgroundResource(R.drawable.bg_chip_selected)
        selectedChip.setTextColor(android.graphics.Color.WHITE)
    }

    private fun loadData(query: String = "") {
        val shimmer = view?.findViewById<com.facebook.shimmer.ShimmerFrameLayout>(R.id.shimmer_barang)
        shimmer?.visibility = View.VISIBLE
        shimmer?.startShimmer()
        rvBarang.visibility = View.GONE
        tvEmpty.visibility = View.GONE

        lifecycleScope.launch {
            try {
                var list = if (query.isEmpty()) {
                    BarangRepository.getAllBarang()
                } else {
                    BarangRepository.searchBarang(query)
                }

                if (currentFilterCategory != null) {
                    list = list.filter { it.kategori.equals(currentFilterCategory, ignoreCase = true) }
                }

                shimmer?.stopShimmer()
                shimmer?.visibility = View.GONE

                adapter.updateList(list)
                checkEmptyState(list, currentFilterCategory, query)
            } catch (e: Exception) {
                shimmer?.stopShimmer()
                shimmer?.visibility = View.GONE
                rvBarang.visibility = View.VISIBLE
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkEmptyState(list: List<Barang>, category: String?, query: String) {
        if (list.isEmpty()) {
            rvBarang.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
            tvEmpty.text = when {
                query.isNotEmpty() -> "Barang \"$query\" tidak ditemukan"
                category != null -> "Tidak ada barang di kategori $category"
                else -> "Belum ada barang tersedia"
            }
        } else {
            rvBarang.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
        }
    }

    private fun showPopupMenu(barang: Barang, view: View) {
        val popup = PopupMenu(context, view)
        popup.menuInflater.inflate(R.menu.barang_options_menu, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_edit -> { editBarang(barang); true }
                R.id.menu_delete -> {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Hapus Barang")
                        .setMessage("Hapus ${barang.nama}?")
                        .setPositiveButton("Hapus") { _, _ -> deleteBarang(barang) }
                        .setNegativeButton("Batal", null)
                        .show()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun editBarang(barang: Barang) {
        val editFragment = EditBarangFragment(onBarangUpdated = { loadData() })
        editFragment.setBarangData(barang)
        editFragment.show(parentFragmentManager, "EditBarangSheet")
    }

    private fun deleteBarang(barang: Barang) {
        lifecycleScope.launch {
            try {
                val result = BarangRepository.deleteBarang(barang.id)
                if (result.isSuccess) {
                    Toast.makeText(requireContext(), "Berhasil hapus", Toast.LENGTH_SHORT).show()
                    loadData()
                } else {
                    Toast.makeText(requireContext(), "Gagal hapus", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDetailDialog(barang: Barang) {
        val bottomSheet = BarangDetailBottomSheet.newInstance(barang, mode = "admin")
        bottomSheet.setOnEditClickListener { b -> editBarang(b) }
        bottomSheet.show(parentFragmentManager, "BarangDetailSheet")
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}