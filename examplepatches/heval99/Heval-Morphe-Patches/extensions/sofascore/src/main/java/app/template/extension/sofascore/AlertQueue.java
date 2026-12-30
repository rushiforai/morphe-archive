package app.template.extension.sofascore;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The held match alerts of "Delay alerts", without any Android class: what is held, when it is due and
 * in which order it is shown. {@link DelayedAlerts} supplies the clock, the file, the alarm and the way
 * an alert is shown.
 *
 * <p>Rules: alerts are shown in the order they arrived (a later alert with the same id replaces the
 * earlier one, as in the stock app). An alert is on disk before {@link #hold} answers true. When it
 * cannot be written or no wake-up can be set, every held alert is shown first and hold answers false, so
 * the new one is shown at once and nothing is lost or shown in the wrong order. An alert is tried twice
 * at most, so one that ends the process cannot do so on every start.
 */
final class AlertQueue {
    /** The longest choice: an alert due later than this from now was held before the clock was set back. */
    static final long MAX_DELAY = 5 * 60_000L;
    /** An alert due within this time is shown now instead of waking the phone again. */
    static final long TOLERANCE = 1_000L;
    static final int CAPACITY = 200;
    static final int TRIES = 2;

    /** Android shortens or widens a wake-up under this distance to an exact one. */
    private static final long EXACT_BELOW = 10_000L;

    interface Clock {
        long now();
    }

    /** The file: null when there is none; write(null) removes it. A failed write throws and keeps the old content. */
    interface Store {
        String read() throws Exception;

        void write(String text) throws Exception;
    }

    interface Timer {
        /** Asks for one {@link #showDue} call in {@code delay} ms, instead of the last one asked for. Throws when it cannot. */
        void wakeIn(long delay) throws Exception;

        void cancel();
    }

    /** Shows one alert now, the way the app does. */
    interface Player {
        void show(Map<String, String> message) throws Exception;
    }

    interface Failures {
        void report(Throwable failure);
    }

    private static final class Held {
        long due;
        int tries;
        Map<String, String> message;
    }

    private final Clock clock;
    private final Store store;
    private final Timer timer;
    private final Failures failures;
    private List<Held> held;

    AlertQueue(Clock clock, Store store, Timer timer, Failures failures) {
        this.clock = clock;
        this.store = store;
        this.timer = timer;
        this.failures = failures;
    }

    /**
     * Holds {@code message} for {@code delay} ms. False: show it now (the held ones were shown before
     * it). Alerts already due are shown first either way.
     */
    synchronized boolean hold(Map<String, String> message, long delay, Player player) {
        showDue(player);
        List<Held> alerts = load();
        try {
            if (alerts.size() >= CAPACITY) throw new IllegalStateException(CAPACITY + " alerts are held");
            Held alert = new Held();
            alert.due = clock.now() + delay;
            alert.message = message;
            alerts.add(alert);
            // A shorter choice counts for the waiting ones too: an older alert is never due after a newer one.
            for (Held older : alerts) older.due = Math.min(older.due, alert.due);
            save();
            wake();
            return true;
        } catch (Throwable failure) {
            failures.report(failure);
            // The caller shows this one; the older ones go first.
            if (!alerts.isEmpty() && alerts.get(alerts.size() - 1).message == message) alerts.remove(alerts.size() - 1);
            trySave();
            showAll(player);
            return false;
        }
    }

    /** Shows what is due, in order, and asks for the next wake-up. */
    synchronized void showDue(Player player) {
        show(player, false);
    }

    /** Shows every held alert now, in order. */
    synchronized void showAll(Player player) {
        show(player, true);
    }

    /** After a process start: asks for a wake-up when alerts are still held. */
    synchronized void resume() {
        if (load().isEmpty()) return;
        try {
            wake();
        } catch (Throwable failure) {
            failures.report(failure); // the next push or start shows them
        }
    }

    synchronized int size() {
        return load().size();
    }

    private void show(Player player, boolean all) {
        List<Held> alerts = load();
        boolean shown = false;
        while (!alerts.isEmpty() && (all || remaining(alerts.get(0)) <= TOLERANCE)) {
            Held alert = alerts.get(0);
            shown = true;
            while (alert.tries < TRIES) {
                alert.tries++;
                trySave(); // before it is shown: a crash counts as a try
                try {
                    player.show(alert.message);
                    break;
                } catch (Throwable failure) {
                    failures.report(failure);
                }
            }
            alerts.remove(0);
        }
        if (shown) trySave();
        if (alerts.isEmpty()) {
            if (shown) timer.cancel();
            return;
        }
        try {
            wake();
        } catch (Throwable failure) {
            // Without a wake-up they would wait for the next push: show them now.
            failures.report(failure);
            show(player, true);
        }
    }

    /** How long the alert still waits; 0 when it is due or the clock was set back. */
    private long remaining(Held alert) {
        long left = alert.due - clock.now();
        return left > MAX_DELAY ? 0 : Math.max(left, 0);
    }

    private void wake() throws Exception {
        timer.wakeIn(remaining(load().get(0)));
    }

    /**
     * The delay to give an inexact while-idle alarm that should go off {@code remaining} ms from now at
     * the latest. Android may deliver such an alarm up to 75 % of its distance late, and on a quiet
     * phone it does; under ten seconds it is exact. An alarm that comes early is set again.
     */
    static long alarmDelay(long remaining) {
        if (remaining <= 0) return 0;
        long early = remaining * 4 / 7;
        return early >= EXACT_BELOW ? early : Math.min(remaining, EXACT_BELOW - 100);
    }

    /** One small file, written beside itself first, so that a killed process leaves the old or the new content. */
    static final class FileStore implements Store {
        private final File file;

        FileStore(File file) {
            this.file = file;
        }

        @Override
        public String read() throws IOException {
            return file.exists() ? new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8) : null;
        }

        @Override
        public void write(String text) throws IOException {
            if (text == null) {
                Files.deleteIfExists(file.toPath());
                return;
            }
            File next = new File(file.getPath() + ".new");
            try (FileOutputStream out = new FileOutputStream(next)) {
                out.write(text.getBytes(StandardCharsets.UTF_8));
                out.getFD().sync();
            }
            Files.move(next.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // What the file holds ---------------------------------------------------------------------------------

    private List<Held> load() {
        if (held != null) return held;
        List<Held> alerts = new ArrayList<>();
        try {
            String text = store.read();
            if (text != null) decode(text, alerts);
        } catch (Throwable failure) {
            failures.report(failure);
        }
        held = alerts;
        return alerts;
    }

    private void save() throws Exception {
        store.write(held.isEmpty() ? null : encode(held));
    }

    private void trySave() {
        try {
            save();
        } catch (Throwable failure) {
            failures.report(failure);
        }
    }

    private static String encode(List<Held> alerts) throws Exception {
        JSONArray list = new JSONArray();
        for (Held alert : alerts) {
            JSONObject message = new JSONObject();
            for (Map.Entry<String, String> extra : alert.message.entrySet()) message.put(extra.getKey(), extra.getValue());
            list.put(new JSONObject().put("due", alert.due).put("tries", alert.tries).put("message", message));
        }
        return list.toString();
    }

    private static void decode(String text, List<Held> alerts) throws Exception {
        JSONArray list = new JSONArray(text);
        for (int i = 0; i < list.length(); i++) {
            JSONObject entry = list.getJSONObject(i);
            JSONObject message = entry.getJSONObject("message");
            Held alert = new Held();
            alert.due = entry.getLong("due");
            alert.tries = entry.optInt("tries");
            alert.message = new TreeMap<>();
            for (Iterator<String> keys = message.keys(); keys.hasNext(); ) {
                String key = keys.next();
                alert.message.put(key, message.getString(key));
            }
            alerts.add(alert);
        }
    }
}
