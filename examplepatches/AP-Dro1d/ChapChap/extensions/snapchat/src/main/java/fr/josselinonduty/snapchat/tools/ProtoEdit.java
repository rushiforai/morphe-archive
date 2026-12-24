package fr.josselinonduty.snapchat.tools;

import java.io.ByteArrayOutputStream;

/**
 * Minimal protobuf wire editor for the hollowify "Unlimited snap view time" port.
 * Mirrors hollowify's ProtoEditor sequence on Snapchat 14.33.1.0 SNAP content bytes:
 * follow path 11 -> 5 -> 2 (mediaAttributes); if field 6 is already present do nothing,
 * otherwise remove field 8 and add an empty field 6 (unlimited view time attribute).
 */
public final class ProtoEdit {
    private ProtoEdit() {}

    private static final int[] MEDIA_PATH = {11, 5, 2};

    /** Returns the edited content bytes, or null when nothing should change. */
    public static byte[] unlimitedSnapView(byte[] content) {
        if (content == null || content.length == 0) return null;
        return editAt(content, 0);
    }

    /**
     * Replaces the CHAT text inside a LocalMessageContent mContent proto (field 2 { field 1: text })
     * while preserving every other top-level field untouched.
     */
    public static byte[] replaceChatText(byte[] content, String text) {
        if (content == null || content.length == 0 || text == null) return null;
        try {
            byte[] utf8 = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            ByteArrayOutputStream inner = new ByteArrayOutputStream(utf8.length + 8);
            inner.write(0x0A);
            writeVarint(inner, utf8.length);
            inner.write(utf8, 0, utf8.length);
            byte[] sub = inner.toByteArray();
            ByteArrayOutputStream outer = new ByteArrayOutputStream(content.length + sub.length + 8);
            int pos = 0;
            boolean replaced = false;
            while (pos < content.length) {
                int start = pos;
                long tag = 0;
                int shift = 0;
                int b;
                do {
                    if (pos >= content.length) return null;
                    b = content[pos++] & 0xff;
                    tag |= (long) (b & 0x7f) << shift;
                    shift += 7;
                } while ((b & 0x80) != 0);
                int field = (int) (tag >>> 3);
                int wire = (int) (tag & 7);
                int tagEnd = pos;
                int[] slice = valueSlice(content, pos, wire);
                if (slice == null) return null;
                int end = slice[1];
                if (field == 2 && wire == 2) {
                    outer.write(content, start, tagEnd - start);
                    writeVarint(outer, sub.length);
                    outer.write(sub, 0, sub.length);
                    replaced = true;
                } else {
                    outer.write(content, start, end - start);
                }
                pos = end;
            }
            if (replaced) return outer.toByteArray();
            // Bare body fallback: field 1 only.
            return sub;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * Local "Convert Message Edit": extracts the SNAP payload (top-level field 11, wire 2) and
     * rebuilds it as the EXTERNAL_MEDIA content container field 3 { field 3: <snap payload> }.
     * Returns null if field 11 is missing or malformed.
     */
    public static byte[] convertSnapToExternal(byte[] content) {
        if (content == null || content.length == 0) return null;
        try {
            byte[] payload = fieldBytes(content, 11);
            if (payload == null || payload.length == 0) return null;
            ByteArrayOutputStream inner = new ByteArrayOutputStream(payload.length + 10);
            inner.write(0x1A);
            writeVarint(inner, payload.length);
            inner.write(payload, 0, payload.length);
            byte[] innerBytes = inner.toByteArray();
            ByteArrayOutputStream outer = new ByteArrayOutputStream(innerBytes.length + 10);
            outer.write(0x1A);
            writeVarint(outer, innerBytes.length);
            outer.write(innerBytes, 0, innerBytes.length);
            return outer.toByteArray();
        } catch (Throwable t) {
            return null;
        }
    }

    /** Returns the raw payload bytes of the first top-level length-delimited field with the given number. */
    public static byte[] fieldBytes(byte[] msg, int wantedField) {
        if (msg == null) return null;
        int pos = 0;
        while (pos < msg.length) {
            long tag = 0;
            int shift = 0;
            int b;
            do {
                if (pos >= msg.length) return null;
                b = msg[pos++] & 0xff;
                tag |= (long) (b & 0x7f) << shift;
                shift += 7;
            } while ((b & 0x80) != 0);
            int field = (int) (tag >>> 3);
            int wire = (int) (tag & 7);
            int[] slice = valueSlice(msg, pos, wire);
            if (slice == null) return null;
            if (field == wantedField && wire == 2) {
                byte[] out = new byte[slice[1] - slice[0]];
                System.arraycopy(msg, slice[0], out, 0, out.length);
                return out;
            }
            pos = slice[1];
        }
        return null;
    }

    private static byte[] editAt(byte[] msg, int depth) {
        if (depth == MEDIA_PATH.length) return editTarget(msg);
        ByteArrayOutputStream out = new ByteArrayOutputStream(msg.length + 16);
        int pos = 0;
        boolean edited = false;
        while (pos < msg.length) {
            int start = pos;
            long tag = 0;
            int shift = 0;
            int b;
            do {
                if (pos >= msg.length) return null;
                b = msg[pos++] & 0xff;
                tag |= (long) (b & 0x7f) << shift;
                shift += 7;
            } while ((b & 0x80) != 0);
            int field = (int) (tag >>> 3);
            int wire = (int) (tag & 7);
            int tagEnd = pos;
            int[] slice = valueSlice(msg, tagEnd, wire);
            if (slice == null) return null;
            int payloadStart = slice[0];
            int end = slice[1];
            if (field == MEDIA_PATH[depth] && wire == 2) {
                byte[] payload = new byte[end - payloadStart];
                System.arraycopy(msg, payloadStart, payload, 0, payload.length);
                byte[] replaced = editAt(payload, depth + 1);
                if (replaced == null) return null;
                // Keep the original tag bytes, re-encode the length and write the new payload.
                out.write(msg, start, tagEnd - start);
                writeVarint(out, replaced.length);
                out.write(replaced, 0, replaced.length);
                edited = true;
            } else {
                out.write(msg, start, end - start);
            }
            pos = end;
        }
        return edited ? out.toByteArray() : null;
    }

    private static byte[] editTarget(byte[] mediaAttributes) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(mediaAttributes.length + 2);
        int pos = 0;
        boolean hasSix = false;
        while (pos < mediaAttributes.length) {
            int start = pos;
            long tag = 0;
            int shift = 0;
            int b;
            do {
                if (pos >= mediaAttributes.length) return null;
                b = mediaAttributes[pos++] & 0xff;
                tag |= (long) (b & 0x7f) << shift;
                shift += 7;
            } while ((b & 0x80) != 0);
            int field = (int) (tag >>> 3);
            int wire = (int) (tag & 7);
            int[] slice = valueSlice(mediaAttributes, pos, wire);
            if (slice == null) return null;
            int end = slice[1];
            if (field == 6) hasSix = true;
            if (field != 8) out.write(mediaAttributes, start, end - start);
            pos = end;
        }
        if (hasSix) return null;
        // field 6, wire type 2, length 0
        out.write(0x32);
        out.write(0x00);
        return out.toByteArray();
    }

    /**
     * Parses the value that starts at {@code pos} (just after the tag).
     * Returns {payloadStart, valueEnd}, or null on malformed input.
     */
    private static int[] valueSlice(byte[] msg, int pos, int wire) {
        switch (wire) {
            case 0: {
                int p = pos;
                while (p < msg.length) {
                    int b = msg[p++] & 0xff;
                    if ((b & 0x80) == 0) return new int[]{pos, p};
                }
                return null;
            }
            case 1:
                return pos + 8 <= msg.length ? new int[]{pos, pos + 8} : null;
            case 2: {
                long len = 0;
                int shift = 0;
                int p = pos;
                while (p < msg.length) {
                    int b = msg[p++] & 0xff;
                    len |= (long) (b & 0x7f) << shift;
                    if ((b & 0x80) == 0) break;
                    shift += 7;
                    if (shift > 63) return null;
                }
                if (len < 0 || len > msg.length) return null;
                long end = p + len;
                return end <= msg.length ? new int[]{p, (int) end} : null;
            }
            case 5:
                return pos + 4 <= msg.length ? new int[]{pos, pos + 4} : null;
            default:
                return null;
        }
    }

    private static void writeVarint(ByteArrayOutputStream out, long v) {
        while ((v & ~0x7fL) != 0) {
            out.write((int) ((v & 0x7f) | 0x80));
            v >>>= 7;
        }
        out.write((int) (v & 0x7f));
    }
}
