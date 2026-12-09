// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketColorPickerView.java
// Java / Android API 26+ / Reusable 2D HSV Color Pad, 360-degree Hue Slider, Hex Input & Quick Anchor Palette

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Spanned;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * Lightweight, zero-dependency Android API 26+ HSV color picker widget featuring:
 * <ul>
 *   <li>2D Saturation &times; Value pad rendered via two sequential {@code drawRoundRect} shader
 *       passes (avoiding Android API 26&ndash;27 hardware-accelerated {@code ComposeShader}
 *       artifacts),</li>
 *   <li>360&deg; 7-stop rainbow Hue spectrum bar with circular live-hue thumb,</li>
 *   <li>Bidirectional uppercase {@code #RRGGBB} hex input guarded against {@link TextWatcher}
 *       recursion, and</li>
 *   <li>10 crisp 24dp quick-start anchor color dots.</li>
 * </ul>
 */
final class LocketColorPickerView extends LinearLayout {

    interface OnColorChangedListener {
        void onColorChanged(int color);
    }

    private static final int[] ANCHOR_COLORS = {
            0xFFFF453A, // Crimson
            0xFFFF7A00, // Tangerine
            0xFFFFB800, // Locket Gold
            0xFFA8FF78, // Neon Lime
            0xFF00D2FF, // Cyan
            0xFF2575FC, // Electric Blue
            0xFF7B2FF7, // Ultraviolet
            0xFFFF2D87, // Hot Pink
            0xFFFFFFFF, // Pure White
            0xFF14161F, // Obsidian
    };

    private static final int[] HUE_SPECTRUM_COLORS = {
            0xFFFF0000,
            0xFFFFFF00,
            0xFF00FF00,
            0xFF00FFFF,
            0xFF0000FF,
            0xFFFF00FF,
            0xFFFF0000,
    };

    private final LocketTheme theme;
    private final float[] hsv = new float[]{14f, 0.82f, 1.0f};
    private final SvPadView svPadView;
    private final HueSliderView hueSliderView;
    private final View previewDot;
    private final EditText hexInput;
    private final View[] anchorDotViews = new View[ANCHOR_COLORS.length];

    private int currentColor = 0xFFFF512F;
    private boolean suppressHexWatcher;
    private OnColorChangedListener listener;

    LocketColorPickerView(Context context) {
        this(context, new LocketTheme(context));
    }

    LocketColorPickerView(Context context, LocketTheme theme) {
        super(context);
        this.theme = theme != null ? theme : new LocketTheme(context);
        setOrientation(VERTICAL);

        // 1. 2D Saturation x Value Pad (128dp tall, 14dp rounded corners)
        svPadView = new SvPadView(context);
        LinearLayout.LayoutParams padLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                this.theme.dp(128)
        );
        svPadView.setLayoutParams(padLp);
        addView(svPadView);

        // 2. 360-degree Hue Spectrum Slider (26dp tall)
        hueSliderView = new HueSliderView(context);
        LinearLayout.LayoutParams hueLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                this.theme.dp(26)
        );
        hueLp.topMargin = this.theme.dp(10);
        hueSliderView.setLayoutParams(hueLp);
        addView(hueSliderView);

        // 3. Hex Input Row (live color swatch + "HEX" label + #RRGGBB EditText)
        LinearLayout hexRow = new LinearLayout(context);
        hexRow.setOrientation(HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams hexRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        hexRowLp.topMargin = this.theme.dp(10);
        hexRow.setLayoutParams(hexRowLp);

        previewDot = new View(context);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(
                this.theme.dp(28),
                this.theme.dp(28)
        );
        dotLp.rightMargin = this.theme.dp(10);
        previewDot.setLayoutParams(dotLp);
        hexRow.addView(previewDot);

        TextView hexLabel = new TextView(context);
        hexLabel.setText("HEX");
        hexLabel.setTextColor(LocketTheme.COLOR_WHITE_50);
        hexLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hexLabel.setTypeface(this.theme.fontBold);
        hexLabel.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams hexLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        hexLabelLp.rightMargin = this.theme.dp(8);
        hexLabel.setLayoutParams(hexLabelLp);
        hexRow.addView(hexLabel);

        hexInput = new EditText(context);
        hexInput.setHint("#FF512F");
        hexInput.setHintTextColor(LocketTheme.COLOR_WHITE_50);
        hexInput.setTextColor(LocketTheme.COLOR_WHITE);
        hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        hexInput.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hexInput.setSingleLine(true);
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        hexInput.setPadding(this.theme.dp(12), this.theme.dp(7), this.theme.dp(12), this.theme.dp(7));
        hexInput.setBackground(this.theme.buildSubCardBackground());
        hexInput.setFilters(new InputFilter[]{
                new UppercaseHexFilter(),
                new InputFilter.LengthFilter(7),
        });
        hexInput.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
        ));
        hexInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (suppressHexWatcher || s == null) {
                    return;
                }
                String raw = s.toString().trim();
                String normalized = raw.startsWith("#") ? raw : ("#" + raw);
                if (normalized.length() == 7) {
                    int parsed = parseRgbHexOrZero(normalized);
                    if (parsed != 0) {
                        applyColorInternal(parsed, false, true);
                    }
                }
            }
        });
        hexRow.addView(hexInput);
        addView(hexRow);

        // 4. 10 Quick-Start Anchor Color Dots (24dp circles)
        LinearLayout anchorRow = new LinearLayout(context);
        anchorRow.setOrientation(HORIZONTAL);
        anchorRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams anchorRowLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        anchorRowLp.topMargin = this.theme.dp(10);
        anchorRow.setLayoutParams(anchorRowLp);

        int dotSize = this.theme.dp(24);
        for (int i = 0; i < ANCHOR_COLORS.length; i++) {
            final int anchorColor = ANCHOR_COLORS[i];
            FrameLayout cell = new FrameLayout(context);
            cell.setLayoutParams(new LinearLayout.LayoutParams(
                    0,
                    this.theme.dp(30),
                    1f
            ));
            View dot = new View(context);
            FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(dotSize, dotSize);
            dLp.gravity = Gravity.CENTER;
            dot.setLayoutParams(dLp);
            cell.setOnClickListener(v -> applyColorInternal(anchorColor, true, true));
            cell.addView(dot);
            anchorDotViews[i] = dot;
            anchorRow.addView(cell);
        }
        addView(anchorRow);

        setColor(currentColor);
    }

    /** Sets the active opaque RGB color without invoking {@link OnColorChangedListener}. */
    void setColor(int color) {
        applyColorInternal(0xFF000000 | (color & 0x00FFFFFF), true, false);
    }

    /** Returns the currently selected opaque ARGB color ({@code 0xFFRRGGBB}). */
    int getColor() {
        return currentColor;
    }

    /** Registers a callback notified whenever the user drags or enters a new color. */
    void setOnColorChangedListener(OnColorChangedListener listener) {
        this.listener = listener;
    }

    /** Formats an ARGB color int as uppercase {@code #RRGGBB}. */
    static String formatHexRgb(int color) {
        return String.format(Locale.US, "#%06X", color & 0x00FFFFFF);
    }

    private void applyColorInternal(int opaqueColor, boolean updateHexText, boolean notifyListener) {
        currentColor = 0xFF000000 | (opaqueColor & 0x00FFFFFF);
        float prevHue = hsv[0];
        Color.colorToHSV(currentColor, hsv);
        // Preserve the user's Hue slider position on pure grayscale values (white/black/gray).
        if (hsv[1] < 0.001f || hsv[2] < 0.001f) {
            hsv[0] = prevHue;
        }
        svPadView.onHueOrSvChanged();
        hueSliderView.invalidate();
        refreshPreviewDot();
        refreshAnchorDots();
        if (updateHexText) {
            syncHexInputText(formatHexRgb(currentColor));
        }
        if (notifyListener && listener != null) {
            listener.onColorChanged(currentColor);
        }
    }

    private void updateFromHsv(boolean hueChanged) {
        currentColor = Color.HSVToColor(0xFF, hsv);
        if (hueChanged) {
            svPadView.invalidateHueShader();
        }
        svPadView.invalidate();
        hueSliderView.invalidate();
        refreshPreviewDot();
        refreshAnchorDots();
        syncHexInputText(formatHexRgb(currentColor));
        if (listener != null) {
            listener.onColorChanged(currentColor);
        }
    }

    private void syncHexInputText(String hex) {
        if (hexInput == null) {
            return;
        }
        CharSequence existing = hexInput.getText();
        if (existing != null && hex.equals(existing.toString())) {
            return;
        }
        suppressHexWatcher = true;
        try {
            hexInput.setText(hex);
            hexInput.setSelection(hex.length());
        } finally {
            suppressHexWatcher = false;
        }
    }

    private void refreshPreviewDot() {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(currentColor);
        bg.setStroke(theme.dp(1), LocketTheme.COLOR_WHITE_20);
        previewDot.setBackground(bg);
    }

    private void refreshAnchorDots() {
        int activeRgb = currentColor & 0x00FFFFFF;
        for (int i = 0; i < ANCHOR_COLORS.length; i++) {
            int col = ANCHOR_COLORS[i];
            boolean selected = (col & 0x00FFFFFF) == activeRgb;
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.OVAL);
            bg.setColor(col);
            if (selected) {
                bg.setStroke(theme.dp(2), LocketTheme.COLOR_GOLD);
            } else {
                int strokeColor = col == 0xFF14161F ? 0x4DFFFFFF : 0x26FFFFFF;
                bg.setStroke(theme.dp(1), strokeColor);
            }
            anchorDotViews[i].setBackground(bg);
        }
    }

    private static int parseRgbHexOrZero(String hex) {
        if (hex == null || hex.length() != 7 || hex.charAt(0) != '#') {
            return 0;
        }
        try {
            return 0xFF000000 | Integer.parseInt(hex.substring(1), 16);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    private static void setParentTouchLock(View view, boolean disallow) {
        ViewParent parent = view.getParent();
        if (parent != null) {
            parent.requestDisallowInterceptTouchEvent(disallow);
        }
    }

    private static final class UppercaseHexFilter implements InputFilter {
        @Override
        public CharSequence filter(
                CharSequence source,
                int start,
                int end,
                Spanned dest,
                int dstart,
                int dend
        ) {
            boolean destAlreadyHasHash = false;
            if (dest != null) {
                for (int i = 0; i < dstart; i++) {
                    if (dest.charAt(i) == '#') {
                        destAlreadyHasHash = true;
                        break;
                    }
                }
                if (!destAlreadyHasHash) {
                    for (int i = dend; i < dest.length(); i++) {
                        if (dest.charAt(i) == '#') {
                            destAlreadyHasHash = true;
                            break;
                        }
                    }
                }
            }
            StringBuilder out = new StringBuilder(end - start);
            for (int i = start; i < end; i++) {
                char c = source.charAt(i);
                if (c == '#' && dstart == 0 && !destAlreadyHasHash && out.length() == 0) {
                    out.append('#');
                } else if ((c >= '0' && c <= '9')
                        || (c >= 'A' && c <= 'F')
                        || (c >= 'a' && c <= 'f')) {
                    out.append(Character.toUpperCase(c));
                }
            }
            return out.toString();
        }
    }

    /**
     * 2D Saturation &times; Value canvas rendered strictly via two sequential {@code drawRoundRect}
     * passes (Pass 1: horizontal {@code WHITE -> hueColor}; Pass 2: vertical
     * {@code TRANSPARENT -> BLACK}) with zero {@code ComposeShader} usage.
     */
    private final class SvPadView extends View {
        private final Paint satPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint valPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint reticleShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint reticleFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint reticleRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF padRect = new RectF();
        private final float cornerRadius;
        private final float insetPx;
        private final float reticleRadius;

        private float lastShaderHue = -1f;
        private int lastW = -1;
        private int lastH = -1;

        SvPadView(Context context) {
            super(context);
            this.cornerRadius = theme.dp(14);
            this.insetPx = theme.dp(2);
            this.reticleRadius = theme.dp(9);

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(theme.dp(1));
            borderPaint.setColor(0x28FFFFFF);

            reticleShadowPaint.setStyle(Paint.Style.STROKE);
            reticleShadowPaint.setStrokeWidth(theme.dp(4));
            reticleShadowPaint.setColor(0x80000000);

            reticleFillPaint.setStyle(Paint.Style.FILL);

            reticleRingPaint.setStyle(Paint.Style.STROKE);
            reticleRingPaint.setStrokeWidth(theme.dp(2));
            reticleRingPaint.setColor(Color.WHITE);
        }

        void invalidateHueShader() {
            lastShaderHue = -1f;
        }

        void onHueOrSvChanged() {
            lastShaderHue = -1f;
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            padRect.set(insetPx, insetPx, Math.max(insetPx, w - insetPx), Math.max(insetPx, h - insetPx));
            lastW = -1;
            lastH = -1;
            lastShaderHue = -1f;
        }

        private void ensureShaders() {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            if (w != lastW || h != lastH || Math.abs(hsv[0] - lastShaderHue) > 0.01f) {
                int hueColor = Color.HSVToColor(0xFF, new float[]{hsv[0], 1f, 1f});
                satPaint.setShader(new LinearGradient(
                        padRect.left, padRect.top,
                        padRect.right, padRect.top,
                        Color.WHITE, hueColor,
                        Shader.TileMode.CLAMP
                ));
                lastShaderHue = hsv[0];
            }
            if (w != lastW || h != lastH) {
                valPaint.setShader(new LinearGradient(
                        padRect.left, padRect.top,
                        padRect.left, padRect.bottom,
                        Color.TRANSPARENT, Color.BLACK,
                        Shader.TileMode.CLAMP
                ));
                lastW = w;
                lastH = h;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (padRect.width() <= 0f || padRect.height() <= 0f) {
                return;
            }
            ensureShaders();

            // Pass 1: horizontal saturation gradient (WHITE -> pure Hue)
            canvas.drawRoundRect(padRect, cornerRadius, cornerRadius, satPaint);
            // Pass 2: vertical value gradient (TRANSPARENT -> BLACK)
            canvas.drawRoundRect(padRect, cornerRadius, cornerRadius, valPaint);
            // Subtle inner border
            canvas.drawRoundRect(padRect, cornerRadius, cornerRadius, borderPaint);

            // Double-ring touch reticle
            float cx = padRect.left + hsv[1] * padRect.width();
            float cy = padRect.top + (1f - hsv[2]) * padRect.height();
            float minX = padRect.left + reticleRadius * 0.65f;
            float maxX = padRect.right - reticleRadius * 0.65f;
            float minY = padRect.top + reticleRadius * 0.65f;
            float maxY = padRect.bottom - reticleRadius * 0.65f;
            float drawX = Math.max(minX, Math.min(maxX, cx));
            float drawY = Math.max(minY, Math.min(maxY, cy));

            reticleFillPaint.setColor(currentColor);
            canvas.drawCircle(drawX, drawY, reticleRadius, reticleShadowPaint);
            canvas.drawCircle(drawX, drawY, reticleRadius - theme.dp(1), reticleFillPaint);
            canvas.drawCircle(drawX, drawY, reticleRadius - theme.dp(1), reticleRingPaint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event == null || padRect.width() <= 0f || padRect.height() <= 0f) {
                return false;
            }
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                setParentTouchLock(this, true);
                float sat = (event.getX() - padRect.left) / padRect.width();
                float val = 1f - ((event.getY() - padRect.top) / padRect.height());
                hsv[1] = Math.max(0f, Math.min(1f, sat));
                hsv[2] = Math.max(0f, Math.min(1f, val));
                updateFromHsv(false);
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                setParentTouchLock(this, false);
                if (action == MotionEvent.ACTION_UP) {
                    performClick();
                }
                return true;
            }
            return super.onTouchEvent(event);
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }
    }

    /** 360-degree rainbow Hue spectrum bar with circular live-hue thumb. */
    private final class HueSliderView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final float thumbRadius;
        private final float trackHeight;

        HueSliderView(Context context) {
            super(context);
            this.thumbRadius = theme.dp(10);
            this.trackHeight = theme.dp(14);

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(theme.dp(1));
            borderPaint.setColor(0x24FFFFFF);

            thumbShadowPaint.setStyle(Paint.Style.STROKE);
            thumbShadowPaint.setStrokeWidth(theme.dp(3));
            thumbShadowPaint.setColor(0x70000000);

            thumbFillPaint.setStyle(Paint.Style.FILL);

            thumbRingPaint.setStyle(Paint.Style.STROKE);
            thumbRingPaint.setStrokeWidth(theme.dp(2));
            thumbRingPaint.setColor(Color.WHITE);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            float left = thumbRadius;
            float right = Math.max(left + 1f, w - thumbRadius);
            float top = (h - trackHeight) * 0.5f;
            float bottom = top + trackHeight;
            trackRect.set(left, top, right, bottom);
            trackPaint.setShader(new LinearGradient(
                    left, top,
                    right, top,
                    HUE_SPECTRUM_COLORS,
                    null,
                    Shader.TileMode.CLAMP
            ));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (trackRect.width() <= 0f) {
                return;
            }
            float radius = trackHeight * 0.5f;
            canvas.drawRoundRect(trackRect, radius, radius, trackPaint);
            canvas.drawRoundRect(trackRect, radius, radius, borderPaint);

            float frac = Math.max(0f, Math.min(1f, hsv[0] / 360f));
            float cx = trackRect.left + frac * trackRect.width();
            float cy = trackRect.centerY();
            int pureHue = Color.HSVToColor(0xFF, new float[]{hsv[0], 1f, 1f});

            thumbFillPaint.setColor(pureHue);
            canvas.drawCircle(cx, cy, thumbRadius, thumbShadowPaint);
            canvas.drawCircle(cx, cy, thumbRadius - theme.dp(1), thumbFillPaint);
            canvas.drawCircle(cx, cy, thumbRadius - theme.dp(1), thumbRingPaint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event == null || trackRect.width() <= 0f) {
                return false;
            }
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                setParentTouchLock(this, true);
                float frac = (event.getX() - trackRect.left) / trackRect.width();
                float clamped = Math.max(0f, Math.min(1f, frac));
                hsv[0] = clamped * 360f;
                if (hsv[0] >= 360f) {
                    hsv[0] = 359.5f;
                }
                updateFromHsv(true);
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                setParentTouchLock(this, false);
                if (action == MotionEvent.ACTION_UP) {
                    performClick();
                }
                return true;
            }
            return super.onTouchEvent(event);
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }
    }
}
