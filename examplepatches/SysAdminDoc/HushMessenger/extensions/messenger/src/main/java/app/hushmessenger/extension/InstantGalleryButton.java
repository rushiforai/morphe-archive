package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * #427: a gallery button on the Instants camera, beside the shutter, for `Gallery button beside the shutter` under
 * Send Instants from your gallery. With it on, the shutter takes photos again. A tap on the button marks the next press
 * of the shutter as the gallery's and taps the shutter in its middle, the way a finger does, so Messenger opens its
 * photo operation as it always does, and [InstantGallery.shutter] takes that one press down the same hold, pick and
 * send path the switch alone uses for every press.
 *
 * The shutter is Messenger's ImmersiveCenterRing, which keeps its name in every 591 build, and the patch hands it here
 * each time it's laid out. The camera is a full-screen dialog, so the button goes on the ring's own window, at the
 * first spot beside the ring that none of Messenger's buttons or labels cover there and then.
 */
public final class InstantGalleryButton {
    /** The switch under Send Instants from your gallery. Off, the shutter itself opens the gallery, as before. */
    static final String KEY = "instant_gallery_button";
    static final String TAG = "hush_instant_gallery_button";
    private static final String LOG = "HushMessenger";
    static final int SIZE_DP = 48, GAP_DP = 16, EDGE_DP = 8, GLYPH_DP = 26, CORNER_DP = 14;
    /** How long a tap of the button keeps the next shutter press for the gallery. A finger's own press after that is the camera's. */
    static final long ARM_MS = 1500;
    /** How long the button holds the shutter down: a quick tap, well under the 100 ms Messenger waits before it opens the audience dial. */
    static final long TAP_MS = 40;
    /** A view covering more of the window than this is a backdrop, like the camera's preview, not a control. */
    static final float BACKDROP_SHARE = 0.25f;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** The uptime until which the next shutter press is the button's, or 0. */
    private static long armedUntil;
    /** The ring the button follows, so the ring's next layout doesn't follow it twice. */
    private static WeakReference<Follower> following = new WeakReference<>(null);

    private InstantGalleryButton() {}

    static synchronized void resetForTests() {
        armedUntil = 0;
        following = new WeakReference<>(null);
    }

    /** The choice is made: the shutter stays the camera's and the button opens the gallery. Read without Pause, which the parent switch covers. */
    static boolean chosen() {
        SharedPreferences prefs = Settings.preferences;
        return prefs != null && prefs.getBoolean(KEY, false);
    }

    /** The button shows: Send Instants from your gallery is in effect and the choice is made. */
    static boolean wanted() {
        return chosen() && Settings.wouldUse(InstantGallery.KEY);
    }

    static synchronized void arm() { armedUntil = SystemClock.uptimeMillis() + ARM_MS; }

    /** Asked by the shutter: whether this press is the button's. Only one press is, so the answer is used up. */
    static synchronized boolean takeArm() {
        boolean armed = armedUntil != 0 && SystemClock.uptimeMillis() <= armedUntil;
        armedUntil = 0;
        return armed;
    }

    static synchronized boolean armed() { return armedUntil != 0 && SystemClock.uptimeMillis() <= armedUntil; }

    /** Patched in at the top of the shutter ring's onLayout. Puts the button beside it once, then follows the ring's window. */
    public static void ring(View ring) {
        try {
            if (ring == null || !wanted()) return;
            Follower current = following.get();
            if (current != null && current.ring.get() == ring) return;
            Follower follower = new Follower(ring);
            following = new WeakReference<>(follower);
            ring.addOnAttachStateChangeListener(follower);
            if (ring.isAttachedToWindow()) follower.onViewAttachedToWindow(ring);
        } catch (RuntimeException error) {
            Settings.hookFailedPrivately(InstantGallery.KEY, "Couldn't put the gallery button on the Instants camera", error);
        }
    }

    /**
     * The button's tap. The gallery has to answer a photo pick first, or the shutter isn't touched at all. Then the next
     * press is marked and the ring gets a finger's press and lift in its middle, through its window like a real tap.
     */
    static void tapped(View ring) {
        try {
            if (ring == null || !ring.isAttachedToWindow() || !wanted() || InstantGallery.holding()) return;
            Context context = Settings.appContext != null ? Settings.appContext : ring.getContext().getApplicationContext();
            if (InstantGallery.screenIntent(context) == null) {
                InstantGallery.say(context, "gallery_missing");
                return;
            }
            View root = ring.getRootView();
            Rect at = rectIn(root, ring);
            float x = at.exactCenterX(), y = at.exactCenterY();
            arm();
            long down = SystemClock.uptimeMillis();
            touch(root, down, down, MotionEvent.ACTION_DOWN, x, y);
            MAIN.postDelayed(() -> {
                try {
                    touch(root, down, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x, y);
                } catch (RuntimeException error) {
                    takeArm();
                    Settings.hookFailedPrivately(InstantGallery.KEY, "Couldn't tap the Instants shutter for the gallery", error);
                }
            }, TAP_MS);
            long until;
            synchronized (InstantGalleryButton.class) { until = armedUntil; }
            // A press that never reached the shutter frees it again, and leaves a note for Copy setup.
            MAIN.postDelayed(() -> {
                boolean missed;
                synchronized (InstantGalleryButton.class) {
                    missed = armedUntil == until && until != 0;
                    if (missed) armedUntil = 0;
                }
                if (missed) Settings.hookFailedPrivately(InstantGallery.KEY, "The shutter didn't take the gallery button's tap",
                    new IllegalStateException("no shutter press within " + ARM_MS + " ms"));
            }, ARM_MS + TAP_MS);
            Log.i(LOG, "instant_gallery: the gallery button tapped the shutter");
        } catch (RuntimeException error) {
            takeArm();
            Settings.hookFailedPrivately(InstantGallery.KEY, "Couldn't tap the Instants shutter for the gallery", error);
        }
    }

