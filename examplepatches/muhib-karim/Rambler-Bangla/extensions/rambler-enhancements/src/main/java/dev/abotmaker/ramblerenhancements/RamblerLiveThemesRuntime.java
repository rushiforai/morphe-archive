package dev.abotmaker.ramblerenhancements;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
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
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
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
    private static float lastTouchRootX, lastTouchRootY;
    private static long lastTouchMs;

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
        if (root != null && cfg != null && cfg.enabled && !"stock".equals(cfg.surface)) {
            refreshStyleWalk(root, cfg);
        }
        return true;
    }

    private static void refreshStyleWalk(View root, RamblerLiveThemesSettings.Config cfg) {
        int accent = cfg.resolvedAccentArgb();
        float density = root.getResources().getDisplayMetrics().density;
        int keyAlpha = Math.max(38, Math.min(255, Math.round(cfg.keyOpacity * 2.55f)));
        int surfaceAlpha = cfg.drawsCustomDeck() ? 0 : 255;
        boolean changed = applyStyleWalk(root, root, cfg, keyAlpha, surfaceAlpha, accent, density,
                false, false, false, cfg.hashCode());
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
        if (!cfg.equals(appliedConfig)) {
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
            } else if (action == MotionEvent.ACTION_MOVE && cfg.swipeTrail && event.getPointerCount() >= 1) {
                RENDERER.onSwipeMove(event.getX(0) + dx, event.getY(0) + dy, now);
                kickFrameLoop(root.getContext(), cfg);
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
            if (root != null && cfg.hasVisualLayer()) {
                float tx, ty;
                if (hasLastTouch && (now - lastTouchMs) < 180L) {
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
                RENDERER.onTap(tx, ty, keyCode, now);
                kickFrameLoop(ctx, cfg);
            }
            return RamblerLiveThemeSoundEngine.playKeySound(ctx, cfg, keyCode);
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
        if (root != null && cfg != null && cfg.enabled && !"stock".equals(cfg.surface)) {
            refreshStyleWalk(root, cfg);
        }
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

    private static void restyleRoot(View root, RamblerLiveThemesSettings.Config cfg) {
        restoreStylesOnly();
        appliedConfig = cfg;
        if (liveBgDrawable != null) liveBgDrawable.setConfig(cfg);
        if (liveFgDrawable != null) liveFgDrawable.setConfig(cfg);
        syncDrawableBounds(root);
        if ("stock".equals(cfg.surface) && "none".equals(cfg.scene)) return;

        int accent = cfg.resolvedAccentArgb();
        float density = root.getResources().getDisplayMetrics().density;
        int keyAlpha = Math.max(38, Math.min(255, Math.round(cfg.keyOpacity * 2.55f)));
        int surfaceAlpha = cfg.drawsCustomDeck() ? 0 : 255;

        applyStyleWalk(root, root, cfg, keyAlpha, surfaceAlpha, accent, density, false, false, false, cfg.hashCode());
    }

    private static boolean applyStyleWalk(View v, View root, RamblerLiveThemesSettings.Config cfg,
            int keyAlpha, int surfaceAlpha, int accent, float density,
            boolean inHeaderArea, boolean inKeycap, boolean inAccentKey, int cfgHash) {
        if (v == null) return false;
        boolean changed = false;
        String tagStr = v.getTag() instanceof String s ? s : "";
        boolean isDel = isDeleteKey(v) || (v.getParent() instanceof View pv && isDeleteKey(pv));
        boolean isHeaderNode = tagStr.contains(".keyboard-header-area") || tagStr.startsWith(".candidates-area");
        boolean nextInHeader = inHeaderArea || isHeaderNode;
        boolean nextInKeycap = inKeycap;
        boolean nextInAccent = inAccentKey;
        boolean lightKeycaps = cfg.isLightSurface();
        boolean lightScene = cfg.isLightSceneOrDeck();
        int headerFg = lightScene ? Color.rgb(0x1B, 0x1E, 0x24) : Color.rgb(0xF4, 0xF7, 0xFA);
        int keycapFg = lightKeycaps ? Color.rgb(0x1B, 0x1E, 0x24) : Color.rgb(0xF4, 0xF7, 0xFA);
        int keycapSubFg = lightKeycaps ? Color.argb(175, 0x1B, 0x1E, 0x24) : Color.argb(185, 0xD4, 0xE2, 0xEC);

        if (!tagStr.isEmpty()) {
            if (tagStr.contains(".space_bar") && v.getWidth() > 0 && v.getHeight() > 0) {
                v.getLocationInWindow(TMP_VIEW_LOC);
                root.getLocationInWindow(TMP_ROOT_LOC);
                TMP_SPACE_RECT.set(
                        TMP_VIEW_LOC[0] - TMP_ROOT_LOC[0],
                        TMP_VIEW_LOC[1] - TMP_ROOT_LOC[1],
                        TMP_VIEW_LOC[0] - TMP_ROOT_LOC[0] + v.getWidth(),
                        TMP_VIEW_LOC[1] - TMP_ROOT_LOC[1] + v.getHeight());
                RENDERER.setSpacebarRect(TMP_SPACE_RECT);
            }
            if (isSurfaceAreaTag(tagStr) && v != root) {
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
                    if (img.getImageAlpha() != 0) img.setImageAlpha(0);
                }
                changed |= zeroOrSetBackgroundAlpha(v, v.getBackground(), 0);
            } else if (isActionOrActiveModKey(v, tagStr, isDel)) {
                nextInAccent = true;
                if (!"stock".equals(cfg.surface)) {
                    boolean ownKeycapTarget = !tagStr.isEmpty() && (tagStr.startsWith(".keytop") || isDeleteKey(v));
                    if (!inKeycap && ownKeycapTarget && (tagStr.startsWith(".keytop") || v.getBackground() != null)) {
                        changed |= applySurfaceDrawableIfNeeded(v, cfg, accent, true, keyAlpha, lightKeycaps, density, cfgHash);
                        nextInKeycap = true;
                    } else if (inKeycap) {
                        changed |= zeroInnerBackgroundIfNeeded(v);
                    }
                }
            } else if (isKeycapTag(tagStr) && !"stock".equals(cfg.surface)) {
                if (!inKeycap) {
                    int face = regularFaceColor(cfg, lightKeycaps);
                    changed |= applySurfaceDrawableIfNeeded(v, cfg, face, false, keyAlpha, lightKeycaps, density, cfgHash);
                    nextInKeycap = true;
                } else {
                    changed |= zeroInnerBackgroundIfNeeded(v);
                }
            }
        } else if (isDel && !"stock".equals(cfg.surface)) {
            nextInAccent = true;
            if (!inKeycap && v.getBackground() != null) {
                changed |= applySurfaceDrawableIfNeeded(v, cfg, accent, true, keyAlpha, lightKeycaps, density, cfgHash);
                nextInKeycap = true;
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
                    color = Color.WHITE;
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
                    iconColor = Color.WHITE;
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
        }

        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) {
                changed |= applyStyleWalk(g.getChildAt(i), root, cfg, keyAlpha, surfaceAlpha, accent, density,
                        nextInHeader, nextInKeycap, nextInAccent, cfgHash);
            }
        }
        return changed;
    }

    private static boolean applySurfaceDrawableIfNeeded(View v, RamblerLiveThemesSettings.Config cfg,
            int faceColor, boolean accentKey, int keyAlpha, boolean lightKeycaps, float density, int cfgHash) {
        Drawable existing = v.getBackground();
        if (existing instanceof LiveKeyDrawable lkd && lkd.configHash() == cfgHash && lkd.isAccentKey() == accentKey) {
            return false;
        }
        if (!ORIGINAL_KEY_BGS.containsKey(v)) {
            ORIGINAL_KEY_BGS.put(v, existing);
        }
        v.setBackground(createSurfaceDrawable(cfg, faceColor, accentKey, keyAlpha, lightKeycaps, density, cfgHash));
        v.invalidate();
        return true;
    }

    private static Drawable createSurfaceDrawable(RamblerLiveThemesSettings.Config cfg, int faceColor,
            boolean accentKey, int keyAlpha, boolean lightKeycaps, float density, int cfgHash) {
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
                || tag.startsWith(".candidates-area") || tag.startsWith(".access-point-menu-icon");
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
    }

    private static void runFallbackRetry() {
        if (!inputVisible) return;
        InputMethodService ims = activeService.get();
        if (ims == null) return;
        View root = attachedRoot.get();
        if (root == null || root.getWidth() <= 0 || root.getHeight() <= 0) {
            attachOrRefresh(ims);
        } else if (appliedConfig != null && appliedConfig.enabled && !"stock".equals(appliedConfig.surface)) {
            refreshStyleWalk(root, appliedConfig);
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
}
