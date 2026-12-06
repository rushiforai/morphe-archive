package app.iris.extension;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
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
import android.util.Log;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Liquid glass tab bar for Instagram, the same look and behaviour as in Lucent / Iris.
 *
 * Called from InstagramMainActivity.onWindowFocusChanged. It finds Instagram's own tab bar
 * (resource id "tab_bar"), takes a picture of each tab icon, folds the original bar to zero
 * height (so the content runs down to the bottom of the screen) and puts a floating glass bar in
 * its place. Taps on the glass bar are passed on to Instagram's own tab buttons, so everything
 * Instagram does on a tab tap (switching, scrolling to the top, account switcher on long press)
 * keeps working. If anything goes wrong, the original bar comes back and Instagram is untouched.
 */
public final class IrisGlass implements ViewTreeObserver.OnPreDrawListener {
    private static final String TAG = "IrisGlass";
    private static final WeakHashMap<Activity, IrisGlass> INSTANCES = new WeakHashMap<>();

    /** Entry point, injected at the start of InstagramMainActivity.onWindowFocusChanged. */
    public static void onFocus(Activity activity) {
        try {
            if (activity == null || INSTANCES.containsKey(activity)) return;
            CrashLog.install(activity);
            IrisGlass g = new IrisGlass(activity);
            INSTANCES.put(activity, g);
            g.start();
        } catch (Throwable t) {
            Log.e(TAG, "start failed", t);
        }
    }

    private final Activity act;
    private final float d;
    private FrameLayout decor;
    private View content;

    // Instagram's own bar
    private int tabBarId;
    private int containerId;
    private int shadowId;
    private View bar;
    private View folded;
    private int origHeight = -1;
    private int origLpHeight = ViewGroup.LayoutParams.WRAP_CONTENT;
    private final List<View> igTabs = new ArrayList<>();
    private boolean installed = false;
    private boolean failed = false;
    private int waitFrames = 0;

    // our glass bar
    private FrameLayout dock;
    private FrameLayout glassBar;
    private View capsule;
    private LinearLayout row;
    private final List<View> items = new ArrayList<>();
    private final List<ImageView> icons = new ArrayList<>();
    private final List<ImageView> halos = new ArrayList<>();
    private final List<Boolean> tinted = new ArrayList<>();
    private HoleDrawable barBg;
    private GradientDrawable capFrost;
    private GlassSkin capGlass;
    private LensEffect lens;
    private boolean night;
    private int selected = 0;
    /** Reels is showing: dark video under the bar, so the glass gets a lighter veil and a rim. */
    private boolean reelsSkin = false;
    private boolean lensOnBar = false;
    private HeaderGlass header;
    private GhostIcons ghostIcons;
    private ImageView collapsedIcon;
    private final int[] cutTmp = new int[2];

    // collapsing on scroll (like Lucent: the bar shrinks to a glass circle with the tab's icon)
    private float barCollapse = 0f;
    private float collapseTarget = 0f;
    private android.animation.ValueAnimator collapseAnim;
    private boolean tracking = false;
    private float lastY = 0f, accum = 0f;
    private View scrollTarget;
    private int stage = Stage.FULL;

    private IrisGlass(Activity a) {
        act = a;
        d = a.getResources().getDisplayMetrics().density;
    }

    private int dp(float v) { return Math.round(v * d); }

    /** Runs [r]; any error turns the glass bar off and brings Instagram's own bar back. */
    private void safe(Runnable r) {
        if (failed) return;
        try {
            r.run();
        } catch (Throwable t) {
            Log.e(TAG, "glass bar failed, restoring Instagram's own bar", t);
            CrashLog.write(act, t);
            restore();
        }
    }

    private void start() {
        stage = Stage.begin(act);
        if (stage >= Stage.OFF) return;
        decor = (FrameLayout) act.getWindow().getDecorView();
        content = decor.findViewById(android.R.id.content);
        tabBarId = act.getResources().getIdentifier("tab_bar", "id", act.getPackageName());
        containerId = act.getResources().getIdentifier("tab_bar_container", "id", act.getPackageName());
        shadowId = act.getResources().getIdentifier("tab_bar_shadow", "id", act.getPackageName());
        if (tabBarId == 0 || content == null) {
            Log.w(TAG, "tab_bar id not found");
            return;
        }
        decor.getViewTreeObserver().addOnPreDrawListener(this);
        TouchSpy.attach(act.getWindow(), ev -> safe(() -> onWindowTouch(ev)));
        // closing the app normally (or 10 s without trouble) counts as surviving
        decor.postDelayed(() -> Stage.survived(act), 10000);
    }

