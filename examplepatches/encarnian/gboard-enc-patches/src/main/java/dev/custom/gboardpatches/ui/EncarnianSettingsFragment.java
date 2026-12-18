package dev.custom.gboardpatches.ui;

import android.content.Context;
import com.google.android.libraries.inputmethod.preferencewidgets.CommonPreferenceFragment;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Native Gboard settings screen for all Encarnian Patches, hosted directly inside
 * Gboard's SettingsActivity via {@code android:fragment}.
 *
 * Because it subclasses {@link CommonPreferenceFragment} and uses no manifest activity or
 * hardcoded package name, it automatically inherits Gboard's Material You / dark mode UI,
 * back stack, and PreferenceDataStore, coexists cleanly beside other patch hubs, and is
 * 100% immune to Package Rename.
 *
 * At patch time, {@code GboardSettingsUiBridgePatch} replaces {@link #morpheScreenXmlResId()}
 * with the target build's exact obfuscated screen-ID method (e.g., {@code aD()} on 18.8.3,
 * {@code aB()} on 18.0.3).
 */
public class EncarnianSettingsFragment extends CommonPreferenceFragment {

    private static final String DEFAULT_SCREEN_NAME = "encarnian_patches_settings";

    public EncarnianSettingsFragment() {}

    protected String getScreenXmlName() {
        return DEFAULT_SCREEN_NAME;
    }

    @Override
    public int morpheScreenXmlResId() {
        return resolveScreenXmlId(this);
    }

    /**
     * Resolves this fragment's {@code R.xml.*} preference screen dynamically by name at runtime
     * so neither the patch nor the extension needs a hardcoded resource ID or package name.
     */
    public static int resolveScreenXmlId(Object fragmentInstance) {
        try {
            String screenName = DEFAULT_SCREEN_NAME;
            if (fragmentInstance instanceof EncarnianSettingsFragment) {
                String custom = ((EncarnianSettingsFragment) fragmentInstance).getScreenXmlName();
                if (custom != null && custom.length() > 0) {
                    screenName = custom;
                }
            }
            Context ctx = resolveContext(fragmentInstance);
            if (ctx != null && ctx.getResources() != null) {
                int id = ctx.getResources().getIdentifier(screenName, "xml", ctx.getPackageName());
                if (id != 0) return id;
            }
        } catch (Throwable ignored) {}
        return 0;
    }

    private static Context resolveContext(Object fragmentInstance) {
        Context appCtx = GlideTrailPreferences.resolveProcessContext();
        if (appCtx != null) return appCtx;

        if (fragmentInstance != null) {
            try {
                Method m = fragmentInstance.getClass().getMethod("getContext");
                Object res = m.invoke(fragmentInstance);
                if (res instanceof Context) {
                    Context ctx = (Context) res;
                    GlideTrailPreferences.rememberContext(ctx);
                    return ctx;
                }
            } catch (Throwable ignored) {}

            // Fallback for R8-obfuscated AndroidX Fragment.getContext(): scan 0-arg Context methods
            try {
                Class<?> cur = fragmentInstance.getClass();
                while (cur != null && cur != Object.class) {
                    for (Method m : cur.getDeclaredMethods()) {
                        if (m.getParameterTypes().length == 0 && Context.class.isAssignableFrom(m.getReturnType())) {
                            try {
                                m.setAccessible(true);
                                Object res = m.invoke(fragmentInstance);
                                if (res instanceof Context) {
                                    Context ctx = (Context) res;
                                    GlideTrailPreferences.rememberContext(ctx);
                                    return ctx;
                                }
                            } catch (Throwable ignored) {}
                        }
                    }
                    cur = cur.getSuperclass();
                }
            } catch (Throwable ignored) {}

            try {
                Class<?> cur = fragmentInstance.getClass();
                while (cur != null && cur != Object.class) {
                    for (Field f : cur.getDeclaredFields()) {
                        if (Context.class.isAssignableFrom(f.getType())) {
                            f.setAccessible(true);
                            Object val = f.get(fragmentInstance);
                            if (val instanceof Context) {
                                Context ctx = (Context) val;
                                GlideTrailPreferences.rememberContext(ctx);
                                return ctx;
                            }
                        }
                    }
                    cur = cur.getSuperclass();
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }
}
