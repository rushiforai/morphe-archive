/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/3384
 * Modified by lavin33, 2026-12-04.
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.extension.youtube.patches.utils;

import androidx.annotation.Nullable;

/** Binds a title to its exact video across element parsing and Litho text creation, even for duplicate titles. */
public final class VideoTitleMarker {
    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
    private static final char FIRST = '\u2061'; // Four invisible operators, two bits each.
    private static final int ID_LENGTH = 11;
    private static final int LENGTH = 1 + 3 * ID_LENGTH;
    private final char start;

    public VideoTitleMarker(char start) {
        this.start = start;
    }

    public int find(CharSequence text) {
        int offset = text.length() - LENGTH;
        return offset >= 0 && text.charAt(offset) == start ? offset : -1;
    }

    public String append(String title, String id) {
        if (id.length() != ID_LENGTH) return title;
        StringBuilder result = new StringBuilder(title.length() + LENGTH).append(title).append(start);
        for (int i = 0; i < ID_LENGTH; i++) {
            int value = ALPHABET.indexOf(id.charAt(i));
            if (value < 0) return title;
            for (int shift = 4; shift >= 0; shift -= 2) result.append((char) (FIRST + ((value >> shift) & 3)));
        }
        return result.toString();
    }

    @Nullable
    public String decode(CharSequence text, int offset) {
        if (offset < 0 || offset != find(text)) return null;
        char[] id = new char[ID_LENGTH];
        for (int i = 0; i < ID_LENGTH; i++) {
            int value = 0;
            for (int digit = 0; digit < 3; digit++) {
                int part = text.charAt(++offset) - FIRST;
                if (part < 0 || part > 3) return null;
                value = (value << 2) | part;
            }
            id[i] = ALPHABET.charAt(value);
        }
        return new String(id);
    }
}
