package dev.jason.gboardpatches.extension.manualincognito;

import android.content.*;
import java.util.Map;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class GboardManualIncognitoSettings {
    public static final String PREF_FILE = "gboard_manual_incognito",
            PREF_FEATURE_ENABLED = "pref_manual_incognito_feature_enabled",
            PREF_MANUAL_REQUESTED = "pref_manual_incognito_requested",
            PREF_ALLOW_CLIPBOARD = "pref_incognito_allow_clipboard",
            PREF_ALLOW_VOICE_TYPING = "pref_incognito_allow_voice_typing";
    public static final boolean DEFAULT_FEATURE_ENABLED = false, DEFAULT_MANUAL_REQUESTED = false,
            DEFAULT_ALLOW_CLIPBOARD = false, DEFAULT_ALLOW_VOICE_TYPING = false;
    private static final String[] KEYS = {PREF_FEATURE_ENABLED, PREF_MANUAL_REQUESTED, PREF_ALLOW_CLIPBOARD, PREF_ALLOW_VOICE_TYPING};
    private static final boolean[] DEFAULTS = {DEFAULT_FEATURE_ENABLED, DEFAULT_MANUAL_REQUESTED, DEFAULT_ALLOW_CLIPBOARD, DEFAULT_ALLOW_VOICE_TYPING};
    private static final Object WRITE_LOCK = new Object();

    private GboardManualIncognitoSettings() {}

    public static SharedPreferences preferences(Context ctx) {
        Context app = ctx == null ? null : ctx.getApplicationContext(), l = app != null ? app : ctx;
        if (l == null) throw new IllegalStateException("Context required for manual incognito settings.");
        return l.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    private static SharedPreferences unlocked(Context ctx) {
        if (ctx == null || !GboardPatchesSettings.isUserUnlocked(ctx)) return null;
        try { return preferences(ctx); } catch (IllegalStateException locked) { return null; }
    }

    public static boolean ensureDefaults(Context ctx) {
        SharedPreferences p = unlocked(ctx);
        if (p == null) return false;
        synchronized (WRITE_LOCK) {
            Map<String, ?> v = p.getAll();
            SharedPreferences.Editor ed = p.edit();
            boolean ch = false;
            for (int i = 0; i < KEYS.length; i++) if (!v.containsKey(KEYS[i])) { ed.putBoolean(KEYS[i], DEFAULTS[i]); ch = true; }
            if (!bool(v, PREF_FEATURE_ENABLED, DEFAULT_FEATURE_ENABLED) && bool(v, PREF_MANUAL_REQUESTED, DEFAULT_MANUAL_REQUESTED)) {
                ed.putBoolean(PREF_MANUAL_REQUESTED, false); ch = true;
            }
            return !ch || ed.commit();
        }
    }

    public static RequestedPolicy read(Context ctx) {
        SharedPreferences p = unlocked(ctx);
        if (p == null) return RequestedPolicy.defaults();
        ensureDefaults(ctx);
        return read(p);
    }

    static RequestedPolicy read(SharedPreferences p) {
        if (p == null) return RequestedPolicy.defaults();
        Map<String, ?> v = p.getAll();
        boolean en = bool(v, PREF_FEATURE_ENABLED, DEFAULT_FEATURE_ENABLED);
        return new RequestedPolicy(en, en && bool(v, PREF_MANUAL_REQUESTED, DEFAULT_MANUAL_REQUESTED),
                bool(v, PREF_ALLOW_CLIPBOARD, DEFAULT_ALLOW_CLIPBOARD), bool(v, PREF_ALLOW_VOICE_TYPING, DEFAULT_ALLOW_VOICE_TYPING));
    }

    public static ToggleResult toggleManualRequested(Context ctx) {
        SharedPreferences p = unlocked(ctx);
        if (p == null) return ToggleResult.failure(false);
        synchronized (WRITE_LOCK) {
            RequestedPolicy cur = read(p);
            if (!cur.featureEnabled) return ToggleResult.failure(false);
            boolean next = !cur.manualRequested;
            return p.edit().putBoolean(PREF_MANUAL_REQUESTED, next).commit() ? ToggleResult.success(next) : ToggleResult.failure(cur.manualRequested);
        }
    }

    public static boolean writeFeatureEnabled(Context ctx, boolean en) {
        SharedPreferences p = unlocked(ctx);
        if (p == null) return false;
        synchronized (WRITE_LOCK) {
            SharedPreferences.Editor ed = p.edit().putBoolean(PREF_FEATURE_ENABLED, en);
            if (!en) ed.putBoolean(PREF_MANUAL_REQUESTED, false);
            return ed.commit();
        }
    }

    public static boolean writeAllowClipboard(Context ctx, boolean v) { return writeBool(ctx, PREF_ALLOW_CLIPBOARD, v); }
    public static boolean writeAllowVoiceTyping(Context ctx, boolean v) { return writeBool(ctx, PREF_ALLOW_VOICE_TYPING, v); }
    private static boolean writeBool(Context ctx, String k, boolean v) {
        SharedPreferences p = unlocked(ctx);
        if (p == null) return false;
        synchronized (WRITE_LOCK) { return p.edit().putBoolean(k, v).commit(); }
    }

    private static boolean bool(Map<String, ?> vals, String k, boolean def) {
        Object v = vals.get(k);
        if (v instanceof Boolean b) return b;
        if (v instanceof String s) { if ("true".equalsIgnoreCase(s) || "1".equals(s)) return true; if ("false".equalsIgnoreCase(s) || "0".equals(s)) return false; }
        return v instanceof Number n ? n.intValue() != 0 : def;
    }

    public static final class RequestedPolicy {
        public final boolean featureEnabled, manualRequested, allowClipboardRequested, allowVoiceRequested;
        RequestedPolicy(boolean f, boolean m, boolean c, boolean v) {
            this.featureEnabled = f; this.manualRequested = m; this.allowClipboardRequested = c; this.allowVoiceRequested = v;
        }
        static RequestedPolicy defaults() { return new RequestedPolicy(false, false, false, false); }
        RequestedPolicy withManualRequested(boolean r) { return new RequestedPolicy(featureEnabled, r, allowClipboardRequested, allowVoiceRequested); }
    }

    public static final class ToggleResult {
        public final boolean success, requested;
        private ToggleResult(boolean s, boolean r) { this.success = s; this.requested = r; }
        static ToggleResult success(boolean r) { return new ToggleResult(true, r); }
        static ToggleResult failure(boolean r) { return new ToggleResult(false, r); }
    }
}
