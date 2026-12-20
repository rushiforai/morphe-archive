package dev.jason.gboardpatches.extension.webclipboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Record of network sources blocked for wrong pairing codes, retained for {@link #RETENTION_MS}. */
public final class WebClipboardPairingBlockHistory {
    public static final long RETENTION_MS = 24L * 60L * 60L * 1_000L;
    public static final int MAX_ENTRIES = 64;
    private static final int MAX_SOURCE_LENGTH = 64;
    private static final int MAX_SERIALIZED_LENGTH = 16 * 1024;
    private static final int MAX_BLOCK_COUNT = 1_000_000;
    private static final long MAX_CLOCK_SKEW_MS = 5L * 60L * 1_000L;
    private static final Comparator<Entry> NEWEST_FIRST = (a, b) -> {
        int cmp = Long.compare(b.lastBlockedAtMs, a.lastBlockedAtMs);
        return cmp != 0 ? cmp : a.source.compareTo(b.source);
    };

    public static final class Entry {
        public final String source;
        public final int blockCount;
        public final long firstBlockedAtMs;
        public final long lastBlockedAtMs;

        Entry(String source, int blockCount, long firstBlockedAtMs, long lastBlockedAtMs) {
            this.source = source;
            this.blockCount = blockCount;
            this.firstBlockedAtMs = firstBlockedAtMs;
            this.lastBlockedAtMs = lastBlockedAtMs;
        }
    }

    private WebClipboardPairingBlockHistory() {}

    public static List<Entry> parse(String serialized, long nowWallMs) {
        List<Entry> entries = new ArrayList<>();
        if (serialized == null || serialized.isEmpty() || serialized.length() > MAX_SERIALIZED_LENGTH) return entries;
        for (String line : serialized.split("\n")) {
            Entry e = parseLine(line);
            if (e != null && isRetained(e, nowWallMs) && indexOf(entries, e.source) < 0) entries.add(e);
        }
        Collections.sort(entries, NEWEST_FIRST);
        return entries.size() > MAX_ENTRIES ? new ArrayList<>(entries.subList(0, MAX_ENTRIES)) : entries;
    }

    public static String recordBlock(String serialized, String source, long blockedAtWallMs) {
        if (blockedAtWallMs <= 0L) return serialized == null ? "" : serialized;
        List<Entry> entries = parse(serialized, blockedAtWallMs);
        if (!isUsableSource(source)) return serialize(entries);
        int idx = indexOf(entries, source);
        if (idx >= 0) {
            Entry cur = entries.remove(idx);
            entries.add(new Entry(source, Math.min(MAX_BLOCK_COUNT, cur.blockCount + 1),
                    Math.min(cur.firstBlockedAtMs, blockedAtWallMs), Math.max(cur.lastBlockedAtMs, blockedAtWallMs)));
        } else {
            entries.add(new Entry(source, 1, blockedAtWallMs, blockedAtWallMs));
        }
        Collections.sort(entries, NEWEST_FIRST);
        while (entries.size() > MAX_ENTRIES) entries.remove(entries.size() - 1);
        return serialize(entries);
    }

    public static String serialize(List<Entry> entries) {
        if (entries == null) return "";
        StringBuilder b = new StringBuilder();
        for (Entry e : entries) {
            if (e == null || !isUsableSource(e.source)) continue;
            if (b.length() > 0) b.append('\n');
            b.append(e.source).append('\t').append(e.blockCount)
                    .append('\t').append(e.firstBlockedAtMs).append('\t').append(e.lastBlockedAtMs);
        }
        return b.toString();
    }

    private static Entry parseLine(String line) {
        if (line == null || line.isEmpty()) return null;
        String[] f = line.split("\t", -1);
        if (f.length != 4 || !isUsableSource(f[0])) return null;
        try {
            int count = Integer.parseInt(f[1]);
            long first = Long.parseLong(f[2]);
            long last = Long.parseLong(f[3]);
            return count >= 1 && count <= MAX_BLOCK_COUNT && first > 0L && last >= first
                    ? new Entry(f[0], count, first, last) : null;
        } catch (NumberFormatException ignored) { return null; }
    }

    private static boolean isRetained(Entry e, long nowWallMs) {
        long age = nowWallMs - e.lastBlockedAtMs;
        return age < RETENTION_MS && age >= -MAX_CLOCK_SKEW_MS;
    }

    private static int indexOf(List<Entry> entries, String source) {
        for (int i = 0; i < entries.size(); i++) if (entries.get(i).source.equals(source)) return i;
        return -1;
    }

    private static boolean isUsableSource(String s) {
        if (s == null || s.isEmpty() || s.length() > MAX_SOURCE_LENGTH) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || c == '.' || c == ':' || c == '/')) return false;
        }
        return true;
    }
}
