/*
 * Offline voice preferences and formatting configuration (Anomaly Hex parity + Humming streaming).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.UserManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Direct-Boot-safe settings store for Offline Voice Typing (Hex post-processing styles,
 * Humming VAD streaming segmentation, Shobdo/Parakeet/Whisper model routing, and RTF telemetry).
 */
public final class HexOfflineSettings {
    public static final String PREF_FILE = "rambler_hex_offline_prefs";

    public static final String STYLE_POLISHED = "polished";
    public static final String STYLE_CASUAL = "casual";
    public static final String STYLE_FORMAL = "formal";
    public static final String STYLE_NOTES = "notes";
    public static final String STYLE_VERBATIM = "verbatim";

    public static final String CASE_SENTENCE = "sentence";
    public static final String CASE_LOWER = "lower";
    public static final String CASE_UPPER = "upper";
    public static final String CASE_KEEP = "keep";

    public static final String HEDGE_CONSERVATIVE = "conservative";
    public static final String HEDGE_AGGRESSIVE = "aggressive";

    public static final String ENGINE_AUTO = "auto";
    public static final String ENGINE_SHOBDO_BANGLA = "shobdo_bangla";
    public static final String ENGINE_PARAKEET_TDT = "parakeet_tdt_v2";
    public static final String ENGINE_SENSEVOICE = "sensevoice_multi";
    public static final String ENGINE_WHISPER_TINY = "whisper_tiny";
    public static final String ENGINE_WHISPER_BASE = "whisper_base";

    public static final String PREF_KEY_STYLE = "hex_style";
    public static final String PREF_KEY_LANGUAGE = "hex_language";
    public static final String PREF_KEY_RECENT_LANGUAGES = "hex_recent_languages";
    public static final String PREF_KEY_ENGINE = "hex_engine";
    public static final String PREF_KEY_REMOVE_FILLERS = "hex_remove_fillers";
    public static final String PREF_KEY_HEDGE_MODE = "hex_hedge_mode";
    public static final String PREF_KEY_SMART_LISTS = "hex_smart_lists";
    public static final String PREF_KEY_SPOKEN_NUMBERS = "hex_spoken_numbers";
    public static final String PREF_KEY_PUNCTUATION_COMMANDS = "hex_punctuation_commands";
    public static final String PREF_KEY_VOICE_EDIT_COMMANDS = "hex_voice_edit_commands";
    public static final String PREF_KEY_SENTENCE_ENDS = "hex_sentence_ends";
    public static final String PREF_KEY_LETTER_CASE = "hex_letter_case";
    public static final String PREF_KEY_FRENCH_SPACING = "hex_french_spacing";
    public static final String PREF_KEY_SIGNATURE = "hex_signature";
    public static final String PREF_KEY_VAD_STREAMING = "hex_vad_streaming";
    public static final String PREF_KEY_VAD_PAUSE_MS = "hex_vad_pause_ms";
    public static final String PREF_KEY_SILENCE_AUTO_STOP_MS = "hex_silence_auto_stop_ms";
    public static final String PREF_KEY_VOICE_ONLY_BAR = "hex_voice_only_bar";
    public static final String PREF_KEY_SOUNDS_ENABLED = "hex_sounds_enabled";
    public static final String PREF_KEY_LEARN_FROM_FIXES = "hex_learn_from_fixes";

    public static final String PREF_KEY_DIAG_CAPTURE_MS = "hex_diag_capture_ms";
    public static final String PREF_KEY_DIAG_ASR_MS = "hex_diag_asr_ms";
    public static final String PREF_KEY_DIAG_POST_MS = "hex_diag_post_ms";
    public static final String PREF_KEY_DIAG_RTF = "hex_diag_rtf";
    public static final String PREF_KEY_DIAG_ENGINE = "hex_diag_engine";
    public static final String PREF_KEY_DIAG_PREVIEW = "hex_diag_preview";
    public static final String PREF_KEY_DIAG_TIMESTAMP_MS = "hex_diag_ts_ms";

    public static final int DEFAULT_VAD_PAUSE_MS = 400;
    public static final int MIN_VAD_PAUSE_MS = 200;
    public static final int MAX_VAD_PAUSE_MS = 1500;
    public static final int DEFAULT_SILENCE_AUTO_STOP_MS = 2500;
    public static final int MAX_SILENCE_AUTO_STOP_MS = 10000;
    private static final int MAX_RECENT_LANGUAGES = 8;

