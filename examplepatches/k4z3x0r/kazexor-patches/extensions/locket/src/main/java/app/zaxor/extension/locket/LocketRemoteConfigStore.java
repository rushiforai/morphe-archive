/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketRemoteConfigStore.java
// Java / Android API 26+ / Separate-prefs Firebase Remote Config override store & native/RNFB hook bridge

package app.zaxor.extension.locket;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

/**
 * Stores user-defined Firebase Remote Config overrides in an isolated {@code locket_patches_rc}
 * {@link SharedPreferences} file, captures the live {@code FirebaseRemoteConfig} singleton without
 * hardcoding R8 method names, and services both native getter hooks and RNFB's {@code values} map.
 */
@SuppressWarnings({"unused", "rawtypes", "unchecked"})
public final class LocketRemoteConfigStore {

    private static final String PREFS_NAME = "locket_patches_rc";

    /** Bytecode-verified Locket 2.2.3 Hermes/Firebase Remote Config preset toggles: {key, targetValue, labelVi, labelEn}. */
    public static final String[][] VERIFIED_LAB_PRESETS = {
            {"enable_streak_record", "true", "Kỷ lục Streak", "Streak Record"},
            {"hide_settings_regular_invite_banner", "true", "Ẩn banner mời bạn", "Hide Invite Banner"},
            {"hide_mutual_counter", "true", "Ẩn đếm bạn chung", "Hide Mutual Counter"},
            {"allow_skip_email_after_phone_sign_in", "true", "Bỏ qua Email (SĐT)", "Skip Email (Phone)"},
            {"allow_skip_email_existing_user", "true", "Bỏ qua Email (Cũ)", "Skip Email (Existing)"},
            {"allow_skip_username_sign_in", "true", "Bỏ qua Username", "Skip Username"},
            {"enable_auto_performance_tracking", "false", "Tắt đo hiệu năng", "No Perf Tracking"},
            {"enable_auto_session_tracking", "false", "Tắt theo dõi phiên", "No Session Tracking"},
            {"android_home_trip_top_refresh", "true", "Làm mới nhanh đầu Home", "Home Top Refresh"},
            {"android_foreground_service_enabled", "true", "Đồng bộ nền ổn định", "Foreground Sync"},
            {"daily_reminder_config", "null", "Tắt nhắc chụp hàng ngày", "Mute Daily Reminder"},
            {"signup_survey", "", "Ẩn khảo sát đăng ký", "Hide Signup Survey"}
    };

    public enum ValueKind {
        BOOL,
        NUMBER,
        JSON,
        STRING
    }

    public static final class RcEntry {
        public final String key;
        public final String baseValue;
        public final String overrideValue;
        public final String effectiveValue;
        public final String source;
        public final ValueKind kind;
        public final boolean modified;

        public RcEntry(
                String key,
                String baseValue,
                String overrideValue,
                String source,
                ValueKind kind
        ) {
            this.key = key;
            this.baseValue = baseValue != null ? baseValue : "";
            this.overrideValue = overrideValue;
            this.modified = overrideValue != null;
            this.effectiveValue = this.modified ? overrideValue : this.baseValue;
            this.source = source != null ? source : "static";
            this.kind = kind != null ? kind : ValueKind.STRING;
        }
    }

    private static volatile Context appContext;
    private static volatile SharedPreferences cachedPrefs;
    private static volatile Object remoteConfigInstance;
    private static volatile String getAllMethodName = "getAll";
    private static volatile String getSourceMethodName = "getSource";

    private LocketRemoteConfigStore() {
    }

    public static void init(Context context) {
        if (context == null || LocketPatchesSettings.isIsolatedProcess()) {
            return;
        }
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
    }

    /**
     * Registers patch-time fingerprinted method names for obfuscated {@code FirebaseRemoteConfig.getAll()}
     * and {@code FirebaseRemoteConfigValue.getSource()}. Called from {@code MainApplication.onCreate}.
     */
    public static void configureReflection(String getAllName, String getSourceName) {
        if (getAllName != null && !getAllName.isEmpty()) {
            getAllMethodName = getAllName;
        }
        if (getSourceName != null && !getSourceName.isEmpty()) {
            getSourceMethodName = getSourceName;
        }
        LocketPatchesLogger.debug("RC", "Configured RC reflection: getAll="
                + getAllMethodName + ", getSource=" + getSourceMethodName);
    }

    /** Single-register overload ({@code "getAll|getSource"}) for {@code MainApplication.onCreate}. */
    public static void configureReflectionPacked(String spec) {
        if (spec == null) {
            return;
        }
        int sep = spec.indexOf('|');
        if (sep <= 0 || sep >= spec.length() - 1) {
            return;
        }
        configureReflection(spec.substring(0, sep), spec.substring(sep + 1));
    }

