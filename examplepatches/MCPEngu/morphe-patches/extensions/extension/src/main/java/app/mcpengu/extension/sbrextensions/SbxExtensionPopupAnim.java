package app.mcpengu.extension.sbrextensions;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.PopupWindow;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Extension action popup enhancements for Samsung Internet 31.0.2.63:
 * <ul>
 *   <li>Background dim scrim with fade-in/out and outside-tap dismissal on {@code FloatingPopupPresenter}.</li>
 *   <li>Safe-area clamping &amp; phone-size centering/width-fitting ({@code < 600dp}).</li>
 *   <li>One UI rounded-pill scrollbar overlay ({@link PopupScrollbarView}) + Blink inner-container scrollbar unlock.</li>
 *   <li>CSSOM {@code zoom} + overflow unlock for desktop-sized extension popups on phone screens.</li>
 *   <li>Animated close and auto-dismiss on tab/navigation changes.</li>
 * </ul>
 */
public final class SbxExtensionPopupAnim {
    private static final String TAG = "app.mcpengu.sbx.ADDONS";

    /** Close animation duration (ms) for animated auto-dismiss and dim fade-out. */
    private static final long CLOSE_ANIM_MS = 110L;
    private static final long REVEAL_ANIM_MS = 160L;
    private static final long REVEAL_PAINT_SETTLE_MS = 48L;
    private static final long REVEAL_INITIAL_WAIT_MS = 90L;
    private static final long REVEAL_LOADING_WAIT_MS = 180L;
    private static final long REVEAL_FALLBACK_MS = 450L;
    private static final long PRE_REVEAL_FIT_DELAY_MS = 16L;
    private static final long POST_REVEAL_FIT_DELAY_MS = 50L;
    private static final long LOADING_REPROBE_MS = 55L;

    private static final float PHONE_MAX_WIDTH_DP = 600f;
    private static final float PHONE_H_MARGIN_DP = 8f;
    private static final float POPUP_V_MARGIN_DP = 8f;
    private static final float MIN_FIT_SCALE = 0.72f;

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    /** The live popup contents (ExtensionActionPopupContents), if any is showing. */
    private static WeakReference<Object> sActivePopup = new WeakReference<>(null);
    private static WeakReference<PopupScrollbarView> sScrollbarView = new WeakReference<>(null);

    /** Dim scrim overlay for FloatingPopupPresenter. */
    private static View sDimView;
    private static WeakReference<Object> sDimPresenter = new WeakReference<>(null);

    private static boolean sRevealPending;
    private static boolean sDomReady;
    private static int sPreRevealResizeCount;
    private static long sShownAtMs;
    private static Runnable sRevealRunnable;
    private static Runnable sFallbackRevealRunnable;
    private static Runnable sLoadingReprobeRunnable;

    private static Runnable sPendingFitRunnable;
    private static int sLastAvailW;
    private static int sLastAvailH;

    /**
     * True while the close animation is playing. Guards against stacked animations:
     * a second close trigger during the animation is consumed (the pending
     * finishClose does the real close once).
     */
    private static boolean sCloseAnimRunning = false;

    /**
     * Armed right before the reflective re-invocation of the REAL dismissPopup so the
     * injected prologue (popupDismissed) falls through to the stock body on that pass.
     */
    private static boolean sDismissPassthrough = false;

    /** The hard-timeout runnable of the close animation currently playing, if any. */
    private static Runnable sPendingCloseTimeout = null;

    private SbxExtensionPopupAnim() { }

    // ----------------------------------------- native + Java max-size clamping

    /**
     * Injected into {@code ExtensionActionPopupContents.<init>} right before
     * {@code mPendingPopupWidth} is stored.
     */
    public static int clampMaxWidth(Object contentsOrActivity, int rawMaxWidth) {
        try {
            Activity activity = resolveActivity(contentsOrActivity);
            if (activity == null) return rawMaxWidth;
            int avail = availablePopupWidth(activity);
            if (avail > 25 && rawMaxWidth > avail) {
                return avail;
            }
        } catch (Throwable t) {
            Log.i(TAG, "clampMaxWidth failed: " + t);
        }
        return rawMaxWidth;
    }

    /**
     * Injected into {@code ExtensionActionPopupContents.<init>} right before
     * {@code mPendingPopupHeight} is stored and passed to
     * {@code ExtensionActionPopupContentsJni.init}.
     */
    public static int clampMaxHeight(Object contentsOrActivity, int rawMaxHeight) {
        try {
            Activity activity = resolveActivity(contentsOrActivity);
            if (activity == null) return rawMaxHeight;
            int avail = availablePopupHeight(activity);
            if (avail > 25 && rawMaxHeight > avail) {
                return avail;
            }
        } catch (Throwable t) {
            Log.i(TAG, "clampMaxHeight failed: " + t);
        }
        return rawMaxHeight;
    }

    /**
     * Injected at the head of {@code ExtensionActionPopupContents.updatePopupSize(II)}.
     * Clamps both width and height to the safe band, updates
     * {@code mThinWebView.resizeWebContents(clampedW, clampedH)}, and schedules
     * phone-size fitting + scrollbar refresh.
     */
    public static int onBeforeUpdatePopupSize(Object contents, int w, int h) {
        int clampedW = w;
        int clampedH = h;
        try {
            Activity activity = resolveActivity(contents);
            if (activity != null) {
                int availW = availablePopupWidth(activity);
                if (availW > 25 && clampedW > availW) {
                    clampedW = availW;
                }
                int availH = availablePopupHeight(activity);
                if (availH > 25 && clampedH > availH) {
                    clampedH = availH;
                }
            }
            if (contents != null && clampedW > 25 && clampedH > 25) {
                Object thinWebView = field(contents, "mThinWebView");
                if (thinWebView != null) {
                    Method resize = sResizeWebContentsMethod;
                    if (resize == null) {
                        resize = thinWebView.getClass().getMethod(
                                "resizeWebContents", int.class, int.class);
                        sResizeWebContentsMethod = resize;
                    }
                    resize.invoke(thinWebView, Math.max(25, clampedW), Math.max(25, clampedH));
                }
            }
            schedulePhoneOptimize(contents);
            refreshScrollbar(contents);
        } catch (Throwable t) {
            Log.i(TAG, "onBeforeUpdatePopupSize failed: " + t);
        }
        return clampedH;
    }

    // ----------------------------------------- FloatingPopupPresenter bounds & dim

