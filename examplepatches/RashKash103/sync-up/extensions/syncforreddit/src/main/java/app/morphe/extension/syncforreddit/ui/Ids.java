package app.morphe.extension.syncforreddit.ui;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Sync's resource ids by name, each looked up once.
 *
 * <p>Android finds a resource by name by searching the whole table's names, which costs far more
 * than anything done with the answer. Several of our listeners ask before every frame, and those
 * searches alone came to a tenth of the drawing thread's work while scrolling. An id never
 * changes while the app runs, so ask here rather than of {@code Resources.getIdentifier}.
 */
public final class Ids {
    private Ids() {}

    private static final Map<String, Integer> IDS = new ConcurrentHashMap<>();
    private static final Map<String, Integer> DRAWABLES = new ConcurrentHashMap<>();

    /** @return The id of the view of this name, or 0 where Sync has none. */
    public static int id(String name) {
        return of(IDS, ResourceType.ID, name);
    }

    /** @return The id of the drawable of this name, or 0 where Sync has none. */
    public static int drawable(String name) {
        return of(DRAWABLES, ResourceType.DRAWABLE, name);
    }

    private static final Map<Class<?>, String> CLASSES = new ConcurrentHashMap<>();

    /** @return The simple name of a thing's class, which Android works out afresh each time. */
    public static String className(Object of) {
        Class<?> type = of.getClass();
        String name = CLASSES.get(type);
        if (name == null) {
            name = type.getSimpleName();
            CLASSES.put(type, name);
        }
        return name;
    }

    private static int of(Map<String, Integer> known, ResourceType type, String name) {
        Integer id = known.get(name);
        if (id == null) {
            id = ResourceUtils.getIdentifier(type, name);
            // Asked before the app is up, nothing is found, which says nothing about later.
            if (id != 0 || Utils.getContext() != null) known.put(name, id);
        }
        return id;
    }
}
