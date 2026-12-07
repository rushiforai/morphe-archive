/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushThreads (Threads), 2026.
 */
package app.zaxor.extension.threads.settings;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.preference.Preference;

import androidx.annotation.Nullable;

import app.zaxor.extension.threads.shared.L10n;

/**
 * The colored tiles the main page's rows stand their glyphs on, and the color, glyph and group of
 * each category. A tile's color says what kind of thing the row is about, the same in every Hush
 * app: indigo for privacy and the app's own settings, cyan for the feed, green for storage and
 * pause, and so on.
 */
final class CategoryTiles {
    /** A main-page row's tile, with the glyph inset in white. */
    static final int TILE_DP = 30;
    static final int GLYPH_INSET_DP = 6;
    static final int RADIUS_DP = 8;
    /** The larger tile beside a category's name at the top of its page. */
    static final int HERO_TILE_DP = 44;
    static final int HERO_INSET_DP = 10;
    static final int HERO_RADIUS_DP = 12;

    static final int INDIGO = 0xFF6C6AE8;
    static final int PURPLE = 0xFFB661E1;
    static final int GREEN = 0xFF46CC68;
    static final int CYAN = 0xFF44B4E8;
    static final int TEAL = 0xFF42B7CC;
    static final int PINK = 0xFFFF4064;
    static final int RED = 0xFFFF4C42;
    static final int ORANGE = 0xFFFF9E17;
    static final int GREY = 0xFF98989C;

    /** The groups the main page puts its categories in, in their order. */
    static final int PRIVACY = 0;
    static final int CONTENT = 1;
    static final int MEDIA = 2;
    static final int LOOK = 3;
    static final int APP = 4;
    static final int GROUPS = 5;

    /** Where a row keeps its tile color, in its extras. */
    private static final String EXTRA = "hushthreads_tile";

    private CategoryTiles() {
    }

    /** The name over group [group]. "App" rather than HushThreads, which the header already says. */
    static String groupTitle(int group) {
        switch (group) {
            case PRIVACY: return L10n.t("Privacy");
            case CONTENT: return L10n.t("Content");
            case MEDIA: return L10n.t("Media and storage");
            case LOOK: return L10n.t("Look");
            default: return L10n.t("App");
        }
    }

    /** The group section [id] sits in on the main page. */
    static int groupOf(String id) {
        switch (id) {
            case "Privacy":
            case "Security": return PRIVACY;
            case "Feed":
            case "Comments":
            case "Posts":
            case "Links": return CONTENT;
            case "Downloads": return MEDIA;
            case "Appearance":
            case "Display": return LOOK;
            default: return APP;
        }
    }

    /** Section [id]'s tile color, by what it's about. */
    static int colorOf(String id) {
        switch (id) {
            case "Privacy": return INDIGO;
            case "Security": return RED;
            case "Feed": return CYAN;
            case "Comments": return CYAN;
            case "Posts": return PURPLE;
            case "Links": return TEAL;
            case "Downloads": return GREEN;
            case "Appearance": return INDIGO;
            case "Display": return ORANGE;
            case "Updates": return TEAL;
            case "Set when you patched": return PURPLE;
            case "Pause, backup and diagnostics": return GREEN;
            default: return INDIGO;
        }
    }

    /** Section [id]'s glyph, white on its tile and in its color on the chips. */
    static String glyphOf(String id) {
        switch (id) {
            case "Privacy": return SettingsIcons.BLOCK;
            case "Security": return SettingsIcons.PATCHED;
            case "Feed": return SettingsIcons.FEED;
            case "Comments": return SettingsIcons.CHAT;
            case "Posts": return SettingsIcons.BOOKMARK;
            case "Links": return SettingsIcons.LINKS;
            case "Downloads": return SettingsIcons.DOWNLOADS;
            case "Appearance": return SettingsIcons.APPEARANCE;
            case "Display": return SettingsIcons.MOON;
            case "Updates": return SettingsIcons.UPDATES;
            case "Set when you patched": return SettingsIcons.CALENDAR;
            case "Pause, backup and diagnostics": return SettingsIcons.STORAGE;
            default: return SettingsIcons.ABOUT;
        }
    }

    /** Gives [row] a tile in [color] behind its glyph, or takes it off for 0. */
    static void wear(Preference row, int color) {
        if (color != 0) {
            row.getExtras().putInt(EXTRA, color);
        } else {
            Bundle extras = row.peekExtras();
            if (extras != null) extras.remove(EXTRA);
        }
    }

    /** The tile color [row] wears, or 0 for a plain line icon. */
    static int color(@Nullable Preference row) {
        Bundle extras = row == null ? null : row.peekExtras();
        return extras == null ? 0 : extras.getInt(EXTRA, 0);
    }

    /** A rounded tile in [color], [radiusDp] round. */
    static GradientDrawable tile(Context context, int color, int radiusDp) {
        GradientDrawable tile = new GradientDrawable();
        tile.setColor(color);
        tile.setCornerRadius(radiusDp * context.getResources().getDisplayMetrics().density);
        return tile;
    }
}
