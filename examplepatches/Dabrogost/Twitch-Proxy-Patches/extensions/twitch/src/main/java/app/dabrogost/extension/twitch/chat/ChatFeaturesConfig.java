package app.dabrogost.extension.twitch.chat;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/**
 * Compile-time patch flags and runtime SharedPreferences configuration for chat features
 * (Show Deleted Messages + style, Mention Highlighting + custom highlight color).
 */
public final class ChatFeaturesConfig {
    public static final String TAG = "MorpheTwitchChat";

    private static final String PREFS_NAME = "morphe_twitch_chat_features";
    private static final String KEY_SHOW_DELETED = "show_deleted_messages";
    private static final String KEY_DELETED_STYLE = "deleted_message_style";
    private static final String KEY_MENTION_HIGHLIGHT = "mention_highlight_enabled";
    private static final String KEY_MENTION_COLOR = "mention_highlight_color";
    private static final String KEY_AUTO_CLAIM_POINTS = "auto_claim_channel_points";

    public static final String FALLBACK_MENTION_COLOR_HEX = "#9146FF";
    public static final int FALLBACK_MENTION_COLOR_RGB = 0xFF9146FF;

    private static volatile Context appContext;

    private ChatFeaturesConfig() {
    }

    public enum DeletedMessageStyle {
        MOD("mod", "Mod", "Strikethrough text with a Mod-style Deleted / Timed out / Banned tag"),
        STRIKETHROUGH("strikethrough", "Strikethrough", "Keep deleted messages visible with strikethrough text"),
        GREY("grey", "Grey", "Keep deleted messages visible dimmed in muted grey");

        public final String key;
        public final String label;
        public final String description;

        DeletedMessageStyle(String key, String label, String description) {
            this.key = key;
            this.label = label;
            this.description = description;
        }

        public static DeletedMessageStyle fromKey(String key) {
            if (key != null) {
                String k = key.trim().toLowerCase(Locale.US);
                if ("strikethrough".equals(k) || "strike".equals(k)) {
                    return STRIKETHROUGH;
                }
                if ("grey".equals(k) || "gray".equals(k) || "dim".equals(k)) {
                    return GREY;
                }
                if ("mod".equals(k) || "detailed".equals(k)) {
                    return MOD;
                }
            }
            return MOD;
        }
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        appContext = context.getApplicationContext();
    }

    public static Context getAppContext() {
        return appContext;
    }

    // -------------------------------------------------------------------------
    // Compile-time patch flags (replaced by Morphe patches at patch time)
    // -------------------------------------------------------------------------

    public static boolean isShowDeletedPatchEnabled() {
        return false;
    }

    public static String getDefaultDeletedStyleKey() {
        return "mod";
    }

    public static boolean isMentionHighlightPatchEnabled() {
        return false;
    }

    public static String getDefaultMentionColorHex() {
        return FALLBACK_MENTION_COLOR_HEX;
    }

    public static boolean isAutoClaimPointsPatchEnabled() {
        return false;
    }

    public static boolean isAnyChatFeaturePatchEnabled() {
        return isShowDeletedPatchEnabled()
                || isMentionHighlightPatchEnabled()
                || isAutoClaimPointsPatchEnabled();
    }

    // -------------------------------------------------------------------------
    // Runtime SharedPreferences accessors
    // -------------------------------------------------------------------------

