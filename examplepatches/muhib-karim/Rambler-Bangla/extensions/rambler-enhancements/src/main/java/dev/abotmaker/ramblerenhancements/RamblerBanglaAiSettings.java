/*
 * Privacy-first settings for on-device Bangla AI features (Issue #191).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/**
 * Settings and defaults for on-device Bangla AI features (Rewrite, Smart Replies, Context
 * Suggestions, and CE-only Writing Style Learning). All AI features and sensitive-context
 * helpers default to {@code false} until explicitly enabled by the user.
 */
public final class RamblerBanglaAiSettings {
    public static final String PREF_KEY_REWRITE_ENABLED =
            "pref_rambler_bangla_ai_rewrite_enabled";
    public static final String PREF_KEY_SMART_REPLIES_ENABLED =
            "pref_rambler_bangla_ai_smart_replies_enabled";
    public static final String PREF_KEY_CONTEXT_SUGGESTIONS_ENABLED =
            "pref_rambler_bangla_ai_context_suggestions_enabled";
    public static final String PREF_KEY_STYLE_LEARNING_ENABLED =
            "pref_rambler_bangla_ai_style_learning_enabled";
    public static final String PREF_KEY_SHOW_TOOLBAR_BUTTON =
            "pref_rambler_bangla_ai_show_toolbar_button";
    public static final String PREF_KEY_CLIPBOARD_REPLY_CONTEXT_ENABLED =
            "pref_rambler_bangla_ai_clipboard_reply_context_enabled";
    public static final String PREF_KEY_PRIORITIZE_CONTEXT_CHIPS =
            "pref_rambler_bangla_ai_prioritize_context_chips";
    public static final String PREF_KEY_PREFERRED_REWRITE_MODE =
            "pref_rambler_bangla_ai_preferred_rewrite_mode";

    public static final boolean DEFAULT_REWRITE_ENABLED = false;
    public static final boolean DEFAULT_SMART_REPLIES_ENABLED = false;
    public static final boolean DEFAULT_CONTEXT_SUGGESTIONS_ENABLED = false;
    public static final boolean DEFAULT_STYLE_LEARNING_ENABLED = false;
    public static final boolean DEFAULT_SHOW_TOOLBAR_BUTTON = true;
    public static final boolean DEFAULT_CLIPBOARD_REPLY_CONTEXT_ENABLED = false;
    public static final boolean DEFAULT_PRIORITIZE_CONTEXT_CHIPS = false;
    public static final String DEFAULT_PREFERRED_REWRITE_MODE =
            RamblerBanglaRewriteEngine.MODE_PROOFREAD;

    /** Immutable snapshot of on-device Bangla AI toggles and preferences. */
    public static final class Snapshot {
        public final boolean rewriteEnabled;
        public final boolean smartRepliesEnabled;
        public final boolean contextSuggestionsEnabled;
        public final boolean styleLearningEnabled;
        public final boolean showToolbarButton;
        public final boolean clipboardReplyContextEnabled;
        public final boolean prioritizeContextChips;
        public final String preferredRewriteMode;

        public Snapshot(
                boolean rewriteEnabled,
                boolean smartRepliesEnabled,
                boolean contextSuggestionsEnabled,
                boolean styleLearningEnabled,
                boolean showToolbarButton,
                boolean clipboardReplyContextEnabled,
                boolean prioritizeContextChips,
                String preferredRewriteMode) {
            this.rewriteEnabled = rewriteEnabled;
            this.smartRepliesEnabled = smartRepliesEnabled;
            this.contextSuggestionsEnabled = contextSuggestionsEnabled;
            this.styleLearningEnabled = styleLearningEnabled;
            this.showToolbarButton = showToolbarButton;
            this.clipboardReplyContextEnabled = clipboardReplyContextEnabled;
            this.prioritizeContextChips = prioritizeContextChips;
            this.preferredRewriteMode = normalizeRewriteMode(preferredRewriteMode);
        }

        public boolean anyEnabled() {
            return rewriteEnabled
                    || smartRepliesEnabled
                    || contextSuggestionsEnabled
                    || styleLearningEnabled;
        }

