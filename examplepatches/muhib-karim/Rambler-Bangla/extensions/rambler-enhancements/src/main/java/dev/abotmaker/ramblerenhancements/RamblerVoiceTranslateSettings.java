/*
 * Universal Dictation Translation Mode settings across Offline, Rambler+, and Standard modes.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.*;

/** Preferences and 40+ language catalog for Universal Dictation Translation Mode. */
public final class RamblerVoiceTranslateSettings {
    public static final String ENGINE_AUTO = "auto", ENGINE_GOOGLE_TRANSLATE = "google_translate", ENGINE_OFFLINE_ONNX = "offline_onnx",
            ENGINE_GEMINI_BYOK = "gemini_byok", ENGINE_OPENAI_BYOK = "openai_byok",
            PREF_KEY_ENABLED = "pref_rambler_voice_translate_enabled",
            PREF_KEY_SOURCE_LANG = "pref_rambler_voice_translate_source",
            PREF_KEY_TARGET_LANG = "pref_rambler_voice_translate_target",
            PREF_KEY_NEXT_ONLY = "pref_rambler_voice_translate_next_only",
            PREF_KEY_ENGINE = "pref_rambler_voice_translate_engine",
            PREF_KEY_KEEP_STYLE = "pref_rambler_voice_translate_keep_style",
            PREF_KEY_UNDO_CHIP = "pref_rambler_voice_translate_undo_chip",
            PREF_KEY_UNDER_STRIP_BUTTON = "pref_rambler_voice_translate_under_strip",
            PREF_KEY_ALWAYS_SHOW_UNDER_STRIP = "pref_rambler_voice_translate_always_under_strip",
            PREF_KEY_BIDIRECTIONAL = "pref_rambler_voice_translate_bidirectional",
            PREF_KEY_RECENT_TARGETS = "pref_rambler_voice_translate_recent_targets";
    private static final int MAX_RECENT_TARGETS = 6;

    public static final class LanguageEntry {
        public final String code, englishName, nativeName, badgeCode;
        public final boolean rtl;
        public LanguageEntry(String code, String englishName, String nativeName, String badgeCode, boolean rtl) {
            this.code = code; this.englishName = englishName; this.nativeName = nativeName; this.badgeCode = badgeCode; this.rtl = rtl;
        }
    }

