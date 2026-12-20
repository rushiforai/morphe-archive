/*
 * Privacy-first settings for on-device Bangla AI features (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.*;
import java.text.Normalizer;
import java.util.*;
import java.util.regex.Pattern;

/** Settings and defaults for on-device Bangla AI features (all opt-in / false by default). */
public final class RamblerBanglaAiSettings {
    public static final String PREF_KEY_REWRITE_ENABLED = "pref_rambler_bangla_ai_rewrite_enabled";
    public static final String PREF_KEY_SMART_REPLIES_ENABLED = "pref_rambler_bangla_ai_smart_replies_enabled";
    public static final String PREF_KEY_CONTEXT_SUGGESTIONS_ENABLED = "pref_rambler_bangla_ai_context_suggestions_enabled";
    public static final String PREF_KEY_STYLE_LEARNING_ENABLED = "pref_rambler_bangla_ai_style_learning_enabled";
    public static final String PREF_KEY_SHOW_TOOLBAR_BUTTON = "pref_rambler_bangla_ai_show_toolbar_button";
    public static final String PREF_KEY_CLIPBOARD_REPLY_CONTEXT_ENABLED = "pref_rambler_bangla_ai_clipboard_reply_context_enabled";
    public static final String PREF_KEY_PRIORITIZE_CONTEXT_CHIPS = "pref_rambler_bangla_ai_prioritize_context_chips";
    public static final String PREF_KEY_PREFERRED_REWRITE_MODE = "pref_rambler_bangla_ai_preferred_rewrite_mode";
    public static final String PREF_KEY_NEURAL_LLM_ENABLED = "pref_rambler_bangla_ai_neural_llm_enabled";
    public static final String PREF_KEY_LLM_PACK_ID = "pref_rambler_bangla_ai_llm_pack_id";
    public static final String PREF_KEY_NOTIFICATION_CONTEXT_ENABLED = "pref_rambler_bangla_ai_notif_context_enabled";
    public static final String PREF_KEY_SCREEN_CONTEXT_ENABLED = "pref_rambler_bangla_ai_screen_context_enabled";

    public static final boolean DEFAULT_REWRITE_ENABLED = false, DEFAULT_SMART_REPLIES_ENABLED = false,
            DEFAULT_CONTEXT_SUGGESTIONS_ENABLED = false, DEFAULT_STYLE_LEARNING_ENABLED = false,
            DEFAULT_SHOW_TOOLBAR_BUTTON = true, DEFAULT_CLIPBOARD_REPLY_CONTEXT_ENABLED = false,
            DEFAULT_PRIORITIZE_CONTEXT_CHIPS = false, DEFAULT_NEURAL_LLM_ENABLED = false,
            DEFAULT_NOTIFICATION_CONTEXT_ENABLED = false, DEFAULT_SCREEN_CONTEXT_ENABLED = false;
    public static final String DEFAULT_PREFERRED_REWRITE_MODE = RamblerBanglaRewriteEngine.MODE_PROOFREAD;
    public static final String DEFAULT_LLM_PACK_ID = RamblerOfflineModelCatalog.PACK_LLM_QWEN3_06B;

    static final Pattern EMAIL_PATTERN = Pattern.compile("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");
    static final Pattern URL_SCHEME_PATTERN = Pattern.compile("(?i)(?:https?://|ftp://|www\\.|[a-z0-9\\-]+://)");
    static final Pattern SECRET_TOKEN_PATTERN = Pattern.compile(
            "(?i)(?:bearer\\s+[a-z0-9._\\-]{8,}|ghp_[a-z0-9]{10,}|aiza[0-9a-z_\\-]{10,}|sk-[a-z0-9_\\-]{10,}|"
                    + "xox[baprs]-[a-z0-9\\-]{8,}|eyj[a-z0-9_\\-]{10,}|(?:token|api_?key|secret|auth)\\s*=\\s*[^\\s]{4,}|[a-z0-9+/=_-]{28,})");

    /** Immutable snapshot of on-device Bangla AI toggles and preferences. */
    public static final class Snapshot {
        public final boolean rewriteEnabled, smartRepliesEnabled, contextSuggestionsEnabled, styleLearningEnabled;
        public final boolean showToolbarButton, clipboardReplyContextEnabled, prioritizeContextChips;
        public final String preferredRewriteMode;
        public final boolean neuralLlmEnabled, notificationContextEnabled, screenContextEnabled;
        public final String preferredLlmPackId;

