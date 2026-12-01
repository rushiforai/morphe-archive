package app.rvzo.extension.settings;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import java.lang.reflect.Proxy;

/** The "RVZO6 settings" row in X's sidebar. */
@SuppressWarnings("unused")
public final class RvzoDrawer {
    private static final String TAG = "RvzoDrawer";
    private static Object clickHandler;

    private RvzoDrawer() {
    }

    // The icon of the sidebar item that X is drawing now. Compose draws on the main thread.
    private static Object lastIcon;

    /** Called right after X looks up the icon of a sidebar item. */
    public static void noteIcon(Object icon) {
        lastIcon = icon;
    }

    /** True if the item that was just drawn has this icon. Clears the recorded icon. */
    public static boolean isLastIcon(Object icon) {
        boolean same = icon != null && lastIcon == icon;
        lastIcon = null;
        return same;
    }

    public static String title() {
        return "RVZO6 settings";
    }

    /**
     * A kotlin.jvm.functions.Function0 that opens the settings screen. It is built as a proxy at
     * runtime, so the extension does not need the Kotlin library at compile time. The same
     * instance is returned every time, so Compose sees a stable click handler.
     */
    public static synchronized Object clickHandler() {
        if (clickHandler != null) return clickHandler;
        try {
            Class<?> function0 = Class.forName("kotlin.jvm.functions.Function0");
            clickHandler = Proxy.newProxyInstance(
                    function0.getClassLoader(),
                    new Class<?>[]{function0},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "invoke":
                                openSettings();
                                return kotlinUnit();
                            case "equals":
                                return args != null && args.length == 1 && proxy == args[0];
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "toString":
                                return "RvzoDrawer.clickHandler";
                            default:
                                return null;
                        }
                    });
        } catch (Throwable t) {
            Log.e(TAG, "Could not create the click handler", t);
        }
        return clickHandler;
    }

    public static void openSettings() {
        try {
            Context context = RvzoSettings.context();
            if (context == null) return;
            Intent intent = new Intent(context, RvzoSettingsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Throwable t) {
            Log.e(TAG, "Could not open the settings screen", t);
        }
    }

    private static Object kotlinUnit() {
        // X renames kotlin.Unit.INSTANCE, so find the static field by its type.
        try {
            Class<?> unit = Class.forName("kotlin.Unit");
            for (java.lang.reflect.Field field : unit.getDeclaredFields()) {
                if (field.getType() == unit && java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    field.setAccessible(true);
                    return field.get(null);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
