/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Checkable;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Reusable futuristic interactive component library for the Aurora X0R Design System:
 * physics-animated {@link AuroraSwitch}, tactile {@link AuroraSlider}, glass Bento tiles,
 * luminous filter chips, frosted search bar, animated progress meter, and glass modals.
 */
public final class AuroraComponents {
    private AuroraComponents() { }

    private static final Map<Activity, Set<Dialog>> ACTIVE_DIALOGS = new WeakHashMap<>();
    private static final Map<Activity, Boolean> SECURE_HOSTS = new WeakHashMap<>();

    /** Registers whether an Activity's parent settings hub requires FLAG_SECURE on child Aurora dialogs. */
    public static void registerSecureHost(Activity activity, boolean secure) {
        if (activity == null) return;
        synchronized (SECURE_HOSTS) {
            if (secure) {
                SECURE_HOSTS.put(activity, Boolean.TRUE);
            } else {
                SECURE_HOSTS.remove(activity);
            }
        }
    }

    /** Returns true if either the Activity window or its registered parent settings dialog carries FLAG_SECURE. */
    public static boolean isHostSecure(Activity activity) {
        if (activity == null) return false;
        synchronized (SECURE_HOSTS) {
            if (Boolean.TRUE.equals(SECURE_HOSTS.get(activity))) return true;
        }
        try {
            Window aw = activity.getWindow();
            if (aw != null && (aw.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) {
                return true;
            }
        } catch (Throwable ignored) { }
        return false;
    }

    /** Dismisses all active Aurora dialogs attached to {@code activity} (called by App Lock / Panic Shield / onStop). */
    public static void dismissAllForActivity(Activity activity) {
        if (activity == null) return;
        List<Dialog> toDismiss;
        synchronized (ACTIVE_DIALOGS) {
            Set<Dialog> set = ACTIVE_DIALOGS.remove(activity);
            toDismiss = set != null ? new ArrayList<>(set) : Collections.emptyList();
        }
        for (Dialog d : toDismiss) {
            try {
                if (d != null && d.isShowing()) d.dismiss();
            } catch (Throwable ignored) { }
        }
    }

    private static void inheritSecureAndTrack(Activity activity, Dialog dialog) {
        if (activity == null || dialog == null) return;
        Window dw = dialog.getWindow();
        if (dw != null && isHostSecure(activity)) {
            dw.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        synchronized (ACTIVE_DIALOGS) {
            Set<Dialog> set = ACTIVE_DIALOGS.get(activity);
            if (set == null) {
                set = Collections.newSetFromMap(new WeakHashMap<>());
                ACTIVE_DIALOGS.put(activity, set);
            }
            set.add(dialog);
        }
        if (dw != null) {
            View decor = dw.getDecorView();
            if (decor != null) {
                decor.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override public void onViewAttachedToWindow(View v) { }
                    @Override public void onViewDetachedFromWindow(View v) {
                        v.removeOnAttachStateChangeListener(this);
                        synchronized (ACTIVE_DIALOGS) {
                            Set<Dialog> set = ACTIVE_DIALOGS.get(activity);
                            if (set != null) set.remove(dialog);
                        }
                    }
                });
            }
        }
    }

    public interface OnCheckedChangeListener {
        void onCheckedChanged(AuroraSwitch view, boolean isChecked);
    }

    public interface OnSliderChangeListener {
        void onValueChanged(int value, boolean fromUser);
    }

    /**
     * Physics-animated luminous stadium switch (52×28dp, >=48dp accessible hit area when wrapped)
     * with gradient active track, glowing thumb, interruptible spring, and TalkBack semantics.
     */
    public static final class AuroraSwitch extends View implements Checkable {
        private AuroraTokens.AuroraPalette palette;
        private boolean checked;
        private float thumbPos; // 0f = off, 1f = on
        private ValueAnimator anim;
        private OnCheckedChangeListener listener;

        private final Paint trackOffPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint trackOnPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint focusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbBorderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private float cachedW = -1f;
        private int cachedAccent;
        private int cachedAccent2;
        private boolean cachedRtl;

        public AuroraSwitch(Context ctx, AuroraTokens.AuroraPalette palette, boolean initialChecked) {
            super(ctx);
            this.palette = palette;
            this.checked = initialChecked;
            this.thumbPos = initialChecked ? 1f : 0f;
            setClickable(true);
            setFocusable(true);
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(Math.max(1.1f, AuroraMotion.dp(ctx, 1.15f)));
            focusPaint.setStyle(Paint.Style.STROKE);
            focusPaint.setStrokeWidth(Math.max(2f, AuroraMotion.dp(ctx, 2.2f)));
            thumbBorderPaint.setStyle(Paint.Style.STROKE);
            thumbBorderPaint.setStrokeWidth(Math.max(0.8f, AuroraMotion.dp(ctx, 0.85f)));
            setOnClickListener(v -> {
                if (!isEnabled()) return;
                toggle();
                AuroraMotion.hapticTick(v, this.palette);
            });
        }

        @Override
        protected void onFocusChanged(boolean gainFocus, int direction, android.graphics.Rect previouslyFocusedRect) {
            super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);
            invalidate();
        }

        public void setPalette(AuroraTokens.AuroraPalette p) {
            this.palette = p;
            invalidate();
        }

        public void setOnCheckedChangeListener(OnCheckedChangeListener l) {
            this.listener = l;
        }

        @Override public boolean isChecked() { return checked; }

        @Override
        public void toggle() {
            setCheckedInternal(!checked, true, true);
        }

        @Override
        public void setChecked(boolean isChecked) {
            setCheckedInternal(isChecked, true, false);
        }

        public void setCheckedImmediate(boolean isChecked) {
            setCheckedInternal(isChecked, false, false);
        }

        private void setCheckedInternal(boolean target, boolean animate, boolean notify) {
            if (this.checked == target && !animate) {
                this.thumbPos = target ? 1f : 0f;
                invalidate();
                return;
            }
            boolean changed = this.checked != target;
            this.checked = target;
            if (anim != null) {
                anim.cancel();
                anim = null;
            }
            float end = target ? 1f : 0f;
            long dur = animate ? AuroraMotion.durationMs(getContext(), palette, 220L) : 0L;
            if (dur <= 0L) {
                thumbPos = end;
                invalidate();
            } else {
                anim = ValueAnimator.ofFloat(thumbPos, end);
                anim.setDuration(dur);
                anim.setInterpolator(palette != null && palette.motionIntensity == AuroraConfig.MOTION_EXPRESSIVE
                    ? AuroraMotion.SPRING_EXPRESSIVE : AuroraMotion.SPRING_GENTLE);
                anim.addUpdateListener(a -> {
                    thumbPos = (Float) a.getAnimatedValue();
                    invalidate();
                });
                anim.start();
            }
            if (changed) {
                if (!notify) {
                    sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_CLICKED);
                }
                if (notify && listener != null) listener.onCheckedChanged(this, target);
            }
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int w = AuroraMotion.dp(getContext(), 52);
            int h = AuroraMotion.dp(getContext(), 28);
            setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            float pad = Math.max(2f, AuroraMotion.dp(getContext(), 2));
            trackRect.set(pad, pad, w - pad, h - pad);
            float r = trackRect.height() * 0.5f;
            float t = Math.max(0f, Math.min(1f, thumbPos));
            float alphaMul = isEnabled() ? 1f : 0.42f;

            boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int offTrack = palette.dark ? 0xFF222C42 : 0xFFDCE3EF;
            trackOffPaint.setColor(AuroraMotion.blendAlpha(offTrack, alphaMul));
            canvas.drawRoundRect(trackRect, r, r, trackOffPaint);

            if (t > 0.005f) {
                if (cachedW != w || cachedAccent != palette.accent || cachedAccent2 != palette.accentSecondary || cachedRtl != rtl) {
                    cachedW = w;
                    cachedAccent = palette.accent;
                    cachedAccent2 = palette.accentSecondary;
                    cachedRtl = rtl;
                    int onEnd = AuroraTokens.blend(palette.accent, palette.accentSecondary, 0.45f);
                    trackOnPaint.setShader(new LinearGradient(
                        rtl ? trackRect.right : trackRect.left, trackRect.top,
                        rtl ? trackRect.left : trackRect.right, trackRect.bottom,
                        palette.accent, onEnd, Shader.TileMode.CLAMP));
                }
                trackOnPaint.setAlpha(Math.max(0, Math.min(255, Math.round(t * alphaMul * 255f))));
                canvas.drawRoundRect(trackRect, r, r, trackOnPaint);
            }

            // Sleek M3 Expressive glass pill track border (WCAG 1.4.11 >=3:1 boundary without heavy dark wireframe).
            int offBorder = AuroraTokens.ensureReadableInk(palette.dark ? 0xFF8192AB : 0xFF7B8BA3, palette.cardBase, 3.05);
            borderPaint.setColor(t > 0.5f
                ? AuroraTokens.withAlpha(0xFFFFFFFF, Math.round(105 * alphaMul))
                : AuroraMotion.blendAlpha(offBorder, alphaMul));
            canvas.drawRoundRect(trackRect, r, r, borderPaint);

            float thumbMargin = AuroraMotion.dp(getContext(), 3.2f);
            float thumbR = (trackRect.height() - thumbMargin * 2f) * 0.5f;
            float minX = trackRect.left + thumbMargin + thumbR;
            float maxX = trackRect.right - thumbMargin - thumbR;
            float drawPos = rtl ? (1f - thumbPos) : thumbPos;
            float cx = minX + (maxX - minX) * drawPos;
            float cy = trackRect.centerY();

            if (palette.glowPct > 10 && t > 0.15f && isEnabled()) {
                glowPaint.setColor(AuroraTokens.withAlpha(palette.accent,
                    Math.round(t * palette.glowPct * 0.95f)));
                canvas.drawCircle(cx, cy, thumbR + AuroraMotion.dp(getContext(), 3.5f), glowPaint);
            }

