package app.jumpjump.extension;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.VpnService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings({"unused", "deprecation"})
public final class VpnNotificationReceiver extends BroadcastReceiver {

    private static final String TAG = "JJ_NOTIF";
    private static final String VPN_SERVICE_CLASS = "app.jumpjumpvpn.jumpjumpvpn.vpn.service.V2RayVpnService";
    static final long RESTART_INITIAL_DELAY_MS = 500L;
    static final long RESTART_POLL_MS = 250L;
    static final long RESTART_MAX_WAIT_MS = 5000L;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile Context liveAppContext;
    private static final Controller CONTROLLER = new Controller(
            (task, delayMs) -> {
                MAIN_HANDLER.postDelayed(task, delayMs);
                return () -> MAIN_HANDLER.removeCallbacks(task);
            },
            SystemClock::uptimeMillis,
            new VpnOps() {
                @Override
                public boolean isOwnVpnServiceRunning() {
                    return VpnStateBridge.isOwnVpnServiceRunning(liveAppContext);
                }

                @Override
                public boolean stopVpn() {
                    return invokeStopVpn(liveAppContext);
                }

                @Override
                public void startVpn() {
                    restartVpn(liveAppContext);
                }

                @Override
                public void showRestarting() {
                    VpnNotificationHelper.showRestarting(liveAppContext);
                }

                @Override
                public void cancelNotification() {
                    VpnNotificationHelper.cancel();
                }

                @Override
                public void onRestartAborted() {
                    VpnNotificationHelper.syncAfterAbortedRestart(liveAppContext);
                }
            },
            (msg, t) -> {
                if (t != null) {
                    Log.w(TAG, msg + ": " + t.getClass().getSimpleName());
                } else {
                    Log.w(TAG, msg);
                }
            },
            RESTART_INITIAL_DELAY_MS,
            RESTART_POLL_MS,
            RESTART_MAX_WAIT_MS
    );

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null || intent.getAction() == null) {
            return;
        }
        liveAppContext = context.getApplicationContext();
        String action = intent.getAction();
        if (VpnNotificationHelper.ACTION_STOP.equals(action)) {
            Log.i(TAG, "Stop requested from notification");
            CONTROLLER.handleStop(() -> {
            });
        } else if (VpnNotificationHelper.ACTION_RESTART.equals(action)) {
            Log.i(TAG, "Restart requested from notification");
            final PendingResult pending = goAsync();
            CONTROLLER.handleRestart(pending != null ? pending::finish : () -> {
            });
        }
    }

    private static boolean invokeStopVpn(Context context) {
        if (!VpnStateBridge.stopVpn(context)) {
            Log.w(TAG, "invokeStopVpn failed");
            return false;
        }
        return true;
    }

    private static void restartVpn(Context context) {
        if (context == null) {
            return;
        }
        if (VpnService.prepare(context) != null) {
            Log.w(TAG, "Restart skipped: VPN consent required");
            VpnNotificationHelper.cancel();
            return;
        }
        SharedPreferences corePrefs = context.getSharedPreferences("xvpn_core", Context.MODE_MULTI_PROCESS);
        String startOptions = corePrefs.getString("connectorStartOptions", "");
        if (startOptions == null || startOptions.isEmpty()) {
            Log.w(TAG, "Restart skipped: connectorStartOptions empty");
            VpnNotificationHelper.cancel();
            return;
        }
        Intent serviceIntent = new Intent();
        serviceIntent.setClassName(context, VPN_SERVICE_CLASS);
        serviceIntent.putExtra("from_qs", true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent);
        } else {
            context.startService(serviceIntent);
        }
    }

    interface Cancellable {
        void cancel();
    }

    interface Scheduler {
        Cancellable schedule(Runnable task, long delayMs);
    }

    interface Clock {
        long uptimeMillis();
    }

    interface Completion {
        void finish();
    }

    interface Logger {
        void warn(String msg, Throwable t);
    }

    interface VpnOps {
        boolean isOwnVpnServiceRunning();

        boolean stopVpn();

        void startVpn();

        void showRestarting();

        void cancelNotification();

        void onRestartAborted();
    }

    /**
     * Thread-safe coordinator for Stop / Restart actions:
     * - Monotonic opGen invalidated by BOTH Stop and Restart.
     * - Cancels stale scheduled callbacks and finishes superseded PendingResults exactly once.
     * - Checks opGen + service stop under the same lock right before startVpn() so Stop cannot race past it.
     * - Aborts Restart on monotonic deadline expiry if the previous service is still running.
     */
    static final class Controller {
        private final Object lock = new Object();
        private final AtomicInteger opGen = new AtomicInteger(0);
        private final Scheduler scheduler;
        private final Clock clock;
        private final VpnOps ops;
        private final Logger logger;
        private final long initialDelayMs;
        private final long pollIntervalMs;
        private final long maxWaitMs;
        private Cancellable activeTask;
        private Completion activeCompletion;

        Controller(
                Scheduler scheduler,
                Clock clock,
                VpnOps ops,
                Logger logger,
                long initialDelayMs,
                long pollIntervalMs,
                long maxWaitMs
        ) {
            this.scheduler = scheduler;
            this.clock = clock;
            this.ops = ops;
            this.logger = logger;
            this.initialDelayMs = initialDelayMs;
            this.pollIntervalMs = pollIntervalMs;
            this.maxWaitMs = maxWaitMs;
        }

        private Completion wrapOnce(Completion raw) {
            final AtomicBoolean done = new AtomicBoolean(false);
            return () -> {
                if (done.compareAndSet(false, true) && raw != null) {
                    try {
                        raw.finish();
                    } catch (Throwable t) {
                        warn("PendingResult.finish failed", t);
                    }
                }
            };
        }

        private void warn(String msg, Throwable t) {
            if (logger != null) {
                try {
                    logger.warn(msg, t);
                } catch (Throwable ignored) {
                }
            }
        }

        private void cancelActiveLocked() {
            Cancellable task = activeTask;
            activeTask = null;
            if (task != null) {
                try {
                    task.cancel();
                } catch (Throwable t) {
                    warn("cancel task failed", t);
                }
            }
            Completion prev = activeCompletion;
            activeCompletion = null;
            if (prev != null) {
                prev.finish();
            }
        }

        private void safeOnAborted() {
            try {
                ops.onRestartAborted();
            } catch (Throwable t) {
                warn("onRestartAborted failed", t);
            }
        }

        int currentGeneration() {
            return opGen.get();
        }

        void handleStop(Completion raw) {
            Completion done = wrapOnce(raw);
            try {
                synchronized (lock) {
                    opGen.incrementAndGet();
                    cancelActiveLocked();
                    try {
                        ops.stopVpn();
                    } catch (Throwable t) {
                        warn("stopVpn failed", t);
                    }
                    try {
                        ops.cancelNotification();
                    } catch (Throwable t) {
                        warn("cancelNotification failed", t);
                    }
                }
            } finally {
                done.finish();
            }
        }

        void handleRestart(Completion raw) {
            Completion done = wrapOnce(raw);
            boolean scheduled = false;
            try {
                synchronized (lock) {
                    final int gen = opGen.incrementAndGet();
                    cancelActiveLocked();
                    try {
                        ops.showRestarting();
                    } catch (Throwable t) {
                        warn("showRestarting failed", t);
                    }
                    try {
                        ops.stopVpn();
                    } catch (Throwable t) {
                        warn("stopVpn during restart failed", t);
                    }
                    final long deadline = clock.uptimeMillis() + maxWaitMs;
                    activeCompletion = done;
                    try {
                        Cancellable handle = scheduler.schedule(() -> pollRestart(gen, deadline, done), initialDelayMs);
                        if (handle != null) {
                            scheduled = true;
                            if (opGen.get() == gen && activeCompletion == done) {
                                activeTask = handle;
                            } else {
                                // Callback ran synchronously or was already superseded.
                                try {
                                    handle.cancel();
                                } catch (Throwable ignored) {
                                }
                            }
                        }
                    } catch (Throwable t) {
                        warn("schedule restart failed", t);
                    }
                    if (!scheduled) {
                        if (activeCompletion == done) {
                            activeCompletion = null;
                        }
                        activeTask = null;
                        safeOnAborted();
                    }
                }
            } finally {
                if (!scheduled) {
                    done.finish();
                }
            }
        }

        private void pollRestart(int gen, long deadline, Completion done) {
            boolean finishNow = false;
            try {
                synchronized (lock) {
                    if (opGen.get() != gen) {
                        finishNow = true;
                        return;
                    }
                    boolean stillRunning;
                    try {
                        stillRunning = ops.isOwnVpnServiceRunning();
                    } catch (Throwable t) {
                        warn("isOwnVpnServiceRunning failed", t);
                        activeTask = null;
                        if (activeCompletion == done) {
                            activeCompletion = null;
                        }
                        safeOnAborted();
                        finishNow = true;
                        return;
                    }
                    if (stillRunning) {
                        if (clock.uptimeMillis() < deadline) {
                            try {
                                Cancellable next = scheduler.schedule(() -> pollRestart(gen, deadline, done), pollIntervalMs);
                                if (next != null) {
                                    if (opGen.get() == gen && activeCompletion == done) {
                                        activeTask = next;
                                    }
                                    return;
                                }
                            } catch (Throwable t) {
                                warn("reschedule restart failed", t);
                            }
                            activeTask = null;
                            if (activeCompletion == done) {
                                activeCompletion = null;
                            }
                            safeOnAborted();
                            finishNow = true;
                            return;
                        }
                        activeTask = null;
                        if (activeCompletion == done) {
                            activeCompletion = null;
                        }
                        warn("Previous VPN service still stopping at deadline; aborting restart", null);
                        safeOnAborted();
                        finishNow = true;
                        return;
                    }
                    activeTask = null;
                    if (activeCompletion == done) {
                        activeCompletion = null;
                    }
                    if (opGen.get() != gen) {
                        finishNow = true;
                        return;
                    }
                    try {
                        ops.startVpn();
                    } catch (Throwable t) {
                        warn("startVpn failed", t);
                        safeOnAborted();
                    }
                    finishNow = true;
                }
            } finally {
                if (finishNow) {
                    done.finish();
                }
            }
        }
    }
}
