package com.tim8.stokobatku.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.tim8.stokobatku.model.User;

public class SessionManager {
    private static final String PREF_NAME = "StokObatKuSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_NAMA_LENGKAP = "namaLengkap";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_ROLE = "role";

    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public void saveUserSession(User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, user.getIdUser());
        editor.putString(KEY_NAMA_LENGKAP, user.getNamaLengkap());
        editor.putString(KEY_USERNAME, user.getUsername());
        editor.putString(KEY_ROLE, user.getRole());
        editor.apply();
    }

    public boolean isLoggedIn() {
        return sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public User getUserDetails() {
        if (!isLoggedIn()) return null;
        User user = new User();
        user.setIdUser(sharedPreferences.getInt(KEY_USER_ID, 0));
        user.setNamaLengkap(sharedPreferences.getString(KEY_NAMA_LENGKAP, ""));
        user.setUsername(sharedPreferences.getString(KEY_USERNAME, ""));
        user.setRole(sharedPreferences.getString(KEY_ROLE, ""));
        return user;
    }

    public String getUserRole() {
        return sharedPreferences.getString(KEY_ROLE, "petugas");
    }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(getUserRole());
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
