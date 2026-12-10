package app.template.extension.zalo.navigation;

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
import android.view.View;
import android.view.ViewGroup;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Translucent frosted-glass message bubbles ("Nền glass (Beta)") that let the custom chat
 * wallpaper shine softly through every conversation bubble with specular glass sheen and rim.
 */
final class ChatBubbleGlass {
    private static final int APPLIED_TAG = 0x7e0f0531;
    private static final Map<Class<?>, Field[]> DRAWABLE_FIELDS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Field[]> MODULE_CONTAINER_FIELDS = new ConcurrentHashMap<>();

    private ChatBubbleGlass() { }

    static void apply(ViewGroup messageList, boolean darkMode) {
        if (messageList == null) return;
        float density = messageList.getResources().getDisplayMetrics().density;
        int minW = Math.round(44 * density);
        int minH = Math.round(28 * density);
        int listW = messageList.getWidth();
        for (int i = 0; i < messageList.getChildCount(); i++) {
            View row = messageList.getChildAt(i);
            if (row == null || !row.isShown()) continue;
            int rowW = row.getWidth() > 0 ? row.getWidth() : listW;
            applyToRow(row, rowW, minW, minH, density, darkMode);
        }
    }

    static void restore(ViewGroup messageList) {
        if (messageList == null) return;
        for (int i = 0; i < messageList.getChildCount(); i++) {
            View row = messageList.getChildAt(i);
            if (row == null) continue;
            if (!Boolean.TRUE.equals(row.getTag(APPLIED_TAG))) continue;
            restoreObject(row, 0);
            row.setTag(APPLIED_TAG, null);
            row.invalidate();
        }
    }

    private static void applyToRow(View row, int rowW, int minW, int minH, float density, boolean darkMode) {
        boolean changed = wrapObjectDrawables(row, row, rowW, minW, minH, density, darkMode, 0);
        if (row instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child == null || !child.isShown()) continue;
                Drawable bg = child.getBackground();
                if (bg instanceof GlassBubbleDrawable existing) {
                    existing.updateLook(darkMode);
                } else if (isBubbleDrawable(bg) && child.getWidth() >= minW && child.getHeight() >= minH) {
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
            if (firstApply && android.animation.ValueAnimator.areAnimatorsEnabled()) {
                row.animate().cancel();
                row.setAlpha(0.72f);
                row.animate()
                    .alpha(1f)
                    .setDuration(160L)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f))
                    .start();
            }
        }
    }

    private static boolean wrapObjectDrawables(Object target, View hostView, int rowW,
            int minW, int minH, float density, boolean darkMode, int depth) {
        if (target == null || depth > 2) return false;
        boolean changed = false;
        for (Field f : drawableFieldsOf(target.getClass())) {
            try {
                Drawable d = (Drawable) f.get(target);
                if (d == null) continue;
                if (d instanceof GlassBubbleDrawable existing) {
                    if (existing.updateLook(darkMode)) changed = true;
                    continue;
                }
                if (!isBubbleDrawable(d)) continue;
                Rect b = d.getBounds();
                if (b.width() < minW || b.height() < minH) continue;
                // Skip full-row highlight backgrounds (wider than 92% of row width).
                if (rowW > 0 && b.width() > (int) (rowW * 0.92f)) continue;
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
                    if (val instanceof Collection<?> col) {
                        for (Object item : col) {
                            if (isModuleLike(item)) {
                                changed |= wrapObjectDrawables(item, hostView, rowW, minW, minH, density, darkMode, depth + 1);
                            }
                        }
                    } else if (val instanceof Object[] arr) {
                        for (Object item : arr) {
                            if (isModuleLike(item)) {
                                changed |= wrapObjectDrawables(item, hostView, rowW, minW, minH, density, darkMode, depth + 1);
                            }
                        }
                    } else if (isModuleLike(val)) {
                        changed |= wrapObjectDrawables(val, hostView, rowW, minW, minH, density, darkMode, depth + 1);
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
                if (d instanceof GlassBubbleDrawable wrapped) {
                    f.set(target, wrapped.original);
                }
            } catch (Throwable ignored) { }
        }
        if (target instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View ch = vg.getChildAt(i);
                if (ch != null && ch.getBackground() instanceof GlassBubbleDrawable wrapped) {
                    ch.setBackground(wrapped.original);
                }
            }
        }
        if (depth < 2) {
            for (Field f : moduleContainerFieldsOf(target.getClass())) {
                try {
                    Object val = f.get(target);
                    if (val instanceof Collection<?> col) {
                        for (Object item : col) {
                            if (isModuleLike(item)) restoreObject(item, depth + 1);
                        }
                    } else if (val instanceof Object[] arr) {
                        for (Object item : arr) {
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

    private static boolean isOutgoingBounds(int left, int right, int rowW) {
        if (rowW <= 0) return false;
        return (left + right) > rowW;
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

    /** Translucent frosted-glass bubble preserving original NinePatch/Drawable padding. */
    private static final class GlassBubbleDrawable extends Drawable {
        final Drawable original;
        private final boolean outgoing;
        private boolean darkMode;
        private final float radiusPx;
        private final float strokePx;
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private int lastW = -1;
        private int lastH = -1;

        GlassBubbleDrawable(Drawable original, boolean outgoing, boolean darkMode, float density) {
            this.original = original;
            this.outgoing = outgoing;
            this.darkMode = darkMode;
            this.radiusPx = 18f * density;
            this.strokePx = Math.max(1f, 1.1f * density);
            rimPaint.setStyle(Paint.Style.STROKE);
            rimPaint.setStrokeWidth(strokePx);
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
            if (darkMode) {
                fillPaint.setColor(outgoing ? 0x7012468A : 0x5E1C2636);
                rimPaint.setColor(outgoing ? 0x4880C4FF : 0x36FFFFFF);
            } else {
                fillPaint.setColor(outgoing ? 0x76C4E3FF : 0x72FFFFFF);
                rimPaint.setColor(outgoing ? 0x99FFFFFF : 0x88FFFFFF);
            }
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
                int[] sheen = darkMode
                    ? new int[] { 0x26FFFFFF, 0x05FFFFFF, 0x14FFFFFF }
                    : new int[] { 0x48FFFFFF, 0x08FFFFFF, 0x22FFFFFF };
                sheenPaint.setShader(new LinearGradient(
                    rect.left, rect.top, rect.right, rect.bottom,
                    sheen, new float[] { 0f, 0.52f, 1f }, Shader.TileMode.CLAMP));
            }
            canvas.drawRoundRect(rect, r, r, fillPaint);
            canvas.drawRoundRect(rect, r, r, sheenPaint);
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
