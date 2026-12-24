package fr.josselinonduty.snapchat.tools;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Alarm receiver for the background Auto Snap / Auto Snap Streak / Auto-Sender run.
 *
 * Warm process: NativeSender (and the media package pipeline for photo Snaps) is already captured,
 * so the configured runner starts immediately.
 *
 * Cold process (after reboot / process death): Snapchat's native messaging session (ConversationManager,
 * MediaPackageManager, MediaResolver) is only created when the UI initializes its dependency graph.
 * The receiver therefore launches Snapchat's own main UI as an invisible (alpha 0) window while the
 * display is interactive and unlocked, waits for the native session to appear, runs the send, and
 * removes the invisible task again. No screen wake, no visible Snapchat UI.
 */
public final class AutoSnapReceiver extends BroadcastReceiver {
    private static final String TAG = "SnapTweaksAutoSnap";
    private static final String TAG_STREAK = "SnapTweaksAutoStreak";

    private interface Starter {
        void start(Context app, AutoSnapRunner.Callback callback);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (context == null || !AutoSnapScheduler.ACTION_RUN.equals(action)) return;
        final Context app = context.getApplicationContext();
        Prefs.init(app);

        final boolean streak = AutoStreak.isEnabled();
        final boolean streakSnap = streak && AutoStreak.KIND_SNAP.equals(AutoStreak.kind());
        final boolean photoMode = !streak && PhotoSnapRunner.isPhotoMode();
        final boolean photoHeadless = photoMode && "headless".equals(PhotoSnapRunner.engine());
        final boolean needMedia = streakSnap || photoHeadless;
        final String tag = streak ? TAG_STREAK : TAG;

        // The visible/stealth camera UI engines launch Snapchat's own activity themselves, so only
        // the headless engine and native senders need the invisible bootstrap window here.
        final PendingResult pending = goAsync();
        if (photoMode && !photoHeadless) {
            runPhotoUiMode(app, pending);
            return;
        }
        final Starter starter;
        if (streak) {
            starter = (a, cb) -> AutoStreakRunner.run(a, false, (success, status) -> cb.onFinished(success, status));
        } else if (photoHeadless) {
            starter = (a, cb) -> PhotoSnapRunner.run(a, cb);
        } else {
            starter = (a, cb) -> AutoSnapRunner.run(a, cb);
        }
        runWithBootstrap(app, tag, needMedia, starter, pending);
    }

