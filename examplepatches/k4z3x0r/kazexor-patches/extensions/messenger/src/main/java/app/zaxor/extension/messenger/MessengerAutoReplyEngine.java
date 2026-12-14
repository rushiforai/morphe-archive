/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.app.Notification;
import android.app.RemoteInput;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Clean-room Smart Auto-Reply &amp; Quiet Mode engine for Messenger X0R.
 *
 * <p>Intercepts incoming message notifications posted through Messenger's
 * {@code NotificationManagerCompat.notify} bridge, evaluates keyword rules, Quiet Mode windows
 * (both timed one-shot and daily schedules wrapping midnight), strict per-thread cooldown, and
 * self-reply loop prevention, then dispatches direct replies cleanly via public Android
 * {@link RemoteInput} + {@link android.app.PendingIntent} (works foreground, background, or locked,
 * across both standard and E2EE chats). 100% Non-Root, Android API 26 compile-clean.
 */
@SuppressWarnings("unused")
public final class MessengerAutoReplyEngine {
    private static final int MAX_LOG_ENTRIES = 30;
    private static final Map<String, Long> LAST_REPLY_MS = new ConcurrentHashMap<>();
    private static final LinkedList<String> RECENT_LOG = new LinkedList<>();
    private static final ExecutorService REPLY_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-auto-reply");
        t.setDaemon(true);
        return t;
    });

    private MessengerAutoReplyEngine() {}

    /**
     * Hook entrypoint injected at top of Messenger's {@code NotificationManagerCompat.notify(String, int, Notification)}.
     */
    public static void onNotificationPosted(String tag, int id, Notification notification) {
        if (notification == null) return;
        MessengerWave7Helpers.maybeSilenceIncomingCallNotification(notification);
        MessengerCallIslandOverlay.onNotificationPosted(MessengerSettings.getAppContext(), notification);
        try {
            if ((notification.flags & Notification.FLAG_GROUP_SUMMARY) == 0) {
                Notification.Action msgReply = findDirectReplyAction(notification);
                String[] msgPair = extractSenderAndBody(notification);
                if (!msgPair[1].isEmpty()) {
                    MessengerWave17ApexHelpers.onIncomingMessageNotification(
                            MessengerSettings.getAppContext(), msgPair[0], msgPair[1], msgReply, notification.contentIntent);
                }
            }
        } catch (Throwable ignored) {}
        if (!MessengerSettings.isActive(MessengerPatchFeature.SMART_AUTO_REPLY)) return;
        try {
            if ((notification.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;
            if (Build.VERSION.SDK_INT >= 26) {
                String ch = notification.getChannelId();
                if ("zaxor_recalled_alerts".equals(ch)) return;
            }

            final Notification.Action replyAction = findDirectReplyAction(notification);
            if (replyAction == null || replyAction.actionIntent == null) return;

            String[] extracted = extractSenderAndBody(notification);
            String sender = extracted[0];
            String body = extracted[1];
            if (body.isEmpty()) return;

            String threadBucket = (tag != null && !tag.isEmpty())
                    ? tag
                    : ("notif:" + id + ":" + MessengerI18n.fold(sender));
            long nowMs = System.currentTimeMillis();
            boolean quietActive = isQuietModeActiveNow(
                    nowMs,
                    MessengerSettings.getQuietModeUntilMs(),
                    MessengerSettings.isQuietModeDaily(),
                    MessengerSettings.getQuietModeFromMin(),
                    MessengerSettings.getQuietModeToMin(),
                    currentMinuteOfDay(nowMs));

            final String replyText = evaluateReply(
                    true,
                    false,
                    threadBucket,
                    body,
                    MessengerSettings.getAutoReplyKeywordsCsv(),
                    MessengerSettings.getAutoReplyText(),
                    MessengerSettings.getAutoReplyCooldownSec(),
                    nowMs,
                    quietActive);
            if (replyText == null || replyText.isEmpty()) return;

            LAST_REPLY_MS.put(threadBucket, nowMs);
            final Context ctx = MessengerSettings.getAppContext();
            if (ctx == null) return;
            final String logSender = sender.isEmpty() ? threadBucket : sender;

            REPLY_EXEC.submit(() -> {
                try {
                    RemoteInput[] inputs = replyAction.getRemoteInputs();
                    if (inputs == null || inputs.length == 0) return;
                    Intent fillIn = new Intent();
                    Bundle results = new Bundle();
                    for (RemoteInput ri : inputs) {
                        if (ri != null && ri.getResultKey() != null) {
                            results.putCharSequence(ri.getResultKey(), replyText);
                        }
                    }
                    RemoteInput.addResultsToIntent(inputs, fillIn, results);
                    replyAction.actionIntent.send(ctx, 0, fillIn);
                    appendLog(logSender, replyText, quietActive);
                    MessengerLogger.i("SmartAutoReply dispatched to " + logSender);
                } catch (Throwable t) {
                    MessengerLogger.w("SmartAutoReply RemoteInput send failed: " + t.getMessage());
                }
            });
        } catch (Throwable t) {
            MessengerLogger.w("SmartAutoReply onNotificationPosted skipped: " + t.getMessage());
        }
    }

    /** Pure-JVM rule engine (unit-tested without Android runtime). */
    public static String evaluateReply(
            boolean featureActive,
            boolean isSelf,
            String threadBucket,
            String incomingText,
            String keywordsCsv,
            String replyTemplate,
            int cooldownSec,
            long nowMs,
            boolean quietActive) {
        if (!featureActive || isSelf) return null;
        if (threadBucket == null || threadBucket.trim().isEmpty()) return null;
        if (incomingText == null || incomingText.trim().isEmpty()) return null;

        String trimmedReply = replyTemplate != null ? replyTemplate.trim() : "";
        if (trimmedReply.isEmpty()) {
            if (!quietActive) return null;
            trimmedReply = MessengerI18n.t(
                    "Hiện tại mình đang bận (Chế độ yên lặng), sẽ trả lời lại bạn sớm nhé!",
                    "I'm currently in Quiet Mode and will reply as soon as I'm back!");
        }

        // Strict anti-loop check: never echo back our own reply text
        String trimmedIn = incomingText.trim();
        if (trimmedIn.equalsIgnoreCase(trimmedReply)
                || MessengerI18n.fold(trimmedIn).equals(MessengerI18n.fold(trimmedReply))) {
            return null;
        }

        // Trigger condition: either Quiet Mode is currently active OR incoming matches keyword CSV
        boolean triggered = quietActive || matchesKeywords(trimmedIn, keywordsCsv);
        if (!triggered) return null;

        // Per-thread cooldown check
        long cooldownMs = Math.max(5L, cooldownSec) * 1000L;
        Long prev = LAST_REPLY_MS.get(threadBucket);
        if (prev != null && (nowMs - prev) < cooldownMs && (nowMs - prev) >= 0L) {
            return null;
        }
        return trimmedReply;
    }

    /** Pure-JVM Quiet Mode schedule evaluator supporting both timed windows and wrap-around daily schedules. */
    public static boolean isQuietModeActiveNow(
            long nowMs,
            long quietUntilMs,
            boolean dailyEnabled,
            int fromMin,
            int toMin,
            int currentMinOfDay) {
        if (quietUntilMs > 0L && nowMs < quietUntilMs) {
            return true;
        }
        if (!dailyEnabled) return false;
        int cur = Math.max(0, Math.min(1439, currentMinOfDay));
        int f = Math.max(0, Math.min(1439, fromMin));
        int t = Math.max(0, Math.min(1439, toMin));
        if (f == t) return true;
        if (f < t) {
            return cur >= f && cur < t;
        }
        // Wraps past midnight (e.g. 23:00 -> 07:00)
        return cur >= f || cur < t;
    }

    /** Diacritic-insensitive CSV keyword matcher (supports {@code *} wildcard for all messages). */
    public static boolean matchesKeywords(String incomingText, String keywordsCsv) {
        if (incomingText == null || incomingText.trim().isEmpty()) return false;
        if (keywordsCsv == null || keywordsCsv.trim().isEmpty()) return false;
        String foldedIn = MessengerI18n.fold(incomingText);
        String[] parts = keywordsCsv.split("[,;\n]");
        for (String raw : parts) {
            String tok = raw.trim();
            if (tok.isEmpty()) continue;
            if ("*".equals(tok)) return true;
            String foldedTok = MessengerI18n.fold(tok);
            if (!foldedTok.isEmpty() && foldedIn.contains(foldedTok)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isCurrentlyInQuietMode() {
        long now = System.currentTimeMillis();
        return isQuietModeActiveNow(
                now,
                MessengerSettings.getQuietModeUntilMs(),
                MessengerSettings.isQuietModeDaily(),
                MessengerSettings.getQuietModeFromMin(),
                MessengerSettings.getQuietModeToMin(),
                currentMinuteOfDay(now));
    }

    public static String formatMinutes(int minutesOfDay) {
        int clamped = Math.max(0, Math.min(1439, minutesOfDay));
        return String.format(Locale.US, "%02d:%02d", clamped / 60, clamped % 60);
    }

    public static int getRecentAutoReplyCount() {
        synchronized (RECENT_LOG) {
            return RECENT_LOG.size();
        }
    }

    public static List<String> getRecentLogEntries() {
        synchronized (RECENT_LOG) {
            return new ArrayList<>(RECENT_LOG);
        }
    }

    private static Notification.Action findDirectReplyAction(Notification notification) {
        Notification.Action found = scanActionsForRemoteInput(notification.actions);
        if (found != null) return found;
        try {
            Notification.WearableExtender we = new Notification.WearableExtender(notification);
            List<Notification.Action> wActions = we.getActions();
            if (wActions != null && !wActions.isEmpty()) {
                return scanActionsForRemoteInput(wActions.toArray(new Notification.Action[0]));
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static Notification.Action scanActionsForRemoteInput(Notification.Action[] actions) {
        if (actions == null) return null;
        for (Notification.Action act : actions) {
            if (act == null || act.actionIntent == null) continue;
            RemoteInput[] ris = act.getRemoteInputs();
            if (ris != null && ris.length > 0) {
                for (RemoteInput ri : ris) {
                    if (ri != null && ri.getAllowFreeFormInput()) {
                        return act;
                    }
                }
                return act;
            }
        }
        return null;
    }

    @SuppressWarnings("deprecation")
    private static String[] extractSenderAndBody(Notification notification) {
        Bundle extras = notification.extras;
        if (extras == null) return new String[]{"", ""};
        String title = "";
        CharSequence titleCs = extras.getCharSequence(Notification.EXTRA_TITLE);
        if (titleCs != null) title = titleCs.toString().trim();

        // Check MessagingStyle EXTRA_MESSAGES first to read the exact latest incoming line
        Parcelable[] msgs = extras.getParcelableArray(Notification.EXTRA_MESSAGES);
        if (msgs != null && msgs.length > 0) {
            Parcelable last = msgs[msgs.length - 1];
            if (last instanceof Bundle) {
                Bundle b = (Bundle) last;
                CharSequence txt = b.getCharSequence("text");
                CharSequence snd = b.getCharSequence("sender");
                String s = snd != null ? snd.toString().trim() : title;
                String t = txt != null ? txt.toString().trim() : "";
                if (!t.isEmpty()) return new String[]{s, t};
            }
        }
        CharSequence textCs = extras.getCharSequence(Notification.EXTRA_TEXT);
        String body = textCs != null ? textCs.toString().trim() : "";
        return new String[]{title, body};
    }

    private static int currentMinuteOfDay(long nowMs) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(nowMs);
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE);
    }

    private static void appendLog(String sender, String reply, boolean quietMode) {
        String ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String line = "[" + ts + "] " + (quietMode ? "(Quiet) " : "(Keyword) ") + sender + " -> " + reply;
        synchronized (RECENT_LOG) {
            RECENT_LOG.addFirst(line);
            while (RECENT_LOG.size() > MAX_LOG_ENTRIES) {
                RECENT_LOG.removeLast();
            }
        }
    }

    static void recordCooldownForTest(String threadBucket, long tsMs) {
        if (threadBucket != null) LAST_REPLY_MS.put(threadBucket, tsMs);
    }

    static void clearTestState() {
        LAST_REPLY_MS.clear();
        synchronized (RECENT_LOG) {
            RECENT_LOG.clear();
        }
    }
}
