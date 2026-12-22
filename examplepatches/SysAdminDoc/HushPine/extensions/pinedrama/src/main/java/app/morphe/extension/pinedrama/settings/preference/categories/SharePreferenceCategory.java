/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.settings.preference.categories;

import android.content.Context;
import android.preference.PreferenceScreen;

import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import app.morphe.extension.pinedrama.settings.preference.TogglePreference;

@SuppressWarnings("deprecation")
public final class SharePreferenceCategory extends ConditionalPreferenceCategory {
    public SharePreferenceCategory(Context context, PreferenceScreen screen) {
        super(context, screen);
        setTitle("Share sheet");
    }

    /** Whether this page has anything on it. The row into it asks the same question. */
    public static boolean isAvailable() {
        return SettingsStatus.shareSheetEnabled || SettingsStatus.duetStitchEnabled;
    }

    @Override
    public boolean getSettingsStatus() {
        return isAvailable();
    }

    @Override
    public void addPreferences(Context context) {
        // Share sheet tools, filtering the share model before the sheet builds its rows. The
        // actions HushPine adds (Save cover, Make sticker) join the finished row after that.
        if (SettingsStatus.shareSheetEnabled) {
            addPreference(new TogglePreference(context, "Hide sharing apps", "Hide the Share via row.", Settings.HIDE_SHARE_CHANNELS));
            addPreference(new TogglePreference(
                    context,
                    "Keep Repost",
                    "With Hide sharing apps on, Repost stays in the Share via row and only the apps go.",
                    Settings.KEEP_SHARE_REPOST
            ));
            addPreference(new TogglePreference(context, "Hide video actions", "Hide the actions row of the share sheet.", Settings.HIDE_SHARE_ACTIONS));
            addPreference(new TogglePreference(
                    context,
                    "Hide Not interested",
                    "Removes Not interested from the share sheet, so a stray press can't change what the feed shows you.",
                    Settings.HIDE_SHARE_NOT_INTERESTED
            ));
            addPreference(new TogglePreference(
                    context,
                    "Hide the Send to row",
                    "Hide the row of friends at the top of the share sheet.",
                    Settings.HIDE_SHARE_CONTACTS
            ));
        }
        // Duet and Stitch are entries in this sheet. The switch was on App's Player card.
        if (SettingsStatus.duetStitchEnabled) {
            addPreference(new TogglePreference(
                    context,
                    "Allow Duet and Stitch anyway",
                    "Shows the Duet and Stitch options even when the creator turned them off. "
                            + "PineDrama may still refuse to accept the result.",
                    Settings.ALLOW_DUET_AND_STITCH
            ));
            addPreference(new TogglePreference(
                    context,
                    "Allow Add to Story anyway",
                    "Shows Add to Story in the share sheet even when the creator "
                            + "turned off content reuse. PineDrama may still refuse to post it.",
                    Settings.ALLOW_ADD_TO_STORY
            ));
        }
    }
}
