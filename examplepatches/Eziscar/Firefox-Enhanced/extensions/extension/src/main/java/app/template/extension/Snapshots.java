package app.template.extension;

import android.animation.ValueAnimator;
import android.annotation.TargetApi;
import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.*;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Full-resolution pictures of each screen as it really looked, bars included. Tab swipes slide
 * these, because the live web view turns black while moving and Firefox's preview is blurry.
 */
public final class Snapshots {
    private Snapshots() {}

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final class Picture {
        Bitmap bitmap;
        long taken;
    }
    /** The few screens used last; a full screen is about 10 MB. */
    private static final Map<String, Picture> KEPT = new LinkedHashMap<String, Picture>(8, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Picture> eldest) {
            return size() > 3;
        }
    };
    private static boolean busy;
    /** True while pictures are on screen, so they are never photographed themselves. */
    static boolean sliding;
    private static Film holding;

    private static String key(Activity activity, View root, String tab) {
        return tab + "," + root.getWidth() + "x" + root.getHeight() + "," + Reflect.night(activity);
    }

    static Bitmap get(Activity activity, View root, String tab, long maxAge) {
        Picture p = KEPT.get(key(activity, root, tab));
        return p == null || SystemClock.uptimeMillis() - p.taken > maxAge ? null : p.bitmap;
    }

    /** Frees the pictures (about 10 MB each), so Android is less likely to close Firefox. */
    static void trim() {
        release();
        KEPT.clear();
    }

    static boolean shown(Activity activity, View root, String name) {
        View view = FirefoxMods.find(activity, root, name);
        return view != null && view.isShown();
    }

    /** "home", the open website's tab id, or null on any other screen. */
    static String current(Activity activity, View root) {
        if (shown(activity, root, "homepageView")) return "home";
        return shown(activity, root, "swipeRefresh") ? Tabs.selectedId() : null;
    }

    private static SurfaceView surface(View view) {
        if (view instanceof SurfaceView) return view.isShown() ? (SurfaceView) view : null;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                SurfaceView found = surface(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    static void capture(Activity activity) {
        if (Build.VERSION.SDK_INT >= 26) copy(activity);
    }

    @TargetApi(26)
    private static void copy(Activity activity) {
        View root = activity.getWindow().getDecorView();
        if (busy || sliding || holding != null || activity.isDestroyed() || !activity.hasWindowFocus()
                || root.getWidth() == 0 || keyboard(root) || ShareRow.editing(activity, root)) return;
        View sidebar = root.findViewWithTag("fxmods_sidebar");
        if (sidebar != null && sidebar.getVisibility() == View.VISIBLE) return;
        String tab = current(activity, root);
        if (tab == null) return;
        String key = key(activity, root, tab);
        try {
            Bitmap window = Bitmap.createBitmap(root.getWidth(), root.getHeight(),
                    Bitmap.Config.ARGB_8888);
            SurfaceView web = tab.equals("home") ? null
                    : surface(FirefoxMods.find(activity, root, "swipeRefresh"));
            busy = true;
            PixelCopy.request(activity.getWindow(), window, result -> {
                if (result != PixelCopy.SUCCESS) {
                    busy = false;
                } else if (web == null || !web.getHolder().getSurface().isValid()
                        || web.getWidth() == 0) {
                    keep(key, window, !tab.equals("home"));
                } else {
                    Bitmap page = Bitmap.createBitmap(web.getWidth(), web.getHeight(),
                            Bitmap.Config.ARGB_8888);
                    int[] at = new int[2];
                    web.getLocationInWindow(at);
                    PixelCopy.request(web, page, second -> {
                        if (second != PixelCopy.SUCCESS) {
                            busy = false;
                            return;
                        }
                        // The web page sits behind the window, which has a hole for it.
                        Bitmap whole = Bitmap.createBitmap(window.getWidth(), window.getHeight(),
                                Bitmap.Config.ARGB_8888);
                        Canvas canvas = new Canvas(whole);
                        canvas.drawColor(FirefoxMods.surfaceOf(activity));
                        canvas.drawBitmap(page, at[0], at[1], null);
                        canvas.drawBitmap(window, 0, 0, null);
                        keep(key, whole, true);
                    }, MAIN);
                }
            }, MAIN);
        } catch (RuntimeException | OutOfMemoryError e) {
            busy = false;
            android.util.Log.w("FirefoxMods", "Could not picture the screen", e);
        }
    }

    /** A page that hasn't drawn yet is plain black; keeping that would be worse than nothing. */
    private static void keep(String key, Bitmap bitmap, boolean web) {
        busy = false;
        boolean blank = web;
        for (int x = 1; blank && x < 6; x++) {
            for (int y = 3; blank && y < 8; y++) {
                blank = bitmap.getPixel(bitmap.getWidth() * x / 6, bitmap.getHeight() * y / 10)
                        == Color.BLACK;
            }
        }
        if (blank) return;
        Picture p = new Picture();
        p.bitmap = bitmap;
        p.taken = SystemClock.uptimeMillis();
        KEPT.put(key, p);
    }

    static boolean keyboard(View root) {
        WindowInsets insets = root.getRootWindowInsets();
        return Build.VERSION.SDK_INT >= 30 && insets != null
                && insets.isVisible(WindowInsets.Type.ime());
    }

    /** One or two screens side by side, over everything except the status bar. */
    static final class Film extends Drawable {
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private final Paint fill = new Paint();
        private final int top;
        Bitmap current, incoming;
        float at, next;
        private int alpha = 255;

        Film(Activity activity, View root) {
            WindowInsets insets = root.getRootWindowInsets();
            top = insets == null ? 0 : insets.getStableInsetTop();
            fill.setColor(FirefoxMods.surfaceOf(activity));
            setBounds(0, 0, root.getWidth(), root.getHeight());
        }

        void move(float current, float next) {
            at = current;
            this.next = next;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            int w = getBounds().width(), h = getBounds().height();
            canvas.save();
            canvas.clipRect(0, top, w, h);
            paint.setAlpha(alpha);
            if (current != null) canvas.drawBitmap(current, at, 0, paint);
            if (next != at) {
                if (incoming != null) canvas.drawBitmap(incoming, next, 0, paint);
                fill.setAlpha(alpha);
                canvas.drawRect(Math.min(at, next) + w - 3, top, Math.max(at, next) + 3, h, fill);
            }
            canvas.restore();
        }

        @Override
        public void setAlpha(int value) {
            alpha = value;
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    static void release() {
        if (holding == null) return;
        View root = holdingRoot.get();
        if (root != null) root.getOverlay().remove(holding);
        holding = null;
    }

    private static WeakReference<View> holdingRoot = new WeakReference<>(null);

    /**
     * Keeps a picture up while Firefox catches up underneath, then fades it away. With "typed",
     * stays until the keyboard has left.
     */
    static void hold(Activity activity, Bitmap picture, long wait, boolean typed) {
        release();
        if (picture == null) return;
        View root = activity.getWindow().getDecorView();
        Film film = new Film(activity, root);
        film.current = picture;
        holding = film;
        holdingRoot = new WeakReference<>(root);
        root.getOverlay().add(film);
        long start = SystemClock.uptimeMillis();
        int load = LoadingBar.load;
        MAIN.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (holding != film) return;
                if (typed && keyboard(root) && load == LoadingBar.load
                        && SystemClock.uptimeMillis() - start < 800) {
                    MAIN.postDelayed(this, 32);
                    return;
                }
                ValueAnimator fade = ValueAnimator.ofInt(255, 0).setDuration(200);
                fade.addUpdateListener(a -> film.setAlpha((int) a.getAnimatedValue()));
                fade.start();
                MAIN.postDelayed(() -> {
                    if (holding == film) release();
                }, 210);
            }
        }, wait);
    }

    // ---- Firefox's own tab previews ----

    private static WeakReference<Object> thumbnails = new WeakReference<>(null);
    private static long asked;

    /** Called by the patch when Firefox sets up its thumbnail taker. */
    public static void thumbnails(Object made) {
        thumbnails = new WeakReference<>(made);
    }

    /** The patch writes the name of the "take a thumbnail now" method here. */
    private static String requestName() {
        return "";
    }

    /** Refreshes the tab tray's picture of the open website, instead of waiting for Firefox. */
    static void thumbnail(Activity activity) {
        View root = activity.getWindow().getDecorView();
        Object taker = thumbnails.get();
        long now = SystemClock.uptimeMillis();
        if (taker == null || now - asked < 500 || !activity.hasWindowFocus()
                || shown(activity, root, "homepageView")
                || !shown(activity, root, "swipeRefresh")) return;
        asked = now;
        try {
            Method method = taker.getClass().getMethod(requestName(), String.class);
            method.invoke(taker, "tab_counter_click");
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not refresh the tab preview", e);
        }
    }
}
