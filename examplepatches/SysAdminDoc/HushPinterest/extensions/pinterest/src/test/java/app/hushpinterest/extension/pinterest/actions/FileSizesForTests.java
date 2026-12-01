/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

/** Lets tests in other packages answer file size lookups from a map, on the calling thread. */
public final class FileSizesForTests {
    private FileSizesForTests() {}

    private static FileSizes.Lookup savedLookup;
    private static Executor savedWorker;
    private static Executor savedMain;

    /** The addresses asked about since {@link #answer}. */
    public static final List<String> ASKED = new ArrayList<>();

    /** Answers each address from [sizes] (-1 when it's missing) once {@link #runAsks} runs. */
    public static void answer(Map<String, Long> sizes, List<Runnable> asks) {
        if (savedLookup == null) {
            savedLookup = FileSizes.lookup;
            savedWorker = FileSizes.worker;
            savedMain = FileSizes.main;
        }
        FileSizes.forget();
        ASKED.clear();
        FileSizes.lookup = url -> {
            ASKED.add(url);
            Long bytes = sizes.get(url);
            return bytes == null ? -1 : bytes;
        };
        FileSizes.worker = asks::add;
        FileSizes.main = Runnable::run;
    }

    /** Runs what waits for the worker, in order. */
    public static void runAsks(List<Runnable> asks) {
        List<Runnable> now = new ArrayList<>(asks);
        asks.clear();
        for (Runnable each : now) each.run();
    }

    public static void restore() {
        if (savedLookup != null) {
            FileSizes.lookup = savedLookup;
            FileSizes.worker = savedWorker;
            FileSizes.main = savedMain;
            savedLookup = null;
        }
        FileSizes.forget();
        ASKED.clear();
    }
}
