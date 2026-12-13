/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Integrates RIF's Refresh and one-tap Anonymous (Incognito) controls directly into
 * Reddit's native Jetpack Compose bottom navigation bar (zero overlay Views).
 */
public final class RifBottomToolbarHelper {
    private static final String MAIN_ACTIVITY_CLASS = "com.reddit.launch.main.MainActivity";
    // Built-in Reddit 2026.49.0 string resources:
    private static final int STR_ACTION_REFRESH = 0x7f1301d3;
    private static final int STR_INCOGNITO_OFF = 0x7f1312af; // "Incognito"
    private static final int STR_INCOGNITO_ON = 0x7f131146;  // "Turn Off Incognito"
    private static final int STR_INCOGNITO_DESC = 0x7f13113e;

    private static volatile boolean registered = false;
    private static volatile WeakReference<Activity> mainActivityRef = new WeakReference<>(null);
    private static volatile Object nativeRefreshTab = null;
    private static volatile Object nativeAnonTab = null;

    private RifBottomToolbarHelper() {}

    public static void init(Context context) {
        if (context == null || registered) return;
        Context app = context.getApplicationContext();
        if (!(app instanceof Application)) return;
        registered = true;

        ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                if (activity != null && MAIN_ACTIVITY_CLASS.equals(activity.getClass().getName())) {
                    mainActivityRef = new WeakReference<>(activity);
                }
            }

