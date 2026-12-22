/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import android.content.Context;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;

/**
 * The pins Hide pins you've already seen remembers (#52), each with the minute it last came on
 * screen, at most {@link SeenPins#limit()} of them (#54), the oldest going first. Only pin IDs and
 * minutes are kept, in the app's own storage, where no backup or report reads them.
 *
 * <p>Most pins live in a file sorted by ID ({@link #SORTED}), read a block at a time when a page asks
 * about a pin, so a million remembered pins cost the phone about 12 MB of storage and next to no
 * memory: only the first ID of every {@link #BLOCK}th line is held. New sightings go in a small map
 * and on the end of a log ({@link #FILE}) a moment later, off the main thread, so scrolling never
 * waits on storage. Once the map holds a few thousand pins, the next save folds them into a new
 * sorted file in one pass, dropping the oldest past the limit, and starts the log over.
 *
 * <p>The log is the file 0.0.15 kept every pin in. Read at start like any log, its pins go into the
 * sorted file at the next save, so nothing seen before the change is lost.
 */
final class SeenPinStore {
    private SeenPinStore() {}

    static final int DEFAULT_LIMIT = 50_000;
    /** The log of new sightings: a header and one 12-byte line per sighting. */
    static final String FILE = "hushpinterest_seen_pins";
    /** Every remembered pin but the newest, sorted by ID: a header, a count, 12-byte lines, then the first ID of every block. */
    static final String SORTED = "hushpinterest_seen_pins.sorted";
    /** The sorted file Forget took, until something brings it back or the app restarts. */
    static final String FORGOTTEN = "hushpinterest_seen_pins.forgotten";
    /** "HSP1": the log's first four bytes, so a file of another shape is never read as pins. */
    static final int MAGIC = 0x48535031;
    /** "HSP2": the sorted file's first four bytes. */
    static final int SORTED_MAGIC = 0x48535032;
    static final int LINE = 12;
    static final int SORTED_HEADER = 8;
    /** Lines per block of the sorted file: one read of about 3 KB answers a lookup. */
    static final int BLOCK = 256;
    /** New pins the map holds before a save folds them into the sorted file. */
    static final int MERGE_AT = 4_096;
    /** A pin seen again sooner than this keeps its minute, so scrolling up and down adds no lines. */
    static final int REFRESH_MINUTES = 60;
    /** How long sightings wait before going to the file, so a scroll's worth goes in one write. */
    static final long WRITE_DELAY_MS = 2_000;

    /** Pins seen since the last fold, ID to minute. */
    private static HashMap<Long, Integer> recent = new HashMap<>();
    /** The pins a fold in progress is writing into the next sorted file, still answered from here. */
    private static HashMap<Long, Integer> folding;
    private static Sorted sorted;
    /** The sorted file Forget took, read again while a tap on Bring back is being folded in. */
    private static Sorted restoring;
    /** True from Forget until the sorted file has been moved aside. */
    private static boolean sortedForgotten;
    private static HashMap<Long, Integer> forgottenRecent;
    private static int forgottenCount;
    private static boolean forgetDue;
    /** True when the last Forget also took the file a Bring back was still folding in. */
    private static boolean forgetKeepsFile;
    private static boolean bringBackDue;
    private static boolean foldDue;
    private static boolean loaded;
    /** Lines in the log once the pending ones are written. */
    private static int lines;
    private static long[] pendingIds = new long[64];
    private static int[] pendingMinutes = new int[64];
    private static int pending;
    private static boolean writeQueued;
    /** True when the log has to be written over whole rather than added to. */
    private static boolean rewriteLog;
    /** Pins in the recent and folding maps that the last check found in no sorted file. */
    private static int unfiled;
    /** Pins in the recent or folding map not yet checked against the sorted files, counted as new until a save checks them. */
    private static HashSet<Long> unchecked = new HashSet<>();
    /** Moves on whenever the sorted files a check reads change, so a check that raced the change counts nothing. */
    private static int filesGeneration;

    /** Taken first by every write, so the files see writes in the order their contents were read. */
    private static final Object FILE_LOCK = new Object();

    /** How a finished file takes another's place: {@link Files#move}, or what a test hands in to make it fail. */
    interface Mover {
        void move(Path from, Path to, CopyOption... options) throws IOException;
    }

    /** Null for {@link Files#move}. */
    static volatile Mover moverForTests;

