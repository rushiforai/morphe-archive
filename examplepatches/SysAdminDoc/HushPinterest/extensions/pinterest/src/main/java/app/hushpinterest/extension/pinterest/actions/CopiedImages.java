/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import android.content.Context;

import androidx.annotation.Nullable;

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * The cache folders Copy image, Share image and long-press View keep their pictures in, one each, so a new copy never
 * sweeps away a picture an app is still reading from a share. Every file here is one these features
 * made, named by a random id and the picture's type, so the provider that serves them and the sweeps
 * that delete them both recognize their own files by name and touch nothing else in the cache.
 *
 * <p>Copy image's and Share image's folders each have a {@link Ledger}, kept in memory, that says
 * which of their pictures a sweep may delete. A sweep runs on a worker before each fetch and after
 * each request. When the workers are all busy as a request ends, its sweep is owed and tried again
 * a few times, later, and the next fetch into that folder runs it anyway, so a picture that never
 * went out doesn't stay past the folder's cap.
 */
final class CopiedImages {
    private CopiedImages() {}

    static final String FOLDER = "hushpinterest-copied-images";
    static final String SHARED_FOLDER = "hushpinterest-shared-images";
    /** Long-press View's: a picture stays here only while it's decoded, then goes. */
    static final String VIEW_FOLDER = "hushpinterest-viewed-images";

    /** An owed sweep is tried this many times, the first after {@link #RETRY_MS} and each one twice as late. */
    static final int RETRIES = 5;
    static final long RETRY_MS = 2000;

    /** Names of unwanted pictures a ledger remembers until they're deleted. */
    private static final int DROPPED = 32;

    /** Copy image keeps one picture, the clip's. */
    private static final Ledger COPIED = new Ledger(1, true);
    /** Share image keeps the newest few. */
    private static final Ledger SHARED = new Ledger(ShareImage.KEEP, false);

    /** A finished picture: a random id, then the type the bytes showed. */
    private static final Pattern PICTURE = Pattern.compile("[0-9a-f]{32}\\.(jpg|png|webp|gif)");

    /** A picture still arriving. Never served. */
    private static final Pattern PART = Pattern.compile("[0-9a-f]{32}\\.part");

    /** Copy image's folder, made if it isn't there, or null when the cache can't hold one. */
    @Nullable
    static File dir(Context context) {
        return dir(context, FOLDER);
    }

    /** Share image's folder, the same way. */
    @Nullable
    static File sharedDir(Context context) {
        return dir(context, SHARED_FOLDER);
    }

    /** Long-press View's folder, the same way. */
    @Nullable
    static File viewDir(Context context) {
        return dir(context, VIEW_FOLDER);
    }

    @Nullable
    private static File dir(Context context, String folder) {
        File cache = context.getCacheDir();
        if (cache == null) return null;
        File dir = new File(cache, folder);
        if (!dir.mkdirs() && !dir.isDirectory()) return null;
        return dir;
    }

