/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.misc;

import android.content.Context;

import androidx.annotation.Nullable;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import app.morphe.extension.hushthreads.settings.FamilyNames;
import app.morphe.extension.hushthreads.settings.Settings;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.Setting;

/**
 * What the Strip photo location and camera data patch asks when Threads adds a photo to a post and
 * when it uploads a file.
 *
 * <p>Every file Threads posts goes through an upload method that takes the file's path, and the
 * patch hands that path to {@link #uploadPath} first thing. For a JPEG with something to take out,
 * the answer is a copy without it ({@link JpegScrubber}) in a folder of Threads' cache, and Threads
 * uploads that copy instead. The copy for one photo always has the same name, so posting it again
 * replaces it, and copies a day old are cleared the first time an upload comes through.
 *
 * <p>Off, paused, before the settings are ready, a file that isn't a JPEG (a video, a PNG), a JPEG
 * with nothing to take out, and any failure all give back the path Threads had. A copy is handed
 * over only once it's whole: it's written under a temporary name and renamed when every byte is
 * there.
 *
 * <p>When a photo is added to a post, Threads also reads its camera details into a map it sends
 * with the post, and its GPS position. {@link #skipsCameraData} lets the patch return an empty map
 * instead, and {@link #photoLocation} drops each coordinate before it's stored.
 */
public final class PhotoMetadata {
    static final String FOLDER = "hushthreads-upload";
    /** How old a copy is before it's cleared. An upload opens its copy within moments of this call. */
    static final long STALE_MS = 24L * 60 * 60 * 1000;

    static final String STRIPPED = "photo uploaded without its location and camera data";
    static final String NOTHING_TO_STRIP = "photo uploaded as is, nothing to take out";
    static final String NOT_JPEG = "file uploaded as is, not a JPEG photo";
    static final String UNREADABLE = "original uploaded: photo didn't read as a whole JPEG";
    static final String COPY_FAILED = "original uploaded: copy couldn't be written";
    static final String NO_CACHE = "original uploaded: no cache folder";
    static final String CAMERA_DATA_SKIPPED = "camera details left out of a post";
    static final String LOCATION_DROPPED = "photo location left out of a post";
    /** Prefix for a refusal's count label; one label per fixed reason from offBecause(). */
    static final String LEFT_TO_THREADS = "left to Threads: ";

    /** Set once the folder's old copies were cleared this start. A test puts it back. */
    static volatile boolean staleCleared;

    private PhotoMetadata() {
    }

