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

    /** Forgets every size and pending ask. For tests. */
    static void forget() {
        KNOWN.clear();
        synchronized (ASKING) {
            ASKING.clear();
        }
    }
}
