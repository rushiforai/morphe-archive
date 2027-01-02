package dev.abotmaker.ramblerenhancements;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Runtime host attaching Rambler Live Themes & Effects onto Gboard's keyboard window:
 * - Animated scene background wrapped inside .keyboard-base-area.keyboard-outline
 * - Touch-passthrough foreground ViewOverlay (tap ripples/paw prints/buddies/swipe trails)
 * - Keycap surface styling (Translucent Glass & Matte 3D Mechanical beveled keycaps + accent keys)
 * - PressEffectPlayerImpl sound & haptic overrides via zero-allocation procedural engines
 * - Adaptive 60/30fps loop that stops completely on keyboard hide (0% idle battery drain).
 */
public final class RamblerLiveThemesRuntime {
    private static final String KEYBOARD_ROOT_TAG = ".keyboard-base-area.keyboard-outline";
    private static final String FLOATING_ROOT_TAG = ".keyboard-base-area";
    private static final String[] KEY_TOKENS = {
        ".keytop", ".space_bar", ".background-icon.for-mic"
    };

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final RamblerLiveThemeRenderer RENDERER = new RamblerLiveThemeRenderer();

    private static WeakReference<InputMethodService> activeService = new WeakReference<>(null);
    private static WeakReference<View> attachedRoot = new WeakReference<>(null);
    private static Drawable originalRootBg;
    private static LiveBackgroundDrawable liveBgDrawable;
    private static LiveForegroundDrawable liveFgDrawable;
    private static RamblerLiveThemesSettings.Config appliedConfig;

    private static final Map<Drawable, Integer> ORIGINAL_ALPHAS = new IdentityHashMap<>();
    private static final Map<View, Drawable> ORIGINAL_SURFACE_BGS = new IdentityHashMap<>();
    private static final Map<View, Drawable> ORIGINAL_KEY_BGS = new IdentityHashMap<>();
    private static final Map<TextView, ColorStateList> ORIGINAL_TEXT_COLORS = new IdentityHashMap<>();
    private static final Map<ImageView, ColorStateList> ORIGINAL_IMG_TINTS = new IdentityHashMap<>();
    private static final Map<ImageView, Integer> ORIGINAL_IMG_ALPHAS = new IdentityHashMap<>();
    private static final Map<ImageView, Boolean> COLOR_FILTERED_IMGS = new IdentityHashMap<>();
    private static final int[] TMP_ROOT_LOC = new int[2];
    private static final int[] TMP_VIEW_LOC = new int[2];
    private static final RectF TMP_SPACE_RECT = new RectF();
    private static long lastPreDrawCheckMs;

    private static boolean inputVisible;
    private static boolean frameLoopScheduled;
    private static boolean restyleRefreshPosted;
    private static int lastRootW, lastRootH;
    private static boolean hasLastTouch;
    private static boolean fingerDown;
    private static float lastTouchRootX, lastTouchRootY;
    private static long lastTouchMs;
    private static long lastTouchVisualTapMs = -10_000L;
    private static boolean lastTouchUpgradedByKeyCode;
    private static int sampledThemeAccent = Color.rgb(0xE8, 0xED, 0xF2);
    private static boolean sampledThemeDark = true;
    private static boolean hasSampledTheme;
    private static long lastThemeSampleMs;
    private static final float[] TMP_HSV = new float[3];

    private static final ViewTreeObserver.OnPreDrawListener PRE_DRAW_GUARD = RamblerLiveThemesRuntime::onPreDrawGuard;
    private static final Runnable FALLBACK_RETRY_1 = RamblerLiveThemesRuntime::runFallbackRetry;
    private static final Runnable FALLBACK_RETRY_2 = RamblerLiveThemesRuntime::runFallbackRetry;
    private static final Runnable FALLBACK_RETRY_3 = RamblerLiveThemesRuntime::runFallbackRetry;
    private static final Runnable RESTYLE_REFRESH = () -> {
        restyleRefreshPosted = false;
        if (!inputVisible) return;
        View root = attachedRoot.get();
        if (root == null || !root.isAttachedToWindow()) return;
        RamblerLiveThemesSettings.Config cfg = RamblerLiveThemesSettings.readConfig(root.getContext());
        if (!RamblerDynamicConfig.FEATURE_LIVE_THEMES || !cfg.enabled || !cfg.hasVisualLayer()) {
            detachInternal();
            return;
        }
        syncDrawableBounds(root);
        restyleRoot(root, cfg);
    };

    private static boolean onPreDrawGuard() {
        if (!inputVisible) return true;
        long now = SystemClock.uptimeMillis();
        if ((now - lastPreDrawCheckMs) < 140L) return true;
        lastPreDrawCheckMs = now;
        View root = attachedRoot.get();
        RamblerLiveThemesSettings.Config cfg = appliedConfig;
        if (root != null && cfg != null && cfg.enabled) {
            if (ensureLiveBackgroundWrapped(root, cfg)) {
                restyleRoot(root, cfg);
            } else if (cfg.drawsCustomDeck() || !"stock".equals(cfg.surface)) {
                refreshStyleWalk(root, cfg);
            }
        }
        return true;
    }

    private static void refreshStyleWalk(View root, RamblerLiveThemesSettings.Config cfg) {
        if (ensureLiveBackgroundWrapped(root, cfg)) {
            restyleRoot(root, cfg);
            return;
        }
        if ("stock".equals(cfg.surface) && "none".equals(cfg.scene)) return;
        int accent = resolveRuntimeAccent(cfg);
        float density = root.getResources().getDisplayMetrics().density;
        int keyAlpha = Math.max(38, Math.min(255, Math.round(cfg.keyOpacity * 2.55f)));
        int surfaceAlpha = cfg.drawsCustomDeck() ? 0 : 255;
        boolean changed = applyStyleWalk(root, root, cfg, keyAlpha, surfaceAlpha, accent, density,
                false, false, false, false, cfg.hashCode());
        if (changed) {
            root.invalidate();
            if (liveBgDrawable != null) liveBgDrawable.invalidateSelf();
        }
    }
    private static final View.OnLayoutChangeListener ROOT_LAYOUT_LISTENER =
            (v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                if (!inputVisible || v != attachedRoot.get()) return;
                syncDrawableBounds(v);
                int newW = right - left;
                int newH = bottom - top;
                boolean boundsChanged = left != oldLeft || top != oldTop || right != oldRight || bottom != oldBottom;
                if (newW > 0 && newH > 0 && (boundsChanged || newW != lastRootW || newH != lastRootH)) {
                    lastRootW = newW;
                    lastRootH = newH;
                    if (!restyleRefreshPosted) {
                        restyleRefreshPosted = true;
                        MAIN.post(RESTYLE_REFRESH);
                    }
                }
            };

    private static final Runnable FRAME_TICK = () -> {
        frameLoopScheduled = false;
        if (!inputVisible) return;
        View root = attachedRoot.get();
        if (root == null || !root.isAttachedToWindow()) {
            detachInternal();
            return;
        }
        Context ctx = root.getContext();
        RamblerLiveThemesSettings.Config cfg = RamblerLiveThemesSettings.readConfig(ctx);
        if (!RamblerDynamicConfig.FEATURE_LIVE_THEMES || !cfg.enabled || !cfg.hasVisualLayer()) {
            detachInternal();
            return;
        }
        syncDrawableBounds(root);
        if (!cfg.equals(appliedConfig) || ensureLiveBackgroundWrapped(root, cfg)) {
            restyleRoot(root, cfg);
        }
        root.invalidate();
        if (liveBgDrawable != null) liveBgDrawable.invalidateSelf();
        if (liveFgDrawable != null) liveFgDrawable.invalidateSelf();
        scheduleNextFrame(ctx, cfg);
    };

    private RamblerLiveThemesRuntime() {}

    public static void invalidateSettingsCache() {
        RamblerLiveThemesSettings.invalidateCache();
        if (inputVisible) {
            MAIN.post(() -> {
                InputMethodService ims = activeService.get();
                if (ims != null && inputVisible) attachOrRefresh(ims);
            });
        }
    }

    public static void onInputViewStarted(InputMethodService ims) {
        try {
            if (ims == null) return;
            activeService = new WeakReference<>(ims);
            inputVisible = true;
            if (!RamblerDynamicConfig.FEATURE_LIVE_THEMES) return;
            RamblerLiveThemesSettings.Config cfg = RamblerLiveThemesSettings.readConfig(ims);
            if (!cfg.enabled || !cfg.hasVisualLayer()) {
                detachInternal();
                return;
            }
            cancelFallbackRetries();
            MAIN.post(() -> {
                if (inputVisible && activeService.get() == ims) attachOrRefresh(ims);
            });
            MAIN.postDelayed(FALLBACK_RETRY_1, 80L);
            MAIN.postDelayed(FALLBACK_RETRY_2, 220L);
            MAIN.postDelayed(FALLBACK_RETRY_3, 420L);
        } catch (Throwable ignored) {}
    }

    public static void onInputWindowHidden() {
        inputVisible = false;
        fingerDown = false;
        cancelFrameLoop();
        cancelFallbackRetries();
        try {
            View root = attachedRoot.get();
            if (root != null) RENDERER.clearTransientEffects();
        } catch (Throwable ignored) {}
    }

    public static void onInputViewFinished() {
        inputVisible = false;
        cancelFrameLoop();
        cancelFallbackRetries();
        detachInternal();
    }

