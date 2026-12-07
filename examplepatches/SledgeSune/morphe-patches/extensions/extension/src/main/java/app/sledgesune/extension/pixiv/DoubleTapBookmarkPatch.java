package app.sledgesune.extension.pixiv;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.app.Activity;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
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
import java.util.List;

/**
 * "Double-tap to bookmark" patch: on pixiv's work screens, double-tapping a picture likes (bookmarks) the work
 * through the screen's own floating heart button, with a heart pop where you tapped. Already-liked works only
 * show the pop, so a double tap never removes a like.
 *
 * Touches on a picture are held back until it is clear what they are: a second tap within the double-tap time
 * is the like; anything else (one tap, a drag, a long press, a second finger) is replayed to pixiv unchanged,
 * so the single tap still opens the full-screen viewer (a little later, after the double-tap window).
 */
@SuppressWarnings("unused")
public final class DoubleTapBookmarkPatch {
    private static final String TAG = "DoubleTapBookmarkPatch";

    private DoubleTapBookmarkPatch() {
    }

    /** Called at the start of the work screens' {@code onCreate}. */
    public static void install(Activity activity) {
        try {
            Window window = activity.getWindow();
            Window.Callback original = window.getCallback();
            if (original == null || Proxy.isProxyClass(original.getClass())) return;
            Interceptor interceptor = new Interceptor(activity, original);
            window.setCallback((Window.Callback) Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(), new Class<?>[]{Window.Callback.class}, interceptor));
        } catch (Throwable t) {
            Log.e(TAG, "install", t);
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
        final Handler handler = new Handler(Looper.getMainLooper());
        final List<MotionEvent> held = new ArrayList<>();
        final int touchSlop;
        final int doubleTapSlop;
        final int imageId;
        final int restrictedId;
        final int likeButtonId;
        int state = IDLE;
        float firstX;
        float firstY;
        View target;

        final Runnable longPress = () -> {
            if (state == FIRST_DOWN) {
                flush();
                state = PASS;
            }
        };
        final Runnable singleTap = () -> {
            if (state == WAIT_SECOND) {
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
                        target = pictureAt(ev.getRawX(), ev.getRawY());
                        if (target != null) {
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

        /** A work picture: pixiv's {@code image_view} inside a page item that also has the restricted cover. */
        View pictureAt(float rawX, float rawY) {
            if (imageId == 0) return null;
            View decor = activity.getWindow().getDecorView();
            return find(decor, (int) rawX, (int) rawY);
        }

        private View find(View view, int x, int y) {
            if (view.getVisibility() != View.VISIBLE || !contains(view, x, y)) return null;
            if (view.getId() == imageId && view instanceof ImageView && view.getParent() instanceof ViewGroup
                    && (restrictedId == 0 || ((ViewGroup) view.getParent()).findViewById(restrictedId) != null)) {
                return view;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    View hit = find(group.getChildAt(i), x, y);
                    if (hit != null) return hit;
                }
            }
            return null;
        }

        private static boolean contains(View view, int x, int y) {
            int[] at = new int[2];
            view.getLocationOnScreen(at);
            return x >= at[0] && y >= at[1] && x < at[0] + view.getWidth() && y < at[1] + view.getHeight();
        }

        void like(MotionEvent ev) {
            View button = likeButtonFor(target);
            if (button == null) {
                Log.w(TAG, "no floating like button");
                return;
            }
            boolean liked = isLiked((ImageView) button);
            if (!liked) button.performClick();
            pop(ev.getRawX(), ev.getRawY());
        }

        /** The heart of the same page: the nearest ancestor that contains a floating_like_button. */
        View likeButtonFor(View picture) {
            if (likeButtonId == 0) return null;
            for (View v = picture; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
                View button = v.findViewById(likeButtonId);
                if (button instanceof ImageView) return button;
            }
            return null;
        }

        /** The button shows feature_component_ic_fab_like when not liked and ..._liked when liked. */
        boolean isLiked(ImageView button) {
            // The button holds the work (PixivIllust); its toString() keeps "isBookmarked=" through obfuscation.
            // The icon check below can't tell: the button wraps its drawable, so it never matches.
            for (Class<?> c = button.getClass(); c != null && c != ImageView.class; c = c.getSuperclass()) {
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
            Drawable current = button.getDrawable();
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

        void pop(float rawX, float rawY) {
            try {
                View decor = activity.getWindow().getDecorView();
                if (!(decor instanceof FrameLayout)) return;
                FrameLayout root = (FrameLayout) decor;
                int likedId = activity.getResources().getIdentifier(
                        "feature_component_ic_fab_liked", "drawable", activity.getPackageName());
                if (likedId == 0) return;
                Drawable heart = activity.getDrawable(likedId);
                if (heart == null) return;
                heart = heart.mutate();
                heart.setTint(likeColor());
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

        int likeColor() {
            int id = activity.getResources().getIdentifier("colorCharcoalLike", "attr", activity.getPackageName());
            TypedValue value = new TypedValue();
            if (id != 0 && activity.getTheme().resolveAttribute(id, value, true)) return value.data;
            return 0xFFFF4060;
        }
    }
}
