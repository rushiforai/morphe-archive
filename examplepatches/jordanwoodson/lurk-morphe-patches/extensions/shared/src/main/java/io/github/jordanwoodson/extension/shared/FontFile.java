package io.github.jordanwoodson.extension.shared;

import android.content.Context;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;

/**
 * The font file picked for a setting: a copy in the app's own files, so it stays when the picked one is moved or
 * deleted. A font without the letter A (emojis, icons) is kept under another name: it is only for symbols, since the
 * digits such a font often has are drawn as blanks or boxes.
 */
public final class FontFile {
    public static final int MAX_BYTES = 16 * 1024 * 1024;
    public static final String TEXT = "text";
    public static final String SYMBOLS = "symbols";
    private static final int CMAP = 0x636d6170;

    private FontFile() {
    }

    /** Copies {@code input} as the font of the setting {@code key}; false when it isn't a font or is too large. */
    public static boolean save(Context context, String key, InputStream input) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[65536];
        for (int n; (n = input.read(buffer)) != -1; ) {
            if (bytes.size() + n > MAX_BYTES) return false;
            bytes.write(buffer, 0, n);
        }
        byte[] font = bytes.toByteArray();
        String kind = kind(font);
        if (kind == null) return false;
        File target = file(context, key, kind);
        File folder = target.getParentFile();
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("no folder");
        File part = new File(folder, target.getName() + ".part");
        try (FileOutputStream output = new FileOutputStream(part)) {
            output.write(font);
        }
        delete(context, key);
        if (!part.renameTo(target)) throw new IOException("not renamed");
        return true;
    }

    /** {@link #TEXT} or {@link #SYMBOLS} for the font kept for {@code key}, or null when there is none. */
    public static String kept(Context context, String key) {
        for (String kind : new String[]{TEXT, SYMBOLS}) {
            if (file(context, key, kind).isFile()) return kind;
        }
        return null;
    }

    /** The font kept for {@code key}, or null. */
    public static byte[] read(Context context, String key) {
        String kind = kept(context, key);
        if (kind == null) return null;
        File file = file(context, key, kind);
        try (FileInputStream input = new FileInputStream(file)) {
            byte[] font = new byte[(int) file.length()];
            for (int at = 0, n; at < font.length; at += n) {
                if ((n = input.read(font, at, font.length - at)) <= 0) return null;
            }
            return font;
        } catch (IOException e) {
            Logger.w("font file: " + e.getClass().getSimpleName());
            return null;
        }
    }

    public static void delete(Context context, String key) {
        for (String kind : new String[]{TEXT, SYMBOLS}) file(context, key, kind).delete();
    }

    private static File file(Context context, String key, String kind) {
        return new File(new File(context.getFilesDir(), "lurk"), key + "." + kind);
    }

    /** What a font is for, by its bytes, or null when they aren't a TTF, OTF, WOFF or WOFF2 font. */
    static String kind(byte[] font) {
        try {
            ByteBuffer data = ByteBuffer.wrap(font);
            int magic = data.getInt(0);
            // Web fonts are compressed, so their characters can't be looked up here. They are nearly always text.
            if (magic == 0x774f4646 || magic == 0x774f4632) return TEXT;
            if (magic != 0x00010000 && magic != 0x4f54544f && magic != 0x74727565) return null;
            int tables = u16(data, 4);
            for (int i = 0; i < tables; i++) {
                int record = 12 + 16 * i;
                if (data.getInt(record) == CMAP) return hasLetter(data, data.getInt(record + 8)) ? TEXT : SYMBOLS;
            }
        } catch (IndexOutOfBoundsException e) {
            // Cut off, or not a font after all.
        }
        return null;
    }

    /** Whether one of the character maps at {@code cmap} has a glyph for A. */
    private static boolean hasLetter(ByteBuffer data, int cmap) {
        int maps = u16(data, cmap + 2);
        for (int i = 0; i < maps; i++) {
            if (maps(data, cmap + data.getInt(cmap + 4 + 8 * i + 4), 'A')) return true;
        }
        return false;
    }

    private static boolean maps(ByteBuffer data, int map, int letter) {
        switch (u16(data, map)) {
            case 0:
                return data.get(map + 6 + letter) != 0;
            case 4:
                int size = u16(data, map + 6);
                for (int at = 0; at < size; at += 2) {
                    if (u16(data, map + 14 + at) < letter) continue;
                    int start = u16(data, map + 16 + size + at);
                    if (start > letter) return false;
                    int delta = u16(data, map + 16 + 2 * size + at), range = map + 16 + 3 * size + at;
                    int offset = u16(data, range);
                    int glyph = offset == 0 ? letter : u16(data, range + offset + 2 * (letter - start));
                    return glyph != 0 && (glyph + delta & 0xffff) != 0;
                }
                return false;
            case 6:
                int index = letter - u16(data, map + 6);
                return index >= 0 && index < u16(data, map + 8) && u16(data, map + 10 + 2 * index) != 0;
            case 12:
                int groups = data.getInt(map + 12);
                for (int i = 0; i < groups; i++) {
                    int group = map + 16 + 12 * i;
                    if (data.getInt(group) <= letter && data.getInt(group + 4) >= letter) return true;
                }
                return false;
            default:
                return false;
        }
    }

    private static int u16(ByteBuffer data, int at) {
        return data.getShort(at) & 0xffff;
    }
}
