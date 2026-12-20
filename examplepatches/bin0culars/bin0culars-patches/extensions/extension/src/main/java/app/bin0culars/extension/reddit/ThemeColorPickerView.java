/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original first edition code:
 * https://gitlab.com/ReVanced/revanced-patches/-/commit/584b00fd87f83504b8886e4f3f674f8c3943cd91
 * https://gitlab.com/ReVanced/revanced-patches/-/commit/2e9d6959c94df7588b9e34b18770e9f437e91926
 * https://gitlab.com/ReVanced/revanced-patches/-/commit/ece8076f7cefd752b97515014bc50fe4fd80171e
 * https://gitlab.com/ReVanced/revanced-patches/-/commit/2b62fc2224c42da024fd64602346ff30613517c0
 * https://gitlab.com/ReVanced/revanced-patches/-/commit/a426e2af5086367a2a1fee83abbbd2ea230bda06
 * https://gitlab.com/ReVanced/revanced-patches/-/commit/584b00fd87f83504b8886e4f3f674f8c3943cd91
 * https://gitlab.com/ReVanced/revanced-patches/-/commit/14a8f4fb96f5e2a4bc264a54115e0870b1a1ffa8
 * https://github.com/MorpheApp/morphe-patches/commit/f5371ca998c019609c2b5558b3408ab1fec065c8
 * Modified for bin0culars-patches.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.bin0culars.extension.reddit;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import java.util.Locale;

public class ThemeColorPickerView extends View {

    public interface OnColorChangedListener {
        void onColorChanged(int color);
    }

    private static final String TAG = "bin0culars";
    private static final float SELECTOR_STROKE_WIDTH = 8f;
    private static final float SELECTOR_EDGE_STROKE_WIDTH = 1f;
    private static final int SELECTOR_OUTLINE_COLOR = Color.WHITE;
    private static final int SELECTOR_EDGE_COLOR = Color.parseColor("#CFCFCF");

    private static final int[] HUE_COLORS = new int[361];

    static {
        for (int i = 0; i < 361; i++) {
            HUE_COLORS[i] = Color.HSVToColor(new float[]{i, 1, 1});
        }
    }

    private final float touchExpansion;
    private final float marginBetweenAreas;
    private final float viewPadding;
    private final float hueBarHeight;
    private final float hueCornerRadius;
    private final float selectorRadius;
    private final float selectorFillRadius;
    private final float selectorEdgeRadius;
    private final int minWidthPx;

    private final Paint huePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint saturationValuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selectorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final RectF hueRect = new RectF();
    private final RectF saturationValueRect = new RectF();
    private final RectF expandedHueRect = new RectF();
    private final RectF hueHitRect = new RectF();
    private final RectF satValHitRect = new RectF();

    private final float[] hsvArray = {1, 1, 1};

    private float hue;
    private float saturation = 1f;
    private float value = 1f;
    private int selectedColor;
    private OnColorChangedListener colorChangedListener;
    private boolean isDraggingHue;
    private boolean isDraggingSaturation;

    public ThemeColorPickerView(Context context) {
        this(context, null, 0);
    }

