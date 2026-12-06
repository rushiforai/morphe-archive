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
            if (!hasAmount(e.title + "\n" + e.body)) return null;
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
        out.sort((a, b) -> Long.compare(a.at, b.at));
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
                    .put("title", e.title).put("body", e.body).put("kind", e.kind));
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

    static synchronized boolean record(Context context, Entry entry) {
        if (entry == null || isMuted(MerchantStore.prefs(context).getString(MUTED, ""), entry.source, entry.title)) return false;
        List<Entry> all = add(decode(MerchantStore.prefs(context).getString(KEY, "")), entry, System.currentTimeMillis());
        return MerchantStore.prefs(context).edit().putString(KEY, encode(all)).commit();
    }

    /** What the profile now reads from the kept notification (a rule learnt from it, or from a twin); null if nothing. */
    static AlertProfile.Hit read(AlertProfile profile, Entry e) {
        String[] bodies = {"", "", "", ""};
        for (int k = 0; k < 4; k++) if (AlertProfile.BODIES[k + 1].equals(e.kind)) bodies[k] = e.body;
        String[] titles = {e.title, ""};
        try {
            return profile.read(titles, bodies);
        } catch (Exception malformed) {
            return null;
        }
    }

    static boolean handled(AlertProfile profile, Entry e) {
        return read(profile, e) != null;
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
            AlertProfile.Hit hit = e.source.equals(profile.source) ? read(profile, e) : null;
            if (hit == null) {
                keep.add(e);
                continue;
            }
            MerchantStore.Record stored = MerchantStore.record(context, e.source, notificationKey(e), e.at, hit);
            if (stored == MerchantStore.Record.FAILED) keep.add(e);
        }
        if (keep.size() != all.size()) MerchantStore.prefs(context).edit().putString(KEY, encode(keep)).apply();
        return all.size() - keep.size();
    }

    static Entry find(Context context, String id) {
        for (Entry e : list(context)) if (e.id.equals(id)) return e;
        return null;
    }

    static synchronized void remove(Context context, String id) {
        MerchantStore.prefs(context).edit().putString(KEY, encode(without(list(context), id))).apply();
    }
}
