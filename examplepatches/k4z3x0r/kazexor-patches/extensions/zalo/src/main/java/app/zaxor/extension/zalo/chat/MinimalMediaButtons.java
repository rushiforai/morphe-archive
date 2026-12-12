/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.content.Context;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Opt-in declutter switch hiding floating quick-forward/share & quick-heart action icons
 * rendered next to photo, video, GIF, and link bubbles inside chat threads ({@code default = false}).
 */
public final class MinimalMediaButtons {
    private MinimalMediaButtons() { }

    /** Opt-in toggle (default OFF so stock Zalo quick-share and quick-heart buttons stay visible). */
    public static boolean isHidden(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_QUICK_MEDIA_BUTTONS, false);
    }

    /** Hooked at entry of {@code ChatRow} quick-forward visibility getter and quick-heart predicate. */
    public static boolean isHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_QUICK_MEDIA_BUTTONS);
        boolean hidden = isHidden(context);
        if (hidden) {
            Hits.hideQuickMediaButtons();
        }
        return hidden;
    }

    /** Pure-JVM helper for {@code ChatRow.setForceHiddenForwardBtn(Z)V}. */
    public static boolean resolveForceHidden(boolean original, boolean hideQuickButtons) {
        return original || hideQuickButtons;
    }

    /** Hooked at entry of {@code ChatRow.setForceHiddenForwardBtn(Z)V}. */
    public static boolean resolveForceHidden(boolean original) {
        return resolveForceHidden(original, isHidden());
    }
}
