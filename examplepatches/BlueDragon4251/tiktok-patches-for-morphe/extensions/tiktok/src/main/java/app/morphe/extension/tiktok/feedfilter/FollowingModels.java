package app.morphe.extension.tiktok.feedfilter;

import com.ss.android.ugc.aweme.feed.model.Aweme;
import com.ss.android.ugc.aweme.follow.presenter.FollowFeedList;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;

/** Shared access for all Following passes. Calling getItems() here would re-enter its hook. */
final class FollowingModels {
    private static final Field ITEMS = find(FollowFeedList.class, List.class, "items", "mItems");
    private static volatile Wrapper wrapper;

    private FollowingModels() {}

    private static Field find(Class<?> owner, Class<?> type, String... names) {
        for (String name : names) {
            for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField(name);
                    if (Modifier.isStatic(f.getModifiers()) || !type.isAssignableFrom(f.getType())) continue;
                    f.setAccessible(true);
                    return f;
                } catch (NoSuchFieldException ignored) {
                    // Try a superclass or the other supported model.
                } catch (RuntimeException | LinkageError unavailable) {
                    return null;
                }
            }
        }
        return null;
    }

    private static Object read(Object owner, Field field) {
        if (owner == null || field == null) return null;
        try {
            return field.get(owner);
        } catch (IllegalAccessException | RuntimeException | LinkageError unavailable) {
            return null;
        }
    }

    static List<?> items(FollowFeedList batch) {
        return (List<?>) read(batch, ITEMS);
    }

    static boolean replace(FollowFeedList batch, List<?> previous, List<?> replacement) {
        if (ITEMS == null || items(batch) != previous) return false;
        try {
            ITEMS.set(batch, replacement);
            return true;
        } catch (IllegalAccessException | RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    private static final class Wrapper {
        final Class<?> type;
        final Field post;

        Wrapper(Class<?> type) {
            this.type = type;
            post = find(type, Aweme.class, "aweme", "mAweme", "awemeValue");
        }
    }

    static Aweme post(Object entry) {
        if (entry == null || entry instanceof Aweme) return (Aweme) entry;
        Wrapper accessor = wrapper;
        if (accessor == null || accessor.type != entry.getClass()) {
            wrapper = accessor = new Wrapper(entry.getClass());
        }
        return (Aweme) read(entry, accessor.post);
    }
}
