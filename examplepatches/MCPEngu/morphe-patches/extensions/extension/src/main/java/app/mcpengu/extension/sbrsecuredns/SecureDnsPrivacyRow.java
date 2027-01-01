package app.mcpengu.extension.sbrsecuredns;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Integrates the {@code "Use secure DNS"} row into Samsung Internet's
 * {@code More menu -> Settings -> Security and privacy} ({@code PrivacyPreferenceFragment}),
 * including live summary updates and {@code "Reset security and privacy settings"} support.
 */
public final class SecureDnsPrivacyRow {
    private SecureDnsPrivacyRow() {
    }

    public static final String PREF_KEY = "pref_use_secure_dns";
    private static final String RESET_KEY = "pref_privacy_reset_settings";

    /**
     * Exact-match allowlist for {@code SettingsUtils.isBlockedFragment} so only
     * {@link SecureDnsFragment} bypasses Samsung's fragment blocklist.
     */
    public static boolean isAllowedCustomFragment(String className) {
        return SecureDnsFragment.class.getName().equals(className);
    }

    /**
     * Hooked inside {@code PrivacyPreferenceFragment.showPreferenceOnReady()} right before
     * {@code FragmentCommonHelper.scrollToIfNeeded}.
     */
    public static void onPreferencesReady(final Object fragment) {
        if (fragment == null) return;
        try {
            final Activity activity = activityOf(fragment);
            if (activity == null) return;
            Object screen = invoke(fragment, "getPreferenceScreen");
            if (screen == null) return;

            Object existing = findOnScreen(screen, PREF_KEY);
            if (existing != null) {
                updateSummaryAndResetState(fragment, activity, screen, existing);
                return;
            }

            Context prefCtx = contextFromScreen(screen, activity);
            Object pref = newPreferenceCustom(prefCtx);
            invoke(pref, "setKey", (Object) PREF_KEY);
            invoke(pref, "setPersistent", Boolean.FALSE);
            invoke(pref, "setTitle", (Object) "Use secure DNS");
            invoke(pref, "setEnabled", Boolean.TRUE);
            invoke(pref, "setSummary", buildBlueSummary(activity, SecureDnsManager.getPrivacySummary(activity)));

            int insertOrder = computeInsertOrderBeforeReset(screen);
            if (insertOrder >= 0) {
                shiftOrdersFrom(screen, insertOrder, 1);
                invoke(pref, "setOrder", insertOrder);
            }

            setClickListener(pref, () -> openSecureDnsScreen(activity));
            invoke(screen, "addPreference", pref);

            updateSummaryAndResetState(fragment, activity, screen, pref);
            SecureDnsManager.log("injected Use secure DNS row in Security and privacy");
        } catch (Throwable t) {
            SecureDnsManager.log("onPreferencesReady failed: " + t);
        }
    }

    public static boolean onPreferenceClick(Object fragment, Object preference) {
        try {
            if (fragment == null || preference == null) return false;
            Object key = invoke(preference, "getKey");
            if (PREF_KEY.equals(key)) {
                Activity activity = activityOf(fragment);
                if (activity != null) {
                    openSecureDnsScreen(activity);
                    return true;
                }
            }
        } catch (Throwable t) {
            SecureDnsManager.log("onPreferenceClick failed: " + t);
        }
        return false;
    }

    /** Hooked at the end of {@code PrivacyPreferenceFragment.onResume()}. */
    public static void onResume(Object fragment) {
        if (fragment == null) return;
        try {
            Activity activity = activityOf(fragment);
            if (activity == null) return;
            Object screen = invoke(fragment, "getPreferenceScreen");
            if (screen == null) return;
            Object pref = findOnScreen(screen, PREF_KEY);
            if (pref == null) return;
            updateSummaryAndResetState(fragment, activity, screen, pref);
        } catch (Throwable t) {
            SecureDnsManager.log("onResume failed: " + t);
        }
    }

