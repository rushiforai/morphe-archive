/*
 * Universal Dictation Translation Mode settings across Offline, Rambler+, and Standard modes.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Preferences and 40+ language catalog for Universal Dictation Translation Mode
 * ("dictate in Source language -> output in Target language"), available in Offline, Rambler+,
 * and Standard Gboard modes, with hard enforcement against online engines when Offline mode is active.
 */
public final class RamblerVoiceTranslateSettings {
    public static final String ENGINE_AUTO = "auto";
    public static final String ENGINE_OFFLINE_ONNX = "offline_onnx";
    public static final String ENGINE_GEMINI_BYOK = "gemini_byok";
    public static final String ENGINE_OPENAI_BYOK = "openai_byok";

    public static final String PREF_KEY_ENABLED = "pref_rambler_voice_translate_enabled";
    public static final String PREF_KEY_SOURCE_LANG = "pref_rambler_voice_translate_source";
    public static final String PREF_KEY_TARGET_LANG = "pref_rambler_voice_translate_target";
    public static final String PREF_KEY_NEXT_ONLY = "pref_rambler_voice_translate_next_only";
    public static final String PREF_KEY_ENGINE = "pref_rambler_voice_translate_engine";
    public static final String PREF_KEY_KEEP_STYLE = "pref_rambler_voice_translate_keep_style";
    public static final String PREF_KEY_UNDO_CHIP = "pref_rambler_voice_translate_undo_chip";
    public static final String PREF_KEY_UNDER_STRIP_BUTTON = "pref_rambler_voice_translate_under_strip";
    public static final String PREF_KEY_ALWAYS_SHOW_UNDER_STRIP = "pref_rambler_voice_translate_always_under_strip";
    public static final String PREF_KEY_RECENT_TARGETS = "pref_rambler_voice_translate_recent_targets";

    private static final int MAX_RECENT_TARGETS = 6;

    public static final class LanguageEntry {
        public final String code;
        public final String englishName;
        public final String nativeName;
        public final String badgeCode;
        public final boolean rtl;

        public LanguageEntry(String code, String englishName, String nativeName, String badgeCode, boolean rtl) {
            this.code = code;
            this.englishName = englishName;
            this.nativeName = nativeName;
            this.badgeCode = badgeCode;
            this.rtl = rtl;
        }
    }

    public static final class Snapshot {
        public final boolean enabled;
        public final String sourceLang;
        public final String targetLang;
        public final boolean nextDictationOnly;
        public final String engine;
        public final boolean applyStyleAfterTranslate;
        public final boolean showUndoOriginalChip;
        public final boolean showButtonUnderStrip;
        public final boolean alwaysShowUnderStrip;
        public final List<String> recentTargets;

        public Snapshot(
                boolean enabled, String sourceLang, String targetLang, boolean nextDictationOnly,
                String engine, boolean applyStyleAfterTranslate, boolean showUndoOriginalChip,
                boolean showButtonUnderStrip, boolean alwaysShowUnderStrip, List<String> recentTargets) {
            this.enabled = enabled;
            this.sourceLang = sourceLang;
            this.targetLang = targetLang;
            this.nextDictationOnly = nextDictationOnly;
            this.engine = engine;
            this.applyStyleAfterTranslate = applyStyleAfterTranslate;
            this.showUndoOriginalChip = showUndoOriginalChip;
            this.showButtonUnderStrip = showButtonUnderStrip;
            this.alwaysShowUnderStrip = alwaysShowUnderStrip;
            this.recentTargets = recentTargets == null
                    ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(recentTargets));
        }

