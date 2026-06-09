package com.community.uaspbm.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.community.uaspbm.model.AttendanceRecord;
import com.community.uaspbm.model.User;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "attendance_monitor.db";
    private static final int DATABASE_VERSION = 4;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_ATTENDANCE = "attendance";
    public static final String WORK_START_TIME = "08:00 AM";
    public static final String WORK_END_TIME = "05:00 PM";

    public static final double DEFAULT_LATITUDE = 5.5483;
    public static final double DEFAULT_LONGITUDE = 95.3238;
    private static final String DEFAULT_ADDRESS = "Jl. Kenangan Utama No.18 RT.04/RW.019, Desa Kecamatan, Kecamatan Kebencianl, Kabupaten Kesayangan, Nusantara 16830";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createUsersTable(db);
        createAttendanceTable(db);
        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            migrateToVersion4(db);
            return;
        }

        db.execSQL("DROP TABLE IF EXISTS attendance");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    private void createUsersTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "email TEXT UNIQUE, " +
                "password TEXT, " +
                "employee_number TEXT, " +
                "role TEXT)");
    }

    private void createAttendanceTable(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS attendance (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "attendance_date TEXT, " +
                "attendance_time TEXT, " +
                "attendance_type TEXT, " +
                "latitude REAL, " +
                "longitude REAL, " +
                "address TEXT, " +
                "note TEXT, " +
                "status TEXT, " +
                "created_at TEXT)");
    }

    private void migrateToVersion4(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            createUsersTable(db);
            ensureUserColumns(db);

            if (tableExists(db, TABLE_ATTENDANCE)) {
                db.execSQL("ALTER TABLE attendance RENAME TO attendance_legacy");
                createAttendanceTable(db);
                copyLegacyAttendance(db);
                db.execSQL("DROP TABLE IF EXISTS attendance_legacy");
            } else {
                createAttendanceTable(db);
            }

            if (getUserCount(db) == 0) {
                seedInitialData(db);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void ensureUserColumns(SQLiteDatabase db) {
        if (!columnExists(db, TABLE_USERS, "employee_number")) {
            db.execSQL("ALTER TABLE users ADD COLUMN employee_number TEXT");
            db.execSQL("UPDATE users SET employee_number = '12345678' WHERE employee_number IS NULL");
        }
        if (!columnExists(db, TABLE_USERS, "role")) {
            db.execSQL("ALTER TABLE users ADD COLUMN role TEXT");
            db.execSQL("UPDATE users SET role = 'Pegawai' WHERE role IS NULL");
        }
    }

    private void copyLegacyAttendance(SQLiteDatabase db) {
        Set<String> columns = getColumnNames(db, "attendance_legacy");
        Cursor cursor = db.rawQuery("SELECT * FROM attendance_legacy", null);
        while (cursor.moveToNext()) {
            int userId = getInt(cursor, columns, "user_id", 1);
            String date = getString(cursor, columns, "attendance_date", getCurrentDate());
            String time = getString(cursor, columns, "attendance_time", getString(cursor, columns, "clock_in", WORK_START_TIME));
            String type = getString(cursor, columns, "attendance_type", AttendanceRecord.TYPE_CHECK_IN);
            double latitude = getDouble(cursor, columns, "latitude", DEFAULT_LATITUDE);
            double longitude = getDouble(cursor, columns, "longitude", DEFAULT_LONGITUDE);
            String address = getString(cursor, columns, "address", getString(cursor, columns, "location", DEFAULT_ADDRESS));
            String note = getString(cursor, columns, "note", "");
            String status = getString(cursor, columns, "status", resolveStatus(type, time));
            String createdAt = getString(cursor, columns, "created_at", date + " " + time);
            insertAttendanceRow(db, userId, date, time, type, latitude, longitude, address, note, status, createdAt);
        }
        cursor.close();
    }

    private void seedInitialData(SQLiteDatabase db) {
        long userId = insertUser(db, "Bujang Berutu", "bujang@attendance.id", "admin123", "12345678", "Pegawai");

        insertAttendanceRow(db, userId, "2023-04-18", "08:00 AM", AttendanceRecord.TYPE_CHECK_IN, DEFAULT_LATITUDE, DEFAULT_LONGITUDE, DEFAULT_ADDRESS, "", AttendanceRecord.STATUS_ON_TIME, "2023-04-18 08:00:00");
        insertAttendanceRow(db, userId, "2023-04-18", "05:00 PM", AttendanceRecord.TYPE_CHECK_OUT, DEFAULT_LATITUDE, DEFAULT_LONGITUDE, DEFAULT_ADDRESS, "", AttendanceRecord.STATUS_DONE, "2023-04-18 17:00:00");
        insertAttendanceRow(db, userId, "2023-04-15", "08:52 AM", AttendanceRecord.TYPE_CHECK_IN, DEFAULT_LATITUDE, DEFAULT_LONGITUDE, DEFAULT_ADDRESS, "Terlambat karena macet", AttendanceRecord.STATUS_LATE, "2023-04-15 08:52:00");
        insertAttendanceRow(db, userId, "2023-04-15", "05:00 PM", AttendanceRecord.TYPE_CHECK_OUT, DEFAULT_LATITUDE, DEFAULT_LONGITUDE, DEFAULT_ADDRESS, "", AttendanceRecord.STATUS_DONE, "2023-04-15 17:00:00");
        insertAttendanceRow(db, userId, "2023-04-14", "07:45 AM", AttendanceRecord.TYPE_CHECK_IN, DEFAULT_LATITUDE, DEFAULT_LONGITUDE, DEFAULT_ADDRESS, "", AttendanceRecord.STATUS_ON_TIME, "2023-04-14 07:45:00");
        insertAttendanceRow(db, userId, "2023-04-14", "05:00 PM", AttendanceRecord.TYPE_CHECK_OUT, DEFAULT_LATITUDE, DEFAULT_LONGITUDE, DEFAULT_ADDRESS, "", AttendanceRecord.STATUS_DONE, "2023-04-14 17:00:00");
    }

    private long insertUser(SQLiteDatabase db, String name, String email, String password, String employeeNumber, String role) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);
        values.put("employee_number", employeeNumber);
        values.put("role", role);
        return db.insert(TABLE_USERS, null, values);
    }

    private long insertAttendanceRow(SQLiteDatabase db, long userId, String attendanceDate, String attendanceTime, String attendanceType, double latitude, double longitude, String address, String note, String status, String createdAt) {
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("attendance_date", attendanceDate);
        values.put("attendance_time", attendanceTime);
        values.put("attendance_type", attendanceType);
        values.put("latitude", latitude);
        values.put("longitude", longitude);
        values.put("address", address);
        values.put("note", note);
        values.put("status", status);
        values.put("created_at", createdAt);
        return db.insert(TABLE_ATTENDANCE, null, values);
    }

    public long registerUser(String name, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("email", email);
        values.put("password", password);
        values.put("employee_number", generateEmployeeNumber());
        values.put("role", "Pegawai");
        return db.insert(TABLE_USERS, null, values);
    }

    public User login(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, name, email, employee_number, role FROM users WHERE email = ? AND password = ?",
                new String[]{email, password});

        User user = null;
        if (cursor.moveToFirst()) {
            user = mapUser(cursor);
        }
        cursor.close();
        return user;
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT id, name, email, employee_number, role FROM users WHERE id = ?",
                new String[]{String.valueOf(userId)});

        User user = null;
        if (cursor.moveToFirst()) {
            user = mapUser(cursor);
        }
        cursor.close();
        return user;
    }

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM users WHERE email = ?", new String[]{email});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public AttendanceRecord getTodayCheckIn(int userId) {
        return getTodayByType(userId, AttendanceRecord.TYPE_CHECK_IN);
    }

    public AttendanceRecord getTodayCheckOut(int userId) {
        return getTodayByType(userId, AttendanceRecord.TYPE_CHECK_OUT);
    }

    public boolean hasCheckedInToday(int userId) {
        return getTodayCheckIn(userId) != null;
    }

    public boolean hasCheckedOutToday(int userId) {
        return getTodayCheckOut(userId) != null;
    }

    public long insertAttendance(int userId, String attendanceType, double latitude, double longitude, String address, String note) {
        if (AttendanceRecord.TYPE_CHECK_IN.equals(attendanceType) && hasCheckedInToday(userId)) {
            return -1;
        }
        if (AttendanceRecord.TYPE_CHECK_OUT.equals(attendanceType) && (!hasCheckedInToday(userId) || hasCheckedOutToday(userId))) {
            return -1;
        }

        String date = getCurrentDate();
        String time = getCurrentClockIn();
        String status = resolveStatus(attendanceType, time);
        String createdAt = getCurrentTimestamp();
        return insertAttendanceRow(getWritableDatabase(), userId, date, time, attendanceType, latitude, longitude, address, note, status, createdAt);
    }

    public List<AttendanceRecord> getAttendanceHistory(int userId) {
        List<AttendanceRecord> records = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM attendance WHERE user_id = ? ORDER BY attendance_date DESC, id DESC",
                new String[]{String.valueOf(userId)});

        while (cursor.moveToNext()) {
            records.add(mapAttendance(cursor));
        }
        cursor.close();
        return records;
    }

    public AttendanceRecord getLatestAttendance(int userId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM attendance WHERE user_id = ? ORDER BY created_at DESC, id DESC LIMIT 1",
                new String[]{String.valueOf(userId)});
        AttendanceRecord record = null;
        if (cursor.moveToFirst()) {
            record = mapAttendance(cursor);
        }
        cursor.close();
        return record;
    }

    public AttendanceRecord getAttendanceById(int attendanceId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM attendance WHERE id = ?", new String[]{String.valueOf(attendanceId)});
        AttendanceRecord record = null;
        if (cursor.moveToFirst()) {
            record = mapAttendance(cursor);
        }
        cursor.close();
        return record;
    }

    public String getDefaultAddress() {
        return DEFAULT_ADDRESS;
    }

    private AttendanceRecord getTodayByType(int userId, String type) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM attendance WHERE user_id = ? AND attendance_date = ? AND attendance_type = ? ORDER BY id DESC LIMIT 1",
                new String[]{String.valueOf(userId), getCurrentDate(), type});
        AttendanceRecord record = null;
        if (cursor.moveToFirst()) {
            record = mapAttendance(cursor);
        }
        cursor.close();
        return record;
    }

    private String resolveStatus(String attendanceType, String attendanceTime) {
        if (AttendanceRecord.TYPE_CHECK_OUT.equals(attendanceType)) {
            return AttendanceRecord.STATUS_DONE;
        }
        return isAfterWorkStart(attendanceTime) ? AttendanceRecord.STATUS_LATE : AttendanceRecord.STATUS_ON_TIME;
    }

    private boolean isAfterWorkStart(String attendanceTime) {
        try {
            SimpleDateFormat parser = new SimpleDateFormat("hh:mm a", Locale.US);
            Date current = parser.parse(attendanceTime);
            Date start = parser.parse(WORK_START_TIME);
            return current != null && start != null && current.after(start);
        } catch (ParseException e) {
            return false;
        }
    }

    private User mapUser(Cursor cursor) {
        return new User(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getString(cursor.getColumnIndexOrThrow("name")),
                cursor.getString(cursor.getColumnIndexOrThrow("email")),
                cursor.getString(cursor.getColumnIndexOrThrow("employee_number")),
                cursor.getString(cursor.getColumnIndexOrThrow("role")));
    }

    private AttendanceRecord mapAttendance(Cursor cursor) {
        return new AttendanceRecord(
                cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                cursor.getInt(cursor.getColumnIndexOrThrow("user_id")),
                cursor.getString(cursor.getColumnIndexOrThrow("attendance_date")),
                cursor.getString(cursor.getColumnIndexOrThrow("attendance_time")),
                cursor.getString(cursor.getColumnIndexOrThrow("attendance_type")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("latitude")),
                cursor.getDouble(cursor.getColumnIndexOrThrow("longitude")),
                cursor.getString(cursor.getColumnIndexOrThrow("address")),
                cursor.getString(cursor.getColumnIndexOrThrow("note")),
                cursor.getString(cursor.getColumnIndexOrThrow("status")),
                cursor.getString(cursor.getColumnIndexOrThrow("created_at")));
    }

    private String getCurrentDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private String getCurrentClockIn() {
        return new SimpleDateFormat("hh:mm a", Locale.US).format(new Date());
    }

    private String getCurrentTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    private String generateEmployeeNumber() {
        return new SimpleDateFormat("yyMMddHH", Locale.getDefault()).format(new Date());
    }

    private boolean tableExists(SQLiteDatabase db, String tableName) {
        Cursor cursor = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?", new String[]{tableName});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    private boolean columnExists(SQLiteDatabase db, String tableName, String columnName) {
        Set<String> columns = getColumnNames(db, tableName);
        return columns.contains(columnName);
    }

    private Set<String> getColumnNames(SQLiteDatabase db, String tableName) {
        Set<String> names = new HashSet<>();
        Cursor cursor = db.rawQuery("PRAGMA table_info(" + tableName + ")", null);
        while (cursor.moveToNext()) {
            names.add(cursor.getString(cursor.getColumnIndexOrThrow("name")));
        }
        cursor.close();
        return names;
    }

    private int getUserCount(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    private String getString(Cursor cursor, Set<String> columns, String column, String fallback) {
        if (!columns.contains(column)) {
            return fallback;
        }
        int index = cursor.getColumnIndex(column);
        if (index == -1 || cursor.isNull(index)) {
            return fallback;
        }
        return cursor.getString(index);
    }

    private int getInt(Cursor cursor, Set<String> columns, String column, int fallback) {
        if (!columns.contains(column)) {
            return fallback;
        }
        int index = cursor.getColumnIndex(column);
        if (index == -1 || cursor.isNull(index)) {
            return fallback;
        }
        return cursor.getInt(index);
    }

    private double getDouble(Cursor cursor, Set<String> columns, String column, double fallback) {
        if (!columns.contains(column)) {
            return fallback;
        }
        int index = cursor.getColumnIndex(column);
        if (index == -1 || cursor.isNull(index)) {
            return fallback;
        }
        return cursor.getDouble(index);
    }
}
