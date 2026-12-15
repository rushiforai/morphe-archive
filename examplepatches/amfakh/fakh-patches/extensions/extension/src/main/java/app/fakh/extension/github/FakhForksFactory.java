/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

/**
 * The factory of the fork count view of one pinned repository. The patch gives it the app's Function1 interface and an
 * invoke method that calls {@link ForkCount#view}.
 */
public final class FakhForksFactory {
    private final String id;

    public FakhForksFactory(String id) {
        this.id = id;
    }
}
