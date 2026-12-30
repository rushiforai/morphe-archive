package app.flip.emergency;

import android.app.Activity;
import android.app.ActivityOptions;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Person;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.service.notification.StatusBarNotification;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Core controller for the zero-polling Stock Google Voice relay:
 *  - Hides stock Voice incoming call notifications, wakes Patched Voice + nudges Morphe MicroG 8,
 *    and falls back to a looping CallStyle notification + RelayIncomingCallActivity after a
 *    configurable delay (default 2s) if Patched Voice hasn't started ringing natively.
 *  - Hides stock Voice text/voicemail/missed-call notifications and mirrors them at 0ms as native
 *    Patched Voice notifications, removing mirrors automatically when Patched Voice posts a match.
 *  - Provides strictly per-app Shizuku setup, restore, and legacy v1.0.11 / MicroG 7 cleanup helpers.
 */
public final class StockVoiceRelay {
    private static final String TAG = "MorpheStockRelay";

    public static final String STOCK_VOICE_PKG = "com.google.android.apps.googlevoice";
    public static final String LEGACY_GMS_PKG = "app.revanced.android.gms";

    public static final String CALL_CHANNEL_ID = "morphe_voice_relay_call";
    public static final String MSG_CHANNEL_ID = "morphe_voice_relay_messages";

    public static final int FALLBACK_CALL_NOTIF_ID = 91201;
    public static final int MSG_NOTIF_ID_BASE = 91300;
    private static final int MSG_NOTIF_ID_SPAN = 500;

    public static final String ACTION_ANSWER = "app.flip.emergency.RELAY_ACTION_ANSWER";
    public static final String ACTION_DECLINE = "app.flip.emergency.RELAY_ACTION_DECLINE";
    public static final String ACTION_MARK_READ = "app.flip.emergency.RELAY_ACTION_MARK_READ";

    public static final String EXTRA_CALL_TOKEN = "call_token";
    public static final String EXTRA_CALLER_TITLE = "caller_title";
    public static final String EXTRA_CALLER_TEXT = "caller_text";
    public static final String EXTRA_IS_TEST = "is_test";
    public static final String EXTRA_STOCK_KEY = "stock_key";

    private static final long WAKE_LOCK_TIMEOUT_MS = 25_000L;
    private static final long WAKE_NUDGE_COOLDOWN_MS = 5_000L;
    private static final long CALL_SNOOZE_MS = 35_000L;
    private static final long MSG_SNOOZE_MS = 15_000L;
    private static final long NATIVE_CALL_RECENCY_MS = 8_000L;
    private static final long PUSH_EXTEND_MS = 1_500L;
    private static final long NATIVE_DEDUP_WINDOW_MS = 15_000L;
    private static final long CMD_TIMEOUT_MS = 8_000L;
    private static final long TEST_CALL_AUTO_DISMISS_MS = 10_000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Object CALL_LOCK = new Object();

    private static volatile Context appContext;
    private static volatile long lastPatchedPushMs;
    private static volatile long lastPatchedCallStartedMs;
    private static volatile long lastWakeNudgeMs;
    private static volatile long callTokenSeq;

    private static PendingCall activeCall;
    private static Runnable pendingFallbackTask;
    private static Runnable pendingTestDismissTask;
    private static volatile boolean stockAudioTemporarilyRestored;
    private static volatile PowerManager.WakeLock activeWakeLock;

    private static final Map<String, MirrorRecord> MIRRORS_BY_STOCK_KEY = new ConcurrentHashMap<>();
    private static final Map<String, PendingIntent> MARK_READ_BY_STOCK_KEY = new ConcurrentHashMap<>();
    private static final List<NativeRecord> RECENT_PATCHED_NATIVE = new CopyOnWriteArrayList<>();

    public static final class OpResult {
        public final boolean success;
        public final String message;

        public OpResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
    }

    private static final class PendingCall {
        final long token;
        final String stockKey;
        final String title;
        final String text;
        final Bitmap largeIcon;
        final PendingIntent answerIntent;
        final PendingIntent declineIntent;
        final boolean isTest;
        boolean pushExtended;
        boolean fallbackShown;
        boolean fallbackAnswered;
        boolean activeOngoingSeen;

        PendingCall(
                long token,
                String stockKey,
                String title,
                String text,
                Bitmap largeIcon,
                PendingIntent answerIntent,
                PendingIntent declineIntent,
                boolean isTest) {
            this.token = token;
            this.stockKey = stockKey;
            this.title = title;
            this.text = text;
            this.largeIcon = largeIcon;
            this.answerIntent = answerIntent;
            this.declineIntent = declineIntent;
            this.isTest = isTest;
        }
    }

    private static final class MirrorRecord {
        final String stockKey;
        final int mirrorId;
        final String normTitle;
        final String normText;
        final long postedAtMs;

        MirrorRecord(String stockKey, int mirrorId, String normTitle, String normText, long postedAtMs) {
            this.stockKey = stockKey;
            this.mirrorId = mirrorId;
            this.normTitle = normTitle;
            this.normText = normText;
            this.postedAtMs = postedAtMs;
        }
    }

    private static final class NativeRecord {
        final String normTitle;
        final String normText;
        final long postedAtMs;

        NativeRecord(String normTitle, String normText, long postedAtMs) {
            this.normTitle = normTitle;
            this.normText = normText;
            this.postedAtMs = postedAtMs;
        }
    }

