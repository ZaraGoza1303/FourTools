package com.example.fourtools

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fourtools.databinding.ActivityDashboardKetuaBinding
import com.example.fourtools.fragment.KmInventoryFragment
import com.example.fourtools.fragment.KmRequestFragment
import com.example.fourtools.fragment.ProfileFragment
import com.example.fourtools.adapter.KmBarangAdapter
import com.example.fourtools.util.DatabaseHelper

class KmActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDashboardKetuaBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recentItemsAdapter: KmBarangAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardKetuaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        setupUI()
        loadStatistics()
        setupListeners()
        
        // Load default fragment
        if (savedInstanceState == null) {
            // Show main dashboard by default
            showMainDashboard()
        }
    }

    private fun setupUI() {
        window.statusBarColor = getColor(R.color.primary)
        setupRecentItemsRecyclerView()
    }

    private fun setupRecentItemsRecyclerView() {
        recentItemsAdapter = KmBarangAdapter(
            barangList = listOf(),
            onItemClick = { barang ->
                // Show detail
                Toast.makeText(this, "Detail: ${barang.nama}", Toast.LENGTH_SHORT).show()
            },
            onBorrowClick = { barang ->
                // TODO: Implement borrow
                Toast.makeText(this, "Pinjam ${barang.nama}", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvRecentItems.layoutManager = LinearLayoutManager(this)
        binding.rvRecentItems.adapter = recentItemsAdapter
        
        loadRecentItems()
    }

    private fun loadRecentItems() {
        val allItems = dbHelper.getAllBarang()
        val recentItems = allItems.take(5) // Show only 5 recent items
        
        recentItemsAdapter.updateList(recentItems)
        
        // Show/hide empty state
        if (recentItems.isEmpty()) {
            binding.rvRecentItems.visibility = View.GONE
            binding.emptyStateDashboard.visibility = View.VISIBLE
        } else {
            binding.rvRecentItems.visibility = View.VISIBLE
            binding.emptyStateDashboard.visibility = View.GONE
        }
    }

    private fun loadStatistics() {
        // Load statistics for quick stats cards
        val approvedRequests = dbHelper.getApprovedRequestsCount()
        val pendingRequests = dbHelper.getPendingRequestsCount()
        val allRequests = dbHelper.getAllPinjamRequests()
        
        binding.tvActiveCount.text = approvedRequests.toString()
        binding.tvPendingCount.text = pendingRequests.toString()
        binding.tvHistoryCount.text = allRequests.size.toString()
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

        // Real-time search
        binding.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                // Only search if fragment is loaded
                val currentFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_ketua)
                if (currentFragment is KmInventoryFragment) {
                    currentFragment.performSearch(s.toString())
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Filter button
        binding.btnFilter.setOnClickListener {
            // Show filter options
        }

        // Categories
        binding.categoryAll.setOnClickListener {
            loadFragment(KmInventoryFragment.newInstance(null))
        }

        binding.categoryElectronics.setOnClickListener {
            loadFragment(KmInventoryFragment.newInstance("Elektronik"))
        }

        binding.categorySports.setOnClickListener {
            loadFragment(KmInventoryFragment.newInstance("Olahraga"))
        }

        binding.categoryLab.setOnClickListener {
            loadFragment(KmInventoryFragment.newInstance("Lab"))
        }

        // See all button
        binding.tvSeeAll.setOnClickListener {
            loadFragment(KmInventoryFragment.newInstance(null))
        }

        // Notification button
        binding.btnNotification.setOnClickListener {
            loadFragment(KmRequestFragment())
        }

        // Bottom Navigation
        binding.bottomNavigationKetua.setOnNavigationItemSelectedListener { item ->
            try {
                when (item.itemId) {
                    R.id.nav_borrow -> {
                        // Show inventory for borrowing
                        binding.navHostFragmentKetua.visibility = View.VISIBLE
                        loadFragment(KmInventoryFragment.newInstance(null))
                        true
                    }
                    R.id.nav_history -> {
                        // Show request history
                        binding.navHostFragmentKetua.visibility = View.VISIBLE
                        loadFragment(KmRequestFragment())
                        true
                    }
                    R.id.nav_profile -> {
                        binding.navHostFragmentKetua.visibility = View.VISIBLE
                        loadFragment(ProfileFragment())
                        true
                    }
                    else -> false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                false
            }
        }
    }

    private fun showMainDashboard() {
        // Hide fragment container, show main dashboard
        binding.navHostFragmentKetua.visibility = android.view.View.GONE
        binding.etSearch.text?.clear()
        loadStatistics()
    }

    private fun loadFragment(fragment: Fragment) {
        try {
            // Show fragment container, hide main dashboard (if needed)
            binding.navHostFragmentKetua.visibility = View.VISIBLE
            
            supportFragmentManager.beginTransaction()
                .setCustomAnimations(
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
                )
                .replace(R.id.nav_host_fragment_ketua, fragment)
                .commitAllowingStateLoss()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error loading fragment: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun performSearch() {
        val query = binding.etSearch.text.toString().trim()
        val currentFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_ketua)
        
        if (currentFragment is KmInventoryFragment) {
            currentFragment.performSearch(query)
        } else {
            // Load inventory fragment with search
            loadFragment(KmInventoryFragment.newInstance(null))
        }
    }

    override fun onResume() {
        super.onResume()
        loadStatistics()
        loadRecentItems()
    }
}