package app.template.extension.sofascore;

import android.app.AlarmManager;
import android.app.Application;
import android.app.PendingIntent;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import app.template.extension.hevalcontrols.AppContext;
import app.template.extension.hevalcontrols.HevalSettings;

import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * "Delay alerts" in Sofascore's Patch settings: holds a push that opens a match and hands it to the app
 * again later.
 *
 * <p>The whole push waits, not the finished notification. When its time comes the app's own
 * onMessageReceived gets the same message, so Spoiler-free, Quiet hours, the alert's settings and
 * channel, reading aloud, the update of an earlier alert and its picture are all decided at that moment.
 * Which alerts wait: {@link SpoilerFree#opensMatch}. Everything else passes at once.
 *
 * <p>The wake-up is an inexact alarm that also goes off while the phone sleeps (an exact one needs a
 * special permission the user has to grant) plus a timer while the process runs. Both send Firebase's
 * own manifest receiver an empty message with {@link #WAKE}, which comes back to {@link #holds} inside
 * the app's push service. Every push and the first start after a reboot show what is due as well.
 * Order, storage and failures: {@link AlertQueue}.
 */
@SuppressWarnings("unused")
public final class DelayedAlerts {
    static final String SECONDS_30 = "sofascore.delay_alerts_30s";
    static final String MINUTE_1 = "sofascore.delay_alerts_1m";
    static final String MINUTES_2 = "sofascore.delay_alerts_2m";
    static final String MINUTES_3 = "sofascore.delay_alerts_3m";
    static final String MINUTES_5 = "sofascore.delay_alerts_5m";

    /** The extra of the message that only asks to show the held alerts that are due. */
    private static final String WAKE = "heval_delayed_alerts";
    /** The key of a push's own JSON. */
    private static final String NOTIFICATION = "notification";
    /** The manifest receiver of Google's messaging library; it takes a message for the app's push service. */
    private static final String RECEIVER = "com.google.firebase.iid.FirebaseInstanceIdReceiver";
    /** One of the two actions the push service takes; the GmsCore patch renames the other one. */
    private static final String ACTION = "com.google.firebase.messaging.RECEIVE_DIRECT_BOOT";
    private static final String REMOTE_MESSAGE = "com.google.firebase.messaging.RemoteMessage";
    private static final String FILE = "heval_delayed_alerts.json";
    /** The extra of the app's read-aloud service. */
    private static final String SPOKEN_TEXT = "TALK_STRING";

    private static volatile AlertQueue queue;
    /** The thread that hands a held alert back; there is one at a time (AlertQueue is synchronized). */
    private static volatile Thread showing;

    private DelayedAlerts() {
    }

    /** The chosen delay in ms; 0 is off. */
    static long delay() {
        if (HevalSettings.isEnabled(SECONDS_30)) return 30_000L;
        if (HevalSettings.isEnabled(MINUTE_1)) return 60_000L;
        if (HevalSettings.isEnabled(MINUTES_2)) return 2 * 60_000L;
        if (HevalSettings.isEnabled(MINUTES_3)) return 3 * 60_000L;
        if (HevalSettings.isEnabled(MINUTES_5)) return AlertQueue.MAX_DELAY;
        return 0;
    }

    /**
     * Patched into the start of FCMListenerService.onMessageReceived: true ends the method, because the
     * push is held (or was only the wake-up). {@code message} is the message's own Bundle.
     */
    public static boolean holds(Service service, Bundle message) {
        if (service == null || message == null || showing == Thread.currentThread()) return false;
        boolean wake = false;
        try {
            wake = message.containsKey(WAKE);
            AlertQueue alerts = queue(service);
            long delay = wake ? 0 : delay();
            if (delay == 0 && alerts.size() == 0) return wake;
            AlertQueue.Player player = player(service);
            if (wake) {
                alerts.showDue(player);
                return true;
            }
            if (delay == 0) {
                alerts.showAll(player); // turned off meanwhile
                return false;
            }
            if (!SpoilerFree.opensMatch(message.getString(NOTIFICATION))) {
                if (alerts.size() > 0) alerts.showDue(player);
                return false;
            }
            return alerts.hold(strings(message), delay, player);
        } catch (Throwable failure) {
            report(failure);
            return wake; // a push is shown at once, a wake-up has nothing to show
        }
    }

    /** Patched into ReleaseApp.onCreate: alarms do not survive a reboot, so ask again for alerts still held. */
    public static void init(Application app) {
        try {
            if (!file(app).exists() || !AppContext.isMainProcess(app)) return;
            new Thread("heval-delayed-alerts") {
                @Override
                public void run() {
                    try {
                        queue(app).resume();
                    } catch (Throwable failure) {
                        report(failure);
                    }
                }
            }.start();
        } catch (Throwable failure) {
            report(failure);
        }
    }

    /**
     * Replaces the push receiver's startForegroundService(intent) of the read-aloud service. Android only
     * lets the app start it from the background right after a push arrived, so a held alert could be
     * refused; the text is then read out here. The app already made that alert's notification silent.
     */
    public static void startSpeech(Context context, Intent intent) {
        if (showing != Thread.currentThread()) {
            context.startForegroundService(intent);
            return;
        }
        try {
            context.startForegroundService(intent);
        } catch (IllegalStateException refused) {
            String text = intent.getStringExtra(SPOKEN_TEXT);
            if (text != null && !text.isEmpty()) new Speech(text).start(context.getApplicationContext());
        }
    }

    // Android's side of the queue ---------------------------------------------------------------

    private static File file(Context context) {
        return new File(context.getNoBackupFilesDir(), FILE);
    }

    private static AlertQueue queue(Context any) {
        AlertQueue current = queue;
        if (current != null) return current;
        synchronized (DelayedAlerts.class) {
            if (queue == null) {
                Context context = any.getApplicationContext() == null ? any : any.getApplicationContext();
                queue = new AlertQueue(new AlertQueue.Clock() {
                    @Override
                    public long now() {
                        return System.currentTimeMillis();
                    }
                }, new AlertQueue.FileStore(file(context)), new Alarm(context), new AlertQueue.Failures() {
                    @Override
                    public void report(Throwable failure) {
                        DelayedAlerts.report(failure);
                    }
                });
            }
            return queue;
        }
    }

    /** Looks the app's own method up first, so that nothing is held when it could not be shown later. */
    private static AlertQueue.Player player(Service service) throws ReflectiveOperationException {
        Class<?> type = Class.forName(REMOTE_MESSAGE, false, service.getClass().getClassLoader());
        Constructor<?> create = type.getConstructor(Bundle.class);
        Method receive = service.getClass().getMethod("onMessageReceived", type);
        return new AlertQueue.Player() {
            @Override
            public void show(Map<String, String> message) throws Exception {
                Bundle extras = new Bundle();
                for (Map.Entry<String, String> extra : message.entrySet()) extras.putString(extra.getKey(), extra.getValue());
                showing = Thread.currentThread();
                try {
                    receive.invoke(service, create.newInstance(extras));
                } catch (InvocationTargetException failure) {
                    throw failure.getCause() instanceof Exception ? (Exception) failure.getCause() : failure;
                } finally {
                    showing = null;
                }
            }
        };
    }

    /** The message's data is its String extras; the others (sent time, time to live) are Firebase's own. */
    @SuppressWarnings("deprecation")
    private static Map<String, String> strings(Bundle message) {
        Map<String, String> strings = new TreeMap<>();
        for (String key : message.keySet()) {
            Object value = message.get(key);
            if (value instanceof String) strings.put(key, (String) value);
        }
        return strings;
    }

    private static void report(Throwable failure) {
        HevalSettings.reportFailure(SECONDS_30, failure);
    }

    private static final class Alarm implements AlertQueue.Timer, Runnable {
        private final Context context;
        private final Handler main = new Handler(Looper.getMainLooper());

        Alarm(Context context) {
            this.context = context;
        }

        private Intent message() {
            return new Intent(ACTION)
                    .setComponent(new ComponentName(context, RECEIVER))
                    .addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
                    .putExtra(WAKE, "1");
        }

        private PendingIntent pending() {
            return PendingIntent.getBroadcast(context, 0, message(), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        }

        @Override
        public void wakeIn(long delay) throws Exception {
            // Throws when the receiver is missing or disabled; a broadcast to it would get lost silently.
            context.getPackageManager().getReceiverInfo(new ComponentName(context, RECEIVER), 0);
            main.removeCallbacks(this);
            if (delay <= 0) {
                context.sendBroadcast(message());
                return;
            }
            context.getSystemService(AlarmManager.class).setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + AlertQueue.alarmDelay(delay), pending());
            main.postDelayed(this, delay);
        }

        @Override
        public void cancel() {
            main.removeCallbacks(this);
            try {
                context.getSystemService(AlarmManager.class).cancel(pending());
            } catch (Throwable failure) {
                report(failure); // one wake-up for nothing
            }
        }

        @Override
        public void run() {
            try {
                context.sendBroadcast(message());
            } catch (Throwable failure) {
                report(failure); // the alarm is still set
            }
        }
    }

    /** Reads one text aloud like the app's own service: the phone's language, on the notification volume. */
    private static final class Speech extends UtteranceProgressListener implements TextToSpeech.OnInitListener {
        private final String text;
        private volatile TextToSpeech engine;

        Speech(String text) {
            this.text = text;
        }

        void start(Context context) {
            // Created on the main thread, so that onInit cannot run before the field is set.
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    try {
                        engine = new TextToSpeech(context, Speech.this);
                    } catch (Throwable failure) {
                        report(failure);
                    }
                }
            });
        }

        @Override
        public void onInit(int status) {
            TextToSpeech speech = engine;
            if (speech == null) return;
            try {
                Locale language = Locale.getDefault();
                if (status == TextToSpeech.SUCCESS && speech.isLanguageAvailable(language) >= TextToSpeech.LANG_AVAILABLE) {
                    speech.setLanguage(language);
                    speech.setOnUtteranceProgressListener(this);
                    Bundle volume = new Bundle();
                    volume.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_NOTIFICATION);
                    if (speech.speak(text, TextToSpeech.QUEUE_ADD, volume, WAKE) == TextToSpeech.SUCCESS) return;
                }
            } catch (Throwable failure) {
                report(failure);
            }
            speech.shutdown();
        }

        @Override
        public void onStart(String id) {
        }

        @Override
        public void onDone(String id) {
            engine.shutdown();
        }

        @Override
        public void onError(String id) {
            engine.shutdown();
        }
    }
}
