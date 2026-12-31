package io.github.sabopura.violatv.appearance;

import android.content.Context;
import android.graphics.Typeface;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Private copies of the two fonts. Only the worker reads files; drawing never waits for an import. */
public final class FontFiles {
    static final int MAX_BYTES = 64 * 1024 * 1024;
    private static volatile FontFiles textFont, emojiFont;
    private final Typeface face;
    private final String name;

    private FontFiles(Typeface face, String name) {
        this.face = face;
        this.name = name;
    }

    public static Typeface get(boolean emoji) {
        FontFiles font = emoji ? emojiFont : textFont;
        return font == null ? null : font.face;
    }

    public static String name(boolean emoji) {
        FontFiles font = emoji ? emojiFont : textFont;
        return font == null ? null : font.name;
    }

    private static void publish(boolean emoji, FontFiles font) {
        if (emoji) emojiFont = font;
        else textFont = font;
    }

    private static File file(Context context, boolean emoji) throws IOException {
        File dir = context.getNoBackupFilesDir();
        if (dir == null) throw new IOException("no_storage");
        return new File(dir, emoji ? "violatv-emoji.ttf" : "violatv-text.ttf");
    }

    public static synchronized void load(Context context) {
        for (boolean emoji : new boolean[] {false, true}) {
            if (get(emoji) != null) continue;
            try {
                File saved = file(context, emoji);
                if (saved.isFile()) publish(emoji, read(saved, emoji));
            } catch (IOException | SecurityException unavailable) {
                // The other font can still work if one file is unreadable.
                publish(emoji, null);
            }
        }
    }

    /** Keep neither URI permissions nor paths from the provider. Move only a font Android can open. */
    public static synchronized void install(Context context, boolean emoji, Uri uri) throws IOException {
        if (uri == null) return;
        File saved = file(context, emoji);
        File incoming = File.createTempFile("violatv-font-", ".tmp", saved.getParentFile());
        try {
            try (InputStream in = context.getContentResolver().openInputStream(uri);
                 FileOutputStream out = new FileOutputStream(incoming)) {
                if (in == null) throw new IOException("unreadable");
                byte[] buffer = new byte[32768];
                int size = 0;
                for (int n; (n = in.read(buffer)) != -1; ) {
                    size += n;
                    if (size > MAX_BYTES) throw new IOException("too_large");
                    out.write(buffer, 0, n);
                }
            }
            FontFiles font = read(incoming, emoji);
            Files.move(incoming.toPath(), saved.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            publish(emoji, font);
        } catch (SecurityException denied) {
            throw new IOException("unreadable", denied);
        } finally {
            incoming.delete();
        }
    }

    public static synchronized void remove(Context context, boolean emoji) throws IOException {
        Files.deleteIfExists(file(context, emoji).toPath());
        publish(emoji, null);
    }

    private static FontFiles read(File file, boolean emoji) throws IOException {
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            long size = in.length();
            if (size > MAX_BYTES) throw new IOException("too_large");
            if (size < 12) throw new IOException("invalid_font");
            int signature = in.readInt();
            if (signature != 0x00010000 && signature != 0x74727565) throw new IOException("invalid_font");
            int count = in.readUnsignedShort();
            if (count > 4095 || size < 12L + count * 16) throw new IOException("invalid_font");
            ByteBuffer cmap = null;
            String name = null;
            for (int i = 0; i < count; i++) {
                in.seek(12L + i * 16);
                int tag = in.readInt();
                in.skipBytes(4); // checksum
                int start = in.readInt();
                int length = in.readInt();
                if (start < 0 || length < 0 || start > size - length) throw new IOException("invalid_font");
                if (tag == 0x636d6170 || tag == 0x6e616d65) { // cmap or name
                    if (tag == 0x636d6170 ? cmap != null : name != null) throw new IOException("invalid_font");
                    if (length > 2 * 1024 * 1024) throw new IOException("invalid_font");
                    byte[] table = new byte[length];
                    in.seek(start);
                    in.readFully(table);
                    if (tag == 0x636d6170) cmap = ByteBuffer.wrap(table);
                    else name = displayName(ByteBuffer.wrap(table), emoji ? "Emoji.ttf" : "Text.ttf");
                }
            }
            if (name == null || cmap == null || cmap.getChar(2) == 0) throw new IOException("invalid_font");
            if (emoji && !hasEmoji(cmap)) throw new IOException("no_emoji");
            Typeface face = new Typeface.Builder(file).build();
            if (face == null) throw new IOException("invalid_font");
            return new FontFiles(face, name);
        } catch (RuntimeException malformed) {
            throw new IOException("invalid_font", malformed);
        }
    }

