/*
 * Rambler Bangla - SharedPreferences settings for Avro Phonetic & Ridmik fixed Bangla layouts.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import java.util.LinkedHashMap;
import java.util.Map;

/** Thread-safe cached preferences for Avro Phonetic and Probhat / Jatiya (2018) / Jatiya layouts. */
public final class RamblerRidmikSettings {
    public static final String PREF_FILE = "rambler_enhancements_prefs";
    public static final String PREF_KEY_AVRO_LIVE_PREVIEW = "pref_rambler_avro_live_preview";
    public static final String PREF_KEY_AVRO_SMART_SUGGESTIONS = "pref_rambler_avro_smart_suggestions";
    public static final String PREF_KEY_AVRO_ENGLISH_CHIP = "pref_rambler_avro_english_chip";
    public static final String PREF_KEY_AVRO_BENGALI_DIGITS = "pref_rambler_avro_bengali_digits";
    public static final String PREF_KEY_AVRO_AUTO_DARI = "pref_rambler_avro_auto_dari";
    public static final String PREF_KEY_AVRO_LEARNED_PICKS = "pref_rambler_avro_learned_picks";

    public static final String GBOARD_PREF_KEY_AUTOSPACE_AFTER_PUNCTUATION = "enable_autospace_after_punctuation";
    public static final boolean DEFAULT_GBOARD_AUTOSPACE_AFTER_PUNCTUATION = false;

    public static final String PREF_KEY_FIXED_AUTO_VOWEL = "pref_rambler_fixed_auto_vowel";
    public static final String PREF_KEY_FIXED_OLD_KAR_ORDER = "pref_rambler_fixed_old_kar_order";
    public static final String PREF_KEY_FIXED_OLD_REPH = "pref_rambler_fixed_old_reph";
    public static final String PREF_KEY_FIXED_AUTO_CHANDRA = "pref_rambler_fixed_auto_chandra";
    public static final String PREF_KEY_FIXED_TRADITIONAL_KAR = "pref_rambler_fixed_traditional_kar";

    public static final boolean DEFAULT_AVRO_LIVE_PREVIEW = true;
    public static final boolean DEFAULT_AVRO_SMART_SUGGESTIONS = true;
    public static final boolean DEFAULT_AVRO_ENGLISH_CHIP = true;
    public static final boolean DEFAULT_AVRO_BENGALI_DIGITS = true;
    public static final boolean DEFAULT_AVRO_AUTO_DARI = true;

    public static final boolean DEFAULT_FIXED_AUTO_VOWEL = true;
    public static final boolean DEFAULT_FIXED_OLD_KAR_ORDER = false;
    public static final boolean DEFAULT_FIXED_OLD_REPH = true;
    public static final boolean DEFAULT_FIXED_AUTO_CHANDRA = true;
    public static final boolean DEFAULT_FIXED_TRADITIONAL_KAR = false;

    private static final long CACHE_TTL_MS = 1_000L;
    private static final int MAX_LEARNED_PICKS = 256;

    public static final class Config {
        public final boolean avroLivePreview;
        public final boolean avroSmartSuggestions;
        public final boolean avroEnglishChip;
        public final boolean avroBengaliDigits;
        public final boolean avroAutoDari;
        public final boolean fixedAutoVowel;
        public final boolean fixedOldKarOrder;
        public final boolean fixedOldReph;
        public final boolean fixedAutoChandra;
        public final boolean fixedTraditionalKar;

        public Config(
                boolean avroLivePreview,
                boolean avroSmartSuggestions,
                boolean avroEnglishChip,
                boolean avroBengaliDigits,
                boolean avroAutoDari,
                boolean fixedAutoVowel,
                boolean fixedOldKarOrder,
                boolean fixedOldReph,
                boolean fixedAutoChandra,
                boolean fixedTraditionalKar) {
            this.avroLivePreview = avroLivePreview;
            this.avroSmartSuggestions = avroSmartSuggestions;
            this.avroEnglishChip = avroEnglishChip;
            this.avroBengaliDigits = avroBengaliDigits;
            this.avroAutoDari = avroAutoDari;
            this.fixedAutoVowel = fixedAutoVowel;
            this.fixedOldKarOrder = fixedOldKarOrder;
            this.fixedOldReph = fixedOldReph;
            this.fixedAutoChandra = fixedAutoChandra;
            this.fixedTraditionalKar = fixedTraditionalKar;
        }

