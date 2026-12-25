/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.SweepGradient;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.Studio;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/** Draws an animated comet-trail light ring around chat and conversation-list avatars. */
public final class ChatAvatarComet {
    private static final String TAG = "ChatAvatarComet";
    private static final int[][] COLORS = {
        { 0xFF82BAFF, 0xFFF0F9FF }, // 0: Ice Cyan
        { 0xFF267CF5, 0xFFE6F8FF }, // 1: Zalo Electric Blue
        { 0xFFD3A46E, 0xFFFFF9EE }, // 2: Royal Gold
        { 0xFFFF7EB3, 0xFFFFF0F6 }, // 3: Sakura Rose
        { 0xFFFF3B5C, 0xFFFFE5EA }, // 4: Crimson Fire
        { 0xFF15C9A1, 0xFFD1FFF4 }, // 5: Mint
        { 0xFF9966FF, 0xFFF3E9FF }, // 6: Violet
    };
    private static final Paint PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final SweepGradient[] SHADERS = new SweepGradient[COLORS.length];
    private static final WeakHashMap<Object, WeakReference<View>> LIST_AVATARS = new WeakHashMap<>();
    private static final ThreadLocal<WeakReference<View>> ACTIVE_ROW_VIEW = new ThreadLocal<>();
    private static final ThreadLocal<WeakReference<Object>> ACTIVE_LIST_AVATAR = new ThreadLocal<>();
    private static final ThreadLocal<WeakReference<Canvas>> ACTIVE_LIST_CANVAS = new ThreadLocal<>();

    private static final Rect VISIBLE = new Rect();
    private static long motionSample = -1;
    private static boolean reduced;

    private ChatAvatarComet() { }

    public static int colorCount() {
        return COLORS.length;
    }

    public static int clampColor(int index) {
        return index >= 0 && index < COLORS.length ? index : 0;
    }

    public static String colorName(int index, boolean vietnamese) {
        switch (clampColor(index)) {
            case 1: return vietnamese ? "Xanh Zalo" : "Electric Blue";
            case 2: return vietnamese ? "Vàng hoàng gia" : "Royal Gold";
            case 3: return vietnamese ? "Hồng anh đào" : "Sakura Rose";
            case 4: return vietnamese ? "Đỏ lửa" : "Crimson Fire";
            case 5: return vietnamese ? "Xanh bạc hà" : "Mint";
            case 6: return vietnamese ? "Tím violet" : "Violet";
            default: return vietnamese ? "Xanh băng" : "Ice Cyan";
        }
    }

    /** Captures the active ChatRow view at {@code onDraw(Canvas)} entry so Canvas.restore() never needs {@code p0}. */
    public static void beginRowDraw(View view) {
        if (view == null) {
            ACTIVE_ROW_VIEW.remove();
        } else {
            ACTIVE_ROW_VIEW.set(new WeakReference<>(view));
        }
    }

    /** Draws the comet border for the active ChatRow captured at entry and guarantees {@code canvas.restore()}. */
    public static void drawActiveRowAvatarAndRestore(Canvas canvas) {
        WeakReference<View> ref = ACTIVE_ROW_VIEW.get();
        ACTIVE_ROW_VIEW.remove();
        View view = ref == null ? null : ref.get();
        drawRowAvatarAndRestore(view, canvas);
    }

    public static void drawRowAvatarAndRestore(View view, Canvas canvas) {
        try {
            if (view != null && canvas != null) {
                float center = Math.round(28f * view.getResources().getDisplayMetrics().density) / 2f;
                if (drawRing(view, canvas, center, center, center, ZaxorPrefs.AVATAR_COMET_CHAT)
                        && view.isAttachedToWindow()) {
                    view.postInvalidateDelayed(32);
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_AVATAR_COMET, TAG, "row comet draw failed", failure);
        } finally {
            if (canvas != null) canvas.restore();
        }
    }

    public static void markListAvatar(View row, Object avatar) {
        if (row == null || avatar == null) return;
        LIST_AVATARS.put(avatar, new WeakReference<>(row));
    }

    /** Captures the active list avatar node and canvas at {@code draw(Canvas)} entry when parameters are clobbered. */
    public static void beginListAvatarDraw(Object avatar, Canvas canvas) {
        if (avatar == null || canvas == null) {
            ACTIVE_LIST_AVATAR.remove();
            ACTIVE_LIST_CANVAS.remove();
            return;
        }
        ACTIVE_LIST_AVATAR.set(new WeakReference<>(avatar));
        ACTIVE_LIST_CANVAS.set(new WeakReference<>(canvas));
    }

    /** Draws the comet border for the list avatar captured at entry without touching caller scratch registers. */
    public static void drawActiveListAvatar() {
        WeakReference<Object> avatarRef = ACTIVE_LIST_AVATAR.get();
        WeakReference<Canvas> canvasRef = ACTIVE_LIST_CANVAS.get();
        ACTIVE_LIST_AVATAR.remove();
        ACTIVE_LIST_CANVAS.remove();
        if (avatarRef == null || canvasRef == null) return;
        drawListAvatar(avatarRef.get(), canvasRef.get());
    }

    /** Resolves cached int width/height bounds fields ({@code l}/{@code m}) on the avatar node and draws the comet. */
    public static void drawListAvatar(Object avatar, Canvas canvas) {
        if (avatar == null || canvas == null) return;
        try {
            Class<?> cls = avatar.getClass();
            Field widthField = ZaloReflectCache.findField(cls, "l");
            Field heightField = ZaloReflectCache.findField(cls, "m");
            if (widthField == null || heightField == null) return;
            int width = widthField.getInt(avatar);
            int height = heightField.getInt(avatar);
            drawListAvatar(avatar, canvas, width, height);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_AVATAR_COMET, TAG, "list comet bounds lookup failed", failure);
        }
    }

