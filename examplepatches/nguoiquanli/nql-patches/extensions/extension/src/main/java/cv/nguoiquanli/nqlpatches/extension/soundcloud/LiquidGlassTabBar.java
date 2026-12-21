package cv.nguoiquanli.nqlpatches.extension.soundcloud;

// Adapted from 2kshoka/morphe-patches v1.11.1.

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.graphics.BlendMode;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.method.SingleLineTransformationMethod;
import android.util.Log;
import android.util.TypedValue;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * Liquid Glass bottom navigation for SoundCloud.
 *
 * - Floating rounded capsule at the bottom, tabs inside it.
 * - Real-time backdrop blur + refraction + RGB dispersion behind the bar and the mini-player capsule.
 * - Sliding glass "lens" over the selected tab (drag across tabs to switch).
 * - The stock Search tab is untouched; the middle "+" tab is drawn transparent, without a label.
 *
 * The look is fixed (no settings screen): transparency 75%, refraction 30dp, blur 4dp, RGB 1.0.
 */
@SuppressLint({"NewApi", "ClickableViewAccessibility"})
public final class LiquidGlassTabBar {

    private static final String TAG = "LiquidGlass";

    private static final float TRANSPARENCY_PCT = 50f;
    private static final float CAPSULE_MARGIN_DP = 14f;
    // logcat showed the stock tab row flipping between 56dp and 66dp (an animated Material transition that
    // runs when a tab is selected); the 56dp state is the correct one, so the row is pinned to it
    private static final float MENU_HEIGHT_DP = 56f;
    // how far above the bar the grown lens (and the glass behind it) may reach
    private static final float LENS_OVERFLOW_DP = 24f;
    private static final float REFRACTION_DP = 30f;
    private static final float BLUR_DP = 4f;
    private static final float DISPERSION = 1.2f;

    // Only marks views that already have a controller. The controller is kept alive by the listeners
    // it registers on the bar itself, so this map must not reference it.
    private static final WeakHashMap<View, Boolean> ATTACHED = new WeakHashMap<>();
    private static WeakReference<Controller> ACTIVE_CONTROLLER = new WeakReference<>(null);

    private static final String INTERACTIVE_HIGHLIGHT_SHADER =
            "uniform float2 size;\n" +
            "layout(color) uniform half4 color;\n" +
            "uniform float radius;\n" +
            "uniform float2 position;\n" +
            "half4 main(float2 coord) {\n" +
            "    float dist = distance(coord, position);\n" +
            "    float intensity = smoothstep(radius, radius * 0.5, dist);\n" +
            "    return color * intensity;\n" +
            "}\n";

    private LiquidGlassTabBar() {
    }

