package app.template.extension.zalo.schedule;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.PowerManager;
import android.os.SystemClock;

import java.io.File;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import app.template.extension.zalo.buglog.Hits;
import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;

/** Sends what is due, waits for Zalo's result, and sets the next alarm. Worker threads only, one run at a time. */
final class ScheduleRunner {
    private ScheduleRunner() { }

    private static final String TAG = "ScheduleRunner";
    private static final long ACCOUNT_WAIT_MS = 20_000;
    private static final long NETWORK_WAIT_MS = 30_000;
    private static final long SEND_WAIT_MS = 10L * 60 * 1000;
    /** Extra waiting time for large files: this many bytes per second at least. */
    private static final long SLOW_UPLOAD = 100 * 1024;
    private static final long WAKE_LOCK_MS = 60L * 60 * 1000;
    private static final Object RUN = new Object();

    /** The account of the last alarm, to notice a login or an account switch. */
    static volatile String armedAccount;

    static void start(Context context) {
        new Thread(() -> run(context), "nezumi-schedule").start();
    }

    /** Marks one message to be sent by the next {@link #run}, whatever its time. */
    static void force(Context context, String id) {
        synchronized (ScheduleStore.class) {
            ScheduledMessage message = ScheduleStore.get(context, id);
            if (message == null || message.sending) return;
            message.force = true;
            ScheduleStore.save(context, message);
        }
    }

    static void clockChanged(Context context, String account) {
        long now = System.currentTimeMillis();
        for (ScheduledMessage message : ScheduleStore.of(context, account)) {
            if (!message.repeats() || message.at <= now) continue;
            message.advance(now);
            ScheduleStore.save(context, message);
        }
    }

