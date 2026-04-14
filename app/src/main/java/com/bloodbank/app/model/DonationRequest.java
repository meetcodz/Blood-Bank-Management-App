package com.bloodbank.app.model;

public class DonationRequest {
    private String requestId;
    private String requesterId;
    private String requesterName;
    private String patientName;
    private String bloodType;
    private int units;
    private String hospital;
    private String urgency; // low, medium, high, critical
    private String status;  // pending, approved, rejected
    private String notes;
    private long timestamp;

    public DonationRequest() {} // Required for Firebase

    public DonationRequest(String requesterId, String requesterName, String patientName,
                           String bloodType, int units, String hospital,
                           String urgency, String notes) {
        this.requesterId = requesterId;
        this.requesterName = requesterName;
        this.patientName = patientName;
        this.bloodType = bloodType;
        this.units = units;
        this.hospital = hospital;
        this.urgency = urgency;
        this.notes = notes;
        this.status = "pending";
        this.timestamp = System.currentTimeMillis();
    }

    // Getters
    public String getRequestId() { return requestId; }
    public String getRequesterId() { return requesterId; }
    public String getRequesterName() { return requesterName; }
    public String getPatientName() { return patientName; }
    public String getBloodType() { return bloodType; }
    public int getUnits() { return units; }
    public String getHospital() { return hospital; }
    public String getUrgency() { return urgency; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }
    public long getTimestamp() { return timestamp; }

    // Setters
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public void setRequesterId(String requesterId) { this.requesterId = requesterId; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }
    public void setUnits(int units) { this.units = units; }
    public void setHospital(String hospital) { this.hospital = hospital; }
    public void setUrgency(String urgency) { this.urgency = urgency; }
    public void setStatus(String status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
