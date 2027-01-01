package com.example.weighttracker.ui.chart

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.weighttracker.App
import com.example.weighttracker.R
import com.example.weighttracker.data.Entry
import com.example.weighttracker.data.Settings
import com.example.weighttracker.databinding.FragmentChartBinding
import com.example.weighttracker.util.BmiUtil
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry as ChartEntry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class ChartFragment : Fragment() {

    private var _binding: FragmentChartBinding? = null
    private val binding get() = _binding!!

    private var mode = "weight" // weight | bmi
    private var cachedEntries: List<Entry> = emptyList()
    private var cachedSettings: Settings = Settings()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChartBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val app = requireActivity().application as App

        binding.tabLayout.addOnTabSelectedListener(object :
            com.google.android.material.tabs.TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: com.google.android.material.tabs.TabLayout.Tab?) {
                mode = if (tab?.position == 1) "bmi" else "weight"
                renderChart()
            }
            override fun onTabUnselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
            override fun onTabReselected(tab: com.google.android.material.tabs.TabLayout.Tab?) {}
        })

        app.repository.getAll().observe(viewLifecycleOwner) { list ->
            cachedEntries = list
            cachedSettings = app.settingsStore.load()
            renderChart()
        }
    }

    private fun renderChart() {
        val chart = binding.chart
        if (cachedEntries.isEmpty()) {
            chart.clear()
            return
        }
        val sorted = cachedEntries.sortedBy { it.date }

        val primary = ContextCompat.getColor(requireContext(), R.color.primary)
        val secondary = ContextCompat.getColor(requireContext(), R.color.secondary)
        val muted = ContextCompat.getColor(requireContext(), R.color.muted)

        if (mode == "weight") {
            binding.tvChartHint.visibility = View.GONE
            val labels = sorted.map { it.date.substring(5) }
            val points = sorted.mapIndexed { i, e -> ChartEntry(i.toFloat(), e.weight) }
            drawChart(points, labels, primary, muted)
        } else {
            val height = cachedSettings.heightCm
            if (height == null) {
                binding.tvChartHint.visibility = View.VISIBLE
                chart.clear()
                return
            }
            binding.tvChartHint.visibility = View.GONE
            val labels = sorted.map { it.date.substring(5) }
            val points = sorted.mapIndexed { i, e ->
                ChartEntry(i.toFloat(), BmiUtil.calc(e.weight, height) ?: 0f)
            }
            drawChart(points, labels, secondary, muted)
        }
    }

    private fun drawChart(
        points: List<ChartEntry>,
        labels: List<String>,
        color: Int,
        muted: Int
    ) {
        val chart = binding.chart
        val ds = LineDataSet(points, "")
        ds.color = color
        ds.setCircleColor(color)
        ds.circleRadius = 4f
        ds.setDrawCircleHole(false)
        ds.lineWidth = 2.5f
        ds.setDrawFilled(true)
        ds.fillColor = color
        ds.fillAlpha = 40
        ds.setDrawValues(false)

        chart.data = LineData(ds)
        chart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        chart.xAxis.granularity = 1f
        chart.xAxis.labelRotationAngle = -45f
        chart.xAxis.textColor = muted
        chart.xAxis.setDrawGridLines(false)
        chart.axisRight.isEnabled = false
        chart.axisLeft.textColor = muted
        chart.axisLeft.gridColor = 0xFFE8ECF3.toInt()
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.setTouchEnabled(true)
        chart.setPinchZoom(false)
        chart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
