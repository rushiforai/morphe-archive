/*
 * [INPUT]: 主字幕量測、SubtitleLine 與字幕偏好
 * [OUTPUT]: 副字幕相對位置、字級與安全邊距
 * [POS]: 播放器的副字幕繪製層
 * [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
 */
package io.github.nekoouo.extension.netflix.dualsubs;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextPaint;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;

final class DualSubsOverlayViews {
    private static final String TAG_SUBTITLE_VIEW = "neko_dual_subs_text";
    private static final int SUB_TOP_MARGIN_DP = 16;
    private static final int SUB_SIDE_MARGIN_DP = 24;
    private static final int FALLBACK_SP = 18;
    private SubtitleTextView subtitleView;
    private FrameLayout attachedHost;
    private String lastRenderedText = "";
    private View primaryLayer;
    private int primaryTop;
    private int primaryBottom;
    private float origBasePx;
    private Object caption;
    private TextPaint primaryPaint;
    private Typeface originalFace;
    private DualSubsPrefs.Font selectedFont = DualSubsPrefs.Font.PRIMARY;

    DualSubsPrefs.Font font() {
        return selectedFont;
    }
    private DualSubsPrefs lastPrefs;
    private final TextPaint measurePaint = new TextPaint();
    private final Runnable remeasure = () -> {
        if (attachedHost != null) attachedHost.requestLayout();
    };

    private final View.OnLayoutChangeListener hostLayoutListener = new View.OnLayoutChangeListener() {
        @Override
        public void onLayoutChange(
                View v, int left, int top, int right, int bottom,
                int oldLeft, int oldTop, int oldRight, int oldBottom) {
            updateLayout();
        }
    };

