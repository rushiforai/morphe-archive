package fr.josselinonduty.snapchat.ui;

import android.app.Activity;
import android.content.Context;
import android.util.Log;
import android.view.View;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Wraps the profile page's RecyclerView adapter (id 0x7f0b1561, class csf0) with the reflection-
 * loaded ProfileRowsAdapter so SnapTweaks rows are real RecyclerView items, not an overlay.
 * Snapshot 14.33.1.0 obfuscated RecyclerView API: T() = getAdapter(), D0(han0) = setAdapter().
 */
public final class ProfileRowsInjector {
    private static final String LOG = "SnapTweaksProfileRows";
    private static final int PROFILE_RV_ID = 0x7f0b1561;
    private static final Map<Object, Object> wrapped = new WeakHashMap<>(); // RecyclerView -> wrapper
    private static boolean logged;

    private ProfileRowsInjector() {}

    public static void scan(Activity activity, View root, boolean onProfile) {
        if (activity == null || root == null) return;
        try {
            int id = activity.getResources().getIdentifier("id_0x7f0b1561", "id", activity.getPackageName());
            if (id == 0) id = PROFILE_RV_ID;
            View rv = root.findViewById(id);
            if (rv == null) return;
            Object current = invoke(rv, "T");
            if (current == null) return;
            String curName = current.getClass().getName();
            boolean ours = "ProfileRowsAdapter".equals(curName);
            if (!onProfile) {
                if (ours) unwrap(rv, current);
                return;
            }
            if (ours) return;
            Object wrapper = wrap(current, activity);
            if (wrapper == null) return;
            Class<?> adapterClass = Class.forName("han0");
            rv.getClass().getMethod("D0", adapterClass).invoke(rv, wrapper);
            wrapped.put(rv, wrapper);
            if (!logged) {
                logged = true;
                Log.i(LOG, "profile adapter wrapped count=" + (ProfileRowsProvider.ROW_COUNT) + " original=" + curName);
            }
        } catch (Throwable t) {
            if (!logged) {
                logged = true;
                Log.w(LOG, "wrap failed: " + t);
            }
        }
    }

    private static Object wrap(Object original, Context context) throws Exception {
        Class<?> cls = Class.forName("ProfileRowsAdapter");
        return cls.getMethod("wrap", Object.class, Context.class).invoke(null, original, context);
    }

    private static void unwrap(View rv, Object wrapper) {
        try {
            Class<?> cls = Class.forName("ProfileRowsAdapter");
            Object original = cls.getMethod("unwrapOriginal", Object.class).invoke(null, wrapper);
            if (original != null) {
                rv.getClass().getMethod("D0", Class.forName("han0")).invoke(rv, original);
            }
            try {
                cls.getMethod("detach").invoke(wrapper);
            } catch (Throwable ignored) {
            }
            wrapped.remove(rv);
            Log.i(LOG, "profile adapter restored");
        } catch (Throwable ignored) {
        }
    }

    private static Object invoke(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
