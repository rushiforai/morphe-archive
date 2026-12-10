package app.template.extension.zalo.navigation;

import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import app.template.extension.zalo.buglog.ZenLog;

import java.lang.reflect.Method;
import java.util.WeakHashMap;

/**
 * Points the chat header's magnifier at Zalo's global search while the Liquid Glass look is on.
 *
 * <p>Zalo's own button opens the in-conversation search. Instead of replacing the listener (we cannot read it
 * back), this installs an on-touch hook that only swallows the tap when the global search really opened; every
 * other case falls through to Zalo's handler untouched.
 */
final class ChatHeaderSearch {
    private ChatHeaderSearch() { }

    private static final String GLOBAL_SEARCH = "com.zing.zalo.globalsearch.view.GlobalSearchViewV3";
    private static final WeakHashMap<View, Boolean> INSTALLED = new WeakHashMap<>();

    static void install(View header, View root) {
        View button = findSearchButton(header);
        if (button == null || INSTALLED.containsKey(button)) return;
        INSTALLED.put(button, Boolean.TRUE);
        ZenLog.i(app.template.extension.zalo.buglog.Patch.ZEN_NAVIGATION_BAR, "ChatHeaderSearch",
            "search button hooked: " + describe(button));
        button.setOnTouchListener((view, event) -> {
            if (event.getAction() != MotionEvent.ACTION_UP) return false;
            if (!ZenLiquidGlass.isActive(view.getContext())) return false;
            // Consume the tap only when the global search actually opened, so the native search still works
            // whenever the navigation call is unavailable.
            return openGlobalSearch(root != null ? root : header, view);
        });
    }

    /** Debug label used once when the button is hooked. */
    private static String describe(View view) {
        String name = "no-id";
        try {
            name = view.getResources().getResourceEntryName(view.getId());
        } catch (RuntimeException ignored) { }
        CharSequence description = view.getContentDescription();
        return view.getClass().getSimpleName() + " id=" + name
            + " desc=" + (description == null ? "-" : description);
    }

    /** Finds the magnifier in the action bar by resource name, then by content description. */
    private static View findSearchButton(View header) {
        if (header == null) return null;
        View byId = findByResourceName(header, "search");
        return byId != null ? byId : findByDescription(header);
    }

    private static View findByResourceName(View view, String needle) {
        if (view.getId() != View.NO_ID) {
            try {
                String name = view.getResources().getResourceEntryName(view.getId());
                if (name != null && name.toLowerCase(java.util.Locale.ROOT).contains(needle)) return view;
            } catch (RuntimeException ignored) { }
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findByResourceName(group.getChildAt(i), needle);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static View findByDescription(View view) {
        CharSequence description = view.getContentDescription();
        if (description != null) {
            String text = description.toString().toLowerCase(java.util.Locale.ROOT);
            if (text.contains("tìm") || text.contains("search")) return view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findByDescription(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** Opens Zalo's global search inside the current view stack; false when that is not possible. */
    static boolean openGlobalSearch(View root, View source) {
        Object manager = zViewManager(root);
        if (manager == null) manager = zViewManager(source);
        if (manager == null) return false;
        try {
            Class<?> destination = Class.forName(GLOBAL_SEARCH, false, manager.getClass().getClassLoader());
            for (Method method : manager.getClass().getMethods()) {
                if (!"R0".equals(method.getName())) continue;
                Class<?>[] types = method.getParameterTypes();
                if (types.length < 2 || types[0] != Class.class || types[1] != Bundle.class) continue;
                Object[] args = new Object[types.length];
                args[0] = destination;
                args[1] = new Bundle();
                for (int i = 2; i < types.length; i++) args[i] = fallback(types[i]);
                method.invoke(manager, args);
                return true;
            }
        } catch (Throwable failure) {
            ZenLog.swallowedOnce(app.template.extension.zalo.buglog.Patch.ZEN_NAVIGATION_BAR, "ChatHeaderSearch",
                "global search navigation failed", failure);
        }
        return false;
    }

    private static Object fallback(Class<?> type) {
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == boolean.class) return Boolean.TRUE;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        return null;
    }

    /** Zalo views expose their zview manager through W4()/V4(). */
    private static Object zViewManager(View view) {
        if (view == null) return null;
        for (String name : new String[]{"W4", "V4"}) {
            try {
                Object manager = view.getClass().getMethod(name).invoke(view);
                if (manager != null && manager.getClass().getName().equals("com.zing.zalo.zview.b")) return manager;
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
        return null;
    }
}
