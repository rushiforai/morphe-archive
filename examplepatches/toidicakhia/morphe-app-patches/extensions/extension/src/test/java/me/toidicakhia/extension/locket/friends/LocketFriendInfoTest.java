/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.friends;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Pure-JVM tests for LocketFriendInfo's debounced layout-scan scheduler.
 */
class LocketFriendInfoTest {

    private static final class FakeScheduler implements LocketFriendInfo.Scheduler {
        long nowMs;
        Runnable scheduled;
        long dueAtMs = -1L;
        int removeCalls;
        int postCalls;

        @Override
        public void removeCallbacks(Runnable runnable) {
            removeCalls++;
            if (scheduled == runnable) {
                scheduled = null;
                dueAtMs = -1L;
            }
        }

        @Override
        public void postDelayed(Runnable runnable, long delayMs) {
            postCalls++;
            scheduled = runnable;
            dueAtMs = nowMs + delayMs;
        }

        void advanceBy(long deltaMs) {
            nowMs += deltaMs;
            if (scheduled != null && nowMs >= dueAtMs) {
                Runnable toRun = scheduled;
                scheduled = null;
                dueAtMs = -1L;
                toRun.run();
            }
        }
    }

    @Test
    void continuousSwipeLayoutPassesTriggerZeroScansMidDragAndOneAfterSettle() {
        FakeScheduler scheduler = new FakeScheduler();
        AtomicInteger scans = new AtomicInteger();
        LocketFriendInfo.ScanDebouncer debouncer = new LocketFriendInfo.ScanDebouncer(
                scheduler, LocketFriendInfo.LAYOUT_SCAN_DEBOUNCE_MS, scans::incrementAndGet);

        assertEquals(250L, LocketFriendInfo.LAYOUT_SCAN_DEBOUNCE_MS);

        // Simulate 30 consecutive layout frames at 16ms (~480ms swipe).
        for (int frame = 0; frame < 30; frame++) {
            debouncer.onLayout();
            scheduler.advanceBy(16L);
            assertEquals(0, scans.get(), "No scan may fire mid-swipe on frame " + frame);
            assertTrue(debouncer.isPending());
        }

        // 233ms more -> total 249ms since last layout: still 0 scans.
        scheduler.advanceBy(233L);
        assertEquals(0, scans.get());

        // 1ms more -> 250ms since last layout: fires exactly once.
        scheduler.advanceBy(1L);
        assertEquals(1, scans.get());
        assertFalse(debouncer.isPending());
    }

    @Test
    void pauseCancelsPendingScanAndSuppressesUntilResume() {
        FakeScheduler scheduler = new FakeScheduler();
        AtomicInteger scans = new AtomicInteger();
        LocketFriendInfo.ScanDebouncer debouncer = new LocketFriendInfo.ScanDebouncer(
                scheduler, LocketFriendInfo.LAYOUT_SCAN_DEBOUNCE_MS, scans::incrementAndGet);

        debouncer.onLayout();
        assertTrue(debouncer.isPending());

        debouncer.onPause();
        assertTrue(debouncer.isPaused());
        assertFalse(debouncer.isPending());

        scheduler.advanceBy(500L);
        assertEquals(0, scans.get());

        // Layouts while paused are ignored.
        debouncer.onLayout();
        assertFalse(debouncer.isPending());
        scheduler.advanceBy(500L);
        assertEquals(0, scans.get());

        // Resuming allows subsequent layout passes to schedule normally.
        debouncer.onResume();
        assertFalse(debouncer.isPaused());
        debouncer.onLayout();
        scheduler.advanceBy(250L);
        assertEquals(1, scans.get());
    }

    @Test
    void cancelOnDetachOrDestroyPermanentlyStopsScans() {
        FakeScheduler scheduler = new FakeScheduler();
        AtomicInteger scans = new AtomicInteger();
        LocketFriendInfo.ScanDebouncer debouncer = new LocketFriendInfo.ScanDebouncer(
                scheduler, LocketFriendInfo.LAYOUT_SCAN_DEBOUNCE_MS, scans::incrementAndGet);

        debouncer.onLayout();
        debouncer.cancel();
        assertTrue(debouncer.isCancelled());
        assertFalse(debouncer.isPending());

        scheduler.advanceBy(500L);
        assertEquals(0, scans.get());

        debouncer.onResume();
        debouncer.onLayout();
        scheduler.advanceBy(500L);
        assertEquals(0, scans.get());
    }

    @Test
    void nullSafetyInHeadlessJvm() {
        LocketFriendInfo.install(null);
        LocketFriendInfo.ScanDebouncer debouncer =
                new LocketFriendInfo.ScanDebouncer(null, 250L, null);
        debouncer.onLayout();
        debouncer.onPause();
        debouncer.onResume();
        debouncer.cancel();
        assertFalse(debouncer.isPending());
    }
}
