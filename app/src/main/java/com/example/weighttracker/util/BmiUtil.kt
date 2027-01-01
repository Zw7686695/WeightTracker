package com.example.weighttracker.util

import com.example.weighttracker.R

object BmiUtil {

    /** 计算 BMI = 体重(kg) / 身高(m)^2，身高缺失时返回 null */
    fun calc(weightKg: Float, heightCm: Float?): Float? {
        if (heightCm == null || heightCm <= 0f) return null
        val m = heightCm / 100f
        return weightKg / (m * m)
    }

    /** 中国成人标准分档 */
    fun label(bmi: Float?): String = when {
        bmi == null -> "未设身高"
        bmi < 18.5f -> "偏瘦"
        bmi < 24f -> "正常"
        bmi < 28f -> "超重"
        else -> "肥胖"
    }

    fun colorRes(bmi: Float?): Int = when {
        bmi == null -> R.color.muted
        bmi < 18.5f -> R.color.bmi_low
        bmi < 24f -> R.color.bmi_normal
        bmi < 28f -> R.color.bmi_high
        else -> R.color.bmi_obese
    }
}
