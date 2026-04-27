package com.example.fourtools

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.databinding.ActivityDashboardKetuaBinding
import com.example.fourtools.fragment.BarangDetailBottomSheet
import com.example.fourtools.fragment.KmHistoryFragment
import com.example.fourtools.fragment.KmInventoryFragment
import com.example.fourtools.fragment.KmRequestFragment
import com.example.fourtools.fragment.ProfileFragment
import com.example.fourtools.adapter.KmBarangAdapter
import com.example.fourtools.adapter.RequestSelectionAdapter
import com.example.fourtools.fragment.FormPinjamFragment
import com.example.fourtools.fragment.SearchFragment
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import com.example.fourtools.repository.TakeResult
import com.example.fourtools.util.DateTimeUtils
import com.example.fourtools.util.PreferenceHelper
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.journeyapps.barcodescanner.BarcodeCallback
import com.journeyapps.barcodescanner.BarcodeResult
import com.journeyapps.barcodescanner.DecoratedBarcodeView
import kotlinx.coroutines.launch

class KmActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardKetuaBinding
    private lateinit var recentItemsAdapter: KmBarangAdapter
    private var barcodeView: DecoratedBarcodeView? = null
    private var currentUserId: String = ""
    
    companion object {
        const val QR_TRIGGER = "FOURTOOLS-AMBIL"
    }
    
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showScanDialog()
        } else {
            Toast.makeText(this, "Camera permission diperlukan", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardKetuaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        loadStatistics()
        setupListeners()

        if (savedInstanceState == null) {
            showMainDashboard()
        }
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
        
        currentUserId = PreferenceHelper.getUser(this).id
        setupRecentItemsRecyclerView()
        setCategoryActive(null)
        
        binding.bottomNavigationKetua.menu.getItem(2).isEnabled = false
    }

    private fun setCategoryActive(activeCategory: String?) {
        val categoryMap = listOf(
            Pair(binding.categoryAll, "Semua"),
            Pair(binding.categoryElectronics, "Elektronik"),
            Pair(binding.categorySports, "Olahraga"),
            Pair(binding.categoryLab, "Lab")
        )

        categoryMap.forEach { (cardView, categoryName) ->
            val isActive = (categoryName == activeCategory) || (activeCategory == null && categoryName == "Semua")
            
            if (isActive) {
                cardView.setCardBackgroundColor(0xFF3B82F6.toInt())
            } else {
                cardView.setCardBackgroundColor(0xFFFFFFFF.toInt())
            }
            
            val textView = cardView.getChildAt(0) as? android.widget.TextView
            textView?.setTextColor(if (isActive) 0xFFFFFFFF.toInt() else 0xFF64748B.toInt())
        }
    }

    private fun openSearchFragment() {
        val searchFragment = SearchFragment.newInstance(isKmMode = true)
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_right)
            .replace(R.id.nav_host_fragment_ketua, searchFragment)
            .addToBackStack(null)
            .commit()
    }

    private fun setupRecentItemsRecyclerView() {
        recentItemsAdapter = KmBarangAdapter(
            barangList = listOf(),
            onItemClick = { barang ->
                val bottomSheet = BarangDetailBottomSheet.newInstance(barang)
                bottomSheet.show(supportFragmentManager, "BarangDetailSheet")
            },
            onBorrowClick = { barang ->
                val formFragment = FormPinjamFragment()
                formFragment.setBarangData(barang)
                formFragment.show(supportFragmentManager, "FormPinjamBottomSheet")
            }
        )
        binding.rvRecentItems.layoutManager = LinearLayoutManager(this)
        binding.rvRecentItems.adapter = recentItemsAdapter

        loadRecentItems()
    }

    private fun loadRecentItems() {
        val shimmerRecent = binding.root.findViewById<com.facebook.shimmer.ShimmerFrameLayout>(R.id.shimmer_recent_items)
        shimmerRecent?.visibility = View.VISIBLE
        shimmerRecent?.startShimmer()
        binding.rvRecentItems.visibility = View.GONE
        binding.emptyStateDashboard.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val allItems = BarangRepository.getAllBarang()
                val recentItems = allItems.take(10)

                shimmerRecent?.stopShimmer()
                shimmerRecent?.visibility = View.GONE

                recentItemsAdapter.updateList(recentItems)

                if (recentItems.isEmpty()) {
                    binding.rvRecentItems.visibility = View.GONE
                    binding.emptyStateDashboard.visibility = View.VISIBLE
                } else {
                    binding.rvRecentItems.visibility = View.VISIBLE
                    binding.emptyStateDashboard.visibility = View.GONE
                }
            } catch (e: Exception) {
                shimmerRecent?.stopShimmer()
                shimmerRecent?.visibility = View.GONE
                binding.rvRecentItems.visibility = View.VISIBLE
                Toast.makeText(this@KmActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadStatistics() {
        val shimmerStats = binding.root.findViewById<com.facebook.shimmer.ShimmerFrameLayout>(R.id.shimmer_stats_km)
        val layoutStats = binding.root.findViewById<android.widget.LinearLayout>(R.id.layout_stats_content)
        
        shimmerStats?.visibility = View.VISIBLE
        shimmerStats?.startShimmer()
        layoutStats?.visibility = View.GONE
        
        lifecycleScope.launch {
            try {
                val approvedRequests = PinjamRequestRepository.getApprovedRequestsCount()
                val pendingRequests = PinjamRequestRepository.getPendingRequestsCount()
                val totalBarang = BarangRepository.getAllBarang().size

                binding.tvActiveCount.text = approvedRequests.toString()
                binding.tvPendingCount.text = pendingRequests.toString()
                binding.tvTersediaCount.text = totalBarang.toString()
                
                shimmerStats?.stopShimmer()
                shimmerStats?.visibility = View.GONE
                layoutStats?.visibility = View.VISIBLE
            } catch (e: Exception) {
                shimmerStats?.stopShimmer()
                shimmerStats?.visibility = View.GONE
                layoutStats?.visibility = View.VISIBLE
                Toast.makeText(this@KmActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.etSearch.setOnClickListener { openSearchFragment() }
        binding.etSearch.setOnFocusChangeListener { _, hasFocus -> if (hasFocus) openSearchFragment() }
        
        binding.fabScan.setOnClickListener {
            showScanDialog()
        }

        binding.categoryAll.setOnClickListener {
            binding.etSearch.text?.clear()
            setCategoryActive(null)
            loadRecentItems()
        }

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

        binding.tvSeeAll.setOnClickListener {
            loadFragment(KmInventoryFragment.newInstance(null))
        }

        binding.bottomNavigationKetua.setOnNavigationItemSelectedListener { item ->
            try {
                when (item.itemId) {
                    R.id.nav_borrow -> {
                        val currentFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_ketua)
                        currentFragment?.let {
                            supportFragmentManager.beginTransaction()
                                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                                .remove(it)
                                .commit()
                        }
                        showMainDashboard()
                        true
                    }
                    R.id.nav_history -> { loadFragment(KmRequestFragment()); true }
                    R.id.nav_history_section -> { loadFragment(KmHistoryFragment()); true }
                    R.id.nav_profile -> { loadFragment(ProfileFragment()); true }
                    else -> false
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                false
            }
        }
    }

    private fun showMainDashboard() {
        binding.etSearch.text?.clear()
        loadStatistics()
        loadRecentItems()
    }

    private fun loadFragment(fragment: Fragment) {
        try {
            supportFragmentManager.beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.nav_host_fragment_ketua, fragment)
                .commitAllowingStateLoss()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun performSearch() {
        val query = binding.etSearch.text.toString().trim()

        if (query.isNotEmpty()) {
            lifecycleScope.launch {
                try {
                    val results = BarangRepository.searchBarang(query)
                    recentItemsAdapter.updateList(results)

                    if (results.isEmpty()) {
                        binding.rvRecentItems.visibility = View.GONE
                        binding.emptyStateDashboard.visibility = View.VISIBLE
                    } else {
                        binding.rvRecentItems.visibility = View.VISIBLE
                        binding.emptyStateDashboard.visibility = View.GONE
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@KmActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            loadRecentItems()
        }
    }

    private fun filterByCategory(kategori: String) {
        lifecycleScope.launch {
            try {
                val results = BarangRepository.getBarangByCategory(kategori)
                recentItemsAdapter.updateList(results)

                if (results.isEmpty()) {
                    Toast.makeText(this@KmActivity, "Tidak ada barang di kategori $kategori", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@KmActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showScanDialog() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            == PackageManager.PERMISSION_GRANTED) {
            startScanDialogWithScanner()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startScanDialogWithScanner() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_qr_scanner, null)
        barcodeView = dialogView.findViewById(R.id.barcode_view)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .create()

        startScanner(dialog) { scanned ->
            dialog.dismiss()
            handleQrScan(scanned)
        }

        dialog.setOnDismissListener {
            barcodeView?.pause()
        }

        dialog.show()
    }

    private fun startScanner(dialog: AlertDialog, onResult: (String) -> Unit) {
        if (barcodeView == null) return
        
        barcodeView?.resume()
        barcodeView?.decodeSingle(object : BarcodeCallback {
            override fun barcodeResult(result: BarcodeResult?) {
                result?.let {
                    onResult(it.text)
                    barcodeView?.pause()
                }
            }

            override fun possibleResultPoints(resultPoints: MutableList<com.google.zxing.ResultPoint>?) {}
        })
    }

    private fun handleQrScan(scanned: String) {
        if (scanned == QR_TRIGGER || scanned.startsWith("FOURTOOLS")) {
            lifecycleScope.launch {
                try {
                    val allBarang = BarangRepository.getAllBarang()
                    val gambarMap = allBarang.associate { it.id to (it.gambar ?: "") }
                    
                    val requests = PinjamRequestRepository.getPinjamRequestsByUserId(currentUserId)
                        .filter { 
                            it.status == "approved" && 
                            !it.tokenExpiresAt.isNullOrEmpty() && 
                            !DateTimeUtils.isExpired(it.tokenExpiresAt) 
                        }

                    if (requests.isEmpty()) {
                        Toast.makeText(this@KmActivity, "Tidak ada request yang siap diambil", Toast.LENGTH_LONG).show()
                        return@launch
                    }

                    showRequestSelectionDialog(requests, gambarMap)
                } catch (e: Exception) {
                    Toast.makeText(this@KmActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            Toast.makeText(this, "QR tidak valid", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showRequestSelectionDialog(requests: List<PinjamRequest>, gambarMap: Map<String, String>) {
        val bottomSheetView = layoutInflater.inflate(R.layout.bottom_sheet_request_selection, null)
        val rvSelection = bottomSheetView.findViewById<RecyclerView>(R.id.rv_request_selection)
        
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(bottomSheetView)
        
        val adapter = RequestSelectionAdapter(requests, gambarMap) { request ->
            dialog.dismiss()
            showAmbilConfirmation(request)
        }
        
        rvSelection.layoutManager = LinearLayoutManager(this)
        rvSelection.adapter = adapter
        
        dialog.show()
    }

    private fun showAmbilConfirmation(request: PinjamRequest) {
        if (DateTimeUtils.isExpired(request.tokenExpiresAt)) {
            Toast.makeText(this, "Token sudah expired, silakan hubungi admin", Toast.LENGTH_LONG).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Pengambilan")
            .setMessage("Barang: ${request.barangNama}\nJumlah: ${request.jumlah} Unit\n\nApakah Anda yakin ingin mengambil barang ini?")
            .setPositiveButton("Ya, Ambil") { _, _ ->
                prosesAmbil(request)
            }
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .show()
    }

    private fun prosesAmbil(request: PinjamRequest) {
        lifecycleScope.launch {
            try {
                val result = PinjamRequestRepository.validateAndTake(request.id, currentUserId)
                
                when (result) {
                    is TakeResult.Success -> {
                        Toast.makeText(this@KmActivity, "Berhasil diambil!", Toast.LENGTH_SHORT).show()
                        loadStatistics()
                    }
                    is TakeResult.Error -> {
                        Toast.makeText(this@KmActivity, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@KmActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadStatistics()
        loadRecentItems()
    }
}
