/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.extension.tiktok.settings.preference;

import android.content.Context;
import android.preference.Preference;
import android.view.View;

import app.czyeru.extension.shared.Utils;
import app.czyeru.extension.tiktok.inbox.AutoStreak;
import app.czyeru.extension.tiktok.settings.L10n;
import app.czyeru.extension.tiktok.settings.Settings;

/**
 * Sends today's streak message at once, which also shows the setup works without waiting for
 * the time to come round. The daily one then waits for tomorrow.
 */
@SuppressWarnings("deprecation")
public final class SendStreakNowPreference extends Preference {

    public SendStreakNowPreference(Context context, Runnable afterSend) {
        super(context);
        // A key so the settings search can index this row; no Setting has it.
        setKey("action_send_streak_now");
        setTitle(L10n.t(context, "Send it now"));
        setSummary(L10n.t(context, "Sends today's message right away. The daily one then waits for tomorrow."));
        setOnPreferenceClickListener(preference -> {
            if (!Settings.AUTO_STREAK.get()) {
                Utils.showToastShort(L10n.t(context, "Turn on Keep a streak going first"));
                return true;
            }
            Utils.showToastShort(L10n.t(context, "Sending the message"));
            AutoStreak.sendNow(context, toast -> {
                Utils.showToastLong(toast);
                if (afterSend != null) afterSend.run();
            });
            return true;
        });
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        app.czyeru.extension.tiktok.Utils.setTitleAndSummaryColor(view);
    }
}
