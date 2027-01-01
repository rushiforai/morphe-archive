package app.mcpengu.extension.sbrsolidui;

import android.app.Activity;
import android.content.Context;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Integrates "Remove address bar blur" and "Remove tabs blur" switches into
 * Samsung Internet's More menu -> Settings -> Layout and menus (LayoutPreferenceFragment).
 */
public final class SolidUiSettingsRow {
    private static final String CUSTOMIZE_HEADER_KEY = "customize_sub_header";
    private static final String FILLER_KEY = "settings_filler_category";
    private static final String EMPTY_BOTTOM_KEY = "empty_category_for_bottom_space";
    private static final int FILLER_ORDER = 9999;
    private static final Object MISSING_METHOD = new Object();
    private static final ConcurrentHashMap<String, Object> METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Class<?>> LISTENER_TYPE_CACHE = new ConcurrentHashMap<>();

    private SolidUiSettingsRow() {
    }

    /** Hooked inside {@code LayoutPreferenceFragment.onCreate(Bundle)} before {@code scrollToIfNeeded}. */
    public static void onPreferencesReady(Object fragment) {
        if (fragment == null) return;
        try {
            Activity activity = activityOf(fragment);
            if (activity == null) return;
            Object screen = invoke(fragment, "getPreferenceScreen");
            if (screen == null) return;

            Object existingAddr = findOnScreen(screen, SolidUiManager.KEY_SOLID_ADDRESS_BAR);
            Object existingTabs = findOnScreen(screen, SolidUiManager.KEY_SOLID_TABS);
            if (existingAddr != null && existingTabs != null) {
                syncCheckedStates(screen);
                syncCurrentPreferenceOrder(screen);
                ensureFillerAtBottom(screen);
                return;
            }

            Context prefCtx = contextFromScreen(screen, activity);
            int addCount = (existingAddr == null ? 1 : 0) + (existingTabs == null ? 1 : 0);
            int insertOrder = computeInsertOrderBeforeCustomize(screen);
            if (insertOrder >= 0 && addCount > 0) {
                shiftOrdersFrom(screen, insertOrder, addCount);
                invoke(screen, "sortPreferences");
            }

            if (existingAddr == null) {
                Object addrPref = newPreferenceCustomOrSwitch(prefCtx);
                invoke(addrPref, "setKey", (Object) SolidUiManager.KEY_SOLID_ADDRESS_BAR);
                invoke(addrPref, "setPersistent", Boolean.FALSE);
                invoke(addrPref, "setTitle", (Object) "Remove address bar blur");
                invoke(addrPref, "setSummary", (Object) "Use a solid background instead of the blurred gradient");
                invoke(addrPref, "setChecked", SolidUiManager.isSolidAddressBarEnabled());
                setChangeListener(addrPref, (pref, newVal) -> {
                    boolean enabled = Boolean.TRUE.equals(newVal);
                    SolidUiManager.setSolidAddressBarEnabled(activity, enabled);
                    SolidUiManager.applyAddressBarChangeLive(activity);
                    return true;
                });
                invoke(screen, "addPreference", addrPref);
                if (insertOrder >= 0) {
                    invoke(addrPref, "setOrder", insertOrder);
                    invoke(screen, "sortPreferences");
                }
            }

            if (existingTabs == null) {
                int tabsOrder = insertOrder >= 0 ? insertOrder + (existingAddr == null ? 1 : 0) : -1;
                Object tabsPref = newPreferenceCustomOrSwitch(prefCtx);
                invoke(tabsPref, "setKey", (Object) SolidUiManager.KEY_SOLID_TABS);
                invoke(tabsPref, "setPersistent", Boolean.FALSE);
                invoke(tabsPref, "setTitle", (Object) "Remove tabs blur");
                invoke(tabsPref, "setSummary", (Object) "Use a solid background instead of blur in Tabs");
                invoke(tabsPref, "setChecked", SolidUiManager.isSolidTabsEnabled());
                setChangeListener(tabsPref, (pref, newVal) -> {
                    boolean enabled = Boolean.TRUE.equals(newVal);
                    SolidUiManager.setSolidTabsEnabled(activity, enabled);
                    return true;
                });
                invoke(screen, "addPreference", tabsPref);
                if (tabsOrder >= 0) {
                    invoke(tabsPref, "setOrder", tabsOrder);
                    invoke(screen, "sortPreferences");
                }
            }

            syncCurrentPreferenceOrder(screen);
            ensureFillerAtBottom(screen);

            SolidUiManager.log("injected Remove address bar blur & Remove tabs blur switches in Layout and menus");
        } catch (Throwable t) {
            SolidUiManager.log("onPreferencesReady failed: " + t);
        }
    }