            @Override public void onActivityCreated(Activity a, Bundle b) {}
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {}
        });
    }

    /**
     * Called at exit of v7a0.<init> to construct native Lhl6 Compose bottom nav tabs for
     * Refresh (repurposing BottomNavTab.Answers) and Anon (repurposing BottomNavTab.Games,
     * reusing Reddit's own built-in Incognito Compose icon lambda from v7a0.m.d).
     */
    public static void onTabFactoryCreated(Object tabFactory) {
        if (tabFactory == null) return;
        try {
            ClassLoader cl = tabFactory.getClass().getClassLoader();
            Class<?> tabEnum = Class.forName("com.reddit.launch.bottomnav.BottomNavTab", false, cl);
            // The tab model class is obfuscated differently per Reddit build (hl6, jl6, ...), so take it from the
            // factory's own tab template field instead of naming it.
            Class<?> hl6Class = tabFactory.getClass().getField("g").getType();
            Class<?> composableLambdaClass = Class.forName("androidx.compose.runtime.internal.a", false, cl);

            Constructor<?> ctor = hl6Class.getDeclaredConstructor(
                tabEnum, int.class, int.class, composableLambdaClass
            );
            ctor.setAccessible(true);

            Field dField = hl6Class.getField("d");
            Object answersTemplate = tabFactory.getClass().getField("g").get(tabFactory);
            Object incognitoTemplate = tabFactory.getClass().getField("m").get(tabFactory);

            Object answersEnum = tabEnum.getField("Answers").get(null);
            Object gamesEnum = tabEnum.getField("Games").get(null);

            if (answersTemplate != null) {
                Object refreshIconLambda = dField.get(answersTemplate);
                nativeRefreshTab = ctor.newInstance(
                    answersEnum, STR_ACTION_REFRESH, STR_ACTION_REFRESH, refreshIconLambda
                );
            }
            if (incognitoTemplate != null) {
                Object sessionMode = tabFactory.getClass().getField("d").get(tabFactory);
                boolean isIncognito = sessionMode != null && "INCOGNITO".equals(sessionMode.toString());
                IncognitoQuickToggleHelper.setIncognitoActive(isIncognito);
                Object anonIconLambda = dField.get(incognitoTemplate);
                int anonLabel = isIncognito ? STR_INCOGNITO_ON : STR_INCOGNITO_OFF;
                nativeAnonTab = ctor.newInstance(
                    gamesEnum, anonLabel, STR_INCOGNITO_DESC, anonIconLambda
                );
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("RifBottomToolbarHelper", t);
        }
    }

    /**
     * Mutates the native ArrayList<Lhl6> built by v7a0.a(Z)Lpiq; so Reddit's own Compose
     * bottom navigation bar renders: [ Home, Refresh, Anon, Inbox/Profile ] cleanly in one row.
     */
    @SuppressWarnings("unchecked")
    public static void customizeBottomNavTabs(List<Object> tabs) {
        if (tabs == null || !RedditPatchSettings.isRifBottomToolbarEnabled()) return;
        try {
            Object homeTab = null;
            Object inboxTab = null;
            Object profileTab = null;

            for (Object item : tabs) {
                if (item == null) continue;
                Object tabEnum = item.getClass().getField("a").get(item);
                if (tabEnum == null) continue;
                String name = tabEnum.toString();
                if ("Home".equals(name)) {
                    homeTab = item;
                } else if ("UnifiedInbox".equals(name) || "Inbox".equals(name)) {
                    if (inboxTab == null) inboxTab = item;
                } else if ("Profile".equals(name)) {
                    if (profileTab == null) profileTab = item;
                }
            }

            List<Object> rifTabs = new ArrayList<>();
            if (homeTab != null) rifTabs.add(homeTab);
            if (nativeRefreshTab != null) rifTabs.add(nativeRefreshTab);
            if (nativeAnonTab != null) rifTabs.add(nativeAnonTab);
            if (inboxTab != null) {
                rifTabs.add(inboxTab);
            }
            if (profileTab != null) {
                rifTabs.add(profileTab);
            }

            if (!rifTabs.isEmpty()) {
                tabs.clear();
                tabs.addAll(rifTabs);
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("RifBottomToolbarHelper", t);
        }
    }

    /**
     * Intercepts native Compose bottom nav clicks in com.reddit.launch.bottomnav.b.invoke().
     *
     * @param hl6Tab the clicked Lhl6 tab item (this.b)
     * @return true if handled (Refresh or Anon), false to proceed with normal Reddit navigation.
     */
    public static boolean handleNativeTabClick(Object hl6Tab) {
        if (hl6Tab == null) return false;
        try {
            Object tabEnum = hl6Tab.getClass().getField("a").get(hl6Tab);
            if (tabEnum == null) return false;
            String name = tabEnum.toString();
            if ("Answers".equals(name)) {
                Activity activity = mainActivityRef.get();
                if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                    triggerPullToRefresh(activity);
                }
                return true;
            }
            if ("Games".equals(name)) {
                boolean switched = IncognitoQuickToggleHelper.triggerQuickToggle();
                if (!switched) {
                    Activity activity = mainActivityRef.get();
                    if (activity != null) {
                        Toast.makeText(
                            activity,
                            "Sign in once first so Incognito knows which account to return to",
                            Toast.LENGTH_SHORT
                        ).show();
                    }
                }
                return true;
            }
        } catch (Throwable t) {
            CrashLogHelper.logException("RifBottomToolbarHelper", t);
        }
        return false;
    }

    /**
     * Dispatches a smooth synthetic pull-to-refresh gesture on MainActivity's decorView
     * so both Compose and legacy feeds refresh in-place without losing the current tab.
     */
    private static void triggerPullToRefresh(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            if (decor == null) return;
            final float x = decor.getWidth() * 0.5f;
            final float startY = decor.getHeight() * 0.30f;
            final float endY = decor.getHeight() * 0.72f;
            final long downTime = SystemClock.uptimeMillis();

            MotionEvent down = MotionEvent.obtain(downTime, downTime, MotionEvent.ACTION_DOWN, x, startY, 0);
            decor.dispatchTouchEvent(down);
            down.recycle();

            Handler handler = new Handler(Looper.getMainLooper());
            final int steps = 8;
            for (int i = 1; i <= steps; i++) {
                final int step = i;
                handler.postDelayed(() -> {
                    long t = SystemClock.uptimeMillis();
                    float y = startY + (endY - startY) * (step / (float) steps);
                    MotionEvent move = MotionEvent.obtain(downTime, t, MotionEvent.ACTION_MOVE, x, y, 0);
                    decor.dispatchTouchEvent(move);
                    move.recycle();
                }, step * 20L);
            }
            handler.postDelayed(() -> {
                long t = SystemClock.uptimeMillis();
                MotionEvent up = MotionEvent.obtain(downTime, t, MotionEvent.ACTION_UP, x, endY, 0);
                decor.dispatchTouchEvent(up);
                up.recycle();
            }, (steps + 1) * 20L);
        } catch (Throwable t) {
            CrashLogHelper.logException("RifBottomToolbarHelper", t);
        }
    }
}