        public static Config defaults() {
            return new Config(
                    DEFAULT_AVRO_LIVE_PREVIEW,
                    DEFAULT_AVRO_SMART_SUGGESTIONS,
                    DEFAULT_AVRO_ENGLISH_CHIP,
                    DEFAULT_AVRO_BENGALI_DIGITS,
                    DEFAULT_AVRO_AUTO_DARI,
                    DEFAULT_FIXED_AUTO_VOWEL,
                    DEFAULT_FIXED_OLD_KAR_ORDER,
                    DEFAULT_FIXED_OLD_REPH,
                    DEFAULT_FIXED_AUTO_CHANDRA,
                    DEFAULT_FIXED_TRADITIONAL_KAR);
        }

        public boolean anyFixedTransformEnabled() {
            return fixedAutoVowel || fixedOldKarOrder || fixedOldReph || fixedAutoChandra || fixedTraditionalKar;
        }
    }

    private static volatile Config cachedConfig;
    private static volatile long cachedAtMs;
    private static final Object LEARNED_LOCK = new Object();
    private static LinkedHashMap<String, String> learnedCache;

    private RamblerRidmikSettings() {}

    public static void invalidateCache() {
        cachedConfig = null;
        cachedAtMs = 0L;
    }

    public static Config read(Context ctx) {
        long now = SystemClock.uptimeMillis();
        Config c = cachedConfig;
        if (c != null && (now - cachedAtMs) < CACHE_TTL_MS) return c;
        SharedPreferences prefs = openPrefs(ctx);
        if (prefs == null) return Config.defaults();
        Config loaded = new Config(
                prefs.getBoolean(PREF_KEY_AVRO_LIVE_PREVIEW, DEFAULT_AVRO_LIVE_PREVIEW),
                prefs.getBoolean(PREF_KEY_AVRO_SMART_SUGGESTIONS, DEFAULT_AVRO_SMART_SUGGESTIONS),
                prefs.getBoolean(PREF_KEY_AVRO_ENGLISH_CHIP, DEFAULT_AVRO_ENGLISH_CHIP),
                prefs.getBoolean(PREF_KEY_AVRO_BENGALI_DIGITS, DEFAULT_AVRO_BENGALI_DIGITS),
                prefs.getBoolean(PREF_KEY_AVRO_AUTO_DARI, DEFAULT_AVRO_AUTO_DARI),
                prefs.getBoolean(PREF_KEY_FIXED_AUTO_VOWEL, DEFAULT_FIXED_AUTO_VOWEL),
                prefs.getBoolean(PREF_KEY_FIXED_OLD_KAR_ORDER, DEFAULT_FIXED_OLD_KAR_ORDER),
                prefs.getBoolean(PREF_KEY_FIXED_OLD_REPH, DEFAULT_FIXED_OLD_REPH),
                prefs.getBoolean(PREF_KEY_FIXED_AUTO_CHANDRA, DEFAULT_FIXED_AUTO_CHANDRA),
                prefs.getBoolean(PREF_KEY_FIXED_TRADITIONAL_KAR, DEFAULT_FIXED_TRADITIONAL_KAR));
        cachedConfig = loaded;
        cachedAtMs = now;
        return loaded;
    }

    public static String getLearnedPick(Context ctx, String romanKey) {
        if (romanKey == null || romanKey.isEmpty()) return null;
        synchronized (LEARNED_LOCK) {
            ensureLearnedLoadedLocked(ctx);
            return learnedCache.get(romanKey);
        }
    }

    public static void recordLearnedPick(Context ctx, String romanKey, String banglaWord) {
        if (ctx == null || romanKey == null || romanKey.isEmpty() || banglaWord == null || banglaWord.isEmpty()) return;
        if (romanKey.indexOf('\t') >= 0 || romanKey.indexOf('\n') >= 0 || banglaWord.indexOf('\t') >= 0 || banglaWord.indexOf('\n') >= 0) return;
        String serialized;
        synchronized (LEARNED_LOCK) {
            ensureLearnedLoadedLocked(ctx);
            learnedCache.remove(romanKey);
            learnedCache.put(romanKey, banglaWord);
            while (learnedCache.size() > MAX_LEARNED_PICKS) {
                var it = learnedCache.entrySet().iterator();
                if (!it.hasNext()) break;
                it.next();
                it.remove();
            }
            serialized = serializeLearned(learnedCache);
        }
        SharedPreferences prefs = openPrefs(ctx);
        if (prefs != null) prefs.edit().putString(PREF_KEY_AVRO_LEARNED_PICKS, serialized).apply();
    }

