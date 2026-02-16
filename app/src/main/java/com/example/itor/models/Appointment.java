package com.example.itor.models;

public class Appointment {

    // --- קבועים לסוגי התורים ---
    public static final String TYPE_HAIRCUT = "HAIRCUT";        // תספורת (15 דק)
    public static final String TYPE_BEARD = "BEARD";            // סידור זקן (15 דק)
    public static final String TYPE_FULL = "FULL";              // תספורת + זקן (30 דק)
    public static final String TYPE_ADMIN_BLOCK = "ADMIN_BLOCK";// חסימה של מנהל

    private String appointmentId;
    private String date;
    private String startTime;
    private String type;
    private String clientUid;
    private String clientName;

    public Appointment() {
        // חובה בנאי ריק בשביל Firebase
    }

    public Appointment(String appointmentId, String date, String startTime, String type, String clientUid, String clientName) {
        this.appointmentId = appointmentId;
        this.date = date;
        this.startTime = startTime;
        this.type = type;
        this.clientUid = clientUid;
        this.clientName = clientName;
    }

    // פונקציה שמחזירה את אורך התור לפי הסוג שלו
    public int getDurationInMinutes() {
        if (TYPE_FULL.equals(type)) {
            return 30;
        } else {
            return 15;
        }
    }

    // --- Getters and Setters ---
    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getClientUid() { return clientUid; }
    public void setClientUid(String clientUid) { this.clientUid = clientUid; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}