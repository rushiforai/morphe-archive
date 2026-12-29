package me.rukh.waze.cardj;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import androidx.car.app.AppManager;
import androidx.car.app.CarContext;
import androidx.car.app.CarToast;
import androidx.car.app.model.Action;
import androidx.car.app.model.Alert;
import androidx.car.app.model.AlertCallback;
import androidx.car.app.model.CarColor;
import androidx.car.app.model.CarIcon;
import androidx.car.app.model.CarText;
import androidx.car.app.model.OnClickListener;
import androidx.lifecycle.Lifecycle;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runtime bridge hosted inside Morphe-patched Waze that surfaces rukhOS passenger access requests
 * using Waze's native Android Auto {@link AppManager#showAlert(Alert)} road-alert card:
 * two large car-screen buttons ("Approve" + "Cancel") with Android Auto's built-in countdown
 * progress bar defaulting to Cancel when the timer expires.
 *
 * All callbacks and Runnables use explicit static classes (no Java lambdas) and reflection for
 * Android 14+ BroadcastOptions so R8 never outlines synthetic root-package classes into Waze.
 */
public final class WazeCarDjBridge {
    private static final String TAG = "WazeCarDj";
    private static final int ACTION_FLAG_PRIMARY = 1;
    private static final int ACTION_FLAG_DEFAULT = 4;
    private static final int ALERT_ID_PREFIX = 0x61750000;
    private static final long MIN_DURATION_MS = 10_000L;
    private static final long MAX_DURATION_MS = 60_000L;
    private static final long DEFAULT_DURATION_MS = 30_000L;

    public static final String ACTION_DECISION_OUT = "me.rukh.corollalink.ACTION_WAZE_AUX_DECISION";
    public static final String ACTION_STATUS_OUT = "me.rukh.corollalink.ACTION_WAZE_AUX_STATUS";

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final CopyOnWriteArrayList<SessionSlot> SESSIONS = new CopyOnWriteArrayList<>();
    private static volatile ActiveAlert activeAlert;

    private WazeCarDjBridge() {}

    /**
     * Hooked from {@code androidx.car.app.AppManager.<init>(CarContext, HostDispatcher, Lifecycle)}.
     */
    public static void onAppManagerCreated(
            AppManager appManager,
            CarContext carContext,
            Object ignoredHostDispatcher,
            Lifecycle lifecycle
    ) {
        if (appManager == null || carContext == null) return;
        pruneDeadSessions();
        SESSIONS.add(new SessionSlot(appManager, carContext, lifecycle));
        Log.i(TAG, "Captured Waze Android Auto AppManager (active slots=" + SESSIONS.size() + ")");
    }

    public static boolean isCarReady() {
        return pickLiveSession() != null;
    }

    public static void showJoinAlert(
            Context context,
            String guestId,
            String guestName,
            long requestedDurationMs
    ) {
        if (context == null || guestId == null || guestId.isEmpty()) return;
        final Context appCtx = context.getApplicationContext();
        final String safeName = (guestName == null || guestName.trim().isEmpty())
                ? "Passenger"
                : guestName.trim();
        final long durationMs = clampDuration(requestedDurationMs);
        MAIN.post(new ShowAlertTask(appCtx, guestId, safeName, durationMs));
    }

    public static void dismissAlert(String guestId) {
        MAIN.post(new DismissAlertTask(guestId));
    }

    public static void replyPing(Context context) {
        if (context == null) return;
        sendStatusToRukhOs(context.getApplicationContext(), isCarReady(), false, "", null);
    }

    private static long clampDuration(long ms) {
        if (ms <= 0L) return DEFAULT_DURATION_MS;
        if (ms < MIN_DURATION_MS) return MIN_DURATION_MS;
        if (ms > MAX_DURATION_MS) return MAX_DURATION_MS;
        return ms;
    }

    private static void pruneDeadSessions() {
        Iterator<SessionSlot> it = SESSIONS.iterator();
        while (it.hasNext()) {
            SessionSlot slot = it.next();
            if (!slot.isAlive()) {
                SESSIONS.remove(slot);
            }
        }
    }

    private static SessionSlot pickLiveSession() {
        pruneDeadSessions();
        SessionSlot fallback = null;
        for (int i = SESSIONS.size() - 1; i >= 0; i--) {
            SessionSlot slot = SESSIONS.get(i);
            if (!slot.isAlive()) continue;
            if (slot.isStarted()) return slot;
            if (fallback == null) fallback = slot;
        }
        return fallback;
    }

