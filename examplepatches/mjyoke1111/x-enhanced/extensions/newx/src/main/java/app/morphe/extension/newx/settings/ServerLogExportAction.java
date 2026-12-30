package app.morphe.extension.newx.settings;

import android.app.Activity;
import android.content.Context;

import java.lang.ref.WeakReference;
import java.util.List;

import app.morphe.extension.crimera.logging.LogExporter;
import app.morphe.extension.crimera.settings.SettingsActionHandler;
import app.morphe.extension.shared.StringRef;
import app.morphe.extension.shared.Utils;

public final class ServerLogExportAction implements SettingsActionHandler {
    private static final LogExporter EXPORTER = new LogExporter(
            "X Enhanced server logs",
            "x-enhanced-server-logs.txt",
            "(No server errors were captured.)"
    );

    @Override
    public void run(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        Context appContext = activity.getApplicationContext();
        WeakReference<Activity> activityRef = new WeakReference<>(activity);
        List<String> entries = NewXLogger.snapshotServerLogs();
        Thread exporter = new Thread(
                () -> export(appContext, activityRef, entries),
                "piko-newx-server-log-export"
        );
        exporter.setDaemon(true);
        exporter.start();
    }

    private static void export(
            Context appContext,
            WeakReference<Activity> activityRef,
            List<String> entries
    ) {
        try {
            EXPORTER.write(appContext, entries);
            showToast(activityRef, "piko_newx_server_logs_saved");
        } catch (Exception exception) {
            NewXLogger.printException(() -> "Failed to export NewX server logs", exception);
            showToast(activityRef, "piko_newx_server_logs_save_failed");
        }
    }

    private static void showToast(WeakReference<Activity> activityRef, String resourceName) {
        Activity activity = activityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                Utils.showToastShort(StringRef.str(resourceName));
            }
        });
    }
}
