package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Toast;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import fr.josselinonduty.snapchat.Prefs;

/**
 * CC02 Streak priority list. Reads real deadlines exposed by AutoStreak (FeedEntry streak metadata),
 * sorts urgent known deadlines first, separates unknown times, and supports local snooze.
 */
public final class StreakPriority {
    public static final long URGENT_WINDOW_MS = 6L * 60L * 60L * 1000L;
    private StreakPriority() {}

    public static final class Entry {
        public String conv = "";
        public String title = "";
        public int count;
        public long expiration;
        public boolean frozen;
    }

    public static final String URGENT = "urgent", LATER = "later", UNKNOWN = "unknown";

    public static List<Entry> entries() {
        List<Entry> out = new ArrayList<>();
        try {
            for (AutoStreak.Target t : AutoStreak.allTargets()) {
                if (t == null) continue;
                Entry e = new Entry();
                e.conv = t.conv == null ? "" : t.conv;
                e.title = t.title == null ? "" : t.title;
                e.count = t.streakCount;
                e.expiration = t.streakExpiration;
                e.frozen = t.streakFrozen;
                out.add(e);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static JSONObject snoozedMap() {
        try {
            String raw = Prefs.getString(Prefs.BC_STREAK_SNOOZED, "{}");
            return raw == null || raw.trim().isEmpty() ? new JSONObject() : new JSONObject(raw);
        } catch (Throwable ignored) {
            return new JSONObject();
        }
    }

    public static long snoozedUntil(String conv, JSONObject map) {
        if (conv == null || map == null) return 0L;
        try { return map.optLong(conv, 0L); } catch (Throwable ignored) { return 0L; }
    }

    public static boolean snooze(String conv, long minutes, long now) {
        if (conv == null || conv.isEmpty()) return false;
        try {
            JSONObject map = snoozedMap();
            map.put(conv, now + Math.max(1, minutes) * 60_000L);
            Prefs.setString(Prefs.BC_STREAK_SNOOZED, map.toString());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String bucket(Entry e, long now, JSONObject snoozed) {
        if (e == null || e.conv.isEmpty()) return UNKNOWN;
        if (snoozedUntil(e.conv, snoozed) > now) return LATER;
        if (e.count <= 0 || e.frozen || e.expiration <= 0L) return UNKNOWN;
        long left = e.expiration - now;
        if (left <= 0L) return LATER; // expired; renewed entry leaves urgent list on next record
        return left <= URGENT_WINDOW_MS ? URGENT : LATER;
    }

    private static int rank(String bucket) {
        if (URGENT.equals(bucket)) return 0;
        if (LATER.equals(bucket)) return 1;
        return 2;
    }

    /** Urgent deadlines first ascending, then later deadlines ascending, then unknown alphabetically. */
    public static List<Entry> prioritize(List<Entry> input, long now, JSONObject snoozed) {
        List<Entry> out = new ArrayList<>(input == null ? Collections.<Entry>emptyList() : input);
        Collections.sort(out, new Comparator<Entry>() {
            @Override public int compare(Entry a, Entry b) {
                String ba = bucket(a, now, snoozed), bb = bucket(b, now, snoozed);
                int r = Integer.compare(rank(ba), rank(bb));
                if (r != 0) return r;
                if (!UNKNOWN.equals(ba)) {
                    int c = Long.compare(a.expiration, b.expiration);
                    if (c != 0) return c;
                }
                return a.title.compareToIgnoreCase(b.title);
            }
        });
        return out;
    }

    public static String timeLeft(long expiration, long now) {
        long left = expiration - now;
        if (left <= 0) return "expired/unknown";
        long mins = left / 60000L;
        long h = mins / 60, m = mins % 60;
        return h > 0 ? (h + "h " + m + "m") : (m + "m");
    }

    public static void show(final Activity a) {
        if (a == null) return;
        final long now = System.currentTimeMillis();
        final JSONObject sn = snoozedMap();
        final List<Entry> list = prioritize(entries(), now, sn);
        if (list.isEmpty()) {
            new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle(Loc.t("Streak priority list"))
                    .setMessage(Loc.t("No learned streaks yet. Open the Chat feed so FeedEntry streak metadata can be read."))
                    .setPositiveButton(Loc.t("Close"), null).show();
            return;
        }
        String[] labels = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            Entry e = list.get(i);
            String b = bucket(e, now, sn);
            String state = URGENT.equals(b) ? ("URGENT \u00b7 " + timeLeft(e.expiration, now) + " left")
                    : (UNKNOWN.equals(b) ? "time unknown" : ("later \u00b7 " + (e.expiration > now ? timeLeft(e.expiration, now) : "expired/snoozed")));
            labels[i] = e.title + (e.count > 0 ? " (" + e.count + ")" : "") + " \u2014 " + state;
        }
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Streak priority list"))
                .setItems(labels, (d, which) -> {
                    Entry e = list.get(which);
                    if (snooze(e.conv, 60, System.currentTimeMillis())) {
                        Toast.makeText(a, Loc.t("Snoozed ") + e.title + Loc.t(" for 1 hour"), Toast.LENGTH_SHORT).show();
                        show(a);
                    }
                })
                .setNegativeButton(Loc.t("Close"), null).show();
    }

    public static String runSelfTest(Activity a) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        long now = 1_765_000_000_000L;
        List<Entry> list = new ArrayList<>();
        Entry u1 = new Entry(); u1.conv = "u1"; u1.title = "Urgent B"; u1.count = 5; u1.expiration = now + 2 * 3_600_000L;
        Entry u2 = new Entry(); u2.conv = "u2"; u2.title = "Urgent A"; u2.count = 3; u2.expiration = now + 3_600_000L;
        Entry later = new Entry(); later.conv = "l1"; later.title = "Later"; later.count = 9; later.expiration = now + 12 * 3_600_000L;
        Entry unknown = new Entry(); unknown.conv = "x1"; unknown.title = "Unknown"; unknown.count = 2; unknown.expiration = 0L;
        Entry frozen = new Entry(); frozen.conv = "f1"; frozen.title = "Frozen"; frozen.count = 4; frozen.expiration = now + 600_000L; frozen.frozen = true;
        list.add(unknown); list.add(later); list.add(u1); list.add(frozen); list.add(u2);
        JSONObject snoozed = new JSONObject();
        List<Entry> sorted = prioritize(list, now, snoozed);
        boolean tailUnknown = (sorted.get(3).conv.equals("f1") && sorted.get(4).conv.equals("x1"))
                || (sorted.get(3).conv.equals("x1") && sorted.get(4).conv.equals("f1"));
        boolean ordered = sorted.get(0).conv.equals("u2") && sorted.get(1).conv.equals("u1")
                && tailUnknown && bucket(unknown, now, snoozed).equals(UNKNOWN) && bucket(frozen, now, snoozed).equals(UNKNOWN);
        sb.append((ordered ? "PASS " : "FAIL ") + "streak_priority_urgent_unknown_order\n"); if (ordered) pass++; else fail++;
        try {
            snoozed.put("u2", now + 3_600_000L);
            List<Entry> afterSnooze = prioritize(list, now, snoozed);
            boolean snoozedCheck = bucket(u2, now, snoozed).equals(LATER)
                    && afterSnooze.get(0).conv.equals("u1");
            sb.append((snoozedCheck ? "PASS " : "FAIL ") + "streak_snooze_moves_out_of_urgent\n"); if (snoozedCheck) pass++; else fail++;
            Entry renewed = new Entry(); renewed.conv = "u1"; renewed.title = "Renewed"; renewed.count = 6; renewed.expiration = now + 24 * 3_600_000L;
            list.set(list.indexOf(u1), renewed);
            List<Entry> afterRenew = prioritize(list, now, snoozed);
            boolean renewedOk = bucket(renewed, now, snoozed).equals(LATER) && afterRenew.get(0).conv.equals("u1") || !bucket(renewed, now, snoozed).equals(URGENT);
            sb.append((renewedOk ? "PASS " : "FAIL ") + "renewed_streak_leaves_urgent\n"); if (renewedOk) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL streak_selftest_exception\n"); fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