        public static Snapshot defaults() {
            return new Snapshot(
                    false, "auto", "en", false, ENGINE_AUTO,
                    true, true, true, false,
                    List.of("en", "bn", "es", "ar", "hi", "ja"));
        }
    }

    public static final List<LanguageEntry> LANGUAGES = buildLanguages();
    private static final Map<String, LanguageEntry> BY_CODE = indexLanguages(LANGUAGES);

    private RamblerVoiceTranslateSettings() {}

    public static Snapshot snapshot(Context ctx) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (p == null) return Snapshot.defaults();
        return new Snapshot(
                p.getBoolean(PREF_KEY_ENABLED, false),
                normalizeSourceCode(p.getString(PREF_KEY_SOURCE_LANG, "auto")),
                normalizeTargetCode(p.getString(PREF_KEY_TARGET_LANG, "en")),
                p.getBoolean(PREF_KEY_NEXT_ONLY, false),
                normalizeEngine(p.getString(PREF_KEY_ENGINE, ENGINE_AUTO)),
                p.getBoolean(PREF_KEY_KEEP_STYLE, true),
                p.getBoolean(PREF_KEY_UNDO_CHIP, true),
                p.getBoolean(PREF_KEY_UNDER_STRIP_BUTTON, true),
                p.getBoolean(PREF_KEY_ALWAYS_SHOW_UNDER_STRIP, false),
                parseRecentTargets(p.getString(PREF_KEY_RECENT_TARGETS, "en,bn,es,ar,hi,ja")));
    }

    public static boolean writeEnabled(Context ctx, boolean enabled) {
        return putBool(ctx, PREF_KEY_ENABLED, enabled);
    }

    public static boolean writeSourceLang(Context ctx, String code) {
        return putStr(ctx, PREF_KEY_SOURCE_LANG, normalizeSourceCode(code));
    }

    public static boolean writeTargetLang(Context ctx, String code) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        String norm = normalizeTargetCode(code);
        ArrayList<String> recent = new ArrayList<>(
                parseRecentTargets(p.getString(PREF_KEY_RECENT_TARGETS, "en,bn,es,ar,hi,ja")));
        recent.remove(norm);
        recent.add(0, norm);
        if (recent.size() > MAX_RECENT_TARGETS) recent = new ArrayList<>(recent.subList(0, MAX_RECENT_TARGETS));
        return p.edit()
                .putString(PREF_KEY_TARGET_LANG, norm)
                .putString(PREF_KEY_RECENT_TARGETS, String.join(",", recent))
                .commit();
    }

    public static boolean swapSourceAndTarget(Context ctx) {
        Snapshot s = snapshot(ctx);
        String nextSource = s.targetLang;
        String nextTarget = "auto".equals(s.sourceLang) ? ("en".equals(s.targetLang) ? "bn" : "en") : s.sourceLang;
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        return writeSourceLang(ctx, nextSource) && writeTargetLang(ctx, nextTarget);
    }

    public static boolean writeNextDictationOnly(Context ctx, boolean nextOnly) {
        return putBool(ctx, PREF_KEY_NEXT_ONLY, nextOnly);
    }

    public static boolean consumeNextDictationIfNeeded(Context ctx) {
        Snapshot s = snapshot(ctx);
        if (!s.enabled || !s.nextDictationOnly) return false;
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        return p.edit()
                .putBoolean(PREF_KEY_ENABLED, false)
                .putBoolean(PREF_KEY_NEXT_ONLY, false)
                .commit();
    }

    public static boolean writeEngine(Context ctx, String engine) {
        return putStr(ctx, PREF_KEY_ENGINE, normalizeEngine(engine));
    }

    public static boolean writeBoolean(Context ctx, String key, boolean value) {
        return putBool(ctx, key, value);
    }

    /** Hard gate: in Offline voice mode, online engines are strictly disabled. */
    public static boolean isOnlineEngineBlocked(Context ctx) {
        return RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)
                || ENGINE_OFFLINE_ONNX.equals(snapshot(ctx).engine);
    }

    public static String effectiveEngine(Context ctx, boolean offlineVoiceModeActive) {
        String configured = snapshot(ctx).engine;
        if (offlineVoiceModeActive || ENGINE_OFFLINE_ONNX.equals(configured)) {
            return ENGINE_OFFLINE_ONNX;
        }
        if (ENGINE_GEMINI_BYOK.equals(configured) || ENGINE_OPENAI_BYOK.equals(configured)) {
            return configured;
        }
        // Auto resolution outside Offline mode uses BYOK if configured, else offline ONNX
        if (ctx != null && !RamblerEnhancementsSettings.readByokApiKey(ctx).trim().isEmpty()) {
            String provider = RamblerEnhancementsSettings.readByokProvider(ctx);
            return RamblerByokCleanupEngine.PROVIDER_OPENAI_COMPAT.equals(provider)
                    ? ENGINE_OPENAI_BYOK : ENGINE_GEMINI_BYOK;
        }
        return ENGINE_OFFLINE_ONNX;
    }

    public static String formatCompactBadge(Context ctx) {
        Snapshot s = snapshot(ctx);
        if (!s.enabled) return "Translate";
        return badgeForCode(s.sourceLang) + "\u2192" + badgeForCode(s.targetLang);
    }

    public static String badgeForCode(String code) {
        LanguageEntry e = findLanguage(code);
        return e != null ? e.badgeCode : (code == null ? "EN" : code.toUpperCase(Locale.US));
    }

    public static String displayName(String code) {
        LanguageEntry e = findLanguage(code);
        if (e == null) return code == null ? "Unknown" : code.toUpperCase(Locale.US);
        if (e.nativeName.equals(e.englishName) || "auto".equals(e.code)) return e.englishName;
        return e.englishName + " (" + e.nativeName + ")";
    }

    public static LanguageEntry findLanguage(String code) {
        if (code == null) return null;
        return BY_CODE.get(code.trim().toLowerCase(Locale.US));
    }

    public static String normalizeSourceCode(String code) {
        if (code == null || code.trim().isEmpty()) return "auto";
        String c = code.trim().toLowerCase(Locale.US);
        return BY_CODE.containsKey(c) ? c : "auto";
    }

    public static String normalizeTargetCode(String code) {
        if (code == null || code.trim().isEmpty()) return "en";
        String c = code.trim().toLowerCase(Locale.US);
        if ("auto".equals(c)) return "en";
        return BY_CODE.containsKey(c) ? c : "en";
    }

    public static String normalizeEngine(String raw) {
        if (raw == null) return ENGINE_AUTO;
        return switch (raw.trim().toLowerCase(Locale.US)) {
            case ENGINE_OFFLINE_ONNX -> ENGINE_OFFLINE_ONNX;
            case ENGINE_GEMINI_BYOK -> ENGINE_GEMINI_BYOK;
            case ENGINE_OPENAI_BYOK -> ENGINE_OPENAI_BYOK;
            default -> ENGINE_AUTO;
        };
    }

    private static List<String> parseRecentTargets(String csv) {
        ArrayList<String> out = new ArrayList<>();
        if (csv != null) {
            for (String s : csv.split(",")) {
                String t = normalizeTargetCode(s);
                if (!out.contains(t)) out.add(t);
                if (out.size() >= MAX_RECENT_TARGETS) break;
            }
        }
        if (out.isEmpty()) {
            out.add("en");
            out.add("bn");
        }
        return out;
    }

    private static boolean putBool(Context ctx, String key, boolean v) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        return p != null && p.edit().putBoolean(key, v).commit();
    }

    private static boolean putStr(Context ctx, String key, String v) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        return p != null && p.edit().putString(key, v == null ? "" : v).commit();
    }

    private static List<LanguageEntry> buildLanguages() {
        ArrayList<LanguageEntry> list = new ArrayList<>(44);
        list.add(new LanguageEntry("auto", "Auto-detect", "Auto", "AUTO", false));
        list.add(new LanguageEntry("en", "English", "English", "EN", false));
        list.add(new LanguageEntry("bn", "Bengali (Bangla)", "বাংলা", "BN", false));
        list.add(new LanguageEntry("es", "Spanish", "Español", "ES", false));
        list.add(new LanguageEntry("fr", "French", "Français", "FR", false));
        list.add(new LanguageEntry("de", "German", "Deutsch", "DE", false));
        list.add(new LanguageEntry("ar", "Arabic", "العربية", "AR", true));
        list.add(new LanguageEntry("hi", "Hindi", "हिन्दी", "HI", false));
        list.add(new LanguageEntry("ur", "Urdu", "اردو", "UR", true));
        list.add(new LanguageEntry("zh", "Chinese (Simplified)", "中文", "ZH", false));
        list.add(new LanguageEntry("ja", "Japanese", "日本語", "JA", false));
        list.add(new LanguageEntry("ko", "Korean", "한국어", "KO", false));
        list.add(new LanguageEntry("pt", "Portuguese", "Português", "PT", false));
        list.add(new LanguageEntry("ru", "Russian", "Русский", "RU", false));
        list.add(new LanguageEntry("it", "Italian", "Italiano", "IT", false));
        list.add(new LanguageEntry("tr", "Turkish", "Türkçe", "TR", false));
        list.add(new LanguageEntry("id", "Indonesian", "Bahasa Indonesia", "ID", false));
        list.add(new LanguageEntry("ms", "Malay", "Bahasa Melayu", "MS", false));
        list.add(new LanguageEntry("th", "Thai", "ไทย", "TH", false));
        list.add(new LanguageEntry("vi", "Vietnamese", "Tiếng Việt", "VI", false));
        list.add(new LanguageEntry("nl", "Dutch", "Nederlands", "NL", false));
        list.add(new LanguageEntry("pl", "Polish", "Polski", "PL", false));
        list.add(new LanguageEntry("sv", "Swedish", "Svenska", "SV", false));
        list.add(new LanguageEntry("no", "Norwegian", "Norsk", "NO", false));
        list.add(new LanguageEntry("da", "Danish", "Dansk", "DA", false));
        list.add(new LanguageEntry("fi", "Finnish", "Suomi", "FI", false));
        list.add(new LanguageEntry("el", "Greek", "Ελληνικά", "EL", false));
        list.add(new LanguageEntry("he", "Hebrew", "עברית", "HE", true));
        list.add(new LanguageEntry("fa", "Persian", "فارسی", "FA", true));
        list.add(new LanguageEntry("ta", "Tamil", "தமிழ்", "TA", false));
        list.add(new LanguageEntry("te", "Telugu", "తెలుగు", "TE", false));
        list.add(new LanguageEntry("mr", "Marathi", "मराठी", "MR", false));
        list.add(new LanguageEntry("gu", "Gujarati", "ગુજરાતી", "GU", false));
        list.add(new LanguageEntry("pa", "Punjabi", "ਪੰਜਾਬੀ", "PA", false));
        list.add(new LanguageEntry("ne", "Nepali", "नेपाली", "NE", false));
        list.add(new LanguageEntry("si", "Sinhala", "සිංහල", "SI", false));
        list.add(new LanguageEntry("uk", "Ukrainian", "Українська", "UK", false));
        list.add(new LanguageEntry("ro", "Romanian", "Română", "RO", false));
        list.add(new LanguageEntry("cs", "Czech", "Čeština", "CS", false));
        list.add(new LanguageEntry("hu", "Hungarian", "Magyar", "HU", false));
        list.add(new LanguageEntry("fil", "Filipino", "Filipino", "FIL", false));
        list.add(new LanguageEntry("sw", "Swahili", "Kiswahili", "SW", false));
        list.add(new LanguageEntry("af", "Afrikaans", "Afrikaans", "AF", false));
        list.add(new LanguageEntry("ca", "Catalan", "Català", "CA", false));
        return Collections.unmodifiableList(list);
    }

    private static Map<String, LanguageEntry> indexLanguages(List<LanguageEntry> items) {
        Map<String, LanguageEntry> m = new LinkedHashMap<>(items.size());
        for (LanguageEntry e : items) m.put(e.code, e);
        return Collections.unmodifiableMap(m);
    }
}
