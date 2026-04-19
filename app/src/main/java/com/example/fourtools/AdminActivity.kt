package com.example.fourtools

import androidx.fragment.app.Fragment
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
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
import com.example.fourtools.util.DatabaseHelper
import com.example.fourtools.util.ImageHelper
import com.example.fourtools.fragment.BarangDetailBottomSheet

class AdminActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardAdminBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var barangAdapter: BarangAdapter
    private var currentFilter: String? = null

    // Untuk edit gambar
    private var editingBarang: Barang? = null
    private var tempImageUri: Uri? = null

    private val editImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            tempImageUri = it
            // Update preview jika dialog masih terbuka
        }
    }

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
            },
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
        val totalBarang = dbHelper.getTotalBarangCount()
        val pendingRequests = dbHelper.getPendingRequestsCount()
        val approvedRequests = dbHelper.getApprovedRequestsCount()

        binding.tvTotalItems.text = totalBarang.toString()
        binding.tvPendingRequests.text = pendingRequests.toString()
        binding.tvApproved.text = approvedRequests.toString()
    }

    private fun loadRecentBarang() {
        val recentBarang = dbHelper.getAllBarang().take(5)
        barangAdapter.updateList(recentBarang)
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
        // Search - click to open SearchFragment
        binding.etSearch.setOnClickListener {
            loadSearchFragment()
        }
        
        // Also open on focus (more responsive)
        binding.etSearch.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) loadSearchFragment()
        }

        // Filter button
        binding.btnFilter.setOnClickListener {
            showFilterMenu()
        }

        // Categories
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

        binding.tvSeeAllItems.setOnClickListener {
            loadFragment(InventoryFragment())
        }

        // Bottom Navigation
        binding.bottomNavigation.setOnNavigationItemSelectedListener { item ->
            updateFabVisibility(item.itemId)

            when (item.itemId) {
                R.id.nav_home -> {
                    val currentFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment)
                    if (currentFragment != null) {
                        supportFragmentManager.beginTransaction()
                            .setCustomAnimations(
                                android.R.anim.fade_in,
                                android.R.anim.fade_out
                            )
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
                R.id.nav_stats -> {
                    loadFragment(AdminStatsFragment())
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

    private fun loadFragmentWithAnim(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_right)
            .replace(R.id.nav_host_fragment, fragment)
            .addToBackStack(null)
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

    private fun performSearch() {
        val query = binding.etSearch.text.toString().trim()
        if (query.isNotEmpty()) {
            val results = dbHelper.searchBarang(query)
            barangAdapter.updateList(results)

            if (results.isEmpty()) {
                Toast.makeText(this, "Barang tidak ditemukan", Toast.LENGTH_SHORT).show()
            }
        } else {
            currentFilter = null
            loadRecentBarang()
        }
    }

    private fun updateFabVisibility(itemId: Int) {
        if (itemId == R.id.nav_inventory) {
            binding.fabAdd.show()
        } else {
            binding.fabAdd.hide()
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
        val bottomSheet = BarangDetailBottomSheet.newInstance(barang, mode = "admin")
        bottomSheet.setOnEditClickListener { b -> editBarang(b) }
        bottomSheet.show(supportFragmentManager, "BarangDetailSheet")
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
                    android.app.AlertDialog.Builder(this)
                        .setTitle("Hapus Barang")
                        .setMessage("Apakah Anda yakin ingin menghapus ${barang.nama}?")
                        .setPositiveButton("Hapus") { _, _ ->
                            // Hapus gambar jika ada
                            barang.gambar?.let { ImageHelper.deleteImageFromInternalStorage(this, it) }

                            val result = dbHelper.deleteBarang(barang.id)
                            if (result) {
                                Toast.makeText(this, "Berhasil hapus barang", Toast.LENGTH_SHORT).show()
                                refreshDashboard()
                            }
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                    true
                }
                R.id.menu_view_requests -> {
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun editBarang(barang: Barang) {
        val editFragment = EditBarangFragment(onBarangUpdated = {
            refreshDashboard()
        })

        editFragment.setBarangData(barang)
        editFragment.show(supportFragmentManager, "EditBarangSheet")
    }

    private fun addNewBarang() {
        val addBarangSheet = AddBarangFragment(onBarangAdded = {
            refreshDashboard()
        })

        addBarangSheet.show(supportFragmentManager, "AddBarangSheetTag")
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
        val lokasiAmbil = dbHelper.getBarangLokasi(request.barangId)
        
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
                appendLine("Lokasi Ambil: $lokasiAmbil")
                if (request.penanggungJawab.isNotEmpty()) {
                    appendLine("Penanggung Jawab: ${request.penanggungJawab}")
                }
                if (request.statusDiambil == "sudah_ambil" && request.tanggalDiambil.isNotEmpty()) {
                    appendLine("Tanggal Diambil: ${request.tanggalDiambil}")
                }
            }
        }

        val dialog = android.app.AlertDialog.Builder(this)
            .setTitle("Detail Permintaan")
            .setMessage(detailMessage)
            .setPositiveButton("Tutup", null)

        if (request.status == "pending") {
            dialog.setNeutralButton("Setuju") { _, _ ->
                showApproveDialog(request)
            }
            dialog.setNegativeButton("Tolak") { _, _ ->
                updateRequestStatus(request.id, "rejected")
            }
        } else if (request.status == "taken") {
            dialog.setNeutralButton("Konfirmasi Kembali") { _, _ ->
                updateRequestStatus(request.id, "returned")
            }
            dialog.setNegativeButton("Lihat QR") { _, _ ->
                showQrDialog(request)
            }
        }

        dialog.create().show()
    }

    private fun showApproveDialog(request: PinjamRequest) {
        val editText = android.widget.EditText(this).apply {
            hint = "Nama guru penanggung jawab"
            setPadding(48, 32, 48, 32)
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("Setuju & Tambah Penanggung Jawab")
            .setMessage("Masukkan nama guru yang bertanggung jawab untuk pengambilan barang ini:")
            .setView(editText)
            .setPositiveButton("Setuju") { _, _ ->
                val guru = editText.text.toString().trim()
                if (guru.isNotEmpty()) {
                    val success = dbHelper.approveRequestWithGuru(request.id, guru)
                    if (success) {
                        Toast.makeText(this, "Permintaan disetujui dengan penanggung jawab: $guru", Toast.LENGTH_SHORT).show()
                        refreshDashboard()
                    } else {
                        Toast.makeText(this, "Gagal memproses permintaan", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "Nama guru tidak boleh kosong", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showQrDialog(request: PinjamRequest) {
        val qrContent = "FOURTOOLS-${request.id}"
        
        val dialogView = layoutInflater.inflate(R.layout.dialog_qr_display, null)
        val imageView = dialogView.findViewById<android.widget.ImageView>(R.id.iv_qr_code)
        
        try {
            val qrBitmap = generateQrCode(qrContent)
            imageView.setImageBitmap(qrBitmap)
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal generate QR: ${e.message}", Toast.LENGTH_SHORT).show()
            return
        }

        android.app.AlertDialog.Builder(this)
            .setTitle("QR Code Pengambilan")
            .setMessage("Scan QR ini untuk mengambil barang:\n${request.barangNama}")
            .setView(dialogView)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun generateQrCode(content: String): android.graphics.Bitmap? {
        return try {
            val writer = com.google.zxing.qrcode.QRCodeWriter()
            val bitMatrix = writer.encode(content, com.google.zxing.BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
            
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                }
            }
            bitmap
        } catch (e: Exception) {
            null
        }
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
        setCategoryActive(null)
        binding.etSearch.text?.clear()
        currentFilter = null
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }
}