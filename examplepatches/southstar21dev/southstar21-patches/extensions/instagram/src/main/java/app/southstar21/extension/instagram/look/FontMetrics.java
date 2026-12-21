package app.southstar21.extension.instagram.look;

import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Gives a font Instagram's line height. Instagram's screens are sized for its own font's ascent and
 * descent; a font with a shorter line (Newsreader) packs lines into each other and one with a
 * taller line (DM Sans) pushes rows apart. A copy of the font file with Instagram's ascent and
 * descent in its hhea and OS/2 tables is written once next to the file and used from then on;
 * the glyphs and widths stay the font's own.
 */
final class FontMetrics {
    private static final String TAG = "southstar21/Look";
    /** Instagram's text font (IGUI) ascent and descent, per em. */
    private static final float ASCENT = 0.952f;
    private static final float DESCENT = 0.241f;
    private static final String SUFFIX = ".lh1";
    private static final int MAX_BYTES = 20 * 1024 * 1024;

    private FontMetrics() {
    }

    /** The copy of [file] with Instagram's line height, made if needed; [file] itself if it can't be. */
    static File lined(File file) {
        File out = copyOf(file);
        try {
            if (out.isFile() && out.lastModified() >= file.lastModified() && out.length() == file.length()) return out;
            long size = file.length();
            if (size < 12 || size > MAX_BYTES) return file;
            byte[] data = new byte[(int) size];
            try (InputStream in = new FileInputStream(file)) {
                int read = 0;
                while (read < data.length) {
                    int n = in.read(data, read, data.length - read);
                    if (n <= 0) return file;
                    read += n;
                }
            }
            if (!patch(data)) return file;
            File tmp = new File(out.getPath() + ".tmp");
            try (OutputStream o = new FileOutputStream(tmp)) {
                o.write(data);
            }
            if (!tmp.renameTo(out)) {
                tmp.delete();
                return file;
            }
            return out;
        } catch (Throwable t) {
            Log.w(TAG, "Fonts: line height left as it is: " + t);
            return file;
        }
    }

    /** The name the copy of [file] has; deleted together with it. */
    static File copyOf(File file) {
        return new File(file.getPath() + SUFFIX);
    }

    /** Writes the line metrics into an sfnt font. False for a collection or anything unexpected. */
    private static boolean patch(byte[] d) {
        int version = u32(d, 0);
        if (version != 0x00010000 && version != 0x4F54544F && version != 0x74727565) return false;
        int tables = u16(d, 4);
        int head = -1;
        int hhea = -1;
        int os2 = -1;
        int os2Length = 0;
        for (int i = 0; i < tables; i++) {
            int r = 12 + i * 16;
            if (r + 16 > d.length) return false;
            int tag = u32(d, r);
            int offset = u32(d, r + 8);
            int length = u32(d, r + 12);
            if (offset < 0 || length < 0 || offset + length > d.length) return false;
            if (tag == 0x68656164) head = offset;
            else if (tag == 0x68686561) hhea = offset;
            else if (tag == 0x4F532F32) {
                os2 = offset;
                os2Length = length;
            }
        }
        if (head < 0 || hhea < 0) return false;
        int upm = u16(d, head + 18);
        if (upm < 16) return false;
        int ascent = Math.round(ASCENT * upm);
        int descent = Math.round(DESCENT * upm);
        put16(d, hhea + 4, ascent);
        put16(d, hhea + 6, -descent);
        put16(d, hhea + 8, 0);
        if (os2 >= 0 && os2Length >= 74) {
            put16(d, os2 + 68, ascent);
            put16(d, os2 + 70, -descent);
            put16(d, os2 + 72, 0);
        }
        return true;
    }

    private static int u16(byte[] d, int o) {
        return ((d[o] & 0xFF) << 8) | (d[o + 1] & 0xFF);
    }

    private static int u32(byte[] d, int o) {
        return ((d[o] & 0xFF) << 24) | ((d[o + 1] & 0xFF) << 16) | ((d[o + 2] & 0xFF) << 8) | (d[o + 3] & 0xFF);
    }

    private static void put16(byte[] d, int o, int v) {
        d[o] = (byte) (v >> 8);
        d[o + 1] = (byte) v;
    }
}
