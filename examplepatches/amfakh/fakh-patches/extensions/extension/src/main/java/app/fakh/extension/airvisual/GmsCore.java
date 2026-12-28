/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.airvisual;

import app.fakh.extension.shared.GmsCoreCheck;

/** Checks for GmsCore when AirVisual starts Google sign-in. */
public final class GmsCore {
    private GmsCore() {
    }

    /** Called when the user starts Google sign-in. */
    public static void require() {
        GmsCoreCheck.require("Continue with Google");
    }
}
