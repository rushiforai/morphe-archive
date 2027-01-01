package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

class LocketPreviewWarpTest {
    enum FakeMode { PERFORMANCE, COMPATIBLE }

    @Test
    void previewUsesTheTextureModeOnlyWhenWanted() {
        assertEquals(FakeMode.COMPATIBLE, LocketPreviewWarp.textureMode(FakeMode.PERFORMANCE, true));
        assertEquals(FakeMode.COMPATIBLE, LocketPreviewWarp.textureMode(FakeMode.COMPATIBLE, true));
        assertEquals(FakeMode.PERFORMANCE, LocketPreviewWarp.textureMode(FakeMode.PERFORMANCE, false));
        assertEquals("other", LocketPreviewWarp.textureMode("other", true));
    }

    @Test
    void toMat3PreservesVerticalFlipTranslationColumn() {
        // Column-major SurfaceTexture vertical flip: y' = -y + 1 (m[5] = -1, m[13] = 1)
        float[] m = {
                1, 0, 0, 0,
                0, -1, 0, 0,
                0, 0, 1, 0,
                0, 1, 0, 1
        };
        float[] mat3 = LocketPreviewWarp.toMat3(m);
        // uv = mat3 * (0.5, 0.25, 1.0) -> (0.5, 0.75)
        float u = mat3[0] * 0.5f + mat3[3] * 0.25f + mat3[6];
        float v = mat3[1] * 0.5f + mat3[4] * 0.25f + mat3[7];
        assertEquals(0.5f, u, 1e-5f);
        assertEquals(0.75f, v, 1e-5f);
        assertEquals(0f, mat3[2], 1e-5f);
        assertEquals(0f, mat3[5], 1e-5f);
        assertEquals(1f, mat3[8], 1e-5f);
    }

    @Test
    void orientedSizeSwapsWidthAndHeightOn90DegreeRotation() {
        // 90-degree CW rotation matrix from SurfaceTexture: (x, y) -> (y, 1 - x)
        float[] m90 = {
                0, -1, 0, 0,
                1, 0, 0, 0,
                0, 0, 1, 0,
                0, 1, 0, 1
        };
        int[] size = LocketPreviewWarp.orientedSize(m90, 1920, 1080);
        assertArrayEquals(new int[]{1080, 1920}, size);
    }

    @Test
    void orientedSizeKeepsDimensionsWithout90DegreeRotationAndClampsMinimum() {
        float[] verticalFlip = {
                1, 0, 0, 0,
                0, -1, 0, 0,
                0, 0, 1, 0,
                0, 1, 0, 1
        };
        assertArrayEquals(new int[]{1920, 1080},
                LocketPreviewWarp.orientedSize(verticalFlip, 1920, 1080));

        // 270-degree rotation swaps dimensions as well.
        float[] m270 = {
                0, 1, 0, 0,
                -1, 0, 0, 0,
                0, 0, 1, 0,
                1, 0, 0, 1
        };
        assertArrayEquals(new int[]{1080, 1920},
                LocketPreviewWarp.orientedSize(m270, 1920, 1080));

        // Very small dimensions clamp to 2.
        assertArrayEquals(new int[]{2, 2},
                LocketPreviewWarp.orientedSize(m270, 0, 1));
    }

    interface FakeSurfaceProvider {
        void onSurfaceRequested(Object request);
    }

    @Test
    void wrappedCacheStoresWeakReferenceAndAllowsGc() throws Exception {
        Object view = new Object();
        FakeSurfaceProvider provider = request -> {
        };
        Object proxy1 = LocketPreviewWarp.wrapPreviewSurfaceProvider(view, provider);
        Object proxy2 = LocketPreviewWarp.wrapPreviewSurfaceProvider(view, provider);
        assertSame(proxy1, proxy2, "cached proxy should be returned while alive");
        assertNotSame(provider, proxy1);

        ReflectField wrappedField = Reflect.declaredField(LocketPreviewWarp.class, "WRAPPED");
        WeakHashMap<?, ?> wrapped = (WeakHashMap<?, ?>) wrappedField.get(null);
        Object storedValue;
        synchronized (wrapped) {
            storedValue = wrapped.get(provider);
        }
        assertInstanceOf(WeakReference.class, storedValue,
                "WRAPPED values must be WeakReferences to avoid leaking keys");
        assertSame(proxy1, ((WeakReference<?>) storedValue).get());
    }

    @Test
    void sessionProvideOnceAndFailEngageNeverDoubleProvide() throws Exception {
        ReflectMethod method =
                Reflect.method(FakeSurfaceProvider.class, "onSurfaceRequested", Object.class);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            for (int i = 0; i < 100; i++) {
                AtomicInteger stockCalls = new AtomicInteger();
                AtomicInteger warpCalls = new AtomicInteger();
                FakeSurfaceProvider provider = request -> stockCalls.incrementAndGet();
                LocketPreviewWarp.Session session = new LocketPreviewWarp.Session(
                        new Object(), provider, method, new Object());

                CountDownLatch start = new CountDownLatch(1);
                Future<Boolean> warpFuture = pool.submit(() -> {
                    start.await();
                    return session.provideOnce(warpCalls::incrementAndGet);
                });
                Future<Boolean> failFuture = pool.submit(() -> {
                    start.await();
                    return session.failEngage();
                });

                start.countDown();
                boolean warpWon = warpFuture.get();
                boolean failWon = failFuture.get();

                assertNotEquals(warpWon, failWon,
                        "exactly one of provideOnce or failEngage must win");
                assertEquals(1, warpCalls.get() + stockCalls.get(),
                        "SurfaceRequest must be provided exactly once");
                assertEquals(failWon, session.isFailed(),
                        "failEngage must not poison an already-provided session");
                assertEquals(warpWon, session.isProvided());
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void sessionFailEngageDelegatesOnceAfterCleanupAndProvideException() throws Exception {
        ReflectMethod method =
                Reflect.method(FakeSurfaceProvider.class, "onSurfaceRequested", Object.class);
        AtomicInteger stockCalls = new AtomicInteger();
        FakeSurfaceProvider provider = request -> stockCalls.incrementAndGet();
        LocketPreviewWarp.Session session = new LocketPreviewWarp.Session(
                new Object(), provider, method, new Object());

        assertThrows(IllegalStateException.class, () -> session.provideOnce(() -> {
            throw new IllegalStateException("boom");
        }));
        assertFalse(session.isProvided());
        // Simulate cleanupSession marking session failed before calling failEngage.
        session.markFailed();
        assertTrue(session.failEngage());
        assertFalse(session.failEngage(), "second failEngage must not double-delegate");
        assertEquals(1, stockCalls.get());
    }

    @Test
    void sessionFailEngageDoesNotPoisonProvidedSession() throws Exception {
        ReflectMethod method =
                Reflect.method(FakeSurfaceProvider.class, "onSurfaceRequested", Object.class);
        AtomicInteger stockCalls = new AtomicInteger();
        AtomicInteger warpCalls = new AtomicInteger();
        FakeSurfaceProvider provider = request -> stockCalls.incrementAndGet();
        LocketPreviewWarp.Session session = new LocketPreviewWarp.Session(
                new Object(), provider, method, new Object());

        assertTrue(session.provideOnce(warpCalls::incrementAndGet));
        assertFalse(session.failEngage());
        assertTrue(session.isProvided());
        assertFalse(session.isFailed(), "failEngage after provideOnce must leave isFailed false");
        assertEquals(1, warpCalls.get());
        assertEquals(0, stockCalls.get());
    }
}
