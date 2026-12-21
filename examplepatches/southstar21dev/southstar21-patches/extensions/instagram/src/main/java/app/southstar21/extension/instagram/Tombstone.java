package app.southstar21.extension.instagram;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;

/**
 * The few parts of a native crash's tombstone that a report needs: the signal, the abort message
 * and the crashing thread's backtrace. Android 12 and newer hand an app its own tombstones through
 * ApplicationExitInfo, in protobuf (AOSP's tombstone.proto). Read with a small reader of its own:
 * no protobuf library is in the extension. Fields not listed here are skipped.
 */
final class Tombstone {
    /** Read no more than this of a tombstone: the memory maps and logs after the backtrace can be large. */
    static final int MAX_BYTES = 4 * 1024 * 1024;

    /** "SIGSEGV", or null when the tombstone didn't say. */
    String signal;
    /** "SEGV_MAPERR", or null. */
    String code;
    /** What the code said as it aborted, or null. May hold anything. */
    String abortMessage;
    /** The crashing thread's name, or null. */
    String thread;
    /** The crashing thread's frames, innermost first. */
    final List<Frame> frames = new ArrayList<>();

    /** One frame: the function (a Java method for interpreted code), its offset, and the file it's in. */
    static final class Frame {
        final String function, file;
        final long offset, relPc;

        Frame(String function, long offset, String file, long relPc) {
            this.function = function;
            this.offset = offset;
            this.file = file;
            this.relPc = relPc;
        }

        /** "ViewProfilePicturePatch.hdProfilePicInfo+10 (base.vdex)", or "libart.so +0x2acab4" with no name. */
        @Override
        public String toString() {
            String where = file == null ? "" : file.substring(file.lastIndexOf('/') + 1);
            if (function == null || function.isEmpty()) return where + " +0x" + Long.toHexString(relPc);
            return function + (offset > 0 ? "+" + offset : "") + (where.isEmpty() ? "" : " (" + where + ")");
        }
    }

    /** Reads a tombstone from {@code in}, plain or gzipped. Null when it isn't one. Never throws. */
    static Tombstone read(InputStream in) {
        if (in == null) return null;
        try {
            byte[] bytes = readAll(in, MAX_BYTES);
            if (bytes.length > 2 && (bytes[0] & 0xFF) == 0x1F && (bytes[1] & 0xFF) == 0x8B) {
                bytes = readAll(new GZIPInputStream(new java.io.ByteArrayInputStream(bytes)), MAX_BYTES);
            }
            return parse(bytes);
        } catch (Throwable t) {
            return null;
        } finally {
            try {
                in.close();
            } catch (IOException ignored) {
                // Read already.
            }
        }
    }

    /** The tombstone in {@code bytes}, or null when they aren't one. Never throws. */
    static Tombstone parse(byte[] bytes) {
        try {
            return parseOrThrow(bytes);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static Tombstone parseOrThrow(byte[] bytes) {
        Reader r = new Reader(bytes, 0, bytes.length);
        Tombstone t = new Tombstone();
        long tid = -1;
        // The threads come before or after the tid; keep them all, pick once both are read.
        List<long[]> threadAt = new ArrayList<>();
        while (r.more()) {
            int key = (int) r.varint();
            int field = key >>> 3, wire = key & 7;
            if (field == 6 && wire == 0) {
                tid = r.varint();
            } else if (field == 10 && wire == 2) {
                Reader signal = r.sub();
                while (signal.more()) {
                    int k = (int) signal.varint();
                    if ((k >>> 3) == 2 && (k & 7) == 2) t.signal = signal.string();
                    else if ((k >>> 3) == 4 && (k & 7) == 2) t.code = signal.string();
                    else signal.skip(k & 7);
                }
            } else if (field == 14 && wire == 2) {
                t.abortMessage = r.string();
            } else if (field == 16 && wire == 2) {
                // A map entry: key 1 (the thread id), value 2 (the thread).
                Reader entry = r.sub();
                long id = -1;
                int start = -1, end = -1;
                while (entry.more()) {
                    int k = (int) entry.varint();
                    if ((k >>> 3) == 1 && (k & 7) == 0) {
                        id = entry.varint();
                    } else if ((k >>> 3) == 2 && (k & 7) == 2) {
                        int length = (int) entry.varint();
                        start = entry.at;
                        end = start + length;
                        entry.at = end;
                    } else {
                        entry.skip(k & 7);
                    }
                }
                if (start >= 0 && end <= bytes.length) threadAt.add(new long[]{id, start, end});
            } else {
                r.skip(wire);
            }
        }
        long[] crashed = null;
        for (long[] th : threadAt) {
            if (th[0] == tid) crashed = th;
        }
        if (crashed == null && threadAt.size() == 1) crashed = threadAt.get(0);
        if (crashed != null) readThread(new Reader(bytes, (int) crashed[1], (int) crashed[2]), t);
        return t.signal == null && t.frames.isEmpty() ? null : t;
    }

    private static void readThread(Reader r, Tombstone t) {
        while (r.more()) {
            int k = (int) r.varint();
            int field = k >>> 3, wire = k & 7;
            if (field == 2 && wire == 2) {
                t.thread = r.string();
            } else if (field == 4 && wire == 2) {
                Reader frame = r.sub();
                String function = null, file = null;
                long offset = 0, relPc = 0;
                while (frame.more()) {
                    int fk = (int) frame.varint();
                    int ff = fk >>> 3, fw = fk & 7;
                    if (ff == 1 && fw == 0) relPc = frame.varint();
                    else if (ff == 4 && fw == 2) function = frame.string();
                    else if (ff == 5 && fw == 0) offset = frame.varint();
                    else if (ff == 6 && fw == 2) file = frame.string();
                    else frame.skip(fw);
                }
                t.frames.add(new Frame(function, offset, file, relPc));
            } else {
                r.skip(wire);
            }
        }
    }

    private static byte[] readAll(InputStream in, int max) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[16 * 1024];
        int n;
        while (out.size() < max && (n = in.read(buf, 0, Math.min(buf.length, max - out.size()))) > 0) {
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    /** Protobuf's wire format, over a slice of the bytes. Throws on bytes that aren't it. */
    private static final class Reader {
        final byte[] b;
        int at;
        final int end;

        Reader(byte[] b, int from, int end) {
            this.b = b;
            this.at = from;
            this.end = end;
        }

        boolean more() {
            return at < end;
        }

        long varint() {
            long v = 0;
            for (int shift = 0; shift < 64; shift += 7) {
                if (at >= end) throw new IllegalStateException("varint past the end");
                int x = b[at++] & 0xFF;
                v |= (long) (x & 0x7F) << shift;
                if ((x & 0x80) == 0) return v;
            }
            throw new IllegalStateException("varint too long");
        }

        Reader sub() {
            int length = (int) varint();
            if (length < 0 || at + length > end) throw new IllegalStateException("length past the end");
            Reader r = new Reader(b, at, at + length);
            at += length;
            return r;
        }

        String string() {
            Reader s = sub();
            return new String(b, s.at, s.end - s.at, StandardCharsets.UTF_8);
        }

        void skip(int wire) {
            switch (wire) {
                case 0:
                    varint();
                    break;
                case 1:
                    at += 8;
                    break;
                case 2:
                    sub();
                    break;
                case 5:
                    at += 4;
                    break;
                default:
                    throw new IllegalStateException("wire type " + wire);
            }
            if (at > end) throw new IllegalStateException("field past the end");
        }
    }
}
