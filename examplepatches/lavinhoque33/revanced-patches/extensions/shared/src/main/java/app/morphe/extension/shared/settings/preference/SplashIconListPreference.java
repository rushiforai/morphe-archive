/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */

package app.morphe.extension.shared.settings.preference;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.AnimatedVectorDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

import app.morphe.extension.shared.patches.CustomBrandingPatch;
import app.morphe.extension.shared.utils.BaseThemeUtils;
import app.morphe.extension.shared.utils.Logger;

/**
 * An {@link IconListPreference} that previews the splash screen of each choice, the way the app icon picker
 * previews each icon.
 * <p>
 * A preview is a small tile with the app background and the artwork that the splash shows on it. An
 * animated artwork is shown as the logo it ends with, the one that stays on screen. The app's own splash is
 * shown as the launcher icon, which is what Android's starting window shows for it.
 */
@SuppressWarnings({"unused", "deprecation"})
public class SplashIconListPreference extends IconListPreference {

    /** Share of the tile edge that the visible part of an artwork fills, so the logo has room around it. */
    private static final float ARTWORK_FILL_FRACTION = 0.72f;

    /** Edge in pixels of the render that finds the visible part of an artwork. */
    private static final int PROBE_SIZE_PX = 96;

    /** Alpha from which a pixel of an artwork counts as visible. */
    private static final int VISIBLE_ALPHA = 24;

    private static final float OUTLINE_WIDTH_DP = 1f;
    private static final int OUTLINE_ALPHA = 0x66;

    /** Previews by splash key and the theme colors they were drawn with, so reopening the dialog is cheap. */
    private final Map<String, Drawable> previews = new HashMap<>();

    public SplashIconListPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public SplashIconListPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public SplashIconListPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public SplashIconListPreference(Context context) {
        super(context);
    }

    @Override
    protected void showDialog(Bundle state) {
        // What "Same as app icon" shows depends on the app icon, which can change between two dialogs.
        discardIconDrawables();
        super.showDialog(state);
    }

    @NonNull
    @Override
    protected Drawable[] resolveIconDrawables() {
        CharSequence[] values = getEntryValues();
        if (values == null) {
            return new Drawable[0];
        }

        Context context = getContext();
        Drawable[] drawables = new Drawable[values.length];
        for (int i = 0, length = values.length; i < length; i++) {
            final String choice = values[i].toString();
            try {
                drawables[i] = getPreview(context, choice);
            } catch (Exception ex) {
                Logger.printException(() -> "Could not build splash preview of: " + choice, ex);
                drawables[i] = renderTile(context, null);
            }
        }

        return drawables;
    }

    @NonNull
    private Drawable getPreview(Context context, String choice) {
        String splashKey = CustomBrandingPatch.resolveSplashKey(context, choice);
        int background = BaseThemeUtils.getAppBackgroundColor();
        int foreground = BaseThemeUtils.getAppForegroundColor();
        String cacheKey = splashKey + '|' + BaseThemeUtils.isDarkModeEnabled() + '|' + background + '|' + foreground;

        Drawable preview = previews.get(cacheKey);
        if (preview == null) {
            preview = renderTile(context, splashKey);
            previews.put(cacheKey, preview);
        }

        return preview;
    }

    /**
     * Draws the tile of a splash, which is empty when the splash has nothing to show.
     * The tile is always drawn, so the choice has the same icon area as the others.
     *
     * @param splashKey a key of {@link CustomBrandingPatch#resolveSplashKey}, or null to draw an empty tile.
     */
    @NonNull
    private static Drawable renderTile(Context context, @Nullable String splashKey) {
        int background = BaseThemeUtils.getAppBackgroundColor();
        int foreground = BaseThemeUtils.getAppForegroundColor();
        int size = iconSizePx(context);
        float cornerRadius = size * ICON_CORNER_RADIUS_FRACTION;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setColor(background);
        canvas.drawRoundRect(0, 0, size, size, cornerRadius, cornerRadius, fill);

        if (splashKey != null && !drawSplash(canvas, context, splashKey, size)) {
            Logger.printWarn(() -> "Splash preview has nothing to draw for: " + splashKey);
        }

        drawOutline(canvas, context, size, cornerRadius, foreground);
        return new BitmapDrawable(context.getResources(), bitmap);
    }

    /**
     * @return False if nothing was drawn, because the splash artwork is empty or the app has no launcher icon.
     */
    private static boolean drawSplash(Canvas canvas, Context context, String splashKey, int tileSize) {
        // A pack without splash artwork has no custom splash, so the app's own is shown.
        Drawable artwork = CustomBrandingPatch.getSplashArtwork(context, splashKey);
        return artwork != null
                ? drawArtwork(canvas, artwork, tileSize)
                : drawStockIcon(canvas, context, tileSize);
    }

