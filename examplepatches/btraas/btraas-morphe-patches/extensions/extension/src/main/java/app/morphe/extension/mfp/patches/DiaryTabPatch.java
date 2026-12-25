package app.morphe.extension.mfp.patches;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;

/**
 * Shows the full diary screen as a tab: opened without animation, with a bottom tab bar
 * and without the back arrow. Only applies when the diary is opened from the Diary tab,
 * other ways of opening the diary are unchanged.
 */
@SuppressWarnings({"unused", "rawtypes"})
public final class DiaryTabPatch {
    static final String EXTRA_DIARY_TAB = "morphe_diary_tab";

    static final String TAB_DIARY = "coach";

    /** Tab bar items, set when the app builds its tab bar. */
    private static volatile List tabs;
    /** The app's tab bar listener, set when a tab is tapped. */
    private static volatile WeakReference<Object> tabListener = new WeakReference<>(null);

    /** Main screen, and the last tab selected on it that is not the Diary tab. */
    private static volatile WeakReference<Activity> mainActivity = new WeakReference<>(null);
    private static volatile Object lastMainTab;
    /** Where the main screen's tab bar is on screen, so the diary's tab bar is placed the same. */
    private static volatile int mainBarTopOnScreen = -1;

    /** If the diary currently in the foreground was opened from the Diary tab. */
    private static volatile boolean diaryInTabMode;

    static void setTabs(List tabList) {
        // The tab bar is first built before meal planning availability is known (no Plan tab),
        // and later updated without rebuilding the list. Keep the most complete list.
        // Hiding tabs in Morphe settings requires a restart, so the list never shrinks in a session.
        List current = tabs;
        if (current == null || tabList.size() >= current.size()) {
            tabs = new ArrayList(tabList);
        }
    }

    static void setTabListener(Object listener) {
        tabListener = new WeakReference<>(listener);
    }

    /**
     * Called when a main screen tab is tapped, before the main screen handles it.
     */
    static void onMainTabTapped(Activity activity, Object tab) {
        mainActivity = new WeakReference<>(activity);
        if (!TAB_DIARY.equals(TabBarPatch.tabName(tab))) lastMainTab = tab;
    }

