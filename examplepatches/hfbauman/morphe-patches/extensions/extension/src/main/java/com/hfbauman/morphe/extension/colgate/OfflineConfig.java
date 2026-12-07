package com.hfbauman.morphe.extension.colgate;

import android.app.Application;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

@SuppressWarnings("unused")
public final class OfflineConfig {
    private static final String TAG = "ColgateOffline";

    // These defaults can be overridden at patch time by Morphe patch options,
    // or at runtime via /sdcard/Android/data/<pkg>/files/seed.json
    public static volatile boolean forceOffline = false;
    public static volatile long accountId = 100001L;
    public static volatile long profileId = 200001L;
    public static volatile String pubId = "OFFLINE-0001";
    public static volatile String email = "offline@local.hum";
    public static volatile String firstName = "Colgate User";
    public static volatile String country = "US";
    public static volatile String birthday = "2000-01-01";
    public static volatile String gender = "M";
    public static volatile String handedness = "R";
    public static volatile int brushingGoalTime = 120;

    private static volatile Application appContext;
    private static volatile boolean seedLoaded = false;
    private static volatile JSONArray seedBrushings = null;

    static {
        configure(
                defaultForceOffline(),
                defaultAccountId(),
                defaultProfileId(),
                defaultEmail(),
                defaultFirstName(),
                defaultGoalTime(),
                defaultHandedness()
        );
    }

    private OfflineConfig() {}

    public static boolean defaultForceOffline() { return false; }
    public static String defaultAccountId() { return "100001"; }
    public static String defaultProfileId() { return "200001"; }
    public static String defaultEmail() { return "offline@local.hum"; }
    public static String defaultFirstName() { return "Colgate User"; }
    public static String defaultGoalTime() { return "120"; }
    public static String defaultHandedness() { return "R"; }

    public static void configure(
            boolean forceOfflineVal,
            String accountIdStr,
            String profileIdStr,
            String emailVal,
            String firstNameVal,
            String goalTimeStr,
            String handednessVal
    ) {
        forceOffline = forceOfflineVal;
        try {
            if (accountIdStr != null && !accountIdStr.trim().isEmpty()) {
                accountId = Long.parseLong(accountIdStr.trim());
            }
        } catch (Throwable ignored) {}
        try {
            if (profileIdStr != null && !profileIdStr.trim().isEmpty()) {
                profileId = Long.parseLong(profileIdStr.trim());
            }
        } catch (Throwable ignored) {}
        if (emailVal != null && !emailVal.trim().isEmpty()) email = emailVal.trim();
        if (firstNameVal != null && !firstNameVal.trim().isEmpty()) firstName = firstNameVal.trim();
        try {
            if (goalTimeStr != null && !goalTimeStr.trim().isEmpty()) {
                brushingGoalTime = Integer.parseInt(goalTimeStr.trim());
            }
        } catch (Throwable ignored) {}
        if (handednessVal != null && !handednessVal.trim().isEmpty()) handedness = handednessVal.trim();
    }

    public static void setContext(Application app) {
        appContext = app;
        loadRuntimeOverrides();
    }

    public static Application getContext() {
        return appContext;
    }

    public static boolean isForceOffline() {
        if (forceOffline) return true;
        Application app = appContext;
        if (app != null) {
            File ext = app.getExternalFilesDir(null);
            if (ext != null && new File(ext, "force_offline").exists()) {
                return true;
            }
        }
        return false;
    }

    public static JSONArray getSeedBrushings() {
        loadRuntimeOverrides();
        return seedBrushings;
    }

