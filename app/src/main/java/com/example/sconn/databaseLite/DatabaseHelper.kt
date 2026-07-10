package com.example.sconn.databaseLite

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.sconn.data_class.Session
import com.example.sconn.data_class.User
import com.example.sconn.NotificationModel
import com.example.sconn.R

class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "sconn.db"
        private const val DATABASE_VERSION = 6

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
                password TEXT,
                photoPath TEXT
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

        val createJoinedSessionTable = """
    CREATE TABLE joined_sessions (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        userId INTEGER,
        sessionId INTEGER
    )
""".trimIndent()

        val createNotificationTable = """
    CREATE TABLE notifications (
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        userId INTEGER,
        message TEXT,
        time TEXT
    )
""".trimIndent()

        val createFriendRequestTable = """
    CREATE TABLE friend_requests(
        id INTEGER PRIMARY KEY AUTOINCREMENT,
        senderId INTEGER,
        receiverId INTEGER,
        status TEXT
    )
""".trimIndent()

        db.execSQL(createJoinedSessionTable)
        db.execSQL(createUserTable)
        db.execSQL(createSessionTable)
        db.execSQL(createNotificationTable)
        db.execSQL(createFriendRequestTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS users")
        db.execSQL("DROP TABLE IF EXISTS sessions")
        db.execSQL("DROP TABLE IF EXISTS joined_sessions")
        db.execSQL("DROP TABLE IF EXISTS notifications")
        db.execSQL("DROP TABLE IF EXISTS friend_requests")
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
            put("photoPath", user.photoPath)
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
                password = cursor.getString(cursor.getColumnIndexOrThrow("password")),
                photoPath = cursor.getString(cursor.getColumnIndexOrThrow("photoPath"))
            )
        }

        cursor.close()
        return user
    }

    // GET ALL USERS
    fun getAllUsers(): List<User> {
        val userList = mutableListOf<User>()
        val db = readableDatabase

        val cursor = db.rawQuery("SELECT * FROM users", null)

        while (cursor.moveToNext()) {
            val user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                fullname = cursor.getString(cursor.getColumnIndexOrThrow("fullname")),
                major = cursor.getString(cursor.getColumnIndexOrThrow("major")),
                associate = cursor.getString(cursor.getColumnIndexOrThrow("associate")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                password = cursor.getString(cursor.getColumnIndexOrThrow("password")),
                photoPath = cursor.getString(cursor.getColumnIndexOrThrow("photoPath"))
            )

            userList.add(user)
        }

        cursor.close()
        return userList
    }

    // UPDATE USER
    fun updateUser(user: User): Int {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("fullname", user.fullname)
            put("major", user.major)
            put("associate", user.associate)
            put("email", user.email)
            put("photoPath", user.photoPath)
        }

        return db.update(
            "users",
            values,
            "id=?",
            arrayOf(user.id.toString())
        )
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

    //Notifikasi
    fun addNotification(
        userId: Int,
        message: String,
        time: String
    ): Long {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("userId", userId)
            put("message", message)
            put("time", time)
        }

        return db.insert(
            "notifications",
            null,
            values
        )
    }

    fun getNotifications(userId: Int): List<NotificationModel> {

        val list = mutableListOf<NotificationModel>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM notifications WHERE userId=? ORDER BY id DESC",
            arrayOf(userId.toString())
        )

        val currentUser = getUserById(userId)

        while (cursor.moveToNext()) {

            list.add(
                NotificationModel(
                    message = cursor.getString(
                        cursor.getColumnIndexOrThrow("message")
                    ),

                    time = cursor.getString(
                        cursor.getColumnIndexOrThrow("time")
                    ),

                    isRequest = false,

                    imageRes = R.drawable.ic_profile,
                    photoPath = currentUser?.photoPath
                )
            )
        }

        cursor.close()
        return list
    }

    fun sendFriendRequest(
        senderId: Int,
        receiverId: Int
    ): Long {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("senderId", senderId)
            put("receiverId", receiverId)
            put("status", "pending")
        }

        return db.insert(
            "friend_requests",
            null,
            values
        )
    }

    fun getPendingRequests(
        receiverId: Int
    ): List<NotificationModel> {

        val list = mutableListOf<NotificationModel>()

        val db = readableDatabase

        val cursor = db.rawQuery(
            """
        SELECT fr.senderId, u.fullname, u.photoPath
        FROM friend_requests fr
        JOIN users u
        ON fr.senderId = u.id
        WHERE fr.receiverId=? 
        AND fr.status='pending'
        """,
            arrayOf(receiverId.toString())
        )

        while (cursor.moveToNext()) {

            val senderId =
                cursor.getInt(
                    cursor.getColumnIndexOrThrow("senderId")
                )

            val senderName =
                cursor.getString(
                    cursor.getColumnIndexOrThrow("fullname")
                )

            val photoPath =
                cursor.getString(
                    cursor.getColumnIndexOrThrow("photoPath")
                )

            list.add(
                NotificationModel(
                    "$senderName sent you a study partner request",
                    "Just now",
                    true,
                    R.drawable.ic_profile,
                    senderId = senderId,
                    photoPath = photoPath
                )
            )
        }

        cursor.close()
        return list
    }

    fun acceptRequest(
        senderId: Int,
        receiverId: Int
    ) {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("status", "accepted")
        }

        db.update(
            "friend_requests",
            values,
            "senderId=? AND receiverId=?",
            arrayOf(
                senderId.toString(),
                receiverId.toString()
            )
        )
    }

    fun declineRequest(
        senderId: Int,
        receiverId: Int
    ) {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("status", "rejected")
        }

        db.update(
            "friend_requests",
            values,
            "senderId=? AND receiverId=?",
            arrayOf(
                senderId.toString(),
                receiverId.toString()
            )
        )
    }

    fun isRequestAlreadySent(
        senderId: Int,
        receiverId: Int
    ): Boolean {

        val db = readableDatabase

        val cursor = db.rawQuery(
            """
        SELECT * FROM friend_requests
        WHERE senderId=? AND receiverId=?
        AND status='pending'
        """,
            arrayOf(
                senderId.toString(),
                receiverId.toString()
            )
        )

        val exists = cursor.count > 0
        cursor.close()

        return exists
    }

    fun joinSession(userId: Int, sessionId: Int): Long {

        val db = writableDatabase

        val values = ContentValues().apply {
            put("userId", userId)
            put("sessionId", sessionId)
        }

        return db.insert(
            "joined_sessions",
            null,
            values
        )
    }

    fun isAlreadyJoined(
        userId: Int,
        sessionId: Int
    ): Boolean {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM joined_sessions WHERE userId=? AND sessionId=?",
            arrayOf(
                userId.toString(),
                sessionId.toString()
            )
        )

        val exists = cursor.count > 0

        cursor.close()

        return exists
    }

    fun getRecommendedPartners(
        currentUserId: Int
    ): List<User> {

        return getAllUsers()
            .filter { it.id != currentUserId }
            .take(2)
    }

    fun getRecommendedPlaces(): List<Session> {

        val list = mutableListOf<Session>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM sessions ORDER BY id DESC LIMIT 3",
            null
        )

        while (cursor.moveToNext()) {

            list.add(
                Session(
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
            )
        }

        cursor.close()
        return list
    }

    fun getUserById(id: Int): User? {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM users WHERE id=?",
            arrayOf(id.toString())
        )

        var user: User? = null

        if (cursor.moveToFirst()) {

            user = User(
                id = cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                fullname = cursor.getString(cursor.getColumnIndexOrThrow("fullname")),
                major = cursor.getString(cursor.getColumnIndexOrThrow("major")),
                associate = cursor.getString(cursor.getColumnIndexOrThrow("associate")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                password = cursor.getString(cursor.getColumnIndexOrThrow("password")),
                photoPath = cursor.getString(cursor.getColumnIndexOrThrow("photoPath")
            )
            )
        }

        cursor.close()
        return user
    }

    fun getCreatedSessions(userId: Int): List<Session> {

        val list = mutableListOf<Session>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM sessions WHERE userId=?",
            arrayOf(userId.toString())
        )

        while (cursor.moveToNext()) {

            list.add(
                Session(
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
            )
        }

        cursor.close()
        return list
    }

    fun getJoinedSessions(userId: Int): List<Session> {

        val list = mutableListOf<Session>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            """
        SELECT s.*
        FROM sessions s
        INNER JOIN joined_sessions j
        ON s.id = j.sessionId
        WHERE j.userId=?
        """,
            arrayOf(userId.toString())
        )

        while (cursor.moveToNext()) {

            list.add(
                Session(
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
            )
        }

        cursor.close()
        return list
    }

    fun deleteSession(sessionId: Int): Int {

        val db = writableDatabase

        // hapus data join dulu
        db.delete(
            "joined_sessions",
            "sessionId=?",
            arrayOf(sessionId.toString())
        )

        // hapus session
        return db.delete(
            "sessions",
            "id=?",
            arrayOf(sessionId.toString())
        )
    }

    fun leaveSession(
        userId: Int,
        sessionId: Int
    ): Int {

        val db = writableDatabase

        return db.delete(
            "joined_sessions",
            "userId=? AND sessionId=?",
            arrayOf(
                userId.toString(),
                sessionId.toString()
            )
        )
    }

    fun updateSession(session: Session): Int {

        val db = writableDatabase

        val values = ContentValues().apply {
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

        return db.update(
            "sessions",
            values,
            "id=?",
            arrayOf(session.id.toString())
        )
    }

    fun getSessionById(id: Int): Session? {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM sessions WHERE id=?",
            arrayOf(id.toString())
        )

        var session: Session? = null

        if (cursor.moveToFirst()) {
            session = Session(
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
        }

        cursor.close()
        return session
    }
}