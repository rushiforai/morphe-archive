package app.voidhack.extension.applemusic.smartplaylist;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

final class SmartPlaylistPinPolicy {
    static final int MAX_PINS = 6;
    static final String PREFIX = "voidhack_smart:";

    private SmartPlaylistPinPolicy() {}

    static long syntheticPid(String ruleId) {
        long hash = 0xcbf29ce484222325L;
        for (byte b : ruleId.getBytes(StandardCharsets.UTF_8)) {
            hash ^= b & 0xff;
            hash *= 0x100000001b3L;
        }
        long value = hash & Long.MAX_VALUE;
        return value == 0 ? -1 : -value;
    }

    static String ruleIdFromPrefixed(String value) {
        return value != null && value.startsWith(PREFIX) && value.length() > PREFIX.length()
                ? value.substring(PREFIX.length()) : null;
    }

    static boolean canPinMore(int nativeCount, int localCount, boolean alreadyPinned) {
        return alreadyPinned || (long) nativeCount + localCount < MAX_PINS;
    }

    static List<String> extractLocalOrder(List<String> itemIds) {
        Set<String> order = new LinkedHashSet<>();
        for (String id : itemIds) {
            String local = ruleIdFromPrefixed(id);
            if (local != null) order.add(local);
        }
        return new ArrayList<>(order);
    }

    static boolean hasSameNativeSequence(List<String> original, List<String> current) {
        return nativeIds(original).equals(nativeIds(current));
    }

    private static List<String> nativeIds(List<String> ids) {
        List<String> result = new ArrayList<>();
        for (String id : ids) if (ruleIdFromPrefixed(id) == null) result.add(id);
        return result;
    }

    static <T> List<T> mergePinned(List<T> nativeItems, List<T> localItems, int maxPins) {
        List<T> result = new ArrayList<>(nativeItems);
        for (T item : localItems) {
            if (result.size() >= maxPins) break;
            result.add(item);
        }
        return result;
    }

    static <T> List<T> mergeWithLayout(List<T> incoming, List<T> local, List<String> layout,
                                       Function<T, String> itemId) {
        if (layout == null || layout.isEmpty()) return mergePinned(incoming, local, MAX_PINS);
        Map<String, T> byId = new LinkedHashMap<>();
        for (T item : incoming) byId.put("native:" + itemId.apply(item), item);
        for (T item : local) byId.put(PREFIX + ruleIdFromPrefixed(itemId.apply(item)), item);
        List<T> result = new ArrayList<>();
        for (String key : layout) {
            T item = byId.remove(key);
            if (item != null && result.size() < MAX_PINS) result.add(item);
        }
        for (T item : incoming) if (result.size() < MAX_PINS && byId.remove("native:" + itemId.apply(item)) != null) result.add(item);
        for (T item : local) if (result.size() < MAX_PINS && byId.remove(PREFIX + ruleIdFromPrefixed(itemId.apply(item))) != null) result.add(item);
        return result;
    }

    // Reserve space for all native pins even if a restore brought in more local pins than fit.
    static <T> List<T> mergeWithReorderedOrder(List<T> incoming, List<T> freshLocalByIdOrder,
                                               Function<T, String> itemId) {
        int nativeCount = 0;
        for (T item : incoming) if (ruleIdFromPrefixed(itemId.apply(item)) == null) nativeCount++;
        if (nativeCount == incoming.size()) return mergePinned(incoming, freshLocalByIdOrder, MAX_PINS);

        int available = MAX_PINS - nativeCount;
        Map<String, T> remaining = new LinkedHashMap<>();
        for (T item : freshLocalByIdOrder) remaining.put(itemId.apply(item), item);
        List<T> result = new ArrayList<>();
        for (T item : incoming) {
            String id = itemId.apply(item);
            if (ruleIdFromPrefixed(id) == null) {
                result.add(item);
            } else if (available > 0) {
                T fresh = remaining.remove(id);
                if (fresh != null) {
                    result.add(fresh);
                    available--;
                }
            }
        }
        return mergePinned(result, new ArrayList<>(remaining.values()), MAX_PINS);
    }

    // A store notification can come from the other screen. Keep this screen's native
    // positions while replacing its local slots in the newly saved order.
    static <T> List<T> refreshPinned(List<T> incoming, List<T> fresh, Function<T, String> itemId) {
        List<T> result = mergeWithReorderedOrder(incoming, fresh, itemId);
        int next = 0;
        for (int i = 0; i < result.size(); i++) {
            if (ruleIdFromPrefixed(itemId.apply(result.get(i))) != null) result.set(i, fresh.get(next++));
        }
        return result;
    }
}
