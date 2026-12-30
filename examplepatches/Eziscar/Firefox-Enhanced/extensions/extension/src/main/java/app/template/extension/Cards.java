package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns the address bar's suggestions into grouped cards, like the Google app: large corners
 * at the start and end of a group, small ones inside, and a thin gap between rows.
 */
public final class Cards {
    private Cards() {}

    private static final float OUTER = 24, INNER = 4;
    private static WeakReference<Activity> current = new WeakReference<>(null);
    /** Per suggestion: 1 if it starts its group, plus 2 if it ends it. */
    private static final IdentityHashMap<Object, Integer> PLACES = new IdentityHashMap<>();
    private static int next = 3;
    private static Method pad, shape, fill, clip;

    static void remember(Activity activity) {
        current = new WeakReference<>(activity);
    }

    /** "class#method" of Compose's padding, shape, background and clip. Set by the patch. */
    private static String spec() {
        return "";
    }

    /** The color of the cards in Firefox's menu: one small step up from its background. */
    static int color(Context context) {
        if (!Reflect.night(context)) return 0xFFFFFFFF;
        Activity activity = current.get();
        if (activity != null && Backdrop.secret(activity)) {
            int id = context.getResources().getIdentifier("fx_mobile_private_surface_container",
                    "color", context.getPackageName());
            if (id != 0) return context.getColor(id);
        }
        int back = FirefoxMods.surface(context);
        return Color.rgb(Math.min(255, Color.red(back) + 12),
                Math.min(255, Color.green(back) + 11), Math.min(255, Color.blue(back) + 14));
    }

    /** Called with the groups about to be listed. */
    public static void groups(Map<?, ?> groups) {
        PLACES.clear();
        for (Object group : groups.values()) {
            if (!(group instanceof List)) continue;
            List<?> rows = (List<?>) group;
            for (int i = 0; i < rows.size(); i++) {
                PLACES.put(rows.get(i), (i == 0 ? 1 : 0) + (i == rows.size() - 1 ? 2 : 0));
            }
        }
    }

    /** Called just before the row for this suggestion is built. */
    public static void next(Object suggestion) {
        Integer place = PLACES.get(suggestion);
        next = place == null ? 3 : place;
    }

    public static Object row(Object modifier) {
        boolean first = (next & 1) != 0, last = (next & 2) != 0;
        return card(modifier, first ? OUTER : INNER, last ? OUTER : INNER,
                first ? 4 : 1, last ? 4 : 1);
    }

    /** The "link you copied" bar is a card of its own. */
    public static Object bar(Object modifier) {
        return card(modifier, 28, 28, 4, 4);
    }

    private static Object card(Object modifier, float top, float bottom, float above,
            float below) {
        Activity activity = current.get();
        if (activity == null) return modifier;
        try {
            if (pad == null) load(modifier.getClass().getClassLoader());
            int color = color(activity);
            Object outline = shape.invoke(null, top, top, bottom, bottom, 0);
            Object made = pad.invoke(null, modifier, 12f, above, 12f, below);
            made = clip.invoke(null, made, outline);
            // Compose keeps an ordinary color in the upper half of a long.
            return fill.invoke(null, made, (long) color << 32, outline);
        } catch (Exception e) {
            android.util.Log.w("FirefoxMods", "Could not draw a suggestion card", e);
            return modifier;
        }
    }

    private static void load(ClassLoader loader) throws Exception {
        String[] names = spec().split(";");
        shape = method(loader, names[1], float.class, 5);
        fill = method(loader, names[2], long.class, 3);
        clip = method(loader, names[3], null, 2);
        pad = method(loader, names[0], float.class, 5);
    }

    /** A static method by name, argument count and the type of its second argument. */
    private static Method method(ClassLoader loader, String name, Class<?> second, int count)
            throws Exception {
        String[] parts = name.split("#");
        for (Method method : Class.forName(parts[0], false, loader).getDeclaredMethods()) {
            Class<?>[] types = method.getParameterTypes();
            if (!method.getName().equals(parts[1]) || types.length != count
                    || !Modifier.isStatic(method.getModifiers())
                    || (second != null && types[1] != second)
                    || (second == null && types[1].isPrimitive())) continue;
            method.setAccessible(true);
            return method;
        }
        throw new NoSuchMethodException(name);
    }
}
