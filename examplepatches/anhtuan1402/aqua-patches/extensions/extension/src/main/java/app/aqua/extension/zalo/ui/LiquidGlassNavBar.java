package app.aqua.extension.zalo.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import app.aqua.extension.glass.LensEffect;
import app.aqua.extension.zalo.settings.AquaPrefs;

/**
 * Applies a floating iOS-style Liquid Glass capsule to Zalo's bottom navigation bar
 * ({@code CustomMainTab}) with vibrant optical backdrop refraction, directional Fresnel
 * specular rims, and a sculpted crystal active-tab lens synced to swipe and tap transitions.
 */
@SuppressWarnings("unused")
public final class LiquidGlassNavBar {
    private static final String TAG = "AquaLiquidGlass";
    private static final int HOLDER_TAG = 0x7E5A6101;
    private static final float BACKDROP_SCALE = 1f / 4f;
    private static final long MIN_CAPTURE_INTERVAL_MS = 16L;

    private static final Set<View> ACTIVE_TABS = Collections.synchronizedSet(
        Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<View> ACTIVE_FRAMES = Collections.synchronizedSet(
        Collections.newSetFromMap(new WeakHashMap<>()));

    private LiquidGlassNavBar() { }

    public static boolean isEnabled(Context context) {
        return AquaPrefs.bool(
            context,
            AquaPrefs.LIQUID_GLASS_NAV_BAR,
            AquaPrefs.DEFAULT_LIQUID_GLASS_NAV_BAR
        );
    }

    public static boolean isLiquidStyle(Context context) {
        return AquaPrefs.getInt(
            context,
            AquaPrefs.LIQUID_GLASS_STYLE,
            AquaPrefs.DEFAULT_LIQUID_GLASS_STYLE
        ) == AquaPrefs.GLASS_STYLE_LIQUID;
    }

    public static float glassTint(Context context) {
        int pct = Math.max(0, Math.min(100, AquaPrefs.getInt(
            context,
            AquaPrefs.LIQUID_GLASS_TRANSPARENCY,
            AquaPrefs.DEFAULT_LIQUID_GLASS_TRANSPARENCY
        )));
        return (100 - pct) / 100f;
    }

    /**
     * Called from {@code MainTabFrameLayout.onMeasure} to decide how much bottom height to reserve
     * below the ViewPager. Returns 0 when Liquid Glass is active so scrollable content flows behind
     * the floating capsule and refracts through the glass.
     */
    public static int pagerBottomReserve(View frameLayout, int tabHeight, int bottomSpacing) {
        if (frameLayout != null) {
            ACTIVE_FRAMES.add(frameLayout);
            if (isEnabled(frameLayout.getContext())) {
                return 0;
            }
        }
        return tabHeight + bottomSpacing;
    }

    /** Called at the end of {@code CustomMainTab.setViewPager(ViewPager)}. */
    public static void attach(View customMainTab, Object viewPager) {
        if (!(customMainTab instanceof RelativeLayout)) return;
        try {
            RelativeLayout tabBar = (RelativeLayout) customMainTab;
            Holder holder = getOrCreateHolder(tabBar);
            if (viewPager instanceof View) {
                holder.pager = new WeakReference<>((View) viewPager);
            }
            ACTIVE_TABS.add(tabBar);
            apply(holder);
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "Unable to attach Liquid Glass nav bar", error);
        }
    }

    /** Called at the end of {@code MainTabView}'s bottom-inset handler. */
    public static void onInsetsApplied(View customMainTab, int bottomInset) {
        if (!(customMainTab instanceof RelativeLayout)) return;
        try {
            RelativeLayout tabBar = (RelativeLayout) customMainTab;
            Holder holder = getOrCreateHolder(tabBar);
            holder.bottomInset = Math.max(0, bottomInset);
            ACTIVE_TABS.add(tabBar);
            apply(holder);
        } catch (RuntimeException | LinkageError error) {
            Log.w(TAG, "Unable to update Liquid Glass insets", error);
        }
    }

    /** Called on every frame of {@code CustomMainTab$TabMainView.setProgess(float)}. */
    public static void onTabProgress(View tabMainView, float progress) {
        if (tabMainView == null) return;
        try {
            if (!(tabMainView.getParent() instanceof LinearLayout)) return;
            LinearLayout strip = (LinearLayout) tabMainView.getParent();
            if (!(strip.getParent() instanceof RelativeLayout)) return;
            RelativeLayout tabBar = (RelativeLayout) strip.getParent();
            Object tag = tabBar.getTag(HOLDER_TAG);
            if (!(tag instanceof Holder)) return;
            Holder holder = (Holder) tag;
            if (holder.surfaceView != null && holder.applied) {
                int index = strip.indexOfChild(tabMainView);
                if (index >= 0) {
                    holder.surfaceView.setTabProgress(index, strip.getChildCount(), progress);
                }
            }
            if (holder.backdropView != null && holder.applied) {
                holder.backdropView.requestCapture(true);
            }
        } catch (RuntimeException ignored) {
            // Keep tab animations crash-free.
        }
    }

