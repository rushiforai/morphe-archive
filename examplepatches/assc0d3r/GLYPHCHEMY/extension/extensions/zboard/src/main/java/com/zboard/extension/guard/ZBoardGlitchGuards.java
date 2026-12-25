package com.zboard.extension.guard;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.RequiresApi;

import java.util.function.Consumer;

/**
 * Guards fixing known v1.0.1 glitches:
 * 1. Cross-window blur fallback listener (API 31+)
 * 2. Safe density-scaled toolbar height [0.85x..1.25x] of 44dp
 * 3. Monet Enter color hash tracking for stale wallpaper colors
 * 4. Seamless gesture navigation bar window setup (API 30+)
 * 5. Conflict detection when stacked with jasonwu1994/Gboard-patches
 */
public final class ZBoardGlitchGuards {
    private static int sLastMonetAccentHash = 0;

    private ZBoardGlitchGuards() {}

    /** Returns safe toolbar height in px clamped to [0.85x..1.25x] of 44dp. */
    public static int computeSafeToolbarHeightPx(Context context, float requestedScale) {
        float density = context.getResources().getDisplayMetrics().density;
        float clamped = Math.max(0.85f, Math.min(1.25f, requestedScale));
        return Math.round(44f * density * clamped);
    }

    /** Returns alpha fallback when cross-window blur is unavailable. */
    public static float resolveFallbackGlassAlpha(boolean oledPitchBlack) {
        return oledPitchBlack ? 1.00f : 0.94f;
    }

    /** Detects if jasonwu1994/Gboard-patches frosted glass or rounded panel prefs are active. */
    public static boolean hasGboardPatchesGlassConflict(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = context.getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
        return prefs.getBoolean("frosted_glass_enabled", false)
                || prefs.getBoolean("rounded_panel_enabled", false);
    }

    /** Re-hashes system_accent1_500; returns true if the Monet accent changed. */
    public static boolean hasMonetAccentChanged(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 31) return false;
        try {
            int color = context.getColor(android.R.color.system_accent1_500);
            int hash = Integer.hashCode(color);
            if (hash != sLastMonetAccentHash) {
                sLastMonetAccentHash = hash;
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /** Applies seamless edge-to-edge gesture bar setup (API 30+). */
    public static void applySeamlessGestureBar(Window window) {
        if (window == null) return;
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
        }
        window.setBackgroundDrawableResource(android.R.color.transparent);
    }

    @RequiresApi(31)
    public static void attachBlurListener(WindowManager wm, Consumer<Boolean> listener) {
        if (wm != null && listener != null) {
            wm.addCrossWindowBlurEnabledListener(listener);
        }
    }

    @RequiresApi(31)
    public static void detachBlurListener(WindowManager wm, Consumer<Boolean> listener) {
        if (wm != null && listener != null) {
            wm.removeCrossWindowBlurEnabledListener(listener);
        }
    }

    public static void applyToolbarMinHeight(View view, int minHeightPx) {
        if (view != null) {
            view.setMinimumHeight(minHeightPx);
        }
    }
}