    private static boolean drawArtwork(Canvas canvas, Drawable artwork, int tileSize) {
        showLastFrame(artwork);

        float aspect = aspectOf(artwork);
        RectF visible = findVisibleBounds(artwork, aspect);
        if (visible == null) {
            return false;
        }

        artwork.setBounds(fitVisibleArea(tileSize, ARTWORK_FILL_FRACTION, aspect, visible));
        artwork.draw(canvas);
        return true;
    }

    /**
     * An animated splash starts blank. Ending its animation gives the logo that stays on screen.
     * A software canvas animates on the UI thread, so the end is applied when the artwork is drawn.
     */
    private static void showLastFrame(Drawable artwork) {
        if (artwork instanceof AnimatedVectorDrawable animated) {
            animated.start();
            animated.stop();
        }
    }

    private static float aspectOf(Drawable drawable) {
        int width = drawable.getIntrinsicWidth();
        int height = drawable.getIntrinsicHeight();

        return width > 0 && height > 0 ? (float) width / height : 1f;
    }

    /**
     * @return The part of the artwork that is not transparent, as fractions of its width and height,
     * or null if nothing of it is visible.
     */
    @Nullable
    private static RectF findVisibleBounds(Drawable artwork, float aspect) {
        int width = aspect >= 1f ? PROBE_SIZE_PX : Math.max(1, Math.round(PROBE_SIZE_PX * aspect));
        int height = aspect >= 1f ? Math.max(1, Math.round(PROBE_SIZE_PX / aspect)) : PROBE_SIZE_PX;
        Bitmap probe = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        int[] pixels = new int[width * height];
        try {
            artwork.setBounds(0, 0, width, height);
            artwork.draw(new Canvas(probe));
            probe.getPixels(pixels, 0, width, 0, 0, width, height);
        } finally {
            probe.recycle();
        }

        int left = width;
        int top = height;
        int right = -1;
        int bottom = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if ((pixels[y * width + x] >>> 24) >= VISIBLE_ALPHA) {
                    left = Math.min(left, x);
                    top = Math.min(top, y);
                    right = Math.max(right, x);
                    bottom = Math.max(bottom, y);
                }
            }
        }

        if (right < left || bottom < top) {
            return null;
        }

        return new RectF(
                (float) left / width,
                (float) top / height,
                (float) (right + 1) / width,
                (float) (bottom + 1) / height);
    }

    /**
     * Places an artwork so the visible part of it is centered in a square tile and fills the given share of it.
     *
     * @param aspect  Width divided by height of the whole artwork.
     * @param visible The visible part of the artwork, as fractions of its width and height.
     * @return The bounds of the whole artwork in the tile, which reach outside of it if the artwork has margins.
     */
    static Rect fitVisibleArea(int tileSize, float fill, float aspect, RectF visible) {
        float baseWidth = aspect >= 1f ? 1f : aspect;
        float baseHeight = aspect >= 1f ? 1f / aspect : 1f;
        float visibleLongSide = Math.max(visible.width() * baseWidth, visible.height() * baseHeight);
        float scale = tileSize * fill / visibleLongSide;

        float width = baseWidth * scale;
        float height = baseHeight * scale;
        int left = Math.round(tileSize / 2f - visible.centerX() * width);
        int top = Math.round(tileSize / 2f - visible.centerY() * height);

        return new Rect(left, top, left + Math.round(width), top + Math.round(height));
    }

    /**
     * Draws the launcher icon of the app, which is the starting window icon of its own splash.
     * Android shows an adaptive icon there inside a circle.
     */
    private static boolean drawStockIcon(Canvas canvas, Context context, int tileSize) {
        Drawable icon = resolveOriginalIconDrawable(context);
        if (icon == null) {
            return false;
        }

        int iconSize = Math.round(tileSize * ARTWORK_FILL_FRACTION);
        Bitmap iconBitmap = Bitmap.createBitmap(iconSize, iconSize, Bitmap.Config.ARGB_8888);
        icon.setBounds(0, 0, iconSize, iconSize);
        icon.draw(new Canvas(iconBitmap));

        float offset = (tileSize - iconSize) / 2f;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && icon instanceof AdaptiveIconDrawable) {
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            paint.setShader(new BitmapShader(iconBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            canvas.save();
            canvas.translate(offset, offset);
            canvas.drawCircle(iconSize / 2f, iconSize / 2f, iconSize / 2f, paint);
            canvas.restore();
        } else {
            canvas.drawBitmap(iconBitmap, offset, offset, null);
        }

        iconBitmap.recycle();
        return true;
    }

    /** Outlines the tile, so it stays visible where the app background is the dialog background. */
    private static void drawOutline(Canvas canvas, Context context, int size, float cornerRadius,
                                    int foreground) {
        float width = OUTLINE_WIDTH_DP * context.getResources().getDisplayMetrics().density;
        float inset = width / 2f;

        Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeWidth(width);
        outline.setColor((foreground & 0x00FFFFFF) | (OUTLINE_ALPHA << 24));
        canvas.drawRoundRect(inset, inset, size - inset, size - inset,
                cornerRadius - inset, cornerRadius - inset, outline);
    }
}
