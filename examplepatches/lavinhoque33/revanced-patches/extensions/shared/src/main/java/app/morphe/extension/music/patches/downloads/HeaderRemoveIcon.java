/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-28.
 */
package app.morphe.extension.music.patches.downloads;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.view.View;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;

/**
 * The remove icon of a header whose Download button removes the list without the list being saved whole: Music's
 * own trash can, centred on a disc that has the fill of the button, the size of the button. It is the background of
 * the tap view that is laid over the button, so it covers the stock arrow and moves with the button.
 *
 * <p>The fill is looked at on the button itself: the header is a server-driven view, so its colors are not ours
 * to read. The button is drawn into a small bitmap and a pixel beside its icon is taken, so the disc matches the
 * theme and the header's own style. The fill of that pixel is usually translucent, so it is laid over the app
 * background to hide the arrow.
 */
final class HeaderRemoveIcon {
    /** Music's own trash can, present on every supported version; it is the icon of its Remove download items. */
    private static final String ICON = "yt_outline_trash_can_vd_theme_24";
    private static final int ICON_DP = 24;
    /** Where the fill is taken, from the left edge, as a fraction of the width: beside the arrow, inside the disc. */
    private static final float SAMPLE_AT = 0.1f;
    /** The tonal fill of Music's round header buttons when the button shows none that can be read, of 255. */
    private static final int TONAL_ALPHA = 26;

    private HeaderRemoveIcon() {}

    /** The fill of the button as ARGB, or 0 when it cannot be read (not laid out, not drawn, or transparent). */
    static int fillOf(View button) {
        int width = button.getWidth();
        int height = button.getHeight();
        if (width <= 0 || height <= 0) return 0;

        Bitmap bitmap = null;
        try {
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            button.draw(new Canvas(bitmap));
            int pixel = bitmap.getPixel(Math.round(width * SAMPLE_AT), height / 2);
            return (pixel >>> 24) == 0 ? 0 : pixel;
        } catch (RuntimeException unreadable) {
            Logger.printDebug(() -> "HeaderRemoveIcon: could not read the fill of the button: " + unreadable);
            return 0;
        } finally {
            if (bitmap != null) bitmap.recycle();
        }
    }

    /**
     * @param fill the fill of the button, {@link #fillOf}; 0 takes the tonal fill of Music's header buttons
     * @return the drawable that covers a button of the size, or null when this version has no such icon
     */
    @Nullable
    static Drawable cover(Context context, int width, int height, int fill) {
        int icon = ResourceUtils.getDrawableIdentifier(ICON);
        if (icon == 0 || width <= 0 || height <= 0) return null;

        try {
            Drawable glyph = context.getDrawable(icon).mutate();
            int foreground = BaseThemeUtils.getAppForegroundColor();
            glyph.setTint(foreground);

            int tonal = (TONAL_ALPHA << 24) | (foreground & 0xFFFFFF);
            GradientDrawable disc = new GradientDrawable();
            disc.setColor(opaque(BaseThemeUtils.getAppBackgroundColor(), (fill >>> 24) == 0 ? tonal : fill));
            disc.setCornerRadius(Math.min(width, height) / 2f);

            LayerDrawable layers = new LayerDrawable(new Drawable[]{disc, glyph});
            int size = DownloadedCheck.dp(ICON_DP);
            layers.setLayerSize(1, size, size);
            layers.setLayerGravity(1, Gravity.CENTER);
            return layers;
        } catch (RuntimeException unavailable) {
            Logger.printDebug(() -> "HeaderRemoveIcon: no remove icon on this version: " + unavailable);
            return null;
        }
    }

    /** The opaque color a fill (ARGB) shows as over an opaque base: nothing of the base shows through. */
    static int opaque(int base, int fill) {
        int alpha = fill >>> 24;
        int red = mix((base >> 16) & 0xFF, (fill >> 16) & 0xFF, alpha);
        int green = mix((base >> 8) & 0xFF, (fill >> 8) & 0xFF, alpha);
        int blue = mix(base & 0xFF, fill & 0xFF, alpha);
        return 0xFF000000 | (red << 16) | (green << 8) | blue;
    }

    private static int mix(int base, int over, int alpha) {
        return Math.round((base * (255 - alpha) + over * alpha) / 255f);
    }
}
