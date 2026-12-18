/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.morphe.extension.instagram.patches.reels;

import androidx.annotation.Nullable;

/**
 * Populated at patch time to read the reel item's ID string without binding {@link ReelSeekBar}
 * directly to obfuscated Instagram classes.
 */
@SuppressWarnings("unused")
public final class ReelItemReader {
    private ReelItemReader() {
    }

    @Nullable
    public static String id(Object item) {
        return null;
    }
}
