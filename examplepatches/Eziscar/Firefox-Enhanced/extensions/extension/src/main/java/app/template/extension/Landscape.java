package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.*;
import android.os.Build;
import android.os.SystemClock;
import android.view.*;

import java.util.*;

/**
 * Landscape on phones: the page takes the whole screen. Over it float Firefox's own bar (as a
 * corner pill, two pills or a docked bar) with a search button, or one slim bar at the top.
 */
public final class Landscape extends View {
    private static final WeakHashMap<Activity, Landscape> VIEWS = new WeakHashMap<>();

    public static boolean sideways(Context c) {
        Configuration now = c.getResources().getConfiguration();
        return now.orientation == Configuration.ORIENTATION_LANDSCAPE
                && now.smallestScreenWidthDp < 600;
    }

    /** Called by the patch: makes Firefox fill its navigation bar in landscape too. */
    public static boolean force(Context c) {
        return sideways(c) && c.getSharedPreferences("firefox_mods", 0).getInt("shape", 0) != 3;
    }

    private final Activity activity;
    private final float dp;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF leftPill = new RectF(), rightPill = new RectF();
    private final RectF search = new RectF(), toggle = new RectF(), strip = new RectF();
    private final RectF unified = new RectF();
    /** What each view looked like before landscape changed it. */
    private final Map<View, int[]> saved = new WeakHashMap<>();
    private final Set<View> bars = Collections.newSetFromMap(new WeakHashMap<View, Boolean>());
    private final Map<View, String> sized = new WeakHashMap<>();
    private View bar, toolbar;
    private Bitmap picture, raw;
    private int split, type, surface;
    private float toolbarBottom;
    private long drawn, asked;
    private boolean collapsed, searching, sawSearch;
    private RectF touched;

    private Landscape(Activity activity) {
        super(activity);
        this.activity = activity;
        dp = activity.getResources().getDisplayMetrics().density;
    }

    static void hide(Activity a) {
        Landscape view = VIEWS.get(a);
        if (view != null) view.setVisibility(GONE);
    }

    /** Runs before each frame. True while landscape handles the bars itself. */
    static boolean apply(Activity a, View root, SharedPreferences prefs) {
        Landscape view = VIEWS.get(a);
        if (!force(a)) return view != null && view.restore(root);
        if (view == null) {
            view = new Landscape(a);
            ((ViewGroup) root).addView(view, new ViewGroup.LayoutParams(-1, -1));
            VIEWS.put(a, view);
        }
        return view.update(root, prefs);
    }

    private static View last(Activity a, View root, String name) {
        View found = null;
        for (View one : FirefoxMods.all(a, root, name)) {
            if (one.getParent() instanceof View && ((View) one.getParent()).isShown()) found = one;
        }
        return found;
    }

    /** {visibility, left, top, right, bottom margins, left, top, right paddings} */
    private int[] remember(View v) {
        int[] was = saved.get(v);
        if (was != null) return was;
        was = new int[] {v.getVisibility(), 0, 0, 0, 0,
                v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight()};
        if (v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            was[1] = m.leftMargin;
            was[2] = m.topMargin;
            was[3] = m.rightMargin;
            was[4] = m.bottomMargin;
        }
        saved.put(v, was);
        return was;
    }

