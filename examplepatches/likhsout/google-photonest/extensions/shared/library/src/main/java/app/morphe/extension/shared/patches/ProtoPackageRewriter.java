package app.morphe.extension.shared.patches;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Replaces package names inside a serialized protobuf message and rewrites the length prefix of every
 * enclosing field, so the replacement may be longer or shorter than the original name.
 * Pure Java (no Android classes) so it can be unit tested on the JVM.
 */
final class ProtoPackageRewriter {
    private static final int MAX_DEPTH = 24;

    private ProtoPackageRewriter() {}

    /** @return the rewritten message, the same array when nothing matched, or null when {@code in} is not a well-formed message. */
    static byte[] rewrite(byte[] in, String[] from, String to) {
        if (in == null || from == null || to == null) return null;
        return rewriteMessage(in, from, to, 0);
    }

    private static byte[] rewriteMessage(byte[] in, String[] from, String to, int depth) {
        if (depth > MAX_DEPTH) return null;
        ByteArrayOutputStream out = new ByteArrayOutputStream(in.length + 32);
        boolean changed = false;
        int i = 0, n = in.length;
        long[] v = new long[1];
        while (i < n) {
            int tagStart = i;
            i = readVarint(in, i, v);
            if (i < 0) return null;
            long tag = v[0];
            int wire = (int) (tag & 7);
            if ((tag >>> 3) == 0) return null;
            if (wire == 0) {
                i = readVarint(in, i, v);
                if (i < 0) return null;
                out.write(in, tagStart, i - tagStart);
            } else if (wire == 1 || wire == 5) {
                int len = wire == 1 ? 8 : 4;
                if (i + len > n) return null;
                i += len;
                out.write(in, tagStart, i - tagStart);
            } else if (wire == 2) {
                int afterTag = i;
                i = readVarint(in, i, v);
                if (i < 0 || v[0] < 0 || v[0] > n - i) return null;
                int len = (int) v[0];
                byte[] payload = new byte[len];
                System.arraycopy(in, i, payload, 0, len);
                i += len;
                byte[] np = rewritePayload(payload, from, to, depth);
                if (np == payload) {
                    out.write(in, tagStart, i - tagStart);
                } else {
                    changed = true;
                    out.write(in, tagStart, afterTag - tagStart);
                    writeVarint(out, np.length);
                    out.write(np, 0, np.length);
                }
            } else {
                return null; // groups (3/4) and reserved wire types never appear in these files
            }
        }
        return changed ? out.toByteArray() : in;
    }

    private static byte[] rewritePayload(byte[] payload, String[] from, String to, int depth) {
        String s = new String(payload, StandardCharsets.ISO_8859_1);
        boolean has = false;
        for (String f : from) if (f != null && !f.isEmpty() && s.contains(f)) { has = true; break; }
        if (!has) return payload;
        if (!isPrintableAscii(payload)) {
            byte[] nested = rewriteMessage(payload, from, to, depth + 1);
            if (nested != null) return nested;
        }
        String r = replacePackages(s, from, to);
        return r.equals(s) ? payload : r.getBytes(StandardCharsets.ISO_8859_1);
    }

    /**
     * Replaces every occurrence of a {@code from} name with {@code to}, in one pass. An occurrence that is
     * already part of {@code to} (for example "a.b.photos" inside "a.b.photos.clone") is left alone, so
     * running this again on its own output changes nothing.
     */
    static String replacePackages(String s, String[] from, String to) {
        StringBuilder sb = new StringBuilder(s.length() + 16);
        int i = 0, n = s.length();
        outer:
        while (i < n) {
            for (String f : from) {
                if (f == null || f.isEmpty() || !s.startsWith(f, i)) continue;
                // Already the target name at this spot? Then copy it through untouched.
                for (int k = to.indexOf(f); k >= 0; k = to.indexOf(f, k + 1)) {
                    int start = i - k;
                    if (start >= 0 && s.startsWith(to, start)) {
                        int end = start + to.length();
                        sb.append(s, i, end);
                        i = end;
                        continue outer;
                    }
                }
                sb.append(to);
                i += f.length();
                continue outer;
            }
            sb.append(s.charAt(i++));
        }
        return sb.toString();
    }

    private static boolean isPrintableAscii(byte[] b) {
        for (byte x : b) if (x < 0x20 || x > 0x7e) return false;
        return true;
    }

    /** @return index after the varint, or -1 when it is truncated or longer than 10 bytes. */
    private static int readVarint(byte[] in, int i, long[] out) {
        long r = 0;
        for (int shift = 0; shift < 70; shift += 7) {
            if (i >= in.length) return -1;
            byte b = in[i++];
            r |= (long) (b & 0x7f) << shift;
            if ((b & 0x80) == 0) { out[0] = r; return i; }
        }
        return -1;
    }

    private static void writeVarint(ByteArrayOutputStream out, long value) {
        while ((value & ~0x7fL) != 0) { out.write((int) ((value & 0x7f) | 0x80)); value >>>= 7; }
        out.write((int) value);
    }
}
