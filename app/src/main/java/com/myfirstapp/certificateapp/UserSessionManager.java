package com.myfirstapp.certificateapp;

import android.content.Context;
import android.content.SharedPreferences;

public class UserSessionManager {

    private static final String PREF_NAME = "certificate_app_session";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_ACCOUNT_ID = "account_id";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_ROLE = "role";
    private static final String KEY_REMEMBER = "remember";

    private final SharedPreferences preferences;
    private final SharedPreferences.Editor editor;

    public UserSessionManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = preferences.edit();
    }

    public void createLoginSession(long accountId, String userId, String email, String role, boolean rememberMe) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putLong(KEY_ACCOUNT_ID, accountId);
        editor.putString(KEY_USER_ID, userId);
        editor.putString(KEY_EMAIL, email);
        editor.putString(KEY_ROLE, role);
        editor.putBoolean(KEY_REMEMBER, rememberMe);
        editor.apply();
    }

    public long getAccountId() {
        return preferences.getLong(KEY_ACCOUNT_ID, -1);
    }

    public String getUserId() {
        return preferences.getString(KEY_USER_ID, "");
    }

    public String getEmail() {
        return preferences.getString(KEY_EMAIL, "");
    }

    public String getRole() {
        return preferences.getString(KEY_ROLE, "");
    }

    public boolean isLoggedIn() {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public boolean shouldRemember() {
        return preferences.getBoolean(KEY_REMEMBER, false);
    }

    public void clearSession() {
        editor.clear();
        editor.apply();
    }
}
