package com.example.weighttracker.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.weighttracker.App
import com.example.weighttracker.R
import com.example.weighttracker.data.Entry
import com.example.weighttracker.databinding.FragmentHomeBinding
import com.example.weighttracker.ui.EntryEditActivity
import com.example.weighttracker.ui.SettingsActivity
import com.example.weighttracker.util.BmiUtil
import java.time.LocalDate

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val app = requireActivity().application as App

        binding.btnCheckIn.setOnClickListener {
            EntryEditActivity.start(requireContext(), LocalDate.now().toString())
        }
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }

        app.repository.getAll().observe(viewLifecycleOwner) { list ->
            render(list, app.settingsStore.load())
        }
    }

    private fun render(list: List<Entry>, settings: com.example.weighttracker.data.Settings) {
        val name = settings.name
        binding.tvGreeting.text = if (name.isNotBlank()) "$name，记录每一天的变化" else "记录每一天的变化"

        if (list.isEmpty()) {
            binding.tvTodayDate.text = LocalDate.now().toString()
            binding.tvTodayStatus.text = "今天还没有打卡"
            binding.btnCheckIn.text = "今日打卡"
            binding.tvCurrentWeight.text = "—"
            binding.tvWeightDiff.text = "—"
            binding.tvLatestBmi.text = "—"
            binding.tvBmiBadge.text = ""
            binding.cardGoal.visibility = View.GONE
            return
        }

        val sorted = list.sortedBy { it.date }
        val latest = sorted.last()
        val prev = sorted.getOrNull(sorted.size - 2)

        // 今日状态
        val today = LocalDate.now().toString()
        binding.tvTodayDate.text = today
        val todayEntry = list.find { it.date == today }
        if (todayEntry != null) {
            binding.tvTodayStatus.text = "已打卡 · ${todayEntry.weight}kg"
            binding.btnCheckIn.text = "编辑今日记录"
        } else {
            binding.tvTodayStatus.text = "今天还没有打卡"
            binding.btnCheckIn.text = "今日打卡"
        }

        // 当前体重
        binding.tvCurrentWeight.text = trim(latest.weight)
        if (prev != null) {
            val d = latest.weight - prev.weight
            binding.tvWeightDiff.text = when {
                d > 0.05f -> "较上次 ↑ ${trim(d)} kg"
                d < -0.05f -> "较上次 ↓ ${trim(-d)} kg"
                else -> "与上次持平"
            }
        } else {
            binding.tvWeightDiff.text = "首次记录"
        }

        // BMI
        val bmi = BmiUtil.calc(latest.weight, settings.heightCm)
        binding.tvLatestBmi.text = bmi?.let { String.format("%.1f", it) } ?: "—"
        binding.tvBmiBadge.text = BmiUtil.label(bmi)
        binding.tvBmiBadge.setTextColor(
            ContextCompat.getColor(requireContext(), BmiUtil.colorRes(bmi))
        )

        // 目标进度
        if (settings.targetWeight != null) {
            binding.cardGoal.visibility = View.VISIBLE
            val cur = latest.weight
            val target = settings.targetWeight!!
            val first = sorted.first().weight
            val total = kotlin.math.abs(target - first)
            val done = kotlin.math.abs(cur - first)
            val pct = if (total > 0f) ((done / total) * 100f).coerceIn(0f, 100f) else 0f
            val reached = (first >= target && cur <= target) || (first <= target && cur >= target)
            binding.tvGoalText.text =
                "从 ${trim(first)}kg 到目标 ${trim(target)}kg，当前 ${trim(cur)}kg" +
                    if (reached) "（已达成 🎉）" else ""
            binding.progressBar.setProgressCompat(pct.toInt(), true)
        } else {
            binding.cardGoal.visibility = View.GONE
        }
    }

    private fun trim(v: Float): String =
        if (v == v.toInt().toFloat()) v.toInt().toString() else String.format("%.1f", v)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
