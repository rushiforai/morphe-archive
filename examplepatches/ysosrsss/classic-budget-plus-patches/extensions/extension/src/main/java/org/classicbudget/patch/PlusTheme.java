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
import android.widget.CheckBox;
import android.widget.CompoundButton;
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
        return isNight(context) ? android.R.style.Theme_Material_Dialog_Alert : android.R.style.Theme_Material_Light_Dialog_Alert;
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

        @Override public AlertDialog create() {
            AlertDialog dialog = super.create();
            prepareDialog(dialog.getWindow(), getContext());
            keepAboveKeyboard(dialog.getWindow());
            return dialog;
        }
    }

    /** A bank or notification screen has the Material theme itself; the original app's screens and most of ours do not. */
    private static boolean material(Context context) {
        return context.getTheme().resolveAttribute(android.R.attr.colorPrimary, new android.util.TypedValue(), true);
    }

    /**
     * A window of the bank and notification screens: the theme of its screen, but above the keyboard like the others.
     * The same questions and errors also appear over the original app's screens; there it is the usual window (Alert).
     */
    static final class Plain extends AlertDialog.Builder {
        private final boolean own;
        Plain(Context context) {
            super(context, material(context) ? 0 : alertTheme(context));
            own = !material(context);
        }

        @Override public AlertDialog create() {
            AlertDialog dialog = super.create();
            if (own) {
                prepareDialog(dialog.getWindow(), getContext());
                keepAboveKeyboard(dialog.getWindow());
                return dialog;
            }
            // A Material screen in the dark: the same rounded dark panel as the other windows, with the content's own colours.
            boolean material = getContext().getTheme().resolveAttribute(android.R.attr.colorPrimary, new android.util.TypedValue(), true);
            if (material && dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(isNight(getContext()) ? darkPanel(getContext()) : lightPanel(getContext()));
                plainButtons(dialog.getWindow());
            }
            keepAboveKeyboard(dialog.getWindow());
            return dialog;
        }
    }

    /**
     * A window with a text field stays above the keyboard. When the keyboard comes a moment after the window, Android 16 may
     * leave the window where it was, with its buttons under the keyboard: ask for its place again a few times. This is
     * needed at the first focus and whenever a tap on the field opens the keyboard again.
     */
    static void keepAboveKeyboard(Window window) {
        if (window == null || android.os.Build.VERSION.SDK_INT < 30) return;
        View decor = window.getDecorView();
        Runnable again = () -> { if (decor.isAttachedToWindow()) window.setAttributes(window.getAttributes()); };
        Runnable soon = () -> { for (int ms : new int[]{250, 600, 1100, 2000}) decor.postDelayed(again, ms); };
        android.util.SparseBooleanArray known = new android.util.SparseBooleanArray();
        decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            View field = decor.findFocus();
            if (!(field instanceof android.widget.EditText)) return;
            int mode = window.getAttributes().softInputMode, id = System.identityHashCode(field);
            // The platform dialog themes say "pan": only the field stays visible, the buttons and the end of a list do not.
            int mask = android.view.WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST, resize = android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE;
            if ((mode & mask) != resize) window.setSoftInputMode(mode & ~mask | resize);
            if (known.get(id)) return;
            known.put(id, true);
            soon.run();
            // The keyboard hidden with Back and opened again by a tap on the same field.
            field.setOnTouchListener((v, event) -> {
                if (event.getActionMasked() == android.view.MotionEvent.ACTION_UP) soon.run();
                return false;
            });
        });
    }

    private static Drawable darkPanel(Context context) { return panel(context, darkSurface(context)); }
    private static Drawable lightPanel(Context context) { return panel(context, Color.WHITE); }

    /** The buttons of a window are written like all other buttons of Plus, not in capitals. */
    private static void plainButtons(Window window) {
        View decor = window.getDecorView();
        decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            for (int id : new int[]{android.R.id.button1, android.R.id.button2, android.R.id.button3}) {
                View button = decor.findViewById(id);
                if (button instanceof TextView && ((TextView) button).getTransformationMethod() != null) ((TextView) button).setAllCaps(false);
            }
        });
    }

    private static Drawable panel(Context context, int color) {
        GradientDrawable panel = new GradientDrawable();
        panel.setColor(color);
        float density = context.getResources().getDisplayMetrics().density;
        panel.setCornerRadius(14 * density);
        return new InsetDrawable(panel, Math.round(16 * density));
    }

    /** "Reading…" with a spinner, on the panel of the other windows. */
    static android.app.ProgressDialog progress(Context context, String text) {
        android.app.ProgressDialog wait = new android.app.ProgressDialog(context, alertTheme(context));
        wait.setMessage(text);
        wait.setIndeterminate(true);
        prepareDate(wait.getWindow(), context);
        wait.show();
        return wait;
    }

    /** The calendar has its own colours: only the panel and the buttons of the other windows. */
    static void prepareDate(Window window, Context context) {
        if (window == null) return;
        window.setBackgroundDrawable(isNight(context) ? darkPanel(context) : lightPanel(context));
        plainButtons(window);
    }

    static void prepareDialog(Window window, Context context) {
        if (window == null) return;
        plainButtons(window);
        if (!isNight(context)) {
            window.setBackgroundDrawable(lightPanel(context));
            applyVisibleMarks(window);
            return;
        }
        int surface = darkSurface(context);
        window.setBackgroundDrawable(darkPanel(context));
        View decor = window.getDecorView();
        disableForceDark(decor);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
            applyPalette(decor, surface, true);
            visibleMarks(decor);
        });
    }

    static void applyOledWindow(Window window) {
        View decor = window.getDecorView();
        window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
        Runnable update = () -> applyPalette(decor, Color.BLACK, false);
        decor.getViewTreeObserver().addOnGlobalLayoutListener(update::run);
        decor.getViewTreeObserver().addOnScrollChangedListener(update::run);
    }

    /** Checkboxes, radio buttons and field lines of a Holo screen: the marks and colours of the Material screens, in the dark also when they are off. */
    static void applyVisibleMarks(Window window) {
        View decor = window.getDecorView();
        decor.getViewTreeObserver().addOnGlobalLayoutListener(() -> visibleMarks(decor));
    }

    private static void mark(CompoundButton button, Drawable old) {
        // setButtonDrawable() also sets the minimum height to the icon's: keep the row as high as it was.
        int height = button.getMinHeight();
        button.setButtonDrawable(new VisibleMark(button.getResources().getDisplayMetrics().density, old == null ? 0 : old.getIntrinsicWidth(), button instanceof CheckBox, isNight(button.getContext())));
        if (height > 0) button.setMinHeight(height);
    }

    private static final ColorStateList FIELD_LINE = new ColorStateList(
        new int[][]{{android.R.attr.state_focused}, {}}, new int[]{0xff83d5e3, 0xff8d999f});
    private static final ColorStateList LIGHT_FIELD_LINE = new ColorStateList(
        new int[][]{{android.R.attr.state_focused}, {}}, new int[]{0xff00796b, 0xff7d888d});

    private static void visibleMarks(View view) {
        if (Build.VERSION.SDK_INT < 23) return; // No way to ask for the present mark.
        if (view instanceof CheckBox || view instanceof RadioButton) {
            CompoundButton button = (CompoundButton) view;
            Drawable icon = button.getButtonDrawable();
            // Exactly this class = Holo; the Material mark is an animated one and is visible.
            if (icon != null && icon.getClass() == StateListDrawable.class)
                mark(button, icon);
        }
        if (view instanceof android.widget.CheckedTextView) {
            android.widget.CheckedTextView row = (android.widget.CheckedTextView) view;
            Drawable icon = row.getCheckMarkDrawable();
            if (icon != null && icon.getClass() == StateListDrawable.class) {
                boolean many = row.getParent() instanceof android.widget.AbsListView
                    && ((android.widget.AbsListView) row.getParent()).getChoiceMode() == android.widget.AbsListView.CHOICE_MODE_MULTIPLE;
                row.setCheckMarkDrawable(new VisibleMark(row.getResources().getDisplayMetrics().density, icon.getIntrinsicWidth(), many, isNight(row.getContext())));
            }
        }
        // The line and the corner of a drop-down list or a field: dark on dark they made the list look like plain text.
        if (view instanceof android.widget.Spinner || view instanceof android.widget.EditText) {
            Drawable line = view.getBackground();
            if (line != null && line.getClass() == StateListDrawable.class && view.getBackgroundTintList() == null)
                view.setBackgroundTintList(isNight(view.getContext()) ? FIELD_LINE : LIGHT_FIELD_LINE);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) visibleMarks(group.getChildAt(i));
        }
    }

    /** A field made in a light screen has a black cursor, which cannot be seen in a dark window. */
    private static void visibleCursor(TextView field) {
        Drawable cursor = field.getTextCursorDrawable();
        if (cursor == null || cursor.getColorFilter() != null) return;
        cursor = cursor.mutate();
        cursor.setColorFilter(0xff83d5e3, android.graphics.PorterDuff.Mode.SRC_IN);
        field.setTextCursorDrawable(cursor);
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
            if (label instanceof android.widget.EditText && Build.VERSION.SDK_INT >= 29) visibleCursor(label);
            if (label instanceof RadioButton) {
                RadioButton radio = (RadioButton) label;
                Drawable icon = radio.getButtonDrawable();
                if (!(icon instanceof VisibleMark)) {
                    mark(radio, icon);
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
    private static final class VisibleMark extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final int size;
        private final boolean square;
        private final boolean night;
        private boolean checked;
        private boolean enabled = true;
        private int alpha = 255;

        VisibleMark(float density, int originalWidth, boolean square, boolean night) {
            this.night = night;
            this.density = density;
            this.square = square;
            size = Math.max(originalWidth, Math.round(24 * density));
        }

        @Override public void draw(Canvas canvas) {
            float x = getBounds().exactCenterX();
            float y = getBounds().exactCenterY();
            paint.setColor(night ? (!enabled ? 0xff77828a : checked ? 0xff83d5e3 : 0xffbcc7cf)
                : !enabled ? 0xffaeb6ba : checked ? 0xff00796b : 0xff5f6b70);
            paint.setAlpha(alpha);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            if (square) {
                float half = 8 * density;
                if (checked && !night) {
                    paint.setStyle(Paint.Style.FILL_AND_STROKE);
                    canvas.drawRoundRect(x - half, y - half, x + half, y + half, 2 * density, 2 * density, paint);
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setColor(Color.WHITE);
                    paint.setAlpha(alpha);
                    canvas.drawLine(x - 4.5f * density, y, x - 1.2f * density, y + 3.5f * density, paint);
                    canvas.drawLine(x - 1.2f * density, y + 3.5f * density, x + 4.8f * density, y - 3.5f * density, paint);
                    return;
                }
                canvas.drawRoundRect(x - half, y - half, x + half, y + half, 2 * density, 2 * density, paint);
                // Light strokes only: the system force dark would turn a dark tick on a light fill into light on light.
                if (checked) {
                    canvas.drawLine(x - 4.5f * density, y, x - 1.2f * density, y + 3.5f * density, paint);
                    canvas.drawLine(x - 1.2f * density, y + 3.5f * density, x + 4.8f * density, y - 3.5f * density, paint);
                }
                return;
            }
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
