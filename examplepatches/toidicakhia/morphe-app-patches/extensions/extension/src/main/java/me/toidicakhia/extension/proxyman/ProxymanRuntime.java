/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.proxyman;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectConstructor;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import me.toidicakhia.extension.shared.reflect.ReflectProxy;

/**
 * Runtime hooks for the Proxyman patches. Every feature is controlled by the
 * corresponding Proxyman Extra switch (default on), so a patch applied alone
 * behaves like its standalone implementation.
 */
public final class ProxymanRuntime {

    private static final String EXTRA_ROW_TITLE = "Proxyman Extra";
    private static final WeakReference<Activity> NO_ACTIVITY = new WeakReference<>(null);

    private static volatile WeakReference<Activity> activityRef = NO_ACTIVITY;
    private static volatile Object navController;
    private static volatile Object tabIndexState;

    private static final String ROUTE_PACKAGE =
            "com.proxyman.proxymanandroid.ui.navigation.";
    /** NavDestination ids are route hash codes and can be negative. */
    private static final int START_ID_UNRESOLVED = Integer.MIN_VALUE;

    private ProxymanRuntime() {}

    public static void install(Activity activity) {
        if (activity == null) {
            return;
        }
        ProxymanExtraPreferences.init(activity);
        activityRef = new WeakReference<>(activity);
    }

    private static boolean flag(me.toidicakhia.extension.shared.settings.BoolSetting setting) {
        return setting.get();
    }

    public static boolean shouldDisableTelemetry() {
        return flag(ProxymanExtraSettings.DISABLE_TELEMETRY);
    }

