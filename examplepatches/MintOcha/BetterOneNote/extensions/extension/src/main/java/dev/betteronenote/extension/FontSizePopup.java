package dev.betteronenote.extension;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

/**
 * Compact horizontal Liquid Glass font size popover:
 * hero stepper + direct numeric input above a discrete-stepped Word/OneNote preset slider.
 */
public final class FontSizePopup {
    // 15 standard Word/OneNote stops; even indices (0,2,4,6,8,10,12,14) form evenly spaced axis labels.
    private static final float[] PRESET_STOPS = {
        8f, 9f, 10f, 11f, 12f, 14f, 16f, 18f, 20f, 22f, 24f, 28f, 36f, 48f, 72f
    };
    private static final float MIN_SIZE = 1f;
    private static final float MAX_SIZE = 1638f;
    private static final float DEFAULT_SIZE = 11f;

    private FontSizePopup() {}

    public static PopupWindow show(Activity activity, View anchor) {
        boolean dark = TablePopups.isDark(activity);
        int fg = dark ? 0xFFF3F3F8 : 0xFF1A1A20;
        int muted = dark ? 0xFF8E8E9E : 0xFF6B6B7A;
        int wellBg = dark ? 0x1EFFFFFF : 0x0D000000;
        int wellBorder = dark ? 0x2AFFFFFF : 0x1A000000;
        int accent = dark ? 0xFF9B51E0 : 0xFF7719AA;

        float initial = parsePoints(BetterPageBridge.getFontSize(), DEFAULT_SIZE);
        final float[] currentSize = {initial};

        int cardW = TablePopups.dp(activity, 324);
        int padH = TablePopups.dp(activity, 14);
        int padV = TablePopups.dp(activity, 12);

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(padH, padV, padH, TablePopups.dp(activity, 10));
        root.setBackground(new LiquidGlassDrawable(activity, dark, LiquidGlassDrawable.Variant.POPUP, 18f));
        root.setElevation(TablePopups.dp(activity, 14));
        // Prevent EditText from auto-focusing and popping the soft keyboard on open.
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);

        final PopupWindow popup = new PopupWindow(root, cardW, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setElevation(TablePopups.dp(activity, 14));
        popup.setInputMethodMode(PopupWindow.INPUT_METHOD_NEEDED);

        // --- 1. Hero Stepper Row: [ − ]   [ 14 pt ]   [ + ] ---
        LinearLayout heroRow = new LinearLayout(activity);
        heroRow.setOrientation(LinearLayout.HORIZONTAL);
        heroRow.setGravity(Gravity.CENTER_VERTICAL);

        Button minusBtn = makeStepButton(activity, "−", "Decrease font size", fg, wellBg, wellBorder, dark);
        Button plusBtn = makeStepButton(activity, "+", "Increase font size", fg, wellBg, wellBorder, dark);

        LinearLayout readoutPill = new LinearLayout(activity);
        readoutPill.setOrientation(LinearLayout.HORIZONTAL);
        readoutPill.setGravity(Gravity.CENTER);
        readoutPill.setBackground(TablePopups.roundedBox(wellBg, wellBorder, TablePopups.dp(activity, 12), TablePopups.dp(activity, 1)));
        readoutPill.setPadding(TablePopups.dp(activity, 12), 0, TablePopups.dp(activity, 12), 0);

        EditText sizeInput = new EditText(activity);
        sizeInput.setText(formatPoints(initial));
        sizeInput.setTextColor(fg);
        sizeInput.setHintTextColor(muted);
        sizeInput.setTextSize(22f);
        sizeInput.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        sizeInput.setGravity(Gravity.CENTER);
        sizeInput.setSingleLine(true);
        sizeInput.setBackground(null);
        sizeInput.setPadding(0, 0, 0, 0);
        sizeInput.setMinWidth(TablePopups.dp(activity, 36));
        sizeInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        sizeInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        sizeInput.setSelectAllOnFocus(true);
        sizeInput.setContentDescription("Font size in points");

        TextView unitLbl = new TextView(activity);
        unitLbl.setText("pt");
        unitLbl.setTextColor(muted);
        unitLbl.setTextSize(12.5f);
        unitLbl.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        LinearLayout.LayoutParams unitLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        unitLp.setMarginStart(TablePopups.dp(activity, 3));
        unitLp.topMargin = TablePopups.dp(activity, 3);

        readoutPill.addView(sizeInput, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        readoutPill.addView(unitLbl, unitLp);
        readoutPill.setOnClickListener(v -> {
            sizeInput.requestFocus();
            sizeInput.selectAll();
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(sizeInput, InputMethodManager.SHOW_IMPLICIT);
        });

        int stepW = TablePopups.dp(activity, 42);
        int heroH = TablePopups.dp(activity, 38);
        heroRow.addView(minusBtn, new LinearLayout.LayoutParams(stepW, heroH));
        LinearLayout.LayoutParams readoutLp = new LinearLayout.LayoutParams(0, heroH, 1f);
        readoutLp.setMargins(TablePopups.dp(activity, 8), 0, TablePopups.dp(activity, 8), 0);
        heroRow.addView(readoutPill, readoutLp);
        heroRow.addView(plusBtn, new LinearLayout.LayoutParams(stepW, heroH));
        root.addView(heroRow, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(activity, 10)));

        // --- 2. Discrete-Stepped Preset Slider ---
        final DiscreteSizeSlider slider = new DiscreteSizeSlider(activity, dark, accent, fg, muted);
        slider.setValue(initial);

        final Runnable syncVisuals = () -> {
            String formatted = formatPoints(currentSize[0]);
            if (!formatted.equals(sizeInput.getText().toString())) {
                sizeInput.setText(formatted);
            }
            slider.setValue(currentSize[0]);
        };

        slider.setListener(new DiscreteSizeSlider.Listener() {
            @Override
            public void onPreview(float pts) {
                currentSize[0] = pts;
                syncVisuals.run();
            }

            @Override
            public void onCommit(float pts) {
                currentSize[0] = pts;
                syncVisuals.run();
                BetterPageBridge.setFontSize(formatPoints(pts));
            }
        });
        root.addView(slider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, TablePopups.dp(activity, 46)));

