// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderVaultStore.java
// Java / Android API 26+ / Offline Match Notes Vault, Icebreaker Templates & Daily Swipe Focus Guard (Zero telemetry)

package app.zaxor.extension.tinder;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class TinderVaultStore {

    private static final String PREFS = "zaxor_tinder_vault";
    private static final String KEY_NOTES = "match_notes_v1";
    private static final String KEY_OPENERS = "custom_openers_v1";
    private static final String KEY_SWIPE_CAP = "daily_swipe_cap";
    private static final String KEY_SWIPE_SNOOZE_DAY = "swipe_snooze_day";
    private static final String KEY_SWIPE_SNOOZE_EXTRA = "swipe_snooze_extra";
    private static final String KEY_LAST_GUARD_MILESTONE_DAY = "guard_milestone_day";
    private static final String KEY_LAST_GUARD_MILESTONE = "guard_milestone_pct";

    public static final int MAX_NOTES = 100;
    public static final int MAX_OPENERS = 40;
    public static final int MAX_NAME_LEN = 48;
    public static final int MAX_TAG_LEN = 24;
    public static final int MAX_NOTE_LEN = 320;
    public static final int MAX_OPENER_LEN = 240;
    public static final int DEFAULT_DAILY_SWIPE_CAP = 80;
    public static final int MIN_DAILY_SWIPE_CAP = 20;
    public static final int MAX_DAILY_SWIPE_CAP = 400;
    public static final int SNOOZE_STEP = 25;

    private static final java.util.concurrent.atomic.AtomicLong NOTE_SEQ =
            new java.util.concurrent.atomic.AtomicLong(1L);
    private static volatile SharedPreferences prefs;

    public static final class MatchNote {
        public final String id;
        public final String name;
        public final String tag;
        public final String body;
        public final long updatedAtMs;

        public MatchNote(String id, String name, String tag, String body, long updatedAtMs) {
            this.id = id;
            this.name = name;
            this.tag = tag;
            this.body = body;
            this.updatedAtMs = updatedAtMs;
        }
    }

    private TinderVaultStore() {
    }

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        prefs = (app != null ? app : context).getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static void initForTests(SharedPreferences testPrefs) {
        prefs = testPrefs;
    }

    static String sanitizeText(String raw, int maxLen) {
        return sanitizeText(raw, maxLen, true);
    }

    static String sanitizeText(String raw, int maxLen, boolean allowNewlines) {
        if (raw == null || maxLen <= 0) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen));
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (Character.getType(c) == Character.FORMAT) continue;
            if (allowNewlines && c == '\n') {
                sb.append(c);
                continue;
            }
            if (Character.isISOControl(c)) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    static String sanitizeNoteId(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), 48));
        for (int i = 0; i < raw.length() && sb.length() < 48; i++) {
            char c = raw.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '_' || c == '-') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // ---- Match & Profile Notes Vault ----

    public static synchronized List<MatchNote> getNotes() {
        List<MatchNote> out = new ArrayList<>();
        SharedPreferences p = prefs;
        if (p == null) return out;
        String raw = p.getString(KEY_NOTES, "");
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_NOTES; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String id = sanitizeNoteId(o.optString("id", ""));
                String name = sanitizeText(o.optString("name", ""), MAX_NAME_LEN, false);
                String tag = sanitizeText(o.optString("tag", ""), MAX_TAG_LEN, false);
                String body = sanitizeText(o.optString("body", ""), MAX_NOTE_LEN, true);
                long ts = o.optLong("ts", 0L);
                if (!id.isEmpty() && !name.isEmpty()) {
                    out.add(new MatchNote(id, name, tag, body, ts));
                }
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static synchronized boolean addNote(String rawName, String rawTag, String rawBody) {
        SharedPreferences p = prefs;
        if (p == null) return false;
        String name = sanitizeText(rawName, MAX_NAME_LEN, false);
        String tag = sanitizeText(rawTag, MAX_TAG_LEN, false);
        String body = sanitizeText(rawBody, MAX_NOTE_LEN, true);
        if (name.isEmpty()) return false;
        List<MatchNote> notes = getNotes();
        long now = System.currentTimeMillis();
        String id = "n_" + now + "_" + NOTE_SEQ.getAndIncrement();
        notes.add(0, new MatchNote(id, name, tag.isEmpty() ? "Match" : tag, body, now));
        while (notes.size() > MAX_NOTES) {
            notes.remove(notes.size() - 1);
        }
        return saveNotesLocked(p, notes);
    }

    public static synchronized boolean deleteNote(String id) {
        SharedPreferences p = prefs;
        if (p == null || id == null || id.isEmpty()) return false;
        List<MatchNote> notes = getNotes();
        boolean removed = false;
        for (int i = notes.size() - 1; i >= 0; i--) {
            if (id.equals(notes.get(i).id)) {
                notes.remove(i);
                removed = true;
            }
        }
        return removed && saveNotesLocked(p, notes);
    }

    public static synchronized void clearNotes() {
        SharedPreferences p = prefs;
        if (p != null) p.edit().remove(KEY_NOTES).apply();
    }

    private static boolean saveNotesLocked(SharedPreferences p, List<MatchNote> notes) {
        try {
            JSONArray arr = new JSONArray();
            for (MatchNote n : notes) {
                JSONObject o = new JSONObject();
                o.put("id", n.id);
                o.put("name", n.name);
                o.put("tag", n.tag);
                o.put("body", n.body);
                o.put("ts", n.updatedAtMs);
                arr.put(o);
            }
            p.edit().putString(KEY_NOTES, arr.toString()).apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ---- Icebreaker & Quick-Reply Templates ----

    public static List<String> getBuiltInOpeners(boolean vi) {
        if (vi) {
            return Arrays.asList(
                    "Nếu cuối tuần này được chọn giữa cà phê yên tĩnh hay đi ăn đêm vỉa hè, bạn chọn team nào?",
                    "Bài hát nào gần đây bạn nghe lặp lại nhiều nhất mà không chán?",
                    "Gợi ý giúp mình 1 quán ngon ở khu bạn mà chỉ dân bản địa mới biết đi!",
                    "Thang điểm 1–10 cho độ liều khi thử món mới lạ của bạn là mấy điểm?",
                    "Nếu mai được nghỉ đột xuất 3 ngày không lo deadline, bạn xách balo đi đâu liền?"
            );
        }
        return Arrays.asList(
                "Quick debate: quiet specialty coffee shop or late-night street food?",
                "What's the one song you've had on repeat all week?",
                "Give me your top hidden-gem food spot that locals swear by!",
                "Two truths and a lie — I'll guess which one is fake.",
                "You get a surprise 3-day weekend tomorrow: beach, mountains, or city hop?"
        );
    }

    public static synchronized List<String> getCustomOpeners() {
        List<String> out = new ArrayList<>();
        SharedPreferences p = prefs;
        if (p == null) return out;
        String raw = p.getString(KEY_OPENERS, "");
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_OPENERS; i++) {
                String s = sanitizeText(arr.optString(i, ""), MAX_OPENER_LEN);
                if (!s.isEmpty()) out.add(s);
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static synchronized boolean addCustomOpener(String rawText) {
        SharedPreferences p = prefs;
        if (p == null) return false;
        String clean = sanitizeText(rawText, MAX_OPENER_LEN);
        if (clean.isEmpty()) return false;
        List<String> list = getCustomOpeners();
        if (list.contains(clean)) return true;
        list.add(0, clean);
        while (list.size() > MAX_OPENERS) {
            list.remove(list.size() - 1);
        }
        return saveOpenersLocked(p, list);
    }

    public static synchronized boolean removeCustomOpener(int index) {
        SharedPreferences p = prefs;
        if (p == null) return false;
        List<String> list = getCustomOpeners();
        if (index < 0 || index >= list.size()) return false;
        list.remove(index);
        return saveOpenersLocked(p, list);
    }

    private static boolean saveOpenersLocked(SharedPreferences p, List<String> list) {
        JSONArray arr = new JSONArray();
        for (String s : list) arr.put(s);
        p.edit().putString(KEY_OPENERS, arr.toString()).apply();
        return true;
    }

    // ---- Daily Swipe Focus Guard ----

    private static String todayKey() {
        return new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
    }

    public static int getDailySwipeCap() {
        SharedPreferences p = prefs;
        int cap = p != null ? p.getInt(KEY_SWIPE_CAP, DEFAULT_DAILY_SWIPE_CAP) : DEFAULT_DAILY_SWIPE_CAP;
        return Math.max(MIN_DAILY_SWIPE_CAP, Math.min(MAX_DAILY_SWIPE_CAP, cap));
    }

    public static void setDailySwipeCap(int cap) {
        int clamped = Math.max(MIN_DAILY_SWIPE_CAP, Math.min(MAX_DAILY_SWIPE_CAP, cap));
        SharedPreferences p = prefs;
        if (p != null) {
            int prev = getDailySwipeCap();
            SharedPreferences.Editor ed = p.edit().putInt(KEY_SWIPE_CAP, clamped);
            if (clamped > prev) {
                ed.putInt(KEY_LAST_GUARD_MILESTONE, 0);
            }
            ed.apply();
        }
    }

    public static synchronized int getEffectiveDailySwipeLimit() {
        int base = getDailySwipeCap();
        SharedPreferences p = prefs;
        if (p == null) return base;
        String today = todayKey();
        if (!today.equals(p.getString(KEY_SWIPE_SNOOZE_DAY, ""))) {
            return base;
        }
        int extra = Math.max(0, Math.min(200, p.getInt(KEY_SWIPE_SNOOZE_EXTRA, 0)));
        return base + extra;
    }

    public static synchronized int snoozeDailySwipeLimit() {
        SharedPreferences p = prefs;
        if (p == null) return getDailySwipeCap();
        String today = todayKey();
        int curExtra = today.equals(p.getString(KEY_SWIPE_SNOOZE_DAY, ""))
                ? Math.max(0, p.getInt(KEY_SWIPE_SNOOZE_EXTRA, 0))
                : 0;
        int nextExtra = Math.min(200, curExtra + SNOOZE_STEP);
        p.edit()
                .putString(KEY_SWIPE_SNOOZE_DAY, today)
                .putInt(KEY_SWIPE_SNOOZE_EXTRA, nextExtra)
                // Re-arm milestones so reaching the newly extended cap fires cleanly.
                .putInt(KEY_LAST_GUARD_MILESTONE, 0)
                .apply();
        return getDailySwipeCap() + nextExtra;
    }

    /**
     * Evaluates whether a daily swipe budget milestone (80% warning or 100% cap) was newly crossed.
     * Returns 0 (none), 80 (nearing cap), or 100 (cap reached).
     */
    public static synchronized int evaluateSwipeGuardMilestone(int todaySwipes) {
        if (!TinderSettings.isFeatureActive(TinderPatchFeature.DAILY_SWIPE_GUARD)) return 0;
        int limit = getEffectiveDailySwipeLimit();
        if (limit <= 0 || todaySwipes <= 0) return 0;
        int pct = (todaySwipes * 100) / limit;
        int milestone = pct >= 100 ? 100 : (pct >= 80 ? 80 : 0);
        if (milestone == 0) return 0;
        SharedPreferences p = prefs;
        if (p == null) return milestone;
        String today = todayKey();
        int prev = today.equals(p.getString(KEY_LAST_GUARD_MILESTONE_DAY, ""))
                ? p.getInt(KEY_LAST_GUARD_MILESTONE, 0)
                : 0;
        if (milestone > prev) {
            p.edit()
                    .putString(KEY_LAST_GUARD_MILESTONE_DAY, today)
                    .putInt(KEY_LAST_GUARD_MILESTONE, milestone)
                    .apply();
            return milestone;
        }
        return 0;
    }
}
