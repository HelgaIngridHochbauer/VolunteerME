package com.example.projectpmd_volunteerme.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Utility class to manage user preferences
 */
public class PreferenceManager {
    private static final String PREF_NAME = "volunteer_me_prefs";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private final SharedPreferences sharedPreferences;

    public PreferenceManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Save user login information
     * 
     * @param userId The user ID
     * @param userRole The user role (VOLUNTEER, ORGANIZATION)
     * @param email The user email
     */
    public void saveUserLogin(int userId, String userRole, String email) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USER_ROLE, userRole);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    /**
     * Clear all saved preferences (logout)
     */
    public void clearUserData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }

    /**
     * Check if user is logged in
     * 
     * @return true if user is logged in, false otherwise
     */
    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    /**
     * Get the currently logged in user's ID
     * 
     * @return The user ID or -1 if not logged in
     */
    public int getUserId() {
        return sharedPreferences.getInt(KEY_USER_ID, -1);
    }

    /**
     * Get the currently logged in user's role
     * 
     * @return The user role or empty string if not logged in
     */
    public String getUserRole() {
        return sharedPreferences.getString(KEY_USER_ROLE, "");
    }

    /**
     * Get the currently logged in user's email
     * 
     * @return The user email or empty string if not logged in
     */
    public String getUserEmail() {
        return sharedPreferences.getString(KEY_USER_EMAIL, "");
    }
} 