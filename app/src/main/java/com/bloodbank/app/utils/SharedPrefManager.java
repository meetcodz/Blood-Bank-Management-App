package com.bloodbank.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {
    private static SharedPrefManager instance;
    private final SharedPreferences prefs;

    private SharedPrefManager(Context context) {
        prefs = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPrefManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefManager(context.getApplicationContext());
        }
        return instance;
    }

    public void saveUserSession(String uid, String role, String name, String bloodType, String email) {
        prefs.edit()
                .putString(Constants.PREF_USER_ID, uid)
                .putString(Constants.PREF_USER_ROLE, role)
                .putString(Constants.PREF_USER_NAME, name)
                .putString(Constants.PREF_USER_BLOOD_TYPE, bloodType)
                .putString(Constants.PREF_USER_EMAIL, email)
                .apply();
    }

    public String getUserId() { return prefs.getString(Constants.PREF_USER_ID, null); }
    public String getUserRole() { return prefs.getString(Constants.PREF_USER_ROLE, null); }
    public String getUserName() { return prefs.getString(Constants.PREF_USER_NAME, ""); }
    public String getUserBloodType() { return prefs.getString(Constants.PREF_USER_BLOOD_TYPE, ""); }
    public String getUserEmail() { return prefs.getString(Constants.PREF_USER_EMAIL, ""); }

    public boolean isLoggedIn() {
        return getUserId() != null;
    }

    public boolean isAdmin() {
        return Constants.ROLE_ADMIN.equals(getUserRole());
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
