package app.geminipatch.extension;

import android.content.Context;
import java.util.Locale;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Fill missing video picker tabs from the catalog's own per-card tags. No cache or RPC changes. */
public final class VideoGroups {
    private VideoGroups() {}

    public static Object adapt(Object catalog, Class<?> groupType, Context context) {
        if (catalog == null) return null;
        try {
            // The 17.72 async callback has no public Context.
            VideoText text = context == null ? new VideoText(Locale.getDefault()) : new VideoText(context);
            return withGroups(catalog, groupType, text);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) {
            // A new schema must not stop the existing picker from opening.
            return catalog;
        }
    }

    static Object withGroups(Object catalog, Class<?> groupType, VideoText text)
            throws ReflectiveOperationException {
        Class<?> type = catalog.getClass();
        if (field(type, "d").getInt(catalog) != 1 || !list(catalog, "j").isEmpty()) return catalog;
        List<?> cards = list(catalog, "c");
        if (cards.isEmpty()) return catalog;

        // Use exactly the same tag keys and card IDs as the native filter.
        Field tags = field(cards.get(0).getClass(), "k");
        Field id = field(cards.get(0).getClass(), "c");
        Map<String, Set<String>> byTag = new LinkedHashMap<>();
        for (Object card : cards) {
            String cardId = (String) id.get(card);
            if (cardId.isEmpty()) continue;
            for (Object value : (List<?>) tags.get(card)) {
                String key = (String) value;
                if (label(key, text) == null) continue;
                Set<String> ids = byTag.get(key);
                if (ids == null) {
                    ids = new LinkedHashSet<>();
                    byTag.put(key, ids);
                }
                ids.add(cardId);
            }
        }
        if (byTag.isEmpty()) return catalog;

        Object builder = type.getMethod("toBuilder").invoke(catalog);
        List<Object> groups = mutableList(instance(builder), "j");
        Object empty = field(groupType, "a").get(null);
        groups.add(group(empty, "all", text.all, null));
        for (Map.Entry<String, Set<String>> entry : byTag.entrySet()) {
            String key = entry.getKey();
            groups.add(group(empty, key, label(key, text), entry.getValue()));
        }
        return finish(builder);
    }

    private static String label(String key, VideoText text) {
        switch (key) {
            case "gif": return "GIFs";
            case "style": return text.style;
            case "celebration": return text.celebration;
            case "fun": return text.fun;
            case "creator": return text.creator;
            case "narrative": return text.narrative;
            default: return null;
        }
    }

    private static Object group(Object empty, String key, String title, Set<String> ids)
            throws ReflectiveOperationException {
        Object builder = empty.getClass().getMethod("toBuilder").invoke(empty);
        Object item = instance(builder);
        field(item.getClass(), "d").set(item, key);
        field(item.getClass(), "b").set(item, title);
        if (ids != null) mutableList(item, "c").addAll(ids);
        return finish(builder);
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        Field f = type.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static List<?> list(Object item, String name) throws ReflectiveOperationException {
        return (List<?>) field(item.getClass(), name).get(item);
    }

    // Work only on fresh protobuf builders, never on the cached message or shared empty lists.
    private static Object instance(Object builder) throws ReflectiveOperationException {
        for (Class<?> c = builder.getClass(); c != null; c = c.getSuperclass()) {
            try {
                return field(c, "instance").get(builder);
            } catch (NoSuchFieldException ignored) {
                // Generated builders can inherit instance from the protobuf base builder.
            }
        }
        throw new NoSuchFieldException("instance");
    }

    private static Object finish(Object builder) throws ReflectiveOperationException {
        return builder.getClass().getMethod("buildPartial").invoke(builder);
    }

    @SuppressWarnings("unchecked")
    private static List<Object> mutableList(Object item, String name) throws ReflectiveOperationException {
        Field f = field(item.getClass(), name);
        Method copy = item.getClass().getSuperclass().getDeclaredMethod("mutableCopy", f.getType());
        copy.setAccessible(true);
        List<Object> list = (List<Object>) copy.invoke(null, f.get(item));
        f.set(item, list);
        return list;
    }
}
