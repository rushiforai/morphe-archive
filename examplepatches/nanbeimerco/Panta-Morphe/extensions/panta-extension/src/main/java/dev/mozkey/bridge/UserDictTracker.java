package dev.mozkey.bridge;

import android.content.Context;
import android.util.Log;
import dev.mozkey.bridge.meltype.RomajiDetector;
import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Lightweight reader for Gboard's Mozc user dictionary ({@code <dataDir>/.mozc/user_dictionary.db}).
 *
 * Detects when the user's current reading matches a shortcut / suggestion-only (or unconverted)
 * user dictionary entry so {@link SegmentStrip} can automatically reveal Gboard's candidate row.
 */
final class UserDictTracker {
    private static final String TAG = "MozkeyBridge";
    private static final int POS_ABBREVIATION = 2;    // 短縮よみ
    private static final int POS_SUGGESTION_ONLY = 3; // サジェストのみ
    private static final int POS_SUPPRESSION = 44;    // 抑制単語

    private static final class Entry {
        final String key;
        final String value;
        final int pos;
        final String asKana;  // what the letters of [key] become when typed as Japanese, or null

        Entry(String key, String value, int pos) {
            this(key, value, pos, null);
        }

        Entry(String key, String value, int pos, String asKana) {
            this.key = key;
            this.value = value;
            this.pos = pos;
            this.asKana = asKana;
        }
    }

    private static volatile long cachedMtime = Long.MIN_VALUE;
    private static volatile long cachedLen = -1L;
    private static volatile List<Entry> cachedEntries = Collections.emptyList();
    private static volatile int cachedWords = -1;  // WordStore's version in cachedEntries

    private UserDictTracker() {}

    /** What is registered now, for Meltype and for the bar with Gboard's candidates. */
    static void sync(Context ctx) {
        if (ctx != null) loadEntries(ctx);
    }

    static boolean matches(Context ctx, List<String[]> segments) {
        if (ctx == null || segments == null || segments.isEmpty()) return false;
        List<Entry> entries = loadEntries(ctx);
        if (entries.isEmpty()) return false;

        StringBuilder readingBuf = new StringBuilder();
        StringBuilder shownBuf = new StringBuilder();
        for (String[] seg : segments) {
            if (seg.length >= 2) {
                shownBuf.append(seg[0]);
                readingBuf.append(seg[1]);
            }
        }
        String fullReading = readingBuf.toString().toLowerCase(Locale.US);
        if (fullReading.isEmpty()) return false;
        String lastReading = segments.get(segments.size() - 1)[1].toLowerCase(Locale.US);
        String fullShown = shownBuf.toString();

        for (Entry e : entries) {
            if (e.pos == POS_SUPPRESSION || e.key.isEmpty() || e.value.isEmpty()) continue;
            if (fullShown.contains(e.value)) continue;

            boolean isShortcut = (e.pos == POS_ABBREVIATION || e.pos == POS_SUGGESTION_ONLY);
            if (isShortcut) {
                if (e.key.equals(fullReading) || e.key.equals(lastReading)) return true;
                if (fullReading.length() >= 2 && e.key.startsWith(fullReading)) return true;
                if (lastReading.length() >= 2 && e.key.startsWith(lastReading)) return true;
            } else {
                // Non-shortcut entry (e.g. default POS): only raise on exact reading match when
                // live conversion did not already select the registered value.
                if (e.key.equals(fullReading) || e.key.equals(lastReading)) return true;
                // Registered with letters, typed without the English detection: obsidian is
                // おbしぢあん then, and Mozc has the word first for it.
                if (fullReading.equals(e.asKana)) return true;
            }
        }
        return false;
    }

    private static List<Entry> loadEntries(Context ctx) {
        String dataDir = ctx.getApplicationInfo().dataDir;
        if (dataDir == null || dataDir.isEmpty()) return Collections.emptyList();
        File file = new File(new File(dataDir, ".mozc"), "user_dictionary.db");
        long mtime = file.isFile() ? file.lastModified() : 0L;
        long len = file.isFile() ? file.length() : 0L;
        int words = WordStore.version(ctx);
        if (mtime == cachedMtime && len == cachedLen && words == cachedWords) {
            return cachedEntries;
        }
        List<Entry> parsed = new ArrayList<>(parseStorageFile(file, len));
        final int gboards = parsed.size();
        RomajiDetector romaji = new RomajiDetector();
        for (WordStore.Entry e : WordStore.list(ctx)) {
            parsed.add(new Entry(e.reading, e.value, 1,
                WordMaker.spelled(e.reading) ? romaji.convertLenient(e.reading, true) : null));
        }
        cachedWords = words;
        cachedMtime = mtime;
        cachedLen = len;
        cachedEntries = parsed;
        List<String> keys = new ArrayList<>(parsed.size()), spelled = new ArrayList<>();
        for (int i = 0; i < parsed.size(); i++) {
            Entry e = parsed.get(i);
            if (e.pos == POS_SUPPRESSION || e.key.isEmpty()) continue;
            // Letters registered here are a word typed in English, not a shortcut typed in kana.
            (i >= gboards && WordMaker.spelled(e.key) ? spelled : keys).add(e.key);
        }
        MeltypeBridge.updateUserDictKeys(keys, spelled);
        MozkeyBridge.rowWords(rowWords(parsed));
        return parsed;
    }

