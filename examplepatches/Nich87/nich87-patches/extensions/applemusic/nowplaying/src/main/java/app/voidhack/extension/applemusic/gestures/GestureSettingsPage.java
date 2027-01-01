package app.voidhack.extension.applemusic.gestures;

import android.app.Activity;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.LinearLayout;

import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.settings.PatchSettings;

/** Settings for the Now Playing track and upward swipe gestures. */
public final class GestureSettingsPage extends SettingsPage {
    private final SharedPreferences preferences;
    private final LinearLayout choices;

    public GestureSettingsPage(Activity activity) {
        super(activity, PatchSettings.label(activity, "now_playing_gestures"), PatchSettings.backLabel(activity));
        preferences = PatchSettings.appearancePreferences(activity);
        LinearLayout body = createScrollBody();
        LinearLayout tracks = card();
        body.addView(tracks, cardParams());
        addSwitchRow(tracks, PatchSettings.label(activity, PatchSettings.SWIPE_TRACKS), null,
                preferences.getBoolean(PatchSettings.SWIPE_TRACKS, true),
                enabled -> preferences.edit().putBoolean(PatchSettings.SWIPE_TRACKS, enabled).apply());
        body.addView(sectionHeader(PatchSettings.label(activity, PatchSettings.SWIPE_UP)));
        choices = card();
        body.addView(choices, cardParams());
        showChoices(preferences.getString(PatchSettings.SWIPE_UP, "lyrics"));
    }

    private void showChoices(String selected) {
        choices.removeAllViews();
        for (String key : new String[]{"lyrics", "queue", "off"}) {
            if (choices.getChildCount() > 0) choices.addView(separator(), sepParams());
            View row = addRadioRow(choices, PatchSettings.label(activity, key), null, key.equals(selected), () -> {
                preferences.edit().putString(PatchSettings.SWIPE_UP, key).apply();
                showChoices(key);
            });
            row.setMinimumHeight(dp(48));
        }
    }
}
