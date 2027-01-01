package io.github.jibrilfr.truequeue.extension.settings;

import android.content.Context;
import android.content.SharedPreferences;

import io.github.jibrilfr.truequeue.extension.app.AppContext;
import io.github.jibrilfr.truequeue.extension.app.Preferences;

/** What the user can turn on and off. A feature that is off does nothing at all. */
public enum Feature {
    PERSONAL_QUEUE("personal_queue_enabled"),
    SWIPE_TO_QUEUE("swipe_to_queue_enabled"),
    PLAYLIST_SEARCH_BUTTON("playlist_search_button_enabled"),
    KEEP_SEARCH_KEYBOARD("keep_search_keyboard_enabled");

    /** Never change it, or the users lose their choice. */
    private final String key;
    private volatile Boolean isOn;

    Feature(String key) {
        this.key = key;
    }

    public boolean isOn() {
        Boolean known = isOn;
        if (known != null) return known;

        Context context = AppContext.get();
        if (context == null) return true;
        final boolean saved = Preferences.of(context).getBoolean(key, true);
        isOn = saved;
        return saved;
    }

    void set(Context context, boolean on) {
        isOn = on;
        SharedPreferences.Editor editor = Preferences.of(context).edit();
        editor.putBoolean(key, on).apply();
    }
}
