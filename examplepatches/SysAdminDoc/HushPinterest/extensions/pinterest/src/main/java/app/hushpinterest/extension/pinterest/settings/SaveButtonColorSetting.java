/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

import app.hushpinterest.extension.shared.settings.StringSetting;

/**
 * A color HushPinterest paints one of Pinterest's red pieces, saved as "#RRGGBB", or empty for
 * Pinterest's own red: the Save button on a pin you open ({@link #SAVE_BUTTON_COLOR}), or the dot
 * on Notifications ({@link #NAV_BADGE_COLOR}). Whatever reaches one is cleaned first
 * ({@link #clean}), so what's saved is always a color or nothing.
 *
 * <p>They aren't switches or lists, so they live here rather than in {@link Settings}. A settings
 * file carries them beside the muted words ({@link SettingsBackup#TEXTS}).
 */
public final class SaveButtonColorSetting extends StringSetting {
    public static final SaveButtonColorSetting SAVE_BUTTON_COLOR =
            new SaveButtonColorSetting("hushpinterest_save_button_color");
    /** The dot on Notifications, in the bottom bar and at the top of Home (#48). */
    public static final SaveButtonColorSetting NAV_BADGE_COLOR =
            new SaveButtonColorSetting("hushpinterest_nav_badge_color");

    SaveButtonColorSetting(String key) {
        super(key, "");
    }

    @NonNull
    @Override
    protected String coerce(@NonNull String newValue) {
        String cleaned = clean(newValue);
        return cleaned == null ? "" : cleaned;
    }

    /**
     * [typed] as "#RRGGBB" in capitals: six hex digits, or three that each stand for a pair, with
     * or without the #. Empty for blank, null for anything else.
     */
    @Nullable
    public static String clean(@NonNull String typed) {
        String hex = typed.trim();
        if (hex.startsWith("#")) hex = hex.substring(1).trim();
        if (hex.isEmpty()) return typed.trim().isEmpty() ? "" : null;
        if (!hex.matches("[0-9A-Fa-f]{3}|[0-9A-Fa-f]{6}")) return null;
        if (hex.length() == 3) {
            hex = new String(new char[]{hex.charAt(0), hex.charAt(0), hex.charAt(1), hex.charAt(1),
                    hex.charAt(2), hex.charAt(2)});
        }
        return "#" + hex.toUpperCase(Locale.ROOT);
    }

    /** The color [saved] names, or null for Pinterest's own. */
    @Nullable
    public static Integer color(@NonNull String saved) {
        String cleaned = clean(saved);
        return cleaned == null || cleaned.isEmpty() ? null : Color.parseColor(cleaned);
    }
}