    public static final class Snapshot {
        public final String style;
        public final String language;
        public final List<String> recentLanguages;
        public final String engine;
        public final boolean removeFillers;
        public final String hedgeMode;
        public final boolean smartLists;
        public final boolean spokenNumbers;
        public final boolean punctuationCommands;
        public final boolean voiceEditCommands;
        public final boolean sentenceEnds;
        public final String letterCase;
        public final boolean frenchSpacing;
        public final String signature;
        public final boolean vadStreaming;
        public final int vadPauseMs;
        public final int silenceAutoStopMs;
        public final boolean voiceOnlyBar;
        public final boolean soundsEnabled;
        public final boolean learnFromFixes;

        public Snapshot(
                String style, String language, List<String> recentLanguages, String engine,
                boolean removeFillers, String hedgeMode, boolean smartLists, boolean spokenNumbers,
                boolean punctuationCommands, boolean voiceEditCommands, boolean sentenceEnds,
                String letterCase, boolean frenchSpacing, String signature, boolean vadStreaming,
                int vadPauseMs, int silenceAutoStopMs, boolean voiceOnlyBar, boolean soundsEnabled,
                boolean learnFromFixes) {
            this.style = style;
            this.language = language;
            this.recentLanguages = recentLanguages == null
                    ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(recentLanguages));
            this.engine = engine;
            this.removeFillers = removeFillers;
            this.hedgeMode = hedgeMode;
            this.smartLists = smartLists;
            this.spokenNumbers = spokenNumbers;
            this.punctuationCommands = punctuationCommands;
            this.voiceEditCommands = voiceEditCommands;
            this.sentenceEnds = sentenceEnds;
            this.letterCase = letterCase;
            this.frenchSpacing = frenchSpacing;
            this.signature = signature == null ? "" : signature;
            this.vadStreaming = vadStreaming;
            this.vadPauseMs = vadPauseMs;
            this.silenceAutoStopMs = silenceAutoStopMs;
            this.voiceOnlyBar = voiceOnlyBar;
            this.soundsEnabled = soundsEnabled;
            this.learnFromFixes = learnFromFixes;
        }

