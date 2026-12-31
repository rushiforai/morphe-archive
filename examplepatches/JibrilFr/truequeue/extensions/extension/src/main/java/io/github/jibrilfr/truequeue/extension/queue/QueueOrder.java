package io.github.jibrilfr.truequeue.extension.queue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Computes the order the list of the app should have, and the moves that lead to it. */
public final class QueueOrder {

    /**
     * One entry to move in the list of the app.
     *
     * @param from The index of the entry.
     * @param to   The index of the entry once it moved.
     */
    public record Move(int from, int to) {
    }

    private QueueOrder() {
    }

    /**
     * @param list    The entries of the app.
     * @param current The index of the playing entry, or -1.
     * @param mine    The entries of the user, in the order they play.
     * @return The entries of the app, with the ones of the user right after the playing one. The others keep their order.
     */
    public static List<Long> arrange(List<Long> list, int current, List<Long> mine) {
        Set<Long> known = new HashSet<>(list);
        // The playing entry never moves, or the app would lose its place.
        if (current >= 0 && current < list.size()) known.remove(list.get(current));

        List<Long> next = new ArrayList<>();
        for (Long id : mine) {
            if (known.remove(id)) next.add(id);
        }

        Set<Long> moved = new HashSet<>(next);
        List<Long> arranged = new ArrayList<>(list.size());
        if (current < 0) arranged.addAll(next);
        for (int index = 0; index < list.size(); index++) {
            Long id = list.get(index);
            if (!moved.contains(id)) arranged.add(id);
            if (index == current) arranged.addAll(next);
        }
        return arranged;
    }

    /**
     * Finds the entries the list should not have. When shuffle is turned off, the app can bring back entries that were
     * removed, even next to a copy of themselves.
     *
     * @param list    The entries of the app.
     * @param current The index of the playing entry, or -1.
     * @param cleared The entries the user does not want anymore.
     * @return The indexes of the entries to remove, from the last one to the first one.
     */
    public static List<Integer> unwanted(List<Long> list, int current, Set<Long> cleared) {
        Set<Long> known = new HashSet<>();
        if (current >= 0 && current < list.size()) known.add(list.get(current));

        List<Integer> indexes = new ArrayList<>();
        for (int index = 0; index < list.size(); index++) {
            if (index == current) continue;
            Long id = list.get(index);
            if (cleared.contains(id) || !known.add(id)) indexes.add(0, index);
        }
        return indexes;
    }

    /** @return The entries after the playing one that are not the user's. */
    public static List<Long> rest(List<Long> list, int current, Collection<Long> mine) {
        List<Long> rest = new ArrayList<>(list.subList(current + 1, list.size()));
        rest.removeAll(new HashSet<>(mine));
        return rest;
    }

    /**
     * Tells why entries of the user are missing. The app replaces its list when it starts another playlist, or only
     * removes the entries that cannot play anymore, such as a download that was deleted.
     *
     * @param rest The rest of the playlist before.
     * @param list The entries of the app now.
     */
    public static boolean wasReplaced(List<Long> rest, List<Long> list) {
        return rest.isEmpty() || !new HashSet<>(list).containsAll(rest);
    }

    /**
     * @param from The entries in their present order.
     * @param to   The same entries in the wanted order.
     * @return The moves to make one after the other. The entries that are already in order do not move.
     */
    public static List<Move> moves(List<Long> from, List<Long> to) {
        if (from.size() != to.size() || !new HashSet<>(from).equals(new HashSet<>(to))) {
            throw new IllegalArgumentException("The two orders do not have the same entries");
        }

        List<Long> work = new ArrayList<>(from);
        List<Move> moves = new ArrayList<>();
        for (int target = 0; target < to.size(); target++) {
            Long wanted = to.get(target);
            if (work.get(target).equals(wanted)) continue;

            // An entry that is only in the way goes to its own place, instead of moving all the entries after it.
            Long blocking = work.get(target);
            int blockingTarget = to.indexOf(blocking);
            if (work.get(target + 1).equals(wanted)) {
                work.add(blockingTarget, work.remove(target));
                moves.add(new Move(target, blockingTarget));
                target--;
                continue;
            }

            int index = work.indexOf(wanted);
            work.add(target, work.remove(index));
            moves.add(new Move(index, target));
        }
        return moves;
    }
}