    /**
     * First thing in Threads' upload of a file, with its path. The path to upload: a copy without
     * the photo's location and camera data, or [path] itself. Never throws.
     */
    @Nullable
    public static String uploadPath(@Nullable String path) {
        // A suspended upload comes back through the same method with no path. That's no upload.
        if (path == null) return null;
        try {
            HookStatus.invoked(FamilyNames.STRIP_PHOTO_METADATA);
            String off = offBecause();
            if (off != null) {
                HookStatus.counted(FamilyNames.STRIP_PHOTO_METADATA, LEFT_TO_THREADS + off);
                return path;
            }
            Context context = Utils.getContext();
            File cache = context == null ? null : context.getCacheDir();
            if (cache == null) {
                HookStatus.counted(FamilyNames.STRIP_PHOTO_METADATA, NO_CACHE);
                return path;
            }
            File copy = copyWithout(new File(path), new File(cache, FOLDER));
            return copy == null ? path : copy.getPath();
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_PHOTO_METADATA, "upload path", failure);
            return path;
        }
    }

    /**
     * First thing in Threads' read of a photo's camera details for a post: whether to skip it, so
     * Threads gets an empty map and opens nothing. Never throws.
     */
    public static boolean skipsCameraData() {
        try {
            HookStatus.invoked(FamilyNames.STRIP_PHOTO_METADATA);
            String off = offBecause();
            HookStatus.counted(FamilyNames.STRIP_PHOTO_METADATA, off == null ? CAMERA_DATA_SKIPPED : LEFT_TO_THREADS + off);
            return off == null;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_PHOTO_METADATA, "camera details", failure);
            return false;
        }
    }

    /**
     * One GPS coordinate Threads read from a photo it's adding to a post, as it's stored: null when
     * the switch is on, [coordinate] itself otherwise. Never throws.
     */
    @Nullable
    public static Double photoLocation(@Nullable Double coordinate) {
        if (coordinate == null) return null;
        try {
            HookStatus.invoked(FamilyNames.STRIP_PHOTO_METADATA);
            String off = offBecause();
            HookStatus.counted(FamilyNames.STRIP_PHOTO_METADATA, off == null ? LOCATION_DROPPED : LEFT_TO_THREADS + off);
            return off == null ? null : coordinate;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.STRIP_PHOTO_METADATA, "photo location", failure);
            return coordinate;
        }
    }

    /**
     * A copy of [source] in [folder] without its metadata, or null when [source] goes up as it is.
     * Counts what it found.
     */
    @Nullable
    static File copyWithout(File source, File folder) {
        String family = FamilyNames.STRIP_PHOTO_METADATA;
        if (folder.equals(source.getParentFile())) {
            // Already one of the copies.
            HookStatus.counted(family, NOTHING_TO_STRIP);
            return null;
        }
        if (!folder.mkdirs() && !folder.isDirectory()) {
            HookStatus.counted(family, COPY_FAILED);
            return null;
        }
        clearStale(folder);
        File target = new File(folder, copyName(source));
        File part = null;
        JpegScrubber.Result result;
        try {
            part = File.createTempFile("photo-", ".part", folder);
            long written;
            try (InputStream in = new BufferedInputStream(new FileInputStream(source), 64 * 1024);
                 Counting out = new Counting(new BufferedOutputStream(new FileOutputStream(part), 64 * 1024))) {
                result = JpegScrubber.scrub(in, out);
                out.flush();
                written = out.count;
            }
            if (result == JpegScrubber.Result.STRIPPED) {
                // Android's rename replaces an older copy of the same photo; elsewhere it's deleted first.
                if (part.length() != written || !(part.renameTo(target) || (target.delete() && part.renameTo(target)))) {
                    HookStatus.counted(family, COPY_FAILED);
                    return null;
                }
                part = null;
                HookStatus.counted(family, STRIPPED);
                Logger.printDebug(() -> "Photo metadata: uploading a copy without location and camera data");
                return target;
            }
        } catch (IOException failure) {
            // The exception's message names the photo's path, so only its kind is logged.
            Logger.printDebug(() -> "Photo metadata: sending the original, " + failure.getClass().getSimpleName());
            HookStatus.counted(family, COPY_FAILED);
            return null;
        } finally {
            if (part != null && part.exists() && !part.delete()) {
                Logger.printDebug(() -> "Photo metadata: couldn't remove an unfinished copy");
            }
        }
        switch (result) {
            case NOT_JPEG:
                HookStatus.counted(family, NOT_JPEG);
                break;
            case NOTHING_TO_STRIP:
                HookStatus.counted(family, NOTHING_TO_STRIP);
                break;
            default:
                HookStatus.counted(family, UNREADABLE);
                break;
        }
        return null;
    }

    /**
     * The copy's name for [source]: the same for the same path, so a photo posted twice replaces
     * its copy, and with the same extension, since Threads tells the upload's type by it.
     */
    static String copyName(File source) {
        String name = source.getName();
        int dot = name.lastIndexOf('.');
        String extension = dot < 0 ? "" : name.substring(dot);
        return "photo-" + digest(source.getAbsolutePath()) + extension;
    }

    private static String digest(String text) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < 8; i++) hex.append(String.format("%02x", hash[i] & 0xFF));
            return hex.toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /** Clears copies and unfinished copies a day old, once a start. */
    private static void clearStale(File folder) {
        if (staleCleared) return;
        staleCleared = true;
        File[] files = folder.listFiles();
        if (files == null) return;
        long now = System.currentTimeMillis();
        for (File file : files) {
            if (now - file.lastModified() > STALE_MS && !file.delete()) {
                Logger.printDebug(() -> "Photo metadata: couldn't clear an old copy");
            }
        }
    }

    /** Why the switch doesn't apply now, or null when it's on. Reads no setting before they're ready. */
    private static String offBecause() {
        if (!Utils.settingsReady()) return "settings not ready";
        if (!Settings.STRIP_PHOTO_METADATA.get()) return Setting.isPaused() ? "HushThreads paused" : "switch off";
        return null;
    }

    /** Counts what goes through, so the copy's size can be checked against what was written. */
    private static final class Counting extends FilterOutputStream {
        long count;

        Counting(OutputStream out) {
            super(out);
        }

        @Override
        public void write(int b) throws IOException {
            out.write(b);
            count++;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            out.write(b, off, len);
            count += len;
        }
    }
}
