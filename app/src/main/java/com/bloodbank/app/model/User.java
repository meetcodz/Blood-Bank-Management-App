package com.bloodbank.app.model;

public class User {
    private String uid;
    private String name;
    private String email;
    private String phone;
    private String bloodType;
    private int age;
    private String address;
    private String role; // "user" or "admin"
    private String profileImageUrl;
    private int timesDonated;
    private String lastDonationDate;
    private boolean availableToDonate;
    private long createdAt;

    public User() {} // Required for Firebase

    public User(String uid, String name, String email, String phone,
                String bloodType, int age, String address, String role) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.bloodType = bloodType;
        this.age = age;
        this.address = address;
        this.role = role;
        this.timesDonated = 0;
        this.availableToDonate = true;
        this.createdAt = System.currentTimeMillis();
    }

    // Getters
    public String getUid() { return uid; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getBloodType() { return bloodType; }
    public int getAge() { return age; }
    public String getAddress() { return address; }
    public String getRole() { return role; }
    public String getProfileImageUrl() { return profileImageUrl; }
    public int getTimesDonated() { return timesDonated; }
    public String getLastDonationDate() { return lastDonationDate; }
    public boolean isAvailableToDonate() { return availableToDonate; }
    public long getCreatedAt() { return createdAt; }

    // Setters
    public void setUid(String uid) { this.uid = uid; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }
    public void setAge(int age) { this.age = age; }
    public void setAddress(String address) { this.address = address; }
    public void setRole(String role) { this.role = role; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }
    public void setTimesDonated(int timesDonated) { this.timesDonated = timesDonated; }
    public void setLastDonationDate(String lastDonationDate) { this.lastDonationDate = lastDonationDate; }
    public void setAvailableToDonate(boolean availableToDonate) { this.availableToDonate = availableToDonate; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
