package io.github.jibrilfr.truequeue.extension.settings;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.preference.ListPreference;
import android.preference.PreferenceFragment;
import android.preference.PreferenceScreen;
import android.preference.SwitchPreference;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;

import io.github.jibrilfr.truequeue.extension.app.AppResources;
import io.github.jibrilfr.truequeue.extension.app.Log;
import io.github.jibrilfr.truequeue.extension.queue.QueueKeeper;

/** Adds the settings to those of Morphe, if its patches are used too. */
@SuppressWarnings({"deprecation", "unused"})
public final class SettingsScreen {

    private static final String KEY = "truequeue_settings";

    private SettingsScreen() {
    }

    /** Hook: Morphe creates its settings. */
    public static void add(PreferenceFragment fragment) {
        try {
            Context context = fragment.getActivity();
            PreferenceScreen main = fragment.getPreferenceScreen();
            if (context == null || main == null || main.findPreference(KEY) != null) return;

            PreferenceScreen screen = fragment.getPreferenceManager().createPreferenceScreen(context);
            screen.setKey(KEY);
            screen.setPersistent(false);
            screen.setTitle(AppResources.text(context, "settings"));
            screen.setSummary(AppResources.text(context, "settings_summary"));
            if (hasPersonalQueue()) {
                addSwitch(screen, Feature.PERSONAL_QUEUE, "personal_queue");
                addLifetime(screen);
            }
            if (hasSwipeToQueue()) addSwitch(screen, Feature.SWIPE_TO_QUEUE, "swipe_to_queue");
            if (hasSearchButton()) addSwitch(screen, Feature.PLAYLIST_SEARCH_BUTTON, "playlist_search_button");
            if (hasSearchKeyboard()) addSwitch(screen, Feature.KEEP_SEARCH_KEYBOARD, "keep_search_keyboard");
            main.addPreference(screen);
        } catch (Exception ex) {
            Log.error("add failed", ex);
        }
    }

    private static void addSwitch(PreferenceScreen screen, Feature feature, String text) {
        Context context = screen.getContext();
        SwitchPreference preference = new SwitchPreference(context);
        preference.setKey("truequeue_" + text);
        // Saved by the feature.
        preference.setPersistent(false);
        preference.setTitle(AppResources.text(context, text));
        preference.setSummary(AppResources.text(context, text + "_summary"));
        preference.setChecked(feature.isOn());
        preference.setOnPreferenceChangeListener((changed, value) -> {
            feature.set(context, (boolean) value);
            if (feature == Feature.PERSONAL_QUEUE) QueueKeeper.turned((boolean) value);
            return true;
        });
        screen.addPreference(preference);
    }

    private static void addLifetime(PreferenceScreen screen) {
        Context context = screen.getContext();
        ListPreference preference = new ListPreference(context);
        preference.setKey("truequeue_lifetime");
        // Saved by the class of the setting.
        preference.setPersistent(false);
        preference.setTitle(AppResources.text(context, "lifetime"));
        preference.setDialogTitle(preference.getTitle());
        preference.setEntries(QueueLifetime.CHOICES.stream()
                .map(minutes -> readable(context, AppResources.text(context, "lifetime_" + minutes)))
                .toArray(CharSequence[]::new));
        preference.setEntryValues(QueueLifetime.CHOICES.stream().map(String::valueOf).toArray(String[]::new));
        final int saved = QueueLifetime.minutes(context);
        preference.setValue(String.valueOf(saved));
        preference.setSummary(lifetimeSummary(context, saved));
        preference.setOnPreferenceChangeListener((changed, value) -> {
            final int minutes = Integer.parseInt((String) value);
            QueueLifetime.set(context, minutes);
            preference.setSummary(lifetimeSummary(context, minutes));
            return true;
        });
        screen.addPreference(preference);
    }

    /** The lists of Android are black in the dark settings of Morphe, so the text gets the color of the titles. */
    private static CharSequence readable(Context context, String text) {
        TypedArray theme = context.obtainStyledAttributes(new int[]{android.R.attr.textColorPrimary});
        final int color = theme.getColor(0, Color.GRAY);
        theme.recycle();
        SpannableString colored = new SpannableString(text);
        colored.setSpan(new ForegroundColorSpan(color), 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return colored;
    }

    private static String lifetimeSummary(Context context, int minutes) {
        if (minutes == QueueLifetime.NEVER) return AppResources.text(context, "lifetime_summary_never");
        return AppResources.text(context, "lifetime_summary", AppResources.text(context, "lifetime_" + minutes));
    }

    /** The patch changes the value if it is applied. */
    private static boolean hasPersonalQueue() {
        return false;
    }

    /** The patch changes the value if it is applied. */
    private static boolean hasSwipeToQueue() {
        return false;
    }

    /** The patch changes the value if it is applied. */
    private static boolean hasSearchButton() {
        return false;
    }

    /** The patch changes the value if it is applied. */
    private static boolean hasSearchKeyboard() {
        return false;
    }
}