    private static void touch(View root, long down, long time, int action, float x, float y) {
        MotionEvent event = MotionEvent.obtain(down, time, action, x, y, 0);
        event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        try {
            root.dispatchTouchEvent(event);
        } finally {
            event.recycle();
        }
    }

    /** [view]'s bounds in [root]'s own coordinates. */
    static Rect rectIn(View root, View view) {
        int[] origin = new int[2], at = new int[2];
        root.getLocationInWindow(origin);
        view.getLocationInWindow(at);
        int x = at[0] - origin[0], y = at[1] - origin[1];
        return new Rect(x, y, x + view.getWidth(), y + view.getHeight());
    }

    /**
     * Where the button goes: a [size] square beside [ring], at least [edge] inside [window], kept [gap] clear of the ring
     * and of every rect in [taken]. Tried in order: the middle of the room on the ring's start side, close beside the ring
     * on that side, the same two on its end side, then above and below it. The first clear one wins. Null when none is,
     * so the button never covers one of Messenger's controls.
     */
    static Rect spot(Rect ring, Rect window, List<Rect> taken, int size, int gap, int edge, boolean rtl) {
        int half = size / 2, cx = ring.centerX(), cy = ring.centerY();
        int[][] left = {{(window.left + ring.left) / 2, cy}, {ring.left - gap - half, cy}};
        int[][] right = {{(ring.right + window.right) / 2, cy}, {ring.right + gap + half, cy}};
        int[][] start = rtl ? right : left, end = rtl ? left : right;
        int[][] centers = {start[0], start[1], end[0], end[1], {cx, ring.top - gap - half}, {cx, ring.bottom + gap + half}};
        Rect inside = new Rect(window.left + edge, window.top + edge, window.right - edge, window.bottom - edge);
        for (int[] center : centers) {
            Rect candidate = new Rect(center[0] - half, center[1] - half, center[0] - half + size, center[1] - half + size);
            if (!inside.contains(candidate)) continue;
            Rect padded = new Rect(candidate);
            padded.inset(-gap, -gap);
            if (Rect.intersects(padded, ring)) continue;
            boolean clear = true;
            for (Rect control : taken) {
                if (Rect.intersects(padded, control)) {
                    clear = false;
                    break;
                }
            }
            if (clear) return candidate;
        }
        return null;
    }

    /**
     * What Messenger shows on [root] that the button must stay off: each visible button, label and icon, by its bounds in
     * [root]. A group with visible children counts through them. The ring, the button and backdrops are left out.
     */
    static List<Rect> controls(View root, View ring, View button) {
        List<Rect> taken = new ArrayList<>();
        long most = (long) (BACKDROP_SHARE * root.getWidth() * root.getHeight());
        ArrayDeque<View> views = new ArrayDeque<>();
        if (root instanceof ViewGroup) addChildren(views, (ViewGroup) root);
        while (!views.isEmpty()) {
            View view = views.poll();
            if (view == ring || view == button || view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.05f
                    || view.getWidth() <= 0 || view.getHeight() <= 0) continue;
            if (view instanceof ViewGroup && visibleChildren((ViewGroup) view)) {
                addChildren(views, (ViewGroup) view);
                continue;
            }
            if ((long) view.getWidth() * view.getHeight() > most || !shows(view)) continue;
            taken.add(rectIn(root, view));
        }
        return taken;
    }

