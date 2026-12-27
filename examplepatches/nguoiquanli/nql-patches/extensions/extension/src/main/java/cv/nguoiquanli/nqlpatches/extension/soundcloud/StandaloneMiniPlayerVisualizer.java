package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.WeakHashMap;

/**
 * Renders MiniPlayerVisualizer directly inside SoundCloud's stock mini-player (footer_controls)
 * when LiquidGlassTabBar is not active. Reacts live to MorphePrefs changes.
 */
@SuppressWarnings("unused")
public final class StandaloneMiniPlayerVisualizer {

    private static final String TAG = "StandaloneViz";
    private static final long DISCOVERY_INTERVAL_MS = 120L;
    private static final long SLOW_SEARCH_INTERVAL_MS = 400L;
    private static final long WAKE_STALE_MS = 250L;

    private static final WeakHashMap<View, Boolean> ATTACHED = new WeakHashMap<>();
    private static WeakReference<Controller> ACTIVE_CONTROLLER = new WeakReference<>(null);

    private StandaloneMiniPlayerVisualizer() {
    }

    public static void attach(View bar) {
        if (!(bar instanceof ViewGroup)) return;
        try {
            MorphePrefs.init(bar.getContext());
            synchronized (ATTACHED) {
                if (ATTACHED.containsKey(bar)) return;
                ATTACHED.put(bar, Boolean.TRUE);
            }
            if (bar.isAttachedToWindow()) {
                installNow((ViewGroup) bar);
                return;
            }
            bar.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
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

    public static void wake() {
        Controller ctrl = ACTIVE_CONTROLLER.get();
        if (ctrl != null) ctrl.wake();
    }

    private static void installNow(ViewGroup bar) {
        try {
            Controller ctrl = new Controller(bar);
            ctrl.install();
            ACTIVE_CONTROLLER = new WeakReference<>(ctrl);
        } catch (Throwable t) {
            Log.e(TAG, "install failed", t);
            synchronized (ATTACHED) {
                ATTACHED.remove(bar);
            }
        }
    }

    private interface BlockedCheck {
        boolean isBlocked();
    }

    private static final class VisualizerBgDrawable extends DrawableWrapper {
        private final MiniPlayerVisualizer visualizer = new MiniPlayerVisualizer();
        private final float density;
        private final BlockedCheck blockedCheck;
        private final RectF rect = new RectF();
        private final Path clipPath = new Path();
        private final float[] radii = new float[8];
        private boolean hasRadii;
        private float uniformRadius;
        long lastDrawMs;

        VisualizerBgDrawable(Drawable original, float density, BlockedCheck blockedCheck) {
            super(original);
            this.density = density;
            this.blockedCheck = blockedCheck;
            extractCorners(original);
        }

        @Override
        public void setDrawable(Drawable dr) {
            if (dr == this) return;
            super.setDrawable(dr);
            extractCorners(dr);
        }

        @Override
        public Drawable mutate() {
            Drawable inner = getDrawable();
            if (inner != null) {
                Drawable mutated = inner.mutate();
                if (mutated != inner) {
                    super.setDrawable(mutated);
                }
            }
            return this;
        }

        private void extractCorners(Drawable d) {
            hasRadii = false;
            uniformRadius = 0f;
            Drawable cur = d;
            for (int depth = 0; depth < 4 && cur != null; depth++) {
                if (cur instanceof GradientDrawable) {
                    GradientDrawable gd = (GradientDrawable) cur;
                    try {
                        float[] cr = gd.getCornerRadii();
                        if (cr != null && cr.length == 8) {
                            boolean any = false;
                            for (float v : cr) {
                                if (v > 0.5f) {
                                    any = true;
                                    break;
                                }
                            }
                            if (any) {
                                System.arraycopy(cr, 0, radii, 0, 8);
                                hasRadii = true;
                                uniformRadius = Math.max(cr[0], Math.max(cr[2], Math.max(cr[4], cr[6])));
                                return;
                            }
                        }
                        float r = gd.getCornerRadius();
                        if (r > 0.5f) {
                            uniformRadius = r;
                        }
                    } catch (Throwable ignored) {
                    }
                    return;
                }
                if (cur instanceof DrawableWrapper) {
                    cur = ((DrawableWrapper) cur).getDrawable();
                } else if (cur instanceof LayerDrawable) {
                    LayerDrawable ld = (LayerDrawable) cur;
                    cur = ld.getNumberOfLayers() > 0 ? ld.getDrawable(0) : null;
                } else {
                    break;
                }
            }
        }

        @Override
        public void draw(Canvas canvas) {
            if (getDrawable() != null) {
                super.draw(canvas);
            }
            if (LiquidGlassTabBar.isActive()) return;
            if (!RealtimeAudioAnalyzer.isEnabled()) return;
            if (blockedCheck != null && blockedCheck.isBlocked()) return;

            Callback cb = getCallback();
            if (!(cb instanceof View)) return;
            View page = (View) cb;
            int w = page.getWidth();
            int h = page.getHeight();
            if (w <= 0 || h <= 0) return;

            lastDrawMs = SystemClock.uptimeMillis();
            Rect b = getBounds();
            if (!b.isEmpty()) {
                rect.set(b.left, b.top, b.right, b.bottom);
            } else {
                rect.set(0f, 0f, w, h);
            }

            int save = canvas.save();
            try {
                if (hasRadii) {
                    clipPath.reset();
                    clipPath.addRoundRect(rect, radii, Path.Direction.CW);
                    canvas.clipPath(clipPath);
                } else if (uniformRadius > 0.5f) {
                    clipPath.reset();
                    clipPath.addRoundRect(rect, uniformRadius, uniformRadius, Path.Direction.CW);
                    canvas.clipPath(clipPath);
                } else {
                    canvas.clipRect(rect);
                }

                if (visualizer.draw(canvas, page, rect, uniformRadius, density, null, false, true)) {
                    page.postInvalidateOnAnimation();
                }
            } catch (Throwable t) {
                Log.e(TAG, "draw failed", t);
            } finally {
                canvas.restoreToCount(save);
            }
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    private static final class Controller implements
            View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener,
            ViewTreeObserver.OnGlobalLayoutListener,
            MorphePrefs.Listener {

        private final ViewGroup bar;
        private final float density;
        private final BlockedCheck blockedCheck = this::isMiniVisualizerBlocked;

        private final WeakHashMap<View, VisualizerBgDrawable> drawables = new WeakHashMap<>();
        private final ArrayList<View> pages = new ArrayList<>(4);
        private final int[] tmpLoc = new int[2];
        private final int[] tmpRowA = new int[2];
        private final int[] tmpRowB = new int[2];
        private final Rect tmpVisRect = new Rect();

        private ViewTreeObserver registeredObserver;
        private View miniPill;
        private View miniSheet;
        private ViewGroup miniPager;
        private int lastPagerChildCount = -1;
        private long lastDiscoveryMs;
        private long lastSearchMs;
        private long lastSlowSearchMs;
        private long lastPageScanMs;

        private int idFollowBtn = -1;
        private int idLikeBtn = -1;
        private int idPlayPauseBtn = -1;
        private int idFooterControls = -1;
        private int idPlayerRoot = -1;
        private boolean idsResolved;

        private boolean attached;
        private boolean wasLiquidGlassActive;
        private boolean wasBlocked = true;

        Controller(ViewGroup bar) {
            this.bar = bar;
            this.density = bar.getResources().getDisplayMetrics().density;
        }

        void install() {
            bar.addOnAttachStateChangeListener(this);
            if (bar.isAttachedToWindow()) {
                onViewAttachedToWindow(bar);
            }
        }

        @Override
        public void onMorphePrefChanged(String key) {
            if (key != null && key.startsWith(VisualizerConfig.KEY_PREFIX)) {
                bar.post(() -> {
                    if (!attached || LiquidGlassTabBar.isActive()) return;
                    for (int i = 0; i < pages.size(); i++) {
                        View page = pages.get(i);
                        if (page != null && page.isAttachedToWindow()) {
                            page.invalidate();
                        }
                    }
                });
            }
        }

        void wake() {
            if (!attached || LiquidGlassTabBar.isActive()) return;
            bar.post(() -> {
                if (!attached || LiquidGlassTabBar.isActive() || isMiniVisualizerBlocked()) return;
                for (int i = 0; i < pages.size(); i++) {
                    View page = pages.get(i);
                    if (page != null && page.isAttachedToWindow() && page.isShown()) {
                        page.postInvalidateOnAnimation();
                    }
                }
            });
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            if (attached) return;
            attached = true;
            MorphePrefs.addListener(this);
            registeredObserver = bar.getViewTreeObserver();
            if (registeredObserver != null && registeredObserver.isAlive()) {
                registeredObserver.addOnPreDrawListener(this);
                registeredObserver.addOnGlobalLayoutListener(this);
            }
            if (!LiquidGlassTabBar.isActive()) {
                locateAndStyle();
            }
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            attached = false;
            MorphePrefs.removeListener(this);
            try {
                if (registeredObserver != null && registeredObserver.isAlive()) {
                    registeredObserver.removeOnPreDrawListener(this);
                    registeredObserver.removeOnGlobalLayoutListener(this);
                }
            } catch (Throwable ignored) {
            }
            registeredObserver = null;
            restoreAll();
        }

        @Override
        public void onGlobalLayout() {
            lastDiscoveryMs = 0L;
            lastPagerChildCount = -1;
            if (miniPill == null || !miniPill.isAttachedToWindow()) {
                lastSearchMs = 0L;
            }
        }

        @Override
        public boolean onPreDraw() {
            if (!attached) return true;
            if (LiquidGlassTabBar.isActive()) {
                if (!wasLiquidGlassActive) {
                    wasLiquidGlassActive = true;
                    restoreAll();
                }
                return true;
            }
            wasLiquidGlassActive = false;

            try {
                locateAndStyle();
                boolean blocked = isMiniVisualizerBlocked();
                boolean playing = RealtimeAudioAnalyzer.isPlaying();
                if (!blocked && playing) {
                    long now = SystemClock.uptimeMillis();
                    for (int i = 0; i < pages.size(); i++) {
                        View page = pages.get(i);
                        if (page == null || !page.isAttachedToWindow() || !page.isShown()) continue;
                        VisualizerBgDrawable d = drawables.get(page);
                        if (d != null && (wasBlocked || (now - d.lastDrawMs) > WAKE_STALE_MS)) {
                            page.postInvalidateOnAnimation();
                        }
                    }
                }
                wasBlocked = blocked;
            } catch (Throwable t) {
                Log.e(TAG, "onPreDraw failed", t);
            }
            return true;
        }

        private void resolveIds(View view) {
            if (idsResolved || view == null) return;
            idsResolved = true;
            try {
                android.content.Context c = view.getContext();
                String pkg = c.getPackageName();
                idFollowBtn = c.getResources().getIdentifier("footer_follow_button", "id", pkg);
                idLikeBtn = c.getResources().getIdentifier("footer_like_button", "id", pkg);
                idPlayPauseBtn = c.getResources().getIdentifier("footer_play_pause", "id", pkg);
                idFooterControls = c.getResources().getIdentifier("footer_controls", "id", pkg);
                idPlayerRoot = c.getResources().getIdentifier("player_root", "id", pkg);
            } catch (Throwable ignored) {
            }
        }

        private static boolean isViewPagerClass(Class<?> cls) {
            Class<?> c = cls;
            int guard = 0;
            while (c != null && c != Object.class && guard++ < 8) {
                String n = c.getName();
                if (n.contains("ViewPager") || n.contains("TrackPager")) return true;
                c = c.getSuperclass();
            }
            return false;
        }

        private boolean isLandscapeWindow() {
            return bar.getResources().getConfiguration().orientation
                    == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        }

        private boolean hasVisibleMiniPill() {
            for (int i = 0; i < pages.size(); i++) {
                View v = pages.get(i);
                if (v != null && v.isAttachedToWindow() && v.isShown()
                        && v.getAlpha() > 0.08f && v.getWidth() > 0 && v.getHeight() > 0
                        && v.getGlobalVisibleRect(tmpVisRect)) {
                    return true;
                }
            }
            return miniPill != null && miniPill.isAttachedToWindow()
                    && miniPill.isShown() && miniPill.getAlpha() > 0.08f
                    && miniPill.getWidth() > 0 && miniPill.getHeight() > 0
                    && miniPill.getGlobalVisibleRect(tmpVisRect);
        }

        private boolean isMiniVisualizerBlocked() {
            if (isLandscapeWindow()) return !hasVisibleMiniPill();
            if (miniSheet == null || !miniSheet.isShown()) return true;
            View root = bar.getRootView();
            int rootH = root != null ? root.getHeight() : 0;
            return rootH > 0 && miniSheet.getTop() < rootH * 0.45f;
        }

        private int dp(float v) {
            return Math.round(v * density);
        }

        private void locateAndStyle() {
            long now = SystemClock.uptimeMillis();
            if (miniPill == null || !miniPill.isAttachedToWindow()) {
                View alt = pickPageFromPager();
                if (alt != null) miniPill = alt;
            }
            if (miniPill != null && miniPill.isAttachedToWindow()) {
                boolean pagerChanged = miniPager != null && miniPager.isAttachedToWindow()
                        && miniPager.getChildCount() != lastPagerChildCount;
                if (pagerChanged || (now - lastDiscoveryMs) >= DISCOVERY_INTERVAL_MS) {
                    lastDiscoveryMs = now;
                    styleMiniPages();
                }
                refreshTracked();
                return;
            }
            if (now - lastSearchMs < 100L) return;
            lastSearchMs = now;

            View root = bar.getRootView();
            if (root == null) return;
            View content = root.findViewById(android.R.id.content);
            if (content == null) content = root;

            View anchor = findAnchorFast(content);
            if (anchor == null) {
                if (now - lastSlowSearchMs < SLOW_SEARCH_INTERVAL_MS) return;
                lastSlowSearchMs = now;
                anchor = findAnchorSlow(content);
            }
            if (anchor == null) return;

            View pill = (idFooterControls > 0 && anchor.getId() == idFooterControls) ? anchor : null;
            if (pill == null) {
                ViewParent p = anchor.getParent();
                while (p instanceof View) {
                    View pv = (View) p;
                    if (idFooterControls > 0 && pv.getId() == idFooterControls) {
                        pill = pv;
                        break;
                    }
                    int h = pv.getHeight();
                    if (h >= dp(40f) && h <= dp(96f) && pv.getWidth() > dp(200f)) {
                        pill = pv;
                        if (pv.getBackground() != null) break;
                    }
                    if (h > dp(120f)) break;
                    p = pv.getParent();
                }
            }
            if (pill == null || pill == bar) return;

            View sheet = null;
            if (idPlayerRoot > 0) {
                ViewParent sp = pill.getParent();
                for (int d = 0; sp instanceof View && d < 14; d++, sp = sp.getParent()) {
                    if (((View) sp).getId() == idPlayerRoot) {
                        sheet = (View) sp;
                        break;
                    }
                }
            }
            if (sheet == null) {
                sheet = pill;
                ViewParent barParent = bar.getParent();
                ViewParent sp = pill.getParent();
                for (int d = 0; sp instanceof View && d < 12; d++, sp = sp.getParent()) {
                    View sv = (View) sp;
                    if (sv.getParent() == barParent) {
                        sheet = sv;
                        break;
                    }
                    if (sv.getClass().getName().contains("CoordinatorLayout")) break;
                    sheet = sv;
                }
            }

            miniPill = pill;
            miniSheet = sheet;
            lastDiscoveryMs = now;
            styleMiniPages();
            refreshTracked();
        }

        private View findAnchorFast(View content) {
            resolveIds(content);
            View v = idFooterControls > 0 ? content.findViewById(idFooterControls) : null;
            if (v != null && v.isShown()) return v;
            v = idPlayPauseBtn > 0 ? content.findViewById(idPlayPauseBtn) : null;
            if (v != null && v.isShown()) return v;
            v = idLikeBtn > 0 ? content.findViewById(idLikeBtn) : null;
            if (v != null && v.isShown()) return v;
            v = idFollowBtn > 0 ? content.findViewById(idFollowBtn) : null;
            return (v != null && v.isShown()) ? v : null;
        }

        private View findAnchorSlow(View v) {
            if (v == null || v == bar) return null;
            if (v.getClass().getName().endsWith("PlayPauseButton") && v.isShown()) {
                v.getLocationOnScreen(tmpLoc);
                View root = bar.getRootView();
                int rootH = root != null ? root.getHeight() : 0;
                if (rootH > 0 && tmpLoc[1] > rootH * (isLandscapeWindow() ? 0.45f : 0.65f)) return v;
            }
            int id = v.getId();
            if (id != View.NO_ID) {
                try {
                    String name = v.getResources().getResourceEntryName(id);
                    if ("footer_controls".equals(name)
                            || "footer_follow_button".equals(name)
                            || "footer_like_button".equals(name)) {
                        return v;
                    }
                } catch (Throwable ignored) {
                }
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View res = findAnchorSlow(vg.getChildAt(i));
                    if (res != null) return res;
                }
            }
            return null;
        }

        private boolean isPageLike(View c, View ref) {
            return c.getClass() == ref.getClass() && c.getWidth() > 0
                    && Math.abs(c.getHeight() - ref.getHeight()) <= dp(8f)
                    && Math.abs(c.getWidth() - ref.getWidth()) <= dp(24f);
        }

        private View findCapsule(View container, View pill, int depth) {
            if (idFooterControls > 0) {
                View byId = container.findViewById(idFooterControls);
                if (byId != null) return byId;
            }
            if (isPageLike(container, pill)) return container;
            if (depth <= 0 || !(container instanceof ViewGroup)) return null;
            ViewGroup vg = (ViewGroup) container;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View r = findCapsule(vg.getChildAt(i), pill, depth - 1);
                if (r != null) return r;
            }
            return null;
        }

        private void discoverPager(View pill) {
            miniPager = null;
            View cur = pill;
            ViewParent pp = cur.getParent();
            int level = 0;
            while (pp instanceof ViewGroup && level < 10) {
                ViewGroup par = (ViewGroup) pp;
                if (isViewPagerClass(par.getClass())) {
                    miniPager = par;
                    return;
                }
                if (idPlayerRoot > 0 && par.getId() == idPlayerRoot) return;
                cur = par;
                pp = par.getParent();
                level++;
            }
        }

        private boolean sameRow(View a, View b) {
            a.getLocationInWindow(tmpRowA);
            b.getLocationInWindow(tmpRowB);
            return Math.abs(tmpRowA[1] - tmpRowB[1]) <= dp(10f);
        }

        private void scanForPages(View v, View pill, int[] budget) {
            if (budget[0]-- <= 0 || v.getVisibility() == View.GONE) return;
            if (v != pill && ((idFooterControls > 0 && v.getId() == idFooterControls)
                    || (isPageLike(v, pill) && sameRow(v, pill)))) {
                applyWrapper(v);
                return;
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    scanForPages(vg.getChildAt(i), pill, budget);
                }
            }
        }

        private View pickPageFromPager() {
            View root = bar.getRootView();
            float center = root != null ? root.getWidth() * 0.5f : 0f;
            View best = null;
            float bestDist = Float.MAX_VALUE;
            for (int i = 0; i < pages.size(); i++) {
                View v = pages.get(i);
                if (v == null || !v.isAttachedToWindow() || !v.isShown() || v.getWidth() <= 0) continue;
                v.getLocationInWindow(tmpLoc);
                float d = Math.abs(tmpLoc[0] + v.getWidth() * 0.5f - center);
                if (d < bestDist) {
                    bestDist = d;
                    best = v;
                }
            }
            return best;
        }

        private void styleMiniPages() {
            View pill = miniPill;
            if (pill == null) return;
            resolveIds(pill);

            for (int i = pages.size() - 1; i >= 0; i--) {
                View known = pages.get(i);
                if (known == null || !known.isAttachedToWindow()) {
                    pages.remove(i);
                    continue;
                }
                if (known != pill) applyWrapper(known);
            }
            if (miniPager == null || !miniPager.isAttachedToWindow()) discoverPager(pill);
            if (miniPager != null) {
                int count = miniPager.getChildCount();
                lastPagerChildCount = count;
                for (int i = 0; i < count; i++) {
                    View cap = findCapsule(miniPager.getChildAt(i), pill, 5);
                    if (cap != null) applyWrapper(cap);
                }
            } else {
                lastPagerChildCount = -1;
                long now = SystemClock.uptimeMillis();
                if (now - lastPageScanMs > 200L) {
                    lastPageScanMs = now;
                    View scope = miniSheet != null ? miniSheet
                            : (pill.getParent() instanceof View ? (View) pill.getParent() : null);
                    if (scope != null) scanForPages(scope, pill, new int[]{800});
                }
            }
            if (pill.isAttachedToWindow()) applyWrapper(pill);
        }

        private void applyWrapper(View page) {
            if (page == null) return;
            Drawable cur = page.getBackground();
            VisualizerBgDrawable d = drawables.get(page);
            if (d == null) {
                if (cur instanceof VisualizerBgDrawable) return;
                d = new VisualizerBgDrawable(cur, density, blockedCheck);
                drawables.put(page, d);
                page.setBackground(d);
                page.setWillNotDraw(false);
                page.invalidate();
            } else if (cur != d && !(cur instanceof VisualizerBgDrawable)) {
                d.setDrawable(cur);
                page.setBackground(d);
                page.invalidate();
            }
            if (!pages.contains(page)) {
                pages.add(page);
            }
        }

        private void refreshTracked() {
            for (int i = pages.size() - 1; i >= 0; i--) {
                View page = pages.get(i);
                if (page == null || !page.isAttachedToWindow()) {
                    pages.remove(i);
                    continue;
                }
                VisualizerBgDrawable d = drawables.get(page);
                if (d == null) continue;
                Drawable cur = page.getBackground();
                if (cur != d && !(cur instanceof VisualizerBgDrawable)) {
                    d.setDrawable(cur);
                    page.setBackground(d);
                    page.invalidate();
                }
            }
        }

        private void restore(View page) {
            if (page == null) return;
            VisualizerBgDrawable d = drawables.remove(page);
            if (d != null && page.getBackground() == d) {
                Drawable orig = d.getDrawable();
                d.setDrawable(null);
                page.setBackground(orig);
            }
        }

        private void restoreAll() {
            for (int i = 0; i < pages.size(); i++) {
                restore(pages.get(i));
            }
            pages.clear();
        }
    }
}