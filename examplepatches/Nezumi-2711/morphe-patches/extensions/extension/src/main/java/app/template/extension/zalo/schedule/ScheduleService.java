package app.template.extension.zalo.schedule;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/** Keeps the process alive while due messages are sent. Started by the alarm or by "Send now". */
public final class ScheduleService extends Service {
    private static final String EXTRA_ID = "id";

    static Intent sendNow(Context context, String id) {
        return new Intent(context, ScheduleService.class).setAction("send." + id).putExtra(EXTRA_ID, id);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            startForeground(ScheduleNotifier.ID_RUNNING, ScheduleNotifier.running(this));
        } catch (RuntimeException refused) {
            NezumiLog.e(Patch.SCHEDULE_MESSAGES, "ScheduleService", "foreground refused", refused);
        }
        String id = intent == null ? null : intent.getStringExtra(EXTRA_ID);
        Context context = getApplicationContext();
        new Thread(() -> {
            try {
                if (id != null) ScheduleRunner.force(context, id);
                ScheduleRunner.run(context);
            } finally {
                stopSelf(startId);
            }
        }, "nezumi-schedule").start();
        return START_NOT_STICKY;
    }
}
