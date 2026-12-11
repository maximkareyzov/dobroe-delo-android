package com.dobroedelo.charity.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.dobroedelo.charity.model.UserProfile;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AuthRepository {

    private static final String PREFS = "dobroe_delo_auth";
    private static final String KEY_UID = "uid";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";

    private final Context appContext;

    public AuthRepository(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public boolean isSignedIn() {
        return getCurrentUser() != null;
    }

    @Nullable
    public UserProfile getCurrentUser() {
        FirebaseAuth auth = FirebaseHelper.getAuth(appContext);
        if (auth != null) {
            FirebaseUser user = auth.getCurrentUser();
            if (user == null) return null;
            String name = user.getDisplayName();
            if (name == null || name.trim().isEmpty()) {
                name = "Донор";
            }
            return new UserProfile(user.getUid(), name, user.getEmail() != null ? user.getEmail() : "");
        }

        SharedPreferences sp = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String uid = sp.getString(KEY_UID, null);
        if (uid == null) return null;
        return new UserProfile(
                uid,
                sp.getString(KEY_NAME, "Максим Яшин"),
                sp.getString(KEY_EMAIL, "maxim@example.com")
        );
    }

    public void signIn(String email, String password, DataCallback<UserProfile> callback) {
        String cleanEmail = email == null ? "" : email.trim();
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            callback.onError("Введите корректный email");
            return;
        }
        if (password == null || password.length() < 6) {
            callback.onError("Пароль должен быть не короче 6 символов");
            return;
        }

        FirebaseAuth auth = FirebaseHelper.getAuth(appContext);
        if (auth != null) {
            auth.signInWithEmailAndPassword(cleanEmail, password)
                    .addOnSuccessListener(result -> {
                        UserProfile profile = getCurrentUser();
                        if (profile != null) {
                            callback.onSuccess(profile);
                        } else {
                            callback.onError("Не удалось получить данные профиля");
                        }
                    })
                    .addOnFailureListener(e -> callback.onError(mapAuthError(e.getMessage())));
            return;
        }

        // локальный режим без google-services.json
        String name = cleanEmail.substring(0, cleanEmail.indexOf('@'));
        if (!name.isEmpty()) {
            name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        }
        saveLocalUser("demo_user", name, cleanEmail);
        callback.onSuccess(new UserProfile("demo_user", name, cleanEmail));
    }

    public void register(String name, String email, String password, DataCallback<UserProfile> callback) {
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim();

        if (cleanName.length() < 2) {
            callback.onError("Укажите имя (минимум 2 символа)");
            return;
        }
        if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
            callback.onError("Введите корректный email");
            return;
        }
        if (password == null || password.length() < 6) {
            callback.onError("Пароль должен быть не короче 6 символов");
            return;
        }

        FirebaseAuth auth = FirebaseHelper.getAuth(appContext);
        if (auth != null) {
            auth.createUserWithEmailAndPassword(cleanEmail, password)
                    .addOnSuccessListener(result -> {
                        FirebaseUser user = result.getUser();
                        if (user == null) {
                            callback.onError("Не удалось создать пользователя");
                            return;
                        }
                        UserProfileChangeRequest req = new UserProfileChangeRequest.Builder()
                                .setDisplayName(cleanName)
                                .build();
                        user.updateProfile(req).addOnCompleteListener(task -> {
                            saveUserDocInFirestore(user.getUid(), cleanName, cleanEmail);
                            callback.onSuccess(new UserProfile(user.getUid(), cleanName, cleanEmail));
                        });
                    })
                    .addOnFailureListener(e -> callback.onError(mapAuthError(e.getMessage())));
            return;
        }

        saveLocalUser("demo_user", cleanName, cleanEmail);
        callback.onSuccess(new UserProfile("demo_user", cleanName, cleanEmail));
    }

    public void signOut() {
        FirebaseAuth auth = FirebaseHelper.getAuth(appContext);
        if (auth != null) {
            auth.signOut();
        }
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply();
    }

    public void ensureDefaultDemoUserIfNoFirebase() {
        if (FirebaseHelper.isFirebaseReady(appContext)) return;
        SharedPreferences sp = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!sp.contains("initialized")) {
            sp.edit()
                    .putBoolean("initialized", true)
                    .putString(KEY_UID, "demo_user")
                    .putString(KEY_NAME, "Максим Яшин")
                    .putString(KEY_EMAIL, "maxim@example.com")
                    .apply();
        }
    }

    private void saveLocalUser(String uid, String name, String email) {
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean("initialized", true)
                .putString(KEY_UID, uid)
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .apply();
    }

    private void saveUserDocInFirestore(String uid, String name, String email) {
        FirebaseFirestore db = FirebaseHelper.getFirestore(appContext);
        if (db == null) return;
        Map<String, Object> doc = new HashMap<>();
        doc.put("name", name);
        doc.put("email", email);
        doc.put("favoriteCampaignIds", new ArrayList<String>());
        db.collection("users").document(uid).set(doc);
    }

    private String mapAuthError(@Nullable String raw) {
        if (raw == null) return "Ошибка авторизации. Попробуйте ещё раз.";
        if (raw.contains("email address is already in use")) return "Этот email уже зарегистрирован";
        if (raw.contains("password is invalid") || raw.contains("INVALID_LOGIN_CREDENTIALS")) {
            return "Неверный email или пароль";
        }
        if (raw.contains("network error")) return "Нет подключения к интернету";
        return raw;
    }
}
