package app.mcpengu.extension.sbrpasskey;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.Log;

import com.sec.android.app.sbrowser.common.settings.PreferenceFragmentCustom;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.concurrent.ConcurrentHashMap;

import app.mcpengu.extension.sbraccount.SamsungPassBridge;

/**
 * Integrates the {@code "Passkeys"} row into Samsung Internet's
 * {@code More menu -> Settings -> Personal browsing data} ({@code PersonalDataPreferenceFragment}).
 */
public final class PasskeysPreferenceRow {
    private static final String TAG = "app.mcpengu.sbr.Passkey";
    public static final String PREF_KEY = "pref_ss_passkeys";
    private static final ConcurrentHashMap<String, Method> METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Method MISSING_METHOD;
    static {
        Method m = null;
        try {
            m = PasskeysPreferenceRow.class.getDeclaredMethod("isAllowedExtensionFragment", String.class);
        } catch (Throwable ignored) {
        }
        MISSING_METHOD = m;
    }

    private PasskeysPreferenceRow() {
    }

    public static boolean isAllowedExtensionFragment(String className) {
        return PasskeysPreferenceFragment.class.getName().equals(className);
    }

    public static void onPersonalDataCreated(final Object fragment) {
        if (fragment == null) return;
        try {
            final Activity activity = activityOf(fragment);
            if (activity == null) return;
            Object screen = invoke(fragment, "getPreferenceScreen");
            if (screen == null) return;

            Object existing = findOnScreen(screen, PREF_KEY);
            if (existing != null) {
                invoke(existing, "setSummary", buildBlueSummary(activity, getRowSummary(activity)));
                warmUpAndRefreshRow(activity, existing);
                return;
            }

            Context prefCtx = contextFromScreen(screen, activity);
            Object pref = newPreferenceCustom(prefCtx);
            invoke(pref, "setKey", (Object) PREF_KEY);
            invoke(pref, "setPersistent", Boolean.FALSE);
            invoke(pref, "setTitle", (Object) "Passkeys");
            invoke(pref, "setEnabled", Boolean.TRUE);
            invoke(pref, "setSummary", buildBlueSummary(activity, getRowSummary(activity)));

            setClickListener(pref, () -> openPasskeysScreen(activity));
            invoke(screen, "addPreference", pref);
            warmUpAndRefreshRow(activity, pref);
        } catch (Throwable t) {
            Log.w(TAG, "onPersonalDataCreated failed", t);
        }
    }

    public static void onPersonalDataResume(Object fragment) {
        if (fragment == null) return;
        try {
            Activity activity = activityOf(fragment);
            if (activity == null) return;
            Object screen = invoke(fragment, "getPreferenceScreen");
            if (screen == null) return;
            Object pref = findOnScreen(screen, PREF_KEY);
            if (pref != null) {
                invoke(pref, "setSummary", buildBlueSummary(activity, getRowSummary(activity)));
                warmUpAndRefreshRow(activity, pref);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onPersonalDataResume failed", t);
        }
    }

    private static void warmUpAndRefreshRow(final Activity activity, final Object pref) {
        if (activity == null || pref == null || PasskeyCryptoStore.isVaultCacheWarm()) return;
        PasskeyCryptoStore.warmUpAsync(activity, () -> {
            if (!activity.isFinishing()) {
                invoke(pref, "setSummary", buildBlueSummary(activity, getRowSummary(activity)));
            }
        });
    }

    public static boolean onPersonalDataPreferenceClick(Object fragment, Object preference) {
        if (fragment == null || preference == null) return false;
        try {
            Object key = invoke(preference, "getKey");
            if (PREF_KEY.equals(key)) {
                Activity activity = activityOf(fragment);
                if (activity != null) {
                    openPasskeysScreen(activity);
                    return true;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "onPersonalDataPreferenceClick failed", t);
        }
        return false;
    }

    static String getRowSummary(Context ctx) {
        int mode = PasskeyAuthenticator.getPasskeyMode(ctx);
        int count = PasskeyCryptoStore.getCachedCount(ctx);
        String countSuffix = count >= 0 ? (" • " + (count == 1 ? "1 saved" : count + " saved")) : "";
        switch (mode) {
            case PasskeyAuthenticator.MODE_BUILTIN:
                return "Built-in" + countSuffix;
            case PasskeyAuthenticator.MODE_CREDMAN_ONLY:
                return "Third-party CredMan only (" + SamsungPassBridge.getActiveCredManProvidersSummary(ctx) + ")";
            case PasskeyAuthenticator.MODE_DISABLED:
                return "Off";
            case PasskeyAuthenticator.MODE_AUTO:
            default:
                return "Auto" + countSuffix;
        }
    }

    static void openPasskeysScreen(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            Class<?> settingsActCls = Class.forName(
                    sbrowserBasePackage() + ".settings.SettingsActivity");
            Intent intent = new Intent(activity, settingsActCls);
            intent.putExtra("sbrowser.settings.show_fragment", PasskeysPreferenceFragment.class.getName());

            boolean fromGlobal = false;
            try {
                Class<?> helperCls = Class.forName(
                        sbrowserBasePackage() + ".settings.FragmentCommonHelper");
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
                            sbrowserBasePackage() + ".common.utils.LargeScreenUtil");
                    largeCls.getMethod("startActivity", Activity.class, Intent.class)
                            .invoke(null, activity, intent);
                } catch (Throwable t) {
                    activity.startActivity(intent);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "openPasskeysScreen failed", t);
        }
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
        return PreferenceFragmentCustom.class.getName().substring(0, 28);
    }

