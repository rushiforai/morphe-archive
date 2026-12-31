package me.toidicakhia.extension.t2s;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    static final class FakeGh5 {
        public FakeCallback t2sTtsCallback;
        boolean destroyed;

        public void d() {
            destroyed = true;
        }
    }

    @Test
    void failsAndDestroysTheStuckEngine() {
        FakeEngineState state = new FakeEngineState();
        FakeGh5 engine = new FakeGh5();
        FakeCallback callback = new FakeCallback();
        state.O = engine;
        engine.t2sTtsCallback = callback;

        assertTrue(T2sTtsInit.shouldWatch(state, engine));
        assertTrue(T2sTtsInit.failStuckInit(state, engine));
        assertTrue(callback.called);
        assertFalse(callback.success);
        assertTrue(engine.destroyed);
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