    /** Whether [id] was seen at [sinceMinute] or later. */
    static synchronized boolean seenSince(long id, int sinceMinute) {
        load();
        Integer minute = minuteOf(id);
        return minute != null && minute >= sinceMinute;
    }

    /**
     * Notes [id] as seen at [minute]. A pin seen again within the hour keeps its minute. Only the map
     * of recent sightings is asked, so the main thread, where cells come on screen, never reads a
     * file here, not even the first time: a pin the sorted file already holds gets a line it didn't
     * need at worst, and the fold keeps its newest minute. Before the files are read, the save that
     * follows reads them off this lock, and their pins join what was noted meanwhile.
     */
    static synchronized void record(long id, int minute) {
        Integer last = recent.get(id);
        if (last == null && folding != null) last = folding.get(id);
        if (last != null && minute - last < REFRESH_MINUTES) return;
        if (last == null) unchecked.add(id);
        recent.put(id, last == null ? minute : Math.max(last, minute));
        if (pending == pendingIds.length) {
            pendingIds = Arrays.copyOf(pendingIds, pending * 2);
            pendingMinutes = Arrays.copyOf(pendingMinutes, pending * 2);
        }
        pendingIds[pending] = id;
        pendingMinutes[pending] = minute;
        pending++;
        lines++;
        if (recent.size() >= foldAt() || lines >= 2 * MERGE_AT) foldDue = true;
        queueWrite();
    }

    /**
     * How many pins it remembers, never more than the limit, from counts kept as pins come and go, so
     * it reads no file. A pin seen in the last few seconds counts as new until the save that follows
     * checks it against the sorted files ({@link #checkStep}), so for that long a pin seen again after
     * it was filed can count twice.
     */
    static synchronized int size() {
        load();
        long count = unfiled + (long) unchecked.size();
        if (sorted != null && !sortedForgotten) count += sorted.count;
        if (restoring != null) count += restoring.count;
        return (int) Math.min(count, SeenPins.limit());
    }

    /** The sorted files a check reads changed: every pin in memory is checked against them again at the next save. */
    private static void recheckAll() {
        unfiled = 0;
        unchecked = new HashSet<>(recent.keySet());
        if (folding != null) unchecked.addAll(folding.keySet());
        filesGeneration++;
    }

    /** Forgets every pin, keeping them until {@link #bringBack} or a restart, and says how many there were. */
    static synchronized int forget() {
        load();
        int count = size();
        if (count == 0) return 0;
        forgottenCount = count;
        forgottenRecent = recent;
        recent = new HashMap<>();
        // Its pins go into the sorted file that's being forgotten.
        folding = null;
        // A Bring back still being folded in: the file it brings is forgotten again with the rest.
        forgetKeepsFile = restoring != null;
        if (restoring != null) {
            restoring.close();
            restoring = null;
        }
        sortedForgotten = true;
        forgetDue = true;
        bringBackDue = false;
        pending = 0;
        rewriteLog = true;
        unfiled = 0;
        unchecked = new HashSet<>();
        filesGeneration++;
        queueWrite();
        return count;
    }

    /** How many pins the last Forget took that can still come back, 0 when none can. */
    static synchronized int forgottenCount() {
        return forgottenRecent == null ? 0 : forgottenCount;
    }

    /** Puts back what the last Forget took, keeping what was seen since, and says how many came back. */
    static synchronized int bringBack() {
        if (forgottenRecent == null) return 0;
        int count = forgottenCount;
        HashMap<Long, Integer> since = recent;
        recent = forgottenRecent;
        forgottenRecent = null;
        forgottenCount = 0;
        for (Map.Entry<Long, Integer> entry : since.entrySet()) {
            Integer was = recent.get(entry.getKey());
            recent.put(entry.getKey(), was == null ? entry.getValue() : Math.max(was, entry.getValue()));
        }
        // The sorted file Forget hid comes back as it is when it never moved aside. The file put aside
        // comes back too when it holds what this Forget took, and a fold puts it back in place.
        boolean aside = !forgetDue || forgetKeepsFile;
        forgetDue = false;
        forgetKeepsFile = false;
        sortedForgotten = false;
        if (aside) {
            restoring = Sorted.open(file(FORGOTTEN));
            bringBackDue = restoring != null;
            foldDue = true;
        }
        pending = 0;
        rewriteLog = true;
        recheckAll();
        queueWrite();
        return count;
    }

