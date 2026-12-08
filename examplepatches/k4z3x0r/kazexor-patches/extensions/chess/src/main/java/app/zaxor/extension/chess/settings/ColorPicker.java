/*
 * Derived from hyzor/hyzor-morphe-patches & ImNoammm/Noams-Morphe-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.extension.chess.settings;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.Shader;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

import app.zaxor.extension.chess.ChessI18n;

/**
 * Modern HSV Color Picker presented inside a Royal Atelier animated StudioBottomSheet
 * with quick harmonic swatches, live hex entry, and tactile saturation/hue controls.
 */
final class ColorPicker {
    interface Listener {
        void onColor(int color);
    }

    private static final int[] QUICK_SWATCHES = {
        0xFF10B981, 0xFF06B6D4, 0xFF3B82F6, 0xFF6366F1,
        0xFF8B5CF6, 0xFFEC4899, 0xFFF43F5E, 0xFFF59E0B
    };

    private ColorPicker() {}

    static void show(Activity activity, String title, int initial, Listener listener) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        StudioThemeEngine.Tokens t = StudioThemeEngine.resolve(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        float[] hsv = new float[3];
        Color.colorToHSV(initial | 0xFF000000, hsv);

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);

        Swatch preview = new Swatch(activity);
        EditText hex = new EditText(activity);
        SaturationValue square = new SaturationValue(activity, hsv);
        Hue hue = new Hue(activity, hsv);
        boolean[] typing = {false};
        Runnable changed = () -> {
            int color = Color.HSVToColor(hsv);
            preview.setColor(color);
            if (!typing[0]) hex.setText(String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF));
            square.invalidate();
            hue.invalidate();
        };
        square.onChange = changed;
        hue.onChange = changed;

        content.addView(square, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.round(190 * density)));
        LinearLayout.LayoutParams hueParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.round(28 * density));
        hueParams.topMargin = Math.round(12 * density);
        content.addView(hue, hueParams);

        // Quick vibrant swatch strip
        LinearLayout quickRow = new LinearLayout(activity);
        quickRow.setOrientation(LinearLayout.HORIZONTAL);
        quickRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams qLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        qLp.topMargin = Math.round(12 * density);
        for (int i = 0; i < QUICK_SWATCHES.length; i++) {
            final int swColor = QUICK_SWATCHES[i];
            View dot = new View(activity);
            dot.setBackground(StudioComponents.roundedRect(swColor, Math.round(14 * density),
                Math.max(1, Math.round(1 * density)), t.border));
            dot.setContentDescription(String.format(Locale.ROOT, "#%06X", swColor & 0xFFFFFF));
            LinearLayout.LayoutParams dLp = new LinearLayout.LayoutParams(0, Math.round(26 * density), 1f);
            if (i > 0) dLp.setMarginStart(Math.round(6 * density));
            dot.setOnClickListener(v -> {
                StudioComponents.hapticTap(v, t);
                Color.colorToHSV(swColor, hsv);
                changed.run();
            });
            quickRow.addView(dot, dLp);
        }
        content.addView(quickRow, qLp);

        // Live preview swatch + styled hex EditText
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = Math.round(14 * density);
        row.addView(preview, new LinearLayout.LayoutParams(Math.round(58 * density), Math.round(42 * density)));
        hex.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        hex.setSingleLine(true);
        hex.setHint("#RRGGBB");
        hex.setContentDescription(ChessI18n.t("Mã màu HEX", "HEX color code"));
        hex.setTextColor(t.textPrimary);
        hex.setHintTextColor(t.textMuted);
        hex.setPadding(Math.round(14 * density), Math.round(10 * density), Math.round(14 * density), Math.round(10 * density));
        hex.setBackground(StudioComponents.roundedRect(t.cardElevated, Math.round(12 * density),
            Math.max(1, Math.round(1 * density)), t.border));
        LinearLayout.LayoutParams hexParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hexParams.leftMargin = Math.round(12 * density);
        row.addView(hex, hexParams);
        content.addView(row, rowParams);

        hex.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable editable) {
                String text = editable.toString().trim();
                if (!text.startsWith("#")) text = "#" + text;
                if (text.length() != 7) return;
                try {
                    Color.colorToHSV(Color.parseColor(text), hsv);
                } catch (IllegalArgumentException e) {
                    return;
                }
                typing[0] = true;
                changed.run();
                typing[0] = false;
            }
        });
        changed.run();

        // Action buttons (pinned sticky footer so Apply is always visible above keyboard)
        Dialog[] holder = new Dialog[1];
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        TextView cancelBtn = StudioComponents.secondaryButton(activity, t, ChessI18n.t("Hủy", "Cancel"), v -> {
            if (holder[0] != null) holder[0].dismiss();
        });
        actions.addView(cancelBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        View gap = new View(activity);
        actions.addView(gap, new LinearLayout.LayoutParams(Math.round(10 * density), 1));

        TextView okBtn = StudioComponents.primaryButton(activity, t, ChessI18n.t("Áp dụng màu", "Apply Color"), v -> {
            if (holder[0] != null) holder[0].dismiss();
            listener.onColor(Color.HSVToColor(hsv));
        });
        actions.addView(okBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f));

        holder[0] = StudioComponents.createBottomSheet(activity, t, title,
            ChessI18n.t("Kéo bảng màu, chọn mẫu nhanh hoặc nhập mã HEX", "Drag gradient, pick a quick swatch, or type a HEX code"),
            content, actions);
        if (holder[0] != null) holder[0].show();
    }

    private static final class Swatch extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        Swatch(Activity activity) { super(activity); }

        void setColor(int color) {
            paint.setColor(color | 0xFF000000);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float radius = getHeight() / 3.5f;
            rect.set(0, 0, getWidth(), getHeight());
            canvas.drawRoundRect(rect, radius, radius, paint);
        }
    }

    private static final class SaturationValue extends View {
        private final float[] hsv;
        private final float[] pureHsv = {0f, 1f, 1f};
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private int cachedW = -1;
        private int cachedH = -1;
        private float cachedHue = -1f;
        Runnable onChange;

        SaturationValue(Activity activity, float[] hsv) {
            super(activity);
            this.hsv = hsv;
            ring.setStyle(Paint.Style.STROKE);
        }

        private float inset() {
            return 10 * getResources().getDisplayMetrics().density;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth(), h = getHeight();
            float inset = inset();
            if (w <= 2f * inset || h <= 2f * inset) return;
            float left = inset, top = inset, right = w - inset, bottom = h - inset;
            if (w != cachedW || h != cachedH || Math.abs(hsv[0] - cachedHue) > 0.01f) {
                cachedW = w;
                cachedH = h;
                cachedHue = hsv[0];
                pureHsv[0] = hsv[0];
                int pure = Color.HSVToColor(pureHsv);
                Shader saturation = new LinearGradient(left, 0, right, 0, Color.WHITE, pure, Shader.TileMode.CLAMP);
                Shader value = new LinearGradient(0, top, 0, bottom, Color.WHITE, Color.BLACK, Shader.TileMode.CLAMP);
                paint.setShader(new ComposeShader(value, saturation, PorterDuff.Mode.MULTIPLY));
            }
            float radius = 14 * getResources().getDisplayMetrics().density;
            rect.set(left, top, right, bottom);
            canvas.drawRoundRect(rect, radius, radius, paint);
            float x = left + hsv[1] * (right - left), y = top + (1 - hsv[2]) * (bottom - top);
            float r = 10 * getResources().getDisplayMetrics().density;
            ring.setStrokeWidth(r / 3);
            ring.setColor(Color.BLACK);
            canvas.drawCircle(x, y, r, ring);
            ring.setStrokeWidth(r / 5);
            ring.setColor(Color.WHITE);
            canvas.drawCircle(x, y, r, ring);
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            float inset = inset();
            float availW = getWidth() - 2f * inset;
            float availH = getHeight() - 2f * inset;
            if (availW <= 0f || availH <= 0f) return true;
            hsv[1] = Math.max(0f, Math.min(1f, (event.getX() - inset) / availW));
            hsv[2] = 1f - Math.max(0f, Math.min(1f, (event.getY() - inset) / availH));
            if (onChange != null) onChange.run();
            return true;
        }
    }

    private static final class Hue extends View {
        private static final int[] SPECTRUM = {
            0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF,
            0xFF0000FF, 0xFFFF00FF, 0xFFFF0000
        };
        private final float[] hsv;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint marker = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        Runnable onChange;

        Hue(Activity activity, float[] hsv) {
            super(activity);
            this.hsv = hsv;
            marker.setStyle(Paint.Style.STROKE);
            marker.setColor(Color.WHITE);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w > 0) {
                paint.setShader(new LinearGradient(0, 0, w, 0, SPECTRUM, null, Shader.TileMode.CLAMP));
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight();
            if (w <= h || h <= 0f) return;
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, h / 2, h / 2, paint);
            float x = h / 2 + hsv[0] / 360f * (w - h);
            marker.setStrokeWidth(h / 7);
            canvas.drawCircle(x, h / 2, h / 2 - h / 14, marker);
        }

        @SuppressLint("ClickableViewAccessibility")
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            float availW = getWidth() - getHeight();
            if (availW <= 0f) return true;
            hsv[0] = Math.max(0f, Math.min(359.9f, (event.getX() - getHeight() / 2f) / availW * 360f));
            if (onChange != null) onChange.run();
            return true;
        }
    }
}