    /** Hooked at the end of {@code PrivacyPreferenceFragment.resetAllSettings()}. */
    public static void onReset(Object fragment) {
        if (fragment == null) return;
        try {
            Activity activity = activityOf(fragment);
            if (activity == null) return;
            SecureDnsManager.resetToDefault(activity);
            Object screen = invoke(fragment, "getPreferenceScreen");
            if (screen == null) return;
            Object pref = findOnScreen(screen, PREF_KEY);
            if (pref != null) {
                invoke(pref, "setSummary",
                        buildBlueSummary(activity, SecureDnsManager.getPrivacySummary(activity)));
            }
            SecureDnsManager.log("reset Use secure DNS to default (Automatic)");
        } catch (Throwable t) {
            SecureDnsManager.log("onReset failed: " + t);
        }
    }

    private static void updateSummaryAndResetState(Object fragment, Activity activity,
                                                   Object screen, Object dnsPref) {
        invoke(dnsPref, "setSummary",
                buildBlueSummary(activity, SecureDnsManager.getPrivacySummary(activity)));
        if (!SecureDnsManager.isDefaultState(activity)) {
            Object resetPref = findOnScreen(screen, RESET_KEY);
            if (resetPref != null) {
                invoke(resetPref, "setEnabled", Boolean.TRUE);
            }
        }
    }

