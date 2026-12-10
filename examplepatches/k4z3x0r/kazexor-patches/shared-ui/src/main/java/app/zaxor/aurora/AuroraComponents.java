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
            borderPaint.setStrokeWidth(Math.max(1.5f, AuroraMotion.dp(ctx, 1.5f)));
            focusPaint.setStyle(Paint.Style.STROKE);
            focusPaint.setStrokeWidth(Math.max(2f, AuroraMotion.dp(ctx, 2.2f)));
            thumbBorderPaint.setStyle(Paint.Style.STROKE);
            thumbBorderPaint.setStrokeWidth(Math.max(1f, AuroraMotion.dp(ctx, 1.1f)));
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
            int offTrack = palette.dark ? 0xFF1E2638 : 0xFFD5DCE8;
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

            // WCAG 1.4.11 >=3:1 boundary contrast for both ON and OFF switch tracks.
            int offBorder = AuroraTokens.ensureReadableInk(palette.dark ? 0xFF94A3B8 : 0xFF64748B, palette.cardBase, 3.2);
            borderPaint.setColor(t > 0.5f
                ? AuroraTokens.withAlpha(0xFFFFFFFF, Math.round(90 * alphaMul))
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
                    Math.round(t * palette.glowPct * 0.9f)));
                canvas.drawCircle(cx, cy, thumbR + AuroraMotion.dp(getContext(), 3.2f), glowPaint);
            }

            int thumbColor = t > 0.5f ? 0xFFFFFFFF : (palette.dark ? 0xFFE2E8F0 : 0xFFFFFFFF);
            thumbPaint.setColor(AuroraMotion.blendAlpha(thumbColor, alphaMul));
            canvas.drawCircle(cx, cy, thumbR, thumbPaint);
            if (t <= 0.5f && !palette.dark) {
                thumbBorderPaint.setColor(AuroraMotion.blendAlpha(0xFF475569, alphaMul));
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
        box.setBackground(AuroraGraphics.makePill(ctx, p, false, true, 0));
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
        int activeFill = activeColorOverride != 0 ? activeColorOverride : p.chipSelectedBg;
        tv.setTextColor(selected ? AuroraTokens.pickOnAccent(activeFill) : p.textSecondary);
        tv.setSelected(selected);
        boolean interactive = onClick != null;
        tv.setBackground(AuroraGraphics.makePill(ctx, p, selected, interactive, activeColorOverride));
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

    /** Action button (primary gradient, tonal glass, or danger) with >=48dp height, Button role & haptics. */
    public static TextView makeButton(Context ctx, AuroraTokens.AuroraPalette p,
            String label, int style, View.OnClickListener onClick) {
        TextView btn = new TextView(ctx);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setMinHeight(AuroraMotion.dp(ctx, 48));
        btn.setPadding(AuroraMotion.dp(ctx, 14), AuroraMotion.dp(ctx, 10),
            AuroraMotion.dp(ctx, 14), AuroraMotion.dp(ctx, 10));
        if (style == 0) {
            btn.setTextColor(p.onAccent);
            btn.setBackground(AuroraGraphics.makePill(ctx, p, true, true, p.accent));
        } else if (style == 2) {
            btn.setTextColor(AuroraTokens.pickOnAccent(p.danger));
            btn.setBackground(AuroraGraphics.makePill(ctx, p, true, true, p.danger));
        } else {
            btn.setTextColor(p.textPrimary);
            btn.setBackground(AuroraGraphics.makeGlassCard(ctx, p, true, true, 0));
        }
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
                    paint.setShader(new LinearGradient(
                        rtl ? fullW : 0, 0, rtl ? fullW - barLen : barLen, 0,
                        p.accent, p.accentSecondary, Shader.TileMode.CLAMP));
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
            super(ctx);
            this.palette = p;
            this.targetRatio = Math.max(0f, Math.min(1f, ratio));
            this.pctLabel = Math.round(this.targetRatio * 100f) + "%";
            float stroke = AuroraMotion.dp(ctx, 3.6f);

            trackPaint.setStyle(Paint.Style.STROKE);
            trackPaint.setStrokeWidth(stroke);
            trackPaint.setColor(AuroraTokens.withAlpha(p.dark ? 0xFFFFFFFF : 0xFF0F172A, p.dark ? 36 : 26));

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
            arcPaint.setShader(new SweepGradient(
                arcRect.centerX(), arcRect.centerY(),
                new int[] { palette.accent, palette.accentSecondary, palette.accentTertiary, palette.accent },
                new float[] { 0f, 0.45f, 0.80f, 1f }));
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
        bar.setBackground(AuroraGraphics.makeGlassCard(ctx, p, true, false, 0));

        View searchIcon = new View(ctx) {
            private final Paint sp = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint fp = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();
            {
                sp.setStyle(Paint.Style.STROKE);
                sp.setStrokeCap(Paint.Cap.ROUND);
                sp.setStrokeWidth(AuroraMotion.dp(ctx, 1.8f));
                sp.setColor(p.textSecondary);
                fp.setColor(p.textSecondary);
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
