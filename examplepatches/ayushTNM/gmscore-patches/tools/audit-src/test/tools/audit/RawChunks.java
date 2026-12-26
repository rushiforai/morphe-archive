package tools.audit;

import java.util.ArrayList;
import java.util.List;

/**
 * Test-only byte-level navigation of compiled XML and table chunks, for one-invariant corruptions on copies.
 * Independent of the checker's decoders.
 */
final class RawChunks {
    private RawChunks() {
    }

    static int u16(byte[] b, int at) {
        return (b[at] & 0xFF) | (b[at + 1] & 0xFF) << 8;
    }

    static int u32(byte[] b, int at) {
        return (b[at] & 0xFF) | (b[at + 1] & 0xFF) << 8 | (b[at + 2] & 0xFF) << 16 | (b[at + 3] & 0xFF) << 24;
    }

    static void put16(byte[] b, int at, int v) {
        b[at] = (byte) v;
        b[at + 1] = (byte) (v >>> 8);
    }

    static void put32(byte[] b, int at, int v) {
        b[at] = (byte) v;
        b[at + 1] = (byte) (v >>> 8);
        b[at + 2] = (byte) (v >>> 16);
        b[at + 3] = (byte) (v >>> 24);
    }

    /** Offsets of the top-level chunks after the 8-byte XML header: pool, resource map, nodes. */
    static List<Integer> xmlChunks(byte[] b) {
        List<Integer> chunks = new ArrayList<>();
        for (int at = 8; at < b.length; at += u32(b, at + 4)) chunks.add(at);
        return chunks;
    }

    static int firstXmlChunk(byte[] b, int type) {
        for (int at : xmlChunks(b)) if (u16(b, at) == type) return at;
        throw new IllegalStateException("no chunk " + type);
    }

    /** The strings of the XML document's pool (ResStringPool at offset 8), decoded here for test navigation only. */
    static List<String> xmlPoolStrings(byte[] b) {
        int pool = 8;
        int count = u32(b, pool + 8);
        boolean utf8 = (u32(b, pool + 16) & 0x100) != 0;
        int start = pool + u32(b, pool + 20);
        List<String> strings = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            int p = start + u32(b, pool + 28 + 4 * i);
            if (utf8) {
                p += (b[p] & 0x80) != 0 ? 2 : 1;
                int length = b[p] & 0xFF;
                if ((length & 0x80) != 0) length = (length & 0x7F) << 8 | (b[++p] & 0xFF);
                p++;
                strings.add(new String(b, p, length, java.nio.charset.StandardCharsets.UTF_8));
            } else {
                int length = u16(b, p);
                p += 2;
                if ((length & 0x8000) != 0) {
                    length = (length & 0x7FFF) << 16 | u16(b, p);
                    p += 2;
                }
                strings.add(new String(b, p, length * 2, java.nio.charset.StandardCharsets.UTF_16LE));
            }
        }
        return strings;
    }

    /**
     * The XML document with one more pool slot appended to the offsets, pointing at the bytes of string
     * {@code copyOf}: string count, strings start, pool and document sizes grow by 4 (pools without styles).
     */
    static byte[] xmlPoolExtraSlot(byte[] b, int copyOf) {
        int pool = 8;
        int count = u32(b, pool + 8);
        if (u32(b, pool + 12) != 0) throw new IllegalStateException("pool has styles");
        int at = pool + 28 + 4 * count;
        byte[] out = new byte[b.length + 4];
        System.arraycopy(b, 0, out, 0, at);
        System.arraycopy(b, at, out, at + 4, b.length - at);
        put32(out, at, u32(b, pool + 28 + 4 * copyOf));
        put32(out, 4, b.length + 4);
        put32(out, pool + 4, u32(b, pool + 4) + 4);
        put32(out, pool + 8, count + 1);
        put32(out, pool + 20, u32(b, pool + 20) + 4);
        return out;
    }

    /** The offset of the package chunk and its sub-chunk offsets after the key pool. */
    static int tablePackage(byte[] b) {
        int at = 12;
        at += u32(b, at + 4); // value pool
        if (u16(b, at) != 0x0200) throw new IllegalStateException("no package after the value pool");
        return at;
    }

    static List<Integer> packageChunks(byte[] b) {
        int p = tablePackage(b);
        int keys = p + u32(b, p + 276);
        int at = keys + u32(b, keys + 4);
        List<Integer> chunks = new ArrayList<>();
        int end = p + u32(b, p + 4);
        for (; at < end; at += u32(b, at + 4)) chunks.add(at);
        return chunks;
    }
}
