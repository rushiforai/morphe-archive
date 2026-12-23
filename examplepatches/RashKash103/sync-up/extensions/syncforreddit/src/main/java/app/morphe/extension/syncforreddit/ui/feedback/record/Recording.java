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
    private static final long LONGEST_MS = 30 * 60 * 1000;

    /** How long a recording goes on after the reader says the problem just happened. */
    static final long AFTER_HAPPENED_MS = 10_000;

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

    /** When the screen began to be recorded, so a video cut short can say how long it is. */
    private static volatile long screenStartedAt;

    /**
     * What to tell the reader where the video stopped while the log went on, or null where it
     * has not. Without it the Stop button and the notification went on counting as though the
     * video were still running, and the video turned out shorter than the recording.
     */
    @Nullable
    private static volatile String screenCut;

    /** When the screen stopped being recorded, or 0 while it still is or never was. */
    private static volatile long screenEndedAt;

    /**
     * Whether the video has begun dropping its oldest part, so that what is kept is the last
     * minute or so rather than everything since the start. Said on the button and in the
     * notification from then on, so nobody records for three minutes expecting three minutes.
     */
    private static volatile boolean rolling;

    /** When the reader said the problem just happened, or 0. */
    private static volatile long happenedAt;

    private static final Runnable afterHappened = () -> {
        Context context = app.morphe.extension.shared.Utils.getContext();
        if (context != null) {
            stop(context);
        }
    };

    @Nullable
    private static volatile Boolean debugBefore;

    @Nullable
    private static Thread.UncaughtExceptionHandler before;

    private static final Handler main = new Handler(Looper.getMainLooper());

    private static final Runnable tooLong = () -> {
        Logger.printInfo(() -> "record: thirty minutes is as long as a recording runs");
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
            screenCut = null;
            screenEndedAt = 0;
            happenedAt = 0;
            rolling = false;

            debugBefore = BaseSettings.DEBUG.get();
            BaseSettings.DEBUG.save(true);
            recording = true;
            note(activity);

            LogTail following = new LogTail(new File(folder, "log.txt"), startedAt);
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
                screenFailed("Android was told no");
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
            screenFailed("it could not be started");
        }
    }

    /** Stops the recording, and offers what was recorded. */
    public static void stop(Context context) {
        if (!recording) {
            return;
        }
        recording = false;
        main.removeCallbacks(tooLong);
        main.removeCallbacks(afterHappened);
        main.post(StopButton::hideEverywhere);
        Log.i(TAG, "Recording stopped.");
        RecordingService.finish();

        LogTail following = tail;
        tail = null;
        File folder = session;
        boolean settings = withSettings;
        String cut = screenCut;
        long happened = happenedAt;
        long span = screenStartedAt == 0 ? -1
                : (screenEndedAt == 0 ? System.currentTimeMillis() : screenEndedAt)
                        - screenStartedAt;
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
                Finished.offer(context, folder, settings, false, cut,
                        moment(happened, screenEndedAt), span);
            }
        }, "sync-up-record-stop").start();
    }

    /**
     * The reader saying the problem has just happened: the recording goes on for a few seconds
     * more, so the video shows what came straight after, and then stops by itself.
     */
    public static void happened(@Nullable Context context) {
        if (!recording || happenedAt != 0) {
            return;
        }
        happenedAt = System.currentTimeMillis();
        Log.i(TAG, "You tapped Done here. Recording goes on for "
                + AFTER_HAPPENED_MS / 1000 + " seconds more.");
        main.postDelayed(afterHappened, AFTER_HAPPENED_MS);
        main.post(StopButton::screenStopped);
        RecordingService.update();
    }

    /** Called as the first of the video's oldest pieces is let go of. */
    static void videoRolling() {
        if (!recording || rolling) {
            return;
        }
        rolling = true;
        Log.i(TAG, "The video is keeping the last minute or so from here on.");
        main.post(StopButton::screenStopped);
        RecordingService.update();
    }

    /** @return Whether only the last minute or so of the video is being kept now. */
    static boolean rolling() {
        return recording && rolling;
    }

    /** @return Whether the reader has said the problem happened and the end is coming. */
    static boolean finishing() {
        return recording && happenedAt != 0;
    }

    /**
     * @return How far before the end of the video the reader said it happened, in
     *         milliseconds, -1 where they did not, or -2 where it was after the video ended.
     */
    private static long moment(long happened, long videoEnded) {
        if (happened == 0) {
            return -1;
        }
        if (videoEnded == 0) {
            // The video ended with the recording, which is now.
            return Math.max(0, System.currentTimeMillis() - happened);
        }
        return happened > videoEnded ? -2 : videoEnded - happened;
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

    /** @return The folder the screen's pieces are written into, or null. */
    @Nullable
    static File screenFolder() {
        return session;
    }

    static void screenStarted() {
        screenRecorded = true;
        screenStartedAt = System.currentTimeMillis();
        Context context = app.morphe.extension.shared.Utils.getContext();
        if (context != null) {
            OnScreen.startHiding(context);
        }
        Log.i(TAG, "The screen is being recorded from here. The video keeps the last minute or "
                + "so before the recording stops.");
    }

    static void screenEnded() {
        screenEndedAt = System.currentTimeMillis();
        OnScreen.stopHiding();
        Log.i(TAG, "The screen recording ended here.");
    }

    /**
     * Called where the video stopped while the recording goes on, so that everything showing
     * the recording says the video has stopped.
     *
     * @param why How it stopped, finishing the sentence "The video stopped at 1:10, ...".
     * @return What to tell the reader, or null where the recording itself has stopped.
     */
    @Nullable
    static String screenCutShort(String why) {
        if (!recording || !screenRecorded) {
            return null;
        }
        long seconds = Math.max(0, System.currentTimeMillis() - screenStartedAt) / 1000;
        String said = String.format(Locale.US, "The video stopped at %d:%02d, %s.",
                seconds / 60, seconds % 60, why);
        screenCut = said;
        Log.i(TAG, said + " The log goes on.");
        main.post(StopButton::screenStopped);
        RecordingService.logOnly(said);
        return said;
    }

    /**
     * Called where the screen was asked for and is not being recorded at all, which looked
     * exactly like a recording that was running until the files came out without a video.
     *
     * @param why Finishing the sentence "The screen is not being recorded: ...".
     * @return What to tell the reader, or null where the recording itself has stopped.
     */
    @Nullable
    static String screenFailed(String why) {
        if (!recording) {
            return null;
        }
        String said = "The screen is not being recorded: " + why + ".";
        screenCut = said;
        Log.i(TAG, said + " The log goes on.");
        main.post(StopButton::screenStopped);
        RecordingService.logOnly(said);
        return said;
    }

    /** @return What the reader was told where the video stopped early, or null. */
    @Nullable
    static String screenCut() {
        return screenCut;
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
        // The opening and both halves first, since what follows is appended to the file.
        new LogTail(new File(folder, "log.txt")).joined();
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
        public void onActivityStarted(Activity activity) {
            OnScreen.started(activity);
        }

        @Override
        public void onActivityStopped(Activity activity) {
            OnScreen.stopped(activity);
        }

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
