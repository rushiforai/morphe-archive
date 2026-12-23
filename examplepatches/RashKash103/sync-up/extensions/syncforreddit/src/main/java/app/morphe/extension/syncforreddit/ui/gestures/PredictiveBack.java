package app.morphe.extension.syncforreddit.ui.gestures;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Application;
import android.graphics.Outline;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.window.BackEvent;
import android.window.OnBackAnimationCallback;
import android.window.OnBackInvokedDispatcher;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.haptics.Motion;
import app.morphe.extension.syncforreddit.ui.swipe.SwipeBack;

/**
 * Shows the screen underneath while a back gesture is held, on the screens that only close on
 * back.
 *
 * <p>Android draws that peek itself only for a window that is opaque, and every one of these is
 * see-through for Sync's own swipe back, so the system draws the arrow and nothing else. The
 * screen underneath is already being drawn, though, which is the whole of what a peek needs: the
 * window is shrunk, rounded, and moved with the finger, the way Android moves an opaque one, and
 * closed or put back when the finger lifts.
 *
 * <p>Only from Android 14, where a gesture reports how far it has gone. Android 13 goes back as
 * it always did.
 *
 * @noinspection unused
 */
public final class PredictiveBack {
    private PredictiveBack() {}

    /**
     * The screens given a peek. Each is made see-through by Sync, and each closes on back. That
     * includes the settings: on a phone every settings screen is a window of its own, opened
     * over the one it was reached from, and on a tablet a screen replaces the right-hand pane
     * without being remembered, so back closes either way. A feed in a window of its own closes
     * its panel or drawer first, which {@link #closesInside} answers.
     */
    private static final Set<String> PEEKS = new HashSet<>(Arrays.asList(
            "CommentsActivity",
            "PreferencesActivity",
            "CasualActivity",
            "MessagingActivity",
            "ModActivity",
            "BanActivity",
            "PreferencesSearchActivity"
    ));

    /** How a back gesture is drawn, chosen under Settings > General. Slide until changed. */
    private static final String STYLE_KEY = "sync_up_predictive_back_style";

    /** Nothing more than Android's arrow, as without the patch. */
    static final String OFF = "off";

    /** The screen shrinks and moves with the finger, with the feed beside it. */
    static final String SHRINK = "shrink";

    /** The screen slides away at full size, over the feed sliding into place beneath it. */
    static final String SLIDE = "slide";

    static String style() {
        String said = app.morphe.extension.syncforreddit.settings.SyncUpSettings.word(STYLE_KEY, SLIDE);
        return OFF.equals(said) || SHRINK.equals(said) ? said : SLIDE;
    }

    /** Every screen of the app still alive, oldest first, so the one beneath can be found. */
    private static final java.util.List<java.lang.ref.WeakReference<Activity>> open =
            new java.util.ArrayList<>();

    /**
     * @return The screen drawn directly beneath this one: the newest of the app's own screens
     *         opened before it in the same task and not closing. Null where there is none of
     *         ours, such as a post opened from a link in another app.
     */
    @Nullable
    static Activity beneath(Activity above) {
        boolean passed = false;
        for (int at = open.size() - 1; at >= 0; at--) {
            Activity each = open.get(at).get();
            if (each == null) {
                continue;
            }
            if (each == above) {
                passed = true;
                continue;
            }
            if (passed && each.getTaskId() == above.getTaskId() && !each.isFinishing()) {
                return each;
            }
        }
        // A feed held in the search panel opens as a task of its own, over the task it was held
        // in. It is only see-through where that is so, and a peek is only drawn where it is
        // see-through, so the newest screen of ours in another task is the one beneath it.
        for (int at = open.size() - 1; at >= 0; at--) {
            Activity each = open.get(at).get();
            if (each != null && each != above && each.getTaskId() != above.getTaskId()
                    && !each.isFinishing()) {
                return each;
            }
        }
        return null;
    }

