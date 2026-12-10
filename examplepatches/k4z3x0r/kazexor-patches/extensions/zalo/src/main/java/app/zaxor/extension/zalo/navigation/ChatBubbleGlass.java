/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.NinePatchDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraMotion;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Translucent frosted-glass message bubbles so custom chat wallpapers shine softly through
 * outgoing and incoming conversation bubbles with diagonal specular sheen and a crisp rim.
 *
 * <p>Wraps bubble drawables non-destructively (preserving original {@code NinePatchDrawable}
 * padding and cleanly restoring originals when disabled), skips full-width highlight/divider
 * rows, and caches reflective field handles per class for zero-jank 120Hz scrolling.
 */
public final class ChatBubbleGlass {
    private static final String TAG = "ChatBubbleGlass";
    private static final int APPLIED_TAG = 0x7e0f0531;
    private static final Map<Class<?>, Field[]> DRAWABLE_FIELDS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Field[]> MODULE_CONTAINER_FIELDS = new ConcurrentHashMap<>();

    private ChatBubbleGlass() { }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.CHAT_BUBBLE_GLASS, false)
            && ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_NAV, true);
    }

    /** Pure translucent fill color helper for JVM unit tests and bubble rendering. */
    public static int resolveBubbleFillColor(boolean outgoing, boolean darkMode) {
        if (darkMode) {
            return outgoing ? 0x7212468A : 0x621C2636;
        }
        return outgoing ? 0x7AC4E3FF : 0x78FFFFFF;
    }

    /** Pure glass rim stroke color helper for JVM unit tests and bubble rendering. */
    public static int resolveBubbleRimColor(boolean outgoing, boolean darkMode) {
        if (darkMode) {
            return outgoing ? 0x4E80C4FF : 0x38FFFFFF;
        }
        return outgoing ? 0xA6FFFFFF : 0x92FFFFFF;
    }

    /** Pure bounds classifier: true when bubble sits on the right half (outgoing). */
    public static boolean isOutgoingBounds(int left, int right, int rowWidth) {
        if (rowWidth <= 0) return false;
        return (left + right) > rowWidth;
    }

    /** Pure bounds guard: skips tiny icons (<44x28dp) and full-row highlights (>92% row width). */
    public static boolean isEligibleBubbleSize(int width, int height, int rowWidth, int minW, int minH) {
        if (width < minW || height < minH) return false;
        return rowWidth <= 0 || width <= Math.round(rowWidth * 0.92f);
    }

    static void apply(ViewGroup messageList, boolean darkMode) {
        if (messageList == null) return;
        try {
            float density = messageList.getResources().getDisplayMetrics().density;
            int minW = Math.round(44f * density);
            int minH = Math.round(28f * density);
            int listW = messageList.getWidth();
            for (int i = 0; i < messageList.getChildCount(); i++) {
                View row = messageList.getChildAt(i);
                if (row == null || !row.isShown()) continue;
                int rowW = row.getWidth() > 0 ? row.getWidth() : listW;
                applyToRow(row, rowW, minW, minH, density, darkMode);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "bubble glass apply failed", failure);
        }
    }

    static void restore(ViewGroup messageList) {
        if (messageList == null) return;
        try {
            for (int i = 0; i < messageList.getChildCount(); i++) {
                View row = messageList.getChildAt(i);
                if (row == null) continue;
                if (!Boolean.TRUE.equals(row.getTag(APPLIED_TAG))) continue;
                restoreObject(row, 0);
                row.setTag(APPLIED_TAG, null);
                row.invalidate();
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_SCREEN_GLASS, TAG, "bubble glass restore failed", failure);
        }
    }

    private static void applyToRow(View row, int rowW, int minW, int minH, float density, boolean darkMode) {
        boolean changed = wrapObjectDrawables(row, rowW, minW, minH, density, darkMode, 0);
        if (row instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) row;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child == null || !child.isShown()) continue;
                Drawable bg = child.getBackground();
                if (bg instanceof GlassBubbleDrawable) {
                    if (((GlassBubbleDrawable) bg).updateLook(darkMode)) changed = true;
                } else if (isBubbleDrawable(bg)
                        && isEligibleBubbleSize(child.getWidth(), child.getHeight(), rowW, minW, minH)) {
                    boolean outgoing = isOutgoingBounds(child.getLeft(), child.getRight(), rowW);
                    child.setBackground(new GlassBubbleDrawable(bg, outgoing, darkMode, density));
                    changed = true;
                }
            }
        }
        if (changed) {
            boolean firstApply = !Boolean.TRUE.equals(row.getTag(APPLIED_TAG));
            row.setTag(APPLIED_TAG, Boolean.TRUE);
            row.invalidate();
            if (firstApply && (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled())) {
                row.animate().cancel();
                row.setAlpha(0.80f);
                row.setScaleY(0.96f);
                row.animate()
                    .alpha(1f)
                    .scaleY(1f)
                    .setDuration(170L)
                    .setInterpolator(AuroraMotion.SPRING_GENTLE)
                    .start();
            }
        }
    }

    private static boolean wrapObjectDrawables(Object target, int rowW, int minW, int minH,
            float density, boolean darkMode, int depth) {
        if (target == null || depth > 2) return false;
        boolean changed = false;
        for (Field f : drawableFieldsOf(target.getClass())) {
            try {
                Drawable d = (Drawable) f.get(target);
                if (d == null) continue;
                if (d instanceof GlassBubbleDrawable) {
                    if (((GlassBubbleDrawable) d).updateLook(darkMode)) changed = true;
                    continue;
                }
                if (!isBubbleDrawable(d)) continue;
                Rect b = d.getBounds();
                if (!isEligibleBubbleSize(b.width(), b.height(), rowW, minW, minH)) continue;
                boolean outgoing = isOutgoingBounds(b.left, b.right, rowW);
                GlassBubbleDrawable wrapped = new GlassBubbleDrawable(d, outgoing, darkMode, density);
                wrapped.setBounds(b);
                f.set(target, wrapped);
                changed = true;
            } catch (Throwable ignored) { }
        }
        if (depth < 2) {
            for (Field f : moduleContainerFieldsOf(target.getClass())) {
                try {
                    Object val = f.get(target);
                    if (val == null) continue;
                    if (val instanceof Collection) {
                        for (Object item : (Collection<?>) val) {
                            if (isModuleLike(item)) {
                                changed |= wrapObjectDrawables(item, rowW, minW, minH, density, darkMode, depth + 1);
                            }
                        }
                    } else if (val instanceof Object[]) {
                        for (Object item : (Object[]) val) {
                            if (isModuleLike(item)) {
                                changed |= wrapObjectDrawables(item, rowW, minW, minH, density, darkMode, depth + 1);
                            }
                        }
                    } else if (isModuleLike(val)) {
                        changed |= wrapObjectDrawables(val, rowW, minW, minH, density, darkMode, depth + 1);
                    }
                } catch (Throwable ignored) { }
            }
        }
        return changed;
    }

    private static void restoreObject(Object target, int depth) {
        if (target == null || depth > 2) return;
        for (Field f : drawableFieldsOf(target.getClass())) {
            try {
                Drawable d = (Drawable) f.get(target);
                if (d instanceof GlassBubbleDrawable) {
                    f.set(target, ((GlassBubbleDrawable) d).original);
                }
            } catch (Throwable ignored) { }
        }
        if (target instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) target;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View ch = vg.getChildAt(i);
                if (ch != null && ch.getBackground() instanceof GlassBubbleDrawable) {
                    ch.setBackground(((GlassBubbleDrawable) ch.getBackground()).original);
                }
            }
        }
        if (depth < 2) {
            for (Field f : moduleContainerFieldsOf(target.getClass())) {
                try {
                    Object val = f.get(target);
                    if (val == null) continue;
                    if (val instanceof Collection) {
                        for (Object item : (Collection<?>) val) {
                            if (isModuleLike(item)) restoreObject(item, depth + 1);
                        }
                    } else if (val instanceof Object[]) {
                        for (Object item : (Object[]) val) {
                            if (isModuleLike(item)) restoreObject(item, depth + 1);
                        }
                    } else if (isModuleLike(val)) {
                        restoreObject(val, depth + 1);
                    }
                } catch (Throwable ignored) { }
            }
        }
    }

    private static boolean isBubbleDrawable(Drawable d) {
        return d instanceof NinePatchDrawable
            || d instanceof GradientDrawable
            || d instanceof StateListDrawable;
    }

    private static boolean isModuleLike(Object obj) {
        if (obj == null) return false;
        String name = obj.getClass().getName();
        return name.contains("uidrawing") || name.contains("chatrow") || name.contains("module");
    }

    private static Field[] drawableFieldsOf(Class<?> type) {
        return DRAWABLE_FIELDS.computeIfAbsent(type, cls -> {
            List<Field> found = new ArrayList<>();
            for (Class<?> c = cls; c != null && c != View.class && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Drawable.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        found.add(f);
                    }
                }
            }
            return found.toArray(new Field[0]);
        });
    }

    private static Field[] moduleContainerFieldsOf(Class<?> type) {
        return MODULE_CONTAINER_FIELDS.computeIfAbsent(type, cls -> {
            List<Field> found = new ArrayList<>();
            for (Class<?> c = cls; c != null && c != View.class && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    Class<?> ft = f.getType();
                    if (ft.isPrimitive() || ft == String.class || Drawable.class.isAssignableFrom(ft)) continue;
                    if (Collection.class.isAssignableFrom(ft) || ft.isArray()
                            || ft.getName().contains("uidrawing") || ft.getName().contains("chatrow")) {
                        f.setAccessible(true);
                        found.add(f);
                    }
                }
            }
            return found.toArray(new Field[0]);
        });
    }

    /** Frosted-glass bubble preserving original NinePatch/Drawable padding. */
    private static final class GlassBubbleDrawable extends Drawable {
        final Drawable original;
        private final boolean outgoing;
        private boolean darkMode;
        private final float radiusPx;
        private final float strokePx;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint topCausticPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final RectF innerRect = new RectF();
        private int lastW = -1;
        private int lastH = -1;

        GlassBubbleDrawable(Drawable original, boolean outgoing, boolean darkMode, float density) {
            this.original = original;
            this.outgoing = outgoing;
            this.darkMode = darkMode;
            this.radiusPx = 20f * density;
            this.strokePx = Math.max(1f, 1.1f * density);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(strokePx);
            topCausticPaint.setStyle(Paint.Style.STROKE);
            topCausticPaint.setStrokeWidth(Math.max(1f, 0.9f * density));
            applyPalette();
        }

        boolean updateLook(boolean dark) {
            if (this.darkMode == dark) return false;
            this.darkMode = dark;
            applyPalette();
            lastW = -1;
            invalidateSelf();
            return true;
        }

        private void applyPalette() {
            fillPaint.setColor(resolveBubbleFillColor(outgoing, darkMode));
            rimPaint.setColor(resolveBubbleRimColor(outgoing, darkMode));
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float inset = strokePx * 0.5f;
            rect.set(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset);
            float r = Math.min(radiusPx, Math.min(rect.width(), rect.height()) * 0.5f);

            if (b.width() != lastW || b.height() != lastH) {
                lastW = b.width();
                lastH = b.height();
                int baseFill = resolveBubbleFillColor(outgoing, darkMode);
                int topAlpha = Math.min(0xFF, Color.alpha(baseFill) + (darkMode ? 18 : 22));
                int topFill = (topAlpha << 24) | (baseFill & 0x00FFFFFF);
                fillPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.left, rect.bottom,
                    topFill, baseFill, Shader.TileMode.CLAMP));
                int[] sheen = darkMode
                    ? new int[] { 0x34FFFFFF, 0x06FFFFFF, 0x18FFFFFF }
                    : new int[] { 0x5CFFFFFF, 0x0AFFFFFF, 0x2AFFFFFF };
                sheenPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    sheen, new float[] { 0f, 0.48f, 1f }, Shader.TileMode.CLAMP));
                topCausticPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.left, rect.top + Math.max(12f, rect.height() * 0.45f),
                    darkMode ? 0x50FFFFFF : 0x98FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
            }
            canvas.drawRoundRect(rect, r, r, fillPaint);
            canvas.drawRoundRect(rect, r, r, sheenPaint);
            innerRect.set(rect.left + strokePx, rect.top + strokePx, rect.right - strokePx, rect.bottom - strokePx);
            if (innerRect.width() > 2f && innerRect.height() > 2f) {
                canvas.drawRoundRect(innerRect, Math.max(0f, r - strokePx), Math.max(0f, r - strokePx), topCausticPaint);
            }
            canvas.drawRoundRect(rect, r, r, rimPaint);
        }

        @Override
        public boolean getPadding(Rect padding) {
            return original.getPadding(padding);
        }

        @Override
        public void setAlpha(int alpha) {
            fillPaint.setAlpha(Math.round(Color.alpha(fillPaint.getColor()) * (alpha / 255f)));
            rimPaint.setAlpha(Math.round(Color.alpha(rimPaint.getColor()) * (alpha / 255f)));
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            fillPaint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
