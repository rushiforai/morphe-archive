package dev.jason.gboardpatches.extension.accesspointcount;

import android.content.SharedPreferences;
import java.util.Map;

public final class GboardAccessPointCountSettings {
    public static final String PREF_KEY_ENABLED = "pref_access_point_count_enabled", PREF_KEY_COUNT = "pref_access_point_count_value";
    public static final boolean DEFAULT_ENABLED = false;
    public static final int DEFAULT_COUNT = 6, MIN_COUNT = 3, MAX_COUNT = 8;
    private GboardAccessPointCountSettings() { }

    public static Snapshot read(SharedPreferences p) { Snapshot s = readRuntimeOrNull(p); return s != null ? s : new Snapshot(DEFAULT_ENABLED, DEFAULT_COUNT); }

    public static Snapshot readRuntimeOrNull(SharedPreferences p) {
        if (p == null) return null;
        try {
            Map<String, ?> v = p.getAll(); Boolean en = readBoolean(v, p); Integer cnt = readCount(v, p);
            return en == null || cnt == null || !isValidCount(cnt) ? null : new Snapshot(en, cnt);
        } catch (Throwable ignored) { return null; }
    }

    public static void ensureDefaults(SharedPreferences p) {
        if (p == null) return;
        try {
            SharedPreferences.Editor e = null;
            if (!p.contains(PREF_KEY_ENABLED)) e = p.edit().putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
            if (!p.contains(PREF_KEY_COUNT)) e = (e == null ? p.edit() : e).putInt(PREF_KEY_COUNT, DEFAULT_COUNT);
            if (e != null) e.apply();
        } catch (Throwable ignored) {}
    }

    public static boolean writeEnabled(SharedPreferences p, boolean en) {
        try { return p != null && p.edit().putBoolean(PREF_KEY_ENABLED, en).commit(); } catch (Throwable ignored) { return false; }
    }
    public static boolean writeCount(SharedPreferences p, int cnt) {
        try { return p != null && isValidCount(cnt) && p.edit().putInt(PREF_KEY_COUNT, cnt).commit(); } catch (Throwable ignored) { return false; }
    }
    public static boolean isValidCount(int cnt) { return cnt >= MIN_COUNT && cnt <= MAX_COUNT; }

    private static Boolean readBoolean(Map<String, ?> v, SharedPreferences p) {
        Object raw = v == null ? null : v.get(PREF_KEY_ENABLED);
        if (raw == null && !p.contains(PREF_KEY_ENABLED)) return DEFAULT_ENABLED;
        if (raw instanceof Boolean b) return b;
        return raw instanceof String s ? ("true".equalsIgnoreCase(s) ? Boolean.TRUE : ("false".equalsIgnoreCase(s) ? Boolean.FALSE : null)) : null;
    }

    private static Integer readCount(Map<String, ?> v, SharedPreferences p) {
        Object raw = v == null ? null : v.get(PREF_KEY_COUNT);
        if (raw == null && !p.contains(PREF_KEY_COUNT)) return DEFAULT_COUNT;
        if (raw instanceof Number n) { long lv = n.longValue(); return lv >= Integer.MIN_VALUE && lv <= Integer.MAX_VALUE ? (int) lv : null; }
        if (raw instanceof String s) try { return Integer.parseInt(s.trim()); } catch (NumberFormatException ignored) { return null; }
        return null;
    }

    public static final class Snapshot {
        public final boolean enabled; public final int count;
        public Snapshot(boolean enabled, int count) { this.enabled = enabled; this.count = count; }
    }
}
