/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.actions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.shared.SettingsContextRule;

/** #55: file sizes are asked for once per address, kept, and handed back on the main thread. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class FileSizesTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();
    private static final String PIN = "https://i.pinimg.com/736x/ab/cd/ef/pin.jpg";
    private static final String OTHER = "https://i.pinimg.com/736x/12/34/56/other.jpg";

    private final List<String> asked = new ArrayList<>();
    private final List<Runnable> queued = new ArrayList<>();
    private final List<Runnable> posted = new ArrayList<>();
    private FileSizes.Lookup savedLookup;
    private Executor savedWorker;
    private Executor savedMain;

    @Before public void seams() {
        savedLookup = FileSizes.lookup;
        savedWorker = FileSizes.worker;
        savedMain = FileSizes.main;
        FileSizes.forget();
        FileSizes.worker = queued::add;
        FileSizes.main = posted::add;
    }

    @After public void restore() {
        FileSizes.lookup = savedLookup;
        FileSizes.worker = savedWorker;
        FileSizes.main = savedMain;
        FileSizes.forget();
    }

    private void answering(long bytes) {
        FileSizes.lookup = url -> {
            asked.add(url);
            return bytes;
        };
    }

    private static void runAll(List<Runnable> tasks) {
        List<Runnable> now = new ArrayList<>(tasks);
        tasks.clear();
        for (Runnable task : now) task.run();
    }

    @Test public void aSizeIsAskedForOnTheWorkerAndHandedBackOnTheMainThread() {
        answering(245_678);
        List<Long> got = new ArrayList<>();
        FileSizes.ask(PIN, got::add);
        assertTrue("nothing is asked on the caller's thread", asked.isEmpty());
        runAll(queued);
        assertEquals(Collections.singletonList(PIN), asked);
        assertTrue("nothing is handed back off the main thread", got.isEmpty());
        runAll(posted);
        assertEquals(Collections.singletonList(245_678L), got);
        assertEquals(245_678, FileSizes.known(PIN));
    }

    @Test public void aKnownSizeIsHandedBackRightAwayWithoutAskingAgain() {
        answering(1_000);
        FileSizes.ask(PIN, bytes -> {});
        runAll(queued);
        runAll(posted);
        asked.clear();
        List<Long> got = new ArrayList<>();
        FileSizes.ask(PIN, got::add);
        assertEquals(Collections.singletonList(1_000L), got);
        assertTrue(asked.isEmpty());
        assertTrue(queued.isEmpty());
    }

    @Test public void aSecondAskWhileTheFirstIsOutWaitsOnTheSameRequest() {
        answering(2_048);
        List<Long> first = new ArrayList<>();
        List<Long> second = new ArrayList<>();
        FileSizes.ask(PIN, first::add);
        FileSizes.ask(PIN, second::add);
        assertEquals("one request", 1, queued.size());
        runAll(queued);
        runAll(posted);
        assertEquals(Collections.singletonList(PIN), asked);
        assertEquals(Collections.singletonList(2_048L), first);
        assertEquals(Collections.singletonList(2_048L), second);
    }

    @Test public void noSizeOrAFailureHandsBackNothingAndIsAskedAgainLater() {
        answering(-1);
        List<Long> got = new ArrayList<>();
        FileSizes.ask(PIN, got::add);
        runAll(queued);
        assertTrue(posted.isEmpty());
        assertEquals(-1, FileSizes.known(PIN));

        FileSizes.lookup = url -> {
            asked.add(url);
            throw new IOException("offline");
        };
        FileSizes.ask(PIN, got::add);
        runAll(queued);
        assertTrue(posted.isEmpty());
        assertTrue(got.isEmpty());
        assertEquals(Arrays.asList(PIN, PIN), asked);
    }

    @Test public void aBusyWorkerDropsTheAskSoTheNextOneTriesAgain() {
        answering(512);
        FileSizes.worker = task -> { throw new RejectedExecutionException("full"); };
        List<Long> got = new ArrayList<>();
        FileSizes.ask(PIN, got::add);
        assertTrue(got.isEmpty());

        FileSizes.worker = queued::add;
        FileSizes.ask(PIN, got::add);
        assertEquals("the dropped ask isn't still waiting", 1, queued.size());
        runAll(queued);
        runAll(posted);
        assertEquals(Collections.singletonList(512L), got);
    }

    @Test public void eachAddressKeepsItsOwnSizeAndTheOldestIsForgotten() {
        FileSizes.lookup = url -> PIN.equals(url) ? 10 : 20;
        FileSizes.ask(PIN, bytes -> {});
        FileSizes.ask(OTHER, bytes -> {});
        runAll(queued);
        assertEquals(10, FileSizes.known(PIN));
        assertEquals(20, FileSizes.known(OTHER));
        assertEquals(-1, FileSizes.known(null));

        FileSizes.lookup = url -> 1;
        for (int index = 0; index < FileSizes.REMEMBERED; index++) FileSizes.ask(PIN + "?" + index, bytes -> {});
        runAll(queued);
        assertEquals(-1, FileSizes.known(PIN));
        assertEquals(1, FileSizes.known(PIN + "?0"));
    }

    @Test public void anAnswerThatThrowsLeavesTheOthersTheirSize() {
        answering(64);
        List<Long> got = new ArrayList<>();
        FileSizes.ask(PIN, bytes -> { throw new IllegalStateException("gone"); });
        FileSizes.ask(PIN, got::add);
        runAll(queued);
        runAll(posted);
        assertEquals(Collections.singletonList(64L), got);
    }
}
