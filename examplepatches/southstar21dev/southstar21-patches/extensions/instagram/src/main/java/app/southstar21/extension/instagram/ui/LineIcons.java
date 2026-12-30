package app.southstar21.extension.instagram.ui;

import android.content.Context;
import android.graphics.drawable.Drawable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import app.southstar21.extension.instagram.ui.LineIcons;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.settings.ActionSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.StringSetting;
import app.southstar21.extension.instagram.settings.TimeSetting;

/**
 * Which thin line icon each setting's row gets, picked to fit what it does: listed by key for
 * every setting the patches have, else guessed from its name. The shapes themselves are
 * {@link PatchIcons}' line icons; search and the patch pages both ask here, so a setting shows the
 * same icon everywhere.
 */
public final class LineIcons {
    private LineIcons() {
    }

    /** Which icon each setting gets, by key. */
    private static final Map<String, String> BY_KEY = new HashMap<>();

    static {
        String[][] keys = {
                // Conscious gate
                {"conscious_gate_home", "home"}, {"conscious_gate_reels", "reels"},
                {"conscious_gate_explore", "compass"}, {"conscious_gate_stories", "stories"},
                {"conscious_gate_feeds", "news"}, {"conscious_gate_minutes", "calendar"},
                {"conscious_gate_weekend_minutes", "sun"}, {"conscious_gate_day_start", "sunrise"},
                {"conscious_gate_quiet_hours", "moon"}, {"conscious_gate_quiet_from_time", "clock"},
                {"conscious_gate_quiet_until_time", "sunrise"}, {"conscious_gate_morning_start", "sun"},
                {"conscious_gate_morning_time", "clock"}, {"conscious_gate_extra_minutes", "timer"},
                {"conscious_gate_extra_times", "plus"}, {"conscious_gate_extra_wait", "hourglass"},
                {"conscious_gate_message", "message"},
                // Disable Reels
                {"reels_hide_in_feed", "home"}, {"reels_hide_in_explore", "compass"},
                {"reels_no_scrolling", "scroll"}, {"reels_block_player", "block"}, {"reels_quiet_shares", "comment"},
                // Hide ads
                {"ads_hide_sponsored", "megaphone"}, {"ads_hide_feed_units", "grid"},
                {"ads_hide_group_chat", "send"},
                // Hide navigation buttons
                {"nav_buttons_hide_search", "search"}, {"nav_buttons_hide_reels", "reels"},
                {"nav_buttons_hide_create", "create"}, {"nav_buttons_hide_messages", "send"},
                {"nav_buttons_hide_activity", "heart"}, {"nav_buttons_hide_dynamic", "rotate"},
                // Navigation bar and Liquid Glass
                {"liquid_glass_blur_radius", "blur"}, {"liquid_glass_refraction", "sparkle"},
                {"liquid_glass_edge_colors", "palette"}, {"liquid_glass_southstar21_style", "sparkle"},
                {"liquid_glass_glass_while_dragging", "hand"}, {"liquid_glass_glassy_pill", "pill"},
                {"liquid_glass_extend_content", "layers"}, {"liquid_glass_solid_reels", "reels"},
                {"solid_reels_full_screen", "expand"},
                {"liquid_glass_shrink_on_scroll", "shrink"}, {"liquid_glass_scroll_action", "scroll"},
                {"liquid_glass_hide_status_bar", "eye"},
                {"liquid_glass_blur_videos", "video"},
                {"liquid_glass_header_blur", "blur"}, {"liquid_glass_header_white_title", "type"},
                {"liquid_glass_header_buttons", "buttons"}, {"liquid_glass_reels_blur", "reels"},
                {"liquid_glass_reels_full_screen", "expand"}, {"liquid_glass_reels_clear_glass", "frost"},
                {"liquid_glass_reels_seek_bar", "video"}, {"liquid_glass_reels_seek_always", "video"},
                {"liquid_glass_reels_seek_haptics", "vibrate"}, {"liquid_glass_reels_play_button", "buttons"},
                {"liquid_glass_solid", "pill"}, {"liquid_glass_tilt_light", "light"},
                {"liquid_glass_share_menu", "share"}, {"liquid_glass_comments", "comment"},
                {"liquid_glass_switch_after_glide", "bolt"}, {"liquid_glass_haptics", "vibrate"},
                {"liquid_glass_opacity", "contrast"}, {"liquid_glass_vibrancy", "sparkle"},
                {"liquid_glass_edge_clarity", "frost"}, {"liquid_glass_rim", "ring"},
                {"liquid_glass_glare", "light"}, {"liquid_glass_shadow", "layers"},
                {"liquid_glass_tint", "palette"}, {"liquid_glass_height", "size"},
                {"liquid_glass_side_margin", "margin"}, {"liquid_glass_bottom_gap", "gap"},
                {"liquid_glass_roundness", "corner"}, {"liquid_glass_tab_inset", "pill"},
                {"liquid_glass_selection_shade", "contrast"}, {"liquid_glass_selection_width", "pill"},
                {"liquid_glass_selection_inset", "pill"}, {"liquid_glass_drop_size", "blur"},
                {"liquid_glass_shrunk_size", "size"},
                {"glass_look_same", "layers"}, {"glass_look_share_buttons", "buttons"},
                {"glass_look_comments_field", "message"},
                // Look
                {"look_style", "palette"}, {"look_dark", "moon"}, {"look_light", "sun"}, {"look_tint", "contrast"},
                {"look_rings", "ring"}, {"look_bubbles", "message"}, {"look_badges", "dot"},
                {"look_heart", "heart"}, {"look_icons", "tabs"}, {"look_corners", "corner"},
                {"look_buttons", "pill"}, {"look_avatars", "person"}, {"look_font", "type"},
                {"look_text_size", "text"}, {"look_density", "gap"}, {"look_large_stories", "stories"},
                {"look_thick_story_bar", "stories"}, {"look_header", "home"}, {"look_header_text", "type"},
                {"look_post_corners", "corner"}, {"look_post_cards", "layers"},
                {"look_glow", "light"}, {"look_glow_reels", "reels"}, {"look_glow_chats", "message"},
                {"look_glow_strength", "contrast"}, {"look_glow_spread", "expand"},
                {"look_glass_owned", "frost"},
                {"liquid_glass_chats", "message"}, {"liquid_glass_chats_blur", "blur"},
                {"liquid_glass_jelly", "blur"}, {"liquid_glass_frosted_edges", "frost"},
                {"glass_look_edge_only", "ring"}, {"glass_look_thin_top_edge", "ring"},
                // Mascot
                {"mascot_character", "person"}, {"mascot_hue", "palette"}, {"mascot_wear", "sparkle"},
                {"mascot_size", "size"}, {"mascot_name", "type"}, {"mascot_home", "home"},
                {"mascot_in_reels", "reels"}, {"mascot_bounce", "bolt"}, {"mascot_follow_range", "expand"},
                {"mascot_chattiness", "message"}, {"mascot_follows_finger", "touch"}, {"mascot_runs", "scroll"},
                {"mascot_nap_after", "moon"}, {"mascot_likes", "heart"}, {"mascot_reels_yawn", "hourglass"},
                {"mascot_reels_minutes", "timer"},
                // The menu's own
                {"show_whats_new", "sparkle"},
        };
        for (String[] k : keys) BY_KEY.put(k[0], k[1]);
    }

