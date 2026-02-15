package com.example.fourtools.util
import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.fourtools.model.Barang
import com.example.fourtools.model.PinjamRequest
import com.example.fourtools.model.User

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "sekolah.db"
        private const val DATABASE_VERSION = 3

        // Tabel User
        const val TABLE_USER = "users"
        const val U_ID = "id"
        const val U_NIS = "nis"
        const val U_PASSWORD = "password"
        const val U_NAMA = "nama"
        const val U_ROLE = "role"
        const val U_JURUSAN = "jurusan"

        // Tabel Barang
        const val TABLE_BARANG = "barang"
        const val B_ID = "id"
        const val B_GAMBAR = "gambar"
        const val B_NAMA = "nama"
        const val B_LOKASI = "lokasi"
        const val B_JUMLAH_TOTAL = "jumlah_total"
        const val B_JUMLAH_TERSEDIA = "jumlah_tersedia"
        const val B_STATUS = "status"
        const val B_KATEGORI = "kategori"
        const val B_DESKRIPSI = "deskripsi"

        // Tabel PinjamRequest
        const val TABLE_PINJAM = "pinjam_request"
        const val P_ID = "id"
        const val P_BARANG_ID = "barang_id"
        const val P_USER_ID = "user_id"
        const val P_BARANG_NAMA = "barang_nama"
        const val P_USERNAME = "username"
        const val P_JURUSAN_PEMINJAM = "jurusan_peminjam"
        const val P_JURUSAN_BARANG = "jurusan_barang"
        const val P_JUMLAH = "jumlah"
        const val P_TANGGAL_PINJAM = "tanggal_peminjam"
        const val P_TANGGAL_KEMBALI = "tanggal_kembali"
        const val P_STATUS = "status"
        const val P_ALASAN = "alasan"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableUser = ("""
            CREATE TABLE $TABLE_USER (
                $U_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $U_NIS TEXT UNIQUE,
                $U_PASSWORD TEXT,
                $U_NAMA TEXT,
                $U_ROLE TEXT,
                $U_JURUSAN TEXT
            )
        """.trimIndent())

        val createTableBarang = ("""
            CREATE TABLE $TABLE_BARANG (
                $B_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $B_GAMBAR TEXT,
                $B_NAMA TEXT,
                $B_LOKASI TEXT,
                $B_JUMLAH_TOTAL INTEGER,
                $B_JUMLAH_TERSEDIA INTEGER,
                $B_STATUS TEXT,
                $B_KATEGORI TEXT,
                $B_DESKRIPSI TEXT
            )
        """.trimIndent())

        val createTablePinjam = ("""
            CREATE TABLE $TABLE_PINJAM (
                $P_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $P_BARANG_ID INTEGER,
                $P_USER_ID INTEGER,
                $P_BARANG_NAMA TEXT,
                $P_USERNAME TEXT,
                $P_JURUSAN_PEMINJAM TEXT,
                $P_JURUSAN_BARANG TEXT,
                $P_JUMLAH INTEGER,
                $P_TANGGAL_PINJAM TEXT,
                $P_TANGGAL_KEMBALI TEXT,
                $P_STATUS TEXT DEFAULT 'pending',
                $P_ALASAN TEXT,
                FOREIGN KEY($P_BARANG_ID) REFERENCES $TABLE_BARANG($B_ID),
                FOREIGN KEY($P_USER_ID) REFERENCES $TABLE_USER($U_ID)
            )
        """.trimIndent())

        db?.execSQL(createTableUser)
        db?.execSQL(createTableBarang)
        db?.execSQL(createTablePinjam)

        // Insert sample data menggunakan db yang sama
        db?.let { insertSampleDataDirectly(it) }
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // Hanya drop jika versi lama lebih kecil dari 2
        if (oldVersion < 2) {
            db?.execSQL("DROP TABLE IF EXISTS $TABLE_PINJAM")
            db?.execSQL("DROP TABLE IF EXISTS $TABLE_BARANG")
            db?.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
            onCreate(db)
        } else {
            // Untuk versi 2 ke atas, hanya upgrade tanpa menghapus data
            if (oldVersion < 3) {
                // Tambahkan logika upgrade untuk versi 3 jika ada
            }
        }
    }

    private fun insertSampleDataDirectly(db: SQLiteDatabase) {
        try {
            // Insert admin user
            val adminValues = ContentValues().apply {
                put(U_NIS, "2425120607")
                put(U_PASSWORD, "admin123")
                put(U_NAMA, "Administrator")
                put(U_ROLE, "admin")
                put(U_JURUSAN, "Administrasi")
            }
            db.insert(TABLE_USER, null, adminValues)

            // Insert regular users
            val userValues = ContentValues().apply {
                put(U_NIS, "2425120608")
                put(U_PASSWORD, "sawit")
                put(U_NAMA, "Budi Santoso")
                put(U_ROLE, "user")
                put(U_JURUSAN, "Rekayasa Perangkat Lunak")
            }
            db.insert(TABLE_USER, null, userValues)

            // Insert barang samples
            val barangList = listOf(
                Barang(
                    gambar = "",
                    nama = "Proyektor LCD Epson",
                    lokasi = "Lab Komputer 1",
                    jumlahTotal = 5,
                    jumlahTersedia = 3,
                    status = "tersedia",
                    kategori = "Elektronik",
                    deskripsi = "Proyektor resolusi tinggi untuk presentasi"
                ),
                Barang(
                    gambar = "",
                    nama = "Laptop Acer Aspire 5",
                    lokasi = "Perpustakaan",
                    jumlahTotal = 4,
                    jumlahTersedia = 2,
                    status = "tersedia",
                    kategori = "Elektronik",
                    deskripsi = "Laptop core i5, RAM 8GB"
                ),
                Barang(
                    gambar = "",
                    nama = "Mikroskop Digital",
                    lokasi = "Lab Biologi",
                    jumlahTotal = 4,
                    jumlahTersedia = 4,
                    status = "tersedia",
                    kategori = "Lab",
                    deskripsi = "Mikroskop dengan kamera digital"
                ),
                Barang(
                    gambar = "",
                    nama = "Bola Basket",
                    lokasi = "Gudang Olahraga",
                    jumlahTotal = 10,
                    jumlahTersedia = 8,
                    status = "tersedia",
                    kategori = "Olahraga",
                    deskripsi = "Bola basket ukuran standar"
                ),
                Barang(
                    gambar = "",
                    nama = "Multimeter Digital",
                    lokasi = "Lab Elektro",
                    jumlahTotal = 6,
                    jumlahTersedia = 5,
                    status = "tersedia",
                    kategori = "Elektronik",
                    deskripsi = "Alat ukur listrik digital"
                )
            )

            barangList.forEach { barang ->
                val values = ContentValues().apply {
                    put(B_GAMBAR, barang.gambar)
                    put(B_NAMA, barang.nama)
                    put(B_LOKASI, barang.lokasi)
                    put(B_JUMLAH_TOTAL, barang.jumlahTotal)
                    put(B_JUMLAH_TERSEDIA, barang.jumlahTersedia)
                    put(B_STATUS, barang.status)
                    put(B_KATEGORI, barang.kategori)
                    put(B_DESKRIPSI, barang.deskripsi)
                }
                db.insert(TABLE_BARANG, null, values)
            }

            // Insert sample pinjam requests
            val pinjamRequests = listOf(
                PinjamRequest(
                    barangId = 1,
                    userId = 2,
                    barangNama = "Proyektor LCD Epson",
                    username = "Budi Santoso",
                    jurusanPeminjam = "Rekayasa Perangkat Lunak",
                    jumlah = 1,
                    tanggalPinjam = "2024-01-15",
                    tanggalKembali = "2024-01-20",
                    status = "pending",
                    alasan = "Untuk presentasi project akhir"
                ),
                PinjamRequest(
                    barangId = 2,
                    userId = 2,
                    barangNama = "Laptop Acer Aspire 5",
                    username = "Budi Santoso",
                    jurusanPeminjam = "Rekayasa Perangkat Lunak",
                    jumlah = 1,
                    tanggalPinjam = "2024-01-10",
                    tanggalKembali = "2024-01-17",
                    status = "approved",
                    alasan = "Mengerjakan tugas pemrograman"
                )
            )

            pinjamRequests.forEach { request ->
                val values = ContentValues().apply {
                    put(P_BARANG_ID, request.barangId)
                    put(P_USER_ID, request.userId)
                    put(P_BARANG_NAMA, request.barangNama)
                    put(P_USERNAME, request.username)
                    put(P_JURUSAN_PEMINJAM, request.jurusanPeminjam)
                    put(P_JUMLAH, request.jumlah)
                    put(P_TANGGAL_PINJAM, request.tanggalPinjam)
                    put(P_TANGGAL_KEMBALI, request.tanggalKembali)
                    put(P_STATUS, request.status)
                    put(P_ALASAN, request.alasan)
                }
                db.insert(TABLE_PINJAM, null, values)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // User operations
    fun insertUser(user: User): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(U_NIS, user.nis)
            put(U_PASSWORD, user.password)
            put(U_NAMA, user.nama)
            put(U_ROLE, user.role)
            put(U_JURUSAN, user.jurusan)
        }
        return db.insert(TABLE_USER, null, values)
    }

    fun getUser(nis: String, password: String): User? {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_USER WHERE $U_NIS = ? AND $U_PASSWORD = ?"
        val cursor = db.rawQuery(query, arrayOf(nis, password))

        return if (cursor.moveToFirst()) {
            User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(U_ID)),
                nis = cursor.getString(cursor.getColumnIndexOrThrow(U_NIS)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(U_PASSWORD)),
                nama = cursor.getString(cursor.getColumnIndexOrThrow(U_NAMA)),
                role = cursor.getString(cursor.getColumnIndexOrThrow(U_ROLE)),
                jurusan = cursor.getString(cursor.getColumnIndexOrThrow(U_JURUSAN))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun getAllUsers(): List<User> {
        val users = mutableListOf<User>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USER", null)

        while (cursor.moveToNext()) {
            val user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(U_ID)),
                nis = cursor.getString(cursor.getColumnIndexOrThrow(U_NIS)),
                password = cursor.getString(cursor.getColumnIndexOrThrow(U_PASSWORD)),
                nama = cursor.getString(cursor.getColumnIndexOrThrow(U_NAMA)),
                role = cursor.getString(cursor.getColumnIndexOrThrow(U_ROLE)),
                jurusan = cursor.getString(cursor.getColumnIndexOrThrow(U_JURUSAN))
            )
            users.add(user)
        }
        cursor.close()
        return users
    }

    // Barang operations
    fun insertBarang(barang: Barang): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(B_GAMBAR, barang.gambar)  //  Tambah field gambar
            put(B_NAMA, barang.nama)
            put(B_LOKASI, barang.lokasi)
            put(B_JUMLAH_TOTAL, barang.jumlahTotal)
            put(B_JUMLAH_TERSEDIA, barang.jumlahTersedia)
            put(B_STATUS, barang.status)
            put(B_KATEGORI, barang.kategori)
            put(B_DESKRIPSI, barang.deskripsi)
        }
        return db.insert(TABLE_BARANG, null, values)
    }

    fun getAllBarang(): List<Barang> {
        val barangList = mutableListOf<Barang>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_BARANG ORDER BY $B_ID DESC", null)

        while (cursor.moveToNext()) {
            val barang = Barang(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(B_ID)),
                gambar = cursor.getString(cursor.getColumnIndexOrThrow(B_GAMBAR)),
                nama = cursor.getString(cursor.getColumnIndexOrThrow(B_NAMA)),
                lokasi = cursor.getString(cursor.getColumnIndexOrThrow(B_LOKASI)),
                jumlahTotal = cursor.getInt(cursor.getColumnIndexOrThrow(B_JUMLAH_TOTAL)),
                jumlahTersedia = cursor.getInt(cursor.getColumnIndexOrThrow(B_JUMLAH_TERSEDIA)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(B_STATUS)),
                kategori = cursor.getString(cursor.getColumnIndexOrThrow(B_KATEGORI)),
                deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(B_DESKRIPSI))
            )
            barangList.add(barang)
        }
        cursor.close()
        return barangList
    }

    fun getBarangById(id: Int): Barang? {
        val db = this.readableDatabase
        val query = "SELECT * FROM $TABLE_BARANG WHERE $B_ID = ?"
        val cursor = db.rawQuery(query, arrayOf(id.toString()))

        return if (cursor.moveToFirst()) {
            Barang(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(B_ID)),
                gambar = cursor.getString(cursor.getColumnIndexOrThrow(B_GAMBAR)),
                nama = cursor.getString(cursor.getColumnIndexOrThrow(B_NAMA)),
                lokasi = cursor.getString(cursor.getColumnIndexOrThrow(B_LOKASI)),
                jumlahTotal = cursor.getInt(cursor.getColumnIndexOrThrow(B_JUMLAH_TOTAL)),
                jumlahTersedia = cursor.getInt(cursor.getColumnIndexOrThrow(B_JUMLAH_TERSEDIA)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(B_STATUS)),
                kategori = cursor.getString(cursor.getColumnIndexOrThrow(B_KATEGORI)),
                deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(B_DESKRIPSI))
            )
        } else {
            null
        }.also { cursor.close() }
    }

    fun getBarangByCategory(kategori: String): List<Barang> {
        val barangList = mutableListOf<Barang>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_BARANG WHERE $B_KATEGORI = ? ORDER BY $B_ID DESC",
            arrayOf(kategori)
        )

        while (cursor.moveToNext()) {
            val barang = Barang(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(B_ID)),
                gambar = cursor.getString(cursor.getColumnIndexOrThrow(B_GAMBAR)),
                nama = cursor.getString(cursor.getColumnIndexOrThrow(B_NAMA)),
                lokasi = cursor.getString(cursor.getColumnIndexOrThrow(B_LOKASI)),
                jumlahTotal = cursor.getInt(cursor.getColumnIndexOrThrow(B_JUMLAH_TOTAL)),
                jumlahTersedia = cursor.getInt(cursor.getColumnIndexOrThrow(B_JUMLAH_TERSEDIA)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(B_STATUS)),
                kategori = cursor.getString(cursor.getColumnIndexOrThrow(B_KATEGORI)),
                deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(B_DESKRIPSI))
            )
            barangList.add(barang)
        }
        cursor.close()
        return barangList
    }

    fun getCountBarangByCategory(category: String): Int{
        val db = this.readableDatabase
        var totalBarang = 0
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_BARANG WHERE $B_KATEGORI = ?", arrayOf(category)
        )

        if(cursor.moveToFirst()){
            totalBarang = cursor.getInt(0)
        }
        cursor.close()

        return totalBarang
    }

    fun searchBarang(query: String): List<Barang> {
        val barangList = mutableListOf<Barang>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_BARANG WHERE $B_NAMA LIKE ? OR $B_DESKRIPSI LIKE ? ORDER BY $B_ID DESC",
            arrayOf("%$query%", "%$query%")
        )

        while (cursor.moveToNext()) {
            val barang = Barang(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(B_ID)),
                gambar = cursor.getString(cursor.getColumnIndexOrThrow(B_GAMBAR)),
                nama = cursor.getString(cursor.getColumnIndexOrThrow(B_NAMA)),
                lokasi = cursor.getString(cursor.getColumnIndexOrThrow(B_LOKASI)),
                jumlahTotal = cursor.getInt(cursor.getColumnIndexOrThrow(B_JUMLAH_TOTAL)),
                jumlahTersedia = cursor.getInt(cursor.getColumnIndexOrThrow(B_JUMLAH_TERSEDIA)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(B_STATUS)),
                kategori = cursor.getString(cursor.getColumnIndexOrThrow(B_KATEGORI)),
                deskripsi = cursor.getString(cursor.getColumnIndexOrThrow(B_DESKRIPSI))
            )
            barangList.add(barang)
        }
        cursor.close()
        return barangList
    }

    fun updateBarang(barang: Barang): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(B_GAMBAR, barang.gambar)  // ✅ FIXED: Tambah field gambar
            put(B_NAMA, barang.nama)
            put(B_LOKASI, barang.lokasi)
            put(B_JUMLAH_TOTAL, barang.jumlahTotal)
            put(B_JUMLAH_TERSEDIA, barang.jumlahTersedia)
            put(B_STATUS, barang.status)
            put(B_KATEGORI, barang.kategori)
            put(B_DESKRIPSI, barang.deskripsi)
        }

        // Update berdasarkan ID
        val result = db.update(TABLE_BARANG, values, "$B_ID = ?", arrayOf(barang.id.toString()))
        return result > 0
    }

    fun updateBarangStok(id: Int, jumlahDipinjam: Int): Boolean {
        val db = this.writableDatabase
        val cursor = db.rawQuery(
            "SELECT $B_JUMLAH_TERSEDIA FROM $TABLE_BARANG WHERE $B_ID = ?",
            arrayOf(id.toString())
        )

        return if (cursor.moveToFirst()) {
            val jumlahTersedia = cursor.getInt(0)
            if (jumlahTersedia >= jumlahDipinjam) {
                val newJumlahTersedia = jumlahTersedia - jumlahDipinjam
                val values = ContentValues().apply {
                    put(B_JUMLAH_TERSEDIA, newJumlahTersedia)
                }
                db.update(TABLE_BARANG, values, "$B_ID = ?", arrayOf(id.toString())) > 0
            } else {
                false
            }
        } else {
            false
        }.also { cursor.close() }
    }

    fun deleteBarang(id: Int): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_BARANG, "$B_ID = ?", arrayOf(id.toString()))
        db.close()

        return result > 0
    }

    // PinjamRequest operations
    fun getAllPinjamRequests(): List<PinjamRequest> {
        val requests = mutableListOf<PinjamRequest>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PINJAM ORDER BY $P_ID DESC", null)

        while (cursor.moveToNext()) {
            val request = PinjamRequest(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(P_ID)),
                barangId = cursor.getInt(cursor.getColumnIndexOrThrow(P_BARANG_ID)),
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(P_USER_ID)),
                barangNama = cursor.getString(cursor.getColumnIndexOrThrow(P_BARANG_NAMA)),
                username = cursor.getString(cursor.getColumnIndexOrThrow(P_USERNAME)),
                jurusanPeminjam = cursor.getString(cursor.getColumnIndexOrThrow(P_JURUSAN_PEMINJAM)),
                jumlah = cursor.getInt(cursor.getColumnIndexOrThrow(P_JUMLAH)),
                tanggalPinjam = cursor.getString(cursor.getColumnIndexOrThrow(P_TANGGAL_PINJAM)),
                tanggalKembali = cursor.getString(cursor.getColumnIndexOrThrow(P_TANGGAL_KEMBALI)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(P_STATUS)),
                alasan = cursor.getString(cursor.getColumnIndexOrThrow(P_ALASAN))
            )
            requests.add(request)
        }
        cursor.close()
        return requests
    }

    fun getPinjamRequestsByStatus(status: String): List<PinjamRequest> {
        val requests = mutableListOf<PinjamRequest>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_PINJAM WHERE $P_STATUS = ? ORDER BY $P_ID DESC",
            arrayOf(status)
        )

        while (cursor.moveToNext()) {
            val request = PinjamRequest(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(P_ID)),
                barangId = cursor.getInt(cursor.getColumnIndexOrThrow(P_BARANG_ID)),
                userId = cursor.getInt(cursor.getColumnIndexOrThrow(P_USER_ID)),
                barangNama = cursor.getString(cursor.getColumnIndexOrThrow(P_BARANG_NAMA)),
                username = cursor.getString(cursor.getColumnIndexOrThrow(P_USERNAME)),
                jurusanPeminjam = cursor.getString(cursor.getColumnIndexOrThrow(P_JURUSAN_PEMINJAM)),
                jumlah = cursor.getInt(cursor.getColumnIndexOrThrow(P_JUMLAH)),
                tanggalPinjam = cursor.getString(cursor.getColumnIndexOrThrow(P_TANGGAL_PINJAM)),
                tanggalKembali = cursor.getString(cursor.getColumnIndexOrThrow(P_TANGGAL_KEMBALI)),
                status = cursor.getString(cursor.getColumnIndexOrThrow(P_STATUS)),
                alasan = cursor.getString(cursor.getColumnIndexOrThrow(P_ALASAN))
            )
            requests.add(request)
        }
        cursor.close()
        return requests
    }

    fun insertPinjamRequest(request: PinjamRequest): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(P_BARANG_ID, request.barangId)
            put(P_USER_ID, request.userId)
            put(P_BARANG_NAMA, request.barangNama)
            put(P_USERNAME, request.username)
            put(P_JURUSAN_PEMINJAM, request.jurusanPeminjam)
            put(P_JUMLAH, request.jumlah)
            put(P_TANGGAL_PINJAM, request.tanggalPinjam)
            put(P_TANGGAL_KEMBALI, request.tanggalKembali)
            put(P_STATUS, request.status)
            put(P_ALASAN, request.alasan)
        }
        return db.insert(TABLE_PINJAM, null, values)
    }

    fun updateRequestStatus(requestId: Int, newStatus: String): Boolean {
        val db = this.writableDatabase
        var success = false

        db.beginTransaction()
        try {
            //  Ambil data pinjaman untuk tahu BarangID, Jumlah, dan Status saat ini
            val cursor = db.rawQuery(
                "SELECT $P_BARANG_ID, $P_JUMLAH, $P_STATUS FROM $TABLE_PINJAM WHERE $P_ID = ?",
                arrayOf(requestId.toString())
            )

            if (cursor.moveToFirst()) {
                val barangId = cursor.getInt(0)
                val jumlahDipinjam = cursor.getInt(1)
                val statusLama = cursor.getString(2)

                // Jalankan Update Status
                val values = ContentValues().apply { put(P_STATUS, newStatus) }
                val updateResult = db.update(TABLE_PINJAM, values, "$P_ID = ?", arrayOf(requestId.toString()))

                if (updateResult > 0) {
                    // KONDISI A: Disetujui (Pending -> Approved)
                    if (statusLama == "pending" && newStatus == "approved") {
                        db.execSQL(
                            "UPDATE $TABLE_BARANG SET $B_JUMLAH_TERSEDIA = $B_JUMLAH_TERSEDIA - ? WHERE $B_ID = ?",
                            arrayOf(jumlahDipinjam, barangId)
                        )
                    }

                    // KONDISI B: Dikembalikan (Approved -> Returned)
                    else if (statusLama == "approved" && newStatus == "returned") {
                        db.execSQL(
                            "UPDATE $TABLE_BARANG SET $B_JUMLAH_TERSEDIA = $B_JUMLAH_TERSEDIA + ? WHERE $B_ID = ?",
                            arrayOf(jumlahDipinjam, barangId)
                        )
                    }

                    db.setTransactionSuccessful()
                    success = true
                }
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            db.endTransaction()
        }
        return success
    }

    fun deletePinjamRequest(id: Int): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_PINJAM, "$P_ID = ?", arrayOf(id.toString()))
        db.close()

        return result > 0
    }

    // Statistics
    fun getTotalBarangCount(): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_BARANG", null)
        return if (cursor.moveToFirst()) {
            cursor.getInt(0)
        } else {
            0
        }.also { cursor.close() }
    }

    fun getPendingRequestsCount(): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_PINJAM WHERE $P_STATUS = 'pending'",
            null
        )
        return if (cursor.moveToFirst()) {
            cursor.getInt(0)
        } else {
            0
        }.also { cursor.close() }
    }

    fun getApprovedRequestsCount(): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_PINJAM WHERE $P_STATUS = 'approved'",
            null
        )
        return if (cursor.moveToFirst()) {
            cursor.getInt(0)
        } else {
            0
        }.also { cursor.close() }
    }
}