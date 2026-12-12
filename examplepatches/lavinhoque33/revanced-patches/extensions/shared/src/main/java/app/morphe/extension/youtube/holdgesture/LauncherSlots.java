/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 */

package app.morphe.extension.youtube.holdgesture;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Picks what the launcher shows from the slot settings. No Android, so that the rule is testable.
 */
public final class LauncherSlots {
    /** The launcher is a fan, and a fan of fewer items is not worth opening. */
    static final int FEWEST = 3;
    static final int MOST = 5;

    private LauncherSlots() {
    }

    /**
     * @param slots     What each slot is set to, first slot first. Longer than {@link #MOST} is cut.
     * @param count     How many slots are in use, which is kept between {@link #FEWEST} and {@link #MOST}.
     * @param available Whether an action can run on this app.
     * @return The items of the launcher in the order of the slots, each action once, without the actions
     *         that cannot run. A slot with such an action stays empty, and so does a slot that repeats an
     *         action of an earlier slot. The launcher is off if this is empty.
     */
    public static <T> List<T> resolve(List<T> slots, int count, Predicate<T> available) {
        final int inUse = Math.min(Math.min(Math.max(count, FEWEST), MOST), slots.size());
        final List<T> items = new ArrayList<>(inUse);
        for (T action : slots.subList(0, inUse)) {
            if (action != null && available.test(action) && !items.contains(action)) {
                items.add(action);
            }
        }
        return items;
    }

    /**
     * The actions to offer for a slot of the settings: what is available, and what the slot is set to,
     * so that the list shows the current choice as picked even if it cannot run.
     */
    public static <T> List<T> choices(List<T> all, T current, Predicate<T> available) {
        final List<T> choices = new ArrayList<>(all.size());
        for (T action : all) {
            if (available.test(action) || action.equals(current)) {
                choices.add(action);
            }
        }
        return choices;
    }
}
