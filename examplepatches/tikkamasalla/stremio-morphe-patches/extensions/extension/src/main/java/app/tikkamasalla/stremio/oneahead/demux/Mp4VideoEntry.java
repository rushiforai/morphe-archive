package app.tikkamasalla.stremio.oneahead.demux;

import java.util.Arrays;

/** Reads an MP4 stsd video entry into a {@link TrackInfo}. Pure Java, PC-testable. */
final class Mp4VideoEntry {
    private Mp4VideoEntry() {
    }

    /** b is the stsd body: 8 bytes of version and count, then the sample entry. */
    static void parse(byte[] b, TrackInfo t) {
        if (b == null || b.length < 8 + 36) {
            return;
        }
        int e = 8;
        long entrySize = Ebml.uint(b, e, 4);
        if (entrySize < 86 || e + entrySize > b.length + 8) {
            // Entry may run past the caller's slice when moov was truncated; clamp.
            entrySize = Math.min(entrySize, b.length - e);
            if (entrySize < 36) {
                return;
            }
        }
        t.codecId = new String(b, e + 4, 4, java.nio.charset.StandardCharsets.ISO_8859_1);
        // Visual sample entry width/height at e+32/e+34 (uint16), when present.
        if (b.length >= e + 36) {
            t.videoWidth = (int) Ebml.uint(b, e + 32, 2);
            t.videoHeight = (int) Ebml.uint(b, e + 34, 2);
        }
        int children = e + 86;
        int end = (int) Math.min(b.length, e + entrySize);
        switch (t.codecId) {
            case "avc1":
            case "avc3":
                t.mime = "video/avc";
                int avcC = find(b, children, end, "avcC");
                if (avcC >= 0) {
                    int avcEnd = boxEnd(b, avcC);
                    t.codecPrivate = Arrays.copyOfRange(b, avcC, Math.min(avcEnd, end));
                    VideoConfig.AvcC c = VideoConfig.parseAvcC(t.codecPrivate);
                    t.nalLengthSize = c == null ? 0 : c.nalLengthSize;
                }
                break;
            case "hev1":
            case "hevc":
            case "hvc1":
                t.mime = "video/hevc";
                int hvcC = find(b, children, end, "hvcC");
                if (hvcC >= 0) {
                    int hvcEnd = boxEnd(b, hvcC);
                    t.codecPrivate = Arrays.copyOfRange(b, hvcC, Math.min(hvcEnd, end));
                    VideoConfig.HvcC c = VideoConfig.parseHvcC(t.codecPrivate);
                    t.nalLengthSize = c == null ? 0 : c.nalLengthSize;
                }
                break;
            case "vp09":
                t.mime = "video/vp9";
                break;
            case "av01":
                t.mime = "video/av01";
                break;
            default:
                break;
        }
    }

    /** Position after the header of the named child box, or -1. */
    static int find(byte[] b, int from, int to, String type) {
        byte[] name = type.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
        for (int p = from; p + 8 <= to; ) {
            long size = Ebml.uint(b, p, 4);
            if (size < 8 || p + size > to) {
                return -1;
            }
            if (b[p + 4] == name[0] && b[p + 5] == name[1] && b[p + 6] == name[2] && b[p + 7] == name[3]) {
                return p + 8;
            }
            p += (int) size;
        }
        return -1;
    }

    static int boxEnd(byte[] b, int body) {
        return body - 8 + (int) Ebml.uint(b, body - 8, 4);
    }
}