    private static void margins(View v, int l, int t, int r, int b) {
        if (!(v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) return;
        ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
        if (m.leftMargin == l && m.topMargin == t && m.rightMargin == r && m.bottomMargin == b) return;
        m.setMargins(l, t, r, b);
        v.setLayoutParams(m);
    }

    private boolean update(View root, SharedPreferences prefs) {
        toolbar = last(activity, root, "composable_toolbar");
        View next = null;
        for (View one : FirefoxMods.all(activity, root, "navigation_bar")) {
            if (one.isShown()) next = one;
        }
        // Firefox's own search screen: give it the whole address bar back.
        boolean editing = Boolean.TRUE.equals(Motion.searching());
        if (editing) sawSearch = true;
        if (searching && (sawSearch ? !editing : SystemClock.uptimeMillis() - asked > 1500)) {
            searching = false;
        }
        if (searching || editing) {
            setVisibility(GONE);
            if (toolbar != null) {
                int[] was = remember(toolbar);
                toolbar.setVisibility(VISIBLE);
                margins(toolbar, was[1], was[2], was[3], was[4]);
            }
            return true;
        }
        if (next == null || !(next.getParent() instanceof View)) return restore(root);
        if (next != bar) picture = raw = null;
        bar = next;
        if (Weather.typing(root)) {
            setVisibility(GONE);
            bar.setTranslationX(root.getWidth() * 2);
            return true;
        }
        type = prefs.getInt("landscape", 2);
        surface = FirefoxMods.surfaceOf(activity);
        fill(root);
        place(root, prefs);
        return true;
    }

    /** No status bar, no camera strip, no toolbar room: the page gets everything. */
    private void fill(View root) {
        Window window = activity.getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsets insets = root.getRootWindowInsets();
            WindowInsetsController c = window.getInsetsController();
            if (c != null && insets != null && insets.isVisible(WindowInsets.Type.statusBars())) {
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                c.hide(WindowInsets.Type.statusBars());
            }
        }
        WindowManager.LayoutParams params = window.getAttributes();
        if (Build.VERSION.SDK_INT >= 28 && params.layoutInDisplayCutoutMode
                != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES) {
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(params);
        }
        // The unified bar is drawn here, so Firefox's own is never needed until you search.
        int slim = type == 3 ? (int) (52 * dp) : 0;
        toolbarBottom = slim;
        if (toolbar != null) {
            int[] was = remember(toolbar);
            margins(toolbar, was[1], was[2], was[3], was[4]);
            if (toolbar.getVisibility() != GONE) toolbar.setVisibility(GONE);
        }
        for (View home : FirefoxMods.all(activity, root, "homepageView")) {
            widen(home, root);
            int[] was = remember(home);
            margins(home, was[1], slim > 0 ? slim : was[2], was[3], was[4]);
        }
        for (View page : FirefoxMods.all(activity, root, "swipeRefresh")) {
            int[] was = remember(page);
            margins(page, was[1], slim, was[3], 0);
            page.setTranslationY(0);
            widen(page, root);
            View engine = Immersive.engine(page);
            if (engine != null) {
                String size = engine.getWidth() + "x" + engine.getHeight();
                if (!size.equals(sized.put(engine, size))) Immersive.room(engine, 0);
            }
        }
    }

    /** Removes the side strips that containers keep free for the camera and status bar. */
    private void widen(View child, View root) {
        for (Object p = child.getParent(); p instanceof View && p != root; p = ((View) p).getParent()) {
            View parent = (View) p;
            int[] before = remember(parent);
            if (parent.getPaddingLeft() != 0 || parent.getPaddingTop() != 0
                    || parent.getPaddingRight() != 0) {
                parent.setPadding(0, 0, 0, parent.getPaddingBottom());
            }
            margins(parent, 0, 0, 0, before[4]);
        }
    }