    public static final class Snapshot {
        public final boolean enabled, nextDictationOnly, applyStyleAfterTranslate, showUndoOriginalChip,
                showButtonUnderStrip, alwaysShowUnderStrip, bidirectional;
        public final String sourceLang, targetLang, engine;
        public final List<String> recentTargets;
        public Snapshot(boolean enabled, String sourceLang, String targetLang, boolean nextDictationOnly, String engine,
                boolean applyStyleAfterTranslate, boolean showUndoOriginalChip, boolean showButtonUnderStrip,
                boolean alwaysShowUnderStrip, List<String> recentTargets) {
            this(enabled, sourceLang, targetLang, nextDictationOnly, engine, applyStyleAfterTranslate,
                    showUndoOriginalChip, showButtonUnderStrip, alwaysShowUnderStrip, recentTargets, false);
        }
        public Snapshot(boolean enabled, String sourceLang, String targetLang, boolean nextDictationOnly, String engine,
                boolean applyStyleAfterTranslate, boolean showUndoOriginalChip, boolean showButtonUnderStrip,
                boolean alwaysShowUnderStrip, List<String> recentTargets, boolean bidirectional) {
            this.enabled = enabled; this.sourceLang = sourceLang; this.targetLang = targetLang;
            this.nextDictationOnly = nextDictationOnly; this.engine = engine;
            this.applyStyleAfterTranslate = applyStyleAfterTranslate; this.showUndoOriginalChip = showUndoOriginalChip;
            this.showButtonUnderStrip = showButtonUnderStrip; this.alwaysShowUnderStrip = alwaysShowUnderStrip;
            this.bidirectional = bidirectional;
            this.recentTargets = recentTargets == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(recentTargets));
        }
        public static Snapshot defaults() {
            return new Snapshot(false, "auto", "en", false, ENGINE_AUTO, true, true, true, false, List.of("en", "bn", "es", "ar", "hi", "ja"), false);
        }
    }

    public static final List<LanguageEntry> LANGUAGES = buildLanguages();
    private static final Map<String, LanguageEntry> BY_CODE = indexLanguages(LANGUAGES);

    private RamblerVoiceTranslateSettings() {}

    public static Snapshot snapshot(Context ctx) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (p == null) return Snapshot.defaults();
        String src = normalizeSourceCode(p.getString(PREF_KEY_SOURCE_LANG, "auto"));
        String dst = normalizeTargetCode(p.getString(PREF_KEY_TARGET_LANG, "en"));
        if (!"auto".equals(src) && src.equalsIgnoreCase(dst)) src = "auto";
        return new Snapshot(p.getBoolean(PREF_KEY_ENABLED, false), src, dst, p.getBoolean(PREF_KEY_NEXT_ONLY, false),
                normalizeEngine(p.getString(PREF_KEY_ENGINE, ENGINE_AUTO)), p.getBoolean(PREF_KEY_KEEP_STYLE, true),
                p.getBoolean(PREF_KEY_UNDO_CHIP, true), p.getBoolean(PREF_KEY_UNDER_STRIP_BUTTON, true),
                p.getBoolean(PREF_KEY_ALWAYS_SHOW_UNDER_STRIP, false),
                parseRecentTargets(p.getString(PREF_KEY_RECENT_TARGETS, "en,bn,es,ar,hi,ja")),
                p.getBoolean(PREF_KEY_BIDIRECTIONAL, false));
    }

    public static boolean writeEnabled(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_ENABLED, v); }
    public static boolean writeBidirectional(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_BIDIRECTIONAL, v); }
    public static String resolveBidirectionalPartner(String sourceLang, String targetLang) {
        String src = normalizeSourceCode(sourceLang), dst = normalizeTargetCode(targetLang);
        return !"auto".equals(src) ? src : ("en".equals(dst) ? "bn" : "en");
    }
    public static boolean writeSourceLang(Context ctx, String code) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        String norm = normalizeSourceCode(code), curDst = normalizeTargetCode(p.getString(PREF_KEY_TARGET_LANG, "en"));
        SharedPreferences.Editor ed = p.edit().putString(PREF_KEY_SOURCE_LANG, norm);
        if (!"auto".equals(norm) && norm.equalsIgnoreCase(curDst)) ed.putString(PREF_KEY_TARGET_LANG, "en".equals(norm) ? "bn" : "en");
        return ed.commit();
    }
    public static boolean writeNextDictationOnly(Context ctx, boolean v) { return putBool(ctx, PREF_KEY_NEXT_ONLY, v); }
    public static boolean writeEngine(Context ctx, String e) { return putStr(ctx, PREF_KEY_ENGINE, normalizeEngine(e)); }
    public static boolean writeBoolean(Context ctx, String key, boolean v) { return putBool(ctx, key, v); }

    public static boolean writeTargetLang(Context ctx, String code) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        String norm = normalizeTargetCode(code);
        ArrayList<String> recent = new ArrayList<>(parseRecentTargets(p.getString(PREF_KEY_RECENT_TARGETS, "en,bn,es,ar,hi,ja")));
        recent.remove(norm); recent.add(0, norm);
        if (recent.size() > MAX_RECENT_TARGETS) recent = new ArrayList<>(recent.subList(0, MAX_RECENT_TARGETS));
        SharedPreferences.Editor ed = p.edit().putString(PREF_KEY_TARGET_LANG, norm).putString(PREF_KEY_RECENT_TARGETS, String.join(",", recent));
        String curSrc = normalizeSourceCode(p.getString(PREF_KEY_SOURCE_LANG, "auto"));
        if (!"auto".equals(curSrc) && curSrc.equalsIgnoreCase(norm)) ed.putString(PREF_KEY_SOURCE_LANG, "auto");
        return ed.commit();
    }

    public static boolean swapSourceAndTarget(Context ctx) {
        Snapshot s = snapshot(ctx);
        String nextTgt = "auto".equals(s.sourceLang) ? ("en".equals(s.targetLang) ? "bn" : "en") : s.sourceLang;
        return RamblerEnhancementsSettings.preferencesOrNull(ctx) != null && writeSourceLang(ctx, s.targetLang) && writeTargetLang(ctx, nextTgt);
    }

    public static boolean consumeNextDictationIfNeeded(Context ctx) {
        Snapshot s = snapshot(ctx);
        SharedPreferences p = (s.enabled && s.nextDictationOnly) ? RamblerEnhancementsSettings.preferencesOrNull(ctx) : null;
        return p != null && p.edit().putBoolean(PREF_KEY_ENABLED, false).putBoolean(PREF_KEY_NEXT_ONLY, false).commit();
    }

    /** Online engines are only blocked when the user explicitly chooses On-Device NMT. */
    public static boolean isOnlineEngineBlocked(Context ctx) {
        return ENGINE_OFFLINE_ONNX.equals(snapshot(ctx).engine);
    }

    public static String effectiveEngine(Context ctx, boolean offlineVoiceModeActive) {
        Snapshot s = snapshot(ctx);
        String cfg = s.engine;
        if (ENGINE_OFFLINE_ONNX.equals(cfg)) return ENGINE_OFFLINE_ONNX;
        if (ENGINE_GOOGLE_TRANSLATE.equals(cfg) || ENGINE_GEMINI_BYOK.equals(cfg) || ENGINE_OPENAI_BYOK.equals(cfg)) return cfg;
        if (offlineVoiceModeActive && ctx != null) {
            RamblerVoiceTranslateEngine.OfflineTranslatorBackend backend = RamblerVoiceTranslateEngine.getOfflineBackend();
            if (backend != null && backend.isPairSupported(ctx, s.sourceLang, s.targetLang)) return ENGINE_OFFLINE_ONNX;
        }
        return ENGINE_GOOGLE_TRANSLATE;
    }

    public static String displayEngineName(String engine, boolean offlineVoiceModeActive) {
        String norm = normalizeEngine(engine);
        if (ENGINE_AUTO.equals(norm)) return "Auto (Google Translate)";
        return switch (norm) {
            case ENGINE_GOOGLE_TRANSLATE -> "Google Translate";
            case ENGINE_OFFLINE_ONNX -> "On-Device NMT";
            case ENGINE_GEMINI_BYOK -> "Gemini BYOK";
            case ENGINE_OPENAI_BYOK -> "OpenAI BYOK";
            default -> "Google Translate";
        };
    }

    public static String formatCompactBadge(Context ctx) {
        Snapshot s = snapshot(ctx);
        if (!s.enabled) return "Translate";
        if (s.bidirectional) return badgeForCode(resolveBidirectionalPartner(s.sourceLang, s.targetLang)) + "\u21C4" + badgeForCode(s.targetLang);
        return badgeForCode(s.sourceLang) + "\u2192" + badgeForCode(s.targetLang);
    }

    public static String badgeForCode(String code) {
        LanguageEntry e = findLanguage(code);
        return e != null ? e.badgeCode : (code == null ? "EN" : code.toUpperCase(Locale.US));
    }

    public static String displayName(String code) {
        LanguageEntry e = findLanguage(code);
        if (e == null) return code == null ? "Unknown" : code.toUpperCase(Locale.US);
        return (e.nativeName.equals(e.englishName) || "auto".equals(e.code)) ? e.englishName : e.englishName + " (" + e.nativeName + ")";
    }

    public static LanguageEntry findLanguage(String code) { return code == null ? null : BY_CODE.get(code.trim().toLowerCase(Locale.US)); }

    public static String normalizeSourceCode(String code) {
        String c = code == null ? "" : code.trim().toLowerCase(Locale.US);
        return (!c.isEmpty() && BY_CODE.containsKey(c)) ? c : "auto";
    }

    public static String normalizeTargetCode(String code) {
        String c = code == null ? "" : code.trim().toLowerCase(Locale.US);
        return (c.isEmpty() || "auto".equals(c) || !BY_CODE.containsKey(c)) ? "en" : c;
    }

    public static String normalizeEngine(String raw) {
        if (raw == null) return ENGINE_AUTO;
        return switch (raw.trim().toLowerCase(Locale.US)) {
            case ENGINE_GOOGLE_TRANSLATE, "google", "gboard_translate" -> ENGINE_GOOGLE_TRANSLATE;
            case ENGINE_OFFLINE_ONNX -> ENGINE_OFFLINE_ONNX; case ENGINE_GEMINI_BYOK -> ENGINE_GEMINI_BYOK;
            case ENGINE_OPENAI_BYOK -> ENGINE_OPENAI_BYOK; default -> ENGINE_AUTO;
        };
    }

    private static List<String> parseRecentTargets(String csv) {
        ArrayList<String> out = new ArrayList<>();
        if (csv != null) for (String s : csv.split(",")) {
            String t = normalizeTargetCode(s);
            if (!out.contains(t) && out.size() < MAX_RECENT_TARGETS) out.add(t);
        }
        if (out.isEmpty()) Collections.addAll(out, "en", "bn");
        return out;
    }

    private static boolean putBool(Context ctx, String key, boolean v) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx); return p != null && p.edit().putBoolean(key, v).commit();
    }
    private static boolean putStr(Context ctx, String key, String v) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx); return p != null && p.edit().putString(key, v == null ? "" : v).commit();
    }

    private static List<LanguageEntry> buildLanguages() {
        String rows = "auto|Auto-detect|Auto|AUTO|0;en|English|English|EN|0;bn|Bengali (Bangla)|বাংলা|BN|0;es|Spanish|Español|ES|0;"
                + "fr|French|Français|FR|0;de|German|Deutsch|DE|0;ar|Arabic|العربية|AR|1;hi|Hindi|हिन्दी|HI|0;ur|Urdu|اردو|UR|1;"
                + "zh|Chinese (Simplified)|中文|ZH|0;ja|Japanese|日本語|JA|0;ko|Korean|한국어|KO|0;pt|Portuguese|Português|PT|0;"
                + "ru|Russian|Русский|RU|0;it|Italian|Italiano|IT|0;tr|Turkish|Türkçe|TR|0;id|Indonesian|Bahasa Indonesia|ID|0;"
                + "ms|Malay|Bahasa Melayu|MS|0;th|Thai|ไทย|TH|0;vi|Vietnamese|Tiếng Việt|VI|0;nl|Dutch|Nederlands|NL|0;"
                + "pl|Polish|Polski|PL|0;sv|Swedish|Svenska|SV|0;no|Norwegian|Norsk|NO|0;da|Danish|Dansk|DA|0;fi|Finnish|Suomi|FI|0;"
                + "el|Greek|Ελληνικά|EL|0;he|Hebrew|עברית|HE|1;fa|Persian|فارسی|FA|1;ta|Tamil|தமிழ்|TA|0;te|Telugu|తెలుగు|TE|0;"
                + "mr|Marathi|मराठी|MR|0;gu|Gujarati|ગુજરાતી|GU|0;pa|Punjabi|ਪੰਜਾਬੀ|PA|0;ne|Nepali|नेपाली|NE|0;"
                + "si|Sinhala|සිංහල|SI|0;uk|Ukrainian|Українська|UK|0;ro|Romanian|Română|RO|0;cs|Czech|Čeština|CS|0;"
                + "hu|Hungarian|Magyar|HU|0;fil|Filipino|Filipino|FIL|0;sw|Swahili|Kiswahili|SW|0;af|Afrikaans|Afrikaans|AF|0;"
                + "ca|Catalan|Català|CA|0";
        String[] entries = rows.split(";");
        ArrayList<LanguageEntry> list = new ArrayList<>(entries.length);
        for (String row : entries) { String[] p = row.split("\\|"); list.add(new LanguageEntry(p[0], p[1], p[2], p[3], "1".equals(p[4]))); }
        return Collections.unmodifiableList(list);
    }

    private static Map<String, LanguageEntry> indexLanguages(List<LanguageEntry> items) {
        Map<String, LanguageEntry> m = new LinkedHashMap<>(items.size());
        for (LanguageEntry e : items) m.put(e.code, e);
        return Collections.unmodifiableMap(m);
    }
}
