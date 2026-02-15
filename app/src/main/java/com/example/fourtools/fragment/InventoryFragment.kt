package com.example.fourtools.fragment
//fragment InventoryFragment.kt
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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.AdminBarangAdapter
import com.example.fourtools.model.Barang
import com.example.fourtools.util.DatabaseHelper
import com.example.fourtools.util.ImageHelper
import com.google.android.material.floatingactionbutton.FloatingActionButton

class InventoryFragment : Fragment() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvBarang: RecyclerView
    private lateinit var adapter: AdminBarangAdapter
    private lateinit var etSearch: EditText
    private lateinit var fabAdd: FloatingActionButton

    // UI Filter Chips
    private lateinit var chipAll: TextView
    private lateinit var chipElektronik: TextView
    private lateinit var chipLab: TextView

    private var currentFilterCategory: String? = null // null artinya semua kategori

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_inventory, container, false)

        dbHelper = DatabaseHelper(requireContext())
        initViews(view)
        setupRecyclerView()
        setupListeners()
        loadData()

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val category = arguments?.getString("category_name")

        if (category != null) {
            val data = dbHelper.getBarangByCategory(category)
            adapter.updateList(data)
        } else {
            val data = dbHelper.getAllBarang()
            adapter.updateList(data)
        }
    }

    private fun initViews(view: View) {
        rvBarang = view.findViewById(R.id.rv_barang)
        etSearch = view.findViewById(R.id.et_search_barang)
        fabAdd = view.findViewById(R.id.fab_add_barang)

        chipAll = view.findViewById(R.id.chip_all)
        chipElektronik = view.findViewById(R.id.chip_elektronik)
        chipLab = view.findViewById(R.id.chip_lab)
    }

    private fun setupRecyclerView() {
        adapter = AdminBarangAdapter(
            barangList = listOf(),
            onItemClick = { barang ->
                // Tampilkan detail (bisa dialog atau pindah fragment)
                showDetailDialog(barang)
            },
            onOptionClick = { barang, view ->
                showPopupMenu(barang, view)
            }
        )
        rvBarang.layoutManager = LinearLayoutManager(context)
        rvBarang.adapter = adapter
    }

    private fun setupListeners() {
        // Search Listener
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                loadData(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // FAB Add
        fabAdd.setOnClickListener {
            val addSheet = AddBarangFragment(onBarangAdded = {
                loadData()
            })
            addSheet.show(childFragmentManager, "AddBarangSheet")
        }

        // Filter Listeners
        chipAll.setOnClickListener { setFilter(null) }
        chipElektronik.setOnClickListener { setFilter("Elektronik") }
        chipLab.setOnClickListener { setFilter("Lab") }
    }

    private fun setFilter(category: String?) {
        currentFilterCategory = category
        // Update UI Chip warnanya (Logic sederhana, bisa diperbagus)
        loadData(etSearch.text.toString())
    }

    private fun loadData(query: String = "") {
        var list = if (query.isEmpty()) {
            dbHelper.getAllBarang()
        } else {
            dbHelper.searchBarang(query)
        }

        // Apply Category Filter
        if (currentFilterCategory != null) {
            list = list.filter { it.kategori.equals(currentFilterCategory, ignoreCase = true) }
        }

        adapter.updateList(list)
    }

    private fun showPopupMenu(barang: Barang, view: View) {
        val popup = PopupMenu(context, view)
        popup.menuInflater.inflate(R.menu.barang_options_menu, popup.menu) // Pastikan punya menu ini
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_edit -> {
                    editBarang(barang)
                    true
                }
                R.id.menu_delete -> {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Hapus Barang")
                        .setMessage("Apakah Anda yakin ingin menghapus ${barang.nama}?")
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

    private fun editBarang(barang: Barang) {
        val editFragment = EditBarangFragment(onBarangUpdated = {
            loadData()
        })

        editFragment.setBarangData(barang)
        editFragment.show(parentFragmentManager, "EditBarangSheet")
    }

    private fun deleteBarang(barang: Barang) {
        // Hapus gambar jika ada
        barang.gambar?.let { ImageHelper.deleteImageFromInternalStorage(requireContext(), it) }

        val result = dbHelper.deleteBarang(barang.id)
        if (result) {
            Toast.makeText(requireContext(), "Berhasil hapus barang", Toast.LENGTH_SHORT).show()
            loadData()
        }
    }

    private fun showDetailDialog(barang: Barang) {
        AlertDialog.Builder(context)
            .setTitle(barang.nama)
            .setMessage("Stok: ${barang.jumlahTersedia}/${barang.jumlahTotal}\nLokasi: ${barang.lokasi}\nDeskripsi: ${barang.deskripsi}")
            .setPositiveButton("Tutup", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}