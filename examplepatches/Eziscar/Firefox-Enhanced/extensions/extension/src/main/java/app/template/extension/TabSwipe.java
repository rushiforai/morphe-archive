package app.template.extension;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.ComponentCallbacks2;
import android.content.res.Configuration;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.MotionEvent;
import android.view.Window;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Swiping between tabs: the incoming page wears the same bars as the current one. */
public final class TabSwipe {
    private TabSwipe() {}

    /** When a swipe was last on screen, so other animations don't replay after it. */
    static long lastSeen;

    /** The bars as last seen on a website (false) and on the homepage (true). */
    private static final Map<Boolean, List<Shot>> SEEN = new HashMap<>();
    private static long shotAt;

    /** Called from HomeActivity.onCreate. */
    public static void install(Activity activity) {
        new Handler(Looper.getMainLooper()).post(() -> {
            View root = activity.getWindow().getDecorView();
            SEEN.clear();
            final View[] preview = new View[1];
            final Cover[] cover = new Cover[1];
            final Snapshots.Film[] film = new Snapshots.Film[1];
            final int[] side = new int[1];
            int id = activity.getResources().getIdentifier("browser_fragment_gesture_preview_offset",
                    "dimen", activity.getPackageName());
            int gap = id == 0 ? (int) (14 * activity.getResources().getDisplayMetrics().density)
                    : activity.getResources().getDimensionPixelSize(id);
            touches(activity, root);
            lighten(activity);
            root.getViewTreeObserver().addOnGlobalLayoutListener(() -> {
                if (preview[0] == null || !preview[0].isAttachedToWindow()) preview[0] = find(root);
            });
            root.getViewTreeObserver().addOnPreDrawListener(() -> {
                View page = preview[0];
                boolean shown = page != null && page.getVisibility() == View.VISIBLE
                        && page.getWidth() > 0;
                if (shown) {
                    lastSeen = SystemClock.uptimeMillis();
                    int[] at = new int[2];
                    page.getLocationInWindow(at);
                    int step = at[0] > 0 ? 1 : at[0] < 0 ? -1 : side[0];
                    if (step == 0) return true;
                    if (step != side[0]) {
                        side[0] = step;
                        Snapshots.release();
                        if (cover[0] == null) {
                            cover[0] = new Cover(activity, root, page, step);
                            page.setForeground(cover[0]);
                        }
                        if (film[0] == null) {
                            String now = Snapshots.current(activity, root);
                            Bitmap picture = now == null ? null
                                    : Snapshots.get(activity, root, now, Long.MAX_VALUE);
                            if (picture != null) {
                                film[0] = new Snapshots.Film(activity, root);
                                film[0].current = picture;
                                root.getOverlay().add(film[0]);
                                Snapshots.sliding = true;
                            }
                        }
                        if (film[0] != null) {
                            Tabs.Tab next = Tabs.neighbor(step);
                            film[0].incoming = next == null ? null : Snapshots.get(activity, root,
                                    next.home() ? "home" : next.id, Long.MAX_VALUE);
                        }
                    }
                    if (film[0] != null) {
                        film[0].move(at[0] - step * (page.getWidth() + gap), at[0]);
                    }
                } else {
                    if (cover[0] != null) {
                        if (page != null) page.setForeground(null);
                        cover[0] = null;
                    }
                    if (film[0] != null) {
                        boolean switched = Math.abs(film[0].at) > root.getWidth() / 2f;
                        Bitmap stay = switched ? film[0].incoming : film[0].current;
                        root.getOverlay().remove(film[0]);
                        film[0] = null;
                        Snapshots.sliding = false;
                        // Covers Firefox's fade and the black frame before the page draws.
                        Snapshots.hold(activity, stay, switched ? 420 : 100, false);
                        later(activity, 1000);
                    }
                    side[0] = 0;
                    remember(activity, root);
                }
                return true;
            });
        });
    }

    private static boolean watchingMemory;

    private static void lighten(Activity activity) {
        if (watchingMemory) return;
        watchingMemory = true;
        activity.getApplication().registerComponentCallbacks(new ComponentCallbacks2() {
            @Override
            public void onTrimMemory(int level) {
                if (level < TRIM_MEMORY_RUNNING_LOW) return;
                LATER.removeCallbacksAndMessages(null);
                Snapshots.trim();
                SEEN.clear();
            }

            @Override
            public void onConfigurationChanged(Configuration config) {}

            @Override
            public void onLowMemory() {
                onTrimMemory(TRIM_MEMORY_COMPLETE);
            }
        });
    }