    public static Object maybeInitializeFirebase(Context context) {
        ProxymanExtraPreferences.init(context);
        if (shouldDisableTelemetry()) {
            return null;
        }
        try {
            Class<?> firebaseApp = Reflect.loadClass("com.google.firebase.FirebaseApp");
            ReflectMethod initialize = Reflect.findMethod(firebaseApp, "initializeApp", Context.class);
            return initialize != null ? initialize.invokeStatic(context) : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void maybeInitSentry(Object initializer, Application application, Object config) {
        if (initializer == null || application == null || config == null) {
            return;
        }
        ProxymanExtraPreferences.init(application);
        if (shouldDisableTelemetry()) {
            return;
        }
        try {
            ReflectMethod init =
                    Reflect.findMethod(initializer.getClass(), "J", Application.class, config.getClass());
            if (init != null) {
                init.invoke(initializer, application, config);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void registerNavController(Object controller) {
        if (controller != null) {
            navController = controller;
        }
    }

    public static void registerTabIndexState(Object state) {
        if (state != null) {
            tabIndexState = state;
        }
    }

    /**
     * Mirrors the stock bottom-bar click handler: update the selected tab index
     * state (Compose MutableIntState) before navigating so the app's own tab
     * bookkeeping and pill indicator stay in sync.
     */
    private static void updateSelectedTab(int index) {
        Object state = tabIndexState;
        if (state == null) {
            return;
        }
        try {
            ReflectMethod setter = Reflect.findMethod(state.getClass(), "h", int.class);
            if (setter != null) {
                setter.invoke(state, index);
            }
        } catch (Throwable error) {
            Log.w("ProxymanExtra", "updateSelectedTab failed", error);
        }
    }

    /**
     * Selects a bottom navigation tab from the Proxyman Extra screen: updates
     * the app's own selected-tab state and navigates the main NavHost
     * controller to the tab route with the same NavOptions as a stock bottom
     * bar click.
     */
    public static void navigateToTab(String tabName) {
        if (tabName == null) {
            return;
        }
        String routeSimpleName;
        int tabIndex;
        switch (tabName) {
            case "Home":
                routeSimpleName = "HomeRoute";
                tabIndex = 0;
                break;
            case "Pin":
                routeSimpleName = "PinRoute";
                tabIndex = 1;
                break;
            case "Compose":
                routeSimpleName = "ComposeRoute";
                tabIndex = 2;
                break;
            case "Diff":
                routeSimpleName = "DiffRoute";
                tabIndex = 3;
                break;
            case "More":
                routeSimpleName = "SettingsRoute";
                tabIndex = 4;
                break;
            default:
                return;
        }
        final Object controller = navController;
        if (controller == null) {
            return;
        }
        try {
            updateSelectedTab(tabIndex);
            ClassLoader loader = controller.getClass().getClassLoader();
            Class<?> routeClass = Reflect.loadClass(ROUTE_PACKAGE + routeSimpleName, loader, true);
            Object route = Reflect.readStaticField(routeClass, "INSTANCE");
            Class<?> function1 = Reflect.loadClass("ed.l", loader, true);
            Class<?> yClass = Reflect.loadClass("qc.y", loader, true);
            Object y = Reflect.readStaticField(yClass, "a");
            final int startDestinationId = resolveStartDestinationId(controller, loader);
            Object callback = ReflectProxy.newProxy(
                    loader,
                    function1,
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "equals":
                                return args[0] == proxy;
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "toString":
                                return "ProxymanExtraNavigationCallback";
                            case "invoke":
                                if (args != null && args.length > 0 && args[0] != null) {
                                    configureTabNavOptions(args[0], startDestinationId);
                                }
                                return y;
                            default:
                                return y;
                        }
                    });
            ReflectMethod navigate =
                    Reflect.method(controller.getClass(), "j", Object.class, function1);
            navigate.invoke(controller, route, callback);
        } catch (Throwable error) {
            Log.w("ProxymanExtra", "navigateToTab failed", error);
        }
    }

    private static int resolveStartDestinationId(Object controller, ClassLoader loader) {
        try {
            ReflectMethod graphGetter = Reflect.findMethod(controller.getClass(), "f");
            if (graphGetter == null) {
                return START_ID_UNRESOLVED;
            }
            Object graph = graphGetter.invoke(controller);
            if (graph == null) {
                return START_ID_UNRESOLVED;
            }
            Class<?> graphClass = Reflect.loadClass("k5.z", loader, true);
            ReflectMethod startOf = null;
            // 1.36 moved the NavGraph start-destination helper from the GMS
            // measurement package (o5) to d7.d.
            for (String helperName : new String[] {
                    "d7.d", "com.google.android.gms.internal.measurement.o5"}) {
                Class<?> helper = Reflect.findClass(helperName, loader, true);
                if (helper == null) {
                    continue;
                }
                startOf = Reflect.findMethod(helper, "q", graphClass);
                if (startOf != null) {
                    break;
                }
            }
            if (startOf == null) {
                return START_ID_UNRESOLVED;
            }
            Object start = startOf.invokeStatic(graph);
            if (start == null) {
                return START_ID_UNRESOLVED;
            }
            ReflectField id = Reflect.findField(start.getClass(), "f");
            return id != null ? id.getInt(start) : START_ID_UNRESOLVED;
        } catch (Throwable error) {
            Log.w("ProxymanExtra", "resolveStartDestinationId failed", error);
            return START_ID_UNRESOLVED;
        }
    }

    private static void configureTabNavOptions(Object builder, int startDestinationId) {
        try {
            Class<?> builderClass = builder.getClass();
            if (startDestinationId != START_ID_UNRESOLVED) {
                ReflectMethod popUpTo = Reflect.findMethod(builderClass, "a", int.class);
                if (popUpTo != null) {
                    popUpTo.invoke(builder, startDestinationId);
                }
            }
            // Same options as the stock bottom bar (va.l0):
            // popUpTo(startDestination) with inclusive=false, saveState=true,
            // launchSingleTop=true and restoreState=true.
            // NavigateOptionsBuilder fields: b=launchSingleTop, c=restoreState,
            // d=popUpToId, e=popUpToInclusive, f=saveState.
            Reflect.field(builderClass, "e").setBoolean(builder, false);
            Reflect.field(builderClass, "f").setBoolean(builder, true);
            Reflect.field(builderClass, "b").setBoolean(builder, true);
            Reflect.field(builderClass, "c").setBoolean(builder, true);
        } catch (Throwable error) {
            Log.w("ProxymanExtra", "configureTabNavOptions failed", error);
        }
    }

    public static boolean onboardingCompleted(boolean original) {
        return original || flag(ProxymanExtraSettings.SKIP_ONBOARDING);
    }

    public static List filterMoreRows(List rows) {
        if (rows == null || !flag(ProxymanExtraSettings.HIDE_PRO_UPSELL)) {
            return rows;
        }
        List<Object> result = new ArrayList<>(rows.size());
        for (Object row : rows) {
            String title = rowTitle(row);
            if ("Proxyman PRO".equals(title) || "Go Pro".equals(title)
                    || "Manage Subscription".equals(title)) {
                continue;
            }
            result.add(row);
        }
        return result;
    }

    public static boolean hideBillingDialogs() {
        return flag(ProxymanExtraSettings.HIDE_PRO_UPSELL);
    }

    public static boolean autoPaywallDisabled() {
        return flag(ProxymanExtraSettings.DISABLE_AUTO_PAYWALL);
    }

    public static List filterRateRows(List rows) {
        if (rows == null || !flag(ProxymanExtraSettings.HIDE_RATE_PROMPT)) {
            return rows;
        }
        List<Object> result = new ArrayList<>(rows.size());
        for (Object row : rows) {
            String title = rowTitle(row);
            if (title != null && title.startsWith("Enjoy using Proxyman")) {
                continue;
            }
            result.add(row);
        }
        return result;
    }

    public static List appendExtraRow(List rows) {
        if (rows == null) {
            return null;
        }
        try {
            for (Object row : rows) {
                if (EXTRA_ROW_TITLE.equals(rowTitle(row))) {
                    return rows;
                }
            }
            Class<?> rowClass = null;
            Object template = null;
            for (Object row : rows) {
                if (row != null) {
                    rowClass = row.getClass();
                    template = row;
                    String title = rowTitle(row);
                    if ("Certificates".equals(title) || "About Proxyman".equals(title)) {
                        break;
                    }
                }
            }
            if (rowClass == null || template == null) {
                return rows;
            }
            ReflectField iconField = Reflect.declaredField(rowClass, "b");
            ReflectField colorField = Reflect.declaredField(rowClass, "c");
            Object icon = iconField.get(template);
            long color = colorField.getLong(template);
            ReflectConstructor constructor = null;
            for (ReflectConstructor candidate : Reflect.declaredConstructors(rowClass)) {
                Class<?>[] params = candidate.getParameterTypes();
                if (params.length >= 5
                        && params[0] == String.class
                        && params[1] == iconField.getType()
                        && params[2] == long.class
                        && params[params.length - 1] == int.class) {
                    constructor = candidate;
                    break;
                }
            }
            if (constructor == null) {
                return rows;
            }
            Class<?>[] params = constructor.getParameterTypes();
            Class<?> actionType = params[params.length - 2];
            ReflectField actionField = Reflect.findDeclaredFieldMatching(
                    rowClass, field -> field.getType() == actionType);
            if (actionField == null) {
                return rows;
            }
            Object action = actionField.get(template);
            Object[] args = new Object[params.length];
            args[0] = EXTRA_ROW_TITLE;
            args[1] = icon;
            args[2] = color;
            for (int i = 3; i < params.length - 1; i++) {
                args[i] = params[i] == actionType ? action : null;
            }
            // 24 is the default-argument mask used by the stock More rows
            // (1.35: enabled=true; 1.36: status=null).
            args[params.length - 1] = 24;
            Object extraRow = constructor.newInstance(args);
            List<Object> result = new ArrayList<>(rows.size() + 1);
            result.addAll(rows);
            result.add(extraRow);
            return result;
        } catch (Throwable ignored) {
            return rows;
        }
    }

    public static boolean maybeOpenExtra(Object rowClickLambda) {
        if (rowClickLambda == null) {
            return false;
        }
        try {
            Object row = Reflect.declaredField(rowClickLambda.getClass(), "a").get(rowClickLambda);
            if (!EXTRA_ROW_TITLE.equals(rowTitle(row))) {
                return false;
            }
        } catch (Throwable ignored) {
            return false;
        }
        showExtra();
        return true;
    }

    private static void showExtra() {
        final Activity activity = activityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Looper mainLooper = Looper.getMainLooper();
        if (mainLooper != null && Looper.myLooper() != mainLooper) {
            new Handler(mainLooper).post(new Runnable() {
                @Override
                public void run() {
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        launchExtra(activity);
                    }
                }
            });
            return;
        }
        launchExtra(activity);
    }

    private static void launchExtra(Activity activity) {
        try {
            Intent intent = new Intent(activity, ProxymanExtraActivity.class);
            activity.startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    private static String rowTitle(Object row) {
        if (row == null) {
            return null;
        }
        try {
            Object title = Reflect.declaredField(row.getClass(), "a").get(row);
            return title instanceof String ? (String) title : null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