    static void run(Context context) {
        synchronized (RUN) {
            PowerManager.WakeLock awake = ((PowerManager) context.getSystemService(Context.POWER_SERVICE))
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "nezumi:schedule");
            awake.acquire(WAKE_LOCK_MS);
            try {
                String account = awaitAccount();
                if (account == null) return;
                recover(context, account);
                sendDue(context, account);
                ScheduleAlarm.arm(context, account);
                armedAccount = account;
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException | LinkageError failure) {
                NezumiLog.e(Patch.SCHEDULE_MESSAGES, TAG, "run failed", failure);
            } finally {
                if (awake.isHeld()) awake.release();
            }
        }
    }

    /** Zalo loads the signed-in account a moment after a cold start. */
    private static String awaitAccount() throws InterruptedException {
        long until = SystemClock.elapsedRealtime() + ACCOUNT_WAIT_MS;
        while (true) {
            String account = ZaloEnv.currentAccount(Patch.SCHEDULE_MESSAGES);
            if (account != null && !account.isEmpty() && !"0".equals(account)) return account;
            if (SystemClock.elapsedRealtime() > until) return null;
            Thread.sleep(200);
        }
    }

    /** Nothing is being sent when a run starts, so a message still marked so was cut off by the end of the process. */
    private static void recover(Context context, String account) {
        for (ScheduledMessage message : ScheduleStore.of(context, account)) {
            if (message.sending) fail(context, message, ScheduleNotifier.Reason.INTERRUPTED);
        }
    }

    private static void sendDue(Context context, String account) throws InterruptedException {
        Map<ScheduledMessage, Long> sending = new LinkedHashMap<>();
        ScheduleSender.watch(true);
        try {
            while (true) {
                boolean enabled = ScheduleMessages.isEnabled(context);
                for (ScheduledMessage message : ScheduleStore.of(context, account)) {
                    if (!message.isDue(System.currentTimeMillis(), enabled)) continue;
                    // Zalo sends from whoever is signed in at that moment.
                    if (!account.equals(ZaloEnv.currentAccount(Patch.SCHEDULE_MESSAGES))) break;
                    if (begin(context, message)) sending.put(message, SystemClock.elapsedRealtime() + waitFor(message));
                }
                for (Iterator<Map.Entry<ScheduledMessage, Long>> all = sending.entrySet().iterator(); all.hasNext(); ) {
                    Map.Entry<ScheduledMessage, Long> one = all.next();
                    if (settle(context, one.getKey(), SystemClock.elapsedRealtime() > one.getValue())) all.remove();
                }
                if (sending.isEmpty()) return;
                Thread.sleep(250);
            }
        } finally {
            ScheduleSender.watch(false);
        }
    }

    private static long waitFor(ScheduledMessage message) {
        long bytes = 0;
        for (ScheduledMessage.Part part : message.parts) if (part.path != null) bytes += new File(part.path).length();
        return SEND_WAIT_MS + bytes / SLOW_UPLOAD * 1000;
    }

    /** True when the message was given to Zalo and its result is awaited. */
    private static boolean begin(Context context, ScheduledMessage message) throws InterruptedException {
        // The screens change messages under the same lock, and leave one alone once it is marked as being sent.
        synchronized (ScheduleStore.class) {
            if (!claim(context, message)) return false;
        }
        ScheduleNotifier.cancel(context, message);
        if (!awaitNetwork(context)) {
            fail(context, message, ScheduleNotifier.Reason.OFFLINE);
            return false;
        }
        Hits.scheduleMessages();
        ScheduleSender.send(context, message);
        ScheduleStore.save(context, message);
        return true;
    }

    /** Marks the message as being sent; false when it was cancelled or moved meanwhile, or is too late. */
    private static boolean claim(Context context, ScheduledMessage message) {
        long now = System.currentTimeMillis();
        if (ScheduleStore.get(context, message.id) != message
            || !message.isDue(now, ScheduleMessages.isEnabled(context))) return false;
        if (!message.force && ScheduleRules.isTooLate(message.at, now)) {
            NezumiLog.i(Patch.SCHEDULE_MESSAGES, TAG, message.id + " is " + (now - message.at) / 60_000 + " min late");
            if (message.repeats()) message.advance(now);
            else message.late = true;
            ScheduleStore.save(context, message);
            ScheduleNotifier.late(context, message);
            return false;
        }
        // A retry sends only what is missing; anything else starts over.
        if (!(message.force && message.failed)) message.resetParts();
        for (ScheduledMessage.Part part : message.parts) {
            if (part.state == ScheduledMessage.HANDED && ScheduleSender.wasSent(part.messageId)) part.state = ScheduledMessage.SENT;
            else if (part.state != ScheduledMessage.SENT) part.state = ScheduledMessage.WAITING;
        }
        if (message.repeats() && message.at <= now) message.advance(now);
        message.force = false;
        message.failed = false;
        message.late = false;
        message.sending = true;
        ScheduleStore.save(context, message);
        return true;
    }

    private static boolean awaitNetwork(Context context) throws InterruptedException {
        ConnectivityManager networks = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        long until = SystemClock.elapsedRealtime() + NETWORK_WAIT_MS;
        while (true) {
            NetworkCapabilities active = networks.getNetworkCapabilities(networks.getActiveNetwork());
            if (active != null && active.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return true;
            if (SystemClock.elapsedRealtime() > until) return false;
            Thread.sleep(500);
        }
    }

    /** True when the message is finished, one way or the other. */
    private static boolean settle(Context context, ScheduledMessage message, boolean timeout) {
        boolean waiting = false;
        boolean allSent = true;
        for (ScheduledMessage.Part part : message.parts) {
            if (part.state == ScheduledMessage.HANDED) {
                if (ScheduleSender.wasSent(part.messageId)) part.state = ScheduledMessage.SENT;
                else if (ScheduleSender.wasRefused(part.messageId)) part.state = ScheduledMessage.REFUSED;
                else waiting = true;
            }
            if (part.state != ScheduledMessage.SENT) allSent = false;
        }
        if (allSent) {
            NezumiLog.i(Patch.SCHEDULE_MESSAGES, TAG, "sent " + message.id + " (" + message.parts.size() + " parts)");
            message.sending = false;
            if (message.repeats()) {
                message.resetParts();
                ScheduleStore.save(context, message);
            } else {
                ScheduleStore.remove(context, message);
            }
            return true;
        }
        if (waiting && !timeout) return false;
        fail(context, message, waiting ? ScheduleNotifier.Reason.UNFINISHED : ScheduleNotifier.Reason.REFUSED);
        return true;
    }

    private static void fail(Context context, ScheduledMessage message, ScheduleNotifier.Reason reason) {
        NezumiLog.w(Patch.SCHEDULE_MESSAGES, TAG, "not sent " + message.id + ": " + reason);
        message.sending = false;
        message.failed = true;
        ScheduleStore.save(context, message);
        ScheduleNotifier.failed(context, message, reason);
    }
}
