package com.example.fourtools.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.fourtools.R
import com.example.fourtools.databinding.FragmentAdminStatsBinding
import com.example.fourtools.util.DatabaseHelper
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

class AdminStatsFragment : Fragment() {
    private var _binding: FragmentAdminStatsBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminStatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())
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
        val totalBarang = dbHelper.getTotalBarangCount()
        val pendingRequests = dbHelper.getPinjamRequestsByStatus("pending").size
        val approvedRequests = dbHelper.getPinjamRequestsByStatus("approved").size
        val takenRequests = dbHelper.getPinjamRequestsByStatus("taken").size
        val returnedRequests = dbHelper.getPinjamRequestsByStatus("returned").size
        val rejectedRequests = dbHelper.getPinjamRequestsByStatus("rejected").size

        binding.tvTotalItems.text = totalBarang.toString()
        binding.tvTaken.text = takenRequests.toString()

        updatePieChart()
        updateBarChart(pendingRequests, approvedRequests, takenRequests, returnedRequests, rejectedRequests)
    }

    private fun updatePieChart() {
        val pendingRequests = dbHelper.getPinjamRequestsByStatus("pending").size
        val approvedRequests = dbHelper.getPinjamRequestsByStatus("approved").size
        val takenRequests = dbHelper.getPinjamRequestsByStatus("taken").size
        val returnedRequests = dbHelper.getPinjamRequestsByStatus("returned").size
        val rejectedRequests = dbHelper.getPinjamRequestsByStatus("rejected").size

        val entries = ArrayList<PieEntry>()
        if (pendingRequests > 0) entries.add(PieEntry(pendingRequests.toFloat(), "Pending"))
        if (approvedRequests > 0) entries.add(PieEntry(approvedRequests.toFloat(), "Approved"))
        if (takenRequests > 0) entries.add(PieEntry(takenRequests.toFloat(), "Taken"))
        if (returnedRequests > 0) entries.add(PieEntry(returnedRequests.toFloat(), "Returned"))
        if (rejectedRequests > 0) entries.add(PieEntry(rejectedRequests.toFloat(), "Rejected"))

        if (entries.isEmpty()) {
            entries.add(PieEntry(1f, "No Data"))
        }

        val colors = ArrayList<Int>()
        colors.add(ContextCompat.getColor(requireContext(), R.color.warning))
        colors.add(ContextCompat.getColor(requireContext(), R.color.success))
        colors.add(ContextCompat.getColor(requireContext(), R.color.primary))
        colors.add(ContextCompat.getColor(requireContext(), R.color.gray_500))
        colors.add(ContextCompat.getColor(requireContext(), R.color.error))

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

    private fun updateBarChart(pending: Int, approved: Int, taken: Int, returned: Int, rejected: Int) {
        val elektronik = dbHelper.getCountBarangByCategory("Elektronik").toFloat()
        val olahraga = dbHelper.getCountBarangByCategory("Olahraga").toFloat()
        val lab = dbHelper.getCountBarangByCategory("Lab").toFloat()
        val alatTulis = dbHelper.getCountBarangByCategory("Alat Tulis").toFloat()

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