package app.sledgesune.extension.pixiv;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * "Double-tap to bookmark" patch: double-tapping a picture likes (bookmarks) the work, with a heart pop where you
 * tapped. Already-liked works only show the pop, so a double tap never removes a like.
 *
 * Work page and lists: touches on a picture are held back until it is clear what they are. A second tap within the
 * double-tap time presses the heart that belongs to the picture; anything else (one tap, a drag, a long press, a
 * second finger) is replayed to pixiv unchanged, so a single tap still opens the picture, a little later.
 *
 * Home feed (Compose, no view per picture) and the Discovery page: the tap goes through, but opening the work waits
 * for the double-tap time. A second tap on the same work likes it instead.
 */
@SuppressWarnings("unused")
public final class DoubleTapBookmarkPatch {
    private static final String TAG = "DoubleTapBookmarkPatch";
    private static final String LIKE_BUTTON = "jp.pxv.android.feature.component.androidview.button.LikeButton";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final Set<Activity> INSTALLED = Collections.newSetFromMap(new WeakHashMap<>());
    private static boolean enabled;
    /** Last touch on any pixiv screen, and the last time a held single tap was replayed. */
    private static float lastX;
    private static float lastY;
    private static long lastTouch;
    private static long lastReplay;

    private static Object launchWork;
    private static boolean releasing;
    private static Runnable heldOpen;

    private DoubleTapBookmarkPatch() {
    }

    /** Called at the start of pixiv's {@code Application.onCreate}: watches every pixiv screen. */
    public static void install(Application app) {
        enabled = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityStarted(Activity activity) {
                watch(activity);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static void watch(Activity activity) {
        try {
            if (!activity.getClass().getName().startsWith("jp.pxv.") || !INSTALLED.add(activity)) return;
            Window window = activity.getWindow();
            Window.Callback original = window.getCallback();
            if (original == null) return;
            Interceptor interceptor = new Interceptor(activity, original);
            window.getDecorView().getViewTreeObserver().addOnScrollChangedListener(
                    () -> interceptor.lastScroll = SystemClock.uptimeMillis());
            window.setCallback((Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class}, interceptor));
        } catch (Throwable t) {
            Log.e(TAG, "install", t);
        }
    }

    /** Called where pixiv builds the intent that opens the work page from a list of works. */
    public static void onOpenWork(List<?> works, int position) {
        launchWork = works != null && position >= 0 && position < works.size() ? works.get(position) : null;
    }

    /** Called at the start of {@code Fragment.startActivity(Intent)}. True = don't start it now. */
    public static boolean holdLaunch(Object fragment, Intent intent) {
        final Object work = launchWork;
        launchWork = null;
        try {
            long now = SystemClock.uptimeMillis();
            if (releasing || work == null || intent == null || intent.getComponent() == null
                    || !intent.getComponent().getClassName().endsWith(".IllustDetailPagerActivity")
                    // Not from a tap, or a list tap that already waited for a second one.
                    || now - lastTouch > 1000 || now - lastReplay < 500) return false;
            final Activity activity = (Activity) fragment.getClass().getMethod("getActivity").invoke(fragment);
            if (activity == null) return false;
            tap(work.toString(), () -> {
                releasing = true;
                try {
                    fragment.getClass().getMethod("startActivity", Intent.class).invoke(fragment, intent);
                } catch (Throwable t) {
                    Log.w(TAG, "open", t); // the screen was closed meanwhile
                } finally {
                    releasing = false;
                }
            }, () -> likeWork(activity, work));
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "holdLaunch", t);
            return false;
        }
    }

    /** One tap on a work: opens it after the double-tap time, or likes it if this is the second tap. */
    static void tap(Object key, Runnable open, Runnable like) {
        if (!enabled) {
            open.run();
            return;
        }
        if (heldOpen != null) MAIN.removeCallbacks(heldOpen);
        heldOpen = null;
        if (Taps.isSecond(key, SystemClock.uptimeMillis(), ViewConfiguration.getDoubleTapTimeout())) {
            like.run();
            return;
        }
        heldOpen = open;
        MAIN.postDelayed(open, ViewConfiguration.getDoubleTapTimeout());
    }

