/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;

/**
 * The size in bytes of the picture a pin page shows, for Show image size (#55). Pinterest sends a
 * picture's width and height with the pin but never its file size, so this asks the media host
 * with one HEAD request per address ({@link PinTransfer#length}), on a worker of its own, and keeps
 * the last answers. The size is for the copy Pinterest sends the app, the one whose width and
 * height the line shows, which can be smaller than the original upload.
 */
public final class FileSizes {
    private FileSizes() {}

    /** Takes a size, on the main thread. */
    public interface Answer {
        void sized(long bytes);
    }

    interface Lookup {
        long length(String url) throws IOException;
    }

    /** How many addresses keep their size, the most recently asked first. */
    static final int REMEMBERED = 64;

    /** How many lookups may wait for the worker. A pin page asks for one at a time. */
    static final int WAITING = 8;

    private static final Map<String, Long> KNOWN = Collections.synchronizedMap(
            new LinkedHashMap<String, Long>(16, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
                    return size() > REMEMBERED;
                }
            });

    /** The addresses being asked about, each with whoever waits on its answer. Guarded by itself. */
    private static final Map<String, List<Answer>> ASKING = new HashMap<>();

    static volatile Lookup lookup = url -> PinTransfer.length(url, PinTransfer.NETWORK);
    static volatile Executor worker = worker();
    static volatile Executor main = Utils::runOnMainThread;

    private static Executor worker() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(1, 1, 30, TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(WAITING), runnable -> {
                    Thread thread = new Thread(runnable, "hushpinterest-file-size");
                    thread.setDaemon(true);
                    return thread;
                }, new ThreadPoolExecutor.AbortPolicy());
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    /** The size already known for [url] in bytes, or -1. */
    public static long known(@Nullable String url) {
        if (url == null) return -1;
        Long bytes = KNOWN.get(url);
        return bytes == null ? -1 : bytes;
    }

    /**
     * Hands [answer] the size of the file at [url], right away when it's known, else once the media
     * host says, on the main thread. A second ask for an address already being asked about waits on
     * the same request. Nothing comes back when the host gives no size or can't be reached in time.
     */
    public static void ask(String url, Answer answer) {
        long have = known(url);
        if (have >= 0) {
            answer.sized(have);
            return;
        }
        synchronized (ASKING) {
            List<Answer> waiting = ASKING.get(url);
            if (waiting != null) {
                waiting.add(answer);
                return;
            }
            waiting = new ArrayList<>();
            waiting.add(answer);
            ASKING.put(url, waiting);
        }
        try {
            worker.execute(() -> look(url));
        } catch (RejectedExecutionException busy) {
            synchronized (ASKING) {
                ASKING.remove(url);
            }
            Logger.printInfo(() -> "The file size lookup is busy");
        }
    }

    private static void look(String url) {
        long bytes = -1;
        try {
            bytes = lookup.length(url);
        } catch (IOException | RuntimeException failure) {
            Logger.printInfo(() -> "A pin's file size couldn't be read", failure);
        }
        if (bytes >= 0) KNOWN.put(url, bytes);
        List<Answer> waiting;
        synchronized (ASKING) {
            waiting = ASKING.remove(url);
        }
        if (bytes < 0 || waiting == null) return;
        long found = bytes;
        main.execute(() -> {
            for (Answer each : waiting) {
                try {
                    each.sized(found);
                } catch (RuntimeException failure) {
                    Logger.printException(() -> "A file size couldn't be shown", failure);
                }
            }
        });
    }

    /**
     * What the start of the file a download of a pin saves showed, for Show image size's original
     * choice (#67): its width and height, the whole file's size or -1 when the host didn't say,
     * whether it's the original upload rather than the size Pinterest supplied, and the type its own
     * first bytes give, or null for one that isn't JPEG, PNG, WebP or GIF.
     */
    public static final class Checked {
        public final int width, height;
        public final long bytes;
        public final boolean original;
        @Nullable public final String type;
        final boolean settled;

        Checked(int width, int height, long bytes, boolean original, @Nullable String type) {
            this(width, height, bytes, original, type, true);
        }

        Checked(int width, int height, long bytes, boolean original, @Nullable String type, boolean settled) {
            this.width = width;
            this.height = height;
            this.bytes = bytes;
            this.original = original;
            this.type = type;
            this.settled = settled;
        }
    }

    /** Takes what a file check found, on the main thread. */
    public interface Checking {
        void checked(Checked file);
    }

    interface Reader {
        Checked read(Object pin) throws IOException;
    }

    /** Media details' Check the file, which looks for the original first as a download does. */
    static volatile Reader reader = FileSizes::readFile;

    private static final Map<String, Checked> CHECKED = Collections.synchronizedMap(
            new LinkedHashMap<String, Checked>(16, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Checked> eldest) {
                    return size() > REMEMBERED;
                }
            });

    /** The pin addresses whose file is being checked, each with whoever waits on it. Guarded by itself. */
    private static final Map<String, List<Checking>> CHECKING = new HashMap<>();

    private static Checked readFile(Object pin) throws IOException {
        PinMedia.Resolution media = PinMedia.resolve(pin);
        FileCheck.Facts facts = FileCheck.check(media);
        return checked(media, facts, FileCheck.known(media) != null);
    }

    /** A check of [media]'s file: the original unless the host had none and a sized copy was read. */
    private static Checked checked(PinMedia.Resolution media, FileCheck.Facts facts, boolean settled) {
        boolean original = !(PinMedia.standIn(media) && (facts.url.equals(media.source.url) || PinMedia.isSizedUrl(facts.url)));
        return new Checked(facts.width, facts.height, facts.size == null ? -1 : facts.size, original,
                PinMedia.typeName(facts.mime), settled);
    }

    /**
     * What a check already found for the file a download of [pin] saves, here or in Media details,
     * or null. [url] is the address of the copy Pinterest supplied. Never asks the network.
     */
    @Nullable
    public static Checked knownFile(@Nullable Object pin, @Nullable String url) {
        if (pin == null || url == null) return null;
        Checked have = CHECKED.get(url);
        if (have != null) return have;
        PinMedia.Resolution media = PinMedia.resolve(pin);
        FileCheck.Facts facts = FileCheck.known(media);
        return facts == null || !url.equals(media.source.url) ? null : checked(media, facts, true);
    }

    /**
     * Checks the file a download of [pin] saves on the worker, and hands [answer] what it found on
     * the main thread: the start of the original when the media host has one, else of the supplied
     * size at [url]. Nothing comes back when the check fails. A second ask for the same address
     * waits on the first.
     */
    public static void checkFile(Object pin, String url, Checking answer) {
        Checked have = knownFile(pin, url);
        if (have != null) {
            answer.checked(have);
            return;
        }
        synchronized (CHECKING) {
            List<Checking> waiting = CHECKING.get(url);
            if (waiting != null) {
                waiting.add(answer);
                return;
            }
            waiting = new ArrayList<>();
            waiting.add(answer);
            CHECKING.put(url, waiting);
        }
        try {
            worker.execute(() -> check(pin, url));
        } catch (RejectedExecutionException busy) {
            synchronized (CHECKING) {
                CHECKING.remove(url);
            }
            Logger.printInfo(() -> "The file check is busy");
        }
    }

    private static void check(Object pin, String url) {
        Checked found = null;
        try {
            found = reader.read(pin);
        } catch (IOException | RuntimeException failure) {
            Logger.printInfo(() -> "A pin's file couldn't be checked", failure);
        }
        if (found != null && found.settled) CHECKED.put(url, found);
        List<Checking> waiting;
        synchronized (CHECKING) {
            waiting = CHECKING.remove(url);
        }
        if (found == null || waiting == null) return;
        Checked file = found;
        main.execute(() -> {
            for (Checking each : waiting) {
                try {
                    each.checked(file);
                } catch (RuntimeException failure) {
                    Logger.printException(() -> "A checked file couldn't be shown", failure);
                }
            }
        });
    }

    /** Forgets every size, file check and pending ask. For tests. */
    static void forget() {
        KNOWN.clear();
        CHECKED.clear();
        synchronized (ASKING) {
            ASKING.clear();
        }
        synchronized (CHECKING) {
            CHECKING.clear();
        }
    }
}
