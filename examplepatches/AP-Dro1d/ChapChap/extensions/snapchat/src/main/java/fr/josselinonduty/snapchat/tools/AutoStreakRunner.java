package fr.josselinonduty.snapchat.tools;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Auto Snap Streak runner. Resolves targets from AutoStreak (people with streaks, the checked
 * multi-select people, or both), then sends each burst using Snapchat's native multi-recipient
 * MessageDestinations rail: one request addressed to every selected conversation UUID at once.
 * Kind "snap" captures one front-camera frame + STREAK watermark and builds one media package;
 * kind "chat" sends one multi-recipient text body. Test mode always runs exactly one iteration.
 */
public final class AutoStreakRunner {
    public interface Callback {
        void onFinished(boolean success, String status);
    }

    private static final String TAG = "SnapTweaksAutoStreak";
    private static volatile boolean running;
    private static final Handler main = new Handler(Looper.getMainLooper());

    private AutoStreakRunner() {}

    public static boolean isRunning() {
        return running;
    }

    public static void run(Context context, boolean test, Callback callback) {
        if (context == null) return;
        final Context app = context.getApplicationContext();
        Prefs.init(app);
        if (running) {
            if (callback != null) callback.onFinished(false, "Auto Snap Streak is already running");
            return;
        }
        final List<AutoStreak.Target> targets = AutoStreak.targetsForRun();
        if (targets.isEmpty()) {
            String msg = AutoStreak.allTargets().isEmpty()
                    ? "No chats learned yet — open Snapchat's Chat list once, then Refresh users"
                    : ("No targets for mode " + AutoStreak.modeLabel()
                    + " — select people or switch to Streaks + selected");
            Prefs.setString(Prefs.AUTO_STREAK_LAST_STATUS, msg);
            if (callback != null) callback.onFinished(false, msg);
            return;
        }
        final List<String> convs = new ArrayList<>();
        final StringBuilder names = new StringBuilder();
        for (AutoStreak.Target t : targets) {
            if (t.conv == null || t.conv.isEmpty()) continue;
            if (!convs.contains(t.conv)) convs.add(t.conv);
            if (names.length() > 0) names.append(", ");
            names.append(t.title);
        }
        if (convs.isEmpty()) {
            String msg = "No valid target conversations";
            Prefs.setString(Prefs.AUTO_STREAK_LAST_STATUS, msg);
            if (callback != null) callback.onFinished(false, msg);
            return;
        }
        running = true;
        final String kind = AutoStreak.kind();
        final int repeat = test ? 1 : AutoSnapRunner.getRepeatCount();
        final long delayMs = AutoSnapRunner.getRepeatDelaySec() * 1000L;
        final String message = Prefs.getString(Prefs.AUTO_MESSAGE, "streak \uD83D\uDD25 keep it alive").trim();
        android.util.Log.i(TAG, "run started test=" + test + " kind=" + kind + " targets=" + convs.size()
                + " repeat=" + repeat + " names=" + names);
        new Thread(() -> {
            boolean success = false;
            String status;
            try {
                int sent = 0;
                StringBuilder errors = new StringBuilder();
                for (int r = 0; r < repeat; r++) {
                    String err;
                    if (AutoStreak.KIND_CHAT.equals(kind)) {
                        err = sendChatMulti(convs, message);
                    } else {
                        err = HeadlessSnapRunner.sendOneSnapToConversations(app, convs);
                        if (!err.isEmpty()) {
                            // one quick retry to tolerate a transient camera/upload hiccup
                            Thread.sleep(1200L);
                            err = HeadlessSnapRunner.sendOneSnapToConversations(app, convs);
                        }
                    }
                    if (err == null || err.isEmpty()) {
                        sent++;
                        android.util.Log.i(TAG, "burst " + (r + 1) + "/" + repeat + " sent via multi-recipient "
                                + kind + " to " + convs.size() + " target(s)");
                    } else {
                        errors.append("burst ").append(r + 1).append(": ").append(err).append("; ");
                        android.util.Log.w(TAG, "burst " + (r + 1) + " failed: " + err);
                    }
                    if (r + 1 < repeat) {
                        try { Thread.sleep(delayMs); } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
                if (sent > 0) {
                    success = true;
                    status = "Done: " + (test ? "test " : "") + "auto streak " + kind + " sent " + sent + "/" + repeat
                            + " burst(s) to " + convs.size() + " target(s) via multi-recipient send: " + names
                            + (errors.length() > 0 ? " · failed: " + errors : "");
                } else {
                    status = "Error: auto streak " + kind + " failed for " + convs.size() + " target(s): " + errors;
                }
            } catch (Throwable t) {
                String msg = t.getMessage();
                status = "Error: " + t.getClass().getSimpleName() + (msg == null ? "" : " " + msg);
                android.util.Log.w(TAG, "run failed", t);
            }
            final boolean finalSuccess = success;
            final String finalStatus = status;
            Prefs.setString(Prefs.AUTO_STREAK_LAST_STATUS, finalStatus);
            Prefs.setString(Prefs.AUTO_STREAK_LAST_TIME, String.valueOf(System.currentTimeMillis()));
            Prefs.setString(Prefs.AUTO_LAST_STATUS, finalStatus);
            Prefs.setString(Prefs.AUTO_LAST_TIME, String.valueOf(System.currentTimeMillis()));
            android.util.Log.i(TAG, "run finished: " + finalStatus);
            running = false;
            main.post(() -> {
                if (callback != null) {
                    try { callback.onFinished(finalSuccess, finalStatus); } catch (Throwable ignored) {}
                }
            });
        }, "SnapTweaksAutoStreak").start();
    }

    private static String sendChatMulti(List<String> convs, String message) throws Exception {
        if (message == null || message.isEmpty()) return "chat message is empty";
        final CountDownLatch latch = new CountDownLatch(1);
        final boolean[] ok = {false};
        final String[] info = {""};
        String immediate = NativeSender.sendTextHexes(convs, message, (s, text) -> {
            ok[0] = s;
            info[0] = text == null ? "" : text;
            latch.countDown();
        });
        if (immediate != null) return immediate;
        boolean done = latch.await(15L, TimeUnit.SECONDS);
        if (!done) return "timed out waiting for native chat callback";
        if (!ok[0]) return info[0].isEmpty() ? "native chat send error" : info[0];
        return "";
    }

    public static String lastStatus() {
        String s = Prefs.getString(Prefs.AUTO_STREAK_LAST_STATUS, "");
        return s == null || s.isEmpty() ? "No Auto Snap Streak run yet" : s;
    }
}
