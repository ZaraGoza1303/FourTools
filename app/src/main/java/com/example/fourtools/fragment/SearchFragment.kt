package com.example.fourtools.fragment

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.BarangAdapter
import com.example.fourtools.adapter.KmBarangAdapter
import com.example.fourtools.model.Barang
import com.example.fourtools.repository.BarangRepository
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {

    private var adapter: RecyclerView.Adapter<*>? = null
    private var isKmMode: Boolean = false

    private lateinit var etSearch: EditText
    private lateinit var btnCari: ImageView
    private lateinit var btnBack: ImageView
    private lateinit var rvResults: RecyclerView
    private lateinit var emptyState: LinearLayout
    private lateinit var noResultsState: LinearLayout

    companion object {
        private const val ARG_IS_KM_MODE = "is_km_mode"

        fun newInstance(isKmMode: Boolean = false): SearchFragment {
            val fragment = SearchFragment()
            val args = Bundle()
            args.putBoolean(ARG_IS_KM_MODE, isKmMode)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isKmMode = arguments?.getBoolean(ARG_IS_KM_MODE, false) ?: false
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)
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
        if (isKmMode) {
            val kmAdapter = KmBarangAdapter(
                barangList = listOf(),
                onItemClick = { barang -> showBarangDetail(barang) },
                onBorrowClick = { barang -> showFormPinjam(barang) }
            )
            adapter = kmAdapter
            rvResults.layoutManager = LinearLayoutManager(context)
            rvResults.adapter = kmAdapter
        } else {
            val adminAdapter = BarangAdapter(
                onItemClick = { barang -> showBarangDetail(barang) },
                onMoreClick = { barang, view -> showBarangOptionsMenu(barang, view) }
            )
            adapter = adminAdapter
            rvResults.layoutManager = LinearLayoutManager(context)
            rvResults.adapter = adminAdapter
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { parentFragmentManager.popBackStack() }
        btnCari.setOnClickListener { performSearch() }
        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else false
        }
        etSearch.requestFocus()
    }

    override fun onResume() {
        super.onResume()
        hideBottomNavigation()
    }

    override fun onPause() {
        super.onPause()
        showBottomNavigation()
    }

    private fun hideBottomNavigation() {
        val activity = requireActivity()
        val bottomNav = if (isKmMode) {
            activity.findViewById<BottomNavigationView>(R.id.bottom_navigation_ketua)
        } else {
            activity.findViewById<BottomNavigationView>(R.id.bottom_navigation)
        }
        bottomNav?.visibility = View.GONE
    }

    private fun showBottomNavigation() {
        val activity = requireActivity()
        val bottomNav = if (isKmMode) {
            activity.findViewById<BottomNavigationView>(R.id.bottom_navigation_ketua)
        } else {
            activity.findViewById<BottomNavigationView>(R.id.bottom_navigation)
        }
        bottomNav?.visibility = View.VISIBLE
    }

    private fun performSearch() {
        val query = etSearch.text.toString().trim()
        
        if (query.isEmpty()) {
            Toast.makeText(context, "Masukkan kata kunci", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val results = BarangRepository.searchBarang(query)
                
                if (results.isEmpty()) {
                    rvResults.visibility = View.GONE
                    emptyState.visibility = View.GONE
                    noResultsState.visibility = View.VISIBLE
                } else {
                    rvResults.visibility = View.VISIBLE
                    emptyState.visibility = View.GONE
                    noResultsState.visibility = View.GONE

                    if (isKmMode) {
                        (adapter as? KmBarangAdapter)?.updateList(results)
                    } else {
                        (adapter as? BarangAdapter)?.updateList(results)
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showBarangDetail(barang: Barang) {
        val bottomSheet = BarangDetailBottomSheet.newInstance(barang, mode = if (isKmMode) "km" else "admin")
        bottomSheet.setOnEditClickListener { b -> editBarang(b) }
        bottomSheet.show(parentFragmentManager, "BarangDetailSheet")
    }

    private fun showFormPinjam(barang: Barang) {
        val formPinjam = FormPinjamFragment()
        formPinjam.setBarangData(barang)
        formPinjam.show(parentFragmentManager, "FormPinjamSheet")
    }

    private fun editBarang(barang: Barang) {
        if (!isKmMode) {
            val editFragment = EditBarangFragment(onBarangUpdated = { performSearch() })
            editFragment.setBarangData(barang)
            editFragment.show(parentFragmentManager, "EditBarangSheet")
        }
    }

    private fun showBarangOptionsMenu(barang: Barang, view: View) {
        val popup = PopupMenu(requireContext(), view)
        popup.menuInflater.inflate(R.menu.barang_options_menu, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_edit -> { editBarang(barang); true }
                R.id.menu_delete -> {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Hapus Barang")
                        .setMessage("Hapus ${barang.nama}?")
                        .setPositiveButton("Hapus") { _, _ ->
                            deleteBarang(barang)
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun deleteBarang(barang: Barang) {
        lifecycleScope.launch {
            try {
                val result = BarangRepository.deleteBarang(barang.id)
                if (result.isSuccess) {
                    Toast.makeText(context, "Berhasil hapus", Toast.LENGTH_SHORT).show()
                    performSearch()
                } else {
                    Toast.makeText(context, "Gagal hapus", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}