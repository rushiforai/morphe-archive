package app.czyeru.extension.tiktok.playlists;

import java.lang.reflect.Field;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Order of the videos in a collection. Plain Java, so it can be checked off the phone. */
final class CollectionVideoOrder {
    private CollectionVideoOrder() {
    }

    /** Sorts in place. Items without a video keep their place. */
    static void sort(List<Object> items, String mode) {
        Comparator<Object> order = order(mode);
        if (order == null) {
            return;
        }
        List<Integer> slots = new ArrayList<>();
        List<Object> videos = new ArrayList<>();
        Map<Object, Object> keys = new IdentityHashMap<>();
        for (int index = 0; index < items.size(); index++) {
            Object item = items.get(index);
            Object aweme = aweme(item);
            if (aid(aweme) != null) {
                slots.add(index);
                videos.add(item);
                // Read once, so every comparison of a sort sees the same value.
                keys.put(item, key(aweme, mode));
            }
        }
        // Stable, so equal videos keep TikTok's order.
        Collections.sort(videos, (first, second) -> order.compare(keys.get(first), keys.get(second)));
        for (int index = 0; index < slots.size(); index++) {
            items.set(slots.get(index), videos.get(index));
        }
    }

    private static Comparator<Object> order(String mode) {
        switch (mode) {
            case "oldest":
                return (first, second) -> Long.compare((Long) first, (Long) second);
            case "liked":
            case "longest":
                return (first, second) -> Long.compare((Long) second, (Long) first);
            case "creator":
                Collator collator = Collator.getInstance();
                collator.setStrength(Collator.SECONDARY);
                return (first, second) -> collator.compare((String) first, (String) second);
            default:
                return null;
        }
    }

    private static Object key(Object aweme, String mode) {
        switch (mode) {
            case "oldest":
                return number(call(aweme, "getCreateTime"));
            case "liked":
                return number(call(call(aweme, "getStatistics"), "getDiggCount"));
            case "longest":
                return number(call(call(aweme, "getVideo"), "getDuration"));
            default:
                Object name = call(call(aweme, "getAuthor"), "getNickname");
                return name instanceof String ? ((String) name).trim() : "";
        }
    }

    private static Long number(Object value) {
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }

    /** The video of a list item, or null. */
    static Object aweme(Object item) {
        if (item == null) {
            return null;
        }
        for (Field field : item.getClass().getDeclaredFields()) {
            if (field.getType().getName().endsWith(".Aweme")) {
                try {
                    field.setAccessible(true);
                    return field.get(item);
                } catch (Throwable ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    /** The video's id, or null for the empty video of a header row. */
    static String aid(Object aweme) {
        Object aid = call(aweme, "getAid");
        return aid instanceof String && !((String) aid).isEmpty() ? (String) aid : null;
    }

    private static Object call(Object target, String name) {
        try {
            return target == null ? null : target.getClass().getMethod(name).invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
