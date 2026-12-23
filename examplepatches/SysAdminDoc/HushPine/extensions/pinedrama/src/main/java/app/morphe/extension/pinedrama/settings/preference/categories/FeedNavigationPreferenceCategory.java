/*
 * Copyright 2026 icysymmetra/tiktok-patches-for-morphe contributors
 * https://github.com/icysymmetra/tiktok-patches-for-morphe
 */
package app.morphe.extension.pinedrama.settings.preference.categories;

import android.content.Context;
import android.preference.PreferenceScreen;

import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import app.morphe.extension.pinedrama.settings.preference.TabSelectionPreference;
import app.morphe.extension.pinedrama.settings.preference.TogglePreference;

@SuppressWarnings("deprecation")
public class FeedNavigationPreferenceCategory extends ConditionalPreferenceCategory {
    public FeedNavigationPreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Feed tabs");
    }

    /** Whether this page has anything on it. The row into it asks the same question. */
    public static boolean isAvailable() {
        return SettingsStatus.feedTabsEnabled || SettingsStatus.keepFeedInPlaceEnabled
                || SettingsStatus.feedButtonsEnabled;
    }

    @Override
    public boolean getSettingsStatus() {
        return isAvailable();
    }

    @Override
    public void addPreferences(Context context) {
        if (SettingsStatus.feedTabsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Filter feed tabs",
                    "Choose which tabs above the feed stay visible. If only one is left, its name is "
                            + "hidden. If none would be left, they all stay.",
                    Settings.FEED_NAVIGATION
            ));
            addPreference(new TabSelectionPreference(
                    context,
                    Settings.FEED_NAVIGATION_TABS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Block new feed tabs",
                    "Hide tabs PineDrama adds later unless you allow them.",
                    Settings.FEED_NAVIGATION_BLOCK_NEW_TABS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the tab names above the feed",
                    "The tab names above the feed go away. Swiping between the tabs and the search "
                            + "button stay as they are. You can't hold a tab name to open HushPine "
                            + "settings then, so open them from Settings and privacy.",
                    Settings.HIDE_FEED_TAB_STRIP
            ));
            addPreference(new TogglePreference(
                    context,
                    "Filter bottom tabs",
                    "Choose which bottom tabs stay visible.",
                    Settings.BOTTOM_NAVIGATION
            ));
            addPreference(new TabSelectionPreference(
                    context,
                    Settings.BOTTOM_NAVIGATION_TABS,
                    true
            ));
            addPreference(new TogglePreference(
                    context,
                    "Block new bottom tabs",
                    "Hide bottom tabs PineDrama adds later unless you allow them.",
                    Settings.BOTTOM_NAVIGATION_BLOCK_NEW_TABS
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the unread badges on the bottom tabs",
                    "Hide the red counts and dots on every bottom tab. The inbox itself still shows "
                            + "what came in.",
                    Settings.HIDE_TAB_BADGES
            ));
        }
        if (SettingsStatus.feedButtonsEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Show PineDrama's feed buttons",
                    "Shows PineDrama's play, pause, previous and next buttons on the feed. PineDrama "
                            + "normally shows them only to people who use a screen reader. PineDrama "
                            + "can see when you use them.",
                    Settings.SHOW_FEED_BUTTONS
            ));
        }
        if (SettingsStatus.keepFeedInPlaceEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Keep the feed on a Home tap",
                    "A tap on Home, or on the tab you're already on at the top of the feed, no longer "
                            + "reloads the feed. The video you're on stays.",
                    Settings.KEEP_FOR_YOU_ON_TAB_TAP
            ));
            addPreference(new TogglePreference(
                    context,
                    "Keep the feed on a pull down",
                    "Pulling down at the top of the feed no longer reloads it.",
                    Settings.KEEP_FOR_YOU_ON_PULL_DOWN
            ));
        }
    }

}