    /**
     * Passive touch observer called from SoftKeyboardView.dispatchTouchEvent.
     * NEVER swallows or modifies events so glide typing and key popups stay stock.
     */
    public static void onKeyboardTouchEvent(View keyboardView, MotionEvent event) {
        try {
            if (!RamblerDynamicConfig.FEATURE_LIVE_THEMES || keyboardView == null || event == null) return;
            View root = attachedRoot.get();
            if (root == null) return;
            RamblerLiveThemesSettings.Config cfg = RamblerLiveThemesSettings.readConfig(keyboardView.getContext());
            if (!cfg.enabled || !cfg.hasVisualLayer()) return;

            keyboardView.getLocationInWindow(TMP_VIEW_LOC);
            root.getLocationInWindow(TMP_ROOT_LOC);
            float dx = TMP_VIEW_LOC[0] - TMP_ROOT_LOC[0];
            float dy = TMP_VIEW_LOC[1] - TMP_ROOT_LOC[1];
            int action = event.getActionMasked();
            long now = SystemClock.uptimeMillis();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                int pi = event.getActionIndex();
                lastTouchRootX = event.getX(pi) + dx;
                lastTouchRootY = event.getY(pi) + dy;
                lastTouchMs = now;
                hasLastTouch = true;
                fingerDown = true;
                lastTouchVisualTapMs = now;
                lastTouchUpgradedByKeyCode = false;
                RENDERER.setDensity(keyboardView.getResources().getDisplayMetrics().density);
                RENDERER.onTap(lastTouchRootX, lastTouchRootY, 0, now);
                kickFrameLoop(root.getContext(), cfg);
            } else if (action == MotionEvent.ACTION_MOVE && event.getPointerCount() >= 1) {
                lastTouchRootX = event.getX(0) + dx;
                lastTouchRootY = event.getY(0) + dy;
                lastTouchMs = now;
                hasLastTouch = true;
                if (cfg.swipeTrail) {
                    RENDERER.onSwipeMove(lastTouchRootX, lastTouchRootY, now);
                    kickFrameLoop(root.getContext(), cfg);
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                fingerDown = false;
            }
        } catch (Throwable ignored) {}
    }

