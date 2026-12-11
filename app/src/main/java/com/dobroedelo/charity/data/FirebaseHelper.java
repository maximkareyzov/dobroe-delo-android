package com.dobroedelo.charity.data;

import android.content.Context;

import androidx.annotation.Nullable;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public final class FirebaseHelper {

    private static Boolean initialized;

    private FirebaseHelper() {
    }

    // проверяем, подключён ли google-services.json и инициализирован ли FirebaseApp
    public static boolean isFirebaseReady(Context context) {
        if (initialized != null) {
            return initialized;
        }
        try {
            if (FirebaseApp.getApps(context.getApplicationContext()).isEmpty()) {
                FirebaseApp app = FirebaseApp.initializeApp(context.getApplicationContext());
                initialized = (app != null);
            } else {
                initialized = true;
            }
        } catch (Exception e) {
            initialized = false;
        }
        return initialized;
    }

    @Nullable
    public static FirebaseAuth getAuth(Context context) {
        return isFirebaseReady(context) ? FirebaseAuth.getInstance() : null;
    }

    @Nullable
    public static FirebaseFirestore getFirestore(Context context) {
        return isFirebaseReady(context) ? FirebaseFirestore.getInstance() : null;
    }
}
