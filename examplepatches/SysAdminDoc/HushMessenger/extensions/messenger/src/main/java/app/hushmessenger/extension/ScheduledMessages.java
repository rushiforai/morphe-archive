package app.hushmessenger.extension;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Scheduled messages (#275): a text for one chat, sent from this phone at the time picked for it. Schedule a message in
 * the menu a long press on a chat opens writes one, an alarm wakes Messenger for the earliest, and the notification
 * reply service's own reply sends it, so encrypted chats work too. Each message keeps the account it was written on and
 * only goes out from that account. Settings list this account's under the switch with Cancel.
 */
public final class ScheduledMessages {
    static final String KEY = "scheduled_messages";
    /** "HU" and a 5, after Hide from chat list, Track this person, Message log and Open chat. */
    static final int ROW_ID = 0x48550005;
    private static final String ROW_NAME = "hush_schedule_message";
    /** Every waiting message, every account's, as one JSON list. */
    static final String SAVED = "scheduled_messages_waiting";
    /**
     * A message this late isn't sent: the phone was off, or Messenger was force stopped and its alarm went with it. It
     * stays on the list as missed, so nothing goes out hours after it made sense.
     */
    static final long LATE_MS = 60L * 60_000L;
    /** The soonest a new message can be due, so one can't come due while its sheet is still closing. */
    static final long SOONEST_MS = 60_000L;
    static final int MAX_LENGTH = 2000;
    /** Waiting messages per account. */
    static final int MAX_WAITING = 50;
    /** The extra the reply reads the chat from, a thread key's text. The patch checks the reply reads this one. */
    static final String THREAD_EXTRA = "thread_key_string";
    /** The reply reads its intent's address before anything else, so the intent carries one that names nothing. */
    static final Uri ADDRESS = Uri.parse("hushmessenger://scheduled");
    static final String ACTION = "app.hushmessenger.action.SCHEDULED_SEND";
    /** With NAME_EXTRA, opens settings straight into the sheet for that chat, from the chat menu's row. */
    static final String OPEN_EXTRA = "hush_schedule_thread";
    static final String NAME_EXTRA = "hush_schedule_name";
    /** How long the sends of one alarm wait on Messenger, inside the 10 seconds Android gives a broadcast. */
    static final long WAIT_NS = TimeUnit.SECONDS.toNanos(8);
    private static final int REQUEST = ROW_ID;
    private static final Object LOCK = new Object();

    interface Sender {
        Object send(Context context, Intent reply, String text);
    }

    static volatile Sender sender = Settings::scheduledSendText;
    static volatile BooleanSupplier ready = Settings::scheduledSends;
    static volatile LongSupplier clock = System::currentTimeMillis;
    /** One send at a time, off the main thread: the reply builds the message and reads Messenger's database. */
    static volatile Executor worker = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "HushScheduledSend");
        thread.setDaemon(true);
        return thread;
    });
    /** The alarm that lives only as long as Messenger's process, for an install without the receiver. */
    private static AlarmManager.OnAlarmListener inProcess;

    private ScheduledMessages() {}

    static void resetForTests() {
        synchronized (LOCK) {
            inProcess = null;
        }
    }

    /** One waiting message. Missed means its time came and it couldn't go out, so only Remove is left. */
    static final class Waiting {
        final String id, user, thread, name, text;
        final long at;
        final boolean missed;

        Waiting(String id, String user, String thread, String name, String text, long at, boolean missed) {
            this.id = id;
            this.user = user;
            this.thread = thread;
            this.name = name;
            this.text = text;
            this.at = at;
            this.missed = missed;
        }

        Waiting missed() {
            return new Waiting(id, user, thread, name, text, at, true);
        }

        JSONObject json() throws JSONException {
            return new JSONObject().put("id", id).put("user", user).put("thread", thread).put("name", name).put("text", text)
                .put("at", at).put("missed", missed);
        }

        static Waiting of(JSONObject saved) {
            String id = saved.optString("id"), user = saved.optString("user"), thread = saved.optString("thread");
            String text = saved.optString("text");
            long at = saved.optLong("at", 0);
            if (id.isEmpty() || user.isEmpty() || thread.isEmpty() || text.trim().isEmpty() || at <= 0) return null;
            return new Waiting(id, user, thread, saved.optString("name"), text, at, saved.optBoolean("missed"));
        }
    }

    /** Whether this build's patch filled in the send. */
    static boolean ready() {
        try {
            return ready.getAsBoolean();
        } catch (RuntimeException | LinkageError error) {
            return false;
        }
    }

    /** Adds Schedule a message to the menu a long press on a chat opens, when the switch is on and the build can send. */
    static void menuRow(ChatHiding.Route target, ArrayList<Object> rows) {
        try {
            Context context = Settings.appContext;
            if (context == null || !Settings.wouldUse(KEY) || !ready()) return;
            Object row = target.row(ROW_ID, ROW_NAME, new SettingsText(context).get("scheduled_messages_row"), "CALENDAR", "CLOCK");
            if (row == null) return;
            ChatHiding.place(rows, row);
            Settings.enabled(KEY);
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't add Schedule a message", error);
        }
    }

    /** Opens the sheet for the chat whose menu was tapped. */
    static void menuTapped(ChatHiding.Route target, Object menu) {
        Context context = Settings.appContext;
        try {
            if (context == null || !target.menu.isInstance(menu) || !Settings.enabled(KEY)) return;
            Object chat = target.menuSummary.get(menu);
            if (!target.summary.isInstance(chat)) return;
            String name = target.name(chat, currentUser(context));
            context.startActivity(HostScreens.sheetIntentFor(context)
                .putExtra(OPEN_EXTRA, target.key(chat)).putExtra(NAME_EXTRA, name));
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't open Schedule a message", error);
        }
    }

    static String currentUser(Context context) {
        File folder = context.getDatabasePath(ChatHiding.KEY).getParentFile();
        return LocalSearchStore.currentUser(folder);
    }

    /**
     * Saves a message for [thread] at [at] and arms the alarm. Returns null when it's saved, or the text key of why not:
     * no words, a time too soon, a full list or no account to keep it under.
     */
    static String add(Context context, String thread, String name, String text, long at) {
        if (text == null || text.trim().isEmpty()) return "scheduled_messages_no_text";
        if (at < clock.getAsLong() + SOONEST_MS) return "scheduled_messages_too_soon";
        String user = currentUser(context);
        if (user == null || thread == null || thread.isEmpty() || Settings.preferences == null) return "scheduled_messages_failed";
        synchronized (LOCK) {
            List<Waiting> all = read();
            int mine = 0;
            for (Waiting waiting : all) if (waiting.user.equals(user)) mine++;
            if (mine >= MAX_WAITING) return "scheduled_messages_full";
            String clipped = text.length() > MAX_LENGTH ? text.substring(0, MAX_LENGTH) : text;
            all.add(new Waiting(UUID.randomUUID().toString(), user, thread, name == null ? "" : name, clipped, at, false));
            if (!write(all)) return "scheduled_messages_failed";
        }
        arm(context);
        return null;
    }

    /** This account's waiting messages, soonest first. */
    static List<Waiting> list(Context context) {
        String user = currentUser(context);
        List<Waiting> mine = new ArrayList<>();
        if (user == null) return mine;
        synchronized (LOCK) {
            for (Waiting waiting : read()) if (waiting.user.equals(user)) mine.add(waiting);
        }
        mine.sort(Comparator.comparingLong(waiting -> waiting.at));
        return mine;
    }

    /** Settings' Cancel and Remove. */
    static boolean cancel(Context context, String id) {
        boolean removed;
        synchronized (LOCK) {
            List<Waiting> all = read();
            removed = all.removeIf(waiting -> waiting.id.equals(id)) && write(all);
        }
        if (removed) arm(context);
        return removed;
    }

    private static List<Waiting> read() {
        List<Waiting> all = new ArrayList<>();
        SharedPreferences prefs = Settings.preferences;
        if (prefs == null) return all;
        try {
            JSONArray saved = new JSONArray(prefs.getString(SAVED, "[]"));
            for (int i = 0; i < saved.length(); i++) {
                JSONObject entry = saved.optJSONObject(i);
                Waiting waiting = entry == null ? null : Waiting.of(entry);
                if (waiting != null) all.add(waiting);
            }
        } catch (JSONException broken) {
            android.util.Log.w("HushMessenger", "scheduled_messages: the waiting list couldn't be read", broken);
        }
        return all;
    }

    private static boolean write(List<Waiting> all) {
        SharedPreferences prefs = Settings.preferences;
        if (prefs == null) return false;
        try {
            JSONArray saved = new JSONArray();
            for (Waiting waiting : all) saved.put(waiting.json());
            // commit, so a message isn't sent twice when Messenger is killed right after a send.
            return all.isEmpty() ? prefs.edit().remove(SAVED).commit() : prefs.edit().putString(SAVED, saved.toString()).commit();
        } catch (JSONException broken) {
            return false;
        }
    }

    /** The intent the reply reads: our address, and the chat's thread key text. */
    static Intent replyIntent(String thread) {
        return new Intent().setData(ADDRESS).putExtra(THREAD_EXTRA, thread);
    }

    /** Whether Android lets this app's alarms go off on the exact minute. */
    static boolean exactAlarms(Context context) {
        if (Build.VERSION.SDK_INT < 31) return true;
        AlarmManager alarms = context.getSystemService(AlarmManager.class);
        return alarms != null && alarms.canScheduleExactAlarms();
    }

    /** Off the main thread, for Messenger's start. */
    static void armLater(Context context) {
        try {
            worker.execute(() -> arm(context));
        } catch (RuntimeException rejected) {
            Settings.hookFailedPrivately(KEY, "Can't arm the scheduled message alarm", rejected);
        }
    }

    /**
     * Sets the alarm for the soonest message still waiting, any account's, or takes it down when none is. The switch and
     * Pause are read when it goes off, so turning either back on needs nothing here.
     */
    static void arm(Context context) {
        try {
            AlarmManager alarms = context.getSystemService(AlarmManager.class);
            if (alarms == null) return;
            long next = Long.MAX_VALUE;
            synchronized (LOCK) {
                for (Waiting waiting : read()) if (!waiting.missed) next = Math.min(next, waiting.at);
            }
            PendingIntent pending = broadcast(context);
            if (pending == null) {
                armInProcess(context, alarms, next);
                return;
            }
            if (next == Long.MAX_VALUE) alarms.cancel(pending);
            else if (exactAlarms(context)) alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending);
            // Without Alarms and reminders, Android can hold it back a few minutes.
            else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending);
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(KEY, "Can't arm the scheduled message alarm", error);
        }
    }

    /** The receiver's alarm, or null when this install doesn't declare it, as a Root Mount install keeps the stock manifest. */
    static PendingIntent broadcast(Context context) {
        ComponentName receiver = new ComponentName(context, ScheduledSendReceiver.class);
        try {
            context.getPackageManager().getReceiverInfo(receiver, 0);
        } catch (PackageManager.NameNotFoundException absent) {
            return null;
        }
        Intent intent = new Intent(ACTION).setComponent(receiver);
        return PendingIntent.getBroadcast(context, REQUEST, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void armInProcess(Context context, AlarmManager alarms, long next) {
        synchronized (LOCK) {
            if (inProcess != null) alarms.cancel(inProcess);
            inProcess = null;
            if (next == Long.MAX_VALUE) return;
            AlarmManager.OnAlarmListener listener = () -> sendLater(context, null);
            inProcess = listener;
            Handler main = new Handler(Looper.getMainLooper());
            if (exactAlarms(context)) alarms.setExact(AlarmManager.RTC_WAKEUP, next, "HushScheduledSend", listener, main);
            else alarms.set(AlarmManager.RTC_WAKEUP, next, "HushScheduledSend", listener, main);
        }
    }

    /** The receiver's broadcast: the alarm sends what's due, and a reboot or an update only arms it again. */
    static void received(Context context, String action, Runnable done) {
        if (ACTION.equals(action)) {
            sendLater(context, done);
            return;
        }
        try {
            arm(context);
        } finally {
            if (done != null) done.run();
        }
    }

    private static void sendLater(Context context, Runnable done) {
        try {
            worker.execute(() -> {
                try {
                    sendDue(context);
                } finally {
                    if (done != null) done.run();
                }
            });
        } catch (RuntimeException rejected) {
            Settings.hookFailedPrivately(KEY, "Can't send the scheduled message", rejected);
            if (done != null) done.run();
        }
    }

    /**
     * Sends each message whose time came. One that's too late, from another account, or due while the switch was off,
     * paused or unable to send stays on the list as missed. Each is taken off the list before its send, so a send
     * Messenger dies in the middle of is never sent twice. Returns how many went out.
     */
    static int sendDue(Context context) {
        List<Waiting> due = new ArrayList<>();
        List<Waiting> missed = new ArrayList<>();
        long now = clock.getAsLong();
        String user = currentUser(context);
        boolean on = Settings.wouldUse(KEY) && ready();
        synchronized (LOCK) {
            List<Waiting> kept = new ArrayList<>();
            for (Waiting waiting : read()) {
                if (waiting.missed || waiting.at > now) kept.add(waiting);
                else if (!on || now - waiting.at > LATE_MS || !waiting.user.equals(user)) kept.add(waiting.missed());
                else due.add(waiting);
            }
            if (!write(kept)) due.clear();
        }
        int sent = 0;
        long deadline = System.nanoTime() + WAIT_NS;
        for (Waiting waiting : due) {
            boolean out = false;
            try {
                out = settled(sender.send(context, replyIntent(waiting.thread), waiting.text), deadline);
            } catch (Throwable error) {
                Settings.hookFailedPrivately(KEY, "Can't send the scheduled message", error);
            }
            if (out) sent++;
            else missed.add(waiting.missed());
        }
        if (!missed.isEmpty()) {
            synchronized (LOCK) {
                List<Waiting> all = read();
                all.addAll(missed);
                write(all);
            }
        }
        if (sent > 0) Settings.enabled(KEY);
        arm(context);
        return sent;
    }

    /**
     * Whether the reply took the message: its future, waited on until [deadline] so the alarm's broadcast keeps Messenger
     * running while the send goes out. One still going at the deadline counts as sent, since Messenger's own queue
     * finishes it; one that failed counts as missed.
     */
    static boolean settled(Object future, long deadline) throws InterruptedException {
        if (future == null) return false;
        if (!(future instanceof Future)) return true;
        try {
            ((Future<?>) future).get(Math.max(0, deadline - System.nanoTime()), TimeUnit.NANOSECONDS);
            return true;
        } catch (TimeoutException running) {
            return true;
        } catch (ExecutionException | CancellationException failed) {
            Settings.hookFailedPrivately(KEY, "The scheduled message didn't send", failed);
            return false;
        }
    }
}
