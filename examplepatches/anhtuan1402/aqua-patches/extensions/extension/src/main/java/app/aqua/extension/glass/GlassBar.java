package app.aqua.extension.glass;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Floating iOS 26 Liquid Glass tab bar for Facebook and Messenger, ported from
 * Prophet1218/Facebook-patches (Lucent / Iris engine):
 * <ul>
 *   <li>Real-time GPU AGSL refraction &amp; color-adapting Fresnel edge light via {@link LensEffect}
 *       on Android 13+ (graceful frosted translucent fallback on older versions).</li>
 *   <li>120fps spring-physics selection capsule with press-to-magnify liquid droplet, {@link HoleDrawable}
 *       cutout, {@link GhostIcons} magnified tab icons, haptic ticks, and outline-to-filled icon morph.</li>
 *   <li>Live Aqua Settings toggle support (suspends &amp; restores the app's native bar cleanly).</li>
 *   <li>Optional scroll-driven auto-hide on Facebook feeds and automatic hiding when Facebook's
 *       slide-out ☰ Menu drawer is open.</li>
 * </ul>
 */
public final class GlassBar implements ViewTreeObserver.OnPreDrawListener {
    private static final String TAG = "AquaGlassBar";
    private static final ExecutorService ICON_IO = Executors.newSingleThreadExecutor();
    // Each bar holds its Activity. A strong map value would keep the weak key alive.
    private static final Map<Activity, WeakReference<GlassBar>> INSTANCES =
        Collections.synchronizedMap(new WeakHashMap<>());
    private static Method scrollOffsetMethod;

    public interface EnabledCheck {
        boolean isEnabled(Activity activity);
    }

    public interface FloatProvider {
        float get(Activity activity);
    }

    /**
     * Attaches the Liquid Glass bar watcher to {@code activity} (safe to call from {@code onCreate}
     * and/or {@code onResume}; idempotent per activity instance).
     */
    public static void attach(
        Activity activity,
        String screen,
        TabSource.Finder finder,
        EnabledCheck enabledCheck,
        boolean autoHideOnScroll,
        boolean hideWhenDrawerOpen,
        boolean startImmediately
    ) {
        attach(
            activity,
            screen,
            finder,
            enabledCheck,
            autoHideOnScroll ? a -> true : null,
            hideWhenDrawerOpen,
            startImmediately
        );
    }

    /**
     * Attaches the Liquid Glass / floating tab bar watcher to {@code activity} with a live
     * auto-hide check (safe to call from {@code onCreate} and/or {@code onResume}; idempotent).
     */
    public static void attach(
        Activity activity,
        String screen,
        TabSource.Finder finder,
        EnabledCheck enabledCheck,
        EnabledCheck autoHideOnScrollCheck,
        boolean hideWhenDrawerOpen,
        boolean startImmediately
    ) {
        attach(
            activity,
            screen,
            finder,
            enabledCheck,
            autoHideOnScrollCheck,
            hideWhenDrawerOpen,
            startImmediately,
            false
        );
    }

    /**
     * Attaches the floating tab bar watcher to {@code activity}. When {@code cleanSurface} is true,
     * renders a crisp opaque Facebook Light/Dark floating pill instead of AGSL Liquid Glass.
     */
    public static void attach(
        Activity activity,
        String screen,
        TabSource.Finder finder,
        EnabledCheck enabledCheck,
        EnabledCheck autoHideOnScrollCheck,
        boolean hideWhenDrawerOpen,
        boolean startImmediately,
        boolean cleanSurface
    ) {
        attach(
            activity,
            screen,
            finder,
            enabledCheck,
            autoHideOnScrollCheck,
            hideWhenDrawerOpen,
            startImmediately,
            a -> cleanSurface
        );
    }

    /**
     * Attaches the floating tab bar watcher to {@code activity} with a live surface style check.
     * When {@code cleanSurfaceCheck} returns true, renders a crisp opaque Facebook Light/Dark
     * floating pill; when false, renders real-time GPU refractive Liquid Glass (API 33+) with a
     * frosted translucent fallback on older Android versions.
     */
    public static void attach(
        Activity activity,
        String screen,
        TabSource.Finder finder,
        EnabledCheck enabledCheck,
        EnabledCheck autoHideOnScrollCheck,
        boolean hideWhenDrawerOpen,
        boolean startImmediately,
        EnabledCheck cleanSurfaceCheck
    ) {
        attach(
            activity,
            screen,
            finder,
            enabledCheck,
            autoHideOnScrollCheck,
            hideWhenDrawerOpen,
            startImmediately,
            cleanSurfaceCheck,
            null
        );
    }

    /**
     * Attaches the floating tab bar watcher to {@code activity} with live surface style and
     * glass tint (0 = clearest, 1 = most frosted) providers.
     */
    public static void attach(
        Activity activity,
        String screen,
        TabSource.Finder finder,
        EnabledCheck enabledCheck,
        EnabledCheck autoHideOnScrollCheck,
        boolean hideWhenDrawerOpen,
        boolean startImmediately,
        EnabledCheck cleanSurfaceCheck,
        FloatProvider tintProvider
    ) {
        attach(
            activity,
            screen,
            finder,
            enabledCheck,
            autoHideOnScrollCheck,
            hideWhenDrawerOpen,
            startImmediately,
            cleanSurfaceCheck,
            tintProvider,
            null,
            null
        );
    }

    /**
     * Attaches the floating tab bar watcher to {@code activity} with live surface style,
     * glass tint, width scale, and height (dp) providers.
     */
    public static void attach(
        Activity activity,
        String screen,
        TabSource.Finder finder,
        EnabledCheck enabledCheck,
        EnabledCheck autoHideOnScrollCheck,
        boolean hideWhenDrawerOpen,
        boolean startImmediately,
        EnabledCheck cleanSurfaceCheck,
        FloatProvider tintProvider,
        FloatProvider widthScaleProvider,
        FloatProvider heightDpProvider
    ) {
        try {
            if (activity == null || !screen.equals(activity.getClass().getName())) return;
            WeakReference<GlassBar> ref = INSTANCES.get(activity);
            GlassBar existing = ref != null ? ref.get() : null;
            if (existing != null) {
                if (startImmediately) {
                    existing.startOnce();
                    existing.revealFromScroll();
                }
                return;
            }
            GlassBar g = new GlassBar(
                activity,
                finder,
                enabledCheck,
                autoHideOnScrollCheck,
                hideWhenDrawerOpen,
                cleanSurfaceCheck,
                tintProvider,
                widthScaleProvider,
                heightDpProvider
            );
            INSTANCES.put(activity, new WeakReference<>(g));

            if (Build.VERSION.SDK_INT >= 29) {
                Api29Lifecycle.register(activity, g);
            }
            if (startImmediately) {
                g.startOnce();
            } else if (Build.VERSION.SDK_INT < 29) {
                Window w = activity.getWindow();
                if (w != null && w.getDecorView() != null) {
                    w.getDecorView().post(g::startOnce);
                }
            }
        } catch (Throwable t) {
            Log.e(TAG, "GlassBar attach failed", t);
        }
    }

    /** Called live when the user toggles Liquid Glass in Aqua Settings. */
    public static void refreshAll() {
        List<WeakReference<GlassBar>> snapshot;
        synchronized (INSTANCES) {
            snapshot = new ArrayList<>(INSTANCES.values());
        }
        for (WeakReference<GlassBar> ref : snapshot) {
            GlassBar g = ref.get();
            if (g == null || g.act.isDestroyed()) continue;
            try {
                if (g.decor != null) {
                    g.decor.post(() -> g.safe(g::onToggleChanged));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private final Activity act;
    private final float d;
    private final TabSource.Finder finder;
    private final EnabledCheck enabledCheck;
    private final EnabledCheck autoHideOnScrollCheck;
    private final boolean hideWhenDrawerOpen;
    private final EnabledCheck cleanSurfaceCheck;
    private final FloatProvider tintProvider;
    private final FloatProvider widthScaleProvider;
    private final FloatProvider heightDpProvider;
    private boolean cleanSurface;

    private boolean started = false;
    private FrameLayout decor;
    private View content;

    private TabSource src;
    private View hiddenView;
    private float barAlpha = 1f;
    private boolean installed = false;
    private boolean failed = false;
    private int lookFrames = 0;
    private int lostFrames = 0;
    private int giveUpFrames = 0;

    // Glass dock hierarchy
    private FrameLayout dock;
    private FrameLayout glassBar;
    private View capsule;
    private LinearLayout items;
    private final List<View> itemViews = new ArrayList<>();
    private final List<ImageView> icons = new ArrayList<>();
    private final List<ImageView> iconsOn = new ArrayList<>();
    private final List<Bitmap> offBmp = new ArrayList<>();
    private final List<Bitmap> onBmp = new ArrayList<>();
    private final List<ImageView> badges = new ArrayList<>();
    private final List<ImageView> halos = new ArrayList<>();
    private final List<Boolean> tinted = new ArrayList<>();
    private HoleDrawable barBg;
    private GradientDrawable barCleanBg;
    private GradientDrawable capFrost;
    private GlassSkin capGlass;
    private LensEffect lens;
    private boolean night = true;
    private int selected = 0;
    private GhostIcons ghostIcons;
    private final int[] cutTmp = new int[2];
    private long nextRefresh = 0L;

    // Auto-hide on scroll state (Facebook)
    private boolean scrollHidden = false;
    private boolean wasNativeSlidAway = false;
    private boolean drawerOpen = false;
    private boolean covered = false;
    private int coverStreak = 0;
    private long lastCoverCheckMs = 0L;
    private long lastDrawerCheckMs = 0L;
    private long lastScrollScanMs = 0L;
    private WeakReference<View> activeScrollableRef;
    private WeakReference<View> lastAnchorChildRef;
    private boolean hasScrollBaseline = false;
    private int lastAnchorTop = 0;
    private int lastScrollOffset = 0;
    private int scrollAccum = 0;

    private GlassBar(
        Activity a,
        TabSource.Finder finder,
        EnabledCheck enabledCheck,
        EnabledCheck autoHideOnScrollCheck,
        boolean hideWhenDrawerOpen,
        EnabledCheck cleanSurfaceCheck,
        FloatProvider tintProvider,
        FloatProvider widthScaleProvider,
        FloatProvider heightDpProvider
    ) {
        this.act = a;
        this.finder = finder;
        this.enabledCheck = enabledCheck;
        this.autoHideOnScrollCheck = autoHideOnScrollCheck;
        this.hideWhenDrawerOpen = hideWhenDrawerOpen;
        this.cleanSurfaceCheck = cleanSurfaceCheck;
        this.tintProvider = tintProvider;
        this.widthScaleProvider = widthScaleProvider;
        this.heightDpProvider = heightDpProvider;
        this.cleanSurface = cleanSurfaceCheck != null && cleanSurfaceCheck.isEnabled(a);
        this.d = a.getResources().getDisplayMetrics().density;
    }

    private int dp(float v) { return Math.round(v * d); }

    private void safe(Runnable r) {
        if (failed) return;
        try {
            r.run();
        } catch (Throwable t) {
            Log.e(TAG, "Glass bar failed, restoring native bar", t);
            restorePermanently();
        }
    }

    void startOnce() {
        if (started) return;
        started = true;
        safe(this::start);
    }

    private void start() {
        Window w = act.getWindow();
        if (w == null) return;
        View rawDecor = w.getDecorView();
        if (!(rawDecor instanceof FrameLayout)) return;
        decor = (FrameLayout) rawDecor;
        content = decor.findViewById(android.R.id.content);
        if (content == null) return;
        decor.getViewTreeObserver().addOnPreDrawListener(this);
    }

    private void onToggleChanged() {
        if (!isEnabledNow()) {
            suspend();
        } else {
            scrollHidden = false;
            resetScrollTracking();
            if (installed && cleanSurface != isCleanSurfaceNow()) {
                suspend();
            }
            if (!installed) {
                lookFrames = 0;
                giveUpFrames = 0;
                tryInstall();
            } else if (dock != null) {
                if (!cleanSurface && lens != null) {
                    lens.setOpticalAppearance(night, d, currentTint());
                }
                applyDockDimensions();
                dock.invalidate();
                updateLens();
            }
        }
    }

    private boolean isEnabledNow() {
        return enabledCheck == null || enabledCheck.isEnabled(act);
    }

    private boolean isCleanSurfaceNow() {
        return cleanSurfaceCheck != null && cleanSurfaceCheck.isEnabled(act);
    }

    private float currentTint() {
        if (tintProvider == null) return 0.15f;
        float t = tintProvider.get(act);
        return Math.max(0f, Math.min(1f, t));
    }

    private boolean isAutoHideOnScrollNow() {
        return autoHideOnScrollCheck != null && autoHideOnScrollCheck.isEnabled(act);
    }

    private void revealFromScroll() {
        scrollHidden = false;
        resetScrollTracking();
    }

    @Override
    public boolean onPreDraw() {
        safe(() -> {
            if (!isEnabledNow()) {
                if (installed) suspend();
                return;
            }
            if (!installed) tryInstall();
            else frame();
        });
        return true;
    }

    // ------------------------------------------------------------------ finding the app's bar

    private final int[] loc = new int[2];
    private final int[] loc2 = new int[2];

    private boolean atBottom(View r) {
        r.getLocationInWindow(loc);
        return (loc[1] + r.getHeight() / 2) * 2 > decor.getHeight();
    }

    private void tryInstall() {
        if (src == null || !src.attached()) {
            if (lookFrames++ % 15 != 0) return;
            src = finder.find(decor);
            if (src == null) {
                if (++giveUpFrames > 400) failed = true;
                return;
            }
        }
        View a = src.anchor();
        if (a.getWidth() == 0 || a.getHeight() == 0 || !a.isShown()) return;
        if (!atBottom(a) || src.count() < 3) return;
        hiddenView = src.hidden();
        barAlpha = hiddenView.getAlpha() > 0f ? hiddenView.getAlpha() : 1f;
        buildGlass();
        fold();
        installed = true;
    }

    private void fold() {
        if (hiddenView != null && hiddenView.getAlpha() != 0f) hiddenView.setAlpha(0f);
        if (src != null) {
            src.keepOutOfWay(d);
            if (src.underNavBar()) openNavBar();
        }
    }

    private void unfold(TabSource s, View h) {
        if (h != null) h.setAlpha(barAlpha);
        if (s != null) s.putBack();
        closeNavBar();
    }

    // ------------------------------------------------------------------ edge-to-edge under nav bar

    private boolean outOfWay = false;
    private boolean navColorSaved = false;
    private int navColor;
    private boolean navContrast;
    private View navStrip;
    private float navStripAlpha = 1f;
    private View column;
    private int columnMargin = -1, columnPadding = -1, columnHeight = Integer.MIN_VALUE;
    private int pagePadding = -1;

    @SuppressWarnings("deprecation")
    private void openNavBar() {
        int nav = navBottom();
        if (nav <= 0) return;
        Window w = act.getWindow();
        if (w == null) return;
        if (!navColorSaved) {
            navColorSaved = true;
            navColor = w.getNavigationBarColor();
            if (Build.VERSION.SDK_INT >= 29) navContrast = w.isNavigationBarContrastEnforced();
        }
        if (w.getNavigationBarColor() != Color.TRANSPARENT) w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29 && w.isNavigationBarContrastEnforced()) {
            w.setNavigationBarContrastEnforced(false);
        }
        if (!(content instanceof ViewGroup)) return;
        ViewGroup page = (ViewGroup) content;
        int slack = dp(2);
        if (navStrip == null || navStrip.getParent() != page) {
            navStrip = null;
            for (int i = 0; i < page.getChildCount(); i++) {
                View c = page.getChildAt(i);
                if (c.getHeight() > 0 && Math.abs(c.getHeight() - nav) <= slack
                    && c.getWidth() >= decor.getWidth() * 0.9f
                    && Math.abs(c.getBottom() - page.getHeight()) <= slack) {
                    navStrip = c;
                    navStripAlpha = c.getAlpha() > 0f ? c.getAlpha() : 1f;
                    break;
                }
            }
        }
        if (navStrip != null && navStrip.getAlpha() != 0f) navStrip.setAlpha(0f);

        View col = null;
        for (View v = src.anchor(); v != null && v.getParent() instanceof View; v = (View) v.getParent()) {
            if (v.getParent() == page) {
                col = v;
                break;
            }
        }
        if (col == null) return;
        if (col != column) {
            closeColumn();
            column = col;
            columnMargin = -1;
            columnPadding = -1;
            columnHeight = Integer.MIN_VALUE;
        }
        ViewGroup.LayoutParams lp = col.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) lp;
            if (m.bottomMargin > 0 && Math.abs(m.bottomMargin - nav) <= slack) {
                if (columnMargin < 0) columnMargin = m.bottomMargin;
                m.bottomMargin = 0;
                col.setLayoutParams(m);
                return;
            }
        }
        if (col.getPaddingBottom() > 0 && Math.abs(col.getPaddingBottom() - nav) <= slack) {
            if (columnPadding < 0) columnPadding = col.getPaddingBottom();
            col.setPadding(col.getPaddingLeft(), col.getPaddingTop(), col.getPaddingRight(), 0);
            return;
        }
        if (page.getPaddingBottom() > 0 && Math.abs(page.getPaddingBottom() - nav) <= slack) {
            if (pagePadding < 0) pagePadding = page.getPaddingBottom();
            page.setPadding(page.getPaddingLeft(), page.getPaddingTop(), page.getPaddingRight(), 0);
            return;
        }
        if (col.isLayoutRequested()) return;
        int gap = page.getHeight() - page.getPaddingBottom() - col.getBottom();
        if (lp != null && gap > 0 && Math.abs(gap - nav) <= slack) {
            if (columnHeight == Integer.MIN_VALUE) columnHeight = lp.height;
            lp.height = col.getHeight() + gap;
            col.setLayoutParams(lp);
        }
    }

    private void closeColumn() {
        if (pagePadding >= 0 && content != null) {
            content.setPadding(content.getPaddingLeft(), content.getPaddingTop(), content.getPaddingRight(), pagePadding);
            pagePadding = -1;
        }
        View col = column;
        if (col == null) return;
        try {
            if (columnMargin >= 0 && col.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) col.getLayoutParams();
                lp.bottomMargin = columnMargin;
                col.setLayoutParams(lp);
            }
            if (columnPadding >= 0) {
                col.setPadding(col.getPaddingLeft(), col.getPaddingTop(), col.getPaddingRight(), columnPadding);
            }
            if (columnHeight != Integer.MIN_VALUE && col.getLayoutParams() != null) {
                col.getLayoutParams().height = columnHeight;
                col.setLayoutParams(col.getLayoutParams());
            }
        } catch (Throwable ignored) {
        }
        column = null;
        columnMargin = -1;
        columnPadding = -1;
        columnHeight = Integer.MIN_VALUE;
    }

    @SuppressWarnings("deprecation")
    private void closeNavBar() {
        try {
            if (navColorSaved) {
                Window w = act.getWindow();
                if (w != null) {
                    w.setNavigationBarColor(navColor);
                    if (Build.VERSION.SDK_INT >= 29) w.setNavigationBarContrastEnforced(navContrast);
                }
                navColorSaved = false;
            }
            if (navStrip != null) navStrip.setAlpha(navStripAlpha);
        } catch (Throwable ignored) {
        }
        navStrip = null;
        closeColumn();
    }

    // ------------------------------------------------------------------ icon extraction & caching

    private static boolean badgeRed(int p) {
        int r = Color.red(p), g = Color.green(p), b = Color.blue(p);
        return r > 170 && r - g > 90 && r - b > 50;
    }

    private static boolean picture(Bitmap bm) {
        return pictureExcluding(bm, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
    }

    /**
     * Returns true when the non-badge pixels of {@code bm} look like a multi-tone photo (e.g.
     * profile avatar) rather than a monochrome tab icon. Excludes the full bounding box of any
     * red notification badge so white digits or white cutout borders inside the badge never
     * fool the luminance variance check into classifying a badged icon as a photo.
     */
    private static boolean pictureExcluding(Bitmap bm, int exL, int exT, int exR, int exB) {
        int w = bm.getWidth(), h = bm.getHeight();
        double sum = 0, sq = 0;
        int n = 0;
        for (int y = 0; y < h; y += 2) {
            for (int x = 0; x < w; x += 2) {
                if (x >= exL && x <= exR && y >= exT && y <= exB) continue;
                int p = bm.getPixel(x, y);
                if (Color.alpha(p) < 220 || badgeRed(p)) continue;
                double lum = 0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p);
                sum += lum;
                sq += lum * lum;
                n++;
            }
        }
        if (n < 20) return false;
        double mean = sum / n;
        return Math.sqrt(Math.max(0, sq / n - mean * mean)) > 32;
    }

    /** Returns {@code [l, t, r, b]} of red badge pixels in {@code bm}, or null if none. */
    private static int[] findBadgeBounds(Bitmap bm) {
        int w = bm.getWidth(), h = bm.getHeight();
        int[] px = new int[w * h];
        bm.getPixels(px, 0, w, 0, 0, w, h);
        int bl = w, bt = h, br = -1, bb = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int p = px[y * w + x];
                if (Color.alpha(p) > 24 && badgeRed(p)) {
                    if (x < bl) bl = x;
                    if (x > br) br = x;
                    if (y < bt) bt = y;
                    if (y > bb) bb = y;
                }
            }
        }
        return br >= bl && bb >= bt ? new int[]{bl, bt, br, bb} : null;
    }

    private static final class SplitIcon {
        final Bitmap icon;
        final Bitmap badge;
        final float badgeWRatio;
        final float badgeHRatio;
        final float offsetXRatio;
        final float offsetYRatio;

        SplitIcon(Bitmap icon, Bitmap badge, float bwRatio, float bhRatio, float oxRatio, float oyRatio) {
            this.icon = icon;
            this.badge = badge;
            this.badgeWRatio = bwRatio;
            this.badgeHRatio = bhRatio;
            this.offsetXRatio = oxRatio;
            this.offsetYRatio = oyRatio;
        }
    }

    private static int badgePadding(int top, int bottom) {
        return Math.max(2, Math.round((bottom - top + 1) * 0.15f));
    }

    private static SplitIcon split(Bitmap bm, boolean night) {
        int w = bm.getWidth(), h = bm.getHeight();
        int[] px = new int[w * h];
        bm.getPixels(px, 0, w, 0, 0, w, h);
        int[] badge = null;
        int bl = w, bt = h, br = -1, bb = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                if (Color.alpha(px[i]) > 24 && badgeRed(px[i])) {
                    if (badge == null) badge = new int[px.length];
                    badge[i] = px[i];
                    px[i] = 0;
                    if (x < bl) bl = x;
                    if (x > br) br = x;
                    if (y < bt) bt = y;
                    if (y > bb) bb = y;
                }
            }
        }
        if (badge == null || br < bl || bb < bt) {
            return new SplitIcon(bm, null, 0f, 0f, 0f, 0f);
        }

        // Follow the circular ends of the badge, including the opaque cutout ring.
        // A rectangular mask also steals strokes from the icon at the lower left.
        int pad = badgePadding(bt, bb);
        float radius = Math.min(br - bl + 1, bb - bt + 1) * 0.5f;
        float left = bl + radius - 0.5f, right = br - radius + 0.5f;
        float cy = (bt + bb) * 0.5f;
        int el = Math.max(0, bl - pad);
        int et = Math.max(0, bt - pad);
        int er = Math.min(w - 1, br + pad);
        int eb = Math.min(h - 1, bb + pad);
        int fbl = bl, fbt = bt, fbr = br, fbb = bb;
        for (int y = et; y <= eb; y++) {
            for (int x = el; x <= er; x++) {
                int i = y * w + x;
                int p = px[i];
                if (p == 0) continue;
                float dx = Math.max(0f, Math.max(left - x, x - right));
                float dy = y - cy;
                float distanceSq = dx * dx + dy * dy;
                boolean rim = Color.alpha(p) < 180 || (night
                    ? Color.red(p) < 65 && Color.green(p) < 65 && Color.blue(p) < 65
                    : Color.red(p) > 200 && Color.green(p) > 200 && Color.blue(p) > 200);
                float limit = rim ? radius + pad : radius;
                if (distanceSq <= limit * limit) {
                    badge[i] = p;
                    px[i] = 0;
                    if (x < fbl) fbl = x;
                    if (x > fbr) fbr = x;
                    if (y < fbt) fbt = y;
                    if (y > fbb) fbb = y;
                }
            }
        }

        // Discard tiny disconnected badge/shadow specks so FIT_CENTER scales the true icon to full size.
        pruneTinyComponents(px, w, h, 96);

        // Tightly re-crop the icon without the protruding badge or faint shadow pixels so FIT_CENTER keeps full size.
        int il = w, it = h, ir = -1, ib = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (Color.alpha(px[y * w + x]) > 96) {
                    if (x < il) il = x;
                    if (x > ir) ir = x;
                    if (y < it) it = y;
                    if (y > ib) ib = y;
                }
            }
        }
        Bitmap rawIcon = Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888);
        Bitmap rawBadge = Bitmap.createBitmap(badge, w, h, Bitmap.Config.ARGB_8888);
        if (ir < il || ib < it) {
            return new SplitIcon(rawIcon, rawBadge, 1f, 1f, 0f, 0f);
        }

        int iw = ir - il + 1;
        int ih = ib - it + 1;
        int bw = fbr - fbl + 1;
        int bh = fbb - fbt + 1;
        Bitmap croppedIcon = Bitmap.createBitmap(rawIcon, il, it, iw, ih);
        Bitmap croppedBadge = Bitmap.createBitmap(rawBadge, fbl, fbt, bw, bh);
        if (croppedIcon != rawIcon) rawIcon.recycle();
        if (croppedBadge != rawBadge) rawBadge.recycle();

        float iconMax = Math.max(1f, Math.max(iw, ih));
        float icx = (il + ir) * 0.5f;
        float icy = (it + ib) * 0.5f;
        float bcx = (fbl + fbr) * 0.5f;
        float bcy = (fbt + fbb) * 0.5f;
        return new SplitIcon(
            croppedIcon,
            croppedBadge,
            bw / iconMax,
            bh / iconMax,
            (bcx - icx) / iconMax,
            (bcy - icy) / iconMax
        );
    }

    /**
     * Zeroes out small disconnected pixel islands (e.g. badge ring/shadow remnants) whose area
     * is less than 8% of the largest connected component in {@code px}.
     */
    private static void pruneTinyComponents(int[] px, int w, int h, int alphaThreshold) {
        int n = w * h;
        int[] compId = new int[n];
        int[] compSize = new int[64];
        int[] queue = new int[n];
        int count = 0;
        int maxComp = 0;

        for (int start = 0; start < n; start++) {
            if (compId[start] != 0 || Color.alpha(px[start]) <= alphaThreshold) continue;
            if (count + 1 >= compSize.length) break;
            int id = ++count;
            int head = 0, tail = 0;
            queue[tail++] = start;
            compId[start] = id;
            while (head < tail) {
                int idx = queue[head++];
                int x = idx % w;
                int y = idx / w;
                for (int dy = -1; dy <= 1; dy++) {
                    int ny = y + dy;
                    if (ny < 0 || ny >= h) continue;
                    int row = ny * w;
                    for (int dx = -1; dx <= 1; dx++) {
                        int nx = x + dx;
                        if (nx < 0 || nx >= w) continue;
                        int ni = row + nx;
                        if (compId[ni] == 0 && Color.alpha(px[ni]) > alphaThreshold) {
                            compId[ni] = id;
                            queue[tail++] = ni;
                        }
                    }
                }
            }
            compSize[id] = tail;
            if (tail > maxComp) maxComp = tail;
        }

        if (count <= 1 || maxComp <= 0) return;
        int minKeep = Math.max(8, Math.round(maxComp * 0.08f));
        for (int i = 0; i < n; i++) {
            int id = compId[i];
            if (id > 0 && compSize[id] < minKeep) {
                px[i] = 0;
            }
        }
    }

    private boolean darkFromIcons(List<Bitmap> shots) {
        double sum = 0;
        int n = 0;
        for (int k = 0; k < shots.size(); k++) {
            if (k == selected) continue;
            Bitmap bm = shots.get(k);
            if (picture(bm)) continue;
            for (int y = 0; y < bm.getHeight(); y += 2) {
                for (int x = 0; x < bm.getWidth(); x += 2) {
                    int p = bm.getPixel(x, y);
                    if (Color.alpha(p) < 200 || badgeRed(p)) continue;
                    sum += 0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p);
                    n++;
                }
            }
        }
        if (n == 0) {
            int ui = act.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            return ui == Configuration.UI_MODE_NIGHT_YES;
        }
        return sum / n > 128;
    }

    private void refreshIcons() {
        if (icons.size() != src.count()) return;
        int sel = src.selected();
        List<Bitmap> shots = new ArrayList<>(src.count());
        for (int i = 0; i < src.count(); i++) {
            Bitmap bm = src.snapshot(i);
            shots.add(bm != null ? bm : Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888));
            if (bm != null) setIcon(i, bm, i == sel);
        }
        boolean nowNight = darkFromIcons(shots);
        if (nowNight != night) {
            night = nowNight;
            if (cleanSurface) {
                applyCleanPalette();
            } else {
                if (capFrost != null) {
                    capFrost.setColor(night ? 0x2E4E9BFF : 0x1A0866FF);
                }
                if (capGlass != null) {
                    capGlass.setContentColor(night ? Color.WHITE : Color.argb(200, 255, 255, 255));
                }
                if (lens != null) {
                    lens.setOpticalAppearance(night, d, currentTint());
                    updateLens();
                } else if (glassBar != null) {
                    barBg = new HoleDrawable(GlassSkin.forSurface(d, night, false));
                    glassBar.setBackground(barBg);
                }
            }
        }
        visuals();
    }

    private void applyCleanPalette() {
        if (barCleanBg != null) {
            barCleanBg.setColor(night ? 0xFF242526 : 0xFFFFFFFF);
            barCleanBg.setStroke(Math.max(1, dp(1)), night ? 0x2BFFFFFF : 0x1A000000);
        }
        if (capFrost != null) {
            capFrost.setColor(night ? 0x294E9BFF : 0x180866FF);
        }
    }

    private void setIcon(int i, Bitmap bm, boolean on) {
        int[] bBounds = findBadgeBounds(bm);
        int pad = bBounds == null ? 0 : badgePadding(bBounds[1], bBounds[3]);
        boolean pic = bBounds != null
            ? pictureExcluding(bm, bBounds[0] - pad, bBounds[1] - pad, bBounds[2] + pad, bBounds[3] + pad)
            : picture(bm);
        SplitIcon parts = pic ? new SplitIcon(bm, null, 0f, 0f, 0f, 0f) : split(bm, night);
        Bitmap had = on ? onBmp.get(i) : offBmp.get(i);
        if (on) onBmp.set(i, parts.icon);
        else offBmp.set(i, parts.icon);
        if (had == null || !had.sameAs(parts.icon)) saveForm(i, parts.icon, on);
        showForms(i, parts, pic, true);
    }

    private void showForms(int i, SplitIcon parts, boolean pic, boolean updateBadge) {
        Bitmap off = offBmp.get(i) != null ? offBmp.get(i) : parts.icon;
        Bitmap onb = onBmp.get(i) != null ? onBmp.get(i) : parts.icon;
        ImageView iv = icons.get(i);
        ImageView ivOn = iconsOn.get(i);
        ImageView halo = halos.get(i);
        ImageView badge = badges.get(i);
        iv.setImageDrawable(new BitmapDrawable(act.getResources(), off));
        ivOn.setImageDrawable(new BitmapDrawable(act.getResources(), onb));
        halo.setImageDrawable(new BitmapDrawable(act.getResources(), onb));
        tinted.set(i, !pic);
        int size = iconSizePx(pic);
        for (View v : new View[]{iv, ivOn, halo}) {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp.width != size || lp.height != size) {
                lp.width = size;
                lp.height = size;
                v.setLayoutParams(lp);
            }
        }
        if (updateBadge) {
            if (parts.badge != null) {
                badge.setImageDrawable(new BitmapDrawable(act.getResources(), parts.badge));
                float bw = size * parts.badgeWRatio;
                float bh = size * parts.badgeHRatio;
                float cap = Math.min(1f, Math.min((size * 1.15f) / Math.max(1f, bw), (size * 0.78f) / Math.max(1f, bh)));
                int bwPx = Math.max(1, Math.round(bw * cap));
                int bhPx = Math.max(1, Math.round(bh * cap));
                ViewGroup.LayoutParams blp = badge.getLayoutParams();
                if (blp.width != bwPx || blp.height != bhPx) {
                    blp.width = bwPx;
                    blp.height = bhPx;
                    badge.setLayoutParams(blp);
                }
                badge.setTranslationX(size * parts.offsetXRatio);
                badge.setTranslationY(size * parts.offsetYRatio);
                badge.setVisibility(View.VISIBLE);
            } else {
                badge.setImageDrawable(null);
                badge.setTranslationX(0f);
                badge.setTranslationY(0f);
                badge.setVisibility(View.GONE);
            }
        }
    }

    private File formFile(int i, boolean on) {
        String name = act.getPackageName() + "_" + src.name(i)
            + "_" + (night ? "d" : "l") + "_" + (on ? "on" : "off") + "_v4.png";
        File dir = new File(act.getCacheDir(), "aquaglass_icons");
        if (!dir.isDirectory()) dir.mkdirs();
        return new File(dir, name);
    }

    private void saveForm(int i, Bitmap bm, boolean on) {
        try {
            File target = formFile(i, on);
            Bitmap copy = bm.copy(Bitmap.Config.ARGB_8888, false);
            if (copy == null) return;
            ICON_IO.execute(() -> {
                try (FileOutputStream out = new FileOutputStream(target)) {
                    copy.compress(Bitmap.CompressFormat.PNG, 100, out);
                } catch (Throwable ignored) {
                } finally {
                    copy.recycle();
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private void loadMissingForm(int i) {
        try {
            boolean on = onBmp.get(i) == null;
            if (!on && offBmp.get(i) != null) return;
            File f = formFile(i, on);
            if (!f.isFile()) return;
            Bitmap bm = BitmapFactory.decodeFile(f.getPath());
            if (bm == null) return;
            bm = TabSource.crop(bm.copy(Bitmap.Config.ARGB_8888, false));
            if (on) onBmp.set(i, bm);
            else offBmp.set(i, bm);
            Bitmap other = on ? offBmp.get(i) : onBmp.get(i);
            showForms(i, new SplitIcon(other, null, 0f, 0f, 0f, 0f), !tinted.get(i), false);
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ building the glass bar

    private void buildGlass() {
        cleanSurface = isCleanSurfaceNow();
        selected = src.selected();
        if (selected < 0) selected = 0;
        List<Bitmap> shots = new ArrayList<>();
        for (int i = 0; i < src.count(); i++) {
            Bitmap bm = src.snapshot(i);
            shots.add(bm != null ? bm : Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888));
        }
        night = darkFromIcons(shots);

        boolean lensOn = !cleanSurface && Build.VERSION.SDK_INT >= 33;
        if (lensOn) {
            try {
                lens = new LensEffect(content, true);
                lens.setOpticalAppearance(night, d, currentTint());
            } catch (Throwable t) {
                lens = null;
                lensOn = false;
            }
        }

        dock = new FrameLayout(act);
        dock.setClipChildren(false);
        dock.setClipToPadding(false);
        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(
            computeDockWidth(src.count()), dockHeight(), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        dlp.bottomMargin = dockBottomMargin();
        decor.addView(dock, dlp);

        glassBar = new FrameLayout(act);
        glassBar.setClipChildren(false);
        if (cleanSurface) {
            barCleanBg = new GradientDrawable();
            barCleanBg.setShape(GradientDrawable.RECTANGLE);
            barCleanBg.setCornerRadius(dp(100));
            barBg = null;
            glassBar.setBackground(barCleanBg);
            glassBar.setElevation(dp(6));
        } else if (lensOn) {
            barCleanBg = null;
            barBg = null;
            glassBar.setBackground(null);
        } else {
            barCleanBg = null;
            barBg = new HoleDrawable(GlassSkin.forSurface(d, night, false));
            glassBar.setBackground(barBg);
        }
        dock.addView(glassBar, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        capsule = new View(act);
        capFrost = new GradientDrawable();
        capFrost.setCornerRadius(dp(100));
        capFrost.setColor(night ? 0x2E4E9BFF : 0x1A0866FF);
        capGlass = new GlassSkin(d);
        capGlass.setTint(0.12f, null);
        capGlass.setRim(true);
        capGlass.setContentColor(night ? Color.WHITE : Color.argb(200, 255, 255, 255));
        capGlass.setAlpha(0);
        if (cleanSurface) {
            applyCleanPalette();
            capsule.setBackground(capFrost);
        } else {
            capsule.setBackground(new LayerDrawable(new Drawable[]{capFrost, capGlass}));
        }
        glassBar.addView(capsule, new FrameLayout.LayoutParams(0, dp(capsuleHeightDp()), Gravity.CENTER_VERTICAL));
        capsule.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (!capLayout) safe(this::layoutCapsule);
        });

        items = new LinearLayout(act);
        items.setOrientation(LinearLayout.HORIZONTAL);
        items.setClipChildren(false);
        items.setClipToPadding(false);
        int padX = dockPadX();
        items.setPadding(padX, 0, padX, 0);
        glassBar.addView(items, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        int initIconSize = iconSizePx(false);
        for (int i = 0; i < src.count(); i++) {
            FrameLayout item = new FrameLayout(act);
            item.setClipChildren(false);
            ImageView halo = new ImageView(act);
            halo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            halo.setAlpha(0f);
            if (!cleanSurface && Build.VERSION.SDK_INT >= 31) {
                Api31Blur.applyBlur(halo, 4.5f * d);
            }
            item.addView(halo, new FrameLayout.LayoutParams(initIconSize, initIconSize, Gravity.CENTER));
            ImageView iv = new ImageView(act);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            item.addView(iv, new FrameLayout.LayoutParams(initIconSize, initIconSize, Gravity.CENTER));
            ImageView ivOn = new ImageView(act);
            ivOn.setScaleType(ImageView.ScaleType.FIT_CENTER);
            ivOn.setAlpha(0f);
            item.addView(ivOn, new FrameLayout.LayoutParams(initIconSize, initIconSize, Gravity.CENTER));
            ImageView badge = new ImageView(act);
            badge.setScaleType(ImageView.ScaleType.FIT_CENTER);
            badge.setVisibility(View.GONE);
            item.addView(badge, new FrameLayout.LayoutParams(initIconSize, initIconSize, Gravity.CENTER));
            items.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            itemViews.add(item);
            icons.add(iv);
            iconsOn.add(ivOn);
            offBmp.add(null);
            onBmp.add(null);
            halos.add(halo);
            badges.add(badge);
            tinted.add(true);
            setIcon(i, shots.get(i), i == selected);
            loadMissingForm(i);
        }

        if (!cleanSurface) {
            ghostIcons = new GhostIcons(act);
            List<View> ghosts = new ArrayList<>();
            for (int i = 0; i < icons.size(); i++) {
                ghosts.add(icons.get(i));
                ghosts.add(iconsOn.get(i));
                ghosts.add(badges.get(i));
            }
            ghostIcons.icons = ghosts;
            glassBar.addView(ghostIcons, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));
        } else {
            ghostIcons = null;
        }

        items.setOnTouchListener((v, ev) -> {
            final boolean[] res = {true};
            safe(() -> res[0] = onTouch(ev));
            return res[0];
        });
        nextRefresh = SystemClock.uptimeMillis() + 2000;
        dock.post(() -> safe(() -> placeCapsule(false)));
    }

    private float currentWidthScale() {
        if (widthScaleProvider == null) return 1f;
        float s = widthScaleProvider.get(act);
        return Math.max(0.75f, Math.min(1.20f, s));
    }

    private float currentHeightDp() {
        if (heightDpProvider == null) return 54f;
        float h = heightDpProvider.get(act);
        return Math.max(42f, Math.min(68f, h));
    }

    private int dockHeight() { return dp(currentHeightDp()); }

    private float capsuleHeightDp() { return Math.max(32f, currentHeightDp() - 12f); }

    private int iconSizePx(boolean pic) {
        return dp(pic ? 26 : 24);
    }

    private int dockPadX() { return dp(6); }

    private int dockBottomMargin() {
        int nav = navBottom();
        return nav > 0 ? nav + dp(8) : dp(14);
    }

    private int computeDockWidth(int tabCount) {
        int count = Math.max(1, tabCount);
        float perTabDp;
        if (count <= 3) perTabDp = 68f;
        else if (count == 4) perTabDp = 64f;
        else if (count == 5) perTabDp = 62f;
        else perTabDp = 54f;
        int desired = Math.round(count * perTabDp * d * currentWidthScale()) + dockPadX() * 2;
        int decorW = decor != null ? decor.getWidth() : 0;
        if (decorW > 0) {
            int sideMargin = currentWidthScale() > 1f ? dp(16) : dp(40);
            int maxW = Math.max(dp(180), decorW - sideMargin);
            return Math.max(dp(180), Math.min(desired, maxW));
        }
        return Math.max(dp(180), desired);
    }

    private void applyDockDimensions() {
        if (dock == null) return;
        FrameLayout.LayoutParams dlp = (FrameLayout.LayoutParams) dock.getLayoutParams();
        int targetW = computeDockWidth(count());
        int targetH = dockHeight();
        int bm = dockBottomMargin();
        if (dlp.bottomMargin != bm || dlp.width != targetW || dlp.height != targetH) {
            dlp.bottomMargin = bm;
            dlp.width = targetW;
            dlp.height = targetH;
            dock.setLayoutParams(dlp);
        }
        if (capsule != null) {
            int targetCapH = dp(capsuleHeightDp());
            ViewGroup.LayoutParams clp = capsule.getLayoutParams();
            if (clp != null && clp.height != targetCapH) {
                clp.height = targetCapH;
                capsule.setLayoutParams(clp);
            }
        }
    }

    @SuppressWarnings("deprecation")
    private int navBottom() {
        WindowInsets in = decor.getRootWindowInsets();
        if (in == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) return in.getInsets(WindowInsets.Type.navigationBars()).bottom;
        return in.getSystemWindowInsetBottom();
    }

    private boolean imeOpen() {
        WindowInsets in = decor.getRootWindowInsets();
        return in != null && Build.VERSION.SDK_INT >= 30 && in.isVisible(WindowInsets.Type.ime());
    }

    // ------------------------------------------------------------------ per-frame sync

    // Fragment callbacks and pre-draw both run on the UI thread. A destroyed
    // viewer must not retain its Activity, even across configuration changes.
    private static final WeakHashMap<View, Boolean> viewers = new WeakHashMap<>();
    private final Rect viewerBounds = new Rect();

    public static void trackViewer(View view) {
        if (view != null) viewers.put(view, Boolean.TRUE);
    }

    private boolean viewerCoversDock() {
        if (viewers.isEmpty()) return false;
        int width = decor.getWidth();
        int height = decor.getHeight();
        int centerY = height - dockBottomMargin() - dp(23);
        for (View view : viewers.keySet()) {
            if (view == null || !view.isShown() || view.getRootView() != decor.getRootView()
                    || !view.getGlobalVisibleRect(viewerBounds)) continue;
            if (viewerBounds.width() < width * 0.8f || viewerBounds.height() < height * 0.7f
                    || !viewerBounds.contains(width / 2, centerY)) continue;
            View parent = view;
            while (parent.getAlpha() > 0.01f) {
                if (!(parent.getParent() instanceof View)) return true;
                parent = (View) parent.getParent();
            }
        }
        return false;
    }

    private void frame() {
        if (src == null || !src.attached()) {
            if (!rebind()) {
                hideDock();
                return;
            }
        }
        View row = src.anchor();
        if (!atBottom(row) && row.getTranslationY() == 0f && row.isShown()) {
            if (hiddenView.getAlpha() == 0f) unfold(src, hiddenView);
            hideDock();
            return;
        }

        long now = SystemClock.uptimeMillis();
        if (hideWhenDrawerOpen && now - lastDrawerCheckMs >= 140L) {
            lastDrawerCheckMs = now;
            drawerOpen = hasVisibleDrawerCloseButton(content, 0);
        }

        row.getLocationInWindow(loc);
        boolean onScreen = loc[1] + row.getHeight() * 0.5f < decor.getHeight() - dp(2);
        boolean nativeSlidAway = !onScreen && row.isShown() && row.getTranslationY() > dp(2);
        boolean keepMounted = row.isShown() && (onScreen || nativeSlidAway) && !imeOpen() && !drawerOpen;
        boolean appBarActive = row.isShown() && onScreen && !imeOpen() && !drawerOpen;

        if (wasNativeSlidAway && !nativeSlidAway) {
            scrollHidden = false;
            resetScrollTracking();
        }
        wasNativeSlidAway = nativeSlidAway;

        if (keepMounted) {
            fold();
            outOfWay = true;
            boolean autoHideNow = isAutoHideOnScrollNow();
            if (appBarActive && autoHideNow && pressP < 0.01f && !dragging) {
                updateAutoHideOnScroll(now);
            } else if (!autoHideNow) {
                scrollHidden = false;
                resetScrollTracking();
            }
        } else {
            if (hiddenView != null && hiddenView.getAlpha() != 0f) hiddenView.setAlpha(0f);
            if (outOfWay && !drawerOpen) {
                outOfWay = false;
                src.putBack();
                closeNavBar();
            }
            scrollHidden = false;
            resetScrollTracking();
        }

        if (appBarActive && viewerCoversDock()) {
            hideDock();
            return;
        }
        if (appBarActive) {
            if (now - lastCoverCheckMs >= 120L) {
                lastCoverCheckMs = now;
                coverStreak = isCoveredByOverlay(row) ? coverStreak + 1 : 0;
                covered = coverStreak >= 2;
            }
        } else {
            covered = false;
            coverStreak = 0;
        }

        boolean shouldShowDock = appBarActive && !scrollHidden && !covered;
        float target = shouldShowDock ? 1f : 0f;
        if (dock.getTag() == null || (Float) dock.getTag() != target) {
            dock.setTag(target);
            dock.animate().cancel();
            if (shouldShowDock) {
                dock.setVisibility(View.VISIBLE);
                dock.animate().alpha(1f).translationY(0f).setDuration(240).start();
            } else {
                dock.animate().alpha(0f).translationY(dp(84)).setDuration(180)
                    .withEndAction(() -> {
                        if (dock != null && dock.getTag() != null && (Float) dock.getTag() == 0f) {
                            dock.setVisibility(View.GONE);
                        }
                    }).start();
            }
        }

        applyDockDimensions();

        if (pressTarget == 0f && !dragging) {
            int s = src.selected();
            if (s >= 0 && s != selected) {
                selected = s;
                scrollHidden = false;
                resetScrollTracking();
                placeCapsule(true);
                nextRefresh = Math.min(nextRefresh, now + 600);
            }
        }
        if (now >= nextRefresh && pressP < 0.01f && shouldShowDock) {
            nextRefresh = now + 2500;
            refreshIcons();
        }
        if (dock.getWidth() > 0) {
            ViewGroup.LayoutParams il = items.getLayoutParams();
            if (il.width != ViewGroup.LayoutParams.MATCH_PARENT) {
                il.width = ViewGroup.LayoutParams.MATCH_PARENT;
                items.setLayoutParams(il);
            }
            layoutCapsule();
        }
        updateLens();
    }

    /**
     * True when something clickable (a bottom sheet, a popup panel, ...) is drawn above the app's
     * own tab bar, i.e. the app itself would have let it cover its bar. The glass dock lives on
     * top of everything, so without this it would swallow taps meant for the bottom of such sheets
     * (e.g. "View profile" at the bottom of a group-member sheet).
     */
    private boolean isCoveredByOverlay(View anchor) {
        if (decor == null || anchor == null) return false;
        int[] a = new int[2];
        anchor.getLocationOnScreen(a);
        int ax = a[0] + anchor.getWidth() / 2;
        int ay = a[1] + anchor.getHeight() / 2;
        int[] o = new int[2];
        decor.getLocationOnScreen(o);
        int dx = o[0] + decor.getWidth() / 2;
        int dy = o[1] + decor.getHeight() - dockBottomMargin() - dp(23);

        View child = anchor;
        while (child.getParent() instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) child.getParent();
            int idx = g.indexOfChild(child);
            for (int i = g.getChildCount() - 1; i > idx; i--) {
                View s = g.getChildAt(i);
                if (s == dock || s == null) continue;
                if (interceptsAt(s, ax, ay, 0) && interceptsAt(s, dx, dy, 0)) return true;
            }
            if (g == decor) break;
            child = g;
        }
        return false;
    }

    private boolean interceptsAt(View v, int x, int y, int depth) {
        if (v == null || depth > 12 || v.getVisibility() != View.VISIBLE || v.getAlpha() < 0.05f) return false;
        if (v.getWidth() <= 0 || v.getHeight() <= 0) return false;
        int[] p = new int[2];
        v.getLocationOnScreen(p);
        if (x < p[0] || x >= p[0] + v.getWidth() || y < p[1] || y >= p[1] + v.getHeight()) return false;
        if (v.isClickable() || v.isLongClickable()) return true;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = g.getChildCount() - 1; i >= 0; i--) {
                if (interceptsAt(g.getChildAt(i), x, y, depth + 1)) return true;
            }
        }
        return false;
    }

    private void hideDock() {
        if (dock != null && dock.getVisibility() != View.GONE) {
            dock.animate().cancel();
            dock.setVisibility(View.GONE);
            dock.setTag(0f);
        }
        updateLens();
    }

    private boolean rebind() {
        if (lostFrames++ % 15 != 0) return false;
        TabSource ns = finder.find(decor);
        if (ns == null) return false;
        View a = ns.anchor();
        if (a.getWidth() == 0 || a.getHeight() == 0 || ns.count() < 3) return false;
        View nh = ns.hidden();
        if (hiddenView != null && nh != hiddenView) unfold(src, hiddenView);
        if (ns.count() != itemViews.size()) {
            removeGlass();
            installed = false;
            src = ns;
            return false;
        }
        lostFrames = 0;
        src = ns;
        hiddenView = nh;
        barAlpha = nh.getAlpha() > 0f ? nh.getAlpha() : 1f;
        fold();
        nextRefresh = 0L;
        return true;
    }

    // ------------------------------------------------------------------ auto-hide on scroll (Facebook)

    private void resetScrollTracking() {
        hasScrollBaseline = false;
        lastAnchorChildRef = null;
        lastAnchorTop = 0;
        lastScrollOffset = 0;
        scrollAccum = 0;
    }

    private void updateAutoHideOnScroll(long now) {
        if (content == null) return;
        int screenW = decor.getWidth();
        int screenH = decor.getHeight();
        if (screenW <= 0 || screenH <= 0) return;

        View scrollable = activeScrollableRef != null ? activeScrollableRef.get() : null;
        boolean needRescan = scrollable == null
            || !scrollable.isAttachedToWindow()
            || !scrollable.isShown()
            || (now - lastScrollScanMs >= 450L);

        if (!needRescan) {
            scrollable.getLocationOnScreen(loc2);
            if (loc2[0] < -screenW / 3 || loc2[0] > (screenW * 2) / 3) {
                needRescan = true;
            }
        }
        if (needRescan) {
            lastScrollScanMs = now;
            View found = findActiveVerticalScrollable(content, screenW, screenH, loc2, 0);
            if (found != scrollable) {
                activeScrollableRef = found != null ? new WeakReference<>(found) : null;
                resetScrollTracking();
                scrollable = found;
            }
        }
        if (scrollable == null) {
            scrollHidden = false;
            return;
        }
        if (!scrollable.canScrollVertically(-1)) {
            scrollAccum = 0;
            syncScrollBaseline(scrollable);
            scrollHidden = false;
            return;
        }

        int dy = measureScrollDelta(scrollable, dp(220));
        if (dy == 0) return;

        if ((dy > 0 && scrollAccum < 0) || (dy < 0 && scrollAccum > 0)) {
            scrollAccum = dy;
        } else {
            scrollAccum += dy;
        }

        if (scrollAccum >= dp(18) && !scrollHidden) {
            scrollAccum = 0;
            scrollHidden = true;
        } else if (scrollAccum <= -dp(10) && scrollHidden) {
            scrollAccum = 0;
            scrollHidden = false;
        }
    }

    private void syncScrollBaseline(View scrollable) {
        lastScrollOffset = readScrollOffset(scrollable);
        View anchor = firstVisibleChild(scrollable);
        lastAnchorChildRef = anchor != null ? new WeakReference<>(anchor) : null;
        lastAnchorTop = anchor != null ? anchor.getTop() : 0;
        hasScrollBaseline = true;
    }

    private int measureScrollDelta(View scrollable, int maxSaneStepPx) {
        int curOffset = readScrollOffset(scrollable);
        View anchor = firstVisibleChild(scrollable);
        int curAnchorTop = anchor != null ? anchor.getTop() : 0;

        if (!hasScrollBaseline) {
            lastScrollOffset = curOffset;
            lastAnchorChildRef = anchor != null ? new WeakReference<>(anchor) : null;
            lastAnchorTop = curAnchorTop;
            hasScrollBaseline = true;
            return 0;
        }

        int dy;
        View prevAnchor = lastAnchorChildRef != null ? lastAnchorChildRef.get() : null;
        if (anchor != null && anchor == prevAnchor) {
            dy = lastAnchorTop - curAnchorTop;
        } else {
            dy = curOffset - lastScrollOffset;
            if (Math.abs(dy) > maxSaneStepPx) dy = 0;
        }

        lastScrollOffset = curOffset;
        lastAnchorChildRef = anchor != null ? new WeakReference<>(anchor) : null;
        lastAnchorTop = curAnchorTop;
        return dy;
    }

    private static View firstVisibleChild(View scrollable) {
        if (!(scrollable instanceof ViewGroup)) return null;
        ViewGroup vg = (ViewGroup) scrollable;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c != null && c.getVisibility() == View.VISIBLE && c.getHeight() > 0) {
                return c;
            }
        }
        return null;
    }

    private static View findActiveVerticalScrollable(
        View node,
        int screenW,
        int screenH,
        int[] locBuf,
        int depth
    ) {
        if (node == null || depth > 32 || !node.isShown()) return null;
        int w = node.getWidth();
        int h = node.getHeight();
        if (w < screenW / 2 || h < screenH / 3) return null;

        node.getLocationOnScreen(locBuf);
        if (locBuf[0] < -w / 3 || locBuf[0] > (screenW * 2) / 3) return null;

        boolean isCandidate = TabSource.isVerticalList(node);
        if (isCandidate && (node.canScrollVertically(1) || node.canScrollVertically(-1))) {
            return node;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View hit = findActiveVerticalScrollable(vg.getChildAt(i), screenW, screenH, locBuf, depth + 1);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static int readScrollOffset(View view) {
        try {
            if (scrollOffsetMethod == null) {
                scrollOffsetMethod = View.class.getDeclaredMethod("computeVerticalScrollOffset");
                scrollOffsetMethod.setAccessible(true);
            }
            Object result = scrollOffsetMethod.invoke(view);
            return result instanceof Integer ? (Integer) result : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static boolean hasVisibleDrawerCloseButton(View view, int depth) {
        if (view == null || depth > 14 || view.getVisibility() != View.VISIBLE) return false;
        CharSequence cd = view.getContentDescription();
        if (cd != null && view.getWidth() > 0 && view.getHeight() > 0) {
            String s = cd.toString().trim().toLowerCase(Locale.ROOT);
            if (s.startsWith("đóng menu") || s.startsWith("close menu")) {
                return true;
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasVisibleDrawerCloseButton(vg.getChildAt(i), depth + 1)) return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------ LensEffect sync

    private final RectF tmp = new RectF();

    private void rectOf(View v, RectF out) {
        v.getLocationInWindow(loc);
        content.getLocationInWindow(loc2);
        float l = loc[0] - loc2[0], t = loc[1] - loc2[1];
        out.set(l, t, l + v.getWidth() * v.getScaleX(), t + v.getHeight() * v.getScaleY());
    }

    private void updateLens() {
        LensEffect l = lens;
        if (l == null || dock == null) return;
        boolean on = dock.getVisibility() == View.VISIBLE && dock.getAlpha() > 0.02f;
        if (on && pressP > 0.01f && capsule.getWidth() > 0) {
            float st = Math.max(0f, Math.min(1f, pressP * 1.4f));
            l.setSlot0Lens(st);
            rectOf(capsule, tmp);
            l.setSlot(0, tmp.left, tmp.top, tmp.right, tmp.bottom, tmp.height() / 2f, 2 * d * (1f - st), st * dock.getAlpha(), 0f);
        } else {
            l.clearSlot(0);
        }
        if (on && glassBar.getWidth() > 0) {
            rectOf(glassBar, tmp);
            l.setSlot(2, tmp.left, tmp.top, tmp.right, tmp.bottom, tmp.height() / 2f, 2 * d, dock.getAlpha(), 0f);
        } else {
            l.clearSlot(2);
        }
        l.apply();
    }

    // ------------------------------------------------------------------ spring-physics capsule

    private float capX, capV, capTarget, pressP, pressV, pressTarget, stretch;
    private boolean capRunning, capLayout, dragging, longPressed;
    private long capLast;
    private float downX;
    private int lastTick = -1;
    private final RectF capRect = new RectF();

    private int count() { return itemViews.size(); }
    private float tabW() {
        return dock == null ? 0f : Math.max(1f, (dock.getWidth() - dockPadX() * 2f) / Math.max(1, count()));
    }
    private float tabCenter(int i) { return dockPadX() + tabW() * i + tabW() / 2f; }
    private int tabIndexAt(float x) {
        float tw = tabW();
        if (tw <= 0f) return 0;
        return Math.max(0, Math.min(count() - 1, (int) ((x - dockPadX()) / tw)));
    }

    private final Choreographer.FrameCallback capFrame = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long now) {
            if (failed || dock == null) {
                capRunning = false;
                capLast = 0;
                return;
            }
            safe(() -> stepFrame(now));
        }
    };

    private void stepFrame(long now) {
        float dt = capLast == 0 ? 1f / 120f : Math.max(0.001f, Math.min(1f / 30f, (now - capLast) / 1e9f));
        capLast = now;
        step(dt);
        visuals();
        if (Math.abs(capX - capTarget) < 0.3f && Math.abs(capV) < 4 * d
            && Math.abs(pressP - pressTarget) < 0.002f && Math.abs(pressV) < 0.02f && stretch < 0.002f) {
            capX = capTarget;
            capV = 0;
            pressP = pressTarget;
            pressV = 0;
            stretch = 0;
            capRunning = false;
            capLast = 0;
            visuals();
        } else {
            Choreographer.getInstance().postFrameCallback(capFrame);
        }
    }

    private void startCapsule() {
        if (capRunning) return;
        capRunning = true;
        capLast = 0;
        Choreographer.getInstance().postFrameCallback(capFrame);
    }

    private void step(float dt) {
        float kx = dragging ? 1100f : 420f, zx = dragging ? 0.92f : 0.74f;
        boolean growing = pressTarget > pressP;
        float kp = growing ? 750f : 440f, zp = growing ? 0.55f : 0.82f;
        float h = dt / 4f;
        for (int i = 0; i < 4; i++) {
            float ax = -kx * (capX - capTarget) - 2f * zx * (float) Math.sqrt(kx) * capV;
            capV += ax * h;
            capX += capV * h;
            float ap = -kp * (pressP - pressTarget) - 2f * zp * (float) Math.sqrt(kp) * pressV;
            pressV += ap * h;
            pressP += pressV * h;
        }
        float want = Math.max(0f, Math.min(1f, Math.abs(capV) / (1400 * d)));
        stretch += (want - stretch) * (1f - (float) Math.exp(-dt * 18f));
        if (stretch < 0.001f && want == 0f) stretch = 0f;
    }

    private void placeCapsule(boolean animate) {
        if (dock == null || dock.getWidth() == 0) return;
        ViewGroup.LayoutParams lp = capsule.getLayoutParams();
        int iw = Math.max(dp(24), (int) (tabW() - 2 * d));
        if (lp.width != iw) {
            lp.width = iw;
            capsule.setLayoutParams(lp);
        }
        capTarget = tabCenter(selected);
        if (!animate || capX == 0f) {
            capX = capTarget;
            capV = 0;
            if (!capRunning) {
                visuals();
                return;
            }
        }
        startCapsule();
    }

    private void layoutCapsule() {
        if (dock == null || capsule == null || glassBar == null) return;
        float p = Math.max(0f, pressP);
        float iw = Math.max(dp(24), tabW() - 2 * d), ih = capsuleHeightDp() * d, barW = dock.getWidth();
        if (iw <= 0) return;
        float wf = 1f + 0.42f * p + 0.16f * stretch;
        float hf = Math.min(1.56f, 1f + 0.48f * p - 0.10f * stretch);
        float l = capX - iw * wf / 2f, r = capX + iw * wf / 2f;
        float out = 4f * d - 24f * d * Math.min(1.2f, p);
        if (l < out) l = out;
        if (r > barW - out) r = barW - out;
        if (r - l < iw * 0.8f) r = l + iw * 0.8f;
        float cy = glassBar.getHeight() / 2f, hh = ih * hf / 2f;
        capRect.set(l, cy - hh, r, cy + hh);
        capLayout = true;
        capsule.layout(Math.round(l), Math.round(cy - hh), Math.round(r), Math.round(cy + hh));
        capLayout = false;
    }

    private void visuals() {
        if (dock == null || capsule == null || itemViews.isEmpty()) return;
        float p = Math.max(0f, pressP);
        layoutCapsule();
        if (cleanSurface) {
            capFrost.setAlpha((int) (255 * Math.min(1f, 0.88f + 0.12f * p)));
            capGlass.setAlpha(0);
        } else {
            capFrost.setAlpha((int) (255 * Math.max(0f, Math.min(1f, 1f - p))));
            capGlass.setAlpha((int) (255 * Math.max(0f, Math.min(1f, p))));
        }
        float tw = tabW();
        if (dragging && tw > 0) {
            int idx = tabIndexAt(capX);
            if (idx != lastTick) {
                lastTick = idx;
                dock.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            }
        }
        int glow = night ? 0xFF4E9BFF : 0xFF0866FF;
        int dim = night ? 0xF0FFFFFF : 0xFF1C1E21;
        for (int i = 0; i < count(); i++) {
            float tc = tabCenter(i);
            float near = Math.max(0f, Math.min(1f, 1f - Math.abs(tc - capX) / Math.max(1f, tw)));
            float s = 1f + (cleanSurface ? 0.08f : 0.14f) * Math.min(1.2f, p) * near;
            View item = itemViews.get(i);
            item.setScaleX(s);
            item.setScaleY(s);
            ImageView iv = icons.get(i);
            ImageView ivOn = iconsOn.get(i);
            ImageView halo = halos.get(i);
            float fill = near * near * (3f - 2f * near);
            boolean two = onBmp.get(i) != null && offBmp.get(i) != null;
            iv.setAlpha(two ? 1f - fill : 1f);
            ivOn.setAlpha(two ? fill : 0f);
            if (tinted.get(i)) {
                int c = blend(dim, glow, near);
                iv.setColorFilter(c, PorterDuff.Mode.SRC_IN);
                ivOn.setColorFilter(c, PorterDuff.Mode.SRC_IN);
                if (cleanSurface) {
                    halo.setAlpha(0f);
                } else {
                    halo.setColorFilter(glow, PorterDuff.Mode.SRC_IN);
                    halo.setAlpha(near * (night ? 0.45f : 0.20f));
                }
            } else {
                iv.clearColorFilter();
                ivOn.clearColorFilter();
                if (cleanSurface) {
                    halo.setAlpha(0f);
                } else {
                    halo.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
                    halo.setAlpha(near * 0.8f);
                }
            }
            halo.setScaleX(1.12f);
            halo.setScaleY(1.12f);
        }

        boolean g = !cleanSurface && ghostIcons != null && p > 0.01f && capsule.getWidth() > 0;
        if (g) {
            capsule.getLocationInWindow(cutTmp);
            ghostIcons.capWin.set(cutTmp[0], cutTmp[1], cutTmp[0] + capsule.getWidth(), cutTmp[1] + capsule.getHeight());
        } else if (ghostIcons != null) {
            ghostIcons.capWin.setEmpty();
        }
        if (ghostIcons != null) {
            ghostIcons.on = g;
            ghostIcons.magnify = 1f + 0.1f * Math.min(1.2f, p);
            for (ImageView iv : icons) GhostIcons.cutUnder(iv, ghostIcons.capWin, g, cutTmp);
            for (ImageView iv : iconsOn) GhostIcons.cutUnder(iv, ghostIcons.capWin, g, cutTmp);
            for (ImageView bv : badges) GhostIcons.cutUnder(bv, ghostIcons.capWin, g, cutTmp);
            ghostIcons.invalidate();
        }
        if (barBg != null) {
            if (p > 0.01f) barBg.setHole(capRect, capRect.height() / 2f, Math.min(1f, p));
            else barBg.setHole(null, 0f, 1f);
        }
        decor.invalidate();
    }

    private static int blend(int a, int b, float t) {
        float u = 1f - t;
        return Color.argb(
            (int) (Color.alpha(a) * u + Color.alpha(b) * t),
            (int) (Color.red(a) * u + Color.red(b) * t),
            (int) (Color.green(a) * u + Color.green(b) * t),
            (int) (Color.blue(a) * u + Color.blue(b) * t)
        );
    }

    private final Runnable longPress = () -> safe(this::doLongPress);

    private void doLongPress() {
        if (dragging || dock == null) return;
        int i = tabIndexAt(downX);
        longPressed = true;
        pressTarget = 0f;
        startCapsule();
        dock.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        try {
            src.click(i, true);
        } catch (Throwable ignored) { }
    }

    private boolean onTouch(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                if (items.getParent() != null) items.getParent().requestDisallowInterceptTouchEvent(true);
                items.removeCallbacks(longPress);
                downX = ev.getX();
                dragging = false;
                longPressed = false;
                int touched = tabIndexAt(ev.getX());
                lastTick = touched;
                capTarget = tabCenter(touched);
                pressTarget = 1f;
                startCapsule();
                break;
            }
            case MotionEvent.ACTION_MOVE: {
                float slop = ViewConfiguration.get(act).getScaledTouchSlop() * 0.5f;
                if (!dragging && Math.abs(ev.getX() - downX) > slop) {
                    dragging = true;
                }
                if (dragging) {
                    capTarget = Math.max(tabCenter(0), Math.min(tabCenter(count() - 1), ev.getX()));
                    pressTarget = 1f;
                    startCapsule();
                }
                break;
            }
            case MotionEvent.ACTION_UP: {
                items.removeCallbacks(longPress);
                float x = dragging ? capTarget : ev.getX();
                int i = tabIndexAt(x);
                dragging = false;
                longPressed = false;
                pressTarget = 0f;
                if (i != selected) dock.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                selected = i;
                placeCapsule(true);
                try {
                    src.click(i, false);
                } catch (Throwable t) {
                    Log.e(TAG, "tab click failed", t);
                }
                nextRefresh = Math.min(nextRefresh, SystemClock.uptimeMillis() + 600);
                startCapsule();
                break;
            }
            case MotionEvent.ACTION_CANCEL:
                items.removeCallbacks(longPress);
                dragging = false;
                longPressed = false;
                pressTarget = 0f;
                placeCapsule(true);
                break;
        }
        return true;
    }

    // ------------------------------------------------------------------ suspend / restore

    private void suspend() {
        installed = false;
        outOfWay = false;
        scrollHidden = false;
        resetScrollTracking();
        try {
            unfold(src, hiddenView);
        } catch (Throwable ignored) { }
        removeGlass();
        src = null;
        hiddenView = null;
    }

    private void restorePermanently() {
        failed = true;
        suspend();
        try {
            if (decor != null) decor.getViewTreeObserver().removeOnPreDrawListener(this);
        } catch (Throwable ignored) { }
    }

    private void removeGlass() {
        try { Choreographer.getInstance().removeFrameCallback(capFrame); } catch (Throwable ignored) { }
        capRunning = false;
        capLast = 0;
        try { if (items != null) items.removeCallbacks(longPress); } catch (Throwable ignored) { }
        try {
            if (dock != null) {
                dock.animate().cancel();
                decor.removeView(dock);
            }
        } catch (Throwable ignored) { }
        try { if (lens != null) lens.clear(); } catch (Throwable ignored) { }
        dock = null;
        glassBar = null;
        barBg = null;
        barCleanBg = null;
        capsule = null;
        items = null;
        lens = null;
        ghostIcons = null;
        capX = 0f;
        pressP = 0f;
        pressTarget = 0f;
        itemViews.clear();
        icons.clear();
        iconsOn.clear();
        offBmp.clear();
        onBmp.clear();
        halos.clear();
        badges.clear();
        tinted.clear();
    }

    @TargetApi(29)
    private static final class Api29Lifecycle {
        static void register(Activity activity, GlassBar bar) {
            activity.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityPostResumed(Activity a) { bar.startOnce(); }
                @Override public void onActivityCreated(Activity a, Bundle b) { }
                @Override public void onActivityStarted(Activity a) { }
                @Override public void onActivityResumed(Activity a) { }
                @Override public void onActivityPaused(Activity a) { }
                @Override public void onActivityStopped(Activity a) { }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) {
                    if (a != bar.act) return;
                    INSTANCES.remove(a);
                    bar.restorePermanently();
                }
            });
        }
    }

    @TargetApi(31)
    private static final class Api31Blur {
        static void applyBlur(View view, float radiusPx) {
            view.setRenderEffect(RenderEffect.createBlurEffect(radiusPx, radiusPx, Shader.TileMode.DECAL));
        }
    }
}
