/*
 * Copyright (C) 2026 toidicakhia
 * Copyright (C) 2026 RyuuseiAkira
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
package me.toidicakhia.extension.locket;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import me.toidicakhia.extension.locket.camera.LocketQuickSnap;
import me.toidicakhia.extension.locket.camera.LocketVolumeZoom;
import me.toidicakhia.extension.locket.debug.LocketCacheCleaner;
import me.toidicakhia.extension.locket.friends.LocketFriendExtras;
import me.toidicakhia.extension.locket.network.LocketDataSaver;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.spoof.LocketSpoofs;
import me.toidicakhia.extension.locket.widget.LocketWidgetPause;

public class LocketRuntimeModulesTest {

    private static final String[] PATCH_IDS = {
            "widgetPause",
            "friendNickname",
            "friendLastSend",
            "streakSpoof",
            "timeSpoof",
            "locationSpoof",
            "dataSaver",
            "quickSnap"
    };

    private InMemorySharedPreferences prefs;

    @BeforeEach
    void setUp() throws Exception {
        prefs = new InMemorySharedPreferences();
        resetSettingsState(prefs);
        LocketQuickSnap.resetForTest();
    }

    @AfterEach
    void tearDown() throws Exception {
        LocketQuickSnap.resetForTest();
        resetSettingsState(null);
    }

    // ------------------------------------------------------------------
    // 1. LocketWidgetPause
    // ------------------------------------------------------------------

    @Test
    void widgetPauseNightWindowOvernightDaytimeAndEqualBounds() {
        // Overnight wrap: 23:00 -> 06:00
        assertTrue(LocketWidgetPause.isInNightWindow(23, 23, 6));
        assertTrue(LocketWidgetPause.isInNightWindow(0, 23, 6));
        assertTrue(LocketWidgetPause.isInNightWindow(2, 23, 6));
        assertTrue(LocketWidgetPause.isInNightWindow(5, 23, 6));
        assertFalse(LocketWidgetPause.isInNightWindow(6, 23, 6));
        assertFalse(LocketWidgetPause.isInNightWindow(12, 23, 6));
        assertFalse(LocketWidgetPause.isInNightWindow(22, 23, 6));

        // Daytime window: 09:00 -> 17:00
        assertFalse(LocketWidgetPause.isInNightWindow(8, 9, 17));
        assertTrue(LocketWidgetPause.isInNightWindow(9, 9, 17));
        assertTrue(LocketWidgetPause.isInNightWindow(12, 9, 17));
        assertTrue(LocketWidgetPause.isInNightWindow(16, 9, 17));
        assertFalse(LocketWidgetPause.isInNightWindow(17, 9, 17));
        assertFalse(LocketWidgetPause.isInNightWindow(23, 9, 17));

        // Equal start == end disables the window
        assertFalse(LocketWidgetPause.isInNightWindow(23, 23, 23));
        assertFalse(LocketWidgetPause.isInNightWindow(0, 23, 23));
        assertFalse(LocketWidgetPause.isInNightWindow(0, 0, 0));

        // Master pause disables widget pause deferral
        LocketSettings.setPausedForTest(true);
        assertFalse(LocketWidgetPause.shouldPauseNow(null));
        assertEquals(300_000L, LocketWidgetPause.effectiveRefreshIntervalMs(null, 300_000L));
    }

    // ------------------------------------------------------------------
    // 2. LocketFriendExtras
    // ------------------------------------------------------------------

    @Test
    void friendExtrasConcurrentWritesPreserveAllEntries() throws Exception {
        LocketSettings.markFriendNicknamePatchApplied();
        LocketSettings.markFriendLastSendPatchApplied();

        int threads = 8;
        int perThread = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            final int worker = t;
            futures.add(pool.submit(() -> {
                ready.countDown();
                try {
                    start.await(5, TimeUnit.SECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                for (int i = 0; i < perThread; i++) {
                    String key = "friend_" + worker + "_" + i;
                    long ts = 1_700_000_000_000L + (worker * 100L) + i;
                    LocketFriendExtras.recordFriendMoment(null, key, "Name " + key, ts);
                    LocketFriendExtras.setNickname(null, key, "Nick " + key);
                }
            }));
        }

        assertTrue(ready.await(5, TimeUnit.SECONDS));
        start.countDown();
        for (Future<?> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        pool.shutdownNow();

        JSONObject lastSendObj = new JSONObject(LocketSettings.getFriendLastSendJson());
        JSONObject nickObj = new JSONObject(LocketSettings.getFriendNicknamesJson());
        int expectedTotal = threads * perThread;
        assertEquals(expectedTotal, lastSendObj.length());
        assertEquals(expectedTotal, nickObj.length());

        for (int t = 0; t < threads; t++) {
            for (int i = 0; i < perThread; i++) {
                String key = "friend_" + t + "_" + i;
                long expectedTs = 1_700_000_000_000L + (t * 100L) + i;
                assertEquals(expectedTs, lastSendObj.getJSONObject(key).getLong("ts"));
                assertEquals("Nick " + key, LocketFriendExtras.resolveDisplayName(key, "Orig"));
            }
        }

        // Older timestamp must not overwrite a newer recorded moment
        LocketFriendExtras.recordFriendMoment(null, "friend_0_0", "Older", 1_600_000_000_000L);
        JSONObject afterOlder = new JSONObject(LocketSettings.getFriendLastSendJson());
        assertEquals(1_700_000_000_000L, afterOlder.getJSONObject("friend_0_0").getLong("ts"));
    }

    @Test
    void friendExtrasResolveDisplayNameCacheInvalidatesWhenRawJsonChanges() {
        LocketSettings.markFriendNicknamePatchApplied();

        LocketSettings.setFriendNicknamesJson(null, "{\"u1\":\"Buddy\"}");
        assertEquals("Buddy", LocketFriendExtras.resolveDisplayName("u1", "Alice"));
        assertEquals("Alice", LocketFriendExtras.resolveDisplayName("u2", "Alice"));

        // Mutate raw JSON directly without calling setNickname -> cache must invalidate
        LocketSettings.setFriendNicknamesJson(null, "{\"u1\":\"Bestie\",\"Alice\":\"Ali\"}");
        assertEquals("Bestie", LocketFriendExtras.resolveDisplayName("u1", "Alice"));
        assertEquals("Ali", LocketFriendExtras.resolveDisplayName("u2", "Alice"));

        // Clear JSON -> returns original name
        LocketSettings.setFriendNicknamesJson(null, "{}");
        assertEquals("Alice", LocketFriendExtras.resolveDisplayName("u1", "Alice"));

        // Malformed JSON degrades cleanly to original name
        LocketSettings.setFriendNicknamesJson(null, "{not-valid-json");
        assertEquals("Alice", LocketFriendExtras.resolveDisplayName("u1", "Alice"));

        // Master pause or unapplied bypasses nickname resolution
        LocketSettings.setFriendNicknamesJson(null, "{\"u1\":\"Bestie\"}");
        LocketSettings.setPausedForTest(true);
        assertEquals("Alice", LocketFriendExtras.resolveDisplayName("u1", "Alice"));
        LocketSettings.setPausedForTest(false);
        LocketSettings.unmarkApplied("friendNickname");
        assertEquals("Alice", LocketFriendExtras.resolveDisplayName("u1", "Alice"));
    }

    // ------------------------------------------------------------------
    // 3. LocketSpoofs
    // ------------------------------------------------------------------

    @Test
    void spoofsStreakCountAndNowMillisRespectFlagsAndPause() {
        // Unapplied -> passthrough
        assertEquals(12.0, LocketSpoofs.spoofStreakCount(12.0));

        LocketSettings.markStreakSpoofPatchApplied();
        LocketSettings.STREAK_SPOOF_ENABLED.set(prefs, true);
        LocketSettings.STREAK_SPOOF_DAYS.set(prefs, 365);
        assertEquals(365.0, LocketSpoofs.spoofStreakCount(12.0));

        // Zero days -> original
        LocketSettings.STREAK_SPOOF_DAYS.set(prefs, 0);
        assertEquals(12.0, LocketSpoofs.spoofStreakCount(12.0));

        // Paused -> original
        LocketSettings.STREAK_SPOOF_DAYS.set(prefs, 365);
        LocketSettings.setPausedForTest(true);
        assertEquals(12.0, LocketSpoofs.spoofStreakCount(12.0));
        LocketSettings.setPausedForTest(false);

        // Disabled -> original
        LocketSettings.STREAK_SPOOF_ENABLED.set(prefs, false);
        assertEquals(12.0, LocketSpoofs.spoofStreakCount(12.0));

        // Time spoof
        long before = System.currentTimeMillis();
        long liveUnapplied = LocketSpoofs.nowMillis();
        long after = System.currentTimeMillis();
        assertTrue(liveUnapplied >= before && liveUnapplied <= after);

        long spoofedTs = 1_700_000_000_000L;
        LocketSettings.markTimeSpoofPatchApplied();
        LocketSettings.TIME_SPOOF_ENABLED.set(prefs, true);
        LocketSettings.TIME_SPOOF_MILLIS.set(prefs, spoofedTs);
        assertEquals(spoofedTs, LocketSpoofs.nowMillis());

        LocketSettings.setPausedForTest(true);
        assertTrue(LocketSpoofs.nowMillis() >= before);
        LocketSettings.setPausedForTest(false);

        LocketSettings.TIME_SPOOF_MILLIS.set(prefs, 0L);
        assertTrue(LocketSpoofs.nowMillis() >= before);
    }

    @Test
    void spoofsLongStreakCountRespectsFlagsAndPause() {
        // Unapplied -> passthrough
        assertEquals(12L, LocketSpoofs.spoofStreakCount(12L));
        assertEquals(0L, LocketSpoofs.spoofStreakCount(0L));

        LocketSettings.markStreakSpoofPatchApplied();
        LocketSettings.STREAK_SPOOF_ENABLED.set(prefs, true);
        LocketSettings.STREAK_SPOOF_DAYS.set(prefs, 777);
        assertEquals(777L, LocketSpoofs.spoofStreakCount(12L));
        assertEquals(777L, LocketSpoofs.spoofStreakCount(0L));

        // Zero days -> original
        LocketSettings.STREAK_SPOOF_DAYS.set(prefs, 0);
        assertEquals(12L, LocketSpoofs.spoofStreakCount(12L));
        assertEquals(0L, LocketSpoofs.spoofStreakCount(0L));

        // Paused -> original
        LocketSettings.STREAK_SPOOF_DAYS.set(prefs, 777);
        LocketSettings.setPausedForTest(true);
        assertEquals(12L, LocketSpoofs.spoofStreakCount(12L));
        LocketSettings.setPausedForTest(false);

        // Disabled -> original
        LocketSettings.STREAK_SPOOF_ENABLED.set(prefs, false);
        assertEquals(12L, LocketSpoofs.spoofStreakCount(12L));
    }

    @Test
    void spoofsWrapLocationConsumerProxyContractAndExceptionUnwrapping() throws Exception {
        FakeLocationConsumer raw = new FakeLocationConsumer("gps-listener");

        // Null / inactive / no-interface passthrough
        assertNull(LocketSpoofs.wrapLocationConsumer(null));
        assertSame(raw, LocketSpoofs.wrapLocationConsumer(raw));

        LocketSettings.markLocationSpoofPatchApplied();
        LocketSettings.LOCATION_SPOOF_ENABLED.set(prefs, true);

        Object noIface = new Object();
        assertSame(noIface, LocketSpoofs.wrapLocationConsumer(noIface));

        Object wrappedObj = LocketSpoofs.wrapLocationConsumer(raw);
        assertNotSame(raw, wrappedObj);
        assertTrue(Proxy.isProxyClass(wrappedObj.getClass()));
        assertTrue(wrappedObj instanceof TestConsumer);

        TestConsumer wrapped = (TestConsumer) wrappedObj;

        // equals / hashCode / toString
        assertTrue(wrapped.equals(wrapped));
        assertFalse(wrapped.equals(raw));
        assertFalse(wrapped.equals(null));
        assertEquals(System.identityHashCode(wrapped), wrapped.hashCode());
        assertEquals("SpoofConsumer(" + raw + ")", wrapped.toString());

        // Normal delegation
        assertEquals("handled:hello", wrapped.accept("hello"));

        // Unchecked InvocationTargetException unwrapping
        IllegalStateException runtimeBoom = assertThrows(
                IllegalStateException.class, wrapped::throwRuntime);
        assertEquals("runtime-boom", runtimeBoom.getMessage());

        // Checked InvocationTargetException unwrapping
        TestCheckedException checkedBoom = assertThrows(
                TestCheckedException.class, wrapped::throwChecked);
        assertEquals("checked-boom", checkedBoom.getMessage());

        // Paused -> returns unwrapped consumer
        LocketSettings.setPausedForTest(true);
        assertSame(raw, LocketSpoofs.wrapLocationConsumer(raw));
    }

    // ------------------------------------------------------------------
    // 4. LocketDataSaver
    // ------------------------------------------------------------------

    @Test
    void dataSaverApplyConfigConstantsActiveOffPausedAndUnapplied() {
        assertDoesNotThrow(() -> LocketDataSaver.applyConfigConstants(null));

        // Unapplied (even if preference true) -> untouched
        LocketSettings.DATA_SAVER.set(prefs, true);
        Map<String, String> unapplied = new LinkedHashMap<>();
        unapplied.put("existing", "1");
        LocketDataSaver.applyConfigConstants(unapplied);
        assertEquals(1, unapplied.size());
        assertEquals("1", unapplied.get("existing"));

        // Active (applied + enabled + not paused) -> applies all 3 keys
        LocketSettings.markDataSaverPatchApplied();
        Map<String, String> active = new LinkedHashMap<>();
        active.put("existing", "1");
        LocketDataSaver.applyConfigConstants(active);
        assertEquals("1", active.get("existing"));
        assertEquals("true", active.get("android_upload_use_webp_thumbnail"));
        assertEquals("480", active.get("android_upload_thumbnail_image_size"));
        assertEquals("0.55", active.get("android_upload_thumbnail_image_quality"));

        // Paused -> untouched
        LocketSettings.setPausedForTest(true);
        Map<String, String> paused = new LinkedHashMap<>();
        LocketDataSaver.applyConfigConstants(paused);
        assertTrue(paused.isEmpty());
        LocketSettings.setPausedForTest(false);

        // OFF (applied + disabled) -> untouched
        LocketSettings.DATA_SAVER.set(prefs, false);
        Map<String, String> disabled = new LinkedHashMap<>();
        LocketDataSaver.applyConfigConstants(disabled);
        assertTrue(disabled.isEmpty());
    }

    // ------------------------------------------------------------------
    // 5. LocketCacheCleaner
    // ------------------------------------------------------------------

    @Test
    void cacheCleanerDirSizeDeleteChildrenSafetyAndFormatBytes(@TempDir Path tempDir) throws Exception {
        File siblingGuard = tempDir.resolve("prefs.xml").toFile();
        Files.write(siblingGuard.toPath(), new byte[77]);

        File cacheRoot = tempDir.resolve("cache").toFile();
        File nestedDir = new File(cacheRoot, "images/thumbs");
        assertTrue(nestedDir.mkdirs());
        File f1 = new File(cacheRoot, "top.bin");
        File f2 = new File(cacheRoot, "images/mid.bin");
        File f3 = new File(nestedDir, "leaf.bin");
        Files.write(f1.toPath(), new byte[50]);
        Files.write(f2.toPath(), new byte[100]);
        Files.write(f3.toPath(), new byte[250]);

        assertEquals(0L, LocketCacheCleaner.dirSize(null));
        assertEquals(0L, LocketCacheCleaner.dirSize(new File(tempDir.toFile(), "missing")));
        assertEquals(50L, LocketCacheCleaner.dirSize(f1));
        assertEquals(400L, LocketCacheCleaner.dirSize(cacheRoot));

        // deleteChildren clears nested contents without deleting cacheRoot or sibling files
        LocketCacheCleaner.deleteChildren(cacheRoot);
        assertTrue(cacheRoot.exists());
        assertTrue(cacheRoot.isDirectory());
        assertEquals(0L, LocketCacheCleaner.dirSize(cacheRoot));
        assertTrue(siblingGuard.exists());
        assertEquals(77L, siblingGuard.length());

        // Safe no-ops on null, regular file, and nonexistent directory
        assertDoesNotThrow(() -> LocketCacheCleaner.deleteChildren(null));
        assertDoesNotThrow(() -> LocketCacheCleaner.deleteChildren(siblingGuard));
        assertTrue(siblingGuard.exists());
        assertDoesNotThrow(() -> LocketCacheCleaner.deleteChildren(new File(tempDir.toFile(), "missing")));

        // formatBytes boundaries
        assertEquals("0 B", LocketCacheCleaner.formatBytes(0L));
        assertEquals("512 B", LocketCacheCleaner.formatBytes(512L));
        assertEquals("1023 B", LocketCacheCleaner.formatBytes(1023L));
        assertEquals("1.0 KB", LocketCacheCleaner.formatBytes(1024L));
        assertEquals("1.5 KB", LocketCacheCleaner.formatBytes(1536L));
        assertEquals("1.00 MB", LocketCacheCleaner.formatBytes(1024L * 1024L));
        assertEquals("2.50 MB", LocketCacheCleaner.formatBytes(2_621_440L));
    }

    // ------------------------------------------------------------------
    // 6. LocketVolumeZoom
    // ------------------------------------------------------------------

    @Test
    void volumeZoomNextAndPrevStopClampingAndStepping() {
        float[] stops = new float[]{0.5f, 1f, 2f, 3f};

        // Full range [0.5, 3.0]: forward stepping + wrap
        assertEquals(1f, LocketVolumeZoom.nextStop(0.5f, 0.5f, 3f, stops), 0.001f);
        assertEquals(2f, LocketVolumeZoom.nextStop(1f, 0.5f, 3f, stops), 0.001f);
        assertEquals(3f, LocketVolumeZoom.nextStop(2f, 0.5f, 3f, stops), 0.001f);
        assertEquals(0.5f, LocketVolumeZoom.nextStop(3f, 0.5f, 3f, stops), 0.001f);
        assertEquals(2f, LocketVolumeZoom.nextStop(1.4f, 0.5f, 3f, stops), 0.001f);
        assertEquals(0.5f, LocketVolumeZoom.nextStop(Float.NaN, 0.5f, 3f, stops), 0.001f);

        // Full range [0.5, 3.0]: reverse stepping + wrap
        assertEquals(2f, LocketVolumeZoom.prevStop(3f, 0.5f, 3f, stops), 0.001f);
        assertEquals(1f, LocketVolumeZoom.prevStop(2f, 0.5f, 3f, stops), 0.001f);
        assertEquals(0.5f, LocketVolumeZoom.prevStop(1f, 0.5f, 3f, stops), 0.001f);
        assertEquals(3f, LocketVolumeZoom.prevStop(0.5f, 0.5f, 3f, stops), 0.001f);
        assertEquals(1f, LocketVolumeZoom.prevStop(1.4f, 0.5f, 3f, stops), 0.001f);
        assertEquals(3f, LocketVolumeZoom.prevStop(Float.NaN, 0.5f, 3f, stops), 0.001f);

        // Clamped range [1.0, 2.0]: 0.5x and 3.0x excluded
        assertEquals(2f, LocketVolumeZoom.nextStop(1f, 1f, 2f, stops), 0.001f);
        assertEquals(1f, LocketVolumeZoom.nextStop(2f, 1f, 2f, stops), 0.001f);
        assertEquals(1f, LocketVolumeZoom.nextStop(0.5f, 1f, 2f, stops), 0.001f);
        assertEquals(1f, LocketVolumeZoom.prevStop(2f, 1f, 2f, stops), 0.001f);
        assertEquals(2f, LocketVolumeZoom.prevStop(1f, 1f, 2f, stops), 0.001f);
        assertEquals(2f, LocketVolumeZoom.prevStop(3f, 1f, 2f, stops), 0.001f);

        // Unknown hardware bounds (0, 0) allow all configured stops
        assertEquals(3f, LocketVolumeZoom.nextStop(2f, 0f, 0f, stops), 0.001f);
        assertEquals(0.5f, LocketVolumeZoom.prevStop(1f, 0f, 0f, stops), 0.001f);

        // No stops in range or empty/null stops -> NaN
        assertTrue(Float.isNaN(LocketVolumeZoom.nextStop(1f, 5f, 10f, stops)));
        assertTrue(Float.isNaN(LocketVolumeZoom.prevStop(1f, 5f, 10f, stops)));
        assertTrue(Float.isNaN(LocketVolumeZoom.nextStop(1f, 0.5f, 3f, new float[0])));
        assertTrue(Float.isNaN(LocketVolumeZoom.prevStop(1f, 0.5f, 3f, null)));
    }

    // ------------------------------------------------------------------
    // 7. LocketQuickSnap
    // ------------------------------------------------------------------

    @Test
    void quickSnapCancelWithinWindowAndReviewClosedSkipsDispatch() {
        LocketSettings.markQuickSnapPatchApplied();
        LocketSettings.QUICK_SNAP.set(prefs, true);

        AtomicInteger reactorCalls = new AtomicInteger();
        FakeSendReactor reactor = new FakeSendReactor(reactorCalls);
        // Non-kind-3 is ignored
        LocketQuickSnap.captureSendReactor(reactor, null, null, null, null, null, (byte) 2);
        // Kind 3 captures reactor
        LocketQuickSnap.captureSendReactor(reactor, null, null, null, null, null, (byte) 3);

        AtomicReference<Runnable> pending = new AtomicReference<>();
        AtomicInteger scheduleCount = new AtomicInteger();
        AtomicInteger cancelCount = new AtomicInteger();
        AtomicLong lastDelay = new AtomicLong(-1L);

        LocketQuickSnap.setSchedulerForTest(new LocketQuickSnap.DispatchScheduler() {
            @Override
            public void schedule(Runnable runnable, long delayMs) {
                scheduleCount.incrementAndGet();
                lastDelay.set(delayMs);
                pending.set(runnable);
            }

            @Override
            public void cancel(Runnable runnable) {
                cancelCount.incrementAndGet();
                if (pending.get() == runnable) {
                    pending.set(null);
                }
            }
        });

        // wasReviewOpen == false -> direct dispatch skips send
        LocketQuickSnap.dispatchSendForTest();
        assertEquals(0, reactorCalls.get());

        // Fast photo capture (field g) is a camera flag, not an open review
        LocketQuickSnap.onCameraState(new FakeGl2(false, false, true));
        assertEquals(0, scheduleCount.get());

        // Open review -> schedules auto-send after 180ms
        LocketQuickSnap.onCameraState(new FakeGl2(true, false));
        assertEquals(1, scheduleCount.get());
        assertEquals(180L, lastDelay.get());
        Runnable capturedTask = pending.get();
        assertNotNull(capturedTask);

        // Repeated open state does not reschedule
        LocketQuickSnap.onCameraState(new FakeGl2(true, false));
        assertEquals(1, scheduleCount.get());

        // Closing review before 180ms cancels the pending callback
        int cancelsBeforeClose = cancelCount.get();
        LocketQuickSnap.onCameraState(new FakeGl2(false, false));
        assertTrue(cancelCount.get() > cancelsBeforeClose);
        assertNull(pending.get());

        // Even if the already-posted Runnable fires after close, wasReviewOpen == false blocks send
        capturedTask.run();
        assertEquals(0, reactorCalls.get());

        // Re-opening review (via videoReview, field n) and letting runnable fire while review stays open sends once
        LocketQuickSnap.onCameraState(new FakeGl2(false, true));
        assertEquals(2, scheduleCount.get());
        Runnable secondTask = pending.get();
        assertNotNull(secondTask);
        secondTask.run();
        assertEquals(1, reactorCalls.get());

        // Pausing cancels pending send and blocks dispatch
        LocketQuickSnap.onCameraState(new FakeGl2(false, false));
        LocketQuickSnap.onCameraState(new FakeGl2(true, false));
        Runnable thirdTask = pending.get();
        assertNotNull(thirdTask);
        LocketSettings.setPausedForTest(true);
        int cancelsBeforePause = cancelCount.get();
        LocketQuickSnap.onCameraState(new FakeGl2(true, false));
        assertTrue(cancelCount.get() > cancelsBeforePause);
        thirdTask.run();
        assertEquals(1, reactorCalls.get());
    }

    @Test
    void quickSnapImmediateSynchronousSchedulerDispatchesSend() {
        LocketSettings.markQuickSnapPatchApplied();
        LocketSettings.QUICK_SNAP.set(prefs, true);

        AtomicInteger reactorCalls = new AtomicInteger();
        FakeSendReactor reactor = new FakeSendReactor(reactorCalls);
        LocketQuickSnap.captureSendReactor(reactor, null, null, null, null, null, (byte) 3);

        AtomicInteger cancelCallbacks = new AtomicInteger();
        AtomicReference<Boolean> invokeOnCancel = new AtomicReference<>(Boolean.FALSE);
        LocketQuickSnap.setSchedulerForTest(new LocketQuickSnap.DispatchScheduler() {
            @Override
            public void schedule(Runnable runnable, long delayMs) {
                runnable.run();
            }

            @Override
            public void cancel(Runnable runnable) {
                cancelCallbacks.incrementAndGet();
                if (Boolean.TRUE.equals(invokeOnCancel.get())) {
                    // Simulate an already-dequeued runnable firing during cancel: must see wasReviewOpen == false.
                    runnable.run();
                }
            }
        });

        // Opening review executes runnable synchronously inside schedule(...) — must see wasReviewOpen == true.
        LocketQuickSnap.onCameraState(new FakeGl2(true, false));
        assertEquals(1, reactorCalls.get());

        // Closing review invokes cancel(...) after setting wasReviewOpen == false — racing runnable must NOT send.
        invokeOnCancel.set(Boolean.TRUE);
        int cancelsBeforeClose = cancelCallbacks.get();
        LocketQuickSnap.onCameraState(new FakeGl2(false, false));
        assertTrue(cancelCallbacks.get() > cancelsBeforeClose);
        assertEquals(1, reactorCalls.get());
    }

    // ------------------------------------------------------------------
    // Helpers & test doubles
    // ------------------------------------------------------------------

    private static void resetSettingsState(InMemorySharedPreferences preferences) throws Exception {
        LocketSettings.setPausedForTest(false);
        for (String id : PATCH_IDS) {
            LocketSettings.unmarkApplied(id);
        }
        Field appContext = LocketPreferences.class.getDeclaredField("appContext");
        appContext.setAccessible(true);
        appContext.set(null, null);

        Field cachedPreferences = LocketPreferences.class.getDeclaredField("cachedPreferences");
        cachedPreferences.setAccessible(true);
        cachedPreferences.set(null, preferences);
    }

    public static final class TestCheckedException extends Exception {
        TestCheckedException(String message) {
            super(message);
        }
    }

    public interface TestConsumer {
        String accept(Object value);

        void throwRuntime();

        void throwChecked() throws TestCheckedException;
    }

    private static final class FakeLocationConsumer implements TestConsumer {
        private final String label;

        FakeLocationConsumer(String label) {
            this.label = label;
        }

        @Override
        public String accept(Object value) {
            return "handled:" + value;
        }

        @Override
        public void throwRuntime() {
            throw new IllegalStateException("runtime-boom");
        }

        @Override
        public void throwChecked() throws TestCheckedException {
            throw new TestCheckedException("checked-boom");
        }

        @Override
        public String toString() {
            return label;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeGl2 {
        private final boolean a;
        private final boolean g;
        private final boolean n;

        FakeGl2(boolean review, boolean videoReview) {
            this(review, videoReview, false);
        }

        FakeGl2(boolean review, boolean videoReview, boolean fastPhotoCapture) {
            this.a = review;
            this.g = fastPhotoCapture;
            this.n = videoReview;
        }
    }

    @SuppressWarnings("unused")
    public static final class FakeSendReactor {
        private final AtomicInteger calls;

        FakeSendReactor(AtomicInteger calls) {
            this.calls = calls;
        }

        public void invoke() {
            calls.incrementAndGet();
        }
    }
}
