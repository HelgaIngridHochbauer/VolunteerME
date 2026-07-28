package com.example.projectpmd_volunteerme.util;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Utility class to manage user preferences and session data
 */
public class PreferenceManager {
    private static final String PREF_NAME = "volunteerme_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";

    private final SharedPreferences preferences;
    private final SharedPreferences.Editor editor;

    public PreferenceManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
    }

    /**
     * Saves user session information
     */
    public void saveUserSession(long userId, String role, String name, String email) {
        editor.putLong(KEY_USER_ID, userId);
        editor.putString(KEY_USER_ROLE, role);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    /**
     * Saves user login information (simplified version)
     */
    public void saveUserLogin(long userId, String role, String email) {
        editor.putLong(KEY_USER_ID, userId);
        editor.putString(KEY_USER_ROLE, role);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    /**
     * Checks if user is logged in
     */
    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Get stored user ID
     */
    public long getUserId() {
        return preferences.getLong(KEY_USER_ID, -1);
    }

    /**
     * Get stored user role
     */
    public String getUserRole() {
        return preferences.getString(KEY_USER_ROLE, "");
    }

    /**
     * Get stored user name
     */
    public String getUserName() {
        return preferences.getString(KEY_USER_NAME, "");
    }

    /**
     * Get stored user email
     */
    public String getUserEmail() {
        return preferences.getString(KEY_USER_EMAIL, "");
    }

    /**
     * Clear all user data
     */
    public void clearUserData() {
        editor.clear();
        editor.apply();
    }
} 