// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/audio/SoundCloudBookmarks.java
// Java / Android API 26+ / 100% local multi-timestamp Track Bookmarks vault for DJ mixes & podcasts

package app.zaxor.extension.soundcloud.audio;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudBookmarks {

    public static final int MAX_BOOKMARKS = 64;
    private static final int MAX_LABEL_LEN = 48;
    private static final int MAX_TITLE_LEN = 72;
    private static final Object LOCK = new Object();
    private static long nextIdSeq = 1L;

    public static final class Bookmark {
        public final long id;
        public final String urn;
        public final String title;
        public final long positionMs;
        public final String label;

        public Bookmark(long id, String urn, String title, long positionMs, String label) {
            this.id = id;
            this.urn = urn;
            this.title = title;
            this.positionMs = positionMs;
            this.label = label;
        }
    }

    private SoundCloudBookmarks() {
    }

    public static String sanitizeText(String raw, int maxLen) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (Character.isISOControl(c) || Character.getType(c) == Character.FORMAT) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static String formatMs(long ms) {
        if (ms < 0L) return "00:00";
        long totalSec = ms / 1000L;
        long h = totalSec / 3600L;
        long m = (totalSec % 3600L) / 60L;
        long s = totalSec % 60L;
        if (h > 0L) return String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s);
        return String.format(Locale.ROOT, "%02d:%02d", m, s);
    }

    public static Bookmark add(String urn, String rawTitle, long positionMs, String rawLabel) {
        String cleanUrn = sanitizeText(urn, 128);
        if (cleanUrn.isEmpty() || positionMs < 0L) return null;
        String title = sanitizeText(rawTitle, MAX_TITLE_LEN);
        if (title.isEmpty()) title = cleanUrn;
        String label = sanitizeText(rawLabel, MAX_LABEL_LEN);
        if (label.isEmpty()) label = "Mark @ " + formatMs(positionMs);

        synchronized (LOCK) {
            List<Bookmark> items = loadLocked();
            long id = Math.max(System.currentTimeMillis(), nextIdSeq);
            nextIdSeq = id + 1L;
            Bookmark b = new Bookmark(id, cleanUrn, title, positionMs, label);
            items.add(0, b);
            while (items.size() > MAX_BOOKMARKS) {
                items.remove(items.size() - 1);
            }
            saveLocked(items);
            return b;
        }
    }

    public static List<Bookmark> listAll() {
        synchronized (LOCK) {
            return loadLocked();
        }
    }

    public static List<Bookmark> listForTrack(String urn) {
        List<Bookmark> out = new ArrayList<>();
        if (urn == null || urn.trim().isEmpty()) return out;
        String target = urn.trim();
        synchronized (LOCK) {
            for (Bookmark b : loadLocked()) {
                if (target.equals(b.urn)) out.add(b);
            }
        }
        return out;
    }

    public static int count() {
        synchronized (LOCK) {
            return loadLocked().size();
        }
    }

    public static boolean remove(long id) {
        synchronized (LOCK) {
            List<Bookmark> items = loadLocked();
            boolean removed = false;
            for (int i = items.size() - 1; i >= 0; i--) {
                if (items.get(i).id == id) {
                    items.remove(i);
                    removed = true;
                }
            }
            if (removed) saveLocked(items);
            return removed;
        }
    }

    public static void clearTrack(String urn) {
        if (urn == null || urn.trim().isEmpty()) return;
        String target = urn.trim();
        synchronized (LOCK) {
            List<Bookmark> items = loadLocked();
            boolean changed = false;
            for (int i = items.size() - 1; i >= 0; i--) {
                if (target.equals(items.get(i).urn)) {
                    items.remove(i);
                    changed = true;
                }
            }
            if (changed) saveLocked(items);
        }
    }

    public static void clearAll() {
        synchronized (LOCK) {
            SoundCloudSettings.putString(SoundCloudSettings.KEY_TRACK_BOOKMARKS_STORE, "[]");
        }
    }

    private static List<Bookmark> loadLocked() {
        List<Bookmark> out = new ArrayList<>();
        String raw = SoundCloudSettings.getString(SoundCloudSettings.KEY_TRACK_BOOKMARKS_STORE, "[]");
        if (raw == null || raw.isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            int limit = Math.min(arr.length(), MAX_BOOKMARKS);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String urn = sanitizeText(o.optString("u", ""), 128);
                long pos = o.optLong("p", -1L);
                if (urn.isEmpty() || pos < 0L) continue;
                long id = o.optLong("i", i + 1L);
                String title = sanitizeText(o.optString("t", urn), MAX_TITLE_LEN);
                String label = sanitizeText(o.optString("l", ""), MAX_LABEL_LEN);
                if (label.isEmpty()) label = "Mark @ " + formatMs(pos);
                out.add(new Bookmark(id, urn, title.isEmpty() ? urn : title, pos, label));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static void saveLocked(List<Bookmark> items) {
        JSONArray arr = new JSONArray();
        int limit = Math.min(items.size(), MAX_BOOKMARKS);
        for (int i = 0; i < limit; i++) {
            Bookmark b = items.get(i);
            try {
                JSONObject o = new JSONObject();
                o.put("i", b.id);
                o.put("u", b.urn);
                o.put("t", b.title);
                o.put("p", b.positionMs);
                o.put("l", b.label);
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        SoundCloudSettings.putString(SoundCloudSettings.KEY_TRACK_BOOKMARKS_STORE, arr.toString());
    }

    public static void resetForTesting() {
        synchronized (LOCK) {
            nextIdSeq = 1L;
            SoundCloudSettings.putString(SoundCloudSettings.KEY_TRACK_BOOKMARKS_STORE, "[]");
        }
    }
}
