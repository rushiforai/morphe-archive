/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailDone.java
// Portions derived from https://github.com/bearinmindcat/morphe-patches (GPL-3.0): org.ungoogled.gmail.Done
// Modified by https://github.com/k4z3x0r/kazexor-patches
// Adapted for Gmail X0R by K4Z3X0R.

package app.zaxor.extension.gmail;

import com.google.common.util.concurrent.ListenableFuture;

import java.util.Collections;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/** Immediate completed Guava ListenableFuture for disabled Gmail ad/telemetry fetches. */
@SuppressWarnings("unused")
public final class GmailDone<V> implements ListenableFuture<V> {

    private final V value;

    private GmailDone(V value) {
        this.value = value;
    }

    /** Hide ads: returns an empty ad-entry list future when Hide Ads is active. */
    public static ListenableFuture<?> noAds() {
        return new GmailDone<>(Collections.emptyList());
    }

    /** Remove telemetry: reports GrowthKit start-up done immediately without syncing promos. */
    public static ListenableFuture<?> nothing() {
        return new GmailDone<>(null);
    }

    @Override
    public void addListener(Runnable listener, Executor executor) {
        if (listener != null && executor != null) {
            executor.execute(listener);
        }
    }

    @Override
    public boolean cancel(boolean mayInterruptIfRunning) {
        return false;
    }

    @Override
    public boolean isCancelled() {
        return false;
    }

    @Override
    public boolean isDone() {
        return true;
    }

    @Override
    public V get() {
        return value;
    }

    @Override
    public V get(long timeout, TimeUnit unit) {
        return value;
    }
}
