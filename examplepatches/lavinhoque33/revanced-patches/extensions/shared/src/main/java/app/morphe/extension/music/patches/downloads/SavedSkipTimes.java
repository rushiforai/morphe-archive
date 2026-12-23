/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-22.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import app.morphe.extension.music.sponsorblock.objects.SegmentCategory;
import app.morphe.extension.music.sponsorblock.objects.SponsorSegment;

/** One private, replaceable record per recording. An empty answer is different from a failed request. */
final class SavedSkipTimes {
    private static final int VERSION = 1;
    private static final int MAX_SEGMENTS = 4096;
    private static final long MAX_AGE = TimeUnit.DAYS.toMillis(7);
    private final File directory;

    SavedSkipTimes(File directory) {
        this.directory = directory;
    }

    boolean fresh(String id, String server, String categories, long now) {
        File file = new File(directory, id);
        long age = now - file.lastModified();
        if (age < 0 || age >= MAX_AGE) return false;
        try (var input = open(file)) {
            return input.readInt() == VERSION && server.equals(input.readUTF()) && categories.equals(input.readUTF());
        } catch (IOException ignored) {
            return false;
        }
    }

    private static DataInputStream open(File file) throws IOException {
        return new DataInputStream(new BufferedInputStream(Files.newInputStream(file.toPath())));
    }

    /** Recreate the skip-once state on every play. Category behaviour comes from the live settings. */
    @Nullable
    SponsorSegment[] read(String id, String server) {
        File file = new File(directory, id);
        if (!file.isFile()) return null;
        try (var input = open(file)) {
            if (input.readInt() != VERSION || !server.equals(input.readUTF())) return null;
            input.readUTF(); // Categories at fetch time are only a refresh hint.
            int count = input.readInt();
            if (count < 0 || count > MAX_SEGMENTS) return null;
            SponsorSegment[] result = new SponsorSegment[count];
            for (int i = 0; i < count; i++) {
                SegmentCategory category = SegmentCategory.byCategoryKey(input.readUTF());
                long start = input.readLong();
                long end = input.readLong();
                if (category == null || start < 0 || end <= start) return null;
                result[i] = new SponsorSegment(category, input.readUTF(), start, end, input.readBoolean());
            }
            return result;
        } catch (IOException ignored) {
            return null;
        }
    }

    synchronized void write(String id, String server, String categories, SponsorSegment[] segments) throws IOException {
        if (segments.length > MAX_SEGMENTS) return;
        Files.createDirectories(directory.toPath());
        File temporary = new File(directory, id + ".part");
        try {
            try (var output = new DataOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporary.toPath())))) {
                output.writeInt(VERSION);
                output.writeUTF(server);
                output.writeUTF(categories);
                output.writeInt(segments.length);
                for (SponsorSegment segment : segments) {
                    if (segment.UUID == null || segment.start < 0 || segment.end <= segment.start) return;
                    output.writeUTF(segment.category.keyValue);
                    output.writeLong(segment.start);
                    output.writeLong(segment.end);
                    output.writeUTF(segment.UUID);
                    output.writeBoolean(segment.isLocked);
                }
            }
            Files.move(temporary.toPath(), new File(directory, id).toPath(), StandardCopyOption.ATOMIC_MOVE);
        } finally {
            temporary.delete();
        }
    }

    synchronized void delete(String id) {
        new File(directory, id).delete();
    }

    synchronized void retainOnly(Predicate<String> kept) {
        File[] files = directory.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (!kept.test(file.getName())) file.delete();
        }
    }
}
