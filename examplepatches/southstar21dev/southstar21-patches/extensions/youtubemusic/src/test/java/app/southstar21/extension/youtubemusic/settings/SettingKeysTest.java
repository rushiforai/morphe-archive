package app.southstar21.extension.youtubemusic.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Pins every key the settings are stored under and every default, both as {@link Settings} loads
 * them and as the menu's settings declare them. A key or default changing here breaks what people
 * have stored, the menu's Reset and its "changed" dot.
 */
public class SettingKeysTest {
    /** What init reads, as "type key default". */
    private static final List<String> LOADED = Arrays.asList(
            "boolean liquid_glass_lightweight true",
            "boolean player_color_enabled false",
            "int player_color_choice 0",
            "int player_color_custom_hue 220",
            "int player_color_custom_shade 40",
            "boolean hide_ask_music true",
            "boolean player_color_queue false",
            "boolean notification_repeat true",
            "boolean notification_hide_art false",
            "boolean player_icon_only_buttons false",
            "boolean player_hide_dislike false",
            "string player_button_order ",
            "int player_fade_in 0",
            "int player_fade_out 0",
            "int player_fade_depth 2",
            "boolean player_hide_cover false",
            "boolean player_hide_cover_player false",
            "boolean player_hide_cover_mini false",
            "int player_cover_size 0",
            "int player_mini_cover_size 1",
            "int list_cover_size 1",
            "boolean library_search_downloads true",
            "boolean library_remember_filter true",
            "int player_mini_seek_seconds 2",
            "boolean player_mini_drag_seek true",
            "boolean player_color_lyrics_neutral false",
            "int notification_art_color 1",
            "int player_time_size 0",
            "boolean player_time_bold false",
            "int player_progress_bar 0",
            "boolean player_keep_open_on_mix true",
            "boolean hide_home_background true",
            "boolean menu_button_shown true",
            "boolean lighter_menu false",
            "boolean home_hide_speed_dial false",
            "boolean home_hide_smart_downloads true",
            "int notification_lock_wallpaper_style 0",
            "int notification_lock_wallpaper_effect 0",
            "string home_hidden_shelves ",
            "string home_seen_shelves ");

    /** The menu's settings, key and default (for a choice, the stored value). */
    private static final Map<String, Object> MENU = new LinkedHashMap<>();

    static {
        MENU.put("liquid_glass_lightweight", 0);
        MENU.put("hide_ask_music", true);
        MENU.put("player_color_enabled", false);
        MENU.put("player_color_queue", false);
        MENU.put("player_color_lyrics_neutral", false);
        MENU.put("player_color_choice", 0);
        MENU.put("player_color_custom_hue", 220);
        MENU.put("player_color_custom_shade", 40);
        MENU.put("player_icon_only_buttons", false);
        MENU.put("player_hide_dislike", false);
        MENU.put("player_hide_cover_player", false);
        MENU.put("player_cover_size", 0);
        MENU.put("player_keep_open_on_mix", true);
        MENU.put("player_button_order", Collections.emptyList());
        MENU.put("player_hide_cover_mini", false);
        MENU.put("player_mini_cover_size", 1);
        MENU.put("player_mini_seek_seconds", 2);
        MENU.put("player_mini_drag_seek", true);
        MENU.put("player_progress_bar", 0);
        MENU.put("player_time_size", 0);
        MENU.put("player_time_bold", false);
        MENU.put("player_fade_in", 0);
        MENU.put("player_fade_out", 0);
        MENU.put("player_fade_depth", 2);
        MENU.put("notification_repeat", true);
        MENU.put("notification_hide_art", false);
        MENU.put("notification_art_color", 1);
        MENU.put("notification_lock_wallpaper_preview", false);
        MENU.put("notification_lock_wallpaper_picture", false);
        MENU.put("notification_lock_wallpaper", false);
        MENU.put("notification_lock_wallpaper_style", 0);
        MENU.put("notification_lock_wallpaper_effect", 0);
        MENU.put("hide_home_background", true);
        MENU.put("home_hide_speed_dial", false);
        MENU.put("home_hide_smart_downloads", true);
        MENU.put("library_search_downloads", true);
        MENU.put("library_remember_filter", true);
        MENU.put("list_cover_size", 1);
        MENU.put("menu_button_shown", true);
    }

