/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit;

import android.content.Context;
import android.view.View;

/** Sync's own views for extension screens. Written during patching. */
public final class SyncViews {
    private SyncViews() {
    }

    /** The thin loading line Sync shows under its toolbars while loading, coloured by the palette. */
    public static View progress(Context context) {
        throw new UnsupportedOperationException();
    }

    /** Sync's floating action button, in the palette's colours and shape. */
    public static android.widget.ImageView fab(Context context) {
        throw new UnsupportedOperationException();
    }
}
