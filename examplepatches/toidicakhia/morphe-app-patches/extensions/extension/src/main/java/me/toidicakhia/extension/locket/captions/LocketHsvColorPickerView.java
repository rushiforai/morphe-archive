/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Accessible 2D HSV Color Pad, 360-degree Hue Slider, Hex Input & Quick Anchor Palette.

package me.toidicakhia.extension.locket.captions;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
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
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.Locale;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.ui.LocketUiKit;

/**
 * Self-contained accessible 2D HSV color pad, 360-degree hue slider, hex input, and quick
 * anchor palette used by {@link LocketCustomCaptionsDialog} and the front flash colour.
 */
public final class LocketHsvColorPickerView extends LinearLayout {

    public interface OnColorChangedListener {
        void onColorChanged(int color);
    }

    private static final int COLOR_SUBCARD_BG = LocketUiKit.COLOR_SURFACE;
    private static final int COLOR_WHITE = LocketUiKit.COLOR_TEXT_PRIMARY;
    private static final int COLOR_WHITE_50 = LocketUiKit.COLOR_TEXT_TERTIARY;
    private static final int COLOR_WHITE_20 = LocketUiKit.COLOR_STROKE;
    private static final int COLOR_WHITE_08 = 0x14FFFFFF;
    private static final int COLOR_GOLD = LocketUiKit.COLOR_ACCENT;

    static final int[] ANCHOR_COLORS = {
        0xFFFF453A,
        0xFFFF7A00,
        0xFFFFB800,
        0xFFA8FF78,
        0xFF00D2FF,
        0xFF2575FC,
        0xFF7B2FF7,
        0xFFFF2D87,
        0xFFFFFFFF,
        0xFF14161F,
    };

    private static final String[] ANCHOR_COLOR_NAMES = {
        "Coral Red",
        "Tangerine Orange",
        "Amber Gold",
        "Mint Lime",
        "Cyan Sky",
        "Royal Blue",
        "Electric Violet",
        "Hot Pink",
        "Pure White",
        "Midnight Ink",
    };

    private static final String[] ANCHOR_COLOR_NAME_IDS = {
        "locket.coral_red",
        "locket.tangerine_orange",
        "locket.amber_gold",
        "locket.mint_lime",
        "locket.cyan_sky",
        "locket.royal_blue",
        "locket.electric_violet",
        "locket.hot_pink_2",
        "locket.pure_white",
        "locket.midnight_ink",
    };

    private static final int[] HUE_SPECTRUM_COLORS = {
        0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000,
    };

    private final float density;
    private final float[] hsv = new float[] {14f, 0.82f, 1.0f};
    private final SvPadView svPadView;
    private final HueSliderView hueSliderView;
    private final View previewDot;
    private final GradientDrawable previewDotBg;
    private final EditText hexInput;
    private final View[] anchorDotViews = new View[ANCHOR_COLORS.length];
    private final GradientDrawable[] anchorDotBgs = new GradientDrawable[ANCHOR_COLORS.length];
    private final View[] anchorCells = new View[ANCHOR_COLORS.length];

    private int currentColor = 0xFFFF512F;
    private int lastSelectedAnchorIndex = -2;
    private boolean suppressHexWatcher;
    private OnColorChangedListener listener;

    static String describeAnchorColor(int index) {
        if (index < 0 || index >= ANCHOR_COLORS.length) {
            return "";
        }
        return ANCHOR_COLOR_NAMES[index] + ", " + formatHexRgb(ANCHOR_COLORS[index]);
    }

    static float stepHue(float currentHue, boolean forward) {
        float stepped = currentHue + (forward ? 15f : -15f);
        float wrapped = stepped % 360f;
        if (wrapped < 0f) {
            wrapped += 360f;
        }
        return wrapped >= 360f ? 359.5f : wrapped;
    }

    static float stepUnitValue(float current, boolean forward) {
        float stepped = current + (forward ? 0.1f : -0.1f);
        return Math.max(0f, Math.min(1f, Math.round(stepped * 100f) / 100f));
    }

    static int findMatchingAnchorIndex(int color) {
        int activeRgb = color & 0x00FFFFFF;
        for (int i = 0; i < ANCHOR_COLORS.length; i++) {
            if ((ANCHOR_COLORS[i] & 0x00FFFFFF) == activeRgb) {
                return i;
            }
        }
        return -1;
    }