    /**
     * Whether a sheet or a dialog is open over this screen.
     *
     * <p>A sheet is a window of its own, so moving the screen beneath a slide would leave the
     * sheet where it was, and the two came apart: holding a subreddit in the search panel opens
     * it over the feed with the panel still up. Such a screen is left where it is. Found by
     * shape, since the library's names are the minifier's: the fragment manager's one public
     * method answering a list is its fragments, and a sheet is a fragment holding a showing
     * {@link android.app.Dialog}.
     */
    static boolean hasSheetUp(Activity activity) {
        try {
            Object manager =
                    app.morphe.extension.syncforreddit.mirror.MirrorAlerts.managerOf(activity);
            if (manager == null) {
                return false;
            }
            java.util.List<?> fragments = null;
            for (java.lang.reflect.Method each : manager.getClass().getMethods()) {
                if (each.getParameterTypes().length == 0
                        && java.util.List.class.equals(each.getReturnType())) {
                    fragments = (java.util.List<?>) each.invoke(manager);
                    break;
                }
            }
            if (fragments == null) {
                return false;
            }
            for (Object fragment : fragments) {
                for (Class<?> type = fragment == null ? null : fragment.getClass();
                     type != null && type != Object.class; type = type.getSuperclass()) {
                    for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                        if (!android.app.Dialog.class.isAssignableFrom(field.getType())) {
                            continue;
                        }
                        field.setAccessible(true);
                        Object dialog = field.get(fragment);
                        if (dialog instanceof android.app.Dialog
                                && ((android.app.Dialog) dialog).isShowing()) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "back: could not tell whether a sheet is up: " + ex);
            // Not knowing, leave the screen beneath where it is.
            return true;
        }
        return false;
    }

    /**
     * Whether back on this screen closes something inside it rather than the screen itself.
     *
     * <p>A feed opened in a window of its own closes its side panel or its drawer first, which
     * Sync did from the back key. With predictive back that key is never sent, so it is asked
     * here, and {@link #closeInside} does what Sync did.
     */
    static boolean closesInside(Activity activity) {
        try {
            Object screen = activity;
            return screen instanceof com.laurencedawson.reddit_sync.ui.activities.CasualActivity
                    && ((com.laurencedawson.reddit_sync.ui.activities.CasualActivity) screen).a();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "back: could not ask about the panel: " + ex);
            return false;
        }
    }

    static void closeInside(Activity activity) {
        try {
            Object screen = activity;
            ((com.laurencedawson.reddit_sync.ui.activities.CasualActivity) screen).O0();
        } catch (Throwable ex) {
            Logger.printInfo(() -> "back: could not close the panel: " + ex);
        }
    }

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    private static boolean watching;

    /** The screen a peek has just carried off, so its closing is not drawn a second time. */
    @Nullable
    private static java.lang.ref.WeakReference<Activity> carriedOff;

    /**
     * Called in place of the closing animation Sync sets as one of these screens closes.
     *
     * <p>Sync sets it in the same breath as it closes the screen, a frame after being asked to,
     * so asking for no animation afterwards is too late: the screen the peek had just carried
     * off came back and slid away with Sync's own animation. Anything not carried off by a
     * peek is closed exactly as Sync closes it.
     */
    @SuppressWarnings("deprecation")
    public static void closing(Activity activity, int enter, int exit) {
        java.lang.ref.WeakReference<Activity> held = carriedOff;
        if (held != null && held.get() == activity) {
            carriedOff = null;
            activity.overridePendingTransition(0, 0);
            Logger.printDebug(() -> "back: " + activity.getClass().getSimpleName()
                    + " closed with nothing more drawn");
            return;
        }
        activity.overridePendingTransition(enter, exit);
    }

