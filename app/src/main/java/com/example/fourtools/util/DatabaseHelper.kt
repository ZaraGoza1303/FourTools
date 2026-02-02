package com.example.fourtools.util

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "sekolah.db"
        private const val DATABASE_VERSION = 1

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
        const val P_BARANG_ID = "barang_id" // Foreign Key ke TABLE_BARANG
        const val P_USER_ID = "user_id"     // Foreign Key ke TABLE_USER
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
        // 1. Create Table User
        val createTableUser = ("CREATE TABLE $TABLE_USER (" +
                "$U_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$U_NIS TEXT, $U_PASSWORD TEXT, $U_NAMA TEXT, " +
                "$U_ROLE TEXT, $U_JURUSAN TEXT)")

        // 2. Create Table Barang
        val createTableBarang = ("CREATE TABLE $TABLE_BARANG (" +
                "$B_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$B_NAMA TEXT, $B_LOKASI TEXT, $B_JUMLAH_TOTAL INTEGER, " +
                "$B_JUMLAH_TERSEDIA INTEGER, $B_STATUS TEXT, " +
                "$B_KATEGORI TEXT, $B_DESKRIPSI TEXT)")

        // 3. Create Table PinjamRequest (Dengan Foreign Key)
        val createTablePinjam = ("CREATE TABLE $TABLE_PINJAM (" +
                "$P_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$P_BARANG_ID INTEGER, " +
                "$P_USER_ID INTEGER, " +
                "$P_BARANG_NAMA TEXT, $P_USERNAME TEXT, " +
                "$P_JURUSAN_PEMINJAM TEXT, $P_JURUSAN_BARANG TEXT, " +
                "$P_JUMLAH INTEGER, $P_TANGGAL_PINJAM TEXT, " +
                "$P_TANGGAL_KEMBALI TEXT, $P_STATUS TEXT, $P_ALASAN TEXT, " +
                "FOREIGN KEY($P_BARANG_ID) REFERENCES $TABLE_BARANG($B_ID), " +
                "FOREIGN KEY($P_USER_ID) REFERENCES $TABLE_USER($U_ID))")

        db?.execSQL(createTableUser)
        db?.execSQL(createTableBarang)
        db?.execSQL(createTablePinjam)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_BARANG")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_PINJAM")
        onCreate(db)
    }

    fun selectAllUser(): Cursor {
        val db = this.writableDatabase
        val query = "SELECT * FROM ${TABLE_USER}"

        return db.rawQuery(query, null)
    }
}