    /** A new limit: the next save keeps only that many, and it comes soon. */
    static synchronized void limitChanged() {
        foldDue = true;
        queueWrite();
    }

    private static int foldAt() {
        return Math.min(MERGE_AT, Math.max(64, SeenPins.limit() / 4));
    }

    /** The minute [id] was last seen, newest source first, or null. */
    private static Integer minuteOf(long id) {
        Integer minute = recent.get(id);
        if (minute != null) return minute;
        if (folding != null && (minute = folding.get(id)) != null) return minute;
        return filedMinute(id);
    }

    private static Integer filedMinute(long id) {
        Integer minute = sorted == null || sortedForgotten ? null : sorted.minute(id);
        if (restoring != null) {
            Integer back = restoring.minute(id);
            if (back != null && (minute == null || back > minute)) minute = back;
        }
        return minute;
    }

    private static void queueWrite() {
        if (writeQueued) return;
        writeQueued = true;
        Utils.runOnMainThreadDelayed(() -> {
            if (!Utils.runOnBackgroundThread(SeenPinStore::write)) {
                synchronized (SeenPinStore.class) {
                    writeQueued = false;
                }
            }
        }, WRITE_DELAY_MS);
    }

    /**
     * Reads the files once, the first time anything that needs them asks, on the asking thread. A
     * sighting doesn't need them: the save it queues reads them off this lock ({@link #loadOffLock}).
     */
    private static void load() {
        if (loaded) return;
        File log = file(FILE);
        if (log == null) {
            loaded = true;
            return;
        }
        adopt(readFiles(log));
    }

    /** Reads the files for a save, holding only {@link #FILE_LOCK}, so a sighting noted meanwhile never waits on them. */
    private static void loadOffLock(File log) {
        synchronized (SeenPinStore.class) {
            if (loaded) return;
        }
        Loaded read = readFiles(log);
        synchronized (SeenPinStore.class) {
            // Something that couldn't wait read them first, and what this read goes unused.
            if (!loaded) adopt(read);
        }
    }

    /** What the files hold, read without the store's lock. */
    private static final class Loaded {
        Sorted sorted;
        HashMap<Long, Integer> log = new HashMap<>();
        long lines;
        boolean rewrite;
    }