            int thumbColor = t > 0.5f ? 0xFFFFFFFF : (palette.dark ? 0xFFE8EEF8 : 0xFFFFFFFF);
            thumbPaint.setColor(AuroraMotion.blendAlpha(thumbColor, alphaMul));
            canvas.drawCircle(cx, cy, thumbR, thumbPaint);
            if (t <= 0.5f && !palette.dark) {
                thumbBorderPaint.setColor(AuroraTokens.withAlpha(0xFF334155, Math.round(78 * alphaMul)));
                canvas.drawCircle(cx, cy, thumbR, thumbBorderPaint);
            }
            if (isFocused()) {
                focusPaint.setColor(AuroraTokens.ensureReadableInk(palette.accent, palette.cardBase, 3.5));
                canvas.drawRoundRect(trackRect, r, r, focusPaint);
            }
        }

        @Override
        public void onInitializeAccessibilityEvent(AccessibilityEvent event) {
            super.onInitializeAccessibilityEvent(event);
            event.setClassName("android.widget.Switch");
            event.setChecked(checked);
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName("android.widget.Switch");
            info.setCheckable(true);
            info.setChecked(checked);
        }

        @Override
        protected void onDetachedFromWindow() {
            if (anim != null) {
                anim.cancel();
                anim = null;
            }
            super.onDetachedFromWindow();
        }
    }

    /**
     * Smooth custom tactile slider with gradient active track, glowing thumb halo, and haptic detents.
     */
    public static final class AuroraSlider extends View {
        private AuroraTokens.AuroraPalette palette;
        private final int minVal;
        private final int maxVal;
        private final int step;
        private int value;
        private boolean dragging;
        private OnSliderChangeListener listener;
        private Runnable releaseListener;
        private float cachedShaderW = -1f;
        private int cachedAccent;
        private int cachedAccentSecondary;
        private boolean cachedRtl;
        private String unit = "";

        private final Paint trackBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint trackFg = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint focusPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF trackRect = new RectF();
        private final RectF activeRect = new RectF();

        public AuroraSlider(Context ctx, AuroraTokens.AuroraPalette palette,
                int minVal, int maxVal, int step, int initial) {
            super(ctx);
            this.palette = palette;
            this.minVal = minVal;
            this.maxVal = Math.max(minVal + 1, maxVal);
            this.step = Math.max(1, step);
            this.value = clampValue(initial);
            setFocusable(true);
            thumbStroke.setStyle(Paint.Style.STROKE);
            thumbStroke.setStrokeWidth(AuroraMotion.dp(ctx, 2));
            focusPaint.setStyle(Paint.Style.STROKE);
            focusPaint.setStrokeWidth(Math.max(2f, AuroraMotion.dp(ctx, 2.2f)));
        }

        public void setUnit(String unit) {
            this.unit = unit == null ? "" : unit;
            updateAccessibilityStateDescription();
        }

        private void updateAccessibilityStateDescription() {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                try {
                    setStateDescription(value + unit);
                } catch (Throwable ignored) { }
            }
        }

        @Override
        protected void onFocusChanged(boolean gainFocus, int direction, android.graphics.Rect previouslyFocusedRect) {
            super.onFocusChanged(gainFocus, direction, previouslyFocusedRect);
            invalidate();
        }

        public void setPalette(AuroraTokens.AuroraPalette p) {
            this.palette = p;
            invalidate();
        }

        public void setOnSliderChangeListener(OnSliderChangeListener l) {
            this.listener = l;
        }

        public void setOnSliderReleaseListener(Runnable r) {
            this.releaseListener = r;
        }

        public int getValue() { return value; }

        public void setValue(int v) {
            int clamped = clampValue(v);
            if (clamped != value) {
                value = clamped;
                invalidate();
            }
        }

        private int clampValue(int v) {
            int c = Math.max(minVal, Math.min(maxVal, v));
            int offset = ((c - minVal + step / 2) / step) * step;
            return Math.max(minVal, Math.min(maxVal, minVal + offset));
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int h = AuroraMotion.dp(getContext(), 48);
            setMeasuredDimension(resolveSize(AuroraMotion.dp(getContext(), 220), widthMeasureSpec),
                resolveSize(h, heightMeasureSpec));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (!isEnabled()) return false;
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                dragging = true;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                updateFromX(event.getX());
                invalidate();
                return true;
            } else if (action == MotionEvent.ACTION_MOVE) {
                updateFromX(event.getX());
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                boolean wasDragging = dragging;
                dragging = false;
                if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
                invalidate();
                if (wasDragging && action == MotionEvent.ACTION_UP && releaseListener != null) {
                    releaseListener.run();
                }
                return true;
            }
            return super.onTouchEvent(event);
        }

        @Override
        public boolean onKeyDown(int keyCode, KeyEvent event) {
            boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int delta = 0;
            if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
                delta = rtl ? -step : step;
            } else if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
                delta = rtl ? step : -step;
            } else if (keyCode == KeyEvent.KEYCODE_PLUS || keyCode == KeyEvent.KEYCODE_EQUALS) {
                delta = step;
            } else if (keyCode == KeyEvent.KEYCODE_MINUS) {
                delta = -step;
            }
            if (delta != 0) {
                int next = clampValue(value + delta);
                if (next != value) {
                    value = next;
                    updateAccessibilityStateDescription();
                    AuroraMotion.hapticTick(this, palette);
                    invalidate();
                    sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED);
                    if (listener != null) listener.onValueChanged(value, true);
                    if (releaseListener != null) releaseListener.run();
                }
                return true;
            }
            return super.onKeyDown(keyCode, event);
        }

        private void updateFromX(float x) {
            float pad = AuroraMotion.dp(getContext(), 14);
            float span = Math.max(1f, getWidth() - pad * 2f);
            float rawFrac = Math.max(0f, Math.min(1f, (x - pad) / span));
            float frac = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? (1f - rawFrac) : rawFrac;
            int next = clampValue(minVal + Math.round(frac * (maxVal - minVal)));
            if (next != value) {
                value = next;
                updateAccessibilityStateDescription();
                AuroraMotion.hapticTick(this, palette);
                invalidate();
                sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED);
                if (listener != null) listener.onValueChanged(value, true);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            float pad = AuroraMotion.dp(getContext(), 14);
            float trackH = AuroraMotion.dp(getContext(), 6);
            float cy = h * 0.5f;
            trackRect.set(pad, cy - trackH * 0.5f, w - pad, cy + trackH * 0.5f);
            float r = trackH * 0.5f;

            trackBg.setColor(AuroraTokens.ensureReadableInk(palette.dark ? 0xFF64748B : 0xFF8A96A8, palette.cardBase, 3.0));
            canvas.drawRoundRect(trackRect, r, r, trackBg);

            boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            float frac = (float) (value - minVal) / (float) Math.max(1, maxVal - minVal);
            float cx = rtl ? (w - pad - (w - pad * 2f) * frac) : (pad + (w - pad * 2f) * frac);
            if (rtl) {
                activeRect.set(Math.min(w - pad - r, cx), trackRect.top, w - pad, trackRect.bottom);
            } else {
                activeRect.set(pad, trackRect.top, Math.max(pad + r, cx), trackRect.bottom);
            }
            if (cachedShaderW != w || cachedAccent != palette.accent || cachedAccentSecondary != palette.accentSecondary || cachedRtl != rtl) {
                cachedShaderW = w;
                cachedAccent = palette.accent;
                cachedAccentSecondary = palette.accentSecondary;
                cachedRtl = rtl;
                trackFg.setShader(new LinearGradient(rtl ? w - pad : pad, cy, rtl ? pad : w - pad, cy,
                    palette.accent, palette.accentSecondary, Shader.TileMode.CLAMP));
            }
            canvas.drawRoundRect(activeRect, r, r, trackFg);

            float thumbR = AuroraMotion.dp(getContext(), dragging ? 11.5f : 9.5f);
            if (palette.glowPct > 10 || dragging) {
                glowPaint.setColor(AuroraTokens.withAlpha(palette.accent, dragging ? 110 : Math.round(palette.glowPct * 0.7f)));
                canvas.drawCircle(cx, cy, thumbR + AuroraMotion.dp(getContext(), dragging ? 6f : 3.5f), glowPaint);
            }
            thumbPaint.setColor(0xFFFFFFFF);
            canvas.drawCircle(cx, cy, thumbR, thumbPaint);
            thumbStroke.setColor(AuroraTokens.ensureReadableInk(palette.accent, palette.cardBase, 3.2));
            canvas.drawCircle(cx, cy, thumbR, thumbStroke);
            if (isFocused()) {
                focusPaint.setColor(AuroraTokens.ensureReadableInk(palette.accent, palette.cardBase, 3.5));
                canvas.drawCircle(cx, cy, thumbR + AuroraMotion.dp(getContext(), 4f), focusPaint);
            }
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName("android.widget.SeekBar");
            info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_INT, minVal, maxVal, value));
            if (isEnabled()) {
                if (value < maxVal) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
                if (value > minVal) info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS);
            }
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            if (super.performAccessibilityAction(action, arguments)) return true;
            if (!isEnabled()) return false;
            int next = value;
            if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) {
                next = clampValue(value + step);
            } else if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) {
                next = clampValue(value - step);
            } else if (action == AccessibilityNodeInfo.AccessibilityAction.ACTION_SET_PROGRESS.getId()
                    && arguments != null
                    && arguments.containsKey(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)) {
                next = clampValue(Math.round(arguments.getFloat(AccessibilityNodeInfo.ACTION_ARGUMENT_PROGRESS_VALUE)));
            } else {
                return false;
            }
            if (next != value) {
                value = next;
                updateAccessibilityStateDescription();
                invalidate();
                if (listener != null) listener.onValueChanged(value, true);
                if (releaseListener != null) releaseListener.run();
                sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED);
            }
            return true;
        }
    }

    /** Attaches standard {@code android.widget.Button} accessibility semantics to custom clickable views. */
    public static void setButtonRole(View view) {
        if (view == null) return;
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
            }
        });
    }

    /**
     * Accessible >=48dp toggle row with a single TalkBack stop exposing {@code android.widget.Switch}
     * checkable semantics on the row while marking the visual {@link AuroraSwitch} decorative.
     */
    public static LinearLayout makeSwitchRow(Context ctx, AuroraTokens.AuroraPalette p,
            String title, String subtitle, boolean initialChecked, OnCheckedChangeListener onToggle) {
        LinearLayout row = new LinearLayout(ctx);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(AuroraMotion.dp(ctx, 48));
        row.setPadding(0, AuroraMotion.dp(ctx, 10), 0, AuroraMotion.dp(ctx, 8));
        row.setClickable(true);
        row.setFocusable(true);

        LinearLayout col = new LinearLayout(ctx);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(ctx);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(p.textPrimary);
        t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        col.addView(t);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView s = new TextView(ctx);
            s.setText(subtitle);
            s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            s.setTextColor(p.textSecondary);
            s.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            col.addView(s);
        }
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        clp.setMarginEnd(AuroraMotion.dp(ctx, 10));
        row.addView(col, clp);

        final AuroraSwitch sw = new AuroraSwitch(ctx, p, initialChecked);
        sw.setClickable(false);
        sw.setFocusable(false);
        sw.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (onToggle != null) {
            sw.setOnCheckedChangeListener(onToggle);
        }
        row.addView(sw);

        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Switch");
                info.setCheckable(true);
                info.setChecked(sw.isChecked());
            }

            @Override
            public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                super.onInitializeAccessibilityEvent(host, event);
                event.setClassName("android.widget.Switch");
                event.setChecked(sw.isChecked());
            }
        });
        row.setOnClickListener(v -> {
            sw.toggle();
            AuroraMotion.hapticTick(v, p);
        });
        return row;
    }

    /** Crisp 48dp accessible icon button with spring press, Button role, RTL mirroring & glass/pill surface. */
    public static FrameLayout makeIconButton(Context ctx, AuroraTokens.AuroraPalette p,
            AuroraGraphics.Icon icon, int tint, String contentDesc, View.OnClickListener onClick) {
        FrameLayout box = new FrameLayout(ctx);
        int hit = AuroraMotion.dp(ctx, 48);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(hit, hit);
        box.setLayoutParams(lp);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setColor(p.dark ? 0xFF2C2C2E : 0xFFF2F2F7);
        btnBg.setCornerRadius(AuroraMotion.dp(ctx, 14));
        box.setBackground(btnBg);
        box.setContentDescription(contentDesc);
        box.setClickable(true);
        box.setFocusable(true);
        setButtonRole(box);

        View glyph = new View(ctx) {
            private final Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint fp = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();
            {
                sp.setStyle(Paint.Style.STROKE);
                sp.setStrokeCap(Paint.Cap.ROUND);
                sp.setStrokeJoin(Paint.Join.ROUND);
                sp.setStrokeWidth(AuroraMotion.dp(ctx, 1.9f));
                sp.setColor(tint);
                fp.setStyle(Paint.Style.FILL);
                fp.setColor(tint);
                setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            }
            @Override protected void onDraw(Canvas c) {
                boolean mirrorRtl = AuroraGraphics.isDirectionalIcon(icon)
                    && getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                int save = mirrorRtl ? c.save() : -1;
                if (mirrorRtl) {
                    c.scale(-1f, 1f, getWidth() * 0.5f, getHeight() * 0.5f);
                }
                AuroraGraphics.drawGlyph(c, icon, getWidth() * 0.5f, getHeight() * 0.5f, getWidth() * 0.36f, sp, fp, path);
                if (mirrorRtl) {
                    c.restoreToCount(save);
                }
            }
        };
        int gSize = AuroraMotion.dp(ctx, 22);
        box.addView(glyph, new FrameLayout.LayoutParams(gSize, gSize, Gravity.CENTER));
        AuroraMotion.attachSpringPress(box, p);
        box.setOnClickListener(v -> {
            AuroraMotion.hapticTick(v, p);
            if (onClick != null) onClick.onClick(v);
        });
        return box;
    }

    /** Luminous filter chip with spring press, selected semantics, and accessible >=44dp height. */
    public static TextView makeChip(Context ctx, AuroraTokens.AuroraPalette p,
            String label, boolean selected, int activeColorOverride, View.OnClickListener onClick) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setMaxLines(1);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER);
        tv.setMinHeight(AuroraMotion.dp(ctx, 48));
        int hPad = AuroraMotion.dp(ctx, 14);
        int vPad = AuroraMotion.dp(ctx, 9);
        tv.setPadding(hPad, vPad, hPad, vPad);
        int sigBlue = p.dark ? 0xFF0A84FF : 0xFF007AFF;
        int activeFill = activeColorOverride != 0 ? activeColorOverride : sigBlue;
        tv.setTextColor(selected ? Color.WHITE : p.textSecondary);
        tv.setSelected(selected);
        boolean interactive = onClick != null;
        GradientDrawable chipBg = new GradientDrawable();
        chipBg.setCornerRadius(AuroraMotion.dp(ctx, 18));
        chipBg.setColor(selected ? activeFill : (p.dark ? 0xFF1C1C1E : 0xFFE5E5EA));
        tv.setBackground(chipBg);
        if (interactive) {
            tv.setClickable(true);
            tv.setFocusable(true);
            setButtonRole(tv);
            AuroraMotion.attachSpringPress(tv, p);
            tv.setOnClickListener(v -> {
                AuroraMotion.hapticTick(v, p);
                onClick.onClick(v);
            });
        } else {
            tv.setClickable(false);
            tv.setFocusable(false);
        }
        return tv;
    }

    /** Action button (0=primary, 1=tonal, 2=danger, 3=ghost) with unified radius, >=48dp height & crisp typography. */
    public static TextView makeButton(Context ctx, AuroraTokens.AuroraPalette p,
            String label, int style, View.OnClickListener onClick) {
        TextView btn = new TextView(ctx);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        AuroraTextSafety.configureChipOrButton(btn, label);
        btn.setMinHeight(AuroraMotion.dp(ctx, 48));
        btn.setPadding(AuroraMotion.dp(ctx, 14), AuroraMotion.dp(ctx, 10),
            AuroraMotion.dp(ctx, 14), AuroraMotion.dp(ctx, 10));
        if (style == 0) {
            btn.setTextColor(p.onAccent);
        } else if (style == 2) {
            btn.setTextColor(AuroraTokens.pickOnAccent(p.danger));
        } else if (style == 3) {
            btn.setTextColor(p.accentInk);
        } else {
            btn.setTextColor(p.textPrimary);
        }
        btn.setBackground(AuroraGraphics.makeButtonBackground(ctx, p, style));
        btn.setClickable(true);
        btn.setFocusable(true);
        setButtonRole(btn);
        AuroraMotion.attachSpringPress(btn, p);
        btn.setOnClickListener(v -> {
            AuroraMotion.hapticConfirm(v, p);
            if (onClick != null) onClick.onClick(v);
        });
        return btn;
    }

    /** Glassmorphic Bento Tile for 2-column futuristic dashboards. */
    public static LinearLayout makeBentoTile(Context ctx, AuroraTokens.AuroraPalette p,
            AuroraGraphics.Icon icon, int jewelColor, String title, String valueText,
            String badgeText, View.OnClickListener onClick) {
        LinearLayout card = new LinearLayout(ctx);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AuroraMotion.dp(ctx, p.rowPadHDp);
        card.setPadding(pad, AuroraMotion.dp(ctx, p.rowPadVDp + 2), pad, AuroraMotion.dp(ctx, p.rowPadVDp + 2));
        card.setBackground(AuroraGraphics.makeGlassCard(ctx, p, false, onClick != null, jewelColor));
        if (p.shadowPct > 0) {
            card.setElevation(AuroraMotion.dp(ctx, p.shadowPct * 0.06f));
        }

        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        AuroraGraphics.IconMedallionView med = new AuroraGraphics.IconMedallionView(ctx, icon, jewelColor, p);
        int medSize = AuroraMotion.dp(ctx, 36);
        top.addView(med, new LinearLayout.LayoutParams(medSize, medSize));

        View spacer = new View(ctx);
        top.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        if (badgeText != null && !badgeText.isEmpty()) {
            TextView badge = new TextView(ctx);
            badge.setText(badgeText);
            badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
            badge.setTypeface(Typeface.DEFAULT_BOLD);
            badge.setMaxLines(1);
            badge.setEllipsize(TextUtils.TruncateAt.END);
            int badgeBgColor = AuroraTokens.blend(p.cardBase, jewelColor, p.dark ? 0.16f : 0.10f);
            badge.setTextColor(AuroraTokens.ensureReadableInk(jewelColor, badgeBgColor, 4.6));
            badge.setPadding(AuroraMotion.dp(ctx, 8), AuroraMotion.dp(ctx, 3),
                AuroraMotion.dp(ctx, 8), AuroraMotion.dp(ctx, 3));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(AuroraTokens.withAlpha(jewelColor, p.dark ? 42 : 26));
            bg.setCornerRadius(AuroraMotion.dp(ctx, 10));
            badge.setBackground(bg);
            top.addView(badge);
        }
        card.addView(top, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView valView = new TextView(ctx);
        valView.setText(valueText);
        valView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        valView.setTypeface(Typeface.DEFAULT_BOLD);
        valView.setTextColor(p.textPrimary);
        valView.setMaxLines(2);
        valView.setEllipsize(TextUtils.TruncateAt.END);
        valView.setPadding(0, AuroraMotion.dp(ctx, 10), 0, AuroraMotion.dp(ctx, 2));
        card.addView(valView);

        TextView titleView = new TextView(ctx);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        titleView.setTextColor(p.textSecondary);
        titleView.setMaxLines(2);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(titleView);

        if (onClick != null) {
            AuroraMotion.attachSpringPress(card, p);
            card.setOnClickListener(v -> {
                AuroraMotion.hapticTick(v, p);
                onClick.onClick(v);
            });
        }
        return card;
    }

    /** Animated gradient progress meter bar showing real active/applied patch ratio. */
    public static FrameLayout makeProgressMeter(Context ctx, AuroraTokens.AuroraPalette p, float ratio) {
        float clamped = Math.max(0f, Math.min(1f, ratio));
        FrameLayout track = new FrameLayout(ctx);
        int h = AuroraMotion.dp(ctx, 7);
        track.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(AuroraTokens.withAlpha(p.dark ? 0xFFFFFFFF : 0xFF0F172A, p.dark ? 32 : 24));
        bg.setCornerRadius(h * 0.5f);
        track.setBackground(bg);

        View fill = new View(ctx) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF rect = new RectF();
            private float cachedW = -1f;
            private float cachedFullW = -1f;
            private boolean cachedRtl;
            @Override protected void onDraw(Canvas canvas) {
                float fullW = getWidth();
                float w = fullW * clamped;
                if (w <= 0) return;
                boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
                float barLen = Math.max(getHeight(), w);
                if (rtl) {
                    rect.set(Math.max(0f, fullW - barLen), 0, fullW, getHeight());
                } else {
                    rect.set(0, 0, Math.min(fullW, barLen), getHeight());
                }
                if (cachedW != barLen || cachedFullW != fullW || cachedRtl != rtl) {
                    cachedW = barLen;
                    cachedFullW = fullW;
                    cachedRtl = rtl;
                    int sigBlue = p.dark ? 0xFF0A84FF : 0xFF007AFF;
                    int sigEnd = p.dark ? 0xFF5AC8FA : 0xFF34AADC;
                    paint.setShader(new LinearGradient(
                        rtl ? fullW : 0, 0, rtl ? fullW - barLen : barLen, 0,
                        sigBlue, sigEnd, Shader.TileMode.CLAMP));
                }
                float r = getHeight() * 0.5f;
                canvas.drawRoundRect(rect, r, r, paint);
            }
        };
        track.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        track.addView(fill, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h));
        return track;
    }

    /**
     * Compact spring-animated radial Bento completion ring gauge with SweepGradient arc and
     * WCAG-verified center percentage label (zero per-frame allocations in {@code onDraw}).
     */
    public static final class AuroraRingGauge extends View {
        private final AuroraTokens.AuroraPalette palette;
        private final float targetRatio;
        private final String pctLabel;
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arcPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF arcRect = new RectF();
        private float displayedRatio;
        private ValueAnimator anim;

        public AuroraRingGauge(Context ctx, AuroraTokens.AuroraPalette p, float ratio) {
            this(ctx, p, ratio, null);
        }

        public AuroraRingGauge(Context ctx, AuroraTokens.AuroraPalette p, float ratio, String customCenterLabel) {
            super(ctx);
            this.palette = p;
            this.targetRatio = Math.max(0f, Math.min(1f, ratio));
            this.pctLabel = (customCenterLabel != null && !customCenterLabel.isEmpty())
                ? customCenterLabel : (Math.round(this.targetRatio * 100f) + "%");
            float stroke = AuroraMotion.dp(ctx, 3.8f);

            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setStrokeWidth(stroke);
            trackPaint.setColor(AuroraTokens.withAlpha(p.dark ? 0xFFFFFFFF : 0xFF0F172A, p.dark ? 36 : 22));

            arcPaint.setStyle(Paint.Style.STROKE);
            arcPaint.setStrokeWidth(stroke);
            arcPaint.setStrokeCap(Paint.Cap.ROUND);
            arcPaint.setColor(p.accent);

            textPaint.setColor(p.heroTextPrimary);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTextSize(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 10.5f, ctx.getResources().getDisplayMetrics()));

            this.displayedRatio = AuroraMotion.isReducedMotion(ctx, p) ? this.targetRatio : 0f;
            setContentDescription(this.pctLabel);
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w <= 0 || h <= 0) return;
            float pad = arcPaint.getStrokeWidth() * 0.5f + AuroraMotion.dp(getContext(), 1.5f);
            float side = Math.min(w, h);
            float left = (w - side) * 0.5f + pad;
            float top = (h - side) * 0.5f + pad;
            arcRect.set(left, top, left + side - 2f * pad, top + side - 2f * pad);
            int stop1 = palette.dark ? 0xFF0A84FF : 0xFF007AFF;
            int stop2 = palette.dark ? 0xFF5AC8FA : 0xFF34AADC;
            arcPaint.setShader(new SweepGradient(
                arcRect.centerX(), arcRect.centerY(),
                new int[] { stop1, stop2, stop1 },
                new float[] { 0f, 0.55f, 1f }));
            // Fit percentage label inside inner ring diameter cleanly even at 2.0x font scaling.
            float maxTextW = Math.max(1f, (arcRect.width() - arcPaint.getStrokeWidth()) * 0.82f);
            float basePx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 10.5f, getContext().getResources().getDisplayMetrics());
            textPaint.setTextSize(basePx);
            float measured = textPaint.measureText(pctLabel);
            if (measured > maxTextW) {
                textPaint.setTextSize(Math.max(AuroraMotion.dp(getContext(), 7f), basePx * (maxTextW / measured)));
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (arcRect.width() <= 0f || arcRect.height() <= 0f) return;
            float cx = arcRect.centerX();
            float cy = arcRect.centerY();
            canvas.drawOval(arcRect, trackPaint);
            if (displayedRatio > 0.005f) {
                int save = canvas.save();
                canvas.rotate(-90f, cx, cy);
                canvas.drawArc(arcRect, 0f, 360f * displayedRatio, false, arcPaint);
                canvas.restoreToCount(save);
            }
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) * 0.5f;
            canvas.drawText(pctLabel, cx, textY, textPaint);
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (AuroraMotion.isReducedMotion(getContext(), palette)) {
                displayedRatio = targetRatio;
                invalidate();
                return;
            }
            if (anim != null) anim.cancel();
            long dur = AuroraMotion.durationMs(getContext(), palette, 520L);
            if (dur <= 0L) {
                displayedRatio = targetRatio;
                invalidate();
                return;
            }
            anim = ValueAnimator.ofFloat(0f, targetRatio);
            anim.setDuration(dur);
            anim.setInterpolator(new AuroraMotion.SpringInterpolator(360f, 0.82f));
            anim.addUpdateListener(a -> {
                displayedRatio = Math.max(0f, Math.min(1f, (Float) a.getAnimatedValue()));
                invalidate();
            });
            anim.start();
        }

        @Override
        protected void onDetachedFromWindow() {
            if (anim != null) {
                anim.cancel();
                anim = null;
            }
            super.onDetachedFromWindow();
        }
    }

    /** Frosted glass search bar with vector search icon, clear button, and live text listener. */
    public static LinearLayout makeSearchBar(Context ctx, AuroraTokens.AuroraPalette p,
            String hint, String initialQuery, TextWatcher onChanged) {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(AuroraMotion.dp(ctx, 14), AuroraMotion.dp(ctx, 4),
            AuroraMotion.dp(ctx, 10), AuroraMotion.dp(ctx, 4));
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(p.dark ? 0xFF1C1C1E : 0xFFE5E5EA);
        searchBg.setCornerRadius(AuroraMotion.dp(ctx, 14));
        bar.setBackground(searchBg);

        View searchIcon = new View(ctx) {
            private final Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint fp = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();
            {
                int searchTint = p.dark ? 0xFF8E8E93 : 0xFF6E6E73;
                sp.setStyle(Paint.Style.STROKE);
                sp.setStrokeCap(Paint.Cap.ROUND);
                sp.setStrokeWidth(AuroraMotion.dp(ctx, 1.8f));
                sp.setColor(searchTint);
                fp.setColor(searchTint);
            }
            @Override protected void onDraw(Canvas c) {
                AuroraGraphics.drawGlyph(c, AuroraGraphics.Icon.SEARCH,
                    getWidth() * 0.5f, getHeight() * 0.5f, getWidth() * 0.36f, sp, fp, path);
            }
        };
        int iconSz = AuroraMotion.dp(ctx, 20);
        searchIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(iconSz, iconSz);
        ilp.setMarginEnd(AuroraMotion.dp(ctx, 10));
        bar.addView(searchIcon, ilp);

        EditText input = new EditText(ctx);
        input.setTag("aurora-search-input");
        input.setHint(hint);
        input.setText(initialQuery == null ? "" : initialQuery);
        input.setHintTextColor(p.textMuted);
        input.setTextColor(p.textPrimary);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        input.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        input.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setMinHeight(AuroraMotion.dp(ctx, 48));
        input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(128) });
        bar.addView(input, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String clearLabel = AuroraI18n.s(AuroraI18n.resolveForAurora(ctx, false),
            AuroraGlobalStrings.K_CLEAR);
        FrameLayout clearBtn = makeIconButton(ctx, p, AuroraGraphics.Icon.CLOSE, p.textSecondary, clearLabel, v -> {
            input.setText("");
        });
        int clrSize = AuroraMotion.dp(ctx, 48);
        clearBtn.setLayoutParams(new LinearLayout.LayoutParams(clrSize, clrSize));
        clearBtn.setVisibility(initialQuery != null && !initialQuery.isEmpty() ? View.VISIBLE : View.GONE);
        bar.addView(clearBtn);

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                if (onChanged != null) onChanged.beforeTextChanged(s, start, count, after);
            }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearBtn.setVisibility(s != null && s.length() > 0 ? View.VISIBLE : View.GONE);
                if (onChanged != null) onChanged.onTextChanged(s, start, before, count);
            }
            @Override public void afterTextChanged(Editable s) {
                if (onChanged != null) onChanged.afterTextChanged(s);
            }
        });
        return bar;
    }

    /**
     * Observes live Android OS Light/Dark mode transitions while {@code dialog} is attached and
     * invokes {@code onNightModeChanged} on the main thread. Registers only when the dialog decor
     * attaches and guarantees unregistration + Handler cleanup on detach/dismissal (zero leaks).
     */
    public static void attachLiveSystemThemeObserver(Activity activity, Dialog dialog, Runnable onNightModeChanged) {
        if (activity == null || dialog == null || onNightModeChanged == null) return;
        Window dw = dialog.getWindow();
        View decor = dw != null ? dw.getDecorView() : null;
        if (decor == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        final WeakReference<Activity> actRef = new WeakReference<>(activity);
        final WeakReference<Dialog> dlgRef = new WeakReference<>(dialog);
        final boolean[] lastDark = { AuroraTokens.isSystemDark(activity) };
        final android.os.Handler mainHandler = new android.os.Handler(android.os.Looper.getMainLooper());
        final AtomicBoolean registered = new AtomicBoolean(false);
        final ComponentCallbacks callbacks = new ComponentCallbacks() {
            @Override
            public void onConfigurationChanged(Configuration newConfig) {
                if (newConfig == null || !registered.get()) return;
                boolean nowDark = (newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                if (nowDark != lastDark[0]) {
                    lastDark[0] = nowDark;
                    mainHandler.post(() -> {
                        try {
                            Activity a = actRef.get();
                            Dialog d = dlgRef.get();
                            if (registered.get() && a != null && d != null
                                    && !a.isFinishing() && !a.isDestroyed() && d.isShowing()) {
                                onNightModeChanged.run();
                            }
                        } catch (Throwable ignored) { }
                    });
                }
            }

            @Override
            public void onLowMemory() { }
        };
        final Runnable ensureRegistered = () -> {
            if (registered.compareAndSet(false, true)) {
                try {
                    appCtx.registerComponentCallbacks(callbacks);
                } catch (Throwable ignored) {
                    registered.set(false);
                }
            }
        };
        final Runnable cleanup = () -> {
            mainHandler.removeCallbacksAndMessages(null);
            if (registered.compareAndSet(true, false)) {
                try {
                    appCtx.unregisterComponentCallbacks(callbacks);
                } catch (Throwable ignored) { }
            }
        };
        final View.OnAttachStateChangeListener attachListener = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {
                ensureRegistered.run();
            }
            @Override public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                cleanup.run();
            }
        };
        decor.addOnAttachStateChangeListener(attachListener);
        if (decor.isAttachedToWindow()) {
            ensureRegistered.run();
        }
        dialog.setOnDismissListener(d -> {
            decor.removeOnAttachStateChangeListener(attachListener);
            cleanup.run();
        });
    }

    /** Creates a clean full-screen futuristic Aurora dialog ready for edge-to-edge rendering. */
    public static Dialog createFullscreenDialog(Activity activity, AuroraTokens.AuroraPalette palette,
            AuroraConfig config) {
        Dialog dialog = new Dialog(activity, android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(palette.bgTop));
            w.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(w, palette, config);
        }
        inheritSecureAndTrack(activity, dialog);
        return dialog;
    }

    /** Creates a centered translucent glass modal dialog replacing unstyled stock AlertDialogs. */
    public static Dialog createGlassModal(Activity activity, AuroraTokens.AuroraPalette palette,
            AuroraConfig config, View content) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        FrameLayout wrapper = new FrameLayout(activity);
        int pad = AuroraMotion.dp(activity, 18);
        wrapper.setPadding(pad, pad, pad, pad);
        wrapper.setBackground(AuroraGraphics.makeGlassCard(activity, palette, true, false, palette.accent));
        AuroraI18n.applyLayoutDirection(wrapper, AuroraI18n.resolveForAurora(activity, false));
        if (content instanceof ScrollView) {
            wrapper.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            ScrollView scroller = new ScrollView(activity);
            scroller.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
            scroller.setFillViewport(false);
            scroller.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            wrapper.addView(scroller, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        dialog.setContentView(wrapper);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int screenW = AuroraMotion.resolveWindowWidthPx(activity);
            if (screenW <= 0) screenW = activity.getResources().getDisplayMetrics().widthPixels;
            int maxW = Math.min(AuroraMotion.dp(activity, 440), Math.round(screenW * 0.92f));
            w.setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyHighRefreshRate(w, config);
        }
        inheritSecureAndTrack(activity, dialog);
        AuroraMotion.animateEntrance(wrapper, 0, palette);
        return dialog;
    }

    /** Action descriptor for modern Aurora Glass Bottom Sheets replacing stock AlertDialogs. */
    public static final class SheetAction {
        public final String title;
        public final String subtitle;
        public final String badge;
        public final boolean selected;
        public final int accentOverride;
        public final Runnable onClick;

        public SheetAction(String title, String subtitle, String badge,
                boolean selected, int accentOverride, Runnable onClick) {
            this.title = title;
            this.subtitle = subtitle;
            this.badge = badge;
            this.selected = selected;
            this.accentOverride = accentOverride;
            this.onClick = onClick;
        }

        public static SheetAction of(String title, Runnable onClick) {
            return new SheetAction(title, null, null, false, 0, onClick);
        }

        public static SheetAction of(String title, String subtitle, Runnable onClick) {
            return new SheetAction(title, subtitle, null, false, 0, onClick);
        }

        public static SheetAction choice(String title, String subtitle, boolean selected, Runnable onClick) {
            return new SheetAction(title, subtitle, null, selected, 0, onClick);
        }
    }

    public interface OnMultiChoiceApply {
        void onApply(boolean[] checked);
    }

    public interface OnTextSubmit {
        void onSubmit(String text);
    }

    /** Creates a futuristic bottom-anchored Aurora v5.0 Spatial Glass Sheet (API 31+ backdrop blur, kinetic spring motion, halo header). */
    public static Dialog createGlassBottomSheet(Activity activity, AuroraTokens.AuroraPalette palette,
            AuroraConfig config, String title, String subtitle, View bodyContent, View footerContent) {
        return createGlassBottomSheet(activity, palette, config, AuroraGraphics.Icon.SPARKLE, palette.accent,
            title, subtitle, bodyContent, footerContent);
    }

    /** Overload allowing a dedicated glowing vector {@link AuroraGraphics.Icon} medallion & accent tint in the sheet header. */
    public static Dialog createGlassBottomSheet(Activity activity, AuroraTokens.AuroraPalette palette,
            AuroraConfig config, AuroraGraphics.Icon headerIcon, int headerTint,
            String title, String subtitle, View bodyContent, View footerContent) {
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final LinearLayout sheet = new LinearLayout(activity);
        sheet.setOrientation(LinearLayout.VERTICAL);
        AuroraI18n.applyLayoutDirection(sheet, AuroraI18n.resolveForAurora(activity, false));

        int tint = headerTint != 0 ? headerTint : palette.accent;
        GradientDrawable sheetBg = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            palette.dark
                ? new int[] { AuroraTokens.blend(palette.bgMid, tint, 0.14f), palette.bgMid, palette.bgBottom }
                : new int[] { AuroraTokens.blend(palette.cardBase, tint, 0.05f), palette.cardBase, palette.cardBase }
        );
        float topR = AuroraMotion.dp(activity, 28);
        sheetBg.setCornerRadii(new float[] { topR, topR, topR, topR, 0f, 0f, 0f, 0f });
        sheetBg.setStroke(Math.max(1, AuroraMotion.dp(activity, 1.1f)),
            AuroraTokens.withAlpha(tint, palette.dark ? 78 : 42));
        sheet.setBackground(sheetBg);

        int hPad = AuroraMotion.dp(activity, 18);
        sheet.setPaddingRelative(hPad, AuroraMotion.dp(activity, 10), hPad, AuroraMotion.dp(activity, 14));

        // Top luminous drag grabber pill
        View grabber = new View(activity);
        GradientDrawable gb = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[] {
                AuroraTokens.withAlpha(tint, palette.dark ? 150 : 95),
                AuroraTokens.withAlpha(palette.accentSecondary, palette.dark ? 150 : 95)
            });
        gb.setCornerRadius(AuroraMotion.dp(activity, 4));
        grabber.setBackground(gb);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
            AuroraMotion.dp(activity, 42), AuroraMotion.dp(activity, 4));
        glp.gravity = Gravity.CENTER_HORIZONTAL;
        glp.bottomMargin = AuroraMotion.dp(activity, 14);
        sheet.addView(grabber, glp);

        // Header row: Glowing 38dp Vector Medallion + Title/Subtitle + Close icon button
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        if (headerIcon != null) {
            AuroraGraphics.IconMedallionView med = new AuroraGraphics.IconMedallionView(activity, headerIcon, tint, palette);
            int mSz = AuroraMotion.dp(activity, 38);
            LinearLayout.LayoutParams mLp = new LinearLayout.LayoutParams(mSz, mSz);
            mLp.setMarginEnd(AuroraMotion.dp(activity, 11));
            header.addView(med, mLp);
        }

        LinearLayout tCol = new LinearLayout(activity);
        tCol.setOrientation(LinearLayout.VERTICAL);

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title != null ? title : "");
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setTextColor(palette.textPrimary);
        tvTitle.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        tvTitle.setLineSpacing(AuroraMotion.dp(activity, 1.5f), 1.0f);
        if (android.os.Build.VERSION.SDK_INT >= 28) tvTitle.setAccessibilityHeading(true);
        tCol.addView(tvTitle);

        if (subtitle != null && !subtitle.trim().isEmpty()) {
            TextView tvSub = new TextView(activity);
            tvSub.setText(subtitle.trim());
            tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            tvSub.setTextColor(palette.textSecondary);
            tvSub.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            tvSub.setPadding(0, AuroraMotion.dp(activity, 3), 0, 0);
            tCol.addView(tvSub);
        }
        LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tcLp.setMarginEnd(AuroraMotion.dp(activity, 10));
        header.addView(tCol, tcLp);

        FrameLayout closeIcon = makeIconButton(activity, palette, AuroraGraphics.Icon.CLOSE,
            palette.textSecondary, AuroraI18n.s(AuroraI18n.resolveForAurora(activity, false), AuroraGlobalStrings.K_CLOSE),
            v -> AuroraMotion.animateBottomSheetDismiss(dialog, sheet, palette));
        int cSz = AuroraMotion.dp(activity, 44);
        header.addView(closeIcon, new LinearLayout.LayoutParams(cSz, cSz));
        sheet.addView(header);

        // Luminous gradient accent divider
        View div = new View(activity);
        GradientDrawable divBg = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[] {
                AuroraTokens.withAlpha(tint, palette.dark ? 115 : 70),
                AuroraTokens.withAlpha(palette.accentSecondary, palette.dark ? 75 : 42),
                AuroraTokens.withAlpha(tint, 0)
            });
        div.setBackground(divBg);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(2, AuroraMotion.dp(activity, 1.2f)));
        divLp.topMargin = AuroraMotion.dp(activity, 12);
        divLp.bottomMargin = AuroraMotion.dp(activity, 12);
        sheet.addView(div, divLp);

        // Scrollable content area with soft fading edges
        int screenH = activity.getResources().getDisplayMetrics().heightPixels;
        ScrollView scroller = new ScrollView(activity);
        scroller.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroller.setVerticalScrollBarEnabled(false);
        scroller.setVerticalFadingEdgeEnabled(true);
        scroller.setFadingEdgeLength(AuroraMotion.dp(activity, 16));
        if (bodyContent != null && bodyContent.getParent() instanceof ViewGroup) {
            ((ViewGroup) bodyContent.getParent()).removeView(bodyContent);
        }
        scroller.addView(bodyContent, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        sheet.addView(scroller, scLp);

        if (footerContent != null) {
            if (footerContent.getParent() instanceof ViewGroup) {
                ((ViewGroup) footerContent.getParent()).removeView(footerContent);
            }
            View footDiv = new View(activity);
            footDiv.setBackgroundColor(palette.divider);
            LinearLayout.LayoutParams fdLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, AuroraMotion.dp(activity, 1f)));
            fdLp.topMargin = AuroraMotion.dp(activity, 8);
            fdLp.bottomMargin = AuroraMotion.dp(activity, 10);
            sheet.addView(footDiv, fdLp);
            sheet.addView(footerContent, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        // Constrain max sheet height to 86% of screen height so it never collides with status bar
        FrameLayout outer = new FrameLayout(activity) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int maxH = Math.round(screenH * 0.86f);
                int hSpec = MeasureSpec.getMode(heightMeasureSpec) == MeasureSpec.UNSPECIFIED
                    ? MeasureSpec.makeMeasureSpec(maxH, MeasureSpec.AT_MOST)
                    : MeasureSpec.makeMeasureSpec(Math.min(MeasureSpec.getSize(heightMeasureSpec), maxH), MeasureSpec.AT_MOST);
                super.onMeasure(widthMeasureSpec, hSpec);
            }
        };
        outer.addView(sheet, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dialog.setContentView(outer);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setDimAmount(palette.dark ? 0.62f : 0.42f);
            w.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            int screenW = AuroraMotion.resolveWindowWidthPx(activity);
            if (screenW <= 0) screenW = activity.getResources().getDisplayMetrics().widthPixels;
            int maxW = Math.min(AuroraMotion.dp(activity, 540), screenW);
            w.setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyHighRefreshRate(w, config);
            AuroraMotion.applyWindowBlurIfSupported(w, palette, AuroraMotion.dp(activity, 24));
        }
        inheritSecureAndTrack(activity, dialog);
        sheet.post(() -> AuroraMotion.animateBottomSheetEnter(sheet, palette));
        return dialog;
    }

    /** Splits single-line "Title (Subtitle)" or "Title — Subtitle" labels into clean 2-tier typography when subtitle is unset. */
    private static String[] splitTitleSubtitle(String rawTitle, String explicitSub) {
        String t = rawTitle != null ? rawTitle.trim() : "";
        if (explicitSub != null && !explicitSub.trim().isEmpty()) {
            return new String[] { t, explicitSub.trim() };
        }
        int nl = t.indexOf('\n');
        if (nl > 0) {
            return new String[] { t.substring(0, nl).trim(), t.substring(nl + 1).trim() };
        }
        int emDash = t.indexOf(" \u2014 ");
        if (emDash > 0 && emDash + 3 < t.length()) {
            return new String[] { t.substring(0, emDash).trim(), t.substring(emDash + 3).trim() };
        }
        if (t.endsWith(")")) {
            int open = t.lastIndexOf(" (");
            if (open > 2) {
                String inside = t.substring(open + 2, t.length() - 1).trim();
                if (inside.length() >= 10) {
                    return new String[] { t.substring(0, open).trim(), inside };
                }
            }
        }
        return new String[] { t, null };
    }

    /** Shows a futuristic Spatial Glass Action / Single-Choice Sheet (auto-splits subtitles, removes chevron on radio choices, staggers cards). */
    public static Dialog showGlassActionSheet(Activity activity, AuroraTokens.BrandSpec brand,
            String title, String subtitle, List<SheetAction> actions,
            String secondaryLabel, Runnable onSecondary) {
        AuroraConfig cfg = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        String uiLang = AuroraI18n.resolveForAurora(activity, false);

        boolean isRadioMode = false;
        if (actions != null) {
            for (SheetAction a : actions) {
                if (a != null && a.selected) {
                    isRadioMode = true;
                    break;
                }
            }
        }

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 4));

        final Dialog[] dlgRef = new Dialog[1];
        int gap = AuroraMotion.dp(activity, 8);
        if (actions != null) {
            for (int i = 0; i < actions.size(); i++) {
                final SheetAction item = actions.get(i);
                if (item == null) continue;
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(AuroraMotion.dp(activity, 56));
                int rpH = AuroraMotion.dp(activity, 14);
                int rpV = AuroraMotion.dp(activity, 12);
                row.setPaddingRelative(rpH, rpV, rpH, rpV);
                int accent = item.accentOverride != 0 ? item.accentOverride : p.accent;
                if (item.selected) {
                    GradientDrawable selBg = new GradientDrawable();
                    selBg.setColor(AuroraTokens.withAlpha(accent, p.dark ? 44 : 20));
                    selBg.setCornerRadius(AuroraMotion.dp(activity, 18));
                    selBg.setStroke(Math.max(2, AuroraMotion.dp(activity, 1.7f)), accent);
                    row.setBackground(selBg);
                } else {
                    row.setBackground(AuroraGraphics.makeRoundedSurface(activity, p, 18f, true, true, item.accentOverride));
                }
                row.setClickable(true);
                row.setFocusable(true);
                setButtonRole(row);

                // Leading indicator: glowing check circle for selected, sleek radio ring for choices, luminous dot for actions
                TextView lead = new TextView(activity);
                int lSz = AuroraMotion.dp(activity, isRadioMode ? 24 : 22);
                lead.setGravity(Gravity.CENTER);
                lead.setIncludeFontPadding(false);
                if (item.selected) {
                    lead.setText("\u2713");
                    lead.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
                    lead.setTypeface(Typeface.DEFAULT_BOLD);
                    lead.setTextColor(AuroraTokens.pickOnAccent(accent));
                    GradientDrawable ckBg = new GradientDrawable();
                    ckBg.setShape(GradientDrawable.OVAL);
                    ckBg.setColor(accent);
                    lead.setBackground(ckBg);
                } else if (isRadioMode) {
                    lead.setText("");
                    GradientDrawable ringBg = new GradientDrawable();
                    ringBg.setShape(GradientDrawable.OVAL);
                    ringBg.setColor(Color.TRANSPARENT);
                    ringBg.setStroke(Math.max(2, AuroraMotion.dp(activity, 1.6f)),
                        AuroraTokens.withAlpha(p.textSecondary, p.dark ? 130 : 105));
                    lead.setBackground(ringBg);
                } else {
                    lead.setText("\u25cf");
                    lead.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
                    lead.setTextColor(AuroraTokens.ensureReadableInk(accent, p.cardElevated, 4.5));
                    GradientDrawable dotBg = new GradientDrawable();
                    dotBg.setShape(GradientDrawable.OVAL);
                    dotBg.setColor(AuroraTokens.withAlpha(accent, p.dark ? 42 : 24));
                    lead.setBackground(dotBg);
                }
                LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(lSz, lSz);
                lLp.setMarginEnd(AuroraMotion.dp(activity, 11));
                row.addView(lead, lLp);

                String[] split = splitTitleSubtitle(item.title, item.subtitle);
                LinearLayout textCol = new LinearLayout(activity);
                textCol.setOrientation(LinearLayout.VERTICAL);

                TextView tv = new TextView(activity);
                tv.setText(split[0]);
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.2f);
                tv.setTypeface(Typeface.DEFAULT_BOLD);
                tv.setTextColor(item.selected ? p.accentInk : p.textPrimary);
                tv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                tv.setLineSpacing(AuroraMotion.dp(activity, 1.5f), 1.0f);
                textCol.addView(tv);

                if (split[1] != null && !split[1].isEmpty()) {
                    TextView sv = new TextView(activity);
                    sv.setText(split[1]);
                    sv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                    sv.setTextColor(p.textSecondary);
                    sv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                    sv.setLineSpacing(AuroraMotion.dp(activity, 1.5f), 1.02f);
                    sv.setPadding(0, AuroraMotion.dp(activity, 2.5f), 0, 0);
                    textCol.addView(sv);
                }
                LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (!isRadioMode || item.selected || (item.badge != null && !item.badge.isEmpty())) {
                    tLp.setMarginEnd(AuroraMotion.dp(activity, 8));
                }
                row.addView(textCol, tLp);

                String effectiveBadge = (item.badge != null && !item.badge.isEmpty())
                    ? item.badge
                    : (isRadioMode && item.selected ? AuroraI18n.labelInUsePill(uiLang) : null);
                if (effectiveBadge != null && !effectiveBadge.isEmpty()) {
                    TextView b = makeMicroPill(activity, p, effectiveBadge, accent, item.selected);
                    LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    if (!isRadioMode) bLp.setMarginEnd(AuroraMotion.dp(activity, 6));
                    row.addView(b, bLp);
                }

                // Only show navigation chevron on action menus, NEVER on single-choice radio selectors.
                if (!isRadioMode) {
                    AuroraGraphics.IconMedallionView chev = new AuroraGraphics.IconMedallionView(
                        activity, AuroraGraphics.Icon.CHEVRON, p.textSecondary, p);
                    int cSz = AuroraMotion.dp(activity, 24);
                    row.addView(chev, new LinearLayout.LayoutParams(cSz, cSz));
                }

                AuroraMotion.attachSpringPress(row, p);
                row.setOnClickListener(v -> {
                    AuroraMotion.hapticTick(v, p);
                    if (dlgRef[0] != null) dlgRef[0].dismiss();
                    if (item.onClick != null) item.onClick.run();
                });

                LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i < actions.size() - 1) rLp.bottomMargin = gap;
                list.addView(row, rLp);
            }
        }

        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        if (secondaryLabel != null && !secondaryLabel.isEmpty() && onSecondary != null) {
            TextView secBtn = makeButton(activity, p, secondaryLabel, 1, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                onSecondary.run();
            });
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            sLp.setMarginEnd(AuroraMotion.dp(activity, 8));
            footer.addView(secBtn, sLp);
        }
        TextView closeBtn = makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 0, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            });
        footer.addView(closeBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Dialog dlg = createGlassBottomSheet(activity, p, cfg,
            isRadioMode ? AuroraGraphics.Icon.SLIDERS : AuroraGraphics.Icon.LAYERS, p.accent,
            title, subtitle, list, footer);
        dlgRef[0] = dlg;
        dlg.show();
        list.post(() -> AuroraMotion.animateStaggeredChildren(list, p, 8));
        return dlg;
    }

    /** Shows a futuristic Spatial Glass Multi-Choice Sheet with live selected counter & AuroraSwitch toggles. */
    public static Dialog showGlassMultiChoiceSheet(Activity activity, AuroraTokens.BrandSpec brand,
            String title, String subtitle, String[] labels, String[] subtitles,
            boolean[] initialChecked, String applyLabel, OnMultiChoiceApply onApply) {
        AuroraConfig cfg = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        String uiLang = AuroraI18n.resolveForAurora(activity, false);

        final int n = labels != null ? labels.length : 0;
        final boolean[] state = new boolean[n];
        int initialSelected = 0;
        if (initialChecked != null) {
            System.arraycopy(initialChecked, 0, state, 0, Math.min(n, initialChecked.length));
            for (boolean b : state) if (b) initialSelected++;
        }

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0, AuroraMotion.dp(activity, 2), 0, AuroraMotion.dp(activity, 4));
        int gap = AuroraMotion.dp(activity, 8);

        final TextView countBadge = makeMicroPill(activity, p,
            AuroraI18n.labelSelectedCount(uiLang, initialSelected, n), p.accent, false);
        LinearLayout.LayoutParams cbLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cbLp.bottomMargin = AuroraMotion.dp(activity, 10);
        list.addView(countBadge, cbLp);

        for (int i = 0; i < n; i++) {
            final int idx = i;
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            int cPad = AuroraMotion.dp(activity, 13);
            card.setPaddingRelative(cPad, AuroraMotion.dp(activity, 2), cPad, AuroraMotion.dp(activity, 2));
            card.setBackground(AuroraGraphics.makeRoundedSurface(activity, p, 16f, true, false, 0));
            String sub = (subtitles != null && idx < subtitles.length) ? subtitles[idx] : null;
            card.addView(makeSwitchRow(activity, p, labels[idx], sub, state[idx],
                (sw, checked) -> {
                    state[idx] = checked;
                    int selNow = 0;
                    for (boolean b : state) if (b) selNow++;
                    countBadge.setText(AuroraI18n.labelSelectedCount(uiLang, selNow, n));
                }));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i < n - 1) lp.bottomMargin = gap;
            list.addView(card, lp);
        }

        final Dialog[] dlgRef = new Dialog[1];
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancelBtn = makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CANCEL), 1, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            });
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cLp.setMarginEnd(AuroraMotion.dp(activity, 8));
        footer.addView(cancelBtn, cLp);

        TextView applyBtn = makeButton(activity, p,
            (applyLabel != null && !applyLabel.isEmpty()) ? applyLabel : AuroraI18n.s(uiLang, AuroraGlobalStrings.K_APPLY),
            0, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                if (onApply != null) onApply.onApply(state);
            });
        footer.addView(applyBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Dialog dlg = createGlassBottomSheet(activity, p, cfg, AuroraGraphics.Icon.CHECK, p.accent,
            title, subtitle, list, footer);
        dlgRef[0] = dlg;
        dlg.show();
        list.post(() -> AuroraMotion.animateStaggeredChildren(list, p, 9));
        return dlg;
    }

    /** Extracts a 0..100 score from a headline like "Điểm Sức Khỏe Sao Lưu: 85/100" without regex allocations. */
    private static int parseScoreOutOf100(String line) {
        if (line == null) return -1;
        int slash = line.indexOf("/100");
        if (slash <= 0) return -1;
        int start = slash - 1;
        while (start >= 0 && Character.isDigit(line.charAt(start))) start--;
        start++;
        if (start >= slash) return -1;
        try {
            int v = Integer.parseInt(line.substring(start, slash));
            return (v >= 0 && v <= 100) ? v : -1;
        } catch (Throwable ignored) {
            return -1;
        }
    }

    /**
     * Shows a futuristic Spatial Glass Message / Structured Diagnostics Sheet:
     * automatically upgrades structured {@code • Label: Value} & {@code XX/100} score reports into an
     * animated Hero Ring Gauge + color-coded frosted KPI rows while keeping raw logs selectable.
     */
    public static Dialog showGlassMessageModal(Activity activity, AuroraTokens.BrandSpec brand,
            String title, String subtitle, String message, boolean monospace,
            String primaryLabel, Runnable onPrimary,
            String secondaryLabel, Runnable onSecondary,
            String neutralLabel, Runnable onNeutral) {
        AuroraConfig cfg = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        String uiLang = AuroraI18n.resolveForAurora(activity, false);

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);

        String safeMsg = message != null ? message : "";
        String[] lines = safeMsg.split("\n");
        int bulletKvCount = 0;
        int detectedScore = -1;
        int scoreLineIdx = -1;
        if (!monospace) {
            for (int i = 0; i < lines.length; i++) {
                String t = lines[i].trim();
                if (i <= 2 && detectedScore < 0) {
                    int sc = parseScoreOutOf100(t);
                    if (sc >= 0) {
                        detectedScore = sc;
                        scoreLineIdx = i;
                    }
                }
                if ((t.startsWith("\u2022 ") || t.startsWith("- ") || t.startsWith("\u2013 ")) && t.indexOf(':') > 2) {
                    bulletKvCount++;
                }
            }
        }

        if (!monospace && bulletKvCount >= 3) {
            // Render futuristic Structured KPI Telemetry UI!
            if (detectedScore >= 0) {
                LinearLayout scoreBanner = new LinearLayout(activity);
                scoreBanner.setOrientation(LinearLayout.HORIZONTAL);
                scoreBanner.setGravity(Gravity.CENTER_VERTICAL);
                int sp = AuroraMotion.dp(activity, 14);
                scoreBanner.setPaddingRelative(sp, sp, sp, sp);
                int scTint = detectedScore >= 80 ? p.success : (detectedScore >= 55 ? p.warning : p.danger);
                scoreBanner.setBackground(AuroraGraphics.makeRoundedSurface(activity, p, 18f, true, false, scTint));

                AuroraRingGauge gauge = new AuroraRingGauge(activity, p, detectedScore / 100f, detectedScore + "%");
                int gSz = AuroraMotion.dp(activity, 56);
                LinearLayout.LayoutParams gLp = new LinearLayout.LayoutParams(gSz, gSz);
                gLp.setMarginEnd(AuroraMotion.dp(activity, 14));
                scoreBanner.addView(gauge, gLp);

                LinearLayout scCol = new LinearLayout(activity);
                scCol.setOrientation(LinearLayout.VERTICAL);
                TextView scTitle = new TextView(activity);
                scTitle.setText(detectedScore + " / 100");
                scTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
                scTitle.setTypeface(Typeface.DEFAULT_BOLD);
                scTitle.setTextColor(AuroraTokens.ensureReadableInk(scTint, p.cardElevated, 4.6));
                scTitle.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                scCol.addView(scTitle);

                String rawScoreLabel = lines[scoreLineIdx].trim();
                int colon = rawScoreLabel.indexOf(':');
                TextView scSub = new TextView(activity);
                scSub.setText(colon > 0 ? rawScoreLabel.substring(0, colon).trim() : rawScoreLabel);
                scSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                scSub.setTextColor(p.textSecondary);
                scSub.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                scCol.addView(scSub);
                scoreBanner.addView(scCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                LinearLayout.LayoutParams sbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                sbLp.bottomMargin = AuroraMotion.dp(activity, 10);
                body.addView(scoreBanner, sbLp);
            }

            int rowGap = AuroraMotion.dp(activity, 7);
            for (int i = 0; i < lines.length; i++) {
                if (i == scoreLineIdx) continue;
                String t = lines[i].trim();
                if (t.isEmpty()) continue;

                boolean isBullet = t.startsWith("\u2022 ") || t.startsWith("- ") || t.startsWith("\u2013 ");
                String clean = isBullet ? t.substring(2).trim() : t;
                int colon = clean.indexOf(':');
                if (isBullet && colon > 0 && colon + 1 < clean.length()) {
                    String k = clean.substring(0, colon).trim();
                    String val = clean.substring(colon + 1).trim();
                    boolean isOk = val.contains("\u2713") || val.toUpperCase(java.util.Locale.ROOT).startsWith("ON");
                    boolean isWarn = val.contains("\u26a0") || val.toUpperCase(java.util.Locale.ROOT).contains("RESTRICTED")
                        || val.toUpperCase(java.util.Locale.ROOT).contains("B\u1eca GI\u1edaI H\u1ea0N");
                    int accent = isWarn ? p.warning : (isOk ? p.success : p.accent);

                    LinearLayout kpi = new LinearLayout(activity);
                    kpi.setOrientation(LinearLayout.VERTICAL);
                    int kpH = AuroraMotion.dp(activity, 13);
                    int kpV = AuroraMotion.dp(activity, 10);
                    kpi.setPaddingRelative(kpH, kpV, kpH, kpV);
                    kpi.setBackground(AuroraGraphics.makeRoundedSurface(activity, p, 15f, true, false,
                        isWarn ? p.warning : 0));

                    LinearLayout topLine = new LinearLayout(activity);
                    topLine.setOrientation(LinearLayout.HORIZONTAL);
                    topLine.setGravity(Gravity.CENTER_VERTICAL);

                    TextView kTv = new TextView(activity);
                    kTv.setText(k);
                    kTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                    kTv.setTypeface(Typeface.DEFAULT_BOLD);
                    kTv.setTextColor(p.textSecondary);
                    kTv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                    LinearLayout.LayoutParams kLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                    kLp.setMarginEnd(AuroraMotion.dp(activity, 8));
                    topLine.addView(kTv, kLp);

                    if (isOk || isWarn) {
                        TextView stPill = makeMicroPill(activity, p, isWarn ? "\u26a0" : "\u2713", accent, false);
                        topLine.addView(stPill);
                    }
                    kpi.addView(topLine);

                    TextView vTv = new TextView(activity);
                    vTv.setText(val.replace("\u2713 ", "").replace("\u26a0\ufe0f ", "").replace("\u26a0 ", ""));
                    vTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.2f);
                    vTv.setTypeface(Typeface.DEFAULT_BOLD);
                    vTv.setTextColor(isWarn
                        ? AuroraTokens.ensureReadableInk(p.warning, p.cardElevated, 4.6)
                        : (isOk ? AuroraTokens.ensureReadableInk(p.success, p.cardElevated, 4.6) : p.textPrimary));
                    vTv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                    vTv.setLineSpacing(AuroraMotion.dp(activity, 1.5f), 1.03f);
                    vTv.setPadding(0, AuroraMotion.dp(activity, 3), 0, 0);
                    kpi.addView(vTv);

                    LinearLayout.LayoutParams kpiLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    kpiLp.bottomMargin = rowGap;
                    body.addView(kpi, kpiLp);
                } else {
                    boolean isWarnLine = t.contains("\u26a0");
                    TextView note = new TextView(activity);
                    note.setText(t);
                    note.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                    note.setTypeface(Typeface.DEFAULT_BOLD);
                    note.setTextColor(isWarnLine
                        ? AuroraTokens.ensureReadableInk(p.warning, p.cardBase, 4.6) : p.textPrimary);
                    note.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                    int nPad = AuroraMotion.dp(activity, 12);
                    note.setPaddingRelative(nPad, AuroraMotion.dp(activity, 9), nPad, AuroraMotion.dp(activity, 9));
                    if (isWarnLine) {
                        GradientDrawable wBg = new GradientDrawable();
                        wBg.setColor(AuroraTokens.withAlpha(p.warning, p.dark ? 40 : 24));
                        wBg.setCornerRadius(AuroraMotion.dp(activity, 14));
                        wBg.setStroke(Math.max(1, AuroraMotion.dp(activity, 1f)), AuroraTokens.withAlpha(p.warning, 130));
                        note.setBackground(wBg);
                    }
                    LinearLayout.LayoutParams nLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    nLp.bottomMargin = rowGap;
                    body.addView(note, nLp);
                }
            }
        } else {
            LinearLayout panel = new LinearLayout(activity);
            panel.setOrientation(LinearLayout.VERTICAL);
            int pad = AuroraMotion.dp(activity, 14);
            panel.setPaddingRelative(pad, pad, pad, pad);
            GradientDrawable panelBg = new GradientDrawable();
            panelBg.setColor(p.dark
                ? AuroraTokens.withAlpha(0xFF000000, 72)
                : AuroraTokens.blend(p.cardElevated, p.accent, 0.04f));
            panelBg.setCornerRadius(AuroraMotion.dp(activity, 16));
            panelBg.setStroke(Math.max(1, AuroraMotion.dp(activity, 1f)), p.cardBorder);
            panel.setBackground(panelBg);

            TextView tv = new TextView(activity);
            tv.setText(safeMsg);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, monospace ? 11.8f : 13.2f);
            if (monospace) tv.setTypeface(Typeface.MONOSPACE);
            tv.setTextColor(p.textPrimary);
            tv.setTextIsSelectable(true);
            tv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            tv.setLineSpacing(AuroraMotion.dp(activity, 3.5f), 1.05f);
            panel.addView(tv);
            body.addView(panel);
        }

        final Dialog[] dlgRef = new Dialog[1];
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        int gap = AuroraMotion.dp(activity, 8);

        boolean hasSecondary = secondaryLabel != null && !secondaryLabel.isEmpty();
        boolean hasNeutral = neutralLabel != null && !neutralLabel.isEmpty() && onNeutral != null;
        boolean hasPrimary = primaryLabel != null && !primaryLabel.isEmpty();

        if (hasNeutral) {
            TextView nBtn = makeButton(activity, p, neutralLabel, 1, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                onNeutral.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
            lp.setMarginEnd(gap);
            footer.addView(nBtn, lp);
        }
        if (hasSecondary) {
            TextView sBtn = makeButton(activity, p, secondaryLabel, 1, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                if (onSecondary != null) onSecondary.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (hasPrimary) lp.setMarginEnd(gap);
            footer.addView(sBtn, lp);
        }
        String pText = hasPrimary ? primaryLabel : AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE);
        TextView pBtn = makeButton(activity, p, pText, 0, v -> {
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            if (onPrimary != null) onPrimary.run();
        });
        footer.addView(pBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        AuroraGraphics.Icon hdrIcon = detectedScore >= 0 ? AuroraGraphics.Icon.SHIELD : AuroraGraphics.Icon.INFO;
        Dialog dlg = createGlassBottomSheet(activity, p, cfg, hdrIcon, p.accent, title, subtitle, body, footer);
        dlgRef[0] = dlg;
        dlg.show();
        if (!monospace && bulletKvCount >= 3) {
            body.post(() -> AuroraMotion.animateStaggeredChildren(body, p, 8));
        }
        return dlg;
    }

    /** Compact, WCAG-verified micro-pill badge for feature states (ON / OFF / Restart / Instant / Active). */
    public static TextView makeMicroPill(Context ctx, AuroraTokens.AuroraPalette p,
            String label, int tint, boolean filled) {
        TextView pill = new TextView(ctx);
        pill.setText(label);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.2f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setIncludeFontPadding(AuroraTextSafety.needsTallDiacriticPadding(label));
        pill.setMaxLines(1);
        pill.setEllipsize(TextUtils.TruncateAt.END);
        pill.setPadding(AuroraMotion.dp(ctx, 8), AuroraMotion.dp(ctx, 3.5f),
            AuroraMotion.dp(ctx, 8), AuroraMotion.dp(ctx, 3.5f));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(AuroraMotion.dp(ctx, 9));
        if (filled) {
            bg.setColor(tint);
            pill.setTextColor(AuroraTokens.pickOnAccent(tint));
        } else {
            int composite = AuroraTokens.blend(p.cardBase, tint, p.dark ? 0.18f : 0.10f);
            bg.setColor(AuroraTokens.withAlpha(tint, p.dark ? 42 : 24));
            bg.setStroke(Math.max(1, AuroraMotion.dp(ctx, 0.9f)),
                AuroraTokens.withAlpha(tint, p.dark ? 110 : 75));
            pill.setTextColor(AuroraTokens.ensureReadableInk(tint, composite, 4.6));
        }
        pill.setBackground(bg);
        return pill;
    }

    /**
     * Reusable dual-state behavioral explanation card showing both "When ON" and "When OFF"
     * side-by-side vertically with live active-state glow, full RTL alignment, and 222+ language badges.
     */
    public static LinearLayout makeBehaviorDualBlock(Context ctx, AuroraTokens.AuroraPalette p,
            String uiLang, boolean isOn, String whenOnText, String whenOffText) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        AuroraI18n.applyLayoutDirection(box, uiLang);

        LinearLayout onCard = buildSingleBehaviorTile(ctx, p, uiLang,
            AuroraI18n.labelWhenOn(uiLang), whenOnText, p.success, isOn);
        onCard.setTag("aurora-beh-on");
        LinearLayout.LayoutParams onLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        onLp.bottomMargin = AuroraMotion.dp(ctx, 6);
        box.addView(onCard, onLp);

        LinearLayout offCard = buildSingleBehaviorTile(ctx, p, uiLang,
            AuroraI18n.labelWhenOff(uiLang), whenOffText, p.textSecondary, !isOn);
        offCard.setTag("aurora-beh-off");
        box.addView(offCard, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return box;
    }

    /** Updates active-state highlight inside a {@link #makeBehaviorDualBlock} container live when toggled. */
    public static void updateBehaviorDualBlockState(View dualBlock, AuroraTokens.AuroraPalette p,
            String uiLang, boolean isOn) {
        if (dualBlock == null || p == null) return;
        View onCard = dualBlock.findViewWithTag("aurora-beh-on");
        View offCard = dualBlock.findViewWithTag("aurora-beh-off");
        styleBehaviorTileState(onCard, p, p.success, isOn);
        styleBehaviorTileState(offCard, p, p.textSecondary, !isOn);
    }

    private static LinearLayout buildSingleBehaviorTile(Context ctx, AuroraTokens.AuroraPalette p,
            String uiLang, String badgeLabel, String bodyText, int tint, boolean active) {
        LinearLayout tile = new LinearLayout(ctx);
        tile.setOrientation(LinearLayout.VERTICAL);
        int hPad = AuroraMotion.dp(ctx, 11);
        int vPad = AuroraMotion.dp(ctx, 9);
        tile.setPaddingRelative(hPad, vPad, hPad, vPad);

        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView pill = makeMicroPill(ctx, p, badgeLabel, tint, active);
        top.addView(pill);

        View sp = new View(ctx);
        top.addView(sp, new LinearLayout.LayoutParams(0, 1, 1f));

        TextView activeTag = makeMicroPill(ctx, p, AuroraI18n.labelInUsePill(uiLang), tint, false);
        activeTag.setTag("aurora-beh-active-tag");
        activeTag.setVisibility(active ? View.VISIBLE : View.GONE);
        top.addView(activeTag);
        tile.addView(top);

        TextView desc = new TextView(ctx);
        desc.setText(bodyText != null ? bodyText : "");
        desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        desc.setTextColor(p.textPrimary);
        desc.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        desc.setLineSpacing(AuroraMotion.dp(ctx, 2f), 1.04f);
        desc.setPadding(0, AuroraMotion.dp(ctx, 6), 0, 0);
        tile.addView(desc);

        styleBehaviorTileState(tile, p, tint, active);
        return tile;
    }

    private static void styleBehaviorTileState(View tile, AuroraTokens.AuroraPalette p, int tint, boolean active) {
        if (tile == null) return;
        Context ctx = tile.getContext();
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(AuroraMotion.dp(ctx, 14));
        if (active) {
            bg.setColor(AuroraTokens.withAlpha(tint, p.dark ? 34 : 18));
            bg.setStroke(Math.max(2, AuroraMotion.dp(ctx, 1.4f)), AuroraTokens.withAlpha(tint, p.dark ? 185 : 150));
            tile.setAlpha(1f);
        } else {
            bg.setColor(p.dark ? AuroraTokens.withAlpha(0xFFFFFFFF, 10) : AuroraTokens.withAlpha(0xFF0F172A, 9));
            bg.setStroke(Math.max(1, AuroraMotion.dp(ctx, 0.9f)), p.cardBorder);
            tile.setAlpha(0.80f);
        }
        tile.setBackground(bg);
        View tag = tile.findViewWithTag("aurora-beh-active-tag");
        if (tag != null) tag.setVisibility(active ? View.VISIBLE : View.GONE);
    }

    /**
     * Opens a futuristic Glass Bottom-Sheet explaining a setting's exact behavior when turned ON vs OFF,
     * with an optional live 1-tap toggle CTA right inside the footer.
     */
    public static Dialog showFeatureBehaviorModal(Activity activity, AuroraTokens.BrandSpec brand,
            String featureTitle, boolean isOn, boolean liveToggle,
            String whenOnText, String whenOffText, Runnable onToggleRequested) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        AuroraConfig cfg = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        String uiLang = AuroraI18n.resolveForAurora(activity, false);

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);

        LinearLayout badgeRow = new LinearLayout(activity);
        badgeRow.setOrientation(LinearLayout.HORIZONTAL);
        badgeRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView statePill = makeMicroPill(activity, p,
            isOn ? AuroraI18n.labelStateOn(uiLang) : AuroraI18n.labelStateOff(uiLang),
            isOn ? p.success : p.textSecondary, isOn);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sLp.setMarginEnd(AuroraMotion.dp(activity, 6));
        badgeRow.addView(statePill, sLp);

        TextView effPill = makeMicroPill(activity, p,
            liveToggle ? AuroraI18n.labelInstantPill(uiLang) : AuroraI18n.labelRestartPill(uiLang),
            liveToggle ? p.info : p.warning, false);
        badgeRow.addView(effPill);
        LinearLayout.LayoutParams brLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        brLp.bottomMargin = AuroraMotion.dp(activity, 10);
        body.addView(badgeRow, brLp);

        LinearLayout dual = makeBehaviorDualBlock(activity, p, uiLang, isOn, whenOnText, whenOffText);
        body.addView(dual);

        final Dialog[] dlgRef = new Dialog[1];
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        if (onToggleRequested != null) {
            String toggleCta = isOn ? AuroraI18n.labelStateOff(uiLang) : AuroraI18n.labelStateOn(uiLang);
            TextView tBtn = makeButton(activity, p, toggleCta, 1, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                onToggleRequested.run();
            });
            LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tLp.setMarginEnd(AuroraMotion.dp(activity, 8));
            footer.addView(tBtn, tLp);
        }
        TextView closeBtn = makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE), 0, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            });
        footer.addView(closeBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        String sub = AuroraI18n.labelWhenOn(uiLang) + " \u2022 " + AuroraI18n.labelWhenOff(uiLang);
        Dialog dlg = createGlassBottomSheet(activity, p, cfg, AuroraGraphics.Icon.INFO,
            isOn ? p.success : p.accent, featureTitle, sub, body, footer);
        dlgRef[0] = dlg;
        dlg.show();
        body.post(() -> AuroraMotion.animateStaggeredChildren(body, p, 4));
        return dlg;
    }

    /** Shows a modern glass Input Bottom Sheet replacing stock AlertDialog.setView(EditText). */
    public static Dialog showGlassInputModal(Activity activity, AuroraTokens.BrandSpec brand,
            String title, String subtitle, String hint, String initialValue,
            int inputType, int maxLength, String confirmLabel, OnTextSubmit onConfirm) {
        AuroraConfig cfg = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        String uiLang = AuroraI18n.resolveForAurora(activity, false);

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);

        final EditText input = new EditText(activity);
        if (hint != null) input.setHint(hint);
        if (initialValue != null) input.setText(initialValue);
        if (inputType != 0) input.setInputType(inputType);
        if (maxLength > 0) input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(maxLength) });
        input.setTextColor(p.textPrimary);
        input.setHintTextColor(p.textMuted);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
        input.setMinHeight(AuroraMotion.dp(activity, 50));
        input.setPaddingRelative(AuroraMotion.dp(activity, 14), AuroraMotion.dp(activity, 12),
            AuroraMotion.dp(activity, 14), AuroraMotion.dp(activity, 12));
        GradientDrawable inBg = new GradientDrawable();
        inBg.setColor(p.dark ? AuroraTokens.withAlpha(0xFF000000, 72) : p.cardElevated);
        inBg.setCornerRadius(AuroraMotion.dp(activity, 14));
        inBg.setStroke(Math.max(1, AuroraMotion.dp(activity, 1.2f)), AuroraTokens.withAlpha(p.accent, 110));
        input.setBackground(inBg);
        body.addView(input, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final Dialog[] dlgRef = new Dialog[1];
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        TextView cancelBtn = makeButton(activity, p,
            AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CANCEL), 1, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            });
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        cLp.setMarginEnd(AuroraMotion.dp(activity, 8));
        footer.addView(cancelBtn, cLp);

        TextView okBtn = makeButton(activity, p,
            (confirmLabel != null && !confirmLabel.isEmpty()) ? confirmLabel : AuroraI18n.s(uiLang, AuroraGlobalStrings.K_APPLY),
            0, v -> {
                String text = input.getText() != null ? input.getText().toString() : "";
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                if (onConfirm != null) onConfirm.onSubmit(text);
            });
        footer.addView(okBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Dialog dlg = createGlassBottomSheet(activity, p, cfg, title, subtitle, body, footer);
        dlgRef[0] = dlg;
        dlg.show();
        return dlg;
    }

    public static TextView makeSectionHeading(Context ctx, AuroraTokens.AuroraPalette p, String text) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setAllCaps(true);
        tv.setLetterSpacing(0.08f);
        tv.setTextColor(p.accentInk);
        tv.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            tv.setAccessibilityHeading(true);
        }
        tv.setPadding(AuroraMotion.dp(ctx, 4), AuroraMotion.dp(ctx, 14),
            AuroraMotion.dp(ctx, 4), AuroraMotion.dp(ctx, 6));
        return tv;
    }

    /**
     * Attaches a long-press listener to any settings row so users can copy the exact feature/patch
     * name for quick support or issue reporting (inspired by SysAdminDoc/HushFacebook@02864a2c, GPL-3.0).
     */
    public static void attachCopyFeatureNameOnLongPress(View row, String featureName,
            AuroraTokens.AuroraPalette palette, String lang) {
        if (row == null || featureName == null || featureName.trim().isEmpty()) return;
        final String clean = featureName.trim();
        row.setLongClickable(true);
        row.setOnLongClickListener(v -> {
            try {
                android.content.ClipboardManager cm = (android.content.ClipboardManager)
                    v.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(android.content.ClipData.newPlainText("X0R Feature", clean));
                    AuroraMotion.hapticTick(v, palette);
                    if (android.os.Build.VERSION.SDK_INT < 33) {
                        String eff = AuroraI18n.resolveEffective(lang);
                        String msg = AuroraI18n.sf(eff, AuroraGlobalStrings.K_COPIED_FEATURE, clean);
                        android.widget.Toast.makeText(v.getContext(), msg, android.widget.Toast.LENGTH_SHORT).show();
                    }
                    return true;
                }
            } catch (Throwable ignored) { }
            return false;
        });
    }
}
