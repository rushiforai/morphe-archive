/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.settings;

import android.app.AlertDialog;

import androidx.annotation.Nullable;

public final class ScreenColors {
    private ScreenColors() {
    }

    /** HushGram repaints its dialogs. Vetra keeps Android's own look. */
    public static void dialog(@Nullable AlertDialog dialog) {
    }
}
