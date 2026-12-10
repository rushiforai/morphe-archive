package app.morphe.extension.syncforreddit.ui.feedback.record;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.ref.WeakReference;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Properties;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.settings.BaseSettings;

/**
 * Recording what happens, so a problem can be reported with what the app said while it happened.
 *
 * <p>While a recording runs, everything that writes to the log is turned up: Sync's own logging,
 * which its build had emptied and which this bundle hands back to the log for the duration,
 * and this bundle's detailed logging. Both go back to what they were when it stops.
 *
 * <p>A recording survives the app being taken down. What it was doing is noted in a file, and
 * the next start reads what the log still holds — which includes the crash, since the log is
 * kept by Android rather than by the process — and offers to send it.
 *
 * @noinspection unused
 */
public final class Recording {
    /** Where a recording's files are kept until they are sent or thrown away. */
    private static final String FOLDER = "sync_up_report";

    /** What is noted while a recording runs, read again if the app does not come back. */
    private static final String NOTE = "sync_up_recording.properties";

    /** Long enough to make most problems happen, short enough that nobody forgets one. */
    private static final long LONGEST_MS = 10 * 60 * 1000;

    /** The answer to asking Android to record the screen. Under 65536, so it reaches us. */
    static final int SCREEN_ANSWER = 0x5C09;

    private static final int NOTIFICATIONS_ANSWER = 0x5C0A;

    private static final String TAG = "SyncUp";

    /** Whether to send Sync's own logging to the log: read on every one of its lines. */
    private static volatile boolean recording;

    @Nullable
    private static volatile File session;

    @Nullable
    private static volatile LogTail tail;

    private static volatile long startedAt;

    private static volatile boolean withSettings;

    private static volatile boolean screenRecorded;

    @Nullable
    private static volatile Boolean debugBefore;

    @Nullable
    private static Thread.UncaughtExceptionHandler before;

    private static final Handler main = new Handler(Looper.getMainLooper());

    private static final Runnable tooLong = () -> {
        Logger.printInfo(() -> "record: ten minutes is as long as a recording runs");
        Context context = app.morphe.extension.shared.Utils.getContext();
        if (context != null) {
            stop(context);
        }
    };

    private Recording() {}

    // region Asked by the rest of the app.

    public static boolean isRecording() {
        return recording;
    }

    static long startedAt() {
        return startedAt == 0 ? System.currentTimeMillis() : startedAt;
    }

    /** Called in place of Sync's own logging, which its build had emptied. */
    public static void syncSays(@Nullable String tag, @Nullable String said) {
        if (!recording) {
            return;
        }
        Log.d(tag == null ? "Sync" : "Sync/" + tag, said == null ? "null" : said);
    }

    /** Called where Sync hands an exception to its crash reporting. */
    public static void syncFailed(@Nullable Throwable failure) {
        if (!recording || failure == null) {
            return;
        }
        Log.w("Sync", "Sync caught this", failure);
    }

    // endregion

    // region Starting and stopping.

    /**
     * Starts a recording.
     *
     * @param screen   Whether to ask Android to record the screen as well.
     * @param settings Whether the reader's settings go with it, cleaned.
     */
    public static void start(Activity activity, boolean screen, boolean settings) {
        if (recording || activity == null) {
            return;
        }
        try {
            File folder = folder(activity, true);
            if (folder == null) {
                Logger.printInfo(() -> "record: nowhere to keep a recording");
                return;
            }
            session = folder;
            startedAt = System.currentTimeMillis();
            withSettings = settings;
            screenRecorded = false;

            debugBefore = BaseSettings.DEBUG.get();
            BaseSettings.DEBUG.save(true);
            recording = true;
            note(activity);

            LogTail following = new LogTail(new File(folder, "log.txt"));
            tail = following;
            following.start();
            Log.i(TAG, "Recording started. " + app.morphe.extension.syncforreddit.ui.feedback.Diagnostics.of(activity).replace('\n', ' '));

            catchCrashes();
            main.postDelayed(tooLong, LONGEST_MS);
            StopButton.showOn(activity);

            // Asked one at a time. Android only delivers its answer about the screen once the
            // app is back in front, so a notification prompt stacked on top of it held that
            // answer back until it was dealt with, and the screen did not start recording until
            // then — measured on a fresh install.
            if (!screen) {
                askForNotifications(activity);
            }
            activity.startService(new Intent(activity, RecordingService.class)
                    .setAction(RecordingService.START));

            if (screen) {
                MediaProjectionManager projections = (MediaProjectionManager)
                        activity.getSystemService(Context.MEDIA_PROJECTION_SERVICE);
                // The whole screen, where Android would otherwise offer to share one app: it
                // cannot share this one. Choosing Sync Testing there was measured to stop the
                // recording at once, as "failing to set ContentRecordingSession" with no task to
                // attach to, which left a recording with no video and nothing said about why.
                Intent asking = Build.VERSION.SDK_INT >= 34
                        ? projections.createScreenCaptureIntent(
                                android.media.projection.MediaProjectionConfig
                                        .createConfigForDefaultDisplay())
                        : projections.createScreenCaptureIntent();
                activity.startActivityForResult(asking, SCREEN_ANSWER);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not start: " + ex);
            stop(activity);
        }
    }

    /** Called where an activity is told what another app answered. */
    public static void whatCameBack(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode != SCREEN_ANSWER) {
            return;
        }
        Logger.printDebug(() -> "record: Android answered " + resultCode + " about the screen");
        try {
            Context context = app.morphe.extension.shared.Utils.getContext();
            if (context == null || !recording) {
                return;
            }
            // Once the screen has come back to the front, which it has not quite yet: the
            // answer is delivered just before it resumes.
            main.postDelayed(() -> {
                Activity front = inFront();
                if (front != null) {
                    askForNotifications(front);
                }
            }, 300);
            if (resultCode != Activity.RESULT_OK || data == null) {
                Log.i(TAG, "The screen was not recorded: Android was told no.");
                return;
            }
            context.startService(new Intent(context, RecordingService.class)
                    .setAction(RecordingService.SCREEN)
                    .putExtra(RecordingService.CODE, resultCode)
                    .putExtra(RecordingService.DATA, data));
        } catch (Throwable ex) {
            // This runs inside the app's own onActivityResult, where a throw takes the screen
            // down with it.
            Logger.printInfo(() -> "record: could not start the screen recording: " + ex);
        }
    }

