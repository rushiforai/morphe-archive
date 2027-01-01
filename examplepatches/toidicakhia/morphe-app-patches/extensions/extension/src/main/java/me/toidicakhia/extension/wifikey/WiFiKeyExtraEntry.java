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
package me.toidicakhia.extension.wifikey;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.util.Log;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;

/**
 * Process-start preference binding and the More tab entry for WiFi Master
 * Extra. The More tab builds its "Common Tools" grid from
 * {@code NewAboutFragment.z()}; {@link #appendMoreItem} appends a
 * {@code MineBean$DataBean$ItemsBean} tile right after App Settings using the
 * same gear icon.
 */
public final class WiFiKeyExtraEntry {
    private static final String TAG = "WiFiKeyExtra";
    private static final String DEFAULT_TITLE = "WiFi Master Extra";

    private WiFiKeyExtraEntry() {}

    /** Injected into {@code WifiApp.onCreate()} to bind the Extra preferences early. */
    public static void install(Context context) {
        WiFiKeyExtraPreferences.init(context);
    }

    /**
     * Injected at the end of {@code NewAboutFragment.z()} (before the grid
     * list is stored in its {@code DataBean}) to append the WiFi Master Extra
     * tile to the More tab's Common Tools grid.
     */
    public static void appendMoreItem(Context context, ArrayList items) {
        if (context == null || items == null) {
            return;
        }
        try {
            WiFiKeyExtraPreferences.init(context);
            ClassLoader loader = WiFiKeyExtraEntry.class.getClassLoader();
            Class<?> beanClass = Class.forName(
                    "com.lantern.settings.mine.MineBean$DataBean$ItemsBean", false, loader);
            Class<?> actionClass = beanClass.getField("f").getType();
            final Context clickContext = context;
            Object action = Proxy.newProxyInstance(loader, new Class<?>[]{actionClass},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            if (method.getDeclaringClass() == Object.class) {
                                return handleObjectMethod(proxy, method, args);
                            }
                            openFromContext(clickContext);
                            return null;
                        }
                    });
            Object item = beanClass.getDeclaredConstructor().newInstance();
            beanClass.getField("a").set(item, resolveTitle(context));
            beanClass.getField("e").setInt(item, resolveIcon(context));
            beanClass.getField("f").set(item, action);
            beanClass.getField("c").setInt(item, 0);
            items.add(item);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to add WiFi Master Extra to the More tab", t);
        }
    }

    private static Object handleObjectMethod(Object proxy, Method method, Object[] args) {
        String name = method.getName();
        if ("equals".equals(name)) {
            return proxy == (args != null && args.length > 0 ? args[0] : null);
        }
        if ("hashCode".equals(name)) {
            return System.identityHashCode(proxy);
        }
        if ("toString".equals(name)) {
            return "WiFiKeyExtraAction";
        }
        return null;
    }

    private static String resolveTitle(Context context) {
        int id = context.getResources().getIdentifier(
                "wifikey_extra_title", "string", context.getPackageName());
        return id != 0 ? context.getString(id) : DEFAULT_TITLE;
    }

    /** Reuses the gear drawable of the App Settings tile. */
    private static int resolveIcon(Context context) {
        return context.getResources().getIdentifier(
                "mine_ic_settings", "drawable", context.getPackageName());
    }

    /** Opens the WiFi Master Extra screen from the More tab tile. */
    private static void openFromContext(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper && !(current instanceof Activity)) {
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == null || base == current) {
                break;
            }
            current = base;
        }
        if (current instanceof Activity) {
            open((Activity) current);
            return;
        }
        try {
            WiFiKeyExtraPreferences.init(context);
            Intent intent = new Intent(context, WiFiKeyExtraActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to open WiFi Master Extra settings", t);
        }
    }

    /** Opens the WiFi Master Extra screen from the More tab tile. */
    public static void open(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            WiFiKeyExtraPreferences.init(activity);
            activity.startActivity(new Intent(activity, WiFiKeyExtraActivity.class));
        } catch (Throwable t) {
            Log.w(TAG, "Unable to open WiFi Master Extra settings", t);
        }
    }
}
