package app.fbglass.extension;

import android.app.Activity;
import android.app.Application;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Liquid glass tab bar for Facebook and Messenger, the same look and behaviour as in Lucent / Iris.
 *
 * The app's main screen hands itself over from its onCreate. Once the screen shows, the app's own
 * tab bar is looked up (each app has its own [TabSource.Finder]), a picture of each tab's icon is
 * taken, the app's bar is made invisible and a floating glass bar is put over the bottom of the
 * window in its place. Taps on the glass bar go on to the app's own tabs, so everything the app
 * does on a tab tap (switching, scrolling to the top, a long press) keeps working. The icons are
 * taken again when the selected tab changes (the selected tab's icon is drawn filled) and every
 * few seconds (badges). If anything goes wrong, the app's own bar comes back.
 *
 * Made to run beside Hushfacebook / HushMessenger: it only reads the app's views and sets the
 * bar's alpha.
 */
public final class GlassBar implements ViewTreeObserver.OnPreDrawListener {
    private static final String TAG = "FbGlass";
    /** Raised when a new patch version should write the view dump again. */
    private static final int DUMP_REV = 3;
    private static final WeakHashMap<Activity, GlassBar> INSTANCES = new WeakHashMap<>();

    /**
     * Called from the start of [screen]'s onCreate (which may be declared in a superclass that
     * other screens share, so the screen is checked). No view is touched here: the window isn't
     * set up yet. The glass starts once the screen has resumed.
     */
    static void attach(Activity activity, String screen, TabSource.Finder finder) {
        try {
            if (activity == null || !screen.equals(activity.getClass().getName())) return;
            if (INSTANCES.containsKey(activity)) return;
            CrashLog.install(activity);
            GlassBar g = new GlassBar(activity, finder);
            INSTANCES.put(activity, g);
            if (Build.VERSION.SDK_INT >= 29) {
                activity.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                    @Override public void onActivityPostResumed(Activity a) { g.startOnce(); }
                    @Override public void onActivityPreDestroyed(Activity a) {
                        // the map's value holds the screen: without this no closed screen is ever freed
                        try { a.unregisterActivityLifecycleCallbacks(this); } catch (Throwable ignored) { }
                        INSTANCES.remove(a);
                        g.destroy();
                    }
                    @Override public void onActivityCreated(Activity a, Bundle b) { }
                    @Override public void onActivityStarted(Activity a) { }
                    @Override public void onActivityResumed(Activity a) { }
                    @Override public void onActivityPaused(Activity a) { }
                    @Override public void onActivityStopped(Activity a) { }
                    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                    @Override public void onActivityDestroyed(Activity a) { }
                });
            }
        } catch (Throwable t) {
            Log.e(TAG, "start failed", t);
        }
    }

    private final Activity act;
    private final float d;
    private boolean started = false;
    private FrameLayout decor;
    private View content;

    // the app's own bar
    private final TabSource.Finder finder;
    private TabSource src;
    private View hiddenView;  // what was made invisible
    private float barAlpha = 1f;
    private boolean installed = false;
    private boolean failed = false;
    private int lookFrames = 0;
    private int lostFrames = 0;
    private int giveUpFrames = 0;

    // our glass bar
    private FrameLayout dock;
    private FrameLayout glassBar;
    private View capsule;
    private LinearLayout items;
    private final List<View> itemViews = new ArrayList<>();
    /** Each tab's icon as Facebook draws it unselected (outline) and selected (filled). */
    private final List<ImageView> icons = new ArrayList<>();
    private final List<ImageView> iconsOn = new ArrayList<>();
    private final List<Bitmap> offBmp = new ArrayList<>();
    private final List<Bitmap> onBmp = new ArrayList<>();
    private final List<ImageView> badges = new ArrayList<>();
    private final List<ImageView> halos = new ArrayList<>();
    private final List<Boolean> tinted = new ArrayList<>();
    private HoleDrawable barBg;
    private GradientDrawable capFrost;
    private GlassSkin capGlass;
    private LensEffect lens;
    private boolean night = true;
    private int selected = 0;
    private GhostIcons ghostIcons;
    private final int[] cutTmp = new int[2];
    private int stage = Stage.FULL;
    private long nextRefresh = 0L;
    private long lastSelPoll = 0L;
    /** Refreshes in a row whose icons read as the other theme (one alone may be a passing frame). */
    private int themeVotes = 0;

    private GlassBar(Activity a, TabSource.Finder finder) {
        act = a;
        this.finder = finder;
        d = a.getResources().getDisplayMetrics().density;
    }

    private int dp(float v) { return Math.round(v * d); }

    /** Runs [r]; any error turns the glass bar off and brings Facebook's own bar back. */
    private void safe(Runnable r) {
        if (failed) return;
        try {
            r.run();
        } catch (Throwable t) {
            Log.e(TAG, "glass bar failed, restoring Facebook's own bar", t);
            CrashLog.write(act, t);
            restore();
        }
    }

    private void startOnce() {
        if (started) return;
        started = true;
        safe(this::start);
    }

    private void start() {
        stage = Stage.begin(act);
        if (stage >= Stage.OFF) return;
        decor = (FrameLayout) act.getWindow().getDecorView();
        content = decor.findViewById(android.R.id.content);
        if (content == null) return;
        decor.getViewTreeObserver().addOnPreDrawListener(this);
        // 10 s without trouble counts as surviving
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

    // ------------------------------------------------------------------ finding the app's bar

    private final int[] loc = new int[2];
    private final int[] loc2 = new int[2];

    /** Whether [r] sits in the lower half of the window (a bar at the top stays the app's). */
    private boolean atBottom(View r) {
        r.getLocationInWindow(loc);
        return (loc[1] + r.getHeight() / 2) * 2 > decor.getHeight();
    }

    private void tryInstall() {
        if (src == null || !src.attached()) {
            // the tree is big: look every 15 frames
            if (lookFrames++ % 15 != 0) return;
            src = finder.find(decor);
            if (src == null) {
                if (++giveUpFrames > 400) failed = true;  // ~100 s with no tab bar: leave the app alone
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
        // the dump shows the screen as the glass bar left it
        decor.postDelayed(() -> safe(this::dump), 3000);
    }

    /** Makes the app's bar invisible. It keeps its size and place, so the app's layout is untouched. */
    private void fold() {
        if (hiddenView != null && hiddenView.getAlpha() != 0f) hiddenView.setAlpha(0f);
        if (src != null) {
            src.keepOutOfWay(d);
            if (src.underNavBar()) openNavBar();
        }
    }

    /** Gives the app back its bar as it was. */
    private void unfold(TabSource s, View h) {
        if (h != null) h.setAlpha(barAlpha);
        if (s != null) s.putBack();
        closeNavBar();
    }

    // ------------------------------------------------------------------ the page under the navigation bar

    /** Whether the page was given the bar's room and the navigation bar's (undone off the tab screens). */
    private boolean outOfWay = false;
    private boolean navColorSaved = false;
    private int navColor;
    private boolean navContrast;
    /** The app's own strip painted under the navigation bar, made invisible, with its alpha before. */
    private View navStrip;
    private float navStripAlpha = 1f;
    /** The page's column, let down to the window's bottom, and the inset it kept before. */
    private View column;
    private int columnMargin = -1, columnPadding = -1, columnHeight = Integer.MIN_VALUE;

    /**
     * Lets the page run under the system's navigation bar: the window's navigation bar goes clear,
     * the strip the app paints under it goes invisible, and the column holding the page and the
     * app's bar gives up the inset it kept for the navigation bar. Checked every frame, since the
     * app may put an inset back when the window's insets change.
     */
    private void openNavBar() {
        int nav = navBottom();
        if (nav <= 0) return;
        android.view.Window w = act.getWindow();
        if (!navColorSaved) {
            navColorSaved = true;
            navColor = w.getNavigationBarColor();
            if (Build.VERSION.SDK_INT >= 29) navContrast = w.isNavigationBarContrastEnforced();
        }
        if (w.getNavigationBarColor() != Color.TRANSPARENT) w.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 29 && w.isNavigationBarContrastEnforced()) w.setNavigationBarContrastEnforced(false);
        if (!(content instanceof ViewGroup)) return;
        ViewGroup page = (ViewGroup) content;
        int slack = dp(2);
        // the strip: a full-width view of the content sitting just where the navigation bar is
        if (navStrip == null || navStrip.getParent() != page) {
            navStrip = null;
            for (int i = 0; i < page.getChildCount(); i++) {
                View c = page.getChildAt(i);
                if (c.getHeight() > 0 && Math.abs(c.getHeight() - nav) <= slack && c.getWidth() >= decor.getWidth() * 0.9f
                    && Math.abs(c.getBottom() - page.getHeight()) <= slack) {
                    navStrip = c;
                    navStripAlpha = c.getAlpha() > 0f ? c.getAlpha() : 1f;
                    break;
                }
            }
        }
        if (navStrip != null && navStrip.getAlpha() != 0f) navStrip.setAlpha(0f);
        // the column: the content's child holding the app's bar
        View col = null;
        for (View v = src.anchor(); v != null && v.getParent() instanceof View; v = (View) v.getParent()) {
            if (v.getParent() == page) { col = v; break; }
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
        // otherwise the column stops short of the window's bottom by the navigation bar's height
        // some other way (a set height, a parent's inset): it is made that much taller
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

    private int pagePadding = -1;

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
            if (columnPadding >= 0) col.setPadding(col.getPaddingLeft(), col.getPaddingTop(), col.getPaddingRight(), columnPadding);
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

    /** Puts the navigation bar's strip back as the app had it. */
    private void closeNavBar() {
        try {
            if (navColorSaved) {
                android.view.Window w = act.getWindow();
                w.setNavigationBarColor(navColor);
                if (Build.VERSION.SDK_INT >= 29) w.setNavigationBarContrastEnforced(navContrast);
                navColorSaved = false;
            }
            if (navStrip != null) navStrip.setAlpha(navStripAlpha);
        } catch (Throwable ignored) {
        }
        navStrip = null;
        closeColumn();
    }

    private void dump() {
        try {
            SharedPreferences sp = act.getSharedPreferences("fbglass", 0);
            String key = "dumped" + DUMP_REV + "_" + act.getPackageManager().getPackageInfo(act.getPackageName(), 0).versionName;
            if (sp.getBoolean(key, false)) return;
            sp.edit().putBoolean(key, true).apply();
            ViewDump.write(act, decor, "source=" + src.getClass().getSimpleName() + " tabs=" + src.count()
                + " anchor=" + src.anchor().getClass().getName() + " hidden=" + hiddenView.getClass().getName()
                + " nav=" + navBottom() + " navStrip=" + (navStrip != null) + " column=" + (column != null)
                + " columnMargin=" + columnMargin + " columnPadding=" + columnPadding + " columnHeight=" + columnHeight + " pagePadding=" + pagePadding);
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ icons

    /** A notification badge's red (Facebook's #E41E3F and the like). */
    private static boolean badgeRed(int p) {
        int r = Color.red(p), g = Color.green(p), b = Color.blue(p);
        return r > 170 && r - g > 90 && r - b > 50;
    }

    /**
     * A picture rather than an icon (the profile photo): its opaque pixels vary a lot in
     * brightness. An icon is one colour (white, grey or Facebook's blue) with soft edges.
     */
    private static boolean picture(Bitmap bm) {
        int w = bm.getWidth(), h = bm.getHeight();
        double sum = 0, sq = 0;
        int n = 0;
        for (int y = 0; y < h; y += 2) for (int x = 0; x < w; x += 2) {
            int p = bm.getPixel(x, y);
            if (Color.alpha(p) < 220 || badgeRed(p)) continue;
            double lum = 0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p);
            sum += lum;
            sq += lum * lum;
            n++;
        }
        if (n < 20) return false;
        double mean = sum / n;
        return Math.sqrt(Math.max(0, sq / n - mean * mean)) > 32;
    }

    /** [bm] split into the icon (index 0) and the red badge on it (index 1, null when none). */
    private static Bitmap[] split(Bitmap bm) {
        int w = bm.getWidth(), h = bm.getHeight();
        int[] px = new int[w * h];
        bm.getPixels(px, 0, w, 0, 0, w, h);
        int[] badge = null;
        for (int i = 0; i < px.length; i++) {
            if (Color.alpha(px[i]) > 24 && badgeRed(px[i])) {
                if (badge == null) badge = new int[px.length];
                badge[i] = px[i];
                px[i] = 0;
            }
        }
        if (badge == null) return new Bitmap[]{bm, null};
        // the badge's white number stays with the badge: white pixels inside the red's bounds
        int l = w, t = h, r = -1, b = -1;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            if (badge[y * w + x] != 0) {
                if (x < l) l = x;
                if (x > r) r = x;
                if (y < t) t = y;
                if (y > b) b = y;
            }
        }
        for (int y = t; y <= b; y++) for (int x = l; x <= r; x++) {
            int i = y * w + x;
            if (px[i] != 0) { badge[i] = px[i]; px[i] = 0; }
        }
        Bitmap icon = Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888);
        Bitmap bad = Bitmap.createBitmap(badge, w, h, Bitmap.Config.ARGB_8888);
        return new Bitmap[]{icon, bad};
    }

    /** Light icons on Facebook's bar mean a dark theme (Facebook's own dark mode, not the phone's). */
    private boolean darkFromIcons(List<Bitmap> shots) {
        double sum = 0;
        int n = 0;
        for (int k = 0; k < shots.size(); k++) {
            if (k == selected) continue;  // the selected icon is blue
            Bitmap bm = shots.get(k);
            if (picture(bm)) continue;
            for (int y = 0; y < bm.getHeight(); y += 2) for (int x = 0; x < bm.getWidth(); x += 2) {
                int p = bm.getPixel(x, y);
                if (Color.alpha(p) < 200 || badgeRed(p)) continue;
                sum += 0.299 * Color.red(p) + 0.587 * Color.green(p) + 0.114 * Color.blue(p);
                n++;
            }
        }
        if (n == 0) {
            int ui = act.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            return ui == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        }
        return sum / n > 128;
    }

    /**
     * Takes the tab icons again (selection changed, a badge came or went). Each picture is kept as
     * that tab's selected or unselected form, by what Facebook shows for it now, so a later switch
     * can fade between the two forms right away, with the capsule, instead of waiting for Facebook.
     */
    private void refreshIcons() {
        if (icons.size() != src.count()) return;
        int sel = src.selected();
        List<Bitmap> shots = new ArrayList<>();
        for (int i = 0; i < src.count(); i++) shots.add(src.snapshot(i));
        followTheme(shots);
        for (int i = 0; i < shots.size(); i++) {
            Bitmap bm = shots.get(i);
            if (bm != null) setIcon(i, bm, i == sel);
        }
        visuals();
    }

    /**
     * The app switched between dark and light without a restart: the glass takes the new theme's
     * colours. Two refreshes in a row must agree, so an icon caught mid-change doesn't flip it.
     */
    private void followTheme(List<Bitmap> shots) {
        List<Bitmap> seen = new ArrayList<>();
        for (Bitmap bm : shots) if (bm != null) seen.add(bm);
        if (seen.size() != shots.size() || seen.isEmpty()) return;
        boolean dark = darkFromIcons(seen);
        if (dark == night) { themeVotes = 0; return; }
        if (++themeVotes < 2) return;
        themeVotes = 0;
        night = dark;
        barBg = new HoleDrawable(GlassSkin.forSurface(d, night, lens != null));
        glassBar.setBackground(barBg);
        capFrost.setColor(night ? Color.argb(46, 255, 255, 255) : Color.argb(22, 0, 0, 0));
        capGlass.setContentColor(night ? Color.WHITE : Color.argb(200, 255, 255, 255));
        // the stored forms are the old theme's: each tab's next picture replaces them
        for (int i = 0; i < offBmp.size(); i++) { offBmp.set(i, null); onBmp.set(i, null); }
    }

    private void setIcon(int i, Bitmap bm, boolean on) {
        boolean pic = picture(bm);
        Bitmap[] parts = pic ? new Bitmap[]{bm, null} : split(bm);
        Bitmap had = on ? onBmp.get(i) : offBmp.get(i);
        if (on) onBmp.set(i, parts[0]);
        else offBmp.set(i, parts[0]);
        boolean same = had != null && had.sameAs(parts[0]);
        if (!same) saveForm(i, parts[0], on);
        // nothing changed (the usual case every few seconds): the views keep what they show
        if (same && tinted.get(i) == !pic && sameBitmap(badgeBitmap(i), parts[1])) return;
        showForms(i, parts, pic);
    }

    private Bitmap badgeBitmap(int i) {
        Drawable b = badges.get(i).getDrawable();
        return b instanceof BitmapDrawable ? ((BitmapDrawable) b).getBitmap() : null;
    }

    private static boolean sameBitmap(Bitmap a, Bitmap b) {
        if (a == null || b == null) return a == b;
        return a == b || a.sameAs(b);
    }

    /** Puts tab [i]'s stored forms (and the badge in [parts], if any) on its views. */
    private void showForms(int i, Bitmap[] parts, boolean pic) {
        // a form not seen yet borrows the other one
        Bitmap off = offBmp.get(i) != null ? offBmp.get(i) : parts[0];
        Bitmap onb = onBmp.get(i) != null ? onBmp.get(i) : parts[0];
        ImageView iv = icons.get(i), ivOn = iconsOn.get(i), halo = halos.get(i), badge = badges.get(i);
        iv.setImageDrawable(new BitmapDrawable(act.getResources(), off));
        ivOn.setImageDrawable(new BitmapDrawable(act.getResources(), onb));
        halo.setImageDrawable(new BitmapDrawable(act.getResources(), onb));
        if (parts[1] != null) {
            badge.setImageDrawable(new BitmapDrawable(act.getResources(), parts[1]));
            badge.setVisibility(View.VISIBLE);
        } else {
            badge.setImageDrawable(null);
            badge.setVisibility(View.GONE);
        }
        tinted.set(i, !pic);
        int size = dp(pic ? 28 : 26);
        // the icon keeps its own proportions; the box is a square around the larger side
        for (View v : new View[]{iv, ivOn, halo, badge}) {
            ViewGroup.LayoutParams lp = v.getLayoutParams();
            if (lp.width != size || lp.height != size) {
                lp.width = size;
                lp.height = size;
                v.setLayoutParams(lp);
            }
        }
    }

    /**
     * Each form is also kept on disk, by the tab's name and the theme, so after a restart the
     * first switch already has the form of the tab Facebook opened on.
     */
    private java.io.File formFile(int i, boolean on) {
        String name = act.getPackageName() + "_" + src.name(i)
            + "_" + (night ? "d" : "l") + "_" + (on ? "on" : "off") + ".png";
        java.io.File dir = new java.io.File(act.getCacheDir(), "fbglass_icons");
        if (!dir.isDirectory()) dir.mkdirs();
        return new java.io.File(dir, name);
    }

    private void saveForm(int i, Bitmap bm, boolean on) {
        try (java.io.FileOutputStream out = new java.io.FileOutputStream(formFile(i, on))) {
            bm.compress(Bitmap.CompressFormat.PNG, 100, out);
        } catch (Throwable ignored) {
        }
    }

    /** Fills in a form of tab [i] not seen in this run from the one kept on disk. */
    private void loadMissingForm(int i) {
        try {
            boolean on = onBmp.get(i) == null;
            if (!on && offBmp.get(i) != null) return;
            java.io.File f = formFile(i, on);
            if (!f.isFile()) return;
            Bitmap bm = android.graphics.BitmapFactory.decodeFile(f.getPath());
            if (bm == null) return;
            bm = bm.copy(Bitmap.Config.ARGB_8888, false);
            if (on) onBmp.set(i, bm);
            else offBmp.set(i, bm);
            Bitmap other = on ? offBmp.get(i) : onBmp.get(i);
            showForms(i, new Bitmap[]{other, badgeBitmap(i)}, !tinted.get(i));
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------------ the glass bar

    private void buildGlass() {
        selected = src.selected();
        if (selected < 0) selected = 0;
        List<Bitmap> shots = new ArrayList<>();
        for (int i = 0; i < src.count(); i++) {
            Bitmap bm = src.snapshot(i);
            shots.add(bm != null ? bm : Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888));
        }
        night = darkFromIcons(shots);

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
        dlp.leftMargin = navSide(true) + dp(16);
        dlp.rightMargin = navSide(false) + dp(16);
        dlp.bottomMargin = navBottom() + dp(12);
        decor.addView(dock, dlp);

        glassBar = new FrameLayout(act);
        glassBar.setClipChildren(false);
        barBg = new HoleDrawable(GlassSkin.forSurface(d, night, lensOn));
        glassBar.setBackground(barBg);
        dock.addView(glassBar, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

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

        items = new LinearLayout(act);
        items.setOrientation(LinearLayout.HORIZONTAL);
        glassBar.addView(items, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        for (int i = 0; i < src.count(); i++) {
            FrameLayout item = new FrameLayout(act);
            item.setClipChildren(false);
            ImageView halo = new ImageView(act);
            halo.setScaleType(ImageView.ScaleType.FIT_CENTER);
            halo.setAlpha(0f);
            if (Build.VERSION.SDK_INT >= 31) halo.setRenderEffect(RenderEffect.createBlurEffect(5 * d, 5 * d, Shader.TileMode.DECAL));
            item.addView(halo, new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
            ImageView iv = new ImageView(act);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            item.addView(iv, new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
            ImageView ivOn = new ImageView(act);
            ivOn.setScaleType(ImageView.ScaleType.FIT_CENTER);
            ivOn.setAlpha(0f);
            item.addView(ivOn, new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
            ImageView badge = new ImageView(act);
            badge.setScaleType(ImageView.ScaleType.FIT_CENTER);
            badge.setVisibility(View.GONE);
            item.addView(badge, new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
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
        // the icons as seen through the pressed drop, magnified
        ghostIcons = new GhostIcons(act);
        List<View> ghosts = new ArrayList<>();
        for (int i = 0; i < icons.size(); i++) { ghosts.add(icons.get(i)); ghosts.add(iconsOn.get(i)); ghosts.add(badges.get(i)); }
        ghostIcons.icons = ghosts;
        glassBar.addView(ghostIcons, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        items.setOnTouchListener((v, ev) -> {
            final boolean[] res = {true};
            safe(() -> res[0] = onTouch(ev));
            return res[0];
        });
        nextRefresh = android.os.SystemClock.uptimeMillis() + 2000;
        dock.post(() -> safe(() -> placeCapsule(false)));
    }

    private int navBottom() {
        WindowInsets in = decor.getRootWindowInsets();
        if (in == null) return 0;
        if (Build.VERSION.SDK_INT >= 30) return in.getInsets(WindowInsets.Type.navigationBars()).bottom;
        return in.getSystemWindowInsetBottom();
    }

    /** The navigation bar's (and a cutout's) width on the left or right side, in landscape. */
    private int navSide(boolean left) {
        WindowInsets in = decor.getRootWindowInsets();
        if (in == null || Build.VERSION.SDK_INT < 30) return 0;
        android.graphics.Insets i = in.getInsets(WindowInsets.Type.navigationBars() | WindowInsets.Type.displayCutout());
        return left ? i.left : i.right;
    }

        private boolean imeOpen() {
        WindowInsets in = decor.getRootWindowInsets();
        return in != null && Build.VERSION.SDK_INT >= 30 && in.isVisible(WindowInsets.Type.ime());
    }

    // ------------------------------------------------------------------ every frame

    private void frame() {
        if (src == null || !src.attached()) {
            // the app rebuilt its bar: attach to the new one
            if (!rebind()) {
                hideDock();
                return;
            }
        }
        View row = src.anchor();
        if (!atBottom(row) && row.getTranslationY() == 0f && row.isShown()) {
            // the tab bar moved to the top: that one stays the app's
            if (hiddenView.getAlpha() == 0f) unfold(src, hiddenView);
            hideDock();
            return;
        }
        // the app hides or slides away its bar on some screens (viewers, scrolling): so do we
        row.getLocationInWindow(loc);
        // half of the row slid off the window's bottom counts as hidden
        boolean onScreen = loc[1] + row.getHeight() * 0.5f < decor.getHeight() - dp(2);
        boolean fbShown = row.isShown() && onScreen && !imeOpen();
        if (fbShown) {
            fold();
            outOfWay = true;
        } else {
            // a screen without the tab bar (an open chat): the bar stays invisible, but the page
            // gets its own layout back, so nothing slides under the navigation bar there
            if (hiddenView != null && hiddenView.getAlpha() != 0f) hiddenView.setAlpha(0f);
            if (outOfWay) {
                outOfWay = false;
                src.putBack();
                closeNavBar();
            }
        }
        float target = fbShown ? 1f : 0f;
        if (dock.getTag() == null || (Float) dock.getTag() != target) {
            dock.setTag(target);
            dock.animate().cancel();
            if (fbShown) {
                dock.setVisibility(View.VISIBLE);
                dock.animate().alpha(1f).translationY(0f).setDuration(240).start();
            } else {
                dock.animate().alpha(0f).translationY(dp(24)).setDuration(160)
                    .withEndAction(() -> { if (dock != null) dock.setVisibility(View.GONE); }).start();
            }
        }
        FrameLayout.LayoutParams dlp = (FrameLayout.LayoutParams) dock.getLayoutParams();
        int bm = navBottom() + dp(12);
        int lm = navSide(true) + dp(16), rm = navSide(false) + dp(16);
        if (dlp.bottomMargin != bm || dlp.leftMargin != lm || dlp.rightMargin != rm) {
            dlp.bottomMargin = bm;
            dlp.leftMargin = lm;
            dlp.rightMargin = rm;
            dock.setLayoutParams(dlp);
        }
        long now = android.os.SystemClock.uptimeMillis();
        // follow Facebook's own selection (e.g. after the back button)
        if (pressTarget == 0f && !dragging && now - lastSelPoll >= 100) {
            lastSelPoll = now;
            int s = src.selected();
            if (s >= 0 && s != selected) {
                selected = s;
                placeCapsule(true);
                // the stored forms cover the switch; the new pictures are taken once Facebook's
                // own icon change has finished
                nextRefresh = Math.min(nextRefresh, now + 600);
            }
        }
        if (now >= nextRefresh && pressP < 0.01f && fbShown) {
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

    private void hideDock() {
        if (dock != null && dock.getVisibility() != View.GONE) {
            dock.animate().cancel();
            dock.setVisibility(View.GONE);
            dock.setTag(0f);
        }
        updateLens();
    }

    /** Finds the app's new tab bar; false while it isn't there yet. */
    private boolean rebind() {
        if (lostFrames++ % 15 != 0) return false;
        TabSource ns = finder.find(decor);
        if (ns == null) return false;
        View a = ns.anchor();
        if (a.getWidth() == 0 || a.getHeight() == 0 || ns.count() < 3) return false;
        View nh = ns.hidden();
        if (hiddenView != null && nh != hiddenView) unfold(src, hiddenView);
        if (ns.count() != itemViews.size()) {
            // a different set of tabs: build the glass bar again from the new icons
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
        // nothing of the glass shows (an open chat, a viewer, the keyboard): the page is drawn
        // without the shader instead of through an empty one on every frame
        if (!on) l.clear();
        else l.apply();
    }

    // ------------------------------------------------------------------ capsule (spring physics, as in Lucent)

    private float capX, capV, capTarget, pressP, pressV, pressTarget, stretch;
    private boolean capRunning, capLayout, dragging, longPressed;
    private long capLast;
    private float downX;
    private int lastTick = -1;
    private final RectF capRect = new RectF();

    private int count() { return itemViews.size(); }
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
        if (dock == null || capsule == null || itemViews.isEmpty()) return;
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
            float near = Math.max(0f, Math.min(1f, 1f - Math.abs(tc - capX) / Math.max(1f, tw)));
            // pressed: the icons under the drop look magnified
            float s = 1f + 0.16f * Math.min(1.2f, p) * near;
            View item = itemViews.get(i);
            item.setScaleX(s);
            item.setScaleY(s);
            ImageView iv = icons.get(i), ivOn = iconsOn.get(i), halo = halos.get(i);
            // the filled form comes in as the capsule arrives and goes as it leaves
            float fill = near * near * (3f - 2f * near);
            boolean two = onBmp.get(i) != null && offBmp.get(i) != null;
            iv.setAlpha(two ? 1f - fill : 1f);
            ivOn.setAlpha(two ? fill : 0f);
            if (tinted.get(i)) {
                int c = blend(dim, glow, near);
                iv.setColorFilter(c, PorterDuff.Mode.SRC_IN);
                ivOn.setColorFilter(c, PorterDuff.Mode.SRC_IN);
                halo.setColorFilter(glow, PorterDuff.Mode.SRC_IN);
                halo.setAlpha(near * (night ? 0.95f : 0.45f));
            } else {
                iv.clearColorFilter();
                ivOn.clearColorFilter();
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
            for (ImageView iv : iconsOn) GhostIcons.cutUnder(iv, ghostIcons.capWin, g, cutTmp);
            for (ImageView bv : badges) GhostIcons.cutUnder(bv, ghostIcons.capWin, g, cutTmp);
            ghostIcons.invalidate();
        }
        if (p > 0.01f) barBg.setHole(capRect, capRect.height() / 2f, Math.min(1f, p));
        else barBg.setHole(null, 0f, 1f);
        dock.invalidate();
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
        try {
            src.click(i, true);
        } catch (Throwable ignored) { }
    }

    private boolean onTouch(MotionEvent ev) {
        float tw = tabW();
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (items.getParent() != null) items.getParent().requestDisallowInterceptTouchEvent(true);
                downX = ev.getX();
                dragging = false;
                longPressed = false;
                lastTick = (int) (ev.getX() / tw);
                pressTarget = 1f;
                startCapsule();
                items.postDelayed(longPress, 480);
                break;
            case MotionEvent.ACTION_MOVE:
                if (longPressed) break;
                if (!dragging && Math.abs(ev.getX() - downX) > ViewConfiguration.get(act).getScaledTouchSlop()) {
                    dragging = true;
                    items.removeCallbacks(longPress);
                }
                if (dragging) {
                    capTarget = Math.max(tabCenter(0), Math.min(tabCenter(count() - 1), ev.getX()));
                    startCapsule();
                }
                break;
            case MotionEvent.ACTION_UP: {
                items.removeCallbacks(longPress);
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
                placeCapsule(true);
                // the app does the rest (switching, scrolling to the top on a second tap)
                try {
                    src.click(i, false);
                } catch (Throwable t) {
                    Log.e(TAG, "tab click", t);
                }
                nextRefresh = Math.min(nextRefresh, android.os.SystemClock.uptimeMillis() + 600);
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

    // ------------------------------------------------------------------ undo

    private void restore() {
        failed = true;
        try {
            unfold(src, hiddenView);
        } catch (Throwable ignored) { }
        removeGlass();
        try { if (decor != null) decor.getViewTreeObserver().removeOnPreDrawListener(this); } catch (Throwable ignored) { }
    }

    /** The screen is going away: stop everything that still points at it. */
    private void destroy() {
        failed = true;
        removeGlass();
        try { if (decor != null) decor.getViewTreeObserver().removeOnPreDrawListener(this); } catch (Throwable ignored) { }
    }

    private void removeGlass() {
        try { Choreographer.getInstance().removeFrameCallback(capFrame); } catch (Throwable ignored) { }
        capRunning = false;
        capLast = 0;
        try { if (items != null) items.removeCallbacks(longPress); } catch (Throwable ignored) { }
        try { if (dock != null) { dock.animate().cancel(); decor.removeView(dock); } } catch (Throwable ignored) { }
        try { if (lens != null) lens.clear(); } catch (Throwable ignored) { }
        dock = null;
        glassBar = null;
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
}
