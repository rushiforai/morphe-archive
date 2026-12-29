package app.morphe.extension.swiftkey;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** Host-independent selection rules, including the native layout's two-item minimum. */
public final class ToolbarSelection {
    public static final int MORE = 16;
    private ToolbarSelection() {}

    public static List<Integer> parse(String value) {
        LinkedHashSet<Integer> result = new LinkedHashSet<>();
        for (String token : value.split(",")) {
            try {
                int id = Integer.parseInt(token.trim());
                if (id >= 0 && id != MORE) result.add(id);
            } catch (NumberFormatException ignored) { /* Discard damaged/obsolete entries. */ }
        }
        return new ArrayList<>(result);
    }

    public static String encode(List<Integer> ids) {
        StringBuilder result = new StringBuilder();
        for (int id : new LinkedHashSet<>(ids)) {
            if (id < 0 || id == MORE) continue;
            if (result.length() > 0) result.append(',');
            result.append(id);
        }
        return result.toString();
    }

    public static <T> ArrayList<T> choose(Map<Integer, T> available, List<Integer> requested, int capacity) {
        ArrayList<T> result = new ArrayList<>();
        int dynamicCapacity = Math.max(1, capacity - (available.containsKey(MORE) ? 1 : 0));
        for (int id : new LinkedHashSet<>(requested)) {
            if (id != MORE && available.containsKey(id) && result.size() < dynamicCapacity) {
                result.add(available.get(id));
            }
        }
        // A selected feature may be unavailable for the current field or app state.
        if (result.isEmpty()) {
            if (available.containsKey(0)) result.add(available.get(0));
            else for (int id : available.keySet()) {
                if (id != MORE) { result.add(available.get(id)); break; }
            }
        }
        if (available.containsKey(MORE)) result.add(available.get(MORE));
        return result;
    }

    /** Partitioned toolbar state matching SwiftKey's (dynamic, fixed, overflow) lists. */
    public static final class Split<T> {
        public final ArrayList<T> dynamic;
        public final ArrayList<T> fixed;
        public final ArrayList<T> overflow;

        Split(ArrayList<T> dynamic, ArrayList<T> fixed, ArrayList<T> overflow) {
            this.dynamic = dynamic;
            this.fixed = fixed;
            this.overflow = overflow;
        }
    }

    /**
     * Builds (dynamic, fixed, overflow) so selected items that exceed {@code capacity}
     * appear first in the overflow ("More") menu, followed by every other available item.
     */
    public static <T> Split<T> split(Map<Integer, T> available, List<Integer> requested, int capacity) {
        return split(available, requested, capacity, false);
    }

    /**
     * Builds (dynamic, fixed, overflow). When {@code overflowOnlySelected} is true, unchecked
     * items are omitted from "More", keeping only overflowed selected items plus Settings (id 0)
     * as a safety fallback if it is not already on the visible bar.
     */
    public static <T> Split<T> split(
            Map<Integer, T> available,
            List<Integer> requested,
            int capacity,
            boolean overflowOnlySelected
    ) {
        ArrayList<T> dynamic = new ArrayList<>();
        ArrayList<T> fixed = new ArrayList<>();
        ArrayList<T> overflow = new ArrayList<>();
        LinkedHashSet<Integer> visibleIds = new LinkedHashSet<>();
        LinkedHashSet<Integer> overflowIds = new LinkedHashSet<>();

        boolean hasMore = available.containsKey(MORE);
        int dynamicCapacity = Math.max(1, capacity - (hasMore ? 1 : 0));
        LinkedHashSet<Integer> uniqueRequested = new LinkedHashSet<>(requested);

        for (int id : uniqueRequested) {
            if (id != MORE && available.containsKey(id) && dynamic.size() < dynamicCapacity) {
                dynamic.add(available.get(id));
                visibleIds.add(id);
            }
        }
        // A selected feature may be unavailable for the current field or app state.
        if (dynamic.isEmpty()) {
            if (available.containsKey(0)) {
                dynamic.add(available.get(0));
                visibleIds.add(0);
            } else {
                for (Map.Entry<Integer, T> entry : available.entrySet()) {
                    int id = entry.getKey();
                    if (id != MORE) {
                        dynamic.add(entry.getValue());
                        visibleIds.add(id);
                        break;
                    }
                }
            }
        }
        if (hasMore) {
            fixed.add(available.get(MORE));
        }
        // Overflowed selected items go first in the user's chosen order.
        for (int id : uniqueRequested) {
            if (id != MORE && available.containsKey(id) && !visibleIds.contains(id) && overflowIds.add(id)) {
                overflow.add(available.get(id));
            }
        }
        if (overflowOnlySelected) {
            // Keep Settings (id 0) reachable in "More" if it isn't already on the visible bar.
            if (available.containsKey(0) && !visibleIds.contains(0) && overflowIds.add(0)) {
                overflow.add(available.get(0));
            }
        } else {
            // Keep all remaining stock/mod items reachable in "More" without duplicates.
            for (Map.Entry<Integer, T> entry : available.entrySet()) {
                int id = entry.getKey();
                if (id != MORE && !visibleIds.contains(id) && overflowIds.add(id)) {
                    overflow.add(entry.getValue());
                }
            }
        }
        return new Split<>(dynamic, fixed, overflow);
    }
}