        public static Snapshot defaults() {
            return new Snapshot(
                    DEFAULT_REWRITE_ENABLED,
                    DEFAULT_SMART_REPLIES_ENABLED,
                    DEFAULT_CONTEXT_SUGGESTIONS_ENABLED,
                    DEFAULT_STYLE_LEARNING_ENABLED,
                    DEFAULT_SHOW_TOOLBAR_BUTTON,
                    DEFAULT_CLIPBOARD_REPLY_CONTEXT_ENABLED,
                    DEFAULT_PRIORITIZE_CONTEXT_CHIPS,
                    DEFAULT_PREFERRED_REWRITE_MODE);
        }
    }

    private RamblerBanglaAiSettings() {}

    public static Snapshot snapshot(Context ctx) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (prefs == null) return Snapshot.defaults();
        return new Snapshot(
                readBoolean(prefs, PREF_KEY_REWRITE_ENABLED, DEFAULT_REWRITE_ENABLED),
                readBoolean(prefs, PREF_KEY_SMART_REPLIES_ENABLED, DEFAULT_SMART_REPLIES_ENABLED),
                readBoolean(prefs, PREF_KEY_CONTEXT_SUGGESTIONS_ENABLED, DEFAULT_CONTEXT_SUGGESTIONS_ENABLED),
                readBoolean(prefs, PREF_KEY_STYLE_LEARNING_ENABLED, DEFAULT_STYLE_LEARNING_ENABLED),
                readBoolean(prefs, PREF_KEY_SHOW_TOOLBAR_BUTTON, DEFAULT_SHOW_TOOLBAR_BUTTON),
                readBoolean(prefs, PREF_KEY_CLIPBOARD_REPLY_CONTEXT_ENABLED, DEFAULT_CLIPBOARD_REPLY_CONTEXT_ENABLED),
                readBoolean(prefs, PREF_KEY_PRIORITIZE_CONTEXT_CHIPS, DEFAULT_PRIORITIZE_CONTEXT_CHIPS),
                normalizeRewriteMode(readString(prefs, PREF_KEY_PREFERRED_REWRITE_MODE, DEFAULT_PREFERRED_REWRITE_MODE)));
    }

    public static boolean readRewriteEnabled(Context ctx) {
        return readBoolean(ctx, PREF_KEY_REWRITE_ENABLED, DEFAULT_REWRITE_ENABLED);
    }

    public static boolean writeRewriteEnabled(Context ctx, boolean enabled) {
        return writeBoolean(ctx, PREF_KEY_REWRITE_ENABLED, enabled);
    }

    public static boolean readSmartRepliesEnabled(Context ctx) {
        return readBoolean(ctx, PREF_KEY_SMART_REPLIES_ENABLED, DEFAULT_SMART_REPLIES_ENABLED);
    }

    public static boolean writeSmartRepliesEnabled(Context ctx, boolean enabled) {
        return writeBoolean(ctx, PREF_KEY_SMART_REPLIES_ENABLED, enabled);
    }

    public static boolean readContextSuggestionsEnabled(Context ctx) {
        return readBoolean(ctx, PREF_KEY_CONTEXT_SUGGESTIONS_ENABLED, DEFAULT_CONTEXT_SUGGESTIONS_ENABLED);
    }

    public static boolean writeContextSuggestionsEnabled(Context ctx, boolean enabled) {
        return writeBoolean(ctx, PREF_KEY_CONTEXT_SUGGESTIONS_ENABLED, enabled);
    }

    public static boolean readStyleLearningEnabled(Context ctx) {
        return readBoolean(ctx, PREF_KEY_STYLE_LEARNING_ENABLED, DEFAULT_STYLE_LEARNING_ENABLED);
    }

    public static boolean writeStyleLearningEnabled(Context ctx, boolean enabled) {
        return writeBoolean(ctx, PREF_KEY_STYLE_LEARNING_ENABLED, enabled);
    }

    public static boolean readShowToolbarButton(Context ctx) {
        return readBoolean(ctx, PREF_KEY_SHOW_TOOLBAR_BUTTON, DEFAULT_SHOW_TOOLBAR_BUTTON);
    }

    public static boolean writeShowToolbarButton(Context ctx, boolean enabled) {
        return writeBoolean(ctx, PREF_KEY_SHOW_TOOLBAR_BUTTON, enabled);
    }

    public static boolean readClipboardReplyContextEnabled(Context ctx) {
        return readBoolean(ctx, PREF_KEY_CLIPBOARD_REPLY_CONTEXT_ENABLED, DEFAULT_CLIPBOARD_REPLY_CONTEXT_ENABLED);
    }

    public static boolean writeClipboardReplyContextEnabled(Context ctx, boolean enabled) {
        return writeBoolean(ctx, PREF_KEY_CLIPBOARD_REPLY_CONTEXT_ENABLED, enabled);
    }

    public static boolean readPrioritizeContextChips(Context ctx) {
        return readBoolean(ctx, PREF_KEY_PRIORITIZE_CONTEXT_CHIPS, DEFAULT_PRIORITIZE_CONTEXT_CHIPS);
    }

    public static boolean writePrioritizeContextChips(Context ctx, boolean enabled) {
        return writeBoolean(ctx, PREF_KEY_PRIORITIZE_CONTEXT_CHIPS, enabled);
    }

    public static String readPreferredRewriteMode(Context ctx) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        return normalizeRewriteMode(readString(prefs, PREF_KEY_PREFERRED_REWRITE_MODE, DEFAULT_PREFERRED_REWRITE_MODE));
    }

    public static boolean writePreferredRewriteMode(Context ctx, String mode) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (prefs == null) return false;
        try {
            return prefs.edit()
                    .putString(PREF_KEY_PREFERRED_REWRITE_MODE, normalizeRewriteMode(mode))
                    .commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String normalizeRewriteMode(String mode) {
        if (mode == null) return DEFAULT_PREFERRED_REWRITE_MODE;
        String clean = mode.trim().toLowerCase(Locale.US);
        if (clean.isEmpty()) return DEFAULT_PREFERRED_REWRITE_MODE;
        switch (clean) {
            case RamblerBanglaRewriteEngine.MODE_PROOFREAD:
            case "proof_read":
            case "polish":
            case "polished":
                return RamblerBanglaRewriteEngine.MODE_PROOFREAD;
            case RamblerBanglaRewriteEngine.MODE_FORMAL:
            case "polite":
            case "apni":
                return RamblerBanglaRewriteEngine.MODE_FORMAL;
            case RamblerBanglaRewriteEngine.MODE_CASUAL:
            case "tumi":
            case "informal":
                return RamblerBanglaRewriteEngine.MODE_CASUAL;
            case RamblerBanglaRewriteEngine.MODE_SHORTER:
            case "short":
            case "concise":
                return RamblerBanglaRewriteEngine.MODE_SHORTER;
            case RamblerBanglaRewriteEngine.MODE_SUMMARIZE:
            case "summary":
            case "bullets":
                return RamblerBanglaRewriteEngine.MODE_SUMMARIZE;
            default:
                return DEFAULT_PREFERRED_REWRITE_MODE;
        }
    }

    private static boolean readBoolean(Context ctx, String key, boolean fallback) {
        return readBoolean(RamblerEnhancementsSettings.preferencesOrNull(ctx), key, fallback);
    }

    private static boolean readBoolean(SharedPreferences prefs, String key, boolean fallback) {
        Boolean val = RamblerEnhancementsSettings.readBooleanOrNull(prefs, key);
        return val != null ? val : fallback;
    }

    private static String readString(SharedPreferences prefs, String key, String fallback) {
        if (prefs == null || key == null) return fallback;
        try {
            if (!prefs.contains(key)) return fallback;
            String val = prefs.getString(key, fallback);
            return val == null ? fallback : val;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean writeBoolean(Context ctx, String key, boolean value) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(ctx);
        if (prefs == null) return false;
        try {
            return prefs.edit().putBoolean(key, value).commit();
        } catch (Throwable ignored) {
            return false;
        }
    }
}
