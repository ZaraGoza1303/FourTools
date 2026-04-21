package com.example.fourtools

import androidx.fragment.app.Fragment
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fourtools.adapter.BarangAdapter
import com.example.fourtools.databinding.ActivityDashboardAdminBinding
import com.example.fourtools.fragment.ProfileFragment
import com.example.fourtools.fragment.AdminStatsFragment
import com.example.fourtools.fragment.AddBarangFragment
import com.example.fourtools.fragment.EditBarangFragment
import com.example.fourtools.fragment.InventoryFragment
import com.example.fourtools.fragment.CategoryFragment
import com.example.fourtools.fragment.SearchFragment
import com.example.fourtools.model.Barang
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import com.example.fourtools.util.ImageHelper
import com.example.fourtools.supabase.SupabaseImageManager
import com.example.fourtools.fragment.BarangDetailBottomSheet
import kotlinx.coroutines.launch

class AdminActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardAdminBinding
    private lateinit var barangAdapter: BarangAdapter
    private var currentFilter: String? = null
    private var editingBarang: Barang? = null
    private var tempImageUri: Uri? = null

    private val editImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { tempImageUri = it }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupUI()
        loadStatistics()
        loadRecentBarang()
        setupListeners()
    }

    private fun setupRecyclerView() {
        barangAdapter = BarangAdapter(
            onItemClick = { barang -> showBarangDetail(barang) },
            onMoreClick = { barang, view -> showBarangOptionsMenu(barang, view) },
        )
        binding.rvBarang.adapter = barangAdapter
        binding.rvBarang.layoutManager = LinearLayoutManager(this)
    }

    @Suppress("DEPRECATION")
    private fun setupUI() {
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )
    }

    private fun loadStatistics() {
        lifecycleScope.launch {
            try {
                val totalBarang = BarangRepository.getTotalBarangCount()
                val pendingRequests = PinjamRequestRepository.getPendingRequestsCount()
                val approvedRequests = PinjamRequestRepository.getApprovedRequestsCount()

                binding.tvTotalItems.text = totalBarang.toString()
                binding.tvPendingRequests.text = pendingRequests.toString()
                binding.tvApproved.text = approvedRequests.toString()
            } catch (e: Exception) {
                Toast.makeText(this@AdminActivity, "Error loading stats: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadRecentBarang() {
        lifecycleScope.launch {
            try {
                val recentBarang = BarangRepository.getAllBarang().take(5)
                barangAdapter.updateList(recentBarang)
            } catch (e: Exception) {
                Toast.makeText(this@AdminActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setCategoryActive(activeCategory: String?) {
        val categories = listOf(
            Pair(binding.categoryElectronics, binding.labelElectronics),
            Pair(binding.categorySports, binding.labelSports),
            Pair(binding.categoryLab, binding.labelLab)
        )
        val categoryNames = listOf("Elektronik", "Olahraga", "Lab")

        categories.forEachIndexed { index, (pill, label) ->
            val isActive = categoryNames[index] == activeCategory
            pill.isSelected = isActive
            label.setTextColor(
                if (isActive) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#334155")
            )
        }
    }

    private fun setupListeners() {
        binding.etSearch.setOnClickListener { loadSearchFragment() }
        binding.etSearch.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) loadSearchFragment() }
        binding.btnFilter.setOnClickListener { showFilterMenu() }

        binding.categoryElectronics.setOnClickListener {
            setCategoryActive("Elektronik")
            filterByCategory("Elektronik")
        }
        binding.categorySports.setOnClickListener {
            setCategoryActive("Olahraga")
            filterByCategory("Olahraga")
        }
        binding.categoryLab.setOnClickListener {
            setCategoryActive("Lab")
            filterByCategory("Lab")
        }

        binding.tvSeeAllItems.setOnClickListener { loadFragment(InventoryFragment()) }

        binding.bottomNavigation.setOnNavigationItemSelectedListener { item ->
            updateFabVisibility(item.itemId)
            when (item.itemId) {
                R.id.nav_home -> {
                    val currentFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
                    currentFragment?.let {
                        supportFragmentManager.beginTransaction()
                            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                            .remove(it)
                            .commit()
                    }
                    refreshDashboard()
                    true
                }
                R.id.nav_inventory -> { loadFragment(InventoryFragment()); true }
                R.id.nav_stats -> { loadFragment(AdminStatsFragment()); true }
                R.id.nav_profile -> { loadFragment(ProfileFragment()); true }
                else -> false
            }
        }
        binding.bottomNavigation.selectedItemId = R.id.nav_home
        binding.btnNotification.setOnClickListener { showNotifications() }
        binding.fabAdd.setOnClickListener { addNewBarang() }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
            .replace(R.id.nav_host_fragment, fragment)
            .commit()
    }

    private fun loadSearchFragment() {
        val searchFragment = SearchFragment()
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_right)
            .replace(R.id.nav_host_fragment, searchFragment)
            .addToBackStack(null)
            .commit()
    }

    private fun showFilterMenu() {
        val popup = PopupMenu(this, binding.btnFilter)
        popup.menuInflater.inflate(R.menu.filter_menu, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.filter_all -> { currentFilter = null; loadRecentBarang(); true }
                R.id.filter_available -> {
                    lifecycleScope.launch {
                        val availableBarang = BarangRepository.getAllBarang().filter { it.jumlahTersedia > 0 }
                        barangAdapter.updateList(availableBarang)
                    }
                    true
                }
                R.id.filter_electronics -> { filterByCategory("Elektronik"); true }
                R.id.filter_sports -> { filterByCategory("Olahraga"); true }
                R.id.filter_lab -> { filterByCategory("Lab"); true }
                else -> false
            }
        }
        popup.show()
    }

    private fun updateFabVisibility(itemId: Int) {
        if (itemId == R.id.nav_inventory) {
            binding.fabAdd.show()
        } else {
            binding.fabAdd.hide()
        }
    }

    private fun filterByCategory(kategori: String) {
        currentFilter = kategori
        lifecycleScope.launch {
            val barangList = BarangRepository.getBarangByCategory(kategori)
            barangAdapter.updateList(barangList)
            Toast.makeText(this@AdminActivity, "Ditemukan ${barangList.size} barang", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showBarangDetail(barang: Barang) {
        val bottomSheet = BarangDetailBottomSheet.newInstance(barang, mode = "admin")
        bottomSheet.setOnEditClickListener { b -> editBarang(b) }
        bottomSheet.show(supportFragmentManager, "BarangDetailSheet")
    }

    private fun showBarangOptionsMenu(barang: Barang, view: View) {
        val popup = PopupMenu(this, view)
        popup.menuInflater.inflate(R.menu.barang_options_menu, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.menu_edit -> { editBarang(barang); true }
                R.id.menu_delete -> {
                    android.app.AlertDialog.Builder(this)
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
                barang.gambar?.let { SupabaseImageManager.deleteImage(it) }
                val result = BarangRepository.deleteBarang(barang.id)
                if (result.isSuccess) {
                    Toast.makeText(this@AdminActivity, "Berhasil hapus", Toast.LENGTH_SHORT).show()
                    refreshDashboard()
                } else {
                    Toast.makeText(this@AdminActivity, "Gagal hapus", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AdminActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun editBarang(barang: Barang) {
        val editFragment = EditBarangFragment(onBarangUpdated = { refreshDashboard() })
        editFragment.setBarangData(barang)
        editFragment.show(supportFragmentManager, "EditBarangSheet")
    }

    private fun addNewBarang() {
        val addBarangSheet = AddBarangFragment(onBarangAdded = { refreshDashboard() })
        addBarangSheet.show(supportFragmentManager, "AddBarangSheetTag")
    }

    private fun showNotifications() {
        lifecycleScope.launch {
            val pendingRequests = PinjamRequestRepository.getPinjamRequestsByStatus("pending")
            if (pendingRequests.isEmpty()) {
                Toast.makeText(this@AdminActivity, "Tidak ada notifikasi", Toast.LENGTH_SHORT).show()
            } else {
                showPendingRequestsDialog(pendingRequests)
            }
        }
    }

    private fun showPendingRequestsDialog(requests: List<PinjamRequest>) {
        val items = requests.map { "${it.barangNama} oleh ${it.username}" }.toTypedArray()
        android.app.AlertDialog.Builder(this)
            .setTitle("Permintaan Pending (${requests.size})")
            .setItems(items) { _, which -> showRequestDetail(requests[which]) }
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showRequestDetail(request: PinjamRequest) {
        lifecycleScope.launch {
            val detailMessage = buildString {
                appendLine("Barang: ${request.barangNama}")
                appendLine("Peminjam: ${request.username}")
                appendLine("Jurusan: ${request.jurisdictionPeminjam}")
                appendLine("Jumlah: ${request.jumlah}")
                appendLine("Tanggal Pinjam: ${request.tanggalPinjam}")
                appendLine("Tanggal Kembali: ${request.tanggalKembali}")
                appendLine("Status: ${request.status}")
                appendLine("Alasan: ${request.alasan}")
                
                if (request.status == "approved" || request.status == "taken" || request.status == "returned") {
                    appendLine("")
                    appendLine("=== Info Pengambilan ===")
                    appendLine("Penanggung Jawab: ${request.penanggungJawab}")
                    if (request.statusDiambil == "sudah_ambil") {
                        appendLine("Tanggal Diambil: ${request.tanggalDiambil}")
                    }
                }
            }

            val dialog = android.app.AlertDialog.Builder(this@AdminActivity)
                .setTitle("Detail Permintaan")
                .setMessage(detailMessage)
                .setPositiveButton("Tutup", null)

            if (request.status == "pending") {
                dialog.setNeutralButton("Setuju") { _, _ -> showApproveDialog(request) }
                dialog.setNegativeButton("Tolak") { _, _ -> updateRequestStatus(request.id, "rejected") }
            } else if (request.status == "taken") {
                dialog.setNeutralButton("Konfirmasi Kembali") { _, _ -> updateRequestStatus(request.id, "returned") }
            }

            dialog.create().show()
        }
    }

    private fun showApproveDialog(request: PinjamRequest) {
        val editText = android.widget.EditText(this).apply {
            hint = "Nama guru penanggung jawab"
            setPadding(48, 32, 48, 32)
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Setuju & Tambah Penanggung Jawab")
            .setMessage("Masukkan nama guru:")
            .setView(editText)
            .setPositiveButton("Setuju") { _, _ ->
                val guru = editText.text.toString().trim()
                if (guru.isNotEmpty()) {
                    approveRequest(request.id, guru)
                } else {
                    Toast.makeText(this, "Nama guru tidak boleh kosong", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun approveRequest(requestId: String, guru: String) {
        lifecycleScope.launch {
            val result = PinjamRequestRepository.approveRequestWithGuru(requestId, guru)
            if (result.isSuccess) {
                Toast.makeText(this@AdminActivity, "Disetujui: $guru", Toast.LENGTH_SHORT).show()
                refreshDashboard()
            } else {
                Toast.makeText(this@AdminActivity, "Gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateRequestStatus(requestId: String, status: String) {
        lifecycleScope.launch {
            val result = PinjamRequestRepository.updateRequestStatus(requestId, status)
            if (result.isSuccess) {
                Toast.makeText(this@AdminActivity, "Status diupdate", Toast.LENGTH_SHORT).show()
                refreshDashboard()
            } else {
                Toast.makeText(this@AdminActivity, "Gagal update", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun refreshDashboard() {
        loadStatistics()
        loadRecentBarang()
        setCategoryActive(null)
        binding.etSearch.text?.clear()
        currentFilter = null
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }
}