    /** Called as the app starts, before any of its windows exist. */
    public static synchronized void watch(@Nullable Application app) {
        if (app == null || watching || !isPatchIncluded()
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return;
        }
        watching = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {
                open.add(new java.lang.ref.WeakReference<>(activity));
                if (PEEKS.contains(activity.getClass().getSimpleName())) {
                    Peek.attach(activity);
                }
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {}

            @Override
            public void onActivityResumed(@NonNull Activity activity) {}

            @Override
            public void onActivityPaused(@NonNull Activity activity) {}

            @Override
            public void onActivityStopped(@NonNull Activity activity) {}

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity,
                                                    @NonNull Bundle state) {}

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
                for (int at = open.size() - 1; at >= 0; at--) {
                    Activity each = open.get(at).get();
                    if (each == null || each == activity) {
                        open.remove(at);
                    }
                }
            }
        });
    }

    /** One window's peek. Kept apart so nothing from Android 14 is reached on anything older. */
    @RequiresApi(api = Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private static final class Peek implements OnBackAnimationCallback {
        /**
         * How far the window shrinks at the end of the gesture. Android's own peek stops at 90%,
         * which on a see-through window leaves almost nothing of the screen underneath in view.
         */
        private static final float SHRINK_BY = 0.2f;

        /** How far it moves away from the edge the gesture began at, as a share of its width. */
        private static final float SHIFT = 0.15f;

        /** How far it follows the finger up or down, as a share of how far the finger moved. */
        private static final float FOLLOW = 0.15f;

        /** How round its corners are at the end of the gesture. */
        private static final float CORNER_DP = 32f;

        /**
         * How far to one side the screen beneath starts when sliding, as a share of its width.
         * It moves into place as the screen above is carried off, as a stack of screens does in
         * Samsung's own apps.
         */
        private static final float BEHIND = 0.25f;

        private final Activity activity;

        /** How this gesture is drawn, settled as it starts. */
        private String drawing = OFF;

        /** Whether this gesture is drawing anything, settled as it starts. */
        private boolean peeking;

        /** Whether the screen is already being carried off, so a new gesture is ignored. */
        private boolean leaving;

        /** Whether the gesture under way began while leaving, and is to be ignored. */
        private boolean ignoring;

        /** Whether this gesture closes something inside the screen rather than the screen. */
        private boolean inside;

        /** Which way the window moves: away from the edge the gesture began at. */
        private float away = 1f;

        /** How far the gesture has gone, from 0 to 1. */
        private float progress;

        /** Where the finger began, and how far up or down the window has been carried since. */
        private float startX;

        private float startY;

        private float carriedY;

        /** The screen beneath, while it is moved for a slide. Put back when the gesture ends. */
        @Nullable
        private View under;

        @Nullable
        private ValueAnimator settling;

        /** What the content was outlined and clipped by before a peek, put back after it. */
        @Nullable
        private ViewOutlineProvider outlinedBy;

        private boolean clipped;

        private boolean dressed;

        /** The content the peek has dressed, so it is the one undressed. */
        @Nullable
        private View dressedContent;

        /**
         * The shade drawn behind the screen as it moves, as Sync draws one behind a post being
         * swiped away, and what the window had behind it before.
         */
        private final android.graphics.drawable.ColorDrawable shade =
                new android.graphics.drawable.ColorDrawable(0x99000000);

        @Nullable
        private android.graphics.drawable.Drawable behindBefore;

        private boolean shaded;

        private Peek(Activity activity) {
            this.activity = activity;
        }

        static void attach(Activity activity) {
            try {
                activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                        OnBackInvokedDispatcher.PRIORITY_DEFAULT, new Peek(activity));
            } catch (Throwable ex) {
                Logger.printInfo(() -> "back: could not give "
                        + activity.getClass().getSimpleName() + " a peek: " + ex);
            }
        }

        private View window() {
            return activity.getWindow().getDecorView();
        }

        /**
         * What moves: everything the window holds, rather than the window itself, so that the
         * window can draw the shade behind it. Usually only the content; Android may add the
         * status and navigation bar backgrounds beside it, which move with it.
         */
        private java.util.List<View> panes() {
            java.util.List<View> panes = new java.util.ArrayList<>();
            View window = window();
            if (window instanceof android.view.ViewGroup) {
                android.view.ViewGroup root = (android.view.ViewGroup) window;
                for (int at = 0; at < root.getChildCount(); at++) {
                    panes.add(root.getChildAt(at));
                }
            }
            if (panes.isEmpty()) {
                panes.add(window);
            }
            return panes;
        }

        /** The largest of them, which is the screen itself and is the one given round corners. */
        private View content() {
            View largest = null;
            long area = -1;
            for (View pane : panes()) {
                long its = (long) pane.getWidth() * pane.getHeight();
                if (its > area) {
                    area = its;
                    largest = pane;
                }
            }
            return largest;
        }

        /**
         * How dark the shade is: what Sync draws behind a post being swiped away, 60% black at
         * the start and nothing once the screen has gone.
         *
         * <p>The 60% is in the color itself, not only in its alpha: a window decides whether its
         * background is opaque as it is handed one, and an opaque black faded afterwards left
         * the window drawing solid black behind the screen instead of the feed.
         */
        private void shadeTo(float at) {
            View window = window();
            if (!shaded) {
                behindBefore = window.getBackground();
                window.setBackground(shade);
                shaded = true;
            }
            shade.setAlpha((int) (Math.max(0f, Math.min(1f, 1f - at)) * 255f));
        }

        /**
         * Where each pane was, and how opaque, before the peek moved it. Most sit at nought, but
         * a view of this bundle's own may be placed by its translation, as the navigation pill
         * is: the peek is added to that rather than written over it, or the pill was thrown to
         * the corner during the gesture and left at nought after it.
         */
        private final java.util.Map<View, float[]> before = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

        /** Moves every pane as one, about the middle of the window. */
        private void placePanes(float scale, float x, float y, float alpha) {
            View window = window();
            for (View pane : panes()) {
                float[] was = before.get(pane);
                if (was == null) {
                    was = new float[] {pane.getTranslationX(), pane.getTranslationY(),
                            pane.getAlpha()};
                    before.put(pane, was);
                }
                pane.setPivotX(window.getWidth() / 2f - pane.getLeft() - was[0]);
                pane.setPivotY(window.getHeight() / 2f - pane.getTop() - was[1]);
                pane.setScaleX(scale);
                pane.setScaleY(scale);
                pane.setTranslationX(was[0] + x);
                pane.setTranslationY(was[1] + y);
                pane.setAlpha(was[2] * alpha);
            }
        }

        @Override
        public void onBackStarted(@NonNull BackEvent event) {
            Motion.stretchStarted();
            ignoring = leaving;
            if (ignoring) {
                return;
            }
            inside = closesInside(activity);
            if (inside) {
                // Back closes the panel or the drawer, so the screen itself does not move.
                peeking = false;
                return;
            }
            stopSettling();
            drawing = style();
            // Only where what is underneath is being drawn: an opaque window moved would show
            // black around it.
            peeking = !OFF.equals(drawing) && SwipeBack.isSeeThrough(activity);
            // A slide always leaves to the right, the way a screen opening comes in from it;
            // leaving to the left after a gesture from the right edge read as backwards.
            away = SLIDE.equals(drawing) || event.getSwipeEdge() != BackEvent.EDGE_RIGHT ? 1f : -1f;
            progress = 0f;
            startX = event.getTouchX();
            startY = event.getTouchY();
            carriedY = 0f;
            under = null;
            if (!peeking) {
                return;
            }
            if (SLIDE.equals(drawing)) {
                Activity below = beneath(activity);
                if (below != null && below.getWindow() != null && !hasSheetUp(below)) {
                    under = below.getWindow().getDecorView();
                }
                return;
            }
            View window = content();
            if (window == null) {
                return;
            }
            if (!dressed) {
                outlinedBy = window.getOutlineProvider();
                clipped = window.getClipToOutline();
                dressedContent = window;
                dressed = true;
            }
            window.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    float corner = CORNER_DP * view.getResources().getDisplayMetrics().density
                            * progress;
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), corner);
                }
            });
            window.setClipToOutline(true);
        }

        @Override
        public void onBackProgressed(@NonNull BackEvent event) {
            // Felt however the gesture is drawn, or where it is not drawn at all.
            if (!ignoring && !inside && activity.getWindow() != null) {
                Motion.stretched(activity.getWindow().getDecorView(), event.getProgress());
            }
            if (ignoring || !peeking) {
                return;
            }
            if (SLIDE.equals(drawing)) {
                // A slide follows the finger itself, as a page being pulled aside does.
                int width = window().getWidth();
                float moved = Math.abs(event.getTouchX() - startX);
                draw(width <= 0 ? 0f : Math.max(0f, Math.min(1f, moved / width)));
                return;
            }
            carriedY = (event.getTouchY() - startY) * FOLLOW;
            draw(event.getProgress());
        }

        @Override
        public void onBackCancelled() {
            Motion.stretchCancelled();
            if (ignoring || !peeking) {
                return;
            }
            settle(0f, 200, null);
        }

        @Override
        public void onBackInvoked() {
            if (ignoring) {
                return;
            }
            Motion.stretchReleased();
            if (inside) {
                closeInside(activity);
                return;
            }
            if (!peeking) {
                goBack();
                return;
            }
            stopSettling();
            leaving = true;
            if (SLIDE.equals(drawing)) {
                // The rest of the way across, with the screen beneath arriving in place.
                settle(1f, 220, this::goBack);
                return;
            }
            // Carried the rest of the way off the screen, then closed with nothing more drawn.
            View window = window();
            float scale = 1f - SHRINK_BY * progress;
            float from = away * SHIFT * window.getWidth() * progress;
            float to = away * window.getWidth();
            float fromY = carriedY * progress;
            float shadeFrom = progress;
            ValueAnimator carrying = ValueAnimator.ofFloat(0f, 1f);
            carrying.setDuration(180);
            carrying.setInterpolator(new DecelerateInterpolator());
            carrying.addUpdateListener(step -> {
                float done = (float) step.getAnimatedValue();
                placePanes(scale, from + (to - from) * done, fromY, 1f - done);
                shadeTo(shadeFrom + (1f - shadeFrom) * done);
            });
            carrying.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    goBack();
                }
            });
            settling = carrying;
            carrying.start();
        }

        /**
         * Does what back does on this screen, without drawing its closing a second time.
         *
         * <p>Sync does not close one of these screens when asked: it posts the closing to the next
         * frame, and sets its own closing animation there, which {@link #closing} answers. So
         * whether the screen is closing at all is only known a frame later, behind that post.
         * Deciding at once saw a screen that was not closing yet and put the window back, and
         * the screen then closed with Sync's slide: the post reappearing and swiping away again.
         */
        @SuppressWarnings("deprecation")
        private void goBack() {
            try {
                putBackWhatIsBeneath();
                if (peeking) {
                    carriedOff = new java.lang.ref.WeakReference<>(activity);
                }
                // Every screen given a peek closes on back and does nothing else, and Android's
                // own way there finishes after any transition, later still than Sync's post.
                activity.finish();
                if (activity.isFinishing() && peeking) {
                    activity.overridePendingTransition(0, 0);
                }
                // Behind Sync's own closing, which it posts: only once that has run does the
                // screen say whether it is closing at all.
                window().post(() -> {
                    if (!activity.isFinishing()) {
                        carriedOff = null;
                        leaving = false;
                        reset();
                    }
                });
            } catch (Throwable ex) {
                Logger.printInfo(() -> "back: could not go back: " + ex);
                carriedOff = null;
                leaving = false;
                reset();
            }
        }

        private void draw(float at) {
            progress = at;
            View window = window();
            shadeTo(at);
            if (SLIDE.equals(drawing)) {
                placePanes(1f, away * window.getWidth() * at, 0f, 1f);
                View below = under;
                if (below != null) {
                    below.setTranslationX(-away * BEHIND * below.getWidth() * (1f - at));
                }
                return;
            }
            placePanes(1f - SHRINK_BY * at, away * SHIFT * window.getWidth() * at,
                    carriedY * at, 1f);
            View content = dressedContent;
            if (content != null) {
                content.invalidateOutline();
            }
        }

        private void settle(float to, long duration, @Nullable Runnable then) {
            stopSettling();
            ValueAnimator moving = ValueAnimator.ofFloat(progress, to);
            moving.setDuration(duration);
            moving.setInterpolator(new DecelerateInterpolator());
            moving.addUpdateListener(step -> draw((float) step.getAnimatedValue()));
            moving.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (to == 0f) {
                        reset();
                    }
                    if (then != null) {
                        then.run();
                    }
                }
            });
            settling = moving;
            moving.start();
        }

        private void stopSettling() {
            ValueAnimator running = settling;
            settling = null;
            if (running != null) {
                running.removeAllListeners();
                running.cancel();
            }
        }

        /** The screen beneath goes back exactly where it was, whatever the gesture did. */
        private void putBackWhatIsBeneath() {
            View below = under;
            under = null;
            if (below != null) {
                below.setTranslationX(0f);
            }
        }

        /** Puts the window back exactly as Sync left it. */
        private void reset() {
            progress = 0f;
            putBackWhatIsBeneath();
            placePanes(1f, 0f, 0f, 1f);
            before.clear();
            View content = dressedContent;
            if (dressed && content != null) {
                content.setClipToOutline(clipped);
                content.setOutlineProvider(outlinedBy);
            }
            dressed = false;
            dressedContent = null;
            if (shaded) {
                window().setBackground(behindBefore);
                behindBefore = null;
                shaded = false;
            }
        }
    }
}
