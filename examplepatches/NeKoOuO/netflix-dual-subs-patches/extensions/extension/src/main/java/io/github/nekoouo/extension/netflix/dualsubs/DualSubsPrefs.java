/*
 * [INPUT]: 應用程式 SharedPreferences
 * [OUTPUT]: 雙字幕開關、預設語言、位置、間距、相對字級、字型與時間偏移
 * [POS]: App 設定與播放器共用的持久化介面
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Isolated SharedPreferences store ("neko_netflix_dual_subs") for dual subtitle settings.
 */
public final class DualSubsPrefs {
    public static final String PREFS_NAME = "neko_netflix_dual_subs";

    public static final int POS_TOP = 0;
    public static final int POS_BOTTOM_ABOVE_PRIMARY = 1;
    public static final int POS_BOTTOM_BELOW_PRIMARY = 2;

    static final int MIN_GAP = -24;
    static final int MAX_GAP = 80;
    static final int MIN_SCALE = 60;
    static final int MAX_SCALE = 150;
    static final int DEFAULT_GAP = 6;
    static final int DEFAULT_SCALE = 100;
    enum Font {
        PRIMARY("與主字幕相同"), SANS("無襯線（標準）"), LIGHT("細體（Light）"),
        BOLD("粗體（Bold）"), SERIF("襯線體（Serif）"), MONO("等寬（Monospace）");

        final String label;
        Font(String label) { this.label = label; }
    }

    static final long OFFSET_FINE_MS = 50L;
    public static final long OFFSET_STEP_MS = 250L;

    static final String DEFAULT_LANGUAGE = "en";
    private static final String KEY_OPACITY = "background_opacity";
    private static final int DEFAULT_OPACITY = 67;
    private static final String KEY_ENABLED = "enabled";
    private static final String KEY_PREFERRED_LANG = "preferred_language";
    private static final String KEY_PREFER_SDH = "prefer_sdh";
    private static final String KEY_POSITION = "position_mode";
    private static final String KEY_SCALE = "text_scale_percent";
    private static final String KEY_GAP = "gap_dp";
    private static final String KEY_FONT = "font";
    private static final String KEY_OFFSET_MS = "offset_ms";

    private final SharedPreferences prefs;

    public DualSubsPrefs(Context context) {
        Context appCtx = context.getApplicationContext();
        this.prefs = (appCtx != null ? appCtx : context).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public boolean isEnabled() {
        return prefs.getBoolean(KEY_ENABLED, false);
    }

    public void setEnabled(boolean enabled) {
        SharedPreferences.Editor editor = prefs.edit().putBoolean(KEY_ENABLED, enabled);
        if (enabled && getPreferredLanguage().isEmpty()) {
            editor.putString(KEY_PREFERRED_LANG, DEFAULT_LANGUAGE);
        }
        editor.apply();
    }

    void setDefaultLanguage(String language) {
        prefs.edit().putString(KEY_PREFERRED_LANG, language).apply();
    }

    int getOpacity() {
        return Math.max(0, Math.min(100, prefs.getInt(KEY_OPACITY, DEFAULT_OPACITY)));
    }

    void setOpacity(int percent) {
        prefs.edit().putInt(KEY_OPACITY, Math.max(0, Math.min(100, percent))).apply();
    }

    public String getPreferredLanguage() {
        String val = prefs.getString(KEY_PREFERRED_LANG, "");
        return val == null ? "" : val;
    }

    public boolean isPreferSdh() {
        return prefs.getBoolean(KEY_PREFER_SDH, false);
    }

    public void setPreferredTrack(String language, boolean preferSdh) {
        prefs.edit()
                .putBoolean(KEY_ENABLED, true)
                .putString(KEY_PREFERRED_LANG, language == null ? "" : language)
                .putBoolean(KEY_PREFER_SDH, preferSdh)
                .apply();
    }

    public int getPositionMode() {
        int mode = prefs.getInt(KEY_POSITION, POS_TOP);
        return validPosition(mode);
    }

    private static int validPosition(int mode) {
        return mode == POS_BOTTOM_ABOVE_PRIMARY || mode == POS_BOTTOM_BELOW_PRIMARY ? mode : POS_TOP;
    }

    int nextPosition() {
        switch (getPositionMode()) {
            case POS_TOP: return POS_BOTTOM_ABOVE_PRIMARY;
            case POS_BOTTOM_ABOVE_PRIMARY: return POS_BOTTOM_BELOW_PRIMARY;
            default: return POS_TOP;
        }
    }

    public void setPositionMode(int mode) {
        prefs.edit()
                .putInt(KEY_POSITION, validPosition(mode))
                .apply();
    }

    int getScalePercent() {
        return clampScale(prefs.getInt(KEY_SCALE, DEFAULT_SCALE));
    }

    void setScalePercent(int value) {
        prefs.edit().putInt(KEY_SCALE, clampScale(value)).apply();
    }

    private static int clampScale(int value) {
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
    }

    int getGapDp() {
        return clampGap(prefs.getInt(KEY_GAP, DEFAULT_GAP));
    }

    void setGapDp(int value) {
        prefs.edit().putInt(KEY_GAP, clampGap(value)).apply();
    }

    private static int clampGap(int value) {
        return Math.max(MIN_GAP, Math.min(MAX_GAP, value));
    }

    Font getFont() {
        try {
            return Font.valueOf(prefs.getString(KEY_FONT, Font.PRIMARY.name()));
        } catch (IllegalArgumentException ex) {
            return Font.PRIMARY;
        }
    }

    void setFont(Font font) {
        prefs.edit().putString(KEY_FONT, font.name()).apply();
    }

    public long getOffsetMs() {
        return prefs.getLong(KEY_OFFSET_MS, 0L);
    }

    public void setOffsetMs(long offsetMs) {
        prefs.edit().putLong(KEY_OFFSET_MS, offsetMs).apply();
    }
}
