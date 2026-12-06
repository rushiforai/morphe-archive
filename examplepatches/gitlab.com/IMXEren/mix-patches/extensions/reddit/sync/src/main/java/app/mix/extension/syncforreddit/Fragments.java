/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit;

import android.app.Activity;

/** Sync's screens, seen from extension code. Written during patching. */
public final class Fragments {
    private Fragments() {
    }

    /** The activity showing [fragment], or null when it isn't shown. */
    public static Activity activity(Object fragment) {
        throw new UnsupportedOperationException();
    }
}
