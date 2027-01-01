package com.example.weighttracker.ui

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.weighttracker.App
import com.example.weighttracker.data.Entry
import com.example.weighttracker.databinding.ActivityEntryEditBinding
import com.example.weighttracker.util.PhotoStore
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

class EntryEditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEntryEditBinding
    private lateinit var app: App

    private var currentDate: String = LocalDate.now().toString()
    private var currentPhotoName: String? = null   // 当前要保存的照片文件名
    private var originalPhotoName: String? = null   // 进入页面时记录原有的照片文件名

    private lateinit var photoFile: File
    private lateinit var photoUri: Uri

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) replacePhoto(photoFile.name)
        }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let { replacePhoto(PhotoStore.importFromUri(this, it)) }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEntryEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        app = application as App

        currentDate = intent.getStringExtra(EXTRA_DATE) ?: LocalDate.now().toString()
        binding.tvDate.text = currentDate

        binding.btnBack.setOnClickListener { finish() }
        binding.cardDate.setOnClickListener { pickDate() }

        binding.btnCamera.setOnClickListener { takePhoto() }
        binding.btnGallery.setOnClickListener { pickImage.launch("image/*") }
        binding.btnRemovePhoto.setOnClickListener { removePhoto() }

        binding.btnSave.setOnClickListener { save() }
        binding.btnDelete.setOnClickListener { confirmDelete() }

        loadExisting()
    }

    private fun pickDate() {
        val parts = currentDate.split("-")
        DatePickerDialog(
            this,
            { _, y, m, d ->
                currentDate = String.format("%04d-%02d-%02d", y, m + 1, d)
                binding.tvDate.text = currentDate
                originalPhotoName = null
                currentPhotoName = null
                updatePhotoPreview()
                loadExisting()
            },
            parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt()
        ).show()
    }

    private fun takePhoto() {
        photoFile = PhotoStore.createTempFile(this)
        photoUri = FileProvider.getUriForFile(this, "$packageName.fileprovider", photoFile)
        takePicture.launch(photoUri)
    }

    private fun replacePhoto(newName: String) {
        // 清理之前选中的临时照片（不删原始记录照片）
        if (currentPhotoName != null && currentPhotoName != originalPhotoName) {
            PhotoStore.delete(this, currentPhotoName)
        }
        currentPhotoName = newName
        updatePhotoPreview()
    }

    private fun removePhoto() {
        if (currentPhotoName != null && currentPhotoName != originalPhotoName) {
            PhotoStore.delete(this, currentPhotoName)
        }
        currentPhotoName = null
        updatePhotoPreview()
    }

    private fun updatePhotoPreview() {
        val file = PhotoStore.file(this, currentPhotoName)
        if (file != null && file.exists()) {
            binding.ivPhotoPreview.visibility = View.VISIBLE
            binding.btnRemovePhoto.visibility = View.VISIBLE
            Glide.with(this).load(file).into(binding.ivPhotoPreview)
        } else {
            binding.ivPhotoPreview.visibility = View.GONE
            binding.btnRemovePhoto.visibility = View.GONE
        }
    }

    private fun loadExisting() {
        lifecycleScope.launch {
            val existing = app.repository.getByDate(currentDate)
            if (existing != null) {
                originalPhotoName = existing.photoPath
                currentPhotoName = existing.photoPath
                binding.etWeight.setText(trim(existing.weight))
                binding.btnBreakfast.isChecked = existing.breakfast
                binding.btnLunch.isChecked = existing.lunch
                binding.btnDinner.isChecked = existing.dinner
                binding.etNote.setText(existing.note)
                binding.btnDelete.visibility = View.VISIBLE
                updatePhotoPreview()
            } else {
                binding.etWeight.setText("")
                binding.btnBreakfast.isChecked = false
                binding.btnLunch.isChecked = false
                binding.btnDinner.isChecked = false
                binding.etNote.setText("")
                binding.btnDelete.visibility = View.GONE
                updatePhotoPreview()
            }
        }
    }

    private fun save() {
        val weight = binding.etWeight.text.toString().toFloatOrNull()
        if (weight == null || weight <= 0f) {
            toast("请输入有效的体重")
            return
        }
        lifecycleScope.launch {
            val old = app.repository.getByDate(currentDate)
            val entry = Entry(
                date = currentDate,
                weight = weight,
                breakfast = binding.btnBreakfast.isChecked,
                lunch = binding.btnLunch.isChecked,
                dinner = binding.btnDinner.isChecked,
                note = binding.etNote.text.toString().trim(),
                photoPath = currentPhotoName
            )
            app.repository.upsert(entry)

            // 如果替换或移除了原照片，删除旧文件
            if (old?.photoPath != null && old.photoPath != currentPhotoName) {
                PhotoStore.delete(this@EntryEditActivity, old.photoPath)
            }
            finish()
        }
    }

    private fun confirmDelete() {
        android.app.AlertDialog.Builder(this)
            .setTitle("删除记录")
            .setMessage("确定删除 ${currentDate} 的记录吗？")
            .setPositiveButton("删除") { _, _ ->
                lifecycleScope.launch {
                    val old = app.repository.getByDate(currentDate)
                    if (old != null) {
                        app.repository.delete(old)
                        PhotoStore.delete(this@EntryEditActivity, old.photoPath)
                    }
                    finish()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    private fun trim(v: Float): String =
        if (v == v.toInt().toFloat()) v.toInt().toString() else String.format("%.1f", v)

    companion object {
        private const val EXTRA_DATE = "date"

        fun start(context: Context, date: String) {
            context.startActivity(
                Intent(context, EntryEditActivity::class.java).putExtra(EXTRA_DATE, date)
            )
        }
    }
}
