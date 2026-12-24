/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.extension.shopee.theme;

import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.widget.ImageView;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import app.roveridev.extension.shopee.settings.PatchSettings;

/**
 * Keeps Shopee's dark icons visible in dark mode. Android's force dark already lightens plain
 * black icons, but leaves alone an icon that mixes dark and light parts, such as a dark box with
 * a white ribbon, which then stays dark on the now dark page. Such icons are drawn inverted:
 * small, partly transparent images, grey or black, with some light parts.
 * Photos and coloured icons are left as they are.
 */
@SuppressWarnings("unused")
public final class DarkIcons {

    private static final String TAG = "DarkIcons";

    /** Larger images are pictures, not icons. Icons are often shipped at three times their size. */
    private static final float MAX_ICON_DP = 64;

    private static final float MAX_ICON_SCALE = 3;

    private static final int SAMPLE_SIZE = 24;

    private static final ColorMatrixColorFilter INVERT = new ColorMatrixColorFilter(new ColorMatrix(new float[]{
            -1, 0, 0, 0, 255,
            0, -1, 0, 0, 255,
            0, 0, -1, 0, 255,
            0, 0, 0, 1, 0,
    }));

    /** Whether each image analysed so far is a dark icon. */
    private static final Map<Object, Boolean> verdicts = Collections.synchronizedMap(new WeakHashMap<>());

    /** Image views showing an icon to invert. */
    private static final Set<ImageView> toInvert = Collections.newSetFromMap(new WeakHashMap<>());

    private DarkIcons() {
    }

    /** Called by the patch at the start of the DRE image view's setImageDrawable. */
    public static void onImage(ImageView view, Drawable drawable) {
        try {
            if (drawable != null && PatchSettings.isEnabled(PatchSettings.DARK_MODE)
                    && isNightMode(view) && isDarkIcon(drawable)) {
                toInvert.add(view);
            } else {
                toInvert.remove(view);
            }
        } catch (Throwable ex) {
            Log.w(TAG, "Could not check an image", ex);
        }
    }

    /**
     * Called by the patch at the start of the DRE image view's onDraw. Shopee clears the view's
     * colour filter after setting its image, so the filter is applied here, just before drawing.
     * Setting the same filter again does not redraw the view.
     */
    public static void onDraw(ImageView view) {
        if (toInvert.contains(view)) {
            if (view.getColorFilter() != INVERT) {
                view.setColorFilter(INVERT);
            }
        } else if (view.getColorFilter() == INVERT) {
            view.clearColorFilter();
        }
    }

    private static boolean isNightMode(ImageView view) {
        int mode = view.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static boolean isDarkIcon(Drawable drawable) {
        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();
        float max = MAX_ICON_DP * Resources.getSystem().getDisplayMetrics().density * MAX_ICON_SCALE;
        if (width <= 0 || height <= 0 || width > max || height > max) {
            return false;
        }
        Object key = drawable instanceof BitmapDrawable ? ((BitmapDrawable) drawable).getBitmap() : drawable;
        if (key == null) {
            return false;
        }
        Boolean known = verdicts.get(key);
        if (known != null) {
            return known;
        }
        boolean verdict = analyse(drawable, width, height);
        verdicts.put(key, verdict);
        return verdict;
    }

    /** Samples the image small: an icon is mostly transparent, and dark and grey where it is not. */
    private static boolean analyse(Drawable drawable, int width, int height) {
        Bitmap sample = Bitmap.createBitmap(SAMPLE_SIZE, SAMPLE_SIZE, Bitmap.Config.ARGB_8888);
        Rect bounds = new Rect(drawable.getBounds());
        drawable.setBounds(0, 0, SAMPLE_SIZE, SAMPLE_SIZE);
        drawable.draw(new Canvas(sample));
        drawable.setBounds(bounds);

        int[] pixels = new int[SAMPLE_SIZE * SAMPLE_SIZE];
        sample.getPixels(pixels, 0, SAMPLE_SIZE, 0, 0, SAMPLE_SIZE, SAMPLE_SIZE);
        sample.recycle();

        int visible = 0;
        int light = 0;
        float lightness = 0;
        float chroma = 0;
        for (int pixel : pixels) {
            if (Color.alpha(pixel) < 128) {
                continue;
            }
            visible++;
            int r = Color.red(pixel), g = Color.green(pixel), b = Color.blue(pixel);
            float pixelLightness = (0.2126f * r + 0.7152f * g + 0.0722f * b) / 255f;
            lightness += pixelLightness;
            if (pixelLightness > 0.7f) {
                light++;
            }
            chroma += (Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b))) / 255f;
        }
        if (visible == 0) {
            return false;
        }
        float coverage = visible / (float) pixels.length;
        float meanLightness = lightness / visible;
        float meanChroma = chroma / visible;
        float lightShare = light / (float) visible;
        // An icon leaves some of its square transparent; a photo fills it. Plain dark icons, with no
        // light parts, are already lightened by force dark, and inverting them too would undo that.
        boolean verdict = coverage < 0.9f && meanLightness < 0.4f && meanChroma < 0.15f && lightShare >= 0.05f;
        if (verdict) {
            Log.d(TAG, "Inverting a " + width + "x" + height + " icon: coverage=" + coverage
                    + " lightness=" + meanLightness + " light parts=" + lightShare);
        }
        return verdict;
    }
}
