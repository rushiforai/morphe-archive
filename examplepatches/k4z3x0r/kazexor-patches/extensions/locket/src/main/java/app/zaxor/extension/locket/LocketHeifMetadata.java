/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

/** Reads the MIME XMP item from an ISO BMFF still image, independently of platform EXIF support. */
final class LocketHeifMetadata {
    private static final int META = 0x6d657461;
    private static final int IINF = 0x69696e66;
    private static final int INFE = 0x696e6665;
    private static final int ILOC = 0x696c6f63;
    private static final int IDAT = 0x69646174;
    private static final int MIME = 0x6d696d65;
    private static final int ITEM_LIMIT = 4096;

    private LocketHeifMetadata() {}

    private static final class Box {
        final int type;
        final long payload;
        final long end;

        Box(int type, long payload, long end) { this.type = type; this.payload = payload; this.end = end; }
    }

    static byte[] readXmp(RandomAccessFile input, int max) throws IOException {
        Box meta = find(input, 0, input.length(), META);
        if (meta == null) return null;
        long first = add(meta.payload, 4, meta.end);
        Box info = find(input, first, meta.end, IINF);
        Box locations = find(input, first, meta.end, ILOC);
        if (info == null || locations == null) return null;
        long itemId = xmpItemId(input, info);
        if (itemId < 0) return null;
        Box data = find(input, first, meta.end, IDAT);
        return readItem(input, locations, data, itemId, max);
    }

    private static Box find(RandomAccessFile in, long start, long end, int type) throws IOException {
        for (int n = 0; start < end && n < ITEM_LIMIT; n++) {
            Box box = box(in, start, end);
            if (box.type == type) return box;
            start = box.end;
        }
        return null;
    }

    private static Box box(RandomAccessFile in, long start, long end) throws IOException {
        in.seek(start);
        long size = unsigned(in, end, 4);
        int type = (int) unsigned(in, end, 4);
        boolean extendsToEnd = size == 0;
        if (size == 1) size = unsigned(in, end, 8);
        long payload = in.getFilePointer();
        long boxEnd = extendsToEnd ? end : add(start, size, end);
        if (boxEnd < payload) throw new IOException("Truncated HEIF box header");
        return new Box(type, payload, boxEnd);
    }

    private static long xmpItemId(RandomAccessFile in, Box box) throws IOException {
        in.seek(box.payload);
        long version = unsigned(in, box.end, 4) >>> 24;
        if (version > 1) throw new IOException("Unsupported HEIF item info version");
        int count = count(unsigned(in, box.end, version == 0 ? 2 : 4));
        long next = in.getFilePointer();
        long found = -1;
        for (int n = 0; n < count; n++) {
            Box entry = box(in, next, box.end);
            next = entry.end;
            if (entry.type != INFE) continue;
            in.seek(entry.payload);
            long entryVersion = unsigned(in, entry.end, 4) >>> 24;
            if (entryVersion != 2 && entryVersion != 3) continue;
            long id = unsigned(in, entry.end, entryVersion == 2 ? 2 : 4);
            unsigned(in, entry.end, 2);
            if (unsigned(in, entry.end, 4) != MIME) continue;
            cString(in, entry.end);
            if (!"application/rdf+xml".equals(cString(in, entry.end))) continue;
            if (in.getFilePointer() < entry.end && !cString(in, entry.end).isEmpty()) continue;
            if (found >= 0) throw new IOException("Ambiguous HEIF XMP items");
            found = id;
        }
        return found;
    }

    private static byte[] readItem(RandomAccessFile in, Box loc, Box data, long itemId, int max) throws IOException {
        in.seek(loc.payload);
        long version = unsigned(in, loc.end, 4) >>> 24;
        if (version > 2) throw new IOException("Unsupported HEIF item location version");
        int sizes = (int) unsigned(in, loc.end, 2);
        int offsetSize = sizes >>> 12, lengthSize = sizes >>> 8 & 15;
        int baseSize = sizes >>> 4 & 15, indexSize = version == 0 ? 0 : sizes & 15;
        int extentWidth = offsetSize + lengthSize + indexSize;
        if (offsetSize > 8 || lengthSize > 8 || baseSize > 8 || indexSize > 8) {
            throw new IOException("Unsupported HEIF extent field width");
        }
        int entryCount = count(unsigned(in, loc.end, version < 2 ? 2 : 4));
        for (int n = 0; n < entryCount; n++) {
            long id = unsigned(in, loc.end, version < 2 ? 2 : 4);
            int method = version == 0 ? 0 : (int) unsigned(in, loc.end, 2) & 15;
            long reference = unsigned(in, loc.end, 2);
            long base = unsigned(in, loc.end, baseSize);
            int extentCount = count(unsigned(in, loc.end, 2));
            if (id != itemId) {
                in.seek(add(in.getFilePointer(), (long) extentWidth * extentCount, loc.end));
                continue;
            }
            if (reference != 0 || method > 1 || (method == 1 && data == null) || extentCount == 0) {
                throw new IOException("Unsupported HEIF XMP location");
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            for (int i = 0; i < extentCount; i++) {
                if (indexSize > 0) unsigned(in, loc.end, indexSize);
                long offset = unsigned(in, loc.end, offsetSize);
                long length = unsigned(in, loc.end, lengthSize);
                if (length <= 0 || length > max - out.size()) throw new IOException("HEIF XMP exceeds limit");
                long ceiling = method == 0 ? in.length() : data.end;
                long origin = method == 0 ? 0 : data.payload;
                long start = add(add(origin, base, ceiling), offset, ceiling);
                add(start, length, ceiling);
                long resume = in.getFilePointer();
                in.seek(start);
                byte[] bytes = new byte[(int) length];
                in.readFully(bytes);
                out.write(bytes);
                in.seek(resume);
            }
            return out.toByteArray();
        }
        return null;
    }

    private static int count(long value) throws IOException {
        if (value > ITEM_LIMIT) throw new IOException("Too many HEIF metadata items");
        return (int) value;
    }

    private static long add(long start, long size, long end) throws IOException {
        if (start < 0 || start > end || size < 0 || size > end - start) throw new IOException("HEIF field exceeds box");
        return start + size;
    }

    private static long unsigned(RandomAccessFile in, long end, int width) throws IOException {
        if (width < 0 || width > 8) throw new IOException("Unsupported HEIF field width");
        add(in.getFilePointer(), width, end);
        long value = 0;
        for (int i = 0; i < width; i++) value = (value << 8) | in.readUnsignedByte();
        if (value < 0) throw new IOException("HEIF unsigned value too large");
        return value;
    }

    private static String cString(RandomAccessFile in, long end) throws IOException {
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        for (int n = 0; n < 256 && in.getFilePointer() < end; ++n) {
            int b = in.readUnsignedByte();
            if (b == 0) return new String(text.toByteArray(), StandardCharsets.US_ASCII);
            text.write(b);
        }
        throw new IOException("Unterminated HEIF metadata string");
    }
}
