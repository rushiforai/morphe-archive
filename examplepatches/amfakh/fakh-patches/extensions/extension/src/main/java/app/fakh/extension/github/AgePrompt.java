/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.github;

import app.fakh.extension.shared.Features;

/** Keeps the app from asking Google Play for the user's age range. */
@SuppressWarnings("unused")
public final class AgePrompt {
    private AgePrompt() {
    }

    /**
     * Stands in for the connection the request goes through.
     *
     * @param connection The library's connection to the Play Store, null when the Play Store is missing.
     * @return Null while the switch is on, which the library and the app take as a phone without the Play Store.
     */
    public static Object connection(Object connection) {
        return Features.on("fakh_hide_age_prompt") ? null : connection;
    }
}
