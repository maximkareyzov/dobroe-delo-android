package com.dobroedelo.charity;

import android.app.Application;

import com.dobroedelo.charity.data.AuthRepository;
import com.dobroedelo.charity.data.ThemePrefs;

public class DobroeDeloApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ThemePrefs.applySavedTheme(this);
        new AuthRepository(this).ensureDefaultDemoUserIfNoFirebase();
    }
}