    /**
     * Hooked into PressEffectPlayerImpl.g(View, int).
     * Triggers visual reaction at exact tapped key coordinates and plays custom SoundPool pack.
     * Returns true if stock AudioManager.playSoundEffect should be skipped.
     */
    public static boolean onPressEffectSound(Object player, View view, int keyCode) {
        try {
            if (!RamblerDynamicConfig.FEATURE_LIVE_THEMES) return false;
            Context ctx = view != null ? view.getContext() : (activeService.get() != null ? activeService.get() : null);
            if (ctx == null) return false;
            RamblerLiveThemesSettings.Config cfg = RamblerLiveThemesSettings.readConfig(ctx);
            if (!cfg.enabled) return false;

            long now = SystemClock.uptimeMillis();
            View root = attachedRoot.get();
            if (root == null) {
                InputMethodService ims = activeService.get();
                if (ims != null && inputVisible) {
                    attachOrRefresh(ims);
                    root = attachedRoot.get();
                }
            }
            int effectiveKeyCode = (keyCode == 67 || keyCode == -10005 || isDeleteViewOrParent(view)) ? 67 : keyCode;
            if (root != null && cfg.hasVisualLayer()) {
                float tx, ty;
                if (hasLastTouch && (fingerDown || (now - lastTouchMs) < 180L)) {
                    tx = lastTouchRootX;
                    ty = lastTouchRootY;
                } else if (view != null) {
                    view.getLocationInWindow(TMP_VIEW_LOC);
                    root.getLocationInWindow(TMP_ROOT_LOC);
                    tx = (TMP_VIEW_LOC[0] - TMP_ROOT_LOC[0]) + view.getWidth() * 0.5f;
                    ty = (TMP_VIEW_LOC[1] - TMP_ROOT_LOC[1]) + view.getHeight() * 0.5f;
                } else {
                    tx = root.getWidth() * 0.5f;
                    ty = root.getHeight() * 0.5f;
                }
                RENDERER.setDensity(ctx.getResources().getDisplayMetrics().density);
                if (!lastTouchUpgradedByKeyCode && (now - lastTouchVisualTapMs) >= 0L && (now - lastTouchVisualTapMs) <= 120L) {
                    lastTouchUpgradedByKeyCode = true;
                    RENDERER.upgradeRecentTapKeyCode(effectiveKeyCode, now);
                } else {
                    RENDERER.onTap(tx, ty, effectiveKeyCode, now);
                }
                kickFrameLoop(ctx, cfg);
            }
            return RamblerLiveThemeSoundEngine.playKeySound(ctx, cfg, effectiveKeyCode);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Hooked into PressEffectPlayerImpl.d(View, int).
     * Returns true if stock haptic tap should be skipped.
     */
    public static boolean onPressEffectHaptic(Object player, View view, int tapType) {
        try {
            if (!RamblerDynamicConfig.FEATURE_LIVE_THEMES || tapType != 0) return false;
            Context ctx = view != null ? view.getContext() : (activeService.get() != null ? activeService.get() : null);
            if (ctx == null) return false;
            RamblerLiveThemesSettings.Config cfg = RamblerLiveThemesSettings.readConfig(ctx);
            if (!cfg.enabled) return false;
            return RamblerLiveThemeHapticsEngine.playKeyHaptic(ctx, cfg, 0);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean attachToRootForTesting(View root, RamblerLiveThemesSettings.Config cfg) {
        if (root == null || cfg == null) return false;
        inputVisible = true;
        RENDERER.setDensity(root.getResources().getDisplayMetrics().density);
        if (!cfg.enabled || !cfg.hasVisualLayer()) {
            detachInternal();
            return false;
        }
        attachToRoot(root);
        restyleRoot(root, cfg);
        return true;
    }

    static Rect getForegroundBoundsForTesting() {
        return liveFgDrawable != null ? new Rect(liveFgDrawable.getBounds()) : null;
    }

    static boolean isAttachedForTesting() {
        return attachedRoot.get() != null;
    }

    static boolean isFrameLoopScheduledForTesting() {
        return frameLoopScheduled;
    }

    static void refreshStylesForTesting() {
        View root = attachedRoot.get();
        RamblerLiveThemesSettings.Config cfg = appliedConfig;
        if (root != null && cfg != null && cfg.enabled) {
            if (ensureLiveBackgroundWrapped(root, cfg)) {
                restyleRoot(root, cfg);
            } else if (cfg.drawsCustomDeck() || !"stock".equals(cfg.surface)) {
                refreshStyleWalk(root, cfg);
            }
        }
    }

    static int getSampledThemeAccentForTesting() {
        return sampledThemeAccent;
    }

    static boolean isSampledThemeDarkForTesting() {
        return sampledThemeDark;
    }

    static RamblerLiveThemeRenderer getRendererForTesting() {
        return RENDERER;
    }

    static void attachOrRefresh(InputMethodService ims) {
        if (ims == null) return;
        Window w = ims.getWindow() != null ? ims.getWindow().getWindow() : null;
        View decor = w != null ? w.getDecorView() : null;
        if (decor == null) return;
        RamblerLiveThemesSettings.Config cfg = RamblerLiveThemesSettings.readConfig(ims);
        if (!RamblerDynamicConfig.FEATURE_LIVE_THEMES || !cfg.enabled || !cfg.hasVisualLayer()) {
            detachInternal();
            return;
        }
        View root = findKeyboardRoot(decor);
        if (root == null) return;
        RENDERER.setDensity(ims.getResources().getDisplayMetrics().density);
        attachToRoot(root);
        restyleRoot(root, cfg);
        kickFrameLoop(ims, cfg);
    }

    private static void attachToRoot(View root) {
        if (attachedRoot.get() != root) {
            detachInternal();
            originalRootBg = root.getBackground();
            liveBgDrawable = new LiveBackgroundDrawable(originalRootBg, root);
            liveFgDrawable = new LiveForegroundDrawable(root);
            root.setBackground(liveBgDrawable);
            try { root.getOverlay().add(liveFgDrawable); } catch (Throwable ignored) {}
            root.addOnLayoutChangeListener(ROOT_LAYOUT_LISTENER);
            try {
                ViewTreeObserver vto = root.getViewTreeObserver();
                if (vto != null && vto.isAlive()) vto.addOnPreDrawListener(PRE_DRAW_GUARD);
            } catch (Throwable ignored) {}
            attachedRoot = new WeakReference<>(root);
            lastRootW = root.getWidth();
            lastRootH = root.getHeight();
        }
        syncDrawableBounds(root);
    }

    private static void syncDrawableBounds(View root) {
        if (root == null) return;
        int w = root.getWidth();
        int h = root.getHeight();
        if (w <= 0 || h <= 0) return;
        if (liveBgDrawable != null) {
            Rect b = liveBgDrawable.getBounds();
            if (b.left != 0 || b.top != 0 || b.right != w || b.bottom != h) {
                liveBgDrawable.setBounds(0, 0, w, h);
            }
        }
        if (liveFgDrawable != null) {
            Rect b = liveFgDrawable.getBounds();
            if (b.left != 0 || b.top != 0 || b.right != w || b.bottom != h) {
                liveFgDrawable.setBounds(0, 0, w, h);
            }
        }
    }

    private static boolean ensureLiveBackgroundWrapped(View root, RamblerLiveThemesSettings.Config cfg) {
        if (root == null) return false;
        Drawable cur = root.getBackground();
        if (cur != liveBgDrawable) {
            originalRootBg = cur;
            liveBgDrawable = new LiveBackgroundDrawable(originalRootBg, root);
            liveBgDrawable.setConfig(cfg);
            root.setBackground(liveBgDrawable);
            syncDrawableBounds(root);
            return true;
        }
        if (liveBgDrawable != null) liveBgDrawable.setConfig(cfg);
        return false;
    }

    private static int resolveRuntimeAccent(RamblerLiveThemesSettings.Config cfg) {
        return (cfg.usesKeyboardThemeColor() && hasSampledTheme) ? sampledThemeAccent : cfg.resolvedAccentArgb();
    }

    private static void sampleUnderlyingTheme(View root) {
        if (root == null) return;
        try {
            Integer rootBgColor = extractColorIncludingBitmap(originalRootBg, 0);
            ThemeSample sample = new ThemeSample();
            sample.surfaceColor = rootBgColor;
            sample.surfaceDepth = rootBgColor != null ? 0 : -1;
            int rw = root.getWidth() > 0 ? root.getWidth() : root.getMeasuredWidth();
            int rh = root.getHeight() > 0 ? root.getHeight() : root.getMeasuredHeight();
            collectThemeSample(root, root, rw, rh, 0, sample);
            boolean dark = sample.surfaceColor != null
                    ? RamblerKeyboardThemeSampler.isDarkColor(sample.surfaceColor)
                    : RamblerWaveformPrimitives.isDarkMode(root.getContext());
            int surface = sample.surfaceColor != null
                    ? (0xFF000000 | sample.surfaceColor)
                    : (dark ? 0xFF1E2025 : 0xFFF4F6FA);

            int tapAccent;
            if (sample.actionAccentColor != null) {
                tapAccent = ensureContrastColor(0xFF000000 | sample.actionAccentColor, surface, dark, 3.0);
            } else {
                Color.colorToHSV(surface, TMP_HSV);
                if (sample.surfaceColor != null && TMP_HSV[1] >= 0.12f) {
                    TMP_HSV[1] = Math.max(0.45f, Math.min(0.85f, TMP_HSV[1] * 1.5f));
                    TMP_HSV[2] = dark ? 0.94f : 0.72f;
                    tapAccent = ensureContrastColor(Color.HSVToColor(TMP_HSV), surface, dark, 3.0);
                } else if (sample.neutralFgColor != null
                        && RamblerKeyboardThemeSampler.contrastRatio(sample.neutralFgColor, surface) >= 3.5) {
                    tapAccent = 0xFF000000 | sample.neutralFgColor;
                } else {
                    tapAccent = dark ? Color.rgb(0xE4, 0xE9, 0xF0) : Color.rgb(0x36, 0x3D, 0x48);
                }
            }
            sampledThemeDark = dark;
            sampledThemeAccent = tapAccent;
            hasSampledTheme = true;
            lastThemeSampleMs = SystemClock.uptimeMillis();
            RENDERER.setDynamicThemeAccent(tapAccent);
        } catch (Throwable ignored) {}
    }

    private static final class ThemeSample {
        Integer surfaceColor;
        int surfaceDepth = -1;
        Integer actionAccentColor;
        float bestAccentScore;
        Integer neutralFgColor;
        int visited;
    }

    private static void collectThemeSample(View v, View root, int rw, int rh, int depth, ThemeSample out) {
        if (v == null || depth > 10 || out.visited >= 256 || v.getVisibility() != View.VISIBLE) return;
        out.visited++;
        String tag = v.getTag() instanceof String s ? s : "";
        Drawable bg = v == root ? originalRootBg : v.getBackground();
        Integer bgCol = (bg instanceof LiveBackgroundDrawable || bg instanceof TransparentSurfaceDrawable
                || bg instanceof LiveKeyDrawable) ? null : extractColorIncludingBitmap(bg, 0);
        boolean isDeck = v == root || isSurfaceAreaTag(tag)
                || (rw > 0 && rh > 0 && v.getWidth() >= rw * 0.85f && v.getHeight() >= rh * 0.14f);
        if (bgCol != null && Color.alpha(bgCol) >= 100) {
            if (isDeck) {
                if (out.surfaceColor == null || depth >= out.surfaceDepth) {
                    out.surfaceColor = bgCol;
                    out.surfaceDepth = depth;
                }
            } else {
                Color.colorToHSV(0xFF000000 | bgCol, TMP_HSV);
                boolean isAction = tag.contains(".for-action-key") || tag.contains(".background-icon.for-action-key");
                if (TMP_HSV[1] >= 0.22f && TMP_HSV[2] >= 0.22f) {
                    float score = TMP_HSV[1] * (0.55f + 0.45f * TMP_HSV[2]) + (isAction ? 1.0f : 0f);
                    if (score > out.bestAccentScore) {
                        out.bestAccentScore = score;
                        out.actionAccentColor = bgCol;
                    }
                }
            }
        }
        if (v instanceof ImageView img) {
            if (tag.contains(".for-action-key") || tag.contains(".background-icon.for-action-key")) {
                ColorStateList tint = img.getImageTintList();
                if (tint != null && Color.alpha(tint.getDefaultColor()) >= 128) {
                    int tc = 0xFF000000 | tint.getDefaultColor();
                    Color.colorToHSV(tc, TMP_HSV);
                    if (TMP_HSV[1] >= 0.22f && TMP_HSV[2] >= 0.22f) {
                        float score = TMP_HSV[1] * (0.55f + 0.45f * TMP_HSV[2]) + 1.1f;
                        if (score > out.bestAccentScore) {
                            out.bestAccentScore = score;
                            out.actionAccentColor = tc;
                        }
                    }
                }
            } else if (isFullDeckBackgroundImage(img, root, tag)) {
                Integer imgCol = extractColorIncludingBitmap(img.getDrawable(), 0);
                if (imgCol != null && Color.alpha(imgCol) >= 128 && depth >= out.surfaceDepth) {
                    out.surfaceColor = imgCol;
                    out.surfaceDepth = depth;
                }
            }
        } else if (v instanceof TextView tv && !(v instanceof EditText) && out.neutralFgColor == null) {
            int tc = tv.getCurrentTextColor();
            if (Color.alpha(tc) >= 128) out.neutralFgColor = 0xFF000000 | tc;
        }
        if (v instanceof ViewGroup g && depth < 10) {
            for (int i = 0; i < g.getChildCount() && out.visited < 256; i++) {
                collectThemeSample(g.getChildAt(i), root, rw, rh, depth + 1, out);
            }
        }
    }

    private static int ensureContrastColor(int color, int bg, boolean darkBg, double minRatio) {
        int cur = 0xFF000000 | color;
        if (RamblerKeyboardThemeSampler.contrastRatio(cur, bg) >= minRatio) return cur;
        Color.colorToHSV(cur, TMP_HSV);
        for (int step = 0; step < 8; step++) {
            if (darkBg) {
                TMP_HSV[2] = Math.min(1f, TMP_HSV[2] + 0.08f);
                TMP_HSV[1] = Math.max(0.15f, TMP_HSV[1] - 0.05f);
            } else {
                TMP_HSV[2] = Math.max(0.22f, TMP_HSV[2] - 0.08f);
            }
            cur = Color.HSVToColor(TMP_HSV);
            if (RamblerKeyboardThemeSampler.contrastRatio(cur, bg) >= minRatio) return cur;
        }
        return cur;
    }

    private static Integer extractColorIncludingBitmap(Drawable d, int depth) {
        if (d == null || depth > 4) return null;
        if (d instanceof ColorDrawable cd) return Color.alpha(cd.getColor()) >= 64 ? cd.getColor() : null;
        if (d instanceof GradientDrawable gd) {
            ColorStateList csl = gd.getColor();
            if (csl != null && Color.alpha(csl.getDefaultColor()) >= 64) return csl.getDefaultColor();
            int[] cols = gd.getColors();
            if (cols != null && cols.length > 0 && Color.alpha(cols[0]) >= 64) return cols[0];
            return null;
        }
        if (d instanceof LayerDrawable ld) {
            for (int i = ld.getNumberOfLayers() - 1; i >= 0; i--) {
                Integer c = extractColorIncludingBitmap(ld.getDrawable(i), depth + 1);
                if (c != null) return c;
            }
            return null;
        }
        if (d instanceof DrawableWrapper dw) return extractColorIncludingBitmap(dw.getDrawable(), depth + 1);
        if (d instanceof BitmapDrawable bd) {
            try {
                Bitmap bmp = bd.getBitmap();
                if (bmp != null && !bmp.isRecycled() && bmp.getWidth() > 0 && bmp.getHeight() > 0) {
                    int w = bmp.getWidth(), h = bmp.getHeight();
                    int[] pts = {
                        bmp.getPixel(w / 2, h / 2),
                        bmp.getPixel(w / 4, h / 4),
                        bmp.getPixel((w * 3) / 4, h / 4),
                        bmp.getPixel(w / 4, (h * 3) / 4),
                        bmp.getPixel((w * 3) / 4, (h * 3) / 4)
                    };
                    long sr = 0, sg = 0, sb = 0, cnt = 0;
                    for (int p : pts) {
                        if (Color.alpha(p) >= 128) {
                            sr += Color.red(p); sg += Color.green(p); sb += Color.blue(p); cnt++;
                        }
                    }
                    if (cnt > 0) return Color.rgb((int) (sr / cnt), (int) (sg / cnt), (int) (sb / cnt));
                }
            } catch (Throwable ignored) {}
            return null;
        }
        Drawable cur = d.getCurrent();
        return (cur != null && cur != d) ? extractColorIncludingBitmap(cur, depth + 1) : null;
    }

    private static void restyleRoot(View root, RamblerLiveThemesSettings.Config cfg) {
        restoreStylesOnly();
        ensureLiveBackgroundWrapped(root, cfg);
        sampleUnderlyingTheme(root);
        appliedConfig = cfg;
        if (liveBgDrawable != null) liveBgDrawable.setConfig(cfg);
        if (liveFgDrawable != null) liveFgDrawable.setConfig(cfg);
        syncDrawableBounds(root);
        if ("stock".equals(cfg.surface) && "none".equals(cfg.scene)) return;

        int accent = resolveRuntimeAccent(cfg);
        float density = root.getResources().getDisplayMetrics().density;
        int keyAlpha = Math.max(38, Math.min(255, Math.round(cfg.keyOpacity * 2.55f)));
        int surfaceAlpha = cfg.drawsCustomDeck() ? 0 : 255;

        applyStyleWalk(root, root, cfg, keyAlpha, surfaceAlpha, accent, density, false, false, false, false, cfg.hashCode());
    }

    private static boolean applyStyleWalk(View v, View root, RamblerLiveThemesSettings.Config cfg,
            int keyAlpha, int surfaceAlpha, int accent, float density,
            boolean inHeaderArea, boolean inKeycap, boolean inAccentKey, boolean keycapHasOpaqueBg, int cfgHash) {
        if (v == null) return false;
        boolean changed = false;
        String tagStr = v.getTag() instanceof String s ? s : "";
        boolean isDel = isDeleteKey(v) || (v.getParent() instanceof View pv && isDeleteKey(pv));
        boolean isHeaderNode = tagStr.contains(".keyboard-header-area") || tagStr.startsWith(".candidates-area");
        boolean nextInHeader = inHeaderArea || isHeaderNode;
        boolean nextInKeycap = inKeycap;
        boolean nextInAccent = inAccentKey;
        boolean nextKeycapOpaque = keycapHasOpaqueBg;
        boolean isSpacebar = tagStr.contains(".space_bar");
        boolean borderless = cfg.isBorderlessSurface();
        boolean lightScene = cfg.isLightSceneOrDeck();
        boolean effectiveLightHeader = ("none".equals(cfg.scene) && borderless) ? !sampledThemeDark : lightScene;
        boolean lightKeycaps = borderless ? ("none".equals(cfg.scene) ? !sampledThemeDark : lightScene) : cfg.isLightSurface();
        int headerFg = effectiveLightHeader ? Color.rgb(0x1B, 0x1E, 0x24) : Color.rgb(0xF4, 0xF7, 0xFA);
        int keycapFg = lightKeycaps ? Color.rgb(0x1B, 0x1E, 0x24) : Color.rgb(0xF4, 0xF7, 0xFA);
        int keycapSubFg = lightKeycaps ? Color.argb(175, 0x1B, 0x1E, 0x24) : Color.argb(185, 0xD4, 0xE2, 0xEC);
        int accentFg = RamblerKeyboardThemeSampler.contrastRatio(Color.WHITE, accent) >= 1.85
                ? Color.WHITE : Color.rgb(0x14, 0x16, 0x1B);

        if (!tagStr.isEmpty()) {
            if (isSpacebar && v.getWidth() > 0 && v.getHeight() > 0) {
                v.getLocationInWindow(TMP_VIEW_LOC);
                root.getLocationInWindow(TMP_ROOT_LOC);
                TMP_SPACE_RECT.set(
                        TMP_VIEW_LOC[0] - TMP_ROOT_LOC[0],
                        TMP_VIEW_LOC[1] - TMP_ROOT_LOC[1],
                        TMP_VIEW_LOC[0] - TMP_ROOT_LOC[0] + v.getWidth(),
                        TMP_VIEW_LOC[1] - TMP_ROOT_LOC[1] + v.getHeight());
                RENDERER.setSpacebarRect(TMP_SPACE_RECT);
            }
            if ((isSurfaceAreaTag(tagStr) && v != root)
                    || (surfaceAlpha == 0 && isFullDeckBackgroundContainer(v, root, tagStr, inKeycap))) {
                int targetAlpha = tagStr.startsWith(".access-point-menu-icon") && !"stock".equals(cfg.surface) ? 0 : surfaceAlpha;
                if (targetAlpha == 0) {
                    changed |= clearSurfaceBackgroundIfNeeded(v);
                } else {
                    changed |= zeroOrSetBackgroundAlpha(v, v.getBackground(), targetAlpha);
                }
            }
            if (isStockPillBackgroundTag(tagStr)) {
                if (v instanceof ImageView img) {
                    if (!ORIGINAL_IMG_ALPHAS.containsKey(img)) {
                        ORIGINAL_IMG_ALPHAS.put(img, img.getImageAlpha());
                    }
                    if (img.getImageAlpha() != 0) {
                        img.setImageAlpha(0);
                        changed = true;
                    }
                }
                changed |= zeroOrSetBackgroundAlpha(v, v.getBackground(), 0);
            } else if (isActionOrActiveModKey(v, tagStr, isDel)) {
                nextInAccent = true;
                if (!"stock".equals(cfg.surface)) {
                    boolean ownKeycapTarget = !tagStr.isEmpty() && (tagStr.startsWith(".keytop") || isDeleteKey(v));
                    if (!inKeycap && ownKeycapTarget && (tagStr.startsWith(".keytop") || v.getBackground() != null)) {
                        changed |= applySurfaceDrawableIfNeeded(v, cfg, accent, accent, true, false, keyAlpha, lightKeycaps, density, cfgHash);
                        nextInKeycap = true;
                    } else if (inKeycap) {
                        changed |= zeroInnerBackgroundIfNeeded(v);
                    }
                } else if (!inKeycap) {
                    Integer kb = extractColorIncludingBitmap(v.getBackground(), 0);
                    nextKeycapOpaque = kb != null && Color.alpha(kb) >= 140;
                    nextInKeycap = true;
                }
            } else if (isKeycapTag(tagStr)) {
                if (!"stock".equals(cfg.surface)) {
                    if (!inKeycap) {
                        int face = regularFaceColor(cfg, lightKeycaps);
                        changed |= applySurfaceDrawableIfNeeded(v, cfg, borderless ? accent : face, accent, false, isSpacebar, keyAlpha, lightKeycaps, density, cfgHash);
                        nextInKeycap = true;
                    } else {
                        changed |= zeroInnerBackgroundIfNeeded(v);
                    }
                } else if (!inKeycap) {
                    Integer kb = extractColorIncludingBitmap(v.getBackground(), 0);
                    nextKeycapOpaque = kb != null && Color.alpha(kb) >= 140;
                    nextInKeycap = true;
                }
            }
        } else {
            if (surfaceAlpha == 0 && isFullDeckBackgroundContainer(v, root, tagStr, inKeycap)) {
                changed |= clearSurfaceBackgroundIfNeeded(v);
            }
            if (isDel && !"stock".equals(cfg.surface)) {
                nextInAccent = true;
                if (!inKeycap && v.getBackground() != null) {
                    changed |= applySurfaceDrawableIfNeeded(v, cfg, accent, accent, true, false, keyAlpha, lightKeycaps, density, cfgHash);
                    nextInKeycap = true;
                }
            }
        }

        if (surfaceAlpha == 0 && v instanceof ImageView bgImg && isFullDeckBackgroundImage(bgImg, root, tagStr)) {
            if (!ORIGINAL_IMG_ALPHAS.containsKey(bgImg)) {
                ORIGINAL_IMG_ALPHAS.put(bgImg, bgImg.getImageAlpha());
            }
            if (bgImg.getImageAlpha() != 0) {
                bgImg.setImageAlpha(0);
                changed = true;
            }
        }

        if (!"stock".equals(cfg.surface)) {
            if (v instanceof TextView tv && !(v instanceof EditText)) {
                if (!ORIGINAL_TEXT_COLORS.containsKey(tv)) {
                    ORIGINAL_TEXT_COLORS.put(tv, tv.getTextColors());
                }
                String lowTag = tagStr.toLowerCase();
                boolean isSub = lowTag.contains("sub") || lowTag.contains("hint");
                int color;
                if (nextInAccent) {
                    color = accentFg;
                } else if (nextInHeader && !nextInKeycap) {
                    color = headerFg;
                } else {
                    color = isSub ? keycapSubFg : keycapFg;
                }
                if (tv.getCurrentTextColor() != color) {
                    tv.setTextColor(color);
                }
            } else if (v instanceof ImageView img && shouldTintImageView(tagStr, isDel, nextInHeader)) {
                if (!ORIGINAL_IMG_TINTS.containsKey(img)) {
                    ORIGINAL_IMG_TINTS.put(img, img.getImageTintList());
                }
                int iconColor;
                if (tagStr.contains(".for-mic")) {
                    iconColor = keycapFg;
                } else if (nextInAccent) {
                    iconColor = accentFg;
                } else if (nextInHeader && !nextInKeycap) {
                    iconColor = headerFg;
                } else {
                    iconColor = keycapFg;
                }
                ColorStateList cur = img.getImageTintList();
                if (cur == null || cur.getDefaultColor() != iconColor) {
                    img.setImageTintList(ColorStateList.valueOf(iconColor));
                }
                COLOR_FILTERED_IMGS.put(img, Boolean.TRUE);
                img.setColorFilter(iconColor, PorterDuff.Mode.SRC_IN);
            }
        } else if (cfg.drawsCustomDeck() && !nextKeycapOpaque) {
            int sceneRefBg = lightScene ? 0xFFF2F4F7 : 0xFF141920;
            if (v instanceof TextView tv && !(v instanceof EditText)) {
                if (RamblerKeyboardThemeSampler.contrastRatio(tv.getCurrentTextColor(), sceneRefBg) < 3.5) {
                    if (!ORIGINAL_TEXT_COLORS.containsKey(tv)) {
                        ORIGINAL_TEXT_COLORS.put(tv, tv.getTextColors());
                    }
                    tv.setTextColor(headerFg);
                }
            } else if (v instanceof ImageView img && shouldTintImageView(tagStr, isDel, nextInHeader)) {
                ColorStateList cur = img.getImageTintList();
                if (cur != null && RamblerKeyboardThemeSampler.contrastRatio(cur.getDefaultColor(), sceneRefBg) < 3.5) {
                    if (!ORIGINAL_IMG_TINTS.containsKey(img)) {
                        ORIGINAL_IMG_TINTS.put(img, cur);
                    }
                    img.setImageTintList(ColorStateList.valueOf(headerFg));
                    COLOR_FILTERED_IMGS.put(img, Boolean.TRUE);
                    img.setColorFilter(headerFg, PorterDuff.Mode.SRC_IN);
                }
            }
        }

        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                changed |= applyStyleWalk(g.getChildAt(i), root, cfg, keyAlpha, surfaceAlpha, accent, density,
                        nextInHeader, nextInKeycap, nextInAccent, nextKeycapOpaque, cfgHash);
            }
        }
        return changed;
    }

    private static boolean applySurfaceDrawableIfNeeded(View v, RamblerLiveThemesSettings.Config cfg,
            int faceColor, int accentColor, boolean accentKey, boolean isSpacebar, int keyAlpha, boolean lightKeycaps, float density, int cfgHash) {
        Drawable existing = v.getBackground();
        if (existing instanceof LiveKeyDrawable lkd
                && lkd.configHash() == cfgHash
                && lkd.isAccentKey() == accentKey
                && lkd.isSpacebarKey() == isSpacebar) {
            return false;
        }
        if (!ORIGINAL_KEY_BGS.containsKey(v)) {
            ORIGINAL_KEY_BGS.put(v, existing);
        }
        v.setBackground(createSurfaceDrawable(cfg, faceColor, accentColor, accentKey, isSpacebar, keyAlpha, lightKeycaps, density, cfgHash));
        v.invalidate();
        return true;
    }

    private static Drawable createSurfaceDrawable(RamblerLiveThemesSettings.Config cfg, int faceColor,
            int accentColor, boolean accentKey, boolean isSpacebar, int keyAlpha, boolean lightKeycaps, float density, int cfgHash) {
        if (cfg.isBorderlessSurface()) {
            return new BorderlessKeyDrawable(faceColor, accentKey, isSpacebar, lightKeycaps, density, cfgHash);
        }
        if (cfg.isPastelPillSurface()) {
            return new PastelPillKeyDrawable(faceColor, accentKey, isSpacebar, Math.max(225, keyAlpha), density, cfgHash);
        }
        if (cfg.isAmoledRimSurface()) {
            return new AmoledRimKeyDrawable(faceColor, accentColor, accentKey, isSpacebar, Math.max(220, keyAlpha), density, cfgHash);
        }
        int drawAlpha = accentKey ? Math.min(242, Math.max(198, keyAlpha + 75)) : keyAlpha;
        if (cfg.isMatte3dSurface()) {
            return new Matte3DKeyDrawable(faceColor, accentKey, accentKey ? Math.max(210, keyAlpha) : keyAlpha, density, cfgHash);
        }
        if (cfg.isLiquidLensSurface()) {
            return new LiquidLensKeyDrawable(faceColor, accentKey, drawAlpha, lightKeycaps, density, cfgHash);
        }
        if (cfg.isBrushedMetalSurface()) {
            return new BrushedMetalKeyDrawable(faceColor, accentKey, accentKey ? Math.max(215, keyAlpha) : Math.max(195, keyAlpha), density, cfgHash);
        }
        if (cfg.isRetroBevelSurface()) {
            return new RetroBevelKeyDrawable(faceColor, accentKey, Math.max(225, keyAlpha), density, cfgHash);
        }
        return new GlassKeyDrawable(faceColor, accentKey, drawAlpha, lightKeycaps, density, cfgHash);
    }

    private static int regularFaceColor(RamblerLiveThemesSettings.Config cfg, boolean lightKeycaps) {
        if (cfg.isPastelPillSurface()) return Color.rgb(0xFF, 0xFF, 0xFF);
        if (cfg.isAmoledRimSurface()) return Color.rgb(0x00, 0x00, 0x00);
        if (cfg.isMatte3dSurface()) return lightKeycaps ? Color.rgb(0xF6, 0xF5, 0xF2) : Color.rgb(0x28, 0x29, 0x2E);
        if (cfg.isBrushedMetalSurface()) return Color.rgb(0x36, 0x3B, 0x44);
        if (cfg.isRetroBevelSurface()) return Color.rgb(0xD8, 0xD5, 0xCE);
        if (cfg.isLiquidLensSurface()) return lightKeycaps ? Color.rgb(0xEE, 0xF5, 0xFA) : Color.rgb(0x11, 0x22, 0x30);
        return lightKeycaps ? Color.rgb(0xF4, 0xF7, 0xFA) : Color.rgb(0x0E, 0x1D, 0x24);
    }

    private static boolean clearSurfaceBackgroundIfNeeded(View v) {
        Drawable bg = v.getBackground();
        if (bg == null || bg instanceof TransparentSurfaceDrawable) return false;
        if (!ORIGINAL_SURFACE_BGS.containsKey(v)) {
            ORIGINAL_SURFACE_BGS.put(v, bg);
        }
        v.setBackground(new TransparentSurfaceDrawable(bg));
        v.invalidate();
        return true;
    }

    private static boolean zeroInnerBackgroundIfNeeded(View v) {
        Drawable bg = v.getBackground();
        if (bg != null && !(bg instanceof LiveKeyDrawable)) {
            return zeroOrSetBackgroundAlpha(v, bg, 0);
        }
        return false;
    }

    private static boolean zeroOrSetBackgroundAlpha(View v, Drawable bg, int alpha) {
        Drawable target = unwrapAlphaTarget(bg);
        if (target == null) return false;
        if (!ORIGINAL_ALPHAS.containsKey(target)) {
            ORIGINAL_ALPHAS.put(target, target.getAlpha());
            target.mutate();
        }
        if (target.getAlpha() != alpha) {
            setDrawableAlpha(target, alpha);
            if (v != null) v.invalidate();
            return true;
        }
        return false;
    }

    private static boolean isStockPillBackgroundTag(String tag) {
        return tag.startsWith(".background-icon.for-action-key")
                || tag.startsWith(".background-icon.for-capslock-key")
                || tag.startsWith(".background-icon.for-modifier-key");
    }

    private static boolean isActionOrActiveModKey(View v, String tag, boolean isDel) {
        if (isDel) return true;
        if (tag.startsWith(".keytop") && (tag.contains(".for-action-key")
                || tag.contains(".for-capslock-active")
                || tag.contains(".for-modifier-active"))) {
            return true;
        }
        if (tag.startsWith(".keytop") && (tag.contains(".for-capslock-key-holder")
                || tag.contains(".for-modifier-key-holder"))) {
            return hasActiveModDescendant(v, 2);
        }
        return false;
    }

    private static boolean hasActiveModDescendant(View v, int depth) {
        if (depth <= 0 || !(v instanceof ViewGroup g)) return false;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.getVisibility() != View.VISIBLE) continue;
            if (c.getTag() instanceof String ct
                    && (ct.contains(".for-capslock-active") || ct.contains(".for-modifier-active"))) {
                return true;
            }
            if (hasActiveModDescendant(c, depth - 1)) return true;
        }
        return false;
    }

