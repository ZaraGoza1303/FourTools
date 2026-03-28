package com.example.fourtools

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.fourtools.databinding.ActivityDashboardKetuaBinding
import com.example.fourtools.fragment.BarangDetailBottomSheet
import com.example.fourtools.fragment.KmInventoryFragment
import com.example.fourtools.fragment.KmRequestFragment
import com.example.fourtools.fragment.ProfileFragment
import com.example.fourtools.adapter.KmBarangAdapter
import com.example.fourtools.fragment.FormPinjamFragment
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

        if (savedInstanceState == null) {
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
                // TASK 1: Buka BottomSheet detail saat item diklik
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
        val allItems = dbHelper.getAllBarang()
        val recentItems = allItems.take(10)

        recentItemsAdapter.updateList(recentItems)

        if (recentItems.isEmpty()) {
            binding.rvRecentItems.visibility = View.GONE
            binding.emptyStateDashboard.visibility = View.VISIBLE
        } else {
            binding.rvRecentItems.visibility = View.VISIBLE
            binding.emptyStateDashboard.visibility = View.GONE
        }
    }

    private fun loadStatistics() {
        val approvedRequests = dbHelper.getApprovedRequestsCount()
        val pendingRequests = dbHelper.getPendingRequestsCount()
        val allRequests = dbHelper.getAllPinjamRequests()

        binding.tvActiveCount.text = approvedRequests.toString()
        binding.tvPendingCount.text = pendingRequests.toString()
        binding.tvHistoryCount.text = allRequests.size.toString()
    }

    private fun setupListeners() {
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                performSearch()
                true
            } else {
                false
            }
        }

        binding.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) { performSearch() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.btnFilter.setOnClickListener { }

        binding.categoryAll.setOnClickListener {
            binding.etSearch.text?.clear()
            loadRecentItems()
        }

        binding.categoryElectronics.setOnClickListener { filterByCategory("Elektronik") }
        binding.categorySports.setOnClickListener { filterByCategory("Olahraga") }
        binding.categoryLab.setOnClickListener { filterByCategory("Lab") }

        binding.tvSeeAll.setOnClickListener {
            loadFragment(KmInventoryFragment.newInstance(null))
        }

        binding.btnNotification.setOnClickListener {
            loadFragment(KmRequestFragment())
        }

        binding.bottomNavigationKetua.setOnNavigationItemSelectedListener { item ->
            try {
                when (item.itemId) {
                    R.id.nav_borrow -> {
                        val currentFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_ketua)
                        if (currentFragment != null) {
                            supportFragmentManager.beginTransaction()
                                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                                .remove(currentFragment)
                                .commit()
                        }
                        showMainDashboard()
                        true
                    }
                    R.id.nav_history -> {
                        loadFragment(KmRequestFragment())
                        true
                    }
                    R.id.nav_profile -> {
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
            e.printStackTrace()
            Toast.makeText(this, "Error loading fragment: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun performSearch() {
        val query = binding.etSearch.text.toString().trim()

        if (query.isNotEmpty()) {
            val results = dbHelper.searchBarang(query)
            recentItemsAdapter.updateList(results)

            if (results.isEmpty()) {
                binding.rvRecentItems.visibility = View.GONE
                binding.emptyStateDashboard.visibility = View.VISIBLE
            } else {
                binding.rvRecentItems.visibility = View.VISIBLE
                binding.emptyStateDashboard.visibility = View.GONE
            }
        } else {
            loadRecentItems()
        }
    }

    private fun filterByCategory(kategori: String) {
        val results = dbHelper.getBarangByCategory(kategori)
        recentItemsAdapter.updateList(results)

        if (results.isEmpty()) {
            Toast.makeText(this, "Tidak ada barang di kategori $kategori", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadStatistics()
        loadRecentItems()
    }
}