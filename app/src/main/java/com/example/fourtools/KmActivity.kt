package com.example.fourtools

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fourtools.databinding.ActivityDashboardKetuaBinding
import com.example.fourtools.fragment.BarangDetailBottomSheet
import com.example.fourtools.fragment.KmHistoryFragment
import com.example.fourtools.fragment.KmInventoryFragment
import com.example.fourtools.fragment.KmRequestFragment
import com.example.fourtools.fragment.ProfileFragment
import com.example.fourtools.adapter.KmBarangAdapter
import com.example.fourtools.fragment.FormPinjamFragment
import com.example.fourtools.fragment.SearchFragment
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import kotlinx.coroutines.launch

class KmActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardKetuaBinding
    private lateinit var recentItemsAdapter: KmBarangAdapter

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
        
        setupRecentItemsRecyclerView()
        setCategoryActive(null)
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

    override fun onResume() {
        super.onResume()
        loadStatistics()
        loadRecentItems()
    }
}