    private static boolean pictured;

    /** Pictures the screen as a swipe may be starting, and again once things have settled. */
    private static void touches(Activity activity, View root) {
        Window window = activity.getWindow();
        Window.Callback real = window.getCallback();
        window.setCallback((Window.Callback) Proxy.newProxyInstance(TabSwipe.class.getClassLoader(),
                new Class<?>[] {Window.Callback.class}, (proxy, method, args) -> {
            if (method.getName().equals("dispatchTouchEvent")) {
                int action = ((MotionEvent) args[0]).getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    Snapshots.release();
                    LATER.removeCallbacksAndMessages(null);
                    // Only where a swipe, a search or a new page can start, so that scrolling
                    // a website never pays for a picture.
                    float y = ((MotionEvent) args[0]).getRawY();
                    boolean bars = y < root.getHeight() * 0.16f || y > root.getHeight() * 0.84f;
                    boolean home = onHome(activity, root);
                    pictured = bars || home;
                    // A homepage picture a few seconds old is still right; taking one stutters.
                    if (bars || (home && Snapshots.get(activity, root, "home", 4000) == null)) {
                        Snapshots.capture(activity);
                    }
                    if (bars) Snapshots.thumbnail(activity);
                } else if (action == MotionEvent.ACTION_UP) {
                    // Scrolling a website never pays for a picture.
                    if (pictured) later(activity, 900);
                }
            }
            try {
                return method.invoke(real, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }));
    }

    private static final Handler LATER = new Handler(Looper.getMainLooper());

    private static void later(Activity activity, long wait) {
        LATER.postDelayed(() -> {
            if (activity.isDestroyed()) return;
            Snapshots.capture(activity);
            Snapshots.thumbnail(activity);
        }, wait);
    }

    private static boolean onHome(Activity activity, View root) {
        View home = FirefoxMods.find(activity, root, "homepageView");
        return home != null && home.isShown();
    }

    /** Keeps a picture of resting bars, at most every second and a half. */
    private static void remember(Activity activity, View root) {
        long now = SystemClock.uptimeMillis();
        if (now - shotAt < 1500 || now - lastSeen < 800) return;
        shotAt = now;
        root.postDelayed(() -> {
            if (activity.isDestroyed() || ShareRow.editing(activity, root)) return;
            boolean home = onHome(activity, root);
            View web = FirefoxMods.find(activity, root, "swipeRefresh");
            if (!home && (web == null || !web.isShown())) return;
            List<Shot> shots = shoot(activity, root, true);
            if (shots != null && !shots.isEmpty()) SEEN.put(home, shots);
        }, 300);
    }

    private static final class Shot {
        Bitmap picture;
        float x, y, round;
        RectF address;
        int pill;
    }

    /** Pictures of the bars on screen; null if they must be at rest and are moving. */
    private static List<Shot> shoot(Activity activity, View root, boolean atRest) {
        float dp = activity.getResources().getDisplayMetrics().density;
        List<Shot> shots = new ArrayList<>();
        for (String name : new String[] {"navigation_bar", "composable_toolbar"}) {
            View bar = FirefoxMods.find(activity, root, name);
            if (bar == null || !bar.isShown() || bar.getWidth() == 0 || bar.getHeight() == 0) {
                continue;
            }
            int[] at = resting(bar), live = new int[2];
            bar.getLocationInWindow(live);
            if (atRest && (live[0] != at[0] || bar.getTranslationY() != 0)) return null;
            Shot shot = new Shot();
            try {
                shot.picture = Bitmap.createBitmap(bar.getWidth(), bar.getHeight(),
                        Bitmap.Config.ARGB_8888);
                bar.draw(new Canvas(shot.picture));
            } catch (RuntimeException e) {
                android.util.Log.w("FirefoxMods", "Could not copy a bar", e);
                continue; // Leave Firefox's own.
            }
            shot.x = at[0];
            shot.y = at[1];
            Outline outline = new Outline();
            if (bar.getClipToOutline() && bar.getOutlineProvider() != null) {
                bar.getOutlineProvider().getOutline(bar, outline);
            }
            shot.round = Math.max(0, outline.getRadius());
            if (name.equals("composable_toolbar")) {
                // The address belongs to the current tab, so show an empty pill.
                shot.address = SearchWidget.addressBox(bar, LoadingBar.load);
                int px = (int) (shot.address.left + 6 * dp), py = (int) shot.address.centerY();
                shot.pill = shot.picture.getPixel(
                        Math.max(0, Math.min(shot.picture.getWidth() - 1, px)),
                        Math.max(0, Math.min(shot.picture.getHeight() - 1, py)));
            }
            shots.add(shot);
        }
        return shots;
    }

    private static View find(View view) {
        if (view.getClass().getName().equals("org.mozilla.fenix.browser.TabPreview")) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = find(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Called by the patch with each animation that finishes a tab swipe. */
    public static void glide(ValueAnimator animator) {
        animator.setInterpolator(Motion.EASE);
        animator.setDuration(Math.max(320, animator.getDuration()));
    }

    /** Where a view rests in the window, leaving out any sliding. */
    private static int[] resting(View view) {
        int[] at = new int[2];
        view.getLocationInWindow(at);
        for (View v = view; v != null;
                v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            at[0] -= Math.round(v.getTranslationX());
        }
        return at;
    }

    /** Pictures of the styled bars, drawn over the preview's plain ones. */
    private static final class Cover extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final List<Runnable> parts = new ArrayList<>();
        private Canvas canvas;

        Cover(Activity activity, View root, View page, int step) {
            SharedPreferences mods = activity.getSharedPreferences("firefox_mods", 0);
            float dp = activity.getResources().getDisplayMetrics().density;
            int surface = FirefoxMods.surfaceOf(activity);
            int[] base = resting(page);
            boolean here = onHome(activity, root);
            Tabs.Tab next = Tabs.neighbor(step);
            boolean there = next == null ? here : next.home();
            // The other kind of page has different bars: use the ones last seen there.
            List<Shot> shots = here == there ? null : SEEN.get(there);
            if (shots == null) shots = shoot(activity, root, false);
            for (Shot shot : shots) {
                Bitmap picture = shot.picture;
                float x = shot.x - base[0], y = shot.y - base[1];
                boolean top = y < page.getHeight() / 2f;
                float round = shot.round;
                RectF box = shot.address == null ? null : new RectF(shot.address);
                if (box != null) box.offset(x, y);
                int pill = shot.pill;
                RectF place = new RectF(x, y, x + picture.getWidth(), y + picture.getHeight());
                float curve = top && box != null && mods.getInt("corner_style", 1) == 1
                        ? mods.getInt("corners", 24) * dp : 0;
                RectF address = box;
                int color = pill;
                parts.add(() -> {
                    paint.setColor(surface);
                    if (top) {
                        canvas.drawRect(0, 0, page.getWidth(), place.bottom, paint);
                    } else if (address == null) {
                        canvas.drawRect(0, place.top, page.getWidth(), page.getHeight(), paint);
                    } else {
                        canvas.drawRect(place, paint);
                    }
                    canvas.save();
                    if (round > 0) {
                        Path clip = new Path();
                        clip.addRoundRect(place, round, round, Path.Direction.CW);
                        canvas.clipPath(clip);
                    }
                    canvas.drawBitmap(picture, place.left, place.top, paint);
                    canvas.restore();
                    if (address != null) {
                        paint.setColor(color);
                        canvas.drawRoundRect(address, address.height() / 2,
                                address.height() / 2, paint);
                    }
                    if (curve > 0) corners(place.bottom, page.getWidth(), curve, surface);
                });
            }
        }

        /** The inward curves under the address bar. */
        private void corners(float y, float width, float r, int color) {
            Path path = new Path();
            path.moveTo(0, y);
            path.lineTo(r, y);
            path.arcTo(new RectF(0, y, 2 * r, y + 2 * r), 270, -90);
            path.close();
            path.moveTo(width, y);
            path.lineTo(width - r, y);
            path.arcTo(new RectF(width - 2 * r, y, width, y + 2 * r), 270, 90);
            path.close();
            paint.setColor(color);
            canvas.drawPath(path, paint);
        }

        @Override
        public void draw(Canvas target) {
            canvas = target;
            for (Runnable part : parts) part.run();
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(ColorFilter filter) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