    /** Stops the recording, and offers what was recorded. */
    public static void stop(Context context) {
        if (!recording) {
            return;
        }
        recording = false;
        main.removeCallbacks(tooLong);
        main.post(StopButton::hideEverywhere);
        Log.i(TAG, "Recording stopped.");
        RecordingService.finish();

        LogTail following = tail;
        tail = null;
        File folder = session;
        boolean settings = withSettings;
        Boolean debug = debugBefore;
        debugBefore = null;
        letCrashesBe();
        forget(context);

        new Thread(() -> {
            if (following != null) {
                following.halt();
                following.joined();
            }
            if (debug != null) {
                BaseSettings.DEBUG.save(debug);
            }
            if (folder != null) {
                Finished.offer(context, folder, settings, false);
            }
        }, "sync-up-record-stop").start();
    }

    /** Writes what the log holds now and offers it, without a recording having run. */
    public static void whatJustHappened(Context context) {
        if (recording || context == null) {
            return;
        }
        new Thread(() -> {
            File folder = folder(context, true);
            if (folder == null) {
                return;
            }
            Log.i(TAG, "Saving what just happened. "
                    + app.morphe.extension.syncforreddit.ui.feedback.Diagnostics.of(context).replace('\n', ' '));
            if (LogTail.asItStands(new File(folder, "log.txt"), false)) {
                Finished.offer(context, folder, true, false);
            }
        }, "sync-up-record-now").start();
    }

    // endregion

    // region The screen file.

    @Nullable
    static File screenFile() {
        File folder = session;
        return folder == null ? null : new File(folder, "screen.mp4");
    }

    static void screenStarted() {
        screenRecorded = true;
        Context context = app.morphe.extension.shared.Utils.getContext();
        if (context != null) {
            OnScreen.startHiding(context);
        }
        Log.i(TAG, "The screen is being recorded from here. Its first second is this moment.");
    }

    static void screenEnded() {
        OnScreen.stopHiding();
        Log.i(TAG, "The screen recording ended here.");
    }

    // endregion

    // region After the app was taken down.

