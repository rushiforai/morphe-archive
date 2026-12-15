/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import java.util.List;
import java.util.function.IntFunction;

import static app.morphe.extension.youtube.patches.StableCaptionBlockPolicy.MAX_DISPLAY_MS;
import static app.morphe.extension.youtube.patches.StableCaptionBlockPolicy.MAX_TAIL_MS;
import static app.morphe.extension.youtube.patches.StableCaptionBlockPolicy.MIN_DISPLAY_MS;

/** Turns aligned, immutable provider rows into a separate per-language display plan. */
final class CaptionDisplayPlan {
    interface Fit {
        boolean fits(String text, boolean compact);
    }

    static final Fit FALLBACK_FIT = (text, compact) -> CaptionLineBreaker.fitsTwoLines(
            text, compact ? 16 : 42, compact ? CaptionLineBreaker::weightedWidth : (value, start, end) -> end - start);

    record Cue(long start, long end, String text, boolean complete, int last) {}

    private record Row(int first, int last, String text) {}
    private record Merge(String text, int priority) {}

    private final List<StableCaptionBlockPolicy.Block> source;
    private final IntFunction<String> output;
    private final boolean compact;
    private final Fit fit;
    private final int firstUncommitted;

    CaptionDisplayPlan(List<StableCaptionBlockPolicy.Block> source, IntFunction<String> output,
                       String language, Fit fit, int firstUncommitted) {
        this.source = source;
        this.firstUncommitted = firstUncommitted;
        this.output = output;
        compact = CaptionLineBreaker.compact(language);
        this.fit = fit;
    }

    Cue at(int index, long time) {
        StableCaptionBlockPolicy.Block current = source.get(index);
        String text = output.apply(index);
        boolean pending = text == null;
        if (pending && (index <= firstUncommitted || !current.joinsPrevious
                || time >= source.get(index - 1).displayEnd + MAX_TAIL_MS)) {
            return new Cue(current.start, current.displayEnd, "", false, index);
        }

        Row row = rowContaining(pending ? index - 1 : index, pending ? output.apply(index - 1) : text);
        if (row == null || row.text.isEmpty()) return new Cue(current.start, current.displayEnd, "", !pending, index);

        Row before = before(row), after = after(row);
        Merge left = merge(before, row), right = merge(row, after);
        // Local edge costs and a leftmost tie-break give both member rows the same result,
        // regardless of which source index was sampled. Two accepted pairs cannot overlap.
        if (left != null && (right == null || left.priority >= right.priority)) {
            Merge contender = merge(before(before), before);
            if (contender == null || left.priority > contender.priority) {
                row = new Row(before.first, row.last, left.text);
            }
        } else if (right != null) {
            Merge contender = merge(after, after(after));
            if (contender == null || right.priority >= contender.priority) {
                row = new Row(row.first, after.last, right.text);
            }
        }

        StableCaptionBlockPolicy.Block first = source.get(row.first), last = source.get(row.last);
        StableCaptionBlockPolicy.Block next = row.last + 1 < source.size() ? source.get(row.last + 1) : null;
        long longAtomEnd = first.longAtomEnd;
        for (int i = row.first + 1; i <= row.last; i++) longAtomEnd = Math.max(longAtomEnd, source.get(i).longAtomEnd);

        long end = StableCaptionBlockPolicy.displayEnd(first.start, last.naturalEnd,
                next == null ? Long.MAX_VALUE : next.start, next != null && next.joinsPrevious,
                last.hardClear, longAtomEnd);
        if (pending) {
            end = Math.min(end + MAX_TAIL_MS, Math.min(current.displayEnd, first.start + MAX_DISPLAY_MS));
        }
        if (time < end) return new Cue(first.start, end, row.text, !pending, row.last);
        return new Cue(current.start, pending ? current.displayEnd : end, "", !pending, index);
    }

    /** Finds the row that owns this text, following any number of punctuation-only rows backwards. */
    @Nullable
    private Row rowContaining(int index, @Nullable String raw) {
        if (raw == null || raw.isBlank()) return null;
        String text = displayText(raw);
        while (index > firstUncommitted && source.get(index).joinsPrevious
                && CaptionLineBreaker.closingPrefix(text) == text.length()) {
            String previous = output.apply(index - 1);
            if (previous == null || previous.isBlank()) break;
            index--;
            text = displayText(previous);
        }

        return rowStartingAt(index, text);
    }

    private Row rowStartingAt(int index, String text) {
        int prefix = CaptionLineBreaker.closingPrefix(text);
        if (prefix > 0 && source.get(index).joinsPrevious) {
            String previous = output.apply(index - 1);
            // The prefix either already belongs to the frozen preceding cue or arrived too late
            // to amend it. Never repeat it or show it as a leading punctuation-only fragment.
            if (index == firstUncommitted || previous != null && !previous.isBlank()) {
                text = text.substring(prefix).stripLeading();
            }
        }

        int last = index;
        StringBuilder attached = null;
        for (int i = index + 1; i < source.size() && source.get(i).joinsPrevious; i++) {
            String raw = output.apply(i);
            if (raw == null || raw.isBlank()) break;
            String next = displayText(raw);
            int length = CaptionLineBreaker.closingPrefix(next);
            if (length == 0) break;

            if (attached == null) attached = new StringBuilder(text);
            attached.append(next, 0, length);
            if (length < next.length()) break;
            last = i;
        }
        return new Row(index, last, attached == null ? text : attached.toString());
    }

    private static String displayText(String raw) {
        return CaptionLineBreaker.attachClosingMarks(raw.replace('\n', ' ').replace('\r', ' ').strip());
    }

    @Nullable
    private Row before(Row row) {
        int first = row.first;
        return first > firstUncommitted && source.get(first).joinsPrevious
                ? rowContaining(first - 1, output.apply(first - 1)) : null;
    }

    @Nullable
    private Row after(Row row) {
        int next = row.last + 1;
        return next < source.size() && source.get(next).joinsPrevious ? rowContaining(next, output.apply(next)) : null;
    }

    @Nullable
    private Merge merge(@Nullable Row a, @Nullable Row b) {
        if (a == null || b == null || a.text.isEmpty() || b.text.isEmpty()
                || source.get(b.last).naturalEnd - source.get(a.first).start > MAX_DISPLAY_MS) {
            return null;
        }
        int priority = 0;
        if (weak(a) && !CaptionLineBreaker.endsThought(a.text, compact)) priority++;
        if (weak(b) && CaptionLineBreaker.endsThought(b.text, compact)) priority++;
        if (priority == 0) return null;

        String joined = a.text + " " + b.text;
        return fit.fits(joined, compact) ? new Merge(joined, priority) : null;
    }

    private boolean weak(Row row) {
        return source.get(row.last).naturalEnd - source.get(row.first).start < MIN_DISPLAY_MS
                || CaptionLineBreaker.shortFragment(row.text, compact);
    }
}
