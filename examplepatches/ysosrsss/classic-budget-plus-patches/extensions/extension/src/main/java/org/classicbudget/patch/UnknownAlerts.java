package org.classicbudget.patch;

import android.content.Context;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Notifications of an app with a switched-on profile that no rule read, kept so the user can learn a rule from them
 * later ("Create a rule") or dismiss them ("Ignore"). Only texts with a non-zero amount are kept: adverts, login
 * confirmations and BLIK codes stay out. Stored on the phone only, at most MAX entries for KEEP_DAYS.
 * Notifications a rule did read are kept likewise in a second list (READ) for the learn wizard.
 */
final class UnknownAlerts {
    static final int MAX = 20;
    static final long KEEP_MILLIS = 7L * 24 * 3600 * 1000;
    static final String KEY = "unknown";
    /** 12,34 · 1 234,56 · 1,234.56 · 12.34 — two decimals, not part of a longer number, next to a currency. */
    private static final String AMOUNT = "(?<![\\d.,])(\\d{1,3}(?:[ \u00a0\u202f.,]?\\d{3})*[.,]\\d{2})(?![\\d.,]\\d)";
    private static final String CURRENCY = "(?:[A-Z]{3}(?![A-Za-z])|z\u0142|[$\u20ac\u00a3\u00a5\u20b9]|kr|K\u010d)";
    private static final Pattern MONEY = Pattern.compile("(?:(?<![A-Za-z])" + CURRENCY + "\\s?" + AMOUNT + ")|(?:" + AMOUNT + "\\s?" + CURRENCY + ")");

    private UnknownAlerts() {
    }

    static final class Entry {
        String id, source, title, body, kind;
        /** Only for a read notification (READ): its notification key and the payments read when it came. */
        String key = "", read = "";
        long at;
    }

    static boolean hasAmount(String text) {
        if (text == null) return false;
        Matcher m = MONEY.matcher(text);
        while (m.find()) {
            String value = m.group(1) != null ? m.group(1) : m.group(2);
            if (value.matches(".*[1-9].*")) return true;
        }
        return false;
    }

    /** The fullest text variant, as the learn wizard uses: expanded text, short text, lines, sub text. */
    static Entry from(String source, long at, String[] titles, String[] bodies) {
        int[] order = {1, 0, 2, 3};
        for (int k : order) {
            String body = AlertProfile.clean(bodies[k]);
            if (body.trim().isEmpty() || body.length() > 4000) continue;
            Entry e = new Entry();
            e.source = source;
            e.at = at;
            e.title = AlertProfile.clean(titles[0].isEmpty() ? titles[1] : titles[0]);
            if (e.title.length() > 240) return null;
            e.body = body;
            e.kind = AlertProfile.BODIES[k + 1];
            if (!hasAmount(e.title + "\n" + e.body)) continue; // the amount may be in another field (text, not bigText)
            try {
                e.id = EnableBankingCore.sha256Hex(source + "|" + e.title + "|" + e.body).substring(0, 16);
            } catch (Exception unavailable) {
                return null;
            }
            return e;
        }
        return null;
    }

