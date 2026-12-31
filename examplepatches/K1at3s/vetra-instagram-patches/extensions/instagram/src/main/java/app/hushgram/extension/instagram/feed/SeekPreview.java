/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.feed;

import android.widget.SeekBar;

import androidx.annotation.Nullable;

import java.util.Locale;

/** HushGram can show a frame over a dragged seek bar. Not ported, so only its clock is here. */
public final class SeekPreview {
    private SeekPreview() {
    }

    public static boolean on() {
        return false;
    }

    public static void dragged(SeekBar bar, int position, @Nullable SeekSheet sheet, String family) {
    }

    public static void dragged(SeekBar bar, int position, @Nullable SeekSheet sheet, float speed, String family) {
    }

    public static String time(long milliseconds) {
        long seconds = milliseconds / 1000L;
        long hours = seconds / 3600L;
        long minutes = seconds / 60L % 60L;
        Locale locale = Locale.getDefault();
        return hours > 0
                ? String.format(locale, "%d:%02d:%02d", hours, minutes, seconds % 60L)
                : String.format(locale, "%d:%02d", minutes, seconds % 60L);
    }
}
