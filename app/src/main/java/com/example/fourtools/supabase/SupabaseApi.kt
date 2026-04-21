package com.example.fourtools.supabase

import com.example.fourtools.model.Barang
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.model.User
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface SupabaseApi {

    // USERS - dengan header schema "fourtools"
    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("users")
    suspend fun getUsers(@Query("select") select: String = "*"): Response<List<User>>

    // Parameters should include operator like "eq.123"
    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("users")
    suspend fun getUserByNis(
        @Query("nis") nis: String,
        @Query("password") password: String,
        @Query("select") select: String = "*"
    ): Response<List<User>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("users")
    suspend fun getUserById(
        @Query("id") id: String, // Changed to String for "eq.$id" format
        @Query("select") select: String = "*"
    ): Response<List<User>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @POST("users")
    suspend fun insertUser(@Body user: Map<String, Any>): Response<Void>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @PATCH("users")
    suspend fun updateUser(
        @Query("id") id: String, // Changed to String for "eq.$id" format
        @Body user: Map<String, Any>
    ): Response<Void>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @DELETE("users")
    suspend fun deleteUser(@Query("id") id: String): Response<Void>

    // ============================================================
    // BARANG - dengan header schema "fourtools"
    // ============================================================
    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("barang")
    suspend fun getBarang(@Query("select") select: String = "*"): Response<List<Barang>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("barang")
    suspend fun getBarangById(
        @Query("id") id: String, // Changed to String
        @Query("select") select: String = "*"
    ): Response<List<Barang>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("barang")
    suspend fun getBarangByCategory(
        @Query("kategori") kategori: String,
        @Query("select") select: String = "*"
    ): Response<List<Barang>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("barang")
    suspend fun searchBarang(
        @Query("or") or: String,
        @Query("select") select: String = "*"
    ): Response<List<Barang>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @POST("barang")
    suspend fun insertBarang(@Body barang: Map<String, Any>): Response<Void>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @PATCH("barang")
    suspend fun updateBarang(
        @Query("id") id: String,
        @Body barang: Map<String, Any>
    ): Response<Void>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @DELETE("barang")
    suspend fun deleteBarang(@Query("id") id: String): Response<Void>

    // ============================================================
    // PINJAM_REQUEST - dengan header schema "fourtools"
    // ============================================================
    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("pinjam_request")
    suspend fun getPinjamRequests(@Query("select") select: String = "*"): Response<List<PinjamRequest>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("pinjam_request")
    suspend fun getPinjamRequestById(
        @Query("id") id: String,
        @Query("select") select: String = "*"
    ): Response<List<PinjamRequest>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("pinjam_request")
    suspend fun getPinjamRequestsByStatus(
        @Query("status") status: String,
        @Query("select") select: String = "*"
    ): Response<List<PinjamRequest>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("pinjam_request")
    suspend fun getPinjamRequestsByUserId(
        @Query("user_id") userId: String,
        @Query("select") select: String = "*"
    ): Response<List<PinjamRequest>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("pinjam_request")
    suspend fun getPinjamRequestsByGuruId(
        @Query("guru_id") guruId: String,
        @Query("select") select: String = "*"
    ): Response<List<PinjamRequest>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @GET("pinjam_request")
    suspend fun getRequestByQrCode(
        @Query("qr_code") qrCode: String,
        @Query("select") select: String = "*"
    ): Response<List<PinjamRequest>>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @POST("pinjam_request")
    suspend fun insertPinjamRequest(@Body request: Map<String, Any>): Response<Void>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @PATCH("pinjam_request")
    suspend fun updatePinjamRequest(
        @Query("id") id: String,
        @Body request: Map<String, Any>
    ): Response<Void>

    @Headers("Accept-Profile: fourtools", "Content-Profile: fourtools")
    @DELETE("pinjam_request")
    suspend fun deletePinjamRequest(@Query("id") id: String): Response<Void>

    // ============================================================
    // STORAGE - Upload/Delete Image
    // ============================================================
    @Multipart
    @POST("storage/v1/object/{bucket}/{fileId}")
    suspend fun uploadImage(
        @Path("bucket") bucket: String,
        @Path("fileId") fileId: String,
        @Part file: MultipartBody.Part
    ): Response<ResponseBody>

    @DELETE("storage/v1/object/{bucket}/{fileId}")
    suspend fun deleteImage(
        @Path("bucket") bucket: String,
        @Path("fileId") fileId: String
    ): Response<Void>
}