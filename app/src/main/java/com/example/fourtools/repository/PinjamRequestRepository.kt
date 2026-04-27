package com.example.fourtools.repository

import com.example.fourtools.model.BuktiPengembalian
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

    suspend fun approveRequest(requestId: String, qrCode: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("APPROVE_ADMIN", "Approving request: $requestId")

            val existing = supabase.from("pinjam_request").select {
                filter { eq("id", requestId) }
            }.decodeSingle<PinjamRequest>()

            val expiryTime = java.time.Instant.now().plusSeconds(24 * 60 * 60)

            val updated = existing.copy(
                status = "approved",
                qrCode = qrCode,
                tokenExpiresAt = expiryTime.toString()
            )

            supabase.from("pinjam_request").update(updated) {
                filter { eq("id", requestId) }
            }
            android.util.Log.d("APPROVE_ADMIN", "Success! Token expires at: ${expiryTime}")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("APPROVE_ADMIN_ERROR", "approveRequest failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun rejectRequest(requestId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("REJECT_ADMIN", "Rejecting request: $requestId")

            val existing = supabase.from("pinjam_request").select {
                filter { eq("id", requestId) }
            }.decodeSingle<PinjamRequest>()

            val updated = existing.copy(status = "rejected")

            supabase.from("pinjam_request").update(updated) {
                filter { eq("id", requestId) }
            }
            android.util.Log.d("REJECT_ADMIN", "Success! Request rejected: $requestId")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("REJECT_ADMIN_ERROR", "rejectRequest failed: ${e.message}", e)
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
                it.status == "approved" || it.status == "taken"
            }
        } catch (e: Exception) {
            0
        }
    }

    suspend fun getApprovedRequestsByUserId(userId: String): List<PinjamRequest> = withContext(Dispatchers.IO) {
        try {
            supabase.from("pinjam_request").select {
                filter {
                    eq("user_id", userId)
                    eq("status", "approved")
                }
            }.decodeList<PinjamRequest>().filter { request ->
                request.tokenExpiresAt == null || request.tokenExpiresAt.isNotEmpty()
            }
        } catch (e: Exception) {
            android.util.Log.e("PinjamRequestRepository", "Error getApprovedRequestsByUserId: ${e.message}")
            emptyList()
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

            if (request.status != "approved") {
                return@withContext TakeResult.Error("Request belum disetujui admin")
            }

            if (request.tokenExpiresAt.isNullOrEmpty()) {
                return@withContext TakeResult.Error("Token tidak valid")
            }

            val now = java.time.Instant.now()
            val expiryInstant = DateTimeUtils.parseInstant(request.tokenExpiresAt)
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

            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val formattedDate = sdf.format(java.util.Date.from(now))
            val updated = request.copy(
                status = "taken",
                statusDiambil = "sudah_ambil",
                takenAt = now.toString(),
                takenBy = userId,
                tanggalDiambil = formattedDate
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
            TakeResult.Success(now.toString())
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

    suspend fun submitReturnProof(
        requestId: String,
        userId: String,
        buktiFotoUrl: String,
        kondisiBarang: String,
        catatan: String?
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("SUBMIT_RETURN_PROOF", "Submitting return proof for request: $requestId")

            val bukti = BuktiPengembalian(
                id = java.util.UUID.randomUUID().toString(),
                requestId = requestId,
                userId = userId,
                buktiFotoUrl = buktiFotoUrl,
                kondisiBarang = kondisiBarang,
                catatanPengembalian = catatan
            )
            supabase.from("bukti_pengembalian").insert(bukti)

            val existing = supabase.from("pinjam_request").select {
                filter { eq("id", requestId) }
            }.decodeSingle<PinjamRequest>()

            val updated = existing.copy(status = "waiting_confirmation")
            supabase.from("pinjam_request").update(updated) {
                filter { eq("id", requestId) }
            }

            android.util.Log.d("SUBMIT_RETURN_PROOF", "Success!")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("SUBMIT_RETURN_PROOF_ERROR", "submitReturnProof failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun confirmReturnByAdmin(requestId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("CONFIRM_RETURN_ADMIN", "Confirming return by admin for request: $requestId")

            val request = supabase.from("pinjam_request").select {
                filter { eq("id", requestId) }
            }.decodeSingle<PinjamRequest>()

            if (request.status != "waiting_confirmation") {
                return@withContext Result.failure(Exception("Status bukan waiting_confirmation"))
            }

            val now = java.time.Instant.now()
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val formattedDate = sdf.format(java.util.Date.from(now))
            val updated = request.copy(
                status = "returned",
                statusDiambil = "dikembalikan",
                tanggalKembali = formattedDate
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

            android.util.Log.d("CONFIRM_RETURN_ADMIN", "Success!")
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("CONFIRM_RETURN_ADMIN_ERROR", "confirmReturnByAdmin failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getBuktiPengembalianByRequestId(requestId: String): BuktiPengembalian? = withContext(Dispatchers.IO) {
        try {
            supabase.from("bukti_pengembalian").select {
                filter { eq("request_id", requestId) }
            }.decodeSingleOrNull<BuktiPengembalian>()
        } catch (e: Exception) {
            android.util.Log.e("GET_BUKTI_ERROR", "getBuktiPengembalianByRequestId failed: ${e.message}", e)
            null
        }
    }
}

sealed class TakeResult {
    data class Success(val takenAt: String) : TakeResult()
    data class Error(val message: String) : TakeResult()
}