    private static boolean shouldTintImageView(String tag, boolean isDel, boolean inHeader) {
        if (tag == null) tag = "";
        String low = tag.toLowerCase();
        if (low.contains(".background-icon") || low.contains("voice-animation") || low.contains("voice-ring")
                || low.contains("emoji_view") || low.contains("emoji") || low.contains("sticker")
                || low.contains("gif") || low.contains("avatar") || low.contains("thumbnail")) {
            return false;
        }
        if (isDel || isMonochromeIconTag(tag)) return true;
        return inHeader;
    }

    private static boolean isMonochromeIconTag(String tag) {
        if (tag == null || tag.isEmpty()) return false;
        String low = tag.toLowerCase();
        if (low.contains(".background-icon") || low.contains("emoji") || low.contains("sticker")
                || low.contains("gif") || low.contains("avatar") || low.contains("thumbnail")) {
            return false;
        }
        return tag.equals(".icon") || tag.startsWith(".icon.")
                || tag.contains(".for-access-point-icon")
                || tag.contains(".for-mic")
                || tag.contains(".for-action-key")
                || tag.contains(".for-function-key")
                || tag.contains(".for-header-icon");
    }

    private static boolean isSurfaceAreaTag(String tag) {
        return tag.contains(".keyboard-header-area") || tag.contains(".keyboard-body-area")
                || tag.contains(".keyboard-background") || tag.contains(".expression-keyboard-background")
                || tag.contains(".keyboard-base-area") || tag.contains(".keyboard-body")
                || tag.contains(".keyboard-header")
                || tag.startsWith(".candidates-area") || tag.startsWith(".access-point-menu-icon");
    }

