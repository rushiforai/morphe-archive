/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches.components;

import androidx.annotation.Nullable;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/** Reads only the content label's text, not menu labels, style names or tracking data from the same buffer. */
final class LegacyCommentText {
    private static final byte[] LABEL = "id.comment.content.label".getBytes(StandardCharsets.US_ASCII);
    private static final int TEXT_COMPONENT = 158796380;

    private LegacyCommentText() {}

    @Nullable
    static String read(byte[] bytes) {
        ByteBuffer data = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
        int start = findLabel(data);
        if (start < 0) return null;

        // In the 20.05 comment template the label precedes a text component with two nested tables.
        for (int i = start; i <= bytes.length - 8; i += 4) {
            if (data.getInt(i) != TEXT_COMPONENT) continue;
            int model = follow(data, i + 4);
            if (model < 0) return null;
            int text = firstField(data, firstField(data, follow(data, model + 4)));
            if (text < 0) return null;
            int length = data.getInt(text);
            if (length <= 0 || length >= bytes.length - text - 4 || bytes[text + 4 + length] != 0) return null;
            return new String(bytes, text + 4, length, StandardCharsets.UTF_8);
        }
        return null;
    }

    private static int findLabel(ByteBuffer data) {
        outer:
        for (int i = 0; i <= data.limit() - LABEL.length - 4; i += 4) {
            if (data.getInt(i) != LABEL.length) continue;
            for (int j = 0; j < LABEL.length; j++) {
                if (data.get(i + 4 + j) != LABEL[j]) continue outer;
            }
            return i + 4 + LABEL.length;
        }
        return -1;
    }

    /** FlatBuffer offsets are relative to their own position. Unknown layouts leave the comment visible. */
    private static int follow(ByteBuffer data, int field) {
        if (field < 0 || field > data.limit() - 4) return -1;
        int distance = data.getInt(field);
        return distance > 0 && distance <= data.limit() - field - 4 ? field + distance : -1;
    }

    private static int firstField(ByteBuffer data, int table) {
        if (table < 0) return -1;
        int vtable = table - data.getInt(table);
        if (vtable < 0 || vtable > data.limit() - 6 || data.getShort(vtable) < 6) return -1;
        int offset = data.getShort(vtable + 4) & 0xffff;
        return offset >= 4 ? follow(data, table + offset) : -1;
    }
}
