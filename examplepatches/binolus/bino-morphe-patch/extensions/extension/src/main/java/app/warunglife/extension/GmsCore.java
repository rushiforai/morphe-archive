/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.warunglife.extension;

/** Tells the user when Google sign-in is started without MicroG-RE installed. */
public final class GmsCore {
    private GmsCore() {
    }

    /** Called where the game starts the Google sign-in. */
    public static void require() {
        GmsCoreCheck.require("Tautkan akun");
    }
}
