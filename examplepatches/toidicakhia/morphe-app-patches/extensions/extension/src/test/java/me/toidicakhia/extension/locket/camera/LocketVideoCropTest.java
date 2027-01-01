/*
 * Copyright (C) 2026 toidicakhia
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
// Tests for LocketVideoCrop BitratePlan atomic consumption.

package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;

class LocketVideoCropTest {

    @AfterEach
    void clearPendingPlan() throws Exception {
        setPendingPlan(null);
    }

    @Test
    void consumesVideoAndAudioBitrateExactlyOnceThenClearsPlan() throws Exception {
        stageTestPlan(1_500_000, 192_000);

        assertEquals(1_500_000, LocketVideoCrop.consumePendingBitrateBps());
        assertEquals(0, LocketVideoCrop.consumePendingBitrateBps());
        assertNotNull(getPendingPlan());

        assertEquals(192_000, LocketVideoCrop.consumePendingAudioBitrateBps());
        assertEquals(0, LocketVideoCrop.consumePendingAudioBitrateBps());
        assertNull(getPendingPlan());
    }

    @Test
    void concurrentConsumptionGrantsEachTrackAtMostOnce() throws Exception {
        int threadsPerTrack = 8;
        ExecutorService pool = Executors.newFixedThreadPool(threadsPerTrack * 2);
        try {
            for (int round = 0; round < 50; round++) {
                stageTestPlan(2_000_000, 128_000);
                CountDownLatch start = new CountDownLatch(1);
                AtomicInteger videoWins = new AtomicInteger();
                AtomicInteger audioWins = new AtomicInteger();
                List<Future<?>> futures = new ArrayList<>();

                for (int i = 0; i < threadsPerTrack; i++) {
                    futures.add(pool.submit(() -> {
                        start.await();
                        int bps = LocketVideoCrop.consumePendingBitrateBps();
                        if (bps == 2_000_000) {
                            videoWins.incrementAndGet();
                        } else {
                            assertEquals(0, bps);
                        }
                        return null;
                    }));
                    futures.add(pool.submit(() -> {
                        start.await();
                        int bps = LocketVideoCrop.consumePendingAudioBitrateBps();
                        if (bps == 128_000) {
                            audioWins.incrementAndGet();
                        } else {
                            assertEquals(0, bps);
                        }
                        return null;
                    }));
                }

                start.countDown();
                for (Future<?> future : futures) {
                    future.get(10, TimeUnit.SECONDS);
                }

                assertEquals(1, videoWins.get(), "Video bitrate must be consumed exactly once");
                assertEquals(1, audioWins.get(), "Audio bitrate must be consumed exactly once");
                assertNull(getPendingPlan(), "Plan must be cleared after both tracks are consumed");
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void targetSizeForDurationMsCoversEdgeDurations() {
        assertEquals(720, LocketVideoCrop.targetSizeForDurationMs(0L));
        assertEquals(720, LocketVideoCrop.targetSizeForDurationMs(1_000L));
        assertEquals(720, LocketVideoCrop.targetSizeForDurationMs(10_000L));
        assertEquals(480, LocketVideoCrop.targetSizeForDurationMs(60_000L));
        assertEquals(176, LocketVideoCrop.targetSizeForDurationMs(86_400_001L));
    }

    @Test
    void computeAdaptiveBitratesKeepsClipsWithinBudgetUpToSixtySeconds() {
        long[] durationsMs = {0L, 1_000L, 10_000L, 60_000L};
        long[] audioInputsBps = {0L, 256_000L, 512_000L};

        for (long durationMs : durationsMs) {
            long effectiveMs = Math.max(durationMs, 1_000L);
            for (long audioInputBps : audioInputsBps) {
                LocketVideoCrop.BitrateRates rates =
                        LocketVideoCrop.computeAdaptiveBitrates(durationMs, audioInputBps);
                assertTrue(rates.videoBps >= 50_000 && rates.videoBps <= 8_000_000,
                        "Video bitrate out of bounds for " + durationMs + " ms");
                if (audioInputBps == 0L) {
                    assertEquals(0, rates.audioBps);
                } else {
                    assertTrue(rates.audioBps >= 64_000 && rates.audioBps <= audioInputBps,
                            "Audio bitrate out of bounds for " + durationMs + " ms");
                }

                long videoBytes = ((long) rates.videoBps * effectiveMs) / 8_000L;
                long audioBytes = (((long) rates.audioBps * effectiveMs) / 8_000L) * 105L / 100L;
                long totalEstimatedBytes = videoBytes + audioBytes + 80_000L;
                assertTrue(totalEstimatedBytes <= 5_600_000L,
                        "Estimated size " + totalEstimatedBytes + " exceeds 5.6 MB budget for "
                                + durationMs + " ms at audio " + audioInputBps);
            }
        }

        LocketVideoCrop.BitrateRates overMaxWithAudio =
                LocketVideoCrop.computeAdaptiveBitrates(86_400_001L, 256_000L);
        assertEquals(50_000, overMaxWithAudio.videoBps);
        assertEquals(64_000, overMaxWithAudio.audioBps);

        LocketVideoCrop.BitrateRates overMaxSilent =
                LocketVideoCrop.computeAdaptiveBitrates(86_400_001L, 0L);
        assertEquals(50_000, overMaxSilent.videoBps);
        assertEquals(0, overMaxSilent.audioBps);
    }

    @Test
    void capBitrateForSizeKeepsShortClipBitratesSaneForSmallOutputs() {
        assertEquals(2_488_320, LocketVideoCrop.capBitrateForSize(8_000_000, 576));
        assertEquals(3_888_000, LocketVideoCrop.capBitrateForSize(8_000_000, 720));
        assertEquals(1_728_000, LocketVideoCrop.capBitrateForSize(8_000_000, 480));
        assertEquals(1_156_716, LocketVideoCrop.capBitrateForSize(1_156_716, 576));
        assertEquals(232_320, LocketVideoCrop.capBitrateForSize(1_200_000, 176));
        assertEquals(8_000_000, LocketVideoCrop.capBitrateForSize(8_000_000, 0));
        assertEquals(1_000_000, LocketVideoCrop.capBitrateForSize(1_000_000, 0));
        assertEquals(50_000, LocketVideoCrop.capBitrateForSize(50_000, 176));
    }

    @Test
    void resolveMaxEdgeForBitrateMapsAllResolutionTiers() {
        assertEquals(0, LocketVideoCrop.resolveMaxEdgeForBitrate(0));
        assertEquals(0, LocketVideoCrop.resolveMaxEdgeForBitrate(1_600_001));
        assertEquals(720, LocketVideoCrop.resolveMaxEdgeForBitrate(1_600_000));
        assertEquals(720, LocketVideoCrop.resolveMaxEdgeForBitrate(850_001));
        assertEquals(576, LocketVideoCrop.resolveMaxEdgeForBitrate(850_000));
        assertEquals(480, LocketVideoCrop.resolveMaxEdgeForBitrate(520_000));
        assertEquals(368, LocketVideoCrop.resolveMaxEdgeForBitrate(360_000));
        assertEquals(256, LocketVideoCrop.resolveMaxEdgeForBitrate(250_000));
        assertEquals(176, LocketVideoCrop.resolveMaxEdgeForBitrate(120_000));
        assertEquals(176, LocketVideoCrop.resolveMaxEdgeForBitrate(50_000));
    }

    @Test
    void coerceValueConvertsNumbersAndBooleans() {
        assertNull(LocketVideoCrop.coerceValue(null, int.class));
        assertEquals("keep", LocketVideoCrop.coerceValue("keep", String.class));
        assertEquals(Boolean.TRUE, LocketVideoCrop.coerceValue(1, boolean.class));
        assertEquals(Boolean.FALSE, LocketVideoCrop.coerceValue(0, boolean.class));
        assertEquals(1, LocketVideoCrop.coerceValue(Boolean.TRUE, int.class));
        assertEquals(0, LocketVideoCrop.coerceValue(Boolean.FALSE, int.class));
        assertEquals(42, LocketVideoCrop.coerceValue(42L, int.class));
        assertEquals(42L, LocketVideoCrop.coerceValue(42, long.class));
        assertEquals(12.5f, LocketVideoCrop.coerceValue(12.5d, float.class));
        assertEquals(12.5d, LocketVideoCrop.coerceValue(12.5f, double.class));
    }

    private static void stageTestPlan(int videoBps, int audioBps) throws Exception {
        Class<?> planClass = Reflect.loadClass("me.toidicakhia.extension.locket.camera.LocketVideoCrop$BitratePlan");
        ReflectConstructor ctor = Reflect.constructor(planClass, int.class, int.class, long.class);
        Object plan = ctor.newInstance(
                videoBps, audioBps, System.nanoTime() / 1_000_000L);
        setPendingPlan(plan);
    }

    private static void setPendingPlan(Object plan) throws Exception {
        ReflectField field = Reflect.declaredField(LocketVideoCrop.class, "pendingPlan");
        field.set(null, plan);
    }

    private static Object getPendingPlan() throws Exception {
        ReflectField field = Reflect.declaredField(LocketVideoCrop.class, "pendingPlan");
        return field.get(null);
    }
}
