package app.ra1nify.f4t.extension.keyboard;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/** Hue ring color picker dialog. */
final class ColorPickerDialog {

    private static final float RING_WIDTH_RATIO = 0.11f;
    private static final float SQUARE_FILL = 0.9f;
    private static final float SQRT_2 = 1.41421356f;
    private static final int WHEEL_MAX_DP = 210;
    private static final int[] SPECTRUM = {
            0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000,
    };

    interface OnColorPicked {
        void onPicked(int color);
    }

    private ColorPickerDialog() {
    }

    static void show(Activity activity, String title, int initialColor, OnColorPicked callback) {
        final float[] hsv = new float[3];
        Color.colorToHSV(initialColor, hsv);
        if (hsv[1] == 0f && hsv[2] == 0f) hsv[2] = 1f;

        int secondary = SettingsEntry.resolveThemeColor(activity,
                android.R.attr.textColorSecondary, Color.GRAY);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int padding = dp(activity, 20);
        root.setPadding(padding, padding, padding, padding);

        // Preview row: swatch left, hex value right (tap opens the hex editor).
        LinearLayout previewRow = new LinearLayout(activity);
        previewRow.setOrientation(LinearLayout.HORIZONTAL);
        previewRow.setGravity(Gravity.CENTER_VERTICAL);

        View swatch = new View(activity);
        LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(
                dp(activity, 40), dp(activity, 40));
        previewRow.addView(swatch, swatchParams);

        TextView hex = new TextView(activity);
        hex.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        hex.setTextColor(secondary);
        hex.setPadding(dp(activity, 12), dp(activity, 8), dp(activity, 12), dp(activity, 8));
        LinearLayout.LayoutParams hexParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        hex.setGravity(Gravity.END);
        previewRow.addView(hex, hexParams);
        root.addView(previewRow);

        HueWheelView wheel = new HueWheelView(activity);
        LinearLayout.LayoutParams wheelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, WHEEL_MAX_DP));
        wheelParams.topMargin = dp(activity, 16);
        root.addView(wheel, wheelParams);

        final int[] current = {initialColor};
        Runnable update = () -> {
            int color = Color.HSVToColor(hsv);
            current[0] = color;
            GradientDrawable background = new GradientDrawable();
            background.setColor(color);
            background.setCornerRadius(dp(activity, 10));
            swatch.setBackground(background);
            hex.setText(String.format(Locale.US, "#%08X", color));
            wheel.setHsv(hsv[0], hsv[1], hsv[2]);
        };
        wheel.setListener(new HueWheelView.Listener() {
            @Override
            public void onHue(float hue) {
                hsv[0] = hue;
                update.run();
            }

            @Override
            public void onSaturationValue(float saturation, float value) {
                hsv[1] = saturation;
                hsv[2] = value;
                update.run();
            }
        });
        hex.setOnClickListener(v -> showHexEditor(activity, current[0], picked -> {
            Color.colorToHSV(picked, hsv);
            if (hsv[1] == 0f && hsv[2] == 0f) hsv[2] = 1f;
            update.run();
        }));

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(root)
                .create();

        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        footerParams.topMargin = dp(activity, 16);
        root.addView(footer, footerParams);

        int accent = resolveHostColor(activity, "coui_color_primary_blue",
                SettingsEntry.resolveThemeColor(activity, android.R.attr.colorAccent, Color.BLUE));
        TextView cancel = createCouiButton(activity,
                activity.getString(android.R.string.cancel));
        GradientDrawable cancelBg = new GradientDrawable();
        cancelBg.setColor(Color.TRANSPARENT);
        cancelBg.setCornerRadius(dp(activity, 24));
        cancel.setBackground(cancelBg);
        cancel.setTextColor(accent);
        cancel.setOnClickListener(v -> dialog.dismiss());
        footer.addView(cancel);

        TextView ok = createCouiButton(activity, activity.getString(android.R.string.ok));
        GradientDrawable okBg = new GradientDrawable();
        okBg.setColor(accent);
        okBg.setCornerRadius(dp(activity, 24));
        ok.setBackground(okBg);
        ok.setTextColor(Color.WHITE);
        ok.setOnClickListener(v -> {
            dialog.dismiss();
            callback.onPicked(current[0]);
        });
        LinearLayout.LayoutParams okParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        okParams.leftMargin = dp(activity, 12);
        footer.addView(ok, okParams);

        wheel.setHsv(hsv[0], hsv[1], hsv[2]);
        update.run();

        // Opaque rounded panel: the host dialog window background is translucent, which let
        // the settings page ghost through the picker (black smear at the bottom).
        int surface = resolveHostColor(activity, "coui_color_surface",
                SettingsEntry.resolveThemeColor(activity, android.R.attr.windowBackground, Color.WHITE));
        GradientDrawable panel = new GradientDrawable();
        panel.setColor(surface);
        panel.setCornerRadius(dp(activity, 24));
        root.setBackground(panel);
        if (dialog.getWindow() != null) {
            GradientDrawable windowPanel = new GradientDrawable();
            windowPanel.setColor(surface);
            windowPanel.setCornerRadius(dp(activity, 24));
            dialog.getWindow().setBackgroundDrawable(windowPanel);
        }
        dialog.show();
    }

    /** COUI stock button via reflection, with a platform Button fallback. */
    private static TextView createCouiButton(Activity activity, String text) {
        try {
            Class<?> cls = Class.forName("com.coui.appcompat.button.COUIButton", false,
                    activity.getClassLoader());
            TextView button = (TextView) cls.getConstructor(Context.class).newInstance(activity);
            button.setText(text);
            button.setPadding(dp(activity, 16), dp(activity, 10), dp(activity, 16),
                    dp(activity, 10));
            return button;
        } catch (Throwable ignored) {
            Button button = new Button(activity);
            button.setText(text);
            return button;
        }
    }

    private static void showHexEditor(Activity activity, int initialColor,
                                      OnColorPicked callback) {
        EditText input = new EditText(activity);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setSingleLine(true);
        input.setText(String.format(Locale.US, "#%08X", initialColor));
        input.setSelection(input.getText().length());
        int pad = dp(activity, 20);
        input.setPadding(pad, pad, pad, pad);
        new AlertDialog.Builder(activity)
                .setTitle(KbStrings.get(activity, "f4t_kb_hex_title", "Hex Color"))
                .setView(input)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    try {
                        callback.onPicked(Color.parseColor(input.getText().toString().trim()));
                    } catch (Throwable ignored) {
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    /** Hue ring with inset saturation/value table, ported from the realOS HueWheel. */
    private static final class HueWheelView extends View {

        interface Listener {
            void onHue(float hue);

            void onSaturationValue(float saturation, float value);
        }

        private static final int ZONE_NONE = 0;
        private static final int ZONE_RING = 1;
        private static final int ZONE_SQUARE = 2;

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float hue;
        private float saturation;
        private float value = 1f;
        private int zone = ZONE_NONE;
        private Listener listener;

        HueWheelView(Context context) {
            super(context);
        }

        void setListener(Listener listener) {
            this.listener = listener;
        }

        void setHsv(float hue, float saturation, float value) {
            this.hue = hue;
            this.saturation = saturation;
            this.value = value;
            invalidate();
        }

        private float side() {
            return Math.min(getWidth(), getHeight());
        }

        private float outerRadius() {
            return side() / 2f;
        }

        private float ringWidth() {
            return side() * RING_WIDTH_RATIO;
        }

        private float innerRadius() {
            return outerRadius() - ringWidth();
        }

        private float tableEdge() {
            return innerRadius() * SQRT_2 * SQUARE_FILL;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float side = side();
            if (side <= 0f) return;
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float outer = side / 2f;
            float ringW = side * RING_WIDTH_RATIO;
            float inner = outer - ringW;
            float edge = tableEdge();
            float left = cx - edge / 2f;
            float top = cy - edge / 2f;

            // Hue ring: annulus with a sweep gradient, red seam at 3 o'clock.
            Path ringPath = new Path();
            ringPath.setFillType(Path.FillType.EVEN_ODD);
            ringPath.addOval(new RectF(cx - outer, cy - outer, cx + outer, cy + outer),
                    Path.Direction.CW);
            ringPath.addOval(new RectF(cx - inner, cy - inner, cx + inner, cy + inner),
                    Path.Direction.CW);
            paint.setStyle(Paint.Style.FILL);
            paint.setShader(new SweepGradient(cx, cy, SPECTRUM, null));
            canvas.drawPath(ringPath, paint);
            paint.setShader(null);

            // Hue indicator at mid-ring.
            double radians = Math.toRadians(hue);
            float mid = (outer + inner) / 2f;
            float ix = cx + mid * (float) Math.cos(radians);
            float iy = cy + mid * (float) Math.sin(radians);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.WHITE);
            canvas.drawCircle(ix, iy, ringW * 0.42f, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(ringW * 0.12f);
            paint.setColor(Color.argb(140, 140, 140, 140));
            canvas.drawCircle(ix, iy, ringW * 0.42f, paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.HSVToColor(new float[]{hue, 1f, 1f}));
            canvas.drawCircle(ix, iy, ringW * 0.26f, paint);

            // Saturation/value table: pure hue, white gradient from the left (saturation
            // increases rightward), black gradient from the top (value decreases downward).
            RectF table = new RectF(left, top, left + edge, top + edge);
            float corner = edge * 0.08f;
            paint.setShader(null);
            paint.setColor(Color.HSVToColor(new float[]{hue, 1f, 1f}));
            canvas.drawRoundRect(table, corner, corner, paint);
            paint.setShader(new LinearGradient(table.left, 0, table.right, 0,
                    Color.WHITE, Color.TRANSPARENT, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(table, corner, corner, paint);
            paint.setShader(new LinearGradient(0, table.top, 0, table.bottom,
                    Color.TRANSPARENT, Color.BLACK, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(table, corner, corner, paint);
            paint.setShader(null);

            // Table thumb: soft shadow ring under a white ring.
            float thumbX = table.left + clamp01(saturation) * edge;
            float thumbY = table.top + (1f - clamp01(value)) * edge;
            float thumbRadius = dp(getContext(), 10);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(getContext(), 3));
            paint.setColor(Color.argb(41, 0, 0, 0));
            canvas.drawCircle(thumbX, thumbY, thumbRadius, paint);
            paint.setStrokeWidth(dp(getContext(), 2));
            paint.setColor(Color.WHITE);
            canvas.drawCircle(thumbX, thumbY, thumbRadius, paint);
            paint.setStrokeWidth(0f);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            float x = event.getX();
            float y = event.getY();
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    zone = wheelZone(x, y);
                    if (zone == ZONE_NONE) return false;
                    applyZone(zone, x, y);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (zone != ZONE_NONE) applyZone(zone, x, y);
                    return zone != ZONE_NONE;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    boolean handled = zone != ZONE_NONE;
                    zone = ZONE_NONE;
                    return handled;
                default:
                    return super.onTouchEvent(event);
            }
        }

        private int wheelZone(float x, float y) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            double distance = Math.hypot(x - cx, y - cy);
            if (distance >= innerRadius() && distance <= outerRadius()) return ZONE_RING;
            if (distance <= innerRadius()) return ZONE_SQUARE;
            return ZONE_NONE;
        }

        private void applyZone(int zone, float x, float y) {
            if (listener == null) return;
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            if (zone == ZONE_RING) {
                double degrees = Math.toDegrees(Math.atan2(y - cy, x - cx));
                listener.onHue((float) ((degrees + 360.0) % 360.0));
            } else if (zone == ZONE_SQUARE) {
                float edge = tableEdge();
                float left = cx - edge / 2f;
                float top = cy - edge / 2f;
                float clampedX = Math.max(left, Math.min(left + edge, x));
                float clampedY = Math.max(top, Math.min(top + edge, y));
                listener.onSaturationValue(
                        clamp01((clampedX - left) / edge),
                        clamp01(1f - (clampedY - top) / edge));
            }
        }

        private static float clamp01(float value) {
            return Math.max(0f, Math.min(1f, value));
        }
    }

    private static int resolveHostColor(Activity activity, String name, int fallback) {
        try {
            int id = activity.getResources().getIdentifier(name, "color", activity.getPackageName());
            if (id != 0) return activity.getResources().getColor(id, activity.getTheme());
        } catch (Throwable ignored) {
        }
        return fallback;
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }
}
