/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LocketContinuationsTest {
    public interface Context {
        Object get(Object key);
    }

    public interface Continuation {
        Context getContext();
        void resumeWith(Object value);
    }

    public static final class Dispatcher {
        public void dispatch(Context context, Runnable block) {
        }
    }

    @Test
    public void borrowsOnlyTheDispatcherFromTheHostContext() throws Exception {
        Dispatcher dispatcher = new Dispatcher();
        Context main = key -> "job".equals(key) ? new Object() : dispatcher;
        Context context = ((Continuation) LocketContinuations.of(Continuation.class, value -> { }, main)).getContext();
        assertSame(dispatcher, context.get("interceptor"));
        assertNull(context.get("job"));
    }

    @Test
    public void recognisesADispatcherByItsDispatchMethod() {
        assertTrue(LocketContinuations.isDispatcher(new Dispatcher(), Context.class));
        assertFalse(LocketContinuations.isDispatcher(new Object(), Context.class));
        assertFalse(LocketContinuations.isDispatcher(null, Context.class));
    }
}
