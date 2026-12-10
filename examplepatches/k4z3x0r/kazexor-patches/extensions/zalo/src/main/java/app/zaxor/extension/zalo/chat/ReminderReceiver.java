/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;

/**
 * Non-exported local alarm receiver for {@link MessageReminders}.
 * Registered with {@code android:exported="false"} by {@code LocalMessageReminderPatch}.
 * Uses {@link #goAsync()} so disk I/O never blocks the main thread on alarm wakeup.
 */
public final class ReminderReceiver extends BroadcastReceiver {
    private static final String TAG = "ReminderReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) return;
        if (!MessageReminders.ACTION_FIRE_REMINDER.equals(intent.getAction())) return;
        String reminderId = intent.getStringExtra(MessageReminders.EXTRA_REMINDER_ID);
        if (!MessageReminders.isValidReminderId(reminderId)) return;
        String accountSuffix = intent.getStringExtra(MessageReminders.EXTRA_ACCOUNT_SUFFIX);
        PendingResult pendingResult = goAsync();
        try {
            MessageReminders.onAlarmFiredAsync(context.getApplicationContext(), reminderId, accountSuffix, pendingResult);
        } catch (Throwable failure) {
            ZaxorLog.w(Patch.LOCAL_MESSAGE_REMINDERS, TAG, "onReceive failed", failure);
            if (pendingResult != null) {
                try { pendingResult.finish(); } catch (Throwable ignored) { }
            }
        }
    }
}
