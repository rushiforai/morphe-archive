package io.github.jordanwoodson.extension.shared;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

/**
 * The font file picked for a setting: a copy in the app's own files, so it stays when the picked one is moved or
 * deleted. A font without the letter A (emojis, icons) is kept under another name: it is only for symbols, since the
 * digits such a font often has are drawn as blanks or boxes.
 */
public final class FontFile {
    /** For a web page, which gets the font through a script. */
    public static final int MAX_BYTES = 16 * 1024 * 1024;
    /** For the app itself. Emoji fonts of pictures are large. */
    public static final int MAX_APP_BYTES = 64 * 1024 * 1024;
    public static final String TEXT = "text";
    public static final String SYMBOLS = "symbols";
    private static final int CMAP = 0x636d6170;

    private FontFile() {
    }

    /**
     * Copies {@code input} as the font of the setting {@code key}; false when it isn't a font that setting can use, or is
     * too large. Only a web page can use a WOFF font, and only a font with letters can be the app's.
     */
    public static boolean save(Context context, String key, InputStream input) throws IOException {
        boolean web = !AppFont.TEXT.equals(key) && !AppFont.EMOJI.equals(key);
        int most = web ? MAX_BYTES : MAX_APP_BYTES;
        File folder = file(context, key, TEXT).getParentFile();
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("no folder");
        File part = new File(folder, key + ".part");
        try {
            int size = 0;
            try (FileOutputStream output = new FileOutputStream(part)) {
                byte[] buffer = new byte[65536];
                for (int n; (n = input.read(buffer)) != -1; ) {
                    if ((size += n) > most) return false;
                    output.write(buffer, 0, n);
                }
            }
            String kind = size == 0 ? null : kind(open(part), web);
            if (kind == null || AppFont.TEXT.equals(key) && !kind.equals(TEXT)) return false;
            delete(context, key);
            if (!part.renameTo(file(context, key, kind))) throw new IOException("not renamed");
            return true;
        } finally {
            part.delete();
        }
    }

    /** What to say when a file can't be used for the setting {@code key}, in English. */
    public static String wanted(String key) {
        if (AppFont.TEXT.equals(key)) return Strings.later("Couldn't use that file. Pick a TTF or OTF font with letters, of up to 64 MB.");
        if (AppFont.EMOJI.equals(key)) return Strings.later("Couldn't use that file. Pick a TTF or OTF font of up to 64 MB.");
        return Strings.later("Couldn't use that file. Pick a TTF, OTF or WOFF font of up to 16 MB.");
    }

    private static ByteBuffer open(File file) throws IOException {
        try (FileInputStream input = new FileInputStream(file)) {
            return input.getChannel().map(FileChannel.MapMode.READ_ONLY, 0, file.length());
        }
    }

    /** The file kept for {@code key}, or null. */
    static File path(Context context, String key) {
        String kind = kept(context, key);
        return kind == null ? null : file(context, key, kind);
    }

    /** Whether there is a font for {@code key} and a web page can get it. */
    public static boolean fitsPage(Context context, String key) {
        File font = path(context, key);
        return font != null && font.length() <= MAX_BYTES;
    }

    /** The lowest and highest weight of a variable font, or null for a font without a weight axis. */
    static int[] weights(File font) throws IOException {
        try {
            ByteBuffer data = open(font);
            int fvar = table(data, 0x66766172);
            if (fvar < 0) return null;
            int axes = fvar + u16(data, fvar + 4), count = u16(data, fvar + 8), size = u16(data, fvar + 10);
            for (int i = 0; i < count; i++) {
                int axis = axes + i * size;
                // Tag, then the lowest, default and highest value as 16.16 numbers.
                if (data.getInt(axis) == 0x77676874) return new int[]{data.getInt(axis + 4) >> 16, data.getInt(axis + 12) >> 16};
            }
        } catch (IndexOutOfBoundsException e) {
            // Cut off: used as it is.
        }
        return null;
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

    /** What a font is for, by its bytes, or null when they aren't a TTF or OTF font (or, for a page, a WOFF one). */
    private static String kind(ByteBuffer data, boolean web) {
        try {
            int magic = data.getInt(0);
            // Web fonts are compressed, so their characters can't be looked up here. They are nearly always text.
            if (magic == 0x774f4646 || magic == 0x774f4632) return web ? TEXT : null;
            if (magic != 0x00010000 && magic != 0x4f54544f && magic != 0x74727565) return null;
            int cmap = table(data, CMAP);
            if (cmap >= 0) return hasLetter(data, cmap) ? TEXT : SYMBOLS;
        } catch (IndexOutOfBoundsException e) {
            // Cut off, or not a font after all.
        }
        return null;
    }

    /** Where the table {@code tag} of a TTF or OTF font starts, or -1. */
    private static int table(ByteBuffer data, int tag) {
        int tables = u16(data, 4);
        for (int i = 0; i < tables; i++) {
            int record = 12 + 16 * i;
            if (data.getInt(record) == tag) return data.getInt(record + 8);
        }
        return -1;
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
