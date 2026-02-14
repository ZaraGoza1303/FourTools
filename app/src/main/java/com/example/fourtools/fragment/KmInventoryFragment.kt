package com.example.fourtools.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.KmBarangAdapter
import com.example.fourtools.model.Barang
import com.example.fourtools.util.DatabaseHelper

class KmInventoryFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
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

        dbHelper = DatabaseHelper(requireContext())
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
            onItemClick = { barang ->
                showBarangDetail(barang)
            },
            onBorrowClick = { barang ->
                // TODO: Implement borrow functionality
                Toast.makeText(context, "Pinjam ${barang.nama}", Toast.LENGTH_SHORT).show()
            }
        )
        rvBarang.layoutManager = LinearLayoutManager(context)
        rvBarang.adapter = adapter
    }

    private fun loadData(query: String = "") {
        var list = if (query.isEmpty()) {
            if (currentCategory != null) {
                dbHelper.getBarangByCategory(currentCategory!!)
            } else {
                dbHelper.getAllBarang()
            }
        } else {
            dbHelper.searchBarang(query)
        }

        // Filter by category if set
        if (currentCategory != null && query.isNotEmpty()) {
            list = list.filter { it.kategori.equals(currentCategory, ignoreCase = true) }
        }

        adapter.updateList(list)
        
        // Show/hide empty state
        if (list.isEmpty()) {
            rvBarang.visibility = View.GONE
            llEmptyState.visibility = View.VISIBLE
        } else {
            rvBarang.visibility = View.VISIBLE
            llEmptyState.visibility = View.GONE
        }
    }

    fun performSearch(query: String) {
        loadData(query)
    }

    private fun showBarangDetail(barang: Barang) {
        android.app.AlertDialog.Builder(context)
            .setTitle(barang.nama)
            .setMessage("""
                Kategori: ${barang.kategori}
                Lokasi: ${barang.lokasi}
                Tersedia: ${barang.jumlahTersedia}/${barang.jumlahTotal}
                Status: ${barang.status}
                
                Deskripsi:
                ${barang.deskripsi}
            """.trimIndent())
            .setPositiveButton("Tutup", null)
            .setNeutralButton("Pinjam") { _, _ ->
                // TODO: Implement borrow functionality
                Toast.makeText(context, "Fitur pinjam akan segera hadir", Toast.LENGTH_SHORT).show()
            }
            .create()
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}
