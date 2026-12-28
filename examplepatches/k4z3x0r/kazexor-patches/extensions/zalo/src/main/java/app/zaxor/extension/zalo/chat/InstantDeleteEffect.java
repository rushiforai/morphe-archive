/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOverlay;
import android.view.animation.DecelerateInterpolator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Instant "Delete for me" (skips confirmation dialog & undo snackbar) + Thanos dust particle
 * disintegration animation on deleted chat rows, cleanly decoupled from Fold mode.
 */
public final class InstantDeleteEffect {
    private static final String TAG = "InstantDeleteEffect";
    private static final int MAX_PARTICLES = 160;
    private static final long DURATION_MS = 620L;
    private static final Object NO_METHOD = new Object();
    private static final ConcurrentHashMap<Class<?>, Object> MSG_GETTER_CACHE = new ConcurrentHashMap<>();

    private InstantDeleteEffect() { }

    /** Baked by {@code InstantDeleteEffectPatch}: presenter field on ChatDialogView (e.g. "A1"). */
    public static String bakedDialogPresenterField() {
        return "A1";
    }

    /** Baked by {@code InstantDeleteEffectPatch}: delete-messages method on presenter (e.g. "T4"). */
    public static String bakedPresenterDeleteMethod() {
        return "T4";
    }