    /**
     * Injected right after {@code FloatingPopupPresenter.calculatePopupBounds()} in both
     * {@code show()} and {@code updatePopupPosition()}. Applies safe-area margins
     * (top toolbar + bottom toolbar + IME), centers horizontally on phones (&lt;600dp),
     * and preserves foldable hinge split when {@code mHingeBounds != null}.
     */
    public static int[] adjustPopupBounds(Object presenter, int[] bounds) {
        if (bounds == null || bounds.length < 4 || presenter == null) return bounds;
        try {
            Activity activity = resolveActivity(presenter);
            if (activity == null) return bounds;

            int[] band = computeSafeBand(activity, presenter);
            int safeLeft = band[0];
            int topSafe = band[1];
            int safeRight = band[2];
            int bottomSafe = band[3];
            boolean isPhone = band[4] != 0;
            int hMargin = band[5];
            int vMargin = band[6];
            boolean hasBottomObstruction = band[7] != 0;

            int maxW = Math.max(25, (safeRight - safeLeft) - 2 * hMargin);
            int minTop = topSafe + vMargin;
            int maxH = Math.max(25, bottomSafe - minTop);

            Object hinge = field(presenter, "mHingeBounds");
            if (hinge != null) {
                int cardH = Math.min(bounds[3], maxH);
                int top = Math.max(minTop, Math.min(bounds[1], Math.max(minTop, bottomSafe - cardH)));
                bounds[1] = top;
                bounds[3] = Math.max(25, cardH);
                return bounds;
            }

            int prefW = intField(presenter, "mPreferredWidth", bounds[2]);
            int prefH = intField(presenter, "mPreferredHeight", bounds[3]);
            int cardW = clamp(prefW, 25, maxW);
            int cardH = clamp(prefH, 25, maxH);

            int left;
            int top;
            if (isPhone) {
                left = safeLeft + ((safeRight - safeLeft) - cardW) / 2;
                int minLeft = safeLeft + hMargin;
                int maxLeft = Math.max(minLeft, safeRight - hMargin - cardW);
                left = Math.max(minLeft, Math.min(left, maxLeft));

                if (hasBottomObstruction) {
                    top = Math.max(minTop, bottomSafe - cardH);
                } else {
                    top = Math.min(minTop, Math.max(minTop, bottomSafe - cardH));
                }
            } else {
                int minLeft = safeLeft + hMargin;
                int maxLeft = Math.max(minLeft, safeRight - hMargin - cardW);
                left = Math.max(minLeft, Math.min(bounds[0], maxLeft));
                int maxTop = Math.max(minTop, bottomSafe - cardH);
                top = Math.max(minTop, Math.min(bounds[1], maxTop));
            }

            bounds[0] = left;
            bounds[1] = top;
            bounds[2] = cardW;
            bounds[3] = cardH;

            if (maxW != sLastAvailW || maxH != sLastAvailH) {
                sLastAvailW = maxW;
                sLastAvailH = maxH;
                Object active = sActivePopup.get();
                if (active != null) {
                    schedulePhoneOptimize(active);
                }
            }
        } catch (Throwable t) {
            Log.i(TAG, "adjustPopupBounds failed: " + t);
        }
        return bounds;
    }