    /** For {@link MozkeyBridge#rowWords}: the entries {@link #matches} goes by. */
    private static String rowWords(List<Entry> entries) {
        StringBuilder b = new StringBuilder();
        for (Entry e : entries) {
            if (e.pos == POS_SUPPRESSION || (e.key + e.value).matches("(?s).*[\\t\\n].*")) continue;
            boolean isShortcut = e.pos == POS_ABBREVIATION || e.pos == POS_SUGGESTION_ONLY;
            b.append(e.key).append('\t').append(e.value).append('\t').append(isShortcut ? '1' : '0').append('\n');
        }
        return b.toString();
    }

    private static List<Entry> parseStorageFile(File file, long len) {
        if (len <= 0 || len > 8L * 1024L * 1024L) return Collections.emptyList();
        try {
            byte[] data = new byte[(int) len];
            int offset = 0;
            try (FileInputStream in = new FileInputStream(file)) {
                while (offset < data.length) {
                    int n = in.read(data, offset, data.length - offset);
                    if (n <= 0) break;
                    offset += n;
                }
            }
            List<Entry> out = new ArrayList<>();
            parseStorage(data, 0, offset, out);
            return out;
        } catch (Throwable t) {
            Log.w(TAG, "Failed parsing user_dictionary.db", t);
            return Collections.emptyList();
        }
    }

    private static void parseStorage(byte[] buf, int start, int end, List<Entry> out) {
        int[] pos = new int[] {start};
        while (pos[0] < end) {
            long tag = readVarint(buf, pos, end);
            int field = (int) (tag >>> 3);
            int wire = (int) (tag & 7L);
            if (field == 2 && wire == 2) {
                int len = (int) readVarint(buf, pos, end);
                int subEnd = Math.min(end, pos[0] + len);
                parseDictionary(buf, pos[0], subEnd, out);
                pos[0] = subEnd;
            } else {
                skipField(buf, pos, end, wire);
            }
        }
    }

    private static void parseDictionary(byte[] buf, int start, int end, List<Entry> out) {
        int[] pos = new int[] {start};
        while (pos[0] < end) {
            long tag = readVarint(buf, pos, end);
            int field = (int) (tag >>> 3);
            int wire = (int) (tag & 7L);
            if (field == 4 && wire == 2) {
                int len = (int) readVarint(buf, pos, end);
                int subEnd = Math.min(end, pos[0] + len);
                Entry entry = parseEntry(buf, pos[0], subEnd);
                if (entry != null) out.add(entry);
                pos[0] = subEnd;
            } else {
                skipField(buf, pos, end, wire);
            }
        }
    }

    private static Entry parseEntry(byte[] buf, int start, int end) {
        int[] pos = new int[] {start};
        String key = "";
        String value = "";
        int entryPos = 1; // default NOUN
        while (pos[0] < end) {
            long tag = readVarint(buf, pos, end);
            int field = (int) (tag >>> 3);
            int wire = (int) (tag & 7L);
            if (field == 1 && wire == 2) {
                int len = (int) readVarint(buf, pos, end);
                int subEnd = Math.min(end, pos[0] + len);
                key = new String(buf, pos[0], subEnd - pos[0], StandardCharsets.UTF_8)
                    .toLowerCase(Locale.US);
                pos[0] = subEnd;
            } else if (field == 2 && wire == 2) {
                int len = (int) readVarint(buf, pos, end);
                int subEnd = Math.min(end, pos[0] + len);
                value = new String(buf, pos[0], subEnd - pos[0], StandardCharsets.UTF_8);
                pos[0] = subEnd;
            } else if (field == 5 && wire == 0) {
                entryPos = (int) readVarint(buf, pos, end);
            } else {
                skipField(buf, pos, end, wire);
            }
        }
        return (key.isEmpty() || value.isEmpty()) ? null : new Entry(key, value, entryPos);
    }

    private static long readVarint(byte[] buf, int[] pos, int end) {
        long result = 0L;
        int shift = 0;
        while (pos[0] < end && shift < 64) {
            int b = buf[pos[0]++] & 0xFF;
            result |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return result;
            shift += 7;
        }
        return result;
    }

    private static void skipField(byte[] buf, int[] pos, int end, int wire) {
        switch (wire) {
            case 0:
                readVarint(buf, pos, end);
                break;
            case 1:
                pos[0] = Math.min(end, pos[0] + 8);
                break;
            case 2: {
                int len = (int) readVarint(buf, pos, end);
                pos[0] = Math.min(end, pos[0] + Math.max(0, len));
                break;
            }
            case 5:
                pos[0] = Math.min(end, pos[0] + 4);
                break;
            default:
                pos[0] = end;
                break;
        }
    }
}
