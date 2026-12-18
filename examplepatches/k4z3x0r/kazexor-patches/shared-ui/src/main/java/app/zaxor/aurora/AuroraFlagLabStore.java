/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// shared-ui/src/main/java/app/zaxor/aurora/AuroraFlagLabStore.java
// Java / Android API 26+ / Shared privacy-guarded Hidden Features & Dynamic Flag Lab engine

package app.zaxor.aurora;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room, privacy-guarded Hidden Features & Dynamic Flag Lab store shared across KazeXor
 * extensions (Instagram, Messenger, Google Photos, Google Maps, Spotify, Netflix, Zalo).
 *
 * <p>Features:
 * <ul>
 *   <li>Isolated per-app override persistence ({@code x0r_flag_lab_<appId>}).</li>
 *   <li>Strict sensitive-key denylist preventing credentials, tokens, cookies, or PII from ever
 *       being displayed, overridden, or logged.</li>
 *   <li>Zero-root runtime flag observation ({@link #resolveBoolean}, {@link #resolveLong},
 *       {@link #resolveDouble}, {@link #resolveString}) + dynamic host {@code shared_prefs}
 *       scanner for newly rolled-out flags across future app updates.</li>
 *   <li>Structural discovery of real internal/developer/experiment Activities via public
 *       {@link PackageManager} metadata (zero hardcoded obfuscated class names).</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class AuroraFlagLabStore {

    public enum ValueKind {
        BOOL,
        LONG,
        DOUBLE,
        STRING
    }

    public static final class FlagPreset {
        public final String key;
        public final String titleVi;
        public final String titleEn;
        public final String descVi;
        public final String descEn;
        public final ValueKind kind;
        public final String enabledValue;
        public final String category;

        public FlagPreset(
                String key,
                String titleVi,
                String titleEn,
                String descVi,
                String descEn,
                ValueKind kind,
                String enabledValue,
                String category
        ) {
            this.key = key;
            this.titleVi = titleVi;
            this.titleEn = titleEn;
            this.descVi = descVi;
            this.descEn = descEn;
            this.kind = kind != null ? kind : ValueKind.BOOL;
            this.enabledValue = enabledValue != null ? enabledValue : "true";
            this.category = category != null ? category : "lab";
        }
    }

    public static final class FlagEntry {
        public final String key;
        public final String baseValue;
        public final String overrideValue;
        public final String effectiveValue;
        public final String source;
        public final ValueKind kind;
        public final boolean modified;
        public final boolean curated;

        public FlagEntry(
                String key,
                String baseValue,
                String overrideValue,
                String source,
                ValueKind kind,
                boolean curated
        ) {
            this.key = key;
            this.baseValue = baseValue != null ? baseValue : "";
            this.overrideValue = overrideValue;
            this.modified = overrideValue != null;
            this.effectiveValue = this.modified ? overrideValue : this.baseValue;
            this.source = source != null ? source : "runtime";
            this.kind = kind != null ? kind : ValueKind.STRING;
            this.curated = curated;
        }
    }

    private static final class ObservedFlag {
        final String baseValue;
        final String source;
        final ValueKind kind;

        ObservedFlag(String baseValue, String source, ValueKind kind) {
            this.baseValue = baseValue;
            this.source = source;
            this.kind = kind;
        }
    }

    private static final String PREFS_PREFIX = "x0r_flag_lab_";
    private static final String ORIG_PREFIX = "__orig__";
    private static final String SRC_PREFIX = "__src__";
    private static final String TYPE_PREFIX = "__type__";
    private static final int MAX_OBSERVED_PER_APP = 2048;

    private static final String[] SENSITIVE_KEY_TOKENS = {
        "token", "secret", "password", "passwd", "cookie", "session",
        "oauth", "bearer", "credential", "private_key", "privatekey",
        "apikey", "api_key", "csrftoken", "csrf_token", "fb_dtsg", "c_user", "datr",
        "email", "phone", "imei", "android_id", "gaid", "advertising_id",
        "push_token", "access_token", "refresh_token", "id_token", "signature",
        "pin_hash", "passcode", "biometric", "account_id", "user_id"
    };

    /** Short tokens matched only as whole delimiter-separated segments to avoid false positives like "guidance" ("uid") or "sidebar" ("sid"). */
    private static final String[] SENSITIVE_SEGMENT_TOKENS = {
        "uid", "sid", "pwd", "jwt", "fcm", "auth"
    };

    private static final String[] INTERNAL_PREF_PREFIXES = {
        "x0r_", "zaxor_", "aurora_", "locket_patches_", "kazexor_"
    };

    private static final String[] DEV_ACTIVITY_KEYWORDS = {
        "developer", "devmenu", "devoptions", "devsettings", "internalsettings",
        "internalmenu", "mobileconfig", "quickexperiment", "phenotype", "dogfood",
        "rageshake", "featureflag", "experiment", "debugmenu", "debugsettings",
        "qasettings", "testsettings", "labsactivity", "labsettings"
    };

    private static final ConcurrentHashMap<String, ConcurrentHashMap<String, ObservedFlag>> OBSERVED =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, SharedPreferences> PREF_CACHE =
            new ConcurrentHashMap<>();
    private static volatile Context globalContext;

    private AuroraFlagLabStore() {
    }

    /** Registers the host Application context so in-memory bytecode hooks without a Context arg can read overrides. */
    public static void registerContext(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        globalContext = app != null ? app : context;
    }

    /** Returns true if a flag key looks like a secret, credential, token, or PII. */
    public static boolean isSensitiveKey(String key) {
        if (key == null || key.isEmpty()) {
            return true;
        }
        String lower = key.toLowerCase(Locale.ROOT);
        for (String tok : SENSITIVE_KEY_TOKENS) {
            if (lower.contains(tok)) {
                return true;
            }
        }
        int len = lower.length();
        int segStart = -1;
        for (int i = 0; i <= len; i++) {
            boolean isAlnum = i < len && ((lower.charAt(i) >= 'a' && lower.charAt(i) <= 'z')
                    || (lower.charAt(i) >= '0' && lower.charAt(i) <= '9'));
            if (isAlnum) {
                if (segStart < 0) segStart = i;
            } else if (segStart >= 0) {
                String seg = lower.substring(segStart, i);
                for (String tok : SENSITIVE_SEGMENT_TOKENS) {
                    if (tok.equals(seg)) {
                        return true;
                    }
                }
                segStart = -1;
            }
        }
        return false;
    }

    /** Returns true if a SharedPreferences filename belongs to X0R itself and should not be scanned. */
    public static boolean isInternalX0rPrefs(String prefName) {
        if (prefName == null || prefName.isEmpty()) {
            return true;
        }
        String lower = prefName.toLowerCase(Locale.ROOT);
        for (String p : INTERNAL_PREF_PREFIXES) {
            if (lower.startsWith(p)) {
                return true;
            }
        }
        return false;
    }

    private static String sanitizeAppId(String appId) {
        if (appId == null || appId.isEmpty()) {
            return "default";
        }
        StringBuilder sb = new StringBuilder(appId.length());
        for (int i = 0; i < appId.length(); i++) {
            char c = appId.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_') {
                sb.append(c);
            } else if (c >= 'A' && c <= 'Z') {
                sb.append((char) (c + 32));
            }
        }
        return sb.length() == 0 ? "default" : sb.toString();
    }

    private static SharedPreferences prefs(Context context, String appId) {
        Context effective = context != null ? context : globalContext;
        if (effective == null) {
            return null;
        }
        String id = sanitizeAppId(appId);
        SharedPreferences cached = PREF_CACHE.get(id);
        if (cached != null) {
            return cached;
        }
        try {
            Context appCtx = effective.getApplicationContext();
            Context target = appCtx != null ? appCtx : effective;
            SharedPreferences sp = target.getSharedPreferences(PREFS_PREFIX + id, Context.MODE_PRIVATE);
            if (sp != null) {
                PREF_CACHE.put(id, sp);
            }
            return sp;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static ConcurrentHashMap<String, ObservedFlag> observedMap(String appId) {
        String id = sanitizeAppId(appId);
        ConcurrentHashMap<String, ObservedFlag> map = OBSERVED.get(id);
        if (map == null) {
            ConcurrentHashMap<String, ObservedFlag> created = new ConcurrentHashMap<>();
            ConcurrentHashMap<String, ObservedFlag> prev = OBSERVED.putIfAbsent(id, created);
            map = prev != null ? prev : created;
        }
        return map;
    }

    /** Records a runtime-observed flag (bounded per app, sensitive keys strictly skipped). */
    public static void recordObserved(String appId, String key, String baseValue, String source, ValueKind kind) {
        if (isSensitiveKey(key)) {
            return;
        }
        ConcurrentHashMap<String, ObservedFlag> map = observedMap(appId);
        if (map.size() >= MAX_OBSERVED_PER_APP && !map.containsKey(key)) {
            return;
        }
        String safeVal = baseValue != null ? AuroraRedactor.redact(baseValue) : "";
        if (safeVal.length() > 256) {
            safeVal = safeVal.substring(0, 256);
        }
        map.put(key, new ObservedFlag(safeVal, source != null ? source : "runtime", kind != null ? kind : ValueKind.STRING));
    }

    /** Reads a live boolean override if set (returns fallback otherwise). */
    public static boolean resolveBoolean(Context context, String appId, String key, boolean fallback, String source) {
        if (key == null || key.isEmpty() || isSensitiveKey(key)) {
            return fallback;
        }
        recordObserved(appId, key, Boolean.toString(fallback), source, ValueKind.BOOL);
        String ov = getOverride(context, appId, key);
        if (ov == null) {
            return fallback;
        }
        if ("true".equalsIgnoreCase(ov) || "1".equals(ov)) {
            return true;
        }
        if ("false".equalsIgnoreCase(ov) || "0".equals(ov)) {
            return false;
        }
        return fallback;
    }

    /** Reads a live long override if set (returns fallback otherwise). */
    public static long resolveLong(Context context, String appId, String key, long fallback, String source) {
        if (key == null || key.isEmpty() || isSensitiveKey(key)) {
            return fallback;
        }
        recordObserved(appId, key, Long.toString(fallback), source, ValueKind.LONG);
        String ov = getOverride(context, appId, key);
        if (ov == null) {
            return fallback;
        }
        try {
            return Long.parseLong(ov.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /** Reads a live double override if set (returns fallback otherwise). */
    public static double resolveDouble(Context context, String appId, String key, double fallback, String source) {
        if (key == null || key.isEmpty() || isSensitiveKey(key)) {
            return fallback;
        }
        recordObserved(appId, key, Double.toString(fallback), source, ValueKind.DOUBLE);
        String ov = getOverride(context, appId, key);
        if (ov == null) {
            return fallback;
        }
        try {
            return Double.parseDouble(ov.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /** Reads a live string override if set (returns fallback otherwise). */
    public static String resolveString(Context context, String appId, String key, String fallback, String source) {
        if (key == null || key.isEmpty() || isSensitiveKey(key)) {
            return fallback;
        }
        recordObserved(appId, key, fallback, source, ValueKind.STRING);
        String ov = getOverride(context, appId, key);
        return ov != null ? ov : fallback;
    }

    public static String getOverride(Context context, String appId, String key) {
        if (key == null || key.isEmpty() || isSensitiveKey(key)) {
            return null;
        }
        SharedPreferences sp = prefs(context, appId);
        if (sp == null || !sp.contains(key)) {
            return null;
        }
        try {
            return sp.getString(key, null);
        } catch (ClassCastException ignored) {
            return null;
        }
    }

    public static boolean isOverrideActive(Context context, String appId, String key) {
        return getOverride(context, appId, key) != null;
    }

    public static boolean isBooleanOverrideEnabled(Context context, String appId, String key) {
        String ov = getOverride(context, appId, key);
        return "true".equalsIgnoreCase(ov) || "1".equals(ov);
    }

    /** Enables every eligible curated preset in one tap (skipping null or sensitive keys). */
    public static int enableAllPresets(Context context, String appId, List<FlagPreset> presets) {
        if (presets == null || presets.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (FlagPreset preset : presets) {
            if (preset == null || preset.key == null || preset.key.isEmpty() || isSensitiveKey(preset.key)) {
                continue;
            }
            String val = preset.enabledValue != null ? preset.enabledValue : "true";
            if (context != null) {
                setOverride(context, appId, preset.key, val, "preset", preset.kind);
            }
            count++;
        }
        return count;
    }

    /** Persists an override and mirrors it into the host SharedPreferences if source is {@code pref:<name>}. */
    public static void setOverride(
            Context context,
            String appId,
            String key,
            String value,
            String source,
            ValueKind kind
    ) {
        if (context == null || key == null || key.isEmpty() || isSensitiveKey(key)) {
            return;
        }
        SharedPreferences sp = prefs(context, appId);
        if (sp == null) {
            return;
        }
        String safeVal = value != null ? value : "";
        SharedPreferences.Editor ed = sp.edit().putString(key, safeVal);
        if (source != null && source.startsWith("pref:")) {
            String hostPrefName = source.substring(5);
            if (!isInternalX0rPrefs(hostPrefName)) {
                try {
                    SharedPreferences hostSp = context.getApplicationContext()
                            .getSharedPreferences(hostPrefName, Context.MODE_PRIVATE);
                    if (hostSp != null) {
                        if (!sp.contains(ORIG_PREFIX + key)) {
                            Object orig = hostSp.getAll().get(key);
                            ed.putString(SRC_PREFIX + key, hostPrefName);
                            ed.putString(TYPE_PREFIX + key, classifyJavaType(orig));
                            if (orig != null) {
                                ed.putString(ORIG_PREFIX + key, String.valueOf(orig));
                            }
                        }
                        writeTypedToHostPref(hostSp, key, safeVal, sp.getString(TYPE_PREFIX + key, null), kind);
                    }
                } catch (Throwable ignored) {
                    // Best-effort host pref mirror; runtime hook override still applies.
                }
            }
        }
        ed.apply();
    }

    /** Clears a single override and restores the original host SharedPreferences value if mirrored. */
    public static void clearOverride(Context context, String appId, String key) {
        if (context == null || key == null || key.isEmpty()) {
            return;
        }
        SharedPreferences sp = prefs(context, appId);
        if (sp == null) {
            return;
        }
        restoreHostPref(context, sp, key);
        sp.edit()
                .remove(key)
                .remove(ORIG_PREFIX + key)
                .remove(SRC_PREFIX + key)
                .remove(TYPE_PREFIX + key)
                .apply();
    }

    /** Clears all overrides for this app and restores all mirrored host SharedPreferences entries. */
    public static void clearAllOverrides(Context context, String appId) {
        if (context == null) {
            return;
        }
        SharedPreferences sp = prefs(context, appId);
        if (sp == null) {
            return;
        }
        Map<String, ?> all = sp.getAll();
        if (all != null) {
            for (String k : all.keySet()) {
                if (!isMetaKey(k)) {
                    restoreHostPref(context, sp, k);
                }
            }
        }
        sp.edit().clear().apply();
    }

    public static int overrideCount(Context context, String appId) {
        SharedPreferences sp = prefs(context, appId);
        if (sp == null) {
            return 0;
        }
        int count = 0;
        Map<String, ?> all = sp.getAll();
        if (all != null) {
            for (String k : all.keySet()) {
                if (!isMetaKey(k)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static boolean isMetaKey(String key) {
        return key == null
                || key.startsWith(ORIG_PREFIX)
                || key.startsWith(SRC_PREFIX)
                || key.startsWith(TYPE_PREFIX);
    }

    private static String classifyJavaType(Object obj) {
        if (obj instanceof Boolean) return "BOOL";
        if (obj instanceof Integer) return "INT";
        if (obj instanceof Long) return "LONG";
        if (obj instanceof Float) return "FLOAT";
        if (obj instanceof String) return "STRING";
        return "NONE";
    }

    private static void writeTypedToHostPref(
            SharedPreferences hostSp,
            String key,
            String value,
            String originalType,
            ValueKind fallbackKind
    ) {
        SharedPreferences.Editor ed = hostSp.edit();
        String type = originalType;
        if (type == null || "NONE".equals(type)) {
            if (fallbackKind == ValueKind.BOOL) type = "BOOL";
            else if (fallbackKind == ValueKind.LONG) type = "LONG";
            else if (fallbackKind == ValueKind.DOUBLE) type = "FLOAT";
            else type = "STRING";
        }
        try {
            if ("BOOL".equals(type)) {
                ed.putBoolean(key, "true".equalsIgnoreCase(value) || "1".equals(value));
            } else if ("INT".equals(type)) {
                ed.putInt(key, Integer.parseInt(value.trim()));
            } else if ("LONG".equals(type)) {
                ed.putLong(key, Long.parseLong(value.trim()));
            } else if ("FLOAT".equals(type)) {
                ed.putFloat(key, Float.parseFloat(value.trim()));
            } else {
                ed.putString(key, value);
            }
            ed.apply();
        } catch (NumberFormatException ignored) {
            ed.putString(key, value).apply();
        }
    }

    private static void restoreHostPref(Context context, SharedPreferences labPrefs, String key) {
        String hostPrefName = labPrefs.getString(SRC_PREFIX + key, null);
        if (hostPrefName == null || hostPrefName.isEmpty() || isInternalX0rPrefs(hostPrefName)) {
            return;
        }
        try {
            SharedPreferences hostSp = context.getApplicationContext()
                    .getSharedPreferences(hostPrefName, Context.MODE_PRIVATE);
            if (hostSp == null) {
                return;
            }
            if (!labPrefs.contains(ORIG_PREFIX + key)) {
                hostSp.edit().remove(key).apply();
            } else {
                String origVal = labPrefs.getString(ORIG_PREFIX + key, "");
                String origType = labPrefs.getString(TYPE_PREFIX + key, "STRING");
                writeTypedToHostPref(hostSp, key, origVal, origType, ValueKind.STRING);
            }
        } catch (Throwable ignored) {
            // Best-effort restore.
        }
    }

    /**
     * Dynamically scans the host app's {@code shared_prefs/*.xml} files for live feature flags,
     * Phenotype/MobileConfig caches, and A/B test switches (strictly skipping X0R prefs and
     * sensitive keys).
     */
    public static int scanHostSharedPrefs(Context context, String appId) {
        if (context == null) {
            return 0;
        }
        int discovered = 0;
        try {
            Context appCtx = context.getApplicationContext();
            if (appCtx == null || appCtx.getApplicationInfo() == null) {
                return 0;
            }
            File prefsDir = new File(appCtx.getApplicationInfo().dataDir, "shared_prefs");
            File[] files = prefsDir.listFiles();
            if (files == null) {
                return 0;
            }
            for (File f : files) {
                if (f == null || !f.isFile()) {
                    continue;
                }
                String name = f.getName();
                if (!name.endsWith(".xml")) {
                    continue;
                }
                String prefName = name.substring(0, name.length() - 4);
                if (isInternalX0rPrefs(prefName)) {
                    continue;
                }
                SharedPreferences hostSp;
                try {
                    hostSp = appCtx.getSharedPreferences(prefName, Context.MODE_PRIVATE);
                } catch (Throwable ignored) {
                    continue;
                }
                Map<String, ?> all;
                try {
                    all = hostSp.getAll();
                } catch (Throwable ignored) {
                    continue;
                }
                if (all == null || all.isEmpty()) {
                    continue;
                }
                String source = "pref:" + prefName;
                for (Map.Entry<String, ?> e : all.entrySet()) {
                    String k = e.getKey();
                    Object v = e.getValue();
                    if (k == null || v == null || isSensitiveKey(k)) {
                        continue;
                    }
                    ValueKind kind = inferValueKind(v);
                    if (kind == null) {
                        continue;
                    }
                    recordObserved(appId, k, String.valueOf(v), source, kind);
                    discovered++;
                }
            }
        } catch (Throwable ignored) {
            // Fail gracefully on restricted filesystems.
        }
        return discovered;
    }

    static ValueKind inferValueKind(Object v) {
        if (v instanceof Boolean) return ValueKind.BOOL;
        if (v instanceof Integer || v instanceof Long) return ValueKind.LONG;
        if (v instanceof Float || v instanceof Double) return ValueKind.DOUBLE;
        if (v instanceof String) {
            String s = ((String) v).trim();
            if ("true".equalsIgnoreCase(s) || "false".equalsIgnoreCase(s)) {
                return ValueKind.BOOL;
            }
            if (s.length() <= 160) {
                return ValueKind.STRING;
            }
            return null;
        }
        return null;
    }

    /** Builds the merged, sorted list of Curated + Runtime-Observed + Overridden flags. */
    public static List<FlagEntry> listFlags(Context context, String appId, List<FlagPreset> presets) {
        Map<String, FlagEntry> merged = new LinkedHashMap<>();
        SharedPreferences sp = prefs(context, appId);
        Map<String, ?> overrides = sp != null ? sp.getAll() : Collections.<String, Object>emptyMap();
        ConcurrentHashMap<String, ObservedFlag> obs = observedMap(appId);

        if (presets != null) {
            for (FlagPreset p : presets) {
                if (p == null || isSensitiveKey(p.key)) {
                    continue;
                }
                ObservedFlag o = obs.get(p.key);
                String ov = overrides != null && overrides.get(p.key) instanceof String
                        ? (String) overrides.get(p.key) : null;
                String base = o != null ? o.baseValue : (p.kind == ValueKind.BOOL ? "false" : "");
                String src = o != null ? o.source : "curated";
                merged.put(p.key, new FlagEntry(p.key, base, ov, src, p.kind, true));
            }
        }

        for (Map.Entry<String, ObservedFlag> e : obs.entrySet()) {
            String key = e.getKey();
            if (merged.containsKey(key) || isSensitiveKey(key)) {
                continue;
            }
            ObservedFlag o = e.getValue();
            String ov = overrides != null && overrides.get(key) instanceof String
                    ? (String) overrides.get(key) : null;
            merged.put(key, new FlagEntry(key, o.baseValue, ov, o.source, o.kind, false));
        }

        if (overrides != null) {
            for (Map.Entry<String, ?> e : overrides.entrySet()) {
                String key = e.getKey();
                if (isMetaKey(key) || merged.containsKey(key) || isSensitiveKey(key)) {
                    continue;
                }
                if (e.getValue() instanceof String) {
                    String ov = (String) e.getValue();
                    merged.put(key, new FlagEntry(key, "", ov, "override", inferValueKind(ov), false));
                }
            }
        }

        List<FlagEntry> list = new ArrayList<>(merged.values());
        Collections.sort(list, new Comparator<FlagEntry>() {
            @Override
            public int compare(FlagEntry a, FlagEntry b) {
                if (a.modified != b.modified) return a.modified ? -1 : 1;
                if (a.curated != b.curated) return a.curated ? -1 : 1;
                return a.key.compareToIgnoreCase(b.key);
            }
        });
        return list;
    }

    /**
     * Structurally discovers real internal/developer/experiment Activities declared in the host APK
     * via {@link PackageManager} (zero hardcoded obfuscated class names, zero root).
     */
    public static List<String> findInternalActivities(Context context) {
        List<String> result = new ArrayList<>();
        if (context == null) {
            return result;
        }
        try {
            PackageManager pm = context.getPackageManager();
            if (pm == null) {
                return result;
            }
            PackageInfo pi = pm.getPackageInfo(context.getPackageName(), PackageManager.GET_ACTIVITIES);
            if (pi == null || pi.activities == null) {
                return result;
            }
            for (ActivityInfo ai : pi.activities) {
                if (ai == null || ai.name == null) {
                    continue;
                }
                String name = ai.name;
                if (name.startsWith("app.zaxor.")) {
                    continue;
                }
                String lower = name.toLowerCase(Locale.ROOT);
                for (String kw : DEV_ACTIVITY_KEYWORDS) {
                    if (lower.contains(kw)) {
                        result.add(name);
                        break;
                    }
                }
            }
            Collections.sort(result);
        } catch (Throwable ignored) {
            // Safe fallback if package query fails.
        }
        return result;
    }

    /** Test helper to clear in-memory observed cache between unit tests. */
    static void clearObservedForTest(String appId) {
        OBSERVED.remove(sanitizeAppId(appId));
        PREF_CACHE.remove(sanitizeAppId(appId));
    }

    /** Returns count of currently observed runtime flags for this app. */
    public static int observedCount(String appId) {
        ConcurrentHashMap<String, ObservedFlag> map = OBSERVED.get(sanitizeAppId(appId));
        return map != null ? map.size() : 0;
    }

    /** Returns an unmodifiable snapshot of observed flag keys (used by diagnostics). */
    public static Set<String> observedKeys(String appId) {
        ConcurrentHashMap<String, ObservedFlag> map = OBSERVED.get(sanitizeAppId(appId));
        return map != null ? Collections.unmodifiableSet(map.keySet()) : Collections.<String>emptySet();
    }
}
