package com.example.weighttracker.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * 照片统一保存在应用私有目录 filesDir/photos 下，数据库只记录文件名。
 */
object PhotoStore {

    fun photosDir(context: Context): File =
        File(context.filesDir, "photos").apply { if (!exists()) mkdirs() }

    /** 从内容 Uri 复制到本地并返回文件名 */
    fun importFromUri(context: Context, uri: Uri): String {
        val name = "photo_${System.currentTimeMillis()}.jpg"
        val dest = File(photosDir(context), name)
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(dest).use { output -> input.copyTo(output) }
        }
        return name
    }

    /** 为拍照创建空文件并返回 File（相机写入其中） */
    fun createTempFile(context: Context): File =
        File(photosDir(context), "photo_${System.currentTimeMillis()}.jpg")

    fun file(context: Context, name: String?): File? =
        name?.let { File(photosDir(context), it) }

    fun delete(context: Context, name: String?) {
        name?.let { File(photosDir(context), it) }
            ?.takeIf { it.exists() }
            ?.delete()
    }
}