    void ensureAttached(FrameLayout host, DualSubsPrefs prefs) {
        if (attachedHost != host) {
            detach();
            attachedHost = host;
            host.addOnLayoutChangeListener(hostLayoutListener);
            Object layer = ReflectionHelper.readObjectField(host, DualSubsConfig.pvvSubtitleLayer());
            if (layer instanceof View) {
                primaryLayer = (View) layer;
                primaryLayer.addOnLayoutChangeListener(hostLayoutListener);
            }
            Context ctx = host.getContext();
            subtitleView = new SubtitleTextView(ctx);
            subtitleView.setTag(TAG_SUBTITLE_VIEW);
            subtitleView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            subtitleView.setGravity(Gravity.CENTER_HORIZONTAL);
            int padding = DualSubsDialogs.dp(ctx, 10);
            subtitleView.setPadding(padding, 0, padding, 0);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.BLACK);
            bg.setCornerRadius(DualSubsDialogs.dp(ctx, 6));
            subtitleView.setBackground(bg);
            subtitleView.setVisibility(View.GONE);
            host.addView(subtitleView, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        applyStyle(host, prefs);
    }

    boolean isReady() {
        return subtitleView != null;
    }

    void setPrimary(View host, int top, int bottom, float base, Object style, TextPaint paint, Typeface nativeFace) {
        if (host != attachedHost || base <= 0 || bottom <= top) return;
        if (top == primaryTop && bottom == primaryBottom && origBasePx == base &&
                caption == style && originalFace == nativeFace && primaryPaint != null && primaryPaint.getTypeface() == paint.getTypeface() &&
                primaryPaint.getFlags() == paint.getFlags() && primaryPaint.getColor() == paint.getColor() &&
                (Build.VERSION.SDK_INT < 28 || primaryPaint.equalsForTextMeasurement(paint))) return;
        primaryTop = top;
        primaryBottom = bottom;
        origBasePx = base;
        caption = style;
        originalFace = nativeFace;
        primaryPaint = new TextPaint();
        primaryPaint.set(paint);
        applyStyle(attachedHost, lastPrefs);
    }

    void resetPrimary() {
        origBasePx = 0;
        caption = null;
        originalFace = null;
        primaryPaint = null;
        applyStyle(attachedHost, lastPrefs);
    }

    void detach() {
        if (primaryLayer != null) {
            primaryLayer.removeOnLayoutChangeListener(hostLayoutListener);
            primaryLayer = null;
        }
        if (attachedHost != null) {
            attachedHost.removeCallbacks(remeasure);
            attachedHost.removeOnLayoutChangeListener(hostLayoutListener);
            attachedHost.removeView(subtitleView);
            attachedHost = null;
        }
        subtitleView = null;
        lastPrefs = null;
        resetPrimary();
        lastRenderedText = "";
    }

    void applyStyle(FrameLayout host, DualSubsPrefs prefs) {
        if (host == null || host != attachedHost || prefs == null) {
            return;
        }
        if (subtitleView != null) {
            DualSubsPrefs.Font font = prefs.getFont();
            if (selectedFont != font) {
                selectedFont = font;
                if (primaryPaint != null) primaryPaint.setTypeface(originalFace);
                PrimarySubtitleFlattener.refresh(true);
            }
            subtitleView.applyCaption(caption, primaryPaint, selectedFont);
            subtitleView.getBackground().setAlpha(prefs.getOpacity() * 255 / 100);
        }
        lastPrefs = prefs;
        updateLayout();
    }

    void renderText(String text) {
        String safe = text == null ? "" : text;
        if (safe.equals(lastRenderedText)) {
            return;
        }
        lastRenderedText = safe;
        if (subtitleView == null) {
            return;
        }
        if (safe.isEmpty()) {
            subtitleView.setVisibility(View.GONE);
            subtitleView.setText("");
        } else {
            subtitleView.setText(SubtitleLine.flatten(safe));
            subtitleView.setVisibility(View.VISIBLE);
            updateLayout();
        }
    }

    private void updateLayout() {
        if (subtitleView == null || attachedHost == null || lastPrefs == null) return;
        FrameLayout host = attachedHost;
        Context ctx = host.getContext();
        int[] safe = readSafeInsets(host);
        FrameLayout.LayoutParams next = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        next.leftMargin = safe[0] + DualSubsDialogs.dp(ctx, SUB_SIDE_MARGIN_DP);
        next.rightMargin = safe[2] + DualSubsDialogs.dp(ctx, SUB_SIDE_MARGIN_DP);
        int width = host.getWidth() - host.getPaddingLeft() - host.getPaddingRight()
                - next.leftMargin - next.rightMargin;
        int height = host.getHeight() - host.getPaddingTop() - host.getPaddingBottom();
        if (width <= 0 || height <= 0) return;
        int available = width - subtitleView.getPaddingLeft() - subtitleView.getPaddingRight();
        float base = origBasePx > 0 ? origBasePx : TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP,
                FALLBACK_SP, subtitleView.getResources().getDisplayMetrics());
        float target = base * lastPrefs.getScalePercent() / 100f;
        measurePaint.set(subtitleView.getPaint());
        measurePaint.setTextSize(target);
        float scale = SubtitleLine.scale(measurePaint, subtitleView.getText().toString(), available);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_PX, target * scale);
        subtitleView.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.AT_MOST));
        int subHeight = subtitleView.getMeasuredHeight();
        int top = safe[1] + DualSubsDialogs.dp(ctx, SUB_TOP_MARGIN_DP);
        int mode = lastPrefs.getPositionMode();
        if (mode != DualSubsPrefs.POS_TOP) {
            int gap = DualSubsDialogs.dp(ctx, lastPrefs.getGapDp());
            int bottom = primaryBottom - host.getPaddingTop();
            int start = primaryTop - host.getPaddingTop();
            if (origBasePx == 0) {
                int layerBottom = primaryLayer == null ? 0 : primaryLayer.getBottom() - host.getPaddingTop();
                bottom = layerBottom > 0 ? layerBottom : height - safe[3] - subHeight - gap;
                start = bottom - Math.round(base);
            }
            top = mode == DualSubsPrefs.POS_BOTTOM_ABOVE_PRIMARY ? start - subHeight - gap : bottom + gap;
        }
        next.topMargin = Math.max(safe[1], Math.min(top, height - safe[3] - subHeight));
        FrameLayout.LayoutParams old = (FrameLayout.LayoutParams) subtitleView.getLayoutParams();
        if (old.gravity != next.gravity || old.topMargin != next.topMargin || old.bottomMargin != next.bottomMargin ||
                old.leftMargin != next.leftMargin || old.rightMargin != next.rightMargin) {
            subtitleView.setLayoutParams(next);
            // A child layout callback may run after FrameLayout has already placed it.
            if (attachedHost.isInLayout()) {
                attachedHost.removeCallbacks(remeasure);
                attachedHost.post(remeasure);
            }
        }
    }

    /**
     * Returns [left, top, right, bottom] safe insets combining system bars and API 28+ display cutout.
     */
    @SuppressWarnings("deprecation")
    static int[] readSafeInsets(View host) {
        int left = 0;
        int top = 0;
        int right = 0;
        int bottom = 0;
        if (host == null) {
            return new int[]{0, 0, 0, 0};
        }
        try {
            WindowInsets insets = host.getRootWindowInsets();
            if (insets != null) {
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    return new int[]{safe.left, safe.top, safe.right,
                            Math.max(safe.bottom, insets.getInsets(WindowInsets.Type.mandatorySystemGestures()).bottom)};
                }
                left = Math.max(left, insets.getSystemWindowInsetLeft());
                top = Math.max(top, insets.getSystemWindowInsetTop());
                right = Math.max(right, insets.getSystemWindowInsetRight());
                bottom = Math.max(bottom, insets.getSystemWindowInsetBottom());
                if (Build.VERSION.SDK_INT >= 29) {
                    bottom = Math.max(bottom, insets.getMandatorySystemGestureInsets().bottom);
                }
                if (Build.VERSION.SDK_INT >= 28) {
                    DisplayCutout cutout = insets.getDisplayCutout();
                    if (cutout != null) {
                        left = Math.max(left, cutout.getSafeInsetLeft());
                        top = Math.max(top, cutout.getSafeInsetTop());
                        right = Math.max(right, cutout.getSafeInsetRight());
                        bottom = Math.max(bottom, cutout.getSafeInsetBottom());
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return new int[]{left, top, right, bottom};
    }
}
