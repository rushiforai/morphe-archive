package app.template.extension;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.Window;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/** The app's movement: toolbars sliding away and back, and pages opening. */
public final class Motion {
    private Motion() {}

    /** Material's "emphasized" curve: quick to start, long soft landing. */
    static final Interpolator EASE = new PathInterpolator(0.2f, 0f, 0f, 1f);
    private static final long PAGE_MS = 350;

    private static final WeakHashMap<View,
            WeakReference<ViewTreeObserver.OnPreDrawListener>> WATCHING = new WeakHashMap<>();

    /** Called from HomeActivity.onCreate. */
    public static void install(Activity activity) {
        Cards.remember(activity);
        taps(activity);
        fastest(activity);
        new Handler(Looper.getMainLooper()).post(() -> {
            View root = activity.getWindow().getDecorView();
            ViewTreeObserver observer = root.getViewTreeObserver();
            WeakReference<ViewTreeObserver.OnPreDrawListener> old = WATCHING.get(root);
            if (old != null && old.get() != null) observer.removeOnPreDrawListener(old.get());
            ViewTreeObserver.OnPreDrawListener watch = new ViewTreeObserver.OnPreDrawListener() {
                private boolean onHome, started, typing, fromHome, inSettings;
                private long flight;
                private long edited;
                private int typedAt;
                private int load;

                @Override
                public boolean onPreDraw() {
                    if (activity.isDestroyed()) return true;
                    View web = FirefoxMods.find(activity, root, "swipeRefresh");
                    View home = FirefoxMods.find(activity, root, "homepageView");
                    boolean homeNow = home != null && home.isShown();
                    boolean browsing = !homeNow && web != null && web.isShown();
                    long now = SystemClock.uptimeMillis();
                    boolean editing = ShareRow.editing(activity, root);
                    // Settings opened from the menu arrive without any movement of their own.
                    View settings = root.findViewById(android.R.id.list_container);
                    boolean settingsNow = settings != null && settings.isShown();
                    if (settingsNow && !inSettings) enter(settings);
                    inSettings = settingsNow;
                    // A tab swipe has already moved the page into place.
                    boolean swiped = now - TabSwipe.lastSeen < 700;
                    if (editing) edited = now;
                    // The homepage's search box was just tapped: carry it up to the top.
                    if (editing && !typing && fromHome && now - tappedAt < 1500) flight = now;
                    if (editing && !typing) typedAt = LoadingBar.load;
                    // Search was closed without going anywhere: hide the web view's blank frames.
                    if (!editing && typing && browsing && typedAt == LoadingBar.load) {
                        String tab = Tabs.selectedId();
                        if (tab != null) Snapshots.hold(activity,
                                Snapshots.get(activity, root, tab, 120000), 180, true);
                    }
                    typing = editing;
                    if (!editing) fromHome = homeNow;
                    if (flight != 0) {
                        View bar = FirefoxMods.find(activity, root, "composable_toolbar");
                        if (!editing || now - flight > 600) {
                            flight = 0;
                        } else if (bar != null && bar.getHeight() > 0) {
                            flight = 0;
                            SearchFlight.start(activity, (ViewGroup) root, bar, tappedY);
                        }
                    }
                    // The web view can't be animated itself, so the homepage dissolves off it.
                    // Never over the search page: the old homepage would sit on the address bar.
                    if (editing) Snapshots.release();
                    if (browsing && started && !swiped && onHome && !editing) {
                        Snapshots.hold(activity,
                                Snapshots.get(activity, root, "home", 8000), 260, false);
                    }
                    if (homeNow && started && !onHome && !swiped && !editing) appear(home);
                    if (browsing || homeNow) {
                        onHome = homeNow;
                        started = true;
                    }
                    load = LoadingBar.load;
                    return true;
                }
            };
            observer.addOnPreDrawListener(watch);
            // A new tab opened while already on the homepage changes no views.
            replay = () -> {
                View home = FirefoxMods.find(activity, root, "homepageView");
                if (home != null && home.isShown() && home.getAlpha() == 1) appear(home);
            };
            WATCHING.put(root, new WeakReference<>(watch));
        });
    }

    private static Runnable replay;

    static void newTab() {
        if (replay != null) new Handler(Looper.getMainLooper()).postDelayed(replay, 40);
    }

    /** A new tab grows gently into place. */
    private static void appear(View view) {
        float dp = view.getResources().getDisplayMetrics().density;
        view.animate().cancel();
        view.setAlpha(0);
        view.setScaleX(0.94f);
        view.setScaleY(0.94f);
        view.setTranslationY(20 * dp);
        view.animate().alpha(1).scaleX(1).scaleY(1).translationY(0).setDuration(PAGE_MS)
                .setInterpolator(EASE).withLayer().start();
    }

    /** Asks for the screen's highest refresh rate, so motion runs at 90 or 120 where it can. */
    @SuppressWarnings("deprecation")
    private static void fastest(Activity activity) {
        float best = 0;
        for (android.view.Display.Mode mode
                : activity.getWindowManager().getDefaultDisplay().getSupportedModes()) {
            best = Math.max(best, mode.getRefreshRate());
        }
        android.view.WindowManager.LayoutParams window = activity.getWindow().getAttributes();
        window.preferredRefreshRate = best;
        activity.getWindow().setAttributes(window);
    }