    /** Injected right after {@code FloatingPopupPresenter.rememberPopupBounds()} in {@code show()}. */
    public static void onFloatingPopupShown(final Object presenter) {
        if (presenter == null) return;
        try {
            Activity activity = resolveActivity(presenter);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

            cancelPendingReveal();
            removeDimViewImmediate();

            sRevealPending = true;
            sDomReady = false;
            sPreRevealResizeCount = 0;
            sShownAtMs = SystemClock.uptimeMillis();

            ViewGroup host = null;
            View decor = activity.getWindow().getDecorView();
            if (decor instanceof ViewGroup && decor.isAttachedToWindow()) {
                host = (ViewGroup) decor;
            } else {
                Object root = field(presenter, "mRootContentView");
                if (root instanceof ViewGroup) {
                    host = (ViewGroup) root;
                }
            }
            if (host == null) return;

            final View dim = new View(activity);
            boolean night = isNightMode(activity);
            dim.setBackgroundColor(night ? Color.argb(115, 0, 0, 0) : Color.argb(96, 0, 0, 0));
            dim.setClickable(true);
            dim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            dim.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Object active = sActivePopup.get();
                    if (active != null) {
                        dismissActive("dim tap");
                    } else {
                        try {
                            presenter.getClass().getMethod("dismiss").invoke(presenter);
                        } catch (Throwable ignored) { }
                    }
                }
            });
            dim.setAlpha(0f);
            host.addView(dim, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));

            sDimView = dim;
            sDimPresenter = new WeakReference<>(presenter);

            View card = presenterCardView(presenter);
            if (card != null) {
                card.animate().cancel();
                card.setAlpha(0f);
                card.setScaleX(0.96f);
                card.setScaleY(0.96f);
            }

            Object pw = field(presenter, "mPopupWindow");
            if (pw instanceof PopupWindow) {
                ((PopupWindow) pw).setAnimationStyle(0);
            }

            sFallbackRevealRunnable = new Runnable() {
                @Override
                public void run() {
                    sFallbackRevealRunnable = null;
                    revealNow(sDimPresenter.get());
                }
            };
            MAIN_HANDLER.postDelayed(sFallbackRevealRunnable, REVEAL_FALLBACK_MS);

            Object shadowHost = field(presenter, "mShadowHost");
            if (shadowHost instanceof View) {
                ((View) shadowHost).addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override
                    public void onViewAttachedToWindow(View v) { }

                    @Override
                    public void onViewDetachedFromWindow(View v) {
                        v.removeOnAttachStateChangeListener(this);
                        if (sDimView == dim) {
                            cancelPendingReveal();
                            dismissDimView(presenter, true);
                        }
                    }
                });
            }

            Object active = sActivePopup.get();
            if (active != null) {
                schedulePhoneOptimize(active);
                refreshScrollbar(active);
            }
        } catch (Throwable t) {
            Log.i(TAG, "onFloatingPopupShown failed: " + t);
        }
    }

    private static View presenterCardView(Object presenter) {
        if (presenter == null) return null;
        Object shadowHost = field(presenter, "mShadowHost");
        if (shadowHost instanceof View) return (View) shadowHost;
        Object contentView = field(presenter, "mContentView");
        if (contentView instanceof View) return (View) contentView;
        return null;
    }

    /** Injected at the head of {@code FloatingPopupPresenter.dismiss()} and {@code onPopupDismissed()}. */
    public static void onFloatingPopupDismissed(Object presenter) {
        cancelPendingReveal();
        dismissDimView(presenter, false);
        cancelPendingFit();
        PopupScrollbarView sb = sScrollbarView.get();
        if (sb != null) {
            sb.detach();
            sScrollbarView.clear();
        }
    }

    private static void dismissDimView(Object presenter, boolean immediate) {
        final View dim = sDimView;
        if (dim == null) return;
        Object owner = sDimPresenter.get();
        if (presenter != null && owner != null && owner != presenter) return;

        sDimView = null;
        sDimPresenter.clear();

        if (immediate || !dim.isAttachedToWindow() || dim.getAlpha() < 0.05f) {
            removeViewFromParent(dim);
            return;
        }
        Activity act = dim.getContext() instanceof Activity ? (Activity) dim.getContext() : null;
        if (act != null && (act.isFinishing() || act.isDestroyed())) {
            removeViewFromParent(dim);
            return;
        }

        final Runnable remove = new Runnable() {
            @Override
            public void run() {
                removeViewFromParent(dim);
            }
        };
        try {
            dim.animate().cancel();
            dim.animate()
                    .alpha(0f)
                    .setDuration(CLOSE_ANIM_MS)
                    .setInterpolator(new DecelerateInterpolator())
                    .withEndAction(remove)
                    .start();
            MAIN_HANDLER.postDelayed(remove, CLOSE_ANIM_MS + 100L);
        } catch (Throwable t) {
            removeViewFromParent(dim);
        }
    }

    private static void removeDimViewImmediate() {
        View dim = sDimView;
        sDimView = null;
        sDimPresenter.clear();
        if (dim != null) {
            try {
                dim.animate().cancel();
            } catch (Throwable ignored) { }
            removeViewFromParent(dim);
        }
    }

    private static void removeViewFromParent(View v) {
        if (v == null) return;
        try {
            ViewParent p = v.getParent();
            if (p instanceof ViewGroup) {
                ((ViewGroup) p).removeView(v);
            }
        } catch (Throwable ignored) { }
    }

    // ----------------------------------------- Scrollbar overlay + Blink unlock

    /**
     * Injected into {@code ExtensionActionPopupContents.launchExtensionContent(II)} right
     * after {@code mExtensionView = frameLayout}.
     */
    public static void onContentViewCreated(Object contents, FrameLayout extensionView) {
        if (contents == null || extensionView == null) return;
        try {
            Object webContents = field(contents, "mWebContents");
            unlockNativeScrollbars(webContents);

            Activity activity = resolveActivity(contents);
            if (activity == null) return;

            PopupScrollbarView old = sScrollbarView.get();
            if (old != null) {
                old.detach();
                removeViewFromParent(old);
            }

            PopupScrollbarView scrollbar = new PopupScrollbarView(activity, webContents);
            extensionView.addView(scrollbar, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            sScrollbarView = new WeakReference<>(scrollbar);
        } catch (Throwable t) {
            Log.i(TAG, "onContentViewCreated failed: " + t);
        }
    }

    /**
     * Disables Samsung's fast-scroller hiding on the popup's {@code TinContentViewCore}
     * so Blink keeps scrollbars enabled for inner overflow containers. Must call
     * {@code notifyFastScrollerEnabled(false, true)} BEFORE clearing {@code mFastScrollManager}.
     */
    private static void unlockNativeScrollbars(Object webContents) {
        if (webContents == null) return;
        try {
            Class<?> wcIface = Class.forName("org.chromium.content_public.browser.WebContents");
            Class<?> tcvcClass = Class.forName("com.sec.terrace.content.browser.TinContentViewCore");
            Object tcvc = tcvcClass.getMethod("fromWebContents", wcIface).invoke(null, webContents);
            if (tcvc == null) return;
            tcvcClass.getMethod("notifyFastScrollerEnabled", boolean.class, boolean.class)
                    .invoke(tcvc, false, true);
            try {
                tcvcClass.getMethod("setFastScrollManagerForTest",
                        Class.forName("com.sec.terrace.content.browser.fastscroller.TinFastScrollManager"))
                        .invoke(tcvc, new Object[]{ null });
            } catch (Throwable ignored) {
                Field f = tcvcClass.getDeclaredField("mFastScrollManager");
                f.setAccessible(true);
                f.set(tcvc, null);
            }
        } catch (Throwable ignored) { }
    }

    /** Injected at the head of {@code ExtensionActionPopupContents.onPopupBoundsChanged(II)}. */
    public static void onPopupBoundsChanged(Object contents, int w, int h) {
        refreshScrollbar(contents);
        schedulePhoneOptimize(contents);
        if (sRevealPending) {
            sPreRevealResizeCount++;
            if (sRevealRunnable != null) {
                MAIN_HANDLER.removeCallbacks(sRevealRunnable);
                sRevealRunnable = null;
            }
            if (sDomReady) {
                sRevealRunnable = new Runnable() {
                    @Override
                    public void run() {
                        sRevealRunnable = null;
                        revealNow(sDimPresenter.get());
                    }
                };
                MAIN_HANDLER.postDelayed(sRevealRunnable, REVEAL_PAINT_SETTLE_MS);
            }
        }
    }

    /** Injected at the head of {@code FloatingPopupPresenter.updateBackgroundColor(I)}. */
    public static void onContentBackgroundColorChanged(Object presenter, int color) {
        PopupScrollbarView sb = sScrollbarView.get();
        if (sb != null) {
            sb.updateFromBackgroundColor(color);
        }
    }

    private static void refreshScrollbar(Object contents) {
        PopupScrollbarView sb = sScrollbarView.get();
        if (sb != null) {
            sb.refresh();
        }
    }

    // ----------------------------------------- Phone-size JS fit & overflow unlock

    /**
     * Injected at the head of {@code Terrace.didFinishLoad(int, String, boolean)}.
     * Only acts when {@code terrace} belongs to the active extension popup.
     */
    public static void onTerraceDidFinishLoad(Object terrace) {
        if (terrace == null) return;
        final Object contents = sActivePopup.get();
        if (contents == null) return;
        try {
            Object extTerrace = field(contents, "mExtensionsTerrace");
            Object attTerrace = field(contents, "mAttachedTerrace");
            if (terrace != extTerrace && terrace != attTerrace) return;

            runPhoneOptimizeNow(contents);
            refreshScrollbar(contents);
            MAIN_HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (sActivePopup.get() == contents) {
                        runPhoneOptimizeNow(contents);
                        refreshScrollbar(contents);
                    }
                }
            }, 200L);
        } catch (Throwable ignored) { }
    }

    private static void schedulePhoneOptimize(final Object contents) {
        if (contents == null) return;
        cancelPendingFit();
        sPendingFitRunnable = new Runnable() {
            @Override
            public void run() {
                sPendingFitRunnable = null;
                if (sActivePopup.get() == contents) {
                    runPhoneOptimizeNow(contents);
                }
            }
        };
        MAIN_HANDLER.postDelayed(sPendingFitRunnable,
                sRevealPending ? PRE_REVEAL_FIT_DELAY_MS : POST_REVEAL_FIT_DELAY_MS);
    }

    private static void cancelPendingFit() {
        if (sPendingFitRunnable != null) {
            MAIN_HANDLER.removeCallbacks(sPendingFitRunnable);
            sPendingFitRunnable = null;
        }
    }

    private static void runPhoneOptimizeNow(final Object contents) {
        if (contents == null) return;
        try {
            Activity activity = resolveActivity(contents);
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            Object terrace = field(contents, "mExtensionsTerrace");
            if (terrace == null) return;

            float density = activity.getResources().getDisplayMetrics().density;
            if (density <= 0f) density = 1f;

            Object popup = field(contents, "mPopup");
            Object presenter = popup != null ? field(popup, "mPresenter") : null;
            int[] band = computeSafeBand(activity, presenter);
            boolean isPhone = band[4] != 0;
            int hMargin = band[5];
            int vMargin = band[6];
            int availWPx = Math.max(25, (band[2] - band[0]) - 2 * hMargin - 4);
            int availHPx = Math.max(25, band[3] - (band[1] + vMargin));

            int availWdp = Math.max(100, (int) Math.floor(availWPx / density));
            int availHdp = Math.max(100, (int) Math.floor(availHPx / density));

            String js = buildPhoneFitScript(availWdp, availHdp, isPhone);
            Class<?> cbClass = sJsCallbackClass;
            if (cbClass == null) {
                cbClass = Class.forName("com.sec.terrace.TerraceJavaScriptCallback");
                sJsCallbackClass = cbClass;
            }
            Object cb = null;
            try {
                cb = Proxy.newProxyInstance(
                        cbClass.getClassLoader(),
                        new Class<?>[]{ cbClass },
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) {
                                String name = method.getName();
                                if ("equals".equals(name)) {
                                    return args != null && args.length == 1 && proxy == args[0];
                                }
                                if ("hashCode".equals(name)) {
                                    return System.identityHashCode(proxy);
                                }
                                if ("toString".equals(name)) {
                                    return "SbxPhoneFitJsCallback";
                                }
                                if ("handleJavaScriptResult".equals(name)) {
                                    final String res = (args != null && args.length > 0 && args[0] instanceof String)
                                            ? (String) args[0] : null;
                                    MAIN_HANDLER.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            onPhoneFitJsResult(contents, res);
                                        }
                                    });
                                }
                                return null;
                            }
                        });
            } catch (Throwable ignored) { }

            Method eval = sEvalJsMethod;
            if (eval == null) {
                eval = terrace.getClass().getMethod("evaluateJavaScript", String.class, cbClass);
                sEvalJsMethod = eval;
            }
            eval.invoke(terrace, js, cb);
            if (cb == null && sRevealPending) {
                scheduleFallbackDebounceIfNoCallback();
            }

            MAIN_HANDLER.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (sActivePopup.get() == contents) {
                        refreshScrollbar(contents);
                    }
                }
            }, 120L);
        } catch (Throwable t) {
            Log.i(TAG, "runPhoneOptimizeNow failed: " + t);
        }
    }

    private static void onPhoneFitJsResult(final Object contents, String result) {
        if (sActivePopup.get() != contents || !sRevealPending) return;
        if (sLoadingReprobeRunnable != null) {
            MAIN_HANDLER.removeCallbacks(sLoadingReprobeRunnable);
            sLoadingReprobeRunnable = null;
        }
        if (result != null && result.contains("loading")) {
            sDomReady = false;
            if (sRevealRunnable != null) {
                MAIN_HANDLER.removeCallbacks(sRevealRunnable);
                sRevealRunnable = null;
            }
            sLoadingReprobeRunnable = new Runnable() {
                @Override
                public void run() {
                    sLoadingReprobeRunnable = null;
                    if (sActivePopup.get() == contents && sRevealPending) {
                        runPhoneOptimizeNow(contents);
                    }
                }
            };
            MAIN_HANDLER.postDelayed(sLoadingReprobeRunnable, LOADING_REPROBE_MS);
            return;
        }
        sDomReady = true;
        boolean hasPref = Boolean.TRUE.equals(field(contents, "mHasRendererPreferredSize"));
        long elapsed = SystemClock.uptimeMillis() - sShownAtMs;
        long delay = (sPreRevealResizeCount == 0 && !hasPref && elapsed < REVEAL_INITIAL_WAIT_MS)
                ? REVEAL_INITIAL_WAIT_MS
                : REVEAL_PAINT_SETTLE_MS;
        if (sRevealRunnable != null) {
            MAIN_HANDLER.removeCallbacks(sRevealRunnable);
        }
        sRevealRunnable = new Runnable() {
            @Override
            public void run() {
                sRevealRunnable = null;
                revealNow(sDimPresenter.get());
            }
        };
        MAIN_HANDLER.postDelayed(sRevealRunnable, delay);
    }

    private static void scheduleFallbackDebounceIfNoCallback() {
        if (!sRevealPending) return;
        sDomReady = true;
        if (sRevealRunnable != null) {
            MAIN_HANDLER.removeCallbacks(sRevealRunnable);
        }
        sRevealRunnable = new Runnable() {
            @Override
            public void run() {
                sRevealRunnable = null;
                revealNow(sDimPresenter.get());
            }
        };
        MAIN_HANDLER.postDelayed(sRevealRunnable, REVEAL_LOADING_WAIT_MS);
    }

    private static void revealNow(Object presenter) {
        if (!sRevealPending) return;
        cancelPendingReveal();

        Object active = sActivePopup.get();
        if (active != null) {
            refreshScrollbar(active);
        }
        if (presenter == null) {
            presenter = sDimPresenter.get();
        }
        View card = presenterCardView(presenter);
        View dim = sDimView;

        if (card != null && card.isAttachedToWindow()) {
            int w = card.getWidth() > 0 ? card.getWidth() : intField(presenter, "mLastWidth", 0);
            int h = card.getHeight() > 0 ? card.getHeight() : intField(presenter, "mLastHeight", 0);
            if (w > 0) card.setPivotX(w / 2f);
            if (h > 0) card.setPivotY(h);
            card.animate().cancel();
            card.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(REVEAL_ANIM_MS)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        } else if (card != null) {
            card.setAlpha(1f);
            card.setScaleX(1f);
            card.setScaleY(1f);
        }

        if (dim != null) {
            dim.animate().cancel();
            dim.animate()
                    .alpha(1f)
                    .setDuration(REVEAL_ANIM_MS)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    private static void cancelPendingReveal() {
        sRevealPending = false;
        sDomReady = false;
        if (sRevealRunnable != null) {
            MAIN_HANDLER.removeCallbacks(sRevealRunnable);
            sRevealRunnable = null;
        }
        if (sFallbackRevealRunnable != null) {
            MAIN_HANDLER.removeCallbacks(sFallbackRevealRunnable);
            sFallbackRevealRunnable = null;
        }
        if (sLoadingReprobeRunnable != null) {
            MAIN_HANDLER.removeCallbacks(sLoadingReprobeRunnable);
            sLoadingReprobeRunnable = null;
        }
    }

    /** Package-private so tests can inspect the exact emitted JS. */
    static String buildPhoneFitScript(int availWdp, int availHdp, boolean isPhone) {
        return "(function(){"
                + "var d=document.documentElement,b=document.body;"
                + "if(!d||!b)return;"
                + "d.dataset.sbxAvailW='" + availWdp + "';"
                + "d.dataset.sbxAvailH='" + availHdp + "';"
                + "d.dataset.sbxPhone='" + (isPhone ? "1" : "0") + "';"
                + "d.style.scrollbarWidth='none';"
                + "function parseRgbLum(bg){"
                + "if(!bg||bg==='transparent')return -1;"
                + "var m=bg.match(/rgba?\\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*,\\s*(\\d+)(?:\\s*,\\s*([\\d.]+))?/);"
                + "if(!m)return -1;"
                + "var a=m[4]!==undefined?parseFloat(m[4]):1;"
                + "if(a<0.15)return -1;"
                + "return 0.299*parseInt(m[1],10)+0.587*parseInt(m[2],10)+0.114*parseInt(m[3],10);"
                + "}"
                + "function isDarkSurface(el){"
                + "var cur=el;"
                + "while(cur&&cur.nodeType===1){"
                + "var lum=parseRgbLum(getComputedStyle(cur).backgroundColor);"
                + "if(lum>=0)return lum<128;"
                + "cur=cur.parentElement;"
                + "}"
                + "return !!(window.matchMedia&&window.matchMedia('(prefers-color-scheme: dark)').matches);"
                + "}"
                + "function ensureBar(id){"
                + "var el=document.getElementById(id);"
                + "if(el)return el;"
                + "el=document.createElement('div');"
                + "el.id=id;"
                + "el.setAttribute('data-sbx-ui','1');"
                + "el.setAttribute('aria-hidden','true');"
                + "var s=el.style;"
                + "s.position='fixed';"
                + "s.pointerEvents='none';"
                + "s.zIndex='2147483647';"
                + "s.borderRadius='9999px';"
                + "s.display='none';"
                + "s.opacity='0';"
                + "s.transition='opacity 220ms ease-out';"
                + "d.appendChild(el);"
                + "return el;"
                + "}"
                + "function findInnerScroller(axis){"
                + "var all=b.querySelectorAll('*'),best=null,bestArea=0;"
                + "for(var i=0;i<all.length&&i<500;i++){"
                + "var el=all[i];"
                + "if(el.getAttribute('data-sbx-ui')==='1')continue;"
                + "var st=getComputedStyle(el);"
                + "if(st.display==='none'||st.visibility==='hidden')continue;"
                + "var ov=axis==='y'?st.overflowY:st.overflowX;"
                + "if(ov!=='auto'&&ov!=='scroll'&&ov!=='overlay')continue;"
                + "var diff=axis==='y'?(el.scrollHeight-el.clientHeight):(el.scrollWidth-el.clientWidth);"
                + "if(diff<=4)continue;"
                + "var r=el.getBoundingClientRect();"
                + "if(r.width<80||r.height<60)continue;"
                + "var area=r.width*r.height;"
                + "if(area>bestArea){bestArea=area;best=el;}"
                + "}"
                + "return best;"
                + "}"
                + "function updateInnerBars(activeScroll){"
                + "var z=parseFloat(d.dataset.sbxZoom)||1,invZ=1/z;"
                + "var rootY=(d.scrollHeight>d.clientHeight+4)||(b.scrollHeight>b.clientHeight+4);"
                + "var rootX=(d.scrollWidth>d.clientWidth+4)||(b.scrollWidth>b.clientWidth+4);"
                + "var scV=null,scH=null;"
                + "if(!rootY){"
                + "if(!d.__sbxScDirty&&d.__sbxScV!==undefined){"
                + "var cv=d.__sbxScV;"
                + "if(cv&&(!cv.isConnected||(cv.scrollHeight-cv.clientHeight)<=4)){cv=findInnerScroller('y');d.__sbxScV=cv;}"
                + "scV=cv;"
                + "}else{scV=findInnerScroller('y');d.__sbxScV=scV;}"
                + "}else{d.__sbxScV=null;}"
                + "if(!rootX){"
                + "if(!d.__sbxScDirty&&d.__sbxScH!==undefined){"
                + "var ch0=d.__sbxScH;"
                + "if(ch0&&(!ch0.isConnected||(ch0.scrollWidth-ch0.clientWidth)<=4)){ch0=findInnerScroller('x');d.__sbxScH=ch0;}"
                + "scH=ch0;"
                + "}else{scH=findInnerScroller('x');d.__sbxScH=scH;}"
                + "}else{d.__sbxScH=null;}"
                + "d.__sbxScDirty=false;"
                + "var vw=window.innerWidth||d.clientWidth;"
                + "var vh=window.innerHeight||d.clientHeight;"
                + "var thick=3.5*invZ,inset=3*invZ,minLen=28*invZ;"
                + "var barV=document.getElementById('__sbx_inner_sb_v');"
                + "if(scV){"
                + "scV.style.scrollbarWidth='none';"
                + "var r=scV.getBoundingClientRect();"
                + "var topClear=(r.top<20?16:8)*invZ;"
                + "var botClear=((vh-r.bottom)<20?16:8)*invZ+(scH?8*invZ:0);"
                + "var trackTop=r.top*invZ+topClear;"
                + "var trackBot=r.bottom*invZ-botClear;"
                + "var trackLen=trackBot-trackTop;"
                + "if(trackLen>4){"
                + "barV=barV||ensureBar('__sbx_inner_sb_v');"
                + "var tMin=Math.min(minLen,trackLen);"
                + "var thumbLen=Math.max(tMin,Math.min(trackLen,trackLen*(scV.clientHeight/Math.max(1,scV.scrollHeight))));"
                + "var frac=Math.max(0,Math.min(1,scV.scrollTop/Math.max(1,scV.scrollHeight-scV.clientHeight)));"
                + "var topPos=trackTop+frac*(trackLen-thumbLen);"
                + "var leftPos=Math.min(r.right,vw)*invZ-inset-thick;"
                + "var darkV=isDarkSurface(scV);"
                + "var restOpV=darkV?'0.40':'0.38',actOpV=darkV?'0.72':'0.68';"
                + "barV.style.display='block';"
                + "barV.style.width=thick.toFixed(2)+'px';"
                + "barV.style.height=thumbLen.toFixed(2)+'px';"
                + "barV.style.top=topPos.toFixed(2)+'px';"
                + "barV.style.left=leftPos.toFixed(2)+'px';"
                + "barV.style.backgroundColor=darkV?'rgb(255,255,255)':'rgb(0,0,0)';"
                + "if(activeScroll){"
                + "clearTimeout(d.__sbxSettleV);"
                + "barV.style.transition='opacity 60ms linear';"
                + "barV.style.opacity=actOpV;"
                + "d.__sbxSettleV=setTimeout(function(){"
                + "barV.style.transition='opacity 220ms ease-out';"
                + "barV.style.opacity=restOpV;d.__sbxSettleV=0;"
                + "},900);"
                + "}else if(!d.__sbxSettleV){barV.style.opacity=restOpV;}"
                + "}else if(barV){barV.style.display='none';}"
                + "}else if(barV){barV.style.display='none';}"
                + "var barH=document.getElementById('__sbx_inner_sb_h');"
                + "if(scH){"
                + "scH.style.scrollbarWidth='none';"
                + "var rh=scH.getBoundingClientRect();"
                + "var leftClear=(rh.left<20?16:8)*invZ;"
                + "var rightClear=((vw-rh.right)<20?16:8)*invZ+(scV?8*invZ:0);"
                + "var trackLeft=rh.left*invZ+leftClear;"
                + "var trackRight=rh.right*invZ-rightClear;"
                + "var trackLenH=trackRight-trackLeft;"
                + "if(trackLenH>4){"
                + "barH=barH||ensureBar('__sbx_inner_sb_h');"
                + "var tMinH=Math.min(minLen,trackLenH);"
                + "var thumbLenH=Math.max(tMinH,Math.min(trackLenH,trackLenH*(scH.clientWidth/Math.max(1,scH.scrollWidth))));"
                + "var fracH=Math.max(0,Math.min(1,scH.scrollLeft/Math.max(1,scH.scrollWidth-scH.clientWidth)));"
                + "var leftPosH=trackLeft+fracH*(trackLenH-thumbLenH);"
                + "var topPosH=Math.min(rh.bottom,vh)*invZ-inset-thick;"
                + "var darkH=isDarkSurface(scH);"
                + "var restOpH=darkH?'0.40':'0.38',actOpH=darkH?'0.72':'0.68';"
                + "barH.style.display='block';"
                + "barH.style.height=thick.toFixed(2)+'px';"
                + "barH.style.width=thumbLenH.toFixed(2)+'px';"
                + "barH.style.left=leftPosH.toFixed(2)+'px';"
                + "barH.style.top=topPosH.toFixed(2)+'px';"
                + "barH.style.backgroundColor=darkH?'rgb(255,255,255)':'rgb(0,0,0)';"
                + "if(activeScroll){"
                + "clearTimeout(d.__sbxSettleH);"
                + "barH.style.transition='opacity 60ms linear';"
                + "barH.style.opacity=actOpH;"
                + "d.__sbxSettleH=setTimeout(function(){"
                + "barH.style.transition='opacity 220ms ease-out';"
                + "barH.style.opacity=restOpH;d.__sbxSettleH=0;"
                + "},900);"
                + "}else if(!d.__sbxSettleH){barH.style.opacity=restOpH;}"
                + "}else if(barH){barH.style.display='none';}"
                + "}else if(barH){barH.style.display='none';}"
                + "}"
                + "function fit(){"
                + "var aw=parseInt(d.dataset.sbxAvailW,10)||" + availWdp + ";"
                + "var ah=parseInt(d.dataset.sbxAvailH,10)||" + availHdp + ";"
                + "var ph=d.dataset.sbxPhone==='1';"
                + "if(b.childElementCount===0&&(b.textContent||'').trim().length===0)return;"
                + "if(d.__sbxInFit)return;"
                + "d.__sbxInFit=true;"
                + "d.__sbxScDirty=true;"
                + "try{"
                + "d.style.zoom='';"
                + "if(d.dataset.sbxOwnW==='1'){d.style.removeProperty('max-width');b.style.removeProperty('max-width');d.style.removeProperty('box-sizing');b.style.removeProperty('box-sizing');delete d.dataset.sbxOwnW;}"
                + "if(d.dataset.sbxOwnH==='1'){d.style.removeProperty('max-height');b.style.removeProperty('max-height');delete d.dataset.sbxOwnH;}"
                + "if(d.dataset.sbxOwnMinH==='1'){d.style.removeProperty('min-height');b.style.removeProperty('min-height');delete d.dataset.sbxOwnMinH;}"
                + "var fixed=b.querySelectorAll('[data-sbx-vw-fix]');"
                + "for(var f=0;f<fixed.length;f++){fixed[f].style.removeProperty('width');fixed[f].removeAttribute('data-sbx-vw-fix');}"
                + "var csD0=getComputedStyle(d),csB0=getComputedStyle(b);"
                + "var origMinHD=parseFloat(csD0.minHeight)||0,origMinHB=parseFloat(csB0.minHeight)||0;"
                + "var isLockedShell=csD0.overflowY==='hidden'||csB0.overflowY==='hidden'||origMinHD>ah+1||origMinHB>ah+1;"
                + "if(ph&&aw>100){"
                + "d.style.setProperty('max-width',aw+'px','important');"
                + "b.style.setProperty('max-width',aw+'px','important');"
                + "d.style.setProperty('box-sizing','border-box','important');"
                + "b.style.setProperty('box-sizing','border-box','important');"
                + "d.dataset.sbxOwnW='1';"
                + "}"
                + "if(ah>100&&isLockedShell){"
                + "d.style.setProperty('max-height',ah+'px','important');"
                + "b.style.setProperty('max-height',ah+'px','important');"
                + "d.dataset.sbxOwnH='1';"
                + "if(origMinHD>ah){d.style.setProperty('min-height',ah+'px','important');d.dataset.sbxOwnMinH='1';}"
                + "if(origMinHB>ah){b.style.setProperty('min-height',ah+'px','important');d.dataset.sbxOwnMinH='1';}"
                + "}"
                + "void d.offsetWidth;"
                + "var nw=Math.max(d.scrollWidth,b.scrollWidth);"
                + "var ch=b.children;"
                + "for(var i=0;i<ch.length&&i<10;i++){"
                + "if(ch[i].getAttribute('data-sbx-ui')==='1')continue;"
                + "var cw=ch[i].scrollWidth||0;if(cw>nw)nw=cw;"
                + "}"
                + "var z=1;"
                + "if(ph&&aw>100&&nw>aw+2){"
                + "z=Math.max(" + MIN_FIT_SCALE + ",Math.floor((aw/nw)*1000)/1000);"
                + "if(z>0.995)z=1;"
                + "if(z<1){"
                + "var preW=Math.floor(aw/z);"
                + "d.style.setProperty('max-width',preW+'px','important');"
                + "b.style.setProperty('max-width',preW+'px','important');"
                + "if(d.dataset.sbxOwnH==='1'){"
                + "var preH=Math.floor(ah/z);"
                + "d.style.setProperty('max-height',preH+'px','important');"
                + "b.style.setProperty('max-height',preH+'px','important');"
                + "if(origMinHD>preH){d.style.setProperty('min-height',preH+'px','important');d.dataset.sbxOwnMinH='1';}else{d.style.removeProperty('min-height');}"
                + "if(origMinHB>preH){b.style.setProperty('min-height',preH+'px','important');d.dataset.sbxOwnMinH='1';}else{b.style.removeProperty('min-height');}"
                + "}"
                + "d.style.zoom=String(z);"
                + "var vwCands=b.querySelectorAll('body > *,body > * > *,body > * > * > *');"
                + "for(var k=0;k<vwCands.length&&k<24;k++){"
                + "var tw=vwCands[k];"
                + "if(tw.getAttribute('data-sbx-ui')==='1')continue;"
                + "var twW=parseFloat(getComputedStyle(tw).width)||0;"
                + "if(Math.abs(twW-aw)<4&&preW>aw+4){"
                + "tw.style.setProperty('width','100%','important');"
                + "tw.setAttribute('data-sbx-vw-fix','1');"
                + "}"
                + "}"
                + "}"
                + "}"
                + "d.dataset.sbxZoom=String(z);"
                + "var eh=ah/z,ew=aw/z;"
                + "var hasInnerY=!!findInnerScroller('y');"
                + "var nh=Math.max(d.scrollHeight,b.scrollHeight);"
                + "var csD=getComputedStyle(d),csB=getComputedStyle(b);"
                + "if(!hasInnerY&&nh>eh+4){"
                + "if(csD.overflowY==='hidden')d.style.overflowY='auto';"
                + "if(csB.overflowY==='hidden'&&b.scrollHeight>eh+4){b.style.overflowY='auto';if(d.dataset.sbxOwnH==='1')b.style.removeProperty('max-height');}"
                + "}"
                + "if(nw>ew+4){"
                + "if(csD.overflowX==='hidden')d.style.overflowX='auto';"
                + "if(csB.overflowX==='hidden'&&b.scrollWidth>ew+4)b.style.overflowX='auto';"
                + "}"
                + "updateInnerBars(false);"
                + "}finally{d.__sbxInFit=false;}"
                + "}"
                + "fit();"
                + "if(!d.dataset.sbxObs){"
                + "d.dataset.sbxObs='1';"
                + "var t=0;"
                + "if(typeof ResizeObserver!=='undefined'){"
                + "new ResizeObserver(function(){d.__sbxScDirty=true;if(d.__sbxInFit)return;clearTimeout(t);t=setTimeout(fit,120);}).observe(b);"
                + "}"
                + "if(typeof MutationObserver!=='undefined'){"
                + "new MutationObserver(function(){d.__sbxScDirty=true;if(d.__sbxInFit)return;clearTimeout(t);t=setTimeout(fit,150);}).observe(b,{childList:true,subtree:true});"
                + "}"
                + "var sbRaf=0;"
                + "document.addEventListener('scroll',function(){if(d.__sbxInFit||sbRaf)return;sbRaf=requestAnimationFrame(function(){sbRaf=0;if(!d.__sbxInFit)updateInnerBars(true);});},{capture:true,passive:true});"
                + "}"
                + "var bVis=getComputedStyle(b).visibility;"
                + "var txt=(b.textContent||'').trim();"
                + "var empty=txt.length===0&&!b.querySelector('svg,img,canvas,input,button');"
                + "var loading=empty||bVis==='hidden'||b.classList.contains('loading')||d.classList.contains('loading');"
                + "return loading?'loading':'ready';"
                + "})();";
    }

    // ----------------------------------------- Safe band computation

    private static int availablePopupWidth(Activity activity) {
        int[] band = computeSafeBand(activity, null);
        return Math.max(25, (band[2] - band[0]) - 2 * band[5]);
    }

    private static int availablePopupHeight(Activity activity) {
        int[] band = computeSafeBand(activity, null);
        return Math.max(25, band[3] - (band[1] + band[6]));
    }

    /**
     * Returns {@code [safeLeft, topSafe, safeRight, bottomSafe, isPhone (0|1), hMargin, vMargin, hasBottomObstruction (0|1)]}
     * in window coordinates.
     */
    private static int[] computeSafeBand(Activity activity, Object presenterOrNull) {
        View decor = activity.getWindow().getDecorView();
        Rect vis = new Rect();
        decor.getWindowVisibleDisplayFrame(vis);
        if (vis.width() <= 0 || vis.height() <= 0) {
            int dw = decor.getWidth() > 0 ? decor.getWidth()
                    : activity.getResources().getDisplayMetrics().widthPixels;
            int dh = decor.getHeight() > 0 ? decor.getHeight()
                    : activity.getResources().getDisplayMetrics().heightPixels;
            vis.set(0, 0, dw, dh);
        } else {
            int[] inWin = new int[2];
            int[] onScr = new int[2];
            decor.getLocationInWindow(inWin);
            decor.getLocationOnScreen(onScr);
            vis.offset(inWin[0] - onScr[0], inWin[1] - onScr[1]);
        }

        int decorHeight = decor.getHeight() > 0 ? decor.getHeight() : vis.bottom;
        int topInset = vis.top;
        int bottomInset = 0;
        WindowInsets insets = decor.getRootWindowInsets();
        if (insets != null) {
            android.graphics.Insets bar = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            topInset = Math.max(topInset, bar.top);
            bottomInset = bar.bottom;
        }

        int toolbarBottom = topToolbarBottom(activity, decorHeight, topInset);
        int topSafe = Math.max(vis.top, Math.max(topInset, toolbarBottom));

        int bottomBarTop = bottomToolbarTop(activity, decorHeight);
        int anchorGap = dimenPx(activity, "extension_action_popup_anchor_gap");
        if (anchorGap <= 0) anchorGap = dp(activity, 8f);
        int vMargin = dp(activity, POPUP_V_MARGIN_DP);

        int bottomSafe = vis.bottom - vMargin;
        boolean hasBottomObstruction = false;
        if (bottomBarTop > 0 && bottomBarTop <= vis.bottom) {
            bottomSafe = Math.min(bottomSafe, bottomBarTop - anchorGap);
            hasBottomObstruction = true;
        } else if (bottomInset > 0 && vis.bottom >= decorHeight - 2) {
            bottomSafe = Math.min(bottomSafe, decorHeight - bottomInset - vMargin);
        }

        if (presenterOrNull != null) {
            Rect anchorBounds = resolveAnchorBounds(presenterOrNull, vis);
            if (anchorBounds != null && anchorBounds.top > decorHeight / 2
                    && anchorBounds.top <= vis.bottom) {
                bottomSafe = Math.min(bottomSafe, anchorBounds.top - anchorGap);
                hasBottomObstruction = true;
            }
        }

        float density = activity.getResources().getDisplayMetrics().density;
        if (density <= 0f) density = 1f;
        int safeWidth = Math.max(1, vis.width());
        boolean isPhone = (safeWidth / density) < PHONE_MAX_WIDTH_DP;

        int hMargin = isPhone ? dp(activity, PHONE_H_MARGIN_DP)
                : dimenPx(activity, "extension_action_popup_margin");
        if (hMargin <= 0) hMargin = dp(activity, 10f);

        return new int[]{
                vis.left,
                topSafe,
                vis.right,
                Math.max(topSafe + vMargin + 25, bottomSafe),
                isPhone ? 1 : 0,
                hMargin,
                vMargin,
                hasBottomObstruction ? 1 : 0
        };
    }

    private static Rect resolveAnchorBounds(Object presenter, Rect windowBounds) {
        try {
            Method m = presenter.getClass().getDeclaredMethod("getUsableAnchorView", Rect.class);
            m.setAccessible(true);
            Object anchor = m.invoke(presenter, windowBounds);
            if (!(anchor instanceof View)) return null;
            Method bm = presenter.getClass().getDeclaredMethod("getViewBoundsInWindow", View.class);
            bm.setAccessible(true);
            Object r = bm.invoke(presenter, anchor);
            return r instanceof Rect ? (Rect) r : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Returns the bottom y coordinate (in window coordinates) of Samsung Browser's top
     * toolbar when it sits in the top third of the window, or 0 otherwise.
     */
    private static int topToolbarBottom(Activity activity, int decorHeight, int topInset) {
        try {
            String pkg = activity.getPackageName();
            android.content.res.Resources res = activity.getResources();
            String[] names = { "toolbar", "toolbar_outer", "toolbar_layout" };
            for (String name : names) {
                int id = res.getIdentifier(name, "id", pkg);
                if (id == 0) continue;
                View v = activity.findViewById(id);
                if (v != null && v.isShown() && v.getHeight() > 0) {
                    int[] loc = new int[2];
                    v.getLocationInWindow(loc);
                    if (loc[1] < decorHeight / 3) {
                        int bottom = loc[1] + v.getHeight();
                        if (bottom > 0 && bottom < decorHeight / 2) {
                            return bottom;
                        }
                    }
                    return 0;
                }
            }
            if (isLandscape(activity)) {
                int tbDimen = dimenPx(activity, "toolbar_height");
                if (tbDimen > 0) return topInset + tbDimen;
            }
        } catch (Throwable ignored) { }
        return 0;
    }

    /**
     * Returns the top y coordinate (in window coordinates) of Samsung Browser's bottom
     * toolbar when it is visible in the bottom third of the window, or 0 otherwise.
     */
    private static int bottomToolbarTop(Activity activity, int decorHeight) {
        try {
            String pkg = activity.getPackageName();
            android.content.res.Resources res = activity.getResources();
            String[] names = { "bottombar", "bottombar_layout", "bottom_bar", "toolbar", "toolbar_outer" };
            int minTop = 0;
            for (String name : names) {
                int id = res.getIdentifier(name, "id", pkg);
                if (id == 0) continue;
                View v = activity.findViewById(id);
                if (v != null && v.isShown() && v.getHeight() > 0) {
                    int[] loc = new int[2];
                    v.getLocationInWindow(loc);
                    if (loc[1] > (decorHeight * 2) / 3) {
                        if (minTop == 0 || loc[1] < minTop) {
                            minTop = loc[1];
                        }
                    }
                }
            }
            return minTop;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static Activity resolveActivity(Object contentsOrActivity) {
        if (contentsOrActivity instanceof Activity) {
            return (Activity) contentsOrActivity;
        }
        if (contentsOrActivity != null) {
            Object act = field(contentsOrActivity, "mTerraceActivity");
            if (act instanceof Activity) return (Activity) act;
            act = field(contentsOrActivity, "mActivity");
            if (act instanceof Activity) return (Activity) act;
        }
        return lastTrackedActivity();
    }

    private static boolean isLandscape(Activity activity) {
        return activity.getResources().getConfiguration().orientation
                == Configuration.ORIENTATION_LANDSCAPE;
    }

    private static boolean isNightMode(Activity activity) {
        return (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    // ------------------------------------------------------- auto-dismiss

    /** Injected at the head of the CalledByNative ExtensionActionPopupContents.launchExtensionView. */
    public static void popupShown(Object contents) {
        sActivePopup = new WeakReference<>(contents);
    }

    /**
     * Injected at the head of ExtensionActionPopupContents.dismissPopup — returns
     * {@code true} when the caller (the injected prologue) must RETURN before the stock
     * body. The card animates out (alpha -> 0, scale -> 0.96) over {@link #CLOSE_ANIM_MS},
     * and only then does the real {@code dismissPopup} run reflectively.
     */
    public static boolean popupDismissed(Object contents) {
        if (contents == null) return false;
        if (sDismissPassthrough) {
            sDismissPassthrough = false;
            if (sActivePopup.get() == contents) sActivePopup.clear();
            cancelPendingReveal();
            cancelPendingFit();
            PopupScrollbarView sb = sScrollbarView.get();
            if (sb != null) {
                sb.detach();
                sScrollbarView.clear();
            }
            return false;
        }
        if (sCloseAnimRunning) {
            return true;
        }
        if (sActivePopup.get() != contents) {
            return false;
        }
        Runnable realDismiss = new Runnable() {
            @Override
            public void run() {
                sDismissPassthrough = true;
                try {
                    runRealDismiss(contents);
                } finally {
                    sDismissPassthrough = false;
                }
            }
        };
        if (!startCloseAnimation(contents, realDismiss)) {
            realDismiss.run();
        }
        return true;
    }

    private static boolean startCloseAnimation(final Object contents, final Runnable realClose) {
        try {
            View content = popupContentView(contents);
            View dimView = popupDimView(contents);
            return startCloseAnimation(content, dimView, realClose);
        } catch (Throwable t) {
            Log.i(TAG, "popup close anim failed: " + t);
            return false;
        }
    }

    private static boolean startCloseAnimation(final View content, final View dimView,
                                               final Runnable realClose) {
        if (content == null || !content.isAttachedToWindow() || content.getAlpha() < 0.05f) return false;
        try {
            sCloseAnimRunning = true;
            int w = content.getWidth();
            int h = content.getHeight();
            if (w > 0) content.setPivotX(w / 2f);
            if (h > 0) content.setPivotY(h);
            content.animate().cancel();
            if (dimView != null) dimView.animate().cancel();
            content.animate()
                    .alpha(0f)
                    .scaleX(0.96f)
                    .scaleY(0.96f)
                    .setDuration(CLOSE_ANIM_MS)
                    .setInterpolator(new DecelerateInterpolator())
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            finishClose(content, dimView, realClose);
                        }
                    })
                    .start();
            if (dimView != null) {
                dimView.animate().alpha(0f).setDuration(CLOSE_ANIM_MS)
                        .setInterpolator(new DecelerateInterpolator()).start();
            }
            final Runnable timeout = new Runnable() {
                @Override
                public void run() {
                    finishClose(content, dimView, realClose);
                }
            };
            sPendingCloseTimeout = timeout;
            MAIN_HANDLER.postDelayed(timeout, CLOSE_ANIM_MS + 250);
            return true;
        } catch (Throwable t) {
            sCloseAnimRunning = false;
            Log.i(TAG, "popup close anim failed: " + t);
            return false;
        }
    }

    private static void finishClose(View content, View dimView, Runnable realClose) {
        if (!sCloseAnimRunning) return;
        sCloseAnimRunning = false;
        Runnable timeout = sPendingCloseTimeout;
        sPendingCloseTimeout = null;
        if (timeout != null) MAIN_HANDLER.removeCallbacks(timeout);
        try {
            content.animate().cancel();
            if (dimView != null) dimView.animate().cancel();
        } catch (Throwable ignored) { }
        realClose.run();
    }

    private static void runRealDismiss(Object contents) {
        try {
            Method m = contents.getClass().getDeclaredMethod("dismissPopup");
            m.setAccessible(true);
            m.invoke(contents);
        } catch (Throwable t) {
            Log.i(TAG, "popup real dismiss failed: " + t);
        }
    }

    /**
     * The card view for the live contents: {@code FloatingPopupPresenter.mShadowHost}
     * (so shadow + content fade together), falling back to {@code mContentView} and the
     * PopupWindow's content view. Null when the popup is already tearing down.
     */
    private static View popupContentView(Object contents) {
        try {
            Object popup = field(contents, "mPopup");
            Object presenter = popup != null ? field(popup, "mPresenter") : null;
            if (presenter != null) {
                Object shadowHost = field(presenter, "mShadowHost");
                if (shadowHost instanceof View) return (View) shadowHost;
                View v = (View) field(presenter, "mContentView");
                if (v != null) return v;
                PopupWindow pw = (PopupWindow) field(presenter, "mPopupWindow");
                if (pw != null) return pw.getContentView();
            }
        } catch (Throwable ignored) { }
        return null;
    }

    /** The dim view for the live contents if present, else our {@link #sDimView}, or null. */
    private static View popupDimView(Object contents) {
        try {
            Object popup = field(contents, "mPopup");
            Object presenter = popup != null ? field(popup, "mPresenter") : null;
            if (presenter != null) {
                Object dv = field(presenter, "mDimView");
                if (dv instanceof View) return (View) dv;
            }
        } catch (Throwable ignored) { }
        return sDimView;
    }

    /** Injected at the head of TabManager.onCurrentTabChanged. */
    public static void onTabChanged(Object tab) {
        Object contents = sActivePopup.get();
        if (contents == null) return;
        Log.i(TAG, "trigger: current tab changed (popup showing)");
        dismissActive("tab change");
    }

    /** Injected at the head of TabManager.onBackgroundTabOpened. */
    public static void onBackgroundTabOpened(int tabId) {
        Object contents = sActivePopup.get();
        if (contents == null) return;
        Log.i(TAG, "trigger: background tab opened " + tabId + " (popup showing)");
        dismissActive("background tab");
    }

    /**
     * Injected at the head of Terrace.notifyDidStartNavigation. Navigations inside the
     * popup's own web view (the extension renderer) are skipped.
     */
    public static void onNavigationStarted(Object terrace, Object handle) {
        if (terrace == null) return;
        Object contents = sActivePopup.get();
        if (contents == null) return;
        try {
            Object attached = field(contents, "mAttachedTerrace");
            Object extTerrace = field(contents, "mExtensionsTerrace");
            if (attached == terrace || extTerrace == terrace) return;
        } catch (Throwable ignored) { }
        dismissActive("navigation");
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, Field> FIELD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<String, Integer> DIMEN_ID_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile Method sResizeWebContentsMethod;
    private static volatile Class<?> sJsCallbackClass;
    private static volatile Method sEvalJsMethod;
    private static volatile Method sDismissPopupMethod;
    private static volatile Method sGetFocusedActivityMethod;

    private static void dismissActive(String reason) {
        Object contents = sActivePopup.get();
        if (contents == null) return;
        try {
            Method m = sDismissPopupMethod;
            if (m == null) {
                m = contents.getClass().getDeclaredMethod("dismissPopup");
                m.setAccessible(true);
                sDismissPopupMethod = m;
            }
            m.invoke(contents);
            Log.i(TAG, "popup auto-dismissed on " + reason);
        } catch (Throwable t) {
            Log.i(TAG, "popup auto-dismiss failed: " + t);
        }
    }

    // ---------------------------------------------------------------- Samsung access

    private static Activity lastTrackedActivity() {
        try {
            Method m = sGetFocusedActivityMethod;
            if (m == null) {
                m = Class.forName("com.sec.terrace.TerraceApplicationStatus")
                        .getMethod("getLastTrackedFocusedActivity");
                sGetFocusedActivityMethod = m;
            }
            Object status = m.invoke(null);
            return status instanceof Activity ? (Activity) status : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static int dp(Activity activity, float dp) {
        return Math.round(dp * activity.getResources().getDisplayMetrics().density);
    }

    private static int clamp(int v, int min, int max) {
        return max < min ? Math.max(1, max) : Math.max(min, Math.min(v, max));
    }

    private static int dimenPx(Activity activity, String name) {
        try {
            Integer rid = DIMEN_ID_CACHE.get(name);
            if (rid == null) {
                rid = activity.getResources().getIdentifier(name, "dimen",
                        activity.getPackageName());
                DIMEN_ID_CACHE.putIfAbsent(name, rid);
            }
            return rid == 0 ? 0
                    : activity.getResources().getDimensionPixelOffset(rid);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int intField(Object holder, String name, int fallback) {
        Object v = field(holder, name);
        return v instanceof Integer ? (Integer) v : fallback;
    }

    private static Object field(Object holder, String name) {
        if (holder == null) return null;
        Class<?> cls = holder.getClass();
        String key = cls.getName() + "#" + name;
        Field cached = FIELD_CACHE.get(key);
        if (cached != null) {
            try {
                return cached.get(holder);
            } catch (Throwable ignored) {
                return null;
            }
        }
        Class<?> c = cls;
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                FIELD_CACHE.putIfAbsent(key, f);
                return f.get(holder);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }
}
