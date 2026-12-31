package app.geniusboard.extension;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.Resources;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * The on/off button among Gboard's own toolbar and panel buttons, which Gboard calls access points. The user can move
 * it like any other button. Gboard's obfuscated names are resolved at patch time.
 */
public final class PanelButton {
    private static final String TAG = "GeniusBoard";
    private static final String ID = "geniusboard_ai";

    private static String[] names;
    private static Object onButton;
    private static Object offButton;
    private static Method notifier;

    private PanelButton() {}

    public static void init(String bindings) {
        String[] parts = bindings == null ? new String[0] : bindings.split("\\|");
        names = parts.length == 10 ? parts : null;
        if (names == null) Log.e(TAG, "Invalid panel bindings count: " + parts.length);
    }

    /** Gboard ignores buttons whose id is not in its list of known ids. */
    public static String[] addId(String[] ids) {
        if (ids == null) return null;
        String[] out = Arrays.copyOf(ids, ids.length + 1);
        out[ids.length] = ID;
        return out;
    }

    /** Adds the button, or updates it when it is there already. Main thread only. */
    static void show(Context ctx, boolean on, Runnable click) {
        if (names == null) return;
        try {
            if (notifier == null) build(ctx, click);
            notifier.invoke(null, on ? onButton : offButton, false, new int[]{0});
        } catch (Throwable t) {
            names = null;
            Log.e(TAG, "Failed to add the panel button", t);
        }
    }

    private static void build(Context ctx, Runnable click) throws ReflectiveOperationException {
        ClassLoader loader = ctx.getClassLoader();
        Class<?> buttonClass = Class.forName(names[0], false, loader);
        onButton = button(ctx, buttonClass, true, click);
        offButton = button(ctx, buttonClass, false, click);
        notifier = Class.forName(names[8], false, loader)
                .getDeclaredMethod(names[9], buttonClass, boolean.class, int[].class);
        notifier.setAccessible(true);
    }

    private static Object button(Context ctx, Class<?> buttonClass, boolean on, Runnable click)
            throws ReflectiveOperationException {
        Object builder = method(buttonClass, names[1]).invoke(null);
        Class<?> cls = builder.getClass();
        method(cls, names[2], String.class).invoke(builder, ID);
        method(cls, names[3], int.class).invoke(builder, icon(ctx, on ? ID : ID + "_off"));
        method(cls, names[4], Runnable.class).invoke(builder, click);
        if (on) method(cls, names[5], String.class, Object.class).invoke(builder, "highlighted", Boolean.TRUE);
        Field label = cls.getDeclaredField(names[7]);
        label.setAccessible(true);
        label.set(builder, on ? "AI on" : "AI off");
        return method(cls, names[6]).invoke(builder);
    }

    private static Method method(Class<?> cls, String name, Class<?>... params) throws NoSuchMethodException {
        Method m = cls.getDeclaredMethod(name, params);
        m.setAccessible(true);
        return m;
    }

    /** The side-by-side install changes the package name but not the one its resources are filed under. */
    @SuppressLint("DiscouragedApi")
    private static int icon(Context ctx, String name) {
        Resources res = ctx.getResources();
        ApplicationInfo app = ctx.getApplicationInfo();
        int id = app.icon == 0 ? 0 : res.getIdentifier(name, "drawable", res.getResourcePackageName(app.icon));
        return id != 0 ? id : res.getIdentifier(name, "drawable", ctx.getPackageName());
    }
}