    private static void openSecureDnsScreen(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            Class<?> settingsActCls = Class.forName(
                    "com.sec.android.app.sbrowser.settings.SettingsActivity");
            Intent intent = new Intent(activity, settingsActCls);
            intent.putExtra("sbrowser.settings.show_fragment", SecureDnsFragment.class.getName());

            boolean fromGlobal = false;
            try {
                Class<?> helperCls = Class.forName(
                        "com.sec.android.app.sbrowser.settings.FragmentCommonHelper");
                Object res = helperCls.getMethod("isFromGlobalSetting", Intent.class)
                        .invoke(null, activity.getIntent());
                fromGlobal = Boolean.TRUE.equals(res);
            } catch (Throwable ignored) {
            }

            if (fromGlobal) {
                activity.startActivity(intent);
            } else {
                try {
                    Class<?> largeCls = Class.forName(
                            "com.sec.android.app.sbrowser.common.utils.LargeScreenUtil");
                    largeCls.getMethod("startActivity", Activity.class, Intent.class)
                            .invoke(null, activity, intent);
                } catch (Throwable t) {
                    activity.startActivity(intent);
                }
            }
        } catch (Throwable t) {
            SecureDnsManager.log("openSecureDnsScreen failed: " + t);
        }
    }

    /**
     * Finds the order right before the spacer {@code PreferenceCategory} that opens the standalone
     * {@code "Reset security and privacy settings"} card so {@code "Use secure DNS"} sits as the
     * last row of the Security card.
     */
    private static int computeInsertOrderBeforeReset(Object screen) {
        Object cntObj = invoke(screen, "getPreferenceCount");
        int count = cntObj instanceof Integer ? (Integer) cntObj : 0;
        int resetIdx = -1;
        for (int i = 0; i < count; i++) {
            Object child = invoke(screen, "getPreference", i);
            if (child != null && RESET_KEY.equals(invoke(child, "getKey"))) {
                resetIdx = i;
                break;
            }
        }
        if (resetIdx < 0) return -1;
        int anchorIdx = resetIdx;
        if (resetIdx > 0) {
            Object prev = invoke(screen, "getPreference", resetIdx - 1);
            if (prev != null && isPreferenceCategory(prev)) {
                anchorIdx = resetIdx - 1;
            }
        }
        Object anchor = invoke(screen, "getPreference", anchorIdx);
        Object ord = anchor != null ? invoke(anchor, "getOrder") : null;
        return ord instanceof Integer ? (Integer) ord : anchorIdx;
    }

    private static void shiftOrdersFrom(Object screen, int minOrder, int delta) {
        Object cntObj = invoke(screen, "getPreferenceCount");
        int count = cntObj instanceof Integer ? (Integer) cntObj : 0;
        for (int i = 0; i < count; i++) {
            Object child = invoke(screen, "getPreference", i);
            if (child == null) continue;
            Object ordObj = invoke(child, "getOrder");
            if (ordObj instanceof Integer) {
                int ord = (Integer) ordObj;
                if (ord >= minOrder && ord < Integer.MAX_VALUE - delta) {
                    invoke(child, "setOrder", ord + delta);
                }
            }
        }
    }

    private static boolean isPreferenceCategory(Object pref) {
        for (Class<?> c = pref.getClass(); c != null; c = c.getSuperclass()) {
            if (c.getName().endsWith(".PreferenceCategory")) return true;
        }
        return false;
    }

    static CharSequence buildBlueSummary(Context context, String text) {
        if (text == null) return "";
        try {
            int colorId = resolveResId(context,
                    "color_palette_list_view_drop_down_list_text_color", "color");
            if (colorId != 0) {
                int color = context.getColor(colorId);
                SpannableString span = new SpannableString(text);
                span.setSpan(new ForegroundColorSpan(color), 0, span.length(), 0);
                return TextUtils.concat(span);
            }
        } catch (Throwable ignored) {
        }
        return text;
    }

    static int resolveResId(Context context, String name, String type) {
        if (context == null) return 0;
        try {
            int id = context.getResources().getIdentifier(name, type, context.getPackageName());
            if (id != 0) return id;
            return context.getResources().getIdentifier(name, type, sbrowserBasePackage());
        } catch (Throwable t) {
            return 0;
        }
    }

    static String sbrowserBasePackage() {
        // Derived from const-class so D8 cannot fold it into a string literal
        return com.sec.android.app.sbrowser.common.settings.PreferenceFragmentCustom.class
                .getName().substring(0, 28);
    }

    static Object newPreferenceCustom(Context context) throws Exception {
        try {
            return Class.forName("com.sec.android.app.sbrowser.common.settings.PreferenceCustom")
                    .getConstructor(Context.class)
                    .newInstance(context);
        } catch (Throwable t) {
            return Class.forName("androidx.preference.Preference")
                    .getConstructor(Context.class)
                    .newInstance(context);
        }
    }

    static Context contextFromScreen(Object screen, Context fallback) {
        Object c = invoke(screen, "getContext");
        return c instanceof Context ? (Context) c : fallback;
    }

    static Object findOnScreen(Object screen, String key) {
        Object cntObj = invoke(screen, "getPreferenceCount");
        int count = cntObj instanceof Integer ? (Integer) cntObj : 0;
        for (int i = 0; i < count; i++) {
            Object child = invoke(screen, "getPreference", i);
            if (child != null && key.equals(invoke(child, "getKey"))) return child;
        }
        return null;
    }

    static Activity activityOf(Object fragment) {
        Object a = invoke(fragment, "getActivity");
        return a instanceof Activity ? (Activity) a : null;
    }

    interface ClickHandler {
        void run();
    }

    static void setClickListener(Object pref, final ClickHandler handler) {
        Class<?> listener = setterInterfaceType(pref.getClass(), "setOnPreferenceClickListener");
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
                                return "sbr_dns_click_listener";
                            default:
                                return null;
                        }
                    }
                    if (m.getName().endsWith("PreferenceClick")) {
                        handler.run();
                        return Boolean.TRUE;
                    }
                    return null;
                });
        invoke(pref, "setOnPreferenceClickListener", proxy);
    }

    static Class<?> setterInterfaceType(Class<?> type, String setterName) {
        Class<?> cached = LISTENER_CACHE.get(type);
        if (cached != null) return cached;
        Class<?> cur = type;
        while (cur != null) {
            for (Method m : cur.getDeclaredMethods()) {
                if (setterName.equals(m.getName())
                        && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].isInterface()) {
                    Class<?> iface = m.getParameterTypes()[0];
                    LISTENER_CACHE.putIfAbsent(type, iface);
                    return iface;
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, Method> METHOD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Class<?>> LISTENER_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    static Object invoke(Object target, String name, Object... args) {
        if (target == null) return null;
        Class<?> type = target.getClass();
        String key = type.getName() + "#" + name + "/" + args.length;
        Method cached = METHOD_CACHE.get(key);
        if (cached != null) {
            Class<?>[] params = cached.getParameterTypes();
            boolean match = true;
            for (int i = 0; i < params.length; i++) {
                if (!accepts(params[i], args[i])) {
                    match = false;
                    break;
                }
            }
            if (match) {
                try {
                    return cached.invoke(target, args);
                } catch (Throwable t) {
                    return null;
                }
            }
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
