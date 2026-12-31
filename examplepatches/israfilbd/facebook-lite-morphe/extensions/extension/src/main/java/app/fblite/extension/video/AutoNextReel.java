package app.fblite.extension.video;

import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;
import android.widget.MediaController;

import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.WeakHashMap;

import app.fblite.extension.settings.MorpheSettings;

/**
 * Moves to the next reel when one ends, with the call a swipe makes on the Reels pager.
 *
 * When a video completes, 545.0.0.8.109 tells the observers in FbVideoView.A0I (X.3X2, added with A03(X.4rg)) through
 * AZH(), before it starts the video again (it plays a reel twice, then stops on an end screen). A Proxy joins those
 * observers. The player's position is watched as well, for a jump from the end back to the start, so that a version
 * with other observer names still works. The app restarts a video at once and it may not report playing for a
 * moment, so that jump counts whether or not it is playing.
 *
 * Names (545.0.0.8.109): pager X.10R, horizontal AT2(), layout A05, snap A08 with its mode A02, scroll handler A09
 * with X.11C.A01(A09, int, boolean), items layout.A0L, item snappable A0N, position of a child X.0yt.A02(View).
 */
final class AutoNextReel {
    private static final long TICK_MS = 100;
    /** The last position seen before a loop has to be this close to the end, the first after it this close to 0. */
    private static final int END_MS = 1500;
    private static final int START_MS = 1500;
    /** A reel that does not loop counts as ended after staying stopped at the end for this many ticks. */
    private static final int STOPPED_TICKS = 3;
    /** A jump from the end to the start right after the user seeked is the user's, not the end of the reel. */
    private static final long SEEK_IGNORE_MS = 1500;
    private static final long DEBOUNCE_MS = 1500;
    /** Two button taps closer than this count as one: the list is still scrolling. */
    private static final long BUTTON_DEBOUNCE_MS = 600;
    /** A swipe skips items that do not snap (ads). Further than this is a wrong target, not a skip. */
    private static final int MAX_STEP = 3;

    /** Observer list to the proxy in it. The list keeps observers weakly, so the proxy is kept here. */
    private static final WeakHashMap<Object, Object> OBSERVERS = new WeakHashMap<>();
    private static WeakReference<View> target = new WeakReference<>(null);
    private static String videoId;
    private static int duration;
    private static int last = -1;
    private static int stoppedTicks;
    private static boolean ticking;
    private static long lastAdvance;

    private AutoNextReel() {
    }

    /** Called from the scan with a video that is playing on screen. */
    static void watch(View video) {
        if (target.get() != video) {
            target = new WeakReference<>(video);
            reset();
            VideoFeatures.log("Auto next: watching " + video.getClass().getName() + " " + idOf(video), null);
        }
        // Tried on every scan: the app makes the observer list when it sets the video up.
        join(video);
        if (!ticking) {
            ticking = true;
            VideoFeatures.MAIN.postDelayed(TICK, TICK_MS);
        }
    }

    private static void join(View video) {
        try {
            Object observers = VideoFeatures.field(video, VideoFeatures.videoViewClass(), "A0I");
            if (observers == null || !observers.getClass().getName().equals("X.3X2") || OBSERVERS.containsKey(observers)) return;
            ClassLoader app = observers.getClass().getClassLoader();
            Class<?> listener = Class.forName("X.4rg", false, app);
            final WeakReference<View> ref = new WeakReference<>(video);
            Object proxy = Proxy.newProxyInstance(app, new Class<?>[] {listener}, new InvocationHandler() {
                @Override
                public Object invoke(Object self, Method method, Object[] args) {
                    if (method.getDeclaringClass() == Object.class) {
                        switch (method.getName()) {
                            case "hashCode":
                                return System.identityHashCode(self);
                            case "equals":
                                return self == args[0];
                            default:
                                return "MorpheAutoNextReel";
                        }
                    }
                    // AZH: the video played to the end. Every method of this interface returns nothing.
                    if (method.getName().equals("AZS")) VideoFeatures.MAIN.post(() -> onCompleted(ref.get()));
                    return null;
                }
            });
            // Put in the map first, so that a failure is not tried again on every scan.
            OBSERVERS.put(observers, proxy);
            observers.getClass().getMethod("A03", listener).invoke(observers, proxy);
        } catch (Throwable t) {
            VideoFeatures.log("Auto next: could not join the video observers", t);
        }
    }

    private static void onCompleted(View video) {
        try {
            if (video == null || !video.isShown()
                    || !MorpheSettings.isEnabled(video.getContext(), MorpheSettings.AUTO_NEXT_REEL)) return;
            VideoFeatures.log("Auto next: the app reported the end of " + idOf(video), null);
            advance(video, 1);
        } catch (Throwable t) {
            VideoFeatures.log("Auto next reel failed", t);
        }
    }

    static void stop() {
        ticking = false;
        target = new WeakReference<>(null);
        VideoFeatures.MAIN.removeCallbacks(TICK);
        reset();
    }

