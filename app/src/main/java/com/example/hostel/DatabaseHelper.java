package com.example.hostel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "hostel_manager.db";
    // We bumped this to version 3 just to be safe!
    private static final int DATABASE_VERSION = 3;
    public static final String COL_USER_PHONE = "phone";
    public static final String COL_USER_EMERGENCY = "emergency_contact";
    public static final String COL_USER_DATE_JOINED = "date_joined";

    // --- TABLE AND COLUMN CONSTANTS ---

    // Common column names
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_ROOM_NO = "room_no";

    // Users Table
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USER_USERNAME = "username";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_ROLE = "role";

    // Rooms Table
    public static final String TABLE_ROOMS = "rooms";
    public static final String COL_ROOM_CAPACITY = "capacity";
    public static final String COL_ROOM_OCCUPIED = "occupied";

    // Leave Table (Cleaned up: Only ONE set of constants now!)
    public static final String TABLE_LEAVES = "leave_requests";
    public static final String COL_LEAVE_ID = "id";
    public static final String COL_LEAVE_USERNAME = "username";
    public static final String COL_LEAVE_REASON = "reason";
    public static final String COL_LEAVE_DEPART = "departure_date";
    public static final String COL_LEAVE_RETURN = "return_date";
    public static final String COL_LEAVE_STATUS = "status";

    // --- CREATE TABLE QUERIES ---

    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_NAME + " TEXT NOT NULL, " +
                    COL_USER_USERNAME + " TEXT UNIQUE NOT NULL, " +
                    COL_USER_PASSWORD + " TEXT NOT NULL, " +
                    COL_ROOM_NO + " TEXT, " +
                    COL_USER_ROLE + " TEXT NOT NULL)"+
                    COL_USER_PHONE + " TEXT, " +
                    COL_USER_EMERGENCY + " TEXT, " +
                    COL_USER_DATE_JOINED + " TEXT)";



    private static final String CREATE_TABLE_ROOMS =
            "CREATE TABLE " + TABLE_ROOMS + " (" +
                    COL_ROOM_NO + " TEXT PRIMARY KEY, " +
                    COL_ROOM_CAPACITY + " INTEGER NOT NULL, " +
                    COL_ROOM_OCCUPIED + " INTEGER DEFAULT 0)";

    private static final String CREATE_TABLE_LEAVES =
            "CREATE TABLE " + TABLE_LEAVES + " (" +
                    COL_LEAVE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_LEAVE_USERNAME + " TEXT, " +
                    COL_LEAVE_REASON + " TEXT, " +
                    COL_LEAVE_DEPART + " TEXT, " +
                    COL_LEAVE_RETURN + " TEXT, " +
                    COL_LEAVE_STATUS + " TEXT)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }



    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create the tables cleanly
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_ROOMS);
        db.execSQL(CREATE_TABLE_LEAVES);

        // Add a default warden user
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, "Hostel Warden");
        cv.put(COL_USER_USERNAME, "warden");
        cv.put(COL_USER_PASSWORD, "123456");
        cv.put(COL_ROOM_NO, "N/A");
        cv.put(COL_USER_ROLE, "warden");
        db.insert(TABLE_USERS, null, cv);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LEAVES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROOMS);
        onCreate(db);
    }

    // --- LEAVE MANAGEMENT METHODS ---

    // 1. Student applies for leave
    public boolean insertLeaveRequest(String username, String reason, String depart, String returnDate) {
        ContentValues cv = new ContentValues();
        cv.put(COL_LEAVE_USERNAME, username);
        cv.put(COL_LEAVE_REASON, reason);
        cv.put(COL_LEAVE_DEPART, depart);
        cv.put(COL_LEAVE_RETURN, returnDate);
        cv.put(COL_LEAVE_STATUS, "Pending");

        long result = this.getWritableDatabase().insert(TABLE_LEAVES, null, cv);
        return result != -1;
    }

    // 2. Student views their own leaves
    public Cursor getStudentLeaves(String username) {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_LEAVES + " WHERE " + COL_LEAVE_USERNAME + "=?", new String[]{username});
    }

    // 3. Warden views all pending leaves
    public Cursor getPendingLeaves() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_LEAVES + " WHERE " + COL_LEAVE_STATUS + "='Pending'", null);
    }

    // 4. Warden approves/rejects leave
    public boolean updateLeaveStatus(String id, String newStatus) {
        ContentValues cv = new ContentValues();
        cv.put(COL_LEAVE_STATUS, newStatus);
        int result = this.getWritableDatabase().update(TABLE_LEAVES, cv, COL_LEAVE_ID + "=?", new String[]{id});
        return result > 0;
    }

    // 5. Get ALL leaves (For Warden history)
    public Cursor getAllLeaveRequests() {
        return this.getReadableDatabase().rawQuery("SELECT * FROM " + TABLE_LEAVES + " ORDER BY " + COL_LEAVE_ID + " DESC", null);
    }

    // --- USER MANAGEMENT METHODS ---

    public boolean registerStudent(String name, String roomNo, String username, String password, String phone, String emergency, String dateJoined) {        if (isUsernameTaken(username)) return false;

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_ROOM_NO, roomNo);
        values.put(COL_USER_USERNAME, username);
        values.put(COL_USER_PASSWORD, password);
        values.put(COL_USER_ROLE, "student");
        values.put(COL_USER_PHONE, phone);           // New!
        values.put(COL_USER_EMERGENCY, emergency);   // New!
        values.put(COL_USER_DATE_JOINED, dateJoined); // New!

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean isUsernameTaken(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS + " WHERE " + COL_USER_USERNAME + " = ?",
                new String[]{username})) {
            return cursor.getCount() > 0;
        }
    }

    public Cursor checkUserLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                        " WHERE " + COL_USER_USERNAME + " = ? AND " +
                        COL_USER_PASSWORD + " = ?",
                new String[]{username, password});
    }
    // Fetch a single user's details for the Profile screen
    public Cursor getUserDetails(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_USERS + " WHERE " + COL_USER_USERNAME + " = ?",
                new String[]{username}
        );
    }

    public Cursor getAllStudents() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_USERS +
                        " WHERE " + COL_USER_ROLE + " <> 'warden' " +
                        " OR " + COL_USER_ROLE + " IS NULL",
                null
        );
    }

    // --- ROOM OCCUPANCY HELPERS ---

    public boolean isRoomAvailable(String roomNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_ROOM_CAPACITY + ", " + COL_ROOM_OCCUPIED +
                        " FROM " + TABLE_ROOMS + " WHERE " + COL_ROOM_NO + " = ?",
                new String[]{roomNo});
        boolean available = false;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int cap = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ROOM_CAPACITY));
                int occ = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ROOM_OCCUPIED));
                available = occ < cap;
            }
            cursor.close();
        }
        return available;
    }

    public int getRoomOccupied(String roomNo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_ROOM_OCCUPIED + " FROM " + TABLE_ROOMS + " WHERE " + COL_ROOM_NO + " = ?",
                new String[]{roomNo});
        int occ = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                occ = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ROOM_OCCUPIED));
            }
            cursor.close();
        }
        return occ;
    }

    public boolean updateRoom(String oldRoomNo, String newRoomNo, int newCapacity) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.query(TABLE_ROOMS, new String[]{COL_ROOM_OCCUPIED}, COL_ROOM_NO + " = ?", new String[]{oldRoomNo}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int occupiedCount = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ROOM_OCCUPIED));
            cursor.close();
            if (newCapacity < occupiedCount) return false;
        } else {
            if (cursor != null) cursor.close();
            return false;
        }

        ContentValues values = new ContentValues();
        values.put(COL_ROOM_NO, newRoomNo);
        values.put(COL_ROOM_CAPACITY, newCapacity);

        try {
            int rowsAffected = db.update(TABLE_ROOMS, values, COL_ROOM_NO + " = ?", new String[]{oldRoomNo});
            return rowsAffected > 0;
        } catch (SQLiteConstraintException e) {
            return false;
        } finally {
            db.close();
        }
    }

    public boolean incrementRoomOccupied(String roomNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        int currentOcc = getRoomOccupied(roomNo);
        int newOcc = currentOcc + 1;

        ContentValues values = new ContentValues();
        values.put(COL_ROOM_OCCUPIED, newOcc);

        int rows = db.update(TABLE_ROOMS, values, COL_ROOM_NO + " = ?", new String[]{roomNo});
        return rows > 0;
    }

    public boolean insertRoom(String roomNo, int capacity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_ROOM_NO, roomNo);
        contentValues.put(COL_ROOM_CAPACITY, capacity);
        contentValues.put(COL_ROOM_OCCUPIED, 0);

        long result = db.insert(TABLE_ROOMS, null, contentValues);
        return result != -1;
    }

    public Cursor getAllRooms() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_ROOMS, null);
    }
}