    private static boolean isFullDeckBackgroundContainer(View v, View root, String tagStr, boolean inKeycap) {
        if (v == root || inKeycap || !(v instanceof ViewGroup)) return false;
        if (isKeycapTag(tagStr) || isStockPillBackgroundTag(tagStr)) return false;
        Drawable bg = v.getBackground();
        if (bg == null || bg instanceof TransparentSurfaceDrawable || bg instanceof LiveKeyDrawable) return false;
        int rw = root.getWidth(), rh = root.getHeight();
        return rw > 0 && rh > 0 && v.getWidth() >= rw * 0.85f && v.getHeight() >= rh * 0.14f;
    }

    private static boolean isFullDeckBackgroundImage(ImageView img, View root, String tagStr) {
        if (img == root || shouldTintImageView(tagStr, false, false) || isStockPillBackgroundTag(tagStr)) return false;
        if (tagStr.contains(".keyboard-background") || tagStr.contains(".background-image")) return true;
        int rw = root.getWidth(), rh = root.getHeight();
        return tagStr.isEmpty() && img.getDrawable() != null
                && rw > 0 && rh > 0 && img.getWidth() >= rw * 0.85f && img.getHeight() >= rh * 0.45f;
    }

    private static boolean isDeleteViewOrParent(View v) {
        if (v == null) return false;
        if (isDeleteKey(v)) return true;
        return v.getParent() instanceof View parent && isDeleteKey(parent);
    }

    private static boolean isDeleteKey(View v) {
        CharSequence cd = v.getContentDescription();
        if (cd == null) return false;
        String s = cd.toString().toLowerCase();
        return s.contains("delete") || s.contains("backspace");
    }

    private static boolean isKeycapTag(String tag) {
        if (tag.contains(".for-candidate-key")) return false;
        for (String tok : KEY_TOKENS) {
            if (tag.equals(tok) || tag.startsWith(tok + ".")) return true;
        }
        return false;
    }

    private static Drawable unwrapAlphaTarget(Drawable d) {
        for (int i = 0; i < 12; i++) {
            if (d instanceof DrawableWrapper w) d = w.getDrawable();
            else if (d instanceof RippleDrawable r) {
                Drawable bg = r.findDrawableByLayerId(android.R.id.background);
                if (bg == null || bg == d) return null;
                d = bg;
            } else break;
        }
        return d;
    }

    private static void setDrawableAlpha(Drawable d, int alpha) {
        if (d instanceof ColorDrawable c) {
            c.setColor((c.getColor() & 0x00FFFFFF) | (alpha << 24));
        } else {
            d.setAlpha(alpha);
        }
    }

    private static void restoreStylesOnly() {
        for (Map.Entry<View, Drawable> e : ORIGINAL_SURFACE_BGS.entrySet()) {
            try {
                e.getKey().setBackground(e.getValue());
                e.getKey().invalidate();
            } catch (Throwable ignored) {}
        }
        ORIGINAL_SURFACE_BGS.clear();
        for (Map.Entry<View, Drawable> e : ORIGINAL_KEY_BGS.entrySet()) {
            try { e.getKey().setBackground(e.getValue()); } catch (Throwable ignored) {}
        }
        ORIGINAL_KEY_BGS.clear();
        for (Map.Entry<TextView, ColorStateList> e : ORIGINAL_TEXT_COLORS.entrySet()) {
            try {
                if (e.getValue() != null) e.getKey().setTextColor(e.getValue());
            } catch (Throwable ignored) {}
        }
        ORIGINAL_TEXT_COLORS.clear();
        for (Map.Entry<ImageView, ColorStateList> e : ORIGINAL_IMG_TINTS.entrySet()) {
            try { e.getKey().setImageTintList(e.getValue()); } catch (Throwable ignored) {}
        }
        ORIGINAL_IMG_TINTS.clear();
        for (ImageView img : COLOR_FILTERED_IMGS.keySet()) {
            try { img.clearColorFilter(); } catch (Throwable ignored) {}
        }
        COLOR_FILTERED_IMGS.clear();
        for (Map.Entry<ImageView, Integer> e : ORIGINAL_IMG_ALPHAS.entrySet()) {
            try { e.getKey().setImageAlpha(e.getValue()); } catch (Throwable ignored) {}
        }
        ORIGINAL_IMG_ALPHAS.clear();
        for (Map.Entry<Drawable, Integer> e : ORIGINAL_ALPHAS.entrySet()) {
            try { setDrawableAlpha(e.getKey(), e.getValue()); } catch (Throwable ignored) {}
        }
        ORIGINAL_ALPHAS.clear();
    }