    public LocketHsvColorPickerView(Context context, float density, Typeface fontBold) {
        super(context);
        this.density = density;
        setOrientation(VERTICAL);

        svPadView = new SvPadView(context);
        svPadView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(122)));
        addView(svPadView);

        hueSliderView = new HueSliderView(context);
        LinearLayout.LayoutParams hueLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(LocketUiKit.TOUCH_TARGET_DP));
        hueLp.topMargin = dp(4);
        hueSliderView.setLayoutParams(hueLp);
        addView(hueSliderView);

        LinearLayout hexRow = new LinearLayout(context);
        hexRow.setOrientation(HORIZONTAL);
        hexRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams hexRowLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hexRowLp.topMargin = dp(4);
        hexRow.setLayoutParams(hexRowLp);

        previewDot = new View(context);
        previewDot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        previewDotBg = new GradientDrawable();
        previewDotBg.setShape(GradientDrawable.OVAL);
        previewDotBg.setStroke(dp(1), COLOR_WHITE_20);
        previewDot.setBackground(previewDotBg);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(28), dp(28));
        dotLp.setMarginEnd(dp(10));
        previewDot.setLayoutParams(dotLp);
        hexRow.addView(previewDot);

        TextView hexLabel = new TextView(context);
        hexLabel.setText(LocketStrings.t("locket.hex"));
        hexLabel.setTextColor(COLOR_WHITE_50);
        hexLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hexLabel.setTypeface(fontBold);
        hexLabel.setLetterSpacing(0.08f);
        hexLabel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams hexLabelLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hexLabelLp.setMarginEnd(dp(8));
        hexLabel.setLayoutParams(hexLabelLp);
        hexRow.addView(hexLabel);

        hexInput = new EditText(context);
        hexInput.setHint("#FF512F");
        hexInput.setContentDescription(LocketStrings.t("locket.hex_color_code"));
        hexInput.setHintTextColor(COLOR_WHITE_50);
        hexInput.setTextColor(COLOR_WHITE);
        hexInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        hexInput.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        hexInput.setSingleLine(true);
        hexInput.setMinimumHeight(dp(LocketUiKit.TOUCH_TARGET_DP));
        hexInput.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        hexInput.setImeOptions(EditorInfo.IME_ACTION_DONE);
        hexInput.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        hexInput.setPaddingRelative(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable hexBg = new GradientDrawable();
        hexBg.setColor(COLOR_SUBCARD_BG);
        hexBg.setCornerRadius(dp(12));
        hexBg.setStroke(dp(1), COLOR_WHITE_08);
        hexInput.setBackground(hexBg);
        hexInput.setFilters(new InputFilter[] {
            new UppercaseHexFilter(), new InputFilter.LengthFilter(7),
        });
        hexInput.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hexInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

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

        // 2 rows of 5 swatches so every anchor dot cell meets >=48x48dp touch targets.
        int dotSize = dp(28);
        int touchPx = dp(LocketUiKit.TOUCH_TARGET_DP);
        int perRow = 5;
        for (int r = 0; r < 2; r++) {
            LinearLayout anchorRow = new LinearLayout(context);
            anchorRow.setOrientation(HORIZONTAL);
            anchorRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams anchorRowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            anchorRowLp.topMargin = r == 0 ? dp(8) : dp(2);
            anchorRow.setLayoutParams(anchorRowLp);

            for (int c = 0; c < perRow; c++) {
                int idx = r * perRow + c;
                if (idx >= ANCHOR_COLORS.length) {
                    continue;
                }
                final int anchorColor = ANCHOR_COLORS[idx];
                FrameLayout cell = new FrameLayout(context);
                cell.setMinimumHeight(touchPx);
                cell.setMinimumWidth(touchPx);
                cell.setLayoutParams(new LinearLayout.LayoutParams(0, touchPx, 1f));
                cell.setBackground(LocketUiKit.rippleBackground(null, dp(12), LocketUiKit.COLOR_RIPPLE));
                cell.setClickable(true);
                cell.setFocusable(true);
                cell.setContentDescription(LocketStrings.t("locket.color_swatch_s", describeAnchorColorLocalized(idx)));

                View dot = new View(context);
                dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                GradientDrawable dotBg = new GradientDrawable();
                dotBg.setShape(GradientDrawable.OVAL);
                dotBg.setColor(anchorColor);
                dot.setBackground(dotBg);
                FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(dotSize, dotSize);
                dLp.gravity = Gravity.CENTER;
                dot.setLayoutParams(dLp);
                cell.setOnClickListener(v -> applyColorInternal(anchorColor, true, true));
                cell.addView(dot);

                anchorDotViews[idx] = dot;
                anchorDotBgs[idx] = dotBg;
                anchorCells[idx] = cell;
                anchorRow.addView(cell);
            }
            addView(anchorRow);
        }

        setColor(currentColor);
    }

    private int dp(float value) {
        return Math.round(value * density);
    }

    public void setColor(int color) {
        applyColorInternal(0xFF000000 | (color & 0x00FFFFFF), true, false);
    }

    public void setOnColorChangedListener(OnColorChangedListener listener) {
        this.listener = listener;
    }

    private static String describeAnchorColorLocalized(int index) {
        if (index < 0 || index >= ANCHOR_COLOR_NAME_IDS.length) {
            return "";
        }
        return LocketStrings.t(ANCHOR_COLOR_NAME_IDS[index]) + ", " + formatHexRgb(ANCHOR_COLORS[index]);
    }

    public static String formatHexRgb(int color) {
        return String.format(Locale.US, "#%06X", color & 0x00FFFFFF);
    }

    private void applyColorInternal(int opaqueColor, boolean updateHexText, boolean notifyListener) {
        currentColor = 0xFF000000 | (opaqueColor & 0x00FFFFFF);
        float prevHue = hsv[0];
        Color.colorToHSV(currentColor, hsv);
        if (hsv[1] < 0.001f || hsv[2] < 0.001f) {
            hsv[0] = prevHue;
        }
        svPadView.onHueOrSvChanged();
        hueSliderView.invalidate();
        svPadView.updateAccessibilityState();
        hueSliderView.updateAccessibilityState();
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
        svPadView.updateAccessibilityState();
        hueSliderView.updateAccessibilityState();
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
        previewDotBg.setColor(currentColor);
        previewDot.invalidate();
    }

    private void applyAnchorDotStyle(int index, boolean selected) {
        int col = ANCHOR_COLORS[index];
        GradientDrawable bg = anchorDotBgs[index];
        if (selected) {
            bg.setStroke(dp(2), COLOR_GOLD);
        } else {
            int strokeColor = col == 0xFF14161F ? 0x4DFFFFFF : 0x26FFFFFF;
            bg.setStroke(dp(1), strokeColor);
        }
        anchorDotViews[index].invalidate();
        LocketUiKit.setSelectedState(anchorCells[index], selected);
    }

    private void refreshAnchorDots() {
        int selectedIndex = findMatchingAnchorIndex(currentColor);
        if (lastSelectedAnchorIndex == -2) {
            for (int i = 0; i < ANCHOR_COLORS.length; i++) {
                applyAnchorDotStyle(i, i == selectedIndex);
            }
            lastSelectedAnchorIndex = selectedIndex;
            return;
        }
        if (selectedIndex == lastSelectedAnchorIndex) {
            return;
        }
        if (lastSelectedAnchorIndex >= 0 && lastSelectedAnchorIndex < ANCHOR_COLORS.length) {
            applyAnchorDotStyle(lastSelectedAnchorIndex, false);
        }
        if (selectedIndex >= 0 && selectedIndex < ANCHOR_COLORS.length) {
            applyAnchorDotStyle(selectedIndex, true);
        }
        lastSelectedAnchorIndex = selectedIndex;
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
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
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
                } else if ((c >= '0' && c <= '9') || (c >= 'A' && c <= 'F') || (c >= 'a' && c <= 'f')) {
                    out.append(Character.toUpperCase(c));
                }
            }
            String filtered = out.toString();
            if (source.subSequence(start, end).toString().equals(filtered)) {
                return null;
            }
            return filtered;
        }
    }

    private final class SvPadView extends View {
        private final Paint satPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint valPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint reticleShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint reticleFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint reticleRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF padRect = new RectF();
        private final float[] scratchHsv = new float[] {0f, 1f, 1f};
        private final float cornerRadius;
        private final float insetPx;
        private final float reticleRadius;

        private float lastShaderHue = -1f;
        private int lastW = -1;
        private int lastH = -1;

        SvPadView(Context context) {
            super(context);
            this.cornerRadius = dp(14);
            this.insetPx = dp(2);
            this.reticleRadius = dp(9);

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(dp(1));
            borderPaint.setColor(0x28FFFFFF);

            reticleShadowPaint.setStyle(Paint.Style.STROKE);
            reticleShadowPaint.setStrokeWidth(dp(4));
            reticleShadowPaint.setColor(0x80000000);

            reticleFillPaint.setStyle(Paint.Style.FILL);

            reticleRingPaint.setStyle(Paint.Style.STROKE);
            reticleRingPaint.setStrokeWidth(dp(2));
            reticleRingPaint.setColor(Color.WHITE);

            setFocusable(true);
            setClickable(true);
            setAccessibilityDelegate(new AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(SeekBar.class.getName());
                    info.setScrollable(true);
                    info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
                    info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        info.setStateDescription(buildStateText());
                    }
                }

                @Override
                public boolean performAccessibilityAction(View host, int action, Bundle args) {
                    if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) {
                        hsv[2] = stepUnitValue(hsv[2], true);
                        updateFromHsv(false);
                        return true;
                    }
                    if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
                        hsv[2] = stepUnitValue(hsv[2], false);
                        updateFromHsv(false);
                        return true;
                    }
                    return super.performAccessibilityAction(host, action, args);
                }
            });
            updateAccessibilityState();
        }

        private String buildStateText() {
            int satPct = Math.round(hsv[1] * 100f);
            int valPct = Math.round(hsv[2] * 100f);
            return LocketStrings.t("locket.saturation_d_brightness_d_s", satPct, valPct, formatHexRgb(currentColor));
        }

        void updateAccessibilityState() {
            String state = buildStateText();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                setContentDescription(LocketStrings.t("locket.color_saturation_and_brightness"));
                setStateDescription(state);
            } else {
                setContentDescription(LocketStrings.t("locket.color_saturation_and_brightness_s", state));
            }
        }

        void invalidateHueShader() {
            lastShaderHue = -1f;
        }

        void onHueOrSvChanged() {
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
                scratchHsv[0] = hsv[0];
                scratchHsv[1] = 1f;
                scratchHsv[2] = 1f;
                int hueColor = Color.HSVToColor(0xFF, scratchHsv);
                satPaint.setShader(new LinearGradient(padRect.left, padRect.top, padRect.right, padRect.top,
                        Color.WHITE, hueColor, Shader.TileMode.CLAMP));
                lastShaderHue = hsv[0];
            }
            if (w != lastW || h != lastH) {
                valPaint.setShader(new LinearGradient(padRect.left, padRect.top, padRect.left, padRect.bottom,
                        Color.TRANSPARENT, Color.BLACK, Shader.TileMode.CLAMP));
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

            canvas.drawRoundRect(padRect, cornerRadius, cornerRadius, satPaint);
            canvas.drawRoundRect(padRect, cornerRadius, cornerRadius, valPaint);
            canvas.drawRoundRect(padRect, cornerRadius, cornerRadius, borderPaint);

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
            canvas.drawCircle(drawX, drawY, reticleRadius - dp(1), reticleFillPaint);
            canvas.drawCircle(drawX, drawY, reticleRadius - dp(1), reticleRingPaint);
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

    private final class HueSliderView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbRingPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final float[] scratchHsv = new float[] {0f, 1f, 1f};
        private final float thumbRadius;
        private final float trackHeight;

        HueSliderView(Context context) {
            super(context);
            this.thumbRadius = dp(10);
            this.trackHeight = dp(14);

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(dp(1));
            borderPaint.setColor(0x24FFFFFF);

            thumbShadowPaint.setStyle(Paint.Style.STROKE);
            thumbShadowPaint.setStrokeWidth(dp(3));
            thumbShadowPaint.setColor(0x70000000);

            thumbFillPaint.setStyle(Paint.Style.FILL);

            thumbRingPaint.setStyle(Paint.Style.STROKE);
            thumbRingPaint.setStrokeWidth(dp(2));
            thumbRingPaint.setColor(Color.WHITE);

            setFocusable(true);
            setClickable(true);
            setAccessibilityDelegate(new AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName(SeekBar.class.getName());
                    info.setScrollable(true);
                    info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
                    info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        info.setStateDescription(buildStateText());
                    }
                }

                @Override
                public boolean performAccessibilityAction(View host, int action, Bundle args) {
                    if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) {
                        hsv[0] = stepHue(hsv[0], true);
                        updateFromHsv(true);
                        return true;
                    }
                    if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
                        hsv[0] = stepHue(hsv[0], false);
                        updateFromHsv(true);
                        return true;
                    }
                    return super.performAccessibilityAction(host, action, args);
                }
            });
            updateAccessibilityState();
        }

        private String buildStateText() {
            return LocketStrings.t("locket.hue_d_degrees_s", Math.round(hsv[0]), formatHexRgb(currentColor));
        }

        void updateAccessibilityState() {
            String state = buildStateText();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                setContentDescription(LocketStrings.t("locket.hue_slider"));
                setStateDescription(state);
            } else {
                setContentDescription(LocketStrings.t("locket.hue_slider_s", state));
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            float left = thumbRadius;
            float right = Math.max(left + 1f, w - thumbRadius);
            float top = (h - trackHeight) * 0.5f;
            float bottom = top + trackHeight;
            trackRect.set(left, top, right, bottom);
            trackPaint.setShader(
                    new LinearGradient(left, top, right, top, HUE_SPECTRUM_COLORS, null, Shader.TileMode.CLAMP));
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
            scratchHsv[0] = hsv[0];
            scratchHsv[1] = 1f;
            scratchHsv[2] = 1f;
            int pureHue = Color.HSVToColor(0xFF, scratchHsv);

            thumbFillPaint.setColor(pureHue);
            canvas.drawCircle(cx, cy, thumbRadius, thumbShadowPaint);
            canvas.drawCircle(cx, cy, thumbRadius - dp(1), thumbFillPaint);
            canvas.drawCircle(cx, cy, thumbRadius - dp(1), thumbRingPaint);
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
