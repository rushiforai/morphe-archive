package app.template.extension.weathermaster;

import android.content.Context;
import android.content.Intent;
import android.util.Log;


import app.template.extension.bridge.BridgeConstants;
import app.template.extension.bridge.BridgeLog;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * WeatherMaster side of the weather bridge. The patched app calls
 * {@link #onWeatherUpdated(Context, Object)} after every refresh of the default location
 * (background worker and in-app). The payload is stored, and Niagara Launcher is told with an
 * explicit broadcast so it can pull the data over AIDL ({@link WeatherBridgeService}).
 */
@SuppressWarnings("unused")
public final class WeatherMasterBridge {

    private static final String TAG = "WeatherBridge";
    private static final String PAYLOAD_FILE = "weather_bridge_payload.json";
    /** A suspend function can be re-entered when it resumes, so drop calls that arrive back to back. */
    private static final long DEBOUNCE_MS = 2_000L;

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "weather-bridge");
        thread.setDaemon(true);
        return thread;
    });

    /** How long Niagara's request may wait for WeatherMaster's refresh to finish. */
    private static final long REFRESH_WAIT_MS = 10_000L;
    /** Never start WeatherMaster's updater more often than this, whoever asks. */
    private static final long REFRESH_COOLDOWN_MS = 2L * 60L * 1000L;

    private static volatile String latest;
    private static volatile long lastBroadcastAt;
    private static volatile CountDownLatch refreshWaiter;
    private static volatile long lastRefreshStartedAt;

    private WeatherMasterBridge() {
    }

    /** Called by the patched app. Never throws and never blocks the caller. */
    public static void onWeatherUpdated(Context context, Object weather) {
        BridgeLog.init(context);
        if (BridgeLog.enabled()) {
            BridgeLog.log("hook fired on " + Thread.currentThread().getName());
        }
        if (context == null || weather == null) {
            return;
        }
        final Context app = context.getApplicationContext() != null
            ? context.getApplicationContext() : context;
        try {
            EXECUTOR.execute(() -> publish(app, weather));
        } catch (Throwable t) {
            Log.e(TAG, "could not schedule publish", t);
        }
    }

    private static void publish(Context context, Object weather) {
        try {
            publishNow(context, weather);
        } finally {
            clearUpdateNotification(context);
            CountDownLatch waiter = refreshWaiter;
            if (waiter != null) {
                waiter.countDown();
            }
        }
    }

    private static void publishNow(Context context, Object weather) {
        try {
            long now = System.currentTimeMillis();
            if (now - lastBroadcastAt < DEBOUNCE_MS) {
                BridgeLog.log("duplicate call skipped");
                return;
            }
            String json = WeatherPayloadBuilder.build(context, weather);
            if (json == null) {
                Log.w(TAG, "weather has no usable data, nothing published");
                return;
            }
            latest = json;
            writeFile(context, json);
            lastBroadcastAt = now;

            Intent intent = new Intent(BridgeConstants.ACTION_WEATHER_UPDATED)
                .setPackage(BridgeConstants.NIAGARA_PACKAGE)
                .addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
            context.sendBroadcast(intent);
            if (BridgeLog.enabled()) {
                BridgeLog.log("published " + summary(json) + ", broadcast sent");
            }
        } catch (Throwable t) {
            Log.e(TAG, "publish failed", t);
        }
    }

    /**
     * Returns the latest payload. When its data is older than {@code minAgeMillis}, runs
     * WeatherMaster's own background update first and waits for it. WeatherMaster limits web
     * requests itself, so when it is too early it answers from its cache and nothing is fetched.
     */
    static String refreshIfStale(Context context, long minAgeMillis) {
        String payload = readPayload(context);
        long now = System.currentTimeMillis();
        if (BridgeLog.enabled()) {
            BridgeLog.log("refresh request: payload " + (payload == null ? "none" : summary(payload)));
        }
        if (payload != null && now - payloadTimeMillis(payload) < minAgeMillis) {
            BridgeLog.log("refresh request: data is fresh, answering at once");
            return payload;
        }
        if (now - lastRefreshStartedAt < REFRESH_COOLDOWN_MS) {
            BridgeLog.log("refresh request: cooldown, answering with what exists");
            return payload;
        }
        CountDownLatch waiter = new CountDownLatch(1);
        refreshWaiter = waiter;
        try {
            lastRefreshStartedAt = now;
            if (!enqueueUpdate(context)) {
                return payload;
            }
            boolean published = waiter.await(REFRESH_WAIT_MS, TimeUnit.MILLISECONDS);
            if (BridgeLog.enabled()) {
                BridgeLog.log("refresh request: payload published=" + published + " after "
                    + (System.currentTimeMillis() - now) + " ms, replying now");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            refreshWaiter = null;
        }
        return readPayload(context);
    }

    private static long payloadTimeMillis(String payload) {
        try {
            return new org.json.JSONObject(payload).optLong("timestamp", 0L) * 1000L;
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * Runs WeatherMaster's background update worker once. Its Hilt worker factory builds the
     * worker with everything it needs, which also works when the process was just started. The
     * worker calls the widget updater, which publishes the new payload. Done by reflection
     * because the extension cannot link against WeatherMaster or WorkManager.
     */
    private static boolean enqueueUpdate(Context context) {
        try {
            Class<?> manager = Class.forName("androidx.work.WorkManager");
            Object instance = manager.getMethod("getInstance", Context.class).invoke(null, context);
            Class<?> worker = Class.forName(
                "com.pranshulgg.weather_master_app.data.worker.WeatherWorker");
            Class<?> builder = Class.forName("androidx.work.OneTimeWorkRequest$Builder");
            Object request = builder.getMethod("build")
                .invoke(builder.getConstructor(Class.class).newInstance(worker));
            manager.getMethod("enqueue", Class.forName("androidx.work.WorkRequest"))
                .invoke(instance, request);
            Object id = request.getClass().getMethod("getId").invoke(request);
            if (BridgeLog.enabled()) {
                BridgeLog.log("update worker enqueued, id=" + id);
            }
            if (BridgeLog.enabled()) {
                watchWork(instance, id, System.currentTimeMillis());
            }
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "could not start the weather update", t);
            BridgeLog.log("could not start the update worker", t);
            return false;
        }
    }

    /** DIAGNOSTICS: follows the enqueued worker and logs how and when it ends, and why. */
    private static void watchWork(final Object manager, final Object id, final long startedAt) {
        Thread thread = new Thread(() -> {
            String last = null;
            long deadline = System.currentTimeMillis() + 60_000L;
            try {
                while (System.currentTimeMillis() < deadline) {
                    Object future = manager.getClass()
                        .getMethod("getWorkInfoById", java.util.UUID.class).invoke(manager, id);
                    Object info = ((java.util.concurrent.Future<?>) future).get(2, TimeUnit.SECONDS);
                    if (info == null) {
                        BridgeLog.log("update worker: no work info any more");
                        return;
                    }
                    Object state = info.getClass().getMethod("getState").invoke(info);
                    String name = String.valueOf(state);
                    long since = System.currentTimeMillis() - startedAt;
                    if (!name.equals(last)) {
                        if (BridgeLog.enabled()) {
                            BridgeLog.log("update worker " + name + " +" + since + " ms");
                        }
                        last = name;
                    }
                    if ((Boolean) state.getClass().getMethod("isFinished").invoke(state)) {
                        String reason;
                        try {
                            reason = String.valueOf(info.getClass().getMethod("getStopReason").invoke(info));
                        } catch (Throwable t) {
                            reason = "n/a";
                        }
                        if (BridgeLog.enabled()) {
                            BridgeLog.log("update worker finished: " + name + ", stopReason=" + reason
                                + ", attempts=" + info.getClass().getMethod("getRunAttemptCount").invoke(info)
                                + ", +" + since + " ms, " + sinceNiagara());
                        }
                        return;
                    }
                    Thread.sleep(250L);
                }
                if (BridgeLog.enabled()) {
                    BridgeLog.log("update worker still not finished after 60 s, " + sinceNiagara());
                }
            } catch (Throwable t) {
                BridgeLog.log("could not follow the update worker", t);
            }
        }, "weather-bridge-watch");
        thread.setDaemon(true);
        thread.start();
    }

    // Set by the service, read here and in the failure hook to see how things line up in time.
    static volatile long lastBindAt;
    static volatile long lastUnbindAt;

    static String sinceNiagara() {
        long now = System.currentTimeMillis();
        return "since Niagara bound: " + (lastBindAt == 0 ? "never" : (now - lastBindAt) + " ms")
            + ", since it unbound: " + (lastUnbindAt == 0 ? "never" : (now - lastUnbindAt) + " ms");
    }

    /**
     * DIAGNOSTICS: called when WeatherMaster is about to show "Background update failed". Logs
     * what it says and how long ago Niagara bound and unbound.
     */
    public static void onUpdateFailed(String error, Context context) {
        BridgeLog.init(context);
        StringBuilder stack = new StringBuilder();
        StackTraceElement[] frames = new Throwable().getStackTrace();
        for (int i = 1; i < frames.length && i < 12; i++) {
            stack.append("\n    at ").append(frames[i]);
        }
        if (BridgeLog.enabled()) {
            BridgeLog.log("update FAILED: \"" + error + "\" on " + Thread.currentThread().getName()
                + ", " + sinceNiagara() + stack);
        }
    }

    /** DIAGNOSTICS: a short description of a payload. */
    static String summary(String json) {
        try {
            org.json.JSONObject root = new org.json.JSONObject(json);
            org.json.JSONObject current = root.getJSONObject("forecast").getJSONObject("current");
            long timestamp = root.optLong("timestamp", 0L);
            return "timestamp age " + ((System.currentTimeMillis() / 1000L) - timestamp)
                + " s, current temp " + current.getDouble("temp");
        } catch (Exception e) {
            return json.length() + " bytes";
        }
    }

    /**
     * WeatherMaster's background update worker posts an "Updating weather" notification when it
     * starts and removes it when it ends. The payload is published at the very start of the
     * widget update, and once whoever asked for it unbinds, the process can be stopped before
     * the worker gets to remove it, which leaves the notification behind. The update is done
     * as far as the notification is concerned once the payload is out, so remove it here too.
     */
    private static void clearUpdateNotification(Context context) {
        try {
            int id = Class.forName(
                "com.pranshulgg.weather_master_app.data.worker.notification"
                    + ".BackgroundUpdateNotificationConfig")
                .getField("NOTIFICATION_ID").getInt(null);
            ((android.app.NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(id);
            BridgeLog.log("update notification cleared by the bridge");
        } catch (Throwable t) {
            Log.w(TAG, "could not clear the update notification", t);
        }
    }

    /** Latest payload for the AIDL service, or null before the first refresh. */
    static String readPayload(Context context) {
        String cached = latest;
        if (cached != null) {
            return cached;
        }
        try {
            File file = new File(context.getFilesDir(), PAYLOAD_FILE);
            if (!file.isFile()) {
                return null;
            }
            try (FileInputStream in = new FileInputStream(file)) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) > 0) {
                    out.write(buffer, 0, read);
                }
                latest = out.toString(StandardCharsets.UTF_8.name());
                return latest;
            }
        } catch (Throwable t) {
            Log.e(TAG, "could not read stored payload", t);
            return null;
        }
    }

    private static void writeFile(Context context, String json) throws Exception {
        File target = new File(context.getFilesDir(), PAYLOAD_FILE);
        File temp = new File(context.getFilesDir(), PAYLOAD_FILE + ".tmp");
        try (FileOutputStream out = new FileOutputStream(temp)) {
            out.write(json.getBytes(StandardCharsets.UTF_8));
        }
        if (!temp.renameTo(target)) {
            throw new java.io.IOException("rename failed");
        }
    }
}
