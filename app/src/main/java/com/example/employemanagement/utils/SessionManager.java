package com.example.employemanagement.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.UUID;

/**
 * Professional Session Manager for handling user authentication tokens
 * Uses SharedPreferences for secure token storage
 */
public class SessionManager {

    private static final String PREF_NAME = "EmployeeManagementSession";
    private static final String KEY_TOKEN = "session_token";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_LOGIN_TIME = "login_time";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private SharedPreferences pref;
    private SharedPreferences.Editor editor;
    private Context context;

    public SessionManager(Context context) {
        this.context = context;
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    /**
     * Create and save session token after successful login
     * @param username The username of the logged-in user
     */
    public void createSession(String username) {
        // Generate a unique token
        String token = generateToken();
        
        // Save session data
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_USERNAME, username);
        editor.putLong(KEY_LOGIN_TIME, System.currentTimeMillis());
        editor.apply(); // Use apply() for async write
    }

    /**
     * Check if user is logged in
     * @return true if token exists and user is logged in
     */
    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false) && 
               pref.getString(KEY_TOKEN, null) != null;
    }

    /**
     * Get the current session token
     * @return session token or null if not logged in
     */
    public String getToken() {
        return pref.getString(KEY_TOKEN, null);
    }

    /**
     * Get the logged-in username
     * @return username or null if not logged in
     */
    public String getUsername() {
        return pref.getString(KEY_USERNAME, null);
    }

    /**
     * Get login timestamp
     * @return login time in milliseconds
     */
    public long getLoginTime() {
        return pref.getLong(KEY_LOGIN_TIME, 0);
    }

    /**
     * Clear session and logout user
     * Removes all session data including token
     */
    public void logout() {
        editor.clear();
        editor.apply();
    }

    /**
     * Generate a unique session token
     * @return unique token string
     */
    private String generateToken() {
        // Generate a unique token using UUID and timestamp
        return UUID.randomUUID().toString() + "_" + System.currentTimeMillis();
    }

    /**
     * Check if token is valid (optional: can add expiration logic here)
     * @return true if token exists and is valid
     */
    public boolean isTokenValid() {
        String token = getToken();
        if (token == null) {
            return false;
        }
        
        // Optional: Add token expiration check
        // For now, token is valid as long as it exists
        // You can add expiration logic here if needed
        // long loginTime = getLoginTime();
        // long currentTime = System.currentTimeMillis();
        // long sessionDuration = 24 * 60 * 60 * 1000; // 24 hours
        // return (currentTime - loginTime) < sessionDuration;
        
        return true;
    }
}

