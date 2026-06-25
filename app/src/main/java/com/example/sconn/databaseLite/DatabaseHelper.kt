package com.example.sconn.databaseLite

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.sconn.data_class.Session
import com.example.sconn.data_class.User

class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "sconn.db"
        private const val DATABASE_VERSION = 1

        @Volatile
        private var INSTANCE: DatabaseHelper? = null

        fun getInstance(context: Context): DatabaseHelper {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DatabaseHelper(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createUserTable = """
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                fullname TEXT,
                major TEXT,
                associate TEXT,
                email TEXT UNIQUE,
                password TEXT
            )
        """.trimIndent()

        val createSessionTable = """
            CREATE TABLE sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                userId INTEGER,
                title TEXT,
                subject TEXT,
                date TEXT,
                time TEXT,
                placeName TEXT,
                fullAddress TEXT,
                location TEXT,
                photoPath TEXT,
                description TEXT
            )
        """.trimIndent()

        db.execSQL(createUserTable)
        db.execSQL(createSessionTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS sessions")
        onCreate(db)
    }

    // REGISTER USER
    fun insertUser(user: User): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("fullname", user.fullname)
            put("major", user.major)
            put("associate", user.associate)
            put("email", user.email)
            put("password", user.password)
        }

        return db.insert("users", null, values)
    }

    // LOGIN USER
    fun getUser(email: String): User? {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM users WHERE email = ?",
            arrayOf(email)
        )

        var user: User? = null

        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                fullname = cursor.getString(cursor.getColumnIndexOrThrow("fullname")),
                major = cursor.getString(cursor.getColumnIndexOrThrow("major")),
                associate = cursor.getString(cursor.getColumnIndexOrThrow("associate")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                password = cursor.getString(cursor.getColumnIndexOrThrow("password"))
            )
        }

        cursor.close()
        return user
    }

    // ADD SESSION
    fun insertSession(session: Session): Long {
        val db = writableDatabase

        val values = ContentValues().apply {
            put("userId", session.userId)
            put("title", session.title)
            put("subject", session.subject)
            put("date", session.date)
            put("time", session.time)
            put("placeName", session.placeName)
            put("fullAddress", session.fullAddress)
            put("location", session.location)
            put("photoPath", session.photoPath)
            put("description", session.description)
        }

        return db.insert("sessions", null, values)
    }

    // GET ALL SESSION
    fun getAllSessions(): List<Session> {
        val sessionList = mutableListOf<Session>()
        val db = readableDatabase

        val cursor = db.rawQuery("SELECT * FROM sessions", null)

        while (cursor.moveToNext()) {
            val session = Session(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                userId = cursor.getInt(cursor.getColumnIndexOrThrow("userId")),
                title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                subject = cursor.getString(cursor.getColumnIndexOrThrow("subject")),
                date = cursor.getString(cursor.getColumnIndexOrThrow("date")),
                time = cursor.getString(cursor.getColumnIndexOrThrow("time")),
                placeName = cursor.getString(cursor.getColumnIndexOrThrow("placeName")),
                fullAddress = cursor.getString(cursor.getColumnIndexOrThrow("fullAddress")),
                location = cursor.getString(cursor.getColumnIndexOrThrow("location")),
                photoPath = cursor.getString(cursor.getColumnIndexOrThrow("photoPath")),
                description = cursor.getString(cursor.getColumnIndexOrThrow("description"))
            )

            sessionList.add(session)
        }
        cursor.close()
        return sessionList
    }
}