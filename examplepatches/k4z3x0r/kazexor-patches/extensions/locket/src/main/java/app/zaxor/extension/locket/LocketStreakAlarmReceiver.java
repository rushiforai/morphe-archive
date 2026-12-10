/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketStreakAlarmReceiver.java
// Java / Android API 26+ / Non-root BroadcastReceiver firing evening Streak Guard reminders when Locket is closed

package app.zaxor.extension.locket;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Manifest-registered non-root {@link BroadcastReceiver} invoked by {@link android.app.AlarmManager}
 * at the user's configured evening Streak Guard hour so reminders still fire even when Locket has
 * not been opened that day.
 */
@SuppressWarnings("unused")
public final class LocketStreakAlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null) {
            return;
        }
        try {
            LocketPatchesSettings.init(context);
            LocketStreakGuard.onDailyAlarmTriggered(context);
        } catch (Throwable t) {
            LocketPatchesLogger.warn("StreakGuard", "Alarm receive failed: " + t.getMessage());
        }
    }
}
