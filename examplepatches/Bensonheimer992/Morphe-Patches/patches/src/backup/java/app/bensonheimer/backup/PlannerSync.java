package app.bensonheimer.backup;

import android.app.Application;
import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.text.DateFormat;
import java.util.Date;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static app.bensonheimer.backup.SyncSettings.OFF;
import static app.bensonheimer.backup.SyncSettings.RECEIVER;
import static app.bensonheimer.backup.SyncSettings.SENDER;

/** All configuration changes and transfers share one queue, independent of the settings activity. */
public final class PlannerSync extends JobService {
    private static final int JOB = 0x53504441;
    private static final ScheduledExecutorService queue = Executors.newSingleThreadScheduledExecutor();
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static Application app;
    private static volatile SyncSettings settings;
    private static WeakReference<TextView> statusView = new WeakReference<>(null);
    private static String detail = "";
    private static Future<?> edit;
    private Future<?> job;

    public static void start(Application application) {
        app = application;
        SyncSettings initial = new SyncSettings(app);
        try {
            initial.load();
        } catch (IOException | RuntimeException e) {
            initial = new SyncSettings(app);
            detail = "Unable to load WebDAV settings. Set up sync again.";
        }
        settings = initial;
        queue.execute(() -> {
            clean(staging());
            schedule();
        });
    }

    static SyncSettings settings() { return settings; }

    static boolean receiving() {
        return settings != null && RECEIVER.equals(settings.role());
    }

    public static void onOpen() {
        if (settings != null && !OFF.equals(settings.role())) queue.execute(() -> sync(false));
    }

    private static boolean live(PlannerData.Database db) {
        return db.getPath().endsWith("/realm-db/planner-db.realm");
    }

    public static boolean rejectEdit(PlannerData.Database db, Object callback) {
        if (!receiving() || !(callback instanceof PlannerData.Edit) || !live(db)) return false;
        ((PlannerData.Edit) callback).rejectEdit();
        toast("Receiver is read-only. Make changes on the sender.");
        return true;
    }

    // The commit guard also covers a device switching roles mid-transaction.
    // Only the separate synchronous replacement can write on a receiver.
    public static void finishTransaction(PlannerData.Database db, Object callback) {
        SyncSettings current = settings;
        if (current == null || OFF.equals(current.role()) || !live(db)) {
            db.commitSync();
            return;
        }
        if (RECEIVER.equals(current.role())) {
            db.cancelSync();
            return;
        }
        db.commitSync();
        if (callback instanceof PlannerData.Edit && current.edits()) afterEdit(current);
    }

    private static synchronized void afterEdit(SyncSettings current) {
        if (edit != null) edit.cancel(false);
        edit = queue.schedule(() -> {
            if (current == settings && SENDER.equals(current.role()) && current.edits()) sync(false);
        }, 3, TimeUnit.SECONDS);
    }

    static WebDav client(WebDavPath path, String user, String password) throws IOException {
        return new WebDav(path.url, authorization(path.root, user, password));
    }

    static String authorization(String root, String user, String password) throws IOException {
        if (password.isEmpty()) {
            SyncSettings current = settings;
            if (!current.canReuse(root, user)) throw new IOException("Enter an app password.");
            try {
                password = current.password();
            } catch (GeneralSecurityException | RuntimeException e) {
                throw new IOException("Enter the app password again.");
            }
        }
        return "Basic " + SyncSettings.encode((user + ":" + password).getBytes(StandardCharsets.UTF_8));
    }

    static void configure(String role, WebDavPath path, String user, String password, int minutes, boolean edits,
                          String confirmedTag) {
        SyncSettings previous = settings;
        boolean timingOnly = previous.timingOnly(role, path, user, password, minutes, edits);
        display("Saving…");
        queue.execute(() -> {
            if (previous != settings) {
                error("Settings changed. Open Sync settings again.", true);
                return;
            }
            SyncSettings changed = new SyncSettings(app);
            try {
                if (OFF.equals(role)) {
                    changed.forget();
                } else {
                    if (!OFF.equals(previous.role())) changed.load();
                    changed.configure(role, path, user, password, minutes, edits,
                            timingOnly ? previous.tag() : confirmedTag);
                }
                settings = changed;
                app.getSharedPreferences("planner-webdav", 0).edit().clear().apply();
                schedule();
                if (OFF.equals(role) || timingOnly) display("");
                else sync(true);
            } catch (GeneralSecurityException | IOException | RuntimeException e) {
                error("Could not save WebDAV settings. Check device storage and enter the app password again.", true);
            }
        });
    }

