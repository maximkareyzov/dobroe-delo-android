package com.dobroedelo.charity.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

import com.dobroedelo.charity.model.Campaign;
import com.dobroedelo.charity.model.Donation;
import com.dobroedelo.charity.model.Fund;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CharityRepository {

    private static final String PREFS_FAV = "dobroe_delo_favorites";
    private static final String KEY_FAV_IDS = "favorite_ids";
    private static final String PREFS_LOCAL = "dobroe_delo_local_data";
    private static final String KEY_CUSTOM_DONATIONS = "custom_donations";

    private static CharityRepository instance;

    private final Context appContext;
    private final List<Fund> localFunds;
    private final List<Campaign> localCampaigns;
    private final List<Donation> localDonations;
    private final List<Donation> savedCustomDonations;
    private final Set<String> favoriteIds;

    private CharityRepository(Context context) {
        this.appContext = context.getApplicationContext();
        this.localFunds = SeedData.createFunds();
        this.localCampaigns = SeedData.createCampaigns();
        this.localDonations = SeedData.createInitialDonations(System.currentTimeMillis());
        this.savedCustomDonations = loadLocalCustomDonations();
        for (int i = savedCustomDonations.size() - 1; i >= 0; i--) {
            applyDonationInMemory(savedCustomDonations.get(i));
        }
        this.favoriteIds = loadLocalFavorites();
    }

    public static synchronized CharityRepository getInstance(Context context) {
        if (instance == null) {
            instance = new CharityRepository(context);
        }
        return instance;
    }

    public boolean isCloudMode() {
        return FirebaseHelper.isFirebaseReady(appContext);
    }

    public void loadCampaigns(DataCallback<List<Campaign>> callback) {
        FirebaseFirestore db = FirebaseHelper.getFirestore(appContext);
        if (db == null) {
            callback.onSuccess(new ArrayList<>(localCampaigns));
            return;
        }

        db.collection("campaigns").get()
                .addOnSuccessListener(snap -> {
                    if (snap.isEmpty()) {
                        seedFirestoreIfEmpty(db, () -> callback.onSuccess(new ArrayList<>(localCampaigns)));
                        return;
                    }
                    List<Campaign> result = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        Campaign item = doc.toObject(Campaign.class);
                        if (item != null) {
                            item.setId(doc.getId());
                            result.add(item);
                        }
                    }
                    result.sort((a, b) -> Boolean.compare(b.isUrgent(), a.isUrgent()));
                    localCampaigns.clear();
                    localCampaigns.addAll(result);
                    callback.onSuccess(result);
                })
                .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>(localCampaigns)));
    }

    public void loadCampaignById(String campaignId, DataCallback<Campaign> callback) {
        FirebaseFirestore db = FirebaseHelper.getFirestore(appContext);
        if (db == null) {
            Campaign found = findLocalCampaign(campaignId);
            if (found != null) callback.onSuccess(found);
            else callback.onError("Сбор не найден");
            return;
        }

        db.collection("campaigns").document(campaignId).get()
                .addOnSuccessListener(doc -> {
                    Campaign item = doc.toObject(Campaign.class);
                    if (item != null) {
                        item.setId(doc.getId());
                        callback.onSuccess(item);
                    } else {
                        Campaign fallback = findLocalCampaign(campaignId);
                        if (fallback != null) callback.onSuccess(fallback);
                        else callback.onError("Сбор не найден");
                    }
                })
                .addOnFailureListener(e -> {
                    Campaign fallback = findLocalCampaign(campaignId);
                    if (fallback != null) callback.onSuccess(fallback);
                    else callback.onError(e.getMessage());
                });
    }

    public void loadFunds(DataCallback<List<Fund>> callback) {
        FirebaseFirestore db = FirebaseHelper.getFirestore(appContext);
        if (db == null) {
            callback.onSuccess(new ArrayList<>(localFunds));
            return;
        }

        db.collection("funds").get()
                .addOnSuccessListener(snap -> {
                    if (snap.isEmpty()) {
                        seedFirestoreIfEmpty(db, () -> callback.onSuccess(new ArrayList<>(localFunds)));
                        return;
                    }
                    List<Fund> result = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        Fund f = doc.toObject(Fund.class);
                        if (f != null) {
                            f.setId(doc.getId());
                            result.add(f);
                        }
                    }
                    localFunds.clear();
                    localFunds.addAll(result);
                    callback.onSuccess(result);
                })
                .addOnFailureListener(e -> callback.onSuccess(new ArrayList<>(localFunds)));
    }

    @Nullable
    public Fund findFundById(String fundId) {
        for (Fund f : localFunds) {
            if (f.getId().equals(fundId)) return f;
        }
        return null;
    }

    public void loadDonationsForCampaign(String campaignId, DataCallback<List<Donation>> callback) {
        FirebaseFirestore db = FirebaseHelper.getFirestore(appContext);
        if (db == null) {
            List<Donation> list = new ArrayList<>();
            for (Donation d : localDonations) {
                if (campaignId.equals(d.getCampaignId())) list.add(d);
            }
            list.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
            callback.onSuccess(list);
            return;
        }

        db.collection("donations")
                .whereEqualTo("campaignId", campaignId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Donation> result = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        Donation d = doc.toObject(Donation.class);
                        if (d != null) {
                            d.setId(doc.getId());
                            result.add(d);
                        }
                    }
                    callback.onSuccess(result);
                })
                .addOnFailureListener(e -> {
                    List<Donation> list = new ArrayList<>();
                    for (Donation d : localDonations) {
                        if (campaignId.equals(d.getCampaignId())) list.add(d);
                    }
                    callback.onSuccess(list);
                });
    }

    public void loadDonationsForUser(String userId, DataCallback<List<Donation>> callback) {
        FirebaseFirestore db = FirebaseHelper.getFirestore(appContext);
        if (db == null) {
            List<Donation> list = new ArrayList<>();
            for (Donation d : localDonations) {
                if (userId.equals(d.getUserId())) list.add(d);
            }
            list.sort((a, b) -> Long.compare(b.getCreatedAt(), a.getCreatedAt()));
            callback.onSuccess(list);
            return;
        }

        db.collection("donations")
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Donation> result = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        Donation d = doc.toObject(Donation.class);
                        if (d != null) {
                            d.setId(doc.getId());
                            result.add(d);
                        }
                    }
                    callback.onSuccess(result);
                })
                .addOnFailureListener(e -> callback.onSuccess(Collections.emptyList()));
    }

    // оформление пожертвования: транзакционно обновляет сумму сбора и добавляет запись перевода
    public void makeDonation(Campaign campaign, String userId, String donorName, long amount,
                             boolean recurring, boolean anonymous, String paymentMethod,
                             String comment, DataCallback<Donation> callback) {
        String validationError = validateDonationAmount(amount);
        if (validationError != null) {
            callback.onError(validationError);
            return;
        }

        String id = "don_" + UUID.randomUUID().toString().substring(0, 8);
        Donation donation = new Donation(
                id,
                campaign.getId(),
                campaign.getTitle(),
                campaign.getFundName(),
                userId,
                anonymous ? "Аноним" : donorName,
                amount,
                recurring,
                anonymous,
                paymentMethod,
                comment == null ? "" : comment.trim(),
                System.currentTimeMillis()
        );

        FirebaseFirestore db = FirebaseHelper.getFirestore(appContext);
        if (db == null) {
            applyLocalDonation(campaign.getId(), donation);
            callback.onSuccess(donation);
            return;
        }

        DocumentReference campRef = db.collection("campaigns").document(campaign.getId());
        DocumentReference donRef = db.collection("donations").document(id);

        db.runTransaction(transaction -> {
            DocumentSnapshot snap = transaction.get(campRef);
            long currentCollected = snap.getLong("collectedAmount") != null
                    ? snap.getLong("collectedAmount") : campaign.getCollectedAmount();
            long currentDonors = snap.getLong("donorsCount") != null
                    ? snap.getLong("donorsCount") : campaign.getDonorsCount();

            transaction.update(campRef,
                    "collectedAmount", currentCollected + amount,
                    "donorsCount", currentDonors + 1);
            transaction.set(donRef, donation);
            return donation;
        }).addOnSuccessListener(saved -> {
            applyLocalDonation(campaign.getId(), donation);
            callback.onSuccess(saved);
        }).addOnFailureListener(e -> callback.onError("Не удалось сохранить перевод: " + e.getMessage()));
    }

    public boolean isFavorite(String campaignId) {
        return favoriteIds.contains(campaignId);
    }

    public Set<String> getFavoriteIds() {
        return new HashSet<>(favoriteIds);
    }

    public boolean toggleFavorite(String campaignId, @Nullable String userId) {
        boolean nowFavorite;
        if (favoriteIds.contains(campaignId)) {
            favoriteIds.remove(campaignId);
            nowFavorite = false;
        } else {
            favoriteIds.add(campaignId);
            nowFavorite = true;
        }
        saveLocalFavorites();

        FirebaseFirestore db = FirebaseHelper.getFirestore(appContext);
        if (db != null && userId != null && !userId.isEmpty()) {
            DocumentReference userRef = db.collection("users").document(userId);
            if (nowFavorite) {
                userRef.update("favoriteCampaignIds", FieldValue.arrayUnion(campaignId));
            } else {
                userRef.update("favoriteCampaignIds", FieldValue.arrayRemove(campaignId));
            }
        }
        return nowFavorite;
    }

    // чистые вспомогательные методы (используются в UI и проверяются unit-тестами)
    @Nullable
    public static String validateDonationAmount(long amount) {
        if (amount < 10) return "Минимальная сумма пожертвования — 10 ₽";
        if (amount > 10_000_000L) return "Слишком большая сумма для одного перевода";
        return null;
    }

    public static List<Campaign> filterCampaigns(List<Campaign> all, String category, String query) {
        String cleanQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        boolean allCategories = category == null || category.isEmpty() || SeedData.CATEGORY_ALL.equals(category);

        List<Campaign> result = new ArrayList<>();
        for (Campaign c : all) {
            if (!allCategories && !category.equalsIgnoreCase(c.getCategory())) {
                continue;
            }
            if (!cleanQuery.isEmpty()) {
                boolean matchesTitle = c.getTitle() != null && c.getTitle().toLowerCase(Locale.ROOT).contains(cleanQuery);
                boolean matchesFund = c.getFundName() != null && c.getFundName().toLowerCase(Locale.ROOT).contains(cleanQuery);
                boolean matchesDesc = c.getShortDescription() != null && c.getShortDescription().toLowerCase(Locale.ROOT).contains(cleanQuery);
                if (!matchesTitle && !matchesFund && !matchesDesc) continue;
            }
            result.add(c);
        }
        return result;
    }

    public static long calculateTotalDonated(List<Donation> donations) {
        long sum = 0;
        for (Donation d : donations) {
            sum += d.getAmount();
        }
        return sum;
    }

    public static int countUniqueCampaigns(List<Donation> donations) {
        Set<String> ids = new HashSet<>();
        for (Donation d : donations) {
            if (d.getCampaignId() != null) ids.add(d.getCampaignId());
        }
        return ids.size();
    }

    private void applyLocalDonation(String campaignId, Donation donation) {
        applyDonationInMemory(donation);
        savedCustomDonations.add(0, donation);
        saveLocalCustomDonations();
    }

    private void applyDonationInMemory(Donation donation) {
        localDonations.add(0, donation);
        Campaign c = findLocalCampaign(donation.getCampaignId());
        if (c != null) {
            c.setCollectedAmount(c.getCollectedAmount() + donation.getAmount());
            c.setDonorsCount(c.getDonorsCount() + 1);
        }
    }

    private List<Donation> loadLocalCustomDonations() {
        List<Donation> result = new ArrayList<>();
        SharedPreferences sp = appContext.getSharedPreferences(PREFS_LOCAL, Context.MODE_PRIVATE);
        String json = sp.getString(KEY_CUSTOM_DONATIONS, null);
        if (json == null || json.isEmpty()) return result;
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                result.add(new Donation(
                        o.getString("id"),
                        o.getString("campaignId"),
                        o.getString("campaignTitle"),
                        o.getString("fundName"),
                        o.getString("userId"),
                        o.getString("donorName"),
                        o.getLong("amount"),
                        o.getBoolean("recurring"),
                        o.getBoolean("anonymous"),
                        o.getString("paymentMethod"),
                        o.optString("comment", ""),
                        o.getLong("createdAt")
                ));
            }
        } catch (JSONException ignored) {
            // если формат сохранённых данных повреждён, просто пропускаем
        }
        return result;
    }

    private void saveLocalCustomDonations() {
        JSONArray array = new JSONArray();
        try {
            for (Donation d : savedCustomDonations) {
                JSONObject o = new JSONObject();
                o.put("id", d.getId());
                o.put("campaignId", d.getCampaignId());
                o.put("campaignTitle", d.getCampaignTitle());
                o.put("fundName", d.getFundName());
                o.put("userId", d.getUserId());
                o.put("donorName", d.getDonorName());
                o.put("amount", d.getAmount());
                o.put("recurring", d.isRecurring());
                o.put("anonymous", d.isAnonymous());
                o.put("paymentMethod", d.getPaymentMethod());
                o.put("comment", d.getComment() != null ? d.getComment() : "");
                o.put("createdAt", d.getCreatedAt());
                array.put(o);
            }
        } catch (JSONException ignored) {
            return;
        }
        SharedPreferences sp = appContext.getSharedPreferences(PREFS_LOCAL, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_CUSTOM_DONATIONS, array.toString()).apply();
    }

    @Nullable
    private Campaign findLocalCampaign(String campaignId) {
        for (Campaign c : localCampaigns) {
            if (c.getId().equals(campaignId)) return c;
        }
        return null;
    }

    private void seedFirestoreIfEmpty(FirebaseFirestore db, Runnable onComplete) {
        WriteBatch batch = db.batch();
        for (Fund f : localFunds) {
            batch.set(db.collection("funds").document(f.getId()), f);
        }
        for (Campaign c : localCampaigns) {
            batch.set(db.collection("campaigns").document(c.getId()), c);
        }
        batch.commit().addOnCompleteListener(t -> onComplete.run());
    }

    private Set<String> loadLocalFavorites() {
        SharedPreferences sp = appContext.getSharedPreferences(PREFS_FAV, Context.MODE_PRIVATE);
        Set<String> stored = sp.getStringSet(KEY_FAV_IDS, Collections.emptySet());
        return new HashSet<>(stored);
    }

    private void saveLocalFavorites() {
        SharedPreferences sp = appContext.getSharedPreferences(PREFS_FAV, Context.MODE_PRIVATE);
        sp.edit().putStringSet(KEY_FAV_IDS, new HashSet<>(favoriteIds)).apply();
    }
}
