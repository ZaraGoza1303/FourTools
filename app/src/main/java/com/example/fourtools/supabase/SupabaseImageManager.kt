package com.example.fourtools.supabase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import coil.ImageLoader
import coil.request.ImageRequest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.UUID

object SupabaseImageManager {

    private const val BUCKET_NAME = "barang-images"

    suspend fun uploadImage(context: Context, uri: Uri): String {
        return withContext(Dispatchers.IO) {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                val fileName = generateUniqueFileName()
                val byteArray = bitmapToByteArray(bitmap, 85)
                val data = ByteArray(byteArray.size) { byteArray[it] }

                SupabaseClient.client.storage.from(BUCKET_NAME).upload(fileName, data)

                getPublicUrl(fileName)
            } catch (e: Exception) {
                throw e
            }
        }
    }

    suspend fun deleteImage(path: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val fileName = path.substringAfterLast("/")
                SupabaseClient.client.storage.from(BUCKET_NAME).delete(fileName)
                true
            } catch (e: Exception) {
                false
            }
        }
    }

    fun getPublicUrl(fileName: String): String {
        return "${SupabaseClient.URL}/storage/v1/object/public/$BUCKET_NAME/$fileName"
    }

    suspend fun loadImageAsync(context: Context, url: String): Bitmap? {
        return withContext(Dispatchers.IO) {
            try {
                val imageLoader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .allowHardware(false)
                    .build()

                val result = imageLoader.execute(request)
                val drawable = result.drawable
                if (drawable is android.graphics.drawable.BitmapDrawable) {
                    drawable.bitmap
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun generateUniqueFileName(): String {
        val timestamp = System.currentTimeMillis()
        val uuid = UUID.randomUUID().toString().take(8)
        return "barang_${timestamp}_$uuid.jpg"
    }

    private fun bitmapToByteArray(bitmap: Bitmap, quality: Int): ByteArray {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        return outputStream.toByteArray()
    }
}