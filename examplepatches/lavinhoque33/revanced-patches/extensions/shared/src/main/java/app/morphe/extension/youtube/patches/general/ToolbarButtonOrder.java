/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-29.
 */

package app.morphe.extension.youtube.patches.general;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * The rules of the toolbar button order: how the setting is stored and how it is merged with the buttons
 * a toolbar really has. It has no view code, so the toolbar and the settings screen share one meaning.
 * <p>
 * The setting is a comma separated list of {@link ToolbarButton#getId() button ids}. It is empty until the
 * user edits the order, and then the toolbar is left exactly as YouTube and RVX built it.
 */
public final class ToolbarButtonOrder {

    private ToolbarButtonOrder() {
    }

    /**
     * Reads a stored order. Blank and repeated entries are dropped, ids are compared in lower case, and ids
     * this version does not know are kept so an order from another version stays valid.
     */
    public static List<String> parse(@Nullable String serialized) {
        if (serialized == null || serialized.trim().isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> ids = new LinkedHashSet<>();
        for (String value : serialized.split(",")) {
            String id = value.trim().toLowerCase(Locale.ROOT);
            if (!id.isEmpty()) {
                ids.add(id);
            }
        }
        return List.copyOf(ids);
    }

    public static String serialize(List<ToolbarButton> order) {
        StringBuilder serialized = new StringBuilder();
        for (ToolbarButton button : order) {
            if (serialized.length() > 0) {
                serialized.append(',');
            }
            serialized.append(button.getId());
        }
        return serialized.toString();
    }

    /**
     * The order the settings screen starts from: the default order with the saved order applied to it, as it
     * would be applied to a toolbar that has every button. A saved order that names every button is shown as is.
     */
    public static List<ToolbarButton> editorOrder(@Nullable String serialized) {
        return arrange(ToolbarButton.defaultOrder(), ToolbarButton::getId, parse(serialized));
    }

    /**
     * Arranges the children of a toolbar by the saved order.
     * <p>
     * Only the items whose id is in the saved order take part. They are sorted by their place in the saved order,
     * and they are put back into the slots those items had. Every other item is never moved: an item without
     * an id (a button this setting does not manage, or the overflow button), and an item whose id is not in the
     * saved order (a button added by a newer version). Ids in the saved order that the toolbar does not have are
     * ignored, so a button that is off on this page leaves no gap in the order. A button that is hidden but still
     * a child of the toolbar takes part like any other, and stays hidden because only positions change.
     * <p>
     * Sorting is stable, so two items with the same id keep their order, and arranging the result again
     * changes nothing.
     *
     * @param items      The items of the toolbar, in the order the toolbar has them.
     * @param idOf       The id of an item, or null for an item without one.
     * @param savedOrder The saved order, as {@link #parse(String) parsed}.
     * @return A new list with the items in their final order.
     */
    public static <T> List<T> arrange(List<T> items, Function<? super T, String> idOf, List<String> savedOrder) {
        if (savedOrder.isEmpty()) {
            return new ArrayList<>(items);
        }

        Map<String, Integer> rankById = new HashMap<>();
        for (String id : savedOrder) {
            rankById.putIfAbsent(id, rankById.size());
        }

        return arrangeByRank(items, item -> {
            String id = idOf.apply(item);
            return id == null ? null : rankById.get(id);
        });
    }

    /**
     * The rule of {@link #arrange} for items that already have a rank: the items with a rank are sorted by it
     * (stable) and put back into the slots those items had, and the items without a rank never move.
     *
     * @param rankOf The rank of an item, or null for an item that never moves.
     * @return A new list with the items in their final order.
     */
    public static <T> List<T> arrangeByRank(List<T> items, Function<? super T, Integer> rankOf) {
        List<T> arranged = new ArrayList<>(items);

        List<Integer> slots = new ArrayList<>();
        List<T> movable = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (rankOf.apply(items.get(i)) != null) {
                slots.add(i);
                movable.add(items.get(i));
            }
        }

        movable.sort(Comparator.comparing(rankOf::apply));
        for (int i = 0; i < slots.size(); i++) {
            arranged.set(slots.get(i), movable.get(i));
        }
        return arranged;
    }
}