    public static void drawListAvatar(Object avatar, Canvas canvas, int width, int height) {
        if (avatar == null || canvas == null || width <= 0 || height <= 0) return;
        try {
            WeakReference<View> reference = LIST_AVATARS.get(avatar);
            View row = reference == null ? null : reference.get();
            if (row == null) return;
            float x = width / 2f;
            float y = height / 2f;
            if (drawRing(row, canvas, x, y, Math.min(x, y), ZaxorPrefs.AVATAR_COMET_LIST)
                    && row.isAttachedToWindow()) {
                row.postInvalidateDelayed(32);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CHAT_AVATAR_COMET, TAG, "list comet draw failed", failure);
        }
    }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.AVATAR_COMET_ENABLED, false);
    }

    private static boolean drawRing(View view, Canvas canvas, float centerX, float centerY, float halfSize,
            String subKey) {
        Context context = view.getContext();
        SharedPreferences prefs = ZaxorPrefs.of(context);
        if (!surfaceEnabled(prefs, subKey) || !view.isShown() || view.getWindowVisibility() != View.VISIBLE
                || !view.getLocalVisibleRect(VISIBLE)) {
            return false;
        }
        int color = clampColor(ZaxorPrefs.integer(context, ZaxorPrefs.AVATAR_COMET_COLOR, 0));
        return paintRing(canvas, centerX, centerY, halfSize, view.getResources().getDisplayMetrics().density,
                color, allowMotion());
    }

    static boolean surfaceEnabled(SharedPreferences prefs, String key) {
        return prefs.getBoolean(ZaxorPrefs.AVATAR_COMET_ENABLED, false)
                && !prefs.getBoolean(ZaxorPrefs.MASTER_PAUSE, false)
                && (key == null || prefs.getBoolean(key, false));
    }

    private static boolean allowMotion() {
        if (Build.VERSION.SDK_INT >= 26 && !ValueAnimator.areAnimatorsEnabled()) return false;
        // Share the policy lookup across all rows. Static rings resume on the next host redraw.
        long now = SystemClock.uptimeMillis();
        if (motionSample < 0 || now < motionSample || now - motionSample >= 1000) {
            reduced = Studio.eco();
            motionSample = now;
        }
        return !reduced;
    }

    public static View preview(Context context) {
        View sample = new View(context) {
            private final Paint icon = new Paint(Paint.ANTI_ALIAS_FLAG);
            @Override protected void onMeasure(int width, int height) {
                setMeasuredDimension(MeasureSpec.getSize(width), resolveSize(getMinimumHeight(), height));
            }
            @Override protected void onDraw(Canvas canvas) {
                float d = getResources().getDisplayMetrics().density;
                float x = getWidth() * .5f, y = getHeight() * .5f;
                icon.setColor(0xff334155);
                canvas.drawCircle(x, y, 23 * d, icon);
                icon.setColor(0xffe2e8f0);
                canvas.drawCircle(x, y - 6 * d, 7 * d, icon);
                canvas.drawRoundRect(x - 12 * d, y + 3 * d, x + 12 * d, y + 14 * d, 6 * d, 6 * d, icon);
                if (drawRing(this, canvas, x, y, 26 * d, null) && isAttachedToWindow()) postInvalidateDelayed(32);
            }
        };
        sample.setMinimumHeight(Math.round(60 * context.getResources().getDisplayMetrics().density));
        sample.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return sample;
    }

    static boolean paintRing(Canvas canvas, float centerX, float centerY, float halfSize,
            float density, int color, boolean animate) {
        float radius = halfSize - density;
        if (radius <= 0f) return false;

        SweepGradient shader = SHADERS[color];
        if (shader == null) {
            int trail = COLORS[color][0];
            shader = new SweepGradient(0f, 0f,
                new int[] { 0, 0, trail & 0x26FFFFFF, trail, COLORS[color][1], 0 },
                new float[] { 0f, 0.64f, 0.71f, 0.92f, 0.975f, 1f });
            SHADERS[color] = shader;
        }
        float angle = animate ? (SystemClock.uptimeMillis() % 3200L) * (360f / 3200f) : 0f;
        int checkpoint = canvas.save();
        try {
            canvas.translate(centerX, centerY);
            canvas.rotate(angle);
            PAINT.setStyle(Paint.Style.STROKE);
            PAINT.setStrokeWidth(1.6f * density);
            PAINT.setShader(shader);
            canvas.drawCircle(0f, 0f, radius, PAINT);
        } finally {
            canvas.restoreToCount(checkpoint);
        }
        return animate;
    }
}