    /**
     * Called as the app starts. Watches which screen is in front, so that what is offered at
     * the end is shown where it can be seen, and picks up a recording the app did not live to
     * finish.
     */
    public static void atStart(Context context) {
        try {
            Context app = context.getApplicationContext() == null
                    ? context : context.getApplicationContext();
            if (app instanceof Application) {
                ((Application) app).registerActivityLifecycleCallbacks(new Watching());
            }
            Properties noted = noted(app);
            if (noted == null) {
                return;
            }
            new Thread(() -> pickUp(app, noted), "sync-up-record-after").start();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "record: could not look for an unfinished recording: " + ex);
        }
    }

    private static void pickUp(Context context, Properties noted) {
        forget(context);
        String debug = noted.getProperty("debug");
        if (debug != null) {
            BaseSettings.DEBUG.save(Boolean.valueOf(debug));
        }
        String path = noted.getProperty("folder");
        File folder = path == null ? null : new File(path);
        if (folder == null || !folder.isDirectory()) {
            return;
        }
        Logger.printInfo(() -> "record: Sync closed while recording; offering what was kept");
        LogTail.asItStands(new File(folder, "log.txt"), true);
        Finished.offer(context, folder, Boolean.parseBoolean(noted.getProperty("settings")),
                true);
    }

    private static void note(Context context) {
        File folder = session;
        if (folder == null) {
            return;
        }
        Properties noting = new Properties();
        noting.setProperty("folder", folder.getPath());
        noting.setProperty("started", String.valueOf(startedAt));
        noting.setProperty("settings", String.valueOf(withSettings));
        if (debugBefore != null) {
            noting.setProperty("debug", String.valueOf(debugBefore));
        }
        try {
            FileOutputStream out = new FileOutputStream(new File(context.getFilesDir(), NOTE));
            try {
                noting.store(out, null);
            } finally {
                out.close();
            }
        } catch (Exception ex) {
            Logger.printInfo(() -> "record: could not note the recording: " + ex);
        }
    }

    @Nullable
    private static Properties noted(Context context) {
        File file = new File(context.getFilesDir(), NOTE);
        if (!file.isFile()) {
            return null;
        }
        Properties noted = new Properties();
        try {
            FileInputStream in = new FileInputStream(file);
            try {
                noted.load(in);
            } finally {
                in.close();
            }
            return noted;
        } catch (Exception ex) {
            file.delete();
            return null;
        }
    }

    private static void forget(Context context) {
        try {
            new File(context.getFilesDir(), NOTE).delete();
        } catch (Throwable ignored) {
            // Nothing noted.
        }
    }

    private static void catchCrashes() {
        before = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, failure) -> {
            try {
                StringWriter trace = new StringWriter();
                failure.printStackTrace(new PrintWriter(trace));
                Log.e(TAG, "Sync is closing because of this, on " + thread.getName() + ":\n"
                        + trace);
                File folder = session;
                if (folder != null) {
                    FileOutputStream out = new FileOutputStream(new File(folder, "crash.txt"));
                    try {
                        out.write(trace.toString().getBytes("UTF-8"));
                    } finally {
                        out.close();
                    }
                }
            } catch (Throwable ignored) {
                // Whatever happens here, the app's own handler still runs.
            }
            Thread.UncaughtExceptionHandler then = before;
            if (then != null) {
                then.uncaughtException(thread, failure);
            }
        });
    }

    private static void letCrashesBe() {
        Thread.setDefaultUncaughtExceptionHandler(before);
        before = null;
    }

    // endregion

    /** A folder for one recording, emptying out whatever an earlier one left. */
    @Nullable
    static File folder(Context context, boolean fresh) {
        File parent = parent(context);
        if (fresh) {
            File[] old = parent.listFiles();
            if (old != null) {
                for (File each : old) {
                    remove(each);
                }
            }
        }
        String stamp = new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
        File folder = new File(parent, stamp);
        return folder.isDirectory() || folder.mkdirs() ? folder : null;
    }

    /**
     * Where recordings are kept: the app's external files, not its cache.
     *
     * <p><b>Sync clears its cache by itself</b>, and a recording kept there was gone within
     * seconds of being made on a copy that had just been installed — measured, the folder
     * deleted between the files being written and the reader choosing what to do with them.
     * The files folder is under the external storage root the app's own file provider
     * publishes, so the files can still be handed to another app.
     */
    static File parent(Context context) {
        File files = context.getExternalFilesDir(null);
        if (files == null) {
            files = context.getFilesDir();
        }
        return new File(files, FOLDER);
    }

    static void remove(File file) {
        File[] inside = file.listFiles();
        if (inside != null) {
            for (File each : inside) {
                remove(each);
            }
        }
        file.delete();
    }

    private static void askForNotifications(Activity activity) {
        if (Build.VERSION.SDK_INT < 33) {
            return;
        }
        String asking = "android.permission.POST_NOTIFICATIONS";
        if (activity.checkSelfPermission(asking) != PackageManager.PERMISSION_GRANTED) {
            // Without it the Stop button is not on the screen, and the settings row is the only
            // way to stop. Asked once, as the recording starts; refusing changes nothing else.
            activity.requestPermissions(new String[]{asking}, NOTIFICATIONS_ANSWER);
        }
    }

    // region Which screen is in front.

    @Nullable
    private static volatile WeakReference<Activity> inFront;

    @Nullable
    static Activity inFront() {
        WeakReference<Activity> held = inFront;
        return held == null ? null : held.get();
    }

    private static final class Watching implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(Activity activity) {
            inFront = new WeakReference<>(activity);
            OnScreen.inFront(activity);
            try {
                OnScreen.watch(activity.getWindow().getDecorView());
            } catch (Throwable ignored) {
                // No window yet, which the next screen to come to the front will have.
            }
            RecordScreen.refresh();
            RecordingService.showIfAllowedNow();
            StopButton.showOn(activity);
            Finished.whenInFront(activity);
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (inFront() == activity) {
                inFront = null;
            }
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle state) {
            OnScreen.created(activity);
        }

        @Override
        public void onActivityStarted(Activity activity) {}

        @Override
        public void onActivityStopped(Activity activity) {}

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle state) {}

        @Override
        public void onActivityDestroyed(Activity activity) {
            OnScreen.destroyed(activity);
            StopButton.gone(activity);
        }
    }

    // endregion
}
