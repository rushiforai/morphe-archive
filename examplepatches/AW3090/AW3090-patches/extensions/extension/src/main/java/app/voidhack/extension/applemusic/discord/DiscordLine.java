package app.voidhack.extension.applemusic.discord;

import android.content.SharedPreferences;

public enum DiscordLine {
    NAME("playback_label", DiscordActivity.DEFAULT_NAME),
    DETAILS("details_format", "{title}"),
    STATE("state_format", "{artist}"),
    LARGE_TEXT("large_text_format", "{album}"),
    SMALL_TEXT("small_text_format", "{status}");

    public final String key;
    public final String initial;

    DiscordLine(String key, String initial) {
        this.key = key;
        this.initial = initial;
    }

    public String read(SharedPreferences prefs) {
        return prefs.getString(key, initial);
    }

    public void save(SharedPreferences.Editor editor, String value) {
        value = value.trim();
        if (value.equals(initial) || (this == NAME && value.isEmpty())) editor.remove(key);
        else editor.putString(key, value);
    }
}
