package com.example.fourtools.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

object ImageHelper {

    fun saveImageToInternalStorage(context: Context, bitmap: Bitmap, kategori: String): String? {
        return try {
            val directory = File(context.filesDir, "barang_images")
            if (!directory.exists()) {
                directory.mkdirs()
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "barang_${kategori}_${timestamp}.jpg"
            val file = File(directory, fileName)

            FileOutputStream(file).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos)
            }

            fileName
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    fun loadImageFromInternalStorage(context: Context, fileName: String): Bitmap? {
        return try {
            val directory = File(context.filesDir, "barang_images")
            val file = File(directory, fileName)

            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getBitmapFromUri(context: Context, uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}