package com.example.weighttracker.ui.history

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.weighttracker.R
import com.example.weighttracker.data.Entry
import com.example.weighttracker.data.Settings
import com.example.weighttracker.databinding.ItemEntryBinding
import com.example.weighttracker.util.BmiUtil
import com.example.weighttracker.util.PhotoStore

class EntryAdapter(
    private val context: Context,
    private val entries: List<Entry>,
    private val settings: Settings,
    private val onEdit: (Entry) -> Unit,
    private val onDelete: (Entry) -> Unit,
    private val onPhoto: (Entry) -> Unit
) : RecyclerView.Adapter<EntryAdapter.VH>() {

    class VH(val binding: ItemEntryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun getItemCount(): Int = entries.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val e = entries[position]
        val b = holder.binding

        b.tvDate.text = formatDate(e.date)
        b.tvWeight.text = "${trim(e.weight)} kg"

        // 吃饭状态
        val meal = if (e.ate) "已吃饭" else "未吃饭"
        b.tvMeal.text = if (e.mealsText().isNotEmpty()) "$meal · ${e.mealsText()}" else meal

        // BMI
        val bmi = BmiUtil.calc(e.weight, settings.heightCm)
        b.tvBmi.text = if (bmi != null) {
            "BMI ${String.format("%.1f", bmi)} · ${BmiUtil.label(bmi)}"
        } else {
            "未设身高"
        }
        b.tvBmi.setTextColor(ContextCompat.getColor(context, BmiUtil.colorRes(bmi)))

        // 照片缩略图
        val photo = PhotoStore.file(context, e.photoPath)
        if (photo != null && photo.exists()) {
            b.ivPhoto.visibility = android.view.View.VISIBLE
            Glide.with(context).load(photo).centerCrop().into(b.ivPhoto)
        } else {
            b.ivPhoto.visibility = android.view.View.GONE
        }

        b.root.setOnClickListener { onEdit(e) }
        b.btnDelete.setOnClickListener { onDelete(e) }
        b.ivPhoto.setOnClickListener { onPhoto(e) }
    }

    private fun formatDate(date: String): String = try {
        val parts = date.split("-")
        "${parts[1].toInt()}月${parts[2].toInt()}日"
    } catch (e: Exception) {
        date
    }

    private fun trim(v: Float): String =
        if (v == v.toInt().toFloat()) v.toInt().toString() else String.format("%.1f", v)
}
