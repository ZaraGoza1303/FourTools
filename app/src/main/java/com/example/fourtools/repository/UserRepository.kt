package com.example.fourtools.repository

import com.example.fourtools.model.User
import com.example.fourtools.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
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

    suspend fun getAllGuru(): List<User> = withContext(Dispatchers.IO) {
        try {
            supabase.from("users").select {
                filter { eq("role", "guru") }
            }.decodeList<User>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getGuruByJurusan(jur: String): List<User> = withContext(Dispatchers.IO) {
        try {
            supabase.from("users").select {
                filter {
                    eq("role", "guru")
                    eq("jurusan", jur)
                }
            }.decodeList<User>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getGuruById(id: String): User? = withContext(Dispatchers.IO) {
        try {
            supabase.from("users").select {
                filter {
                    eq("id", id)
                    eq("role", "guru")
                }
            }.decodeSingle<User>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateUser(user: User): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = supabase.from("users").select { filter { eq("id", user.id) } }.decodeSingle<User>()
            val updated = existing.copy(
                nama = user.nama,
                password = user.password,
                jurisdiction = user.jurisdiction
            )
            supabase.from("users").update(updated) {
                filter { eq("id", user.id) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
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