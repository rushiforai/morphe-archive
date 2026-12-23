package app.morphe.extension.syncforreddit.ui.glass;

import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.navigation.Frost;

/**
 * The glass look on dialogs: Sync's own, built by its dialog builders, and every dialog of this
 * bundle's, which are all shown through one place. An ordinary dialog becomes a pane of glass
 * floating over the dimmed screen. One that fills the screen, the PIN asked for as the app
 * opens, is given the wash instead, so nothing behind it shows through.
 */
public final class GlassDialogs {
    private GlassDialogs() {}

    /** Called as one of Sync's dialog builders makes its dialog, and as one of ours is shown. */
    public static void dress(@Nullable Dialog dialog) {
        try {
            if (dialog == null || !GlassLook.isWatching() || !GlassConfig.on || !GlassConfig.dialogs) return;
            Window window = dialog.getWindow();
            if (window == null) return;
            View decor = window.getDecorView();
            float density = decor.getResources().getDisplayMetrics().density;
            boolean dark = t7.s.e();
            WindowManager.LayoutParams at = window.getAttributes();
            boolean fills = at.width == ViewGroup.LayoutParams.MATCH_PARENT
                    && at.height == ViewGroup.LayoutParams.MATCH_PARENT;
            if (fills) {
                int background;
                try {
                    background = gb.i.Q(dark);
                } catch (Throwable ex) {
                    background = dark ? 0xFF1C1C1E : 0xFFF5F5F7;
                }
                int accent;
                try {
                    accent = GlassConfig.hue != 0 ? GlassConfig.hue : gb.i.q();
                } catch (Throwable ex) {
                    accent = 0xFF6750A4;
                }
                window.setBackgroundDrawable(new Aurora(background, accent, dark));
                return;
            }
            GradientDrawable pane = new GradientDrawable();
            pane.setCornerRadius((GlassConfig.cornerDp + 8) * density);
            // Over the dimmed screen a dialog has to stay readable, so it is the glass at its
            // most solid rather than at the strength the feed is given.
            pane.setColor(solid(GlassLook.fillColor(dark), dark));
            int edge = GlassLook.edgeColor(dark);
            if (edge != 0) pane.setStroke(Math.max(1, Math.round(density)), edge);
            int inset = Math.round(16 * density);
            window.setBackgroundDrawable(new InsetDrawable(pane, inset));
            Frost.behind(decor, true);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not dress a dialog: " + ex);
        }
    }

    /** The glass color made opaque enough to read on, over whatever the dim leaves. */
    private static int solid(int fill, boolean dark) {
        int base = dark ? 0x1C1C1E : 0xF7F7FA;
        int alpha = fill >>> 24;
        int r = mix((base >> 16) & 0xFF, (fill >> 16) & 0xFF, alpha);
        int g = mix((base >> 8) & 0xFF, (fill >> 8) & 0xFF, alpha);
        int b = mix(base & 0xFF, fill & 0xFF, alpha);
        return 0xF2000000 | (r << 16) | (g << 8) | b;
    }

    private static int mix(int under, int over, int alpha) {
        return (under * (255 - alpha) + over * alpha) / 255;
    }
}
