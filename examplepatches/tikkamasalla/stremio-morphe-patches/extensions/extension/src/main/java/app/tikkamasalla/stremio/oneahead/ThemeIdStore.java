package app.tikkamasalla.stremio.oneahead;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cross-process share of the resolved theme ids: the player process resolves
 * {malId, episode within that MAL entry} per exact episode and the :oneahead
 * worker process reads it back (its IntroSkipBridge cache is always empty).
 * One small JSON file (theme-ids.json) in the themes directory, keyed by
 * metaId:season:episode. Writes go to a temp file renamed over the target,
 * so a reader never sees half a file; a missing or damaged file reads as
 * empty. At most 400 keys are kept (the oldest inserted falls out first).
 * Keys are video-id shaped ([A-Za-z0-9:._-]), so no escaping is needed.
 * Pure Java, no Android. Never throws.
 */
public final class ThemeIdStore {
    /** At most this many episodes kept; older entries fall out first. */
    public static final int MAX_KEYS = 400;
    static final String FILE_NAME = "theme-ids.json";
    static final String TMP_NAME = "theme-ids.json.tmp";
    /** A file bigger than this is not worth parsing (400 short keys are ~12 KB). */
    static final long MAX_BYTES = 262144L;

    private final File dir;

    public ThemeIdStore(File dir) { this.dir = dir; }

    /** Storage key for one exact episode (matches the Stremio video id shape). */
    public static String key(String metaId, int season, int episode) {
        String m = metaId == null ? "" : metaId.trim();
        return m + ":" + season + ":" + episode;
    }

    /** Remembers {malId, themeEpisode} for the key. */
    public synchronized void put(String k, int malId, int themeEpisode) {
        try {
            if (dir == null || !validKey(k) || malId <= 0) return;
            LinkedHashMap<String, int[]> all = read();
            all.remove(k);
            all.put(k, new int[]{malId, themeEpisode});
            while (all.size() > MAX_KEYS) all.remove(all.keySet().iterator().next());
            StringBuilder sb = new StringBuilder(all.size() * 32 + 2);
            sb.append('{');
            boolean first = true;
            for (Map.Entry<String, int[]> e : all.entrySet()) {
                if (!first) sb.append(',');
                first = false;
                sb.append('"').append(e.getKey()).append("\":[")
                        .append(e.getValue()[0]).append(',').append(e.getValue()[1]).append(']');
            }
            sb.append('}');
            dir.mkdirs();
            File tmp = new File(dir, TMP_NAME), dst = new File(dir, FILE_NAME);
            java.nio.file.Files.write(tmp.toPath(), sb.toString().getBytes("UTF-8"));
            OneAheadStores.move(tmp, dst);
        } catch (Throwable ignored) {
            // The share is optional; playback never depends on it.
        }
    }

    /** The remembered ids, or null when absent, missing or damaged. */
    public synchronized int[] get(String k) {
        try {
            if (dir == null || !validKey(k)) return null;
            int[] hit = read().get(k);
            return hit == null ? null : new int[]{hit[0], hit[1]};
        } catch (Throwable ignored) {
            return null;
        }
    }

    static boolean validKey(String k) {
        if (k == null || k.isEmpty() || k.length() > 64) return false;
        for (int i = 0; i < k.length(); i++) {
            char c = k.charAt(i);
            if (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9') continue;
            if (c == ':' || c == '.' || c == '_' || c == '-') continue;
            return false;
        }
        return true;
    }

    private LinkedHashMap<String, int[]> read() {
        try {
            File f = new File(dir, FILE_NAME);
            if (!f.isFile() || f.length() > MAX_BYTES) return new LinkedHashMap<String, int[]>();
            String s = new String(java.nio.file.Files.readAllBytes(f.toPath()), "UTF-8");
            int n = s.length(), i = skip(s, 0);
            if (i >= n || s.charAt(i++) != '{') return new LinkedHashMap<String, int[]>();
            LinkedHashMap<String, int[]> out = new LinkedHashMap<String, int[]>();
            while (true) {
                i = skip(s, i);
                if (i < n && s.charAt(i) == '}') return out;
                if (i >= n || s.charAt(i++) != '"') return new LinkedHashMap<String, int[]>();
                int ks = i;
                while (i < n && s.charAt(i) != '"') i++;
                if (i >= n) return new LinkedHashMap<String, int[]>();
                String k = s.substring(ks, i++);
                i = skip(s, i);
                if (i >= n || s.charAt(i++) != ':') return new LinkedHashMap<String, int[]>();
                i = skip(s, i);
                if (i >= n || s.charAt(i++) != '[') return new LinkedHashMap<String, int[]>();
                int[] a = num(s, skip(s, i));
                if (a == null) return new LinkedHashMap<String, int[]>();
                i = skip(s, a[1]);
                if (i >= n || s.charAt(i++) != ',') return new LinkedHashMap<String, int[]>();
                int[] b = num(s, skip(s, i));
                if (b == null) return new LinkedHashMap<String, int[]>();
                i = skip(s, b[1]);
                if (i >= n || s.charAt(i++) != ']') return new LinkedHashMap<String, int[]>();
                if (!validKey(k) || a[0] <= 0) return new LinkedHashMap<String, int[]>();
                out.put(k, new int[]{a[0], b[0]});
                i = skip(s, i);
                if (i >= n) return new LinkedHashMap<String, int[]>();
                if (s.charAt(i) == ',') { i++; continue; }
                if (s.charAt(i) == '}') return out;
                return new LinkedHashMap<String, int[]>();
            }
        } catch (Throwable ignored) {
            return new LinkedHashMap<String, int[]>();
        }
    }

    private static int skip(String s, int i) {
        while (i < s.length()) {
            char c = s.charAt(i);
            if (c != ' ' && c != '\t' && c != '\n' && c != '\r') break;
            i++;
        }
        return i;
    }

    /** Parses an int at s[i]: {value, nextIndex} or null. */
    private static int[] num(String s, int i) {
        int n = s.length(), j = i;
        if (j < n && s.charAt(j) == '-') j++;
        int k = j;
        while (k < n && s.charAt(k) >= '0' && s.charAt(k) <= '9') k++;
        if (k == j || k - i > 11) return null;
        try {
            return new int[]{Integer.parseInt(s.substring(i, k)), k};
        } catch (RuntimeException bad) {
            return null;
        }
    }
}
