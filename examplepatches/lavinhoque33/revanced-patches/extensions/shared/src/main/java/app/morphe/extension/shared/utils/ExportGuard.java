/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.utils;

import androidx.annotation.Nullable;

import java.util.concurrent.CancellationException;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;

/** A published export remains revocable until the main thread accepts its result. */
public final class ExportGuard {
    private enum State { ACTIVE, CLOSING, CANCELLED, COMPLETED }

    private final BooleanSupplier authorized;
    private final Executor cleanup;
    private volatile State state = State.ACTIVE;
    @Nullable private Runnable discard;

    public ExportGuard(BooleanSupplier authorized, Executor cleanup) {
        this.authorized = authorized;
        this.cleanup = cleanup;
    }

    public void cancel() {
        cancelIf(State.ACTIVE);
    }

    private void cancelIf(State expected) {
        Runnable remove;
        synchronized (this) {
            if (state != expected) return;
            state = State.CANCELLED;
            remove = discard;
            discard = null;
        }
        // Cancel can be a button click. Never block the UI on a provider call.
        if (remove != null) cleanup.execute(remove);
    }

    private boolean allowed() {
        if (state != State.ACTIVE) return false;
        boolean valid = false;
        try {
            valid = authorized.getAsBoolean();
            return valid && state == State.ACTIVE;
        } finally {
            if (!valid) cancel();
        }
    }

    public void check() {
        if (!allowed()) throw new CancellationException();
    }

    /** If cancellation already won, the writer still owns and removes the provider row. */
    synchronized void retain(Runnable remove) {
        check();
        discard = remove;
    }

    public void deliver(Runnable show) {
        if (allowed()) show.run();
    }

    /** Run on the UI thread. Own the dismissal, but retain the exact URI until delivery succeeds. */
    public void finish(Runnable close, Runnable show) {
        synchronized (this) {
            if (state == State.CLOSING || state == State.COMPLETED) return;
            // The sheet's own detach calls cancel(). It is not a user cancellation.
            if (state == State.ACTIVE) state = State.CLOSING;
        }

        try {
            boolean eligible;
            try {
                eligible = state == State.CLOSING && authorized.getAsBoolean();
            } finally {
                close.run();
            }
            // Teardown can deliver lifecycle callbacks or change the active identity.
            if (!eligible || !authorized.getAsBoolean()) return;
            show.run();
            synchronized (this) {
                state = State.COMPLETED;
                discard = null;
            }
        } finally {
            // Also compensate on exceptions in either authority check, window teardown or result delivery.
            cancelIf(State.CLOSING);
        }
    }
}
