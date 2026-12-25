/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushMessenger (Messenger), 2026.
 */
package app.hushmessenger.extension;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;

/**
 * The colored square with a white glyph that leads each row on the main page and each category page's title, after
 * HushGram's CategoryTiles. A category's color says what kind of thing it holds, the same way in every Hush app.
 */
final class CategoryTiles {
    /** A row's tile: 30 dp across with 8 dp corners, its glyph 6 dp in from each side. */
    static final int TILE_DP = 30, GLYPH_INSET_DP = 6, RADIUS_DP = 8;
    /** A category page's title tile: 44 dp across with 12 dp corners, its glyph 10 dp in. */
    static final int HERO_TILE_DP = 44, HERO_INSET_DP = 10, HERO_RADIUS_DP = 12;

    /** Privacy, people, layout and the app's own settings. */
    static final int INDIGO = 0xff6c6ae8;
    /** AI, stories and history. */
    static final int PURPLE = 0xffb661e1;
    /** Chats, storage, downloads, battery and Pause. */
    static final int GREEN = 0xff46cc68;
    /** Feed, comments and glass. */
    static final int CYAN = 0xff44b4e8;
    /** Explore, network and tools. */
    static final int TEAL = 0xff42b7cc;
    /** Short video, and Support. */
    static final int PINK = 0xffff4064;
    /** Notifications, and what to do if an account is suspended. */
    static final int RED = 0xffff4c42;
    /** Playback and calls, and Report a problem. */
    static final int ORANGE = 0xffff9e17;
    /** The two switches between the list and the categories. */
    static final int GREY = 0xff98989c;

    private CategoryTiles() { }

    /** The color of [category]'s tile: a section id, or one of the main page's own rows. */
    static int color(String category) {
        switch (category) {
            case "privacy": case "chat_menu": case "chat_previews": case "tab_bar": case "quick_access": case "menu_tab": case "appearance":
            case "app_lock": case "log_out":
                return INDIGO;
            case "photos_videos": case "voice_messages": case "stickers":
                return PURPLE;
            case "inbox": case "search": case "pause": case "choices": case "backup_export": case "backup_import":
                return GREEN;
            case "conversations": case "business_chats": case "theme": case "fonts_screen":
                return CYAN;
            case "tracking": case "navigation": case "links_bubbles": case "about": case "usage": case "open_messenger":
            case "restart_messenger":
                return TEAL;
            case "support":
                return PINK;
            case "notifications": case "suspended":
                return RED;
            case "calls": case "report_problem":
                return ORANGE;
            case "view_list": case "view_categories":
                return GREY;
            default:
                return INDIGO;
        }
    }

    /** A rounded square of [color], [size] dp across with [radius] dp corners, and [icon] in white [inset] dp in. */
    static Drawable tile(Context context, String icon, int color, int size, int inset, int radius) {
        float density = context.getResources().getDisplayMetrics().density;
        GradientDrawable square = new GradientDrawable();
        square.setColor(color);
        square.setCornerRadius(Math.round(radius * density));
        Drawable glyph = SettingsIcons.icon(context, icon, 0xffffffff);
        LayerDrawable tile = new LayerDrawable(new Drawable[] {square, glyph});
        int side = Math.round(size * density), in = Math.round(inset * density);
        tile.setLayerSize(0, side, side);
        tile.setLayerSize(1, side - 2 * in, side - 2 * in);
        tile.setLayerInset(1, in, in, in, in);
        return tile;
    }
}