    /** Captures the live {@code FirebaseRemoteConfig} singleton for explorer enumeration. */
    public static void captureInstance(Object instance) {
        if (instance != null && remoteConfigInstance != instance) {
            remoteConfigInstance = instance;
            LocketPatchesLogger.debug("RC", "Captured FirebaseRemoteConfig singleton: "
                    + instance.getClass().getName());
        }
    }

    public static boolean isFeatureActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.REMOTE_CONFIG_EXPLORER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.REMOTE_CONFIG_EXPLORER);
    }

    private static boolean isUnlockGoldActive() {
        return LocketPatchesSettings.isApplied(LocketPatchFeature.UNLOCK_LOCKET_GOLD)
                && LocketPatchesSettings.isActive(LocketPatchFeature.UNLOCK_LOCKET_GOLD);
    }

    /**
     * Pure helper combining automatic {@code UNLOCK_LOCKET_GOLD} feature-gate overrides (for Locket
     * 1.247.3 RNFB + FirebaseRemoteConfig) with manual Remote Config Explorer overrides (manual
     * overrides always win when both are active; #83).
     */
    static Map<String, String> resolveEffectiveOverrides(
            Map<String, String> manualOverrides,
            boolean rcExplorerActive,
            boolean goldActive
    ) {
        if (!goldActive && (!rcExplorerActive || manualOverrides == null || manualOverrides.isEmpty())) {
            return Collections.emptyMap();
        }
        Map<String, String> merged = new HashMap<>();
        if (goldActive) {
            merged.putAll(LocketNative223ConfigBridge.buildGoldFeatureGateOverrides());
        }
        if (rcExplorerActive && manualOverrides != null && !manualOverrides.isEmpty()) {
            merged.putAll(manualOverrides);
        }
        return merged;
    }

    /** Native hook helper for {@code FirebaseRemoteConfig.getBoolean(String)}. Returns {@code null} to fall through. */
    public static Boolean getBooleanOverride(String key) {
        String raw = getActiveOverrideRaw(key);
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim().toLowerCase(Locale.US);
        if ("true".equals(trimmed) || "1".equals(trimmed)) {
            return Boolean.TRUE;
        }
        if ("false".equals(trimmed) || "0".equals(trimmed)) {
            return Boolean.FALSE;
        }
        return null;
    }

    /** Native hook helper for {@code FirebaseRemoteConfig.getString(String)}. Returns {@code null} to fall through. */
    public static String getStringOverride(String key) {
        return getActiveOverrideRaw(key);
    }

    /** Native hook helper for {@code FirebaseRemoteConfig.getLong(String)}. Returns {@code null} to fall through. */
    public static Long getLongOverride(String key) {
        String raw = getActiveOverrideRaw(key);
        if (raw == null) {
            return null;
        }
        try {
            return Long.valueOf(Long.parseLong(raw.trim()));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /** Native hook helper for {@code FirebaseRemoteConfig.getDouble(String)}. Returns {@code null} to fall through. */
    public static Double getDoubleOverride(String key) {
        String raw = getActiveOverrideRaw(key);
        if (raw == null) {
            return null;
        }
        try {
            double val = Double.parseDouble(raw.trim());
            return Double.isNaN(val) || Double.isInfinite(val) ? null : Double.valueOf(val);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /**
     * Rewrites {@code UniversalFirebaseConfigModule}'s {@code values} map in place with active
     * Gold feature-gate overrides (when {@code UNLOCK_LOCKET_GOLD} is enabled on Locket 1.247.3)
     * plus user overrides ({@code Bundle{value, source="remote"}}). Never touches top-level flags.
     */
    public static void applyOverridesToRNFBValuesMap(Map values) {
        if (values == null) {
            return;
        }
        boolean rcActive = isFeatureActive();
        boolean goldActive = isUnlockGoldActive();
        Map<String, String> overrides = resolveEffectiveOverrides(
                rcActive ? getAllOverrides() : Collections.emptyMap(),
                rcActive,
                goldActive);
        if (overrides.isEmpty()) {
            return;
        }
        for (Map.Entry<String, String> entry : overrides.entrySet()) {
            Bundle b = new Bundle();
            b.putString("value", entry.getValue());
            b.putString("source", "remote");
            values.put(entry.getKey(), b);
        }
        LocketPatchesLogger.info("RC", "Applied " + overrides.size() + " Remote Config override(s) to RNFB values");
    }

    public static void setOverride(Context context, String key, String value) {
        if (key == null || key.trim().isEmpty() || value == null) {
            return;
        }
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && !prefs.edit().putString(key.trim(), value).commit()) {
            LocketPatchesLogger.warn("RC", "Failed to save RC override for " + key);
        }
        LocketPatchesLogger.info("RC", "Set RC override: " + key.trim());
    }

    public static void removeOverride(Context context, String key) {
        if (key == null || key.isEmpty()) {
            return;
        }
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(key)) {
            if (!prefs.edit().remove(key).commit()) {
                LocketPatchesLogger.warn("RC", "Failed to remove RC override for " + key);
            }
            LocketPatchesLogger.info("RC", "Removed RC override: " + key);
        }
    }

    public static void clearAll(Context context) {
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && !prefs.edit().clear().commit()) {
            LocketPatchesLogger.warn("RC", "Failed to clear RC overrides");
        }
        LocketPatchesLogger.info("RC", "Cleared all RC overrides");
    }

    public static int getOverrideCount() {
        SharedPreferences prefs = preferences();
        if (prefs == null) {
            return 0;
        }
        Map<String, ?> all = prefs.getAll();
        return all == null ? 0 : all.size();
    }

    public static Map<String, String> getAllOverrides() {
        SharedPreferences prefs = preferences();
        if (prefs == null) {
            return Collections.emptyMap();
        }
        Map<String, ?> raw = prefs.getAll();
        if (raw == null || raw.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, String> out = new HashMap<>(raw.size());
        for (Map.Entry<String, ?> e : raw.entrySet()) {
            if (e.getKey() != null && e.getValue() instanceof String) {
                out.put(e.getKey(), (String) e.getValue());
            }
        }
        return out;
    }

    /** Enumerates all live Firebase Remote Config keys merged with persisted local overrides. */
    public static List<RcEntry> getAllEntries() {
        Map<String, String> baseValues = new HashMap<>();
        Map<String, String> baseSources = new HashMap<>();
        Object rc = remoteConfigInstance;
        if (rc != null) {
            try {
                Method getAll = rc.getClass().getMethod(getAllMethodName);
                Object result = getAll.invoke(rc);
                if (result instanceof Map) {
                    Map<?, ?> map = (Map<?, ?>) result;
                    for (Map.Entry<?, ?> e : map.entrySet()) {
                        if (!(e.getKey() instanceof String) || e.getValue() == null) {
                            continue;
                        }
                        String k = (String) e.getKey();
                        Object rcVal = e.getValue();
                        String strVal = invokeAsString(rcVal);
                        String src = invokeSourceName(rcVal);
                        baseValues.put(k, strVal);
                        baseSources.put(k, src);
                    }
                }
            } catch (Exception ex) {
                LocketPatchesLogger.warn("RC", "Failed to enumerate FirebaseRemoteConfig keys: " + ex.getMessage());
            }
        }

        Map<String, String> overrides = getAllOverrides();
        TreeSet<String> allKeys = new TreeSet<>(baseValues.keySet());
        allKeys.addAll(overrides.keySet());

        List<RcEntry> entries = new ArrayList<>(allKeys.size());
        for (String key : allKeys) {
            String base = baseValues.get(key);
            String ov = overrides.get(key);
            String src = baseSources.containsKey(key) ? baseSources.get(key) : "override";
            String sample = base != null && !base.isEmpty() ? base : (ov != null ? ov : "");
            ValueKind kind = inferKind(sample);
            entries.add(new RcEntry(key, base, ov, src, kind));
        }
        Collections.sort(entries, new Comparator<RcEntry>() {
            @Override
            public int compare(RcEntry a, RcEntry b) {
                if (a.modified != b.modified) {
                    return a.modified ? -1 : 1;
                }
                return a.key.compareToIgnoreCase(b.key);
            }
        });
        return entries;
    }

    /** Infers the natural editor type for a Remote Config string value. */
    public static ValueKind inferKind(String raw) {
        if (raw == null) {
            return ValueKind.STRING;
        }
        String t = raw.trim();
        if (t.isEmpty()) {
            return ValueKind.STRING;
        }
        if ("true".equalsIgnoreCase(t) || "false".equalsIgnoreCase(t)) {
            return ValueKind.BOOL;
        }
        if ((t.startsWith("{") && t.endsWith("}")) || (t.startsWith("[") && t.endsWith("]"))) {
            if (validateJson(t) == null) {
                return ValueKind.JSON;
            }
        }
        if (isValidNumber(t)) {
            return ValueKind.NUMBER;
        }
        return ValueKind.STRING;
    }

    /** Validates [raw] for [kind]. Returns {@code null} when valid, else a human-readable error. */
    public static String validateValue(ValueKind kind, String raw) {
        if (raw == null) {
            return "Value cannot be empty.";
        }
        String trimmed = raw.trim();
        switch (kind) {
            case BOOL:
                if ("true".equalsIgnoreCase(trimmed) || "false".equalsIgnoreCase(trimmed)) {
                    return null;
                }
                return "Enter true or false.";
            case NUMBER:
                if (trimmed.isEmpty() || !isValidNumber(trimmed)) {
                    return "Enter a valid number (e.g. 42 or 3.14).";
                }
                return null;
            case JSON:
                return validateJson(trimmed);
            case STRING:
            default:
                return null;
        }
    }

    /** Strictly validates JSON objects or arrays via Android's {@code org.json} parser. */
    public static String validateJson(String raw) {
        if (raw == null) {
            return "JSON cannot be empty.";
        }
        String t = raw.trim();
        if (t.isEmpty()) {
            return "JSON cannot be empty.";
        }
        try {
            if (t.startsWith("{") && t.endsWith("}")) {
                new JSONObject(t);
                return null;
            }
            if (t.startsWith("[") && t.endsWith("]")) {
                new JSONArray(t);
                return null;
            }
            return "JSON must be a valid object or array.";
        } catch (JSONException ex) {
            return "Invalid JSON: " + ex.getMessage();
        }
    }

    /** Formats a JSON string with 2-space indentation for readability, or returns raw on error. */
    public static String prettyPrintJson(String raw) {
        if (raw == null) {
            return "";
        }
        String t = raw.trim();
        try {
            if (t.startsWith("{") && t.endsWith("}")) {
                return new JSONObject(t).toString(2);
            }
            if (t.startsWith("[") && t.endsWith("]")) {
                return new JSONArray(t).toString(2);
            }
        } catch (JSONException ignored) {
            // Fall through to raw string.
        }
        return raw;
    }

    private static boolean isValidNumber(String trimmed) {
        try {
            double d = Double.parseDouble(trimmed);
            return !Double.isNaN(d) && !Double.isInfinite(d);
        } catch (NumberFormatException ignored) {
            return false;
        }
    }

    private static String getActiveOverrideRaw(String key) {
        if (key == null) {
            return null;
        }
        if (isFeatureActive()) {
            SharedPreferences prefs = preferences();
            if (prefs != null && prefs.contains(key)) {
                return prefs.getString(key, null);
            }
        }
        if (isUnlockGoldActive()) {
            return LocketNative223ConfigBridge.buildGoldFeatureGateOverrides().get(key);
        }
        return null;
    }

    private static String invokeAsString(Object rcVal) {
        try {
            Method m = rcVal.getClass().getMethod("asString");
            Object res = m.invoke(rcVal);
            return res instanceof String ? (String) res : "";
        } catch (Exception ignored) {
            return "";
        }
    }

    private static String invokeSourceName(Object rcVal) {
        try {
            Method m = rcVal.getClass().getMethod(getSourceMethodName);
            Object res = m.invoke(rcVal);
            if (res instanceof Integer) {
                int code = ((Integer) res).intValue();
                if (code == 2) {
                    return "remote";
                }
                if (code == 1) {
                    return "default";
                }
            }
        } catch (Exception ignored) {
            // Fallback to static.
        }
        return "static";
    }

    /** Returns a defensive copy of all stored Remote Config overrides for JSON backup export. */
    public static Map<String, String> exportOverridesMap() {
        Map<String, String> out = new HashMap<>();
        SharedPreferences prefs = preferences();
        if (prefs == null) {
            return out;
        }
        Map<String, ?> all = prefs.getAll();
        if (all == null) {
            return out;
        }
        for (Map.Entry<String, ?> e : all.entrySet()) {
            if (e.getKey() != null && e.getValue() instanceof String) {
                out.put(e.getKey(), (String) e.getValue());
            }
        }
        return out;
    }

    /** Atomically replaces all stored Remote Config overrides during backup restore. */
    public static void replaceAllOverrides(Map<String, String> overrides) {
        SharedPreferences prefs = preferences();
        if (prefs == null) {
            return;
        }
        SharedPreferences.Editor editor = prefs.edit().clear();
        if (overrides != null) {
            for (Map.Entry<String, String> e : overrides.entrySet()) {
                if (e.getKey() != null && !e.getKey().trim().isEmpty() && e.getValue() != null) {
                    editor.putString(e.getKey(), e.getValue());
                }
            }
        }
        if (!editor.commit()) {
            LocketPatchesLogger.warn("RC", "Failed committing restored RC overrides");
        }
    }

    private static SharedPreferences preferences() {
        SharedPreferences prefs = cachedPrefs;
        if (prefs != null) {
            return prefs;
        }
        Context ctx = appContext;
        if (ctx == null || LocketPatchesSettings.isIsolatedProcess()) {
            return null;
        }
        try {
            prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (IllegalStateException | SecurityException ignored) {
            return null;
        }
        cachedPrefs = prefs;
        return prefs;
    }
}