    private static SharedPreferences prefs() {
        Context ctx = appContext;
        if (ctx == null) {
            return null;
        }
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isShowDeletedEnabled() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_SHOW_DELETED, true);
    }

    public static boolean isEffectiveShowDeletedEnabled() {
        return isShowDeletedPatchEnabled() && isShowDeletedEnabled();
    }

    public static void setShowDeletedEnabled(boolean enabled) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(KEY_SHOW_DELETED, enabled).apply();
        }
    }

    public static DeletedMessageStyle getDeletedMessageStyle() {
        SharedPreferences p = prefs();
        String raw = p != null
                ? p.getString(KEY_DELETED_STYLE, getDefaultDeletedStyleKey())
                : getDefaultDeletedStyleKey();
        return DeletedMessageStyle.fromKey(raw);
    }

    public static void setDeletedMessageStyle(DeletedMessageStyle style) {
        SharedPreferences p = prefs();
        if (p != null && style != null) {
            p.edit().putString(KEY_DELETED_STYLE, style.key).apply();
        }
    }

    public static boolean isMentionHighlightEnabled() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_MENTION_HIGHLIGHT, true);
    }

    public static boolean isEffectiveMentionHighlightEnabled() {
        return isMentionHighlightPatchEnabled() && isMentionHighlightEnabled();
    }

    public static void setMentionHighlightEnabled(boolean enabled) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(KEY_MENTION_HIGHLIGHT, enabled).apply();
        }
    }

    public static String getMentionColorHex() {
        SharedPreferences p = prefs();
        String def = normalizeHexColor(getDefaultMentionColorHex());
        if (def == null) {
            def = FALLBACK_MENTION_COLOR_HEX;
        }
        String raw = p != null ? p.getString(KEY_MENTION_COLOR, def) : def;
        String norm = normalizeHexColor(raw);
        return norm != null ? norm : def;
    }

    public static boolean setMentionColorHex(String hex) {
        String normalized = normalizeHexColor(hex);
        if (normalized == null) {
            return false;
        }
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putString(KEY_MENTION_COLOR, normalized).apply();
        }
        return true;
    }

    public static void resetMentionColorToDefault() {
        String def = normalizeHexColor(getDefaultMentionColorHex());
        setMentionColorHex(def != null ? def : FALLBACK_MENTION_COLOR_HEX);
    }

    public static boolean isAutoClaimPointsEnabled() {
        SharedPreferences p = prefs();
        return p == null || p.getBoolean(KEY_AUTO_CLAIM_POINTS, true);
    }

    public static boolean isEffectiveAutoClaimPointsEnabled() {
        return isAutoClaimPointsPatchEnabled() && isAutoClaimPointsEnabled();
    }

    public static void setAutoClaimPointsEnabled(boolean enabled) {
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putBoolean(KEY_AUTO_CLAIM_POINTS, enabled).apply();
        }
    }

    // -------------------------------------------------------------------------
    // Pure color parsing helpers (unit-testable without android.graphics.Color)
    // -------------------------------------------------------------------------

    /**
     * Normalizes a hex color string to uppercase {@code #RRGGBB} or {@code #AARRGGBB}.
     * Returns {@code null} if invalid.
     */
    public static String normalizeHexColor(String input) {
        if (input == null) {
            return null;
        }
        String s = input.trim();
        if (s.startsWith("#")) {
            s = s.substring(1);
        }
        if (s.length() != 6 && s.length() != 8) {
            return null;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean hex = (c >= '0' && c <= '9')
                    || (c >= 'a' && c <= 'f')
                    || (c >= 'A' && c <= 'F');
            if (!hex) {
                return null;
            }
        }
        return "#" + s.toUpperCase(Locale.US);
    }

    public static int parseHexColorOrDefault(String hex, int fallbackArgb) {
        String norm = normalizeHexColor(hex);
        if (norm == null) {
            return fallbackArgb;
        }
        String digits = norm.substring(1);
        long val = Long.parseLong(digits, 16);
        if (digits.length() == 6) {
            return (int) (0xFF000000L | val);
        }
        return (int) val;
    }

    /**
     * Derives the row background tint ARGB from the user's hex string. If the user supplied an
     * opaque 6-digit {@code #RRGGBB}, applies a comfortable dark-theme tint alpha (~26%); if the
     * user supplied an explicit 8-digit {@code #AARRGGBB}, honors their alpha directly.
     */
    public static int deriveRowFillColor(String hex) {
        String norm = normalizeHexColor(hex);
        int argb = parseHexColorOrDefault(norm, FALLBACK_MENTION_COLOR_RGB);
        if (norm != null && norm.length() == 9) {
            return argb;
        }
        return (0x44 << 24) | (argb & 0x00FFFFFF);
    }

    /** Derives the crisp full-opacity left accent stripe color for a highlighted mention row. */
    public static int deriveAccentBarColor(String hex) {
        int argb = parseHexColorOrDefault(hex, FALLBACK_MENTION_COLOR_RGB);
        return 0xFF000000 | (argb & 0x00FFFFFF);
    }

    public static final class Snapshot {
        public final boolean showDeleted;
        public final DeletedMessageStyle deletedStyle;
        public final boolean mentionHighlight;
        public final String mentionColorHex;

        public Snapshot(
                boolean showDeleted,
                DeletedMessageStyle deletedStyle,
                boolean mentionHighlight,
                String mentionColorHex
        ) {
            this.showDeleted = showDeleted;
            this.deletedStyle = deletedStyle != null ? deletedStyle : DeletedMessageStyle.MOD;
            this.mentionHighlight = mentionHighlight;
            this.mentionColorHex = mentionColorHex != null ? mentionColorHex : FALLBACK_MENTION_COLOR_HEX;
        }

        public static Snapshot live() {
            return new Snapshot(
                    isEffectiveShowDeletedEnabled(),
                    getDeletedMessageStyle(),
                    isEffectiveMentionHighlightEnabled(),
                    getMentionColorHex()
            );
        }
    }
}