    static void syncNow() {
        if (OFF.equals(settings.role())) toast("Choose a device role in Sync settings first.");
        else queue.execute(() -> sync(true));
    }

    private static File staging() { return new File(app.getCacheDir(), "webdav-sync"); }

    private static void clean(File file) {
        // Includes the lock and management files created by the temporary Realm.
        File[] children = file.listFiles();
        if (children != null) for (File child : children) clean(child);
        file.delete();
    }

    private static void sync(boolean manual) {
        SyncSettings current = settings;
        if (OFF.equals(current.role())) return;
        display("Syncing…");
        File directory = staging();
        try {
            if (!directory.mkdir()) throw new IOException("Cannot create sync folder.");
            WebDav dav = client(current.path(), current.user(), "");
            SyncTransfer result = SyncTransfer.run((PlannerData.Host) app, dav, directory,
                    current.role(), current.tag(), current.revision());
            current.success(result.tag, result.revision);
            display("");
            if (manual) toast("WebDAV sync complete.");
        } catch (IOException e) {
            error(e.getMessage(), manual);
        } catch (RuntimeException e) {
            error("Check the School Planner file, app password and storage space.", manual);
        } finally {
            clean(directory);
        }
    }

    private static void schedule() {
        try {
            JobScheduler scheduler = (JobScheduler) app.getSystemService(JOB_SCHEDULER_SERVICE);
            if (OFF.equals(settings.role()) || settings.minutes() == 0) {
                scheduler.cancel(JOB);
                return;
            }
            long interval = TimeUnit.MINUTES.toMillis(settings.minutes());
            // Recreating a periodic job every time the app starts would defer it indefinitely.
            for (JobInfo pending : scheduler.getAllPendingJobs()) {
                if (pending.getId() == JOB && pending.getIntervalMillis() == interval) return;
            }
            JobInfo request = new JobInfo.Builder(JOB, new ComponentName(app, PlannerSync.class))
                    .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                    .setPeriodic(interval).setPersisted(true).build();
            if (scheduler.schedule(request) == JobScheduler.RESULT_SUCCESS) return;
        } catch (RuntimeException ignored) {
            // Foreground sync is still available when Android restricts jobs.
        }
        toast("Could not schedule background sync. Check Android background restrictions.");
    }

    @Override public boolean onStartJob(JobParameters params) {
        if (OFF.equals(settings.role()) || settings.minutes() == 0) return false;
        job = queue.submit(() -> {
            if (settings.minutes() != 0) sync(false);
            if (!Thread.currentThread().isInterrupted()) jobFinished(params, false);
        });
        return true;
    }

    @Override public boolean onStopJob(JobParameters params) {
        if (job != null) job.cancel(true);
        return true;
    }

    static void attach(TextView view) {
        statusView = new WeakReference<>(view);
        refresh();
    }

    private static void refresh() {
        TextView view = statusView.get();
        if (view == null) return;
        SyncSettings current = settings;
        String text = current.role();
        if (current.lastSync() != 0) {
            text += " · Last sync " + DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                    .format(new Date(current.lastSync()));
        }
        view.setText(detail.isEmpty() ? text : text + "\n" + detail);
    }

    private static void display(String message) {
        main.post(() -> {
            detail = message;
            refresh();
        });
    }

    private static void error(String reason, boolean manual) {
        String message = "Sync failed. " + (reason == null ? "Check your connection." : reason);
        display(message);
        if (manual) toast(message);
    }

    static void toast(String message) {
        main.post(() -> Toast.makeText(app, message, Toast.LENGTH_LONG).show());
    }
}
