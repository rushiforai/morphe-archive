package app.template.extension.zalo.schedule;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.buglog.Patch;

/** Inexact alarm, restart, app update and clock changes (all of them clear or move alarms), and "Discard". */
public final class ScheduleReceiver extends BroadcastReceiver {
    private static final String DISCARD = "discard.";

    static Intent discard(Context context, String id) {
        return new Intent(context, ScheduleReceiver.class).setAction(DISCARD + id);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        Context app = context.getApplicationContext();
        String action = String.valueOf(intent.getAction());
        PendingResult result = goAsync();
        new Thread(() -> {
            try {
                if (action.startsWith(DISCARD)) {
                    ScheduledMessage message = ScheduleStore.get(app, action.substring(DISCARD.length()));
                    if (message != null) ScheduleMessages.cancel(app, message);
                    return;
                }
                if (Intent.ACTION_TIMEZONE_CHANGED.equals(action) || Intent.ACTION_TIME_CHANGED.equals(action)) {
                    ScheduleRunner.clockChanged(app, ZaloEnv.currentAccount(Patch.SCHEDULE_MESSAGES));
                }
                if (!ScheduleStore.isEmpty(app)) ScheduleRunner.run(app);
            } finally {
                result.finish();
            }
        }, "nezumi-schedule").start();
    }
}
