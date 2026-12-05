package com.example.camerarental

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.security.MessageDigest
import java.util.Calendar
import java.util.Locale

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE_USERS ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "full_name TEXT NOT NULL, "
                    + "email TEXT NOT NULL UNIQUE, "
                    + "phone TEXT NOT NULL, "
                    + "password_hash TEXT NOT NULL)"
        )

        db.execSQL(
            "CREATE TABLE $TABLE_CAMERAS ("
                    + "id INTEGER PRIMARY KEY, "
                    + "name TEXT NOT NULL, "
                    + "category TEXT NOT NULL, "
                    + "daily_price REAL NOT NULL, "
                    + "description TEXT, "
                    + "image_name TEXT, "
                    + "resolution TEXT, "
                    + "sensor TEXT, "
                    + "video TEXT, "
                    + "autofocus TEXT, "
                    + "lens_compat TEXT, "
                    + "available INTEGER NOT NULL DEFAULT 1)"
        )

        db.execSQL(
            "CREATE TABLE $TABLE_BOOKINGS ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "user_id INTEGER NOT NULL, "
                    + "reference TEXT NOT NULL UNIQUE, "
                    + "camera_id INTEGER NOT NULL, "
                    + "camera_name TEXT NOT NULL, "
                    + "camera_category TEXT, "
                    + "customer_name TEXT NOT NULL, "
                    + "phone TEXT NOT NULL, "
                    + "email TEXT NOT NULL, "
                    + "start_date TEXT NOT NULL, "
                    + "end_date TEXT NOT NULL, "
                    + "days INTEGER NOT NULL, "
                    + "daily_price REAL NOT NULL, "
                    + "total_price REAL NOT NULL, "
                    + "status TEXT NOT NULL, "
                    + "FOREIGN KEY(user_id) REFERENCES $TABLE_USERS(id), "
                    + "FOREIGN KEY(camera_id) REFERENCES $TABLE_CAMERAS(id))"
        )

        db.execSQL(
            "CREATE TABLE $TABLE_NOTIFICATIONS ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "user_id INTEGER NOT NULL, "
                    + "booking_id INTEGER NOT NULL DEFAULT 0, "
                    + "title TEXT NOT NULL, "
                    + "message TEXT NOT NULL, "
                    + "created_at TEXT NOT NULL, "
                    + "is_read INTEGER NOT NULL DEFAULT 0)"
        )

        seedCameras(db)
    }

    // For this assignment, upgrading simply rebuilds the tables.
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NOTIFICATIONS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_BOOKINGS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CAMERAS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ---------------------------------------------------------------
    // CAMERAS
    // ---------------------------------------------------------------

    private fun seedCameras(db: SQLiteDatabase) {
        insertCamera(
            db, Camera(
                1, "Canon EOS R50", "Mirrorless Camera", 120.0,
                "Compact and lightweight, ideal for beginners and vloggers.",
                "ic_camera", "24.2 MP", "APS-C CMOS", "4K up to 30p",
                "Dual Pixel CMOS AF II", "Canon RF / RF-S mount", true
            )
        )

        insertCamera(
            db, Camera(
                2, "Sony A6400", "Mirrorless Camera", 150.0,
                "Fast autofocus and great video quality for travel and events.",
                "ic_camera", "24.2 MP", "APS-C CMOS", "4K up to 30p",
                "Real-time Tracking AF", "Sony E-mount", true
            )
        )

        insertCamera(
            db, Camera(
                3, "Sony A7 III", "Full-Frame Camera", 220.0,
                "Professional full-frame camera with excellent low-light results.",
                "ic_camera", "24.2 MP", "Full-frame BSI CMOS", "4K up to 30p",
                "693-point phase-detect AF", "Sony E-mount", true
            )
        )

        insertCamera(
            db, Camera(
                4, "Canon EOS 200D", "DSLR Camera", 100.0,
                "Easy-to-use DSLR with a flip-out screen for everyday shooting.",
                "ic_camera", "24.2 MP", "APS-C CMOS", "Full HD 1080p up to 60p",
                "Dual Pixel CMOS AF", "Canon EF / EF-S mount", true
            )
        )

        insertCamera(
            db, Camera(
                5, "DJI Osmo Pocket 3", "Compact Camera", 90.0,
                "Pocket-sized camera with a 3-axis gimbal for smooth video.",
                "ic_camera", "20 MP stills", "1-inch CMOS", "4K up to 120p",
                "Subject tracking AF", "Built-in fixed lens", true
            )
        )

        insertCamera(
            db, Camera(
                6, "Sigma 30mm f/1.4 Lens", "Camera Lens", 45.0,
                "Bright prime lens for sharp portraits and low-light photos.",
                "ic_lens", "Aperture f/1.4", "Designed for APS-C / MFT sensors",
                "Smooth and quiet for video", "Stepping motor AF",
                "Sony E, Micro Four Thirds, L-mount", true
            )
        )

        // Extra item so the "Photography Accessories" category is not empty
        insertCamera(
            db, Camera(
                7, "Carbon Fibre Tripod", "Photography Accessory", 30.0,
                "Lightweight tripod with a ball head for stable photos and video.",
                "ic_camera", "Not applicable", "Not applicable", "Not applicable",
                "Not applicable", "Universal 1/4-inch screw mount", true
            )
        )
    }

    private fun insertCamera(db: SQLiteDatabase, c: Camera) {
        val v = ContentValues().apply {
            put("id", c.id)
            put("name", c.name)
            put("category", c.category)
            put("daily_price", c.dailyPrice)
            put("description", c.description)
            put("image_name", c.imageName)
            put("resolution", c.resolution)
            put("sensor", c.sensor)
            put("video", c.video)
            put("autofocus", c.autofocus)
            put("lens_compat", c.lensCompatibility)
            put("available", if (c.available) 1 else 0)
        }
        db.insert(TABLE_CAMERAS, null, v)
    }

    fun getAllCameras(): List<Camera> = searchCameras("", "")

    // Filter by category keyword (e.g. "DSLR", "Mirrorless", "Lens") and/or name text.
    // Pass "" for either to ignore it.
    fun searchCameras(categoryKeyword: String, nameText: String): List<Camera> {
        val list = ArrayList<Camera>()
        val where = StringBuilder("1=1")
        val args = ArrayList<String>()

        if (categoryKeyword.trim().isNotEmpty()) {
            where.append(" AND category LIKE ?")
            args.add("%" + categoryKeyword.trim() + "%")
        }
        if (nameText.trim().isNotEmpty()) {
            where.append(" AND name LIKE ?")
            args.add("%" + nameText.trim() + "%")
        }

        readableDatabase.query(
            TABLE_CAMERAS, null, where.toString(),
            args.toTypedArray(), null, null, "id ASC"
        ).use { c ->
            while (c.moveToNext()) {
                list.add(cursorToCamera(c))
            }
        }
        return list
    }

    // Three available items shown as "Featured" on the Home screen
    fun getFeaturedCameras(): List<Camera> {
        val list = ArrayList<Camera>()
        readableDatabase.query(
            TABLE_CAMERAS, null, "available = 1",
            null, null, null, "daily_price DESC", "3"
        ).use { c ->
            while (c.moveToNext()) {
                list.add(cursorToCamera(c))
            }
        }
        return list
    }

    fun getCameraById(id: Int): Camera? {
        readableDatabase.query(
            TABLE_CAMERAS, null, "id = ?",
            arrayOf(id.toString()), null, null, null
        ).use { c ->
            return if (c.moveToFirst()) cursorToCamera(c) else null
        }
    }

    private fun cursorToCamera(c: Cursor): Camera {
        return Camera(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getString(c.getColumnIndexOrThrow("name")),
            c.getString(c.getColumnIndexOrThrow("category")),
            c.getDouble(c.getColumnIndexOrThrow("daily_price")),
            c.getString(c.getColumnIndexOrThrow("description")) ?: "",
            c.getString(c.getColumnIndexOrThrow("image_name")) ?: "ic_camera",
            c.getString(c.getColumnIndexOrThrow("resolution")) ?: "",
            c.getString(c.getColumnIndexOrThrow("sensor")) ?: "",
            c.getString(c.getColumnIndexOrThrow("video")) ?: "",
            c.getString(c.getColumnIndexOrThrow("autofocus")) ?: "",
            c.getString(c.getColumnIndexOrThrow("lens_compat")) ?: "",
            c.getInt(c.getColumnIndexOrThrow("available")) == 1
        )
    }

    // ---------------------------------------------------------------
    // USERS
    // ---------------------------------------------------------------

    fun emailExists(email: String): Boolean {
        val cleanEmail = email.trim().lowercase(Locale.US)
        readableDatabase.query(
            TABLE_USERS, arrayOf("id"), "email = ?",
            arrayOf(cleanEmail), null, null, null
        ).use { c ->
            return c.moveToFirst()
        }
    }

    // Returns the new user id, or -1 if registration failed
    fun registerUser(fullName: String, email: String, phone: String, password: String): Long {
        val cleanEmail = email.trim().lowercase(Locale.US)
        val v = ContentValues().apply {
            put("full_name", fullName.trim())
            put("email", cleanEmail)
            put("phone", phone.trim())
            put("password_hash", hashPassword(cleanEmail, password))
        }
        return writableDatabase.insert(TABLE_USERS, null, v)
    }

    // Returns the User if email + password are correct, otherwise null
    fun loginUser(email: String, password: String): User? {
        val cleanEmail = email.trim().lowercase(Locale.US)
        readableDatabase.query(
            TABLE_USERS, arrayOf("id", "full_name", "email", "phone"),
            "email = ? AND password_hash = ?",
            arrayOf(cleanEmail, hashPassword(cleanEmail, password)),
            null, null, null
        ).use { c ->
            return if (c.moveToFirst()) {
                User(c.getInt(0), c.getString(1), c.getString(2), c.getString(3))
            } else null
        }
    }

    fun getUserById(userId: Int): User? {
        readableDatabase.query(
            TABLE_USERS, arrayOf("id", "full_name", "email", "phone"),
            "id = ?", arrayOf(userId.toString()), null, null, null
        ).use { c ->
            return if (c.moveToFirst()) {
                User(c.getInt(0), c.getString(1), c.getString(2), c.getString(3))
            } else null
        }
    }

    // Used by EDIT PROFILE (email stays the same because it is the login ID)
    fun updateUserProfile(userId: Int, fullName: String, phone: String) {
        val v = ContentValues().apply {
            put("full_name", fullName.trim())
            put("phone", phone.trim())
        }
        writableDatabase.update(TABLE_USERS, v, "id = ?", arrayOf(userId.toString()))
    }

    // Passwords are never stored as plain text: we store a SHA-256 hash
    private fun hashPassword(email: String, password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest("$email:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // ---------------------------------------------------------------
    // BOOKINGS
    // ---------------------------------------------------------------

    // Creates a reference like CR-2026-001, CR-2026-002, ...
    fun generateReference(): String {
        val count = DatabaseUtils.queryNumEntries(readableDatabase, TABLE_BOOKINGS)
        val year = Calendar.getInstance().get(Calendar.YEAR)
        return String.format(Locale.US, "CR-%d-%03d", year, count + 1)
    }

    // Saves a booking and returns its new database id (or -1 on failure)
    fun insertBooking(r: Rental): Long {
        val v = ContentValues().apply {
            put("user_id", r.userId)
            put("reference", r.referenceNumber)
            put("camera_id", r.cameraId)
            put("camera_name", r.cameraName)
            put("camera_category", r.cameraCategory)
            put("customer_name", r.customerName)
            put("phone", r.phone)
            put("email", r.email)
            put("start_date", r.startDate)
            put("end_date", r.endDate)
            put("days", r.days)
            put("daily_price", r.dailyPrice)
            put("total_price", r.totalPrice)
            put("status", r.status)
        }
        return writableDatabase.insert(TABLE_BOOKINGS, null, v)
    }

    // All bookings of one user, newest first
    fun getBookingsByUser(userId: Int): List<Rental> {
        val list = ArrayList<Rental>()
        readableDatabase.query(
            TABLE_BOOKINGS, null, "user_id = ?",
            arrayOf(userId.toString()), null, null, "id DESC"
        ).use { c ->
            while (c.moveToNext()) {
                list.add(cursorToBooking(c))
            }
        }
        return list
    }

    fun getBookingById(bookingId: Int): Rental? {
        readableDatabase.query(
            TABLE_BOOKINGS, null, "id = ?",
            arrayOf(bookingId.toString()), null, null, null
        ).use { c ->
            return if (c.moveToFirst()) cursorToBooking(c) else null
        }
    }

    fun updateBookingStatus(bookingId: Int, status: String) {
        val v = ContentValues().apply { put("status", status) }
        writableDatabase.update(TABLE_BOOKINGS, v, "id = ?", arrayOf(bookingId.toString()))
    }

    // Updates Confirmed/Ongoing/Completed based on today's date.
    // Cancelled bookings are never changed. Returns the bookings whose status changed
    // (used later for "rental update" notifications).
    fun refreshStatuses(userId: Int): List<Rental> {
        val changed = ArrayList<Rental>()
        for (r in getBookingsByUser(userId)) {
            if (r.status == Rental.STATUS_CANCELLED) continue
            val newStatus = DateUtils.computeStatus(r.startDate, r.endDate)
            if (newStatus != r.status) {
                updateBookingStatus(r.id, newStatus)
                r.status = newStatus
                changed.add(r)
            }
        }
        return changed
    }

    private fun cursorToBooking(c: Cursor): Rental {
        return Rental(
            c.getInt(c.getColumnIndexOrThrow("id")),
            c.getInt(c.getColumnIndexOrThrow("user_id")),
            c.getString(c.getColumnIndexOrThrow("reference")),
            c.getInt(c.getColumnIndexOrThrow("camera_id")),
            c.getString(c.getColumnIndexOrThrow("camera_name")),
            c.getString(c.getColumnIndexOrThrow("camera_category")) ?: "",
            c.getString(c.getColumnIndexOrThrow("customer_name")),
            c.getString(c.getColumnIndexOrThrow("phone")),
            c.getString(c.getColumnIndexOrThrow("email")),
            c.getString(c.getColumnIndexOrThrow("start_date")),
            c.getString(c.getColumnIndexOrThrow("end_date")),
            c.getInt(c.getColumnIndexOrThrow("days")),
            c.getDouble(c.getColumnIndexOrThrow("daily_price")),
            c.getDouble(c.getColumnIndexOrThrow("total_price")),
            c.getString(c.getColumnIndexOrThrow("status"))
        )
    }

    // ---------------------------------------------------------------
    // NOTIFICATIONS (in-app list)
    // ---------------------------------------------------------------

    fun insertNotification(userId: Int, bookingId: Int, title: String, message: String) {
        val v = ContentValues().apply {
            put("user_id", userId)
            put("booking_id", bookingId)
            put("title", title)
            put("message", message)
            put("created_at", DateUtils.nowText())
            put("is_read", 0)
        }
        writableDatabase.insert(TABLE_NOTIFICATIONS, null, v)
    }

    fun getNotifications(userId: Int): List<AppNotification> {
        val list = ArrayList<AppNotification>()
        readableDatabase.query(
            TABLE_NOTIFICATIONS, null, "user_id = ?",
            arrayOf(userId.toString()), null, null, "id DESC"
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    AppNotification(
                        c.getInt(c.getColumnIndexOrThrow("id")),
                        c.getInt(c.getColumnIndexOrThrow("booking_id")),
                        c.getString(c.getColumnIndexOrThrow("title")),
                        c.getString(c.getColumnIndexOrThrow("message")),
                        c.getString(c.getColumnIndexOrThrow("created_at")),
                        c.getInt(c.getColumnIndexOrThrow("is_read")) == 1
                    )
                )
            }
        }
        return list
    }

    fun countUnreadNotifications(userId: Int): Int {
        return DatabaseUtils.queryNumEntries(
            readableDatabase, TABLE_NOTIFICATIONS,
            "user_id = ? AND is_read = 0", arrayOf(userId.toString())
        ).toInt()
    }

    fun markAllNotificationsRead(userId: Int) {
        val v = ContentValues().apply { put("is_read", 1) }
        writableDatabase.update(TABLE_NOTIFICATIONS, v, "user_id = ?", arrayOf(userId.toString()))
    }

    companion object {
        private const val DB_NAME = "camera_rental.db"
        private const val DB_VERSION = 2

        private const val TABLE_USERS = "users"
        private const val TABLE_CAMERAS = "cameras"
        private const val TABLE_BOOKINGS = "bookings"
        private const val TABLE_NOTIFICATIONS = "notifications"
    }
}