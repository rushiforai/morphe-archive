/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.loki.extension;

import android.content.Context;
import android.database.Cursor;
import android.media.ExifInterface;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import java.util.zip.CRC32;

/**
 * Keeps a copy at its original's place in the timeline. Photos and Google date a file by the date stored in it and,
 * without one (WhatsApp pictures, screenshots, GIFs), by the file's last-modified time, which on a fresh copy is now.
 *
 * Times called "shown" are Photos' capture_timestamp: the local date and time on the timeline, written as if it were UTC.
 */
final class PhotosDates {
    /** Further apart than this, the item would move to another place in the timeline. Time zones stay below it. */
    static final long TOLERANCE = 24 * 60 * 60_000L;
    private static final long SAME = 2 * 60_000L;
    private static final long QUARTER = 15 * 60_000L;
    /** Seconds from 1904 (MP4) to 1970. */
    private static final long MP4_EPOCH = 2_082_844_800L;

    private PhotosDates() {
    }

    static boolean matches(long shown, long other) {
        return Math.abs(shown - other) <= TOLERANCE;
    }

    /** The moment that shows as this local date and time on this phone. */
    static long utc(long shown) {
        TimeZone zone = TimeZone.getDefault();
        long guess = shown - zone.getOffset(shown);
        return shown - zone.getOffset(guess);
    }

    /**
     * A date inside the file that differs from the one Photos shows was changed by hand in Photos: the copy gets the
     * shown one, written over the old one in place. Files without a date are left alone; {@link #stamp} covers them.
     */
    static void embed(File file, long shown, boolean video) {
        if (shown == 0) return;
        try {
            if (video) embedMp4(file, shown);
            else embedExif(file, shown);
        } catch (Throwable error) {
            LokiLog.note("photos dates: the date in the file was left as it is: " + error);
        }
    }

    private static void embedExif(File file, long shown) throws Exception {
        ExifInterface exif = new ExifInterface(file.getPath());
        String old = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL);
        long[] range = exif.getAttributeRange(ExifInterface.TAG_DATETIME_ORIGINAL);
        if (old == null || old.length() != 19 || range == null || range[1] < 19) return;
        SimpleDateFormat format = new SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.ROOT);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        Date had = format.parse(old);
        if (had == null || Math.abs(had.getTime() - shown) <= SAME) return;
        try (RandomAccessFile raw = new RandomAccessFile(file, "rw")) {
            byte[] start = new byte[8];
            raw.readFully(start);
            byte[] there = new byte[19];
            raw.seek(range[0]);
            raw.readFully(there);
            if (!old.equals(new String(there, StandardCharsets.US_ASCII))) return;
            raw.seek(range[0]);
            raw.write(format.format(new Date(shown)).getBytes(StandardCharsets.US_ASCII));
            if ((start[0] & 0xFF) == 0x89) pngChecksum(raw, range[0]);
        }
    }

    /** PNG keeps a checksum per block: recomputes the one of the block that holds this position. */
    private static void pngChecksum(RandomAccessFile raw, long inside) throws IOException {
        long position = 8;
        while (raw.length() - position >= 12) {
            raw.seek(position);
            long size = raw.readInt() & 0xFFFFFFFFL;
            long end = position + 8 + size;
            if (end + 4 > raw.length()) return;
            if (inside >= position + 8 && inside < end) {
                byte[] block = new byte[(int) size + 4]; // type and content
                raw.seek(position + 4);
                raw.readFully(block);
                CRC32 crc = new CRC32();
                crc.update(block);
                raw.writeInt((int) crc.getValue());
                return;
            }
            position = end + 4;
        }
    }

    private static void embedMp4(File file, long shown) throws IOException {
        try (RandomAccessFile raw = new RandomAccessFile(file, "rw")) {
            long[] moov = box(raw, 0, raw.length(), "moov");
            long[] mvhd = moov == null ? null : box(raw, moov[0], moov[1], "mvhd");
            if (mvhd == null || mvhd[1] - mvhd[0] < 12) return;
            raw.seek(mvhd[0]);
            boolean wide = raw.readInt() >>> 24 == 1;
            long at = raw.getFilePointer();
            long seconds = wide ? raw.readLong() : raw.readInt() & 0xFFFFFFFFL;
            if (seconds <= MP4_EPOCH) return; // no date
            // Stored in UTC; the difference to the shown time is the zone it was filmed in, a multiple of 15 minutes.
            long apart = shown - (seconds - MP4_EPOCH) * 1000L;
            long rest = Math.floorMod(apart, QUARTER);
            if (Math.abs(apart) <= TOLERANCE && Math.min(rest, QUARTER - rest) <= SAME) return;
            long fresh = Math.floorDiv(utc(shown), 1000L) + MP4_EPOCH;
            if (fresh <= 0 || (!wide && fresh > 0xFFFFFFFFL)) return;
            raw.seek(at);
            if (wide) raw.writeLong(fresh);
            else raw.writeInt((int) fresh);
        }
    }

    /** {start, end} of a box's content, or null. */
    private static long[] box(RandomAccessFile raw, long from, long to, String type) throws IOException {
        long position = from;
        byte[] name = new byte[4];
        while (to - position >= 8) {
            raw.seek(position);
            long size = raw.readInt() & 0xFFFFFFFFL;
            raw.readFully(name);
            int header = 8;
            if (size == 1) {
                if (to - position < 16) return null;
                size = raw.readLong();
                header = 16;
            } else if (size == 0) {
                size = to - position;
            }
            if (size < header || size > to - position) return null;
            if (type.equals(new String(name, StandardCharsets.US_ASCII))) return new long[]{position + header, position + size};
            position += size;
        }
        return null;
    }

    /** Gives Loki's own, still hidden copy the original's time, so Photos never sees it with today's. */
    static void stamp(Context context, Uri copy, long shown) {
        if (shown == 0) return;
        try (Cursor c = context.getContentResolver().query(copy, new String[]{MediaStore.MediaColumns.DATA}, null, null, null)) {
            if (c == null || !c.moveToFirst() || c.isNull(0)) return;
            if (!new File(c.getString(0)).setLastModified(utc(shown))) {
                LokiLog.note("photos dates: Android did not take the original date for the copy");
            }
        } catch (Throwable error) {
            LokiLog.note("photos dates: could not set the copy's date: " + error);
        }
    }
}