    /** Words in a setting's name that pick its icon, for settings not listed by key. */
    private static final String[][] BY_WORD = {
            {"reset", "reset"}, {"restart", "restart"}, {"freeze", "snow"}, {"frost", "frost"},
            {"blur", "blur"}, {"reel", "reels"}, {"stor", "stories"}, {"home", "home"}, {"feed", "news"},
            {"explore", "compass"}, {"search", "search"}, {"message", "message"}, {"comment", "comment"},
            {"share", "share"}, {"video", "video"}, {"time", "clock"}, {"minute", "timer"}, {"hour", "clock"},
            {"day", "calendar"}, {"night", "moon"}, {"color", "palette"}, {"tint", "palette"},
            {"size", "size"}, {"height", "size"}, {"glass", "frost"}, {"shadow", "layers"}, {"light", "light"},
            {"haptic", "vibrate"}, {"profile", "person"}, {"picture", "person"},
    };

    /** The icon for a setting's row: listed by its key, else by words in its name, else a generic one. */
    public static String forSetting(Setting setting) {
        String kind = BY_KEY.get(setting.key);
        if (kind != null) return kind;
        String title = setting.title == null ? "" : setting.title.toLowerCase(Locale.ROOT);
        for (String[] w : BY_WORD) {
            if (title.contains(w[0])) return w[1];
        }
        // "ad" is a word of its own: inside "Header" or "Spread" it says nothing about ads.
        if (title.equals("ad") || title.startsWith("ad ") || title.endsWith(" ad") || title.contains(" ad ")
                || title.startsWith("ads") || title.contains(" ads")) return "megaphone";
        if (setting instanceof TimeSetting) return "clock";
        if (setting instanceof StringSetting) return "message";
        if (setting instanceof ActionSetting) return "play";
        if (setting instanceof ChoiceSetting) return "palette";
        return "tune";
    }

    /**
     * The icon {@code kind}, {@code sizeDp} across, its lines in {@code color}. The shapes are
     * {@link PatchIcons}' line icons, the one set the menu draws from.
     */
    public static Drawable drawable(Context context, String kind, int color, float sizeDp) {
        float density = context.getResources().getDisplayMetrics().density;
        Drawable d = PatchIcons.line(kind, color, density, sizeDp);
        return d != null ? d : PatchIcons.line("tune", color, density, sizeDp);
    }
}
