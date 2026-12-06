package com.example.eventmanageradmin.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.eventmanageradmin.models.Event;
import com.example.eventmanageradmin.models.Session;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventManagerAdmin.db";
    private static final int DATABASE_VERSION = 1;

    // Bảng Events
    private static final String TABLE_EVENTS = "events";
    private static final String COL_EVENT_ID = "event_id";
    private static final String COL_EVENT_NAME = "event_name";
    private static final String COL_EVENT_DATE = "event_date";
    private static final String COL_LOCATION = "location";
    private static final String COL_ORGANIZER = "organizer";
    private static final String COL_DESCRIPTION = "description";
    private static final String COL_EMAIL = "contact_email";
    private static final String COL_PHONE = "contact_phone";
    private static final String COL_IMAGE_PATH = "image_path";
    private static final String COL_SYNC_STATUS = "sync_status";

    // Bảng Sessions
    private static final String TABLE_SESSIONS = "sessions";
    private static final String COL_SESSION_ID = "session_id";
    private static final String COL_SESSION_NAME = "session_name";
    private static final String COL_SESSION_TIME = "session_time";
    private static final String COL_SPEAKER = "speaker";
    private static final String COL_ROOM = "room";
    private static final String COL_SESSION_TYPE = "session_type";
    private static final String COL_SESSION_DESC = "description";

    // Bảng lưu ID các sự kiện đã xóa ở local để xóa trên Firebase khi Sync
    private static final String TABLE_DELETED_EVENTS = "deleted_events";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true); // Bật Cascade Delete
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createEventsTable = "CREATE TABLE " + TABLE_EVENTS + " (" +
                COL_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EVENT_NAME + " TEXT NOT NULL, " +
                COL_EVENT_DATE + " TEXT NOT NULL, " +
                COL_LOCATION + " TEXT NOT NULL, " +
                COL_ORGANIZER + " TEXT NOT NULL, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_EMAIL + " TEXT, " +
                COL_PHONE + " TEXT, " +
                COL_IMAGE_PATH + " TEXT, " +
                COL_SYNC_STATUS + " INTEGER DEFAULT 0)";

        String createSessionsTable = "CREATE TABLE " + TABLE_SESSIONS + " (" +
                COL_SESSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_EVENT_ID + " INTEGER NOT NULL, " +
                COL_SESSION_NAME + " TEXT NOT NULL, " +
                COL_SESSION_TIME + " TEXT NOT NULL, " +
                COL_SPEAKER + " TEXT, " +
                COL_ROOM + " TEXT, " +
                COL_SESSION_TYPE + " TEXT NOT NULL, " +
                COL_SESSION_DESC + " TEXT, " +
                "FOREIGN KEY(" + COL_EVENT_ID + ") REFERENCES " + TABLE_EVENTS + "(" + COL_EVENT_ID + ") ON DELETE CASCADE)";

        String createDeletedTable = "CREATE TABLE " + TABLE_DELETED_EVENTS + " (" +
                COL_EVENT_ID + " INTEGER PRIMARY KEY)";

        db.execSQL(createEventsTable);
        db.execSQL(createSessionsTable);
        db.execSQL(createDeletedTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DELETED_EVENTS);
        onCreate(db);
    }

    // ==================== EVENT CRUD & VALIDATION ====================

    public boolean isDuplicateEvent(String name, String date, int excludeEventId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT 1 FROM " + TABLE_EVENTS + " WHERE LOWER(" + COL_EVENT_NAME + ") = LOWER(?) AND " +
                        COL_EVENT_DATE + " = ? AND " + COL_EVENT_ID + " != ?",
                new String[]{name.trim(), date.trim(), String.valueOf(excludeEventId)});
        boolean exists = cursor.moveToFirst();
        cursor.close();
        return exists;
    }

    public long insertEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EVENT_NAME, event.getEventName());
        values.put(COL_EVENT_DATE, event.getEventDate());
        values.put(COL_LOCATION, event.getLocation());
        values.put(COL_ORGANIZER, event.getOrganizer());
        values.put(COL_DESCRIPTION, event.getDescription());
        values.put(COL_EMAIL, event.getContactEmail());
        values.put(COL_PHONE, event.getContactPhone());
        values.put(COL_IMAGE_PATH, event.getImagePath());
        values.put(COL_SYNC_STATUS, 0);
        return db.insert(TABLE_EVENTS, null, values);
    }

    public int updateEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EVENT_NAME, event.getEventName());
        values.put(COL_EVENT_DATE, event.getEventDate());
        values.put(COL_LOCATION, event.getLocation());
        values.put(COL_ORGANIZER, event.getOrganizer());
        values.put(COL_DESCRIPTION, event.getDescription());
        values.put(COL_EMAIL, event.getContactEmail());
        values.put(COL_PHONE, event.getContactPhone());
        values.put(COL_IMAGE_PATH, event.getImagePath());
        values.put(COL_SYNC_STATUS, 0); // Đánh dấu cần đồng bộ lại Cloud
        return db.update(TABLE_EVENTS, values, COL_EVENT_ID + " = ?", new String[]{String.valueOf(event.getEventId())});
    }

    public void deleteEvent(int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Ghi lại ID để xóa trên Cloud khi Sync
        ContentValues delVal = new ContentValues();
        delVal.put(COL_EVENT_ID, eventId);
        db.insertWithOnConflict(TABLE_DELETED_EVENTS, null, delVal, SQLiteDatabase.CONFLICT_IGNORE);

        // Xóa Event (Sessions sẽ tự xóa theo nhờ ON DELETE CASCADE)
        db.delete(TABLE_EVENTS, COL_EVENT_ID + " = ?", new String[]{String.valueOf(eventId)});
    }

    public List<Event> getAllEvents() {
        String query = "SELECT e.*, COUNT(s." + COL_SESSION_ID + ") AS session_count " +
                "FROM " + TABLE_EVENTS + " e " +
                "LEFT JOIN " + TABLE_SESSIONS + " s ON e." + COL_EVENT_ID + " = s." + COL_EVENT_ID + " " +
                "GROUP BY e." + COL_EVENT_ID + " ORDER BY e." + COL_EVENT_ID + " DESC";
        return executeEventQuery(query, null);
    }

    public Event getEventById(int eventId) {
        String query = "SELECT e.*, COUNT(s." + COL_SESSION_ID + ") AS session_count " +
                "FROM " + TABLE_EVENTS + " e " +
                "LEFT JOIN " + TABLE_SESSIONS + " s ON e." + COL_EVENT_ID + " = s." + COL_EVENT_ID + " " +
                "WHERE e." + COL_EVENT_ID + " = ? GROUP BY e." + COL_EVENT_ID;
        List<Event> result = executeEventQuery(query, new String[]{String.valueOf(eventId)});
        return result.isEmpty() ? null : result.get(0);
    }

    // ==================== SEARCH EVENTS & SESSIONS ====================

    public List<Event> searchEvents(String keyword) {
        String pattern = "%" + keyword.trim() + "%";
        String query = "SELECT e.*, COUNT(s." + COL_SESSION_ID + ") AS session_count " +
                "FROM " + TABLE_EVENTS + " e " +
                "LEFT JOIN " + TABLE_SESSIONS + " s ON e." + COL_EVENT_ID + " = s." + COL_EVENT_ID + " " +
                "WHERE e." + COL_EVENT_NAME + " LIKE ? OR e." + COL_DESCRIPTION + " LIKE ? " +
                "GROUP BY e." + COL_EVENT_ID + " ORDER BY e." + COL_EVENT_ID + " DESC";
        return executeEventQuery(query, new String[]{pattern, pattern});
    }

    public List<Event> advancedSearchEvents(String date, String organizer) {
        String datePattern = "%" + date.trim() + "%";
        String orgPattern = "%" + organizer.trim() + "%";
        String query = "SELECT e.*, COUNT(s." + COL_SESSION_ID + ") AS session_count " +
                "FROM " + TABLE_EVENTS + " e " +
                "LEFT JOIN " + TABLE_SESSIONS + " s ON e." + COL_EVENT_ID + " = s." + COL_EVENT_ID + " " +
                "WHERE e." + COL_EVENT_DATE + " LIKE ? AND e." + COL_ORGANIZER + " LIKE ? " +
                "GROUP BY e." + COL_EVENT_ID + " ORDER BY e." + COL_EVENT_ID + " DESC";
        return executeEventQuery(query, new String[]{datePattern, orgPattern});
    }

    private List<Event> executeEventQuery(String query, String[] args) {
        List<Event> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, args);
        if (cursor.moveToFirst()) {
            do {
                Event event = new Event(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_EVENT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_EVENT_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ORGANIZER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_PATH)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_SYNC_STATUS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow("session_count"))
                );
                list.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // ==================== SESSION CRUD & SEARCH ====================

    public int getNextSessionId() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT seq FROM sqlite_sequence WHERE name = ?", new String[]{TABLE_SESSIONS});
        int nextId = 1;
        if (cursor.moveToFirst()) {
            nextId = cursor.getInt(0) + 1;
        }
        cursor.close();
        return nextId;
    }

    public long insertSession(Session session) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EVENT_ID, session.getEventId());
        values.put(COL_SESSION_NAME, session.getSessionName());
        values.put(COL_SESSION_TIME, session.getSessionTime());
        values.put(COL_SPEAKER, session.getSpeaker());
        values.put(COL_ROOM, session.getRoom());
        values.put(COL_SESSION_TYPE, session.getSessionType());
        values.put(COL_SESSION_DESC, session.getDescription());
        long res = db.insert(TABLE_SESSIONS, null, values);
        markEventUnsynced(session.getEventId());
        return res;
    }

    public int updateSession(Session session) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SESSION_NAME, session.getSessionName());
        values.put(COL_SESSION_TIME, session.getSessionTime());
        values.put(COL_SPEAKER, session.getSpeaker());
        values.put(COL_ROOM, session.getRoom());
        values.put(COL_SESSION_TYPE, session.getSessionType());
        values.put(COL_SESSION_DESC, session.getDescription());
        int rows = db.update(TABLE_SESSIONS, values, COL_SESSION_ID + " = ?", new String[]{String.valueOf(session.getSessionId())});
        markEventUnsynced(session.getEventId());
        return rows;
    }

    public void deleteSession(int sessionId, int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SESSIONS, COL_SESSION_ID + " = ?", new String[]{String.valueOf(sessionId)});
        markEventUnsynced(eventId);
    }

    public List<Session> getSessionsByEventId(int eventId) {
        return searchSessions(eventId, "");
    }

    public List<Session> searchSessions(int eventId, String keyword) {
        List<Session> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String pattern = "%" + keyword.trim() + "%";
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_SESSIONS + " WHERE " + COL_EVENT_ID + " = ? AND (" +
                        COL_SESSION_NAME + " LIKE ? OR " + COL_SESSION_DESC + " LIKE ?) ORDER BY " + COL_SESSION_ID + " ASC",
                new String[]{String.valueOf(eventId), pattern, pattern});
        if (cursor.moveToFirst()) {
            do {
                list.add(new Session(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_SESSION_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_EVENT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_TIME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_SPEAKER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_ROOM)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_SESSION_DESC))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    // ==================== CLOUD SYNC HELPERS ====================

    public void markEventUnsynced(int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SYNC_STATUS, 0);
        db.update(TABLE_EVENTS, values, COL_EVENT_ID + " = ?", new String[]{String.valueOf(eventId)});
    }

    public void markEventSynced(int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SYNC_STATUS, 1);
        db.update(TABLE_EVENTS, values, COL_EVENT_ID + " = ?", new String[]{String.valueOf(eventId)});
    }

    public List<Event> getEventsToSync() {
        String query = "SELECT e.*, COUNT(s." + COL_SESSION_ID + ") AS session_count " +
                "FROM " + TABLE_EVENTS + " e " +
                "LEFT JOIN " + TABLE_SESSIONS + " s ON e." + COL_EVENT_ID + " = s." + COL_EVENT_ID + " " +
                "WHERE e." + COL_SYNC_STATUS + " = 0 GROUP BY e." + COL_EVENT_ID;
        List<Event> unsyncedEvents = executeEventQuery(query, null);
        for (Event e : unsyncedEvents) {
            e.setSessions(getSessionsByEventId(e.getEventId()));
        }
        return unsyncedEvents;
    }

    public List<Integer> getDeletedEventIds() {
        List<Integer> ids = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_EVENT_ID + " FROM " + TABLE_DELETED_EVENTS, null);
        if (cursor.moveToFirst()) {
            do {
                ids.add(cursor.getInt(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return ids;
    }

    public void clearDeletedEventId(int eventId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_DELETED_EVENTS, COL_EVENT_ID + " = ?", new String[]{String.valueOf(eventId)});
    }
}