    private void place(View root, SharedPreferences prefs) {
        WindowInsets insets = root.getRootWindowInsets();
        int left = insets == null ? 0 : insets.getStableInsetLeft();
        int right = insets == null ? 0 : insets.getStableInsetRight();
        boolean mirror = type == 1 || type == 3;
        int parent = ((View) bar.getParent()).getWidth();
        int pad = (int) (12 * dp), narrow = (int) (268 * dp);
        int tall = (int) ((type == 2 ? 56 : 52) * dp);
        int l = mirror ? parent - narrow : type == 0 ? parent - narrow - right - pad : left;
        int r = mirror ? 0 : type == 0 ? right + pad : right + (int) (112 * dp);
        int b = type == 2 ? 0 : (int) (prefs.getInt("bottom_gap", 8) * dp);
        ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
        boolean fresh = bars.add(bar);
        String look = type + "," + prefs.getInt("shape", 0);
        if (fresh || m.width != -1 || m.height != tall || m.leftMargin != l || m.rightMargin != r
                || m.bottomMargin != b || !look.equals(bar.getTag())) {
            bar.setTag(look);
            m.width = -1;
            m.height = tall;
            m.setMargins(l, 0, r, b);
            bar.setLayoutParams(m);
            bar.setForeground(null);
            bar.setBackgroundColor(surface);
            if (bar instanceof ViewGroup && ((ViewGroup) bar).getChildCount() > 0) {
                ((ViewGroup) bar).getChildAt(0).setTranslationY(0);
            }
            float radius = type == 0 ? (prefs.getInt("shape", 0) == 2 ? 14 : 26) * dp : 0;
            bar.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View v, Outline o) {
                    o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius);
                }
            });
            bar.setClipToOutline(true);
            bar.setElevation(type == 0 ? 6 * dp : 0);
        }
        bar.setAlpha(1);
        bar.setTranslationY(0);
        bar.setTranslationX(mirror || collapsed ? parent * 2 : 0);
        setVisibility(VISIBLE);
        if (mirror) snapshot();

        int[] mine = new int[2], at = new int[2];
        getLocationInWindow(mine);
        bar.getLocationInWindow(at);
        float y = at[1] - mine[1], w = getWidth(), end = w - right - pad;
        float round = 52 * dp, small = 36 * dp;
        leftPill.setEmpty();
        rightPill.setEmpty();
        search.setEmpty();
        toggle.setEmpty();
        strip.setEmpty();
        unified.setEmpty();
        float half = picture == null ? 0 : picture.getWidth() - split;
        if (type == 3) {
            unified.set(left + 8 * dp, 4 * dp, w - right - 8 * dp, 48 * dp);
            if (picture != null) {
                leftPill.set(unified.left + 2 * dp, 6 * dp, unified.left + 2 * dp + split, 46 * dp);
                rightPill.set(unified.right - 2 * dp - half, 6 * dp, unified.right - 2 * dp, 46 * dp);
                search.set(leftPill.right + 4 * dp, 9 * dp, rightPill.left - 4 * dp, 43 * dp);
            }
        } else if (collapsed) {
            toggle.set(end - 44 * dp, y + 4 * dp, end, y + 48 * dp);
        } else if (type == 2) {
            strip.set(w - right - 112 * dp, y, w, y + tall);
            search.set(strip.left + 6 * dp, y + 4 * dp, strip.left + 54 * dp, y + 52 * dp);
            toggle.set(search.right + 8 * dp, y + 10 * dp, search.right + 44 * dp, y + 46 * dp);
        } else {
            float edge = end - narrow;
            if (type == 1) {
                leftPill.set(left + pad, y, left + pad + split, y + round);
                rightPill.set(end - half, y, end, y + round);
                edge = rightPill.left;
            }
            search.set(edge - 8 * dp - round, y, edge - 8 * dp, y + round);
            toggle.set(search.left - 8 * dp - small, y + 8 * dp, search.left - 8 * dp, y + 44 * dp);
        }
        invalidate();
    }

    private void snapshot() {
        long now = SystemClock.uptimeMillis();
        if (now - drawn <= 150 || bar.getWidth() <= 0 || bar.getHeight() <= 0) return;
        drawn = now;
        try {
            Bitmap shot = Bitmap.createBitmap(bar.getWidth(), bar.getHeight(), Bitmap.Config.ARGB_8888);
            ViewGroup group = (ViewGroup) bar;
            Canvas canvas = new Canvas(shot);
            for (int i = 0; i < group.getChildCount(); i++) group.getChildAt(i).draw(canvas);
            if (raw == null || !shot.sameAs(raw)) {
                raw = shot;
                read(shot);
            }
        } catch (RuntimeException e) {
            android.util.Log.w("FirefoxMods", "Could not draw the landscape bar", e);
        }
    }

    private static boolean differs(int a, int b) {
        return Math.abs(Color.alpha(a) - Color.alpha(b)) + Math.abs(Color.red(a) - Color.red(b))
                + Math.abs(Color.green(a) - Color.green(b))
                + Math.abs(Color.blue(a) - Color.blue(b)) > 40;
    }

    /** Clears the bar's background and picks a gap between buttons to cut at. */
    private void read(Bitmap source) {
        int w = source.getWidth(), h = source.getHeight();
        int[] pixels = new int[w * h];
        source.getPixels(pixels, 0, w, 0, 0, w, h);
        boolean[] used = new boolean[w];
        for (int y = 0; y < h; y++) {
            int ground = pixels[y * w + 1];
            for (int x = 0; x < w; x++) {
                if (!differs(pixels[y * w + x], ground)) pixels[y * w + x] = 0;
                else if (y > h / 8 && y < h - h / 8) used[x] = true;
            }
        }
        // Every mark counts, however thin: the menu's three dots are only a few dp wide.
        List<int[]> marks = new ArrayList<>();
        for (int x = 0; x < w; x++) {
            if (!used[x]) continue;
            int[] end = marks.isEmpty() ? null : marks.get(marks.size() - 1);
            if (end != null && x - end[1] <= 14 * dp) end[1] = x;
            else marks.add(new int[] {x, x});
        }
        int half = (marks.size() + 1) / 2;
        split = marks.size() < 2 ? w * 3 / 5 : (marks.get(half - 1)[1] + marks.get(half)[0]) / 2;
        picture = Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888);
    }

    private void circle(Canvas canvas, RectF at) {
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(surface);
        paint.setShadowLayer(6 * dp, 0, 2 * dp, 0x55000000);
        canvas.drawOval(at, paint);
        paint.clearShadowLayer();
        paint.setColor(Reflect.night(activity) ? 0xFFE6E1E5 : 0xFF1D1B20);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2 * dp);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        SharedPreferences prefs = activity.getSharedPreferences("firefox_mods", 0);
        boolean soft = prefs.getInt("shape", 0) == 2;
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(surface);
        if (!strip.isEmpty()) canvas.drawRect(strip, paint);
        if (type == 3) {
            int corners = prefs.getInt("corners", 24);
            float round = Math.min(corners, 22) * dp;
            canvas.drawRect(0, 0, getWidth(), toolbarBottom, paint);
            // Rounded corners on the page under the bar, then the bar itself.
            FirefoxMods.Wedges.draw(canvas, paint, 0, toolbarBottom, getWidth(), corners * dp, true);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Cards.color(activity));
            canvas.drawRoundRect(unified, round, round, paint);
            paint.setColor(surface);
            canvas.drawRoundRect(search, Math.min(corners, 17) * dp, Math.min(corners, 17) * dp, paint);
            String[] page = ShareRow.page();
            String host = page == null ? null : android.net.Uri.parse(page[0]).getHost();
            paint.setColor(Reflect.night(activity) ? 0xFFE6E1E5 : 0xFF1D1B20);
            paint.setTextSize(14 * dp);
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(host == null ? "Search or enter address" : host, search.centerX(),
                    search.centerY() + 5 * dp, paint);
        }
        if (picture != null && !leftPill.isEmpty()) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(surface);
            float radius = (soft ? 14 : 26) * dp;
            if (type == 1) {
                canvas.drawRoundRect(leftPill, radius, radius, paint);
                canvas.drawRoundRect(rightPill, radius, radius, paint);
            }
            // The unified row is slimmer than the bar, so only its middle is shown.
            int h = picture.getHeight(), cut = Math.max(0, (h - (int) leftPill.height()) / 2);
            canvas.drawBitmap(picture, new Rect(0, cut, split, h - cut), leftPill, null);
            canvas.drawBitmap(picture, new Rect(split, cut, picture.getWidth(), h - cut), rightPill, null);
        }
        if (!search.isEmpty() && type != 3) {
            circle(canvas, search);
            float x = search.centerX(), y = search.centerY();
            canvas.drawCircle(x - 2 * dp, y - 2 * dp, 7 * dp, paint);
            canvas.drawLine(x + 3 * dp, y + 3 * dp, x + 9 * dp, y + 9 * dp, paint);
        }
        if (!toggle.isEmpty()) {
            circle(canvas, toggle);
            float x = toggle.centerX(), y = toggle.centerY(), d = collapsed ? -4 * dp : 4 * dp;
            canvas.drawLine(x - d, y - 6 * dp, x + d, y, paint);
            canvas.drawLine(x + d, y, x - d, y + 6 * dp, paint);
        }
        paint.setStyle(Paint.Style.FILL);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        float x = e.getX(), y = e.getY();
        if (action == MotionEvent.ACTION_DOWN) {
            touched = null;
            for (RectF area : new RectF[] {search, toggle, leftPill, rightPill, strip}) {
                if (touched == null && area.contains(x, y)) touched = area;
            }
            if (touched == null) return false;
        }
        if (touched == search || touched == toggle) {
            if (action == MotionEvent.ACTION_UP && touched.contains(x, y)) {
                if (touched == search) openSearch();
                else collapsed = !collapsed;
                getRootView().invalidate();
            }
        } else if ((touched == leftPill || touched == rightPill) && bar != null) {
            float inBar = x - touched.left + (touched == rightPill ? split : 0);
            MotionEvent sent = MotionEvent.obtain(e);
            sent.setLocation(inBar, y - touched.top + Math.max(0, (bar.getHeight() - touched.height()) / 2));
            bar.dispatchTouchEvent(sent);
            sent.recycle();
            drawn = 0;
        }
        return true;
    }

    /** The address bar grows out of the button, then opens Firefox's search. */
    private void openSearch() {
        View field = toolbar;
        if (field == null) return;
        searching = true;
        sawSearch = false;
        asked = SystemClock.uptimeMillis();
        field.setVisibility(VISIBLE);
        field.setTranslationY(0);
        field.setPivotX(search.centerX());
        field.setScaleX(0.1f);
        field.setAlpha(0);
        field.animate().scaleX(1).alpha(1).setDuration(300).setInterpolator(Motion.EASE)
                .withEndAction(() -> {
                    long now = SystemClock.uptimeMillis();
                    for (int action : new int[] {MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP}) {
                        MotionEvent tap = MotionEvent.obtain(now, now, action,
                                field.getWidth() / 2f, field.getHeight() / 2f, 0);
                        field.dispatchTouchEvent(tap);
                        tap.recycle();
                    }
                });
    }

    /** Back in portrait: puts everything back. Returns true if it just did. */
    private boolean restore(View root) {
        setVisibility(GONE);
        searching = false;
        picture = raw = null;
        bar = null;
        if (saved.isEmpty() && bars.isEmpty()) return false;
        for (Map.Entry<View, int[]> one : saved.entrySet()) {
            View v = one.getKey();
            int[] was = one.getValue();
            v.setVisibility(was[0]);
            margins(v, was[1], was[2], was[3], was[4]);
            v.setPadding(was[5], was[6], was[7], v.getPaddingBottom());
        }
        saved.clear();
        for (View v : bars) {
            ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            // A left-over side margin would squeeze the bar to nothing on the narrow screen.
            m.width = -1;
            m.height = -2;
            m.setMargins(0, 0, 0, 0);
            v.setLayoutParams(m);
            v.setTag(null);
            v.setTranslationX(0);
            v.setBackground(null);
            v.setClipToOutline(false);
            v.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            v.setElevation(0);
        }
        bars.clear();
        Window window = activity.getWindow();
        if (!Immersive.on) {
            if (Build.VERSION.SDK_INT >= 30 && window.getInsetsController() != null) {
                window.getInsetsController().show(WindowInsets.Type.statusBars());
            }
            if (Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams params = window.getAttributes();
                params.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT;
                window.setAttributes(params);
            }
        }
        sized.clear();
        root.postDelayed(() -> {
            int room = 0;
            for (String name : new String[] {"composable_toolbar", "navigation_bar"}) {
                for (View v : FirefoxMods.all(activity, root, name)) {
                    if (v.isShown()) room += v.getHeight();
                }
            }
            for (View page : FirefoxMods.all(activity, root, "swipeRefresh")) {
                View engine = Immersive.engine(page);
                if (engine != null) Immersive.room(engine, room);
            }
        }, 400);
        return true;
    }
}