    /**
     * Called from the end of the BottomTabBar constructor (injected by the patch).
     * The real work is postponed until the view is attached to a window: by then the constructor
     * chain is finished, the children exist and we are on the UI thread. Every failure is swallowed:
     * the worst case is the stock tab bar, never a crash.
     */
    public static void attach(View view) {
        if (!PatchMenu.glass(view)) return;
        try {
            if (!(view instanceof ViewGroup)) return;
            synchronized (ATTACHED) {
                if (ATTACHED.containsKey(view)) return;
                ATTACHED.put(view, Boolean.TRUE);
            }
            if (view.isAttachedToWindow()) {
                installNow((ViewGroup) view);
                return;
            }
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                    v.removeOnAttachStateChangeListener(this);
                    installNow((ViewGroup) v);
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "attach failed", t);
        }
    }

    public static void wakeMiniPlayerVisualizer() {
        Controller ctrl = ACTIVE_CONTROLLER.get();
        if (ctrl != null) {
            ctrl.wakeMiniVisualizer();
        }
    }

    private static void installNow(ViewGroup view) {
        Controller controller = null;
        try {
            controller = new Controller(view);
            controller.install();
            ACTIVE_CONTROLLER = new WeakReference<>(controller);
        } catch (Throwable t) {
            Log.e(TAG, "install failed, falling back to the stock tab bar", t);
            if (controller != null) controller.teardown();
            synchronized (ATTACHED) {
                ATTACHED.remove(view);
            }
        }
    }

    /** Transparent "+" glyph on a faint glass chip. Replaces the stock gray-filled create icon. */
    private static final class PlusIconDrawable extends Drawable {
        final boolean dark;
        private final float density;
        private final Paint glyph = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chipFill = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint chipRim = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF chip = new RectF();

        PlusIconDrawable(float density, boolean dark) {
            this.density = density;
            this.dark = dark;
            int base = dark ? 255 : 0;
            glyph.setStyle(Paint.Style.STROKE);
            glyph.setStrokeCap(Paint.Cap.ROUND);
            glyph.setStrokeWidth(1.5f * density);
            glyph.setColor(Color.argb(215, base, base, base));
            chipFill.setStyle(Paint.Style.FILL);
            chipFill.setColor(Color.argb(dark ? 30 : 22, base, base, base));
            chipRim.setStyle(Paint.Style.STROKE);
            chipRim.setStrokeWidth(0.8f * density);
            chipRim.setColor(Color.argb(dark ? 110 : 80, base, base, base));
        }

        @Override
        public int getIntrinsicWidth() {
            return Math.round(30f * density);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(24f * density);
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float cx = b.exactCenterX();
            float cy = b.exactCenterY();
            float pad = 0.5f * density;
            chip.set(b.left + pad, b.top + pad, b.right - pad, b.bottom - pad);
            float r = Math.min(chip.width(), chip.height()) * 0.5f;
            canvas.drawRoundRect(chip, r, r, chipFill);
            canvas.drawRoundRect(chip, r, r, chipRim);
            float arm = Math.min(chip.width(), chip.height()) * 0.24f;
            canvas.drawLine(cx - arm, cy, cx + arm, cy, glyph);
            canvas.drawLine(cx, cy - arm, cx, cy + arm, glyph);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static final class Controller implements
            View.OnAttachStateChangeListener,
            View.OnLayoutChangeListener,
            ViewTreeObserver.OnPreDrawListener,
            ViewTreeObserver.OnScrollChangedListener,
            ViewTreeObserver.OnGlobalLayoutListener,
            Choreographer.FrameCallback {

        private final ViewGroup bar;
        private final float density;
        private final float touchSlopSq;

        private final GlassBackgroundDrawable bgDrawable;
        private final GlassOverlayDrawable fgDrawable;

        private RuntimeShader barShader;
        private RuntimeShader pillDispersionShader;
        private RuntimeShader highlightShader;
        private RuntimeShader miniLensShader;

        private RenderNode backdropNode;
        private RenderNode barGlassNode;
        private RenderNode pillCombinedNode;
        private RenderNode pillGlassNode;

        private RenderEffect baseEffect;
        private float baseEffectBlurPx = -1f;
        private final float[] barKey = new float[8];
        private final float[] barKeyLast = new float[8];
        private boolean barValid = false;

        private final ArrayList<View> visibleTabs = new ArrayList<>();
        private final ArrayList<RectF> tabRects = new ArrayList<>();
        private final ArrayList<RectF> rectPool = new ArrayList<>();
        private float tabsTop = 0f;
        private float tabsBottom = 0f;
        private View plusTabView;
        private long lastPlusScanMs = 0L;

        private final RectF outerRect = new RectF();
        private final RectF pillRect = new RectF();
        private final RectF miniRect = new RectF();
        private final Path clipPath = new Path();
        private final Path capsulePath = new Path();
        private float capsuleRadius = 0f;
        // capsule height is measured once per bar size and then kept (see updateGeometry)
        private float capFrozenH = -1f;
        private float capFrozenBarW = -1f;
        private float capFrozenBarH = -1f;
        private float tabsCenterY = 0f;
        private float lastLoggedTabsH = -1f;
        private final Paint bloomPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float[] tmpCX = new float[1];
        private final float[] tmpW = new float[1];

        private final HashSet<View> ancestorSet = new HashSet<>();
        private final ArrayList<View> baseChain = new ArrayList<>();
        private final int[] tmpLoc3 = new int[2];
        private Drawable themeWindowBg;
        private boolean baseLogged = false;
        private final WeakHashMap<View, Drawable> miniOriginalBg = new WeakHashMap<>();
        private final WeakHashMap<View, MiniPlayerGlassDrawable> miniDrawables = new WeakHashMap<>();
        private ViewGroup miniPager;
        private View miniPageRoot;
        private long lastPageScanMs = 0L;
        private boolean bgReplacedLogged = false;

        // ancestors whose clipChildren is switched off only while the lens is pressed / animating
        private final ArrayList<ViewGroup> clipTouched = new ArrayList<>();
        private final ArrayList<Boolean> clipPrev = new ArrayList<>();
        private boolean overflowOn = false;
        private final int[] tmpLoc = new int[2];
        private final int[] tmpLoc2 = new int[2];

        private boolean attached = false;
        private boolean capturing = false;
        private boolean frameScheduled = false;
        private boolean failureLogged = false;
        private long lastFrameNs = 0L;
        private long lastMiniSearchMs = 0L;

        private View miniPlayerPill;
        private View miniPlayerSheet;

        private Window hookedWindow;
        private Window.Callback origWindowCallback;
        private Window.Callback proxyWindowCallback;
        private volatile boolean hookActive = false;
        private boolean windowHooked = false;
        private ViewTreeObserver registeredObserver;

        // lens pill springs
        private int currentIndex = 0;
        private float springValue = 0f, springVel = 0f, springTarget = 0f;
        private float pressProgress = 0f, pressVel = 0f, pressTarget = 0f;
        private float scaleX = 1f, scaleXVel = 0f, scaleXTarget = 1f;
        private float scaleY = 1f, scaleYVel = 0f, scaleYTarget = 1f;
        private float dragVelocity = 0f;
        private float spX = 0f, spV = 0f;

        // touch
        private boolean directBarCapture = false;
        private boolean trackingTouch = false;
        private boolean isDragging = false;
        private float downX, downY, lastTouchX;
        private int touchStartIndex = 0;
        private int touchDownTargetIndex = 0;

        Controller(ViewGroup bar) {
            this.bar = bar;
            this.density = bar.getResources().getDisplayMetrics().density;
            float slop = ViewConfiguration.get(bar.getContext()).getScaledTouchSlop();
            this.touchSlopSq = slop * slop;
            this.bgDrawable = new GlassBackgroundDrawable();
            this.fgDrawable = new GlassOverlayDrawable();
            if (Build.VERSION.SDK_INT >= 33) {
                // Each shader is compiled on its own: if one fails on a given GPU/ROM, the matching effect
                // falls back to plain translucent drawing (every call site null-checks them).
                barShader = safeShader(LiquidGlassControls.PILL_REFRACTION_DISPERSION_SHADER);
                pillDispersionShader = safeShader(LiquidGlassControls.PILL_REFRACTION_DISPERSION_SHADER);
                miniLensShader = safeShader(LiquidGlassControls.PILL_REFRACTION_DISPERSION_SHADER);
                highlightShader = safeShader(INTERACTIVE_HIGHLIGHT_SHADER);
            }
        }

        private RuntimeShader safeShader(String src) {
            try {
                return new RuntimeShader(src);
            } catch (Throwable t) {
                logOnce(t);
                return null;
            }
        }

        private void logOnce(Throwable t) {
            if (failureLogged) return;
            failureLogged = true;
            Log.e(TAG, "liquid glass failure (logged once)", t);
        }

        void install() {
            bar.setWillNotDraw(false);
            bar.setBackground(bgDrawable);
            bar.getOverlay().add(fgDrawable);
            try {
                Method m = bar.getClass().getMethod("setItemActiveIndicatorEnabled", boolean.class);
                m.invoke(bar, false);
            } catch (Throwable ignored) {
            }
            bar.addOnAttachStateChangeListener(this);
            bar.addOnLayoutChangeListener(this);
            if (bar.isAttachedToWindow()) onViewAttachedToWindow(bar);
        }

        void wakeMiniVisualizer() {
            if (!attached) return;
            bar.post(() -> {
                if (!attached || isPlayerExpanded()) return;
                for (View page : miniDrawables.keySet()) {
                    if (page != null && page.isAttachedToWindow() && page.isShown()) {
                        page.postInvalidateOnAnimation();
                    }
                }
            });
        }

        private int lensPad() {
            return Math.round(dpf(LENS_OVERFLOW_DP));
        }

        // While the lens is grown it reaches above the bar view, and the parents clip their children to
        // their own bounds. Clipping is switched off for a few parents, but only for as long as the lens
        // animation runs, then the original flags are put back.
        private void setLensOverflow(boolean on) {
            if (on == overflowOn) return;
            overflowOn = on;
            if (on) {
                clipTouched.clear();
                clipPrev.clear();
                ViewParent p = bar.getParent();
                for (int i = 0; i < 4 && p instanceof ViewGroup; i++) {
                    ViewGroup vg = (ViewGroup) p;
                    clipTouched.add(vg);
                    clipPrev.add(vg.getClipChildren());
                    vg.setClipChildren(false);
                    p = vg.getParent();
                }
            } else {
                for (int i = 0; i < clipTouched.size(); i++) {
                    clipTouched.get(i).setClipChildren(clipPrev.get(i));
                }
                clipTouched.clear();
                clipPrev.clear();
            }
        }

        void teardown() {
            attached = false;
            setLensOverflow(false);
            try {
                bar.removeOnAttachStateChangeListener(this);
                bar.removeOnLayoutChangeListener(this);
                if (registeredObserver != null && registeredObserver.isAlive()) {
                    registeredObserver.removeOnPreDrawListener(this);
                    registeredObserver.removeOnScrollChangedListener(this);
                    registeredObserver.removeOnGlobalLayoutListener(this);
                }
                registeredObserver = null;
                bar.getOverlay().remove(fgDrawable);
                if (bar.getBackground() == bgDrawable) bar.setBackground(null);
            } catch (Throwable ignored) {
            }
            if (frameScheduled) {
                Choreographer.getInstance().removeFrameCallback(this);
                frameScheduled = false;
            }
            restoreAllMiniStyles();
            unhookWindowTouch();
        }

        // ------------------------------------------------------------------ lifecycle

        @Override
        public void onViewAttachedToWindow(View v) {
            if (attached) return;
            attached = true;
            try {
                hookWindowTouch();
                bar.setBackground(bgDrawable);
                registeredObserver = bar.getViewTreeObserver();
                registeredObserver.addOnPreDrawListener(this);
                if (PatchMenu.hasMotion()) {
                    backdropDirty = true;
                    registeredObserver.addOnScrollChangedListener(this);
                    registeredObserver.addOnGlobalLayoutListener(this);
                }
                syncTabState(true);
                locateAndStyleMiniPlayer();
                scheduleFrame();
            } catch (Throwable t) {
                logOnce(t);
            }
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            bar.removeCallbacks(resumeCapture);
            settleAt = 0;
            attached = false;
            try {
                if (registeredObserver != null && registeredObserver.isAlive()) {
                    registeredObserver.removeOnPreDrawListener(this);
                    registeredObserver.removeOnScrollChangedListener(this);
                    registeredObserver.removeOnGlobalLayoutListener(this);
                }
            } catch (Throwable ignored) {
            }
            registeredObserver = null;
            if (frameScheduled) {
                Choreographer.getInstance().removeFrameCallback(this);
                frameScheduled = false;
            }
            unhookWindowTouch();
            setLensOverflow(false);
            barValid = false;
        }

        @Override
        public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                   int oldLeft, int oldTop, int oldRight, int oldBottom) {
            try {
                if (bar.getBackground() != bgDrawable) bar.setBackground(bgDrawable);
                fgDrawable.setBounds(0, 0, right - left, bottom - top);
                syncTabState(false);
            } catch (Throwable t) {
                logOnce(t);
            }
        }

        // ------------------------------------------------------------------ window touch hook

        private Activity findActivity(Context ctx) {
            Context cur = ctx;
            int guard = 0;
            while (cur instanceof ContextWrapper && guard < 12) {
                if (cur instanceof Activity) return (Activity) cur;
                cur = ((ContextWrapper) cur).getBaseContext();
                guard++;
            }
            return null;
        }

        private void hookWindowTouch() {
            if (windowHooked) return;
            Activity act = findActivity(bar.getContext());
            if (act == null) return;
            final Window win = act.getWindow();
            if (win == null) return;
            final Window.Callback orig = win.getCallback();
            if (orig == null) return;
            try {
                ClassLoader loader = orig.getClass().getClassLoader();
                if (loader == null) loader = Window.Callback.class.getClassLoader();
                Window.Callback proxy = (Window.Callback) Proxy.newProxyInstance(
                        loader,
                        new Class<?>[]{Window.Callback.class},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object p, Method method, Object[] args) throws Throwable {
                                if (hookActive && args != null && args.length == 1
                                        && "dispatchTouchEvent".equals(method.getName())
                                        && args[0] instanceof MotionEvent) {
                                    try {
                                        if (interceptWindowTouch((MotionEvent) args[0])) {
                                            return Boolean.TRUE;
                                        }
                                    } catch (Throwable t) {
                                        // our logic must never break the app's own touch dispatch
                                        logOnce(t);
                                    }
                                }
                                try {
                                    return method.invoke(orig, args);
                                } catch (InvocationTargetException e) {
                                    throw e.getCause() != null ? e.getCause() : e;
                                }
                            }
                        }
                );
                win.setCallback(proxy);
                hookedWindow = win;
                origWindowCallback = orig;
                proxyWindowCallback = proxy;
                hookActive = true;
                windowHooked = true;
            } catch (Throwable ignored) {
            }
        }

        private void unhookWindowTouch() {
            hookActive = false;
            Window w = hookedWindow;
            try {
                if (w != null && proxyWindowCallback != null && w.getCallback() == proxyWindowCallback) {
                    w.setCallback(origWindowCallback);
                }
            } catch (Throwable ignored) {
            }
            hookedWindow = null;
            proxyWindowCallback = null;
            origWindowCallback = null;
            windowHooked = false;
            directBarCapture = false;
        }

        private boolean isTouchInsideView(View v, float rawX, float rawY) {
            if (v == null || !v.isAttachedToWindow() || !v.isShown() || v.getWidth() <= 0) return false;
            v.getLocationOnScreen(tmpLoc2);
            return rawX >= tmpLoc2[0] && rawX <= tmpLoc2[0] + v.getWidth()
                    && rawY >= tmpLoc2[1] && rawY <= tmpLoc2[1] + v.getHeight();
        }

        // The bar only takes touches that start on it. Everything else (capsule swipes, the full-screen
        // player, lists) goes straight to the app, untouched.
        private boolean interceptWindowTouch(MotionEvent ev) {
            if (!attached || !bar.isShown() || bar.getWidth() <= 0) return false;
            float rawX = ev.getRawX();
            float rawY = ev.getRawY();
            int action = ev.getActionMasked();
            bar.getLocationOnScreen(tmpLoc);
            float localX = rawX - tmpLoc[0];
            float localY = rawY - tmpLoc[1];
            updateGeometry();
            if (directBarCapture) {
                handleDirectBarTouch(action, localX, localY);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    directBarCapture = false;
                }
                return true;
            }
            if (action == MotionEvent.ACTION_DOWN && !isPlayerExpanded()
                    && outerRect.width() > 0f
                    && localX >= outerRect.left - dpf(6f) && localX <= outerRect.right + dpf(6f)
                    && localY >= outerRect.top - dpf(8f) && localY <= outerRect.bottom + dpf(8f)
                    && isTouchInsideView(bar, rawX, rawY)) {
                directBarCapture = true;
                handleDirectBarTouch(action, localX, localY);
                return true;
            }
            return false;
        }

        private void handleDirectBarTouch(int action, float x, float y) {
            syncTabState(false);
            int count = visibleTabs.size();
            if (count <= 0) return;
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    setLensOverflow(true);
                    trackingTouch = true;
                    isDragging = false;
                    downX = x;
                    downY = y;
                    lastTouchX = x;
                    touchStartIndex = currentIndex;
                    touchDownTargetIndex = indexAt(x);
                    springTarget = touchDownTargetIndex;
                    pressTarget = 1f;
                    scaleXTarget = 78f / 56f;
                    scaleYTarget = 78f / 56f;
                    scheduleFrame();
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (!trackingTouch) return;
                    float dx = x - downX;
                    float dy = y - downY;
                    if (!isDragging && (dx * dx + dy * dy) > touchSlopSq) {
                        isDragging = true;
                    }
                    if (isDragging) {
                        float stepDx = x - lastTouchX;
                        float tabW = avgTabWidth();
                        boolean isLtr = bar.getLayoutDirection() == View.LAYOUT_DIRECTION_LTR;
                        float deltaIdx = (stepDx / tabW) * (isLtr ? 1f : -1f);
                        springTarget = Math.max(0f, Math.min(count - 1f, springTarget + deltaIdx));
                        dragVelocity = deltaIdx * 12f;
                        scheduleFrame();
                    }
                    lastTouchX = x;
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!trackingTouch) return;
                    trackingTouch = false;
                    int target = action == MotionEvent.ACTION_CANCEL
                            ? touchStartIndex
                            : Math.max(0, Math.min(count - 1, Math.round(springTarget)));
                    pressTarget = 0f;
                    scaleXTarget = 1f;
                    scaleYTarget = 1f;
                    dragVelocity = 0f;
                    if (action == MotionEvent.ACTION_UP) {
                        int clickIdx = isDragging ? target : touchDownTargetIndex;
                        currentIndex = clickIdx;
                        springTarget = clickIdx;
                        dispatchTabClick(clickIdx);
                    } else {
                        springTarget = touchStartIndex;
                    }
                    isDragging = false;
                    scheduleFrame();
                    break;
                default:
                    break;
            }
        }

        // ------------------------------------------------------------------ tabs

        private ViewGroup getMenuView() {
            if (bar.getChildCount() > 0 && bar.getChildAt(0) instanceof ViewGroup) {
                return (ViewGroup) bar.getChildAt(0);
            }
            return null;
        }

        private int getTabItemId(View child) {
            if (child == null) return View.NO_ID;
            try {
                Method getItemData = child.getClass().getMethod("getItemData");
                Object itemData = getItemData.invoke(child);
                if (itemData != null) {
                    Method getItemId = itemData.getClass().getMethod("getItemId");
                    Object idObj = getItemId.invoke(itemData);
                    if (idObj instanceof Integer && (Integer) idObj != 0) return (Integer) idObj;
                }
            } catch (Throwable ignored) {
            }
            return child.getId();
        }

        private boolean isTabViewSelected(View child) {
            if (child == null) return false;
            if (child.isSelected() || child.isActivated()) return true;
            try {
                Method getItemData = child.getClass().getMethod("getItemData");
                Object itemData = getItemData.invoke(child);
                if (itemData != null) {
                    Method isChecked = itemData.getClass().getMethod("isChecked");
                    Object checked = isChecked.invoke(itemData);
                    if (checked instanceof Boolean && (Boolean) checked) return true;
                }
            } catch (Throwable ignored) {
            }
            return false;
        }

        private void dispatchTabClick(int visibleIndex) {
            if (visibleIndex < 0 || visibleIndex >= visibleTabs.size()) return;
            final View tabView = visibleTabs.get(visibleIndex);
            if (PatchMenu.hasMotion() && !isTabViewSelected(tabView)) deferCapture(320);
            boolean beforeSelected = isTabViewSelected(tabView);
            boolean handled = false;
            try {
                handled = tabView.performClick();
            } catch (Throwable ignored) {
            }
            // The tab already reacted to the click (the "+" tab opens its menu this way): do not push
            // the selection through a second time, that opened the menu twice.
            if (!handled && tabView != plusTabView && !beforeSelected && !isTabViewSelected(tabView)) {
                int itemId = getTabItemId(tabView);
                if (itemId != View.NO_ID && itemId != 0) {
                    try {
                        Method setSelected = bar.getClass().getMethod("setSelectedItemId", int.class);
                        setSelected.invoke(bar, itemId);
                    } catch (Throwable ignored) {
                    }
                }
            }
        }

        private int indexAt(float x) {
            int count = tabRects.size();
            if (count <= 0) return 0;
            int bestIdx = 0;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < count; i++) {
                RectF r = tabRects.get(i);
                if (x >= r.left && x <= r.right) return i;
                float dist = Math.abs(x - r.centerX());
                if (dist < bestDist) {
                    bestDist = dist;
                    bestIdx = i;
                }
            }
            return bestIdx;
        }

        private float avgTabWidth() {
            if (tabRects.isEmpty()) return Math.max(1f, bar.getWidth() / 5f);
            float sum = 0f;
            for (RectF r : tabRects) sum += r.width();
            return Math.max(1f, sum / tabRects.size());
        }

        private RectF obtainRect(int index) {
            while (rectPool.size() <= index) rectPool.add(new RectF());
            return rectPool.get(index);
        }

        // ---- plus ("create / upload") tab

        private static boolean isPlusToken(String s) {
            return s.contains("upload") || s.contains("create") || s.contains("plus")
                    || s.contains("record") || s.contains("compose")
                    || s.contains("tạo") || s.contains("tao moi")
                    || s.contains("создат") || s.contains("создай") || s.contains("загруз")
                    || s.contains("добавить");
        }

        private boolean containsPlusText(View v) {
            if (v instanceof TextView) {
                CharSequence t = ((TextView) v).getText();
                if (t != null && isPlusToken(t.toString().toLowerCase(Locale.ROOT))) return true;
            } else if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    if (containsPlusText(vg.getChildAt(i))) return true;
                }
            }
            return false;
        }

        private boolean isPlusTabView(View child) {
            if (child == null) return false;
            int itemId = getTabItemId(child);
            if (itemId != View.NO_ID && itemId != 0) {
                try {
                    String entry = child.getResources().getResourceEntryName(itemId).toLowerCase(Locale.ROOT);
                    if (isPlusToken(entry)) return true;
                } catch (Throwable ignored) {
                }
            }
            CharSequence cd = child.getContentDescription();
            if (cd != null && isPlusToken(cd.toString().toLowerCase(Locale.ROOT))) return true;
            return containsPlusText(child);
        }

        private void clearBackground(View v) {
            Drawable bg = v.getBackground();
            if (bg == null) return;
            if (bg instanceof ColorDrawable && ((ColorDrawable) bg).getColor() == Color.TRANSPARENT) return;
            v.setBackgroundColor(Color.TRANSPARENT);
        }

        private void clearCardLook(View v) {
            // CardView ignores setBackground*(), its fill is a separate property
            if (!v.getClass().getName().contains("CardView")) return;
            try {
                v.getClass().getMethod("setCardBackgroundColor", int.class).invoke(v, Color.TRANSPARENT);
                v.getClass().getMethod("setCardElevation", float.class).invoke(v, 0f);
            } catch (Throwable ignored) {
            }
        }

        private void clearBackgroundsDeep(View v) {
            clearBackground(v);
            clearCardLook(v);
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    clearBackgroundsDeep(vg.getChildAt(i));
                }
            }
        }

        private void hideLabelsDeep(View v) {
            if (v instanceof TextView) {
                if (v.getVisibility() != View.GONE) v.setVisibility(View.GONE);
            } else if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    hideLabelsDeep(vg.getChildAt(i));
                }
            }
        }

        private ImageView findIcon(View v) {
            if (v instanceof ImageView) return (ImageView) v;
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    ImageView r = findIcon(vg.getChildAt(i));
                    if (r != null) return r;
                }
            }
            return null;
        }

        private void stylePlusTab(View tab) {
            clearBackgroundsDeep(tab);
            hideLabelsDeep(tab);
            ImageView icon = findIcon(tab);
            if (icon != null) {
                boolean dark = isDarkTheme();
                Drawable cur = icon.getDrawable();
                if (!(cur instanceof PlusIconDrawable) || ((PlusIconDrawable) cur).dark != dark) {
                    icon.setImageDrawable(new PlusIconDrawable(density, dark));
                }
            }
        }

        // Every setter is guarded: calling setSingleLine()/setBackgroundColor()/setTextSize()
        // unconditionally makes each pre-draw request a new layout (endless layout loop).
        private void normalizeTabLabelSize(View v) {
            if (v instanceof TextView) {
                TextView tv = (TextView) v;
                float wantPx = TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_SP, 9.5f, tv.getResources().getDisplayMetrics());
                if (Math.abs(tv.getTextSize() - wantPx) > 0.01f) {
                    tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
                }
                if (tv.getMaxLines() != 1
                        || !(tv.getTransformationMethod() instanceof SingleLineTransformationMethod)) {
                    tv.setSingleLine(true);
                }
            } else if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    normalizeTabLabelSize(vg.getChildAt(i));
                }
            }
        }

        // Keeps the tabs inside the floating capsule: same height, narrower by the side margins.
        private void ensureMenuBounds(ViewGroup menu) {
            int barW = bar.getWidth();
            if (barW <= 0) return;
            if (menu.getPaddingLeft() != 0 || menu.getPaddingRight() != 0) {
                menu.setPadding(0, menu.getPaddingTop(), 0, menu.getPaddingBottom());
            }
            int margin = dp(CAPSULE_MARGIN_DP);
            int targetW = Math.max(dp(120f), barW - 2 * margin);
            int targetH = dp(MENU_HEIGHT_DP);
            ViewGroup.LayoutParams raw = menu.getLayoutParams();
            if (raw instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) raw;
                int gravity = Gravity.LEFT | Gravity.CENTER_VERTICAL;
                if (lp.width != targetW || lp.height != targetH || lp.leftMargin != margin
                        || lp.rightMargin != 0 || lp.gravity != gravity) {
                    lp.width = targetW;
                    lp.height = targetH;
                    lp.leftMargin = margin;
                    lp.rightMargin = 0;
                    lp.gravity = gravity;
                    menu.setLayoutParams(lp);
                }
            } else if (raw instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
                if (lp.width != targetW || lp.height != targetH || lp.leftMargin != margin
                        || lp.rightMargin != margin) {
                    lp.width = targetW;
                    lp.height = targetH;
                    lp.leftMargin = margin;
                    lp.rightMargin = margin;
                    menu.setLayoutParams(lp);
                }
            }
        }

        private void syncTabState(boolean snap) {
            ViewGroup menu = getMenuView();
            if (menu == null) return;
            clearBackground(menu);
            ensureMenuBounds(menu);

            int rawCount = menu.getChildCount();
            if (rawCount <= 0) return;

            visibleTabs.clear();
            tabRects.clear();

            long nowMs = SystemClock.uptimeMillis();
            boolean scanPlus = snap || nowMs - lastPlusScanMs > 500L;
            if (scanPlus) {
                lastPlusScanMs = nowMs;
                plusTabView = null;
            }

            int selected = -1;
            float menuLeft = menu.getLeft();
            float menuTop = menu.getTop();
            float minTop = Float.MAX_VALUE;
            float maxBottom = -Float.MAX_VALUE;

            for (int i = 0; i < rawCount; i++) {
                View child = menu.getChildAt(i);
                clearBackground(child);
                boolean isPlus = scanPlus ? isPlusTabView(child) : child == plusTabView;
                if (isPlus) {
                    plusTabView = child;
                    stylePlusTab(child);
                } else {
                    normalizeTabLabelSize(child);
                }
                if (child.getVisibility() == View.VISIBLE && child.getWidth() > 0 && child.getHeight() > 0) {
                    int visIdx = visibleTabs.size();
                    visibleTabs.add(child);
                    RectF r = obtainRect(visIdx);
                    r.set(
                            menuLeft + child.getLeft(),
                            menuTop + child.getTop(),
                            menuLeft + child.getRight(),
                            menuTop + child.getBottom()
                    );
                    tabRects.add(r);
                    if (r.top < minTop) minTop = r.top;
                    if (r.bottom > maxBottom) maxBottom = r.bottom;
                    if (isTabViewSelected(child)) selected = visIdx;
                }
            }

            int count = visibleTabs.size();
            if (count <= 0) return;
            tabsTop = minTop;
            tabsBottom = maxBottom;
            float centerSum = 0f;
            for (int i = 0; i < tabRects.size(); i++) centerSum += tabRects.get(i).centerY();
            tabsCenterY = centerSum / tabRects.size();
            if (Math.abs((maxBottom - minTop) - lastLoggedTabsH) > dpf(2f)) {
                lastLoggedTabsH = maxBottom - minTop;
                StringBuilder sb = new StringBuilder("tabs geometry: bar=")
                        .append(bar.getWidth()).append('x').append(bar.getHeight())
                        .append(" menu=").append(menu.getLeft()).append(',').append(menu.getTop())
                        .append(',').append(menu.getRight()).append(',').append(menu.getBottom())
                        .append(" tabsH=").append(Math.round(lastLoggedTabsH / density)).append("dp [");
                for (int i = 0; i < tabRects.size(); i++) {
                    sb.append(Math.round(tabRects.get(i).top)).append('-')
                            .append(Math.round(tabRects.get(i).bottom)).append(' ');
                }
                Log.i(TAG, sb.append(']').toString());
            }

            if (currentIndex >= count) currentIndex = count - 1;
            if (selected >= 0 && !trackingTouch && (selected != currentIndex || snap)) {
                currentIndex = Math.max(0, Math.min(count - 1, selected));
                springTarget = currentIndex;
                if (snap) {
                    springValue = springTarget;
                    springVel = 0f;
                } else {
                    triggerTapPulse();
                }
                scheduleFrame();
            }
        }

        private void triggerTapPulse() {
            pressTarget = 1f;
            scaleXTarget = 78f / 56f;
            scaleYTarget = 78f / 56f;
            bar.postDelayed(() -> {
                if (!trackingTouch) {
                    pressTarget = 0f;
                    scaleXTarget = 1f;
                    scaleYTarget = 1f;
                    scheduleFrame();
                }
            }, 140L);
        }

        // ------------------------------------------------------------------ animation

        private void scheduleFrame() {
            if (!frameScheduled && attached) {
                frameScheduled = true;
                lastFrameNs = SystemClock.elapsedRealtimeNanos();
                Choreographer.getInstance().postFrameCallback(this);
            }
        }

        @Override
        public void doFrame(long frameTimeNanos) {
            frameScheduled = false;
            if (!attached) return;
            try {
                stepAnimations(frameTimeNanos);
            } catch (Throwable t) {
                logOnce(t);
            }
        }

        private void stepAnimations(long frameTimeNanos) {
            float dt = (frameTimeNanos - lastFrameNs) / 1_000_000_000f;
            lastFrameNs = frameTimeNanos;
            if (dt <= 0f || dt > 0.05f) dt = 0.016f;

            boolean moving = false;

            spring(springValue, springVel, springTarget, 650f, 1.0f, dt);
            springValue = spX;
            springVel = spV;
            if (Math.abs(springValue - springTarget) > 0.001f || Math.abs(springVel) > 0.005f) moving = true;

            spring(pressProgress, pressVel, pressTarget, 850f, 1.0f, dt);
            pressProgress = Math.max(0f, Math.min(1f, spX));
            pressVel = spV;
            if (Math.abs(pressProgress - pressTarget) > 0.002f || Math.abs(pressVel) > 0.005f) moving = true;

            spring(scaleX, scaleXVel, scaleXTarget, 250f, 0.6f, dt);
            scaleX = spX;
            scaleXVel = spV;
            if (Math.abs(scaleX - scaleXTarget) > 0.002f || Math.abs(scaleXVel) > 0.005f) moving = true;

            spring(scaleY, scaleYVel, scaleYTarget, 250f, 0.7f, dt);
            scaleY = spX;
            scaleYVel = spV;
            if (Math.abs(scaleY - scaleYTarget) > 0.002f || Math.abs(scaleYVel) > 0.005f) moving = true;

            setLensOverflow(trackingTouch || pressTarget > 0f || pressProgress > 0.005f);
            bar.invalidate();
            if (moving || trackingTouch) {
                scheduleFrame();
            }
        }

        // Writes the result into spX / spV instead of allocating arrays per frame.
        private void spring(float x, float v, float target, float stiffness, float dampingRatio, float dt) {
            float c = 2f * dampingRatio * (float) Math.sqrt(stiffness);
            float a = -stiffness * (x - target) - c * v;
            spV = v + a * dt;
            spX = x + spV * dt;
        }

        // ------------------------------------------------------------------ mini-player capsule

        // True while some capsule page is on screen and the full-screen player is not open. Looks at every
        // styled page, not only the one the pill reference points to: that one can be the off-screen
        // neighbour, which made every other track skip its backdrop update.
        private boolean isMiniPlayerCollapsedAndVisible() {
            if (isPlayerExpanded()) return false;
            for (View v : miniDrawables.keySet()) {
                if (v != null && v.isAttachedToWindow() && v.isShown() && v.getWidth() > 0) return true;
            }
            return miniPlayerPill != null && miniPlayerPill.isShown() && miniPlayerPill.getWidth() > 0;
        }

        private boolean isPlayerExpanded() {
            if (miniPlayerSheet == null || !miniPlayerSheet.isShown()) return false;
            View root = bar.getRootView();
            int rootH = root != null ? root.getHeight() : 0;
            return rootH > 0 && miniPlayerSheet.getTop() < rootH / 2;
        }

        private void applyMiniStyle(View page) {
            if (page == null) return;
            MiniPlayerGlassDrawable d = miniDrawables.get(page);
            if (d == null) {
                d = new MiniPlayerGlassDrawable();
                miniDrawables.put(page, d);
            }
            Drawable current = page.getBackground();
            if (current != d) {
                if (!bgReplacedLogged && miniOriginalBg.containsKey(page)) {
                    bgReplacedLogged = true;
                    Log.i(TAG, "capsule page background was replaced by the app: "
                            + page.getClass().getName() + " -> "
                            + (current != null ? current.getClass().getName() : "null"));
                }
                miniOriginalBg.put(page, current);
                page.setBackground(d);
            }
            page.setWillNotDraw(false);
        }

        private void restoreMiniStyle(View page) {
            if (page == null) return;
            MiniPlayerGlassDrawable d = miniDrawables.get(page);
            if (d != null && page.getBackground() == d) {
                Drawable original = miniOriginalBg.remove(page);
                page.setBackground(original);
            }
        }

        private void restoreAllMiniStyles() {
            ArrayList<View> views = new ArrayList<>(miniDrawables.keySet());
            for (View v : views) restoreMiniStyle(v);
        }

        private boolean isPageLike(View c, View ref) {
            return c.getClass() == ref.getClass() && c.getWidth() > 0
                    && Math.abs(c.getHeight() - ref.getHeight()) <= dp(8f)
                    && Math.abs(c.getWidth() - ref.getWidth()) <= dp(24f);
        }

        // the capsule (same class / size as the reference) inside one pager page
        private View findCapsule(View container, View pill, int depth) {
            if (isPageLike(container, pill)) return container;
            if (depth <= 0 || !(container instanceof ViewGroup)) return null;
            ViewGroup vg = (ViewGroup) container;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View r = findCapsule(vg.getChildAt(i), pill, depth - 1);
                if (r != null) return r;
            }
            return null;
        }

        // Walks up from the capsule until it finds the level whose parent holds several look-alike
        // children: that parent is the pager, the child is one page. Works whether the capsule is the
        // page itself or sits inside a page container.
        private void discoverPager(View pill) {
            miniPager = null;
            miniPageRoot = null;
            View cur = pill;
            for (int level = 0; level < 6; level++) {
                ViewParent pp = cur.getParent();
                if (!(pp instanceof ViewGroup)) return;
                ViewGroup par = (ViewGroup) pp;
                if (par.getHeight() > dp(200f)) return;
                for (int i = 0; i < par.getChildCount(); i++) {
                    View c = par.getChildAt(i);
                    if (c != cur && isPageLike(c, cur)) {
                        miniPager = par;
                        miniPageRoot = cur;
                        return;
                    }
                }
                cur = par;
            }
        }

        private boolean sameRow(View a, View b) {
            int[] la = new int[2];
            int[] lb = new int[2];
            a.getLocationInWindow(la);
            b.getLocationInWindow(lb);
            return Math.abs(la[1] - lb[1]) <= dp(10f);
        }

        // Fallback when no pager level is found: look for look-alike capsules in the same row.
        private void scanForPages(View v, View pill, int[] budget) {
            if (budget[0]-- <= 0 || v.getVisibility() == View.GONE) return;
            if (v != pill && isPageLike(v, pill) && sameRow(v, pill)) {
                applyMiniStyle(v);
                return;
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    scanForPages(vg.getChildAt(i), pill, budget);
                }
            }
        }

        /**
         * The capsule is a pager: the current, previous and next capsule are separate views, and the
         * views are re-bound when the track changes. Every one of them gets its own glass, so whichever
         * capsule is on screen (swiping or auto-switching) has it.
         */
        private void styleMiniPages() {
            View pill = miniPlayerPill;
            if (pill == null) return;
            // Pages that already have glass are re-styled every frame whatever their size is: while the
            // capsule morphs into the full-screen player its size changes and the app may swap its
            // background, and a look-alike test would skip exactly that page (it stayed dark).
            for (View known : miniDrawables.keySet()) {
                if (known != null && known != pill && known.isAttachedToWindow()) applyMiniStyle(known);
            }
            boolean valid = miniPager != null && miniPageRoot != null && miniPager.isAttachedToWindow()
                    && miniPageRoot.getParent() == miniPager;
            if (!valid) discoverPager(pill);

            if (miniPager != null && miniPageRoot != null) {
                ViewGroup pager = miniPager;
                for (int i = 0; i < pager.getChildCount(); i++) {
                    View c = pager.getChildAt(i);
                    if (c != miniPageRoot && !isPageLike(c, miniPageRoot)) continue;
                    View cap = findCapsule(c, pill, 4);
                    if (cap != null) applyMiniStyle(cap);
                }
            } else {
                long now = SystemClock.uptimeMillis();
                if (now - lastPageScanMs > 300L) {
                    lastPageScanMs = now;
                    View scope = miniPlayerSheet;
                    if (scope == null && pill.getParent() instanceof View) scope = (View) pill.getParent();
                    if (scope != null) scanForPages(scope, pill, new int[]{500});
                }
            }
            applyMiniStyle(pill);
        }

        // The pill view was recycled / removed: continue with the styled capsule closest to the centre.
        private View pickPageFromPager() {
            View root = bar.getRootView();
            float center = root != null ? root.getWidth() * 0.5f : 0f;
            View best = null;
            float bestDist = Float.MAX_VALUE;
            for (View v : miniDrawables.keySet()) {
                if (v == null || !v.isAttachedToWindow() || !v.isShown() || v.getWidth() <= 0) continue;
                v.getLocationInWindow(tmpLoc2);
                float d = Math.abs(tmpLoc2[0] + v.getWidth() * 0.5f - center);
                if (d < bestDist) {
                    bestDist = d;
                    best = v;
                }
            }
            return best;
        }

        private void locateAndStyleMiniPlayer() {
            if (miniPlayerPill == null || !miniPlayerPill.isAttachedToWindow()) {
                View alt = pickPageFromPager();
                if (alt != null) miniPlayerPill = alt;
            }
            if (miniPlayerPill != null && miniPlayerPill.isAttachedToWindow()) {
                styleMiniPages();
                return;
            }
            long now = SystemClock.uptimeMillis();
            if (now - lastMiniSearchMs < 400L) return;
            lastMiniSearchMs = now;
            View root = bar.getRootView();
            if (root == null) return;
            View content = root.findViewById(android.R.id.content);
            if (content == null) content = root;
            View anchor = findMiniPlayerAnchor(content);
            if (anchor == null) return;
            View pill = null;
            ViewParent p = anchor.getParent();
            while (p instanceof View) {
                View pv = (View) p;
                int h = pv.getHeight();
                if (h >= dp(40f) && h <= dp(96f) && pv.getWidth() > dp(200f)) {
                    pill = pv;
                    if (pv.getBackground() != null) break;
                }
                if (h > dp(120f)) break;
                p = pv.getParent();
            }
            if (pill == null || pill == bar) return;
            View sheet = pill;
            ViewParent barParent = bar.getParent();
            ViewParent sp = pill.getParent();
            int depth = 0;
            while (sp instanceof View && depth < 12) {
                View sv = (View) sp;
                if (sv.getParent() == barParent) {
                    sheet = sv;
                    break;
                }
                if (sv.getClass().getName().contains("CoordinatorLayout")) break;
                sheet = sv;
                sp = sv.getParent();
                depth++;
            }
            miniPlayerPill = pill;
            miniPlayerSheet = sheet;
            styleMiniPages();
        }

        private View findMiniPlayerAnchor(View v) {
            if (v == null || v == bar) return null;
            String cls = v.getClass().getName();
            if (cls.endsWith("PlayPauseButton") && v.isShown()) {
                v.getLocationOnScreen(tmpLoc);
                View root = bar.getRootView();
                int rootH = root != null ? root.getHeight() : 0;
                if (rootH > 0 && tmpLoc[1] > rootH * 0.65f) return v;
            }
            int id = v.getId();
            if (id != View.NO_ID) {
                try {
                    String name = v.getResources().getResourceEntryName(id);
                    if ("footer_follow_button".equals(name) || "footer_like_button".equals(name)) return v;
                } catch (Throwable ignored) {
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View res = findMiniPlayerAnchor(vg.getChildAt(i));
                    if (res != null) return res;
                }
            }
            return null;
        }

        // ------------------------------------------------------------------ backdrop capture

        private static final MiniPlayerVisualizer visualizer = new MiniPlayerVisualizer();
        private long settleAt, nextCapture, refreshAt;
        private boolean backdropDirty = true;
        @Override public void onScrollChanged() { backdropDirty = true; }
        @Override public void onGlobalLayout() { backdropDirty = true; }
        private int sheetY = Integer.MIN_VALUE, barY = Integer.MIN_VALUE;
        private final Runnable resumeCapture = this::resumeAfterMotion;

        private void deferCapture(long millis) {
            boolean scheduled = settleAt != 0;
            settleAt = Math.max(settleAt, SystemClock.uptimeMillis()+millis);
            if (!scheduled) bar.postDelayed(resumeCapture, millis);
        }
        private void resumeAfterMotion() {
            long remaining = settleAt - SystemClock.uptimeMillis();
            if (remaining > 0 && attached) {
                bar.postDelayed(resumeCapture,remaining);
                return;
            }
            backdropDirty = true;
            settleAt = nextCapture = 0;
            if (attached) {
                bar.invalidate();
                wakeMiniVisualizer();
            }
        }

        @Override
        public boolean onPreDraw() {
            if (capturing || !attached) return true;
            try {
                if (PatchMenu.hasMotion()) {
                    // Reuse the last rendered backdrop while the host moves the sheet.
                    int y = miniPlayerSheet != null ? Math.round(miniPlayerSheet.getY()) : Integer.MIN_VALUE;
                    int nav = Math.round(bar.getY());
                    if ((sheetY != Integer.MIN_VALUE && y != sheetY) ||
                            (barY != Integer.MIN_VALUE && nav != barY)) deferCapture(96);
                    sheetY = y;
                    barY = nav;
                    if (settleAt == 0 && (PatchMenu.hidingPlayer() || PatchMenu.playerMoving())) deferCapture(96);
                    if (settleAt != 0 || isPlayerExpanded()) return true;
                    // Capturing the backdrop also draws the Feed and player into a RenderNode.
                    // Do not repeat this work at the visualizer or display refresh rate.
                    long now = SystemClock.uptimeMillis();
                    // A visualizer frame alone does not change the scene behind the glass.
                    // Periodically refresh Compose-only changes without a layout event.
                    if (now < nextCapture || (!backdropDirty && now < refreshAt)) return true;
                    backdropDirty = false;
                    nextCapture = now + 64;
                    refreshAt = now + 400;
                }
                syncTabState(false);
                locateAndStyleMiniPlayer();

                if (Build.VERSION.SDK_INT < 29) return true;
                buildAncestorSet();
                if (bar.getWidth() > 0 && bar.getHeight() > 0 && bar.isShown()) {
                    captureBarBackdrop();
                }
                if (isMiniPlayerCollapsedAndVisible()) {
                    captureMiniPages();
                }
            } catch (Throwable t) {
                capturing = false;
                logOnce(t);
            }
            return true;
        }

        // A glass node references its backdrop node by pointer, so the backdrop only has to exist (even
        // empty) when the glass is recorded. If a capsule page is first drawn off screen, its backdrop has
        // not been captured yet; without this the page would be recorded WITHOUT glass and, since sliding
        // does not re-record it, stay see-through until it is scrolled away and back.
        private void ensureRecorded(RenderNode node, int w, int h) {
            if (node.hasDisplayList()) return;
            node.setPosition(0, 0, w, h);
            node.beginRecording(w, h);
            node.endRecording();
        }

        private void buildAncestorSet() {
            ancestorSet.clear();
            collectAncestors(bar);
            collectAncestors(miniPlayerSheet);
            collectAncestors(miniPlayerPill);
            for (View v : miniDrawables.keySet()) collectAncestors(v);
        }

        private void collectAncestors(View target) {
            if (target == null) return;
            ViewParent p = target.getParent();
            while (p instanceof View) {
                ancestorSet.add((View) p);
                p = p.getParent();
            }
        }

        private boolean isScrim(View v, int rootW, int rootH) {
            if (v instanceof ViewGroup) return false;
            if (v.getWidth() < rootW * 0.9f || v.getHeight() < rootH * 0.9f) return false;
            Drawable bg = v.getBackground();
            if (!(bg instanceof ColorDrawable)) return false;
            int c = ((ColorDrawable) bg).getColor();
            int a = Color.alpha(c);
            if (a <= 0 || a >= 255) return false;
            return Math.max(Color.red(c), Math.max(Color.green(c), Color.blue(c))) < 80;
        }

        /**
         * Draws {@code view} into the backdrop without the glass targets. (rl, rt, rr, rb) is the
         * recorded area in {@code view}'s own coordinates, children that cannot reach it are skipped.
         * Each child is drawn in its own try/catch so one misbehaving view cannot blank the rest, and
         * child alpha / scale / rotation are honoured so the backdrop matches what is on screen.
         */
        private void drawViewExcludingTargets(Canvas c, View view, float rl, float rt, float rr, float rb,
                                              int rootW, int rootH) {
            if (!ancestorSet.contains(view)) {
                view.draw(c);
                return;
            }
            if (!(view instanceof ViewGroup)) return;
            ViewGroup vg = (ViewGroup) view;
            Drawable bg = vg.getBackground();
            if (bg != null) bg.draw(c);
            float margin = dpf(48f);
            for (int i = 0; i < vg.getChildCount(); i++) {
                View child = vg.getChildAt(i);
                if (child == bar || child == miniPlayerSheet || child == miniPlayerPill
                        || child.getVisibility() != View.VISIBLE || miniDrawables.containsKey(child)) continue;
                float alpha = child.getAlpha();
                if (alpha <= 0f) continue;
                if (isScrim(child, rootW, rootH)) continue;
                float ox = child.getLeft() + child.getTranslationX() - vg.getScrollX();
                float oy = child.getTop() + child.getTranslationY() - vg.getScrollY();
                float cl = rl - ox;
                float ct = rt - oy;
                float cr = rr - ox;
                float cb = rb - oy;
                if (cr < -margin || cl > child.getWidth() + margin
                        || cb < -margin || ct > child.getHeight() + margin) continue;
                int save = c.save();
                try {
                    c.translate(ox, oy);
                    float sx = child.getScaleX();
                    float sy = child.getScaleY();
                    float rot = child.getRotation();
                    if (sx != 1f || sy != 1f || rot != 0f) {
                        float px = child.getPivotX();
                        float py = child.getPivotY();
                        c.translate(px, py);
                        if (rot != 0f) c.rotate(rot);
                        c.scale(sx, sy);
                        c.translate(-px, -py);
                    }
                    if (alpha < 0.999f) {
                        c.saveLayerAlpha(-margin, -margin, child.getWidth() + margin, child.getHeight() + margin,
                                Math.round(alpha * 255f));
                    }
                    drawViewExcludingTargets(c, child, cl, ct, cr, cb, rootW, rootH);
                } catch (Throwable t) {
                    if (!failureLogged) {
                        failureLogged = true;
                        Log.e(TAG, "backdrop: failed to draw " + child.getClass().getName(), t);
                    }
                } finally {
                    c.restoreToCount(save);
                }
            }
        }

        // Saturation + blur part of the glass effect. It only depends on the blur size, so it is built
        // once instead of three native effect objects per frame.
        private RenderEffect getBaseEffect() {
            float blurPx = BLUR_DP > 0.2f ? dpf(BLUR_DP) : 0f;
            if (baseEffect == null || baseEffectBlurPx != blurPx) {
                ColorMatrix cm = new ColorMatrix();
                cm.setSaturation(1.5f);
                RenderEffect chain = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(cm));
                if (blurPx > 0f) {
                    chain = RenderEffect.createChainEffect(
                            RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP), chain);
                }
                baseEffect = chain;
                baseEffectBlurPx = blurPx;
            }
            return baseEffect;
        }

        private void captureBarBackdrop() {
            View root = bar.getRootView();
            if (root == null) return;
            int rootW = root.getWidth();
            int rootH = root.getHeight();
            bar.getLocationInWindow(tmpLoc);
            // bar slid completely off screen (e.g. full-screen player): nothing to refract
            if (rootH > 0 && tmpLoc[1] >= rootH) return;
            if (backdropNode == null) backdropNode = new RenderNode("sc_liquid_backdrop");
            // the backdrop starts lensPad() above the bar, so the grown lens has real content to refract
            int pad = lensPad();
            captureBackdrop(backdropNode, tmpLoc[0], tmpLoc[1] - pad, bar.getWidth(), bar.getHeight() + pad,
                    root, rootW, rootH);
        }

        /**
         * Every capsule page gets its own backdrop, recorded at the page's current position on screen.
         * The glass node of a page only references that backdrop, so while the page slides (a move that
         * does not re-record the page itself) the glass keeps showing live content behind it.
         */
        private void captureMiniPages() {
            View pill = miniPlayerPill;
            if (pill == null) return;
            View root = pill.getRootView();
            if (root == null) return;
            int rootW = root.getWidth();
            int rootH = root.getHeight();
            if (rootW <= 0 || rootH <= 0) return;
            for (View page : miniDrawables.keySet()) {
                MiniPlayerGlassDrawable d = miniDrawables.get(page);
                if (d == null || page == null || !page.isAttachedToWindow() || !page.isShown()) continue;
                int w = page.getWidth();
                int h = page.getHeight();
                if (w <= 0 || h <= 0) continue;
                page.getLocationInWindow(tmpLoc);
                if (tmpLoc[0] + w <= 0 || tmpLoc[0] >= rootW || tmpLoc[1] >= rootH) continue;
                if (d.backdropNode == null) d.backdropNode = new RenderNode("sc_mini_backdrop");
                captureBackdrop(d.backdropNode, tmpLoc[0], tmpLoc[1], w, h, root, rootW, rootH);
            }
        }

                private void drawBackdropBase(Canvas c, View content, int winLeft, int winTop, int rootW, int rootH) {
            baseChain.clear();
            ViewParent p = content.getParent();
            while (p instanceof View) {
                baseChain.add((View) p);
                p = p.getParent();
            }
            boolean any = false;
            for (int i = baseChain.size() - 1; i >= 0; i--) {
                View a = baseChain.get(i);
                Drawable d = a.getBackground();
                if (d == null || d.getBounds().isEmpty()) continue;
                a.getLocationInWindow(tmpLoc3);
                int save = c.save();
                c.translate(tmpLoc3[0] - winLeft, tmpLoc3[1] - winTop);
                d.draw(c);
                c.restoreToCount(save);
                any = true;
            }
            if (!any) {
                if (themeWindowBg == null) {
                    try {
                        TypedValue tv = new TypedValue();
                        Context ctx = content.getContext();
                        if (ctx.getTheme().resolveAttribute(android.R.attr.windowBackground, tv, true)) {
                            if (tv.type >= TypedValue.TYPE_FIRST_COLOR_INT
                                    && tv.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                                themeWindowBg = new ColorDrawable(tv.data);
                            } else if (tv.resourceId != 0) {
                                themeWindowBg = ctx.getDrawable(tv.resourceId);
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (themeWindowBg != null) {
                    themeWindowBg.setBounds(0, 0, rootW, rootH);
                    int save = c.save();
                    c.translate(-winLeft, -winTop);
                    themeWindowBg.draw(c);
                    c.restoreToCount(save);
                    any = true;
                }
            }
            if (!baseLogged) {
                baseLogged = true;
                Log.i(TAG, "backdrop base drawn: " + any + ", parents with background: " + baseChain.size());
            }
                }

        private void captureBackdrop(RenderNode node, int winLeft, int winTop, int w, int h,
                                     View root, int rootW, int rootH) {
            if (w <= 0 || h <= 0) return;
            View content = root.findViewById(android.R.id.content);
            if (content == null) content = root;
            content.getLocationInWindow(tmpLoc2);
            float dx = tmpLoc2[0] - winLeft;
            float dy = tmpLoc2[1] - winTop;

            node.setPosition(0, 0, w, h);

            // Recorded area in content coordinates (inverse of the translate below).
            float rl = -dx;
            float rt = -dy;
            float rr = rl + w;
            float rb = rt + h;

            capturing = true;
            Canvas c = node.beginRecording(w, h);
              try {
                drawBackdropBase(c, content, winLeft, winTop, rootW, rootH);
                c.translate(dx, dy);
                drawViewExcludingTargets(c, content, rl, rt, rr, rb, rootW, rootH);
            } catch (Throwable t) {
                logOnce(t);
            } finally {
                node.endRecording();
                capturing = false;
            }
        }

        // ------------------------------------------------------------------ geometry / helpers

        // The floating capsule: as wide as the (narrowed) tab row. Its height is measured once for a given
        // bar size and then kept, so nothing that happens to the stock tab views later (a tab changing
        // its own height when it becomes selected) can resize it. Only its vertical centre follows the
        // average centre of the tabs.
        private void updateGeometry() {
            float barW = bar.getWidth();
            float barH = bar.getHeight();
            if (barW <= 0f || barH <= 0f) return;
            ViewGroup menu = getMenuView();

            float left = dpf(CAPSULE_MARGIN_DP);
            float right = barW - left;
            if (menu != null && menu.getWidth() > 0) {
                left = menu.getLeft();
                right = menu.getRight();
            }

            boolean haveTabs = !tabRects.isEmpty();
            if (haveTabs && (capFrozenH < 0f || barW != capFrozenBarW || barH != capFrozenBarH)) {
                float tabsH = tabsBottom - tabsTop;
                capFrozenH = Math.min(Math.min(dpf(64f), barH), Math.max(tabsH, dpf(44f)));
                capFrozenBarW = barW;
                capFrozenBarH = barH;
                Log.i(TAG, "capsule height frozen: " + Math.round(capFrozenH / density) + "dp, bar="
                        + Math.round(barW) + "x" + Math.round(barH));
            }
            float capH = capFrozenH > 0f ? capFrozenH : Math.min(dpf(64f), barH);
            float cy = haveTabs ? tabsCenterY : barH * 0.5f;
            float top = cy - capH * 0.5f;
            float bottom = top + capH;
            if (top < 0f) {
                bottom -= top;
                top = 0f;
            }
            if (bottom > barH) {
                top = Math.max(0f, top - (bottom - barH));
                bottom = barH;
            }
            if (outerRect.left != left || outerRect.top != top
                    || outerRect.right != right || outerRect.bottom != bottom) {
                outerRect.set(left, top, right, bottom);
                capsuleRadius = outerRect.height() * 0.5f;
                capsulePath.reset();
                capsulePath.addRoundRect(outerRect, capsuleRadius, capsuleRadius, Path.Direction.CW);
            }
        }

        private void computeInterpolatedPillBounds(float indexFloat, float[] outCenterX, float[] outWidth) {
            int count = tabRects.size();
            if (count <= 0) {
                outCenterX[0] = outerRect.centerX();
                outWidth[0] = outerRect.width();
                return;
            }
            float clamped = Math.max(0f, Math.min(count - 1f, indexFloat));
            int i0 = (int) Math.floor(clamped);
            int i1 = Math.min(count - 1, i0 + 1);
            float t = clamped - i0;
            RectF r0 = tabRects.get(i0);
            RectF r1 = tabRects.get(i1);
            outCenterX[0] = r0.centerX() + (r1.centerX() - r0.centerX()) * t;
            outWidth[0] = r0.width() + (r1.width() - r0.width()) * t;
        }

        private int computeSurfaceTintAlpha(boolean dark) {
            float op = Math.max(0f, Math.min(1f, 1f - TRANSPARENCY_PCT / 100f));
            return Math.round(20f + op * (dark ? 185f : 195f));
        }

        private boolean isDarkTheme() {
            int mode = bar.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return mode == Configuration.UI_MODE_NIGHT_YES;
        }

        private int dp(float v) {
            return Math.round(v * density);
        }

        private float dpf(float v) {
            return v * density;
        }

        private void drawBloomRim(Canvas canvas, RectF rect, float radius, float alphaScale, float extraDegrees) {
            if (alphaScale <= 0.01f) return;
            // fixed light from the top-left, rotated by extraDegrees
            double rad = extraDegrees * Math.PI / 180.0;
            float c = (float) Math.cos(rad);
            float s = (float) Math.sin(rad);
            float lx = c * 0f - s * -1f;
            float ly = s * 0f + c * -1f;
            float cx = rect.centerX();
            float cy = rect.centerY();
            float halfW = rect.width() * 0.5f;
            float halfH = rect.height() * 0.5f;
            Paint p = bloomPaint;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(dpf(1f));
            int aHigh = Math.min(255, Math.round(210 * alphaScale));
            int aLow = Math.min(255, Math.round(30 * alphaScale));
            int aMid = Math.min(255, Math.round(90 * alphaScale));
            p.setShader(new LinearGradient(
                    cx + lx * halfW, cy + ly * halfH,
                    cx - lx * halfW, cy - ly * halfH,
                    new int[]{
                            Color.argb(aHigh, 255, 255, 255),
                            Color.argb(aLow, 255, 255, 255),
                            Color.argb(aMid, 255, 255, 255)
                    },
                    new float[]{0f, 0.55f, 1f},
                    Shader.TileMode.CLAMP
            ));
            canvas.drawRoundRect(rect, radius, radius, p);
            p.setShader(null);
        }

        // ------------------------------------------------------------------ drawables

        /** Glass behind one mini-player capsule page. Every page has its own instance. */
        private final class MiniPlayerGlassDrawable extends Drawable {
            private final Paint surfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            private final RectF rect = new RectF();
            private final Path path = new Path();
            private final float[] key = new float[16];
            private final float[] keyLast = new float[16];
            private boolean valid = false;
            private RenderNode glassNode;
            private RenderNode backdropNode;

            @Override
            public void draw(Canvas canvas) {
                int saved = canvas.save();
                try {
                    drawImpl(canvas);
                } catch (Throwable t) {
                    logOnce(t);
                } finally {
                    canvas.restoreToCount(saved);
                }
            }

            private void drawImpl(Canvas canvas) {
                Callback cb = getCallback();
                if (capturing || !(cb instanceof View)) return;
                View page = (View) cb;
                int w = page.getWidth();
                int h = page.getHeight();
                if (w <= 0 || h <= 0) return;

                // A transitioning parent can stretch the background to full screen.
                // Never rebuild a full-height blur or shadow for a collapsed control.
                if (PatchMenu.hasMotion() && (h > dp(112f) || isPlayerExpanded())) return;
                boolean dark = isDarkTheme();
                rect.set(dpf(2f), dpf(2f), w - dpf(2f), h - dpf(2f));
                float radius = rect.height() * 0.5f;

                path.reset();
                path.addRoundRect(rect, radius, radius, Path.Direction.CW);
                canvas.clipPath(path);

                if (!(PatchMenu.hasMotion() && PatchMenu.playerMoving()) && Build.VERSION.SDK_INT >= 33 && miniLensShader != null
                        && canvas.isHardwareAccelerated()) {
                    if (backdropNode == null) backdropNode = new RenderNode("sc_mini_backdrop");
                    ensureRecorded(backdropNode, w, h);
                    float refPx = dpf(REFRACTION_DP * 0.75f);

                    float[] k = key;
                    k[0] = w;
                    k[1] = h;
                    k[2] = rect.left;
                    k[3] = rect.top;
                    k[4] = rect.width();
                    k[5] = rect.height();
                    k[6] = radius;
                    k[7] = refPx;
                    k[8] = density;
                    if (glassNode == null) glassNode = new RenderNode("sc_mini_glass");
                    if (!valid || !Arrays.equals(k, keyLast) || !glassNode.hasDisplayList()) {
                        glassNode.setPosition(0, 0, w, h);

                        RenderEffect chain = getBaseEffect();
                        miniLensShader.setFloatUniform("size", rect.width(), rect.height());
                        miniLensShader.setFloatUniform("offset", -rect.left, -rect.top);
                        miniLensShader.setFloatUniform("cornerRadii", new float[]{radius, radius, radius, radius});
                        miniLensShader.setFloatUniform("refractionHeight", refPx);
                        miniLensShader.setFloatUniform("refractionAmount", -refPx);
                        miniLensShader.setFloatUniform("depthEffect", 0f);
                        miniLensShader.setFloatUniform("chromaticAberration", DISPERSION * 0.45f);
                        // the effect snapshots the uniforms right here, so the shared shader can be
                        // reused by the next page straight away
                        chain = RenderEffect.createChainEffect(
                                RenderEffect.createRuntimeShaderEffect(miniLensShader, "content"), chain);
                        glassNode.setRenderEffect(chain);

                        // The node only references this page's live backdrop; it is re-recorded every
                        // frame at the page's current screen position, so nothing is baked in here.
                        Canvas gc = glassNode.beginRecording(w, h);
                        try {
                            gc.drawRenderNode(backdropNode);
                        } finally {
                            glassNode.endRecording();
                        }
                        System.arraycopy(k, 0, keyLast, 0, k.length);
                        valid = true;
                    }
                    canvas.drawRenderNode(glassNode);
                }

                int surfAlpha = computeSurfaceTintAlpha(dark);
                surfacePaint.setColor(dark ? Color.argb(surfAlpha, 24, 24, 28) : Color.argb(surfAlpha, 245, 247, 252));
                canvas.drawRoundRect(rect, radius, radius, surfacePaint);

                if (!isPlayerExpanded() && PatchMenu.active("visualizer") && visualizer.draw(canvas, page, rect, radius, density)) {
                    page.postInvalidateOnAnimation();
                }

                if (!PatchMenu.hasMotion() || !PatchMenu.playerMoving()) drawBloomRim(canvas, rect, radius, 0.75f, -45f);
            }

            @Override
            public void setAlpha(int alpha) {
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        }

        /** Floating glass capsule behind the tabs. Nothing is drawn outside it. */
        private final class GlassBackgroundDrawable extends Drawable {
            private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            public void draw(Canvas canvas) {
                int saved = canvas.save();
                try {
                    drawImpl(canvas);
                } catch (Throwable t) {
                    logOnce(t);
                } finally {
                    canvas.restoreToCount(saved);
                }
            }

            private void drawImpl(Canvas canvas) {
                if (capturing) return;
                int w = bar.getWidth();
                int h = bar.getHeight();
                if (w <= 0 || h <= 0) return;
                updateGeometry();
                if (outerRect.width() <= 0f || outerRect.height() <= 0f) return;
                boolean dark = isDarkTheme();
                canvas.clipPath(capsulePath);

                if (Build.VERSION.SDK_INT >= 33 && barShader != null && canvas.isHardwareAccelerated()) {
                    if (backdropNode == null) backdropNode = new RenderNode("sc_liquid_backdrop");
                    final int pad = lensPad();
                    ensureRecorded(backdropNode, w, h + pad);
                    float refPx = dpf(REFRACTION_DP);
                    float[] k = barKey;
                    k[0] = w;
                    k[1] = h;
                    k[2] = refPx;
                    k[3] = density;
                    k[4] = outerRect.left;
                    k[5] = outerRect.top;
                    k[6] = outerRect.width();
                    k[7] = outerRect.height();
                    if (!barValid || !Arrays.equals(k, barKeyLast)
                            || barGlassNode == null || !barGlassNode.hasDisplayList()) {
                        if (barGlassNode == null) barGlassNode = new RenderNode("sc_bar_glass");
                        // node coordinates start pad above the bar (y' = y + pad)
                        barGlassNode.setPosition(0, -pad, w, h);

                        barShader.setFloatUniform("size", outerRect.width(), outerRect.height());
                        barShader.setFloatUniform("offset", -outerRect.left, -(outerRect.top + pad));
                        barShader.setFloatUniform("cornerRadii",
                                new float[]{capsuleRadius, capsuleRadius, capsuleRadius, capsuleRadius});
                        barShader.setFloatUniform("refractionHeight", refPx);
                        barShader.setFloatUniform("refractionAmount", -refPx);
                        barShader.setFloatUniform("depthEffect", 0f);
                        barShader.setFloatUniform("chromaticAberration", DISPERSION * 0.45f);
                        RenderEffect chain = RenderEffect.createChainEffect(
                                RenderEffect.createRuntimeShaderEffect(barShader, "content"), getBaseEffect());
                        barGlassNode.setRenderEffect(chain);

                        Canvas gc = barGlassNode.beginRecording(w, h + pad);
                        try {
                            gc.drawRenderNode(backdropNode);
                        } finally {
                            barGlassNode.endRecording();
                        }
                        System.arraycopy(k, 0, barKeyLast, 0, k.length);
                        barValid = true;
                    }
                    canvas.drawRenderNode(barGlassNode);
                }

                int surfAlpha = computeSurfaceTintAlpha(dark);
                tintPaint.setColor(dark ? Color.argb(surfAlpha, 24, 24, 28) : Color.argb(surfAlpha, 245, 247, 252));
                canvas.drawRoundRect(outerRect, capsuleRadius, capsuleRadius, tintPaint);

                drawBloomRim(canvas, outerRect, capsuleRadius, 0.75f, -45f);
            }

            @Override
            public void setAlpha(int alpha) {
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        }

        /** Sliding glass lens over the selected tab (grows and refracts while pressed / dragged). */
        private final class GlassOverlayDrawable extends Drawable {
            private final Paint highlightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint pillSurfacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint innerShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint accentMatrixPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

            GlassOverlayDrawable() {
                ColorMatrix cm = new ColorMatrix(new float[]{
                        1.05f, 0f, 0f, 0f, 12f,
                        0f, 0.55f, 0f, 0f, 0f,
                        0f, 0f, 0.26f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                });
                accentMatrixPaint.setColorFilter(new ColorMatrixColorFilter(cm));
            }

            @Override
            public void draw(Canvas canvas) {
                int saved = canvas.save();
                try {
                    drawImpl(canvas);
                } catch (Throwable t) {
                    logOnce(t);
                } finally {
                    canvas.restoreToCount(saved);
                }
            }

            private void drawImpl(Canvas canvas) {
                if (capturing || tabRects.isEmpty()) return;
                int w = bar.getWidth();
                int h = bar.getHeight();
                if (w <= 0 || h <= 0) return;
                updateGeometry();
                boolean dark = isDarkTheme();

                // The lens may grow past the capsule and above the bar view. (Whether the part above the bar
                // is visible depends on the parents' clipChildren, see setLensOverflow.)
                final int pad = lensPad();
                canvas.clipRect(0f, -pad, w, h);

                computeInterpolatedPillBounds(springValue, tmpCX, tmpW);
                float centerX = tmpCX[0];
                float centerY = outerRect.centerY();
                float tabW = tmpW[0];

                if (Build.VERSION.SDK_INT >= 33 && pressProgress > 0.005f && highlightShader != null) {
                    canvas.save();
                    canvas.clipPath(capsulePath);
                    highlightPaint.setBlendMode(BlendMode.PLUS);
                    highlightPaint.setShader(null);
                    highlightPaint.setColor(Color.argb((int) (255 * 0.06f * pressProgress), 255, 255, 255));
                    canvas.drawRect(outerRect, highlightPaint);

                    highlightShader.setFloatUniform("size", outerRect.width(), outerRect.height());
                    highlightShader.setColorUniform("color", Color.argb((int) (255 * 0.14f * pressProgress), 255, 255, 255));
                    highlightShader.setFloatUniform("radius", outerRect.height() * 1.2f);
                    highlightShader.setFloatUniform("position", centerX, centerY);
                    highlightPaint.setShader(highlightShader);
                    canvas.drawRect(outerRect, highlightPaint);
                    highlightPaint.setShader(null);
                    highlightPaint.setBlendMode(null);
                    canvas.restore();
                }

                float innerLeft = outerRect.left + dpf(4f);
                float innerRight = outerRect.right - dpf(4f);
                float maxBaseW = (innerRight - innerLeft) / Math.max(1, tabRects.size());
                float baseW = Math.min(tabW, maxBaseW);
                float pillH = Math.min(dpf(52f), Math.max(dpf(36f), outerRect.height() - dpf(8f)));

                float velNorm = dragVelocity / 10f;
                float dynScaleX = scaleX / (1f - Math.max(-0.2f, Math.min(0.2f, velNorm * 0.75f)));
                float dynScaleY = scaleY * (1f - Math.max(-0.2f, Math.min(0.2f, velNorm * 0.25f)));

                float pw = baseW * dynScaleX;
                float ph = pillH * dynScaleY;

                if (pressProgress <= 0.01f) {
                    float halfPw = pw * 0.5f;
                    centerX = Math.max(innerLeft + halfPw, Math.min(innerRight - halfPw, centerX));
                }

                pillRect.set(centerX - pw * 0.5f, centerY - ph * 0.5f, centerX + pw * 0.5f, centerY + ph * 0.5f);
                float pillRadius = ph * 0.5f;

                canvas.save();
                clipPath.reset();
                clipPath.addRoundRect(pillRect, pillRadius, pillRadius, Path.Direction.CW);
                canvas.clipPath(clipPath);

                ViewGroup menu = getMenuView();
                if (Build.VERSION.SDK_INT >= 33 && barGlassNode != null && barGlassNode.hasDisplayList()
                        && canvas.isHardwareAccelerated()) {
                    if (pillCombinedNode == null) pillCombinedNode = new RenderNode("sc_pill_combined");
                    if (pillGlassNode == null) pillGlassNode = new RenderNode("sc_pill_glass");

                    pillCombinedNode.setPosition(0, -pad, w, h);
                    pillGlassNode.setPosition(0, -pad, w, h);

                    Canvas cc = pillCombinedNode.beginRecording(w, h + pad);
                    try {
                        cc.translate(0f, pad);
                        cc.drawRenderNode(barGlassNode);
                        if (menu != null) {
                            float tabScale = 1f + 0.16f * pressProgress;
                            cc.save();
                            cc.scale(tabScale, tabScale, centerX, centerY);
                            cc.translate(menu.getLeft() + menu.getTranslationX(), menu.getTop() + menu.getTranslationY());
                            int layer = cc.saveLayer(0f, 0f, menu.getWidth(), menu.getHeight(), accentMatrixPaint);
                            menu.draw(cc);
                            cc.restoreToCount(layer);
                            cc.restore();
                        }
                    } finally {
                        pillCombinedNode.endRecording();
                    }

                    if (pressProgress > 0.01f && pillDispersionShader != null) {
                        float pRefH = dpf(REFRACTION_DP * 0.45f) * pressProgress;
                        float pRefA = dpf(REFRACTION_DP * 0.62f) * pressProgress;
                        pillDispersionShader.setFloatUniform("size", pillRect.width(), pillRect.height());
                        pillDispersionShader.setFloatUniform("offset", -pillRect.left, -(pillRect.top + pad));
                        pillDispersionShader.setFloatUniform("cornerRadii", new float[]{pillRadius, pillRadius, pillRadius, pillRadius});
                        pillDispersionShader.setFloatUniform("refractionHeight", Math.max(1f, pRefH));
                        pillDispersionShader.setFloatUniform("refractionAmount", -Math.max(1f, pRefA));
                        pillDispersionShader.setFloatUniform("depthEffect", 1f);
                        pillDispersionShader.setFloatUniform("chromaticAberration", DISPERSION);
                        pillGlassNode.setRenderEffect(RenderEffect.createRuntimeShaderEffect(pillDispersionShader, "content"));
                    } else {
                        pillGlassNode.setRenderEffect(null);
                    }

                    Canvas pg = pillGlassNode.beginRecording(w, h + pad);
                    try {
                        pg.translate(0f, pad);
                        pg.drawRenderNode(pillCombinedNode);
                    } finally {
                        pillGlassNode.endRecording();
                    }
                    canvas.drawRenderNode(pillGlassNode);
                }

                int restAlpha = Math.round(28f * (1f - pressProgress));
                pillSurfacePaint.setColor(dark
                        ? Color.argb(restAlpha, 255, 255, 255)
                        : Color.argb(restAlpha, 0, 0, 0));
                canvas.drawRoundRect(pillRect, pillRadius, pillRadius, pillSurfacePaint);

                if (pressProgress > 0.01f) {
                    pillSurfacePaint.setColor(Color.argb(Math.round(8f * pressProgress), 0, 0, 0));
                    canvas.drawRoundRect(pillRect, pillRadius, pillRadius, pillSurfacePaint);

                    innerShadowPaint.setStyle(Paint.Style.STROKE);
                    innerShadowPaint.setStrokeWidth(dpf(8f) * pressProgress);
                    innerShadowPaint.setColor(Color.argb(Math.round(42f * pressProgress), 0, 0, 0));
                    canvas.drawRoundRect(pillRect, pillRadius, pillRadius, innerShadowPaint);
                }
                canvas.restore();

                if (pressProgress > 0.01f) {
                    drawBloomRim(canvas, pillRect, pillRadius, pressProgress, 90f);
                }
            }

            @Override
            public void setAlpha(int alpha) {
            }

            @Override
            public void setColorFilter(ColorFilter colorFilter) {
            }

            @Override
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        }
    }
}