    public static synchronized void loadRuntimeOverrides() {
        if (seedLoaded) return;
        Application app = appContext;
        if (app == null) return;
        seedLoaded = true;

        try {
            File ext = app.getExternalFilesDir(null);
            if (ext == null) return;
            File seedFile = new File(ext, "seed.json");
            if (!seedFile.exists() || !seedFile.isFile()) return;

            String jsonText = readFileUtf8(seedFile);
            JSONObject root = new JSONObject(jsonText);

            if (root.has("force_offline")) forceOffline = root.optBoolean("force_offline", forceOffline);
            if (root.has("id")) accountId = root.optLong("id", accountId);
            if (root.has("account_id")) accountId = root.optLong("account_id", accountId);
            if (root.has("owner_profile_id")) profileId = root.optLong("owner_profile_id", profileId);
            if (root.has("profile_id")) profileId = root.optLong("profile_id", profileId);
            if (root.has("pubid")) pubId = root.optString("pubid", pubId);
            if (root.has("email")) email = root.optString("email", email);
            if (root.has("country")) country = root.optString("country", country);

            JSONObject profile = null;
            JSONArray profiles = root.optJSONArray("profiles");
            if (profiles != null && profiles.length() > 0) {
                profile = profiles.optJSONObject(0);
            } else if (root.has("profile")) {
                profile = root.optJSONObject("profile");
            }
            if (profile != null) {
                if (profile.has("id")) profileId = profile.optLong("id", profileId);
                if (profile.has("first_name")) firstName = profile.optString("first_name", firstName);
                if (profile.has("birthday")) birthday = profile.optString("birthday", birthday);
                if (profile.has("gender")) gender = profile.optString("gender", gender);
                if (profile.has("survey_handedness")) handedness = profile.optString("survey_handedness", handedness);
                if (profile.has("brushing_goal_time")) brushingGoalTime = profile.optInt("brushing_goal_time", brushingGoalTime);
            } else {
                if (root.has("first_name")) firstName = root.optString("first_name", firstName);
                if (root.has("birthday")) birthday = root.optString("birthday", birthday);
                if (root.has("gender")) gender = root.optString("gender", gender);
                if (root.has("survey_handedness")) handedness = root.optString("survey_handedness", handedness);
                if (root.has("brushing_goal_time")) brushingGoalTime = root.optInt("brushing_goal_time", brushingGoalTime);
            }

            if (root.has("brushings")) {
                seedBrushings = root.optJSONArray("brushings");
            }

            Log.i(TAG, "Loaded runtime seed.json for account " + accountId + " (" + firstName + ")");
        } catch (Throwable t) {
            Log.e(TAG, "Failed to load seed.json", t);
        }
    }

    public static JSONObject buildAccountResponseJson(String overrideEmail) {
        loadRuntimeOverrides();
        String activeEmail = (overrideEmail != null && !overrideEmail.isEmpty()) ? overrideEmail : email;
        try {
            JSONObject profile = new JSONObject();
            profile.put("id", profileId);
            profile.put("first_name", firstName);
            profile.put("is_owner_profile", true);
            profile.put("address_country", country);
            profile.put("gender", gender);
            profile.put("survey_handedness", handedness);
            profile.put("account", (int) accountId);
            profile.put("brushing_number", 0);
            profile.put("brushing_goal_time", brushingGoalTime);
            profile.put("created_at", "2020-12-15T23:09:06+0000");
            profile.put("application", "hum");
            profile.put("needs_update", false);
            profile.put("inapp_sounds_enabled", true);

            JSONArray profiles = new JSONArray();
            profiles.put(profile);

            JSONObject account = new JSONObject();
            account.put("id", accountId);
            account.put("owner_profile_id", profileId);
            account.put("email", activeEmail);
            account.put("email_verified", true);
            account.put("weekly_digest_subscription", false);
            account.put("news_email_subscription", false);
            account.put("amazon_drs_enabled", false);
            account.put("pubid", pubId);
            account.put("appid", "offline-app-id");
            account.put("beta", false);
            account.put("phone_number", "");
            account.put("access_token", "offline_access_token_" + accountId);
            account.put("refresh_token", "offline_refresh_token_" + accountId);
            account.put("token_expires", "2099-12-31T23:59:59+0000");
            account.put("updated_at", "2026-12-01T00:00:00");
            account.put("profiles", profiles);
            account.put("country", country);
            return account;
        } catch (Throwable t) {
            Log.e(TAG, "Error building AccountResponse JSON", t);
            return new JSONObject();
        }
    }

    private static String readFileUtf8(File f) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (FileInputStream in = new FileInputStream(f)) {
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
}
