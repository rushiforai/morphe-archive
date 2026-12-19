package org.classicbudget.patch;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.RadioButton;
import android.widget.TextView;

/** Explicit backgrounds and foregrounds for Plus windows, including on OEM versions of force dark. */
final class PlusTheme {
    static final String DARK_STYLE = "dark_style";
    static final String GRAY = "gray";
    static final String BLACK = "black";
    private static final int DARK_SURFACE = 0xff242424;

    private PlusTheme() {}

    static boolean isNight(Context context) {
        return Build.VERSION.SDK_INT >= 29
            && !"off".equals(context.getSharedPreferences("cb-plus-ui", 0).getString("dark", "system"))
            && (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    static String darkStyle(Context context) {
        String value = context.getSharedPreferences("cb-plus-ui", 0).getString(DARK_STYLE, GRAY);
        return BLACK.equals(value) ? BLACK : GRAY;
    }

    static boolean isOled(Context context) {
        return isNight(context) && BLACK.equals(darkStyle(context));
    }

    static int darkSurface(Context context) {
        return isOled(context) ? Color.BLACK : DARK_SURFACE;
    }

    static int alertTheme(Context context) {
        return isNight(context) ? android.R.style.Theme_Material_Dialog_Alert : 0;
    }

    static void disableForceDark(View view) {
        // Legacy builds compile with an older SDK than the renderer API.
        if (Build.VERSION.SDK_INT < 29) return;
        try {
            View.class.getMethod("setForceDarkAllowed", boolean.class).invoke(view, false);
        } catch (ReflectiveOperationException ignored) {}
    }

    static final class Alert extends AlertDialog.Builder {
        Alert(Context context) {
            super(context, alertTheme(context));
        }

        /** [material]: the Material dialog look of "To review" and Enable Banking also in a Holo screen (light mode). */
        Alert(Context context, boolean material) {
            super(context, material ? (isNight(context) ? android.R.style.Theme_Material_Dialog_Alert
                : android.R.style.Theme_Material_Light_Dialog_Alert) : alertTheme(context));
        }

        @Override public AlertDialog create() {
            AlertDialog dialog = super.create();
            prepareDialog(dialog.getWindow(), getContext());
            return dialog;
        }
    }

    static void prepareDialog(Window window, Context context) {
        if (window == null || !isNight(context)) return;
        int surface = darkSurface(context);
        GradientDrawable panel = new GradientDrawable();
        panel.setColor(surface);
        float density = context.getResources().getDisplayMetrics().density;
        panel.setCornerRadius(14 * density);
        window.setBackgroundDrawable(new InsetDrawable(panel, Math.round(16 * density)));
        View decor = window.getDecorView();
        disableForceDark(decor);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> applyPalette(decor, surface, true));
    }

    static void applyOledWindow(Window window) {
        View decor = window.getDecorView();
        window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
        Runnable update = () -> applyPalette(decor, Color.BLACK, false);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(update::run);
        decor.getViewTreeObserver().addOnScrollChangedListener(update::run);
    }

    private static void applyPalette(View view, int surface, boolean explicitText) {
        Drawable background = view.getBackground();
        if (background != null) darkenSurface(background.mutate(), surface);
        if (explicitText && view instanceof TextView) {
            TextView label = (TextView) view;
            int text = label.getTextColors().getDefaultColor();
            if (lightness(text) < 155) {
                int disabled = 0xffa5a5a5;
                label.setTextColor(new ColorStateList(
                    new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{disabled, lighten(text)}));
            }
            ColorStateList hints = label.getHintTextColors();
            if (hints != null && lightness(hints.getDefaultColor()) < 145) label.setHintTextColor(0xffaaaaaa);
            if (label instanceof RadioButton) {
                RadioButton radio = (RadioButton) label;
                Drawable icon = radio.getButtonDrawable();
                if (!(icon instanceof VisibleRadio)) {
                    float density = radio.getResources().getDisplayMetrics().density;
                    radio.setButtonDrawable(new VisibleRadio(density, icon == null ? 0 : icon.getIntrinsicWidth()));
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) applyPalette(group.getChildAt(i), surface, explicitText);
        }
    }

    private static void darkenSurface(Drawable drawable, int surface) {
        if (drawable instanceof ColorDrawable) {
            ColorDrawable color = (ColorDrawable) drawable;
            if (isLightSurface(color.getColor())) color.setColor(surface);
        } else if (drawable instanceof GradientDrawable && Build.VERSION.SDK_INT >= 24) {
            GradientDrawable shape = (GradientDrawable) drawable;
            ColorStateList fill = shape.getColor();
            if (fill != null && !fill.isStateful() && isLightSurface(fill.getDefaultColor())) shape.setColor(surface);
        } else if (drawable instanceof InsetDrawable) {
            darkenSurface(((InsetDrawable) drawable).getDrawable(), surface);
        } else if (drawable instanceof LayerDrawable) {
            LayerDrawable layers = (LayerDrawable) drawable;
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                if (layers.getId(i) != android.R.id.mask) darkenSurface(layers.getDrawable(i), surface);
            }
        } else if (drawable instanceof StateListDrawable) {
            // Touch the resting surface only, leaving the visual feedback on pressed/checked rows intact.
            try {
                int count = (Integer) StateListDrawable.class.getMethod("getStateCount").invoke(drawable);
                for (int i = 0; i < count; i++) {
                    int[] states = (int[]) StateListDrawable.class.getMethod("getStateSet", int.class).invoke(drawable, i);
                    if (states.length == 0) {
                        Drawable normal = (Drawable) StateListDrawable.class.getMethod("getStateDrawable", int.class).invoke(drawable, i);
                        darkenSurface(normal, surface);
                    }
                }
            } catch (ReflectiveOperationException ignored) {}
        }
    }

    private static boolean isLightSurface(int color) {
        int red = Color.red(color);
        int green = Color.green(color);
        int blue = Color.blue(color);
        int min = Math.min(red, Math.min(green, blue));
        int max = Math.max(red, Math.max(green, blue));
        return Color.alpha(color) >= 240 && min >= 205 && max - min <= 38;
    }

    private static int lightness(int color) {
        return (3 * Color.red(color) + 6 * Color.green(color) + Color.blue(color)) / 10;
    }

    private static int lighten(int color) {
        return Color.rgb((510 + Color.red(color)) / 3, (510 + Color.green(color)) / 3, (510 + Color.blue(color)) / 3);
    }

    /** The stock Holo off mark has a translucent outline, even when the label is on a dark panel. */
    private static final class VisibleRadio extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final int size;
        private boolean checked;
        private boolean enabled = true;
        private int alpha = 255;

        VisibleRadio(float density, int originalWidth) {
            this.density = density;
            size = Math.max(originalWidth, Math.round(24 * density));
        }

        @Override public void draw(Canvas canvas) {
            float x = getBounds().exactCenterX();
            float y = getBounds().exactCenterY();
            paint.setColor(!enabled ? 0xff77828a : checked ? 0xff83d5e3 : 0xffbcc7cf);
            paint.setAlpha(alpha);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            canvas.drawCircle(x, y, 8 * density, paint);
            if (checked) {
                paint.setStyle(Paint.Style.FILL);
                canvas.drawCircle(x, y, 4 * density, paint);
            }
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public boolean isStateful() { return true; }
        @Override public void setAlpha(int alpha) { this.alpha = alpha; invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }

        @Override protected boolean onStateChange(int[] state) {
            boolean newChecked = false;
            boolean newEnabled = false;
            for (int item : state) {
                if (item == android.R.attr.state_checked) newChecked = true;
                if (item == android.R.attr.state_enabled) newEnabled = true;
            }
            if (checked == newChecked && enabled == newEnabled) return false;
            checked = newChecked;
            enabled = newEnabled;
            invalidateSelf();
            return true;
        }
    }
}