    private static void addChildren(ArrayDeque<View> views, ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) views.add(group.getChildAt(i));
    }

    private static boolean visibleChildren(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) if (group.getChildAt(i).getVisibility() == View.VISIBLE) return true;
        return false;
    }

    /** A view someone reads or taps: a button, a label with words, an icon, or anything with a spoken name. */
    private static boolean shows(View view) {
        if (view.isClickable() || view.isLongClickable() || view.hasOnClickListeners() || !TextUtils.isEmpty(view.getContentDescription())) return true;
        if (view instanceof TextView) return !TextUtils.isEmpty(((TextView) view).getText());
        return view instanceof ImageView && ((ImageView) view).getDrawable() != null;
    }

    /** Whether the ring is on screen now: shown, and not faded out by itself or a parent. */
    static boolean showing(View ring) {
        if (!ring.isShown()) return false;
        float alpha = 1f;
        for (Object at = ring; at instanceof View; at = ((View) at).getParent()) alpha *= ((View) at).getAlpha();
        return alpha > 0.05f;
    }

    /** One shutter ring's button, put on and moved with each layout of the ring's window, and taken off when the ring goes. */
    static final class Follower implements View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener,
            ViewTreeObserver.OnPreDrawListener {
        final WeakReference<View> ring;
        ImageView button;
        ViewTreeObserver observer;
        /** Where the button was put last, or null while it's off the screen. */
        Rect placed;
        /** Whether the ring was on screen at the last look. */
        boolean shown;

        Follower(View ring) { this.ring = new WeakReference<>(ring); }

        @Override public void onViewAttachedToWindow(View view) {
            stopListening();
            observer = view.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            observer.addOnPreDrawListener(this);
            // A view posts only once attached, and the layout that brought the ring here may be over already.
            MAIN.post(this::onGlobalLayout);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            stopListening();
            placed = null;
            ImageView own = button;
            button = null;
            // The window may be walking its children to take them down right now, and a removal in the middle of that
            // leaves a hole the walk trips on, so the button comes off once it's done.
            if (own != null) MAIN.post(() -> drop(own));
        }

        private void stopListening() {
            if (observer != null && observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(this);
                observer.removeOnPreDrawListener(this);
            }
            observer = null;
        }

        @Override public void onGlobalLayout() {
            try {
                place();
            } catch (RuntimeException error) {
                remove();
                Settings.hookFailedPrivately(InstantGallery.KEY, "Couldn't place the gallery button on the Instants camera", error);
            }
        }

        /**
         * Keeps the button with the ring between layouts, since a fade or a hide doesn't lay anything out: it goes when
         * the ring does, and comes back through a fresh look for a clear spot.
         */
        @Override public boolean onPreDraw() {
            View shutter = ring.get();
            if (shutter == null) return true;
            boolean now = showing(shutter);
            if (now != shown) {
                shown = now;
                if (now) MAIN.post(this::onGlobalLayout);
                else hide();
            }
            return true;
        }

        void place() {
            View shutter = ring.get();
            if (shutter == null || !shutter.isAttachedToWindow()) return;
            View root = shutter.getRootView();
            shown = showing(shutter);
            if (!wanted() || !(root instanceof FrameLayout) || root.getWidth() <= 0 || !shown) {
                hide();
                return;
            }
            float density = ViewOnceSave.density(root.getContext());
            int size = Math.round(SIZE_DP * density);
            Rect spot = spot(rectIn(root, shutter), new Rect(0, 0, root.getWidth(), root.getHeight()),
                controls(root, shutter, button), size, Math.round(GAP_DP * density), Math.round(EDGE_DP * density),
                root.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL);
            if (spot == null) {
                if (placed != null || button == null) Log.i(LOG, "instant_gallery: no clear spot for the gallery button beside the shutter");
                hide();
                return;
            }
            FrameLayout frame = (FrameLayout) root;
            if (button == null || button.getParent() != frame) {
                remove();
                button = button(frame.getContext(), size, density);
                frame.addView(button, new FrameLayout.LayoutParams(size, size, Gravity.LEFT | Gravity.TOP));
            }
            if (!spot.equals(placed)) {
                FrameLayout.LayoutParams where = (FrameLayout.LayoutParams) button.getLayoutParams();
                where.leftMargin = spot.left - frame.getPaddingLeft();
                where.topMargin = spot.top - frame.getPaddingTop();
                button.setLayoutParams(where);
                placed = spot;
            }
            if (button.getVisibility() != View.VISIBLE) button.setVisibility(View.VISIBLE);
            Settings.enabled(InstantGallery.KEY);
        }

        /** Off the screen and out of reach of touches, without a layout of its own. */
        private void hide() {
            placed = null;
            if (button != null && button.getVisibility() != View.INVISIBLE) button.setVisibility(View.INVISIBLE);
        }

        void remove() {
            placed = null;
            ImageView own = button;
            button = null;
            if (own != null) drop(own);
        }

        private static void drop(ImageView own) {
            ViewParent parent = own.getParent();
            if (parent instanceof ViewGroup) ((ViewGroup) parent).removeView(own);
        }

        private ImageView button(Context context, int size, float density) {
            ImageView own = new ImageView(context);
            own.setTag(TAG);
            own.setImageDrawable(SettingsIcons.icon(context, SettingsIcons.STORIES, 0xFFFFFFFF));
            own.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int inset = Math.max(0, (size - Math.round(GLYPH_DP * density)) / 2);
            own.setPadding(inset, inset, inset, inset);
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(CORNER_DP * density);
            shape.setColor(0x66000000);
            shape.setStroke(Math.max(1, Math.round(1.5f * density)), 0xCCFFFFFF);
            own.setBackground(shape);
            CharSequence name = new SettingsText(context).get("instant_gallery_button_label");
            own.setContentDescription(name);
            InvisibleButtons.own(own, name);
            own.setOnClickListener(view -> tapped(ring.get()));
            return own;
        }
    }
}