    static void openDiaryAsTab(Activity activity, String diaryActivity) {
        // The tab bar highlights a tapped tab by itself. The main screen keeps showing
        // the previous tab under the diary, so highlight that tab again.
        View mainBar = TabBarView.find(activity.getWindow().getDecorView());
        if (mainBar != null && mainBar.getHeight() > 0) {
            int[] location = new int[2];
            mainBar.getLocationOnScreen(location);
            mainBarTopOnScreen = location[1];
        }
        Object previous = lastMainTab;
        List tabList = tabs;
        if (previous == null && tabList != null && !tabList.isEmpty()) {
            previous = tabList.get(0); // The main screen starts on the first tab (Today).
        }
        final Object restore = previous;
        if (mainBar != null && restore != null) {
            mainBar.post(() -> setSelectedTab(mainBar, restore));
        }

        Intent intent = new Intent();
        intent.setClassName(activity, diaryActivity);
        intent.putExtra(EXTRA_DIARY_TAB, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        activity.startActivity(intent);
        activity.overridePendingTransition(0, 0);
    }

    /**
     * Injection point. Called with the test tag of icon buttons, at the start of the composable.
     *
     * @return If the button should not be drawn.
     */
    public static boolean hideIconButton(String testTag) {
        return diaryInTabMode && "DiaryV2Back".equals(testTag);
    }

    /**
     * Injection point. Called at the end of the diary screen's onCreate.
     */
    public static void onDiaryCreated(Activity activity) {
        boolean tabMode = activity.getIntent().getBooleanExtra(EXTRA_DIARY_TAB, false);
        diaryInTabMode = tabMode;
        if (!tabMode) return;
        DiaryIdleFix.attach(activity);

        // Track tab mode when returning to this diary from another screen.
        activity.registerActivityLifecycleCallbacks(new SimpleLifecycle() {
            @Override
            public void onActivityResumed(Activity a) {
                diaryInTabMode = true;
            }

            @Override
            public void onActivityPaused(Activity a) {
                diaryInTabMode = false;
            }
        });

        try {
            addTabBar(activity);
        } catch (Exception ex) {
            Logger.printException(() -> "addTabBar failure", ex);
        }
    }

    /**
     * Adds the app's own tab bar view to the diary, so it looks and behaves the same as on
     * the main screen. The view builds its tab list with the main screen view model, created
     * for the diary screen, so Morphe tab customizations apply to it too.
     */
    private static void addTabBar(Activity activity) throws Exception {
        List tabList = tabs;
        Object diaryTab = null;
        if (tabList != null) {
            for (Object tab : tabList) {
                if (TAB_DIARY.equals(TabBarPatch.tabName(tab))) diaryTab = tab;
            }
        }
        if (diaryTab == null) return;

        FrameLayout content = activity.findViewById(android.R.id.content);
        if (content == null || content.getChildCount() == 0) return;
        View screen = content.getChildAt(0);

        Class<?> barClass = Class.forName(TabBarView.CLASS_NAME, true, activity.getClassLoader());
        Class<?> listenerClass = Class.forName(TabBarView.CLASS_NAME + "$a", true, activity.getClassLoader());
        View bar = (View) barClass.getConstructor(android.content.Context.class).newInstance(activity);

        for (Method method : barClass.getMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (params.length != 1) continue;
            if ((method.getName().equals("setSelectedItem") || method.getName().equals("setDefaultMainTab"))
                    && params[0].isInstance(diaryTab)) {
                method.invoke(bar, diaryTab);
            }
        }

        final Object selectedTab = diaryTab;
        Object listener = java.lang.reflect.Proxy.newProxyInstance(
                listenerClass.getClassLoader(), new Class<?>[]{listenerClass},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return method.getName().equals("equals") ? proxy == args[0]
                                : method.getName().equals("hashCode") ? System.identityHashCode(proxy)
                                : "DiaryTabBarListener";
                    }
                    // Tapping the Diary tab again does nothing.
                    if (args != null && args.length == 1 && args[0] == selectedTab) return null;
                    forwardToMainScreen(activity, method, args);
                    return null;
                });
        barClass.getMethod("setListener", listenerClass).invoke(bar, listener);