    private static int computeAlertId(String guestId) {
        return ALERT_ID_PREFIX | (guestId.hashCode() & 0xFFFF);
    }

    private static Alert buildAlert(
            Context appCtx,
            ActiveAlert alertState,
            boolean withCustomColor
    ) {
        CarText title = new CarText.Builder("aux \u2022 " + alertState.guestName).build();
        CarText subtitle = new CarText.Builder("Allow passenger to queue songs? (3h)").build();

        Action.Builder approveBuilder = new Action.Builder()
                .setTitle("Approve")
                .setFlags(ACTION_FLAG_PRIMARY)
                .setOnClickListener(new DecisionClickListener(appCtx, alertState, true));
        if (withCustomColor) {
            approveBuilder.setBackgroundColor(CarColor.createCustom(0xFF16A34A, 0xFF16A34A));
        }

        // FLAG_DEFAULT (4) attaches Android Auto's native countdown timer to Cancel as default
        Action cancelAction = new Action.Builder()
                .setTitle("Cancel")
                .setFlags(ACTION_FLAG_DEFAULT)
                .setOnClickListener(new DecisionClickListener(appCtx, alertState, false))
                .build();

        return new Alert.Builder(alertState.alertId, title, alertState.durationMs)
                .setSubtitle(subtitle)
                .setIcon(CarIcon.APP_ICON)
                .addAction(approveBuilder.build())
                .addAction(cancelAction)
                .setCallback(new JoinAlertCallback(appCtx, alertState))
                .build();
    }

    private static void finishAlertOnMain(
            Context appCtx,
            ActiveAlert alertState,
            boolean approved,
            String reason,
            boolean dismissOnHost,
            boolean showToast
    ) {
        if (!alertState.resolved.compareAndSet(false, true)) {
            return;
        }
        if (alertState.timeoutTask != null) {
            MAIN.removeCallbacks(alertState.timeoutTask);
        }
        if (activeAlert == alertState) {
            activeAlert = null;
        }
        if (dismissOnHost) {
            AppManager mgr = alertState.appManagerRef.get();
            if (mgr != null) {
                try {
                    mgr.dismissAlert(alertState.alertId);
                } catch (Throwable t) {
                    Log.w(TAG, "dismissAlert ignored: " + t.getMessage());
                }
            }
        }
        if (showToast) {
            CarContext cc = alertState.carContextRef.get();
            if (cc != null) {
                try {
                    String msg = approved
                            ? ("Approved " + alertState.guestName)
                            : ("Declined " + alertState.guestName);
                    CarToast.makeText(cc, msg, CarToast.LENGTH_SHORT).show();
                } catch (Throwable t) {
                    Log.w(TAG, "CarToast ignored: " + t.getMessage());
                }
            }
        }
        sendDecisionToRukhOs(appCtx, alertState.guestId, approved, reason);
    }

    private static void sendDecisionToRukhOs(
            Context appCtx,
            String guestId,
            boolean approved,
            String reason
    ) {
        Intent out = new Intent(ACTION_DECISION_OUT);
        out.setPackage(WazeCarDjReceiver.allowedPackage);
        out.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        out.addFlags(0x01000000); // FLAG_RECEIVER_INCLUDE_BACKGROUND
        out.putExtra("guest_id", guestId);
        out.putExtra("approved", approved);
        out.putExtra("reason", reason == null ? "" : reason);
        sendWithSharedIdentity(appCtx, out);
        Log.i(TAG, "Sent Waze decision to " + WazeCarDjReceiver.allowedPackage
                + ": guest=" + guestId + " approved=" + approved + " reason=" + reason);
    }

