package com.example.eventmanageradmin.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Event implements Serializable {
    private int eventId;
    private String eventName;
    private String eventDate;
    private String location;
    private String organizer;
    private String description;
    private String contactEmail;
    private String contactPhone;
    private String imagePath;
    private int syncStatus; // 0 = chưa đồng bộ Cloud, 1 = đã đồng bộ
    private int totalSessions;
    private List<Session> sessions = new ArrayList<>();

    // Constructor rỗng (bắt buộc cho Firebase)
    public Event() {
    }

    // Constructor dùng khi tạo Event mới (chưa có ID)
    public Event(String eventName, String eventDate, String location, String organizer,
                 String description, String contactEmail, String contactPhone, String imagePath) {
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.location = location;
        this.organizer = organizer;
        this.description = description;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.imagePath = imagePath;
        this.syncStatus = 0;
    }

    // Constructor đầy đủ dùng khi đọc từ SQLite
    public Event(int eventId, String eventName, String eventDate, String location, String organizer,
                 String description, String contactEmail, String contactPhone, String imagePath,
                 int syncStatus, int totalSessions) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.eventDate = eventDate;
        this.location = location;
        this.organizer = organizer;
        this.description = description;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.imagePath = imagePath;
        this.syncStatus = syncStatus;
        this.totalSessions = totalSessions;
    }

    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }

    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }

    public String getEventDate() { return eventDate; }
    public void setEventDate(String eventDate) { this.eventDate = eventDate; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getOrganizer() { return organizer; }
    public void setOrganizer(String organizer) { this.organizer = organizer; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public int getSyncStatus() { return syncStatus; }
    public void setSyncStatus(int syncStatus) { this.syncStatus = syncStatus; }

    public int getTotalSessions() { return totalSessions; }
    public void setTotalSessions(int totalSessions) { this.totalSessions = totalSessions; }

    public List<Session> getSessions() { return sessions; }
    public void setSessions(List<Session> sessions) { this.sessions = sessions; }
}