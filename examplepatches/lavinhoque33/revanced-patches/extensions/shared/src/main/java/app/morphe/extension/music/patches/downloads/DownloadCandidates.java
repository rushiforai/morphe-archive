/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavinhoque33, 2026-11-28.
 * Written by lavinhoque33, 2026-11-11.
 */
package app.morphe.extension.music.patches.downloads;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;

import app.morphe.extension.shared.innertube.PlayerResponseOuterClass.Format;

/**
 * Lazy client search with ranking and the unused candidates retained for rejected-URL fallback. Every source is a
 * network request, so the search asks the stop signal before each one and ends as soon as it is true. A source is
 * asked only while no retained candidate that may be taken is the best one attainable.
 */
final class DownloadCandidates<T> {
    private final Iterator<List<T>> sources;
    private final Comparator<T> ranking;
    private final Predicate<T> best;
    private final Predicate<T> admissible;
    private final BooleanSupplier stopped;
    private final List<T> pending = new ArrayList<>();

    /**
     * @param ranking    orders candidates, the greatest is preferred and an earlier one wins a tie
     * @param best       whether no later source could offer a better candidate than this one
     * @param admissible whether a candidate may be taken now, asked afresh for every pick: one that may not stays
     *                   retained and is never the choice, so a smaller candidate can take its place
     */
    DownloadCandidates(Iterator<List<T>> sources, Comparator<T> ranking, Predicate<T> best,
                       Predicate<T> admissible, BooleanSupplier stopped) {
        this.sources = sources;
        this.ranking = ranking;
        this.best = best;
        this.admissible = admissible;
        this.stopped = stopped;
    }

    /** Ranks by the source-quality tier of an audio format; every candidate may be taken. */
    DownloadCandidates(Iterator<List<T>> sources, Function<T, Format> formatOf, DownloadQuality quality,
                       BooleanSupplier stopped) {
        this(sources, (left, right) -> DownloadFormats.compare(formatOf.apply(left), formatOf.apply(right), quality),
                candidate -> DownloadFormats.isTopChoice(formatOf.apply(candidate), quality), candidate -> true,
                stopped);
    }

    /** @return the next candidate, or null when there is none left or {@code stopped} is true */
    @Nullable
    T next() {
        while (true) {
            if (stopped.getAsBoolean()) return null;

            int choice = choice();
            if (choice >= 0 && (!sources.hasNext() || best.test(pending.get(choice)))) {
                // Null slots retain arrival order for equal choices without shifting or copying the remaining items.
                return pending.set(choice, null);
            }
            if (!sources.hasNext()) return null;

            pending.addAll(sources.next());
        }
    }

    /** The index of the best retained candidate that may be taken, or -1. */
    private int choice() {
        int choice = -1;
        for (int index = 0; index < pending.size(); index++) {
            T candidate = pending.get(index);
            if (candidate != null && admissible.test(candidate)
                    && (choice < 0 || ranking.compare(candidate, pending.get(choice)) > 0)) choice = index;
        }
        return choice;
    }
}
