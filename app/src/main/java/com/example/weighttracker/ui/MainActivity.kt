package com.example.weighttracker.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.weighttracker.R
import com.example.weighttracker.databinding.ActivityMainBinding
import com.example.weighttracker.ui.chart.ChartFragment
import com.example.weighttracker.ui.history.HistoryFragment
import com.example.weighttracker.ui.home.HomeFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, HomeFragment())
                .commit()
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.nav_chart -> ChartFragment()
                R.id.nav_history -> HistoryFragment()
                else -> HomeFragment()
            }
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit()
            true
        }
    }
}