        public Snapshot(boolean rewriteEnabled, boolean smartRepliesEnabled, boolean contextSuggestionsEnabled,
                boolean styleLearningEnabled, boolean showToolbarButton, boolean clipboardReplyContextEnabled,
                boolean prioritizeContextChips, String preferredRewriteMode) {
            this(rewriteEnabled, smartRepliesEnabled, contextSuggestionsEnabled, styleLearningEnabled,
                    showToolbarButton, clipboardReplyContextEnabled, prioritizeContextChips, preferredRewriteMode,
                    DEFAULT_NEURAL_LLM_ENABLED, DEFAULT_LLM_PACK_ID,
                    DEFAULT_NOTIFICATION_CONTEXT_ENABLED, DEFAULT_SCREEN_CONTEXT_ENABLED);
        }
        public Snapshot(boolean rewriteEnabled, boolean smartRepliesEnabled, boolean contextSuggestionsEnabled,
                boolean styleLearningEnabled, boolean showToolbarButton, boolean clipboardReplyContextEnabled,
                boolean prioritizeContextChips, String preferredRewriteMode,
                boolean neuralLlmEnabled, String preferredLlmPackId,
                boolean notificationContextEnabled, boolean screenContextEnabled) {
            this.rewriteEnabled = rewriteEnabled; this.smartRepliesEnabled = smartRepliesEnabled;
            this.contextSuggestionsEnabled = contextSuggestionsEnabled; this.styleLearningEnabled = styleLearningEnabled;
            this.showToolbarButton = showToolbarButton; this.clipboardReplyContextEnabled = clipboardReplyContextEnabled;
            this.prioritizeContextChips = prioritizeContextChips;
            this.preferredRewriteMode = normalizeRewriteMode(preferredRewriteMode);
            this.neuralLlmEnabled = neuralLlmEnabled;
            this.preferredLlmPackId = normalizeLlmPackId(preferredLlmPackId);
            this.notificationContextEnabled = notificationContextEnabled;
            this.screenContextEnabled = screenContextEnabled;
        }
        public boolean anyEnabled() {
            return rewriteEnabled || smartRepliesEnabled || contextSuggestionsEnabled || styleLearningEnabled || neuralLlmEnabled;
        }
        public static Snapshot defaults() {
            return new Snapshot(DEFAULT_REWRITE_ENABLED, DEFAULT_SMART_REPLIES_ENABLED, DEFAULT_CONTEXT_SUGGESTIONS_ENABLED,
                    DEFAULT_STYLE_LEARNING_ENABLED, DEFAULT_SHOW_TOOLBAR_BUTTON, DEFAULT_CLIPBOARD_REPLY_CONTEXT_ENABLED,
                    DEFAULT_PRIORITIZE_CONTEXT_CHIPS, DEFAULT_PREFERRED_REWRITE_MODE,
                    DEFAULT_NEURAL_LLM_ENABLED, DEFAULT_LLM_PACK_ID,
                    DEFAULT_NOTIFICATION_CONTEXT_ENABLED, DEFAULT_SCREEN_CONTEXT_ENABLED);
        }
    }

    private RamblerBanglaAiSettings() {}

