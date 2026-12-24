package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Native-only background auto-sender. Drives Snapchat's own ConversationManager through
 * NativeSender (text chat messages) from a worker thread — no WebView, no Snap Web session, no
 * Activity, no visible UI. Runs from the AlarmManager receiver (or the in-app Test button).
 */
public final class AutoSnapRunner {
    public interface Callback {
        void onFinished(boolean success, String status);
    }

    private static volatile boolean running = false;
    private static final Handler main = new Handler(Looper.getMainLooper());

    private AutoSnapRunner() {}

    public static boolean isRunning() {
        return running;
    }

    public static int getRepeatCount() {
        int v = Prefs.getInt(Prefs.AUTO_REPEAT_COUNT, 1);
        return Math.max(1, Math.min(50, v));
    }

    public static int getRepeatDelaySec() {
        int v = Prefs.getInt(Prefs.AUTO_REPEAT_DELAY_SEC, 2);
        return Math.max(1, Math.min(60, v));
    }

    public static long expectedRuntimeMs() {
        try {
            long sends = (long) getRepeatCount() * Math.max(1, parseRecipients(Prefs.getString(Prefs.AUTO_RECIPIENTS, "")).length);
            return Math.min(20L * 60L * 1000L, 20000L + sends * (13000L + getRepeatDelaySec() * 1000L));
        } catch (Throwable t) {
            return 60000L;
        }
    }

    static String[] parseRecipients(String csv) {
        if (csv == null) return new String[0];
        List<String> out = new ArrayList<>();
        for (String part : csv.split("[,\\n;]+")) {
            String p = part.trim();
            if (!p.isEmpty() && !out.contains(p)) out.add(p);
        }
        return out.toArray(new String[0]);
    }

    public static void run(Context context, Callback callback) {
        if (context == null) return;
        final Context app = context.getApplicationContext();
        Prefs.init(app);
        if (running) {
            if (callback != null) callback.onFinished(false, "Auto-Sender is already running");
            return;
        }
        running = true;
        android.util.Log.i("SnapTweaksAutoSnap", "run started captured=" + NativeSender.isReady()
                + " recipients=" + Prefs.getString(Prefs.AUTO_RECIPIENTS, ""));
        final String message = Prefs.getString(Prefs.AUTO_MESSAGE, "streak \uD83D\uDD25 keep it alive").trim();
        final String[] recipients = parseRecipients(Prefs.getString(Prefs.AUTO_RECIPIENTS, ""));
        final int repeat = getRepeatCount();
        final long delayMs = getRepeatDelaySec() * 1000L;
        final boolean jitter = Prefs.getBool(Prefs.AUTO_JITTER, false);
        final boolean retry = Prefs.getBool(Prefs.AUTO_RETRY, true);
        final boolean numbering = Prefs.getBool(Prefs.AUTO_NUMBERING, false);
        final boolean uppercase = Prefs.getBool(Prefs.AUTO_UPPERCASE, false);
        new Thread(() -> {
            boolean success = false;
            String status;
            try {
                if (recipients.length == 0) {
                    status = "Error: add at least one recipient (a chat name from your chat list)";
                } else if (message.isEmpty()) {
                    status = "Error: message text is empty";
                } else if (!NativeSender.isReady()) {
                    status = "Error: open Snapchat's chat list once after launch so the native sender is captured";
                } else {
                    int sent = 0;
                    int failed = 0;
                    int total = recipients.length * repeat;
                    StringBuilder errors = new StringBuilder();
                    String fatal = null;
                    outer:
                    for (int r = 0; r < repeat; r++) {
                        for (int i = 0; i < recipients.length; i++) {
                            String name = recipients[i];
                            int index = r * recipients.length + i + 1;
                            String body = message;
                            if (uppercase) body = body.toUpperCase(Locale.US);
                            if (numbering) body = body + " #" + index;
                            String err = trySendOnce(name, body, 12000L);
                            if (isFatalSendError(err)) {
                                fatal = err;
                                break outer;
                            }
                            if (!err.isEmpty() && retry) {
                                Thread.sleep(1500L);
                                err = trySendOnce(name, body, 12000L);
                                if (isFatalSendError(err)) {
                                    fatal = err;
                                    break outer;
                                }
                            }
                            if (err.isEmpty()) {
                                sent++;
                            } else {
                                failed++;
                                errors.append(name).append(": ").append(err).append("; ");
                            }
                            long wait = delayMs;
                            if (jitter) wait = delayMs / 2L + (long) (Math.random() * delayMs);
                            if (sent + failed < total) Thread.sleep(wait);
                        }
                    }
                    if (fatal != null) {
                        status = "Error: " + fatal;
                    } else if (sent > 0) {
                        success = true;
                        status = "Done: native sender sent " + sent + "/" + total + " message(s)"
                                + (errors.length() > 0 ? " · failed: " + errors : "");
                    } else {
                        status = "Error: native send failed — " + errors;
                    }
                }
            } catch (Throwable t) {
                success = false;
                status = "Error: " + t.getClass().getSimpleName() + " " + (t.getMessage() == null ? "" : t.getMessage());
            }
            final boolean finalSuccess = success;
            final String finalStatus = status;
            main.post(() -> complete(finalSuccess, finalStatus, callback));
        }, "SnapTweaksNativeAuto").start();
    }

    private static boolean isFatalSendError(String err) {
        return err != null && (err.startsWith("No learned conversation")
                || err.startsWith("Native ConversationManager not captured")
                || err.startsWith("Native sender unavailable")
                || err.startsWith("Stored conversation id"));
    }

    /** One native send attempt; returns "" on success, the error string otherwise. */
    private static String trySendOnce(String name, String message, long waitMs) {
        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] ok = {false};
        final String[] info = {""};
        String immediate = NativeSender.sendText(name, message, (s, text) -> {
            ok[0] = s;
            info[0] = text == null ? "" : text;
            latch.countDown();
        });
        if (immediate != null) return immediate;
        try {
            boolean done = latch.await(waitMs, TimeUnit.MILLISECONDS);
            if (done && ok[0]) return "";
            if (!done) return "timed out";
            return info[0].isEmpty() ? "native error" : info[0];
        } catch (InterruptedException e) {
            return "interrupted";
        }
    }

    private static void complete(boolean success, String status, Callback callback) {
        running = false;
        record(status);
        if (callback != null) {
            try {
                callback.onFinished(success, status);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void record(String status) {
        try {
            android.util.Log.i("SnapTweaksAutoSnap", "run finished: " + status);
            Prefs.setString(Prefs.AUTO_LAST_STATUS, status);
            Prefs.setString(Prefs.AUTO_LAST_TIME, String.valueOf(System.currentTimeMillis()));
            Prefs.setString(Prefs.AUTO_LAST_RUN_DAY, new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
        } catch (Throwable ignored) {
        }
    }
}