    private static void reset() {
        videoId = null;
        duration = 0;
        last = -1;
        stoppedTicks = 0;
    }

    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            View video = target.get();
            if (video == null || !video.isShown()
                    || !MorpheSettings.isEnabled(video.getContext(), MorpheSettings.AUTO_NEXT_REEL)) {
                stop();
                return;
            }
            try {
                check(video);
            } catch (Throwable t) {
                VideoFeatures.log("Auto next reel failed", t);
                stop();
                return;
            }
            VideoFeatures.MAIN.postDelayed(this, TICK_MS);
        }
    };

    private static void check(View video) throws Exception {
        Object value = VideoFeatures.field(video, VideoFeatures.videoViewClass(), "A0G");
        if (!(value instanceof MediaController.MediaPlayerControl)) return;
        MediaController.MediaPlayerControl player = (MediaController.MediaPlayerControl) value;
        int total = player.getDuration();
        if (total < 1000) return;
        // A view is reused for other videos: what was seen of the last one says nothing about this one.
        String id = idOf(video);
        if (total != duration || (id != null && !id.equals(videoId))) {
            reset();
            duration = total;
            videoId = id;
        }
        int position = player.getCurrentPosition();
        boolean playing = player.isPlaying();
        if (SystemClock.uptimeMillis() - VideoFeatures.userSeekAt < SEEK_IGNORE_MS) {
            last = -1;
            return;
        }
        boolean looped = last >= total - END_MS && position <= START_MS && last - position >= total / 2;
        if (position < last - 500) {
            VideoFeatures.log("Auto next: position " + last + " -> " + position + " of " + total + ", playing " + playing, null);
        }
        stoppedTicks = !playing && position >= total - 200 ? stoppedTicks + 1 : 0;
        last = position;
        if (looped || stoppedTicks == STOPPED_TICKS) advance(video, 1);
    }

    private static String idOf(View video) {
        try {
            return (String) video.getClass().getMethod("getVideoId").invoke(video);
        } catch (Throwable t) {
            return null;
        }
    }

    /** True when the video is a reel, so there is a next one to move to. */
    static boolean isReel(View video) {
        try {
            View child = video;
            while (child.getParent() instanceof View) {
                View parent = (View) child.getParent();
                if (parent.getClass().getName().equals("X.10R")) {
                    return !(Boolean) parent.getClass().getMethod("AT2").invoke(parent)
                            && child.getHeight() >= parent.getHeight() * 0.8f;
                }
                child = parent;
            }
        } catch (Throwable t) {
            VideoFeatures.log("Auto next: could not read the reel list", t);
        }
        return false;
    }

    /** The user's Next (1) and Previous (-1) buttons: move without waiting for the end. */
    static void move(View video, int direction) throws Exception {
        if (SystemClock.uptimeMillis() - lastAdvance < BUTTON_DEBOUNCE_MS) return;
        lastAdvance = 0;
        advance(video, direction);
    }

    private static void advance(View video, int direction) throws Exception {
        long now = SystemClock.uptimeMillis();
        if (now - lastAdvance < DEBOUNCE_MS) return;

        // The list that holds the video, and the item view in it.
        View child = video;
        View pager = null;
        while (child.getParent() instanceof View) {
            View parent = (View) child.getParent();
            if (parent.getClass().getName().equals("X.10R")) {
                pager = parent;
                break;
            }
            child = parent;
        }
        if (pager == null) {
            VideoFeatures.log("Auto next: no reel list around the video", null);
            return;
        }
        Class<?> pagerClass = pager.getClass();
        // Reels: a vertical, snapping list whose items fill it. The feed is not snapping.
        if ((Boolean) pagerClass.getMethod("AT2").invoke(pager)) return;
        Object snap = VideoFeatures.field(pager, pagerClass, "A08");
        Object handler = VideoFeatures.field(pager, pagerClass, "A09");
        Object layout = VideoFeatures.field(pager, pagerClass, "A05");
        if (snap == null || handler == null || layout == null
                || (Integer) VideoFeatures.field(snap, snap.getClass(), "A02") == 0
                || child.getHeight() < pager.getHeight() * 0.8f) {
            VideoFeatures.log("Auto next: not a reel (item " + child.getHeight() + " of " + pager.getHeight() + ")", null);
            return;
        }

        // Only the reel on screen may move the pager: a preloaded neighbour would scroll over real reels.
        Rect visible = new Rect();
        boolean onScreen = PictureInPicture.isShowing()
                ? PictureInPicture.mostlyInside(child, pager)
                : child.getGlobalVisibleRect(visible) && visible.height() >= pager.getHeight() * 0.7f;
        if (!onScreen) {
            VideoFeatures.log("Auto next: the ended reel is not on screen", null);
            return;
        }

        int current = (Integer) Class.forName("X.0yt", false, pagerClass.getClassLoader()).getMethod("A02", View.class)
                .invoke(null, child);
        Object list = VideoFeatures.field(layout, layout.getClass(), "A0L");
        if (current < 0 || !(list instanceof List)) {
            VideoFeatures.log("Auto next: position of the reel unknown (" + current + ")", null);
            return;
        }
        List<?> items = (List<?>) list;
        int next = current + direction;
        while (next >= 0 && next < items.size() && Math.abs(next - current) <= MAX_STEP && !snappable(items.get(next))) {
            next += direction;
        }
        if (next < 0 || next >= items.size() || Math.abs(next - current) > MAX_STEP) {
            VideoFeatures.log("Auto next: no reel " + (direction > 0 ? "after " : "before ") + current + " of " + items.size(), null);
            return;
        }
        VideoFeatures.log("Moving from reel at index " + current + ", moving to " + next, null);
        Class<?> scroller = handler.getClass();
        scroller.getMethod("A01", scroller, int.class, boolean.class).invoke(null, handler, next, false);
        lastAdvance = now;
    }

    private static boolean snappable(Object item) throws Exception {
        return (Boolean) VideoFeatures.field(item, item.getClass(), "A0N");
    }
}
