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
package me.toidicakhia.extension.locket.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LocketComposeBridgeTest {

    @BeforeEach
    void setUp() {
        LocketComposeBridge.resetForTest();
    }

    @AfterEach
    void tearDown() {
        LocketComposeBridge.resetForTest();
    }

    // -------------------------------------------------------------------------
    // Compose Size packed float decoding
    // -------------------------------------------------------------------------

    @Test
    void unpackFloatHighAndLowDecodeComposeSizeBits() {
        long packed = packFloatPair(1080.5f, 2400.25f);
        assertEquals(1080.5f, LocketComposeBridge.unpackFloatHigh(packed), 0f);
        assertEquals(2400.25f, LocketComposeBridge.unpackFloatLow(packed), 0f);

        long zero = packFloatPair(0f, 0f);
        assertEquals(0f, LocketComposeBridge.unpackFloatHigh(zero), 0f);
        assertEquals(0f, LocketComposeBridge.unpackFloatLow(zero), 0f);

        long negative = packFloatPair(-42.75f, -0.125f);
        assertEquals(-42.75f, LocketComposeBridge.unpackFloatHigh(negative), 0f);
        assertEquals(-0.125f, LocketComposeBridge.unpackFloatLow(negative), 0f);

        long inf = packFloatPair(Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY);
        assertEquals(Float.POSITIVE_INFINITY, LocketComposeBridge.unpackFloatHigh(inf));
        assertEquals(Float.NEGATIVE_INFINITY, LocketComposeBridge.unpackFloatLow(inf));

        long nan = packFloatPair(Float.NaN, 128f);
        assertTrue(Float.isNaN(LocketComposeBridge.unpackFloatHigh(nan)));
        assertEquals(128f, LocketComposeBridge.unpackFloatLow(nan), 0f);
    }

    // -------------------------------------------------------------------------
    // Zero-polling tick state (pure-JVM fallback + Lv3b-shaped stub)
    // -------------------------------------------------------------------------

    @Test
    void fallbackTickCounterStartsAtZeroAndIncrementsMonotonically() {
        assertEquals(0, LocketComposeBridge.observeCameraTick());
        LocketComposeBridge.notifyStateChanged();
        assertEquals(1, LocketComposeBridge.observeCameraTick());
        LocketComposeBridge.notifyStateChanged();
        LocketComposeBridge.notifyStateChanged();
        assertEquals(3, LocketComposeBridge.observeCameraTick());

        LocketComposeBridge.resetForTest();
        assertEquals(0, LocketComposeBridge.observeCameraTick());
    }

    @Test
    void snapshotTickStateObservesViaHAndUpdatesViaI() {
        FakeSnapshotIntState fakeV3b = new FakeSnapshotIntState(7);
        LocketComposeBridge.setTickStateForTest(fakeV3b);

        assertEquals(7, LocketComposeBridge.observeCameraTick());
        assertEquals(1, fakeV3b.readCount);
        assertEquals(0, fakeV3b.writeCount);

        LocketComposeBridge.notifyStateChanged();
        assertEquals(8, fakeV3b.value);
        assertEquals(1, fakeV3b.writeCount);
        assertEquals(8, LocketComposeBridge.observeCameraTick());
    }

    @Test
    void snapshotTickStateConcurrentNotificationsNeverLoseUpdates() throws Exception {
        FakeSnapshotIntState fakeV3b = new FakeSnapshotIntState(0);
        LocketComposeBridge.setTickStateForTest(fakeV3b);

        int threads = 8;
        int perThread = 50;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            pool.execute(() -> {
                ready.countDown();
                try {
                    start.await();
                    for (int i = 0; i < perThread; i++) {
                        LocketComposeBridge.notifyStateChanged();
                    }
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }

        assertTrue(ready.await(5, TimeUnit.SECONDS));
        start.countDown();
        assertTrue(done.await(5, TimeUnit.SECONDS));
        pool.shutdownNow();

        assertEquals(threads * perThread, LocketComposeBridge.observeCameraTick());
        assertEquals(threads * perThread, fakeV3b.writeCount);
    }

    @Test
    void invalidTestTickStateRejectedCleanly() {
        assertThrows(
                IllegalArgumentException.class,
                () -> LocketComposeBridge.setTickStateForTest(new Object())
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> LocketComposeBridge.setCameraTickStateForTest(new Object())
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> LocketComposeBridge.setHistoryTickStateForTest(new Object())
        );
        LocketComposeBridge.setTickStateForTest(null);
        LocketComposeBridge.setHistoryTickStateForTest(null);
        assertEquals(0, LocketComposeBridge.observeCameraTick());
        assertEquals(0, LocketComposeBridge.observeHistoryTick());
    }

    @Test
    void cameraAndHistoryTickChannelsAreStrictlyIsolated() {
        // 1. Pure-JVM fallback counters stay isolated across channels
        assertEquals(0, LocketComposeBridge.observeCameraTick());
        assertEquals(0, LocketComposeBridge.observeHistoryTick());

        LocketComposeBridge.notifyCameraChanged();
        LocketComposeBridge.notifyCameraChanged();
        assertEquals(2, LocketComposeBridge.observeCameraTick());
        assertEquals(0, LocketComposeBridge.observeHistoryTick());

        LocketComposeBridge.notifyHistoryChanged();
        assertEquals(2, LocketComposeBridge.observeCameraTick());
        assertEquals(1, LocketComposeBridge.observeHistoryTick());

        // Legacy notifyStateChanged advances both channels
        LocketComposeBridge.notifyStateChanged();
        assertEquals(3, LocketComposeBridge.observeCameraTick());
        assertEquals(2, LocketComposeBridge.observeHistoryTick());

        // 2. Independent Lv3b-shaped snapshot states stay isolated across channels
        LocketComposeBridge.resetForTest();
        FakeSnapshotIntState cameraState = new FakeSnapshotIntState(10);
        FakeSnapshotIntState historyState = new FakeSnapshotIntState(20);
        LocketComposeBridge.setCameraTickStateForTest(cameraState);
        LocketComposeBridge.setHistoryTickStateForTest(historyState);

        assertEquals(10, LocketComposeBridge.observeCameraTick());
        assertEquals(20, LocketComposeBridge.observeHistoryTick());
        assertEquals(1, cameraState.readCount);
        assertEquals(1, historyState.readCount);

        LocketComposeBridge.notifyCameraChanged();
        assertEquals(11, cameraState.value);
        assertEquals(1, cameraState.writeCount);
        assertEquals(20, historyState.value);
        assertEquals(0, historyState.writeCount);

        LocketComposeBridge.notifyHistoryChanged();
        assertEquals(11, cameraState.value);
        assertEquals(1, cameraState.writeCount);
        assertEquals(21, historyState.value);
        assertEquals(1, historyState.writeCount);
    }

    @Test
    void coalescedDispatcherTurnsBurstIntoSingleDeferredFlushPerChannel() {
        FakeSnapshotIntState cameraState = new FakeSnapshotIntState(0);
        FakeSnapshotIntState historyState = new FakeSnapshotIntState(0);
        LocketComposeBridge.setCameraTickStateForTest(cameraState);
        LocketComposeBridge.setHistoryTickStateForTest(historyState);

        List<Runnable> postedQueue = new ArrayList<>();
        LocketComposeBridge.setMainThreadPosterForTest(action -> {
            postedQueue.add(action);
            return true;
        });

        // Rapid burst of 20 camera notifications -> ZERO synchronous Lv3b writes, 1 queued flush
        for (int i = 0; i < 20; i++) {
            LocketComposeBridge.notifyCameraChanged();
        }
        assertEquals(0, cameraState.value);
        assertEquals(0, cameraState.writeCount);
        assertEquals(1, postedQueue.size());

        // Rapid burst of 15 history notifications -> independent coalesced flush, 0 sync writes
        for (int i = 0; i < 15; i++) {
            LocketComposeBridge.notifyHistoryChanged();
        }
        assertEquals(0, historyState.value);
        assertEquals(0, historyState.writeCount);
        assertEquals(2, postedQueue.size());

        // Combined notifyStateChanged while both are already pending -> still coalesced (no extra posts)
        LocketComposeBridge.notifyStateChanged();
        assertEquals(2, postedQueue.size());
        assertEquals(0, cameraState.writeCount);
        assertEquals(0, historyState.writeCount);

        // Drain queued runnables -> exactly 1 increment on camera and 1 increment on history
        List<Runnable> batch = new ArrayList<>(postedQueue);
        postedQueue.clear();
        for (Runnable r : batch) {
            r.run();
        }
        assertEquals(1, cameraState.value);
        assertEquals(1, cameraState.writeCount);
        assertEquals(1, historyState.value);
        assertEquals(1, historyState.writeCount);

        // Subsequent notification after flush schedules a fresh coalesced flush cleanly
        LocketComposeBridge.notifyCameraChanged();
        LocketComposeBridge.notifyCameraChanged();
        assertEquals(1, postedQueue.size());
        assertEquals(1, cameraState.value);
        postedQueue.remove(0).run();
        assertEquals(2, cameraState.value);
        assertEquals(2, cameraState.writeCount);
        assertEquals(1, historyState.value);
        assertEquals(1, historyState.writeCount);
    }

    @Test
    void settingsTickIncrementsAndCoalescesOnNotifySettingsChanged() {
        // 1. Pure-JVM fallback counter increments and stays isolated from camera/history
        assertEquals(0, LocketComposeBridge.observeSettingsTick());
        assertEquals(0, LocketComposeBridge.observeCameraTick());
        assertEquals(0, LocketComposeBridge.observeHistoryTick());

        LocketComposeBridge.notifySettingsChanged();
        assertEquals(1, LocketComposeBridge.observeSettingsTick());
        assertEquals(0, LocketComposeBridge.observeCameraTick());
        assertEquals(0, LocketComposeBridge.observeHistoryTick());

        LocketComposeBridge.notifyCameraChanged();
        LocketComposeBridge.notifyHistoryChanged();
        LocketComposeBridge.notifyStateChanged();
        assertEquals(1, LocketComposeBridge.observeSettingsTick());

        LocketComposeBridge.resetForTest();
        assertEquals(0, LocketComposeBridge.observeSettingsTick());

        // 2. Invalid test tick state rejected cleanly
        assertThrows(
                IllegalArgumentException.class,
                () -> LocketComposeBridge.setSettingsTickStateForTest(new Object())
        );

        // 3. Independent Lv3b-shaped snapshot state + burst coalescing
        FakeSnapshotIntState cameraState = new FakeSnapshotIntState(0);
        FakeSnapshotIntState historyState = new FakeSnapshotIntState(0);
        FakeSnapshotIntState settingsState = new FakeSnapshotIntState(5);
        LocketComposeBridge.setCameraTickStateForTest(cameraState);
        LocketComposeBridge.setHistoryTickStateForTest(historyState);
        LocketComposeBridge.setSettingsTickStateForTest(settingsState);

        assertEquals(5, LocketComposeBridge.observeSettingsTick());
        assertEquals(1, settingsState.readCount);
        assertEquals(0, settingsState.writeCount);

        List<Runnable> postedQueue = new ArrayList<>();
        LocketComposeBridge.setMainThreadPosterForTest(action -> {
            postedQueue.add(action);
            return true;
        });

        for (int i = 0; i < 12; i++) {
            LocketComposeBridge.notifySettingsChanged();
        }
        assertEquals(5, settingsState.value);
        assertEquals(0, settingsState.writeCount);
        assertEquals(1, postedQueue.size());

        postedQueue.remove(0).run();
        assertEquals(6, settingsState.value);
        assertEquals(1, settingsState.writeCount);
        assertEquals(6, LocketComposeBridge.observeSettingsTick());
        assertEquals(0, cameraState.writeCount);
        assertEquals(0, historyState.writeCount);
    }

    @Test
    void concurrentObserveSettingsTickWaitsForPublishedSnapshotState() throws Exception {
        CountDownLatch enteredCtor = new CountDownLatch(1);
        CountDownLatch releaseCtor = new CountDownLatch(1);
        BlockingSnapshotIntState.entered = enteredCtor;
        BlockingSnapshotIntState.release = releaseCtor;
        BlockingSnapshotIntState.instancesCreated.set(0);

        try {
            FakeHandlesFixture fixture = new FakeHandlesFixture();
            LocketComposeBridge.Handles h = fixture.handles;
            LocketComposeBridge.Handles withSnapshot = new LocketComposeBridge.Handles(
                    h.kotlinUnit,
                    h.composerStartReplaceGroup,
                    h.composerEndGroup,
                    Reflect.constructor(BlockingSnapshotIntState.class, int.class),
                    Reflect.method(BlockingSnapshotIntState.class, "h"),
                    Reflect.method(BlockingSnapshotIntState.class, "i", int.class),
                    h.modifierCompanion,
                    h.boxScopeInstance,
                    h.lp1Class,
                    h.np1Class,
                    h.lp1Align,
                    h.mp1Align,
                    h.mp1MatchParentSize,
                    h.np1Align,
                    h.np1MaxHeight,
                    h.np1MaxWidth,
                    h.alignTopCenter,
                    h.alignCenter,
                    h.alignBottomStart,
                    h.alignBottomEnd,
                    h.padding,
                    h.sizeWh,
                    h.sizeSquare,
                    h.circleShape,
                    h.roundedCornerShape,
                    h.clip,
                    h.drawBehind,
                    h.clickable,
                    h.clickableNoIndication,
                    h.combinedClickable,
                    h.emitBox,
                    h.drawScopeContext,
                    h.drawContextCanvas,
                    h.drawContextSize,
                    h.nativeCanvas,
                    h.density,
                    h.animateFloatAsState,
                    h.tween,
                    h.cubicEaseOut,
                    h.stateGetValue,
                    h.graphicsLayer,
                    h.graphicsLayerSetAlpha
            );
            LocketComposeBridge.setHandlesForTest(withSnapshot);

            ExecutorService pool = Executors.newFixedThreadPool(2);
            try {
                java.util.concurrent.Future<Integer> first = pool.submit(LocketComposeBridge::observeSettingsTick);
                assertTrue(enteredCtor.await(5, TimeUnit.SECONDS));

                // Second thread arrives while first thread is still inside snapshotIntCtor.newInstance(0):
                // must block until settingsTickState is published, NOT fast-return to fallback 0.
                java.util.concurrent.Future<Integer> second = pool.submit(LocketComposeBridge::observeSettingsTick);
                Thread.sleep(50);
                assertFalse(second.isDone(), "Second thread must wait for settingsTickState publication");

                releaseCtor.countDown();
                assertEquals(42, first.get(5, TimeUnit.SECONDS));
                assertEquals(42, second.get(5, TimeUnit.SECONDS));
                assertEquals(1, BlockingSnapshotIntState.instancesCreated.get());

                // Camera channel uses the same TickChannel publication guarantee.
                CountDownLatch camEntered = new CountDownLatch(1);
                CountDownLatch camRelease = new CountDownLatch(1);
                BlockingSnapshotIntState.entered = camEntered;
                BlockingSnapshotIntState.release = camRelease;
                java.util.concurrent.Future<Integer> camFirst = pool.submit(LocketComposeBridge::observeCameraTick);
                assertTrue(camEntered.await(5, TimeUnit.SECONDS));
                java.util.concurrent.Future<Integer> camSecond = pool.submit(LocketComposeBridge::observeCameraTick);
                Thread.sleep(50);
                assertFalse(camSecond.isDone(), "Second thread must wait for cameraTickState publication");
                camRelease.countDown();
                assertEquals(42, camFirst.get(5, TimeUnit.SECONDS));
                assertEquals(42, camSecond.get(5, TimeUnit.SECONDS));
                assertEquals(2, BlockingSnapshotIntState.instancesCreated.get());
            } finally {
                releaseCtor.countDown();
                pool.shutdownNow();
            }
        } finally {
            BlockingSnapshotIntState.entered = null;
            BlockingSnapshotIntState.release = null;
        }
    }

    // -------------------------------------------------------------------------
    // Activity tracking & unavailability safety
    // -------------------------------------------------------------------------

    @Test
    void activityTrackingHandlesNullSafely() {
        assertNull(LocketComposeBridge.getTrackedActivity());
        LocketComposeBridge.trackActivity(null);
        assertNull(LocketComposeBridge.getTrackedActivity());
    }

    @Test
    void unavailableBridgeFailsClosedWithoutThrowing() {
        assertFalse(LocketComposeBridge.isAvailable());
        assertFalse(LocketComposeBridge.supportsGraphicsLayerAlpha());
        assertFalse(LocketComposeBridge.readBooleanState(new Object()));
        assertNull(LocketComposeBridge.modifierCompanion());
        assertNull(LocketComposeBridge.alignmentTopCenter());
        assertNull(LocketComposeBridge.alignmentCenter());
        assertNull(LocketComposeBridge.alignmentBottomEnd());
        assertEquals(0f, LocketComposeBridge.boxMaxWidthDp(new Object()), 0f);
        assertEquals(0f, LocketComposeBridge.boxMaxHeightDp(new Object()), 0f);

        Object mod = "mod";
        assertSame(mod, LocketComposeBridge.alignInBox(null, mod, "align"));
        assertSame(mod, LocketComposeBridge.matchParentSize(mod));
        assertSame(mod, LocketComposeBridge.padding(mod, 1f, 2f, 3f, 4f));
        assertSame(mod, LocketComposeBridge.size(mod, 24f, 24f));
        assertSame(mod, LocketComposeBridge.clipCircle(mod));
        assertSame(mod, LocketComposeBridge.clipRounded(mod, 12f));
        assertSame(mod, LocketComposeBridge.drawBehind(mod, (c, w, h, d) -> {
        }));
        assertSame(mod, LocketComposeBridge.graphicsLayerAlpha(mod, new Object()));
        assertSame(mod, LocketComposeBridge.clickable(mod, "tap", true, () -> {
        }));
        assertSame(mod, LocketComposeBridge.clickableNoIndication(mod, () -> {
        }));
        assertSame(mod, LocketComposeBridge.combinedClickable(mod, "tap", true, () -> {
        }, () -> {
        }));
        assertEquals(0.75f, LocketComposeBridge.animateFloat(0.75f, 200, "alpha", new Object()), 0f);
        assertEquals(0.5f, LocketComposeBridge.animateFloat(0.5f, 0, "instant", new Object()), 0f);

        AtomicBoolean ran = new AtomicBoolean(false);
        LocketComposeBridge.composeGroup(new Object(), 12345, () -> ran.set(true));
        assertFalse(ran.get());
        LocketComposeBridge.emitBox(mod, new Object());
    }

    // -------------------------------------------------------------------------
    // Slot-table safe group helpers
    // -------------------------------------------------------------------------

    @Test
    void composeGroupBalancesStartAndEndOnSuccess() throws Exception {
        FakeHandlesFixture fixture = new FakeHandlesFixture();
        LocketComposeBridge.setHandlesForTest(fixture.handles);
        assertTrue(LocketComposeBridge.isAvailable());

        FakeComposer composer = new FakeComposer();
        AtomicInteger bodyRuns = new AtomicInteger(0);

        LocketComposeBridge.composeGroup(composer, 0x51A7, bodyRuns::incrementAndGet);

        assertEquals(1, bodyRuns.get());
        assertEquals(List.of("start:20903", "end:false"), composer.events);
    }

    @Test
    void composeGroupAlwaysEndsGroupWhenBodyThrowsExceptionOrError() throws Exception {
        FakeHandlesFixture fixture = new FakeHandlesFixture();
        LocketComposeBridge.setHandlesForTest(fixture.handles);

        FakeComposer composer = new FakeComposer();
        LocketComposeBridge.composeGroup(composer, 99, () -> {
            throw new IllegalStateException("boom");
        });
        assertEquals(List.of("start:99", "end:false"), composer.events);

        composer.events.clear();
        LocketComposeBridge.composeGroup(composer, 100, () -> {
            throw new AssertionError("fatal");
        });
        assertEquals(List.of("start:100", "end:false"), composer.events);
    }

    @Test
    void composeGroupSkipsBodyAndEndWhenStartGroupFails() throws Exception {
        FakeHandlesFixture fixture = new FakeHandlesFixture();
        LocketComposeBridge.setHandlesForTest(fixture.handles);

        FakeComposer failingComposer = new FakeComposer();
        failingComposer.failOnStart = true;
        AtomicBoolean bodyRan = new AtomicBoolean(false);

        LocketComposeBridge.composeGroup(failingComposer, 77, () -> bodyRan.set(true));

        assertFalse(bodyRan.get());
        assertTrue(failingComposer.events.isEmpty());
    }

    // -------------------------------------------------------------------------
    // Cached-reflection Compose builders & animation
    // -------------------------------------------------------------------------

    @Test
    void buildersInvokeExactVerifiedHandlesAndCacheShapesAndTweens() throws Exception {
        FakeHandlesFixture fixture = new FakeHandlesFixture();
        LocketComposeBridge.setHandlesForTest(fixture.handles);

        assertSame(fixture.modifierCompanion, LocketComposeBridge.modifierCompanion());
        assertSame(fixture.alignTopCenter, LocketComposeBridge.alignmentTopCenter());
        assertSame(fixture.alignCenter, LocketComposeBridge.alignmentCenter());
        assertSame(fixture.alignBottomStart, LocketComposeBridge.alignmentBottomStart());
        assertSame(fixture.alignBottomEnd, LocketComposeBridge.alignmentBottomEnd());

        // alignInBox: BoxWithConstraintsScope vs BoxScope vs null (BoxScopeInstance)
        FakeBoxWithConstraintsScope bwc = new FakeBoxWithConstraintsScope(412f, 915f);
        assertEquals(412f, LocketComposeBridge.boxMaxWidthDp(bwc), 0f);
        assertEquals(915f, LocketComposeBridge.boxMaxHeightDp(bwc), 0f);
        assertEquals("np1.align(M,TopCenter)",
                LocketComposeBridge.alignInBox(bwc, "M", fixture.alignTopCenter));
        assertEquals("mp1.align(M,BottomEnd)",
                LocketComposeBridge.alignInBox(null, "M", fixture.alignBottomEnd));
        assertEquals("mp1.matchParentSize(M)", LocketComposeBridge.matchParentSize("M"));

        // padding & size (square vs non-square)
        assertEquals("padding(M,1.0,2.0,3.0,4.0)",
                LocketComposeBridge.padding("M", 1f, 2f, 3f, 4f));
        assertEquals("sizeSquare(M,36.0)", LocketComposeBridge.size("M", 36f, 36f));
        assertEquals("sizeWh(M,96.0,36.0)", LocketComposeBridge.size("M", 96f, 36f));

        // clip + rounded shape cache
        assertEquals("clip(M,CircleShape)", LocketComposeBridge.clipCircle("M"));
        assertEquals("clip(M,Rounded(16.0))", LocketComposeBridge.clipRounded("M", 16f));
        assertEquals("clip(M,Rounded(16.0))", LocketComposeBridge.clipRounded("M", 16f));
        assertEquals(1, FakeComposeStaticOps.roundedShapeCalls.get());

        // emitBox
        FakeComposer composer = new FakeComposer();
        LocketComposeBridge.emitBox("MOD_BOX", composer);
        assertEquals(List.of("emitBox(MOD_BOX,0)"), FakeComposeStaticOps.calls);

        // animateFloat: instant when durationMs <= 0, animated + cached tween when > 0
        assertEquals(0.42f,
                LocketComposeBridge.animateFloat(0.42f, 0, "instant", composer), 0f);
        assertEquals(0, FakeComposeStaticOps.tweenCalls.get());

        float animated = LocketComposeBridge.animateFloat(1.0f, 220, "drawer", composer);
        assertEquals(0.5f, animated, 0.0001f);
        assertEquals(1, FakeComposeStaticOps.tweenCalls.get());

        // Second call with same duration reuses cached tween
        LocketComposeBridge.animateFloat(0.0f, 220, "drawer", composer);
        assertEquals(1, FakeComposeStaticOps.tweenCalls.get());
        assertEquals("drawer", FakeComposeStaticOps.lastAnimLabel);
        assertEquals("tween(220,0,CubicEaseOut)", FakeComposeStaticOps.lastAnimSpec);
    }

    @Test
    void clickableNoIndicationCombinedClickableAndDrawCallbacksWireCorrectly() throws Exception {
        FakeHandlesFixture fixture = new FakeHandlesFixture();
        LocketComposeBridge.setHandlesForTest(fixture.handles);
        LocketComposeBridge.setCallbackAdapterForTest(new LocketComposeBridge.CallbackAdapter() {
            @Override
            public Object wrapRunnable(Runnable action, Object unitResult) {
                return (java.util.concurrent.Callable<Object>) () ->
                        LocketComposeBridge.dispatchRunnable(action, unitResult);
            }

            @Override
            public Object wrapDraw(
                    LocketComposeBridge.DrawCallback callback,
                    LocketComposeBridge.Handles handles
            ) {
                return (java.util.function.Function<Object, Object>) scope ->
                        LocketComposeBridge.dispatchDrawScope(scope, callback, handles);
            }
        });

        AtomicInteger clickCount = new AtomicInteger();
        AtomicInteger backdropCount = new AtomicInteger();
        AtomicInteger longClickCount = new AtomicInteger();
        AtomicInteger combinedClickCount = new AtomicInteger();

        Object clickableMod = LocketComposeBridge.clickable(
                "M", "Toggle Ghost", true, clickCount::incrementAndGet);
        assertEquals("clickable(M,true,Toggle Ghost,0)", clickableMod);
        assertEquals("UNIT", FakeComposeStaticOps.lastClickFn.call());
        assertEquals(1, clickCount.get());

        // Exception inside click runnable must be swallowed safely and still return Unit
        LocketComposeBridge.clickable("M", "Crash", true, () -> {
            throw new IllegalStateException("click boom");
        });
        assertEquals("UNIT", FakeComposeStaticOps.lastClickFn.call());

        Object noIndMod = LocketComposeBridge.clickableNoIndication(
                "M", backdropCount::incrementAndGet);
        assertEquals("clickableNoInd(M,null,null,true)", noIndMod);
        assertEquals("UNIT", FakeComposeStaticOps.lastNoIndFn.call());
        assertEquals(1, backdropCount.get());

        Object combinedMod = LocketComposeBridge.combinedClickable(
                "M",
                "Zoom",
                false,
                longClickCount::incrementAndGet,
                combinedClickCount::incrementAndGet
        );
        assertEquals("combinedClickable(M,false,Zoom,0)", combinedMod);
        assertEquals("UNIT", FakeComposeStaticOps.lastCombinedLongFn.call());
        assertEquals("UNIT", FakeComposeStaticOps.lastCombinedClickFn.call());
        assertEquals(1, longClickCount.get());
        assertEquals(1, combinedClickCount.get());

        // combinedClickable with null onLongClick
        LocketComposeBridge.combinedClickable("M", "TapOnly", true, null, () -> {
        });
        assertNull(FakeComposeStaticOps.lastCombinedLongFn);

        // drawBehind wiring
        Object drawnMod = LocketComposeBridge.drawBehind("M", (canvas, w, h, density) -> {
        });
        assertEquals("drawBehind(M)", drawnMod);
        assertNotNull(FakeComposeStaticOps.lastDrawFn);
        assertEquals("UNIT", FakeComposeStaticOps.lastDrawFn.apply(null));
    }

    @Test
    void graphicsLayerAlphaReadsFloatStateClampedAndDefaultsToOne() throws Exception {
        FakeHandlesFixture withoutGl = new FakeHandlesFixture(false);
        LocketComposeBridge.setHandlesForTest(withoutGl.handles);
        assertFalse(LocketComposeBridge.supportsGraphicsLayerAlpha());
        FakeObjectState validState = new FakeObjectState(0.35f);
        assertSame("M", LocketComposeBridge.graphicsLayerAlpha("M", validState));

        FakeHandlesFixture fixture = new FakeHandlesFixture(true);
        LocketComposeBridge.setHandlesForTest(fixture.handles);
        assertTrue(LocketComposeBridge.supportsGraphicsLayerAlpha());
        LocketComposeBridge.setCallbackAdapterForTest(new LocketComposeBridge.CallbackAdapter() {
            @Override
            public Object wrapRunnable(Runnable action, Object unitResult) {
                return (java.util.concurrent.Callable<Object>) () ->
                        LocketComposeBridge.dispatchRunnable(action, unitResult);
            }

            @Override
            public Object wrapDraw(
                    LocketComposeBridge.DrawCallback callback,
                    LocketComposeBridge.Handles handles
            ) {
                return (java.util.function.Function<Object, Object>) scope ->
                        LocketComposeBridge.dispatchDrawScope(scope, callback, handles);
            }

            @Override
            public Object wrapGraphicsLayerAlpha(
                    Object floatState,
                    LocketComposeBridge.Handles handles
            ) {
                return (java.util.function.Function<Object, Object>) scope ->
                        LocketComposeBridge.dispatchGraphicsLayerAlpha(scope, floatState, handles);
            }
        });

        // Null modifier or null floatState returns modifier unchanged without invoking graphicsLayer
        assertNull(LocketComposeBridge.graphicsLayerAlpha(null, validState));
        assertSame("M", LocketComposeBridge.graphicsLayerAlpha("M", null));
        assertEquals(0, FakeComposeStaticOps.graphicsLayerCalls.get());

        FakeGraphicsLayerScope scope = new FakeGraphicsLayerScope();

        // In-range finite value -> passed directly
        Object mod = LocketComposeBridge.graphicsLayerAlpha("M", validState);
        assertEquals("graphicsLayer(M)", mod);
        assertEquals(1, FakeComposeStaticOps.graphicsLayerCalls.get());
        assertNotNull(FakeComposeStaticOps.lastGraphicsLayerFn);
        assertEquals("UNIT", FakeComposeStaticOps.lastGraphicsLayerFn.apply(scope));
        assertEquals(0.35f, scope.lastAlpha, 0.0001f);

        // Negative -> clamped to 0.0f
        LocketComposeBridge.graphicsLayerAlpha("M", new FakeObjectState(-0.5f));
        assertEquals("UNIT", FakeComposeStaticOps.lastGraphicsLayerFn.apply(scope));
        assertEquals(0.0f, scope.lastAlpha, 0.0001f);

        // > 1.0f -> clamped to 1.0f
        LocketComposeBridge.graphicsLayerAlpha("M", new FakeObjectState(1.75f));
        assertEquals("UNIT", FakeComposeStaticOps.lastGraphicsLayerFn.apply(scope));
        assertEquals(1.0f, scope.lastAlpha, 0.0001f);

        // Null value -> defaults to 1.0f
        LocketComposeBridge.graphicsLayerAlpha("M", new FakeObjectState(null));
        assertEquals("UNIT", FakeComposeStaticOps.lastGraphicsLayerFn.apply(scope));
        assertEquals(1.0f, scope.lastAlpha, 0.0001f);

        // NaN -> defaults to 1.0f
        LocketComposeBridge.graphicsLayerAlpha("M", new FakeObjectState(Float.NaN));
        assertEquals("UNIT", FakeComposeStaticOps.lastGraphicsLayerFn.apply(scope));
        assertEquals(1.0f, scope.lastAlpha, 0.0001f);

        // Infinite -> defaults to 1.0f
        LocketComposeBridge.graphicsLayerAlpha("M", new FakeObjectState(Float.POSITIVE_INFINITY));
        assertEquals("UNIT", FakeComposeStaticOps.lastGraphicsLayerFn.apply(scope));
        assertEquals(1.0f, scope.lastAlpha, 0.0001f);

        // Non-Number -> defaults to 1.0f
        LocketComposeBridge.graphicsLayerAlpha("M", new FakeObjectState("opaque"));
        assertEquals("UNIT", FakeComposeStaticOps.lastGraphicsLayerFn.apply(scope));
        assertEquals(1.0f, scope.lastAlpha, 0.0001f);
    }

    @Test
    void readBooleanStateHandlesTrueFalseNullAndNonBoolean() throws Exception {
        assertFalse(LocketComposeBridge.readBooleanState(new FakeObjectState(Boolean.TRUE)));

        FakeHandlesFixture fixture = new FakeHandlesFixture(true);
        LocketComposeBridge.setHandlesForTest(fixture.handles);

        assertTrue(LocketComposeBridge.readBooleanState(new FakeObjectState(Boolean.TRUE)));
        assertFalse(LocketComposeBridge.readBooleanState(new FakeObjectState(Boolean.FALSE)));
        assertFalse(LocketComposeBridge.readBooleanState(new FakeObjectState(null)));
        assertFalse(LocketComposeBridge.readBooleanState(new FakeObjectState("true")));
        assertFalse(LocketComposeBridge.readBooleanState(null));
    }

    // -------------------------------------------------------------------------
    // Helpers & test doubles
    // -------------------------------------------------------------------------

    private static long packFloatPair(float high, float low) {
        long hiBits = ((long) Float.floatToRawIntBits(high)) << 32;
        long loBits = Float.floatToRawIntBits(low) & 0xFFFFFFFFL;
        return hiBits | loBits;
    }

    public static final class FakeSnapshotIntState {
        int value;
        int readCount;
        int writeCount;

        FakeSnapshotIntState(int initial) {
            this.value = initial;
        }

        public int h() {
            readCount++;
            return value;
        }

        public void i(int newValue) {
            writeCount++;
            value = newValue;
        }
    }

    public static final class BlockingSnapshotIntState {
        static volatile CountDownLatch entered;
        static volatile CountDownLatch release;
        static final AtomicInteger instancesCreated = new AtomicInteger();
        int value = 42;

        public BlockingSnapshotIntState(int ignored) throws InterruptedException {
            instancesCreated.incrementAndGet();
            CountDownLatch e = entered;
            if (e != null) {
                e.countDown();
            }
            CountDownLatch r = release;
            if (r != null) {
                r.await(5, TimeUnit.SECONDS);
            }
        }

        public int h() {
            return value;
        }

        public void i(int newValue) {
            value = newValue;
        }
    }

    public static final class FakeComposer {
        final List<String> events = new ArrayList<>();
        boolean failOnStart;

        public void h0(int key) {
            if (failOnStart) {
                throw new RuntimeException("start failed");
            }
            events.add("start:" + key);
        }

        public void r(boolean endNode) {
            events.add("end:" + endNode);
        }
    }

    public interface FakeBoxScope {
        Object a(Object mod, Object alignment);
    }

    public static final class FakeBoxScopeInstance implements FakeBoxScope {
        @Override
        public Object a(Object mod, Object alignment) {
            return "mp1.align(" + mod + "," + alignment + ")";
        }

        public Object b(Object mod) {
            return "mp1.matchParentSize(" + mod + ")";
        }
    }

    public static final class FakeBoxWithConstraintsScope implements FakeBoxScope {
        private final float maxWidth;
        private final float maxHeight;

        FakeBoxWithConstraintsScope(float maxWidth, float maxHeight) {
            this.maxWidth = maxWidth;
            this.maxHeight = maxHeight;
        }

        @Override
        public Object a(Object mod, Object alignment) {
            return "np1.align(" + mod + "," + alignment + ")";
        }

        public float c() {
            return maxHeight;
        }

        public float d() {
            return maxWidth;
        }
    }

    public interface FakeState {
        Object getValue();
    }

    public static final class FakeFloatState implements FakeState {
        private final float value;

        FakeFloatState(float value) {
            this.value = value;
        }

        @Override
        public Object getValue() {
            return value;
        }
    }

    public static final class FakeObjectState implements FakeState {
        private final Object value;

        FakeObjectState(Object value) {
            this.value = value;
        }

        @Override
        public Object getValue() {
            return value;
        }
    }

    public static final class FakeGraphicsLayerScope {
        float lastAlpha = -1f;

        public void c(float alpha) {
            this.lastAlpha = alpha;
        }
    }

    public static final class FakeComposeStaticOps {
        static final AtomicInteger roundedShapeCalls = new AtomicInteger();
        static final AtomicInteger tweenCalls = new AtomicInteger();
        static final AtomicInteger graphicsLayerCalls = new AtomicInteger();
        static final List<String> calls = new ArrayList<>();
        static String lastAnimLabel;
        static Object lastAnimSpec;
        static java.util.concurrent.Callable<Object> lastClickFn;
        static java.util.concurrent.Callable<Object> lastNoIndFn;
        static java.util.concurrent.Callable<Object> lastCombinedLongFn;
        static java.util.concurrent.Callable<Object> lastCombinedClickFn;
        static java.util.function.Function<Object, Object> lastDrawFn;
        static java.util.function.Function<Object, Object> lastGraphicsLayerFn;

        static void reset() {
            roundedShapeCalls.set(0);
            tweenCalls.set(0);
            graphicsLayerCalls.set(0);
            calls.clear();
            lastAnimLabel = null;
            lastAnimSpec = null;
            lastClickFn = null;
            lastNoIndFn = null;
            lastCombinedLongFn = null;
            lastCombinedClickFn = null;
            lastDrawFn = null;
            lastGraphicsLayerFn = null;
        }

        public static Object L(Object mod, float s, float t, float e, float b) {
            return "padding(" + mod + "," + s + "," + t + "," + e + "," + b + ")";
        }

        public static Object n(Object mod, float w, float h) {
            return "sizeWh(" + mod + "," + w + "," + h + ")";
        }

        public static Object m(Object mod, float s) {
            return "sizeSquare(" + mod + "," + s + ")";
        }

        public static Object rounded(float radius) {
            roundedShapeCalls.incrementAndGet();
            return "Rounded(" + radius + ")";
        }

        public static Object clip(Object mod, Object shape) {
            return "clip(" + mod + "," + shape + ")";
        }

        public static void emitBox(Object mod, Object composer, int changed) {
            calls.add("emitBox(" + mod + "," + changed + ")");
        }

        @SuppressWarnings("unchecked")
        public static Object drawBehind(Object mod, Object fn1) {
            lastDrawFn = (java.util.function.Function<Object, Object>) fn1;
            return "drawBehind(" + mod + ")";
        }

        @SuppressWarnings("unchecked")
        public static Object graphicsLayer(Object mod, Object fn1) {
            graphicsLayerCalls.incrementAndGet();
            lastGraphicsLayerFn = (java.util.function.Function<Object, Object>) fn1;
            return "graphicsLayer(" + mod + ")";
        }

        @SuppressWarnings("unchecked")
        public static Object clickable(
                Object mod, boolean enabled, String label, Object role, Object fn0, int mask
        ) {
            lastClickFn = (java.util.concurrent.Callable<Object>) fn0;
            return "clickable(" + mod + "," + enabled + "," + label + "," + mask + ")";
        }

        @SuppressWarnings("unchecked")
        public static Object clickableNoInd(
                Object mod,
                Object interactionSource,
                Object indication,
                boolean enabled,
                String label,
                Object role,
                Object fn0
        ) {
            lastNoIndFn = (java.util.concurrent.Callable<Object>) fn0;
            return "clickableNoInd(" + mod + "," + interactionSource + "," + indication + "," + enabled + ")";
        }

        @SuppressWarnings("unchecked")
        public static Object combinedClickable(
                Object mod,
                Object interactionSource,
                boolean enabled,
                String label,
                Object onLongClick,
                Object onDoubleClick,
                Object onClick,
                int mask
        ) {
            lastCombinedLongFn = (java.util.concurrent.Callable<Object>) onLongClick;
            lastCombinedClickFn = (java.util.concurrent.Callable<Object>) onClick;
            return "combinedClickable(" + mod + "," + enabled + "," + label + "," + mask + ")";
        }

        public static Object tween(int durationMs, int delayMs, Object easing, int mask) {
            tweenCalls.incrementAndGet();
            return "tween(" + durationMs + "," + delayMs + "," + easing + ")";
        }

        public static Object animateFloatAsState(
                float target,
                Object spec,
                float threshold,
                String label,
                Object listener,
                Object composer,
                int changed,
                int mask
        ) {
            lastAnimLabel = label;
            lastAnimSpec = spec;
            return new FakeFloatState(target * 0.5f);
        }
    }

    private static final class FakeHandlesFixture {
        final Object modifierCompanion = "ModifierCompanion";
        final Object alignTopCenter = "TopCenter";
        final Object alignCenter = "Center";
        final Object alignBottomStart = "BottomStart";
        final Object alignBottomEnd = "BottomEnd";
        final FakeBoxScopeInstance boxScopeInstance = new FakeBoxScopeInstance();
        final LocketComposeBridge.Handles handles;

        FakeHandlesFixture() throws Exception {
            this(true);
        }

        FakeHandlesFixture(boolean includeGraphicsLayer) throws Exception {
            FakeComposeStaticOps.reset();
            ReflectMethod start = Reflect.declaredMethod(FakeComposer.class, "h0", int.class);
            ReflectMethod end = Reflect.declaredMethod(FakeComposer.class, "r", boolean.class);
            ReflectMethod lp1Align = Reflect.declaredMethod(FakeBoxScope.class, "a", Object.class, Object.class);
            ReflectMethod mp1Align = Reflect.declaredMethod(FakeBoxScopeInstance.class, "a", Object.class, Object.class);
            ReflectMethod mp1MatchParent = Reflect.declaredMethod(FakeBoxScopeInstance.class, "b", Object.class);
            ReflectMethod np1Align = Reflect.declaredMethod(FakeBoxWithConstraintsScope.class, "a", Object.class, Object.class);
            ReflectMethod np1MaxH = Reflect.declaredMethod(FakeBoxWithConstraintsScope.class, "c");
            ReflectMethod np1MaxW = Reflect.declaredMethod(FakeBoxWithConstraintsScope.class, "d");
            ReflectMethod padding = Reflect.declaredMethod(FakeComposeStaticOps.class, "L", Object.class, float.class, float.class, float.class, float.class);
            ReflectMethod sizeWh = Reflect.declaredMethod(FakeComposeStaticOps.class, "n", Object.class, float.class, float.class);
            ReflectMethod sizeSquare = Reflect.declaredMethod(FakeComposeStaticOps.class, "m", Object.class, float.class);
            ReflectMethod rounded = Reflect.declaredMethod(FakeComposeStaticOps.class, "rounded", float.class);
            ReflectMethod clip = Reflect.declaredMethod(FakeComposeStaticOps.class, "clip", Object.class, Object.class);
            ReflectMethod drawBehind = Reflect.declaredMethod(FakeComposeStaticOps.class, "drawBehind", Object.class, Object.class);
            ReflectMethod clickable = Reflect.declaredMethod(FakeComposeStaticOps.class, "clickable",
                    Object.class, boolean.class, String.class, Object.class, Object.class, int.class);
            ReflectMethod clickableNoInd = Reflect.declaredMethod(FakeComposeStaticOps.class, "clickableNoInd",
                    Object.class, Object.class, Object.class, boolean.class, String.class,
                    Object.class, Object.class);
            ReflectMethod combinedClickable = Reflect.declaredMethod(FakeComposeStaticOps.class, "combinedClickable",
                    Object.class, Object.class, boolean.class, String.class,
                    Object.class, Object.class, Object.class, int.class);
            ReflectMethod emitBox = Reflect.declaredMethod(FakeComposeStaticOps.class, "emitBox", Object.class, Object.class, int.class);
            ReflectMethod tween = Reflect.declaredMethod(FakeComposeStaticOps.class, "tween", int.class, int.class, Object.class, int.class);
            ReflectMethod animFloat = Reflect.declaredMethod(FakeComposeStaticOps.class, "animateFloatAsState",
                    float.class, Object.class, float.class, String.class,
                    Object.class, Object.class, int.class, int.class);
            ReflectMethod getValue = Reflect.declaredMethod(FakeState.class, "getValue");
            ReflectMethod graphicsLayer = includeGraphicsLayer
                    ? Reflect.declaredMethod(FakeComposeStaticOps.class, "graphicsLayer", Object.class, Object.class)
                    : null;
            ReflectMethod graphicsLayerSetAlpha = includeGraphicsLayer
                    ? Reflect.declaredMethod(FakeGraphicsLayerScope.class, "c", float.class)
                    : null;

            this.handles = new LocketComposeBridge.Handles(
                    "UNIT",
                    start,
                    end,
                    null,
                    null,
                    null,
                    modifierCompanion,
                    boxScopeInstance,
                    FakeBoxScope.class,
                    FakeBoxWithConstraintsScope.class,
                    lp1Align,
                    mp1Align,
                    mp1MatchParent,
                    np1Align,
                    np1MaxH,
                    np1MaxW,
                    alignTopCenter,
                    alignCenter,
                    alignBottomStart,
                    alignBottomEnd,
                    padding,
                    sizeWh,
                    sizeSquare,
                    "CircleShape",
                    rounded,
                    clip,
                    drawBehind,
                    clickable,
                    clickableNoInd,
                    combinedClickable,
                    emitBox,
                    null,
                    null,
                    null,
                    null,
                    null,
                    animFloat,
                    tween,
                    "CubicEaseOut",
                    getValue,
                    graphicsLayer,
                    graphicsLayerSetAlpha
            );
            assertNotNull(this.handles);
        }
    }
}
