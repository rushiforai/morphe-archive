// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudStreamReposts.java
// Java / Android API 26+ / Filters track & playlist reposts out of legacy Feed and GraphQL Following feed
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.ui;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudStreamReposts {

    private static final String[] REPOST_FIELDS = {"apiTrackRepost", "apiPlaylistRepost"};
    private static final String[] PROMOTED_FIELDS = {"apiPromotedTrack", "apiPromotedPlaylist"};
    private static final String FOLLOWING_REPOST_CLASS = "ApiRepostedFeedItem";
    private static final String FOLLOWING_PROMOTED_CLASS = "ApiPromotedFeedItem";
    private static final Map<Class<?>, Field[]> FIELDS_CACHE = new ConcurrentHashMap<>();
    private static final Field[] EMPTY_FIELDS = new Field[0];

    private SoundCloudStreamReposts() {
    }

    public static Object hideReposts(Object collection) {
        boolean dropReposts = SoundCloudSettings.isActive("hide_feed_reposts");
        boolean dropPromoted = SoundCloudSettings.isActive("hide_feed_promoted");
        if (collection == null || (!dropReposts && !dropPromoted)) return collection;
        try {
            List<?> items = (List<?>) collection.getClass().getMethod("getCollection").invoke(collection);
            if (items == null) return collection;
            List<?> kept = filterList(items, item ->
                    (dropReposts && isLegacyRepost(item)) || (dropPromoted && isLegacyPromoted(item)));
            if (kept == items) return collection;
            return collection.getClass().getMethod("copyWithItems", List.class).invoke(collection, kept);
        } catch (Throwable t) {
            SoundCloudLogger.warn("StreamReposts.hideReposts failed", t);
            return collection;
        }
    }

    public static List<?> hideFollowingReposts(List<?> items) {
        boolean dropReposts = SoundCloudSettings.isActive("hide_feed_reposts");
        boolean dropPromoted = SoundCloudSettings.isActive("hide_feed_promoted");
        if (items == null || (!dropReposts && !dropPromoted)) return items;
        try {
            return filterList(items, item ->
                    (dropReposts && isFollowingRepost(item)) || (dropPromoted && isFollowingPromoted(item)));
        } catch (Throwable t) {
            SoundCloudLogger.warn("StreamReposts.hideFollowingReposts failed", t);
            return items;
        }
    }

    public static boolean isFollowingRepost(Object item) {
        return item != null && FOLLOWING_REPOST_CLASS.equals(item.getClass().getSimpleName());
    }

    public static boolean isFollowingPromoted(Object item) {
        return item != null && FOLLOWING_PROMOTED_CLASS.equals(item.getClass().getSimpleName());
    }

    public static boolean isLegacyPromoted(Object item) {
        if (item == null) return false;
        try {
            for (String name : PROMOTED_FIELDS) {
                Field f = findField(item.getClass(), name);
                if (f != null && f.get(item) != null) return true;
            }
        } catch (IllegalAccessException ignored) {
        }
        return false;
    }

    public static <T> List<T> filterList(List<T> items, Predicate<T> drop) {
        List<T> kept = null;
        for (int i = 0; i < items.size(); i++) {
            T item = items.get(i);
            boolean remove = item != null && drop.test(item);
            if (remove && kept == null) kept = new ArrayList<>(items.subList(0, i));
            if (!remove && kept != null) kept.add(item);
        }
        return kept == null ? items : kept;
    }

    private static boolean isLegacyRepost(Object item) {
        try {
            for (Field f : fieldsFor(item.getClass())) {
                if (f.get(item) != null) return true;
            }
        } catch (IllegalAccessException ignored) {
        }
        return false;
    }

    private static Field[] fieldsFor(Class<?> cls) {
        return FIELDS_CACHE.computeIfAbsent(cls, type -> {
            List<Field> found = new ArrayList<>(REPOST_FIELDS.length);
            for (String name : REPOST_FIELDS) {
                Field f = findField(type, name);
                if (f != null) found.add(f);
            }
            return found.isEmpty() ? EMPTY_FIELDS : found.toArray(new Field[0]);
        });
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}
