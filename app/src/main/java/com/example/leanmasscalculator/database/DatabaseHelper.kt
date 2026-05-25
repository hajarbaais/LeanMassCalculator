package com.example.leanmasscalculator.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.leanmasscalculator.model.LbmRecord
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "leanmass.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE,
                password TEXT
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                sexe TEXT,
                poids REAL,
                taille REAL,
                lbm REAL,
                date TEXT
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS records")
        onCreate(db)
    }

    // ── USERS ──────────────────────────────────────────

    fun insertUser(username: String, password: String): Boolean {
        val cv = ContentValues().apply {
            put("username", username)
            put("password", password)
        }
        return writableDatabase.insert("users", null, cv) != -1L
    }

    fun checkUser(username: String, password: String): Boolean {
        val cursor = readableDatabase.query(
            "users", null,
            "username=? AND password=?",
            arrayOf(username, password),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun userExists(username: String): Boolean {
        val cursor = readableDatabase.query(
            "users", null,
            "username=?",
            arrayOf(username),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getUserId(username: String): Int {
        val cursor = readableDatabase.query(
            "users", arrayOf("id"),
            "username=?",
            arrayOf(username),
            null, null, null
        )
        var id = -1
        if (cursor.moveToFirst()) id = cursor.getInt(0)
        cursor.close()
        return id
    }

    // ── RECORDS ────────────────────────────────────────

    fun insertRecord(userId: Int, sexe: String, poids: Double, taille: Double, lbm: Double): Boolean {
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val cv = ContentValues().apply {
            put("user_id", userId)
            put("sexe", sexe)
            put("poids", poids)
            put("taille", taille)
            put("lbm", lbm)
            put("date", date)
        }
        return writableDatabase.insert("records", null, cv) != -1L
    }

    fun getRecords(userId: Int): List<LbmRecord> {
        val list = mutableListOf<LbmRecord>()
        val cursor = readableDatabase.query(
            "records", null,
            "user_id=?",
            arrayOf(userId.toString()),
            null, null, "id DESC"
        )
        while (cursor.moveToNext()) {
            list.add(LbmRecord(
                id     = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                userId = cursor.getInt(cursor.getColumnIndexOrThrow("user_id")),
                sexe   = cursor.getString(cursor.getColumnIndexOrThrow("sexe")),
                poids  = cursor.getDouble(cursor.getColumnIndexOrThrow("poids")),
                taille = cursor.getDouble(cursor.getColumnIndexOrThrow("taille")),
                lbm    = cursor.getDouble(cursor.getColumnIndexOrThrow("lbm")),
                date   = cursor.getString(cursor.getColumnIndexOrThrow("date"))
            ))
        }
        cursor.close()
        return list
    }

    fun deleteRecord(id: Int): Boolean {
        return writableDatabase.delete("records", "id=?", arrayOf(id.toString())) > 0
    }
}