    /** Called when the Liquid Glass toggle changes in Aqua Settings. */
    public static void refreshAll() {
        synchronized (ACTIVE_TABS) {
            for (View tab : ACTIVE_TABS) {
                if (tab == null) continue;
                tab.post(() -> {
                    Object tag = tab.getTag(HOLDER_TAG);
                    if (tag instanceof Holder) {
                        apply((Holder) tag);
                    }
                });
            }
        }
        synchronized (ACTIVE_FRAMES) {
            for (View frame : ACTIVE_FRAMES) {
                if (frame != null) frame.post(frame::requestLayout);
            }
        }
    }

    private static Holder getOrCreateHolder(RelativeLayout tabBar) {
        Object existing = tabBar.getTag(HOLDER_TAG);
        if (existing instanceof Holder) return (Holder) existing;

        Holder holder = new Holder(tabBar);
        tabBar.setTag(HOLDER_TAG, holder);

        tabBar.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (!holder.applied) return;
            if (r - l != or - ol || b - t != ob - ot) {
                tabBar.invalidateOutline();
                if (holder.surfaceView != null) holder.surfaceView.invalidate();
                if (holder.backdropView != null) holder.backdropView.requestCapture(true);
            }
        });

        tabBar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                apply(holder);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                detachPreDraw(holder);
            }
        });
        return holder;
    }

    private static void apply(Holder holder) {
        RelativeLayout tabBar = holder.tabBar;
        Context context = tabBar.getContext();
        boolean enabled = isEnabled(context);
        int originHeight = readOriginHeight(tabBar, dp(context, 56));

        if (!enabled) {
            restoreStock(holder, originHeight);
            return;
        }

        boolean darkMode = ZaloUi.isDarkMode(context, tabBar);
        boolean liquidStyle = isLiquidStyle(context);
        float tint = glassTint(context);
        holder.applied = true;

        ensureGlassLayers(holder);
        holder.surfaceView.setDarkMode(darkMode);
        holder.surfaceView.setAlpha(liquidStyle && Build.VERSION.SDK_INT >= 33 ? 0.42f : 1f);
        holder.backdropView.setDarkMode(darkMode);
        holder.backdropView.setOpticalConfig(liquidStyle, tint);
        holder.backdropView.setVisibility(View.VISIBLE);
        holder.surfaceView.setVisibility(View.VISIBLE);

        if (holder.revealView != null) {
            holder.revealView.setVisibility(View.GONE);
        }

        tabBar.setBackground(null);
        tabBar.setPadding(0, 0, 0, 0);
        tabBar.setElevation(dp(context, 16));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            tabBar.setOutlineAmbientShadowColor(darkMode ? 0x8A000000 : 0x1F0B2244);
            tabBar.setOutlineSpotShadowColor(darkMode ? 0xB0000000 : 0x330B2244);
        }
        tabBar.setOutlineProvider(PILL_OUTLINE_PROVIDER);
        tabBar.setClipToOutline(true);

        if (holder.tabStrip != null) {
            int padH = dp(context, 6);
            holder.tabStrip.setPadding(padH, 0, padH, 0);
            holder.tabStrip.setBackground(null);
        }

        int pillHeight = Math.max(originHeight, dp(context, 62));
        int horizontalMargin = dp(context, 16);
        int bottomMargin = holder.bottomInset + dp(context, 10);

        ViewGroup.LayoutParams rawLp = tabBar.getLayoutParams();
        if (rawLp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) rawLp;
            boolean changed = lp.height != pillHeight
                || lp.leftMargin != horizontalMargin
                || lp.rightMargin != horizontalMargin
                || lp.bottomMargin != bottomMargin;
            if (changed) {
                lp.height = pillHeight;
                lp.leftMargin = horizontalMargin;
                lp.rightMargin = horizontalMargin;
                lp.bottomMargin = bottomMargin;
                tabBar.setLayoutParams(lp);
            }
        }

        if (tabBar.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) tabBar.getParent();
            parent.setClipChildren(false);
            parent.setClipToPadding(false);
            if (holder.pager == null || holder.pager.get() == null) {
                int pagerId = context.getResources().getIdentifier("pager", "id", context.getPackageName());
                if (pagerId != 0) {
                    View pager = parent.findViewById(pagerId);
                    if (pager != null) holder.pager = new WeakReference<>(pager);
                }
            }
        }

        attachPreDraw(holder);
        holder.backdropView.requestCapture(true);
        holder.surfaceView.invalidate();
    }

    private static void restoreStock(Holder holder, int originHeight) {
        RelativeLayout tabBar = holder.tabBar;
        holder.applied = false;
        detachPreDraw(holder);

        if (holder.backdropView != null) holder.backdropView.setVisibility(View.GONE);
        if (holder.surfaceView != null) holder.surfaceView.setVisibility(View.GONE);
        if (holder.revealView != null) holder.revealView.setVisibility(holder.origRevealVisibility);

        tabBar.setBackground(holder.origBackground);
        tabBar.setElevation(holder.origElevation);
        tabBar.setOutlineProvider(holder.origOutlineProvider);
        tabBar.setClipToOutline(holder.origClipToOutline);
        tabBar.setPadding(holder.origPadLeft, holder.origPadTop, holder.origPadRight, holder.origPadBottom);

        if (holder.tabStrip != null) {
            holder.tabStrip.setPadding(
                holder.origStripPadLeft, holder.origStripPadTop,
                holder.origStripPadRight, holder.origStripPadBottom
            );
        }

        ViewGroup.LayoutParams rawLp = tabBar.getLayoutParams();
        if (rawLp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) rawLp;
            int stockHeight = originHeight + holder.bottomInset;
            if (lp.height != stockHeight
                || lp.leftMargin != holder.origMarginLeft
                || lp.rightMargin != holder.origMarginRight
                || lp.bottomMargin != holder.origMarginBottom) {
                lp.height = stockHeight;
                lp.leftMargin = holder.origMarginLeft;
                lp.rightMargin = holder.origMarginRight;
                lp.bottomMargin = holder.origMarginBottom;
                tabBar.setLayoutParams(lp);
            }
        }
    }

    private static void ensureGlassLayers(Holder holder) {
        RelativeLayout tabBar = holder.tabBar;
        Context context = tabBar.getContext();
        if (holder.backdropView == null) {
            GlassBackdropView backdrop = new GlassBackdropView(context, holder);
            holder.backdropView = backdrop;
            tabBar.addView(backdrop, 0, new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        if (holder.surfaceView == null) {
            GlassSurfaceView surface = new GlassSurfaceView(context, holder);
            holder.surfaceView = surface;
            int surfaceIndex = tabBar.indexOfChild(holder.backdropView) + 1;
            tabBar.addView(surface, surfaceIndex, new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
    }

    private static void attachPreDraw(Holder holder) {
        if (holder.preDrawListener != null) return;
        View target = holder.pager != null ? holder.pager.get() : null;
        if (target == null) target = holder.tabBar;
        ViewTreeObserver observer = target.getViewTreeObserver();
        if (observer == null || !observer.isAlive()) return;
        holder.preDrawTarget = new WeakReference<>(target);
        holder.preDrawListener = () -> {
            if (holder.applied && holder.backdropView != null) {
                holder.backdropView.requestCapture(false);
            }
            return true;
        };
        observer.addOnPreDrawListener(holder.preDrawListener);
    }

    private static void detachPreDraw(Holder holder) {
        if (holder.preDrawListener == null) return;
        View target = holder.preDrawTarget != null ? holder.preDrawTarget.get() : null;
        if (target != null) {
            ViewTreeObserver observer = target.getViewTreeObserver();
            if (observer != null && observer.isAlive()) {
                observer.removeOnPreDrawListener(holder.preDrawListener);
            }
        }
        holder.preDrawListener = null;
        holder.preDrawTarget = null;
    }

    private static int readOriginHeight(RelativeLayout tabBar, int fallback) {
        try {
            Object result = tabBar.getClass().getMethod("getOriginMainTabHeight").invoke(tabBar);
            if (result instanceof Integer && (Integer) result > 0) return (Integer) result;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Fall back to default height.
        }
        return fallback;
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics()));
    }

    private static float dpf(Context context, float value) {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, context.getResources().getDisplayMetrics());
    }

    private static final ViewOutlineProvider PILL_OUTLINE_PROVIDER = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline outline) {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w <= 0 || h <= 0) return;
            outline.setRoundRect(0, 0, w, h, h / 2f);
        }
    };

    private static final class Holder {
        final RelativeLayout tabBar;
        final View revealView;
        final LinearLayout tabStrip;
        final Drawable origBackground;
        final float origElevation;
        final boolean origClipToOutline;
        final ViewOutlineProvider origOutlineProvider;
        final int origRevealVisibility;
        final int origPadLeft;
        final int origPadTop;
        final int origPadRight;
        final int origPadBottom;
        final int origStripPadLeft;
        final int origStripPadTop;
        final int origStripPadRight;
        final int origStripPadBottom;
        final int origMarginLeft;
        final int origMarginRight;
        final int origMarginBottom;

        WeakReference<View> pager;
        WeakReference<View> preDrawTarget;
        ViewTreeObserver.OnPreDrawListener preDrawListener;
        GlassBackdropView backdropView;
        GlassSurfaceView surfaceView;
        int bottomInset;
        boolean applied;

        Holder(RelativeLayout tabBar) {
            this.tabBar = tabBar;
            this.origBackground = tabBar.getBackground();
            this.origElevation = tabBar.getElevation();
            this.origClipToOutline = tabBar.getClipToOutline();
            this.origOutlineProvider = tabBar.getOutlineProvider();
            this.origPadLeft = tabBar.getPaddingLeft();
            this.origPadTop = tabBar.getPaddingTop();
            this.origPadRight = tabBar.getPaddingRight();
            this.origPadBottom = tabBar.getPaddingBottom();

            View reveal = null;
            LinearLayout strip = null;
            for (int i = 0; i < tabBar.getChildCount(); i++) {
                View child = tabBar.getChildAt(i);
                if (child instanceof LinearLayout && strip == null) {
                    strip = (LinearLayout) child;
                } else if (reveal == null) {
                    reveal = child;
                }
            }
            this.revealView = reveal;
            this.origRevealVisibility = reveal != null ? reveal.getVisibility() : View.GONE;
            this.tabStrip = strip;
            this.origStripPadLeft = strip != null ? strip.getPaddingLeft() : 0;
            this.origStripPadTop = strip != null ? strip.getPaddingTop() : 0;
            this.origStripPadRight = strip != null ? strip.getPaddingRight() : 0;
            this.origStripPadBottom = strip != null ? strip.getPaddingBottom() : 0;

            ViewGroup.LayoutParams rawLp = tabBar.getLayoutParams();
            if (rawLp instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) rawLp;
                this.origMarginLeft = lp.leftMargin;
                this.origMarginRight = lp.rightMargin;
                this.origMarginBottom = lp.bottomMargin;
            } else {
                this.origMarginLeft = 0;
                this.origMarginRight = 0;
                this.origMarginBottom = 0;
            }
        }
    }

    /**
     * Captures a live slice of the sibling ViewPager behind the floating capsule, applies vibrancy
     * saturation enhancement and gentle optical lens magnification, and blurs it via GPU
     * {@link RenderEffect} (API 31+) or fast 2-pass box blur on older Android versions.
     */
    private static final class GlassBackdropView extends View {
        private final Holder holder;
        private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Rect destRect = new Rect();
        private final int[] tabLoc = new int[2];
        private final int[] pagerLoc = new int[2];
        private Bitmap buffer;
        private Canvas bufferCanvas;
        private int[] blurPixels;
        private int[] blurTemp;
        private RenderNode hwNode;
        private LensEffect hwOpticalLens;
        private boolean capturing;
        private boolean darkMode;
        private boolean vibrancyApplied;
        private boolean liquidStyle = true;
        private float opticalTint = 0.15f;
        private boolean opticalFailed;
        private long lastCaptureMs;

        GlassBackdropView(Context context, Holder holder) {
            super(context);
            this.holder = holder;
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                hwNode = new RenderNode("aqua-zalo-glass");
            }
            updateVibrancy(false);
        }

        void setDarkMode(boolean darkMode) {
            if (this.darkMode != darkMode || !vibrancyApplied) {
                this.darkMode = darkMode;
                updateVibrancy(darkMode);
                invalidate();
            }
        }

        void setOpticalConfig(boolean liquidStyle, float tint) {
            this.liquidStyle = liquidStyle;
            this.opticalTint = tint;
            invalidate();
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            invalidate();
        }

        private void updateVibrancy(boolean dark) {
            vibrancyApplied = true;
            ColorMatrix sat = new ColorMatrix();
            sat.setSaturation(dark ? 1.32f : 1.44f);
            ColorMatrix tone = new ColorMatrix(dark
                ? new float[]{
                    0.96f, 0f, 0f, 0f, -4f,
                    0f, 0.96f, 0f, 0f, -3f,
                    0f, 0f, 1.00f, 0f, 2f,
                    0f, 0f, 0f, 1f, 0f
                }
                : new float[]{
                    1.03f, 0f, 0f, 0f, 8f,
                    0f, 1.04f, 0f, 0f, 9f,
                    0f, 0f, 1.06f, 0f, 12f,
                    0f, 0f, 0f, 1f, 0f
                });
            sat.postConcat(tone);
            bitmapPaint.setColorFilter(new ColorMatrixColorFilter(sat));
        }

        void requestCapture(boolean force) {
            if (capturing || getVisibility() != VISIBLE) return;
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            // On Android 12+ (API 31+), onDraw records the live ViewPager directly into a
            // hardware RenderNode (handling hardware bitmaps & exact ViewPager scrollX cleanly).
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && hwNode != null) {
                invalidate();
                return;
            }

            long now = SystemClock.uptimeMillis();
            if (!force && now - lastCaptureMs < MIN_CAPTURE_INTERVAL_MS) return;

            View pager = holder.pager != null ? holder.pager.get() : null;
            if (pager == null || pager.getWidth() <= 0 || pager.getHeight() <= 0
                || pager.getVisibility() != VISIBLE) return;

            int bw = Math.max(16, Math.round(w * BACKDROP_SCALE));
            int bh = Math.max(10, Math.round(h * BACKDROP_SCALE));
            if (buffer == null || buffer.getWidth() != bw || buffer.getHeight() != bh) {
                buffer = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
                bufferCanvas = new Canvas(buffer);
            }

            lastCaptureMs = now;
            capturing = true;
            try {
                getLocationInWindow(tabLoc);
                pager.getLocationInWindow(pagerLoc);
                float dx = tabLoc[0] - pagerLoc[0] + pager.getScrollX();
                float dy = tabLoc[1] - pagerLoc[1] + pager.getScrollY();

                buffer.eraseColor(darkMode ? 0xFF10131A : 0xFFF2F6FC);
                int save = bufferCanvas.save();
                bufferCanvas.scale(BACKDROP_SCALE, BACKDROP_SCALE);
                bufferCanvas.translate(-dx, -dy);
                pager.draw(bufferCanvas);
                bufferCanvas.restoreToCount(save);

                fastBlur(buffer, 3);
                invalidate();
            } catch (Throwable ignored) {
                // Hardware-only video surfaces or mid-layout frames gracefully fall back to frosted tint.
            } finally {
                capturing = false;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && hwNode != null
                && canvas instanceof RecordingCanvas
                && !capturing) {
                View pager = holder.pager != null ? holder.pager.get() : null;
                if (pager != null && pager.getWidth() > 0 && pager.getHeight() > 0
                    && pager.getVisibility() == VISIBLE) {
                    capturing = true;
                    try {
                        getLocationInWindow(tabLoc);
                        pager.getLocationInWindow(pagerLoc);
                        float dx = tabLoc[0] - pagerLoc[0] + pager.getScrollX();
                        float dy = tabLoc[1] - pagerLoc[1] + pager.getScrollY();

                        hwNode.setPosition(0, 0, w, h);
                        RecordingCanvas into = hwNode.beginRecording();
                        try {
                            into.drawColor(darkMode ? 0xFF10131A : 0xFFF2F6FC);
                            into.translate(-dx, -dy);
                            pager.draw(into);
                        } finally {
                            hwNode.endRecording();
                        }

                        if (Build.VERSION.SDK_INT >= 33 && liquidStyle && !opticalFailed) {
                            try {
                                if (hwOpticalLens == null) {
                                    hwOpticalLens = new LensEffect(hwNode, true);
                                }
                                float density = getResources().getDisplayMetrics().density;
                                hwOpticalLens.setOpticalAppearance(darkMode, density, opticalTint);
                                hwOpticalLens.setSlot(2, 0f, 0f, w, h, h * 0.5f, 0f, 1f, 0f);
                                hwOpticalLens.apply();
                            } catch (Throwable ignored) {
                                opticalFailed = true;
                                hwOpticalLens = null;
                                float radius = dpf(getContext(), 12.5f);
                                hwNode.setRenderEffect(RenderEffect.createBlurEffect(
                                    radius, radius, Shader.TileMode.CLAMP));
                            }
                        } else {
                            float radius = dpf(getContext(), 12.5f);
                            hwNode.setRenderEffect(RenderEffect.createBlurEffect(
                                radius, radius, Shader.TileMode.CLAMP));
                        }

                        ((RecordingCanvas) canvas).drawRenderNode(hwNode);
                        return;
                    } catch (Throwable ignored) {
                    } finally {
                        capturing = false;
                    }
                }
            }

            if (buffer != null) {
                int save = canvas.save();
                canvas.scale(1.035f, 1.07f, w * 0.5f, h * 0.5f);
                destRect.set(0, 0, w, h);
                canvas.drawBitmap(buffer, null, destRect, bitmapPaint);
                canvas.restoreToCount(save);
            }
        }

        private void fastBlur(Bitmap bmp, int radius) {
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            int len = w * h;
            if (blurPixels == null || blurPixels.length < len) {
                blurPixels = new int[len];
                blurTemp = new int[len];
            }
            bmp.getPixels(blurPixels, 0, w, 0, 0, w, h);
            int div = radius * 2 + 1;
            for (int pass = 0; pass < 2; pass++) {
                for (int y = 0; y < h; y++) {
                    int row = y * w;
                    int rSum = 0, gSum = 0, bSum = 0;
                    for (int k = -radius; k <= radius; k++) {
                        int px = blurPixels[row + clamp(k, 0, w - 1)];
                        rSum += (px >> 16) & 0xFF;
                        gSum += (px >> 8) & 0xFF;
                        bSum += px & 0xFF;
                    }
                    for (int x = 0; x < w; x++) {
                        blurTemp[row + x] = 0xFF000000
                            | ((rSum / div) << 16)
                            | ((gSum / div) << 8)
                            | (bSum / div);
                        int out = blurPixels[row + clamp(x - radius, 0, w - 1)];
                        int in = blurPixels[row + clamp(x + radius + 1, 0, w - 1)];
                        rSum += ((in >> 16) & 0xFF) - ((out >> 16) & 0xFF);
                        gSum += ((in >> 8) & 0xFF) - ((out >> 8) & 0xFF);
                        bSum += (in & 0xFF) - (out & 0xFF);
                    }
                }
                for (int x = 0; x < w; x++) {
                    int rSum = 0, gSum = 0, bSum = 0;
                    for (int k = -radius; k <= radius; k++) {
                        int px = blurTemp[clamp(k, 0, h - 1) * w + x];
                        rSum += (px >> 16) & 0xFF;
                        gSum += (px >> 8) & 0xFF;
                        bSum += px & 0xFF;
                    }
                    for (int y = 0; y < h; y++) {
                        blurPixels[y * w + x] = 0xFF000000
                            | ((rSum / div) << 16)
                            | ((gSum / div) << 8)
                            | (bSum / div);
                        int out = blurTemp[clamp(y - radius, 0, h - 1) * w + x];
                        int in = blurTemp[clamp(y + radius + 1, 0, h - 1) * w + x];
                        rSum += ((in >> 16) & 0xFF) - ((out >> 16) & 0xFF);
                        gSum += ((in >> 8) & 0xFF) - ((out >> 8) & 0xFF);
                        bSum += (in & 0xFF) - (out & 0xFF);
                    }
                }
            }
            bmp.setPixels(blurPixels, 0, w, 0, 0, w, h);
        }

        private static int clamp(int value, int min, int max) {
            return Math.max(min, Math.min(max, value));
        }
    }

    /**
     * Draws the translucent Liquid Glass shell above the blurred backdrop and below the tab icons:
     * crystal low-opacity body tint, soft curved dome caustic sheen, sculpted floating glass lens
     * behind the active tab, outer contrast hairline, and directional Fresnel specular rim.
     */
    private static final class GlassSurfaceView extends View {
        private final Holder holder;
        private final Paint tintPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sheenPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint causticPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dropletShadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dropletPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dropletSpecPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dropletRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint outerHairlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerBevelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final RectF pillRect = new RectF();
        private final RectF sheenRect = new RectF();
        private final RectF dropletRect = new RectF();
        private final RectF dropletShadowRect = new RectF();
        private final RectF dropletSpecRect = new RectF();
        private final RectF borderRect = new RectF();

        private float[] tabProgress = new float[0];
        private boolean darkMode;
        private int cachedW = -1;
        private int cachedH = -1;
        private boolean cachedDark;

        GlassSurfaceView(Context context, Holder holder) {
            super(context);
            this.holder = holder;
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);

            outerHairlinePaint.setStyle(Paint.Style.STROKE);
            outerHairlinePaint.setStrokeWidth(dpf(context, 0.85f));

            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(dpf(context, 1.35f));

            innerBevelPaint.setStyle(Paint.Style.STROKE);
            innerBevelPaint.setStrokeWidth(dpf(context, 1f));

            dropletRimPaint.setStyle(Paint.Style.STROKE);
            dropletRimPaint.setStrokeWidth(dpf(context, 1.15f));
        }

        void setDarkMode(boolean darkMode) {
            if (this.darkMode != darkMode) {
                this.darkMode = darkMode;
                cachedW = -1;
                invalidate();
            }
        }

        void setTabProgress(int index, int count, float progress) {
            if (count <= 0 || index < 0 || index >= count) return;
            if (tabProgress.length != count) {
                tabProgress = new float[count];
                Arrays.fill(tabProgress, 0f);
            }
            float clamped = Math.max(0f, Math.min(1f, progress));
            if (Math.abs(tabProgress[index] - clamped) > 0.001f) {
                tabProgress[index] = clamped;
                invalidate();
            }
        }

        private void ensureShaders(int w, int h) {
            if (cachedW == w && cachedH == h && cachedDark == darkMode) return;
            cachedW = w;
            cachedH = h;
            cachedDark = darkMode;

            if (darkMode) {
                // Deep obsidian crystal with clear center so blurred colors glow underneath.
                tintPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[]{0x7A181E28, 0x5C0E121A, 0x72131924},
                    new float[]{0f, 0.50f, 1f},
                    Shader.TileMode.CLAMP
                ));
                sheenPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h * 0.44f,
                    0x2BFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP
                ));
                causticPaint.setShader(new RadialGradient(
                    w * 0.25f, -h * 0.2f, Math.max(w * 0.55f, h * 2.2f),
                    new int[]{0x1E8EC5FF, 0x008EC5FF},
                    new float[]{0f, 1f},
                    Shader.TileMode.CLAMP
                ));
                outerHairlinePaint.setColor(0x55000000);
                borderPaint.setShader(new LinearGradient(
                    0f, 0f, w * 0.22f, h,
                    new int[]{0x8AFFFFFF, 0x1EFFFFFF, 0x4892C4FF},
                    new float[]{0f, 0.52f, 1f},
                    Shader.TileMode.CLAMP
                ));
                innerBevelPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[]{0x2EFFFFFF, 0x00FFFFFF, 0x14FFFFFF},
                    new float[]{0f, 0.45f, 1f},
                    Shader.TileMode.CLAMP
                ));
                dropletShadowPaint.setColor(0x36000000);
            } else {
                // Ultra-clear pearlescent liquid glass — lets blurred content refract vibrantly.
                tintPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[]{0x5CFFFFFF, 0x36EEF5FF, 0x4EE2ECFA},
                    new float[]{0f, 0.50f, 1f},
                    Shader.TileMode.CLAMP
                ));
                sheenPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h * 0.42f,
                    0x66FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP
                ));
                causticPaint.setShader(new RadialGradient(
                    w * 0.22f, -h * 0.35f, Math.max(w * 0.6f, h * 2.4f),
                    new int[]{0x38FFFFFF, 0x14B8DAFF, 0x00FFFFFF},
                    new float[]{0f, 0.55f, 1f},
                    Shader.TileMode.CLAMP
                ));
                // Subtle outer shadow ring ensures crisp edge definition on pure white screens.
                outerHairlinePaint.setColor(0x1F0F2442);
                // Directional Fresnel specular rim catching top-left & bottom-right highlights.
                borderPaint.setShader(new LinearGradient(
                    0f, 0f, w * 0.18f, h,
                    new int[]{0xFAFFFFFF, 0x62C9E0FF, 0xC8FFFFFF},
                    new float[]{0f, 0.50f, 1f},
                    Shader.TileMode.CLAMP
                ));
                innerBevelPaint.setShader(new LinearGradient(
                    0f, 0f, 0f, h,
                    new int[]{0x8CFFFFFF, 0x00FFFFFF, 0x40FFFFFF},
                    new float[]{0f, 0.42f, 1f},
                    Shader.TileMode.CLAMP
                ));
                dropletShadowPaint.setColor(0x180C2B57);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            ensureShaders(w, h);
            float radius = h * 0.5f;

            // 1. Crystal translucent glass body
            pillRect.set(0f, 0f, w, h);
            canvas.drawRoundRect(pillRect, radius, radius, tintPaint);

            // 2. Soft diagonal optical caustic & curved upper glass dome sheen
            canvas.drawRoundRect(pillRect, radius, radius, causticPaint);
            float sheenInset = dpf(getContext(), 1.5f);
            sheenRect.set(sheenInset, sheenInset, w - sheenInset, h - sheenInset);
            float sheenRadius = Math.max(0f, radius - sheenInset);
            canvas.drawRoundRect(sheenRect, sheenRadius, sheenRadius, sheenPaint);

            // 3. Sculpted refractive active-tab liquid lens
            drawActiveDroplet(canvas, w, h);

            // 4. Outer contrast hairline + luminous Fresnel specular rim + inner glass bevel
            float outerHalf = outerHairlinePaint.getStrokeWidth() * 0.5f;
            borderRect.set(outerHalf, outerHalf, w - outerHalf, h - outerHalf);
            canvas.drawRoundRect(borderRect, radius - outerHalf, radius - outerHalf, outerHairlinePaint);

            float rimInset = outerHairlinePaint.getStrokeWidth() + borderPaint.getStrokeWidth() * 0.45f;
            borderRect.set(rimInset, rimInset, w - rimInset, h - rimInset);
            canvas.drawRoundRect(borderRect, radius - rimInset, radius - rimInset, borderPaint);

            float bevelInset = rimInset + dpf(getContext(), 1.1f);
            borderRect.set(bevelInset, bevelInset, w - bevelInset, h - bevelInset);
            canvas.drawRoundRect(borderRect, radius - bevelInset, radius - bevelInset, innerBevelPaint);
        }

        private void drawActiveDroplet(Canvas canvas, int w, int h) {
            LinearLayout strip = holder.tabStrip;
            if (strip == null || strip.getChildCount() == 0) return;
            int count = strip.getChildCount();

            float totalWeight = 0f;
            float weightedLeft = 0f;
            float weightedRight = 0f;
            float maxWeight = 0f;
            int stripOffset = strip.getLeft();

            if (tabProgress.length == count) {
                for (int i = 0; i < count; i++) {
                    float weight = tabProgress[i];
                    if (weight <= 0.001f) continue;
                    View tab = strip.getChildAt(i);
                    if (tab == null || tab.getVisibility() != VISIBLE || tab.getWidth() <= 0) continue;
                    totalWeight += weight;
                    weightedLeft += (stripOffset + tab.getLeft()) * weight;
                    weightedRight += (stripOffset + tab.getRight()) * weight;
                    if (weight > maxWeight) maxWeight = weight;
                }
            }

            float left = -1f;
            float right = -1f;
            if (totalWeight > 0.01f) {
                left = weightedLeft / totalWeight;
                right = weightedRight / totalWeight;
            } else {
                for (int i = 0; i < count; i++) {
                    View tab = strip.getChildAt(i);
                    if (tab != null && tab.getVisibility() == VISIBLE && tab.getWidth() > 0) {
                        left = stripOffset + tab.getLeft();
                        right = stripOffset + tab.getRight();
                        maxWeight = 1f;
                        break;
                    }
                }
                if (left < 0f) return;
            }

            // Organic liquid elongation while gliding between tabs.
            float transitionFactor = (float) Math.sin(Math.PI * Math.max(0f, Math.min(1f, maxWeight)));
            float liquidStretch = transitionFactor * dpf(getContext(), 7f);
            float insetH = dpf(getContext(), 3.5f);
            float insetV = dpf(getContext(), 4.5f);

            float dl = Math.max(insetV, left + insetH - liquidStretch);
            float dr = Math.min(w - insetV, right - insetH + liquidStretch);
            if (dr - dl < dpf(getContext(), 22f)) return;

            dropletRect.set(dl, insetV, dr, h - insetV);
            float dradius = dropletRect.height() * 0.5f;

            // Soft floating shadow underneath the crystal lens
            float shadowDy = dpf(getContext(), 1.5f);
            dropletShadowRect.set(
                dropletRect.left + dpf(getContext(), 1f),
                dropletRect.top + shadowDy,
                dropletRect.right - dpf(getContext(), 1f),
                dropletRect.bottom + shadowDy
            );
            canvas.drawRoundRect(dropletShadowRect, dradius, dradius, dropletShadowPaint);

            if (darkMode) {
                dropletPaint.setShader(new LinearGradient(
                    0f, dropletRect.top, 0f, dropletRect.bottom,
                    new int[]{0x45FFFFFF, 0x2665A6FF, 0x18FFFFFF},
                    new float[]{0f, 0.52f, 1f},
                    Shader.TileMode.CLAMP
                ));
                dropletSpecPaint.setShader(new LinearGradient(
                    0f, dropletRect.top, 0f, dropletRect.top + dropletRect.height() * 0.45f,
                    0x38FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP
                ));
                dropletRimPaint.setShader(new LinearGradient(
                    dropletRect.left, dropletRect.top, dropletRect.left + dropletRect.width() * 0.35f, dropletRect.bottom,
                    new int[]{0x8AFFFFFF, 0x22FFFFFF, 0x386EB0FF},
                    new float[]{0f, 0.55f, 1f},
                    Shader.TileMode.CLAMP
                ));
            } else {
                // Sculpted frosted-crystal lens (bright glass top, airy icy body, cool blue bottom glow)
                dropletPaint.setShader(new LinearGradient(
                    0f, dropletRect.top, 0f, dropletRect.bottom,
                    new int[]{0xD4FFFFFF, 0x78ECF4FF, 0x54D4E6FF},
                    new float[]{0f, 0.52f, 1f},
                    Shader.TileMode.CLAMP
                ));
                dropletSpecPaint.setShader(new LinearGradient(
                    0f, dropletRect.top, 0f, dropletRect.top + dropletRect.height() * 0.44f,
                    0xB5FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP
                ));
                dropletRimPaint.setShader(new LinearGradient(
                    dropletRect.left, dropletRect.top, dropletRect.left + dropletRect.width() * 0.35f, dropletRect.bottom,
                    new int[]{0xFFFFFFFF, 0x7AFFFFFF, 0x450068FF},
                    new float[]{0f, 0.55f, 1f},
                    Shader.TileMode.CLAMP
                ));
            }

            canvas.drawRoundRect(dropletRect, dradius, dradius, dropletPaint);

            // Top specular dome highlight inside the active glass lens
            float specInset = dpf(getContext(), 1.5f);
            dropletSpecRect.set(
                dropletRect.left + specInset,
                dropletRect.top + specInset,
                dropletRect.right - specInset,
                dropletRect.bottom - specInset
            );
            float specRadius = Math.max(0f, dradius - specInset);
            canvas.drawRoundRect(dropletSpecRect, specRadius, specRadius, dropletSpecPaint);

            // Crisp specular lens rim
            canvas.drawRoundRect(dropletRect, dradius, dradius, dropletRimPaint);
        }
    }
}
