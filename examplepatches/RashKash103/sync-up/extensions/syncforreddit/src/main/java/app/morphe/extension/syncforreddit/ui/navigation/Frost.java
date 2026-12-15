package app.morphe.extension.syncforreddit.ui.navigation;

import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.View;

import androidx.annotation.Nullable;

import java.lang.reflect.Method;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Frosted glass behind the pill, from Android 17 QPR2, where a view can blur what is drawn
 * beneath it.
 *
 * <p>{@code View.setBackdropRenderEffect} is not in the SDK this is built against, so it is found
 * by name, and its being there is the test for whether the phone can do it: it arrived in API
 * 37.2, which a whole number cannot say. The pill's color is let through by a share so the blur
 * shows, and the blur is cut to the pill's rounded outline, which its background already gives.
 */
final class Frost {
    /** How much of the pill's own color is kept over the blur. */
    private static final int KEPT = 0xB0;

    /** How far the blur reaches, in density pixels. */
    private static final float BLUR_DP = 18f;

    private static boolean looked;
    @Nullable
    private static Method backdrop;

    private Frost() {}

    /** @return Whether this phone can blur behind a view. */
    static boolean can() {
        if (!looked) {
            looked = true;
            if (Build.VERSION.SDK_INT >= 37) {
                try {
                    backdrop = View.class.getMethod("setBackdropRenderEffect", RenderEffect.class);
                } catch (Throwable ignored) {
                    backdrop = null;
                }
            }
        }
        return backdrop != null;
    }

    /** Only reached where {@link #can()} found the method, which needs Android 17. */
    @android.annotation.SuppressLint("NewApi")
    static void over(View shell, GradientDrawable shape, int color) {
        if (!can() || !SyncUpSettings.flag(NavigationPill.FROST, true)) return;
        try {
            float radius = BLUR_DP * shell.getResources().getDisplayMetrics().density;
            backdrop.invoke(shell, RenderEffect.createBlurEffect(radius, radius,
                    Shader.TileMode.CLAMP));
            shape.setColor((color & 0x00FFFFFF) | (KEPT << 24));
            shell.setClipToOutline(true);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "navigation pill: no frosted glass: " + ex);
        }
    }
}