    /** Unicode full name (name ID 4). A provider's display name need not be a filename. */
    private static String displayName(ByteBuffer names, String fallback) {
        for (int i = 0; i < names.getChar(2); i++) {
            int record = 6 + i * 12;
            int platform = names.getChar(record);
            if ((platform != 0 && platform != 3) || names.getChar(record + 6) != 4) continue;
            int length = names.getChar(record + 8);
            if (length == 0 || length > 256 || length % 2 != 0) continue;
            byte[] bytes = new byte[length];
            names.position(names.getChar(4) + names.getChar(record + 10));
            names.get(bytes);
            String value = new String(bytes, StandardCharsets.UTF_16BE).replaceAll("[\\p{Cc}\\p{Cf}]", "").trim();
            if (!value.isEmpty()) return value;
        }
        return fallback;
    }

    /** Paint.hasGlyph also sees system fallback. Check the font's own Unicode pictographs instead. */
    private static boolean hasEmoji(ByteBuffer cmap) {
        int records = cmap.getChar(2);
        if (records > 256) return false;
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (int i = 0; i < records; i++) {
            int encoding = 4 + i * 8;
            int platform = cmap.getChar(encoding);
            int id = cmap.getChar(encoding + 2);
            if (platform != 0 && (platform != 3 || (id != 10 && id != 1))) continue;
            int start = cmap.getInt(encoding + 4);
            if (!seen.add(start)) continue;
            if (cmap.getChar(start) == 4) {
                // BMP-only TrueType fonts store the glyphs in parallel arrays of segments.
                int n = cmap.getChar(start + 6) / 2;
                int end = start + 14, begin = end + 2 * n + 2;
                int last = -1;
                for (int j = 0; j < n; j++) {
                    int first = cmap.getChar(begin + 2 * j);
                    if (first <= last) break;
                    last = cmap.getChar(end + 2 * j);
                    if (first > last) break;
                    int delta = cmap.getChar(begin + 2 * (n + j));
                    int at = begin + 2 * (2 * n + j);
                    int offset = cmap.getChar(at);
                    for (int cp = Math.max(0x231a, first); cp <= Math.min(0x2b55, last); cp++) {
                        if (!presentation(cp)) continue;
                        int glyph = offset == 0 ? cp : cmap.getChar(at + offset + 2 * (cp - first));
                        if (glyph != 0 && (glyph + delta) % 65536 != 0) return true;
                    }
                }
            }
            if (cmap.getChar(start) != 12) continue;
            int groups = cmap.getInt(start + 12);
            if (groups < 0 || groups > (cmap.limit() - start - 16) / 12) return false;
            int previous = -1;
            for (int j = 0; j < groups; j++) {
                int at = start + 16 + j * 12;
                int first = cmap.getInt(at), last = cmap.getInt(at + 4);
                if (first <= previous || first > last || last > Character.MAX_CODE_POINT) break;
                previous = last;
                // A group's first glyph may be the missing-glyph marker.
                if (cmap.getInt(at + 8) == 0) first++;
                for (int cp = Math.max(0x231a, first); cp <= Math.min(0x1faff, last); cp++) {
                    if (cp > 0x2b55 && cp < 0x1f000) cp = 0x1f000;
                    if (cp <= last && presentation(cp)) return true;
                }
            }
        }
        return false;
    }

    static boolean presentation(int cp) {
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            return android.icu.lang.UCharacter.hasBinaryProperty(cp, android.icu.lang.UProperty.EMOJI_PRESENTATION);
        }
        return cp == 0x2615 || (cp >= 0x1f1e6 && cp <= 0x1f1ff) || (cp >= 0x1f300 && cp <= 0x1f64f)
                || (cp >= 0x1f680 && cp <= 0x1f6ff) || (cp >= 0x1f90c && cp <= 0x1f9ff);
    }
}
