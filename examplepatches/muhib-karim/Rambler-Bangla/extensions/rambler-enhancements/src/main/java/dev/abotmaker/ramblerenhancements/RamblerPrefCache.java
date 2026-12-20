/*
 * Listener-invalidated Direct-Boot-aware SharedPreferences cache for zero warm lookups.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.UserManager;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared preference cache holding strong references to {@link SharedPreferences.OnSharedPreferenceChangeListener}
 * so warm key reads execute 0 IPC / {@code getSharedPreferences} calls while immediately reflecting external writes.
 */
public final class RamblerPrefCache {
    private static final Object ABSENT = new Object();
    private static final ConcurrentHashMap<String, Bucket> BUCKETS = new ConcurrentHashMap<>();

    public static final class Bucket {
        private final String fileName;
        private final ConcurrentHashMap<String, Object> entries = new ConcurrentHashMap<>();
        private final SharedPreferences.OnSharedPreferenceChangeListener listener;
        private volatile WeakReference<Context> ownerRef;
        private volatile SharedPreferences boundPrefs;
        private volatile boolean boundUnlocked;

        Bucket(String fileName) {
            this.fileName = fileName;
            this.listener = (prefs, key) -> {
                if (key == null) {
                    entries.clear();
                } else {
                    entries.remove(key);
                }
            };
        }

        public SharedPreferences resolve(Context ctx, boolean ceOnly) {
            if (ctx == null) return null;
            boolean unlocked = isUserUnlocked(ctx);
            if (ceOnly && !unlocked) return null;
            Context app = ctx.getApplicationContext();
            Context keyCtx = app != null ? app : ctx;

            WeakReference<Context> ref = ownerRef;
            SharedPreferences cur = boundPrefs;
            if (cur != null && ref != null && ref.get() == keyCtx && boundUnlocked == unlocked) {
                return cur;
            }
            synchronized (this) {
                ref = ownerRef;
                cur = boundPrefs;
                if (cur != null && ref != null && ref.get() == keyCtx && boundUnlocked == unlocked) {
                    return cur;
                }
                SharedPreferences next = openPrefs(keyCtx, fileName, unlocked);
                if (cur != next) {
                    if (cur != null) {
                        try { cur.unregisterOnSharedPreferenceChangeListener(listener); } catch (Throwable ignored) {}
                    }
                    entries.clear();
                    if (next != null) {
                        try { next.registerOnSharedPreferenceChangeListener(listener); } catch (Throwable ignored) {}
                    }
                }
                boundPrefs = next;
                ownerRef = new WeakReference<>(keyCtx);
                boundUnlocked = unlocked;
                return next;
            }
        }

        public boolean getBoolean(Context ctx, String key, boolean fallback, boolean ceOnly) {
            Object cached = entries.get(key);
            if (cached instanceof Boolean b && matchesUnlocked(ctx)) {
                return b;
            }
            SharedPreferences prefs = resolve(ctx, ceOnly);
            if (prefs == null) return fallback;
            boolean val = prefs.getBoolean(key, fallback);
            entries.put(key, prefs.contains(key) ? Boolean.valueOf(val) : ABSENT);
            return val;
        }

        public int getInt(Context ctx, String key, int fallback, boolean ceOnly) {
            Object cached = entries.get(key);
            if (cached instanceof Integer n && matchesUnlocked(ctx)) {
                return n;
            }
            SharedPreferences prefs = resolve(ctx, ceOnly);
            if (prefs == null) return fallback;
            int val = prefs.getInt(key, fallback);
            entries.put(key, prefs.contains(key) ? Integer.valueOf(val) : ABSENT);
            return val;
        }

        public String getString(Context ctx, String key, String fallback, boolean ceOnly) {
            Object cached = entries.get(key);
            if (cached != null && matchesUnlocked(ctx)) {
                return cached == ABSENT ? fallback : (String) cached;
            }
            SharedPreferences prefs = resolve(ctx, ceOnly);
            if (prefs == null) return fallback;
            if (!prefs.contains(key)) {
                entries.put(key, ABSENT);
                return fallback;
            }
            String val = prefs.getString(key, fallback);
            entries.put(key, val != null ? val : ABSENT);
            return val;
        }

        public void invalidateKey(String key) {
            if (key == null) entries.clear();
            else entries.remove(key);
        }

        public synchronized void clear() {
            SharedPreferences cur = boundPrefs;
            if (cur != null) {
                try { cur.unregisterOnSharedPreferenceChangeListener(listener); } catch (Throwable ignored) {}
            }
            boundPrefs = null;
            ownerRef = null;
            entries.clear();
        }

        private boolean matchesUnlocked(Context ctx) {
            return boundPrefs != null && boundUnlocked == isUserUnlocked(ctx);
        }
    }

    private RamblerPrefCache() {}

    public static Bucket bucket(String fileName) {
        Bucket b = BUCKETS.get(fileName);
        if (b != null) return b;
        Bucket created = new Bucket(fileName);
        Bucket prev = BUCKETS.putIfAbsent(fileName, created);
        return prev != null ? prev : created;
    }

    public static void resetAllForTesting() {
        for (Map.Entry<String, Bucket> e : BUCKETS.entrySet()) {
            e.getValue().clear();
        }
    }

    public static boolean isUserUnlocked(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return true;
        try {
            UserManager um = ctx.getSystemService(UserManager.class);
            return um == null || um.isUserUnlocked();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static SharedPreferences openPrefs(Context ctx, String fileName, boolean unlocked) {
        if (ctx == null || fileName == null) return null;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !unlocked) {
                Context de = ctx.createDeviceProtectedStorageContext();
                return (de != null ? de : ctx).getSharedPreferences(fileName, Context.MODE_PRIVATE);
            }
            return ctx.getSharedPreferences(fileName, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
