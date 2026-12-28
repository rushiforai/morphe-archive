/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

public class LocketViewReplayTest {
    public interface Context {
        Object get(Object key);
        Context plus(Context other);
    }

    public interface Continuation {
        Context getContext();
        void resumeWith(Object value);
    }

    /** Like the host lambda, the call is itself a continuation. */
    public static final class Report implements Continuation {
        private final Continuation completion;
        private final List<Boolean> bypassed;

        Report(Continuation completion, List<Boolean> bypassed) {
            this.completion = completion;
            this.bypassed = bypassed;
        }

        public Report create(Continuation next) {
            return new Report(next, bypassed);
        }

        public Context getContext() {
            return completion.getContext();
        }

        public void resumeWith(Object ignored) {
            bypassed.add(LocketViewReplay.isReplay(this));
            assertNull(completion.getContext().get("job"));
            completion.resumeWith(Boolean.TRUE);
        }
    }

    @Test
    public void replayRunsACopyPastTheGuardAndReportsItsResult() throws Exception {
        List<Boolean> bypassed = new ArrayList<>();
        List<Object> results = new ArrayList<>();
        Report original = new Report(null, bypassed);

        LocketViewReplay.replay(original, results::add);

        assertTrue(bypassed.get(0));
        assertEquals(Boolean.TRUE, results.get(0));
        assertFalse(LocketViewReplay.isReplay(original));
    }
}