        FrameLayout.LayoutParams barParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        // Fills the space between the bar and the bottom of the screen (behind the system
        // navigation bar) with the bar's color, as on the main screen.
        View filler = new View(activity);
        content.addView(filler, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.BOTTOM));
        content.addView(bar, barParams);

        // Place the bar exactly where the main screen's tab bar is. How that bar handles the
        // navigation bar differs by Android version and navigation mode, so copy its position
        // instead of computing insets. Keep the diary content above the bar.
        Runnable align = () -> {
            int targetTop = mainBarTopOnScreen;
            if (targetTop < 0 || bar.getHeight() == 0) return;
            int[] location = new int[2];
            bar.getLocationOnScreen(location);
            int untranslatedTop = location[1] - Math.round(bar.getTranslationY());
            float translation = targetTop - untranslatedTop;
            if (bar.getTranslationY() != translation) bar.setTranslationY(translation);

            int[] screenLocation = new int[2];
            screen.getLocationOnScreen(screenLocation);
            int screenBottom = screenLocation[1] + screen.getHeight();
            ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) screen.getLayoutParams();
            int overlap = screenBottom + params.bottomMargin - targetTop;
            int margin = Math.max(0, overlap);
            if (params.bottomMargin != margin) {
                params.bottomMargin = margin;
                screen.setLayoutParams(params);
            }

            // Filler from the bar's bottom edge to the bottom of the content area.
            int[] contentLocation = new int[2];
            content.getLocationOnScreen(contentLocation);
            int contentBottom = contentLocation[1] + content.getHeight();
            int fillerHeight = Math.max(0, contentBottom - (targetTop + bar.getHeight()));
            ViewGroup.LayoutParams fillerParams = filler.getLayoutParams();
            if (fillerParams.height != fillerHeight) {
                fillerParams.height = fillerHeight;
                filler.setLayoutParams(fillerParams);
            }
            if (filler.getTag() == null && bar.getWidth() > 0) {
                Integer color = sampleBottomColor(bar);
                if (color != null) {
                    filler.setBackgroundColor(color);
                    filler.setTag(color);
                    // Android 14 and older draw the navigation bar from the window color,
                    // instead of drawing the app behind it.
                    activity.getWindow().setNavigationBarColor(color);
                }
            }
        };
        bar.getViewTreeObserver().addOnGlobalLayoutListener(align::run);
    }

    /**
     * @return The color the view draws near its bottom left corner (its background),
     * or null if it has not drawn anything yet.
     */
    private static Integer sampleBottomColor(View view) {
        try {
            android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(
                    view.getWidth(), view.getHeight(), android.graphics.Bitmap.Config.ARGB_8888);
            view.draw(new android.graphics.Canvas(bitmap));
            int color = bitmap.getPixel(2, view.getHeight() - 2);
            bitmap.recycle();
            return android.graphics.Color.alpha(color) == 0 ? null : color;
        } catch (Exception ex) {
            Logger.printException(() -> "sampleBottomColor failure", ex);
            return null;
        }
    }

    /**
     * Closes the diary and passes a tab bar event (tab tap, add button, ...) to the main
     * screen's tab bar listener, so the main screen selects the tab or shows the add menu.
     */
    private static void forwardToMainScreen(Activity diary, Method method, Object[] args) {
        Object listener = tabListener.get();
        diary.finish();
        diary.overridePendingTransition(0, 0);
        if (listener == null) return;
        // Highlight the tab on the main screen's tab bar, as a tap there would.
        if (args != null && args.length == 1 && !(args[0] instanceof Boolean)) {
            lastMainTab = args[0];
            Activity main = mainActivity.get();
            View mainBar = main == null ? null : TabBarView.find(main.getWindow().getDecorView());
            if (mainBar != null) setSelectedTab(mainBar, args[0]);
        }
        Activity main = mainActivity.get();
        // The listener belongs to the main screen. If Android destroyed that screen while the
        // diary was open, the main screen is created again with its own listener and
        // shows its first tab.
        if (main == null || main.isDestroyed()) return;
        try {
            invokeListener(listener, method, args);
        } catch (Exception ex) {
            // The main screen is stopped while the diary covers it, and can refuse to change
            // tabs until it is resumed. Try again then.
            Logger.printDebug(() -> "Forwarding the tab tap after the main screen resumes: " + rootCause(ex));
            main.registerActivityLifecycleCallbacks(new SimpleLifecycle() {
                @Override
                public void onActivityPostResumed(Activity a) {
                    a.unregisterActivityLifecycleCallbacks(this);
                    try {
                        invokeListener(listener, method, args);
                    } catch (Exception retryEx) {
                        Logger.printException(() -> "forwardToMainScreen failure", rootCauseOf(retryEx));
                    }
                }
            });
        }
    }

    private static void invokeListener(Object listener, Method method, Object[] args) throws Exception {
        Method target = listener.getClass().getMethod(method.getName(), method.getParameterTypes());
        target.setAccessible(true);
        target.invoke(listener, args);
    }

    /** The exception thrown by the app, instead of the reflection exception around it. */
    private static Throwable rootCauseOf(Throwable ex) {
        return ex instanceof java.lang.reflect.InvocationTargetException && ex.getCause() != null
                ? ex.getCause() : ex;
    }

    private static String rootCause(Throwable ex) {
        return String.valueOf(rootCauseOf(ex));
    }

    private static void setSelectedTab(View bar, Object tab) {
        try {
            for (Method method : bar.getClass().getMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (method.getName().equals("setSelectedItem") && params.length == 1 && params[0].isInstance(tab)) {
                    method.invoke(bar, tab);
                    return;
                }
            }
        } catch (Exception ex) {
            Logger.printException(() -> "setSelectedTab failure", ex);
        }
    }

    abstract static class SimpleLifecycle implements android.app.Application.ActivityLifecycleCallbacks {
        @Override public void onActivityCreated(Activity a, android.os.Bundle b) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityResumed(Activity a) {}
        @Override public void onActivityPaused(Activity a) {}
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, android.os.Bundle b) {}
        @Override public void onActivityDestroyed(Activity a) {}
    }
}
