package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.*;
import android.os.SystemClock;
import android.view.*;
import android.widget.FrameLayout;

import java.util.*;

/**
 * Landscape navigation on phones. The corner pill and docked bar are Firefox's own bar, only
 * resized. The split layout shows two slices of that bar at the two corners.
 */
public final class Landscape extends View {
    private static final WeakHashMap<Activity, Landscape> VIEWS = new WeakHashMap<>();
    private static final Set<View> TURNED = Collections.newSetFromMap(new WeakHashMap<View, Boolean>());

    public static boolean sideways(Context c) {
        Configuration now = c.getResources().getConfiguration();
        return now.orientation == Configuration.ORIENTATION_LANDSCAPE
                && now.smallestScreenWidthDp < 600;
    }

    /** Called by the patch: makes Firefox fill its navigation bar in landscape too. */
    public static boolean force(Context c) {
        return sideways(c) && c.getSharedPreferences("firefox_mods", 0).getInt("shape", 0) != 3;
    }

    /** Lays the bar out for landscape. Returns true if the page should run underneath it. */
    static boolean apply(Activity a, View root, View bar, SharedPreferences prefs, boolean custom) {
        float dp = a.getResources().getDisplayMetrics().density;
        int type = custom ? prefs.getInt("landscape", 2) : -1;
        int parent = ((View) bar.getParent()).getWidth();
        WindowInsets insets = root.getRootWindowInsets();
        int left = insets == null ? 0 : insets.getStableInsetLeft();
        int right = insets == null ? 0 : insets.getStableInsetRight();
        boolean pill = type == 0 || type == 1;
        int pad = (int) (12 * dp), narrow = (int) (268 * dp);
        ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
        int tall = type < 0 ? -2 : (int) ((pill ? 52 : 56) * dp);
        int l = pill ? Math.max(0, parent - narrow - right - pad) : 0;
        int r = pill ? right + pad : 0;
        int b = pill ? (int) (prefs.getInt("bottom_gap", 8) * dp) : 0;
        boolean fresh = TURNED.add(bar);
        if (fresh || m.width != -1 || m.height != tall || m.leftMargin != l || m.rightMargin != r
                || m.bottomMargin != b) {
            m.width = -1;
            m.height = tall;
            m.leftMargin = l;
            m.rightMargin = r;
            m.bottomMargin = b;
            bar.setLayoutParams(m);
            bar.setForeground(null);
            bar.setBackground(null);
            if (type >= 0) bar.setBackgroundColor(FirefoxMods.surfaceOf(a));
            if (bar instanceof ViewGroup && ((ViewGroup) bar).getChildCount() > 0) {
                ((ViewGroup) bar).getChildAt(0).setTranslationY(0);
            }
        }
        float radius = type == 0 ? (prefs.getInt("shape", 0) == 2 ? 14 : 26) * dp : 0;
        if (fresh || bar.getElevation() != (type == 0 ? 6 * dp : 0)) {
            bar.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View v, Outline o) {
                    o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius);
                }
            });
            bar.setClipToOutline(type >= 0);
            bar.setElevation(type == 0 ? 6 * dp : 0);
        }
        Landscape view = VIEWS.get(a);
        if (type != 1) {
            hide(a);
            bar.setTranslationX(0);
            return type == 0;
        }
        if (view == null) {
            view = new Landscape(a);
            ((ViewGroup) root).addView(view, new FrameLayout.LayoutParams(-1, (int) (64 * dp),
                    Gravity.BOTTOM));
            VIEWS.put(a, view);
        }
        view.mirror(root, bar, left, right, b);
        return true;
    }

    /** Back in portrait: undoes every landscape change. Returns true if it just did so. */
    static boolean portrait(Activity a, View bar) {
        hide(a);
        if (!TURNED.remove(bar)) return false;
        // A left-over side margin would squeeze the bar to nothing on the narrow screen.
        ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
        m.width = -1;
        m.height = -2;
        m.leftMargin = m.rightMargin = m.bottomMargin = 0;
        bar.setLayoutParams(m);
        bar.setTranslationX(0);
        bar.setAlpha(1);
        bar.setBackground(null);
        bar.setClipToOutline(false);
        bar.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        bar.setElevation(0);
        bar.setScaleX(1.2f);
        bar.animate().scaleX(1).setDuration(380).setInterpolator(Motion.EASE);
        return true;
    }

    static void hide(Activity a) {
        Landscape view = VIEWS.get(a);
        if (view == null) return;
        view.setVisibility(GONE);
        if (view.bar != null) view.bar.setTranslationX(0);
        view.bar = null;
        view.picture = view.raw = null;
    }

    private final float dp;
    private final Activity activity;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF leftPill = new RectF(), rightPill = new RectF();
    private View bar;
    private Bitmap picture, raw;
    private int split, surface;
    private long drawn;
    private float grow = 1;
    private boolean onRight;

    private Landscape(Activity activity) {
        super(activity);
        this.activity = activity;
        dp = activity.getResources().getDisplayMetrics().density;
        setVisibility(GONE);
    }

    private void mirror(View root, View next, int left, int right, int bottom) {
        FrameLayout.LayoutParams at = (FrameLayout.LayoutParams) getLayoutParams();
        int under = bottom + (root.getRootWindowInsets() == null ? 0
                : root.getRootWindowInsets().getStableInsetBottom());
        if (at.leftMargin != left || at.rightMargin != right || at.bottomMargin != under) {
            at.leftMargin = left;
            at.rightMargin = right;
            at.bottomMargin = under;
            setLayoutParams(at);
        }
        if (bar != next) {
            bar = next;
            raw = picture = null;
            drawn = 0;
            android.animation.ValueAnimator grows = android.animation.ValueAnimator.ofFloat(0, 1);
            grows.setDuration(380).setInterpolator(Motion.EASE);
            grows.addUpdateListener(v -> {
                grow = (float) v.getAnimatedValue();
                invalidate();
            });
            grows.start();
        }
        setVisibility(VISIBLE);
        setAlpha(bar.getAlpha());
        // Narrow and off screen: its buttons sit close together and take the touches sent on.
        ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) bar.getLayoutParams();
        int parent = ((View) bar.getParent()).getWidth(), want = parent - (int) (268 * dp);
        if (m.leftMargin != want) {
            m.leftMargin = want;
            m.rightMargin = 0;
            bar.setLayoutParams(m);
        }
        bar.setTranslationX(parent * 2);
        long now = SystemClock.uptimeMillis();
        if (now - drawn > 150 && bar.getWidth() > 0 && bar.getHeight() > 0) {
            drawn = now;
            try {
                Bitmap shot = Bitmap.createBitmap(bar.getWidth(), bar.getHeight(),
                        Bitmap.Config.ARGB_8888);
                ViewGroup group = (ViewGroup) bar;
                Canvas canvas = new Canvas(shot);
                for (int i = 0; i < group.getChildCount(); i++) group.getChildAt(i).draw(canvas);
                if (raw == null || !shot.sameAs(raw)) {
                    raw = shot;
                    read(shot);
                    invalidate();
                }
            } catch (RuntimeException e) {
                android.util.Log.w("FirefoxMods", "Could not draw the landscape bar", e);
            }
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
        int back = pixels[h / 2 * w + 1];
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
            int[] last = marks.isEmpty() ? null : marks.get(marks.size() - 1);
            if (last != null && x - last[1] <= 14 * dp) last[1] = x;
            else marks.add(new int[] {x, x});
        }
        int half = (marks.size() + 1) / 2;
        split = marks.size() < 2 ? w * 3 / 5 : (marks.get(half - 1)[1] + marks.get(half)[0]) / 2;
        surface = Color.alpha(back) > 200 ? back : FirefoxMods.surfaceOf(activity);
        picture = Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (picture == null) return;
        float pad = 12 * dp, top = getHeight() - picture.getHeight();
        float from = (getWidth() - picture.getWidth()) / 2f;
        float l = from + (pad - from) * grow;
        float r = from + split + (getWidth() - pad - picture.getWidth() + split - from - split) * grow;
        leftPill.set(l, top, l + split, getHeight());
        rightPill.set(r, top, r + picture.getWidth() - split, getHeight());
        boolean soft = activity.getSharedPreferences("firefox_mods", 0).getInt("shape", 0) == 2;
        float radius = (soft ? 14 : 26) * dp;
        paint.setColor(surface);
        canvas.drawRoundRect(leftPill, radius, radius, paint);
        canvas.drawRoundRect(rightPill, radius, radius, paint);
        int h = picture.getHeight();
        canvas.drawBitmap(picture, new Rect(0, 0, split, h), leftPill, null);
        canvas.drawBitmap(picture, new Rect(split, 0, picture.getWidth(), h), rightPill, null);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (bar == null) return false;
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
            onRight = rightPill.contains(e.getX(), e.getY());
            if (!onRight && !leftPill.contains(e.getX(), e.getY())) return false;
        }
        RectF pill = onRight ? rightPill : leftPill;
        MotionEvent sent = MotionEvent.obtain(e);
        sent.setLocation(e.getX() - pill.left + (onRight ? split : 0), e.getY() - pill.top);
        bar.dispatchTouchEvent(sent);
        sent.recycle();
        drawn = 0;
        return true;
    }
}