    /** Free of Android classes so it can be unit-tested. */
    static final class Taps {
        private static Object heldKey;
        private static long heldAt;

        static boolean isSecond(Object key, long now, long timeout) {
            boolean second = key.equals(heldKey) && now - heldAt <= timeout;
            heldKey = second ? null : key;
            heldAt = now;
            return second;
        }
    }

    /** Likes through a heart button of pixiv's own, so its lists and the home feed update as usual. */
    private static void likeWork(Activity activity, Object work) {
        try {
            View button = (View) Class.forName(LIKE_BUTTON, false, activity.getClassLoader())
                    .getConstructor(Context.class).newInstance(activity);
            for (Method m : button.getClass().getMethods()) {
                if (m.getName().equals("setWork") && m.getParameterTypes().length == 1) m.invoke(button, work);
            }
            if (button.getVisibility() != View.VISIBLE) return; // your own work, or one that can't be liked
            if (!isLiked(button)) button.performClick();
            pop((FrameLayout) activity.getWindow().getDecorView(), lastX, lastY);
        } catch (Throwable t) {
            Log.e(TAG, "likeWork", t);
        }
    }

    static final class Interceptor implements InvocationHandler {
        private static final int IDLE = 0;
        private static final int FIRST_DOWN = 1;
        private static final int WAIT_SECOND = 2;
        private static final int SECOND = 3;
        private static final int PASS = 4;

        final Activity activity;
        final Window.Callback original;
        final Handler handler = MAIN;
        final List<MotionEvent> held = new ArrayList<>();
        final int touchSlop;
        final int doubleTapSlop;
        /** Smaller images are icons and avatars. */
        final int minPicture;
        final int imageId;
        final int restrictedId;
        final int likeButtonId;
        int state = IDLE;
        float firstX;
        float firstY;
        long lastScroll;
        View likeButton;

        final Runnable longPress = () -> {
            if (state == FIRST_DOWN) {
                flush();
                state = PASS;
            }
        };
        final Runnable singleTap = () -> {
            if (state == WAIT_SECOND) {
                lastReplay = SystemClock.uptimeMillis();
                flush();
                state = IDLE;
            }
        };

        Interceptor(Activity activity, Window.Callback original) {
            this.activity = activity;
            this.original = original;
            ViewConfiguration config = ViewConfiguration.get(activity);
            touchSlop = config.getScaledTouchSlop();
            doubleTapSlop = config.getScaledDoubleTapSlop();
            minPicture = Math.round(56 * activity.getResources().getDisplayMetrics().density);
            String pkg = activity.getPackageName();
            imageId = activity.getResources().getIdentifier("image_view", "id", pkg);
            restrictedId = activity.getResources().getIdentifier("illust_detail_restricted_view", "id", pkg);
            likeButtonId = activity.getResources().getIdentifier("floating_like_button", "id", pkg);
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("dispatchTouchEvent".equals(method.getName()) && args != null && args.length == 1
                    && args[0] instanceof MotionEvent) {
                try {
                    return onTouch((MotionEvent) args[0]);
                } catch (Throwable t) {
                    Log.e(TAG, "touch", t);
                    reset();
                    return original.dispatchTouchEvent((MotionEvent) args[0]);
                }
            }
            try {
                return method.invoke(original, args);
            } catch (java.lang.reflect.InvocationTargetException e) {
                throw e.getCause();
            }
        }

