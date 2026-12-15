package app.morphe.extension.syncforreddit.ui.theme;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Asks Sync's palette, {@code gb.i}, what it would draw for one part of the theme.
 *
 * <p>Only a row of ours showing what "automatic" means asks this, so it is read by name rather
 * than through a stub of every method the palette has. The patch has already checked each name
 * is there, with the shape this expects, before anything is drawn.
 */
public final class Palette {
    private Palette() {}

    private static final Map<String, Method> found = new HashMap<>();

    public static synchronized int ask(String name, boolean dark) throws Exception {
        Method method = found.get(name);
        if (method == null) {
            method = Class.forName("gb.i").getMethod(name, boolean.class);
            found.put(name, method);
        }
        return (Integer) method.invoke(null, dark);
    }
}