    public static boolean isInstantDeleteEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.INSTANT_DELETE_FOR_ME, false);
    }

    public static boolean isThanosEffectEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.THANOS_DELETE_EFFECT, false);
    }

    /** Pure decision helper for unit tests. */
    public static boolean shouldSkipDeleteSnackbar(boolean instantDeleteEnabled) {
        return instantDeleteEnabled;
    }

    /**
     * Hooked before the 5 delete-for-me confirmation dialog builders in {@code ChatDialogView.g6}.
     * Returns {@code true} when deletion was executed immediately so the dialog is skipped.
     */
    public static boolean deleteForMeImmediately(Object chatDialogView, Object payload) {
        if (chatDialogView == null || payload == null) return false;
        try {
            Context context = ZaloEnv.appContext(Patch.INSTANT_DELETE_EFFECT);
            if (!isInstantDeleteEnabled(context)) return false;

            Field presenterField = findField(chatDialogView.getClass(), bakedDialogPresenterField());
            Object presenter = presenterField.get(chatDialogView);
            if (presenter == null) return false;

            boolean isMulti = payload instanceof List;
            Method deleteMethod = findMethod(presenter.getClass(),
                bakedPresenterDeleteMethod(), Object.class, boolean.class, boolean.class);
            deleteMethod.invoke(presenter, payload, Boolean.FALSE, isMulti);
            ZaxorLog.i(Patch.INSTANT_DELETE_EFFECT, TAG, "instant delete-for-me executed multi=" + isMulti);
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INSTANT_DELETE_EFFECT, TAG, "deleteForMeImmediately failed", failure);
            return false;
        }
    }

    /** Hooked at entry of {@code Lrd4;->U9(List, Z)V}: forces snackbar show flag off when instant delete is on. */
    public static boolean filterShowDeleteSnackbar(boolean originalShow) {
        if (!originalShow) return false;
        Context context = ZaloEnv.appContext(Patch.INSTANT_DELETE_EFFECT);
        return !shouldSkipDeleteSnackbar(isInstantDeleteEnabled(context));
    }

    /**
     * Hooked at entry of {@code Lrd4;->T4(Object, Z, Z)V}: captures the visible ChatRow(s) matching
     * the deleted message(s) and plays a dust disintegration overlay animation.
     */
    public static void captureDeletedMessages(Object presenter, Object payload) {
        if (presenter == null || payload == null) return;
        try {
            Context context = ZaloEnv.appContext(Patch.INSTANT_DELETE_EFFECT);
            if (!isThanosEffectEnabled(context)) return;
            if (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return;

            ViewGroup listView = findChatListView(presenter);
            if (listView == null || !listView.isAttachedToWindow()) return;

            List<Object> targets = new ArrayList<>();
            if (payload instanceof Collection) {
                for (Object item : (Collection<?>) payload) {
                    if (item != null) targets.add(item);
                }
            } else {
                targets.add(payload);
            }
            if (targets.isEmpty()) return;

            int played = 0;
            for (int i = 0; i < listView.getChildCount() && played < 3; i++) {
                View child = listView.getChildAt(i);
                if (child == null || child.getWidth() <= 0 || child.getHeight() <= 0) continue;
                if (matchesAnyTarget(child, targets)) {
                    spawnDustOnOverlay(listView, child);
                    played++;
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INSTANT_DELETE_EFFECT, TAG, "captureDeletedMessages failed", failure);
        }
    }

    /** Plays the same dust over a row that was just marked as recalled. */
    static void dustRecalledRow(View row) {
        try {
            if (!(row.getParent() instanceof ViewGroup) || !isThanosEffectEnabled(row.getContext())) return;
            if (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return;
            spawnDustOnOverlay((ViewGroup) row.getParent(), row);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.INSTANT_DELETE_EFFECT, TAG, "dustRecalledRow failed", failure);
        }
    }

    private static ViewGroup findChatListView(Object presenter) {
        try {
            Object chatView = null;
            for (Class<?> c = presenter.getClass(); c != null && c != Object.class && chatView == null; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    f.setAccessible(true);
                    Object v = f.get(presenter);
                    if (v != null && "com.zing.zalo.ui.chat.ChatView".equals(v.getClass().getName())) {
                        chatView = v;
                        break;
                    }
                }
            }
            if (chatView == null) return null;
            for (Class<?> c = chatView.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (f.getType().getName().endsWith("SwipeItemListView")) {
                        f.setAccessible(true);
                        Object lv = f.get(chatView);
                        if (lv instanceof ViewGroup) return (ViewGroup) lv;
                    }
                }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static boolean matchesAnyTarget(View row, List<Object> targets) {
        Class<?> rowCls = row.getClass();
        if (!rowCls.getName().contains("ChatRow")) return false;
        Method getter = resolveMessageGetter(rowCls);
        if (getter != null) {
            try {
                Object val = getter.invoke(row);
                if (val != null) {
                    for (Object t : targets) {
                        if (val == t || val.equals(t)) return true;
                    }
                    return false;
                }
            } catch (Throwable ignored) { }
        }
        for (Class<?> c = rowCls; c != null && c != ViewGroup.class && c != View.class && c != Object.class; c = c.getSuperclass()) {
            if (c.getName().startsWith("android.")) break;
            for (Field f : c.getDeclaredFields()) {
                if (f.getType().isPrimitive()) continue;
                try {
                    f.setAccessible(true);
                    Object val = f.get(row);
                    if (val == null) continue;
                    for (Object t : targets) {
                        if (val == t || val.equals(t)) return true;
                    }
                } catch (IllegalAccessException ignored) { }
            }
        }
        return false;
    }

    private static Method resolveMessageGetter(Class<?> rowCls) {
        Object cached = MSG_GETTER_CACHE.get(rowCls);
        if (cached != null) return cached == NO_METHOD ? null : (Method) cached;
        Method found = null;
        for (String name : new String[] { "getMessage", "getMsg" }) {
            try {
                found = findMethod(rowCls, name);
                break;
            } catch (NoSuchMethodException ignored) { }
        }
        MSG_GETTER_CACHE.put(rowCls, found == null ? NO_METHOD : found);
        return found;
    }

    private static void spawnDustOnOverlay(ViewGroup host, View row) {
        int w = row.getWidth();
        int h = row.getHeight();
        if (w <= 4 || h <= 4) return;
        float density = host.getResources().getDisplayMetrics().density;
        Rect bounds = new Rect(row.getLeft(), row.getTop(), row.getRight(), row.getBottom());
        float scale = Math.min(1f, Math.min(320f / w, 512f / h));
        int bw = Math.max(4, Math.round(w * scale));
        int bh = Math.max(4, Math.round(h * scale));
        DustDrawable drawable;
        Bitmap snap = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(snap);
            canvas.scale(scale, scale);
            row.draw(canvas);
            drawable = DustDrawable.fromSnapshot(snap, bounds, density);
        } catch (RuntimeException hardwareFailure) {
            drawable = DustDrawable.fromFallbackRect(bounds, density);
        } finally {
            snap.recycle();
        }
        if (drawable == null) return;
        final DustDrawable dust = drawable;

        ViewOverlay overlay = host.getOverlay();
        overlay.add(dust);

        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(DURATION_MS);
        anim.setInterpolator(new DecelerateInterpolator(1.4f));
        View.OnAttachStateChangeListener detachGuard = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { }
            @Override public void onViewDetachedFromWindow(View v) {
                anim.cancel();
            }
        };
        host.addOnAttachStateChangeListener(detachGuard);
        anim.addUpdateListener(a -> {
            dust.setProgress((Float) a.getAnimatedValue());
            host.postInvalidateOnAnimation();
        });
        anim.addListener(new AnimatorListenerAdapter() {
            private void cleanup() {
                overlay.remove(dust);
                host.removeOnAttachStateChangeListener(detachGuard);
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                cleanup();
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                cleanup();
            }
        });
        anim.start();
    }

    private static final class DustDrawable extends Drawable {
        private final float[] startX;
        private final float[] startY;
        private final float[] vx;
        private final float[] vy;
        private final float[] delay;
        private final float[] size;
        private final int[] color;
        private final int count;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float progress;

        private DustDrawable(int count, Rect bounds, float density) {
            this.count = count;
            this.startX = new float[count];
            this.startY = new float[count];
            this.vx = new float[count];
            this.vy = new float[count];
            this.delay = new float[count];
            this.size = new float[count];
            this.color = new int[count];
            setBounds(
                bounds.left,
                bounds.top - Math.round(48f * density),
                bounds.right + Math.round(68f * density),
                bounds.bottom + Math.round(32f * density));
        }

        static DustDrawable fromSnapshot(Bitmap bmp, Rect bounds, float density) {
            int bw = bmp.getWidth();
            int bh = bmp.getHeight();
            Random rng = new Random(System.nanoTime());
            float[] sx = new float[MAX_PARTICLES];
            float[] sy = new float[MAX_PARTICLES];
            int[] col = new int[MAX_PARTICLES];
            int n = 0;
            for (int attempt = 0; attempt < MAX_PARTICLES * 5 && n < MAX_PARTICLES; attempt++) {
                int px = rng.nextInt(bw);
                int py = rng.nextInt(bh);
                int c = bmp.getPixel(px, py);
                if (((c >>> 24) & 0xFF) < 40) continue;
                sx[n] = bounds.left + (px / (float) bw) * bounds.width();
                sy[n] = bounds.top + (py / (float) bh) * bounds.height();
                col[n] = c;
                n++;
            }
            if (n == 0) return null;
            return build(n, sx, sy, col, bounds, density, rng);
        }

        static DustDrawable fromFallbackRect(Rect bounds, float density) {
            Random rng = new Random(System.nanoTime());
            int n = MAX_PARTICLES / 2;
            float[] sx = new float[n];
            float[] sy = new float[n];
            int[] col = new int[n];
            for (int i = 0; i < n; i++) {
                sx[i] = bounds.left + rng.nextFloat() * Math.max(1, bounds.width());
                sy[i] = bounds.top + rng.nextFloat() * Math.max(1, bounds.height());
                col[i] = 0xCC9AA6B8;
            }
            return build(n, sx, sy, col, bounds, density, rng);
        }

        private static DustDrawable build(int n, float[] sx, float[] sy, int[] col,
                Rect bounds, float density, Random rng) {
            DustDrawable d = new DustDrawable(n, bounds, density);
            for (int i = 0; i < n; i++) {
                d.startX[i] = sx[i];
                d.startY[i] = sy[i];
                d.color[i] = col[i];
                float normX = (sx[i] - bounds.left) / Math.max(1f, (float) bounds.width());
                d.delay[i] = normX * 0.35f + rng.nextFloat() * 0.15f;
                d.vx[i] = (18f + rng.nextFloat() * 64f) * density;
                d.vy[i] = (-10f - rng.nextFloat() * 44f) * density;
                d.size[i] = (2.2f + rng.nextFloat() * 2.8f) * density;
            }
            return d;
        }

        void setProgress(float p) {
            this.progress = p;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            for (int i = 0; i < count; i++) {
                float local = (progress - delay[i]) / Math.max(0.15f, 1f - delay[i]);
                if (local <= 0f) {
                    paint.setColor(color[i]);
                    paint.setAlpha(220);
                    canvas.drawCircle(startX[i], startY[i], size[i] * 0.75f, paint);
                } else if (local < 1f) {
                    float x = startX[i] + vx[i] * local;
                    float y = startY[i] + vy[i] * local;
                    paint.setColor(color[i]);
                    paint.setAlpha(Math.max(0, Math.round((1f - local) * 230f)));
                    canvas.drawCircle(x, y, size[i] * (1f - local * 0.45f), paint);
                }
            }
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter colorFilter) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) { }
        }
        throw new NoSuchFieldException(cls.getName() + "." + name);
    }

    private static Method findMethod(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        throw new NoSuchMethodException(cls.getName() + "." + name);
    }
}