    /** Hooked inside {@code LayoutPreferenceFragment.onResume()} right after {@code super.onResume()}. */
    public static void onResume(Object fragment) {
        if (fragment == null) return;
        try {
            Object screen = invoke(fragment, "getPreferenceScreen");
            if (screen != null) {
                syncCheckedStates(screen);
                syncCurrentPreferenceOrder(screen);
                ensureFillerAtBottom(screen);
            }
        } catch (Throwable t) {
            SolidUiManager.log("onResume failed: " + t);
        }
    }

    private static void syncCheckedStates(Object screen) {
        Object addrPref = findOnScreen(screen, SolidUiManager.KEY_SOLID_ADDRESS_BAR);
        if (addrPref != null) {
            invoke(addrPref, "setChecked", SolidUiManager.isSolidAddressBarEnabled());
        }
        Object tabsPref = findOnScreen(screen, SolidUiManager.KEY_SOLID_TABS);
        if (tabsPref != null) {
            invoke(tabsPref, "setChecked", SolidUiManager.isSolidTabsEnabled());
        }
    }

    private static int computeInsertOrderBeforeCustomize(Object screen) {
        Object anchor = findOnScreen(screen, CUSTOMIZE_HEADER_KEY);
        if (anchor == null) return -1;
        Object ord = invoke(anchor, "getOrder");
        return ord instanceof Integer ? (Integer) ord : -1;
    }

    private static void shiftOrdersFrom(Object screen, int minOrder, int delta) {
        Object cntObj = invoke(screen, "getPreferenceCount");
        int count = cntObj instanceof Integer ? (Integer) cntObj : 0;
        for (int i = 0; i < count; i++) {
            Object child = invoke(screen, "getPreference", i);
            if (child == null || isBottomFiller(child)) continue;
            Object ordObj = invoke(child, "getOrder");
            if (ordObj instanceof Integer) {
                int ord = (Integer) ordObj;
                if (ord >= minOrder && ord < Integer.MAX_VALUE - delta) {
                    invoke(child, "setOrder", ord + delta);
                }
            }
        }
    }

    private static boolean isBottomFiller(Object pref) {
        if (pref == null) return false;
        Object key = invoke(pref, "getKey");
        return FILLER_KEY.equals(key)
                || EMPTY_BOTTOM_KEY.equals(key)
                || pref.getClass().getName().endsWith("FillerPreferenceCategory");
    }

    private static int maxNonFillerOrder(Object screen) {
        Object cntObj = invoke(screen, "getPreferenceCount");
        int count = cntObj instanceof Integer ? (Integer) cntObj : 0;
        int maxOrder = -1;
        for (int i = 0; i < count; i++) {
            Object child = invoke(screen, "getPreference", i);
            if (child == null || isBottomFiller(child)) continue;
            Object ordObj = invoke(child, "getOrder");
            if (ordObj instanceof Integer) {
                int ord = (Integer) ordObj;
                if (ord != Integer.MAX_VALUE && ord > maxOrder) {
                    maxOrder = ord;
                }
            }
        }
        return maxOrder;
    }