        boolean onTouch(MotionEvent ev) {
            int action = ev.getActionMasked();
            lastX = ev.getRawX();
            lastY = ev.getRawY();
            lastTouch = SystemClock.uptimeMillis();
            switch (state) {
                case PASS: {
                    boolean handled = original.dispatchTouchEvent(ev);
                    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) state = IDLE;
                    return handled;
                }
                case FIRST_DOWN:
                    hold(ev);
                    if (action == MotionEvent.ACTION_MOVE && moved(ev)
                            || action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_CANCEL) {
                        handler.removeCallbacks(longPress);
                        flush();
                        state = action == MotionEvent.ACTION_CANCEL ? IDLE : PASS;
                    } else if (action == MotionEvent.ACTION_UP) {
                        handler.removeCallbacks(longPress);
                        state = WAIT_SECOND;
                        handler.postDelayed(singleTap, ViewConfiguration.getDoubleTapTimeout());
                    }
                    return true;
                case WAIT_SECOND:
                    if (action == MotionEvent.ACTION_DOWN
                            && Math.hypot(ev.getRawX() - firstX, ev.getRawY() - firstY) < doubleTapSlop) {
                        handler.removeCallbacks(singleTap);
                        drop();
                        state = SECOND;
                        like(ev);
                        return true;
                    }
                    // Something else: let the first tap through, then treat this as a new gesture.
                    handler.removeCallbacks(singleTap);
                    flush();
                    state = IDLE;
                    return onTouch(ev);
                case SECOND:
                    if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) state = IDLE;
                    return true;
                default: // IDLE
                    if (action == MotionEvent.ACTION_DOWN) {
                        // A touch on a list that is still gliding only stops it.
                        likeButton = SystemClock.uptimeMillis() - lastScroll < 100 ? null
                                : likeButtonAt((int) ev.getRawX(), (int) ev.getRawY());
                        if (likeButton != null) {
                            firstX = ev.getRawX();
                            firstY = ev.getRawY();
                            hold(ev);
                            state = FIRST_DOWN;
                            handler.postDelayed(longPress, ViewConfiguration.getLongPressTimeout());
                            return true;
                        }
                        state = PASS;
                    }
                    return original.dispatchTouchEvent(ev);
            }
        }

        boolean moved(MotionEvent ev) {
            return Math.hypot(ev.getRawX() - firstX, ev.getRawY() - firstY) > touchSlop;
        }

        void hold(MotionEvent ev) {
            held.add(MotionEvent.obtain(ev));
        }

        void flush() {
            List<MotionEvent> events = new ArrayList<>(held);
            held.clear();
            for (MotionEvent e : events) {
                try {
                    original.dispatchTouchEvent(e);
                } finally {
                    e.recycle();
                }
            }
        }

        void drop() {
            for (MotionEvent e : held) e.recycle();
            held.clear();
        }

        void reset() {
            handler.removeCallbacks(longPress);
            handler.removeCallbacks(singleTap);
            drop();
            state = IDLE;
        }

        /** The heart that belongs to the picture under this point, or null if it isn't a work picture. */
        View likeButtonAt(int x, int y) {
            View picture = find(activity.getWindow().getDecorView(), x, y);
            if (!(picture instanceof ImageView)) return null;
            if (isWorkPagePicture(picture)) return floatingLikeButtonFor(picture);
            for (View v = picture; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
                if (v.isScrollContainer()) return null; // left the picture's own card
                List<View> hearts = new ArrayList<>();
                collectLikeButtons(v, hearts);
                if (hearts.size() == 1) return hearts.get(0);
                if (hearts.size() > 1) return null;
            }
            return null;
        }

        private static void collectLikeButtons(View view, List<View> out) {
            if (view.getVisibility() != View.VISIBLE || view.isScrollContainer()) return;
            if (view.getClass().getName().equals(LIKE_BUTTON)) {
                out.add(view);
            } else if (view instanceof ViewGroup) {
                for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                    collectLikeButtons(((ViewGroup) view).getChildAt(i), out);
                }
            }
        }

        /** pixiv's {@code image_view} inside a page item that also has the restricted cover. */
        private boolean isWorkPagePicture(View view) {
            return imageId != 0 && view.getId() == imageId && restrictedId != 0
                    && view.getParent() instanceof ViewGroup
                    && ((ViewGroup) view.getParent()).findViewById(restrictedId) != null;
        }

        /** The topmost picture under the point, or the button (heart, avatar, cover) that is in front of it. */
        private View find(View view, int x, int y) {
            if (view.getVisibility() != View.VISIBLE || !contains(view, x, y)) return null;
            if (view instanceof ImageView && (isWorkPagePicture(view)
                    || Math.min(view.getWidth(), view.getHeight()) >= minPicture)) return view;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    View hit = find(group.getChildAt(i), x, y);
                    if (hit != null) return hit;
                }
            }
            return view.isClickable() ? view : null;
        }

        private static boolean contains(View view, int x, int y) {
            int[] at = new int[2];
            view.getLocationOnScreen(at);
            return x >= at[0] && y >= at[1] && x < at[0] + view.getWidth() && y < at[1] + view.getHeight();
        }

        void like(MotionEvent ev) {
            if (!isLiked(likeButton)) likeButton.performClick();
            pop((FrameLayout) activity.getWindow().getDecorView(), ev.getRawX(), ev.getRawY());
        }

        /** The heart of the same page: the nearest ancestor that contains a floating_like_button. */
        View floatingLikeButtonFor(View picture) {
            if (likeButtonId == 0) return null;
            for (View v = picture; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
                View button = v.findViewById(likeButtonId);
                if (button instanceof ImageView) return button;
            }
            return null;
        }
    }

    /** The button shows feature_component_ic_fab_like when not liked and ..._liked when liked. */
    private static boolean isLiked(View button) {
        // The button holds the work (PixivIllust); its toString() keeps "isBookmarked=" through obfuscation.
        // The icon check below can't tell: the button wraps its drawable, so it never matches.
        for (Class<?> c = button.getClass(); c != null && !c.getName().startsWith("android."); c = c.getSuperclass()) {
            for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                if (f.getType().isPrimitive()) continue;
                try {
                    f.setAccessible(true);
                    Object value = f.get(button);
                    if (value == null || value instanceof View) continue;
                    String text = value.toString();
                    if (text.contains("isBookmarked=true")) return true;
                    if (text.contains("isBookmarked=false")) return false;
                } catch (Throwable ignored) {
                }
            }
        }
        if (!(button instanceof ImageView)) return true;
        Context activity = button.getContext();
        Drawable current = ((ImageView) button).getDrawable();
        if (current == null) return false;
        Drawable.ConstantState state = current.getConstantState();
        int likedId = activity.getResources().getIdentifier(
                "feature_component_ic_fab_liked", "drawable", activity.getPackageName());
        if (likedId != 0) {
            Drawable liked = activity.getDrawable(likedId);
            if (liked != null && state != null && state.equals(liked.getConstantState())) return true;
        }
        int likeId = activity.getResources().getIdentifier(
                "feature_component_ic_fab_like", "drawable", activity.getPackageName());
        if (likeId != 0) {
            Drawable like = activity.getDrawable(likeId);
            if (like != null && state != null && state.equals(like.getConstantState())) return false;
        }
        // Unknown drawable: assume liked, so a double tap can never remove a like.
        return true;
    }

    static void pop(FrameLayout root, float rawX, float rawY) {
        try {
            Context activity = root.getContext();
            int likedId = activity.getResources().getIdentifier(
                    "feature_component_ic_fab_liked", "drawable", activity.getPackageName());
            if (likedId == 0) return;
            Drawable heart = activity.getDrawable(likedId);
            if (heart == null) return;
            heart = heart.mutate();
            heart.setTint(likeColor(activity));
            final ImageView view = new ImageView(activity);
            view.setImageDrawable(heart);
            view.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int size = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 96,
                    activity.getResources().getDisplayMetrics()));
            int[] at = new int[2];
            root.getLocationOnScreen(at);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size, size);
            lp.leftMargin = Math.round(rawX - at[0] - size / 2f);
            lp.topMargin = Math.round(rawY - at[1] - size / 2f);
            root.addView(view, lp);
            view.setScaleX(0.3f);
            view.setScaleY(0.3f);
            view.setAlpha(0f);
            view.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(160).withEndAction(() ->
                    view.animate().alpha(0f).scaleX(1.2f).scaleY(1.2f).setStartDelay(250).setDuration(220)
                            .setListener(new AnimatorListenerAdapter() {
                                @Override
                                public void onAnimationEnd(Animator animation) {
                                    root.removeView(view);
                                }
                            }).start()).start();
        } catch (Throwable t) {
            Log.w(TAG, "pop", t);
        }
    }

    private static int likeColor(Context activity) {
        int id = activity.getResources().getIdentifier("colorCharcoalLike", "attr", activity.getPackageName());
        TypedValue value = new TypedValue();
        if (id != 0 && activity.getTheme().resolveAttribute(id, value, true)) return value.data;
        return 0xFFFF4060;
    }
}
