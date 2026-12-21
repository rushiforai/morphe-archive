/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.downloads;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.util.zip.CRC32;

/** Durable contiguous prefixes per range. A preallocated file length alone never proves progress. */
final class RangeCheckpoint {
    private final File data;
    private final File index;
    private final long range;
    private final long length;
    private final long[] done;
    private static final int RECORD = 16;

    RangeCheckpoint(File data, long length, long range) throws IOException {
        this.data = data;
        this.index = new File(data.getPath() + ".ranges");
        this.range = range;
        this.length = length;
        done = new long[Math.toIntExact((length - 1) / range + 1)];
        if (!index.exists()) return;
        if (data.length() != length) {
            Files.delete(index.toPath());
            return;
        }
        try (RandomAccessFile records = new RandomAccessFile(index, "r");
             RandomAccessFile bytes = new RandomAccessFile(data, "r")) {
            byte[] buffer = new byte[65536];
            for (int i = 0; i < done.length && records.getFilePointer() + RECORD <= records.length(); i++) {
                long size = records.readLong();
                long checksum = records.readLong();
                if (size <= 0 || size > Math.min(range, length - i * range)) continue;
                CRC32 crc = new CRC32();
                bytes.seek(i * range);
                for (long left = size; left > 0;) {
                    int chunk = (int) Math.min(left, buffer.length);
                    bytes.readFully(buffer, 0, chunk);
                    crc.update(buffer, 0, chunk);
                    left -= chunk;
                }
                if (crc.getValue() == checksum) done[i] = size;
            }
        }
    }

    long ready() {
        long bytes = 0;
        for (long part : done) bytes += part;
        return bytes;
    }

    long start(long offset) {
        return offset + done[(int) (offset / range)];
    }

    /** Workers own disjoint records. Commit only at range end or interruption, after the bytes hit disk. */
    void save(long offset, long end, FileChannel channel) throws IOException {
        if (end <= start(offset) || end > Math.min(offset + range, length)) return;
        channel.force(false);
        CRC32 crc = new CRC32();
        try (RandomAccessFile bytes = new RandomAccessFile(data, "r")) {
            bytes.seek(offset);
            byte[] buffer = new byte[65536];
            for (long left = end - offset; left > 0;) {
                int chunk = (int) Math.min(left, buffer.length);
                bytes.readFully(buffer, 0, chunk);
                crc.update(buffer, 0, chunk);
                left -= chunk;
            }
        }
        try (RandomAccessFile records = new RandomAccessFile(index, "rw")) {
            records.seek(offset / range * RECORD);
            records.writeLong(end - offset);
            records.writeLong(crc.getValue());
            records.getFD().sync();
        }
    }
}
