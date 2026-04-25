package com.example.fourtools.repository

import com.example.fourtools.model.Barang
import com.example.fourtools.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object BarangRepository {

    private val supabase = SupabaseClient.client

    suspend fun insertBarang(barang: Barang): Result<Long> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("BarangRepo", "=== START INSERT ===")
            android.util.Log.d("BarangRepo", "Input: nama=${barang.nama}, kategori=${barang.kategori}")
            
            val newId = java.util.UUID.randomUUID().toString()
            android.util.Log.d("BarangRepo", "Generated ID: $newId")
            
            val insertBarang = barang.copy(
                id = newId,
                nama = barang.nama,
                lokasi = barang.lokasi,
                jumlahTotal = barang.jumlahTotal,
                jumlahTersedia = barang.jumlahTersedia,
                status = barang.status,
                kategori = barang.kategori,
                deskripsi = barang.deskripsi,
                gambar = barang.gambar,
                guruId = barang.guruId,
                guruNama = barang.guruNama
            )
            android.util.Log.d("BarangRepo", "Data ready, calling Supabase...")
            
            val response = supabase.from("barang").insert(insertBarang)
            android.util.Log.d("BarangRepo", "Response: $response")
            android.util.Log.d("BarangRepo", "=== INSERT SUCCESS ===")
            Result.success(1)
        } catch (e: Exception) {
            android.util.Log.e("BarangRepo", "=== INSERT FAILED ===")
            android.util.Log.e("BarangRepo", "Error: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getBarangById(id: String): Barang? = withContext(Dispatchers.IO) {
        try {
            supabase.from("barang").select {
                filter {
                    eq("id", id)
                }
            }.decodeSingle<Barang>()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getAllBarang(): List<Barang> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("BarangRepository", "Fetching all barang...")
            val result = supabase.from("barang").select().decodeList<Barang>()
            android.util.Log.d("BarangRepository", "Fetched ${result.size} barang")
            result
        } catch (e: Exception) {
            android.util.Log.e("BarangRepository", "Error getAllBarang: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getBarangByCategory(kategori: String): List<Barang> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("BarangRepository", "Fetching barang by category: $kategori")
            val result = supabase.from("barang").select {
                filter {
                    eq("kategori", kategori)
                }
            }.decodeList<Barang>()
            android.util.Log.d("BarangRepository", "Fetched ${result.size} barang for category $kategori")
            result
        } catch (e: Exception) {
            android.util.Log.e("BarangRepository", "Error getBarangByCategory: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun getCountBarangByCategory(kategori: String): Int = withContext(Dispatchers.IO) {
        try {
            supabase.from("barang").select {
                filter {
                    eq("kategori", kategori)
                }
            }.decodeList<Barang>().size
        } catch (e: Exception) {
            0
        }
    }

    suspend fun searchBarang(query: String): List<Barang> = withContext(Dispatchers.IO) {
        try {
            android.util.Log.d("BarangRepository", "Searching barang: $query")
            val result = supabase.from("barang").select {
                filter {
                    ilike("nama", "%$query%")
                }
            }.decodeList<Barang>()
            android.util.Log.d("BarangRepository", "Search found ${result.size} barang")
            result
        } catch (e: Exception) {
            android.util.Log.e("BarangRepository", "Error searchBarang: ${e.message}")
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun updateBarang(barang: Barang): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val existing = supabase.from("barang").select {
                filter { eq("id", barang.id) }
            }.decodeSingle<Barang>()
            
            val oldImageUrl = existing.gambar
            val newImageUrl = barang.gambar
            
            if (!oldImageUrl.isNullOrEmpty() && oldImageUrl != newImageUrl) {
                val fileName = oldImageUrl.substringAfterLast("/")
                try {
                    supabase.storage.from("barang-images").delete(fileName)
                    android.util.Log.d("BarangRepository", "Gambar lama dihapus: $fileName")
                } catch (e: Exception) {
                    android.util.Log.w("BarangRepository", "Gagal hapus gambar lama: ${e.message}")
                }
            }
            
            val updated = existing.copy(
                nama = barang.nama,
                lokasi = barang.lokasi,
                jumlahTotal = barang.jumlahTotal,
                jumlahTersedia = barang.jumlahTersedia,
                status = barang.status,
                kategori = barang.kategori,
                deskripsi = barang.deskripsi,
                gambar = barang.gambar,
                guruId = barang.guruId,
                guruNama = barang.guruNama
            )
            
            supabase.from("barang").update(updated) {
                filter { eq("id", barang.id) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("BarangRepository", "Error updateBarang: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun deleteBarang(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val barang = supabase.from("barang").select {
                filter { eq("id", id) }
            }.decodeSingle<Barang>()

            val gambarUrl = barang.gambar
            if (!gambarUrl.isNullOrEmpty()) {
                val fileName = gambarUrl.substringAfterLast("/")
                try {
                    supabase.storage.from("barang-images").delete(fileName)
                } catch (e: Exception) {
                    android.util.Log.w("BarangRepository", "Gagal hapus gambar: ${e.message}")
                }
            }

            supabase.from("barang").delete {
                filter { eq("id", id) }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("BarangRepository", "Error deleteBarang: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun getTotalBarangCount(): Int = withContext(Dispatchers.IO) {
        try {
            supabase.from("barang").select().decodeList<Barang>().size
        } catch (e: Exception) {
            0
        }
    }

    suspend fun updateStock(barangId: String, delta: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val barang = supabase.from("barang").select {
                filter { eq("id", barangId) }
            }.decodeSingle<Barang>()

            val newStock = barang.jumlahTersedia + delta
            if (newStock < 0) {
                return@withContext Result.failure(Exception("Stok tidak cukup"))
            }
            if (newStock > barang.jumlahTotal) {
                return@withContext Result.failure(Exception("Stok tidak boleh melebihi total"))
            }

            val updated = barang.copy(jumlahTersedia = newStock)
            supabase.from("barang").update(updated) {
                filter { eq("id", barangId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            android.util.Log.e("BarangRepository", "Error updateStock: ${e.message}")
            Result.failure(e)
        }
    }
}