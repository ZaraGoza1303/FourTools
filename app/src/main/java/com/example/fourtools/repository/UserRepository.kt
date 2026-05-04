package com.example.fourtools.repository

import com.example.fourtools.model.User
import com.example.fourtools.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object UserRepository {

    private val supabase = SupabaseClient.client

    suspend fun insertUser(user: User): Result<Long> = withContext(Dispatchers.IO) {
        try {
            supabase.from("users").insert(user)
            Result.success(1)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUser(nis: String, password: String): User? = withContext(Dispatchers.IO) {
        try {
            supabase.from("users").select {
                filter {
                    eq("nis", nis)
                    eq("password", password)
                }
            }.decodeSingle<User>()
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "getUser error: ${e::class.simpleName}: ${e.message}", e)
            null
        }
    }

    suspend fun getUserById(id: String): User? = withContext(Dispatchers.IO) {
        try {
            supabase.from("users").select {
                filter { eq("id", id) }
            }.decodeSingle<User>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getAllUsers(): List<User> = withContext(Dispatchers.IO) {
        try {
            supabase.from("users").select().decodeList<User>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Update nama saja
     */
    suspend fun updateNama(userId: String, newNama: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("UserRepository", "updateNama => userId=$userId, nama=$newNama")
            supabase.from("users").update({
                set("nama", newNama)
            }) {
                filter { eq("id", userId) }
            }
            android.util.Log.d("UserRepository", "updateNama SUCCESS")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "updateNama FAILED: ${e::class.simpleName}: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Update foto saja
     */
    suspend fun updateFoto(userId: String, fotoUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("UserRepository", "updateFoto => userId=$userId, foto=$fotoUrl")
            supabase.from("users").update({
                set("foto", fotoUrl)
            }) {
                filter { eq("id", userId) }
            }
            android.util.Log.d("UserRepository", "updateFoto SUCCESS")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "updateFoto FAILED: ${e::class.simpleName}: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Update nama dan foto sekaligus
     */
    suspend fun updateNamaAndFoto(userId: String, newNama: String, fotoUrl: String?): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("UserRepository", "updateNamaAndFoto => userId=$userId, nama=$newNama, foto=$fotoUrl")
            supabase.from("users").update({
                set("nama", newNama)
                if (fotoUrl != null) set("foto", fotoUrl)
            }) {
                filter { eq("id", userId) }
            }
            android.util.Log.d("UserRepository", "updateNamaAndFoto SUCCESS")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "updateNamaAndFoto FAILED: ${e::class.simpleName}: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Update PIN ke database
     */
    suspend fun updatePin(userId: String, pinHash: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("UserRepository", "updatePin => userId=$userId")
            supabase.from("users").update({
                set("pin", pinHash)
            }) {
                filter { eq("id", userId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "updatePin FAILED", e)
            Result.failure(e)
        }
    }

    /**
     * Upload foto profil ke bucket avatars-fourtools
     */
    suspend fun uploadProfileImage(userId: String, byteArray: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        try {
            val fileName = "avatar_${userId}_${System.currentTimeMillis()}.jpg"
            val bucketName = "avatars-fourtools"
            android.util.Log.d("UserRepository", "uploadProfileImage => bucket=$bucketName, file=$fileName, size=${byteArray.size}")

            supabase.storage.from(bucketName).upload(fileName, byteArray) {
                upsert = true
            }

            val publicUrl = "${SupabaseClient.URL}/storage/v1/object/public/$bucketName/$fileName"
            android.util.Log.d("UserRepository", "uploadProfileImage SUCCESS => $publicUrl")
            Result.success(publicUrl)
        } catch (e: Exception) {
            android.util.Log.e("UserRepository", "uploadProfileImage FAILED: ${e::class.simpleName}: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun deleteUser(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            supabase.from("users").delete {
                filter { eq("id", id) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}