    private static void detachInternal() {
        cancelFrameLoop();
        cancelFallbackRetries();
        restoreStylesOnly();
        View root = attachedRoot.get();
        if (root != null) {
            try { root.removeOnLayoutChangeListener(ROOT_LAYOUT_LISTENER); } catch (Throwable ignored) {}
            try {
                ViewTreeObserver vto = root.getViewTreeObserver();
                if (vto != null && vto.isAlive()) vto.removeOnPreDrawListener(PRE_DRAW_GUARD);
            } catch (Throwable ignored) {}
            if (liveFgDrawable != null) {
                try { root.getOverlay().remove(liveFgDrawable); } catch (Throwable ignored) {}
            }
            if (liveBgDrawable != null && root.getBackground() == liveBgDrawable) {
                try { root.setBackground(originalRootBg); } catch (Throwable ignored) {}
            }
            root.invalidate();
        }
        attachedRoot = new WeakReference<>(null);
        originalRootBg = null;
        liveBgDrawable = null;
        liveFgDrawable = null;
        appliedConfig = null;
        lastRootW = 0;
        lastRootH = 0;
        hasLastTouch = false;
        fingerDown = false;
        lastTouchVisualTapMs = -10_000L;
        lastTouchUpgradedByKeyCode = false;
        hasSampledTheme = false;
        RENDERER.clearDynamicThemeAccent();
    }

    private static void runFallbackRetry() {
        if (!inputVisible) return;
        InputMethodService ims = activeService.get();
        if (ims == null) return;
        View root = attachedRoot.get();
        if (root == null || root.getWidth() <= 0 || root.getHeight() <= 0) {
            attachOrRefresh(ims);
        } else if (appliedConfig != null && appliedConfig.enabled) {
            if (ensureLiveBackgroundWrapped(root, appliedConfig)) {
                restyleRoot(root, appliedConfig);
            } else if (appliedConfig.drawsCustomDeck() || !"stock".equals(appliedConfig.surface)) {
                refreshStyleWalk(root, appliedConfig);
            }
        }
    }

    private static void cancelFallbackRetries() {
        MAIN.removeCallbacks(FALLBACK_RETRY_1);
        MAIN.removeCallbacks(FALLBACK_RETRY_2);
        MAIN.removeCallbacks(FALLBACK_RETRY_3);
        MAIN.removeCallbacks(RESTYLE_REFRESH);
        restyleRefreshPosted = false;
    }

