/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit;

/** The chosen palette's colours, as Sync's own views use them. Written during patching. */
public final class SyncTheme {
    private SyncTheme() {}

    /** The palette's accent, including custom and Monet palettes and day/night. */
    public static int accent() {
        throw new UnsupportedOperationException();
    }

    /** The window background Sync's screens use, black with the black theme. */
    public static int background() {
        throw new UnsupportedOperationException();
    }

    /** The colour of Sync's primary text, or its [secondary] text. */
    public static int text(android.content.Context context, boolean secondary) {
        throw new UnsupportedOperationException();
    }
}
