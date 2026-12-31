/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.download;

import android.content.Context;
import android.graphics.Bitmap;

import androidx.annotation.Nullable;

/** Vetra lists the sent requests by name, so it never fetches their pictures. */
public final class PictureFetch {
    private PictureFetch() {
    }

    @Nullable
    public static Bitmap fetch(Context context, String url, int size) {
        return null;
    }
}
