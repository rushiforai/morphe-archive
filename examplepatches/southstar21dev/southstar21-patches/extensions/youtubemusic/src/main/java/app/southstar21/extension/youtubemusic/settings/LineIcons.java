package app.southstar21.extension.youtubemusic.settings;

import android.content.Context;
import android.graphics.drawable.Drawable;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Which thin line icon each setting's row gets, picked to fit what it does: its own
 * {@link Setting#icon} if it names one, else listed here by key, else guessed from its name. The
 * shapes are {@link PatchIcons}' line icons; search and the patch pages both ask here, so a
 * setting shows the same icon everywhere.
 */
public final class LineIcons {
    private LineIcons() {
    }

    /** Which icon each setting gets, by key. */
    private static final Map<String, String> BY_KEY = new HashMap<>();

    static {
        String[][] keys = {
                // Liquid Glass
                {"liquid_glass_lightweight", "glass"}, {"liquid_glass_jelly", "blur"},
                // Hide Ask Music
                {"hide_ask_music", "sparkle"},
                // Neutral player color
                {"player_color_enabled", "playerbg"}, {"player_color_queue", "queue"},
                {"player_color_lyrics_neutral", "lyrics"}, {"player_color_choice", "palette"},
                {"player_color_custom_hue", "hue"}, {"player_color_custom_shade", "contrast"},
                // Player tweaks
                {"player_icon_only_buttons", "buttonrow"}, {"player_hide_dislike", "dislike"},
                {"player_hide_cover_player", "image"}, {"player_cover_size", "artsize"},
                {"player_square_art", "image"},
                {"player_keep_open_on_mix", "mix"}, {"player_button_order", "order"},
                {"player_hide_cover_mini", "image"}, {"player_mini_cover_size", "artsize"},
                {"player_mini_seek_seconds", "seek"}, {"player_mini_drag_seek", "hand"},
                {"player_time_size", "clock"}, {"player_time_bold", "bold"}, {"player_progress_bar", "seekbar"}, {"player_fade_in", "fadein"},
                {"player_fade_out", "fadeout"}, {"player_fade_depth", "volume"},
                // Notification tweaks
                {"notification_repeat", "repeat"}, {"notification_hide_art", "image"},
                {"notification_art_color", "palette"}, {"notification_lock_wallpaper", "lock"},
                {"notification_lock_wallpaper_style", "blur"}, {"notification_lock_wallpaper_picture", "image"},
                {"notification_lock_wallpaper_effect", "snow"}, {"notification_lock_wallpaper_size", "artsize"},
                {"notification_lock_wallpaper_place", "expand"}, {"notification_lock_wallpaper_quality", "volume"},
                // Hide Home background
                {"hide_home_background", "home"},
                // Hide Home shelves
                {"home_hide_speed_dial", "grid"}, {"home_hide_smart_downloads", "download"},
                // Library tweaks
                {"library_search_downloads", "search"}, {"library_remember_filter", "filter"},
                // List cover size
                {"list_cover_size", "list"},
                {"player_hold_to_seek", "touch"}, {"player_full_seek", "play"}, {"player_hide_seek_notice", "eye"},
                {"player_bar_color", "palette"}, {"player_bar_hue", "hue"}, {"player_button_size", "buttons"},
                {"player_queue_cover_size", "queue"}, {"player_cover_double_tap", "video"}, {"player_mini_save", "save"}, {"player_mini_spin", "repeat"},
                {"player_speed_button", "timer"}, {"player_speed_memory", "repeat"}, {"player_auto_play_bluetooth", "volume"},
                {"player_auto_play_wired", "volume"}, {"player_auto_play_open", "play"}, {"player_fade_output", "volume"},
                {"library_hide_search_start", "search"}, {"library_hide_liked_songs", "like"},
                {"home_hide_your_downloads", "download"}, {"logo_show", "eye"}, {"logo_name", "type"}, {"logo_color", "palette"}, {"logo_hue", "hue"},
                {"logo_name_colored", "text"}, {"logo_size", "size"},
                // The menu's own
                {"menu_button_shown", "tune"},
        };
        for (String[] k : keys) BY_KEY.put(k[0], k[1]);
    }

    /** Words in a setting's name that pick its icon, for settings not listed by key. */
    private static final String[][] BY_WORD = {
            {"reset", "reset"}, {"restart", "restart"}, {"shelf", "shelf"}, {"shelves", "shelf"},
            {"home", "home"}, {"search", "search"}, {"lyrics", "lyrics"}, {"queue", "queue"},
            {"art", "image"}, {"cover", "image"}, {"size", "artsize"}, {"time", "clock"}, {"fade", "volume"},
            {"color", "palette"}, {"glass", "glass"}, {"download", "download"}, {"repeat", "repeat"},
    };

    /** The icon for a setting's row. */
    public static String forSetting(Setting setting) {
        if (setting.icon != null) return setting.icon;
        String kind = BY_KEY.get(setting.key);
        if (kind != null) return kind;
        // The Home shelves, each listed by its title.
        if (setting.key.startsWith(Patches.SHELF_KEY)) return "shelf";
        String title = setting.title == null ? "" : setting.title.toLowerCase(Locale.ROOT);
        for (String[] w : BY_WORD) {
            if (title.contains(w[0])) return w[1];
        }
        if (setting instanceof ChoiceSetting) return "palette";
        return "tune";
    }

    /** The icon {@code kind}, {@code sizeDp} across, its lines in {@code color}. */
    public static Drawable drawable(Context context, String kind, int color, float sizeDp) {
        float density = context.getResources().getDisplayMetrics().density;
        Drawable d = PatchIcons.line(kind, color, density, sizeDp);
        return d != null ? d : PatchIcons.line("tune", color, density, sizeDp);
    }
}
