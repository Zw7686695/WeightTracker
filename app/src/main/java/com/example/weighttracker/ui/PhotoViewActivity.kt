package com.example.weighttracker.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.weighttracker.App
import com.example.weighttracker.databinding.ActivityPhotoViewBinding
import com.example.weighttracker.util.PhotoStore
import kotlinx.coroutines.launch

class PhotoViewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPhotoViewBinding
    private lateinit var app: App
    private var photoName: String? = null
    private var date: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhotoViewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        app = application as App

        photoName = intent.getStringExtra(EXTRA_PHOTO)
        date = intent.getStringExtra(EXTRA_DATE)

        val file = PhotoStore.file(this, photoName)
        if (file == null || !file.exists()) {
            finish()
            return
        }
        Glide.with(this).load(file).into(binding.ivPhoto)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnDelete.setOnClickListener { confirmDelete() }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("删除照片")
            .setMessage("确定删除这张照片吗？")
            .setPositiveButton("删除") { _, _ ->
                lifecycleScope.launch {
                    date?.let {
                        app.repository.getByDate(it)?.let { e ->
                            app.repository.upsert(e.copy(photoPath = null))
                        }
                    }
                    PhotoStore.delete(this@PhotoViewActivity, photoName)
                    finish()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    companion object {
        private const val EXTRA_PHOTO = "photo"
        private const val EXTRA_DATE = "date"

        fun createIntent(context: Context, date: String, photoName: String): Intent =
            Intent(context, PhotoViewActivity::class.java)
                .putExtra(EXTRA_DATE, date)
                .putExtra(EXTRA_PHOTO, photoName)
    }
}