    /** The type a finished picture's name stands for, or null for any other name. */
    @Nullable
    static String mime(String name) {
        if (name == null || !PICTURE.matcher(name).matches()) return null;
        switch (name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)) {
            case "jpg": return "image/jpeg";
            case "png": return "image/png";
            case "webp": return "image/webp";
            case "gif": return "image/gif";
            default: return null;
        }
    }

    /** The file extension for one of the four types, or null. */
    @Nullable
    static String extension(String mime) {
        if ("image/jpeg".equals(mime)) return ".jpg";
        if ("image/png".equals(mime)) return ".png";
        if ("image/webp".equals(mime)) return ".webp";
        if ("image/gif".equals(mime)) return ".gif";
        return null;
    }

    /** The copied picture called [name], or null when the name isn't one of ours or nothing is there. */
    @Nullable
    static File file(Context context, String name) {
        return mime(name) == null ? null : in(dir(context), name);
    }

    /** The shared picture called [name], the same way. */
    @Nullable
    static File sharedFile(Context context, String name) {
        return mime(name) == null ? null : in(sharedDir(context), name);
    }

    @Nullable
    private static File in(@Nullable File dir, String name) {
        if (dir == null) return null;
        File file = new File(dir, name);
        return file.isFile() ? file : null;
    }

    /** A name for a picture that is still arriving. */
    static String partName(String id) {
        return id + ".part";
    }

    static boolean isPart(String name) {
        return name != null && PART.matcher(name).matches();
    }

    /** Deletes pictures still arriving, left by a copy that died. Nothing else. One a delete misses goes at the next sweep. */
    static void clearParts(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File file : files) {
            //noinspection ResultOfMethodCallIgnored
            if (isPart(file.getName())) file.delete();
        }
    }

    /** The ledger for Copy image's or Share image's folder, or null for any other. */
    @Nullable
    private static Ledger ledger(@Nullable File dir) {
        if (dir == null) return null;
        switch (dir.getName()) {
            case FOLDER: return COPIED;
            case SHARED_FOLDER: return SHARED;
            default: return null;
        }
    }

    /** A fetch into [dir] is about to make [id]'s part. No sweep takes it, or the picture it becomes, until the request ends. */
    static void began(File dir, String id) {
        Ledger ledger = ledger(dir);
        if (ledger != null) ledger.began(id);
    }

    /** The fetch that made [id] kept nothing, and removed its own part. */
    static void failed(File dir, String id) {
        Ledger ledger = ledger(dir);
        if (ledger != null) ledger.failed(id);
    }

    /**
     * The request that fetched [file] is over: the picture went out (onto the clipboard, or to the
     * share menu) or it never will. Memory only, so the main thread may call it.
     */
    static void ended(@Nullable File file, boolean out) {
        if (file == null) return;
        Ledger ledger = ledger(file.getParentFile());
        if (ledger != null) ledger.ended(file.getName(), out);
    }

    /**
     * Worker threads only. Deletes what [dir]'s ledger no longer wants: parts no fetch is writing,
     * pictures that never went out, and pictures past the folder's cap. A folder with no ledger
     * (Long-press View's) loses its parts, and pictures {@link StaleCacheFiles#AGE_MS} old: one is
     * kept only while it's decoded, so an older one is a delete that failed or a start that died.
     */
    static void sweep(@Nullable File dir) {
        if (dir == null) return;
        Ledger ledger = ledger(dir);
        if (ledger == null) {
            clearParts(dir);
            StaleCacheFiles.sweep(dir, System.currentTimeMillis(), name -> false);
        } else {
            ledger.sweep(dir);
        }
    }

    /**
     * The sweep after [file]'s request couldn't be handed to a worker. It's tried again a few times,
     * later, and never on the main thread. Main thread or worker.
     */
    static void owe(@Nullable File file) {
        if (file == null) return;
        File dir = file.getParentFile();
        Ledger ledger = ledger(dir);
        if (ledger != null && dir != null) ledger.owe(dir);
    }

    static void forgetForTests() {
        COPIED.forget();
        SHARED.forget();
    }

    /** The random id a picture or part is named by. */
    private static String id(String name) {
        int dot = name.indexOf('.');
        return dot < 0 ? name : name.substring(0, dot);
    }

    /** Deletes [file]. True when it's gone now; one that stays is the next sweep's. */
    private static boolean remove(File file) {
        return file.delete() || !file.exists();
    }

    /**
     * Which of one folder's pictures a sweep may delete, in memory only. A fetch underway owns its id,
     * so its part and its finished picture stay until its request ends. Pictures that went out stay,
     * the newest [keep] of them. A picture that never went out, or that newer ones pushed past the
     * cap, goes. Pictures made before this process started are known by name only: Share image keeps
     * the newest of them while there's room under its cap, and Copy image keeps them all until a copy
     * made since replaces the clip, since any one of them may still be on the clipboard.
     */
    private static final class Ledger {
        private final int keep;
        private final boolean clipboard;
        /** Ids of fetches underway, and of finished pictures that haven't gone out yet. */
        private final Set<String> active = new HashSet<>();
        /** Names that went out in this process, newest first, at most [keep]. */
        private final ArrayDeque<String> out = new ArrayDeque<>();
        /** Names this process made that are no longer wanted, oldest first. */
        private final Set<String> dropped = new LinkedHashSet<>();
        /** An owed sweep is waiting to be tried again. */
        private final AtomicBoolean pending = new AtomicBoolean();

        Ledger(int keep, boolean clipboard) {
            this.keep = keep;
            this.clipboard = clipboard;
        }

        synchronized void began(String id) {
            active.add(id);
        }

        synchronized void failed(String id) {
            active.remove(id);
        }

        synchronized void ended(String name, boolean wentOut) {
            // Noted already: a request is noted on the main thread, then again by its sweep.
            if (!active.remove(id(name))) return;
            if (!wentOut) {
                drop(name);
                return;
            }
            out.addFirst(name);
            while (out.size() > keep) drop(out.removeLast());
        }

        private void drop(String name) {
            dropped.add(name);
            if (dropped.size() > DROPPED) {
                Iterator<String> oldest = dropped.iterator();
                oldest.next();
                oldest.remove();
            }
        }

        void sweep(File dir) {
            // Listed before the ledger is read: a fetch notes its id before it makes its part, so any
            // part listed here belongs to a fetch the read below already knows about.
            File[] files = dir.listFiles();
            if (files == null) return;
            Set<String> busy;
            List<String> wentOut;
            Set<String> unwanted;
            synchronized (this) {
                busy = new HashSet<>(active);
                wentOut = new ArrayList<>(out);
                unwanted = new HashSet<>(dropped);
            }
            int room = keep;
            List<File> older = new ArrayList<>();
            Set<String> left = new HashSet<>();
            for (File file : files) {
                String name = file.getName();
                boolean part = isPart(name);
                if (!part && mime(name) == null) continue;
                if (busy.contains(id(name))) continue;
                if (wentOut.contains(name)) {
                    room--;
                } else if (part || unwanted.contains(name)) {
                    if (!remove(file)) left.add(name);
                } else {
                    older.add(file);
                }
            }
            if (clipboard) {
                if (!wentOut.isEmpty()) for (File file : older) remove(file);
            } else {
                older.sort(Comparator.comparingLong(File::lastModified).reversed());
                for (int i = Math.max(0, room); i < older.size(); i++) remove(older.get(i));
            }
            synchronized (this) {
                for (String name : unwanted) if (!left.contains(name)) dropped.remove(name);
            }
        }

        void owe(File dir) {
            if (pending.compareAndSet(false, true)) later(dir, 0);
        }

        private void later(File dir, int tries) {
            Utils.runOnMainThreadDelayed(() -> {
                boolean queued = Utils.runOnBackgroundThread(() -> {
                    pending.set(false);
                    try {
                        sweep(dir);
                    } catch (Throwable failure) {
                        HookStatus.threw(FamilyNames.DOWNLOAD_PINS, "tidy owed images", failure);
                    }
                });
                if (queued) return;
                if (tries + 1 < RETRIES) later(dir, tries + 1);
                // Out of tries: the next fetch into this folder sweeps before it starts.
                else pending.set(false);
            }, RETRY_MS << tries);
        }

        synchronized void forget() {
            active.clear();
            out.clear();
            dropped.clear();
            pending.set(false);
        }
    }

    /** How many of our files are in the folder. */
    static int count(File dir) {
        File[] files = dir.listFiles();
        int found = 0;
        if (files != null) {
            for (File file : files) if (mime(file.getName()) != null || isPart(file.getName())) found++;
        }
        return found;
    }
}