    public ThemeColorPickerView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ThemeColorPickerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        touchExpansion = dp(context, 20f);
        marginBetweenAreas = dp(context, 24f);
        viewPadding = dp(context, 16f);
        hueBarHeight = dp(context, 12f);
        hueCornerRadius = dp(context, 6f);
        selectorRadius = dp(context, 12f);
        selectorFillRadius = selectorRadius - SELECTOR_STROKE_WIDTH / 2f;
        selectorEdgeRadius = selectorRadius + SELECTOR_STROKE_WIDTH / 2f + SELECTOR_EDGE_STROKE_WIDTH / 2f;
        minWidthPx = Math.round(dp(context, 250f));
        selectorPaint.setStrokeWidth(SELECTOR_STROKE_WIDTH);
    }

    static String getColorString(int color, boolean includeAlpha) {
        // Must use US locale so digits remain ASCII for Color.parseColor().
        if (includeAlpha) {
            return String.format(Locale.US, "#%08X", color);
        }
        return String.format(Locale.US, "#%06X", color & 0x00FFFFFF);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float desiredAspectRatio = 0.8f;
        int barAndMargin = (int) (hueBarHeight + marginBetweenAreas);
        int minHeight = (int) (minWidthPx * desiredAspectRatio) + barAndMargin;

        int width = Math.max(resolveSize(minWidthPx, widthMeasureSpec), minWidthPx);
        int height = Math.max(resolveSize(minHeight, heightMeasureSpec), minHeight);

        int desiredHeight = (int) (width * desiredAspectRatio) + barAndMargin;
        if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.EXACTLY) {
            height = desiredHeight;
        }
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);

        float effectiveWidth = width - (2 * viewPadding);
        float effectiveHeight = height - (2 * viewPadding) - hueBarHeight - marginBetweenAreas;

        saturationValueRect.set(
                viewPadding,
                viewPadding,
                viewPadding + effectiveWidth,
                viewPadding + effectiveHeight
        );

        hueRect.set(
                viewPadding,
                height - viewPadding - hueBarHeight,
                viewPadding + effectiveWidth,
                height - viewPadding
        );

        LinearGradient hueShader = new LinearGradient(
                hueRect.left, hueRect.top,
                hueRect.right, hueRect.top,
                HUE_COLORS,
                null,
                Shader.TileMode.CLAMP
        );
        huePaint.setShader(hueShader);
        updateSaturationValueShader();
    }

    private void updateSaturationValueShader() {
        int startColor = Color.HSVToColor(new float[]{hue, 0f, 1f});
        int midColor = Color.HSVToColor(new float[]{hue, 1f, 1f});

        LinearGradient satShader = new LinearGradient(
                saturationValueRect.left, saturationValueRect.top,
                saturationValueRect.right, saturationValueRect.top,
                startColor,
                midColor,
                Shader.TileMode.CLAMP
        );
        LinearGradient valShader = new LinearGradient(
                saturationValueRect.left, saturationValueRect.top,
                saturationValueRect.left, saturationValueRect.bottom,
                Color.WHITE,
                Color.BLACK,
                Shader.TileMode.CLAMP
        );
        saturationValuePaint.setShader(new ComposeShader(satShader, valShader, PorterDuff.Mode.MULTIPLY));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawRect(saturationValueRect, saturationValuePaint);
        canvas.drawRoundRect(hueRect, hueCornerRadius, hueCornerRadius, huePaint);

        float hueSelectorX = hueRect.left + (hue / 360f) * hueRect.width();
        float hueSelectorY = hueRect.centerY();

        float satSelectorX = saturationValueRect.left + saturation * saturationValueRect.width();
        float satSelectorY = saturationValueRect.top + (1 - value) * saturationValueRect.height();

        hsvArray[0] = hue;
        hsvArray[1] = 1f;
        hsvArray[2] = 1f;
        int hueHandleColor = Color.HSVToColor(0xFF, hsvArray);
        hsvArray[1] = saturation;
        hsvArray[2] = value;
        int satHandleColor = Color.HSVToColor(0xFF, hsvArray);

        selectorPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        selectorPaint.setColor(hueHandleColor);
        canvas.drawCircle(hueSelectorX, hueSelectorY, selectorFillRadius, selectorPaint);

        selectorPaint.setColor(satHandleColor);
        canvas.drawCircle(satSelectorX, satSelectorY, selectorFillRadius, selectorPaint);

        selectorPaint.setColor(SELECTOR_OUTLINE_COLOR);
        selectorPaint.setStyle(Paint.Style.STROKE);
        selectorPaint.setStrokeWidth(SELECTOR_STROKE_WIDTH);
        canvas.drawCircle(hueSelectorX, hueSelectorY, selectorRadius, selectorPaint);
        canvas.drawCircle(satSelectorX, satSelectorY, selectorRadius, selectorPaint);

        selectorPaint.setColor(SELECTOR_EDGE_COLOR);
        selectorPaint.setStrokeWidth(SELECTOR_EDGE_STROKE_WIDTH);
        canvas.drawCircle(hueSelectorX, hueSelectorY, selectorEdgeRadius, selectorPaint);
        canvas.drawCircle(satSelectorX, satSelectorY, selectorEdgeRadius, selectorPaint);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        try {
            float x = event.getX();
            float y = event.getY();
            int action = event.getAction();

            expandedHueRect.set(
                    hueRect.left,
                    hueRect.top - touchExpansion,
                    hueRect.right,
                    hueRect.bottom + touchExpansion
            );

            switch (action) {
                case MotionEvent.ACTION_DOWN: {
                    float hueSelectorX = hueRect.left + (hue / 360f) * hueRect.width();
                    float hueSelectorY = hueRect.centerY();
                    float satSelectorX = saturationValueRect.left + saturation * saturationValueRect.width();
                    float valSelectorY = saturationValueRect.top + (1 - value) * saturationValueRect.height();

                    hueHitRect.set(
                            hueSelectorX - selectorRadius,
                            hueSelectorY - selectorRadius,
                            hueSelectorX + selectorRadius,
                            hueSelectorY + selectorRadius
                    );
                    satValHitRect.set(
                            satSelectorX - selectorRadius,
                            valSelectorY - selectorRadius,
                            satSelectorX + selectorRadius,
                            valSelectorY + selectorRadius
                    );

                    if (hueHitRect.contains(x, y) || expandedHueRect.contains(x, y)) {
                        isDraggingHue = true;
                        updateHueFromTouch(x);
                    } else if (satValHitRect.contains(x, y) || saturationValueRect.contains(x, y)) {
                        isDraggingSaturation = true;
                        updateSaturationValueFromTouch(x, y);
                    }
                    break;
                }
                case MotionEvent.ACTION_MOVE:
                    if (isDraggingHue) {
                        updateHueFromTouch(x);
                    } else if (isDraggingSaturation) {
                        updateSaturationValueFromTouch(x, y);
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    isDraggingHue = false;
                    isDraggingSaturation = false;
                    break;
                default:
                    break;
            }
        } catch (Exception ex) {
            Log.e(TAG, "onTouchEvent failure", ex);
        }

        return true;
    }

    private void updateHueFromTouch(float x) {
        float clampedX = clamp(x, hueRect.left, hueRect.right);
        float updatedHue = ((clampedX - hueRect.left) / hueRect.width()) * 360f;
        if (hue == updatedHue) {
            return;
        }
        hue = updatedHue;
        updateSaturationValueShader();
        updateSelectedColor();
    }

    private void updateSaturationValueFromTouch(float x, float y) {
        float clampedX = clamp(x, saturationValueRect.left, saturationValueRect.right);
        float clampedY = clamp(y, saturationValueRect.top, saturationValueRect.bottom);
        float updatedSaturation = (clampedX - saturationValueRect.left) / saturationValueRect.width();
        float updatedValue = 1 - ((clampedY - saturationValueRect.top) / saturationValueRect.height());

        if (saturation == updatedSaturation && value == updatedValue) {
            return;
        }
        saturation = updatedSaturation;
        value = updatedValue;
        updateSelectedColor();
    }

    private void updateSelectedColor() {
        int updatedColor = (Color.HSVToColor(0, new float[]{hue, saturation, value}) & 0x00FFFFFF) | 0xFF000000;
        if (selectedColor != updatedColor) {
            selectedColor = updatedColor;
            if (colorChangedListener != null) {
                colorChangedListener.onColorChanged(updatedColor);
            }
        }
        invalidate();
    }

    public void setColor(int color) {
        if (selectedColor == color) {
            return;
        }
        selectedColor = color;
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hue = hsv[0];
        saturation = hsv[1];
        value = hsv[2];
        updateSaturationValueShader();
        if (colorChangedListener != null) {
            colorChangedListener.onColorChanged(selectedColor);
        }
        invalidate();
    }

    public int getColor() {
        return selectedColor;
    }

    public void setOnColorChangedListener(OnColorChangedListener listener) {
        colorChangedListener = listener;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float dp(Context context, float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics());
    }
}