    private StockVoiceRelay() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
    }

    // region Status helpers.

    public static boolean isStockVoiceInstalled(Context context) {
        return getAppVersionName(context, STOCK_VOICE_PKG) != null;
    }

    public static String getStockVoiceVersion(Context context) {
        return getAppVersionName(context, STOCK_VOICE_PKG);
    }

    public static boolean isNotificationListenerGranted(Context context) {
        if (context == null) return false;
        try {
            String flat = Settings.Secure.getString(
                    context.getContentResolver(), "enabled_notification_listeners");
            if (flat == null || flat.isEmpty()) return false;
            ComponentName target = new ComponentName(context.getPackageName(), StockVoiceRelayService.class.getName());
            String shortTarget = target.flattenToShortString();
            String fullTarget = target.flattenToString();
            for (String entry : flat.split(":")) {
                if (shortTarget.equals(entry) || fullTarget.equals(entry)) {
                    return true;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed checking enabled_notification_listeners: " + t.getMessage());
        }
        return false;
    }

    public static boolean isNotificationListenerConnected() {
        return StockVoiceRelayService.isConnected();
    }

    public static boolean canUseFullScreenIntent(Context context) {
        if (context == null) return false;
        if (Build.VERSION.SDK_INT < 34) return true;
        try {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            return nm != null && nm.canUseFullScreenIntent();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void onSettingsChanged(Context context) {
        if (context == null) return;
        init(context);
        if (!PatchSettings.isRelayEffectivelyEnabled(context)) {
            cancelPendingAndDismissFallback(context, "Relay paused");
            MIRRORS_BY_STOCK_KEY.clear();
            MARK_READ_BY_STOCK_KEY.clear();
        }
    }

    // endregion

    // region Passive bytecode hooks (Patched Voice).

    /** Called at the start of FirebaseMessagingService.handleIntent(Intent). */
    public static void onPatchedPushReceived(Intent intent) {
        try {
            long now = SystemClock.elapsedRealtime();
            lastPatchedPushMs = now;
            final Context ctx = appContext;
            synchronized (CALL_LOCK) {
                if (activeCall != null && !activeCall.isTest && !activeCall.fallbackShown
                        && !activeCall.pushExtended && pendingFallbackTask != null) {
                    activeCall.pushExtended = true;
                    MAIN.removeCallbacks(pendingFallbackTask);
                    final long token = activeCall.token;
                    final Runnable extended = () -> triggerFallbackIfCurrent(ctx, token);
                    pendingFallbackTask = extended;
                    MAIN.postDelayed(extended, PUSH_EXTEND_MS);
                    Log.w(TAG, "Patched push arrived during countdown; extending fallback by " + PUSH_EXTEND_MS + "ms");
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "onPatchedPushReceived error", t);
        }
    }

    /** Called from VoipConnectionService.onCreateIncomingConnection or native call notification detection. */
    public static void onPatchedIncomingCallStarted() {
        try {
            lastPatchedCallStartedMs = SystemClock.elapsedRealtime();
            Context ctx = appContext;
            boolean canceled = false;
            synchronized (CALL_LOCK) {
                if (activeCall != null && !activeCall.isTest && !activeCall.fallbackAnswered) {
                    canceled = true;
                    clearPendingFallbackTimerLocked();
                    activeCall = null;
                }
            }
            if (canceled && ctx != null) {
                dismissFallbackUi(ctx);
                releaseWakeLock();
                record(ctx, "Patched Voice native call active — fallback canceled");
            }
        } catch (Throwable t) {
            Log.e(TAG, "onPatchedIncomingCallStarted error", t);
        }
    }

    // endregion

    // region NotificationListenerService callbacks.

    static void onPatchedNotificationPosted(Context context, StatusBarNotification sbn) {
        if (context == null || sbn == null) return;
        init(context);
        int id = sbn.getId();
        if (id == FALLBACK_CALL_NOTIF_ID || (id >= MSG_NOTIF_ID_BASE && id < MSG_NOTIF_ID_BASE + MSG_NOTIF_ID_SPAN)) {
            return;
        }
        Notification n = sbn.getNotification();
        if (n == null) return;
        if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;

        if (isIncomingCallNotification(n) || isOngoingCallNotification(n)) {
            onPatchedIncomingCallStarted();
            return;
        }

        String normTitle = normalize(extractTitle(n));
        String normText = normalize(extractText(n));
        if (normTitle.isEmpty() && normText.isEmpty()) return;

        long now = SystemClock.elapsedRealtime();
        pruneRecentNative(now);
        RECENT_PATCHED_NATIVE.add(new NativeRecord(normTitle, normText, now));

        // Remove any matching mirrored Stock Voice notification silently.
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        Iterator<Map.Entry<String, MirrorRecord>> it = MIRRORS_BY_STOCK_KEY.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, MirrorRecord> entry = it.next();
            MirrorRecord mr = entry.getValue();
            if (matches(mr.normTitle, mr.normText, normTitle, normText)) {
                if (nm != null) {
                    try {
                        nm.cancel(mr.mirrorId);
                    } catch (Throwable ignored) {
                    }
                }
                MARK_READ_BY_STOCK_KEY.remove(mr.stockKey);
                it.remove();
                Log.w(TAG, "Removed mirrored notification after native match (id=" + mr.mirrorId + ")");
            }
        }
    }

    static void onStockNotificationPosted(StockVoiceRelayService service, StatusBarNotification sbn) {
        if (service == null || sbn == null) return;
        init(service);
        Notification n = sbn.getNotification();
        if (n == null) return;

        String stockKey = sbn.getKey();
        if (isIncomingCallNotification(n)) {
            handleStockIncomingCall(service, sbn, n, stockKey);
            return;
        }

        if (isOngoingCallNotification(n)) {
            // Never suppress Stock Voice's active ongoing call (especially after fallback Answer!).
            synchronized (CALL_LOCK) {
                if (activeCall != null && !activeCall.isTest) {
                    if (activeCall.fallbackAnswered) {
                        activeCall.activeOngoingSeen = true;
                        Log.w(TAG, "Stock Voice ongoing call active (fallback answered) — leaving untouched");
                    } else if (stockKey.equals(activeCall.stockKey)) {
                        // Incoming call transitioned to ongoing/answered elsewhere.
                        clearPendingFallbackTimerLocked();
                        activeCall = null;
                        dismissFallbackUi(service);
                        releaseWakeLock();
                    }
                }
            }
            return;
        }

        String title = extractTitle(n);
        String text = extractText(n);

        if (isCallPreparingNotification(n, title, text)) {
            boolean keepActive;
            synchronized (CALL_LOCK) {
                keepActive = activeCall != null && !activeCall.isTest && activeCall.fallbackAnswered;
            }
            if (keepActive) {
                Log.d(TAG, "Stock Voice ONGOING_CALL_V2 active (fallback answered) — leaving untouched");
                return;
            }
            snoozeStockCallNotification(service, sbn);
            long now = SystemClock.elapsedRealtime();
            if (lastPatchedCallStartedMs == 0L || (now - lastPatchedCallStartedMs) >= NATIVE_CALL_RECENCY_MS) {
                acquireWakeLock(service);
                nudgeMicroGAndPatchedVoiceAsync(service);
                record(service, "Stock Voice preparing call — waking Patched Voice early");
            }
            return;
        }

        // Skip group summaries and silent/empty foreground sync placeholders.
        if ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0) {
            hideStockNotification(service, sbn, MSG_SNOOZE_MS);
            return;
        }
        if (TextUtils.isEmpty(title) && TextUtils.isEmpty(text)) {
            return;
        }
        if (isNonMessageServiceNotification(sbn, n)) {
            // Skip persistent/background/service notifications so they are never mirrored as messages.
            return;
        }

        hideStockNotification(service, sbn, MSG_SNOOZE_MS);
        mirrorStockMessageNotification(service, sbn, n, stockKey, title, text);
    }

    static void onStockNotificationRemoved(Context context, StatusBarNotification sbn, int reason) {
        if (context == null || sbn == null) return;
        if (reason == android.service.notification.NotificationListenerService.REASON_LISTENER_CANCEL
                || reason == android.service.notification.NotificationListenerService.REASON_LISTENER_CANCEL_ALL
                || reason == android.service.notification.NotificationListenerService.REASON_SNOOZED) {
            return;
        }
        String stockKey = sbn.getKey();
        if (stockKey == null) return;

        boolean shouldDismissFallback = false;
        boolean shouldReMuteStock = false;
        long pendingMuteCheckToken = 0L;

        synchronized (CALL_LOCK) {
            if (activeCall != null && !activeCall.isTest) {
                Notification n = sbn.getNotification();
                boolean sameKey = stockKey.equals(activeCall.stockKey);
                boolean removedOngoing = activeCall.activeOngoingSeen && n != null && isOngoingCallNotification(n);
                if (sameKey && !activeCall.fallbackAnswered) {
                    // Caller hung up or answered on another device before fallback was answered.
                    clearPendingFallbackTimerLocked();
                    activeCall = null;
                    shouldDismissFallback = true;
                } else if (removedOngoing) {
                    clearPendingFallbackTimerLocked();
                    activeCall = null;
                    shouldDismissFallback = true;
                    shouldReMuteStock = stockAudioTemporarilyRestored;
                } else if (sameKey && activeCall.fallbackAnswered && !activeCall.activeOngoingSeen) {
                    pendingMuteCheckToken = activeCall.token;
                }
            }
        }

        if (pendingMuteCheckToken != 0L) {
            final long checkToken = pendingMuteCheckToken;
            final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
            MAIN.postDelayed(() -> {
                boolean stale;
                synchronized (CALL_LOCK) {
                    stale = activeCall != null && !activeCall.isTest
                            && activeCall.token == checkToken
                            && activeCall.fallbackAnswered
                            && !activeCall.activeOngoingSeen;
                    if (stale) {
                        clearPendingFallbackTimerLocked();
                        activeCall = null;
                    }
                }
                if (stale) {
                    dismissFallbackUi(app);
                    releaseWakeLock();
                    if (stockAudioTemporarilyRestored) {
                        reApplyStrictAudioMuteAsync(app);
                    }
                    record(app, "Fallback call ended before ongoing alert — cleared");
                }
            }, 4_000L);
        }

        if (shouldDismissFallback) {
            dismissFallbackUi(context);
            releaseWakeLock();
            record(context, "Stock Voice call ended — relay cleared");
        }
        if (shouldReMuteStock) {
            reApplyStrictAudioMuteAsync(context);
        }
    }

    // endregion

    // region Incoming call relay.

    private static void handleStockIncomingCall(
            StockVoiceRelayService service,
            StatusBarNotification sbn,
            Notification n,
            String stockKey) {
        snoozeStockCallNotification(service, sbn);

        synchronized (CALL_LOCK) {
            if (activeCall != null && !activeCall.isTest && stockKey.equals(activeCall.stockKey)
                    && (activeCall.fallbackShown || activeCall.fallbackAnswered)) {
                Log.d(TAG, "Stock incoming notification re-posted for already-handled call — keeping snoozed");
                return;
            }
        }

        acquireWakeLock(service);

        long now = SystemClock.elapsedRealtime();
        if (lastPatchedCallStartedMs > 0 && (now - lastPatchedCallStartedMs) < NATIVE_CALL_RECENCY_MS) {
            record(service, "Incoming call already ringing natively in Patched Voice");
            releaseWakeLock();
            return;
        }

        String title = extractTitle(n);
        if (TextUtils.isEmpty(title)) title = "Incoming Voice call";
        String text = extractText(n);
        if (TextUtils.isEmpty(text)) text = "Google Voice incoming call";
        Bitmap largeIcon = extractLargeIcon(service, n);
        PendingIntent answerPi = extractAnswerIntent(n);
        PendingIntent declinePi = extractDeclineIntent(n);

        // Kick off non-blocking MicroG 8 wake nudge (zero idle polling — only on real call arrival).
        nudgeMicroGAndPatchedVoiceAsync(service);

        long delayMs = PatchSettings.getRelayFallbackDelayMs(service);
        final long token;
        synchronized (CALL_LOCK) {
            clearPendingFallbackTimerLocked();
            token = ++callTokenSeq;
            activeCall = new PendingCall(token, stockKey, title, text, largeIcon, answerPi, declinePi, false);
            if (delayMs <= 0L) {
                pendingFallbackTask = null;
            } else {
                final Context app = service.getApplicationContext();
                final Runnable task = () -> triggerFallbackIfCurrent(app, token);
                pendingFallbackTask = task;
                MAIN.postDelayed(task, delayMs);
            }
        }

        record(service, "Stock call caught (" + title + "); waking Patched Voice (fallback in "
                + (delayMs / 1000L) + "s)");
        if (delayMs <= 0L) {
            triggerFallbackIfCurrent(service, token);
        }
    }

    private static void nudgeMicroGAndPatchedVoiceAsync(Context context) {
        long now = SystemClock.elapsedRealtime();
        synchronized (CALL_LOCK) {
            if (lastWakeNudgeMs > 0L && (now - lastWakeNudgeMs) < WAKE_NUDGE_COOLDOWN_MS) {
                Log.d(TAG, "Skipping duplicate wake nudge within cooldown");
                return;
            }
            lastWakeNudgeMs = now;
        }

        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final String selfPkg = sanitizePackage(app.getPackageName());
        final String gmsPkg = sanitizePackage(PatchSettings.getGmsPackage(app));
        Thread t = new Thread(() -> {
            // 1. Direct non-Shizuku reconnect broadcast to Morphe MicroG 8 TriggerReceiver.
            try {
                String basePrefix = gmsPkg.endsWith(".android.gms")
                        ? gmsPkg.substring(0, gmsPkg.length() - ".android.gms".length())
                        : "app.morphe";
                Intent reconnect = new Intent(basePrefix + ".gms.gcm.RECONNECT");
                reconnect.setComponent(new ComponentName(gmsPkg, "org.microg.gms.gcm.TriggerReceiver"));
                app.sendBroadcast(reconnect);
            } catch (Throwable tr) {
                Log.d(TAG, "Direct MicroG RECONNECT broadcast skipped: " + tr.getMessage());
            }

            // 2. Single fast Shizuku batch (tempwhitelist + FORCE_TRY_RECONNECT + McsService connect).
            if (!ShizukuBridge.isRunning(app) || !ShizukuBridge.isAuthorized(app)) {
                return;
            }
            String cmd = "cmd deviceidle tempwhitelist -d 30000 " + selfPkg + " 2>&1; "
                    + "cmd deviceidle tempwhitelist -d 30000 " + gmsPkg + " 2>&1; "
                    + "am broadcast -a org.microg.gms.gcm.FORCE_TRY_RECONNECT -n "
                    + gmsPkg + "/org.microg.gms.gcm.TriggerReceiver >/dev/null 2>&1; "
                    + "am start-service -a org.microg.gms.gcm.mcs.CONNECT -n "
                    + gmsPkg + "/org.microg.gms.gcm.McsService >/dev/null 2>&1; true";
            ShizukuBridge.ExecResult res = ShizukuBridge.exec(app, new String[]{"sh", "-c", cmd}, 4_000L);
            Log.w(TAG, "Shizuku wake nudge exit=" + res.exitCode + (res.output.isEmpty() ? "" : " out=" + res.output));
        }, "MorpheRelayWake");
        t.setDaemon(true);
        t.start();
    }

    private static void triggerFallbackIfCurrent(Context context, long token) {
        if (context == null) return;
        final PendingCall call;
        synchronized (CALL_LOCK) {
            if (activeCall == null || activeCall.token != token || activeCall.fallbackShown) {
                return;
            }
            activeCall.fallbackShown = true;
            pendingFallbackTask = null;
            call = activeCall;
        }
        postFallbackIncomingCall(context, call);
        record(context, call.isTest
                ? "Test Relay incoming call UI shown"
                : "Fallback ringing (" + call.title + ") via Stock Voice proxy");
    }

    private static void postFallbackIncomingCall(Context context, PendingCall call) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        ensureCallChannel(nm);

        String relaySubtitle = TextUtils.isEmpty(call.text)
                ? "Incoming call \u2022 Relay"
                : (call.text.contains("Relay") ? call.text : call.text + " \u2022 Relay");

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) piFlags |= PendingIntent.FLAG_IMMUTABLE;

        Intent answerIntent = new Intent(context, RelayAnswerActivity.class);
        answerIntent.setAction(ACTION_ANSWER);
        answerIntent.putExtra(EXTRA_CALL_TOKEN, call.token);
        answerIntent.putExtra(EXTRA_IS_TEST, call.isTest);
        answerIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
        PendingIntent answerPi = PendingIntent.getActivity(context, 1001, answerIntent, piFlags);

        boolean declineIsActivity = Build.VERSION.SDK_INT >= 31
                && call.declineIntent != null && call.declineIntent.isActivity();
        PendingIntent declinePi;
        if (declineIsActivity) {
            Intent declineIntent = new Intent(context, RelayAnswerActivity.class);
            declineIntent.setAction(ACTION_DECLINE);
            declineIntent.putExtra(EXTRA_CALL_TOKEN, call.token);
            declineIntent.putExtra(EXTRA_IS_TEST, call.isTest);
            declineIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
            declinePi = PendingIntent.getActivity(context, 1002, declineIntent, piFlags);
        } else {
            Intent declineIntent = new Intent(context, StockVoiceRelayActionReceiver.class);
            declineIntent.setAction(ACTION_DECLINE);
            declineIntent.putExtra(EXTRA_CALL_TOKEN, call.token);
            declineIntent.putExtra(EXTRA_IS_TEST, call.isTest);
            declinePi = PendingIntent.getBroadcast(context, 1002, declineIntent, piFlags);
        }

        Intent fullScreen = new Intent(context, RelayIncomingCallActivity.class);
        fullScreen.putExtra(EXTRA_CALL_TOKEN, call.token);
        fullScreen.putExtra(EXTRA_CALLER_TITLE, call.title);
        fullScreen.putExtra(EXTRA_CALLER_TEXT, relaySubtitle);
        fullScreen.putExtra(EXTRA_IS_TEST, call.isTest);
        fullScreen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent fullScreenPi = PendingIntent.getActivity(context, 1003, fullScreen, piFlags);

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CALL_CHANNEL_ID)
                : new Notification.Builder(context);

        builder.setSmallIcon(android.R.drawable.sym_call_incoming)
                .setContentTitle(call.title)
                .setContentText(relaySubtitle)
                .setCategory(Notification.CATEGORY_CALL)
                .setOngoing(true)
                .setAutoCancel(false)
                .setContentIntent(fullScreenPi)
                .setFullScreenIntent(fullScreenPi, true);

        if (Build.VERSION.SDK_INT >= 21) {
            builder.setVisibility(Notification.VISIBILITY_PUBLIC);
        }
        if (call.largeIcon != null) {
            builder.setLargeIcon(call.largeIcon);
        }

        if (Build.VERSION.SDK_INT >= 31) {
            Person.Builder personBuilder = new Person.Builder()
                    .setName(call.title)
                    .setImportant(true);
            if (call.largeIcon != null) {
                personBuilder.setIcon(Icon.createWithBitmap(call.largeIcon));
            }
            builder.setStyle(Notification.CallStyle.forIncomingCall(personBuilder.build(), declinePi, answerPi));
        } else {
            builder.setPriority(Notification.PRIORITY_MAX)
                    .setDefaults(Notification.DEFAULT_ALL)
                    .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Decline", declinePi)
                    .addAction(android.R.drawable.sym_action_call, "Answer", answerPi);
        }

        Notification notification = builder.build();
        notification.flags |= Notification.FLAG_INSISTENT | Notification.FLAG_NO_CLEAR;

        try {
            nm.notify(FALLBACK_CALL_NOTIF_ID, notification);
        } catch (Throwable t) {
            Log.e(TAG, "Failed posting fallback call notification", t);
        }

        // For self-tests, open the full-screen UI directly even when unlocked so the user can preview it.
        if (call.isTest) {
            try {
                context.startActivity(fullScreen);
            } catch (Throwable t) {
                Log.w(TAG, "Could not open test RelayIncomingCallActivity directly: " + t.getMessage());
            }
        }
    }

    public static void handleRelayAnswer(Context context, long token, boolean isTest) {
        executeRelayAnswer(context, null, token, isTest, null);
    }

    public static void handleRelayAnswerFromActivity(
            Activity activity, long token, boolean isTest, Runnable onComplete) {
        executeRelayAnswer(activity, activity, token, isTest, onComplete);
    }

    private static void executeRelayAnswer(
            Context context, Activity sourceActivity, long token, boolean isTest, Runnable onComplete) {
        if (context == null) {
            if (onComplete != null) MAIN.post(onComplete);
            return;
        }
        init(context);
        final PendingCall call;
        synchronized (CALL_LOCK) {
            if (activeCall == null || (token != 0L && activeCall.token != token)) {
                cancelFallbackNotificationOnly(context);
                if (!(sourceActivity instanceof RelayIncomingCallActivity)) {
                    RelayIncomingCallActivity.dismissIfActive();
                }
                if (onComplete != null) MAIN.post(onComplete);
                return;
            }
            clearPendingFallbackTimerLocked();
            call = activeCall;
            if (isTest || call.isTest) {
                activeCall = null;
            } else {
                call.fallbackAnswered = true;
            }
        }

        cancelFallbackNotificationOnly(context);
        if (!(sourceActivity instanceof RelayIncomingCallActivity)) {
            RelayIncomingCallActivity.dismissIfActive();
        }

        if (isTest || call.isTest) {
            releaseWakeLock();
            showToast(context, "Relay test answered OK");
            record(context, "Test Relay incoming call answered");
            if (onComplete != null) MAIN.post(onComplete);
            return;
        }

        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final Context sender = sourceActivity != null ? sourceActivity : app;
        final Runnable dispatchAnswerOnMain = () -> {
            try {
                if (call.answerIntent != null) {
                    sendPendingIntentWithBal(sender, call.answerIntent);
                    record(app, "Fallback answered via Stock Voice (" + call.title + ")");
                } else {
                    launchStockVoiceFallback(sender);
                    record(app, "Fallback Answer action missing; opened Stock Voice");
                }
            } catch (PendingIntent.CanceledException ce) {
                Log.w(TAG, "Fallback Answer intent expired: " + ce.getMessage());
                record(app, "Fallback Answer intent expired (call ended)");
            } catch (Throwable tr) {
                Log.e(TAG, "handleRelayAnswer failed", tr);
                launchStockVoiceFallback(sender);
                record(app, "Fallback Answer error: " + tr.getMessage());
            } finally {
                releaseWakeLock();
                if (onComplete != null) {
                    onComplete.run();
                }
            }
        };

        if (PatchSettings.isRelayStrictAudioMuteEnabled(app)
                && ShizukuBridge.isRunning(app) && ShizukuBridge.isAuthorized(app)) {
            Thread t = new Thread(() -> {
                try {
                    ShizukuBridge.ExecResult res = ShizukuBridge.exec(
                            app,
                            new String[]{"sh", "-c", "cmd appops set " + STOCK_VOICE_PKG + " PLAY_AUDIO allow"},
                            3_000L);
                    stockAudioTemporarilyRestored = (res.exitCode == 0);
                    Log.w(TAG, "Temporarily restored Stock Voice PLAY_AUDIO exit=" + res.exitCode);
                } catch (Throwable tr) {
                    Log.w(TAG, "Failed restoring Stock Voice PLAY_AUDIO: " + tr.getMessage());
                }
                MAIN.post(dispatchAnswerOnMain);
            }, "MorpheRelayAnswer");
            t.setDaemon(true);
            t.start();
        } else if (Looper.myLooper() == Looper.getMainLooper()) {
            dispatchAnswerOnMain.run();
        } else {
            MAIN.post(dispatchAnswerOnMain);
        }
    }

    public static void handleRelayDecline(Context context, long token, boolean isTest) {
        executeRelayDecline(context, null, token, isTest, null);
    }

    public static void handleRelayDeclineFromActivity(
            Activity activity, long token, boolean isTest, Runnable onComplete) {
        executeRelayDecline(activity, activity, token, isTest, onComplete);
    }

    private static void executeRelayDecline(
            Context context, Activity sourceActivity, long token, boolean isTest, Runnable onComplete) {
        if (context == null) {
            if (onComplete != null) MAIN.post(onComplete);
            return;
        }
        init(context);
        final PendingCall call;
        synchronized (CALL_LOCK) {
            if (activeCall == null || (token != 0L && activeCall.token != token)) {
                cancelFallbackNotificationOnly(context);
                if (!(sourceActivity instanceof RelayIncomingCallActivity)) {
                    RelayIncomingCallActivity.dismissIfActive();
                }
                if (onComplete != null) MAIN.post(onComplete);
                return;
            }
            clearPendingFallbackTimerLocked();
            call = activeCall;
            activeCall = null;
        }

        cancelFallbackNotificationOnly(context);
        if (!(sourceActivity instanceof RelayIncomingCallActivity)) {
            RelayIncomingCallActivity.dismissIfActive();
        }
        releaseWakeLock();

        if (isTest || call.isTest) {
            showToast(context, "Relay test declined OK");
            record(context, "Test Relay incoming call declined");
            if (onComplete != null) MAIN.post(onComplete);
            return;
        }

        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final Context sender = sourceActivity != null ? sourceActivity : app;
        if (call.declineIntent != null) {
            try {
                sendPendingIntentWithBal(sender, call.declineIntent);
                record(app, "Fallback declined via Stock Voice (" + call.title + ")");
            } catch (PendingIntent.CanceledException ce) {
                Log.w(TAG, "Fallback Decline intent expired: " + ce.getMessage());
                record(app, "Fallback Decline intent expired (call ended)");
            } catch (Throwable tr) {
                Log.e(TAG, "handleRelayDecline failed", tr);
                record(app, "Fallback Decline error: " + tr.getMessage());
            }
        } else {
            record(app, "Fallback Decline action missing (" + call.title + ")");
        }
        if (onComplete != null) MAIN.post(onComplete);
    }

    public static void handleRelayMarkRead(Context context, String stockKey) {
        if (context == null || stockKey == null) return;
        PendingIntent pi = MARK_READ_BY_STOCK_KEY.remove(stockKey);
        MirrorRecord mr = MIRRORS_BY_STOCK_KEY.remove(stockKey);
        if (mr != null) {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) {
                try {
                    nm.cancel(mr.mirrorId);
                } catch (Throwable ignored) {
                }
            }
        }
        if (pi != null) {
            try {
                sendPendingIntentWithBal(context, pi);
                Log.w(TAG, "Forwarded Mark-as-Read for " + stockKey);
            } catch (Throwable t) {
                Log.w(TAG, "Failed forwarding Mark-as-Read: " + t.getMessage());
            }
        }
    }

    public static void triggerTestIncomingCall(Context context) {
        if (context == null) return;
        init(context);
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final long token;
        synchronized (CALL_LOCK) {
            clearPendingFallbackTimerLocked();
            token = ++callTokenSeq;
            activeCall = new PendingCall(
                    token,
                    "test:" + token,
                    "Relay Test Call",
                    "Verifies CallStyle ringtone & lockscreen UI (auto-closes in 10s)",
                    null,
                    null,
                    null,
                    true);
            final Runnable autoDismiss = () -> {
                boolean mine;
                synchronized (CALL_LOCK) {
                    mine = activeCall != null && activeCall.token == token && activeCall.isTest;
                    if (mine) {
                        clearPendingFallbackTimerLocked();
                        activeCall = null;
                    }
                }
                if (mine) {
                    dismissFallbackUi(app);
                    record(app, "Test Relay incoming call auto-dismissed");
                }
            };
            pendingTestDismissTask = autoDismiss;
            MAIN.postDelayed(autoDismiss, TEST_CALL_AUTO_DISMISS_MS);
        }
        triggerFallbackIfCurrent(app, token);
    }

    // endregion

    // region Instant 0ms message/voicemail/missed-call mirroring.

    private static void mirrorStockMessageNotification(
            Context context,
            StatusBarNotification sbn,
            Notification n,
            String stockKey,
            String title,
            String text) {
        String normTitle = normalize(title);
        String normText = normalize(text);
        long now = SystemClock.elapsedRealtime();
        pruneRecentNative(now);

        for (NativeRecord nr : RECENT_PATCHED_NATIVE) {
            if (matches(normTitle, normText, nr.normTitle, nr.normText)) {
                Log.w(TAG, "Skipping mirror — Patched Voice already posted native notification");
                return;
            }
        }

        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        ensureMessageChannel(nm);

        int mirrorId = MSG_NOTIF_ID_BASE + ((stockKey.hashCode() & 0x7fffffff) % MSG_NOTIF_ID_SPAN);
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) piFlags |= PendingIntent.FLAG_IMMUTABLE;

        Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null) {
            launch = new Intent(context, PatchSettingsActivity.class);
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentPi = PendingIntent.getActivity(context, mirrorId, launch, piFlags);

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, MSG_CHANNEL_ID)
                : new Notification.Builder(context);

        builder.setSmallIcon(android.R.drawable.sym_action_chat)
                .setContentTitle(title)
                .setContentText(text)
                .setWhen(n.when > 0 ? n.when : System.currentTimeMillis())
                .setShowWhen(true)
                .setAutoCancel(true)
                .setContentIntent(contentPi);

        if (n.category != null) {
            builder.setCategory(n.category);
        }
        if (text != null && text.length() > 40) {
            builder.setStyle(new Notification.BigTextStyle().bigText(text));
        }
        Bitmap largeIcon = extractLargeIcon(context, n);
        if (largeIcon != null) {
            builder.setLargeIcon(largeIcon);
        }

        PendingIntent markReadPi = extractMarkReadIntent(n);
        if (markReadPi != null) {
            MARK_READ_BY_STOCK_KEY.put(stockKey, markReadPi);
            Intent readAction = new Intent(context, StockVoiceRelayActionReceiver.class);
            readAction.setAction(ACTION_MARK_READ);
            readAction.putExtra(EXTRA_STOCK_KEY, stockKey);
            PendingIntent readTrampoline = PendingIntent.getBroadcast(context, mirrorId + 1000, readAction, piFlags);
            builder.addAction(android.R.drawable.ic_menu_view, "Mark as read", readTrampoline);
        }

        try {
            nm.notify(mirrorId, builder.build());
            MIRRORS_BY_STOCK_KEY.put(stockKey, new MirrorRecord(stockKey, mirrorId, normTitle, normText, now));
            record(context, "Mirrored notification: " + (title.isEmpty() ? "(untitled)" : title));
        } catch (Throwable t) {
            Log.e(TAG, "Failed posting mirrored notification", t);
        }
    }

    // endregion

    // region Shizuku setup, restore & legacy v1.0.11 cleanup helpers.

    public static OpResult applyRelaySetupViaShizuku(Context context) {
        if (context == null) return new OpResult(false, "Context unavailable");
        Context ctx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!ShizukuBridge.isRunning(ctx)) {
            return new OpResult(false, "Shizuku is not running. Start Shizuku first.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new OpResult(false, "Shizuku is not authorized. Grant permission first.");
        }
        String selfPkg = sanitizePackage(ctx.getPackageName());
        String listener = selfPkg + "/" + StockVoiceRelayService.class.getName();
        boolean strictMute = PatchSettings.isRelayStrictAudioMuteEnabled(ctx);

        StringBuilder sb = new StringBuilder();
        sb.append("cmd notification allow_listener ").append(listener).append(" 2>&1; ");
        sb.append("cmd appops set ").append(STOCK_VOICE_PKG).append(" USE_FULL_SCREEN_INTENT ignore 2>/dev/null; ");
        sb.append("cmd appops set ").append(selfPkg).append(" USE_FULL_SCREEN_INTENT allow 2>/dev/null; ");
        if (strictMute) {
            sb.append("cmd appops set ").append(STOCK_VOICE_PKG).append(" PLAY_AUDIO ignore 2>/dev/null; ");
            sb.append("cmd appops set ").append(STOCK_VOICE_PKG).append(" VIBRATE ignore 2>/dev/null; ");
        }
        sb.append("true");

        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", sb.toString()}, CMD_TIMEOUT_MS);
        if (res.exitCode == 0) {
            String msg = "Relay setup applied (Notification Access + FSI"
                    + (strictMute ? " + strict audio mute" : "") + ")";
            record(ctx, msg);
            return new OpResult(true, msg);
        }
        String err = "Setup command exited " + res.exitCode + (res.output.isEmpty() ? "" : ": " + res.output);
        record(ctx, err);
        return new OpResult(false, err);
    }

    public static OpResult setStrictAudioMuteViaShizuku(Context context, boolean enable) {
        if (context == null) return new OpResult(false, "Context unavailable");
        Context ctx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!ShizukuBridge.isRunning(ctx)) {
            return new OpResult(false, "Shizuku is not running.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new OpResult(false, "Shizuku is not authorized.");
        }
        String mode = enable ? "ignore" : "default";
        String cmd = "cmd appops set " + STOCK_VOICE_PKG + " PLAY_AUDIO " + mode + " 2>/dev/null; "
                + "cmd appops set " + STOCK_VOICE_PKG + " VIBRATE " + mode + " 2>/dev/null; true";
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", cmd}, CMD_TIMEOUT_MS);
        if (res.exitCode == 0) {
            if (!enable) stockAudioTemporarilyRestored = false;
            String msg = enable
                    ? "Strict Stock Voice audio/vibration mute enabled"
                    : "Stock Voice audio/vibration restored to default";
            record(ctx, msg);
            return new OpResult(true, msg);
        }
        return new OpResult(false, "Exited " + res.exitCode + (res.output.isEmpty() ? "" : ": " + res.output));
    }

    private static void reApplyStrictAudioMuteAsync(Context context) {
        if (!PatchSettings.isRelayStrictAudioMuteEnabled(context)) {
            stockAudioTemporarilyRestored = false;
            return;
        }
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Thread t = new Thread(() -> {
            if (ShizukuBridge.isRunning(app) && ShizukuBridge.isAuthorized(app)) {
                ShizukuBridge.ExecResult res = ShizukuBridge.exec(
                        app,
                        new String[]{"sh", "-c", "cmd appops set " + STOCK_VOICE_PKG + " PLAY_AUDIO ignore 2>/dev/null"},
                        3_000L);
                if (res.exitCode == 0) {
                    stockAudioTemporarilyRestored = false;
                }
                Log.w(TAG, "Re-muted Stock Voice PLAY_AUDIO exit=" + res.exitCode);
            }
        }, "MorpheRelayReMute");
        t.setDaemon(true);
        t.start();
    }

    public static OpResult restoreStockVoiceDefaultsViaShizuku(Context context) {
        if (context == null) return new OpResult(false, "Context unavailable");
        Context ctx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!ShizukuBridge.isRunning(ctx)) {
            return new OpResult(false, "Shizuku is not running. Start Shizuku to restore Stock Voice defaults.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new OpResult(false, "Shizuku is not authorized.");
        }
        String selfPkg = sanitizePackage(ctx.getPackageName());
        String listener = selfPkg + "/" + StockVoiceRelayService.class.getName();
        String cmd = "cmd appops set " + STOCK_VOICE_PKG + " PLAY_AUDIO default 2>/dev/null; "
                + "cmd appops set " + STOCK_VOICE_PKG + " VIBRATE default 2>/dev/null; "
                + "cmd appops set " + STOCK_VOICE_PKG + " USE_FULL_SCREEN_INTENT default 2>/dev/null; "
                + "cmd notification disallow_listener " + listener + " 2>/dev/null; true";
        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", cmd}, CMD_TIMEOUT_MS);
        stockAudioTemporarilyRestored = false;
        PatchSettings.setRelayStrictAudioMuteEnabled(ctx, false);
        cancelPendingAndDismissFallback(ctx, "Stock Voice restored");
        if (res.exitCode == 0) {
            String msg = "Stock Voice appops and Notification Access restored to defaults";
            record(ctx, msg);
            return new OpResult(true, msg);
        }
        return new OpResult(false, "Exited " + res.exitCode + (res.output.isEmpty() ? "" : ": " + res.output));
    }

    /**
     * Reverts old v1.0.11 / MicroG 7 keep-alive exemptions for app.revanced.android.gms and this
     * patched Voice package ONLY, preserving all other apps' settings.
     */
    public static OpResult cleanupLegacyV1011ExemptionsViaShizuku(Context context) {
        if (context == null) return new OpResult(false, "Context unavailable");
        Context ctx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        if (!ShizukuBridge.isRunning(ctx)) {
            return new OpResult(false, "Shizuku is not running. Start Shizuku to clean up legacy exemptions.");
        }
        if (!ShizukuBridge.isAuthorized(ctx)) {
            return new OpResult(false, "Shizuku is not authorized.");
        }
        String selfPkg = sanitizePackage(ctx.getPackageName());
        StringBuilder script = new StringBuilder();
        appendLegacyPkgRevert(script, LEGACY_GMS_PKG);
        appendLegacyPkgRevert(script, selfPkg);

        if (PatchSettings.isXiaomiDevice()) {
            script.append("rm_wl() { ")
                    .append("cur=$(settings get system \"$1\" 2>/dev/null); ")
                    .append("[ -z \"$cur\" ] || [ \"$cur\" = \"null\" ] && return 0; ")
                    .append("out=\"\"; OLDIFS=\"$IFS\"; IFS=,; ")
                    .append("for item in $cur; do ")
                    .append("[ -z \"$item\" ] && continue; ")
                    .append("[ \"$item\" = \"$2\" ] && continue; ")
                    .append("[ \"$item\" = \"$3\" ] && continue; ")
                    .append("out=\"${out:+$out,}$item\"; ")
                    .append("done; IFS=\"$OLDIFS\"; ")
                    .append("if [ -z \"$out\" ]; then ")
                    .append("settings delete system \"$1\" 2>/dev/null; ")
                    .append("else ")
                    .append("settings put system \"$1\" \"$out\" 2>/dev/null; ")
                    .append("fi; ")
                    .append("}; ")
                    .append("rm_wl cloud_memory_freeze_whitelist ").append(LEGACY_GMS_PKG).append(' ').append(selfPkg).append("; ")
                    .append("rm_wl cloud_network_priority_whitelist ").append(LEGACY_GMS_PKG).append(' ').append(selfPkg).append("; ")
                    .append("rm_wl cloud_lowlatency_whitelist ").append(LEGACY_GMS_PKG).append(' ').append(selfPkg).append("; ");
        }
        script.append("true");

        ShizukuBridge.ExecResult res = ShizukuBridge.exec(ctx, new String[]{"sh", "-c", script.toString()}, CMD_TIMEOUT_MS);
        if (res.exitCode == 0) {
            String msg = "Cleaned up legacy v1.0.11 / MicroG 7 exemptions for " + LEGACY_GMS_PKG + " & " + selfPkg;
            record(ctx, msg);
            return new OpResult(true, msg);
        }
        return new OpResult(false, "Cleanup exited " + res.exitCode + (res.output.isEmpty() ? "" : ": " + res.output));
    }

    private static void appendLegacyPkgRevert(StringBuilder sb, String pkg) {
        sb.append("cmd appops set ").append(pkg).append(" RUN_IN_BACKGROUND default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" RUN_ANY_IN_BACKGROUND default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" WAKE_LOCK default 2>/dev/null; ");
        sb.append("cmd appops set ").append(pkg).append(" START_FOREGROUND default 2>/dev/null; ");
        sb.append("dumpsys deviceidle whitelist -").append(pkg).append(" >/dev/null 2>&1; ");
        sb.append("cmd deviceidle except-idle-whitelist -").append(pkg).append(" >/dev/null 2>&1; ");
        sb.append("am set-standby-bucket ").append(pkg).append(" working_set 2>/dev/null; ");
    }

    // endregion

    // region Notification classification & helpers.

    static boolean isIncomingCallNotification(Notification n) {
        if (n == null) return false;
        Bundle extras = n.extras;
        if (extras != null && extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false)) {
            return false;
        }
        boolean hasAnswer = extractAnswerIntent(n) != null;
        boolean hasDecline = extractDeclineIntent(n) != null;
        if (hasAnswer && hasDecline) {
            return true;
        }
        if (Build.VERSION.SDK_INT >= 31 && extras != null) {
            String template = extras.getString(Notification.EXTRA_TEMPLATE);
            if ("android.app.Notification$CallStyle".equals(template)) {
                int callType = extras.getInt("android.callType", -1);
                if (callType == 1) return true; // CALL_TYPE_INCOMING
                if (callType == 2) return false; // CALL_TYPE_ONGOING
            }
        }
        return Notification.CATEGORY_CALL.equals(n.category) && hasAnswer;
    }

    static boolean isOngoingCallNotification(Notification n) {
        if (n == null) return false;
        Bundle extras = n.extras;
        if (extras != null && extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false)) {
            return true;
        }
        if (Build.VERSION.SDK_INT >= 31 && extras != null) {
            String template = extras.getString(Notification.EXTRA_TEMPLATE);
            if ("android.app.Notification$CallStyle".equals(template)
                    && extras.getInt("android.callType", -1) == 2) {
                return true;
            }
        }
        return Notification.CATEGORY_CALL.equals(n.category)
                && (n.flags & Notification.FLAG_ONGOING_EVENT) != 0
                && extractAnswerIntent(n) == null;
    }

    private static boolean isCallPreparingNotification(Notification n, String title, String text) {
        if (n == null) return false;
        if (Build.VERSION.SDK_INT >= 26 && "ONGOING_CALL_V2".equals(n.getChannelId())) {
            return true;
        }
        String normTitle = normalize(title);
        String normText = normalize(text);
        return normTitle.contains("preparing for an internet call")
                || normText.contains("preparing for an internet call")
                || normTitle.contains("preparing for a call")
                || normText.contains("preparing for a call");
    }

    private static boolean isNonMessageServiceNotification(StatusBarNotification sbn, Notification n) {
        if (n == null) return true;
        if ((n.flags & (Notification.FLAG_FOREGROUND_SERVICE
                | Notification.FLAG_NO_CLEAR
                | Notification.FLAG_ONGOING_EVENT)) != 0) {
            return true;
        }
        if ((n.flags & Notification.FLAG_LOCAL_ONLY) != 0 && sbn != null && !sbn.isClearable()) {
            return true;
        }
        if (Notification.CATEGORY_SERVICE.equals(n.category)
                || Notification.CATEGORY_PROGRESS.equals(n.category)) {
            return true;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            String channel = n.getChannelId();
            if ("BackgroundProcessingNotification".equals(channel)
                    || "ONGOING_CALL_V2".equals(channel)) {
                return true;
            }
        }
        return false;
    }

    private static void snoozeStockCallNotification(StockVoiceRelayService service, StatusBarNotification sbn) {
        if (service == null || sbn == null) return;
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                service.snoozeNotification(sbn.getKey(), CALL_SNOOZE_MS);
            } catch (Throwable t) {
                Log.w(TAG, "Call snoozeNotification failed, falling back to hide: " + t.getMessage());
                hideStockNotification(service, sbn, CALL_SNOOZE_MS);
            }
        } else {
            hideStockNotification(service, sbn, CALL_SNOOZE_MS);
        }
    }

    @SuppressWarnings("deprecation")
    private static PendingIntent extractAnswerIntent(Notification n) {
        if (n == null) return null;
        if (Build.VERSION.SDK_INT >= 31 && n.extras != null) {
            PendingIntent pi = n.extras.getParcelable(Notification.EXTRA_ANSWER_INTENT);
            if (pi != null) return pi;
        }
        if (n.actions != null) {
            for (Notification.Action a : n.actions) {
                if (a == null || a.actionIntent == null || a.title == null) continue;
                String t = a.title.toString().toLowerCase(Locale.US);
                if (t.contains("answer") || t.contains("accept")) {
                    return a.actionIntent;
                }
            }
        }
        return null;
    }

    @SuppressWarnings("deprecation")
    private static PendingIntent extractDeclineIntent(Notification n) {
        if (n == null) return null;
        if (Build.VERSION.SDK_INT >= 31 && n.extras != null) {
            PendingIntent pi = n.extras.getParcelable(Notification.EXTRA_DECLINE_INTENT);
            if (pi != null) return pi;
        }
        if (n.actions != null) {
            for (Notification.Action a : n.actions) {
                if (a == null || a.actionIntent == null || a.title == null) continue;
                String t = a.title.toString().toLowerCase(Locale.US);
                if (t.contains("decline") || t.contains("reject") || t.contains("dismiss")
                        || t.contains("ignore") || t.contains("hang up")) {
                    return a.actionIntent;
                }
            }
        }
        return null;
    }

    private static PendingIntent extractMarkReadIntent(Notification n) {
        if (n == null || n.actions == null) return null;
        for (Notification.Action a : n.actions) {
            if (a == null || a.actionIntent == null || a.title == null) continue;
            if (a.getRemoteInputs() != null && a.getRemoteInputs().length > 0) continue;
            String t = a.title.toString().toLowerCase(Locale.US);
            if (t.contains("mark as read") || t.equals("read")) {
                return a.actionIntent;
            }
        }
        return null;
    }

    @SuppressWarnings("deprecation")
    private static String extractTitle(Notification n) {
        if (n == null || n.extras == null) return "";
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                Person p = n.extras.getParcelable("android.callPerson");
                if (p != null && !TextUtils.isEmpty(p.getName())) {
                    return p.getName().toString();
                }
            } catch (Throwable ignored) {
            }
        }
        CharSequence title = n.extras.getCharSequence(Notification.EXTRA_TITLE);
        return title == null ? "" : title.toString().trim();
    }

    private static String extractText(Notification n) {
        if (n == null || n.extras == null) return "";
        CharSequence big = n.extras.getCharSequence(Notification.EXTRA_BIG_TEXT);
        if (!TextUtils.isEmpty(big)) return big.toString().trim();
        CharSequence text = n.extras.getCharSequence(Notification.EXTRA_TEXT);
        return text == null ? "" : text.toString().trim();
    }

    @SuppressWarnings("deprecation")
    private static Bitmap extractLargeIcon(Context context, Notification n) {
        if (n == null) return null;
        try {
            if (n.largeIcon != null) return n.largeIcon;
            if (Build.VERSION.SDK_INT >= 23 && n.getLargeIcon() != null) {
                android.graphics.drawable.Drawable d = n.getLargeIcon().loadDrawable(context);
                if (d instanceof android.graphics.drawable.BitmapDrawable) {
                    return ((android.graphics.drawable.BitmapDrawable) d).getBitmap();
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void hideStockNotification(StockVoiceRelayService service, StatusBarNotification sbn, long snoozeMs) {
        if (service == null || sbn == null) return;
        try {
            if (sbn.isClearable() && !sbn.isOngoing()) {
                service.cancelNotification(sbn.getKey());
            } else if (Build.VERSION.SDK_INT >= 26) {
                service.snoozeNotification(sbn.getKey(), snoozeMs);
            } else {
                service.cancelNotification(sbn.getKey());
            }
        } catch (Throwable t) {
            Log.w(TAG, "hideStockNotification failed: " + t.getMessage());
        }
    }

    private static void ensureCallChannel(NotificationManager nm) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationChannel ch = nm.getNotificationChannel(CALL_CHANNEL_ID);
        if (ch != null) return;
        ch = new NotificationChannel(CALL_CHANNEL_ID, "Relay incoming calls", NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("Fallback incoming call ringtone and full-screen alert relayed from stock Google Voice.");
        ch.enableVibration(true);
        ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        Uri ringtone = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
        AudioAttributes aa = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        ch.setSound(ringtone, aa);
        nm.createNotificationChannel(ch);
    }

    private static void ensureMessageChannel(NotificationManager nm) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationChannel ch = nm.getNotificationChannel(MSG_CHANNEL_ID);
        if (ch != null) return;
        ch = new NotificationChannel(MSG_CHANNEL_ID, "Relay texts & voicemails", NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("Mirrored texts, voicemails, and missed calls relayed from stock Google Voice.");
        ch.enableVibration(true);
        ch.setLockscreenVisibility(Notification.VISIBILITY_PRIVATE);
        nm.createNotificationChannel(ch);
    }

    private static void sendPendingIntentWithBal(Context context, PendingIntent pi) throws PendingIntent.CanceledException {
        if (Build.VERSION.SDK_INT >= 34) {
            try {
                ActivityOptions opts = ActivityOptions.makeBasic();
                Method m = ActivityOptions.class.getMethod("setPendingIntentBackgroundActivityStartMode", int.class);
                int modeAllowed = ActivityOptions.class.getField("MODE_BACKGROUND_ACTIVITY_START_ALLOWED").getInt(null);
                m.invoke(opts, modeAllowed);
                pi.send(context, 0, null, null, null, null, opts.toBundle());
                return;
            } catch (Throwable t) {
                Log.d(TAG, "BAL options reflection skipped: " + t.getMessage());
            }
        }
        pi.send();
    }

    private static void launchStockVoiceFallback(Context context) {
        try {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(STOCK_VOICE_PKG);
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(launch);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void cancelPendingAndDismissFallback(Context context, String reason) {
        synchronized (CALL_LOCK) {
            clearPendingFallbackTimerLocked();
            activeCall = null;
        }
        dismissFallbackUi(context);
        releaseWakeLock();
        if (reason != null) record(context, reason);
    }

    private static void clearPendingFallbackTimerLocked() {
        if (pendingFallbackTask != null) {
            MAIN.removeCallbacks(pendingFallbackTask);
            pendingFallbackTask = null;
        }
        if (pendingTestDismissTask != null) {
            MAIN.removeCallbacks(pendingTestDismissTask);
            pendingTestDismissTask = null;
        }
    }

    private static void cancelFallbackNotificationOnly(Context context) {
        if (context == null) return;
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) {
            try {
                nm.cancel(FALLBACK_CALL_NOTIF_ID);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void dismissFallbackUi(Context context) {
        cancelFallbackNotificationOnly(context);
        RelayIncomingCallActivity.dismissIfActive();
    }

    private static void acquireWakeLock(Context context) {
        try {
            if (activeWakeLock == null) {
                PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
                if (pm != null) {
                    activeWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MorpheVoice:RelayWake");
                    activeWakeLock.setReferenceCounted(false);
                }
            }
            if (activeWakeLock != null) {
                activeWakeLock.acquire(WAKE_LOCK_TIMEOUT_MS);
            }
        } catch (Throwable t) {
            Log.w(TAG, "WakeLock acquire failed: " + t.getMessage());
        }
    }

    private static void releaseWakeLock() {
        try {
            if (activeWakeLock != null && activeWakeLock.isHeld()) {
                activeWakeLock.release();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void pruneRecentNative(long nowMs) {
        List<NativeRecord> stale = new ArrayList<>();
        for (NativeRecord nr : RECENT_PATCHED_NATIVE) {
            if (nowMs - nr.postedAtMs > NATIVE_DEDUP_WINDOW_MS) {
                stale.add(nr);
            }
        }
        if (!stale.isEmpty()) {
            RECENT_PATCHED_NATIVE.removeAll(stale);
        }
    }

    private static boolean matches(String t1, String x1, String t2, String x2) {
        boolean titleOk = (!t1.isEmpty() && !t2.isEmpty())
                && (t1.equals(t2) || t1.contains(t2) || t2.contains(t1));
        if (!titleOk) return false;
        if (x1.isEmpty() || x2.isEmpty()) return true;
        return x1.equals(x2) || x1.contains(x2) || x2.contains(x1);
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.US);
    }

    private static void record(Context context, String msg) {
        Log.w(TAG, msg);
        if (context != null) {
            PatchSettings.recordRelayStatus(context, msg);
        }
    }

    private static void showToast(Context context, String msg) {
        MAIN.post(() -> {
            try {
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
        });
    }

    @SuppressWarnings("deprecation")
    static String getAppVersionName(Context context, String pkg) {
        if (context == null || pkg == null) return null;
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo pi = Build.VERSION.SDK_INT >= 33
                    ? pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                    : pm.getPackageInfo(pkg, 0);
            return pi != null && pi.versionName != null ? pi.versionName : "installed";
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String sanitizePackage(String pkg) {
        if (pkg == null) return "";
        StringBuilder sb = new StringBuilder(pkg.length());
        for (int i = 0; i < pkg.length(); i++) {
            char c = pkg.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '.' || c == '_') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // endregion
}
