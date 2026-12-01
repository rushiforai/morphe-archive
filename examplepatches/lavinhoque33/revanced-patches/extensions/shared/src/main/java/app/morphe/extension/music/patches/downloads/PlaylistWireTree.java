/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */
package app.morphe.extension.music.patches.downloads;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Debug picture of a protobuf message, for an answer the native playlist reader refused: one line per field, with
 * the path of field numbers that leads to it, its wire type, its length and, for short text, its value. No schema is
 * applied, so a length-delimited field is shown as text when it reads as text, as a message when it parses as one,
 * and as plain bytes otherwise. Text longer than {@link #MAX_TEXT} characters (tokens, URLs) shows only its length,
 * and every value is printed in ASCII so that a log line is as many bytes as it is characters.
 */
final class PlaylistWireTree {
    static final int MAX_TEXT = 60;
    static final int MAX_REPEATS = 2;
    static final int MAX_LINES = 1500;
    static final int MAX_DEPTH = 24;

    private static final int VARINT = 0;
    private static final int FIXED64 = 1;
    private static final int LENGTH_DELIMITED = 2;
    private static final int FIXED32 = 5;
    private static final int MAX_VARINT_BYTES = 10;
    private static final int MAX_FIELD_NUMBER = (1 << 29) - 1;

    private PlaylistWireTree() {}

    /**
     * The lines of the tree. A field that repeats under one parent is expanded for its first {@link #MAX_REPEATS}
     * occurrences only and then summarized, so a page of rows shows the shape of a row once, not the whole page.
     */
    static List<String> lines(byte[] bytes) {
        Lines lines = new Lines();
        if (!parses(bytes, 0, bytes.length)) {
            lines.add("(" + bytes.length + " bytes, not a protobuf message)");
        } else {
            lines.add("(" + bytes.length + " bytes)");
            message(bytes, 0, bytes.length, "", 0, lines);
        }
        if (lines.truncated) lines.list.add("... cut at " + MAX_LINES + " lines");
        return lines.list;
    }

    /** The lines joined into log entries of at most {@code limit} characters each, never splitting a line. */
    static List<String> chunks(List<String> lines, int limit) {
        List<String> chunks = new ArrayList<>();
        StringBuilder chunk = new StringBuilder();
        for (String line : lines) {
            for (int from = 0; from < line.length(); from += limit) {
                String piece = line.substring(from, Math.min(line.length(), from + limit));
                if (chunk.length() > 0 && chunk.length() + 1 + piece.length() > limit) {
                    chunks.add(chunk.toString());
                    chunk.setLength(0);
                }
                if (chunk.length() > 0) chunk.append('\n');
                chunk.append(piece);
            }
        }
        if (chunk.length() > 0) chunks.add(chunk.toString());
        return chunks;
    }

    private static void message(byte[] bytes, int start, int end, String path, int depth, Lines lines) {
        Map<Integer, Integer> seen = new LinkedHashMap<>();
        int position = start;
        while (position < end) {
            if (lines.full()) {
                lines.truncated = true;
                return;
            }

            Header header = Header.read(bytes, position, end);
            position = header.next;

            int occurrence = seen.merge(header.number, 1, Integer::sum);
            if (occurrence > MAX_REPEATS) continue;

            field(bytes, header, path.isEmpty() ? String.valueOf(header.number) : path + "." + header.number,
                    depth, lines);
        }
        for (Map.Entry<Integer, Integer> repeated : seen.entrySet()) {
            if (repeated.getValue() <= MAX_REPEATS) continue;

            String name = path.isEmpty() ? String.valueOf(repeated.getKey()) : path + "." + repeated.getKey();
            lines.add(name + " x" + repeated.getValue() + " (first " + MAX_REPEATS + " shown)");
        }
    }

    private static void field(byte[] bytes, Header header, String path, int depth, Lines lines) {
        switch (header.wireType) {
            case VARINT -> lines.add(path + " VARINT " + header.value);
            case FIXED64 -> lines.add(path + " I64");
            case FIXED32 -> lines.add(path + " I32");
            default -> payload(bytes, header, path, depth, lines);
        }
    }

    private static void payload(byte[] bytes, Header header, String path, int depth, Lines lines) {
        int length = header.bodyEnd - header.bodyStart;
        String head = path + " LEN " + length;
        String text = length == 0 ? null : text(bytes, header.bodyStart, header.bodyEnd);
        if (length == 0) {
            lines.add(head);
        } else if (text != null) {
            lines.add(text.length() <= MAX_TEXT ? head + " \"" + ascii(text) + "\"" : head + " text");
        } else if (depth < MAX_DEPTH && parses(bytes, header.bodyStart, header.bodyEnd)) {
            lines.add(head);
            message(bytes, header.bodyStart, header.bodyEnd, path, depth + 1, lines);
        } else {
            lines.add(head + " bytes");
        }
    }

    /** Whether the range is a run of complete fields, with nothing left over. */
    private static boolean parses(byte[] bytes, int start, int end) {
        if (start >= end) return false;

        int position = start;
        while (position < end) {
            Header header = Header.read(bytes, position, end);
            if (header == null) return false;
            position = header.next;
        }
        return true;
    }

    /** The range as text when it is valid UTF-8 without control characters, otherwise null. */
    private static String text(byte[] bytes, int start, int end) {
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes, start, end - start))
                    .toString();
        } catch (CharacterCodingException notText) {
            return null;
        }
        for (int i = 0; i < text.length(); i++) {
            if (Character.isISOControl(text.charAt(i))) return null;
        }
        return text;
    }

    private static String ascii(String text) {
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"' || c == '\\' || c < 0x20 || c > 0x7e) out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        return out.toString();
    }

    /** One field header and where its value ends; {@link #read} is null when the bytes are not a field. */
    private static final class Header {
        final int number;
        final int wireType;
        final long value;
        final int bodyStart;
        final int bodyEnd;
        final int next;

        private Header(int number, int wireType, long value, int bodyStart, int bodyEnd, int next) {
            this.number = number;
            this.wireType = wireType;
            this.value = value;
            this.bodyStart = bodyStart;
            this.bodyEnd = bodyEnd;
            this.next = next;
        }

        static Header read(byte[] bytes, int position, int end) {
            int tagEnd = varintEnd(bytes, position, end);
            if (tagEnd < 0) return null;

            long tag = varintValue(bytes, position, tagEnd);
            long number = tag >>> 3;
            int wireType = (int) (tag & 7);
            if (number < 1 || number > MAX_FIELD_NUMBER) return null;

            if (wireType == VARINT) {
                int valueEnd = varintEnd(bytes, tagEnd, end);
                if (valueEnd < 0) return null;
                return new Header((int) number, wireType, varintValue(bytes, tagEnd, valueEnd), -1, -1, valueEnd);
            }
            if (wireType == FIXED64 || wireType == FIXED32) {
                int next = tagEnd + (wireType == FIXED64 ? 8 : 4);
                return next > end ? null : new Header((int) number, wireType, 0, -1, -1, next);
            }
            if (wireType != LENGTH_DELIMITED) return null;

            int bodyStart = varintEnd(bytes, tagEnd, end);
            if (bodyStart < 0) return null;

            long length = varintValue(bytes, tagEnd, bodyStart);
            if (length < 0 || length > end - bodyStart) return null;
            return new Header((int) number, wireType, 0, bodyStart, bodyStart + (int) length,
                    bodyStart + (int) length);
        }

        /** Where the varint at the position ends, or -1 when it is cut off or longer than ten bytes. */
        private static int varintEnd(byte[] bytes, int position, int end) {
            for (int i = 0; i < MAX_VARINT_BYTES && position + i < end; i++) {
                if ((bytes[position + i] & 0x80) == 0) return position + i + 1;
            }
            return -1;
        }

        private static long varintValue(byte[] bytes, int start, int end) {
            long value = 0;
            for (int i = 0; i < end - start; i++) value |= (long) (bytes[start + i] & 0x7f) << (7 * i);
            return value;
        }
    }

    private static final class Lines {
        final List<String> list = new ArrayList<>();
        boolean truncated;

        boolean full() {
            return list.size() >= MAX_LINES;
        }

        void add(String line) {
            if (full()) truncated = true;
            else list.add(line);
        }
    }
}
