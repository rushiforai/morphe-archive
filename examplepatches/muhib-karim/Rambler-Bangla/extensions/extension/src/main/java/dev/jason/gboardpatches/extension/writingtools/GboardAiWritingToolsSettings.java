package dev.jason.gboardpatches.extension.writingtools;

import android.content.*;

public final class GboardAiWritingToolsSettings {
    public static final String PREF_FILE = "gboard_ai_writing_tools",
            PREF_KEY_ENABLED = "pref_ai_writing_tools_enabled",
            PREF_KEY_ALL_KEYBOARDS = "pref_ai_writing_tools_all_keyboards_enabled",
            PREF_KEY_BACKEND_TYPE = "pref_ai_writing_tools_backend_type",
            BACKEND_GBOARD_SERVER = "GBOARD_SERVER", BACKEND_PRIVATE_INFERENCE_AICORE = "PRIVATE_INFERENCE_AICORE",
            BACKEND_PRIVATE_INFERENCE_ASTREA = "PRIVATE_INFERENCE_ASTREA", DEFAULT_BACKEND_TYPE = BACKEND_GBOARD_SERVER;
    public static final boolean DEFAULT_ENABLED = true, DEFAULT_ALL_KEYBOARDS = true;
    private GboardAiWritingToolsSettings() {}

    public static SharedPreferences preferences(Context ctx) {
        Context app = ctx == null ? null : ctx.getApplicationContext(), l = app != null ? app : ctx;
        return l == null ? null : l.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    public static void ensureDefaults(Context ctx) { if (ctx != null) ensureDefaults(preferences(ctx)); }
    public static void ensureDefaults(SharedPreferences p) {
        if (p == null) return;
        SharedPreferences.Editor ed = p.edit();
        boolean d = false;
        if (!p.contains(PREF_KEY_ENABLED)) { ed.putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED); d = true; }
        if (!p.contains(PREF_KEY_ALL_KEYBOARDS)) { ed.putBoolean(PREF_KEY_ALL_KEYBOARDS, DEFAULT_ALL_KEYBOARDS); d = true; }
        if (!p.contains(PREF_KEY_BACKEND_TYPE)) { ed.putString(PREF_KEY_BACKEND_TYPE, DEFAULT_BACKEND_TYPE); d = true; }
        if (d) ed.apply();
    }

    public static boolean readEnabled(SharedPreferences p) { return readBool(p, PREF_KEY_ENABLED, DEFAULT_ENABLED); }
    public static boolean readAllKeyboardsEnabled(SharedPreferences p) { return readBool(p, PREF_KEY_ALL_KEYBOARDS, DEFAULT_ALL_KEYBOARDS); }
    private static boolean readBool(SharedPreferences p, String k, boolean def) {
        try { return p == null ? def : p.getBoolean(k, def); } catch (ClassCastException ignored) { return def; }
    }
    public static String readBackendType(SharedPreferences p) {
        try { return p == null ? DEFAULT_BACKEND_TYPE : sanitizeBackendType(p.getString(PREF_KEY_BACKEND_TYPE, DEFAULT_BACKEND_TYPE)); }
        catch (ClassCastException ignored) { return DEFAULT_BACKEND_TYPE; }
    }

    public static boolean writeEnabled(SharedPreferences p, boolean v) { return writeBool(p, PREF_KEY_ENABLED, v); }
    public static boolean writeAllKeyboardsEnabled(SharedPreferences p, boolean v) { return writeBool(p, PREF_KEY_ALL_KEYBOARDS, v); }
    private static boolean writeBool(SharedPreferences p, String k, boolean v) {
        try { return p != null && p.edit().putBoolean(k, v).commit(); } catch (Throwable ignored) { return false; }
    }
    public static boolean writeBackendType(SharedPreferences p, String bt) {
        try { return p != null && p.edit().putString(PREF_KEY_BACKEND_TYPE, sanitizeBackendType(bt)).commit(); } catch (Throwable ignored) { return false; }
    }
    public static String sanitizeBackendType(String bt) {
        return BACKEND_PRIVATE_INFERENCE_AICORE.equals(bt) || BACKEND_PRIVATE_INFERENCE_ASTREA.equals(bt) ? bt : BACKEND_GBOARD_SERVER;
    }

    public static Snapshot snapshot(Context ctx) {
        SharedPreferences p = preferences(ctx); ensureDefaults(p);
        return new Snapshot(readEnabled(p), readAllKeyboardsEnabled(p), readBackendType(p));
    }

    public static Snapshot snapshotForFlag(Context ctx, String flagName) {
        if (!GboardAiWritingToolsServerConfig.isServerHostFlag(flagName)) return snapshot(ctx);
        SharedPreferences p = preferences(ctx);
        if (p == null) return null;
        ensureDefaults(p);
        java.util.Map<String, ?> all;
        try {
            all = p.getAll();
        } catch (Throwable ignored) {
            return null;
        }
        if (!GboardAiWritingToolsServerConfig.allowsHostOverride(
                all, PREF_KEY_ENABLED, PREF_KEY_BACKEND_TYPE, DEFAULT_ENABLED)) {
            return null;
        }
        return snapshot(ctx);
    }

    public static final class Snapshot {
        public final boolean featureEnabled, allKeyboardsEnabled;
        public final String backendType;
        public Snapshot(boolean f, boolean ak) { this(f, ak, DEFAULT_BACKEND_TYPE); }
        public Snapshot(boolean f, boolean ak, String bt) {
            this.featureEnabled = f; this.allKeyboardsEnabled = f && ak; this.backendType = bt;
        }
    }
}
