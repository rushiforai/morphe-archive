package io.github.wertos97.extension.hudview;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * Persistent HUD options plus a bridge that appends a native "HUD View" page to Waze Settings.
 * All Waze types are accessed by reflection so the extension has no compile-time Waze dependency.
 */
public final class HudSettings {
    private static final String TAG = "HudView";
    private static final String PREFS = "hudview_settings";

    public static final String KEY_MIRROR = "mirror";
    public static final String KEY_BRIGHTNESS = "brightness";

    private static SharedPreferences prefs;

    private HudSettings() {
    }

    static synchronized void init(Context context) {
        if (context == null || prefs != null) return;
        try {
            prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        } catch (Throwable t) {
            Log.e(TAG, "settings init failed", t);
        }
    }

    public static boolean getBool(String key, boolean fallback) {
        SharedPreferences p = prefs;
        if (p == null) return fallback;
        try {
            return p.getBoolean(key, fallback);
        } catch (Throwable t) {
            return fallback;
        }
    }

    public static void setBool(String key, boolean value) {
        SharedPreferences p = prefs;
        if (p != null) {
            try {
                p.edit().putBoolean(key, value).apply();
            } catch (Throwable t) {
                Log.e(TAG, "settings save failed", t);
            }
        }
        HudController.onSettingsChanged();
    }

    public static boolean mirror() {
        return getBool(KEY_MIRROR, false);
    }

    public static boolean brightness() {
        return getBool(KEY_BRIGHTNESS, false);
    }

    /** Called from the patched com.waze.settings.gm constructor with Waze's root settings node. */
    @SuppressWarnings("unchecked")
    public static void installWazeSettings(Object rootNode) {
        try {
            if (rootNode == null) return;
            Class<?> treeF = Class.forName("com.waze.settings.tree.f");
            Class<?> treeG = Class.forName("com.waze.settings.tree.g");
            Method childrenMethod = treeF.getMethod("u");
            Method idMethod = treeF.getMethod("s");
            Object rawChildren = childrenMethod.invoke(rootNode);
            List<Object> children = new ArrayList<>();
            if (rawChildren instanceof List) {
                for (Object child : (List<Object>) rawChildren) {
                    children.add(child);
                    if ("hudview".equals(idMethod.invoke(child))) return;
                }
            }

            List<Object> hudChildren = new ArrayList<>();
            hudChildren.add(makeToggle("hud_mirror", "Mirror HUD image", "HUD_MIRROR_SETTINGS", KEY_MIRROR, false));
            hudChildren.add(makeToggle("hud_brightness", "Brightness boost", "HUD_BRIGHTNESS_SETTINGS", KEY_BRIGHTNESS, false));

            Object title = literal("HUD View");
            Object icon = makeIcon();
            Class<?> nCls = Class.forName("com.waze.ui.aa.n");
            Class<?> treeD = Class.forName("com.waze.settings.tree.d");
            Class<?> biCls = Class.forName("com.waze.settings.bi");
            Object pageBi = biCls.getField("a").get(null); // bi.PAGE
            Class<?> pageCls = Class.forName("com.waze.settings.tree.d.o");
            Constructor<?> pageCtor = pageCls.getConstructor(String.class, String.class, nCls, treeD, biCls, List.class);
            Object page = pageCtor.newInstance("hudview", "HUD_VIEW_SETTINGS", title, icon, pageBi, hudChildren);
            children.add(page);

            Method setChildren = treeG.getMethod("B", List.class);
            setChildren.invoke(rootNode, children);
            Log.i(TAG, "HUD settings page installed");
        } catch (Throwable t) {
            Log.e(TAG, "installWazeSettings failed", t);
        }
    }

    private static Object literal(String text) throws Exception {
        Method d = Class.forName("com.waze.ui.ab.b").getMethod("d", String.class);
        return d.invoke(null, text);
    }

    private static Object makeIcon() throws Exception {
        int iconRes = 0x7f080883; // R.drawable.setting_icon_navigation
        try {
            iconRes = Class.forName("com.waze.R$drawable").getField("setting_icon_navigation").getInt(null);
        } catch (Throwable ignored) {
        }
        Method i = Class.forName("com.waze.settings.tree.a.d").getMethod("i", Integer.class);
        return i.invoke(null, Integer.valueOf(iconRes));
    }

    private static Object makeToggle(String id, String title, String analytics, final String key, final boolean def) throws Exception {
        Class<?> handlerIface = Class.forName("com.waze.settings.tree.c.b");
        Object handler = Proxy.newProxyInstance(handlerIface.getClassLoader(), new Class<?>[]{handlerIface}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) {
                String name = method.getName();
                if ("Q".equals(name)) return Boolean.valueOf(getBool(key, def));
                if ("R".equals(name)) {
                    boolean value;
                    if (args != null && args.length >= 2 && args[1] instanceof Boolean) {
                        value = ((Boolean) args[1]).booleanValue();
                    } else {
                        value = !getBool(key, def);
                    }
                    setBool(key, value);
                    return null;
                }
                if ("S".equals(name)) return Boolean.TRUE;
                if ("toString".equals(name)) return "HudSetting(" + key + ")";
                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                if ("equals".equals(name)) return proxy == (args == null ? null : args[0]);
                return null;
            }
        });
        Constructor<?> ctor = Class.forName("com.waze.settings.tree.d.t")
                .getConstructor(String.class, String.class, String.class, handlerIface);
        return ctor.newInstance(id, title, analytics, handler);
    }
}