    private static void sendStatusToRukhOs(
            Context appCtx,
            boolean carReady,
            boolean shown,
            String guestId,
            String error
    ) {
        Intent out = new Intent(ACTION_STATUS_OUT);
        out.setPackage(WazeCarDjReceiver.allowedPackage);
        out.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES);
        out.addFlags(0x01000000);
        out.putExtra("waze_car_ready", carReady);
        out.putExtra("shown", shown);
        if (guestId != null && !guestId.isEmpty()) out.putExtra("guest_id", guestId);
        if (error != null && !error.isEmpty()) out.putExtra("error", error);
        sendWithSharedIdentity(appCtx, out);
    }

    private static void sendWithSharedIdentity(Context appCtx, Intent intent) {
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                Class<?> optsCls = Class.forName("android.app.BroadcastOptions");
                Object opts = optsCls.getMethod("makeBasic").invoke(null);
                optsCls.getMethod("setShareIdentityEnabled", boolean.class).invoke(opts, true);
                Bundle bundle = (Bundle) optsCls.getMethod("toBundle").invoke(opts);
                Method sendMethod = Context.class.getMethod(
                        "sendBroadcast",
                        Intent.class,
                        String.class,
                        Bundle.class
                );
                sendMethod.invoke(appCtx, intent, null, bundle);
                return;
            }
        } catch (Throwable t) {
            Log.w(TAG, "BroadcastOptions shareIdentity reflection fallback: " + t.getMessage());
        }
        try {
            appCtx.sendBroadcast(intent);
        } catch (Throwable t) {
            Log.e(TAG, "sendBroadcast failed: " + t.getMessage(), t);
        }
    }

    private static final class SessionSlot {
        final WeakReference<AppManager> appManagerRef;
        final WeakReference<CarContext> carContextRef;
        final WeakReference<Lifecycle> lifecycleRef;

        SessionSlot(AppManager mgr, CarContext cc, Lifecycle lc) {
            this.appManagerRef = new WeakReference<>(mgr);
            this.carContextRef = new WeakReference<>(cc);
            this.lifecycleRef = new WeakReference<>(lc);
        }

        boolean isAlive() {
            AppManager mgr = appManagerRef.get();
            CarContext cc = carContextRef.get();
            if (mgr == null || cc == null) return false;
            Lifecycle lc = lifecycleRef.get();
            return lc == null || lc.getCurrentState() != Lifecycle.State.DESTROYED;
        }

        boolean isStarted() {
            Lifecycle lc = lifecycleRef.get();
            return lc != null && lc.getCurrentState().isAtLeast(Lifecycle.State.STARTED);
        }
    }

    private static final class ActiveAlert {
        final int alertId;
        final String guestId;
        final String guestName;
        final long durationMs;
        final WeakReference<AppManager> appManagerRef;
        final WeakReference<CarContext> carContextRef;
        final AtomicBoolean resolved = new AtomicBoolean(false);
        Runnable timeoutTask;

        ActiveAlert(
                int alertId,
                String guestId,
                String guestName,
                long durationMs,
                AppManager mgr,
                CarContext cc
        ) {
            this.alertId = alertId;
            this.guestId = guestId;
            this.guestName = guestName;
            this.durationMs = durationMs;
            this.appManagerRef = new WeakReference<>(mgr);
            this.carContextRef = new WeakReference<>(cc);
        }
    }

    private static final class ShowAlertTask implements Runnable {
        private final Context appCtx;
        private final String guestId;
        private final String guestName;
        private final long durationMs;

        ShowAlertTask(Context appCtx, String guestId, String guestName, long durationMs) {
            this.appCtx = appCtx;
            this.guestId = guestId;
            this.guestName = guestName;
            this.durationMs = durationMs;
        }

        @Override
        public void run() {
            SessionSlot slot = pickLiveSession();
            if (slot == null) {
                Log.i(TAG, "Waze Android Auto session not active; skipping in-Waze alert for " + guestName);
                sendStatusToRukhOs(appCtx, false, false, guestId, "Waze car session not active");
                return;
            }
            AppManager mgr = slot.appManagerRef.get();
            CarContext cc = slot.carContextRef.get();
            if (mgr == null || cc == null) {
                sendStatusToRukhOs(appCtx, false, false, guestId, "AppManager unavailable");
                return;
            }

            // Quietly replace any previous unresolved alert without echoing a false Cancel
            ActiveAlert prev = activeAlert;
            if (prev != null) {
                prev.resolved.set(true);
                if (prev.timeoutTask != null) MAIN.removeCallbacks(prev.timeoutTask);
                try {
                    mgr.dismissAlert(prev.alertId);
                } catch (Throwable ignored) {}
                activeAlert = null;
            }

            int alertId = computeAlertId(guestId);
            ActiveAlert next = new ActiveAlert(alertId, guestId, guestName, durationMs, mgr, cc);
            activeAlert = next;

            try {
                Alert alert;
                try {
                    alert = buildAlert(appCtx, next, true);
                } catch (Throwable colorErr) {
                    Log.w(TAG, "Retrying Alert without custom button color: " + colorErr.getMessage());
                    alert = buildAlert(appCtx, next, false);
                }

                mgr.showAlert(alert);

                // Safety fallback timer in case a head unit suppresses onCancel(REASON_TIMEOUT)
                Runnable safetyTimeout = new TimeoutFallbackTask(appCtx, next);
                next.timeoutTask = safetyTimeout;
                MAIN.postDelayed(safetyTimeout, durationMs + 1500L);

                Log.i(TAG, "Displayed native Waze car Alert id=" + alertId
                        + " for " + guestName + " (" + durationMs + "ms, Cancel default)");
                sendStatusToRukhOs(appCtx, true, true, guestId, null);
            } catch (Throwable t) {
                next.resolved.set(true);
                if (activeAlert == next) activeAlert = null;
                Log.e(TAG, "Failed showing Waze car Alert: " + t.getMessage(), t);
                sendStatusToRukhOs(appCtx, true, false, guestId, t.getMessage());
            }
        }
    }

    private static final class DismissAlertTask implements Runnable {
        private final String guestId;

        DismissAlertTask(String guestId) {
            this.guestId = guestId;
        }

        @Override
        public void run() {
            ActiveAlert curr = activeAlert;
            if (curr == null) return;
            if (guestId != null && !guestId.isEmpty() && !guestId.equals(curr.guestId)) {
                return;
            }
            // Mark resolved BEFORE calling dismissAlert so AlertCallback.onCancel won't send Deny
            curr.resolved.set(true);
            if (curr.timeoutTask != null) MAIN.removeCallbacks(curr.timeoutTask);
            activeAlert = null;
            AppManager mgr = curr.appManagerRef.get();
            if (mgr != null) {
                try {
                    mgr.dismissAlert(curr.alertId);
                    Log.i(TAG, "Dismissed Waze car Alert id=" + curr.alertId + " by rukhOS sync");
                } catch (Throwable t) {
                    Log.w(TAG, "External dismissAlert failed: " + t.getMessage());
                }
            }
        }
    }

    private static final class DecisionClickListener implements OnClickListener {
        private final Context appCtx;
        private final ActiveAlert alertState;
        private final boolean approved;

        DecisionClickListener(Context appCtx, ActiveAlert alertState, boolean approved) {
            this.appCtx = appCtx;
            this.alertState = alertState;
            this.approved = approved;
        }

        @Override
        public void onClick() {
            finishAlertOnMain(
                    appCtx,
                    alertState,
                    approved,
                    approved ? "approve_tap" : "cancel_tap",
                    true,
                    true
            );
        }
    }

    private static final class JoinAlertCallback implements AlertCallback {
        private final Context appCtx;
        private final ActiveAlert alertState;

        JoinAlertCallback(Context appCtx, ActiveAlert alertState) {
            this.appCtx = appCtx;
            this.alertState = alertState;
        }

        @Override
        public void onCancel(int reason) {
            Log.i(TAG, "Waze car Alert onCancel reason=" + reason + " guest=" + alertState.guestId);
            if (reason == AlertCallback.REASON_NOT_SUPPORTED) {
                // Head unit didn't support Alert UI; leave phone overlay & notification active
                alertState.resolved.set(true);
                if (alertState.timeoutTask != null) MAIN.removeCallbacks(alertState.timeoutTask);
                if (activeAlert == alertState) activeAlert = null;
                return;
            }
            String label = (reason == AlertCallback.REASON_TIMEOUT) ? "timeout" : "user_dismiss";
            finishAlertOnMain(appCtx, alertState, false, label, false, false);
        }

        @Override
        public void onDismiss() {
            // Fires after user taps Approve/Cancel or after explicit dismissAlert; no-op if resolved.
        }
    }

    private static final class TimeoutFallbackTask implements Runnable {
        private final Context appCtx;
        private final ActiveAlert alertState;

        TimeoutFallbackTask(Context appCtx, ActiveAlert alertState) {
            this.appCtx = appCtx;
            this.alertState = alertState;
        }

        @Override
        public void run() {
            if (alertState.resolved.get()) return;
            Log.i(TAG, "Safety timeout elapsed for Waze car Alert guest=" + alertState.guestId + "; defaulting to Cancel");
            finishAlertOnMain(appCtx, alertState, false, "timeout", true, false);
        }
    }
}
