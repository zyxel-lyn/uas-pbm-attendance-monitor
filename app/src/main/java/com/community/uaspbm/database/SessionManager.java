package com.community.uaspbm.database;

import android.content.Context;
import android.content.SharedPreferences;

import com.community.uaspbm.model.User;

public class SessionManager {
    private static final String PREF_NAME = "community_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_EMPLOYEE_NUMBER = "employee_number";
    private static final String KEY_ROLE = "role";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(User user) {
        // SharedPreferences menyimpan status login sederhana tanpa server.
        preferences.edit()
                .putInt(KEY_USER_ID, user.getId())
                .putString(KEY_NAME, user.getName())
                .putString(KEY_EMAIL, user.getEmail())
                .putString(KEY_EMPLOYEE_NUMBER, user.getEmployeeNumber())
                .putString(KEY_ROLE, user.getRole())
                .apply();
    }

    public boolean isLoggedIn() {
        return getUserId() > 0;
    }

    public int getUserId() {
        return preferences.getInt(KEY_USER_ID, 0);
    }

    public String getName() {
        return preferences.getString(KEY_NAME, "Bujang Berutu");
    }

    public String getEmail() {
        return preferences.getString(KEY_EMAIL, "");
    }

    public String getEmployeeNumber() {
        return preferences.getString(KEY_EMPLOYEE_NUMBER, "12345678");
    }

    public String getRole() {
        return preferences.getString(KEY_ROLE, "Junior UX Designer");
    }

    public void clearSession() {
        preferences.edit().clear().apply();
    }
}
