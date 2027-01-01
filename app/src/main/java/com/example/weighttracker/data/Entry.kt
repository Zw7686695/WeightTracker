package com.example.weighttracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 一条体重打卡记录。以日期为主键，每天一条。
 */
@Entity(tableName = "entries")
data class Entry(
    @PrimaryKey val date: String,          // 格式 yyyy-MM-dd
    val weight: Float,                     // 体重 kg
    val breakfast: Boolean = false,
    val lunch: Boolean = false,
    val dinner: Boolean = false,
    val note: String = "",
    val photoPath: String? = null          // 照片文件名（存于 filesDir/photos），null 表示无
) {
    val ate: Boolean
        get() = breakfast || lunch || dinner

    fun mealsText(): String {
        val list = mutableListOf<String>()
        if (breakfast) list.add("早餐")
        if (lunch) list.add("午餐")
        if (dinner) list.add("晚餐")
        return list.joinToString("、")
    }
}