    public static boolean clearLearnedPicks(Context ctx) {
        synchronized (LEARNED_LOCK) {
            learnedCache = new LinkedHashMap<>();
        }
        SharedPreferences prefs = openPrefs(ctx);
        if (prefs == null) return false;
        return prefs.edit().remove(PREF_KEY_AVRO_LEARNED_PICKS).commit();
    }

    static void resetForTesting() {
        invalidateCache();
        synchronized (LEARNED_LOCK) {
            learnedCache = null;
        }
    }

    private static void ensureLearnedLoadedLocked(Context ctx) {
        if (learnedCache != null) return;
        learnedCache = new LinkedHashMap<>();
        SharedPreferences prefs = openPrefs(ctx);
        if (prefs == null) return;
        String raw = prefs.getString(PREF_KEY_AVRO_LEARNED_PICKS, "");
        if (raw == null || raw.isEmpty()) return;
        int start = 0, len = raw.length();
        while (start < len) {
            int nl = raw.indexOf('\n', start);
            int end = nl < 0 ? len : nl;
            int tab = raw.indexOf('\t', start);
            if (tab > start && tab < end) {
                learnedCache.put(raw.substring(start, tab), raw.substring(tab + 1, end));
            }
            start = end + 1;
        }
    }

    private static String serializeLearned(Map<String, String> map) {
        StringBuilder sb = new StringBuilder(map.size() * 24);
        for (Map.Entry<String, String> e : map.entrySet()) {
            sb.append(e.getKey()).append('\t').append(e.getValue()).append('\n');
        }
        return sb.toString();
    }

    public static boolean readGboardAutoSpaceAfterPunctuation(Context ctx) {
        if (ctx == null) return DEFAULT_GBOARD_AUTOSPACE_AFTER_PUNCTUATION;
        Context app = ctx.getApplicationContext();
        Context base = app != null ? app : ctx;
        String prefName = base.getPackageName() + "_preferences";
        try {
            Context de = base.isDeviceProtectedStorage() ? base : base.createDeviceProtectedStorageContext();
            if (de != null) {
                SharedPreferences dePrefs = de.getSharedPreferences(prefName, Context.MODE_PRIVATE);
                if (dePrefs != null && dePrefs.contains(GBOARD_PREF_KEY_AUTOSPACE_AFTER_PUNCTUATION)) {
                    return dePrefs.getBoolean(GBOARD_PREF_KEY_AUTOSPACE_AFTER_PUNCTUATION, DEFAULT_GBOARD_AUTOSPACE_AFTER_PUNCTUATION);
                }
            }
        } catch (Throwable ignored) {}
        try {
            SharedPreferences cePrefs = base.getSharedPreferences(prefName, Context.MODE_PRIVATE);
            if (cePrefs != null && cePrefs.contains(GBOARD_PREF_KEY_AUTOSPACE_AFTER_PUNCTUATION)) {
                return cePrefs.getBoolean(GBOARD_PREF_KEY_AUTOSPACE_AFTER_PUNCTUATION, DEFAULT_GBOARD_AUTOSPACE_AFTER_PUNCTUATION);
            }
        } catch (Throwable ignored) {}
        return DEFAULT_GBOARD_AUTOSPACE_AFTER_PUNCTUATION;
    }

    static SharedPreferences openPrefs(Context ctx) {
        if (ctx == null) return null;
        Context app = ctx.getApplicationContext();
        Context base = app != null ? app : ctx;
        try {
            return base.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
        } catch (IllegalStateException directBootLocked) {
            try {
                return base.createDeviceProtectedStorageContext().getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
            } catch (Throwable ignored) {
                return null;
            }
        } catch (Throwable ignored) {
            return null;
        }
    }
}