    /** Adds or refreshes one entry, drops expired ones (and ones from the future) and keeps the MAX newest. */
    static List<Entry> add(List<Entry> list, Entry entry, long now) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : list) if (!e.id.equals(entry.id)) out.add(e);
        out.add(entry);
        return fresh(out, now);
    }

    static List<Entry> fresh(List<Entry> list, long now) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : list) if (e.at <= now + 3600000L && now - e.at <= KEEP_MILLIS) out.add(e);
        java.util.Collections.sort(out, (a, b) -> Long.compare(a.at, b.at)); // API 23: no List.sort
        while (out.size() > MAX) out.remove(0);
        return out;
    }

    static List<Entry> without(List<Entry> list, String id) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : list) if (!e.id.equals(id)) out.add(e);
        return out;
    }

    static String encode(List<Entry> list) {
        JSONArray items = new JSONArray();
        try {
            for (Entry e : list) {
                items.put(new JSONObject().put("id", e.id).put("source", e.source).put("at", e.at)
                    .put("title", e.title).put("body", e.body).put("kind", e.kind).put("key", e.key).put("read", e.read));
            }
        } catch (Exception impossible) {
            return "[]";
        }
        return items.toString();
    }

    /** Malformed storage is dropped as a whole. */
    static List<Entry> decode(String text) {
        List<Entry> out = new ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        try {
            JSONArray items = new JSONArray(text);
            Set<String> ids = new HashSet<>();
            for (int i = 0; i < items.length(); i++) {
                JSONObject o = items.getJSONObject(i);
                Entry e = new Entry();
                e.id = o.getString("id");
                e.source = o.getString("source");
                e.at = o.getLong("at");
                e.title = o.getString("title");
                e.body = o.getString("body");
                e.kind = o.getString("kind");
                e.key = o.optString("key", "");
                e.read = o.optString("read", "");
                if (!e.id.matches("[0-9a-f]{16}") || e.source.isEmpty() || !ids.add(e.id)) return new ArrayList<>();
                out.add(e);
            }
        } catch (Exception malformed) {
            return new ArrayList<>();
        }
        return out;
    }

    static synchronized List<Entry> list(Context context) {
        return fresh(decode(MerchantStore.prefs(context).getString(KEY, "")), System.currentTimeMillis());
    }

    static final String MUTED = "unknown-muted";
    static final int MAX_MUTED = 50;

    /** {"package": ["TITLE", ...]}: titles the user chose to always ignore, compared without case. */
    static boolean isMuted(String muted, String source, String title) {
        try {
            JSONArray titles = new JSONObject(muted == null || muted.isEmpty() ? "{}" : muted).optJSONArray(source);
            if (titles != null) for (int i = 0; i < titles.length(); i++) if (titles.optString(i).equalsIgnoreCase(title)) return true;
        } catch (Exception malformed) {
            return false;
        }
        return false;
    }

    static String addMuted(String muted, String source, String title) {
        try {
            JSONObject all = new JSONObject(muted == null || muted.isEmpty() ? "{}" : muted);
            if (isMuted(muted, source, title)) return all.toString();
            JSONArray titles = all.optJSONArray(source);
            if (titles == null) all.put(source, titles = new JSONArray());
            if (titles.length() >= MAX_MUTED) titles.remove(0);
            titles.put(title);
            return all.toString();
        } catch (Exception malformed) {
            return muted;
        }
    }

    /** "Always ignore" this title of this app: it and its waiting notifications leave the list. */
    static synchronized void mute(Context context, Entry entry) {
        String muted = addMuted(MerchantStore.prefs(context).getString(MUTED, ""), entry.source, entry.title);
        List<Entry> keep = new ArrayList<>();
        for (Entry e : list(context)) if (!e.source.equals(entry.source) || !e.title.equalsIgnoreCase(entry.title)) keep.add(e);
        MerchantStore.prefs(context).edit().putString(MUTED, muted).putString(KEY, encode(keep)).apply();
    }

    /** One "Always ignore" choice: the app and the title as the user saw it. */
    static final class Muted {
        final String source, title;

        Muted(String source, String title) {
            this.source = source;
            this.title = title;
        }
    }

    /** Every always-ignored title, app by app, in the order they were added. */
    static List<Muted> mutedList(String muted) {
        List<Muted> out = new ArrayList<>();
        try {
            JSONObject all = new JSONObject(muted == null || muted.isEmpty() ? "{}" : muted);
            java.util.Iterator<String> apps = all.keys();
            while (apps.hasNext()) {
                String source = apps.next();
                JSONArray titles = all.optJSONArray(source);
                if (titles == null) continue;
                for (int i = 0; i < titles.length(); i++) out.add(new Muted(source, titles.optString(i)));
            }
        } catch (Exception malformed) {
            return new ArrayList<>();
        }
        return out;
    }

    /** The muted storage without this title of this app (compared without case); an app left with no title is dropped. */
    static String removeMuted(String muted, String source, String title) {
        try {
            JSONObject all = new JSONObject(muted == null || muted.isEmpty() ? "{}" : muted);
            JSONArray titles = all.optJSONArray(source);
            if (titles == null) return all.toString();
            JSONArray keep = new JSONArray();
            for (int i = 0; i < titles.length(); i++) {
                if (!titles.optString(i).equalsIgnoreCase(title)) keep.put(titles.optString(i));
            }
            if (keep.length() == 0) all.remove(source);
            else all.put(source, keep);
            return all.toString();
        } catch (Exception malformed) {
            return muted;
        }
    }

    static synchronized List<Muted> muted(Context context) {
        return mutedList(MerchantStore.prefs(context).getString(MUTED, ""));
    }

    /** Undoes "Always ignore": new notifications with this title are kept again (the ones ignored before are gone). */
    static synchronized void unmute(Context context, Muted muted) {
        String left = removeMuted(MerchantStore.prefs(context).getString(MUTED, ""), muted.source, muted.title);
        MerchantStore.prefs(context).edit().putString(MUTED, left).apply();
    }

    static synchronized boolean record(Context context, Entry entry) {
        if (entry == null || isMuted(MerchantStore.prefs(context).getString(MUTED, ""), entry.source, entry.title)) return false;
        List<Entry> all = add(decode(MerchantStore.prefs(context).getString(KEY, "")), entry, System.currentTimeMillis());
        return MerchantStore.prefs(context).edit().putString(KEY, encode(all)).commit();
    }

    /**
     * Notifications that a rule did read, kept the same way (phone only, at most MAX, KEEP_MILLIS) so that a rule for
     * the rest of the text can be learnt from them: a loan notification whose interest line is read, not its capital.
     */
    static final String READ = "read";

    static String payment(AlertProfile.Hit h) {
        return h.amount + "|" + h.currency + "|" + h.direction;
    }

    static String payments(List<AlertProfile.Hit> hits) {
        StringBuilder out = new StringBuilder();
        for (AlertProfile.Hit h : hits) out.append(payment(h)).append('\n');
        return out.toString();
    }

    static synchronized boolean recordRead(Context context, Entry entry, String key, List<AlertProfile.Hit> hits) {
        if (entry == null || key == null || hits.isEmpty()) return false;
        entry.key = key;
        entry.read = payments(hits);
        List<Entry> all = add(decode(MerchantStore.prefs(context).getString(READ, "")), entry, System.currentTimeMillis());
        return MerchantStore.prefs(context).edit().putString(READ, encode(all)).commit();
    }

    static synchronized List<Entry> readList(Context context) {
        return fresh(decode(MerchantStore.prefs(context).getString(READ, "")), System.currentTimeMillis());
    }

    /** Kept notifications of one app for the learn wizard, newest first: not recognized ones and read ones. */
    static List<Entry> recent(Context context, String source) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : list(context)) if (e.source.equals(source)) out.add(e);
        for (Entry e : readList(context)) if (e.source.equals(source)) out.add(e);
        java.util.Collections.sort(out, (a, b) -> Long.compare(b.at, a.at)); // API 23: no List.sort
        return out;
    }

    /** Payments the profile now reads from a kept read notification that were not read when it came (counted, so two equal amounts stay two). */
    static List<AlertProfile.Hit> added(AlertProfile profile, Entry e) {
        List<String> before = new ArrayList<>();
        for (String p : e.read.split("\n")) if (!p.isEmpty()) before.add(p);
        List<AlertProfile.Hit> out = new ArrayList<>();
        for (AlertProfile.Hit h : readAll(profile, e)) {
            if (!before.remove(payment(h))) out.add(h);
        }
        return out;
    }

    /** What the profile now reads from the kept notification (a rule learnt from it, or from a twin); null if nothing. */
    static AlertProfile.Hit read(AlertProfile profile, Entry e) {
        List<AlertProfile.Hit> all = readAll(profile, e);
        return all.isEmpty() ? null : all.get(0);
    }

    /** Every payment the profile now reads from the kept notification; empty if none. */
    static List<AlertProfile.Hit> readAll(AlertProfile profile, Entry e) {
        String[] bodies = {"", "", "", ""};
        for (int k = 0; k < 4; k++) if (AlertProfile.BODIES[k + 1].equals(e.kind)) bodies[k] = e.body;
        String[] titles = {e.title, ""};
        try {
            return profile.readAll(titles, bodies);
        } catch (Exception malformed) {
            return new ArrayList<>();
        }
    }

    static boolean handled(AlertProfile profile, Entry e) {
        return !readAll(profile, e).isEmpty();
    }

    /** Key under which a recognized kept notification enters the expense list: the same entry is never added twice. */
    static String notificationKey(Entry e) {
        return "unknown|" + e.id;
    }

    /**
     * After a rule is saved: entries of that app which the profile reads now move to the expense list of "To review"
     * (as if the notification had just been recognized). An entry that cannot be stored there stays where it is.
     */
    static synchronized int prune(Context context, AlertProfile profile) {
        List<Entry> keep = new ArrayList<>();
        List<Entry> all = list(context);
        for (Entry e : all) {
            List<AlertProfile.Hit> hits = e.source.equals(profile.source) ? readAll(profile, e) : new ArrayList<>();
            if (hits.isEmpty()) {
                keep.add(e);
                continue;
            }
            MerchantStore.Record stored = MerchantStore.recordAll(context, e.source, notificationKey(e), e.at, hits);
            if (stored == MerchantStore.Record.FAILED) keep.add(e);
        }
        if (keep.size() != all.size()) MerchantStore.prefs(context).edit().putString(KEY, encode(keep)).apply();
        int moved = all.size() - keep.size();
        // Read notifications: only the payments the new rule adds (the capital line), under the notification key of
        // the entries already in "To review", so the payments read before are never added twice.
        List<Entry> read = readList(context);
        boolean changed = false;
        for (Entry e : read) {
            if (!e.source.equals(profile.source) || e.key.isEmpty()) continue;
            List<AlertProfile.Hit> more = added(profile, e);
            if (more.isEmpty()) continue;
            if (MerchantStore.recordAll(context, e.source, e.key, e.at, more) == MerchantStore.Record.FAILED) continue;
            e.read += payments(more);
            changed = true;
            moved++;
        }
        if (changed) MerchantStore.prefs(context).edit().putString(READ, encode(read)).apply();
        return moved;
    }

    /**
     * Reads the kept notifications again with the current profiles: a profile imported or edited after the notification
     * came (a new catalog rule) recognizes it without "Create a rule". Only apps whose profile is on and feeds "To review",
     * as for a new notification. Returns how many payments moved to the expense list.
     */
    static int reread(Context context) {
        android.content.SharedPreferences profiles = AlertProfileListener.prefs(context);
        Set<String> sources = new HashSet<>();
        for (Entry e : list(context)) sources.add(e.source);
        for (Entry e : readList(context)) sources.add(e.source);
        int moved = 0;
        for (String source : sources) {
            if (!profiles.getBoolean("on/" + source, false) || !profiles.getBoolean("inbox/" + source, false)) continue;
            String text = profiles.getString("profile/" + source, "");
            if (text.isEmpty()) continue;
            try {
                moved += prune(context, new AlertProfile(text));
            } catch (Exception malformed) {
                // A profile that no longer parses reads nothing; its notifications stay in "Not recognized".
            }
        }
        return moved;
    }

    static Entry find(Context context, String id) {
        for (Entry e : list(context)) if (e.id.equals(id)) return e;
        return null;
    }

    static synchronized void remove(Context context, String id) {
        MerchantStore.prefs(context).edit().putString(KEY, encode(without(list(context), id))).apply();
    }
}
