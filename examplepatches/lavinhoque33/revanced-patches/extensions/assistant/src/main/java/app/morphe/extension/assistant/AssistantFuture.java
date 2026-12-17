/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-16
 */

package app.morphe.extension.assistant;

import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Owns one ML Kit operation. Access and callbacks run on the main thread. */
final class AssistantFuture<T> {
    private ListenableFuture<T> pending;

    boolean isPending() {
        return pending != null;
    }

    void observe(ListenableFuture<T> future, Executor executor, Consumer<T> success, Consumer<Throwable> failure) {
        pending = future;
        future.addListener(() -> {
            if (pending != future) {
                return;
            }
            pending = null;

            T result;
            try {
                result = future.get();
            } catch (ExecutionException ex) {
                failure.accept(ex.getCause());
                return;
            } catch (CancellationException ex) {
                failure.accept(ex);
                return;
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                failure.accept(ex);
                return;
            }
            success.accept(result);
        }, executor);
    }

    boolean cancel() {
        ListenableFuture<T> future = pending;
        if (future == null) {
            return false;
        }
        pending = null;
        future.cancel(true);
        return true;
    }
}