    /**
     * Reads the sorted file's shape and the whole log. A log it can't read is written over next time.
     * Runs before anything has been saved this start, so the files it deletes can't be in use.
     */
    private static Loaded readFiles(File log) {
        Loaded read = new Loaded();
        // Forget's leftovers only last until a restart, and a fold cut off partway left a part file.
        delete(file(FORGOTTEN));
        delete(file(SORTED + ".new"));
        read.sorted = Sorted.open(file(SORTED));
        if (!log.isFile()) return read;
        long length = log.length();
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(log), 1 << 16))) {
            if (length < 4 || in.readInt() != MAGIC) {
                read.rewrite = true;
                return read;
            }
            long count = (length - 4) / LINE;
            for (long line = 0; line < count; line++) {
                long id = in.readLong();
                int minute = in.readInt();
                Integer was = read.log.get(id);
                read.log.put(id, was == null ? minute : Math.max(was, minute));
            }
            read.lines = count;
            // A write cut off partway leaves part of a line on the end.
            if ((length - 4) % LINE != 0) read.rewrite = true;
        } catch (IOException | RuntimeException failure) {
            Logger.printException(() -> "Couldn't read the pins Hide pins you've already seen remembers", failure);
            read.rewrite = true;
        }
        return read;
    }

    /** Takes in what [read] found: the log's pins join any noted before it was read, each keeping its newest minute. */
    private static void adopt(Loaded read) {
        loaded = true;
        sorted = read.sorted;
        HashMap<Long, Integer> log = read.log;
        for (Map.Entry<Long, Integer> entry : recent.entrySet()) {
            Integer was = log.get(entry.getKey());
            log.put(entry.getKey(), was == null ? entry.getValue() : Math.max(was, entry.getValue()));
        }
        recent = log;
        lines = (int) Math.min(Integer.MAX_VALUE, lines + read.lines);
        if (read.rewrite) rewriteLog = true;
        recheckAll();
        // 0.0.15 kept every pin in the log: they go into the sorted file at the first save.
        if (recent.size() >= foldAt() || lines >= 2 * MERGE_AT) foldDue = true;
        if (foldDue || !unchecked.isEmpty()) queueWrite();
    }

    /**
     * Writes what's waiting: Forget's move of the sorted file aside, a fold of the recent pins (and
     * of what Bring back brought) into a new sorted file, a check of the pins seen since the last
     * save against it, then the log, as new lines on its end or written over whole.
     */
    static void write() {
        synchronized (FILE_LOCK) {
            File log;
            synchronized (SeenPinStore.class) {
                writeQueued = false;
                log = file(FILE);
                if (log == null) return;
            }
            loadOffLock(log);
            try {
                forgetStep();
                foldStep();
            } catch (IOException | RuntimeException failure) {
                Logger.printException(() -> "Couldn't sort the pins Hide pins you've already seen remembers", failure);
            }
            checkStep();
            logStep();
        }
    }

    /**
     * Moves the sorted file aside for Forget, where Bring back finds it until a restart. What's put
     * aside is only what this Forget took: an older Forget's file goes, unless a Bring back of it
     * was still being folded in, and then both go aside together.
     */
    private static void forgetStep() throws IOException {
        boolean keep;
        synchronized (SeenPinStore.class) {
            if (!forgetDue) return;
            forgetDue = false;
            keep = forgetKeepsFile;
            forgetKeepsFile = false;
            sortedForgotten = false;
            if (sorted != null) {
                sorted.close();
                sorted = null;
            }
        }
        File target = file(SORTED);
        File aside = file(FORGOTTEN);
        if (keep && target.isFile() && aside.isFile()) {
            File next = file(FORGOTTEN + ".new");
            try {
                fold(new Source[]{Source.of(target), Source.of(aside)}, Integer.MAX_VALUE, next);
                move(next, aside);
            } catch (IOException | RuntimeException failure) {
                delete(next);
                throw failure;
            }
            delete(target);
        } else if (target.isFile()) {
            move(target, aside);
        } else if (!keep) {
            delete(aside);
        }
    }

    private static void foldStep() throws IOException {
        long[] ids;
        int[] minutes;
        boolean withForgotten;
        int limit = SeenPins.limit();
        synchronized (SeenPinStore.class) {
            if (!foldDue || forgetDue) return;
            foldDue = false;
            withForgotten = bringBackDue;
            folding = recent;
            recent = new HashMap<>();
            ids = new long[folding.size()];
            int at = 0;
            for (Long id : folding.keySet()) ids[at++] = id;
            Arrays.sort(ids);
            minutes = new int[ids.length];
            for (at = 0; at < ids.length; at++) minutes[at] = folding.get(ids[at]);
            rewriteLog = true;
        }
        File target = file(SORTED);
        File next = file(SORTED + ".new");
        File forgotten = file(FORGOTTEN);
        Sorted made;
        try {
            Source[] sources = withForgotten
                    ? new Source[]{Source.of(target), Source.of(forgotten), Source.of(ids, minutes)}
                    : new Source[]{Source.of(target), Source.of(ids, minutes)};
            fold(sources, limit, next);
            made = Sorted.open(next);
            if (made == null) throw new IOException("the folded pins didn't read back");
        } catch (IOException | RuntimeException failure) {
            giveBack(ids, minutes, withForgotten);
            delete(next);
            throw failure;
        }
        synchronized (SeenPinStore.class) {
            // Closed first: a desktop test run can't replace a file that's open. A closed reader
            // opens again on its next lookup.
            if (sorted != null) sorted.close();
            made.close();
            try {
                move(next, target);
            } catch (IOException | RuntimeException failure) {
                // A move that fails leaves the old file in place, and the old reader still answers
                // from it, so only the folded pins need a home until the next fold.
                giveBack(ids, minutes, withForgotten);
                delete(next);
                throw failure;
            }
            // The same bytes under their new name: nothing to read again.
            sorted = made.at(target);
            folding = null;
            if (withForgotten) {
                if (restoring != null) restoring.close();
                restoring = null;
                bringBackDue = false;
                delete(forgotten);
            }
            recheckAll();
        }
    }

    /**
     * A fold that didn't finish: its pins go back to the recent map, to be folded next time, or with
     * what a Forget took meanwhile, and what Bring back brought waits for the next fold too.
     */
    private static synchronized void giveBack(long[] ids, int[] minutes, boolean withForgotten) {
        HashMap<Long, Integer> back = (folding != null || forgottenRecent == null) ? recent : forgottenRecent;
        for (int at = 0; at < ids.length; at++) {
            Integer was = back.get(ids[at]);
            back.put(ids[at], was == null ? minutes[at] : Math.max(was, minutes[at]));
        }
        folding = null;
        if (withForgotten && restoring != null) bringBackDue = true;
        if (!forgetDue) foldDue = true;
        if (back == recent) recheckAll();
    }

    /**
     * Checks the pins noted since the last check against the sorted files, so {@link #size} can
     * answer from counts. The lookups run off the store's lock on readers of their own, so a sighting
     * never waits on them, and under {@link #FILE_LOCK}, so no file is replaced while they read.
     */
    private static void checkStep() {
        long[] ids;
        Sorted file;
        Sorted brought;
        int generation;
        synchronized (SeenPinStore.class) {
            if (unchecked.isEmpty()) return;
            ids = new long[unchecked.size()];
            int at = 0;
            for (Long id : unchecked) ids[at++] = id;
            file = sorted == null || sortedForgotten ? null : sorted.at(sorted.file);
            brought = restoring == null ? null : restoring.at(restoring.file);
            generation = filesGeneration;
        }
        // In ID order, each block is read once.
        Arrays.sort(ids);
        boolean[] filed = new boolean[ids.length];
        try {
            for (int at = 0; at < ids.length; at++) {
                filed[at] = file != null && file.minute(ids[at]) != null
                        || brought != null && brought.minute(ids[at]) != null;
            }
        } finally {
            if (file != null) file.close();
            if (brought != null) brought.close();
        }
        synchronized (SeenPinStore.class) {
            if (generation != filesGeneration) return;
            for (int at = 0; at < ids.length; at++) {
                if (unchecked.remove(ids[at]) && !filed[at]) unfiled++;
            }
        }
    }

    private static void logStep() {
        boolean whole;
        long[] ids;
        int[] minutes;
        File file;
        synchronized (SeenPinStore.class) {
            file = file(FILE);
            whole = rewriteLog;
            if (whole) {
                HashMap<Long, Integer> keep = new HashMap<>(recent);
                if (folding != null) {
                    for (Map.Entry<Long, Integer> entry : folding.entrySet()) keep.putIfAbsent(entry.getKey(), entry.getValue());
                }
                ids = new long[keep.size()];
                minutes = new int[keep.size()];
                int at = 0;
                for (Map.Entry<Long, Integer> entry : keep.entrySet()) {
                    ids[at] = entry.getKey();
                    minutes[at++] = entry.getValue();
                }
                rewriteLog = false;
                lines = ids.length;
            } else {
                if (pending == 0) return;
                ids = Arrays.copyOf(pendingIds, pending);
                minutes = Arrays.copyOf(pendingMinutes, pending);
            }
            pending = 0;
        }
        try {
            if (whole) writeLog(file, ids, minutes);
            else append(file, ids, minutes);
        } catch (IOException | RuntimeException failure) {
            Logger.printException(() -> "Couldn't save the pins Hide pins you've already seen remembers", failure);
            synchronized (SeenPinStore.class) {
                rewriteLog = true;
            }
        }
    }

    /**
     * Writes [sources] merged by ID into [out], keeping each pin's newest minute, and only the newest
     * [limit] pins: the oldest minutes go first, and among pins seen the same minute the lower IDs,
     * which are the older pins. Finding where that cut falls takes one pass that holds the smaller of
     * the pins to drop and the pins to keep, and only when there are more pins than the limit.
     */
    static void fold(Source[] sources, int limit, File out) throws IOException {
        long total = 0;
        for (Source source : sources) total += source.size();
        long cutMinute = Long.MIN_VALUE;
        long cutId = Long.MIN_VALUE;
        boolean cutKeeps = false;
        if (total > limit) {
            long unique = 0;
            try (Merged merged = new Merged(sources)) {
                while (merged.next()) unique++;
            }
            if (unique > limit) {
                long drop = unique - limit;
                // The pin at the cut: the drop-th oldest, or the limit-th newest, whichever list is shorter.
                cutKeeps = limit < drop;
                Heap heap = new Heap((int) Math.min(drop, limit), cutKeeps);
                try (Merged merged = new Merged(sources)) {
                    while (merged.next()) heap.offer(merged.minute, merged.id);
                }
                cutMinute = heap.topMinute();
                cutId = heap.topId();
            }
        }
        int written = 0;
        long[] firsts = new long[16];
        try (FileOutputStream file = new FileOutputStream(out);
             DataOutputStream data = new DataOutputStream(new BufferedOutputStream(file, 1 << 16));
             Merged merged = new Merged(sources)) {
            data.writeInt(SORTED_MAGIC);
            data.writeInt(0);
            while (merged.next()) {
                if (cutMinute != Long.MIN_VALUE) {
                    int order = compare(merged.minute, merged.id, cutMinute, cutId);
                    // Keeping from the cut on, or dropping through it.
                    if (cutKeeps ? order < 0 : order <= 0) continue;
                }
                if (written == Integer.MAX_VALUE) break;
                if (written % BLOCK == 0) {
                    int block = written / BLOCK;
                    if (block == firsts.length) firsts = Arrays.copyOf(firsts, block * 2);
                    firsts[block] = merged.id;
                }
                data.writeLong(merged.id);
                data.writeInt(merged.minute);
                written++;
            }
            // The first ID of every block goes on the end, so opening the file reads one stretch.
            for (int block = 0; block < blocks(written); block++) data.writeLong(firsts[block]);
            data.flush();
            ByteBuffer count = ByteBuffer.allocate(4).putInt(0, written);
            file.getChannel().write(count, 4);
        }
    }

    static int blocks(int count) {
        return (int) ((count + (long) BLOCK - 1) / BLOCK);
    }

    private static int compare(long minute, long id, long otherMinute, long otherId) {
        if (minute != otherMinute) return minute < otherMinute ? -1 : 1;
        return Long.compare(id, otherId);
    }

    private static void writeLog(File file, long[] ids, int[] minutes) throws IOException {
        File next = new File(file.getPath() + ".new");
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(next)))) {
            out.writeInt(MAGIC);
            for (int at = 0; at < ids.length; at++) {
                out.writeLong(ids[at]);
                out.writeInt(minutes[at]);
            }
        }
        try {
            move(next, file);
        } catch (IOException failure) {
            delete(next);
            throw failure;
        }
    }

    private static void append(File file, long[] ids, int[] minutes) throws IOException {
        boolean fresh = !file.isFile() || file.length() < 4;
        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(file, !fresh)))) {
            if (fresh) out.writeInt(MAGIC);
            for (int at = 0; at < ids.length; at++) {
                out.writeLong(ids[at]);
                out.writeInt(minutes[at]);
            }
        }
    }

    /**
     * Replaces [to] with [from] in one step, on the phone and on a desktop test run alike, or as a
     * plain replace where the storage can't do it in one step.
     */
    private static void move(File from, File to) throws IOException {
        Mover mover = moverForTests;
        if (mover == null) mover = Files::move;
        try {
            mover.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException notAtomic) {
            mover.move(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void delete(File file) {
        //noinspection ResultOfMethodCallIgnored
        if (file != null) file.delete();
    }

    private static File file(String name) {
        Context context = Utils.getContext();
        return context == null ? null : new File(context.getFilesDir(), name);
    }

    /**
     * A sorted file, answered a block at a time. The channel opens on the first lookup and closes
     * before the file is replaced, which a desktop test run needs and the phone doesn't mind.
     */
    static final class Sorted {
        final File file;
        final int count;
        /** The first ID of every block. */
        private final long[] firsts;
        private FileChannel channel;
        private final ByteBuffer block = ByteBuffer.allocate(BLOCK * LINE);
        /** The block {@link #block} holds, or -1, so lookups in one block read it once. */
        private int held = -1;

        private Sorted(File file, int count, long[] firsts) {
            this.file = file;
            this.count = count;
            this.firsts = firsts;
        }

        /** A reader of its own for the same pins at [where]: the file itself, or its new name after a move. Reads nothing. */
        Sorted at(File where) {
            return new Sorted(where, count, firsts);
        }

        /** The file at [file], or null when there's none or it isn't a whole sorted file, which then goes. */
        static Sorted open(File file) {
            if (file == null || !file.isFile()) return null;
            try (FileChannel read = FileChannel.open(file.toPath(), StandardOpenOption.READ)) {
                ByteBuffer header = ByteBuffer.allocate(SORTED_HEADER);
                readFully(read, header, 0);
                int count = header.getInt(4);
                long index = SORTED_HEADER + (long) count * LINE;
                if (header.getInt(0) != SORTED_MAGIC || count < 0 || read.size() != index + 8L * blocks(count)) {
                    throw new IOException("not a sorted pin file");
                }
                ByteBuffer tail = ByteBuffer.allocate(8 * blocks(count));
                readFully(read, tail, index);
                tail.flip();
                long[] firsts = new long[blocks(count)];
                tail.asLongBuffer().get(firsts);
                return new Sorted(file, count, firsts);
            } catch (IOException | RuntimeException failure) {
                Logger.printException(() -> "Couldn't read the sorted pins Hide pins you've already seen remembers", failure);
                //noinspection ResultOfMethodCallIgnored
                file.delete();
                return null;
            }
        }

        Integer minute(long id) {
            int at = Arrays.binarySearch(firsts, id);
            if (at < 0) at = -at - 2;
            if (at < 0) return null;
            try {
                if (channel == null) channel = FileChannel.open(file.toPath(), StandardOpenOption.READ);
                int linesHere = Math.min(BLOCK, count - at * BLOCK);
                if (held != at) {
                    held = -1;
                    block.clear();
                    block.limit(linesHere * LINE);
                    readFully(channel, block, SORTED_HEADER + (long) at * BLOCK * LINE);
                    held = at;
                }
                int low = 0, high = linesHere - 1;
                while (low <= high) {
                    int middle = (low + high) >>> 1;
                    long here = block.getLong(middle * LINE);
                    if (here < id) low = middle + 1;
                    else if (here > id) high = middle - 1;
                    else return block.getInt(middle * LINE + 8);
                }
                return null;
            } catch (IOException | RuntimeException failure) {
                Logger.printException(() -> "Couldn't look up a pin Hide pins you've already seen remembers", failure);
                close();
                return null;
            }
        }

        void close() {
            held = -1;
            if (channel == null) return;
            try {
                channel.close();
            } catch (IOException ignored) {
                // Closing a read-only channel loses nothing.
            }
            channel = null;
        }

        private static void readFully(FileChannel channel, ByteBuffer buffer, long position) throws IOException {
            while (buffer.hasRemaining()) {
                int read = channel.read(buffer, position);
                if (read < 0) throw new EOFException();
                position += read;
            }
        }
    }

    /** Pins in ID order, each once, from a sorted file or a pair of sorted arrays. */
    abstract static class Source implements AutoCloseable {
        long id;
        int minute;

        abstract long size();

        /** Starts over from the first pin. */
        abstract Source fresh() throws IOException;

        abstract boolean next() throws IOException;

        @Override public void close() throws IOException {}

        static Source of(long[] ids, int[] minutes) {
            return new Source() {
                int at = -1;
                @Override long size() { return ids.length; }
                @Override Source fresh() { return of(ids, minutes); }
                @Override boolean next() {
                    if (++at >= ids.length) return false;
                    id = ids[at];
                    minute = minutes[at];
                    return true;
                }
            };
        }

        /** The sorted file at [file]; none, or one that isn't whole, reads as no pins. */
        static Source of(File file) {
            Sorted shape = Sorted.open(file);
            long count = shape == null ? 0 : shape.count;
            return new Source() {
                DataInputStream in;
                long left = -1;
                @Override long size() { return count; }
                @Override Source fresh() { return of(file); }
                @Override boolean next() throws IOException {
                    if (left < 0) {
                        left = count;
                        if (count == 0) return false;
                        in = new DataInputStream(new BufferedInputStream(new FileInputStream(file), 1 << 16));
                        in.skipBytes(SORTED_HEADER);
                    }
                    if (left == 0) return false;
                    left--;
                    id = in.readLong();
                    minute = in.readInt();
                    return true;
                }
                @Override public void close() throws IOException {
                    if (in != null) in.close();
                    in = null;
                }
            };
        }
    }

    /** Several sources merged by ID, each pin once with its newest minute. */
    static final class Merged implements AutoCloseable {
        private final Source[] sources;
        private final boolean[] live;
        long id;
        int minute;

        Merged(Source[] from) throws IOException {
            sources = new Source[from.length];
            live = new boolean[from.length];
            for (int at = 0; at < from.length; at++) {
                sources[at] = from[at].fresh();
                live[at] = sources[at].next();
            }
        }

        boolean next() throws IOException {
            boolean any = false;
            long lowest = Long.MAX_VALUE;
            for (int at = 0; at < sources.length; at++) {
                if (live[at] && (!any || sources[at].id < lowest)) {
                    lowest = sources[at].id;
                    any = true;
                }
            }
            if (!any) return false;
            int newest = Integer.MIN_VALUE;
            for (int at = 0; at < sources.length; at++) {
                if (live[at] && sources[at].id == lowest) {
                    newest = Math.max(newest, sources[at].minute);
                    live[at] = sources[at].next();
                }
            }
            id = lowest;
            minute = newest;
            return true;
        }

        @Override public void close() throws IOException {
            for (Source source : sources) source.close();
        }
    }

    /**
     * The [size] oldest pins seen so far (a heap with the newest of them on top), or with [newest] the
     * [size] newest (the oldest of them on top), by minute and then ID.
     */
    static final class Heap {
        private final long[] minutes;
        private final long[] ids;
        private final boolean newest;
        private int size;

        Heap(int capacity, boolean newest) {
            minutes = new long[Math.max(1, capacity)];
            ids = new long[Math.max(1, capacity)];
            this.newest = newest;
        }

        /** Whether the pin at [a] belongs nearer the top than the one at [b]. */
        private boolean above(int a, int b) {
            int order = compare(minutes[a], ids[a], minutes[b], ids[b]);
            return newest ? order < 0 : order > 0;
        }

        void offer(long minute, long id) {
            if (size < minutes.length) {
                minutes[size] = minute;
                ids[size] = id;
                for (int at = size++; at > 0 && above(at, (at - 1) / 2); at = (at - 1) / 2) swap(at, (at - 1) / 2);
                return;
            }
            int order = compare(minute, id, minutes[0], ids[0]);
            if (newest ? order <= 0 : order >= 0) return;
            minutes[0] = minute;
            ids[0] = id;
            for (int at = 0; ; ) {
                int left = 2 * at + 1, right = left + 1, top = at;
                if (left < size && above(left, top)) top = left;
                if (right < size && above(right, top)) top = right;
                if (top == at) break;
                swap(at, top);
                at = top;
            }
        }

        private void swap(int a, int b) {
            long minute = minutes[a];
            minutes[a] = minutes[b];
            minutes[b] = minute;
            long id = ids[a];
            ids[a] = ids[b];
            ids[b] = id;
        }

        long topMinute() { return minutes[0]; }

        long topId() { return ids[0]; }
    }

    /** Back to nothing read and nothing waiting, as a fresh start finds it. */
    static synchronized void resetForTests() {
        if (sorted != null) sorted.close();
        if (restoring != null) restoring.close();
        recent = new HashMap<>();
        folding = null;
        sorted = null;
        restoring = null;
        sortedForgotten = false;
        forgottenRecent = null;
        forgottenCount = 0;
        forgetDue = false;
        bringBackDue = false;
        forgetKeepsFile = false;
        foldDue = false;
        loaded = false;
        lines = 0;
        pending = 0;
        writeQueued = false;
        rewriteLog = false;
        unfiled = 0;
        unchecked = new HashSet<>();
        filesGeneration++;
    }

    /** Nothing seen at all: memory as {@link #resetForTests} leaves it, no files, and the real move. */
    static synchronized void deleteForTests() {
        resetForTests();
        moverForTests = null;
        for (String name : new String[]{FILE, SORTED, FORGOTTEN, SORTED + ".new", FILE + ".new", FORGOTTEN + ".new"}) delete(file(name));
    }

    /** Lines the log holds once what's waiting is written. */
    static synchronized int linesForTests() {
        return lines;
    }

    /** Pins in the sorted file, 0 when there's none. */
    static synchronized int sortedForTests() {
        load();
        return sorted == null ? 0 : sorted.count;
    }

    /** Pins held in memory: the recent map and a fold in progress, never the sorted file. */
    static synchronized int inMemoryForTests() {
        return recent.size() + (folding == null ? 0 : folding.size());
    }

    /** Whether the files have been read this start. */
    static synchronized boolean loadedForTests() {
        return loaded;
    }

    /** Whether the store's own sorted-file reader has the file open, which only a lookup does. */
    static synchronized boolean sortedOpenForTests() {
        return sorted != null && sorted.channel != null;
    }
}
