/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.download;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.view.View;

import androidx.annotation.Nullable;

import app.hushgram.extension.shared.Utils;

public final class TextGrab {
    private TextGrab() {
    }

    /** The open activity [view] is on, [given] when that's the one, or the one in front. */
    @Nullable
    public static Activity ownerOf(@Nullable View view, @Nullable Activity given) {
        Context context = view == null ? null : view.getContext();
        while (context instanceof ContextWrapper && !(context instanceof Activity)) context = ((ContextWrapper) context).getBaseContext();
        for (Activity each : new Activity[]{context instanceof Activity ? (Activity) context : null, given, Utils.getActivity()}) {
            if (each != null && !each.isFinishing() && !each.isDestroyed()) return each;
        }
        return null;
    }
}
