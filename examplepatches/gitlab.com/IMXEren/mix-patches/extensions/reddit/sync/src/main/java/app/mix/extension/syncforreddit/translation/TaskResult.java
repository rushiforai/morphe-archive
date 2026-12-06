/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.translation;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Waits for the result of one of the translator's tasks. Made a success and failure listener of the
 * task during patching, as the task library only exists in Sync.
 */
@SuppressWarnings("unused")
final class TaskResult {
    private final CountDownLatch done = new CountDownLatch(1);
    private volatile Object result;
    private volatile Exception error;

    /** Called when the task succeeds. */
    public void succeeded(Object value) {
        result = value;
        done.countDown();
    }

    /** Called when the task fails. */
    public void failed(Exception exception) {
        error = exception;
        done.countDown();
    }

    /** A failure of one step of translating, named by the step. */
    static final class TranslationStepException extends Exception {
        TranslationStepException(String step, Throwable cause) {
            super(step, cause);
        }
    }

    /** Waits for [task], off the main thread. */
    static Object await(Object task, long timeoutMs, String step) throws Exception {
        TaskResult waiter = new TaskResult();
        TranslatorBridge.listen(task, waiter);
        if (!waiter.done.await(timeoutMs, TimeUnit.MILLISECONDS)) throw new TranslationStepException(step, new java.util.concurrent.TimeoutException());
        if (waiter.error != null) throw new TranslationStepException(step, waiter.error);
        return waiter.result;
    }
}