    private static float tappedY;
    private static long tappedAt;
    private static final WeakHashMap<Window, Boolean> TAPS = new WeakHashMap<>();

    /** Remembers where the screen was last tapped, without changing what the tap does. */
    private static void taps(Activity activity) {
        Window window = activity.getWindow();
        Window.Callback real = window.getCallback();
        if (real == null || TAPS.put(window, true) != null) return;
        window.setCallback((Window.Callback) Proxy.newProxyInstance(
                Motion.class.getClassLoader(), new Class<?>[] {Window.Callback.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("dispatchTouchEvent")) {
                        MotionEvent event = (MotionEvent) args[0];
                        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
                            tappedY = event.getRawY();
                            tappedAt = SystemClock.uptimeMillis();
                        }
                    }
                    try {
                        return method.invoke(real, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }));
    }

    private static Object toolbarState;
    private static Field[] modes;
    private static Class<?> modesOf;

    /** Called for every new state of Firefox's address bar. */
    public static void toolbar(Object state) {
        toolbarState = state;
        // At once, not a few frames later.
        if (Boolean.TRUE.equals(searching())) Weather.hideNow();
    }

    /** Whether the address bar is in edit mode, or null if that is unknown. */
    static Boolean searching() {
        if (toolbarState == null) return null;
        try {
            if (modes == null || modesOf != toolbarState.getClass()) {
                // Looked up once; this is asked several times in every frame.
                List<Field> enums = new ArrayList<>();
                for (Field field : toolbarState.getClass().getDeclaredFields()) {
                    if (!field.getType().isEnum()) continue;
                    field.setAccessible(true);
                    enums.add(field);
                }
                modes = enums.toArray(new Field[0]);
                modesOf = toolbarState.getClass();
            }
            for (Field field : modes) {
                Object mode = field.get(toolbarState);
                if (mode == null) continue;
                String name = ((Enum<?>) mode).name();
                if (name.equals("EDIT")) return true;
                if (name.equals("DISPLAY")) return false;
            }
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not read the address bar's state", e);
        }
        return null;
    }

    private static final class Slide {
        ValueAnimator running;
        float pull, target;
    }

    private static final WeakHashMap<View, Slide> SLIDES = new WeakHashMap<>();
    private static final Interpolator GLIDE = new PathInterpolator(0.4f, 0f, 0.2f, 1f);

    public static void scrollTop(View bar, float delta, ValueAnimator theirs) {
        scroll(bar, delta, -bar.getHeight(), theirs);
    }

    public static void scrollBottom(View bar, float delta, ValueAnimator theirs) {
        scroll(bar, delta, bar.getHeight(), theirs);
    }

    public static void settleTop(View bar, ValueAnimator theirs) {
        settle(bar, -bar.getHeight(), theirs);
    }

    public static void settleBottom(View bar, ValueAnimator theirs) {
        settle(bar, bar.getHeight(), theirs);
    }

    /**
     * Firefox moves a bar pixel for pixel with the finger, so a flick makes it vanish. Here a
     * scroll only picks the direction, and the bar glides the whole way at its own pace.
     */
    private static void scroll(View bar, float delta, float hidden, ValueAnimator theirs) {
        if (hidden == 0 || delta == 0) return;
        Slide slide = slide(bar);
        slide.pull = slide.pull * delta > 0 ? slide.pull + delta : delta;
        if (Math.abs(slide.pull) < 10 * bar.getResources().getDisplayMetrics().density) return;
        glide(bar, slide, delta > 0 ? hidden : 0, theirs);
    }

    /** The finger lifted: finish anything left half way. */
    private static void settle(View bar, float hidden, ValueAnimator theirs) {
        Slide slide = slide(bar);
        slide.pull = 0;
        if (slide.running != null && slide.running.isRunning()) return;
        float now = bar.getTranslationY();
        glide(bar, slide, Math.abs(now) >= Math.abs(hidden) / 2 ? hidden : 0, theirs);
    }

    private static Slide slide(View bar) {
        Slide slide = SLIDES.get(bar);
        if (slide == null) SLIDES.put(bar, slide = new Slide());
        return slide;
    }

    private static void glide(View bar, Slide slide, float target, ValueAnimator theirs) {
        boolean running = slide.running != null && slide.running.isRunning();
        if (running ? slide.target == target : bar.getTranslationY() == target) return;
        if (running) slide.running.cancel();
        theirs.cancel();
        slide.target = target;
        ValueAnimator animator = ValueAnimator.ofFloat(bar.getTranslationY(), target);
        animator.setDuration(450);
        animator.setInterpolator(GLIDE);
        animator.addUpdateListener(a -> {
            // Firefox showing or hiding the bar itself comes first.
            if (theirs.isStarted()) a.cancel();
            else bar.setTranslationY((float) a.getAnimatedValue());
        });
        slide.running = animator;
        animator.start();
    }

    /** A settings page sliding and fading in. */
    static void enter(View view) {
        float dp = view.getResources().getDisplayMetrics().density;
        view.setAlpha(0);
        view.setTranslationX(48 * dp);
        view.animate().alpha(1).translationX(0).setDuration(PAGE_MS)
                .setInterpolator(EASE).start();
    }

    /** Firefox's own animator for hiding and showing both bars: 150 ms is abrupt. */
    public static void bars(ValueAnimator animator) {
        animator.setInterpolator(GLIDE);
        animator.setDuration(450);
    }
}
