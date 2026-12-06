/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5671
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-02.
 * Modified by lavinhoque33, 2026-12-05.
 */

package app.morphe.extension.music.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.preference.Preference;
import android.util.AttributeSet;
import android.util.Pair;
import android.widget.LinearLayout;

import app.morphe.extension.music.patches.discordrpc.DiscordAuth;
import app.morphe.extension.music.patches.discordrpc.DiscordLoginDialog;
import app.morphe.extension.music.patches.discordrpc.DiscordRpcPatch;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.patches.glassmenus.GlassMenusPatch;
import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.ui.CustomDialog;
import app.morphe.extension.shared.utils.Utils;

/**
 * Logs in to Discord with OAuth2 in a WebView dialog, and logs out.
 */
@SuppressWarnings({"unused", "deprecation"})
public class DiscordAccountPreference extends Preference {

    /**
     * Updates the summary when the login completes, which happens after the login page closed.
     * Shared preferences keep listeners as weak references, so this field keeps it.
     */
    private final SharedPreferences.OnSharedPreferenceChangeListener accountListener = (preferences, key) -> {
        if (Settings.DISCORD_RPC_REFRESH_TOKEN.key.equals(key)
                || Settings.DISCORD_RPC_USER_NAME.key.equals(key)) {
            updateSummary();
        }
    };

    public DiscordAccountPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    public DiscordAccountPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public DiscordAccountPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public DiscordAccountPreference(Context context) {
        super(context);
        init();
    }

    private void init() {
        setSelectable(true);
        setPersistent(false);
        updateSummary();
        Setting.preferences.preferences.registerOnSharedPreferenceChangeListener(accountListener);
    }

    private void updateSummary() {
        final String summary;
        if (DiscordAuth.isLoggedIn()) {
            summary = str("morphe_music_discord_rpc_account_summary_logged_in", getUserName());
        } else if (DiscordRpcPatch.isDiscordAppInstalled()) {
            summary = str("morphe_music_discord_rpc_account_summary_discord_app");
        } else {
            summary = str("morphe_music_discord_rpc_account_summary_logged_out");
        }
        setSummary(summary);
    }

    private static String getUserName() {
        String name = Settings.DISCORD_RPC_USER_NAME.get();
        return name.isEmpty() ? "Discord" : name;
    }

    @Override
    protected void onClick() {
        if (!DiscordAuth.isLoggedIn()) {
            DiscordLoginDialog.show(getContext());
            return;
        }

        Pair<Dialog, LinearLayout> logOut = CustomDialog.create(
                getContext(),
                // Title.
                str("morphe_music_discord_rpc_account_title"),
                // Message.
                str("morphe_music_discord_rpc_account_summary_logged_in", getUserName()),
                // No EditText.
                null,
                // OK button text.
                str("morphe_music_scrobbling_log_out"),
                // OK button action.
                () -> {
                    DiscordAuth.logOut();
                    updateSummary();
                    DiscordRpcPatch.onSettingsChanged();
                    Utils.showToastShort(str("morphe_music_scrobbling_logged_out_toast"));
                },
                // Cancel button action.
                () -> {
                },
                // Neutral button text.
                null,
                // Neutral button action.
                null,
                // Dismiss dialog when onNeutralClick.
                true
        );
        // The glass panel when glass menus are on, otherwise the dialog keeps its solid fill.
        if (GlassMenusPatch.isPatchIncluded()) GlassMenusPatch.onSlideDialog(logOut.first, logOut.second, getContext());
        logOut.first.show();
    }
}
