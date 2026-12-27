package com.theshoqanebi.morphi.agent;

import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.system.ErrnoException;
import android.system.Os;
import android.system.OsConstants;
import android.system.StructStat;
import java.io.File;
import java.io.FileDescriptor;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Files that another app is writing. The data goes to a temporary file next to
 * the target and replaces it only when complete, so a failed or cancelled write
 * leaves the original as it was.
 */
final class FileWrites {
    static final long UNKNOWN_SIZE = -1;

    private static final String PREFIX = ".morphi-write-";
    private static final long ABANDONED_AFTER_MS = 24 * 60 * 60 * 1000L;
    private static final long DISCARD_MEMORY_MS = 3000;
    private static final long RENAME_MEMORY_MS = 60000;

    private static final class Write {
        File target;
        File temporary;
        long size;

        /** Shares its position with the writer, so it tells how much was written. */
        ParcelFileDescriptor position;

        boolean done;
    }

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<File, Write> current = new HashMap<>();
    private final Map<File, Long> discarded = new HashMap<>();

    /** The file that was renamed last, its permissions, and when that was. */
    private File renamed;

    private int renamedMode;
    private long renamedAt;

    ParcelFileDescriptor open(File target, long size) throws Refused, ErrnoException, IOException {
        StructStat existing = lstatOrNull(target);
        if (existing != null) Directories.requireRegular(existing);
        Write write = new Write();
        write.target = target;
        write.size = size;
        write.temporary = new File(target.getParentFile(), PREFIX + UUID.randomUUID());
        ParcelFileDescriptor result =
                ParcelFileDescriptor.open(
                        write.temporary,
                        ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE,
                        handler,
                        e -> closed(write, e));
        try {
            write.position = result.dup();
            // The app may depend on the permissions its own file had.
            int mode = existing == null ? modeOfNew(target) : existing.st_mode & 0777;
            try {
                Os.fchmod(result.getFileDescriptor(), mode);
            } catch (ErrnoException e) {
                // Shared storage has no permissions of its own.
            }
        } catch (IOException e) {
            result.close();
            write.temporary.delete();
            throw e;
        }
        synchronized (this) {
            current.put(target, write);
        }
        return result;
    }

    /** To save an edited file, ZArchiver renames the old version and writes a new file. */
    synchronized void wasRenamed(File from, int mode) {
        renamed = from;
        renamedMode = mode;
        renamedAt = SystemClock.elapsedRealtime();
    }

    private synchronized int modeOfNew(File target) {
        boolean replaces =
                target.equals(renamed)
                        && SystemClock.elapsedRealtime() - renamedAt < RENAME_MEMORY_MS;
        return replaces ? renamedMode : 0600;
    }

    /** The writer closed the file without asking for the result. */
    private void closed(Write write, IOException problem) {
        // The writer keeps the plain descriptor, so nothing is known yet.
        if (problem instanceof ParcelFileDescriptor.FileDescriptorDetachedException) return;
        try {
            if (problem == null) finish(write);
            else discard(write);
        } catch (Refused | ErrnoException | IOException e) {
            // Discarded; there is nobody left to tell.
        }
    }

    /** Puts the newest write to this file in its place. */
    void finish(File target) throws Refused, ErrnoException, IOException {
        Write write;
        synchronized (this) {
            write = current.get(target);
        }
        if (write == null) throw new Refused("This file is not being written");
        finish(write);
    }

    private synchronized void finish(Write write) throws Refused, ErrnoException, IOException {
        if (write.done) return;
        boolean moved = false;
        try {
            FileDescriptor descriptor = write.position.getFileDescriptor();
            long written = Os.lseek(descriptor, 0, OsConstants.SEEK_CUR);
            long length = Os.fstat(descriptor).st_size;
            if (write.size > 0) {
                // The writer may reserve the space first, so the length proves nothing.
                if (written < write.size) throw new Refused("The file was not written completely");
                if (length > written) Os.ftruncate(descriptor, written);
            }
            StructStat existing = lstatOrNull(write.target);
            if (existing != null) {
                Directories.requireRegular(existing);
                if (length == 0 && existing.st_size > 0) {
                    throw new Refused("An empty file cannot replace this one. Delete it first");
                }
            }
            Os.fsync(descriptor);
            Os.rename(write.temporary.getPath(), write.target.getPath());
            moved = true;
        } finally {
            if (moved) end(write);
            else discard(write);
        }
    }

    private synchronized void discard(Write write) {
        if (write.done) return;
        write.temporary.delete();
        discarded.put(write.target, SystemClock.elapsedRealtime());
        end(write);
    }

    private void end(Write write) {
        write.done = true;
        current.remove(write.target, write);
        try {
            write.position.close();
        } catch (IOException e) {
            // Nothing depends on it any more.
        }
    }

    /**
     * After a cancelled write, ZArchiver deletes the target to remove the
     * incomplete file. That file is already gone; the target is the original.
     */
    synchronized boolean wasJustDiscarded(File target) {
        Long time = discarded.remove(target);
        return time != null && SystemClock.elapsedRealtime() - time < DISCARD_MEMORY_MS;
    }

    /** Also removes temporary files whose writer never came back. */
    synchronized boolean isTemporary(File item) {
        if (!item.getName().startsWith(PREFIX)) return false;
        for (Write write : current.values()) {
            if (write.temporary.equals(item)) return true;
        }
        if (System.currentTimeMillis() - item.lastModified() > ABANDONED_AFTER_MS) item.delete();
        return true;
    }

    private static StructStat lstatOrNull(File file) throws ErrnoException {
        try {
            return Os.lstat(file.getPath());
        } catch (ErrnoException e) {
            if (e.errno == OsConstants.ENOENT) return null;
            throw e;
        }
    }
}
