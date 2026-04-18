package com.example.fourtools.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.BarangAdapter
import com.example.fourtools.model.Barang
import com.example.fourtools.util.DatabaseHelper

class SearchFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: BarangAdapter
    
    private lateinit var etSearch: EditText
    private lateinit var btnCari: ImageView
    private lateinit var btnBack: ImageView
    private lateinit var rvResults: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var noResultsState: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)

        dbHelper = DatabaseHelper(requireContext())
        initViews(view)
        setupRecyclerView()
        setupListeners()

        return view
    }

    private fun initViews(view: View) {
        etSearch = view.findViewById(R.id.et_search)
        btnCari = view.findViewById(R.id.btn_cari)
        btnBack = view.findViewById(R.id.btn_back)
        rvResults = view.findViewById(R.id.rv_search_results)
        emptyState = view.findViewById(R.id.empty_state)
        noResultsState = view.findViewById(R.id.no_results_state)
    }

    private fun setupRecyclerView() {
        adapter = BarangAdapter(
            onItemClick = { barang -> showBarangDetail(barang) },
            onMoreClick = { _, _ -> }
        )
        rvResults.layoutManager = LinearLayoutManager(context)
        rvResults.adapter = adapter
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnCari.setOnClickListener {
            performSearch()
        }

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }

        etSearch.requestFocus()
    }

    private fun performSearch() {
        val query = etSearch.text.toString().trim()
        
        if (query.isEmpty()) {
            Toast.makeText(context, "Masukkan kata kunci terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val results = dbHelper.searchBarang(query)
        
        if (results.isEmpty()) {
            rvResults.visibility = View.GONE
            emptyState.visibility = View.GONE
            noResultsState.visibility = View.VISIBLE
        } else {
            rvResults.visibility = View.VISIBLE
            emptyState.visibility = View.GONE
            noResultsState.visibility = View.GONE
            adapter.updateList(results)
        }
    }

    private fun showBarangDetail(barang: Barang) {
        val bottomSheet = BarangDetailBottomSheet.newInstance(barang, mode = "admin")
        bottomSheet.setOnEditClickListener { b -> editBarang(b) }
        bottomSheet.show(parentFragmentManager, "BarangDetailSheet")
    }

    private fun editBarang(barang: Barang) {
        val editFragment = EditBarangFragment(onBarangUpdated = { performSearch() })
        editFragment.setBarangData(barang)
        editFragment.show(parentFragmentManager, "EditBarangSheet")
    }
}