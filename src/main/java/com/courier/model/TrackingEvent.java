package com.courier.model;

public class TrackingEvent {
    private int id;
    private int courierId;
    private String status;
    private String location;
    private String note;
    private java.sql.Timestamp createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCourierId() { return courierId; }
    public void setCourierId(int courierId) { this.courierId = courierId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public java.sql.Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(java.sql.Timestamp createdAt) { this.createdAt = createdAt; }

    public String getStatusLabel() {
        ShipmentStatus s = ShipmentStatus.parse(status);
        return s == null ? status : s.getLabel();
    }
}
