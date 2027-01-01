package com.example.weighttracker.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.weighttracker.App
import com.example.weighttracker.data.Settings
import com.example.weighttracker.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val app = application as App
        val settings = app.settingsStore.load()

        settings.heightCm?.let {
            binding.etHeight.setText(if (it == it.toInt().toFloat()) it.toInt().toString() else String.format("%.1f", it))
        }
        settings.targetWeight?.let {
            binding.etTarget.setText(if (it == it.toInt().toFloat()) it.toInt().toString() else String.format("%.1f", it))
        }
        binding.etName.setText(settings.name)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnSave.setOnClickListener {
            val height = binding.etHeight.text.toString().toFloatOrNull()
            val target = binding.etTarget.text.toString().toFloatOrNull()
            val name = binding.etName.text.toString().trim()

            if (height != null && (height < 50f || height > 250f)) {
                Toast.makeText(this, "请输入有效身高（50-250cm）", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            app.settingsStore.save(
                Settings(heightCm = height, targetWeight = target, name = name)
            )
            Toast.makeText(this, "设置已保存", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