    private static void syncCurrentPreferenceOrder(Object screen) {
        int maxOrder = maxNonFillerOrder(screen);
        if (maxOrder < 0) return;
        int targetNext = maxOrder + 1;
        for (Class<?> c = screen.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField("mCurrentPreferenceOrder");
                f.setAccessible(true);
                int current = f.getInt(screen);
                if (current < targetNext) {
                    f.setInt(screen, targetNext);
                }
                return;
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return;
            }
        }
    }

    private static void ensureFillerAtBottom(Object screen) {
        int minFillerOrder = Math.max(FILLER_ORDER, maxNonFillerOrder(screen) + 1);
        Object cntObj = invoke(screen, "getPreferenceCount");
        int count = cntObj instanceof Integer ? (Integer) cntObj : 0;
        boolean changed = false;
        for (int i = 0; i < count; i++) {
            Object child = invoke(screen, "getPreference", i);
            if (!isBottomFiller(child)) continue;
            Object ordObj = invoke(child, "getOrder");
            if (ordObj instanceof Integer && (Integer) ordObj < minFillerOrder) {
                invoke(child, "setOrder", minFillerOrder);
                changed = true;
            }
        }
        if (changed) {
            invoke(screen, "sortPreferences");
        }
    }

    private static Object newPreferenceCustomOrSwitch(Context context) throws Exception {
        try {
            return Class.forName(SolidUiManager.sbrowserBasePackage()
                            + ".common.settings.SwitchPreferenceCustom")
                    .getConstructor(Context.class)
                    .newInstance(context);
        } catch (Throwable t) {
            return Class.forName("androidx.preference.SwitchPreferenceCompat")
                    .getConstructor(Context.class)
                    .newInstance(context);
        }
    }

    private static Context contextFromScreen(Object screen, Context fallback) {
        Object c = invoke(screen, "getContext");
        return c instanceof Context ? (Context) c : fallback;
    }

    private static Object findOnScreen(Object screen, String key) {
        Object cntObj = invoke(screen, "getPreferenceCount");
        int count = cntObj instanceof Integer ? (Integer) cntObj : 0;
        for (int i = 0; i < count; i++) {
            Object child = invoke(screen, "getPreference", i);
            if (child != null && key.equals(invoke(child, "getKey"))) return child;
        }
        return null;
    }

    private static Activity activityOf(Object fragment) {
        Object a = invoke(fragment, "getActivity");
        return a instanceof Activity ? (Activity) a : null;
    }

    interface ChangeHandler {
        boolean onChange(Object preference, Object newValue);
    }

    private static void setChangeListener(Object pref, final ChangeHandler handler) {
        Class<?> listener = setterInterfaceType(pref.getClass(), "setOnPreferenceChangeListener");
        if (listener == null) return;
        Object proxy = Proxy.newProxyInstance(
                listener.getClassLoader(),
                new Class<?>[]{listener},
                (p, m, a) -> {
                    if (m.getDeclaringClass() == Object.class) {
                        switch (m.getName()) {
                            case "equals":
                                return p == a[0];
                            case "hashCode":
                                return System.identityHashCode(p);
                            case "toString":
                                return "sbr_solidui_change_listener";
                            default:
                                return null;
                        }
                    }
                    if (m.getName().endsWith("PreferenceChange") && a != null && a.length >= 2) {
                        return handler.onChange(a[0], a[1]);
                    }
                    return null;
                });
        invoke(pref, "setOnPreferenceChangeListener", proxy);
    }

    private static Class<?> setterInterfaceType(Class<?> type, String setterName) {
        Class<?> cached = LISTENER_TYPE_CACHE.get(type);
        if (cached != null) return cached;
        Class<?> cur = type;
        while (cur != null) {
            for (Method m : cur.getDeclaredMethods()) {
                if (setterName.equals(m.getName())
                        && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].isInterface()) {
                    Class<?> iface = m.getParameterTypes()[0];
                    LISTENER_TYPE_CACHE.putIfAbsent(type, iface);
                    return iface;
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static Object invoke(Object target, String name, Object... args) {
        if (target == null) return null;
        Class<?> type = target.getClass();
        String key = type.getName() + "#" + name + "/" + args.length;
        Object cached = METHOD_CACHE.get(key);
        if (cached instanceof Method) {
            Method m = (Method) cached;
            boolean match = true;
            Class<?>[] params = m.getParameterTypes();
            for (int i = 0; i < params.length; i++) {
                if (!accepts(params[i], args[i])) {
                    match = false;
                    break;
                }
            }
            if (match) {
                try {
                    return m.invoke(target, args);
                } catch (Throwable t) {
                    return null;
                }
            }
        } else if (cached == MISSING_METHOD) {
            return null;
        }
        while (type != null) {
            for (Method m : type.getDeclaredMethods()) {
                if (!name.equals(m.getName()) || m.getParameterCount() != args.length) continue;
                Class<?>[] params = m.getParameterTypes();
                boolean match = true;
                for (int i = 0; i < params.length; i++) {
                    if (!accepts(params[i], args[i])) {
                        match = false;
                        break;
                    }
                }
                if (!match) continue;
                m.setAccessible(true);
                METHOD_CACHE.putIfAbsent(key, m);
                try {
                    return m.invoke(target, args);
                } catch (Throwable t) {
                    return null;
                }
            }
            type = type.getSuperclass();
        }
        if (args.length == 0) {
            METHOD_CACHE.putIfAbsent(key, MISSING_METHOD);
        }
        return null;
    }

    private static boolean accepts(Class<?> param, Object arg) {
        if (arg == null) return !param.isPrimitive();
        if (param.isPrimitive()) {
            param = param == boolean.class ? Boolean.class
                    : param == int.class ? Integer.class
                    : param == long.class ? Long.class
                    : param == float.class ? Float.class
                    : param == double.class ? Double.class
                    : param == short.class ? Short.class
                    : param == byte.class ? Byte.class
                    : Character.class;
        }
        return param.isInstance(arg);
    }
}
