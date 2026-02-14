package com.example.fourtools.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object ImageHelper {

    /**
     * Simpan gambar dari URI ke internal storage
     * @return nama file yang disimpan, atau null jika gagal
     */
    fun saveImageToInternalStorage(context: Context, uri: Uri): String? {
        return try {
            // Baca gambar dari URI
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            // Generate nama file unik
            val fileName = "barang_${System.currentTimeMillis()}.jpg"

            // Buat file di internal storage
            val file = File(context.filesDir, fileName)
            val outputStream = FileOutputStream(file)

            // Compress & simpan
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            outputStream.flush()
            outputStream.close()

            android.util.Log.d("ImageHelper", "✅ Gambar tersimpan: ${file.absolutePath}")

            // Return HANYA nama file, bukan full path
            fileName

        } catch (e: IOException) {
            android.util.Log.e("ImageHelper", "❌ Error save gambar: ${e.message}", e)
            null
        } catch (e: Exception) {
            android.util.Log.e("ImageHelper", "❌ Error unexpected: ${e.message}", e)
            null
        }
    }

    /**
     * Load gambar dari internal storage berdasarkan nama file
     * @return Bitmap jika berhasil, null jika gagal
     */
    fun loadImageFromInternalStorage(context: Context, fileName: String?): Bitmap? {
        if (fileName.isNullOrEmpty() || fileName == "null" || fileName == "") {
            return null
        }

        return try {
            val file = File(context.filesDir, fileName)

            if (file.exists()) {
                android.util.Log.d("ImageHelper", "✅ File ditemukan: ${file.absolutePath}")
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                android.util.Log.e("ImageHelper", "❌ File tidak ada: ${file.absolutePath}")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("ImageHelper", "❌ Error load gambar: ${e.message}", e)
            null
        }
    }

    /**
     * Hapus gambar dari internal storage
     * @return true jika berhasil, false jika gagal
     */
    fun deleteImageFromInternalStorage(context: Context, fileName: String?): Boolean {
        if (fileName.isNullOrEmpty() || fileName == "null" || fileName == "") {
            return false
        }

        return try {
            val file = File(context.filesDir, fileName)
            if (file.exists()) {
                val deleted = file.delete()
                if (deleted) {
                    android.util.Log.d("ImageHelper", "✅ Gambar dihapus: $fileName")
                }
                deleted
            } else {
                android.util.Log.w("ImageHelper", "⚠️ File tidak ditemukan untuk dihapus: $fileName")
                false
            }
        } catch (e: Exception) {
            android.util.Log.e("ImageHelper", "❌ Error delete gambar: ${e.message}", e)
            false
        }
    }
}