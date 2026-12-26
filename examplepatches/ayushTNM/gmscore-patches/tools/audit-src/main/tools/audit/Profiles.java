package tools.audit;

import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * Bounded little-endian decoders of the three baseline profile entries, written from the formats of pinned
 * Patcher b9720ea {@code profile/BaselineProfile.kt} (read of v010; writers of v010, profm v002 and v015).
 * No Patcher class is called. Every header size, zlib inflated and deflated size, key, delta, hot region and
 * bitmap is bounded; trailing data fails. Inline caches are decoded as that file defines them (dex pc,
 * size, then per entry a DEX index and its class indices, sizes 6 and 7 meaning missing types and
 * megamorphic) and kept as content, so a dropped or added inline cache is a content difference.
 */
final class Profiles {
    static final int HOT = 1;
    static final int STARTUP = 2;
    static final int POST_STARTUP = 4;
    private static final int MAX_METHODS = 0x10000;

    /** One DEX part. {@code typeCount} is -1 where the format does not record it (v010). */
    static final class Part {
        String key;
        long checksum;
        int methodCount;
        int typeCount = -1;
        int[] classes = new int[0];
        int[] classDefs;
        /** Method index → flags (HOT | STARTUP | POST_STARTUP). */
        final TreeMap<Integer, Integer> methods = new TreeMap<>();
        /** Hot method index → its inline caches, as decoded words. */
        final TreeMap<Integer, List<Integer>> inlineCaches = new TreeMap<>();

        boolean sameContent(Part other) {
            return Arrays.equals(classes, other.classes) && methods.equals(other.methods) && inlineCaches.equals(other.inlineCaches);
        }
    }

    private Profiles() {
    }

    // ---- v010 baseline.prof ----

