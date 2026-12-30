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
import app.morphe.extension.syncforreddit.ui.Ids;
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
     * The screens that do something of their own on back rather than only close, named by the
     * patch from the bytecode: each overrides a key method that asks about the back key. With
     * predictive back on, Android never sends that key, so each of these is given a callback that
     * hands back to that method as a key would have, whatever it does there.
     */
    public static String handlesBack() {
        return "";
    }

    @Nullable
    private static Set<String> handling;

    private static boolean handlesBack(Activity activity) {
        Set<String> names = handling;
        if (names == null) {
            names = new HashSet<>(Arrays.asList(handlesBack().split(",")));
            handling = names;
        }
        for (Class<?> type = activity.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().endsWith(".BaseActivity")) return false;
            if (names.contains(type.getName())) return true;
        }
        return false;
    }

    /** Whether a screen is one of Sync's own, every one of which extends its base. */
    private static boolean isSyncs(Activity activity) {
        for (Class<?> type = activity.getClass(); type != null; type = type.getSuperclass()) {
            if (type.getName().equals("com.laurencedawson.reddit_sync.ui.activities.BaseActivity")) {
                return true;
            }
        }
        return false;
    }

    /** The main screen, the root of the app: back leaves it for the home screen. */
    static boolean isMain(Activity activity) {
        return Ids.className(activity).equals("MainActivity");
    }

    /**
     * What a back gesture does on this screen, settled each frame so that the callback is only
     * there when it is needed.
     *
     * <ul>
     * <li>{@link #INSIDE}: back does something within the screen (closes a panel, steps back
     *     through a page's history, asks a question), and the screen stays.</li>
     * <li>{@link #PEEK}: back closes the screen, and the screen beneath is drawn while it does,
     *     because the window is see-through.</li>
     * <li>{@link #NONE}: back closes the screen and nothing of ours is needed: Android draws its
     *     own peek of the screen beneath, or its way back to the home screen from the main one.
     *     This is what a screen gets with Sync's swipe to return turned off.</li>
     * </ul>
     */
    static final int NONE = 0;
    static final int INSIDE = 1;
    static final int PEEK = 2;

    static int modeOf(Activity activity) {
        try {
            if (closesInside(activity)) return INSIDE;
            if (isMain(activity)) return NONE;
            // See-through already, or able to be made so as the gesture starts: Android never
            // draws its own peek for Sync's screens, since androidx's base screen overrides
            // onBackPressed, so with Sync's swipe to return off this is the only peek there is.
            if (!OFF.equals(style(activity)) && (seeThrough(activity) || beneath(activity) != null)) {
                return PEEK;
            }
            // A screen with handling of its own that cannot be asked about ahead, such as a
            // post being written asking before it is thrown away, is handed the gesture.
            return handlesBack(activity) ? INSIDE : NONE;
        } catch (Throwable ex) {
            return handlesBack(activity) ? INSIDE : NONE;
        }
    }

    /**
     * Whether what is beneath is drawn: Sync's swipe to return has made the window see-through,
     * or the window is see-through by its theme, as the picture and video viewers are.
     */
    static boolean seeThrough(Activity activity) {
        if (SwipeBack.isSeeThrough(activity)) return true;
        android.content.res.TypedArray said = null;
        try {
            said = activity.getTheme().obtainStyledAttributes(
                    new int[] {android.R.attr.windowIsTranslucent});
            return said.getBoolean(0, false);
        } catch (Throwable ex) {
            return false;
        } finally {
            if (said != null) said.recycle();
        }
    }

    /**
     * Does exactly what the back key did on this screen before predictive back: hands a back key
     * to the screen's own handling, which closes it, or closes something within it, or asks.
     */
    static void handBack(Activity activity) {
        try {
            long now = android.os.SystemClock.uptimeMillis();
            android.view.KeyEvent up = new android.view.KeyEvent(now, now,
                    android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_BACK, 0);
            activity.onKeyUp(android.view.KeyEvent.KEYCODE_BACK, up);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "back: could not hand back to "
                    + Ids.className(activity) + ": " + ex);
            activity.finish();
        }
    }

    /** How a back gesture is drawn, chosen under Settings > General. Slide until changed. */
    private static final String STYLE_KEY = "sync_up_predictive_back_style";

    /** Nothing more than Android's arrow, as without the patch. */
    static final String OFF = "off";

    /** The screen shrinks and moves with the finger, with the feed beside it. */
    static final String SHRINK = "shrink";

    /** The screen slides away at full size, over the feed sliding into place beneath it. */
    static final String SLIDE = "slide";

    /** How a gesture is drawn on every screen but a post's. Slide until changed. */
    private static final String SCREENS_KEY = "sync_up_predictive_back_screens";

    /** Whether the picture viewer's picture shrinks with the gesture. On until changed. */
    private static final String VIEWER_KEY = "sync_up_predictive_back_viewer";

    /** How a gesture is drawn on this screen: a post's has a row of its own. */
    static String style(Activity activity) {
        boolean post = activity != null
                && Ids.className(activity).equals("CommentsActivity");
        String said = app.morphe.extension.syncforreddit.settings.SyncUpSettings.word(
                post ? STYLE_KEY : SCREENS_KEY, SLIDE);
        return OFF.equals(said) || SHRINK.equals(said) ? said : SLIDE;
    }

    /** Whether back inside the main screen, to the Posts tab or the home feed, is drawn. */
    private static final String INSIDE_KEY = "sync_up_predictive_back_inside";

    static boolean insideDrawn() {
        return !OFF.equals(app.morphe.extension.syncforreddit.settings.SyncUpSettings.word(
                INSIDE_KEY, "on"));
    }

    /** Whether the picture viewer is drawn shrinking. */
    static boolean viewerShrinks() {
        return !OFF.equals(app.morphe.extension.syncforreddit.settings.SyncUpSettings.word(
                VIEWER_KEY, SHRINK));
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
     * here, and {@link #handBack} hands the screen its back key as it was.
     */
    static boolean closesInside(Activity activity) {
        try {
            Object screen = activity;
            if (screen instanceof com.laurencedawson.reddit_sync.ui.activities.CasualActivity) {
                return ((com.laurencedawson.reddit_sync.ui.activities.CasualActivity) screen).a();
            }
            String name = Ids.className(activity);
            if (name.equals("MainActivity")) return MainScreen.keeps(activity);
            if (name.equals("OnboardingActivity")) return true;
            if (name.equals("WebViewActivity")) {
                android.webkit.WebView page = firstOf(activity.getWindow().getDecorView(),
                        android.webkit.WebView.class);
                return page != null && page.canGoBack();
            }
            return false;
        } catch (Throwable ex) {
            Throwable cause = ex instanceof java.lang.reflect.InvocationTargetException
                    && ex.getCause() != null ? ex.getCause() : ex;
            // The main screen's first frames, before Sync has built what its own check reads:
            // nothing to close inside it yet, which is the answer, and nothing worth saying.
            if (cause instanceof NullPointerException) return false;
            Logger.printInfo(() -> "back: could not ask about the screen: " + cause + " at "
                    + (cause.getStackTrace().length > 0 ? cause.getStackTrace()[0] : "?"));
            return false;
        }
    }

    /** The first view in a tree whose class is named this, since Sync's classes cannot be named. */
    @Nullable
    static View byClass(View view, String simpleName) {
        if (Ids.className(view).equals(simpleName)) return view;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                View found = byClass(group.getChildAt(at), simpleName);
                if (found != null) return found;
            }
        }
        return null;
    }

    @Nullable
    static <T> T firstOf(View view, Class<T> type) {
        if (type.isInstance(view)) return type.cast(view);
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                T found = firstOf(group.getChildAt(at), type);
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * The main screen's own back, asked ahead rather than done: Sync closes the side panel, goes
     * back to the Posts tab, goes back to the home feed where Posts home is on, opens the drawer
     * where Back opens the drawer is on, and asks to be pressed again where Exit confirmation is
     * on, and only otherwise leaves. Read from MainActivity.onKeyUp, in that order.
     */
    static final class MainScreen {
        private MainScreen() {}

        static boolean keeps(Activity activity) throws Exception {
            Class<?> type = activity.getClass();
            if ((Boolean) method(type, "a").invoke(activity)) return true;
            if ((Boolean) method(type, "b1").invoke(activity)) return true;
            com.laurencedawson.reddit_sync.singleton.SettingsSingleton.Settings settings =
                    com.laurencedawson.reddit_sync.singleton.SettingsSingleton.x();
            if (settings == null) return true;
            if (settings.postsHome && !String.valueOf(settings.defaultSub)
                    .equalsIgnoreCase(String.valueOf(t7.j.b(activity)))) {
                return true;
            }
            if ((field(type, "drawer").get(activity) != null
                    || field(type, "panel").get(activity) != null)
                    && settings.drawerBack && settings.useDrawer) {
                return true;
            }
            return settings.exitConfirmation && !field(type, "c0").getBoolean(activity);
        }

        /**
         * Whether back here puts other content in the same place: the Posts tab after another,
         * or the home feed after a subreddit opened in place. Closing the side panel, opening the
         * drawer, and asking to be pressed again change nothing there, so are not drawn.
         */
        static boolean swaps(Activity activity) {
            try {
                Class<?> type = activity.getClass();
                if ((Boolean) method(type, "a").invoke(activity)) return false;
                if ((Boolean) method(type, "b1").invoke(activity)) return true;
                com.laurencedawson.reddit_sync.singleton.SettingsSingleton.Settings settings =
                        com.laurencedawson.reddit_sync.singleton.SettingsSingleton.x();
                return settings != null && settings.postsHome
                        && !String.valueOf(settings.defaultSub)
                                .equalsIgnoreCase(String.valueOf(t7.j.b(activity)));
            } catch (Throwable ex) {
                return false;
            }
        }

        private static final java.util.Map<String, java.lang.reflect.Method> methods =
                new java.util.HashMap<>();

        private static java.lang.reflect.Method method(Class<?> type, String name)
                throws Exception {
            java.lang.reflect.Method found = methods.get(name);
            if (found == null) {
                found = type.getMethod(name);
                methods.put(name, found);
            }
            return found;
        }

        private static final java.util.Map<String, java.lang.reflect.Field> fields =
                new java.util.HashMap<>();

        private static java.lang.reflect.Field field(Class<?> type, String name) throws Exception {
            java.lang.reflect.Field found = fields.get(name);
            if (found == null) {
                found = type.getDeclaredField(name);
                found.setAccessible(true);
                fields.put(name, found);
            }
            return found;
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
            Logger.printDebug(() -> "back: " + Ids.className(activity)
                    + " closed with nothing more drawn");
            return;
        }
        activity.overridePendingTransition(enter, exit);
    }

    /** Called as the app starts, before any of its windows exist. */
    public static synchronized void watch(@Nullable Application app) {
        if (app == null || watching || !isPatchIncluded()
                || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        watching = true;
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {
                open.add(new java.lang.ref.WeakReference<>(activity));
                if (!isSyncs(activity)) return;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    Peek.attach(activity);
                } else {
                    Plain.attach(activity);
                }
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {}

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                Screens.refresh(activity);
            }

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

        /** Whether this gesture shrinks a viewer's picture rather than moving the window. */
        private boolean viewing;

        private static final float VIEWER_SHRINK = 0.12f;

        /** The picture and video viewers, which close by drawing the picture back into the feed. */
        private static boolean isViewer(Activity activity) {
            for (Class<?> type = activity.getClass(); type != null; type = type.getSuperclass()) {
                if (type.getSimpleName().equals("AbstractImageActivity")) return true;
            }
            return false;
        }

        private void scalePicture(float scale) {
            View content = activity.findViewById(android.R.id.content);
            if (content == null) return;
            content.setPivotX(content.getWidth() / 2f);
            content.setPivotY(content.getHeight() / 2f);
            content.setScaleX(scale);
            content.setScaleY(scale);
        }

        /** The viewer shrunk on and faded out from where the gesture left it. */
        private void fadePicture(Runnable then) {
            stopSettling();
            View content = activity.findViewById(android.R.id.content);
            View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
            if (content == null || decor == null) {
                then.run();
                return;
            }
            float scaleFrom = content.getScaleX();
            float alphaFrom = decor.getAlpha();
            ValueAnimator fade = ValueAnimator.ofFloat(0f, 1f);
            fade.setDuration(220);
            // Slow at both ends, as a menu's close is, so neither the first frame nor the last
            // carries most of the change.
            fade.setInterpolator(new android.view.animation.PathInterpolator(0.4f, 0f, 0.2f, 1f));
            fade.addUpdateListener(step -> {
                float done = (float) step.getAnimatedValue();
                scalePicture(scaleFrom * (1f - 0.1f * done));
                decor.setAlpha(alphaFrom * (1f - done));
            });
            fade.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (settling == animation) settling = null;
                    then.run();
                    // Where back left the viewer open after all, it is put back.
                    decor.post(() -> {
                        if (!activity.isFinishing()) {
                            carriedOff = null;
                            decor.setAlpha(alphaFrom);
                            scalePicture(1f);
                        }
                    });
                }
            });
            settling = fade;
            fade.start();
        }

        private void settlePicture(float from, float to, @Nullable Runnable then) {
            stopSettling();
            ValueAnimator settle = ValueAnimator.ofFloat(from, to);
            settle.setDuration(then == null ? 200 : 90);
            settle.setInterpolator(new DecelerateInterpolator());
            settle.addUpdateListener(step ->
                    scalePicture(1f - VIEWER_SHRINK * (float) step.getAnimatedValue()));
            settle.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    if (settling == animation) settling = null;
                    scalePicture(1f);
                    if (then != null) then.run();
                }
            });
            settling = settle;
            settle.start();
        }

        /** The main screen's content being drawn going back inside it, or nothing. */
        @Nullable private View swapping;

        /** Which way that content eases, away from the edge the gesture began at. */
        private float swapAway = 1f;

        private static final float SWAP_SHRINK_TO = 0.92f;

        private static final android.view.animation.PathInterpolator STANDARD =
                new android.view.animation.PathInterpolator(0.4f, 0f, 0.2f, 1f);

        /** The feed on show in the content, or nothing where the content is not a feed. */
        @Nullable
        private androidx.recyclerview.widget.RecyclerView shownFeed(View content) {
            androidx.recyclerview.widget.RecyclerView feed =
                    firstOf(content, androidx.recyclerview.widget.RecyclerView.class);
            return feed != null && feed.isShown() ? feed : null;
        }

        /** The id of the feed's first post, or nothing. */
        private static long firstPost(@Nullable androidx.recyclerview.widget.RecyclerView feed) {
            try {
                if (feed == null || feed.e0() == null || feed.e0().n() == 0) return Long.MIN_VALUE;
                return feed.e0().o(0);
            } catch (Throwable ex) {
                return Long.MIN_VALUE;
            }
        }

        /**
         * Grows the content in once what back put there has arrived: the feed's first post has
         * changed, or there was no feed on show to wait for, or a second and a half has passed.
         */
        private void whenArrived(View content, java.util.List<View> parts,
                @Nullable androidx.recyclerview.widget.RecyclerView feed, long firstWas, long since) {
            content.postOnAnimation(() -> {
                long now = firstPost(feed);
                boolean arrived = feed == null
                        || (now != Long.MIN_VALUE && now != firstWas)
                        || android.os.SystemClock.uptimeMillis() - since > 1500;
                if (!arrived) {
                    whenArrived(content, parts, feed, firstWas, since);
                    return;
                }
                for (View part : parts) {
                    pivotOnPage(part);
                    part.setTranslationX(0f);
                    part.setScaleX(SWAP_SHRINK_TO);
                    part.setScaleY(SWAP_SHRINK_TO);
                    part.animate().scaleX(1f).scaleY(1f).alpha(1f)
                            .setDuration(220).setInterpolator(STANDARD).start();
                }
            });
        }

        /** The views moved as one page, the header and the content. */
        private final java.util.List<View> page = new java.util.ArrayList<>();

        /** Scales a part of the page about the middle of what holds it, so the parts stay together. */
        private static void pivotOnPage(View part) {
            View holder = part.getParent() instanceof View ? (View) part.getParent() : part;
            part.setPivotX(holder.getWidth() / 2f - part.getLeft());
            part.setPivotY(holder.getHeight() / 2f - part.getTop());
        }

        /** The page as the gesture is at {@code at}: a little smaller, aside, and dimmer. */
        private void drawSwap(float at) {
            float scale = 1f - (1f - SWAP_SHRINK_TO) * at;
            for (View part : page) {
                pivotOnPage(part);
                part.setScaleX(scale);
                part.setScaleY(scale);
                part.setTranslationX(swapAway * 0.04f * part.getWidth() * at);
                part.setAlpha(1f - 0.35f * at);
            }
        }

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

        /** Whether the callback is registered, which it is only while the screen needs it. */
        private boolean registered;

        /** Whether a gesture is under way, during which the callback is never taken away. */
        private boolean during;

        /**
         * Whether this gesture made the window see-through itself, because Sync's swipe to return
         * is off and left it opaque; it is made opaque again if the gesture is let go of.
         */
        private boolean madeSeeThrough;

        static void attach(Activity activity) {
            Peek peek = new Peek(activity);
            Screens.watch(activity, peek::refresh);
        }

        /**
         * Registers the callback where the screen needs one of ours and takes it away where it
         * does not, so that Android draws its own peek, or its way home, there.
         */
        void refresh() {
            if (during || leaving) return;
            boolean wanted = modeOf(activity) != NONE;
            if (wanted == registered) return;
            try {
                if (wanted) {
                    activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                            OnBackInvokedDispatcher.PRIORITY_DEFAULT, this);
                } else {
                    activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(this);
                }
                registered = wanted;
            } catch (Throwable ex) {
                Logger.printInfo(() -> "back: could not change the callback of "
                        + Ids.className(activity) + ": " + ex);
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
            during = true;
            inside = modeOf(activity) == INSIDE;
            viewing = !inside && isViewer(activity) && viewerShrinks();
            if (!inside && !viewing && isViewer(activity)) {
                // The viewer's own close, with nothing drawn as the gesture goes.
                peeking = false;
                stopSettling();
                progress = 0f;
                return;
            }
            if (inside || viewing) {
                // Back closes the panel or the drawer, so the screen itself does not move; a
                // viewer's picture shrinks in place and Sync's own close takes it from there.
                peeking = false;
                stopSettling();
                progress = 0f;
                swapping = null;
                page.clear();
                if (inside && isMain(activity) && insideDrawn() && MainScreen.swaps(activity)) {
                    // The page is the header and the content together, moved as one about the
                    // middle of the screen, while the bars and the floating button stay still:
                    // moving the content alone left an inbox's title and toolbar standing.
                    View decor = activity.getWindow().getDecorView();
                    View content = byClass(decor, "PostsFragmentFrameLayout");
                    View header = byClass(decor, "PostsAppBarLayout");
                    if (content != null && content.getWidth() > 0) {
                        swapping = content;
                        page.add(content);
                        if (header != null && header.getParent() == content.getParent()) {
                            page.add(header);
                        }
                        for (View part : page) part.animate().cancel();
                        swapAway = event.getSwipeEdge() == BackEvent.EDGE_RIGHT ? -1f : 1f;
                    }
                }
                return;
            }
            stopSettling();
            drawing = style(activity);
            // Only where what is underneath is being drawn: an opaque window moved would show
            // black around it. One that is opaque because Sync's swipe to return is off is made
            // see-through now, the same switch Sync's own swipe flips, where a screen of ours is
            // beneath to show.
            if (!OFF.equals(drawing) && !seeThrough(activity) && beneath(activity) != null) {
                SwipeBack.showWhatIsBehind(activity);
                madeSeeThrough = SwipeBack.isSeeThrough(activity);
            }
            peeking = !OFF.equals(drawing) && seeThrough(activity);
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
            if (swapping != null && !ignoring) {
                drawSwap(event.getProgress());
            }
            if (viewing && !ignoring) {
                progress = event.getProgress();
                scalePicture(1f - VIEWER_SHRINK * progress);
                return;
            }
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
            if (swapping != null) {
                swapping = null;
                for (View part : page) {
                    part.animate().scaleX(1f).scaleY(1f).translationX(0f).alpha(1f)
                            .setDuration(220).setInterpolator(STANDARD).start();
                }
            }
            if (viewing && !ignoring) {
                during = false;
                viewing = false;
                float from = progress;
                settlePicture(from, 0f, null);
                return;
            }
            during = false;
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
            during = false;
            Motion.stretchReleased();
            if (inside) {
                View content = swapping;
                swapping = null;
                if (content == null) {
                    handBack(activity);
                    return;
                }
                // What was there fades from where the finger left it, back puts the content
                // before it in the same place, and that grows in once it is there: a feed is
                // fetched after back, and growing in at once showed the old posts again, then a
                // spinner, before the new ones.
                androidx.recyclerview.widget.RecyclerView feed = shownFeed(content);
                long firstWas = firstPost(feed);
                java.util.List<View> parts = new java.util.ArrayList<>(page);
                for (View part : parts) {
                    part.animate().alpha(0f).setDuration(90).setInterpolator(STANDARD).start();
                }
                content.postDelayed(() -> {
                    handBack(activity);
                    whenArrived(content, parts, feed, firstWas,
                            android.os.SystemClock.uptimeMillis());
                }, 90);
                return;
            }
            if (viewing) {
                viewing = false;
                if (activity.getIntent() != null
                        && activity.getIntent().getBooleanExtra("transition", false)) {
                    // Opened from a picture in the feed, which Sync's close draws it back into:
                    // handed over at once, with the shrink eased out while it runs. Growing back
                    // to full size first read as the picture swelling before it went.
                    float from = progress;
                    handBack(activity);
                    settlePicture(from, 0f, null);
                } else {
                    // Sync's close is a fade at full size, so the picture is carried on from
                    // where the gesture left it, smaller and fading, and closed with nothing
                    // more drawn.
                    fadePicture(() -> {
                        carriedOff = new java.lang.ref.WeakReference<>(activity);
                        handBack(activity);
                    });
                }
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
                // The screen's own back, as the key did: it closes the screen, or for a screen
                // with handling of its own, decides, and the screen is put back if it stayed.
                handBack(activity);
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
            if (madeSeeThrough && !activity.isFinishing()) {
                madeSeeThrough = false;
                SwipeBack.stopShowingIt(activity);
            }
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

    /** What every screen's callback has in common: being kept current as the screen changes. */
    static final class Screens {
        private Screens() {}

        private static final java.util.Map<Activity, Runnable> refreshers =
                new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

        /**
         * Keeps a screen's callback current: asked each frame, since what back does changes with
         * no lifecycle event (a panel opening, a page being followed, a tab changing), and as the
         * screen comes to the front.
         */
        static void watch(Activity activity, Runnable refresh) {
            refreshers.put(activity, refresh);
            refresh.run();
            try {
                View decor = activity.getWindow().getDecorView();
                decor.getViewTreeObserver().addOnPreDrawListener(() -> {
                    refresh.run();
                    return true;
                });
            } catch (Throwable ex) {
                Logger.printInfo(() -> "back: could not watch "
                        + Ids.className(activity) + ": " + ex);
            }
        }

        static void refresh(Activity activity) {
            Runnable refresh = refreshers.get(activity);
            if (refresh != null) refresh.run();
        }
    }

    /**
     * Android 13: there is no gesture to draw, but the back key is still never sent to a screen
     * that opts in, so a screen whose back does something of its own is handed it here.
     */
    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    private static final class Plain implements android.window.OnBackInvokedCallback {
        private final Activity activity;
        private boolean registered;

        private Plain(Activity activity) {
            this.activity = activity;
        }

        static void attach(Activity activity) {
            Plain plain = new Plain(activity);
            Screens.watch(activity, plain::refresh);
        }

        void refresh() {
            boolean wanted = closesInside(activity) || handlesBack(activity);
            if (wanted == registered) return;
            try {
                if (wanted) {
                    activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                            OnBackInvokedDispatcher.PRIORITY_DEFAULT, this);
                } else {
                    activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(this);
                }
                registered = wanted;
            } catch (Throwable ex) {
                Logger.printInfo(() -> "back: could not change the callback: " + ex);
            }
        }

        @Override
        public void onBackInvoked() {
            handBack(activity);
        }
    }
}
