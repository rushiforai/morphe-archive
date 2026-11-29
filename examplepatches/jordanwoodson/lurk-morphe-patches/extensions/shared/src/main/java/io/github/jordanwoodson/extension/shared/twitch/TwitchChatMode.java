package io.github.jordanwoodson.extension.shared.twitch;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * The chat mode button in the native live player's landscape controls (issue 109). Twitch's button always goes
 * through all three chat modes; its "Chat switching shortcut" setting only governs double-tapping the video.
 */
@SuppressWarnings("unused")
public final class TwitchChatMode {
    static final String HIDE_BUTTON = "hide_chat_mode_button";
    static final String SELECTED_MODES = "chat_mode_button_selected";

    /** Twitch's own preferences, where its Chat switching shortcut checkboxes are kept. */
    static final String TWITCH_PREFERENCES = "twitch_app_prefs";

    private TwitchChatMode() { }

    /** Injection point: the button's (and its tooltip's) visibility flag in the controls' view state. */
    public static boolean buttonVisible(boolean stock) {
        return stock && !Settings.isEnabled(HIDE_BUTTON);
    }

    /**
     * Injection point: the chat modes the button goes through, from Twitch's list of all of them (enum constants
     * Hidden, Column and OneChat). With the switch on, the modes unchecked under Chat switching shortcut are left
     * out, in Twitch's order. Twitch's list comes back when fewer than two modes would be left, as its own
     * double-tap falls back to every mode.
     */
    public static List<?> buttonModes(List<?> all) {
        if (all == null || !Settings.isEnabled(SELECTED_MODES)) return all;
        try {
            Context context = TwitchContext.application();
            if (context == null) return all;
            SharedPreferences preferences = context.getSharedPreferences(TWITCH_PREFERENCES, Context.MODE_PRIVATE);
            List<Object> selected = new ArrayList<>(all.size());
            for (Object mode : all) {
                String key = mode instanceof Enum ? shortcutKey(((Enum<?>) mode).name()) : null;
                if (key == null) return all;
                if (preferences.getBoolean(key, true)) selected.add(mode);
            }
            return selected.size() < 2 ? all : selected;
        } catch (RuntimeException e) {
            // A checkbox stored as another type: keep Twitch's list.
            Logger.d("chat mode button: " + e);
            return all;
        }
    }

    /** The preference behind a chat mode's Chat switching shortcut checkbox, or null for a mode Lurk doesn't know. */
    static String shortcutKey(String mode) {
        switch (mode) {
            case "OneChat":
                return "pref_chat_switching_shortcut_chat_overlay_checkbox";
            case "Column":
                return "pref_chat_switching_shortcut_chat_overlay_column_chat";
            case "Hidden":
                return "pref_chat_switching_shortcut_chat_overlay_no_chat";
            default:
                return null;
        }
    }
}