    static Activity activityOf(Object fragment) {
        Object act = invoke(fragment, "getActivity");
        return act instanceof Activity ? (Activity) act : null;
    }

    static Context contextFromScreen(Object screen, Context fallback) {
        Object ctx = invoke(screen, "getContext");
        return ctx instanceof Context ? (Context) ctx : fallback;
    }

    static Object newPreferenceCustom(Context context) throws Exception {
        try {
            return Class.forName(sbrowserBasePackage() + ".common.settings.PreferenceCustom")
                    .getConstructor(Context.class)
                    .newInstance(context);
        } catch (Throwable t) {
            return Class.forName("androidx.preference.Preference")
                    .getConstructor(Context.class)
                    .newInstance(context);
        }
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

    static void setClickListener(Object pref, final Runnable action) {
        try {
            Class<?> listenerCls = setterInterfaceType(pref.getClass(), "setOnPreferenceClickListener");
            if (listenerCls == null) return;
            Object proxy = Proxy.newProxyInstance(
                    listenerCls.getClassLoader(),
                    new Class<?>[]{listenerCls},
                    (p, method, args) -> {
                        if (method.getDeclaringClass() == Object.class) {
                            switch (method.getName()) {
                                case "equals":
                                    return p == args[0];
                                case "hashCode":
                                    return System.identityHashCode(p);
                                case "toString":
                                    return "sbr_passkey_click_listener";
                                default:
                                    return null;
                            }
                        }
                        if (method.getName().endsWith("PreferenceClick")) {
                            action.run();
                            return Boolean.TRUE;
                        }
                        return null;
                    });
            invoke(pref, "setOnPreferenceClickListener", proxy);
        } catch (Throwable t) {
            Log.w(TAG, "setClickListener failed", t);
        }
    }

    private static Class<?> setterInterfaceType(Class<?> type, String setterName) {
        while (type != null) {
            for (Method m : type.getDeclaredMethods()) {
                if (setterName.equals(m.getName())
                        && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].isInterface()) {
                    return m.getParameterTypes()[0];
                }
            }
            type = type.getSuperclass();
        }
        return null;
    }

    static Object invoke(Object target, String methodName, Object... args) {
        if (target == null) return null;
        try {
            Class<?> cls = target.getClass();
            StringBuilder kb = new StringBuilder(cls.getName()).append('#').append(methodName).append('/').append(args.length);
            for (Object a : args) {
                kb.append(',').append(a != null ? a.getClass().getName() : "null");
            }
            String key = kb.toString();
            Method cached = METHOD_CACHE.get(key);
            if (cached == MISSING_METHOD) return null;
            if (cached != null) return cached.invoke(target, args);

            for (Method m : cls.getMethods()) {
                if (!m.getName().equals(methodName)) continue;
                Class<?>[] pt = m.getParameterTypes();
                if (pt.length != args.length) continue;
                if (argsMatch(pt, args)) {
                    METHOD_CACHE.putIfAbsent(key, m);
                    return m.invoke(target, args);
                }
            }
            for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    if (!m.getName().equals(methodName)) continue;
                    Class<?>[] pt = m.getParameterTypes();
                    if (pt.length != args.length) continue;
                    if (argsMatch(pt, args)) {
                        m.setAccessible(true);
                        METHOD_CACHE.putIfAbsent(key, m);
                        return m.invoke(target, args);
                    }
                }
            }
            METHOD_CACHE.putIfAbsent(key, MISSING_METHOD);
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean argsMatch(Class<?>[] pt, Object[] args) {
        for (int i = 0; i < pt.length; i++) {
            Object a = args[i];
            if (a == null) {
                if (pt[i].isPrimitive()) return false;
            } else if (pt[i] == boolean.class || pt[i] == Boolean.class) {
                if (!(a instanceof Boolean)) return false;
            } else if (pt[i] == int.class || pt[i] == Integer.class) {
                if (!(a instanceof Integer)) return false;
            } else if (!pt[i].isAssignableFrom(a.getClass())) {
                return false;
            }
        }
        return true;
    }
}
