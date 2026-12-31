/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.settings.preference;

import android.content.Context;
import android.preference.Preference;
import android.view.View;

import app.morphe.extension.shared.settings.preference.ImmediateAction;
import app.morphe.extension.pinedrama.privacy.AccountCleanup;
import app.morphe.extension.pinedrama.privacy.AccountCleanupSources.Kind;
import app.morphe.extension.pinedrama.settings.L10n;

/**
 * One of the Privacy page's removals (Hushfeed #332). A tap starts a short countdown with Cancel
 * rather than asking first; the removal then runs in the background with a count and Stop.
 */
@SuppressWarnings("deprecation")
public final class AccountCleanupPreference extends Preference implements ImmediateAction {
    static final String REPOSTS_KEY = "action_remove_reposts";
    static final String FAVORITES_KEY = "action_clear_favorites";
    static final String NOTIFICATIONS_KEY = "action_remove_notifications";

    @Override public boolean actsOnTap() {
        return true;
    }

    public AccountCleanupPreference(Context context, Kind kind) {
        super(context);
        // A key so the settings search can index this row; no Setting has it.
        switch (kind) {
            case REPOSTS:
                setKey(REPOSTS_KEY);
                setTitle(L10n.t(context, "Remove all reposts"));
                setSummary(L10n.t(context, "Removes every repost from your account one after another."));
                break;
            case NOTIFICATIONS:
                setKey(NOTIFICATIONS_KEY);
                setTitle(L10n.t(context, "Remove all notifications"));
                setSummary(L10n.t(context, "Deletes every notification on your Activity page one after another."));
                break;
            default:
                setKey(FAVORITES_KEY);
                setTitle(L10n.t(context, "Clear Favorites"));
                setSummary(L10n.t(context, "Removes every video from Favorites one after another. A date "
                        + "range goes by the video's post date."));
                break;
        }
        setOnPreferenceClickListener(preference -> {
            AccountCleanup.start(context, kind);
            return true;
        });
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        app.morphe.extension.pinedrama.Utils.setTitleAndSummaryColor(view);
    }
}
