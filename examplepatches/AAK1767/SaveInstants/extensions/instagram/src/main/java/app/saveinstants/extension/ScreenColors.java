/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Trimmed to the parts the Save Instants pages use: Instagram's own light and dark settings
 * colours (its Prism palette), the dialog theme, the bar icons, an input field and a chevron.
 */
package app.saveinstants.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.view.Window;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

final class ScreenColors {
    final boolean light;
    final int background;
    final int title;
    final int summary;
    final int hint;
    final int heading;
    final int accent;
    final int card;
    final int outline;
    final int iconSurface;
    final int onAccent;

    @Nullable
    private static volatile Boolean night;

    private static final ScreenColors DARK = new ScreenColors(false, 0xFF0C1014, 0xFFF8F9F9, 0xFFA2AAB4, 0xFF8E95A0,
            0xFF8593FF, 0xFFF8F9F9, 0xFF0C1014, 0xFF2B3036, 0xFF25292E, 0xFF0C1014);
    private static final ScreenColors LIGHT = new ScreenColors(true, Color.WHITE, 0xFF0C1014, 0xFF6A717A, 0xFF6F7680,
            0xFF3849DA, 0xFF0C1014, Color.WHITE, 0xFFDBDFE4, 0xFFF3F5F7, Color.WHITE);

    private ScreenColors(boolean light, int background, int title, int summary, int hint, int heading, int accent,
            int card, int outline, int iconSurface, int onAccent) {
        this.light = light;
        this.background = background;
        this.title = title;
        this.summary = summary;
        this.hint = hint;
        this.heading = heading;
        this.accent = accent;
        this.card = card;
        this.outline = outline;
        this.iconSurface = iconSurface;
        this.onAccent = onAccent;
    }

    /** The colours to paint with now: dark when the Instagram screen the page opened over was, else light. */
    static ScreenColors current() {
        Boolean known = night;
        if (known == null) {
            Context app = Utils.getContext();
            known = app != null && isNight(app);
        }
        return known ? DARK : LIGHT;
    }

    /** Remembers whether [context], the Instagram screen a page opens over, is in dark mode. */
    static void followNight(@Nullable Context context) {
        if (context != null) night = isNight(context);
    }

    private static boolean isNight(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    /** The framework theme dialogs are built with, so what this class doesn't paint still reads. */
    int theme() {
        return light ? android.R.style.Theme_Material_Light_NoActionBar : android.R.style.Theme_Material_NoActionBar;
    }

    /** Dark status and navigation bar icons over a light page, light ones over a dark one. */
    @SuppressWarnings("deprecation")
    void paintBars(@Nullable Window window) {
        View decor = window == null ? null : window.peekDecorView();
        if (decor == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            android.view.WindowInsetsController bars = window.getInsetsController();
            if (bars == null) return;
            int both = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            bars.setSystemBarsAppearance(light ? both : 0, both);
            return;
        }
        int both = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        int now = decor.getSystemUiVisibility();
        decor.setSystemUiVisibility(light ? now | both : now & ~both);
    }

    /** Styles an input field in the page's colours without changing its input type. */
    static void styleField(EditText field) {
        ScreenColors colors = current();
        float density = field.getResources().getDisplayMetrics().density;
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(colors.iconSurface);
        surface.setCornerRadius(12 * density);
        surface.setStroke(Math.round(density), colors.outline);
        field.setBackground(surface);
        field.setTextColor(colors.title);
        field.setHintTextColor(colors.hint);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        int sides = Math.round(14 * density);
        int ends = Math.round(10 * density);
        field.setPaddingRelative(sides, ends, sides, ends);
    }

    /** A translucent copy of [color], half strength, for a ripple. */
    static int half(int color) {
        return (color & 0x00FFFFFF) | 0x80000000;
    }

    /**
     * A chevron drawn in code, since Instagram's APK gives the patch no resource for one. It points
     * the way the row reads, so it mirrors in a right-to-left layout.
     */
    static final class Chevron extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Chevron(int color, float stroke) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(color);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            float half = bounds.height() * 0.19f;
            float reach = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? -half / 2 : half / 2;
            float x = bounds.exactCenterX();
            float y = bounds.exactCenterY();
            path.rewind();
            path.moveTo(x - reach, y - half);
            path.lineTo(x + reach, y);
            path.lineTo(x - reach, y + half);
            canvas.drawPath(path, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}