    public static Snapshot snapshot(Context ctx) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (p == null) return Snapshot.defaults();
        return new Snapshot(rb(p, PREF_KEY_REWRITE_ENABLED, DEFAULT_REWRITE_ENABLED),
                rb(p, PREF_KEY_SMART_REPLIES_ENABLED, DEFAULT_SMART_REPLIES_ENABLED),
                rb(p, PREF_KEY_CONTEXT_SUGGESTIONS_ENABLED, DEFAULT_CONTEXT_SUGGESTIONS_ENABLED),
                rb(p, PREF_KEY_STYLE_LEARNING_ENABLED, DEFAULT_STYLE_LEARNING_ENABLED),
                rb(p, PREF_KEY_SHOW_TOOLBAR_BUTTON, DEFAULT_SHOW_TOOLBAR_BUTTON),
                rb(p, PREF_KEY_CLIPBOARD_REPLY_CONTEXT_ENABLED, DEFAULT_CLIPBOARD_REPLY_CONTEXT_ENABLED),
                rb(p, PREF_KEY_PRIORITIZE_CONTEXT_CHIPS, DEFAULT_PRIORITIZE_CONTEXT_CHIPS),
                normalizeRewriteMode(rs(p, PREF_KEY_PREFERRED_REWRITE_MODE, DEFAULT_PREFERRED_REWRITE_MODE)),
                rb(p, PREF_KEY_NEURAL_LLM_ENABLED, DEFAULT_NEURAL_LLM_ENABLED),
                normalizeLlmPackId(rs(p, PREF_KEY_LLM_PACK_ID, DEFAULT_LLM_PACK_ID)),
                rb(p, PREF_KEY_NOTIFICATION_CONTEXT_ENABLED, DEFAULT_NOTIFICATION_CONTEXT_ENABLED),
                rb(p, PREF_KEY_SCREEN_CONTEXT_ENABLED, DEFAULT_SCREEN_CONTEXT_ENABLED));
    }

    public static boolean readRewriteEnabled(Context ctx) { return rb(ctx, PREF_KEY_REWRITE_ENABLED, DEFAULT_REWRITE_ENABLED); }
    public static boolean writeRewriteEnabled(Context ctx, boolean v) { return wb(ctx, PREF_KEY_REWRITE_ENABLED, v); }
    public static boolean readSmartRepliesEnabled(Context ctx) { return rb(ctx, PREF_KEY_SMART_REPLIES_ENABLED, DEFAULT_SMART_REPLIES_ENABLED); }
    public static boolean writeSmartRepliesEnabled(Context ctx, boolean v) { return wb(ctx, PREF_KEY_SMART_REPLIES_ENABLED, v); }
    public static boolean readContextSuggestionsEnabled(Context ctx) { return rb(ctx, PREF_KEY_CONTEXT_SUGGESTIONS_ENABLED, DEFAULT_CONTEXT_SUGGESTIONS_ENABLED); }
    public static boolean writeContextSuggestionsEnabled(Context ctx, boolean v) { return wb(ctx, PREF_KEY_CONTEXT_SUGGESTIONS_ENABLED, v); }
    public static boolean readStyleLearningEnabled(Context ctx) { return rb(ctx, PREF_KEY_STYLE_LEARNING_ENABLED, DEFAULT_STYLE_LEARNING_ENABLED); }
    public static boolean writeStyleLearningEnabled(Context ctx, boolean v) { return wb(ctx, PREF_KEY_STYLE_LEARNING_ENABLED, v); }
    public static boolean readShowToolbarButton(Context ctx) { return rb(ctx, PREF_KEY_SHOW_TOOLBAR_BUTTON, DEFAULT_SHOW_TOOLBAR_BUTTON); }
    public static boolean writeShowToolbarButton(Context ctx, boolean v) { return wb(ctx, PREF_KEY_SHOW_TOOLBAR_BUTTON, v); }
    public static boolean readClipboardReplyContextEnabled(Context ctx) { return rb(ctx, PREF_KEY_CLIPBOARD_REPLY_CONTEXT_ENABLED, DEFAULT_CLIPBOARD_REPLY_CONTEXT_ENABLED); }
    public static boolean writeClipboardReplyContextEnabled(Context ctx, boolean v) { return wb(ctx, PREF_KEY_CLIPBOARD_REPLY_CONTEXT_ENABLED, v); }
    public static boolean readPrioritizeContextChips(Context ctx) { return rb(ctx, PREF_KEY_PRIORITIZE_CONTEXT_CHIPS, DEFAULT_PRIORITIZE_CONTEXT_CHIPS); }
    public static boolean writePrioritizeContextChips(Context ctx, boolean v) { return wb(ctx, PREF_KEY_PRIORITIZE_CONTEXT_CHIPS, v); }
    public static boolean readNeuralLlmEnabled(Context ctx) { return rb(ctx, PREF_KEY_NEURAL_LLM_ENABLED, DEFAULT_NEURAL_LLM_ENABLED); }
    public static boolean writeNeuralLlmEnabled(Context ctx, boolean v) { return wb(ctx, PREF_KEY_NEURAL_LLM_ENABLED, v); }
    public static boolean readNotificationContextEnabled(Context ctx) { return rb(ctx, PREF_KEY_NOTIFICATION_CONTEXT_ENABLED, DEFAULT_NOTIFICATION_CONTEXT_ENABLED); }
    public static boolean writeNotificationContextEnabled(Context ctx, boolean v) { return wb(ctx, PREF_KEY_NOTIFICATION_CONTEXT_ENABLED, v); }
    public static boolean readScreenContextEnabled(Context ctx) { return rb(ctx, PREF_KEY_SCREEN_CONTEXT_ENABLED, DEFAULT_SCREEN_CONTEXT_ENABLED); }
    public static boolean writeScreenContextEnabled(Context ctx, boolean v) { return wb(ctx, PREF_KEY_SCREEN_CONTEXT_ENABLED, v); }

    public static String readPreferredLlmPackId(Context ctx) {
        return normalizeLlmPackId(rs(RamblerEnhancementsSettings.preferencesOrNull(ctx), PREF_KEY_LLM_PACK_ID, DEFAULT_LLM_PACK_ID));
    }
    public static boolean writePreferredLlmPackId(Context ctx, String packId) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        try { return p.edit().putString(PREF_KEY_LLM_PACK_ID, normalizeLlmPackId(packId)).commit(); }
        catch (Throwable ignored) { return false; }
    }
    public static String normalizeLlmPackId(String packId) {
        if (packId != null) {
            String trimmed = packId.trim();
            if (RamblerOfflineModelCatalog.PACK_LLM_QWEN3_17B.equals(trimmed)
                    || "bangla-llm-qwen25-1.5b-q4km".equals(trimmed)) {
                return RamblerOfflineModelCatalog.PACK_LLM_QWEN3_17B;
            }
        }
        return DEFAULT_LLM_PACK_ID;
    }

    public static String readPreferredRewriteMode(Context ctx) {
        return normalizeRewriteMode(rs(RamblerEnhancementsSettings.preferencesOrNull(ctx), PREF_KEY_PREFERRED_REWRITE_MODE, DEFAULT_PREFERRED_REWRITE_MODE));
    }
    public static boolean writePreferredRewriteMode(Context ctx, String mode) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (p == null) return false;
        try { return p.edit().putString(PREF_KEY_PREFERRED_REWRITE_MODE, normalizeRewriteMode(mode)).commit(); }
        catch (Throwable ignored) { return false; }
    }

    public static String normalizeRewriteMode(String mode) {
        if (mode == null) return DEFAULT_PREFERRED_REWRITE_MODE;
        return switch (mode.trim().toLowerCase(Locale.US)) {
            case RamblerBanglaRewriteEngine.MODE_FORMAL, "polite", "apni" -> RamblerBanglaRewriteEngine.MODE_FORMAL;
            case RamblerBanglaRewriteEngine.MODE_CASUAL, "tumi", "informal" -> RamblerBanglaRewriteEngine.MODE_CASUAL;
            case RamblerBanglaRewriteEngine.MODE_SHORTER, "short", "concise" -> RamblerBanglaRewriteEngine.MODE_SHORTER;
            case RamblerBanglaRewriteEngine.MODE_SUMMARIZE, "summary", "bullets" -> RamblerBanglaRewriteEngine.MODE_SUMMARIZE;
            case RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY, "draft", "reply" -> RamblerBanglaRewriteEngine.MODE_DRAFT_REPLY;
            default -> DEFAULT_PREFERRED_REWRITE_MODE;
        };
    }

    private static boolean rb(Context c, String k, boolean d) { return rb(RamblerEnhancementsSettings.preferencesOrNull(c), k, d); }
    private static boolean rb(SharedPreferences p, String k, boolean d) { Boolean v = RamblerEnhancementsSettings.readBooleanOrNull(p, k); return v != null ? v : d; }
    private static String rs(SharedPreferences p, String k, String d) {
        if (p == null || k == null) return d;
        try { if (!p.contains(k)) return d; String v = p.getString(k, d); return v == null ? d : v; } catch (Throwable ignored) { return d; }
    }
    private static boolean wb(Context c, String k, boolean v) {
        SharedPreferences p = RamblerEnhancementsSettings.preferencesOrNull(c);
        if (p == null) return false;
        try { return p.edit().putBoolean(k, v).commit(); } catch (Throwable ignored) { return false; }
    }

    static Set<String> wordSet(String packed) { return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(packed.split(" ")))); }
    static Map<String, String> kvMap(String packed) {
        String[] pairs = packed.split("\\|");
        HashMap<String, String> m = new HashMap<>(pairs.length * 2);
        for (String pair : pairs) { int eq = pair.indexOf('='); if (eq > 0) m.put(pair.substring(0, eq), pair.substring(eq + 1)); }
        return Collections.unmodifiableMap(m);
    }
    static String normalizeNfcTrimmed(String raw) {
        if (raw == null) return "";
        String t = raw.trim();
        return t.isEmpty() ? "" : Normalizer.normalize(t, Normalizer.Form.NFC);
    }
    static boolean isEmbeddedDot(String text, int dotIdx) {
        int prev = dotIdx - 1, next = dotIdx + 1;
        if (prev < 0 || next >= text.length()) return false;
        char cp = text.charAt(prev), cn = text.charAt(next);
        return (Character.isDigit(cp) && Character.isDigit(cn)) || (isAsciiAlnum(cp) && isAsciiAlnum(cn));
    }
    static boolean isAsciiAlnum(char c) { return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9'); }
    static String stripOuterPunct(String s, boolean includeDashes) {
        int start = 0, end = s.length();
        while (start < end && isTrimPunct(s.charAt(start), includeDashes)) start++;
        while (end > start && isTrimPunct(s.charAt(end - 1), includeDashes)) end--;
        return start >= end ? "" : s.substring(start, end);
    }
    static boolean isTrimPunct(char c, boolean includeDashes) {
        return "\"'()[]{},;:.?!\u0964\u0965\u201c\u201d\u2018\u2019\u2026".indexOf(c) >= 0
                || (includeDashes && (c == '-' || c == '\u2013' || c == '\u2014'));
    }
}
