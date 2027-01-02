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
 * later ("Create a rule") or dismiss them ("Ignore"). Only texts with a non-zero amount are kept: login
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
    /** 50 · 1 200 · 12,000 — no decimals, so not the end of a card number, a date or a longer number. */
    private static final String WHOLE = "(?<![\\d.,*•…/])(\\d{1,3}(?:[ \u00a0\u202f.,']\\d{3})+|\\d{1,7})(?![.,/]?\\d)";
    private static final Pattern WHOLE_MONEY = Pattern.compile("(?:(?<![A-Za-z])(" + CURRENCY + ")\\s?" + WHOLE + ")|(?:" + WHOLE + "\\s?(" + CURRENCY + ")(?![A-Za-z]))");

    private UnknownAlerts() {
    }

    static final class Entry {
        String id, source, title, body, kind;
        /** Android's key of the notification; for a read one (READ) also the payments read when it came. */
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

    /** An amount without decimals ("50 zł", "HUF 12 000"). Any three capitals may stand next to a number ("PIN 1234"), so only a real currency counts. */
    static boolean hasWholeAmount(String text) {
        if (text == null) return false;
        Matcher m = WHOLE_MONEY.matcher(text);
        while (m.find()) {
            String currency = m.group(1) != null ? m.group(1) : m.group(4), value = m.group(2) != null ? m.group(2) : m.group(3);
            if (value.matches(".*[1-9].*") && (!currency.matches("[A-Z]{3}") || AlertMoney.supported(currency))) return true;
        }
        return false;
    }

    /** The fullest text variant, as the learn wizard uses: expanded text, short text, lines, sub text. */
    static Entry from(String source, long at, String[] titles, String[] bodies) {
        Entry e = from(source, at, titles, bodies, false);
        return e != null ? e : from(source, at, titles, bodies, true);
    }

    /** [whole]: the second look, for amounts without decimals. A text with the exact amount goes first ("13,61 PLN" before "limit 500 PLN"). */
    private static Entry from(String source, long at, String[] titles, String[] bodies, boolean whole) {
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
            String all = e.title + "\n" + e.body;
            if (!(whole ? hasWholeAmount(all) : hasAmount(all))) continue; // the amount may be in another field (text, not bigText)
            try {
                e.id = EnableBankingCore.sha256Hex(source + "|" + e.title + "|" + e.body).substring(0, 16);
            } catch (Exception unavailable) {
                return null;
            }
            return e;
        }
        return null;
    }

    /**
     * One entry for each payment, as in the expense list: the same text in another notification or on another day is another
     * payment (two equal tickets), and the same notification posted again on that day is not.
     */
    static Entry from(String source, long at, String key, String[] titles, String[] bodies) {
        Entry e = from(source, at, titles, bodies);
        if (e == null || key == null) return e;
        try {
            String day = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT).format(new java.util.Date(at));
            e.id = EnableBankingCore.sha256Hex(source + "|" + key + "|" + day + "|" + e.title + "|" + e.body).substring(0, 16);
        } catch (Exception unavailable) {
            return null;
        }
        e.key = key;
        return e;
    }

    /** The same notification, also when it was kept by a version up to 1.0.8-dev.6, whose id knew only the text. */
    private static boolean same(Entry a, Entry b) {
        return a.id.equals(b.id) || a.at == b.at && a.source.equals(b.source) && a.title.equals(b.title) && a.body.equals(b.body);
    }

    /** Adds or refreshes one entry, drops expired ones (and ones from the future) and keeps the MAX newest. */
    static List<Entry> add(List<Entry> list, Entry entry, long now) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : list) if (!same(e, entry)) out.add(e);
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

    /**
     * Like MUTED, but each value is a piece of text found anywhere in the title or the body: an advert that counts days
     * ("6 days left", "5 days left") has another title every day. A separate key, so an older version still reads MUTED.
     */
    static final String MUTED_TEXTS = "unknown-muted-texts";

    /** Texts are compared without case, and a line break counts as a space. */
    private static String plain(String text) {
        return text.replaceAll("[\\s\u00a0\u202f]+", " ").trim().toLowerCase(java.util.Locale.ROOT);
    }

    /** At least four letters: "PLN" or "50" would hide every notification of the app. */
    static boolean longEnough(String text) {
        return text.replaceAll("[^\\p{L}]", "").length() >= 4;
    }

    static boolean contains(Entry entry, String text) {
        String piece = plain(text);
        return !piece.isEmpty() && plain(entry.title + "\n" + entry.body).contains(piece);
    }

    static boolean isMutedText(String texts, Entry entry) {
        for (Muted m : mutedList(texts)) if (m.source.equals(entry.source) && contains(entry, m.title)) return true;
        return false;
    }

    static boolean isMutedText(Context context, Entry entry) {
        return isMutedText(MerchantStore.prefs(context).getString(MUTED_TEXTS, ""), entry);
    }

    /** First proposal for the text: the title, or its longest part without a number when it has one. */
    static String suggestedText(String title) {
        if (!title.matches("(?s).*\\d.*")) return title.trim();
        String best = "";
        for (String part : title.split("\\S*\\d\\S*")) if (part.trim().length() > best.length()) best = part.trim();
        return longEnough(best) ? best : "";
    }

    /** Waiting notifications of this app with this text. */
    static int waiting(Context context, String source, String text) {
        int count = 0;
        for (Entry e : list(context)) if (e.source.equals(source) && contains(e, text)) count++;
        return count;
    }

    /** "Always ignore" every notification of this app with this text; the waiting ones leave the list. [old]: the choice it replaces, or null. */
    static synchronized void muteText(Context context, String source, String text, Muted old) {
        android.content.SharedPreferences prefs = MerchantStore.prefs(context);
        String titles = prefs.getString(MUTED, ""), texts = prefs.getString(MUTED_TEXTS, "");
        if (old != null && old.text) texts = removeMuted(texts, old.source, old.title);
        else if (old != null) titles = removeMuted(titles, old.source, old.title);
        List<Entry> keep = new ArrayList<>();
        for (Entry e : list(context)) if (!e.source.equals(source) || !contains(e, text)) keep.add(e);
        prefs.edit().putString(MUTED, titles).putString(MUTED_TEXTS, addMuted(texts, source, text.trim())).putString(KEY, encode(keep)).apply();
    }

    /** One "Always ignore" choice: the app and the title as the user saw it, or (text) a piece of text the user typed. */
    static final class Muted {
        final String source, title;
        boolean text;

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
        List<Muted> out = mutedList(MerchantStore.prefs(context).getString(MUTED, ""));
        for (Muted m : mutedList(MerchantStore.prefs(context).getString(MUTED_TEXTS, ""))) {
            m.text = true;
            out.add(m);
        }
        return out;
    }

    /** Undoes "Always ignore": new notifications with this title or text are kept again (the ones ignored before are gone). */
    static synchronized void unmute(Context context, Muted muted) {
        String key = muted.text ? MUTED_TEXTS : MUTED;
        String left = removeMuted(MerchantStore.prefs(context).getString(key, ""), muted.source, muted.title);
        MerchantStore.prefs(context).edit().putString(key, left).apply();
    }

    static synchronized boolean record(Context context, Entry entry) {
        if (entry == null || isMuted(MerchantStore.prefs(context).getString(MUTED, ""), entry.source, entry.title)) return false;
        if (isMutedText(context, entry)) return false;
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

    /** Why the profile of its app does not read the kept notification (English, as in the receipts); "" when unknown. */
    static String why(Context context, Entry e) {
        String text = AlertProfileListener.prefs(context).getString("profile/" + e.source, "");
        if (text.isEmpty()) return "";
        try {
            AlertProfile profile = new AlertProfile(text);
            return readAll(profile, e).isEmpty() ? profile.skipped : "";
        } catch (Exception malformed) {
            return "";
        }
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

    /**
     * Key under which a recognized kept notification enters the expense list. It is Android's key, as for a notification
     * read at once: when the same one is checked or posted again after a rule was learnt, it is that entry and not a second
     * payment. Entries kept by versions up to 1.0.8-dev.6 have no key.
     */
    static String notificationKey(Entry e) {
        return e.key.isEmpty() ? "unknown|" + e.id : e.key;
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

    /** "Skip older…": drops these; [restore] puts them back, next to any that came meanwhile. */
    static synchronized void removeAll(Context context, List<Entry> gone) {
        List<Entry> left = list(context);
        for (Entry e : gone) left = without(left, e.id);
        MerchantStore.prefs(context).edit().putString(KEY, encode(left)).apply();
    }

    static synchronized void restore(Context context, List<Entry> back) {
        List<Entry> all = list(context);
        for (Entry e : back) if (find(context, e.id) == null) all.add(e);
        MerchantStore.prefs(context).edit().putString(KEY, encode(fresh(all, System.currentTimeMillis()))).apply();
    }

    static synchronized void remove(Context context, String id) {
        MerchantStore.prefs(context).edit().putString(KEY, encode(without(list(context), id))).apply();
    }
}
