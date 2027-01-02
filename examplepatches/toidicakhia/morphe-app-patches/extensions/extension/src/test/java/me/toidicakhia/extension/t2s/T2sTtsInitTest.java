package me.toidicakhia.extension.t2s;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class T2sTtsInitTest {

    static final class FakeCallback {
        boolean called;
        boolean success = true;

        public void a(boolean value) {
            called = true;
            success = value;
        }
    }

    static final class FakeEngineState {
        int state = T2sTtsInit.STATE_INITIALIZING;
        public Object O;

        public int getState() {
            return state;
        }
    }

    static class FakeGh5 {
        public FakeCallback t2sTtsCallback;
        final CountDownLatch destroyedLatch = new CountDownLatch(1);
        volatile boolean destroyed;

        public void d() {
            destroyed = true;
            destroyedLatch.countDown();
        }
    }

    /** Simulates TextToSpeech.shutdown() blocking on a stuck engine lock. */
    static final class BlockingShutdownGh5 extends FakeGh5 {
        final CountDownLatch shutdownStarted = new CountDownLatch(1);
        final CountDownLatch releaseShutdown = new CountDownLatch(1);

        @Override
        public void d() {
            shutdownStarted.countDown();
            try {
                releaseShutdown.await(10, TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            destroyed = true;
            destroyedLatch.countDown();
        }
    }

    private static boolean awaitDestroyed(FakeGh5 engine) throws InterruptedException {
        return engine.destroyedLatch.await(2, TimeUnit.SECONDS);
    }

    @Test
    void failsAndDestroysTheStuckEngine() throws InterruptedException {
        FakeEngineState state = new FakeEngineState();
        FakeGh5 engine = new FakeGh5();
        FakeCallback callback = new FakeCallback();
        state.O = engine;
        engine.t2sTtsCallback = callback;

        assertTrue(T2sTtsInit.shouldWatch(state, engine));
        assertTrue(T2sTtsInit.failStuckInit(state, engine));
        assertTrue(callback.called);
        assertFalse(callback.success);
        assertTrue(awaitDestroyed(engine));
    }

    @Test
    void reportsFailureWithoutWaitingForAStuckEngineShutdown() throws InterruptedException {
        FakeEngineState state = new FakeEngineState();
        BlockingShutdownGh5 engine = new BlockingShutdownGh5();
        FakeCallback callback = new FakeCallback();
        state.O = engine;
        engine.t2sTtsCallback = callback;

        long startNanos = System.nanoTime();
        assertTrue(T2sTtsInit.failStuckInit(state, engine));
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);

        assertTrue(callback.called);
        assertFalse(callback.success);
        assertTrue(elapsedMs < 1_000, "failStuckInit blocked on engine shutdown for " + elapsedMs + "ms");
        assertTrue(engine.shutdownStarted.await(2, TimeUnit.SECONDS));
        assertFalse(engine.destroyedLatch.await(200, TimeUnit.MILLISECONDS));

        engine.releaseShutdown.countDown();
        assertTrue(awaitDestroyed(engine));
    }

    @Test
    void ignoresEngineThatAlreadyFinishedInitializing() {
        FakeEngineState state = new FakeEngineState();
        FakeGh5 engine = new FakeGh5();
        FakeCallback callback = new FakeCallback();
        state.O = engine;
        engine.t2sTtsCallback = callback;
        state.state = 2;

        assertFalse(T2sTtsInit.shouldWatch(state, engine));
        assertFalse(T2sTtsInit.failStuckInit(state, engine));
        assertFalse(callback.called);
        assertFalse(engine.destroyed);
    }

    @Test
    void ignoresAStaleOrReplacedEngineInstance() {
        FakeEngineState state = new FakeEngineState();
        FakeGh5 oldEngine = new FakeGh5();
        FakeGh5 newEngine = new FakeGh5();
        FakeCallback callback = new FakeCallback();
        oldEngine.t2sTtsCallback = callback;
        newEngine.t2sTtsCallback = new FakeCallback();
        state.O = newEngine;

        assertFalse(T2sTtsInit.shouldWatch(state, oldEngine));
        assertFalse(T2sTtsInit.failStuckInit(state, oldEngine));
        assertFalse(callback.called);
        assertFalse(oldEngine.destroyed);
    }

    @Test
    void ignoresEngineWithoutStoredCallback() {
        FakeEngineState state = new FakeEngineState();
        FakeGh5 engine = new FakeGh5();
        state.O = engine;

        assertFalse(T2sTtsInit.shouldWatch(state, engine));
        assertFalse(T2sTtsInit.failStuckInit(state, engine));
        assertFalse(engine.destroyed);
    }
}
