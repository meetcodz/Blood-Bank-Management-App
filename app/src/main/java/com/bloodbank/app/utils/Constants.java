package com.bloodbank.app.utils;

public class Constants {
    // Firebase Database paths
    public static final String DB_USERS = "bloodbank_users";
    public static final String DB_DONATION_REQUESTS = "bloodbank_donationRequests";
    public static final String DB_BLOOD_BANKS = "bloodbank_bloodBanks";
    public static final String DB_BLOOD_RECORDS = "bloodbank_bloodRecords";

    // User roles
    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";

    // Request status
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_APPROVED = "approved";
    public static final String STATUS_REJECTED = "rejected";

    // Urgency levels
    public static final String URGENCY_LOW = "Low";
    public static final String URGENCY_MEDIUM = "Medium";
    public static final String URGENCY_HIGH = "High";
    public static final String URGENCY_CRITICAL = "Critical";

    // Blood types array (for quick access)
    public static final String[] BLOOD_TYPES = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};

    // Intent extras
    public static final String EXTRA_DONOR_ID = "donor_id";
    public static final String EXTRA_REQUEST_ID = "request_id";
    public static final String EXTRA_IS_ADMIN = "is_admin";
    public static final String EXTRA_DONOR_OBJECT = "donor_object";

    // SharedPref keys
    public static final String PREF_NAME = "BloodBankPrefs";
    public static final String PREF_USER_ID = "user_id";
    public static final String PREF_USER_ROLE = "user_role";
    public static final String PREF_USER_NAME = "user_name";
    public static final String PREF_USER_BLOOD_TYPE = "user_blood_type";
    public static final String PREF_USER_EMAIL = "user_email";

    // Map defaults (Gwalior as a default starting point)
    public static final double DEFAULT_LAT = 26.2183;
    public static final double DEFAULT_LNG = 78.1828;
    public static final int DEFAULT_MAP_ZOOM = 14;
}
