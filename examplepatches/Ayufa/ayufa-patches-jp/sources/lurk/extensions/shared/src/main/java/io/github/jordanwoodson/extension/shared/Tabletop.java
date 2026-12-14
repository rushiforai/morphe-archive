package io.github.jordanwoodson.extension.shared;

import android.app.Activity;
import android.app.Application;
import android.graphics.Insets;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Tabletop mode: with a foldable half open and its fold lying across the screen, the player stays on the half that
 * stands up and what the app shows under its player (chat, the video's details) starts on the half that lies flat.
 *
 * All three apps have a stacked layout, the one a phone held upright gets: the player across the top at the
 * video's shape, everything else below. On a foldable's inner screen that player is taller than half the screen,
 * so it runs over the fold. Its height follows its width, so this makes the activity's content narrower, by the
 * same margin left and right, until the player ends where the fold begins. The app only has to use that stacked
 * layout while this is active, which is the part each app's patch does ({@link #active}).
 *
 * Nothing changes unless the app's switch is on, the device reports a fold in that posture ({@link Fold}) and a
 * player is on screen.
 */
public final class Tabletop {
    /** What an app tells this class about itself. Called on the main thread. */
    public interface App {
        /** The app's switch. */
        boolean enabled();

        /** The player on screen in this activity, however the app has it laid out; null when there is none. */
        View player(Activity activity);

        /** Tabletop mode started or ended for this activity: the app should choose its layout again. */
        void changed(Activity activity);

        /**
         * Whether a player that fills the window is a full screen mode the viewer chose, to be left as it is. An
         * app whose only layout on its side is the player over the whole window answers no: that layout is the
         * one this mode replaces.
         */
        default boolean keepsFullScreen() {
            return true;
        }
    }

    /** How many times one posture may correct the margin: a layout that doesn't follow it can't loop. */
    private static final int MAX_CORRECTIONS = 6;
    /**
     * A correction waits until the layout has been still this long, and then until it measures the same again
     * this much later, so it follows no frame of the app's change of layout.
     */
    private static final long SETTLE_MS = 300;
    /**
     * Tabletop mode starts no sooner than this after the activity was seen to leave picture-in-picture: the app is
     * still putting its player back at the window's size, and a player resized twice in that moment can keep
     * drawing its video at the small window's size (seen in Twitch).
     */
    private static final long AFTER_PIP_MS = 700;
    /** The content never gets narrower than this share of the window. */
    private static final float MIN_WIDTH = 0.5f;
    /** A player this much of the content's width is the stacked layout's. */
    private static final float STACKED = 0.9f;
    /** A video's usual shape, for the first margin, before the stacked player can be measured. */
    private static final float WIDE = 16f / 9f;

    /**
     * Each activity's state, weakly on both sides: a state holds the activity's views, so a strong value would
     * keep its own key, and with it every destroyed activity, for as long as the app runs. The activity owns its
     * state (as a lifecycle callback and as its content's layout listener) and lets go of it when it is destroyed.
     */
    private static final Map<Activity, WeakReference<State>> STATES = new WeakHashMap<>();

    private Tabletop() {
    }

    /**
     * Starts tabletop mode for an activity that shows the app's player: follows the fold and the activity's layout
     * until the activity is destroyed. Main thread, from the activity's onCreate.
     */
    public static void attach(Activity activity, App app) {
        if (activity == null || app == null || STATES.containsKey(activity)) return;
        try {
            View content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            State state = new State(activity, app, content);
            STATES.put(activity, new WeakReference<>(state));
            content.getViewTreeObserver().addOnGlobalLayoutListener(state);
            // Before Android 10 only the application takes lifecycle callbacks; it gives this one back at destroy.
            if (Build.VERSION.SDK_INT >= 29) {
                activity.registerActivityLifecycleCallbacks(state);
            } else {
                activity.getApplication().registerActivityLifecycleCallbacks(state);
            }
            Fold.watch(activity, state);
        } catch (RuntimeException e) {
            Logger.d("tabletop: " + e);
        }
    }

    /** Whether this activity is in tabletop mode right now: the app should use its stacked layout. */
    public static boolean active(Activity activity) {
        State state = state(activity);
        return state != null && state.margin > 0;
    }

    /**
     * The margin, in pixels, on each side of this activity's content in tabletop mode; 0 outside it. An app that
     * tells its layout code the window's width takes two of these off.
     */
    public static int margin(Activity activity) {
        State state = state(activity);
        return state == null ? 0 : state.margin;
    }

    private static State state(Activity activity) {
        WeakReference<State> reference = activity == null ? null : STATES.get(activity);
        return reference == null ? null : reference.get();
    }

    private static final class State implements Fold.Listener, ViewTreeObserver.OnGlobalLayoutListener,
            Application.ActivityLifecycleCallbacks {
        private final App app;
        private final View content;
        private final WeakReference<Activity> activity;
        private boolean destroyed;
        int margin;
        private int corrections;
        /** What the corrections were counted for: the fold's top, the content's width and the player. */
        private int countedFold = -1;
        private int countedWidth = -1;
        private View countedPlayer;
        private boolean fitting;
        private final Runnable settled = () -> fit(true);
        /** The correction measured when the layout last settled; -1 when none is waiting to be confirmed. */
        private int measured = -1;
        private boolean pictureInPicture;
        /** When the activity was seen to have left picture-in-picture, by the uptime clock; 0 for never. */
        private long pictureInPictureLeftAt;

        State(Activity activity, App app, View content) {
            this.activity = new WeakReference<>(activity);
            this.app = app;
            this.content = content;
        }

        @Override
        public void changed(Activity activity) {
            fit(false);
        }

        @Override
        public void onGlobalLayout() {
            fit(false);
        }

        /**
         * Starting and ending tabletop mode happen at once. Correcting a margin that is already there waits for
         * the layout to settle: the app animates into its stacked layout, and a frame of that isn't its shape.
         */
        private void fit(boolean settledNow) {
            Activity activity = this.activity.get();
            if (activity == null || fitting || destroyed) return;
            fitting = true;
            try {
                content.removeCallbacks(settled);
                int wanted = wanted(activity);
                if (wanted > 0 && margin == 0 && pictureInPictureLeftAt != 0) {
                    long wait = pictureInPictureLeftAt + AFTER_PIP_MS - SystemClock.uptimeMillis();
                    if (wait > 0) {
                        content.postDelayed(settled, wait);
                        return;
                    }
                }
                if (wanted > 0 && margin > 0 && wanted != margin) {
                    if (!settledNow || wanted != measured) {
                        measured = settledNow ? wanted : -1;
                        content.postDelayed(settled, SETTLE_MS);
                        return;
                    }
                    corrections++;
                }
                measured = -1;
                apply(activity, wanted);
            } catch (RuntimeException e) {
                Logger.d("tabletop: " + e);
                apply(activity, 0);
            } finally {
                fitting = false;
            }
        }

        /** The margin this layout asks for. */
        private int wanted(Activity activity) {
            if (!app.enabled()) return 0;
            Rect fold = Fold.tabletop(activity);
            int width = content.getWidth();
            if (activity.isInPictureInPictureMode()) {
                pictureInPicture = true;
                return 0;
            }
            if (pictureInPicture) {
                pictureInPicture = false;
                pictureInPictureLeftAt = SystemClock.uptimeMillis();
            }
            if (fold == null || width <= 0) return 0;
            View player = app.player(activity);
            if (player == null || !player.isShown() || player.getWidth() <= 0 || player.getHeight() <= 0) return 0;
            if (fold.top != countedFold || width != countedWidth || player != countedPlayer) {
                countedFold = fold.top;
                countedWidth = width;
                countedPlayer = player;
                corrections = 0;
            }
            // A player as tall and as wide as the window is the app's full screen one: its height doesn't follow
            // its width. One as tall but with chat beside it is the side by side layout, which does get a margin.
            if (app.keepsFullScreen() && player.getHeight() >= content.getHeight() * STACKED
                    && player.getWidth() >= (width - 2 * margin) * STACKED) {
                return 0;
            }
            int[] place = new int[2];
            player.getLocationInWindow(place);
            int top = place[1];
            int inner = width - 2 * margin;
            boolean stacked = player.getWidth() >= inner * STACKED;
            if (margin == 0) {
                // Side by side with chat, or stacked and over the fold: start from a 16:9 player under the bars.
                if (stacked && top + player.getHeight() <= fold.top) return 0;
                return bounded(width, (width - (fold.top - topInset()) * WIDE) / 2f);
            }
            if (!stacked) return margin;  // the app hasn't gone to its stacked layout yet
            int bottom = top + player.getHeight();
            if (Math.abs(bottom - fold.top) <= 2 || corrections >= MAX_CORRECTIONS) return margin;
            if (top >= fold.top) return 0;
            // The player's height follows its width; whatever else is beside it keeps its width.
            float shape = (float) player.getWidth() / player.getHeight();
            float beside = inner - player.getWidth();
            return bounded(width, (width - ((fold.top - top) * shape + beside)) / 2f);
        }

        /** A margin no wider than leaves [MIN_WIDTH] of the window; 0 when the player fits without one. */
        private int bounded(int width, float margin) {
            float most = width * (1f - MIN_WIDTH) / 2f;
            return margin <= 0 ? 0 : Math.round(Math.min(margin, most));
        }

        /** The height of the bars and the camera cutout at the top of the window, shown or not. */
        private int topInset() {
            WindowInsets insets = content.getRootWindowInsets();
            if (insets == null) return 0;
            Insets bars = insets.getInsetsIgnoringVisibility(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            return bars.top;
        }

        private void apply(Activity activity, int wanted) {
            if (wanted == margin) return;
            boolean toggled = (wanted > 0) != (margin > 0);
            margin = wanted;
            content.setPadding(wanted, content.getPaddingTop(), wanted, content.getPaddingBottom());
            if (Logger.debug()) Logger.d("tabletop: margin " + wanted);
            if (toggled) app.changed(activity);
        }

        /** The activity is gone: nothing of it is measured, called or kept after this. */
        @Override
        public void onActivityDestroyed(Activity gone) {
            if (gone != activity.get()) return;
            destroyed = true;
            if (Build.VERSION.SDK_INT >= 29) {
                gone.unregisterActivityLifecycleCallbacks(this);
            } else {
                gone.getApplication().unregisterActivityLifecycleCallbacks(this);
            }
            STATES.remove(gone);
            content.removeCallbacks(settled);
            ViewTreeObserver observer = content.getViewTreeObserver();
            if (observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
            countedPlayer = null;
        }

        @Override
        public void onActivityCreated(Activity a, Bundle saved) {
        }

        @Override
        public void onActivityStarted(Activity a) {
        }

        @Override
        public void onActivityResumed(Activity a) {
        }

        @Override
        public void onActivityPaused(Activity a) {
        }

        @Override
        public void onActivityStopped(Activity a) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity a, Bundle out) {
        }
    }
}