    private static View findKeyboardRoot(View v) {
        if (v == null) return null;
        if (KEYBOARD_ROOT_TAG.equals(v.getTag()) && v.getVisibility() == View.VISIBLE && v.getWidth() > 0) return v;
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                View hit = findKeyboardRoot(g.getChildAt(i));
                if (hit != null) return hit;
            }
            for (int i = 0; i < g.getChildCount(); i++) {
                View c = g.getChildAt(i);
                if (FLOATING_ROOT_TAG.equals(c.getTag()) && c.getVisibility() == View.VISIBLE && c.getWidth() > 0) return c;
            }
        }
        return null;
    }

    private static void kickFrameLoop(Context ctx, RamblerLiveThemesSettings.Config cfg) {
        if (!inputVisible || frameLoopScheduled) return;
        scheduleNextFrame(ctx, cfg);
    }

    private static void scheduleNextFrame(Context ctx, RamblerLiveThemesSettings.Config cfg) {
        long delay = RENDERER.recommendedFrameDelayMs(
                SystemClock.uptimeMillis(), cfg, isPowerSaveMode(ctx), isReducedMotion(ctx));
        if (delay < 0L) return;
        frameLoopScheduled = true;
        MAIN.postDelayed(FRAME_TICK, delay);
    }

    private static void cancelFrameLoop() {
        frameLoopScheduled = false;
        MAIN.removeCallbacks(FRAME_TICK);
    }

    private static boolean isPowerSaveMode(Context ctx) {
        try {
            PowerManager pm = ctx != null ? (PowerManager) ctx.getSystemService(Context.POWER_SERVICE) : null;
            return pm != null && pm.isPowerSaveMode();
        } catch (Throwable ignored) { return false; }
    }

    private static boolean isReducedMotion(Context ctx) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                return ValueAnimator.getDurationScale() <= 0f;
            }
            if (ctx != null) {
                return Settings.Global.getFloat(ctx.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1f) <= 0f;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static void resetForTesting() {
        inputVisible = false;
        detachInternal();
        activeService = new WeakReference<>(null);
        RENDERER.clearTransientEffects();
        RamblerLiveThemesSettings.resetForTesting();
        RamblerLiveThemeSoundEngine.clearForTesting();
        RamblerLiveThemeHapticsEngine.clearForTesting();
    }

    /** Wraps the original keyboard root background cleanly and paints the live scene on top. */
    private static final class LiveBackgroundDrawable extends Drawable {
        private final Drawable base;
        private final WeakReference<View> rootRef;
        private RamblerLiveThemesSettings.Config cfg;

        LiveBackgroundDrawable(Drawable base, View root) {
            this.base = base;
            this.rootRef = new WeakReference<>(root);
        }

        void setConfig(RamblerLiveThemesSettings.Config c) { this.cfg = c; }

        @Override public void draw(Canvas canvas) {
            View root = rootRef.get();
            Rect b = getBounds();
            int w = b.width() > 0 ? b.width() : (root != null ? root.getWidth() : 0);
            int h = b.height() > 0 ? b.height() : (root != null ? root.getHeight() : 0);
            if (base != null && (cfg == null || !cfg.drawsCustomDeck())) {
                base.setBounds(b);
                base.draw(canvas);
            }
            if (cfg != null && w > 0 && h > 0) {
                RENDERER.drawBackground(canvas, w, h, SystemClock.uptimeMillis(), cfg);
            }
        }

        @Override public void setAlpha(int alpha) { if (base != null) base.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter cf) { if (base != null) base.setColorFilter(cf); }
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Touch-passthrough ViewOverlay drawable for tap ripples, paw prints, swipe trail & buddies. */
    private static final class LiveForegroundDrawable extends Drawable {
        private final WeakReference<View> rootRef;
        private RamblerLiveThemesSettings.Config cfg;

        LiveForegroundDrawable(View root) {
            this.rootRef = new WeakReference<>(root);
        }

        void setConfig(RamblerLiveThemesSettings.Config c) { this.cfg = c; }

        @Override public void draw(Canvas canvas) {
            View root = rootRef.get();
            int w = root != null ? root.getWidth() : getBounds().width();
            int h = root != null ? root.getHeight() : getBounds().height();
            if (cfg != null && w > 0 && h > 0) {
                RENDERER.drawForeground(canvas, w, h, SystemClock.uptimeMillis(), cfg);
            }
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter cf) {}
        @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Zero-draw surface replacement whose null ConstantState prevents cloning opaque backgrounds. */
    static final class TransparentSurfaceDrawable extends Drawable {
        private final Rect padding;

        TransparentSurfaceDrawable(Drawable original) {
            Rect p = new Rect();
            this.padding = (original != null && original.getPadding(p)
                    && (p.left != 0 || p.top != 0 || p.right != 0 || p.bottom != 0)) ? p : null;
        }

        @Override public void draw(Canvas canvas) {}
        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter colorFilter) {}
        @Override public int getAlpha() { return 0; }

        @Override public boolean getPadding(Rect out) {
            if (padding == null) return false;
            out.set(padding);
            return true;
        }

        @Override @SuppressWarnings("deprecation") public int getOpacity() {
            return PixelFormat.TRANSPARENT;
        }
    }

    interface LiveKeyDrawable {
        int configHash();
        boolean isAccentKey();
        default boolean isSpacebarKey() { return false; }
    }

    /** Borderless keycap surface: invisible at rest on regular keys, subtle spacebar pill, accent action pill. */
    static final class BorderlessKeyDrawable extends GradientDrawable implements LiveKeyDrawable {
        private final int accentColor;
        private final boolean accentKey;
        private final boolean spacebarKey;
        private final boolean lightBg;
        private final int cfgHash;
        private final float radiusPx;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean pressed;

        BorderlessKeyDrawable(int accentColor, boolean accentKey, boolean spacebarKey,
                boolean lightBg, float density, int cfgHash) {
            this.accentColor = accentColor;
            this.accentKey = accentKey;
            this.spacebarKey = spacebarKey;
            this.lightBg = lightBg;
            this.cfgHash = cfgHash;
            this.radiusPx = 8f * density;
            setCornerRadius(radiusPx);
        }

        @Override public int configHash() { return cfgHash; }
        @Override public boolean isAccentKey() { return accentKey; }
        @Override public boolean isSpacebarKey() { return spacebarKey; }
        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] stateSet) {
            boolean nowPressed = false;
            if (stateSet != null) {
                for (int s : stateSet) if (s == android.R.attr.state_pressed) { nowPressed = true; break; }
            }
            if (nowPressed != pressed) { pressed = nowPressed; invalidateSelf(); return true; }
            return super.onStateChange(stateSet);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float insetX = 1.5f, insetY = 1.5f;
            paint.setStyle(Paint.Style.FILL);
            if (accentKey) {
                paint.setColor(Color.argb(pressed ? 248 : 228,
                        Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)));
                canvas.drawRoundRect(b.left + insetX, b.top + insetY, b.right - insetX, b.bottom - insetY,
                        radiusPx, radiusPx, paint);
            } else if (spacebarKey) {
                int c = lightBg
                        ? Color.argb(pressed ? 62 : 34, 0x1B, 0x1E, 0x24)
                        : Color.argb(pressed ? 72 : 42, 0xFF, 0xFF, 0xFF);
                paint.setColor(c);
                canvas.drawRoundRect(b.left + insetX, b.top + insetY, b.right - insetX, b.bottom - insetY,
                        radiusPx, radiusPx, paint);
            } else if (pressed) {
                int c = lightBg
                        ? Color.argb(38, 0x1B, 0x1E, 0x24)
                        : Color.argb(46, 0xFF, 0xFF, 0xFF);
                paint.setColor(c);
                canvas.drawRoundRect(b.left + insetX, b.top + insetY, b.right - insetX, b.bottom - insetY,
                        radiusPx, radiusPx, paint);
            }
        }
    }

    /** Beveled mechanical matte 3D keycap drawable (1dp highlight + 2dp bottom lip + pressed sink). */
    static final class Matte3DKeyDrawable extends GradientDrawable implements LiveKeyDrawable {
        private final int faceColor;
        private final int lipColor;
        private final boolean accentKey;
        private final int cfgHash;
        private final float radiusPx;
        private final float bevelPx;
        private final int alpha;
        private final android.graphics.Paint paint = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private boolean pressed;

        Matte3DKeyDrawable(int faceColor, boolean accentKey, int alpha, float density, int cfgHash) {
            this.faceColor = faceColor;
            this.accentKey = accentKey;
            this.cfgHash = cfgHash;
            this.lipColor = accentKey
                    ? Color.rgb(Math.max(0, Color.red(faceColor) - 46),
                            Math.max(0, Color.green(faceColor) - 38),
                            Math.max(0, Color.blue(faceColor) - 32))
                    : Color.rgb(Math.max(0, Color.red(faceColor) - 22),
                            Math.max(0, Color.green(faceColor) - 22),
                            Math.max(0, Color.blue(faceColor) - 24));
            this.radiusPx = 8f * density;
            this.bevelPx = 2.4f * density;
            this.alpha = alpha;
            setCornerRadius(radiusPx);
        }

        @Override public int configHash() { return cfgHash; }
        @Override public boolean isAccentKey() { return accentKey; }

        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] stateSet) {
            boolean nowPressed = false;
            if (stateSet != null) {
                for (int s : stateSet) {
                    if (s == android.R.attr.state_pressed) { nowPressed = true; break; }
                }
            }
            if (nowPressed != pressed) {
                pressed = nowPressed;
                invalidateSelf();
                return true;
            }
            return super.onStateChange(stateSet);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float insetX = 1.5f;
            float top = b.top + (pressed ? bevelPx * 0.7f : 0f);
            paint.setStyle(android.graphics.Paint.Style.FILL);
            paint.setColor(Color.argb(alpha, Color.red(lipColor), Color.green(lipColor), Color.blue(lipColor)));
            canvas.drawRoundRect(b.left + insetX, b.top + bevelPx, b.right - insetX, b.bottom, radiusPx, radiusPx, paint);
            paint.setColor(Color.argb(alpha, Color.red(faceColor), Color.green(faceColor), Color.blue(faceColor)));
            canvas.drawRoundRect(b.left + insetX, top, b.right - insetX, b.bottom - bevelPx, radiusPx, radiusPx, paint);
            paint.setStyle(android.graphics.Paint.Style.STROKE);
            paint.setStrokeWidth(1.0f);
            paint.setColor(Color.argb(pressed ? 24 : 52, 255, 255, 255));
            canvas.drawRoundRect(b.left + insetX + 0.5f, top + 0.5f, b.right - insetX - 0.5f, b.bottom - bevelPx - 0.5f, radiusPx, radiusPx, paint);
        }
    }

    /** Crisp translucent glass keycap drawable with subtle specular border and pressed shift. */
    static final class GlassKeyDrawable extends GradientDrawable implements LiveKeyDrawable {
        private final int fillColor;
        private final boolean accentKey;
        private final int cfgHash;
        private final int alpha;
        private final boolean light;
        private final float radiusPx;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean pressed;

        GlassKeyDrawable(int fillColor, boolean accentKey, int alpha, boolean light, float density, int cfgHash) {
            this.fillColor = fillColor;
            this.accentKey = accentKey;
            this.cfgHash = cfgHash;
            this.alpha = Math.max(0, Math.min(255, alpha));
            this.light = light;
            this.radiusPx = 8f * density;
            setCornerRadius(radiusPx);
        }

        @Override public int configHash() { return cfgHash; }
        @Override public boolean isAccentKey() { return accentKey; }

        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] stateSet) {
            boolean nowPressed = false;
            if (stateSet != null) {
                for (int s : stateSet) {
                    if (s == android.R.attr.state_pressed) { nowPressed = true; break; }
                }
            }
            if (nowPressed != pressed) {
                pressed = nowPressed;
                invalidateSelf();
                return true;
            }
            return super.onStateChange(stateSet);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float insetX = 1.5f;
            float insetY = 1.5f;
            int drawAlpha = pressed ? Math.min(255, alpha + 44) : alpha;
            int r = Color.red(fillColor);
            int g = Color.green(fillColor);
            int bl = Color.blue(fillColor);
            if (pressed && !light && !accentKey) {
                r = Math.min(255, r + 24);
                g = Math.min(255, g + 30);
                bl = Math.min(255, bl + 34);
            } else if (pressed && light && !accentKey) {
                r = Math.max(0, r - 18);
                g = Math.max(0, g - 18);
                bl = Math.max(0, bl - 18);
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(drawAlpha, r, g, bl));
            canvas.drawRoundRect(b.left + insetX, b.top + insetY, b.right - insetX, b.bottom - insetY, radiusPx, radiusPx, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.0f);
            paint.setColor(Color.argb(light ? 115 : (pressed ? 96 : 56), 255, 255, 255));
            canvas.drawRoundRect(b.left + insetX + 0.5f, b.top + insetY + 0.5f,
                    b.right - insetX - 0.5f, b.bottom - insetY - 0.5f, radiusPx, radiusPx, paint);
        }
    }

    /** Refractive Liquid Glass lens keycap with Fresnel rim sheen and press swell highlight. */
    static final class LiquidLensKeyDrawable extends GradientDrawable implements LiveKeyDrawable {
        private final int fillColor;
        private final boolean accentKey;
        private final int cfgHash;
        private final int alpha;
        private final boolean light;
        private final float radiusPx;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private LinearGradient sheenShader;
        private int lastW, lastH;
        private boolean pressed;

        LiquidLensKeyDrawable(int fillColor, boolean accentKey, int alpha, boolean light, float density, int cfgHash) {
            this.fillColor = fillColor;
            this.accentKey = accentKey;
            this.cfgHash = cfgHash;
            this.alpha = Math.max(0, Math.min(255, alpha));
            this.light = light;
            this.radiusPx = 10f * density;
            setCornerRadius(radiusPx);
        }

        @Override public int configHash() { return cfgHash; }
        @Override public boolean isAccentKey() { return accentKey; }
        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] stateSet) {
            boolean nowPressed = false;
            if (stateSet != null) {
                for (int s : stateSet) if (s == android.R.attr.state_pressed) { nowPressed = true; break; }
            }
            if (nowPressed != pressed) { pressed = nowPressed; invalidateSelf(); return true; }
            return super.onStateChange(stateSet);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            int w = b.width(), h = b.height();
            float inset = pressed ? 0.8f : 1.5f;
            if (sheenShader == null || w != lastW || h != lastH) {
                lastW = w; lastH = h;
                sheenShader = new LinearGradient(b.left, b.top, b.right, b.bottom,
                        Color.argb(light ? 110 : 72, 255, 255, 255),
                        Color.argb(8, 255, 255, 255), Shader.TileMode.CLAMP);
            }
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(pressed ? Math.min(255, alpha + 52) : alpha,
                    Color.red(fillColor), Color.green(fillColor), Color.blue(fillColor)));
            canvas.drawRoundRect(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset, radiusPx, radiusPx, paint);

            paint.setShader(sheenShader);
            canvas.drawRoundRect(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset, radiusPx, radiusPx, paint);
            paint.setShader(null);

            // Top specular highlight streak + subtle refractive bottom edge
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.3f);
            paint.setColor(Color.argb(pressed ? 170 : 122, 255, 255, 255));
            canvas.drawRoundRect(b.left + inset + 0.6f, b.top + inset + 0.6f,
                    b.right - inset - 0.6f, b.bottom - inset - 0.6f, radiusPx, radiusPx, paint);
            paint.setStrokeWidth(0.9f);
            paint.setColor(Color.argb(pressed ? 70 : 40, 0x38, 0xBD, 0xF8));
            canvas.drawRoundRect(b.left + inset + 2f, b.top + inset + 2f,
                    b.right - inset - 2f, b.bottom - inset - 2f, Math.max(2f, radiusPx - 2f), Math.max(2f, radiusPx - 2f), paint);
        }
    }

    /** Anodized titanium brushed metal keycap with satin sheen and chamfered lip. */
    static final class BrushedMetalKeyDrawable extends GradientDrawable implements LiveKeyDrawable {
        private final int faceColor;
        private final int lipColor;
        private final boolean accentKey;
        private final int cfgHash;
        private final int alpha;
        private final float radiusPx;
        private final float bevelPx;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private LinearGradient metalShader;
        private int lastW, lastH;
        private boolean pressed;

        BrushedMetalKeyDrawable(int faceColor, boolean accentKey, int alpha, float density, int cfgHash) {
            this.faceColor = faceColor;
            this.accentKey = accentKey;
            this.cfgHash = cfgHash;
            this.alpha = Math.max(0, Math.min(255, alpha));
            this.lipColor = Color.rgb(Math.max(0, Color.red(faceColor) - 36),
                    Math.max(0, Color.green(faceColor) - 36), Math.max(0, Color.blue(faceColor) - 38));
            this.radiusPx = 7f * density;
            this.bevelPx = 2.2f * density;
            setCornerRadius(radiusPx);
        }

        @Override public int configHash() { return cfgHash; }
        @Override public boolean isAccentKey() { return accentKey; }
        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] stateSet) {
            boolean nowPressed = false;
            if (stateSet != null) {
                for (int s : stateSet) if (s == android.R.attr.state_pressed) { nowPressed = true; break; }
            }
            if (nowPressed != pressed) { pressed = nowPressed; invalidateSelf(); return true; }
            return super.onStateChange(stateSet);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float insetX = 1.5f;
            float top = b.top + (pressed ? bevelPx * 0.65f : 0f);
            if (metalShader == null || b.width() != lastW || b.height() != lastH) {
                lastW = b.width(); lastH = b.height();
                int hi = Color.argb(alpha, Math.min(255, Color.red(faceColor) + 28),
                        Math.min(255, Color.green(faceColor) + 28), Math.min(255, Color.blue(faceColor) + 32));
                int lo = Color.argb(alpha, Math.max(0, Color.red(faceColor) - 18),
                        Math.max(0, Color.green(faceColor) - 18), Math.max(0, Color.blue(faceColor) - 18));
                metalShader = new LinearGradient(b.left, top, b.left, b.bottom - bevelPx, hi, lo, Shader.TileMode.CLAMP);
            }
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(alpha, Color.red(lipColor), Color.green(lipColor), Color.blue(lipColor)));
            canvas.drawRoundRect(b.left + insetX, b.top + bevelPx, b.right - insetX, b.bottom, radiusPx, radiusPx, paint);
            paint.setShader(metalShader);
            canvas.drawRoundRect(b.left + insetX, top, b.right - insetX, b.bottom - bevelPx, radiusPx, radiusPx, paint);
            paint.setShader(null);
            // Subtle brushed horizontal grain
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(0.75f);
            paint.setColor(Color.argb(24, 255, 255, 255));
            float step = Math.max(4f, (b.bottom - bevelPx - top) / 5f);
            for (float y = top + step; y < b.bottom - bevelPx - 2f; y += step) {
                canvas.drawLine(b.left + insetX + 3f, y, b.right - insetX - 3f, y, paint);
            }
            paint.setStrokeWidth(1.0f);
            paint.setColor(Color.argb(pressed ? 40 : 88, 255, 255, 255));
            canvas.drawRoundRect(b.left + insetX + 0.5f, top + 0.5f, b.right - insetX - 0.5f, b.bottom - bevelPx - 0.5f, radiusPx, radiusPx, paint);
        }
    }

    /** Classic 3D raised bevel keycap (bright top/left rim, dark bottom/right rim, inverts on press). */
    static final class RetroBevelKeyDrawable extends GradientDrawable implements LiveKeyDrawable {
        private final int faceColor;
        private final boolean accentKey;
        private final int cfgHash;
        private final int alpha;
        private final float radiusPx;
        private final float strokePx;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean pressed;

        RetroBevelKeyDrawable(int faceColor, boolean accentKey, int alpha, float density, int cfgHash) {
            this.faceColor = faceColor;
            this.accentKey = accentKey;
            this.cfgHash = cfgHash;
            this.alpha = Math.max(0, Math.min(255, alpha));
            this.radiusPx = 4f * density;
            this.strokePx = Math.max(1.5f, 1.4f * density);
            setCornerRadius(radiusPx);
        }

        @Override public int configHash() { return cfgHash; }
        @Override public boolean isAccentKey() { return accentKey; }
        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] stateSet) {
            boolean nowPressed = false;
            if (stateSet != null) {
                for (int s : stateSet) if (s == android.R.attr.state_pressed) { nowPressed = true; break; }
            }
            if (nowPressed != pressed) { pressed = nowPressed; invalidateSelf(); return true; }
            return super.onStateChange(stateSet);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float l = b.left + 1.5f, t = b.top + 1.5f, r = b.right - 1.5f, bt = b.bottom - 1.5f;
            int hi = Color.argb(alpha, 255, 255, 255);
            int lo = accentKey
                    ? Color.argb(alpha, Math.max(0, Color.red(faceColor) - 54),
                            Math.max(0, Color.green(faceColor) - 48), Math.max(0, Color.blue(faceColor) - 42))
                    : Color.argb(alpha, 0x78, 0x7C, 0x84);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.argb(alpha, Color.red(faceColor), Color.green(faceColor), Color.blue(faceColor)));
            canvas.drawRoundRect(l, t, r, bt, radiusPx, radiusPx, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokePx);
            paint.setColor(pressed ? lo : hi);
            canvas.drawLine(l + 1f, t + strokePx * 0.5f, r - 1f, t + strokePx * 0.5f, paint);
            canvas.drawLine(l + strokePx * 0.5f, t + 1f, l + strokePx * 0.5f, bt - 1f, paint);

            paint.setColor(pressed ? hi : lo);
            canvas.drawLine(l + 1f, bt - strokePx * 0.5f, r - 1f, bt - strokePx * 0.5f, paint);
            canvas.drawLine(r - strokePx * 0.5f, t + 1f, r - strokePx * 0.5f, bt - 1f, paint);
        }
    }

    /** Soft rounded white pill keycap matching @just_unique0 pastel neko look with subtle shadow. */
    static final class PastelPillKeyDrawable extends GradientDrawable implements LiveKeyDrawable {
        private final int faceColor;
        private final boolean accentKey;
        private final boolean spacebarKey;
        private final int cfgHash;
        private final int alpha;
        private final float radiusPx;
        private final float shadowDy;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean pressed;

        PastelPillKeyDrawable(int faceColor, boolean accentKey, boolean spacebarKey, int alpha, float density, int cfgHash) {
            this.faceColor = faceColor;
            this.accentKey = accentKey;
            this.spacebarKey = spacebarKey;
            this.cfgHash = cfgHash;
            this.alpha = Math.max(0, Math.min(255, alpha));
            this.radiusPx = 9.5f * density;
            this.shadowDy = 1.6f * density;
            setCornerRadius(radiusPx);
        }

        @Override public int configHash() { return cfgHash; }
        @Override public boolean isAccentKey() { return accentKey; }
        @Override public boolean isSpacebarKey() { return spacebarKey; }
        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] stateSet) {
            boolean nowPressed = false;
            if (stateSet != null) {
                for (int s : stateSet) if (s == android.R.attr.state_pressed) { nowPressed = true; break; }
            }
            if (nowPressed != pressed) { pressed = nowPressed; invalidateSelf(); return true; }
            return super.onStateChange(stateSet);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float insetX = 1.6f;
            float top = b.top + 1.2f + (pressed ? shadowDy * 0.55f : 0f);
            float bottom = b.bottom - shadowDy;
            paint.setStyle(Paint.Style.FILL);
            if (!pressed) {
                paint.setColor(Color.argb(24, 0, 0, 0));
                canvas.drawRoundRect(b.left + insetX, top + shadowDy, b.right - insetX, b.bottom, radiusPx, radiusPx, paint);
            }
            int fill;
            if (pressed && !accentKey) {
                fill = Color.argb(alpha, 0xEE, 0xF2, 0xEE);
            } else if (pressed) {
                fill = Color.argb(Math.min(255, alpha + 18),
                        Math.max(0, Color.red(faceColor) - 18),
                        Math.max(0, Color.green(faceColor) - 18),
                        Math.max(0, Color.blue(faceColor) - 18));
            } else {
                fill = Color.argb(alpha, Color.red(faceColor), Color.green(faceColor), Color.blue(faceColor));
            }
            paint.setColor(fill);
            canvas.drawRoundRect(b.left + insetX, top, b.right - insetX, bottom, radiusPx, radiusPx, paint);
        }
    }

    /** Pitch-black AMOLED keycap with crisp neon accent rim border. */
    static final class AmoledRimKeyDrawable extends GradientDrawable implements LiveKeyDrawable {
        private final int faceColor;
        private final int accentColor;
        private final boolean accentKey;
        private final boolean spacebarKey;
        private final int cfgHash;
        private final int alpha;
        private final float radiusPx;
        private final float strokePx;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean pressed;

        AmoledRimKeyDrawable(int faceColor, int accentColor, boolean accentKey, boolean spacebarKey,
                int alpha, float density, int cfgHash) {
            this.faceColor = faceColor;
            this.accentColor = accentColor;
            this.accentKey = accentKey;
            this.spacebarKey = spacebarKey;
            this.cfgHash = cfgHash;
            this.alpha = Math.max(0, Math.min(255, alpha));
            this.radiusPx = 8.5f * density;
            this.strokePx = Math.max(1.2f, 1.25f * density);
            setCornerRadius(radiusPx);
        }

        @Override public int configHash() { return cfgHash; }
        @Override public boolean isAccentKey() { return accentKey; }
        @Override public boolean isSpacebarKey() { return spacebarKey; }
        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] stateSet) {
            boolean nowPressed = false;
            if (stateSet != null) {
                for (int s : stateSet) if (s == android.R.attr.state_pressed) { nowPressed = true; break; }
            }
            if (nowPressed != pressed) { pressed = nowPressed; invalidateSelf(); return true; }
            return super.onStateChange(stateSet);
        }

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.isEmpty()) return;
            float inset = 1.6f;
            float half = strokePx * 0.5f;
            paint.setStyle(Paint.Style.FILL);
            if (accentKey) {
                paint.setColor(Color.argb(pressed ? 255 : Math.max(220, alpha),
                        Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)));
            } else if (pressed) {
                paint.setColor(Color.argb(255, 0x0E, 0x11, 0x18));
            } else {
                paint.setColor(Color.argb(alpha, Color.red(faceColor), Color.green(faceColor), Color.blue(faceColor)));
            }
            canvas.drawRoundRect(b.left + inset, b.top + inset, b.right - inset, b.bottom - inset, radiusPx, radiusPx, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(strokePx);
            if (accentKey) {
                paint.setColor(Color.argb(pressed ? 220 : 140, 255, 255, 255));
            } else {
                paint.setColor(Color.argb(pressed ? 240 : 135,
                        Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor)));
            }
            canvas.drawRoundRect(b.left + inset + half, b.top + inset + half,
                    b.right - inset - half, b.bottom - inset - half, radiusPx, radiusPx, paint);
        }
    }
}
