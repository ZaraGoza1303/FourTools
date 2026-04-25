package com.example.fourtools.repository

import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.supabase.SupabaseClient
import com.example.fourtools.util.DateTimeUtils
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PinjamRequestRepository {

    private val supabase = SupabaseClient.client

    suspend fun insertPinjamRequest(request: PinjamRequest): Result<Long> = withContext(Dispatchers.IO) {
        try {
            val insertRequest = request.copy(
                id = java.util.UUID.randomUUID().toString()
            )
            val response = supabase.from("pinjam_request").insert(insertRequest)
            android.util.Log.d("INSERT", response.toString())
            Result.success(1)
        } catch (e: Exception) {
            android.util.Log.e("INSERT_ERROR", e.message ?: "Unknown error")
            Result.failure(e)
        }
    }

    suspend fun getAllPinjamRequests(): List<PinjamRequest> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("PinjamRequestRepository", "Fetching all pinjam requests...")
            val result = supabase.from("pinjam_request").select().decodeList<PinjamRequest>()
            android.util.Log.d("PinjamRequestRepository", "Fetched ${result.size} pinjam requests")
            result
        } catch (e: Exception) {
            android.util.Log.e("PinjamRequestRepository", "Error getAllPinjamRequests: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getPinjamRequestsByStatus(status: String): List<PinjamRequest> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("PinjamRequestRepository", "Fetching pinjam requests by status: $status")
            val result = supabase.from("pinjam_request").select {
                filter { eq("status", status) }
            }.decodeList<PinjamRequest>()
            android.util.Log.d("PinjamRequestRepository", "Fetched ${result.size} pinjam requests for status $status")
            result
        } catch (e: Exception) {
            android.util.Log.e("PinjamRequestRepository", "Error getPinjamRequestsByStatus: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getPinjamRequestsByUserId(userId: String): List<PinjamRequest> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("PinjamRequestRepository", "Fetching pinjam requests by userId: $userId")
            val result = supabase.from("pinjam_request").select {
                filter { eq("user_id", userId) }
            }.decodeList<PinjamRequest>()
            android.util.Log.d("PinjamRequestRepository", "Fetched ${result.size} pinjam requests for userId $userId")
            result
        } catch (e: Exception) {
            android.util.Log.e("PinjamRequestRepository", "Error getPinjamRequestsByUserId: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getPinjamRequestById(id: String): PinjamRequest? = withContext(Dispatchers.IO) {
        try {
            supabase.from("pinjam_request").select {
                filter { eq("id", id) }
            }.decodeSingleOrNull<PinjamRequest>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getRequestsByGuruId(guruId: String): List<PinjamRequest> = withContext(Dispatchers.IO) {
        try {
            supabase.from("pinjam_request").select {
                filter { eq("guru_id", guruId) }
            }.decodeList<PinjamRequest>()
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getRequestByQrCode(qrCode: String): PinjamRequest? = withContext(Dispatchers.IO) {
        try {
            supabase.from("pinjam_request").select {
                filter { eq("qr_code", qrCode) }
            }.decodeSingleOrNull<PinjamRequest>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateRequestStatus(requestId: String, newStatus: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            supabase.from("pinjam_request").update(PinjamRequest(id = requestId, status = newStatus)) {
                filter { eq("id", requestId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approveRequestWithGuru(requestId: String, penanggungJawab: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = supabase.from("pinjam_request").select { filter { eq("id", requestId) } }.decodeSingle<PinjamRequest>()
            val updated = existing.copy(status = "guru_approved", penanggungJawab = penanggungJawab)
            supabase.from("pinjam_request").update(updated) {
                filter { eq("id", requestId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approveByAdminWithGuru(requestId: String, guruId: String, guruNama: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = supabase.from("pinjam_request").select { filter { eq("id", requestId) } }.decodeSingle<PinjamRequest>()
            val updated = existing.copy(
                status = "admin_approved",
                penanggungJawab = guruNama,
                guruId = guruId,
                guruNama = guruNama,
                adminApproved = true
            )
            supabase.from("pinjam_request").update(updated) {
                filter { eq("id", requestId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun approveByGuru(requestId: String, guruId: String, guruNama: String, qrCode: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("APPROVE_GURU", "Attempting approve for requestId: $requestId, guruId: $guruId, guruNama: $guruNama")
            
            val existing = supabase.from("pinjam_request").select {
                filter { eq("id", requestId) }
            }.decodeSingle<PinjamRequest>()
            
            val updated = existing.copy(
                status = "guru_approved",
                guruApproved = true,
                guruId = guruId,
                guruNama = guruNama,
                qrCode = qrCode
            )
            
            supabase.from("pinjam_request").update(updated) {
                filter { eq("id", requestId) }
            }
            android.util.Log.d("APPROVE_GURU", "Success! Request approved: $requestId")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("APPROVE_GURU_ERROR", "approveByGuru failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun updateStatusDiambil(requestId: String, tanggalDiambil: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = supabase.from("pinjam_request").select { filter { eq("id", requestId) } }.decodeSingle<PinjamRequest>()
            val updated = existing.copy(
                statusDiambil = "sudah_ambil",
                tanggalDiambil = tanggalDiambil,
                status = "taken"
            )
            supabase.from("pinjam_request").update(updated) {
                filter { eq("id", requestId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePinjamRequest(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            supabase.from("pinjam_request").delete {
                filter { eq("id", id) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPendingRequestsCount(): Int = withContext(Dispatchers.IO) {
        try {
            supabase.from("pinjam_request").select {
                filter { eq("status", "pending") }
            }.decodeList<PinjamRequest>().size
        } catch (e: Exception) {
            0
        }
    }

    suspend fun getApprovedRequestsCount(): Int = withContext(Dispatchers.IO) {
        try {
            val result = supabase.from("pinjam_request").select().decodeList<PinjamRequest>()
            result.count {
                it.status == "admin_approved" ||
                it.status == "guru_approved" ||
                it.status == "taken"
            }
        } catch (e: Exception) {
            0
        }
    }

    suspend fun getApprovedRequestsByUserId(userId: String): List<PinjamRequest> = withContext(Dispatchers.IO) {
        try {
            val now = java.time.Instant.now().toString()
            supabase.from("pinjam_request").select {
                filter {
                    eq("user_id", userId)
                    eq("status", "guru_approved")
                }
            }.decodeList<PinjamRequest>().filter { request ->
                request.tokenExpiresAt == null || request.tokenExpiresAt.isNotEmpty()
            }
        } catch (e: Exception) {
            android.util.Log.e("PinjamRequestRepository", "Error getApprovedRequestsByUserId: ${e.message}")
            emptyList()
        }
    }

    suspend fun approveByGuruWithToken(requestId: String, guruId: String, guruNama: String, qrCode: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("APPROVE_GURU", "Approving with token for requestId: $requestId")
            
            val existing = supabase.from("pinjam_request").select {
                filter { eq("id", requestId) }
            }.decodeSingle<PinjamRequest>()
            
            val expiryTime = java.time.Instant.now().plusSeconds(24 * 60 * 60)
            
            val updated = existing.copy(
                status = "guru_approved",
                guruApproved = true,
                guruId = guruId,
                guruNama = guruNama,
                qrCode = qrCode,
                tokenExpiresAt = expiryTime.toString()
            )
            
            supabase.from("pinjam_request").update(updated) {
                filter { eq("id", requestId) }
            }
            android.util.Log.d("APPROVE_GURU", "Success! Token expires at: ${expiryTime}")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("APPROVE_GURU_ERROR", "approveByGuruWithToken failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun validateAndTake(requestId: String, userId: String): TakeResult = withContext(Dispatchers.IO) {
        try {
            val request = supabase.from("pinjam_request").select {
                filter { eq("id", requestId) }
            }.decodeSingleOrNull<PinjamRequest>()

            if (request == null) {
                return@withContext TakeResult.Error("Request tidak ditemukan")
            }

            if (request.userId != userId) {
                return@withContext TakeResult.Error("Hanya peminta yang boleh mengambil barang ini")
            }

            if (request.status != "guru_approved") {
                return@withContext TakeResult.Error("Request belum disetujui guru")
            }

            if (request.tokenExpiresAt.isNullOrEmpty()) {
                return@withContext TakeResult.Error("Token tidak valid")
            }

            val expiryInstant = DateTimeUtils.parseInstant(request.tokenExpiresAt)
            val now = java.time.Instant.now()
            if (now.isAfter(expiryInstant)) {
                return@withContext TakeResult.Error("Token sudah expired")
            }

            if (request.status == "taken") {
                return@withContext TakeResult.Error("Barang sudah diambil")
            }

            val barang = supabase.from("barang").select {
                filter { eq("id", request.barangId) }
            }.decodeSingleOrNull<com.example.fourtools.model.Barang>()

            if (barang == null) {
                return@withContext TakeResult.Error("Barang tidak ditemukan")
            }

            if (barang.jumlahTersedia < request.jumlah) {
                return@withContext TakeResult.Error("Stok tidak cukup. Tersedia: ${barang.jumlahTersedia}")
            }

            val takenTime = java.time.Instant.now().toString()
            val updated = request.copy(
                status = "taken",
                statusDiambil = "sudah_ambil",
                takenAt = takenTime,
                takenBy = userId,
                tanggalDiambil = takenTime.substringBefore("T")
            )
            supabase.from("pinjam_request").update(updated) {
                filter { eq("id", requestId) }
            }

            val newStock = barang.jumlahTersedia - request.jumlah
            val updatedBarang = barang.copy(jumlahTersedia = newStock)
            supabase.from("barang").update(updatedBarang) {
                filter { eq("id", request.barangId) }
            }

            android.util.Log.d("VALIDATE_TAKE", "Success! Request taken: $requestId")
            TakeResult.Success(takenTime)
        } catch (e: Exception) {
            android.util.Log.e("VALIDATE_TAKE_ERROR", "validateAndTake failed: ${e.message}", e)
            TakeResult.Error(e.message ?: "Terjadi kesalahan")
        }
    }

    suspend fun confirmReturn(requestId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val request = supabase.from("pinjam_request").select {
                filter { eq("id", requestId) }
            }.decodeSingle<PinjamRequest>()

            if (request.status != "taken") {
                return@withContext Result.failure(Exception("Barang belum diambil"))
            }

            val updated = request.copy(
                status = "returned",
                statusDiambil = "dikembalikan"
            )
            supabase.from("pinjam_request").update(updated) {
                filter { eq("id", requestId) }
            }

            val barang = supabase.from("barang").select {
                filter { eq("id", request.barangId) }
            }.decodeSingle<com.example.fourtools.model.Barang>()

            val restoredStock = barang.jumlahTersedia + request.jumlah
            val updatedBarang = barang.copy(jumlahTersedia = restoredStock)
            supabase.from("barang").update(updatedBarang) {
                filter { eq("id", request.barangId) }
            }

            android.util.Log.d("CONFIRM_RETURN", "Success! Request returned: $requestId")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("CONFIRM_RETURN_ERROR", "confirmReturn failed: ${e.message}", e)
            Result.failure(e)
        }
    }
}

sealed class TakeResult {
    data class Success(val takenAt: String) : TakeResult()
    data class Error(val message: String) : TakeResult()
}
