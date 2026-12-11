package com.dobroedelo.charity.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class ThemePrefs {

    private static final String PREFS = "dobroe_delo_prefs";
    private static final String KEY_DARK = "dark_mode";

    private ThemePrefs() {
    }

    public static boolean isDarkMode(Context context) {
        SharedPreferences sp = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sp.getBoolean(KEY_DARK, false);
    }

    public static void setDarkMode(Context context, boolean enabled) {
        SharedPreferences sp = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean(KEY_DARK, enabled).apply();
        applyMode(enabled);
    }

    public static void applySavedTheme(Context context) {
        applyMode(isDarkMode(context));
    }

    private static void applyMode(boolean dark) {
        AppCompatDelegate.setDefaultNightMode(
                dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}
