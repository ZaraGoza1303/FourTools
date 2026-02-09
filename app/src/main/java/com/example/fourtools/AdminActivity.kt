package com.example.fourtools

import androidx.fragment.app.Fragment
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fourtools.adapter.BarangAdapter
import com.example.fourtools.databinding.ActivityDashboardAdminBinding
import com.example.fourtools.fragment.ProfileFragment
import com.example.fourtools.fragment.RequestFragment
import com.example.fourtools.fragment.InventoryFragment
import com.example.fourtools.fragment.CategoryFragment
import com.example.fourtools.model.Barang
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.util.DatabaseHelper

class AdminActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardAdminBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var barangAdapter: BarangAdapter
    private var currentFilter: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        // Setup RecyclerView dan Adapter
        setupRecyclerView()

        // Setup UI lainnya
        setupUI()
        loadStatistics()
        loadRecentBarang()
        setupListeners()
    }

    private fun setupRecyclerView() {
        barangAdapter = BarangAdapter(
            onItemClick = { barang ->
                showBarangDetail(barang)
            },
            onMoreClick = { barang, view ->
                showBarangOptionsMenu(barang, view)
            }
        )

        binding.rvBarang.adapter = barangAdapter
        binding.rvBarang.layoutManager = LinearLayoutManager(this)
    }

    private fun setupUI() {
        window.statusBarColor = getColor(R.color.primary)
    }

    private fun loadStatistics() {
        val totalBarang = dbHelper.getTotalBarangCount()
        val pendingRequests = dbHelper.getPendingRequestsCount()
        val approvedRequests = dbHelper.getApprovedRequestsCount()

        binding.tvTotalItems.text = totalBarang.toString()
        binding.tvPendingRequests.text = pendingRequests.toString()
        binding.tvApproved.text = approvedRequests.toString()
    }

    private fun loadRecentBarang() {
        val recentBarang = dbHelper.getAllBarang().take(10)
        barangAdapter.updateList(recentBarang)
    }

    private fun setupListeners() {
        // Search functionality
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }

        //Real Time Sarch
        binding.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                performSearch() // Langsung cari setiap ada perubahan huruf
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Filter button
        binding.btnFilter.setOnClickListener {
            showFilterMenu()
        }

        // Categories
        binding.categoryElectronics.setOnClickListener {
            filterByCategory("Elektronik")
        }

        binding.categorySports.setOnClickListener {
            filterByCategory("Olahraga")
        }

        binding.categoryLab.setOnClickListener {
            filterByCategory("Lab")
        }

        // See All buttons
        binding.tvSeeAllCategories.setOnClickListener {
            loadFragment(CategoryFragment())
        }

        binding.tvSeeAllItems.setOnClickListener {
            loadFragment(InventoryFragment())
        }

        // Bottom Navigation
        binding.bottomNavigation.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val currentFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
                    if (currentFragment != null) {
                        supportFragmentManager.beginTransaction()
                            .remove(currentFragment)
                            .commit()
                    }
                    refreshDashboard()
                    true
                }
                R.id.nav_inventory -> {
                    loadFragment(InventoryFragment())
                    true
                }
                R.id.nav_requests -> {
                    loadFragment(RequestFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }

        binding.bottomNavigation.selectedItemId = R.id.nav_home

        // Notification button
        binding.btnNotification.setOnClickListener {
            showNotifications()
        }

        // FAB for adding new item
        binding.fabAdd.setOnClickListener {
            addNewBarang()
        }
    }

    private fun loadFragment(fragment: Fragment){
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.fade_in,
                android.R.anim.fade_out
            )
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }

    private fun performSearch() {
        val query = binding.etSearch.text.toString().trim()
        if (query.isNotEmpty()) {
            val results = dbHelper.searchBarang(query)
            barangAdapter.updateList(results)

            if (results.isEmpty()) {
                Toast.makeText(this, "Barang tidak ditemukan", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Ditemukan ${results.size} barang", Toast.LENGTH_SHORT).show()
            }
        } else {
            currentFilter = null
            loadRecentBarang()
        }
    }

    private fun showFilterMenu() {
        val popup = PopupMenu(this, binding.btnFilter)
        popup.menuInflater.inflate(R.menu.filter_menu, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.filter_all -> {
                    currentFilter = null
                    loadRecentBarang()
                    true
                }
                R.id.filter_available -> {
                    // Filter barang tersedia
                    val availableBarang = dbHelper.getAllBarang()
                        .filter { it.jumlahTersedia > 0 }
                    barangAdapter.updateList(availableBarang)
                    Toast.makeText(this, "Barang tersedia: ${availableBarang.size}", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.filter_electronics -> {
                    filterByCategory("Elektronik")
                    true
                }
                R.id.filter_sports -> {
                    filterByCategory("Olahraga")
                    true
                }
                R.id.filter_lab -> {
                    filterByCategory("Lab")
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun filterByCategory(kategori: String) {
        currentFilter = kategori
        val barangList = dbHelper.getBarangByCategory(kategori)
        barangAdapter.updateList(barangList)
        Toast.makeText(this, "Ditemukan ${barangList.size} barang dalam kategori $kategori", Toast.LENGTH_SHORT).show()
    }

    private fun showBarangDetail(barang: Barang) {
        android.app.AlertDialog.Builder(this)
            .setTitle(barang.nama)
            .setMessage("""
                Lokasi: ${barang.lokasi}
                Kategori: ${barang.kategori}
                Tersedia: ${barang.jumlahTersedia}/${barang.jumlahTotal}
                Status: ${barang.status}
                
                Deskripsi:
                ${barang.deskripsi}
            """.trimIndent())
            .setPositiveButton("Tutup", null)
            .setNeutralButton("Edit") { _, _ ->
                editBarang(barang)
            }
            .create()
            .show()
    }

    private fun showBarangOptionsMenu(barang: Barang, view: View) {
        val popup = PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.barang_options_menu, popup.menu)

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_edit -> {
                    editBarang(barang)
                    true
                }
                R.id.menu_delete -> {
                    // Implement delete functionality
                    Toast.makeText(this, "Fitur hapus belum diimplementasi", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.menu_view_requests -> {
                    // View requests for this item
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun editBarang(barang: Barang) {
        Toast.makeText(this, "Edit barang: ${barang.nama}", Toast.LENGTH_SHORT).show()
    }

    private fun addNewBarang() {
        // Show dialog to add new barang
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_barang, null)
        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("Tambah Barang Baru")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                saveNewBarang(dialogView)
            }
            .setNegativeButton("Batal", null)
            .create()
        dialog.show()
    }

    private fun saveNewBarang(dialogView: View) {
        try {
            val nama = dialogView.findViewById<android.widget.EditText>(R.id.et_nama).text.toString()
            val lokasi = dialogView.findViewById<android.widget.EditText>(R.id.et_lokasi).text.toString()
            val jumlahTotal = dialogView.findViewById<android.widget.EditText>(R.id.et_jumlah_total).text.toString().toInt()
            val kategori = dialogView.findViewById<android.widget.Spinner>(R.id.spinner_kategori).selectedItem.toString()
            val deskripsi = dialogView.findViewById<android.widget.EditText>(R.id.et_deskripsi).text.toString()

            val barang = Barang(
                nama = nama,
                lokasi = lokasi,
                jumlahTotal = jumlahTotal,
                jumlahTersedia = jumlahTotal,
                status = "tersedia",
                kategori = kategori,
                deskripsi = deskripsi
            )

            dbHelper.insertBarang(barang)
            Toast.makeText(this, "Barang berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            refreshDashboard()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal menambahkan barang", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showNotifications() {
        val pendingRequests = dbHelper.getPinjamRequestsByStatus("pending")
        if (pendingRequests.isEmpty()) {
            Toast.makeText(this, "Tidak ada notifikasi", Toast.LENGTH_SHORT).show()
        } else {
            showPendingRequestsDialog(pendingRequests)
        }
    }

    private fun showPendingRequestsDialog(requests: List<PinjamRequest>) {
        val items = requests.map { "${it.barangNama} oleh ${it.username}" }.toTypedArray()

        android.app.AlertDialog.Builder(this)
            .setTitle("Permintaan Pending (${requests.size})")
            .setItems(items) { _, which ->
                showRequestDetail(requests[which])
            }
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showRequestDetail(request: PinjamRequest) {
        // Implement request detail dialog with approve/reject options
        android.app.AlertDialog.Builder(this)
            .setTitle("Detail Permintaan")
            .setMessage("""
                Barang: ${request.barangNama}
                Peminjam: ${request.username}
                Jurusan: ${request.jurusanPeminjam}
                Jumlah: ${request.jumlah}
                Tanggal Pinjam: ${request.tanggalPinjam}
                Tanggal Kembali: ${request.tanggalKembali}
                Status: ${request.status}
                Alasan: ${request.alasan}
            """.trimIndent())
            .setPositiveButton("Tutup", null)
            .setNeutralButton("Setujui") { _, _ ->
                updateRequestStatus(request.id, "approved")
            }
            .setNegativeButton("Tolak") { _, _ ->
                updateRequestStatus(request.id, "rejected")
            }
            .create()
            .show()
    }

    private fun updateRequestStatus(requestId: Int, status: String) {
        if (dbHelper.updateRequestStatus(requestId, status)) {
            Toast.makeText(this, "Permintaan berhasil di$status", Toast.LENGTH_SHORT).show()
            refreshDashboard()
        } else {
            Toast.makeText(this, "Gagal mengupdate status", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshDashboard() {
        loadStatistics()
        loadRecentBarang()
        binding.etSearch.text?.clear()
        currentFilter = null
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }
}