        // Stepper buttons: 1pt nudges for fine-tuning between presets
        minusBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            float cur = currentSize[0];
            float next = (cur == (int) cur) ? cur - 1f : (float) Math.floor(cur);
            currentSize[0] = Math.max(MIN_SIZE, next);
            syncVisuals.run();
            BetterPageBridge.setFontSize(formatPoints(currentSize[0]));
        });

        plusBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            float cur = currentSize[0];
            float next = (cur == (int) cur) ? cur + 1f : (float) Math.ceil(cur);
            currentSize[0] = Math.min(MAX_SIZE, next);
            syncVisuals.run();
            BetterPageBridge.setFontSize(formatPoints(currentSize[0]));
        });

        sizeInput.setOnEditorActionListener((v, actionId, event) -> {
            String normalized = normalizePoints(v.getText());
            if (normalized == null) {
                syncVisuals.run();
                return true;
            }
            BetterPageBridge.setFontSize(normalized);
            popup.dismiss();
            return true;
        });

        syncVisuals.run();
        root.requestFocus();
        TablePopups.showAnchored(popup, root, anchor, false);
        return popup;
    }

    private static Button makeStepButton(Context ctx, String glyph, String desc, int fg, int bg, int border, boolean dark) {
        Button b = new Button(ctx);
        b.setText(glyph);
        b.setContentDescription(desc);
        b.setAllCaps(false);
        b.setTextColor(fg);
        b.setTextSize(19f);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setMinimumWidth(0);
        b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setGravity(Gravity.CENTER);
        b.setPadding(0, 0, 0, TablePopups.dp(ctx, 1));
        b.setBackground(rippleRounded(ctx, bg, border, 12, dark));
        return b;
    }

    private static RippleDrawable rippleRounded(Context ctx, int fill, int stroke, int radiusDp, boolean dark) {
        int radiusPx = TablePopups.dp(ctx, radiusDp);
        GradientDrawable content = TablePopups.roundedBox(fill, stroke, radiusPx, TablePopups.dp(ctx, 1));
        GradientDrawable mask = TablePopups.roundedBox(Color.WHITE, 0, radiusPx, 0);
        return new RippleDrawable(ColorStateList.valueOf(dark ? 0x33FFFFFF : 0x22000000), content, mask);
    }

    private static float parsePoints(String raw, float fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        try {
            float v = Float.parseFloat(raw.trim().replace(',', '.'));
            return (v > 0f && !Float.isInfinite(v)) ? v : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    static String normalizePoints(CharSequence raw) {
        if (raw == null) return null;
        try {
            float pts = Float.parseFloat(raw.toString().trim().replace(',', '.'));
            if (!(pts > 0f) || Float.isInfinite(pts)) return null;
            float clamped = Math.max(MIN_SIZE, Math.min(MAX_SIZE, pts));
            float halfSteps = Math.round(clamped * 2f) / 2f;
            if (halfSteps <= 0f) return null;
            return formatPoints(halfSteps);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    static String formatPoints(float pts) {
        float halfSteps = Math.round(pts * 2f) / 2f;
        return halfSteps == (int) halfSteps ? Integer.toString((int) halfSteps) : Float.toString(halfSteps);
    }

    /**
     * Tactile horizontal slider with discrete stops equal to Word/OneNote's font size presets.
     * Custom intermediate values (entered via +/- or typing) interpolate smoothly between stops;
     * tapping or dragging snaps crisply to the discrete stops with haptic feedback.
     */
    private static final class DiscreteSizeSlider extends View {
        interface Listener {
            void onPreview(float pts);
            void onCommit(float pts);
        }

        private final float density;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint activePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint tickInactivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint tickActivePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint activeLabelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();

        private float value = DEFAULT_SIZE;
        private int lastSnappedIdx = -1;
        private boolean dragging = false;
        private Listener listener;

        DiscreteSizeSlider(Context ctx, boolean dark, int accent, int fg, int muted) {
            super(ctx);
            this.density = ctx.getResources().getDisplayMetrics().density;

            trackPaint.setColor(dark ? 0x28FFFFFF : 0x1A000000);
            activePaint.setColor(accent);
            tickInactivePaint.setColor(dark ? 0x55FFFFFF : 0x3A000000);
            tickActivePaint.setColor(0xD8FFFFFF);
            thumbPaint.setColor(Color.WHITE);
            thumbRimPaint.setStyle(Paint.Style.STROKE);
            thumbRimPaint.setStrokeWidth(1.5f * density);
            thumbRimPaint.setColor(dark ? 0x55000000 : 0x26000000);
            glowPaint.setColor((accent & 0x00FFFFFF) | 0x44000000);

            Typeface tf = Typeface.create("sans-serif-medium", Typeface.NORMAL);
            labelPaint.setColor(muted);
            labelPaint.setTextSize(10.5f * density);
            labelPaint.setTypeface(tf);
            labelPaint.setTextAlign(Paint.Align.CENTER);

            activeLabelPaint.setColor(fg);
            activeLabelPaint.setTextSize(10.5f * density);
            activeLabelPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            activeLabelPaint.setTextAlign(Paint.Align.CENTER);
        }

        void setListener(Listener listener) {
            this.listener = listener;
        }

        void setValue(float pts) {
            if (Math.abs(this.value - pts) > 0.01f) {
                this.value = pts;
                invalidate();
            }
        }

        private float trackPadX() {
            return 12f * density;
        }

        /** Maps any point size (including custom values between stops) to [0..1] along the discrete axis. */
        private float valueToFraction(float pts) {
            int last = PRESET_STOPS.length - 1;
            if (pts <= PRESET_STOPS[0]) return 0f;
            if (pts >= PRESET_STOPS[last]) return 1f;
            for (int i = 0; i < last; i++) {
                float a = PRESET_STOPS[i];
                float b = PRESET_STOPS[i + 1];
                if (pts <= b) {
                    float t = (pts - a) / (b - a);
                    return (i + t) / last;
                }
            }
            return 1f;
        }

        private int xToStopIndex(float x) {
            float left = trackPadX();
            float right = getWidth() - trackPadX();
            float span = Math.max(1f, right - left);
            float frac = Math.max(0f, Math.min(1f, (x - left) / span));
            return Math.round(frac * (PRESET_STOPS.length - 1));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            int count = PRESET_STOPS.length;
            float left = trackPadX();
            float right = w - trackPadX();
            float span = Math.max(1f, right - left);
            float cy = 16f * density;
            float trackH = 4.5f * density;
            float r = trackH * 0.5f;

            float frac = valueToFraction(value);
            float thumbX = left + span * frac;

            // Base track
            trackRect.set(left, cy - r, right, cy + r);
            canvas.drawRoundRect(trackRect, r, r, trackPaint);

            // Active fill
            trackRect.set(left, cy - r, Math.max(left + trackH, thumbX), cy + r);
            canvas.drawRoundRect(trackRect, r, r, activePaint);

            // Discrete stop ticks + evenly spaced axis labels (every 2nd stop: 8, 10, 12, 16, 20, 24, 36, 72)
            float labelY = 39f * density;
            for (int i = 0; i < count; i++) {
                float sx = left + span * (i / (float) (count - 1));
                boolean isExact = Math.abs(value - PRESET_STOPS[i]) < 0.01f;
                if (Math.abs(sx - thumbX) > 9.5f * density) {
                    float pipR = (i % 2 == 0 ? 1.8f : 1.25f) * density;
                    canvas.drawCircle(sx, cy, pipR, sx < thumbX ? tickActivePaint : tickInactivePaint);
                }
                if (i % 2 == 0) {
                    String lbl = Integer.toString((int) PRESET_STOPS[i]);
                    canvas.drawText(lbl, sx, labelY, isExact ? activeLabelPaint : labelPaint);
                }
            }

            // Thumb + subtle active glow halo
            float thumbR = (dragging ? 9.5f : 8.5f) * density;
            if (dragging) {
                canvas.drawCircle(thumbX, cy, thumbR + 5f * density, glowPaint);
            }
            canvas.drawCircle(thumbX, cy, thumbR, thumbPaint);
            canvas.drawCircle(thumbX, cy, thumbR, thumbRimPaint);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
                if (action == MotionEvent.ACTION_DOWN) {
                    dragging = true;
                    lastSnappedIdx = -1;
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                }
                int idx = xToStopIndex(event.getX());
                if (idx != lastSnappedIdx) {
                    lastSnappedIdx = idx;
                    float next = PRESET_STOPS[idx];
                    value = next;
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                    invalidate();
                    if (listener != null) listener.onPreview(next);
                }
                return true;
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                dragging = false;
                invalidate();
                if (action == MotionEvent.ACTION_UP && listener != null) {
                    listener.onCommit(value);
                }
                return true;
            }
            return super.onTouchEvent(event);
        }
    }
}