    static List<Part> readV010(byte[] bytes) {
        String c = "profile/format baseline.prof";
        Bounded all = Bounded.of(bytes, c);
        AuditFailure.require(bytes.length >= 17, c, "truncated header");
        requireMagic(bytes, "pro", "010", c);
        int count = all.u8(8);
        long inflated = all.u32(9);
        long deflated = all.u32(13);
        AuditFailure.require(17 + deflated == bytes.length, c, "deflated size " + deflated + " does not end the entry ("
                + bytes.length + " bytes)");
        byte[] body = inflate(bytes, 17, (int) deflated, inflated, c);
        Bounded b = Bounded.of(body, c);
        long at = 0;
        List<Part> parts = new ArrayList<>();
        List<long[]> headers = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int keySize = b.u16(at);
            int classCount = b.u16(at + 2);
            long hotSize = b.u32(at + 4);
            Part p = new Part();
            p.checksum = b.u32(at + 8);
            long methodCount = b.u32(at + 12);
            AuditFailure.require(methodCount <= MAX_METHODS, c, "method count " + methodCount);
            p.methodCount = (int) methodCount;
            p.key = utf8(b.copy(at + 16, keySize), c);
            at += 16 + keySize;
            parts.add(p);
            headers.add(new long[] {classCount, hotSize});
        }
        for (int i = 0; i < count; i++) {
            Part p = parts.get(i);
            long hotEnd = at + headers.get(i)[1];
            b.need(at, headers.get(i)[1]);
            int method = 0;
            boolean first = true;
            while (at < hotEnd) {
                int delta = b.u16(at);
                AuditFailure.require(first || delta > 0, c, p.key + " hot methods not ascending");
                first = false;
                method += delta;
                AuditFailure.require(method < p.methodCount, c, p.key + " hot method " + method + " outside " + p.methodCount);
                int caches = b.u16(at + 2);
                at += 4;
                List<Integer> words = new ArrayList<>();
                for (int k = 0; k < caches; k++) at = inlineCache(b, at, hotEnd, words, c);
                AuditFailure.require(at <= hotEnd, c, p.key + " hot region overrun");
                if (!words.isEmpty()) p.inlineCaches.put(method, words);
                p.methods.put(method, HOT);
            }
            p.classes = ascending(b, at, (int) headers.get(i)[0], c, p.key + " classes");
            at += 2L * headers.get(i)[0];
            int bits = 2 * p.methodCount;
            byte[] bitmap = b.copy(at, (bits + 7) / 8);
            at += bitmap.length;
            for (int m = 0; m < p.methodCount; m++) {
                int flags = 0;
                if (bit(bitmap, m)) flags |= STARTUP;
                if (bit(bitmap, p.methodCount + m)) flags |= POST_STARTUP;
                if (flags != 0) p.methods.merge(m, flags, (x, y) -> x | y);
            }
            for (int k = bits; k < bitmap.length * 8; k++) AuditFailure.require(!bit(bitmap, k), c, p.key + " bitmap padding bits set");
        }
        AuditFailure.require(at == body.length, c, "data after the DEX parts");
        return parts;
    }

    // ---- profm v002 ----

    static List<Part> readMetadata(byte[] bytes) {
        String c = "profile/format baseline.profm";
        Bounded all = Bounded.of(bytes, c);
        AuditFailure.require(bytes.length >= 18, c, "truncated header");
        requireMagic(bytes, "prm", "002", c);
        int count = all.u16(8);
        long inflated = all.u32(10);
        long deflated = all.u32(14);
        AuditFailure.require(18 + deflated == bytes.length, c, "deflated size does not end the entry");
        Bounded b = Bounded.of(inflate(bytes, 18, (int) deflated, inflated, c), c);
        long at = 0;
        List<Part> parts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            AuditFailure.require(b.u16(at) == i, c, "part " + i + " has index " + b.u16(at));
            int keySize = b.u16(at + 2);
            Part p = new Part();
            p.key = utf8(b.copy(at + 4, keySize), c);
            at += 4 + keySize;
            long typeCount = b.u32(at);
            AuditFailure.require(typeCount <= MAX_METHODS, c, "type count " + typeCount);
            p.typeCount = (int) typeCount;
            int defs = b.u16(at + 4);
            at += 6;
            p.classDefs = ascending(b, at, defs, c, p.key + " class defs");
            at += 2L * defs;
            parts.add(p);
        }
        AuditFailure.require(at == b.length(), c, "data after the DEX parts");
        return parts;
    }

    // ---- v015 embedded ART profile ----

    static List<Part> readV015(byte[] bytes) {
        String c = "profile/format art-profile";
        Bounded all = Bounded.of(bytes, c);
        AuditFailure.require(bytes.length >= 12, c, "truncated header");
        requireMagic(bytes, "pro", "015", c);
        long sections = all.u32(8);
        AuditFailure.require(sections >= 1 && sections <= 3, c, sections + " sections");
        long expectedOffset = 12 + sections * 16;
        int lastType = -1;
        byte[][] data = new byte[4][];
        for (int i = 0; i < sections; i++) {
            long info = 12 + i * 16L;
            int type = (int) all.u32(info);
            long offset = all.u32(info + 4);
            long size = all.u32(info + 8);
            long inflated = all.u32(info + 12);
            AuditFailure.require(type == 0 || type == 2 || type == 3, c, "section type " + type);
            AuditFailure.require(type > lastType && (i > 0 || type == 0), c, "sections not 0, 2, 3 in order");
            lastType = type;
            AuditFailure.require(offset == expectedOffset, c, "section " + type + " at " + offset + ", expected " + expectedOffset);
            all.need(offset, size);
            expectedOffset = offset + size;
            if (type == 0) {
                AuditFailure.require(inflated == 0, c, "DEX files section is not stored");
                data[0] = all.copy(offset, size);
            } else {
                data[type] = inflate(bytes, (int) offset, (int) size, inflated, c);
            }
        }
        AuditFailure.require(expectedOffset == bytes.length, c, "data after the sections");
        Bounded d = Bounded.of(data[0], c);
        int count = d.u16(0);
        long at = 2;
        List<Part> parts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Part p = new Part();
            p.checksum = d.u32(at);
            long typeCount = d.u32(at + 4);
            long methodCount = d.u32(at + 8);
            AuditFailure.require(typeCount <= MAX_METHODS && methodCount <= MAX_METHODS, c, "id counts");
            p.typeCount = (int) typeCount;
            p.methodCount = (int) methodCount;
            int keySize = d.u16(at + 12);
            p.key = utf8(d.copy(at + 14, keySize), c);
            at += 14 + keySize;
            parts.add(p);
        }
        AuditFailure.require(at == data[0].length, c, "data after the DEX files section");
        if (data[2] != null) {
            Bounded b = Bounded.of(data[2], c);
            long a = 0;
            int last = -1;
            while (a < data[2].length) {
                int index = b.u16(a);
                AuditFailure.require(index > last && index < count, c, "classes of DEX index " + index);
                last = index;
                int n = b.u16(a + 2);
                AuditFailure.require(n > 0, c, "empty class list");
                parts.get(index).classes = ascending(b, a + 4, n, c, "classes of " + index);
                a += 4 + 2L * n;
            }
        }
        if (data[3] != null) {
            Bounded b = Bounded.of(data[3], c);
            long a = 0;
            int last = -1;
            while (a < data[3].length) {
                int index = b.u16(a);
                AuditFailure.require(index > last && index < count, c, "methods of DEX index " + index);
                last = index;
                long size = b.u32(a + 2);
                Part p = parts.get(index);
                long start = a + 6;
                long end = start + size;
                b.need(start, size);
                int used = b.u16(start);
                AuditFailure.require(used != 0 && (used & ~7) == 0, c, "method flags " + used);
                List<Integer> runs = new ArrayList<>();
                for (int flag : new int[] {STARTUP, POST_STARTUP}) if ((used & flag) != 0) runs.add(flag);
                int bits = runs.size() * p.methodCount;
                byte[] bitmap = b.copy(start + 2, (bits + 7) / 8);
                for (int r = 0; r < runs.size(); r++) {
                    for (int m = 0; m < p.methodCount; m++) {
                        if (bit(bitmap, r * p.methodCount + m)) p.methods.merge(m, runs.get(r), (x, y) -> x | y);
                    }
                }
                for (int k = bits; k < bitmap.length * 8; k++) AuditFailure.require(!bit(bitmap, k), c, "bitmap padding bits set");
                long h = start + 2 + bitmap.length;
                int method = 0;
                boolean first = true;
                while (h < end) {
                    int delta = b.u16(h);
                    AuditFailure.require(first || delta > 0, c, "hot methods not ascending");
                    first = false;
                    method += delta;
                    AuditFailure.require(method < p.methodCount, c, "hot method outside the method count");
                    AuditFailure.require(b.u16(h + 2) == 0, c, "v015 inline caches (the pinned writer writes none)");
                    p.methods.merge(method, HOT, (x, y) -> x | y);
                    h += 4;
                }
                AuditFailure.require(h == end, c, "method data overrun");
                int union = 0;
                for (int f : p.methods.values()) union |= f;
                AuditFailure.require(union == used, c, "used method flags " + used + " but methods carry " + union);
                a = end;
            }
        }
        return parts;
    }

    // ---- helpers ----

    private static long inlineCache(Bounded b, long at, long end, List<Integer> words, String c) {
        words.add(b.u16(at));
        int size = b.u8(at + 2);
        words.add(size);
        at += 3;
        if (size == 6 || size == 7) return at;
        for (int i = 0; i < size; i++) {
            words.add(b.u8(at));
            int classes = b.u8(at + 1);
            at += 2;
            for (int k = 0; k < classes; k++) {
                words.add(b.u16(at));
                at += 2;
            }
            AuditFailure.require(at <= end, c, "inline cache overrun");
        }
        return at;
    }

    private static int[] ascending(Bounded b, long at, int count, String c, String what) {
        int[] values = new int[count];
        int value = 0;
        for (int i = 0; i < count; i++) {
            int delta = b.u16(at + 2L * i);
            AuditFailure.require(i == 0 || delta > 0, c, what + " not ascending");
            value += delta;
            AuditFailure.require(value < MAX_METHODS, c, what + " index " + value);
            values[i] = value;
        }
        return values;
    }

    private static boolean bit(byte[] bitmap, int index) {
        return (bitmap[index / 8] >> (index % 8) & 1) != 0;
    }

    private static void requireMagic(byte[] bytes, String magic, String version, String c) {
        byte[] expected = (magic + "\0" + version + "\0").getBytes(StandardCharsets.US_ASCII);
        AuditFailure.require(Arrays.equals(Arrays.copyOf(bytes, 8), expected), c, "magic/version is not " + magic + " " + version);
    }

    private static String utf8(byte[] raw, String c) {
        try {
            return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(raw)).toString();
        } catch (CharacterCodingException e) {
            throw new AuditFailure(c, "key is not UTF-8");
        }
    }

    /**
     * A zlib stream that inflates to exactly {@code size} bytes, no more and no fewer, finishes, and ends exactly at
     * {@code offset + length}.
     */
    static byte[] inflate(byte[] bytes, int offset, int length, long size, String c) {
        AuditFailure.require(size <= 64L * 1024 * 1024 && size <= length * 1032L + 64, c, "inflated size " + size);
        byte[] out = new byte[(int) size];
        Inflater inflater = new Inflater();
        try {
            inflater.setInput(bytes, offset, length);
            int n = 0;
            while (n < out.length) {
                int k = inflater.inflate(out, n, out.length - n);
                if (k == 0 && (inflater.finished() || inflater.needsInput() || inflater.needsDictionary())) break;
                n += k;
            }
            // The header size must end the stream: any byte the stream still yields is content past the size.
            byte[] probe = new byte[1];
            while (n == out.length && !inflater.finished()) {
                int remaining = inflater.getRemaining();
                int k = inflater.inflate(probe);
                AuditFailure.require(k == 0, c, "inflates past the " + size + " bytes the header says");
                if (inflater.needsInput() || inflater.needsDictionary() || inflater.getRemaining() == remaining) break;
            }
            AuditFailure.require(n == out.length && inflater.finished(), c, "inflates to " + n + ", header says " + size);
            AuditFailure.require(inflater.getRemaining() == 0, c, "data after the zlib stream");
        } catch (DataFormatException e) {
            throw new AuditFailure(c, "corrupt zlib data");
        } finally {
            inflater.end();
        }
        return out;
    }
}
