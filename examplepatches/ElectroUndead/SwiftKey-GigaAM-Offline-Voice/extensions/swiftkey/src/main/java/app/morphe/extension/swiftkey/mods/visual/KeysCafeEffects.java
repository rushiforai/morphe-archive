package app.morphe.extension.swiftkey.mods.visual;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import app.morphe.extension.swiftkey.mods.settings.ModSettings;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Keys Cafe inspired pass-through touch & swipe effects for SwiftKey.
 * <ul>
 *   <li>Hooked directly into {@code KeyboardFrame.dispatchTouchEvent(MotionEvent)}, so effects
 *       trigger strictly on the key grid — never on the top toolbar, candidate strip, or inside
 *       menus/panels (Emoji, Clipboard, GIF, More, Resize, Voice, TextEdit).</li>
 *   <li>All effects render inside {@link UnderKeyBackgroundDrawable} attached to
 *       {@code KeyboardFrame} (or its key-grid view if it holds its own background), strictly
 *       UNDERNEATH the keycaps and clipped to the keyboard bounds.</li>
 *   <li>All radial glows use pre-rendered 64x64 sprite bitmaps with cached {@link ColorFilter}s
 *       and 60 FPS frame coalescing — zero per-frame shader or array allocations.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class KeysCafeEffects {
    public static final String EFFECT_SPARKS = "SPARKS";
    public static final String EFFECT_RIPPLE = "RIPPLE";
    public static final String EFFECT_BUBBLES = "BUBBLES";
    public static final String EFFECT_COMET = "COMET";
    public static final String EFFECT_NEON_GLOW = "NEON_GLOW";
    public static final String EFFECT_WATERCOLOR_WAVE = "WATERCOLOR_WAVE";
    public static final String EFFECT_COLOR_SWEEP = "COLOR_SWEEP";

    public static final String PALETTE_NEON = "NEON";
    public static final String PALETTE_PASTEL = "PASTEL";
    public static final String PALETTE_TUFI = "TUFI";
    public static final String PALETTE_MONOCHROME = "MONOCHROME";
    public static final String PALETTE_MATERIAL = "MATERIAL";

    private static final int MAX_BURSTS = 10;
    private static final int MAX_TRAIL_POINTS = 20;
    private static final long TRAIL_LIFE_MS = 300L;
    private static final long TAP_TINT_HOLD_MS = 520L;
    private static final long FRAME_INTERVAL_MS = 16L;
    private static final int SPRITE_SIZE = 64;

    private static final int[] PALETTE = {
            0xFF22D3EE, 0xFF34D399, 0xFF2DD4BF, 0xFFA78BFA, 0xFFF472B6, 0xFF38BDF8, 0xFFFB7185
    };
    private static final int[] PASTEL_COLORS = {
            0xFF93C5FD, 0xFFA7F3D0, 0xFFC4B5FD, 0xFFFBCFE8, 0xFFFDE68A, 0xFFBAE6FD
    };
    private static final int[] TUFI_COLORS = {
            0xFFA855F7, 0xFF8B5CF6, 0xFFC084FC, 0xFF6366F1, 0xFFE879F9, 0xFF7C3AED
    };
    private static final int[] MONO_COLORS = {
            0xFFFFFFFF, 0xFFE2E8F0, 0xFFCBD5E1, 0xFFF8FAFC
    };

    private static float cachedDensity = -1f;
    private static final SparseArray<ColorFilter> COLOR_FILTER_CACHE = new SparseArray<>(16);
    private static Bitmap softGlowSprite;
    private static Bitmap ringGlowSprite;

    private static float density() {
        if (cachedDensity > 0f) return cachedDensity;
        Resources res = Resources.getSystem();
        float d = (res != null && res.getDisplayMetrics() != null) ? res.getDisplayMetrics().density : 1f;
        cachedDensity = d > 0f ? d : 1f;
        return cachedDensity;
    }

    private static Bitmap getSoftGlowSprite() {
        if (softGlowSprite != null && !softGlowSprite.isRecycled()) return softGlowSprite;
        Bitmap bmp = Bitmap.createBitmap(SPRITE_SIZE, SPRITE_SIZE, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float half = SPRITE_SIZE * 0.5f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(half, half, half,
                new int[]{0xFFFFFFFF, 0x8CFFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.48f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(half, half, half, p);
        softGlowSprite = bmp;
        return bmp;
    }

    private static Bitmap getRingGlowSprite() {
        if (ringGlowSprite != null && !ringGlowSprite.isRecycled()) return ringGlowSprite;
        Bitmap bmp = Bitmap.createBitmap(SPRITE_SIZE, SPRITE_SIZE, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float half = SPRITE_SIZE * 0.5f;
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new RadialGradient(half, half, half,
                new int[]{0x60FFFFFF, 0xFFFFFFFF, 0x00FFFFFF},
                new float[]{0f, 0.62f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(half, half, half, p);
        ringGlowSprite = bmp;
        return bmp;
    }

    private static ColorFilter getTintFilter(int rgb) {
        int key = rgb & 0x00FFFFFF;
        ColorFilter cf = COLOR_FILTER_CACHE.get(key);
        if (cf == null) {
            if (COLOR_FILTER_CACHE.size() >= 32) {
                COLOR_FILTER_CACHE.clear();
            }
            cf = new PorterDuffColorFilter(0xFF000000 | key, PorterDuff.Mode.SRC_IN);
            COLOR_FILTER_CACHE.put(key, cf);
        }
        return cf;
    }

    private static int pickPaletteColor(android.content.Context ctx, int step) {
        String p = ModSettings.keysCafePalette();
        if (PALETTE_PASTEL.equals(p)) return PASTEL_COLORS[step % PASTEL_COLORS.length];
        if (PALETTE_TUFI.equals(p)) return TUFI_COLORS[step % TUFI_COLORS.length];
        if (PALETTE_MONOCHROME.equals(p)) return MONO_COLORS[step % MONO_COLORS.length];
        if (PALETTE_MATERIAL.equals(p) && ctx != null && android.os.Build.VERSION.SDK_INT >= 31) {
            try {
                int[] ids = {
                        android.R.color.system_accent1_300,
                        android.R.color.system_accent2_300,
                        android.R.color.system_accent3_300,
                        android.R.color.system_accent1_200
                };
                return ctx.getColor(ids[step % ids.length]);
            } catch (Throwable ignored) {}
        }
        return PALETTE[step % PALETTE.length];
    }

    private static boolean isUnderKeyEffect(String effect) {
        return EFFECT_NEON_GLOW.equals(effect)
                || EFFECT_WATERCOLOR_WAVE.equals(effect)
                || EFFECT_COLOR_SWEEP.equals(effect);
    }

    private static final Random RNG = new Random();
    private static WeakReference<View> underHostRef = new WeakReference<>(null);
    private static WeakReference<UnderKeyBackgroundDrawable> underDrawableRef = new WeakReference<>(null);
    private static int colorStep = 0;
    private static volatile int lastTapColor = PALETTE[0];
    private static volatile long lastTapTimeMs = 0L;

    private KeysCafeEffects() {}

    /** Patched to return true by KeysCafeEffectsPatch when the Morphe patch is enabled. */
    public static boolean isPatchEnabled() {
        return false;
    }

    /** Most recent Keys Cafe burst color (used by Liquid Glass v2 to tint the pressed keycap). */
    public static int lastTapColor() {
        return lastTapColor;
    }

    /** 0..1 fade factor for the most recent tap tint, or 0 when expired/disabled. */
    public static float lastTapStrength(long nowMs) {
        if (!isPatchEnabled() || !ModSettings.keysCafeEnabled()) return 0f;
        long age = nowMs - lastTapTimeMs;
        if (age < 0L || age >= TAP_TINT_HOLD_MS) return 0f;
        float t = age / (float) TAP_TINT_HOLD_MS;
        return (1f - t) * (1f - t);
    }

    /**
     * Retained as a safe no-op for legacy callers; touch observation is now hooked directly on
     * {@code KeyboardFrame.dispatchTouchEvent} via {@link #onKeyboardFrameTouch(View, MotionEvent)}.
     */
    public static void handleWindowTouch(InputMethodService ims, Window win, MotionEvent ev) {
        // Intentionally empty: window-level touches include top bars and menus.
    }

    /**
     * Strictly pass-through touch observer hooked at index 0 of
     * {@code KeyboardFrame.dispatchTouchEvent(MotionEvent)}.
     */
    public static void onKeyboardFrameTouch(View keyboardFrame, MotionEvent ev) {
        if (keyboardFrame == null || ev == null) return;
        if (!isPatchEnabled() || !ModSettings.keysCafeEnabled()) return;
        if (!keyboardFrame.isShown() || keyboardFrame.getWidth() <= 0 || keyboardFrame.getHeight() <= 0) {
            return;
        }
        try {
            if (hooman.morphe.extension.swiftkey.gigaam.GigaAmVoiceOverlay.isVisible()
                    || app.morphe.extension.swiftkey.mods.editor.TextEditOverlay.isVisible()) {
                return;
            }
        } catch (Throwable ignored) {
        }

        int action = ev.getActionMasked();
        if (action != MotionEvent.ACTION_DOWN
                && action != MotionEvent.ACTION_POINTER_DOWN
                && action != MotionEvent.ACTION_MOVE) {
            return;
        }

        String effect = ModSettings.keysCafeEffect();
        boolean isDown = (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN);
        if (!isDown && !EFFECT_COMET.equals(effect)) {
            return;
        }

        int idx = (action == MotionEvent.ACTION_POINTER_DOWN) ? ev.getActionIndex() : 0;
        if (idx < 0 || idx >= ev.getPointerCount()) return;
        float x = ev.getX(idx);
        float y = ev.getY(idx);
        if (x < 0f || y < 0f || x > keyboardFrame.getWidth() || y > keyboardFrame.getHeight()) {
            return;
        }

        View host = resolveUnderKeyHost(keyboardFrame);
        if (host == null) return;
        if (host != keyboardFrame) {
            x -= host.getLeft();
            y -= host.getTop();
            if (x < 0f || y < 0f || x > host.getWidth() || y > host.getHeight()) {
                return;
            }
        }

        long now = SystemClock.uptimeMillis();
        android.content.Context ctx = keyboardFrame.getContext();

        if (isDown) {
            lastTapColor = pickPaletteColor(ctx, colorStep++);
            lastTapTimeMs = now;
        }

        UnderKeyBackgroundDrawable under = ensureUnderKeyBackground(host);
        if (under == null) return;
        if (isDown) {
            under.addBurst(x, y, now, effect, lastTapColor);
        } else if (action == MotionEvent.ACTION_MOVE && EFFECT_COMET.equals(effect)) {
            under.addTrailPoint(x, y, now, pickPaletteColor(ctx, colorStep++));
        }
    }

    /**
     * Picks the view whose background sits directly behind the keycaps: {@code KeyboardFrame}
     * normally, or its {@code keyboard_frame_keyboard_view} child if that child carries its own
     * background drawable (which would otherwise paint over {@code KeyboardFrame}'s background).
     */
    private static View resolveUnderKeyHost(View keyboardFrame) {
        if (keyboardFrame instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) keyboardFrame;
            View kbView = null;
            try {
                android.content.res.Resources res = keyboardFrame.getResources();
                String pkg = keyboardFrame.getContext() != null ? keyboardFrame.getContext().getPackageName() : null;
                if (res != null && pkg != null) {
                    int id = res.getIdentifier("keyboard_frame_keyboard_view", "id", pkg);
                    if (id != 0) kbView = keyboardFrame.findViewById(id);
                }
            } catch (Throwable ignored) {
            }
            if (kbView != null && kbView.getParent() == vg && kbView.isShown()
                    && kbView.getWidth() > 0 && kbView.getHeight() > 0
                    && kbView.getBackground() != null) {
                return kbView;
            }
        }
        return keyboardFrame;
    }

    private static UnderKeyBackgroundDrawable ensureUnderKeyBackground(View host) {
        if (host == null) return null;
        Drawable current = host.getBackground();
        if (current instanceof UnderKeyBackgroundDrawable) {
            UnderKeyBackgroundDrawable existing = (UnderKeyBackgroundDrawable) current;
            underHostRef = new WeakReference<>(host);
            underDrawableRef = new WeakReference<>(existing);
            return existing;
        }
        View prevHost = underHostRef.get();
        UnderKeyBackgroundDrawable prev = underDrawableRef.get();
        if (prevHost != null && prevHost != host && prev != null && prevHost.getBackground() == prev) {
            try {
                prevHost.setBackground(prev.getDelegate());
            } catch (Throwable ignored) {}
        }
        Drawable base = current != null ? current : new ColorDrawable(Color.TRANSPARENT);
        UnderKeyBackgroundDrawable wrapped = new UnderKeyBackgroundDrawable(base, host, current == null);
        host.setBackground(wrapped);
        underHostRef = new WeakReference<>(host);
        underDrawableRef = new WeakReference<>(wrapped);
        return wrapped;
    }

    private static final class Burst {
        final float x;
        final float y;
        final long startMs;
        final long durationMs;
        final int color;
        final String effect;
        final float[] dx;
        final float[] dy;

        Burst(float x, float y, long startMs, String effect, int color) {
            this.x = x;
            this.y = y;
            this.startMs = startMs;
            this.effect = effect != null ? effect : EFFECT_SPARKS;
            this.color = color;
            float d = density();
            if (EFFECT_BUBBLES.equals(this.effect)) {
                this.durationMs = 540L;
                this.dx = new float[6];
                this.dy = new float[6];
                for (int i = 0; i < 6; i++) {
                    dx[i] = (RNG.nextFloat() - 0.5f) * 56f * d;
                    dy[i] = (40f + RNG.nextFloat() * 52f) * d;
                }
            } else if (EFFECT_SPARKS.equals(this.effect)) {
                this.durationMs = 400L;
                this.dx = new float[8];
                this.dy = new float[8];
                for (int i = 0; i < 8; i++) {
                    double angle = i * (Math.PI * 2.0 / 8.0) + (RNG.nextFloat() - 0.5f) * 0.35f;
                    float speed = (36f + RNG.nextFloat() * 44f) * d;
                    dx[i] = (float) Math.cos(angle) * speed;
                    dy[i] = (float) Math.sin(angle) * speed;
                }
            } else {
                this.durationMs = EFFECT_WATERCOLOR_WAVE.equals(this.effect) ? 720L
                        : (EFFECT_NEON_GLOW.equals(this.effect) || EFFECT_COLOR_SWEEP.equals(this.effect)) ? 640L : 420L;
                this.dx = null;
                this.dy = null;
            }
        }
    }

    private static final class TrailPoint {
        final float x;
        final float y;
        final long timeMs;
        final int color;

        TrailPoint(float x, float y, long timeMs, int color) {
            this.x = x;
            this.y = y;
            this.timeMs = timeMs;
            this.color = color;
        }
    }

    private static int clampAlpha(float a) {
        return Math.max(0, Math.min(255, Math.round(a)));
    }

    private static void drawGlowBurst(Canvas canvas, Paint paint, RectF dst, Burst b, float ease, float fade) {
        float d = density();
        paint.setColorFilter(getTintFilter(b.color));
        if (EFFECT_WATERCOLOR_WAVE.equals(b.effect)) {
            float r = (42f + 125f * ease) * d;
            paint.setAlpha(clampAlpha(fade * 195f));
            dst.set(b.x - r, b.y - r, b.x + r, b.y + r);
            canvas.drawBitmap(getRingGlowSprite(), null, dst, paint);
        } else if (EFFECT_COLOR_SWEEP.equals(b.effect)) {
            float rx = (68f + 190f * ease) * d;
            float ry = (32f + 36f * ease) * d;
            paint.setAlpha(clampAlpha(fade * 205f));
            dst.set(b.x - rx, b.y - ry, b.x + rx, b.y + ry);
            canvas.drawBitmap(getSoftGlowSprite(), null, dst, paint);
        } else {
            // NEON_GLOW: single soft bloom sprite + crisp inner core (both zero-alloc).
            Bitmap sprite = getSoftGlowSprite();
            float outerR = (58f + 78f * ease) * d;
            paint.setAlpha(clampAlpha(fade * 170f));
            dst.set(b.x - outerR, b.y - outerR, b.x + outerR, b.y + outerR);
            canvas.drawBitmap(sprite, null, dst, paint);

            float innerR = (24f + 34f * ease) * d;
            paint.setAlpha(clampAlpha(fade * 210f));
            dst.set(b.x - innerR, b.y - innerR, b.x + innerR, b.y + innerR);
            canvas.drawBitmap(sprite, null, dst, paint);
        }
    }

    /**
     * Background wrapper drawing all Keys Cafe effects strictly UNDERNEATH the keyboard's keycaps
     * and clipped to {@code KeyboardFrame}'s bounds so effects radiate through key gaps and
     * translucent keycaps without ever painting over letters, top bars, or menus.
     */
    private static final class UnderKeyBackgroundDrawable extends DrawableWrapper {
        private final WeakReference<View> hostViewRef;
        private final boolean wasNull;
        private final List<Burst> bursts = new ArrayList<>(MAX_BURSTS);
        private final List<TrailPoint> trail = new ArrayList<>(MAX_TRAIL_POINTS);
        private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF dst = new RectF();
        private boolean frameScheduled;
        private final Runnable frameTick = new Runnable() {
            @Override
            public void run() {
                frameScheduled = false;
                View host = hostViewRef.get();
                if (host != null) {
                    host.invalidate();
                } else {
                    invalidateSelf();
                }
            }
        };

        UnderKeyBackgroundDrawable(Drawable delegate, View host, boolean wasNull) {
            super(delegate);
            this.hostViewRef = new WeakReference<>(host);
            this.wasNull = wasNull;
            strokePaint.setStyle(Paint.Style.STROKE);
            strokePaint.setStrokeCap(Paint.Cap.ROUND);
            strokePaint.setStrokeJoin(Paint.Join.ROUND);
            fillPaint.setStyle(Paint.Style.FILL);
        }

        Drawable getDelegate() {
            return wasNull ? null : getDrawable();
        }

        void addBurst(float x, float y, long now, String effect, int color) {
            if (EFFECT_COMET.equals(effect)) {
                addTrailPoint(x, y, now, color);
                return;
            }
            if (bursts.size() >= MAX_BURSTS) {
                bursts.remove(0);
            }
            bursts.add(new Burst(x, y, now, effect, color));
            scheduleFrame(true);
        }

        void addTrailPoint(float x, float y, long now, int color) {
            if (trail.size() >= MAX_TRAIL_POINTS) {
                trail.remove(0);
            }
            trail.add(new TrailPoint(x, y, now, color));
            scheduleFrame(true);
        }

        private void scheduleFrame(boolean immediate) {
            View host = hostViewRef.get();
            if (host == null) {
                invalidateSelf();
                return;
            }
            if (immediate && !frameScheduled) {
                frameScheduled = true;
                host.postOnAnimation(frameTick);
            } else if (!frameScheduled) {
                frameScheduled = true;
                host.postDelayed(frameTick, FRAME_INTERVAL_MS);
            }
        }

        @Override
        public void draw(Canvas canvas) {
            super.draw(canvas);
            if (!ModSettings.keysCafeEnabled()) {
                bursts.clear();
                trail.clear();
                return;
            }
            if (bursts.isEmpty() && trail.isEmpty()) return;

            long now = SystemClock.uptimeMillis();
            float intensity = ModSettings.keysCafeIntensity();
            float d = density();
            boolean active = false;

            int save = canvas.save();
            android.graphics.Rect bounds = getBounds();
            if (!bounds.isEmpty()) {
                canvas.clipRect(bounds);
            }
            try {
                // 1. Draw bursts strictly underneath the keys
                for (int i = bursts.size() - 1; i >= 0; i--) {
                    Burst b = bursts.get(i);
                    float t = (now - b.startMs) / (float) b.durationMs;
                    if (t >= 1f) {
                        bursts.remove(i);
                        continue;
                    }
                    if (t < 0f) t = 0f;
                    float ease = 1f - (1f - t) * (1f - t);
                    int alpha = clampAlpha((1f - t) * 235f * intensity);
                    int rgb = b.color & 0x00FFFFFF;

                    if (isUnderKeyEffect(b.effect)) {
                        float fade = (1f - t) * (1f - t * 0.45f) * intensity;
                        drawGlowBurst(canvas, bitmapPaint, dst, b, ease, fade);
                    } else if (EFFECT_SPARKS.equals(b.effect) && b.dx != null) {
                        fillPaint.setColor((alpha << 24) | rgb);
                        float gravityY = t * t * 16f * d;
                        float r = Math.max(1.4f, (4.2f - 2.2f * t) * d);
                        for (int p = 0; p < b.dx.length; p++) {
                            float px = b.x + b.dx[p] * ease;
                            float py = b.y + b.dy[p] * ease + gravityY;
                            canvas.drawCircle(px, py, r, fillPaint);
                        }
                    } else if (EFFECT_BUBBLES.equals(b.effect) && b.dx != null) {
                        strokePaint.setColor((alpha << 24) | rgb);
                        strokePaint.setStrokeWidth(2.2f * d);
                        float r = (4.5f + 7.5f * ease) * d;
                        for (int p = 0; p < b.dx.length; p++) {
                            float px = b.x + b.dx[p] * ease;
                            float py = b.y - b.dy[p] * ease;
                            canvas.drawCircle(px, py, r, strokePaint);
                        }
                    } else {
                        // RIPPLE: wide luminous ring expanding underneath surrounding keys
                        float r = (14f + 56f * ease) * d;
                        strokePaint.setColor((alpha << 24) | rgb);
                        strokePaint.setStrokeWidth((4.0f - 2.4f * t) * d);
                        canvas.drawCircle(b.x, b.y, r, strokePaint);
                    }
                    active = true;
                }
                bitmapPaint.setColorFilter(null);
                bitmapPaint.setAlpha(255);

                // 2. Draw comet swipe trail strictly underneath the keys
                for (int i = trail.size() - 1; i >= 0; i--) {
                    if (now - trail.get(i).timeMs >= TRAIL_LIFE_MS) {
                        trail.remove(i);
                    }
                }
                if (trail.size() >= 2) {
                    active = true;
                    for (int i = 1; i < trail.size(); i++) {
                        TrailPoint a = trail.get(i - 1);
                        TrailPoint b = trail.get(i);
                        float life = 1f - (now - b.timeMs) / (float) TRAIL_LIFE_MS;
                        if (life <= 0f) continue;
                        int rgb = b.color & 0x00FFFFFF;
                        // Soft outer backlit halo + crisp glowing core
                        strokePaint.setColor((clampAlpha(life * 95f * intensity) << 24) | rgb);
                        strokePaint.setStrokeWidth((6f + 14f * life) * d);
                        canvas.drawLine(a.x, a.y, b.x, b.y, strokePaint);

                        strokePaint.setColor((clampAlpha(life * 235f * intensity) << 24) | rgb);
                        strokePaint.setStrokeWidth((2.0f + 7.0f * life) * d);
                        canvas.drawLine(a.x, a.y, b.x, b.y, strokePaint);
                    }
                }
            } finally {
                canvas.restoreToCount(save);
            }

            if (active) {
                scheduleFrame(false);
            }
        }
    }
}