    @Override
    public boolean onPreDraw() {
        safe(() -> {
            if (!installed) tryInstall();
            else frame();
        });
        return true;
    }

    // ------------------------------------------------------------------ install

    private void tryInstall() {
        if (bar == null || !bar.isAttachedToWindow()) bar = decor.findViewById(tabBarId);
        if (bar == null || bar.getWidth() == 0 || bar.getHeight() == 0) return;
        // the tab buttons: the first level with several children
        View host = bar;
        while (host instanceof ViewGroup && ((ViewGroup) host).getChildCount() == 1) host = ((ViewGroup) host).getChildAt(0);
        if (!(host instanceof ViewGroup)) return;
        ViewGroup g = (ViewGroup) host;
        igTabs.clear();
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.getVisibility() == View.VISIBLE && c.getWidth() > 0 && c.getHeight() > 0) igTabs.add(c);
        }
        if (igTabs.size() < 3) {
            if (++waitFrames > 600) failed = true;
            return;
        }
        // fold the container that holds the bar (if there is one), so its padding goes too
        folded = bar;
        if (containerId != 0) {
            View c = decor.findViewById(containerId);
            if (c != null && isAncestor(c, bar)) folded = c;
        }
        dump();
        buildGlass();
        origHeight = folded.getHeight();
        fold();
        installed = true;
    }

    /**
     * Makes Instagram's bar (and the thin line above it) invisible. It keeps its size: folding it
     * to zero height made one of Instagram's own drawables crash (a radial gradient with radius 0),
     * and the content already runs behind the bar.
     */
    private void fold() {
        if (folded.getAlpha() != 0f) folded.setAlpha(0f);
        if (shadowId != 0) {
            View sh = decor.findViewById(shadowId);
            if (sh != null && sh.getAlpha() != 0f) sh.setAlpha(0f);
        }
    }

    private static boolean isAncestor(View a, View v) {
        Object p = v;
        while (p instanceof View) {
            if (p == a) return true;
            p = ((View) p).getParent();
        }
        return false;
    }

    private void dump() {
        try {
            SharedPreferences sp = act.getSharedPreferences("iris_glass", 0);
            String key = "dumped_" + act.getPackageManager().getPackageInfo(act.getPackageName(), 0).versionName;
            if (sp.getBoolean(key, false)) return;
            sp.edit().putBoolean(key, true).apply();
            StringBuilder ex = new StringBuilder();
            ex.append("tabs=").append(igTabs.size()).append(" folded=").append(folded == bar ? "tab_bar" : "tab_bar_container");
            ViewDump.write(act, decor, ex.toString());
        } catch (Throwable ignored) {
        }
    }

    /** A picture of the icon in a tab button, cropped to what is drawn. */
    private Bitmap snapshot(View tab) {
        Bitmap full = Bitmap.createBitmap(tab.getWidth(), tab.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(full);
        Drawable bg = tab.getBackground();
        tab.setBackground(null);
        tab.draw(c);
        tab.setBackground(bg);
        int w = full.getWidth(), h = full.getHeight();
        int l = w, t = h, r = -1, b = -1;
        int[] px = new int[w * h];
        full.getPixels(px, 0, w, 0, 0, w, h);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            if (Color.alpha(px[y * w + x]) > 24) {
                if (x < l) l = x;
                if (x > r) r = x;
                if (y < t) t = y;
                if (y > b) b = y;
            }
        }
        if (r < l || b < t) return full;
        return Bitmap.createBitmap(full, l, t, r - l + 1, b - t + 1);
    }

    /** Icons are recoloured like ours; a colourful picture (the profile photo) is left as it is. */
    private static boolean colourful(Bitmap bm) {
        int w = bm.getWidth(), h = bm.getHeight();
        long sum = 0;
        int n = 0;
        for (int y = 0; y < h; y += 2) for (int x = 0; x < w; x += 2) {
            int p = bm.getPixel(x, y);
            if (Color.alpha(p) < 128) continue;
            int r = Color.red(p), g = Color.green(p), b = Color.blue(p);
            sum += Math.max(Math.abs(r - g), Math.max(Math.abs(g - b), Math.abs(r - b)));
            n++;
        }
        return n > 0 && sum / n > 28;
    }

    // ------------------------------------------------------------------ the glass bar

    private void buildGlass() {
        night = (act.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        boolean lensOn = Build.VERSION.SDK_INT >= 33 && stage == Stage.FULL;
        if (lensOn) {
            try {
                lens = new LensEffect(content);
                lens.setParams(dp(30), dp(30), 0.06f);
                lens.setRim(Color.argb(150, 255, 255, 255), 2.2f * d);
                lens.setGlobal(false, 1f);
            } catch (Throwable t) {
                lens = null;
                lensOn = false;
            }
        }
        dock = new FrameLayout(act);
        dock.setClipChildren(false);
        FrameLayout.LayoutParams dlp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56), Gravity.BOTTOM);
        dlp.leftMargin = dp(16);
        dlp.rightMargin = dp(16);
        dlp.bottomMargin = navBottom() + dp(12);
        decor.addView(dock, dlp);

        glassBar = new FrameLayout(act);
        glassBar.setClipChildren(false);
        lensOnBar = lensOn;
        barBg = new HoleDrawable(GlassSkin.forSurface(d, night, lensOn));
        glassBar.setBackground(barBg);
        dock.addView(glassBar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.START));

        // resting capsule: frosted; pressed: clear liquid glass
        capsule = new View(act);
        capFrost = new GradientDrawable();
        capFrost.setCornerRadius(dp(100));
        capFrost.setColor(night ? Color.argb(46, 255, 255, 255) : Color.argb(22, 0, 0, 0));
        capGlass = new GlassSkin(d);
        capGlass.setTint(0.12f, null);
        capGlass.setRim(true);
        capGlass.setContentColor(night ? Color.WHITE : Color.argb(200, 255, 255, 255));
        capGlass.setAlpha(0);
        capsule.setBackground(new LayerDrawable(new Drawable[]{capFrost, capGlass}));
        glassBar.addView(capsule, new FrameLayout.LayoutParams(0, dp(46), Gravity.CENTER_VERTICAL));
        capsule.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (!capLayout) safe(this::layoutCapsule);
        });

        row = new LinearLayout(act);
        row.setOrientation(LinearLayout.HORIZONTAL);
        glassBar.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        for (View tab : igTabs) {
            Bitmap bm = snapshot(tab);
            boolean tint = !colourful(bm);
            FrameLayout item = new FrameLayout(act);
            item.setClipChildren(false);
            item.setContentDescription(tab.getContentDescription());
            ImageView halo = new ImageView(act);
            halo.setImageDrawable(new BitmapDrawable(act.getResources(), bm));
            halo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            halo.setAlpha(0f);
            if (Build.VERSION.SDK_INT >= 31) halo.setRenderEffect(RenderEffect.createBlurEffect(5 * d, 5 * d, Shader.TileMode.DECAL));
            item.addView(halo, new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
            ImageView iv = new ImageView(act);
            iv.setImageDrawable(new BitmapDrawable(act.getResources(), bm));
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            item.addView(iv, new FrameLayout.LayoutParams(dp(tint ? 26 : 28), dp(tint ? 26 : 28), Gravity.CENTER));
            row.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            items.add(item);
            icons.add(iv);
            halos.add(halo);
            tinted.add(tint);
        }
        // the icons as seen through the pressed drop, magnified
        ghostIcons = new GhostIcons(act);
        ghostIcons.icons = icons;
        glassBar.addView(ghostIcons, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // the collapsed bar: a glass circle with the current tab's icon
        collapsedIcon = new ImageView(act);
        collapsedIcon.setPadding(dp(15), dp(15), dp(15), dp(15));
        collapsedIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        collapsedIcon.setAlpha(0f);
        collapsedIcon.setVisibility(View.GONE);
        collapsedIcon.setOnClickListener(v -> safe(() -> setCollapsed(false)));
        glassBar.addView(collapsedIcon, new FrameLayout.LayoutParams(dp(56), dp(56)));
        // the glass top bar sits under our bar
        header = new HeaderGlass(act, decor, content, night, lensOn, decor.indexOfChild(dock));
        row.setOnTouchListener((v, ev) -> {
            final boolean[] res = {true};
            safe(() -> res[0] = onTouch(ev));
            return res[0];
        });
        selected = igSelected();
        if (selected < 0) selected = 0;
        dock.post(() -> safe(() -> placeCapsule(false)));
    }

    private int statusTop() {
        WindowInsets in = decor.getRootWindowInsets();
        if (in == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) return in.getInsets(WindowInsets.Type.statusBars()).top;
        return in.getSystemWindowInsetTop();
    }

    private View topList;
    private int topListAge = 0;

    /**
     * Glass under the status bar: on pages with the tab bar, once the list under the status bar
     * is scrolled. Not on Reels (full-screen video).
     */
    private boolean statusBandWanted(boolean barShown) {
        if (!barShown || selected < 0 || selected >= igTabs.size()) return false;
        try {
            int id = igTabs.get(selected).getId();
            if (id != View.NO_ID && "clips_tab".equals(act.getResources().getResourceEntryName(id))) return false;
        } catch (Throwable ignored) { }
        if (topList == null || !topList.isAttachedToWindow() || !topList.isShown() || ++topListAge > 20) {
            topListAge = 0;
            topList = findScrollable(content, content.getWidth() / 2, statusTop() + dp(80));
        }
        return topList != null && topList.canScrollVertically(-1);
    }

    // ---- Reels: the page ends just above the glass bar, so the bar sits on the dark strip under it

    private final java.util.Map<View, int[]> shrunk = new java.util.HashMap<>();

    /** 0..1: how far the Reels page is shortened (animated, so a switch doesn't jump). */
    private float fitAmount = 0f;
    private float fitTarget = 0f;
    private android.animation.ValueAnimator fitAnim;

    private void fitReels(boolean on) {
        float t = on ? 1f : 0f;
        if (t != fitTarget) {
            fitTarget = t;
            if (fitAnim != null) fitAnim.cancel();
            fitAnim = android.animation.ValueAnimator.ofFloat(fitAmount, t);
            fitAnim.setDuration(260L);
            fitAnim.setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));
            fitAnim.addUpdateListener(a -> safe(() -> {
                fitAmount = (Float) a.getAnimatedValue();
                applyFit();
                if (fitAmount == 0f && fitTarget == 0f) unfitReels();
            }));
            fitAnim.start();
        }
        if (on) applyFit();
    }

    private void applyFit() {
        if (dock == null || dock.getHeight() == 0) return;
        dock.getLocationInWindow(loc);
        int target = loc[1] - (int) dock.getTranslationY() - dp(10);
        String[] names = {"layout_container_main", "swipeable_tab_view_pager"};
        for (String n : names) {
            int id = act.getResources().getIdentifier(n, "id", act.getPackageName());
            if (id == 0) continue;
            View v = decor.findViewById(id);
            if (v == null || !(v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) continue;
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            int[] orig = shrunk.get(v);
            if (orig == null) {
                v.getLocationInWindow(loc2);
                int extra = loc2[1] + v.getHeight() - target;
                if (extra <= 0) continue;
                orig = new int[]{lp.bottomMargin, lp.height, extra};
                shrunk.put(v, orig);
            }
            int extra = Math.round(orig[2] * fitAmount);
            if (lp.height == ViewGroup.LayoutParams.MATCH_PARENT || orig[1] == ViewGroup.LayoutParams.MATCH_PARENT) {
                if (lp.bottomMargin != orig[0] + extra) {
                    lp.bottomMargin = orig[0] + extra;
                    v.setLayoutParams(lp);
                }
            } else if (orig[1] > 0 && lp.height != orig[1] - extra) {
                lp.height = orig[1] - extra;
                v.setLayoutParams(lp);
            }
        }
    }

    private void unfitReels() {
        for (java.util.Map.Entry<View, int[]> e : shrunk.entrySet()) {
            try {
                View v = e.getKey();
                ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
                lp.bottomMargin = e.getValue()[0];
                lp.height = e.getValue()[1];
                v.setLayoutParams(lp);
            } catch (Throwable ignored) { }
        }
        shrunk.clear();
    }

    private String tabName() {
        if (selected < 0 || selected >= igTabs.size()) return "";
        try {
            int id = igTabs.get(selected).getId();
            return id == View.NO_ID ? "" : act.getResources().getResourceEntryName(id);
        } catch (Throwable t) {
            return "";
        }
    }

    private final java.util.Set<String> dumpedTabs = new java.util.HashSet<>();

    /** The first time each tab shows (per Instagram version), its screen is written down for tuning. */
    private void dumpTab(String tab) {
        if (tab.isEmpty() || dumpedTabs.contains(tab)) return;
        dumpedTabs.add(tab);
        decor.postDelayed(() -> {
            try {
                if (!tab.equals(tabName())) { dumpedTabs.remove(tab); return; }
                SharedPreferences sp = act.getSharedPreferences("iris_glass", 0);
                String key = "dumped_tab_" + tab + "_" + act.getPackageManager().getPackageInfo(act.getPackageName(), 0).versionName;
                if (sp.getBoolean(key, false)) return;
                sp.edit().putBoolean(key, true).apply();
                ViewDump.write(act, decor, "tab=" + tab, "iris_views_" + tab + ".txt");
            } catch (Throwable ignored) { }
        }, 1500);
    }

    private boolean onReels() {
        if (selected < 0 || selected >= igTabs.size()) return false;
        try {
            int id = igTabs.get(selected).getId();
            return id != View.NO_ID && "clips_tab".equals(act.getResources().getResourceEntryName(id));
        } catch (Throwable t) {
            return false;
        }
    }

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

    private int igSelected() {
        for (int i = 0; i < igTabs.size(); i++) {
            View t = igTabs.get(i);
            if (t.isSelected() || anySelectedChild(t)) return i;
        }
        return -1;
    }

    private static boolean anySelectedChild(View v) {
        if (!(v instanceof ViewGroup)) return false;
        ViewGroup g = (ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.isSelected() || anySelectedChild(c)) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ every frame

    private void frame() {
        if (!folded.isAttachedToWindow() || !bar.isAttachedToWindow()) {
            // Instagram rebuilt its bar (e.g. when the feed has loaded): attach to the new one
            if (!rebind()) {
                if (dock != null) {
                    dock.setVisibility(View.GONE);
                    dock.setTag(0f);
                    updateLens();
                }
                return;
            }
        }
        // keep the original bar folded (Instagram may set its height again)
        fold();
        // Instagram hides its bar on some screens (camera, chats, full-screen viewers): so do we
        boolean igShown = folded.isShown()
            && folded.getTranslationY() < Math.max(origHeight, dp(40)) * 0.5f && !imeOpen();
        float target = igShown ? 1f : 0f;
        if (dock.getTag() == null || (Float) dock.getTag() != target) {
            dock.setTag(target);
            dock.animate().cancel();
            if (igShown) {
                dock.setVisibility(View.VISIBLE);
                dock.animate().alpha(1f).translationY(0f).setDuration(240).start();
            } else {
                dock.animate().alpha(0f).translationY(dp(24)).setDuration(160)
                    .withEndAction(() -> { if (dock != null) dock.setVisibility(View.GONE); }).start();
            }
        }
        FrameLayout.LayoutParams dlp = (FrameLayout.LayoutParams) dock.getLayoutParams();
        int bm = navBottom() + dp(12);
        if (dlp.bottomMargin != bm) {
            dlp.bottomMargin = bm;
            dock.setLayoutParams(dlp);
        }
        // follow Instagram's own selection (e.g. after the back button)
        if (pressTarget == 0f && !dragging) {
            int s = igSelected();
            if (s >= 0 && s != selected) {
                selected = s;
                placeCapsule(true);
            }
        }
        if (dock.getWidth() > 0) {
            if (row.getLayoutParams().width != dock.getWidth()) applyDockLayout();
            layoutCapsule();
        }
        boolean reels = onReels();
        // Reels has its own header over the video: the top glass stays off there
        if (header != null) {
            String tab = tabName();
            if (reels || !igShown || !"feed_tab".equals(tabName())) header.off(lens, 3);
            else header.frame(lens, 3, statusTop(), statusBandWanted(igShown));
        }
        fitReels(reels && igShown);
        // the bar never stays collapsed on Reels (the page has its own place for it there)
        if (reels && collapseTarget > 0f) setCollapsed(false);
        updateLens();
    }

    /** Finds Instagram's new tab bar and folds it; false while it isn't there yet. */
    private boolean rebind() {
        View nb = decor.findViewById(tabBarId);
        if (nb == null || nb.getWidth() == 0 || nb.getHeight() == 0) return false;
        View host = nb;
        while (host instanceof ViewGroup && ((ViewGroup) host).getChildCount() == 1) host = ((ViewGroup) host).getChildAt(0);
        if (!(host instanceof ViewGroup)) return false;
        ViewGroup g = (ViewGroup) host;
        List<View> tabs = new ArrayList<>();
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c.getVisibility() == View.VISIBLE && c.getWidth() > 0 && c.getHeight() > 0) tabs.add(c);
        }
        if (tabs.size() < 3) return false;
        if (tabs.size() != items.size()) {
            // a different set of tabs: build the glass bar again from the new icons
            removeGlass();
            installed = false;
            bar = nb;
            return false;
        }
        igTabs.clear();
        igTabs.addAll(tabs);
        bar = nb;
        folded = nb;
        if (containerId != 0) {
            View c = decor.findViewById(containerId);
            if (c != null && isAncestor(c, nb)) folded = c;
        }
        origHeight = folded.getHeight();
        fold();
        return true;
    }

    private final RectF tmp = new RectF();
    private final int[] loc = new int[2];
    private final int[] loc2 = new int[2];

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

    // ------------------------------------------------------------------ capsule (spring physics, as in Lucent)

    private float capX, capV, capTarget, pressP, pressV, pressTarget, stretch;
    private boolean capRunning, capLayout, dragging, longPressed;
    private long capLast;
    private float downX;
    private int lastTick = -1;
    private final RectF capRect = new RectF();

    private int count() { return items.size(); }
    private float tabW() { return dock == null ? 0f : dock.getWidth() / (float) Math.max(1, count()); }
    private float tabCenter(int i) { return tabW() * i + tabW() / 2f; }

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
        {
            float dt = capLast == 0 ? 1f / 120f : Math.max(0.001f, Math.min(1f / 30f, (now - capLast) / 1e9f));
            capLast = now;
            step(dt);
            visuals();
            if (Math.abs(capX - capTarget) < 0.3f && Math.abs(capV) < 4 * d && Math.abs(pressP - pressTarget) < 0.002f
                && Math.abs(pressV) < 0.02f && stretch < 0.002f) {
                capX = capTarget; capV = 0; pressP = pressTarget; pressV = 0; stretch = 0;
                capRunning = false;
                capLast = 0;
                visuals();
            } else {
                Choreographer.getInstance().postFrameCallback(capFrame);
            }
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
        int iw = (int) (tabW() - 8 * d);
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
        float iw = tabW() - 8 * d, ih = 46 * d, barW = dock.getWidth();
        if (iw <= 0) return;
        float wf = 1f + 0.2f * p + 0.16f * stretch;
        float hf = Math.min(1.4f, 1f + 0.34f * p - 0.1f * stretch);
        float l = capX - iw * wf / 2f, r = capX + iw * wf / 2f;
        float out = 2.5f * d - 7f * d * Math.min(1f, p);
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
        if (dock == null || capsule == null || items.isEmpty()) return;
        float p = Math.max(0f, pressP);
        layoutCapsule();
        capFrost.setAlpha((int) (255 * Math.max(0f, Math.min(1f, 1f - p))));
        capGlass.setAlpha((int) (255 * Math.max(0f, Math.min(1f, p))));
        float tw = tabW();
        if (dragging && tw > 0) {
            int idx = Math.max(0, Math.min(count() - 1, (int) (capX / tw)));
            if (idx != lastTick) {
                lastTick = idx;
                dock.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            }
        }
        int text = night ? Color.WHITE : 0xFF1D1F24;
        int glow = night ? Color.WHITE : Color.argb(255, 40, 44, 52);
        int dim = (text & 0x00FFFFFF) | (150 << 24);
        for (int i = 0; i < count(); i++) {
            float tc = tw * i + tw / 2f;
            float near = Math.max(0f, Math.min(1f, 1f - Math.abs(tc - capX) / tw));
            // pressed: the icons under the drop look magnified
            float s = 1f + 0.16f * Math.min(1.2f, p) * near;
            View item = items.get(i);
            item.setScaleX(s);
            item.setScaleY(s);
            ImageView iv = icons.get(i), halo = halos.get(i);
            if (tinted.get(i)) {
                iv.setColorFilter(blend(dim, glow, near), PorterDuff.Mode.SRC_IN);
                halo.setColorFilter(glow, PorterDuff.Mode.SRC_IN);
                halo.setAlpha(near * (night ? 0.95f : 0.45f));
            } else {
                halo.setColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN);
                halo.setAlpha(near * 0.8f);
            }
            halo.setScaleX(1.12f);
            halo.setScaleY(1.12f);
        }
        // under the pressed drop the icons are shown magnified by the ghost layer
        boolean g = ghostIcons != null && p > 0.01f && capsule.getWidth() > 0;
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
            ghostIcons.invalidate();
        }
        if (p > 0.01f) barBg.setHole(capRect, capRect.height() / 2f, Math.min(1f, p));
        else barBg.setHole(null, 0f, 1f);
        decor.invalidate();
    }

    private static int blend(int a, int b, float t) {
        float u = 1f - t;
        return Color.argb((int) (Color.alpha(a) * u + Color.alpha(b) * t), (int) (Color.red(a) * u + Color.red(b) * t),
            (int) (Color.green(a) * u + Color.green(b) * t), (int) (Color.blue(a) * u + Color.blue(b) * t));
    }

    private final Runnable longPress = () -> safe(this::doLongPress);

    private void doLongPress() {
        if (dragging || dock == null) return;
        int i = Math.max(0, Math.min(count() - 1, (int) (downX / tabW())));
        longPressed = true;
        pressTarget = 0f;
        startCapsule();
        dock.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        try { igTabs.get(i).performLongClick(); } catch (Throwable ignored) { }
    }

    private boolean onTouch(MotionEvent ev) {
        if (barCollapse > 0.5f) {
            if (ev.getActionMasked() == MotionEvent.ACTION_UP) setCollapsed(false);
            return true;
        }
        float tw = tabW();
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (row.getParent() != null) row.getParent().requestDisallowInterceptTouchEvent(true);
                downX = ev.getX();
                dragging = false;
                longPressed = false;
                lastTick = (int) (ev.getX() / tw);
                pressTarget = 1f;
                startCapsule();
                row.postDelayed(longPress, 480);
                break;
            case MotionEvent.ACTION_MOVE:
                if (longPressed) break;
                if (!dragging && Math.abs(ev.getX() - downX) > ViewConfiguration.get(act).getScaledTouchSlop()) {
                    dragging = true;
                    row.removeCallbacks(longPress);
                }
                if (dragging) {
                    capTarget = Math.max(tabCenter(0), Math.min(tabCenter(count() - 1), ev.getX()));
                    startCapsule();
                }
                break;
            case MotionEvent.ACTION_UP: {
                row.removeCallbacks(longPress);
                if (longPressed) {
                    longPressed = false;
                    placeCapsule(true);
                    break;
                }
                float x = dragging ? capTarget : ev.getX();
                int i = Math.max(0, Math.min(count() - 1, (int) (x / tw)));
                dragging = false;
                pressTarget = 0f;
                if (i != selected) dock.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                selected = i;
                setCollapsed(false);
                fitReels(onReels());
                placeCapsule(true);
                // Instagram does the rest (switching, scrolling to the top on a second tap)
                try { igTabs.get(i).performClick(); } catch (Throwable t) { Log.e(TAG, "tab click", t); }
                startCapsule();
                break;
            }
            case MotionEvent.ACTION_CANCEL:
                row.removeCallbacks(longPress);
                dragging = false;
                longPressed = false;
                pressTarget = 0f;
                placeCapsule(true);
                break;
        }
        return true;
    }

    // ------------------------------------------------------------------ collapsing on scroll

    /** Every touch of the window: a finger moving up scrolls the page down -> the bar collapses. */
    private void onWindowTouch(MotionEvent ev) {
        if (!installed || dock == null) return;
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                dock.getLocationOnScreen(cutTmp);
                float x = ev.getRawX(), y = ev.getRawY();
                boolean onBar = dock.getVisibility() == View.VISIBLE && x >= cutTmp[0] && x <= cutTmp[0] + dock.getWidth()
                    && y >= cutTmp[1] && y <= cutTmp[1] + dock.getHeight();
                tracking = !onBar;
                lastY = y;
                accum = 0f;
                scrollTarget = tracking ? findScrollable(content, (int) x, (int) y) : null;
                break;
            }
            case MotionEvent.ACTION_MOVE: {
                if (!tracking || onReels()) break;
                float y = ev.getRawY();
                accum += y - lastY;
                lastY = y;
                View t = scrollTarget;
                if (t == null) break;
                if (!t.canScrollVertically(-1)) {
                    setCollapsed(false);
                    accum = 0f;
                } else if (accum < -dp(16)) {
                    if (t.canScrollVertically(1)) setCollapsed(true);
                    accum = 0f;
                } else if (accum > dp(16)) {
                    setCollapsed(false);
                    accum = 0f;
                }
                break;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                tracking = false;
                break;
        }
    }

    private final int[] fsLoc = new int[2];

    /** The innermost view under the finger that can scroll up or down. */
    private View findScrollable(View v, int x, int y) {
        if (v.getVisibility() != View.VISIBLE || v.getWidth() == 0) return null;
        v.getLocationOnScreen(fsLoc);
        if (x < fsLoc[0] || y < fsLoc[1] || x > fsLoc[0] + v.getWidth() || y > fsLoc[1] + v.getHeight()) return null;
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = g.getChildCount() - 1; i >= 0; i--) {
                View r = findScrollable(g.getChildAt(i), x, y);
                if (r != null) return r;
            }
        }
        if (v.canScrollVertically(1) || v.canScrollVertically(-1)) return v;
        return null;
    }

    private void setCollapsed(boolean collapsed) {
        if (dock == null) return;
        float target = collapsed ? 1f : 0f;
        if (collapseTarget == target && ((collapseAnim != null && collapseAnim.isRunning()) || barCollapse == target)) return;
        if (collapsed && (pressP > 0.05f || dragging)) return;
        collapseTarget = target;
        if (collapseAnim != null) collapseAnim.cancel();
        collapseAnim = android.animation.ValueAnimator.ofFloat(barCollapse, target);
        collapseAnim.setDuration(420L);
        collapseAnim.setInterpolator(new android.view.animation.OvershootInterpolator(0.9f));
        collapseAnim.addUpdateListener(a -> safe(() -> {
            barCollapse = (Float) a.getAnimatedValue();
            applyDockLayout();
        }));
        collapseAnim.start();
    }

    private void applyDockLayout() {
        if (dock == null || dock.getWidth() == 0) return;
        int full = dock.getWidth();
        int small = dp(56);
        float c = barCollapse;
        int w = Math.max(small / 2, (int) (full + (small - full) * c));
        ViewGroup.LayoutParams lp = glassBar.getLayoutParams();
        if (lp.width != w) {
            lp.width = w;
            glassBar.setLayoutParams(lp);
        }
        ViewGroup.LayoutParams rl = row.getLayoutParams();
        if (rl.width != full) {
            rl.width = full;
            row.setLayoutParams(rl);
        }
        row.setClipBounds(new Rect(0, 0, w, dock.getHeight()));
        float fade = Math.max(0f, Math.min(1f, 1f - c * 1.8f));
        row.setAlpha(fade);
        capsule.setAlpha(fade);
        ghostIcons.setAlpha(fade);
        if (c > 0.3f && collapsedIcon.getVisibility() != View.VISIBLE && selected < icons.size()) {
            ImageView src = icons.get(selected);
            collapsedIcon.setImageDrawable(src.getDrawable());
            if (tinted.get(selected)) collapsedIcon.setColorFilter(night ? Color.WHITE : 0xFF1D1F24, PorterDuff.Mode.SRC_IN);
            else collapsedIcon.clearColorFilter();
        }
        collapsedIcon.setAlpha(Math.max(0f, Math.min(1f, (c - 0.45f) / 0.55f)));
        collapsedIcon.setVisibility(c > 0.3f ? View.VISIBLE : View.GONE);
        decor.invalidate();
    }

    // ------------------------------------------------------------------ undo

    private void restore() {
        failed = true;
        try {
            if (folded != null) folded.setAlpha(1f);
            View sh = shadowId != 0 ? decor.findViewById(shadowId) : null;
            if (sh != null) sh.setAlpha(1f);
        } catch (Throwable ignored) { }
        removeGlass();
    }

    private void removeGlass() {
        try { unfitReels(); } catch (Throwable ignored) { }
        try { if (header != null) header.restore(); } catch (Throwable ignored) { }
        header = null;
        if (collapseAnim != null) collapseAnim.cancel();
        barCollapse = 0f;
        collapseTarget = 0f;
        try { Choreographer.getInstance().removeFrameCallback(capFrame); } catch (Throwable ignored) { }
        capRunning = false;
        capLast = 0;
        try { if (row != null) row.removeCallbacks(longPress); } catch (Throwable ignored) { }
        try { if (dock != null) { dock.animate().cancel(); decor.removeView(dock); } } catch (Throwable ignored) { }
        try { if (lens != null) lens.clear(); } catch (Throwable ignored) { }
        dock = null;
        glassBar = null;
        capsule = null;
        row = null;
        lens = null;
        capX = 0f;
        pressP = 0f;
        pressTarget = 0f;
        items.clear();
        icons.clear();
        halos.clear();
        tinted.clear();
    }
}