        public static Snapshot defaults() {
            return new Snapshot(
                    STYLE_POLISHED, "bn", List.of("bn", "en", "auto"), ENGINE_AUTO,
                    true, HEDGE_CONSERVATIVE, true, true, true, true, true,
                    CASE_SENTENCE, false, "", true, DEFAULT_VAD_PAUSE_MS,
                    DEFAULT_SILENCE_AUTO_STOP_MS, false, true, true);
        }
    }

    public static final class DiagnosticsSnapshot {
        public final long captureMs;
        public final long asrMs;
        public final long postMs;
        public final float rtf;
        public final String engineUsed;
        public final String preview;
        public final long timestampMs;

        public DiagnosticsSnapshot(long captureMs, long asrMs, long postMs, float rtf,
                String engineUsed, String preview, long timestampMs) {
            this.captureMs = captureMs;
            this.asrMs = asrMs;
            this.postMs = postMs;
            this.rtf = rtf;
            this.engineUsed = engineUsed == null ? "" : engineUsed;
            this.preview = preview == null ? "" : preview;
            this.timestampMs = timestampMs;
        }

        public boolean hasData() {
            return timestampMs > 0L && (captureMs > 0L || asrMs > 0L || !engineUsed.isEmpty());
        }
    }

    private HexOfflineSettings() {}

    static SharedPreferences preferencesOrNull(Context ctx) {
        if (ctx == null) return null;
        try {
            Context app = ctx.getApplicationContext();
            Context base = app != null ? app : ctx;
            UserManager um = base.getSystemService(UserManager.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && um != null && !um.isUserUnlocked()) {
                Context de = base.createDeviceProtectedStorageContext();
                return (de != null ? de : base).getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
            }
            return base.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
        } catch (Throwable err) {
            return null;
        }
    }

    public static Snapshot snapshot(Context ctx) {
        SharedPreferences p = preferencesOrNull(ctx);
        if (p == null) return Snapshot.defaults();
        return new Snapshot(
                normalizeStyle(p.getString(PREF_KEY_STYLE, STYLE_POLISHED)),
                normalizeLanguage(p.getString(PREF_KEY_LANGUAGE, "bn")),
                parseRecentLanguages(p.getString(PREF_KEY_RECENT_LANGUAGES, "bn,en,auto")),
                normalizeEngine(p.getString(PREF_KEY_ENGINE, ENGINE_AUTO)),
                p.getBoolean(PREF_KEY_REMOVE_FILLERS, true),
                HEDGE_AGGRESSIVE.equals(p.getString(PREF_KEY_HEDGE_MODE, HEDGE_CONSERVATIVE))
                        ? HEDGE_AGGRESSIVE : HEDGE_CONSERVATIVE,
                p.getBoolean(PREF_KEY_SMART_LISTS, true),
                p.getBoolean(PREF_KEY_SPOKEN_NUMBERS, true),
                p.getBoolean(PREF_KEY_PUNCTUATION_COMMANDS, true),
                p.getBoolean(PREF_KEY_VOICE_EDIT_COMMANDS, true),
                p.getBoolean(PREF_KEY_SENTENCE_ENDS, true),
                normalizeCase(p.getString(PREF_KEY_LETTER_CASE, CASE_SENTENCE)),
                p.getBoolean(PREF_KEY_FRENCH_SPACING, false),
                safeTrimmed(p.getString(PREF_KEY_SIGNATURE, ""), 160),
                p.getBoolean(PREF_KEY_VAD_STREAMING, true),
                clampInt(p.getInt(PREF_KEY_VAD_PAUSE_MS, DEFAULT_VAD_PAUSE_MS), MIN_VAD_PAUSE_MS, MAX_VAD_PAUSE_MS),
                clampInt(p.getInt(PREF_KEY_SILENCE_AUTO_STOP_MS, DEFAULT_SILENCE_AUTO_STOP_MS), 0, MAX_SILENCE_AUTO_STOP_MS),
                p.getBoolean(PREF_KEY_VOICE_ONLY_BAR, false),
                p.getBoolean(PREF_KEY_SOUNDS_ENABLED, true),
                p.getBoolean(PREF_KEY_LEARN_FROM_FIXES, true));
    }

    public static String readStyle(Context ctx) { return snapshot(ctx).style; }
    public static boolean writeStyle(Context ctx, String style) {
        return putString(ctx, PREF_KEY_STYLE, normalizeStyle(style));
    }

    public static String readLanguage(Context ctx) { return snapshot(ctx).language; }
    public static boolean writeLanguage(Context ctx, String langCode) {
        SharedPreferences p = preferencesOrNull(ctx);
        if (p == null) return false;
        String norm = normalizeLanguage(langCode);
        List<String> recent = new ArrayList<>(parseRecentLanguages(p.getString(PREF_KEY_RECENT_LANGUAGES, "bn,en,auto")));
        recent.remove(norm);
        recent.add(0, norm);
        if (recent.size() > MAX_RECENT_LANGUAGES) recent = recent.subList(0, MAX_RECENT_LANGUAGES);
        return p.edit()
                .putString(PREF_KEY_LANGUAGE, norm)
                .putString(PREF_KEY_RECENT_LANGUAGES, String.join(",", recent))
                .commit();
    }

    public static String readEngine(Context ctx) { return snapshot(ctx).engine; }
    public static boolean writeEngine(Context ctx, String engine) {
        return putString(ctx, PREF_KEY_ENGINE, normalizeEngine(engine));
    }

    public static boolean writeBoolean(Context ctx, String key, boolean value) {
        SharedPreferences p = preferencesOrNull(ctx);
        return p != null && p.edit().putBoolean(key, value).commit();
    }

    public static boolean writeInt(Context ctx, String key, int value) {
        SharedPreferences p = preferencesOrNull(ctx);
        return p != null && p.edit().putInt(key, value).commit();
    }

    public static boolean writeString(Context ctx, String key, String value) {
        return putString(ctx, key, value == null ? "" : value);
    }

    public static void recordLastSessionMetrics(
            Context ctx, long captureMs, long asrMs, long postMs, double rtf, String engineUsed, String preview) {
        SharedPreferences p = preferencesOrNull(ctx);
        if (p == null) return;
        String clipped = safeTrimmed(preview, 80);
        p.edit()
                .putLong(PREF_KEY_DIAG_CAPTURE_MS, Math.max(0L, captureMs))
                .putLong(PREF_KEY_DIAG_ASR_MS, Math.max(0L, asrMs))
                .putLong(PREF_KEY_DIAG_POST_MS, Math.max(0L, postMs))
                .putFloat(PREF_KEY_DIAG_RTF, (float) Math.max(0.0, rtf))
                .putString(PREF_KEY_DIAG_ENGINE, safeTrimmed(engineUsed, 48))
                .putString(PREF_KEY_DIAG_PREVIEW, clipped)
                .putLong(PREF_KEY_DIAG_TIMESTAMP_MS, System.currentTimeMillis())
                .apply();
    }

    public static DiagnosticsSnapshot readDiagnostics(Context ctx) {
        SharedPreferences p = preferencesOrNull(ctx);
        if (p == null) return new DiagnosticsSnapshot(0L, 0L, 0L, 0f, "", "", 0L);
        return new DiagnosticsSnapshot(
                p.getLong(PREF_KEY_DIAG_CAPTURE_MS, 0L),
                p.getLong(PREF_KEY_DIAG_ASR_MS, 0L),
                p.getLong(PREF_KEY_DIAG_POST_MS, 0L),
                p.getFloat(PREF_KEY_DIAG_RTF, 0f),
                p.getString(PREF_KEY_DIAG_ENGINE, ""),
                p.getString(PREF_KEY_DIAG_PREVIEW, ""),
                p.getLong(PREF_KEY_DIAG_TIMESTAMP_MS, 0L));
    }

    public static String displayStyleName(String style) {
        return switch (normalizeStyle(style)) {
            case STYLE_CASUAL -> "Casual";
            case STYLE_FORMAL -> "Formal (আপনি)";
            case STYLE_NOTES -> "Notes";
            case STYLE_VERBATIM -> "Verbatim";
            default -> "Polished";
        };
    }

    public static String displayEngineName(String engine) {
        return switch (normalizeEngine(engine)) {
            case ENGINE_SHOBDO_BANGLA -> "Shobdo Ear FC22 (Bangla + Banglish)";
            case ENGINE_WHISPER_TINY -> "Whisper Tiny (English & 99 langs)";
            default -> "Auto (Shobdo Bangla + Whisper)";
        };
    }

    public static String normalizeStyle(String raw) {
        if (raw == null) return STYLE_POLISHED;
        return switch (raw.trim().toLowerCase(Locale.US)) {
            case STYLE_CASUAL -> STYLE_CASUAL;
            case STYLE_FORMAL -> STYLE_FORMAL;
            case STYLE_NOTES -> STYLE_NOTES;
            case STYLE_VERBATIM -> STYLE_VERBATIM;
            default -> STYLE_POLISHED;
        };
    }

    public static String normalizeCase(String raw) {
        if (raw == null) return CASE_SENTENCE;
        return switch (raw.trim().toLowerCase(Locale.US)) {
            case CASE_LOWER -> CASE_LOWER;
            case CASE_UPPER -> CASE_UPPER;
            case CASE_KEEP -> CASE_KEEP;
            default -> CASE_SENTENCE;
        };
    }

    public static String normalizeEngine(String raw) {
        if (raw == null) return ENGINE_AUTO;
        return switch (raw.trim().toLowerCase(Locale.US)) {
            case ENGINE_SHOBDO_BANGLA -> ENGINE_SHOBDO_BANGLA;
            case ENGINE_WHISPER_TINY, ENGINE_WHISPER_BASE -> ENGINE_WHISPER_TINY;
            default -> ENGINE_AUTO;
        };
    }

    public static String normalizeLanguage(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "bn";
        String clean = raw.trim().toLowerCase(Locale.US);
        return clean.length() > 12 ? clean.substring(0, 12) : clean;
    }

    static List<String> parseRecentLanguages(String csv) {
        if (csv == null || csv.trim().isEmpty()) return List.of("bn", "en", "auto");
        ArrayList<String> out = new ArrayList<>();
        for (String token : csv.split(",")) {
            String t = token.trim().toLowerCase(Locale.US);
            if (!t.isEmpty() && !out.contains(t)) {
                out.add(t);
                if (out.size() >= MAX_RECENT_LANGUAGES) break;
            }
        }
        return out.isEmpty() ? List.of("bn", "en", "auto") : out;
    }

    private static boolean putString(Context ctx, String key, String value) {
        SharedPreferences p = preferencesOrNull(ctx);
        return p != null && p.edit().putString(key, value).commit();
    }

    private static int clampInt(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    private static String safeTrimmed(String raw, int maxLen) {
        if (raw == null) return "";
        String t = raw.trim();
        return t.length() > maxLen ? t.substring(0, maxLen) : t;
    }
}
