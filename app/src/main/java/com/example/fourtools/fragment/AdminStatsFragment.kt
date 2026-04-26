package com.example.fourtools.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.fourtools.R
import com.example.fourtools.databinding.FragmentAdminStatsBinding
import com.example.fourtools.repository.BarangRepository
import com.example.fourtools.repository.PinjamRequestRepository
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import kotlinx.coroutines.launch

class AdminStatsFragment : Fragment() {
    private var _binding: FragmentAdminStatsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupPieChart()
        setupBarChart()
        loadStatistics()
    }

    private fun setupPieChart() {
        binding.pieChart.apply {
            setUsePercentValues(true)
            description.isEnabled = false
            setExtraOffsets(5f, 10f, 5f, 5f)
            dragDecelerationFrictionCoef = 0.95f
            isDrawHoleEnabled = true
            setHoleColor(Color.WHITE)
            setTransparentCircleColor(Color.WHITE)
            setTransparentCircleAlpha(110)
            holeRadius = 58f
            transparentCircleRadius = 61f
            setDrawCenterText(true)
            rotationAngle = 0f
            isRotationEnabled = true
            isHighlightPerTapEnabled = true
            animateY(1400, Easing.EaseInOutQuad)
            legend.isEnabled = true
            legend.verticalAlignment = Legend.LegendVerticalAlignment.BOTTOM
            legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
            legend.orientation = Legend.LegendOrientation.HORIZONTAL
            legend.setDrawInside(false)
            legend.xEntrySpace = 7f
            legend.yEntrySpace = 0f
            legend.yOffset = 10f
            setEntryLabelColor(Color.WHITE)
            setEntryLabelTextSize(12f)
        }
    }

    private fun setupBarChart() {
        binding.barChart.apply {
            description.isEnabled = false
            setMaxVisibleValueCount(60)
            setPinchZoom(false)
            setDrawBarShadow(false)
            setDrawValueAboveBar(true)
            setFitBars(true)
            animateY(1500)
            legend.isEnabled = false
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                granularity = 1f
                textColor = ContextCompat.getColor(requireContext(), R.color.gray_600)
            }
            axisLeft.apply {
                setDrawGridLines(true)
                axisMinimum = 0f
                textColor = ContextCompat.getColor(requireContext(), R.color.gray_600)
            }
            axisRight.isEnabled = false
        }
    }

    private fun loadStatistics() {
        binding.shimmerStats.visibility = View.VISIBLE
        binding.shimmerStats.startShimmer()
        binding.layoutStatsContent.visibility = View.GONE
        
        lifecycleScope.launch {
            try {
                val totalBarang = BarangRepository.getTotalBarangCount()
                val pendingRequests = PinjamRequestRepository.getPinjamRequestsByStatus("pending").size
                val approvedRequests = PinjamRequestRepository.getPinjamRequestsByStatus("approved").size
                val takenRequests = PinjamRequestRepository.getPinjamRequestsByStatus("taken").size
                val returnedRequests = PinjamRequestRepository.getPinjamRequestsByStatus("returned").size
                val rejectedRequests = PinjamRequestRepository.getPinjamRequestsByStatus("rejected").size

                binding.tvTotalItems.text = totalBarang.toString()
                binding.tvTaken.text = takenRequests.toString()

                updatePieChart(pendingRequests, approvedRequests, takenRequests, returnedRequests, rejectedRequests)
                updateBarChart()
                
                binding.shimmerStats.stopShimmer()
                binding.shimmerStats.visibility = View.GONE
                binding.layoutStatsContent.visibility = View.VISIBLE
            } catch (e: Exception) {
                binding.shimmerStats.stopShimmer()
                binding.shimmerStats.visibility = View.GONE
                binding.layoutStatsContent.visibility = View.VISIBLE
                e.printStackTrace()
            }
        }
    }

    private fun updatePieChart(pending: Int, approved: Int, taken: Int, returned: Int, rejected: Int) {
        val entries = ArrayList<PieEntry>()
        if (pending > 0) entries.add(PieEntry(pending.toFloat(), "Pending"))
        if (approved > 0) entries.add(PieEntry(approved.toFloat(), "Approved"))
        if (taken > 0) entries.add(PieEntry(taken.toFloat(), "Taken"))
        if (returned > 0) entries.add(PieEntry(returned.toFloat(), "Returned"))
        if (rejected > 0) entries.add(PieEntry(rejected.toFloat(), "Rejected"))

        if (entries.isEmpty()) {
            binding.pieChart.visibility = View.GONE
            binding.tvNoPieData.visibility = View.VISIBLE
            return
        }

        binding.pieChart.visibility = View.VISIBLE
        binding.tvNoPieData.visibility = View.GONE

        val colors = ArrayList<Int>()
        colors.add(Color.parseColor("#F97316"))  // Pending - Orange
        colors.add(Color.parseColor("#3B82F6"))  // Approved - Blue
        colors.add(Color.parseColor("#22C55E"))  // Taken - Green
        colors.add(Color.parseColor("#64748B"))  // Returned - Gray
        colors.add(Color.parseColor("#EF4444"))  // Rejected - Red

        val dataSet = PieDataSet(entries, "Request Status").apply {
            setColors(colors)
            valueTextSize = 14f
            valueTextColor = Color.WHITE
            valueFormatter = PercentFormatter(binding.pieChart)
        }

        binding.pieChart.apply {
            data = PieData(dataSet)
            centerText = "Request Status"
            setCenterTextSize(16f)
            setCenterTextColor(ContextCompat.getColor(requireContext(), R.color.gray_800))
            invalidate()
        }
    }

    private fun updateBarChart() {
        lifecycleScope.launch {
            try {
                val elektronik = BarangRepository.getCountBarangByCategory("Elektronik").toFloat()
                val olahraga = BarangRepository.getCountBarangByCategory("Olahraga").toFloat()
                val lab = BarangRepository.getCountBarangByCategory("Lab").toFloat()
                val alatTulis = BarangRepository.getCountBarangByCategory("Alat Tulis").toFloat()

                val entries = ArrayList<BarEntry>()
                entries.add(BarEntry(0f, elektronik))
                entries.add(BarEntry(1f, olahraga))
                entries.add(BarEntry(2f, lab))
                entries.add(BarEntry(3f, alatTulis))

                val colors = ArrayList<Int>()
                colors.add(ContextCompat.getColor(requireContext(), R.color.primary))
                colors.add(ContextCompat.getColor(requireContext(), R.color.success))
                colors.add(ContextCompat.getColor(requireContext(), R.color.warning))
                colors.add(ContextCompat.getColor(requireContext(), R.color.error))

                val dataSet = BarDataSet(entries, "Categories").apply {
                    setColors(colors)
                    valueTextColor = ContextCompat.getColor(requireContext(), R.color.gray_800)
                    valueTextSize = 12f
                }

                val labels = arrayOf("Elektronik", "Olahraga", "Lab", "Alat Tulis")
                binding.barChart.apply {
                    xAxis.valueFormatter = IndexAxisValueFormatter(labels)
                    xAxis.labelCount = labels.size
                    data = BarData(dataSet)
                    invalidate()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadStatistics()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}