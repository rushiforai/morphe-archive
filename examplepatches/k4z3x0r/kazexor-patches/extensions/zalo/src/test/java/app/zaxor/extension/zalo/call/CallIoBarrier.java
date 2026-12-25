/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.call;

import org.robolectric.util.ReflectionHelpers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/** Test-only barriers for the single-worker recording and call shield queues. */
public final class CallIoBarrier {
    private CallIoBarrier() {}

    public static void recordings() throws Exception { await(CallRecordingIndex.class, "IO_EXECUTOR"); }
    public static void shield() throws Exception { await(SmartCallShield.class, "IO"); }
    static void library() throws Exception { await(RecordingLibrary.class, "IO"); }

    private static void await(Class<?> owner, String field) throws Exception {
        ExecutorService queue = ReflectionHelpers.getStaticField(owner, field);
        // A FIFO marker is reached only after the earlier writes or scan have completed.
        queue.submit(() -> {}).get(10, TimeUnit.SECONDS);
    }
}