    /**
     * Menu settings kept outside the preferences: the lock screen preview, whether the album art
     * wallpaper is set (the system knows that) and the picture picked for it (a file).
     */
    private static final List<String> NOT_STORED = Arrays.asList("notification_lock_wallpaper_preview",
            "notification_lock_wallpaper", "notification_lock_wallpaper_picture");

    @After
    public void tearDown() {
        TestPreferences.unload();
    }

    @Test
    public void loadsEveryKeyWithItsDefault() {
        TestPreferences prefs = TestPreferences.load(new HashMap<>());
        assertEquals(new TreeSet<>(LOADED), new TreeSet<>(prefs.reads));
        assertEquals(LOADED.size(), prefs.reads.size());
    }

    @Test
    public void oldHideCoverSwitchIsBothNewOnesDefault() {
        Map<String, Object> stored = new HashMap<>();
        stored.put("player_hide_cover", true);
        TestPreferences.load(stored);
        assertTrue(Settings.hidePlayerCover());
        assertTrue(Settings.hideMiniCover());
    }

    private static List<Setting> menuSettings() {
        List<Setting> list = new ArrayList<>();
        for (PatchSettings patch : Patches.all()) list.addAll(patch.settings());
        list.add(Patches.MENU_BUTTON_SETTING);
        return list;
    }

    @Test
    public void menuSettingsKeepTheirKeysAndDefaults() {
        TestPreferences.load(new HashMap<>());
        Map<String, Object> declared = new LinkedHashMap<>();
        for (Setting setting : menuSettings()) declared.put(setting.key, setting.defaultValue());
        assertEquals(MENU, declared);
    }

    @Test
    public void freshValuesAreTheDefaults() {
        TestPreferences.load(new HashMap<>());
        for (Setting setting : menuSettings()) {
            assertEquals(setting.key, setting.defaultValue(), setting.value());
            assertTrue(setting.key, !setting.isChanged());
        }
    }

    @Test
    public void eachSettingStoresUnderItsKey() {
        for (Setting setting : menuSettings()) {
            if (NOT_STORED.contains(setting.key)) continue;
            TestPreferences prefs = TestPreferences.load(new HashMap<>());
            Object other;
            Object stored;
            if (setting instanceof BooleanSetting) {
                other = !(Boolean) setting.defaultValue();
                stored = other;
            } else if (setting instanceof IntSetting) {
                IntSetting s = (IntSetting) setting;
                other = s.getDefault() == s.min ? s.max : s.min;
                stored = other;
            } else if (setting instanceof ChoiceSetting) {
                ChoiceSetting s = (ChoiceSetting) setting;
                int value = (Integer) s.defaultValue();
                other = s.stored != null ? s.stored[(s.getDefault() + 1) % s.stored.length]
                        : (value + 1) % s.labels.length;
                // The glass style stores whether it's Lightweight.
                stored = setting.key.equals("liquid_glass_lightweight") ? (Integer) other == 0 : other;
            } else {
                other = Arrays.asList("share", "save");
                stored = "share\nsave";
            }
            setting.store(other);
            assertEquals(setting.key, stored, prefs.values.get(setting.key));
            assertEquals(setting.key, other, setting.value());
            assertTrue(setting.key, setting.isChanged());
            // Loaded again from what was stored.
            Map<String, Object> kept = new HashMap<>(prefs.values);
            TestPreferences.load(kept);
            assertEquals(setting.key, other, setting.value());
        }
    }
}