    private static void runPhotoUiMode(final Context app, final PendingResult pending) {
        final PowerManager.WakeLock[] lock = new PowerManager.WakeLock[1];
        try {
            long budget = Math.min(PhotoSnapRunner.expectedRuntimeMs() + 20000L, 21L * 60L * 1000L);
            PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                lock[0] = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "SnapTweaks:PhotoSnapAlarm");
                lock[0].setReferenceCounted(false);
                lock[0].acquire(budget);
            }
        } catch (Throwable ignored) {
        }
        try {
            PhotoSnapRunner.run(app, (success, status) -> {
                try {
                    AutoSnapScheduler.finishRun(app);
                } catch (Throwable ignored) {
                }
                try {
                    if (lock[0] != null && lock[0].isHeld()) lock[0].release();
                } catch (Throwable ignored) {
                }
                try {
                    pending.finish();
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable t) {
            try {
                AutoSnapScheduler.finishRun(app);
            } catch (Throwable ignored) {
            }
            try {
                if (lock[0] != null && lock[0].isHeld()) lock[0].release();
            } catch (Throwable ignored) {
            }
            try {
                pending.finish();
            } catch (Throwable ignored) {
            }
        }
    }

    private static void runWithBootstrap(final Context app, final String tag, final boolean needMedia,
                                         final Starter starter, final PendingResult pending) {
        final AtomicBoolean finished = new AtomicBoolean(false);
        final PowerManager.WakeLock[] lockRef = new PowerManager.WakeLock[1];
        final Runnable finishAll = () -> {
            if (!finished.compareAndSet(false, true)) return;
            try {
                AutoSnapScheduler.finishRun(app);
            } catch (Throwable ignored) {
            }
            try {
                AutoSpotlightRunner.finishBootstrapWindow();
            } catch (Throwable ignored) {
            }
            try {
                if (lockRef[0] != null && lockRef[0].isHeld()) lockRef[0].release();
            } catch (Throwable ignored) {
            }
            try {
                pending.finish();
            } catch (Throwable ignored) {
            }
        };
        new Thread(() -> {
            try {
                PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    PowerManager.WakeLock lock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
                            TAG_STREAK.equals(tag) ? "SnapTweaks:AutoStreak" : "SnapTweaks:AutoSnap");
                    lock.setReferenceCounted(false);
                    lock.acquire(21L * 60L * 1000L);
                    lockRef[0] = lock;
                }
            } catch (Throwable ignored) {
            }
            try {
                boolean ready = needMedia ? HeadlessSnapRunner.isMediaReady() : NativeSender.isReady();
                if (!ready) {
                    Log.i(tag, "cold start: native session not ready; launching invisible bootstrap window");
                    boolean launched = AutoSpotlightRunner.launchBootstrapWindow(app);
                    if (launched) {
                        ready = AutoSpotlightRunner.waitBootstrapReady(needMedia ? 20000L : 15000L, needMedia);
                        Log.i(tag, "cold start bootstrap launched=true ready=" + ready);
                    } else {
                        Log.i(tag, "cold start bootstrap unavailable (screen off/locked, overlay missing or busy)");
                    }
                }
                if (!ready) {
                    boolean interactive = true;
                    boolean locked = false;
                    try {
                        PowerManager pm = (PowerManager) app.getSystemService(Context.POWER_SERVICE);
                        interactive = pm != null && pm.isInteractive();
                        android.app.KeyguardManager km = (android.app.KeyguardManager) app.getSystemService(Context.KEYGUARD_SERVICE);
                        locked = km != null && km.isKeyguardLocked();
                    } catch (Throwable ignored) {
                    }
                    if (!interactive || locked) {
                        Prefs.setBool(Prefs.AUTO_DEFERRED_PENDING, true);
                        boolean svcStarted = false;
                        try {
                            AutoSnapService.start(app);
                            svcStarted = true;
                        } catch (Throwable t) {
                            Log.w(tag, "deferred service start failed: " + t);
                        }
                        String msg = svcStarted
                                ? "Waiting: screen off/locked \u2014 will send after unlock"
                                : "Waiting: screen off/locked \u2014 unlock the device to send";
                        Log.i(tag, "deferred: " + msg + " service=" + svcStarted);
                        recordFailure(tag, msg);
                        finishAll.run();
                        return;
                    }
                    String msg = "Error: Snapchat native session did not initialize in background";
                    Log.w(tag, "run aborted: " + msg);
                    recordFailure(tag, msg);
                    finishAll.run();
                    return;
                }
                starter.start(app, (success, status) -> finishAll.run());
            } catch (Throwable t) {
                Log.w(tag, "background run failed: " + t);
                recordFailure(tag, "Error: " + t.getClass().getSimpleName()
                        + (t.getMessage() == null ? "" : " " + t.getMessage()));
                finishAll.run();
            }
        }, "SnapTweaksAutoRunner").start();
    }

    private static void recordFailure(String tag, String msg) {
        try {
            String now = String.valueOf(System.currentTimeMillis());
            if (TAG_STREAK.equals(tag)) {
                Prefs.setString(Prefs.AUTO_STREAK_LAST_STATUS, msg);
                Prefs.setString(Prefs.AUTO_STREAK_LAST_TIME, now);
            }
            Prefs.setString(Prefs.AUTO_LAST_STATUS, msg);
            Prefs.setString(Prefs.AUTO_LAST_TIME, now);
            Prefs.setString(Prefs.AUTO_LAST_RUN_DAY, new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
        } catch (Throwable ignored) {
        }
    }
}
