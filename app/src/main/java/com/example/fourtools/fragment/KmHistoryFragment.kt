package com.example.fourtools.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.fourtools.R
import com.example.fourtools.adapter.KmRequestAdapter
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import com.example.fourtools.util.PreferenceHelper
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class KmHistoryFragment : Fragment() {

    private lateinit var rvRequests: RecyclerView
    private lateinit var adapter: KmRequestAdapter
    private lateinit var llEmptyState: LinearLayout
    private var currentUserId: String = ""
    private lateinit var chipAll: TextView
    private lateinit var chipRejected: TextView
    private lateinit var chipReturned: TextView

    private var currentFilter: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_km_history, container, false)
        initViews(view)
        setupRecyclerView()
        setupListeners()
        updateChipUI()
        loadData()
        return view
    }

    private fun initViews(view: View) {
        rvRequests = view.findViewById(R.id.rv_requests_km)
        llEmptyState = view.findViewById(R.id.tv_empty_state)
        chipAll = view.findViewById(R.id.chip_all)
        chipRejected = view.findViewById(R.id.chip_rejected)
        chipReturned = view.findViewById(R.id.chip_returned)
        currentUserId = PreferenceHelper.getUser(requireContext()).id
    }

    private fun setupRecyclerView() {
        adapter = KmRequestAdapter(
            requestList = emptyList(),
            lokasiMap = emptyMap(),
            gambarMap = emptyMap(),
            onItemClick = { request ->
                lifecycleScope.launch {
                    try {
                        val allBarang = BarangRepository.getAllBarang()
                        val lokasiMap = allBarang.associate { it.id to it.lokasi }
                        val gambarMap = allBarang.associate { it.id to (it.gambar ?: "") }
                        val bottomSheet = RequestDetailBottomSheet.newInstance(
                            request = request,
                            gambar = gambarMap[request.barangId],
                            lokasi = lokasiMap[request.barangId],
                            isAdmin = false,
                            isKmMode = true
                        )
                        bottomSheet.show(parentFragmentManager, "RequestDetailSheet")
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onKembalikanClick = { _ -> }
        )
        rvRequests.layoutManager = LinearLayoutManager(context)
        rvRequests.adapter = adapter

        lifecycleScope.launch {
            try {
                val allBarang = BarangRepository.getAllBarang()
                val lokasiMap = allBarang.associate { it.id to it.lokasi }
                val gambarMap = allBarang.associate { it.id to (it.gambar ?: "") }
                adapter.updateLokasiMap(lokasiMap)
                adapter.updateGambarMap(gambarMap)
            } catch (e: Exception) {
                // Handle silently
            }
        }
    }

    private fun setupListeners() {
        chipAll.setOnClickListener { setFilter(null) }
        chipRejected.setOnClickListener { setFilter("rejected") }
        chipReturned.setOnClickListener { setFilter("returned") }
    }

    private fun setFilter(status: String?) {
        currentFilter = status
        updateChipUI()
        loadData()
    }

    private fun updateChipUI() {
        val selectedBg = android.graphics.Color.parseColor("#1D4ED8")
        val unselectedBg = android.graphics.Color.parseColor("#DBEAFE")
        val selectedText = android.graphics.Color.WHITE
        val unselectedText = android.graphics.Color.parseColor("#475569")

        listOf(chipAll, chipRejected, chipReturned).forEach { chip ->
            chip.setBackgroundColor(unselectedBg)
            chip.setTextColor(unselectedText)
        }

        val selectedChip = when (currentFilter) {
            null -> chipAll
            "rejected" -> chipRejected
            "returned" -> chipReturned
            else -> chipAll
        }
        selectedChip.setBackgroundColor(selectedBg)
        selectedChip.setTextColor(selectedText)
    }

    private fun loadData() {
        val shimmerRequests = view?.findViewById<com.facebook.shimmer.ShimmerFrameLayout>(R.id.shimmer_requests_km)
        shimmerRequests?.visibility = View.VISIBLE
        shimmerRequests?.startShimmer()
        rvRequests.visibility = View.GONE
        llEmptyState.visibility = View.GONE
        
        lifecycleScope.launch {
            try {
                val allRequests = PinjamRequestRepository.getPinjamRequestsByUserId(currentUserId)
                    .sortedByDescending { it.createdAt }

                val list = when (currentFilter) {
                    null -> allRequests.filter { it.status == "rejected" || it.status == "returned" }
                    "rejected" -> allRequests.filter { it.status == "rejected" }
                    "returned" -> allRequests.filter { it.status == "returned" }
                    else -> allRequests.filter { it.status == currentFilter }
                }

                shimmerRequests?.stopShimmer()
                shimmerRequests?.visibility = View.GONE

                adapter.updateList(list)

                if (list.isEmpty()) {
                    rvRequests.visibility = View.GONE
                    llEmptyState.visibility = View.VISIBLE
                } else {
                    rvRequests.visibility = View.VISIBLE
                    llEmptyState.visibility = View.GONE
                }
            } catch (e: Exception) {
                shimmerRequests?.stopShimmer()
                shimmerRequests?.visibility = View.GONE
                rvRequests.visibility = View.VISIBLE
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateChipUI()
        loadData()
    }
}