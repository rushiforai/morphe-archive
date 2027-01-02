/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Copyright (C) 2026 lavin33
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches;

import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;

import app.morphe.extension.youtube.settings.Settings;

/**
 * Draws the tab of a miniplayer that is hidden at a side of the screen as glass.
 */
@SuppressWarnings("unused")
public final class MiniplayerTabGlassPatch {

    private static final boolean GLASS = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
            && Settings.MINIPLAYER_TAB_GLASS.get();

    private static final int TAB_ID = ResourceUtils.getIdIdentifier("miniplayer_chevron_container");

    /**
     * Injection point.
     * <p>
     * Called when the layout that holds the player and the miniplayer is laid out, as when the miniplayer moves.
     * The tab is a child of it, inflated when the app first needs it.
     */
    public static void onWatchLayout(ViewGroup watchLayout) {
        if (GLASS && TAB_ID != 0) installTab(watchLayout, TAB_ID);
    }

    static void installTab(ViewGroup watchLayout, int tabId) {
        try {

            for (int i = 0, count = watchLayout.getChildCount(); i < count; i++) {
                View tab = watchLayout.getChildAt(i);
                if (tab.getId() != tabId) continue;

                if (tab.getBackground() instanceof GradientDrawable background) {
                    final float radius = background.getCornerRadius();
                    new PageGlassHost(tab, false) {
                        @Override
                        public float getCornerRadius(RectF capsule) {
                            return Math.min(radius, capsule.height() / 2);
                        }
                    }.install();
                }
                return;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "onWatchLayout failure", ex);
        }
    }
}
