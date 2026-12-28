package app.morphe.extension.shared.patches.backup.health;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * Pure Java model for the Backup Health history: the not-backed-up count on days the user
 * opened the list, the retries the user started, and how often an item was retried. Zero
 * Android dependencies.
 *
 * <p>It holds numbers, times and Photos' own item keys only: no filenames, folders, paths,
 * account names or media bytes. Everything older than {@link #KEEP_DAYS} days is dropped.
 */
public final class BackupHistory {

    public static final int KEEP_DAYS = 30;
    public static final int MAX_RETRIES = 60;
    public static final int MAX_KEYS_PER_RETRY = 200;
    public static final int MAX_ATTEMPT_KEYS = 500;
    public static final int MAX_CHARS = 256 * 1024;
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;
    private static final String HEADER = "PHOTONEST-BACKUP-HISTORY-1";

    private BackupHistory() {}

    /** One day the list was opened: the newest reading of that day. */
    public static final class Day {
        /** Local calendar day as yyyyMMdd. */
        public final int date;
        public final int notBackedUp, localTotal;

        public Day(int date, int notBackedUp, int localTotal) {
            this.date = date;
            this.notBackedUp = Math.max(0, notBackedUp);
            this.localTotal = Math.max(0, localTotal);
        }
    }

    /** One retry the user started. */
    public static final class Retry {
        public final long timeMs;
        public final int requested;
        public final boolean accepted;
        /** Last check of the retried items: how many now have a cloud copy, how many are no longer on the device; -1 = not checked yet. */
        public int confirmed = -1, gone = -1;
        /** Keys still worth checking; emptied once every item is accounted for. */
        public final List<String> keys = new ArrayList<>();

        public Retry(long timeMs, int requested, boolean accepted) {
            this.timeMs = timeMs;
            this.requested = Math.max(0, requested);
            this.accepted = accepted;
        }
    }

    public static final class State {
        public final List<Day> days = new ArrayList<>();
        public final List<Retry> retries = new ArrayList<>();
        /** key -> {attempts, lastAttemptMs}. */
        public final Map<String, long[]> attempts = new LinkedHashMap<>();

        public boolean isEmpty() { return days.isEmpty() && retries.isEmpty() && attempts.isEmpty(); }
    }

    /** Photos' item keys are short tokens; anything else is not stored. */
    public static boolean isStorableKey(String key) {
        if (key == null || key.isEmpty() || key.length() > 128) return false;
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (!(c >= 'a' && c <= 'z') && !(c >= 'A' && c <= 'Z') && !(c >= '0' && c <= '9')
                    && c != '_' && c != '-' && c != ':' && c != '=' && c != '+' && c != '/' && c != '.') return false;
        }
        return true;
    }

    public static int dayOf(long timeMs, TimeZone zone) {
        Calendar cal = Calendar.getInstance(zone != null ? zone : TimeZone.getTimeZone("UTC"), Locale.US);
        cal.setTimeInMillis(timeMs);
        return cal.get(Calendar.YEAR) * 10000 + (cal.get(Calendar.MONTH) + 1) * 100 + cal.get(Calendar.DAY_OF_MONTH);
    }

    public static String formatDay(int date) {
        return String.format(Locale.US, "%04d-%02d-%02d", date / 10000, (date / 100) % 100, date % 100);
    }

    /** Keeps one reading per day; a second reading on the same day replaces the first. */
    public static void recordDay(State state, int date, int notBackedUp, int localTotal) {
        if (state == null || date <= 0) return;
        for (int i = state.days.size() - 1; i >= 0; i--) if (state.days.get(i).date == date) state.days.remove(i);
        Day day = new Day(date, notBackedUp, localTotal);
        int at = state.days.size();
        while (at > 0 && state.days.get(at - 1).date > date) at--;
        state.days.add(at, day);
    }

    public static Retry recordRetry(State state, long timeMs, List<String> keys, boolean accepted) {
        if (state == null) return null;
        Retry retry = new Retry(timeMs, keys != null ? keys.size() : 0, accepted);
        if (accepted && keys != null) {
            java.util.Set<String> seen = new java.util.HashSet<>();
            for (String key : keys) {
                // A key listed twice in one retry is one attempt.
                if (!isStorableKey(key) || !seen.add(key)) continue;
                if (retry.keys.size() < MAX_KEYS_PER_RETRY) retry.keys.add(key);
                long[] cur = state.attempts.get(key);
                state.attempts.remove(key);
                state.attempts.put(key, new long[]{cur != null ? cur[0] + 1 : 1, timeMs});
            }
        }
        state.retries.add(retry);
        return retry;
    }

    /**
     * Stores what a later look at the retried items found.
     *
     * @param present       retried items still on the device
     * @param stillPending  of those, items that still have no cloud copy
     */
    public static void resolveRetry(Retry retry, int present, int stillPending) {
        if (retry == null || retry.keys.isEmpty() || present < 0 || stillPending < 0) return;
        int tracked = retry.keys.size();
        present = Math.min(present, tracked);
        stillPending = Math.min(stillPending, present);
        retry.confirmed = present - stillPending;
        retry.gone = tracked - present;
        if (stillPending == 0) retry.keys.clear();
    }

    /** Drops everything older than {@link #KEEP_DAYS} days and enforces the size caps. */
    public static void prune(State state, long nowMs, TimeZone zone) {
        if (state == null) return;
        long oldest = nowMs - KEEP_DAYS * DAY_MS;
        int oldestDay = dayOf(oldest, zone);
        for (int i = state.days.size() - 1; i >= 0; i--) if (state.days.get(i).date < oldestDay) state.days.remove(i);
        while (state.days.size() > KEEP_DAYS + 1) state.days.remove(0);
        for (int i = state.retries.size() - 1; i >= 0; i--) if (state.retries.get(i).timeMs < oldest) state.retries.remove(i);
        while (state.retries.size() > MAX_RETRIES) state.retries.remove(0);
        List<String> drop = new ArrayList<>();
        for (Map.Entry<String, long[]> e : state.attempts.entrySet()) if (e.getValue()[1] < oldest) drop.add(e.getKey());
        for (String key : drop) state.attempts.remove(key);
        while (state.attempts.size() > MAX_ATTEMPT_KEYS) state.attempts.remove(state.attempts.keySet().iterator().next());
    }

    /** Attempt counts in the shape {@link BackupPendingPlanner} keeps them. */
    public static Map<String, Integer> attemptCounts(State state) {
        Map<String, Integer> out = new LinkedHashMap<>();
        if (state != null) for (Map.Entry<String, long[]> e : state.attempts.entrySet()) out.put(e.getKey(), (int) Math.min(Integer.MAX_VALUE, e.getValue()[0]));
        return out;
    }

    public static String encode(State state) {
        StringBuilder sb = new StringBuilder(HEADER).append('\n');
        if (state == null) return sb.toString();
        for (Day d : state.days) sb.append("D|").append(d.date).append('|').append(d.notBackedUp).append('|').append(d.localTotal).append('\n');
        for (Retry r : state.retries) {
            sb.append("R|").append(r.timeMs).append('|').append(r.requested).append('|').append(r.accepted ? 1 : 0)
                    .append('|').append(r.confirmed).append('|').append(r.gone).append('|');
            for (int i = 0; i < r.keys.size(); i++) sb.append(i == 0 ? "" : ",").append(r.keys.get(i));
            sb.append('\n');
        }
        for (Map.Entry<String, long[]> e : state.attempts.entrySet()) {
            sb.append("A|").append(e.getKey()).append('|').append(e.getValue()[0]).append('|').append(e.getValue()[1]).append('\n');
        }
        return sb.toString();
    }

    /** Never throws: unknown, damaged or oversized text yields an empty history, and bad lines are skipped. */
    public static State decode(String text) {
        State state = new State();
        if (text == null || text.length() > MAX_CHARS || !text.startsWith(HEADER + "\n")) return state;
        for (String line : text.split("\n")) {
            try {
                String[] p = line.split("\\|", -1);
                if (p[0].equals("D") && p.length == 4) {
                    recordDay(state, Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
                } else if (p[0].equals("R") && p.length == 7) {
                    Retry r = new Retry(Long.parseLong(p[1]), Integer.parseInt(p[2]), p[3].equals("1"));
                    r.confirmed = Math.max(-1, Integer.parseInt(p[4]));
                    r.gone = Math.max(-1, Integer.parseInt(p[5]));
                    if (!p[6].isEmpty()) for (String key : p[6].split(",")) {
                        if (isStorableKey(key) && r.keys.size() < MAX_KEYS_PER_RETRY) r.keys.add(key);
                    }
                    if (state.retries.size() < MAX_RETRIES) state.retries.add(r);
                } else if (p[0].equals("A") && p.length == 4 && isStorableKey(p[1]) && state.attempts.size() < MAX_ATTEMPT_KEYS) {
                    state.attempts.put(p[1], new long[]{Math.max(1L, Long.parseLong(p[2])), Long.parseLong(p[3])});
                }
            } catch (RuntimeException ignored) {}
        }
        return state;
    }

    private static String items(int n) { return n + (n == 1 ? " item" : " items"); }

    /** Longest bar row the history chart draws. */
    public static final int MAX_CHART_BARS = 30;
    /** Most names shown under "Still waiting after a retry". */
    public static final int MAX_WAITING_SHOWN = 25;

    /** Not-backed-up counts of the newest recorded days, oldest first, at most {@code maxBars}. */
    public static int[] chartValues(State state, int maxBars) {
        if (state == null || maxBars <= 0) return new int[0];
        int n = Math.min(maxBars, state.days.size());
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = state.days.get(state.days.size() - n + i).notBackedUp;
        return out;
    }

    /** Bar heights from 0 to 1 against the highest value. A non-zero value never drops below 0.04 so it stays visible. */
    public static float[] chartHeights(int[] values) {
        if (values == null) return new float[0];
        int max = 0;
        for (int v : values) max = Math.max(max, v);
        float[] out = new float[values.length];
        for (int i = 0; i < values.length; i++) {
            if (max <= 0 || values[i] <= 0) out[i] = 0f;
            else out[i] = Math.max(0.04f, values[i] / (float) max);
        }
        return out;
    }

    /** One line under the chart: what the bars are, the day range and the highest count. */
    public static String chartCaption(State state, int maxBars) {
        int[] values = chartValues(state, maxBars);
        if (values.length < 2) return "";
        int max = 0;
        for (int v : values) max = Math.max(max, v);
        return "Items with no cloud copy per recorded day, " + formatDay(state.days.get(state.days.size() - values.length).date)
                + " to " + formatDay(state.days.get(state.days.size() - 1).date) + ". Highest: " + max + ".";
    }

    /** Keys of retried items that were still without a cloud copy at the last check, oldest retry first. */
    public static java.util.Set<String> waitingKeys(State state) {
        java.util.Set<String> out = new java.util.LinkedHashSet<>();
        if (state == null) return out;
        for (Retry r : state.retries) if (r.accepted && r.confirmed >= 0) out.addAll(r.keys);
        return out;
    }

    /**
     * The "which items are stuck" part of the history. {@code lines} are the waiting items that the
     * current list scan could name; {@code waitingTotal} is how many keys are still waiting.
     * Names are read live and are never stored in the history.
     */
    public static String formatStillWaiting(List<String> lines, int waitingTotal) {
        if (waitingTotal <= 0) return "";
        StringBuilder sb = new StringBuilder("\n\nStill waiting after a retry (" + items(waitingTotal) + "):\n");
        int named = lines != null ? lines.size() : 0, shown = Math.min(named, MAX_WAITING_SHOWN);
        for (int i = 0; i < shown; i++) sb.append(lines.get(i)).append('\n');
        int unnamed = waitingTotal - shown;
        if (unnamed > 0) sb.append(shown == 0 ? items(unnamed) + " not among the items the Not backed up list shows right now"
                : "and " + unnamed + " more").append('\n');
        return sb.append("Open the Not backed up list to open or retry them.").toString();
    }

    /** Plain-text history, newest first. Contains counts and times only. */
    public static String formatReport(State state, TimeZone zone) {
        StringBuilder sb = new StringBuilder("Backup Health history (kept on this device for " + KEEP_DAYS + " days)\n");
        if (state == null || (state.days.isEmpty() && state.retries.isEmpty())) {
            return sb.append("\nNothing recorded yet. A day is added when you open Google Photos or the Not backed up list, and a line is added for each retry you start.").toString();
        }
        sb.append("\nItems with no cloud copy, on the days you opened Google Photos:\n");
        if (state.days.isEmpty()) sb.append("(none yet)\n");
        for (int i = state.days.size() - 1; i >= 0; i--) {
            Day d = state.days.get(i);
            sb.append(formatDay(d.date)).append(": ").append(d.notBackedUp);
            if (d.localTotal > 0) sb.append(" of ").append(d.localTotal).append(" local");
            if (i > 0) {
                Day prev = state.days.get(i - 1);
                int delta = d.notBackedUp - prev.notBackedUp;
                sb.append(delta == 0 ? " (no change" : delta > 0 ? " (+" + delta : " (" + delta).append(" since ").append(formatDay(prev.date)).append(')');
            }
            sb.append('\n');
        }
        sb.append("\nRetries you started:\n");
        if (state.retries.isEmpty()) sb.append("(none yet)\n");
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        fmt.setTimeZone(zone != null ? zone : TimeZone.getTimeZone("UTC"));
        for (int i = state.retries.size() - 1; i >= 0; i--) {
            Retry r = state.retries.get(i);
            sb.append(fmt.format(new Date(r.timeMs))).append(": ").append(items(r.requested));
            if (!r.accepted) { sb.append(" — Photos did not accept the request\n"); continue; }
            sb.append(" sent to Photos");
            if (r.confirmed < 0) {
                sb.append(" — not checked yet");
            } else {
                int waiting = r.keys.size();
                sb.append(" — ").append(r.confirmed).append(" now ").append(r.confirmed == 1 ? "has" : "have").append(" a cloud copy");
                if (waiting > 0) sb.append(", ").append(waiting).append(" still waiting");
                if (r.gone > 0) sb.append(", ").append(r.gone).append(" no longer on the device");
            }
            sb.append('\n');
        }
        return sb.append("\nA day appears only if Google Photos was opened that day. Nothing is recorded while Photos is closed. Retried items are checked again each time a day is recorded.").toString();
    }
}
