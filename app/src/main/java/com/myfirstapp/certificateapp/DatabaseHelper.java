package com.myfirstapp.certificateapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.HashMap;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "CertificateApp.db";
    private static final int DATABASE_VERSION = 5;

    // Table Names
    public static final String TABLE_USER = "user_profile";
    public static final String TABLE_CERTIFICATES = "certificates";
    public static final String TABLE_ACCOUNTS = "accounts";
    public static final String TABLE_INTERNSHIPS = "internships";
    public static final String TABLE_COUNSELLORS = "counsellors";

    // User Table Columns
    public static final String KEY_USER_ID = "id";
    public static final String KEY_USER_ACCOUNT_ID = "account_id";
    public static final String KEY_USER_SAP_ID = "sap_id";
    public static final String KEY_USER_FULL_NAME = "full_name";
    public static final String KEY_USER_EMAIL = "email";
    public static final String KEY_USER_MOBILE = "mobile";
    public static final String KEY_USER_GENDER = "gender";
    public static final String KEY_USER_LINKEDIN = "linkedin";
    public static final String KEY_USER_BATCH_YEAR = "batch_year";
    public static final String KEY_USER_BRANCH = "branch";
    public static final String KEY_USER_SPECIALIZATION = "specialization";
    public static final String KEY_USER_AICTE_ID = "aicte_id";
    public static final String KEY_USER_CGPA = "cgpa";
    public static final String KEY_USER_BACKLOGS = "backlogs";

    // Certificates Table Columns
    public static final String KEY_CERT_ID = "id";
    public static final String KEY_CERT_TITLE = "title";
    public static final String KEY_CERT_ISSUED_BY = "issued_by";
    public static final String KEY_CERT_ISSUE_DATE = "issue_date";
    public static final String KEY_CERT_NUMBER = "certificate_number";
    public static final String KEY_CERT_DESCRIPTION = "description";
    public static final String KEY_CERT_FILE_URI = "file_uri";
    public static final String KEY_CERT_FILE_NAME = "file_name";
    public static final String KEY_CERT_FILE_MIME_TYPE = "file_mime_type";
    public static final String KEY_CERT_FILE_SIZE = "file_size";
    public static final String KEY_CERT_CATEGORY = "category";
    public static final String KEY_CERT_CREATED_AT = "created_at";
    public static final String KEY_CERT_STATUS = "status";
    public static final String KEY_CERT_ACCOUNT_ID = "account_id";

    // Accounts Table Columns
    public static final String KEY_ACCOUNT_ID = "id";
    public static final String KEY_ACCOUNT_USER_ID = "user_id";
    public static final String KEY_ACCOUNT_PASSWORD = "password";
    public static final String KEY_ACCOUNT_ROLE = "role";
    public static final String KEY_ACCOUNT_FULL_NAME = "full_name";

    // Internships Table Columns
    public static final String KEY_INTERNSHIP_ID = "id";
    public static final String KEY_INTERNSHIP_TITLE = "title";
    public static final String KEY_INTERNSHIP_ORGANIZATION = "organization";
    public static final String KEY_INTERNSHIP_LINK = "link";
    public static final String KEY_INTERNSHIP_END_DATE = "end_date";
    public static final String KEY_INTERNSHIP_DESCRIPTION = "description";
    public static final String KEY_INTERNSHIP_CREATED_AT = "created_at";

    // Counsellors Table Columns
    public static final String KEY_COUNSELLOR_ID = "id";
    public static final String KEY_COUNSELLOR_NAME = "name";
    public static final String KEY_COUNSELLOR_EMAIL = "email";
    public static final String KEY_COUNSELLOR_PASSWORD = "password";
    public static final String KEY_COUNSELLOR_CERTIFICATIONS = "certifications";
    public static final String KEY_COUNSELLOR_ASSIGNED_USERS = "assigned_users";
    public static final String KEY_COUNSELLOR_CREATED_AT = "created_at";

    // Singleton instance
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
    db.execSQL("PRAGMA foreign_keys=ON");

    String CREATE_ACCOUNTS_TABLE = "CREATE TABLE " + TABLE_ACCOUNTS +
        "(" +
        KEY_ACCOUNT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        KEY_ACCOUNT_USER_ID + " TEXT NOT NULL UNIQUE," +
        KEY_ACCOUNT_PASSWORD + " TEXT NOT NULL," +
        KEY_ACCOUNT_ROLE + " TEXT NOT NULL," +
        KEY_ACCOUNT_FULL_NAME + " TEXT" +
        ")";
    db.execSQL(CREATE_ACCOUNTS_TABLE);

    String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USER +
        "(" +
        KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        KEY_USER_ACCOUNT_ID + " INTEGER UNIQUE," +
        KEY_USER_SAP_ID + " TEXT," +
        KEY_USER_FULL_NAME + " TEXT," +
        KEY_USER_EMAIL + " TEXT," +
        KEY_USER_MOBILE + " TEXT," +
        KEY_USER_GENDER + " TEXT," +
        KEY_USER_LINKEDIN + " TEXT," +
        KEY_USER_BATCH_YEAR + " TEXT," +
        KEY_USER_BRANCH + " TEXT," +
        KEY_USER_SPECIALIZATION + " TEXT," +
        KEY_USER_AICTE_ID + " TEXT," +
        KEY_USER_CGPA + " TEXT," +
        KEY_USER_BACKLOGS + " TEXT," +
        "FOREIGN KEY(" + KEY_USER_ACCOUNT_ID + ") REFERENCES " + TABLE_ACCOUNTS + "(" + KEY_ACCOUNT_ID + ") ON DELETE CASCADE" +
        ")";
    db.execSQL(CREATE_USER_TABLE);

    String CREATE_CERTIFICATES_TABLE = "CREATE TABLE " + TABLE_CERTIFICATES +
        "(" +
        KEY_CERT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        KEY_CERT_ACCOUNT_ID + " INTEGER NOT NULL," +
        KEY_CERT_TITLE + " TEXT NOT NULL," +
        KEY_CERT_ISSUED_BY + " TEXT," +
        KEY_CERT_ISSUE_DATE + " TEXT," +
        KEY_CERT_NUMBER + " TEXT," +
    KEY_CERT_DESCRIPTION + " TEXT," +
    KEY_CERT_FILE_URI + " TEXT," +
    KEY_CERT_FILE_NAME + " TEXT," +
    KEY_CERT_FILE_MIME_TYPE + " TEXT," +
    KEY_CERT_FILE_SIZE + " INTEGER," +
        KEY_CERT_CATEGORY + " TEXT," +
        KEY_CERT_STATUS + " TEXT DEFAULT 'Pending'," +
        KEY_CERT_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP," +
        "FOREIGN KEY(" + KEY_CERT_ACCOUNT_ID + ") REFERENCES " + TABLE_ACCOUNTS + "(" + KEY_ACCOUNT_ID + ") ON DELETE CASCADE" +
        ")";
    db.execSQL(CREATE_CERTIFICATES_TABLE);

    String CREATE_INTERNSHIPS_TABLE = "CREATE TABLE " + TABLE_INTERNSHIPS +
        "(" +
        KEY_INTERNSHIP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        KEY_INTERNSHIP_TITLE + " TEXT NOT NULL," +
        KEY_INTERNSHIP_ORGANIZATION + " TEXT," +
        KEY_INTERNSHIP_LINK + " TEXT," +
        KEY_INTERNSHIP_END_DATE + " TEXT," +
        KEY_INTERNSHIP_DESCRIPTION + " TEXT," +
        KEY_INTERNSHIP_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
        ")";
    db.execSQL(CREATE_INTERNSHIPS_TABLE);

    String CREATE_COUNSELLORS_TABLE = "CREATE TABLE " + TABLE_COUNSELLORS +
        "(" +
        KEY_COUNSELLOR_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        KEY_COUNSELLOR_NAME + " TEXT NOT NULL," +
        KEY_COUNSELLOR_EMAIL + " TEXT NOT NULL," +
        KEY_COUNSELLOR_PASSWORD + " TEXT NOT NULL," +
        KEY_COUNSELLOR_CERTIFICATIONS + " TEXT," +
        KEY_COUNSELLOR_ASSIGNED_USERS + " TEXT," +
        KEY_COUNSELLOR_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
        ")";
    db.execSQL(CREATE_COUNSELLORS_TABLE);

    insertDefaultData(db);
    }

    private void insertDefaultData(SQLiteDatabase db) {
        ContentValues studentAccount = new ContentValues();
        studentAccount.put(KEY_ACCOUNT_USER_ID, "student01");
        studentAccount.put(KEY_ACCOUNT_PASSWORD, "Student@123");
        studentAccount.put(KEY_ACCOUNT_ROLE, "STUDENT");
        studentAccount.put(KEY_ACCOUNT_FULL_NAME, "Kuchuru Sai Krishna Reddy");
        long studentAccountId = db.insert(TABLE_ACCOUNTS, null, studentAccount);

        ContentValues adminAccount = new ContentValues();
        adminAccount.put(KEY_ACCOUNT_USER_ID, "admin01");
        adminAccount.put(KEY_ACCOUNT_PASSWORD, "Admin@123");
        adminAccount.put(KEY_ACCOUNT_ROLE, "ADMIN");
        adminAccount.put(KEY_ACCOUNT_FULL_NAME, "Administrator");
        db.insert(TABLE_ACCOUNTS, null, adminAccount);

        ContentValues studentProfile = new ContentValues();
        studentProfile.put(KEY_USER_ACCOUNT_ID, studentAccountId);
        studentProfile.put(KEY_USER_SAP_ID, "70572300034");
        studentProfile.put(KEY_USER_FULL_NAME, "Kuchuru Sai Krishna Reddy");
        studentProfile.put(KEY_USER_EMAIL, "kuchurusai.krishna34@nmims.in");
        studentProfile.put(KEY_USER_MOBILE, "9392123577");
        studentProfile.put(KEY_USER_GENDER, "Male");
        studentProfile.put(KEY_USER_LINKEDIN, "https://linkedin.com/saikrishna");
        studentProfile.put(KEY_USER_BATCH_YEAR, "2027");
        studentProfile.put(KEY_USER_BRANCH, "Computer Science");
        studentProfile.put(KEY_USER_SPECIALIZATION, "Data Science");
        studentProfile.put(KEY_USER_AICTE_ID, "AICTE-001");
        studentProfile.put(KEY_USER_CGPA, "10.00");
        studentProfile.put(KEY_USER_BACKLOGS, "0");
        db.insert(TABLE_USER, null, studentProfile);

        insertCertificateSeed(db, studentAccountId,
                "Operating Systems Introduction",
                "Coursera",
                "2025-10-27",
                "Pending",
                "Foundational course covering processes, memory, and scheduling",
                "Academic");

        insertCertificateSeed(db, studentAccountId,
                "AWS Academy Machine Learning",
                "AWS Academy",
                "2025-04-17",
                "Pending",
                "Hands-on labs and projects on AWS ML services",
                "Technical");
    }

    private void insertCertificateSeed(SQLiteDatabase db,
                                       long accountId,
                                       String title,
                                       String issuer,
                                       String date,
                                       String status,
                                       String description,
                                       String category) {
        ContentValues certificate = new ContentValues();
        certificate.put(KEY_CERT_ACCOUNT_ID, accountId);
        certificate.put(KEY_CERT_TITLE, title);
        certificate.put(KEY_CERT_ISSUED_BY, issuer);
        certificate.put(KEY_CERT_ISSUE_DATE, date);
        certificate.put(KEY_CERT_STATUS, status);
        certificate.put(KEY_CERT_DESCRIPTION, description);
        certificate.put(KEY_CERT_CATEGORY, category);
        certificate.put(KEY_CERT_NUMBER, "");
    certificate.put(KEY_CERT_FILE_URI, "");
    certificate.put(KEY_CERT_FILE_NAME, "");
    certificate.put(KEY_CERT_FILE_MIME_TYPE, "");
    certificate.put(KEY_CERT_FILE_SIZE, 0);
        certificate.put(KEY_CERT_CREATED_AT, date);
        db.insert(TABLE_CERTIFICATES, null, certificate);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion != newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_COUNSELLORS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_INTERNSHIPS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CERTIFICATES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_ACCOUNTS);
            onCreate(db);
        }
    }

    public void addOrUpdateUser(long accountId, ContentValues values) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try (Cursor cursor = db.query(
                TABLE_USER,
                new String[]{KEY_USER_ID},
                KEY_USER_ACCOUNT_ID + " = ?",
                new String[]{String.valueOf(accountId)},
                null,
                null,
                null)) {
            values.put(KEY_USER_ACCOUNT_ID, accountId);
            if (cursor != null && cursor.moveToFirst()) {
                db.update(TABLE_USER, values, KEY_USER_ACCOUNT_ID + " = ?", new String[]{String.valueOf(accountId)});
            } else {
                db.insertOrThrow(TABLE_USER, null, values);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public Cursor getUser(long accountId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_USER, null, KEY_USER_ACCOUNT_ID + " = ?", new String[]{String.valueOf(accountId)}, null, null, null);
    }

    // Certificate CRUD Operations
    public long addCertificate(ContentValues values) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_CERTIFICATES, null, values);
    }

    public Cursor getCertificatesForAccount(long accountId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_CERTIFICATES, null, KEY_CERT_ACCOUNT_ID + " = ?",
                new String[]{String.valueOf(accountId)}, null, null, KEY_CERT_CREATED_AT + " DESC");
    }

    public Cursor getCertificateById(long accountId, int id) {
        SQLiteDatabase db = getReadableDatabase();
        String selection = KEY_CERT_ID + " = ? AND " + KEY_CERT_ACCOUNT_ID + " = ?";
        String[] args = new String[]{String.valueOf(id), String.valueOf(accountId)};
        return db.query(TABLE_CERTIFICATES, null, selection, args, null, null, null);
    }

    public int updateCertificate(long accountId, int id, ContentValues values) {
        SQLiteDatabase db = getWritableDatabase();
        String where = KEY_CERT_ID + " = ? AND " + KEY_CERT_ACCOUNT_ID + " = ?";
        String[] args = new String[]{String.valueOf(id), String.valueOf(accountId)};
        return db.update(TABLE_CERTIFICATES, values, where, args);
    }

    public int updateCertificateStatus(long accountId, int id, String status) {
        ContentValues values = new ContentValues();
        values.put(KEY_CERT_STATUS, status);
        return updateCertificate(accountId, id, values);
    }

    public int deleteCertificate(long accountId, int id) {
        SQLiteDatabase db = getWritableDatabase();
        String where = KEY_CERT_ID + " = ? AND " + KEY_CERT_ACCOUNT_ID + " = ?";
        String[] args = new String[]{String.valueOf(id), String.valueOf(accountId)};
        return db.delete(TABLE_CERTIFICATES, where, args);
    }

    public Cursor searchCertificates(long accountId, String query) {
        SQLiteDatabase db = getReadableDatabase();
        String selection = "(" + KEY_CERT_TITLE + " LIKE ? OR " + KEY_CERT_ISSUED_BY + " LIKE ?) AND "
                + KEY_CERT_ACCOUNT_ID + " = ?";
        String[] selectionArgs = new String[]{"%" + query + "%", "%" + query + "%",
                String.valueOf(accountId)};
        return db.query(TABLE_CERTIFICATES, null, selection, selectionArgs,
                null, null, KEY_CERT_CREATED_AT + " DESC");
    }

    public Cursor getAccountByCredentials(String userId, String password, String role) {
        SQLiteDatabase db = getReadableDatabase();
        String selection = KEY_ACCOUNT_USER_ID + " = ? AND " + KEY_ACCOUNT_PASSWORD + " = ?";
        String[] args;
        if (role != null && !role.isEmpty()) {
            selection += " AND " + KEY_ACCOUNT_ROLE + " = ?";
            args = new String[]{userId, password, role};
        } else {
            args = new String[]{userId, password};
        }
        return db.query(TABLE_ACCOUNTS, null, selection, args, null, null, null);
    }

    public Cursor getAccountByUserId(String userId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(
                TABLE_ACCOUNTS,
                null,
                KEY_ACCOUNT_USER_ID + " = ?",
                new String[]{userId},
                null,
                null,
                null
        );
    }

    public Cursor getAccountById(long accountId) {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_ACCOUNTS, null,
                KEY_ACCOUNT_ID + " = ?",
                new String[]{String.valueOf(accountId)}, null, null, null);
    }

    public int updateAccountPassword(long accountId, String newPassword) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_ACCOUNT_PASSWORD, newPassword);
        return db.update(TABLE_ACCOUNTS, values,
                KEY_ACCOUNT_ID + " = ?",
                new String[]{String.valueOf(accountId)});
    }

    public int getCertificateCount(long accountId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_CERTIFICATES + " WHERE " + KEY_CERT_ACCOUNT_ID + " = ?",
                new String[]{String.valueOf(accountId)})) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getCertificateCountByStatus(long accountId, String status) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_CERTIFICATES + " WHERE " + KEY_CERT_ACCOUNT_ID + " = ? AND " + KEY_CERT_STATUS + " = ?",
                new String[]{String.valueOf(accountId), status})) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public Cursor getAllCertificatesForAdmin() {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT c.*, a." + KEY_ACCOUNT_FULL_NAME + " AS student_full_name, "
                + "a." + KEY_ACCOUNT_USER_ID + " AS student_user_id "
                + "FROM " + TABLE_CERTIFICATES + " c LEFT JOIN " + TABLE_ACCOUNTS + " a ON c." + KEY_CERT_ACCOUNT_ID + " = a." + KEY_ACCOUNT_ID + " "
                + "ORDER BY c." + KEY_CERT_CREATED_AT + " DESC";
        return db.rawQuery(query, null);
    }

    public long createAccount(String userId, String password, String role, String fullName) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_ACCOUNT_USER_ID, userId);
        values.put(KEY_ACCOUNT_PASSWORD, password);
        values.put(KEY_ACCOUNT_ROLE, role);
        values.put(KEY_ACCOUNT_FULL_NAME, fullName);
        return db.insert(TABLE_ACCOUNTS, null, values);
    }

    public boolean isUserIdExists(String userId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_ACCOUNTS,
                new String[]{KEY_ACCOUNT_ID},
                KEY_ACCOUNT_USER_ID + " = ?",
                new String[]{userId},
                null,
                null,
                null)) {
            return cursor != null && cursor.moveToFirst();
        }
    }

    public long createAccountWithProfile(String userId, String password, String role, String fullName, String email) {
        SQLiteDatabase db = getWritableDatabase();
        long accountId = -1;
        db.beginTransaction();
        try {
            String normalizedRole = role != null ? role.trim().toUpperCase() : "STUDENT";

            ContentValues accountValues = new ContentValues();
            accountValues.put(KEY_ACCOUNT_USER_ID, userId);
            accountValues.put(KEY_ACCOUNT_PASSWORD, password);
            accountValues.put(KEY_ACCOUNT_ROLE, normalizedRole);
            accountValues.put(KEY_ACCOUNT_FULL_NAME, fullName);
            accountId = db.insertOrThrow(TABLE_ACCOUNTS, null, accountValues);

            if ("STUDENT".equalsIgnoreCase(normalizedRole)) {
                ContentValues profileValues = new ContentValues();
                profileValues.put(KEY_USER_ACCOUNT_ID, accountId);
                profileValues.put(KEY_USER_FULL_NAME, fullName);
                profileValues.put(KEY_USER_EMAIL, email);
                profileValues.put(KEY_USER_SAP_ID, "");
                profileValues.put(KEY_USER_MOBILE, "");
                profileValues.put(KEY_USER_GENDER, "");
                profileValues.put(KEY_USER_LINKEDIN, "");
                profileValues.put(KEY_USER_BATCH_YEAR, "");
                profileValues.put(KEY_USER_BRANCH, "");
                profileValues.put(KEY_USER_SPECIALIZATION, "");
                profileValues.put(KEY_USER_AICTE_ID, "");
                profileValues.put(KEY_USER_CGPA, "");
                profileValues.put(KEY_USER_BACKLOGS, "");
                db.insertOrThrow(TABLE_USER, null, profileValues);
            }

            db.setTransactionSuccessful();
        } catch (SQLiteConstraintException ignored) {
            accountId = -1;
        } catch (Exception ignored) {
            accountId = -1;
        } finally {
            db.endTransaction();
        }
        return accountId;
    }

    public long createStudentAccount(String userId, String password, String fullName, String email) {
        return createAccountWithProfile(userId, password, "STUDENT", fullName, email);
    }

    public int getTotalStudentCount() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_ACCOUNTS + " WHERE " + KEY_ACCOUNT_ROLE + " = ?",
                new String[]{"STUDENT"})) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getTotalCertificateCount() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CERTIFICATES, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getTotalCertificateCountByStatus(String status) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_CERTIFICATES + " WHERE " + KEY_CERT_STATUS + " = ?",
                new String[]{status})) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getTotalInternshipCount() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_INTERNSHIPS, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public int getTotalCounsellorCount() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_COUNSELLORS, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    public Map<String, Integer> getCertificateCountsByStatus() {
        Map<String, Integer> result = new HashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT " + KEY_CERT_STATUS + ", COUNT(*) FROM " + TABLE_CERTIFICATES +
                        " GROUP BY " + KEY_CERT_STATUS,
                null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String status = cursor.isNull(0) ? "Unknown" : cursor.getString(0);
                    int count = cursor.getInt(1);
                    result.put(status, count);
                } while (cursor.moveToNext());
            }
        }
        return result;
    }

    public Map<String, Integer> getCertificateCountsByCategory() {
        Map<String, Integer> result = new HashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        if (!hasColumn(db, TABLE_CERTIFICATES, KEY_CERT_CATEGORY)) {
            return result;
        }
        try (Cursor cursor = db.rawQuery(
                "SELECT COALESCE(" + KEY_CERT_CATEGORY + ", 'Uncategorised') AS category, COUNT(*) " +
                        "FROM " + TABLE_CERTIFICATES + " GROUP BY category",
                null)) {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    String category = cursor.getString(0);
                    int count = cursor.getInt(1);
                    result.put(category, count);
                } while (cursor.moveToNext());
            }
        }
        return result;
    }

    private boolean hasColumn(SQLiteDatabase db, String table, String column) {
        if (db == null || table == null || column == null) {
            return false;
        }
        try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null)) {
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    int nameIndex = cursor.getColumnIndex("name");
                    if (nameIndex != -1) {
                        String existingColumn = cursor.getString(nameIndex);
                        if (column.equalsIgnoreCase(existingColumn)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public static String getStringOrNull(Cursor cursor, String columnName) {
        if (cursor == null || columnName == null) {
            return null;
        }
        int index = cursor.getColumnIndex(columnName);
        if (index == -1 || cursor.isNull(index)) {
            return null;
        }
        return cursor.getString(index);
    }

    public static String getStringOrDefault(Cursor cursor, String columnName, String defaultValue) {
        String value = getStringOrNull(cursor, columnName);
        return value != null ? value : defaultValue;
    }

    public static int getIntOrDefault(Cursor cursor, String columnName, int defaultValue) {
        if (cursor == null || columnName == null) {
            return defaultValue;
        }
        int index = cursor.getColumnIndex(columnName);
        if (index == -1 || cursor.isNull(index)) {
            return defaultValue;
        }
        return cursor.getInt(index);
    }

    public static long getLongOrDefault(Cursor cursor, String columnName, long defaultValue) {
        if (cursor == null || columnName == null) {
            return defaultValue;
        }
        int index = cursor.getColumnIndex(columnName);
        if (index == -1 || cursor.isNull(index)) {
            return defaultValue;
        }
        return cursor.getLong(index);
    }

    public long getDefaultAccountIdForRole(String role) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_ACCOUNTS,
                new String[]{KEY_ACCOUNT_ID},
                KEY_ACCOUNT_ROLE + " = ?",
                new String[]{role},
                null,
                null,
                KEY_ACCOUNT_ID + " ASC",
                "1")) {
            if (cursor != null && cursor.moveToFirst()) {
                return getLongOrDefault(cursor, KEY_ACCOUNT_ID, -1L);
            }
        }
        return -1;
    }

    public Cursor getAllStudents() {
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT a." + KEY_ACCOUNT_ID + ", a." + KEY_ACCOUNT_USER_ID + ", a." + KEY_ACCOUNT_FULL_NAME +
                ", u." + KEY_USER_SAP_ID + ", u." + KEY_USER_EMAIL +
                " FROM " + TABLE_ACCOUNTS + " a LEFT JOIN " + TABLE_USER + " u ON a." + KEY_ACCOUNT_ID + " = u." + KEY_USER_ACCOUNT_ID +
                " WHERE a." + KEY_ACCOUNT_ROLE + " = ? ORDER BY a." + KEY_ACCOUNT_FULL_NAME + " COLLATE NOCASE";
        return db.rawQuery(query, new String[]{"STUDENT"});
    }

    public long addInternship(ContentValues values) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_INTERNSHIPS, null, values);
    }

    public Cursor getAllInternships() {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_INTERNSHIPS, null, null, null, null, null, KEY_INTERNSHIP_CREATED_AT + " DESC");
    }

    public int deleteInternship(long internshipId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_INTERNSHIPS, KEY_INTERNSHIP_ID + " = ?", new String[]{String.valueOf(internshipId)});
    }

    public long addCounsellor(ContentValues values) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_COUNSELLORS, null, values);
    }

    public Cursor getAllCounsellors() {
        SQLiteDatabase db = getReadableDatabase();
        return db.query(TABLE_COUNSELLORS, null, null, null, null, null, KEY_COUNSELLOR_CREATED_AT + " DESC");
    }

    public int deleteCounsellor(long counsellorId) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_COUNSELLORS, KEY_COUNSELLOR_ID + " = ?", new String[]{String.valueOf(counsellorId)});
    }
}

