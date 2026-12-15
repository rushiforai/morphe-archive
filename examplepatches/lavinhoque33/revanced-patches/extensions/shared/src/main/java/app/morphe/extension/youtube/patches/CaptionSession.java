/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CancellationException;
import java.util.concurrent.Executor;
import java.util.function.LongSupplier;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.utils.Logger;

/**
 * Keeps provider rows aligned to the source clock. Generated display cues are planned separately.
 */
final class CaptionSession {
    interface Translator {
        List<String> translate(String source, String target, List<String> texts) throws IOException;

        default List<String> translate(String source, String target, List<String> texts,
                                       BooleanSupplier active) throws IOException {
            return translate(source, target, texts);
        }

        @Nullable
        default String cached(String source, String target, String text) {
            return null;
        }
    }

    static final class Snapshot {
        final long start, end, firstKey, secondKey, refreshAt;
        final String primary, secondary;
        final boolean complete;

        Snapshot(StableCaptionBlockPolicy.Block cue, String primary, String secondary, boolean complete) {
            this(cue.start, cue.end, cue.start, cue.start, cue.end, primary, secondary, complete);
        }

        Snapshot(long start, long end, long firstKey, long secondKey, long refreshAt,
                 String primary, String secondary, boolean complete) {
            this.start = start;
            this.end = end;
            this.firstKey = firstKey;
            this.secondKey = secondKey;
            this.refreshAt = refreshAt;
            this.primary = primary;
            this.secondary = secondary;
            this.complete = complete;
        }
    }

    private static final byte STATUS_PENDING = 0;
    private static final byte STATUS_REQUESTED = 1;
    private static final byte STATUS_READY = 2;
    private static final byte STATUS_FAILED = 3;

    /**
     * Value of a language that failed permanently for a cue.
     */
    private static final String FAILED_OUTPUT = "";

    private static final int PRIMARY_SLOT = 0;
    private static final int SECONDARY_SLOT = 1;
    private static final int SLOT_COUNT = 2;

    private static final int CACHE_CAPACITY = 64;
    private static final byte MAX_ATTEMPTS = 3;
    private static final long RETRY_BASE_MS = 1000;
    private static final long SEEK_BACK_THRESHOLD_MS = 250;
    private static final long PREFETCH_MS = 30000;
    private static final float MAX_PREFETCH_SPEED = 4;

    final String sourceLanguage, primaryLanguage;
    @Nullable
    final String secondaryLanguage;
    final List<StableCaptionBlockPolicy.Block> source;
    final CaptionLayoutCache layouts = new CaptionLayoutCache();

    private final Translator translator;
    private final Executor worker;
    private final Runnable changed, failed;
    private final LongSupplier clock;
    private final boolean translatePrimary, translateSecondary;
    final boolean generated, nativeTranslated;
    private final boolean primaryGenerated, secondaryGenerated;
    private int displayVersion;
    private int plannedVersion = -1;
    private long plannedFrom, plannedUntil, plannedMediaEnd;
    @Nullable private Snapshot planned;
    @Nullable private CaptionDisplayPlan.Fit plannedFit;

    // Owned separately: a pending language must not delay or revise its ready sibling.
    @Nullable private CaptionDisplayPlan.Cue shownPrimary, shownSecondary;
    private long renderedThrough = -1;
    private int presentationEpoch;

    private final byte[] status, attempts;
    private final long[] retryAt;
    private final Map<Integer, String[]> ready = new LinkedHashMap<>(CACHE_CAPACITY, .75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, String[]> entry) {
            return size() > CACHE_CAPACITY;
        }
    };

    private float playbackRate = 1;
    private boolean active = true, running, failureReported;
    private long position, lastDisplayTime = Long.MIN_VALUE;
    private int lastIndex = -1;
    @Nullable
    private Snapshot displayed;

    /**
     * @param translatePrimary   If the primary language is translated.
     *                           False if an uploaded track of the language is shown instead.
     * @param translateSecondary If the secondary language is translated.
     */
    CaptionSession(List<StableCaptionBlockPolicy.Block> source, String sourceLanguage,
                   String primaryLanguage, @Nullable String secondaryLanguage, Translator translator,
                   Executor worker, Runnable changed, Runnable failed,
                   boolean translatePrimary, boolean translateSecondary) {
        this(source, sourceLanguage, primaryLanguage, secondaryLanguage, translator, worker,
                changed, failed, () -> System.nanoTime() / 1_000_000L, translatePrimary, translateSecondary,
                false, false);
    }

    CaptionSession(List<StableCaptionBlockPolicy.Block> source, String sourceLanguage,
                   String primaryLanguage, @Nullable String secondaryLanguage, Translator translator,
                   Executor worker, Runnable changed, Runnable failed,
                   boolean translatePrimary, boolean translateSecondary, boolean nativeTranslated) {
        this(source, sourceLanguage, primaryLanguage, secondaryLanguage, translator, worker,
                changed, failed, () -> System.nanoTime() / 1_000_000L, translatePrimary, translateSecondary,
                true, nativeTranslated);
    }

    CaptionSession(List<StableCaptionBlockPolicy.Block> source, String sourceLanguage,
                   String primaryLanguage, @Nullable String secondaryLanguage, Translator translator,
                   Executor worker, Runnable changed, Runnable failed) {
        this(source, sourceLanguage, primaryLanguage, secondaryLanguage, translator, worker,
                changed, failed, true, true);
    }

    CaptionSession(List<StableCaptionBlockPolicy.Block> source, String sourceLanguage,
                   String primaryLanguage, @Nullable String secondaryLanguage, Translator translator,
                   Executor worker, Runnable changed, Runnable failed, LongSupplier clock) {
        this(source, sourceLanguage, primaryLanguage, secondaryLanguage, translator, worker,
                changed, failed, clock, true, true, false, false);
    }

    private CaptionSession(List<StableCaptionBlockPolicy.Block> source, String sourceLanguage,
                           String primaryLanguage, @Nullable String secondaryLanguage, Translator translator,
                           Executor worker, Runnable changed, Runnable failed, LongSupplier clock,
                           boolean translatePrimary, boolean translateSecondary, boolean displayTranslations,
                           boolean nativeTranslated) {
        this.source = List.copyOf(source);
        this.nativeTranslated = nativeTranslated;
        boolean generatedSource = !source.isEmpty() && (source.get(0).generated || nativeTranslated);
        this.sourceLanguage = Objects.requireNonNull(sourceLanguage);
        this.primaryLanguage = Objects.requireNonNull(primaryLanguage);
        this.secondaryLanguage = primaryLanguage.equalsIgnoreCase(secondaryLanguage) ? null : secondaryLanguage;
        primaryGenerated = translatePrimary
                && (generatedSource || displayTranslations && !sourceLanguage.equalsIgnoreCase(primaryLanguage));
        secondaryGenerated = translateSecondary && this.secondaryLanguage != null
                && (generatedSource || displayTranslations && !sourceLanguage.equalsIgnoreCase(this.secondaryLanguage));
        generated = primaryGenerated || secondaryGenerated;
        this.translator = translator;
        this.worker = worker;
        this.changed = changed;
        this.failed = failed;
        this.clock = clock;
        this.translatePrimary = translatePrimary;
        this.translateSecondary = translateSecondary;
        status = new byte[source.size()];
        attempts = new byte[source.size()];
        retryAt = new long[source.size()];

        long previousEnd = -1;
        for (StableCaptionBlockPolicy.Block cue : source) {
            if (cue.start < previousEnd || cue.end <= cue.start) {
                throw new IllegalArgumentException("Invalid source clock");
            }
            previousEnd = cue.end;
        }
    }

    synchronized long playbackTime() {
        return position;
    }

    synchronized boolean isActive() {
        return active;
    }

    synchronized void invalidate() {
        active = false;
        ready.clear();
        displayed = null;
        planned = null;
    }

    void demand(long time) {
        demand(time, 1);
    }

    void demand(long time, float speed) {
        synchronized (this) {
            if (!active) return;

            // A user seek may recover transient failures. Ordinary frames never retry them.
            if (time < position - SEEK_BACK_THRESHOLD_MS) {
                for (int i = 0; i < status.length; i++) {
                    if (status[i] == STATUS_FAILED) {
                        displayVersion++;
                        status[i] = STATUS_PENDING;
                        attempts[i] = 0;
                        retryAt[i] = 0;
                    }
                }
            }
            position = time;
            playbackRate = Float.isFinite(speed) && speed > 0 ? speed : 1;

            if (running || !needsTranslation()) return;
            running = true;
        }
        worker.execute(this::pump);
    }

    private boolean needsTranslation() {
        return (translatePrimary && !primaryLanguage.equalsIgnoreCase(sourceLanguage))
                || (translateSecondary && secondaryLanguage != null
                && !secondaryLanguage.equalsIgnoreCase(sourceLanguage));
    }

    /**
     * @return The cues to translate next, marked as requested. Empty if there are none.
     */
    private List<Integer> nextBatch() {
        List<Integer> batch = new ArrayList<>();
        int first = Math.max(0, floorCue(position));
        if (first < source.size() && source.get(first).end <= position) first++;
        // A seek directly into a generated row can still need its predecessor for punctuation ownership.
        if (generated && first > 0 && first < source.size() && source.get(first).joinsPrevious
                && position >= source.get(first).start) first--;

        final long prefetchEnd = position + (long) (PREFETCH_MS * Math.min(MAX_PREFETCH_SPEED, Math.max(1, playbackRate)));
        // Never prefetch more blocks than can remain cached, or evictions requeue completed work.
        final int limit = Math.min(source.size(), first + CACHE_CAPACITY);
        for (int i = first; i < limit && batch.size() < CaptionBlockTranslator.MAX_BATCH_TEXTS; i++) {
            StableCaptionBlockPolicy.Block cue = source.get(i);
            if (cue.start > prefetchEnd) break;

            if (status[i] == STATUS_REQUESTED
                    || (status[i] == STATUS_READY && ready.get(i) != null)
                    || (status[i] == STATUS_FAILED
                    && (attempts[i] >= MAX_ATTEMPTS || clock.getAsLong() < retryAt[i]))) {
                continue;
            }

            // Planning fit hints must not suppress valid native text translations.
            if (cue.text.codePointCount(0, cue.text.length()) > StableCaptionBlockPolicy.MAX_BLOCK_CHARS) {
                status[i] = STATUS_FAILED;
                attempts[i] = MAX_ATTEMPTS;
                continue;
            }

            status[i] = STATUS_REQUESTED;
            batch.add(i);
        }
        return batch;
    }

    private List<String> translated(@Nullable String target, List<Integer> batch, int slot) throws IOException {
        if (target == null) return Collections.nCopies(batch.size(), "");

        List<String> result = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (int index : batch) {
            String value;
            synchronized (this) {
                String[] cached = ready.get(index);
                value = sourceLanguage.equalsIgnoreCase(target)
                        ? source.get(index).text
                        : cached == null ? null : cached[slot];
            }
            result.add(value);
            if (value == null) missing.add(translationText(source.get(index)));
        }
        if (missing.isEmpty()) return result;

        List<String> translated = translator.translate(sourceLanguage, target, missing, this::isActive);
        if (translated == null || translated.size() != missing.size()) {
            throw new CaptionBlockTranslator.Failure("Incomplete caption batch", 0, false);
        }
        int next = 0;
        for (int i = 0; i < result.size(); i++) {
            if (result.get(i) == null) {
                String value = translated.get(next++);
                result.set(i, value == null || value.isBlank() ? null : value);
            }
        }
        return result;
    }

    /**
     * Translates one language of a batch and stores the result.
     *
     * @return Minimum time to wait before retrying the batch.
     */
    private long translateSlot(List<Integer> batch, int slot) {
        List<String> output = null;
        long retryDelay = 0;
        try {
            output = translated(slot == PRIMARY_SLOT ? primaryLanguage : secondaryLanguage, batch, slot);
        } catch (CaptionBlockTranslator.Failure failure) {
            Logger.printInfo(() -> "Caption translation unavailable", failure);
            retryDelay = failure.retryAfterMs;
            if (!failure.retryable) {
                synchronized (this) {
                    for (int index : batch) {
                        String[] values = ready.computeIfAbsent(index, ignored -> new String[SLOT_COUNT]);
                        if (values[slot] == null) values[slot] = FAILED_OUTPUT;
                    }
                }
            }
        } catch (CancellationException ex) {
            Logger.printDebug(() -> "Caption translation cancelled");
        } catch (IOException ex) {
            Logger.printInfo(() -> "Caption translation failed", ex);
        } catch (RuntimeException ex) {
            Logger.printException(() -> "translateSlot failure", ex);
        }

        if (output != null) {
            synchronized (this) {
                displayVersion++;
                for (int i = 0; i < batch.size(); i++) {
                    if (output.get(i) != null) {
                        ready.computeIfAbsent(batch.get(i), ignored -> new String[SLOT_COUNT])[slot] = output.get(i);
                    }
                }
            }
        }
        return retryDelay;
    }

    /**
     * Updates the status of the cues of a translated batch.
     *
     * @return If this is the first failure of the session.
     */
    private synchronized boolean finishBatch(List<Integer> batch, long retryDelay) {
        boolean error = false;
        for (int index : batch) {
            String[] values = ready.get(index);
            final boolean missing = (translatePrimary && (values == null || values[PRIMARY_SLOT] == null))
                    || (translateSecondary && secondaryLanguage != null
                    && (values == null || values[SECONDARY_SLOT] == null));
            final boolean failedOutput = values != null && ((translatePrimary && FAILED_OUTPUT.equals(values[PRIMARY_SLOT]))
                    || (translateSecondary && secondaryLanguage != null && FAILED_OUTPUT.equals(values[SECONDARY_SLOT])));
            if (missing) {
                attempts[index]++;
                retryAt[index] = clock.getAsLong() + Math.max(retryDelay, RETRY_BASE_MS << (attempts[index] - 1));
            } else {
                attempts[index] = failedOutput ? MAX_ATTEMPTS : 0;
            }
            status[index] = missing || failedOutput ? STATUS_FAILED : STATUS_READY;
            error |= missing || failedOutput;
        }

        if (error) displayVersion++;
        final boolean firstFailure = error && !failureReported;
        failureReported |= error;
        return firstFailure;
    }

    private void pump() {
        while (true) {
            List<Integer> batch;
            synchronized (this) {
                batch = active ? nextBatch() : List.of();
                if (batch.isEmpty()) {
                    running = false;
                    return;
                }
            }

            long retryDelay = 0;
            for (int slot = 0; slot < SLOT_COUNT; slot++) {
                if (slot == PRIMARY_SLOT && !translatePrimary || slot == SECONDARY_SLOT && !translateSecondary) continue;
                retryDelay = Math.max(retryDelay, translateSlot(batch, slot));
                if (!isActive()) return;

                // One slow target must not hold an already translated language off screen.
                changed.run();
                if (!isActive()) return;
            }

            if (finishBatch(batch, retryDelay)) failed.run();
        }
    }

    @Nullable
    synchronized Snapshot snapshot(long time) {
        return snapshot(time, false);
    }

    /**
     * @return The cue to show at a time. Null if no cue is shown.
     */
    @Nullable
    synchronized Snapshot snapshot(long time, boolean paused) {
        if (!active) return null;
        if (generated) return generatedSnapshot(time, Long.MAX_VALUE, CaptionDisplayPlan.FALLBACK_FIT);

        int found = indexOfCue(time);
        if (found < 0) {
            lastIndex = -1;
            displayed = null;
            lastDisplayTime = time;
            return null;
        }

        StableCaptionBlockPolicy.Block cue = source.get(found);
        String[] output = ready.get(found);
        String first = !translatePrimary ? "" : primaryLanguage.equalsIgnoreCase(sourceLanguage)
                ? cue.text
                : output == null ? null : output[PRIMARY_SLOT];
        String second;
        if (!translateSecondary || secondaryLanguage == null) {
            second = "";
        } else if (secondaryLanguage.equalsIgnoreCase(sourceLanguage)) {
            second = cue.text;
        } else {
            second = output == null ? null : output[SECONDARY_SLOT];
        }
        if (first == null) first = translator.cached(sourceLanguage, primaryLanguage, translationText(cue));
        if (second == null && secondaryLanguage != null)
            second = translator.cached(sourceLanguage, secondaryLanguage, translationText(cue));
        boolean unavailable = translatePrimary && (FAILED_OUTPUT.equals(first) || (first == null && attempts[found] > 0));
        if (translatePrimary && FAILED_OUTPUT.equals(first)) first = null;
        if (translateSecondary && secondaryLanguage != null && FAILED_OUTPUT.equals(second)) second = null;

        // Do not briefly show another language while the requested translation is pending.
        Snapshot candidate = new Snapshot(cue, first == null ? (unavailable ? cue.text : "") : first,
                second == null ? "" : second, first != null && second != null);

        // Text does not change while it is being read, unless enough of the cue remains.
        final boolean seekBack = lastDisplayTime != Long.MIN_VALUE && time < lastDisplayTime - SEEK_BACK_THRESHOLD_MS;
        if (found != lastIndex || displayed == null || seekBack) {
            displayed = candidate;
        } else if (!displayed.complete
                && (paused || cue.end - time >= StableCaptionBlockPolicy.MIN_DURATION_MS * (double) playbackRate)
                && (!candidate.primary.equals(displayed.primary) || !candidate.secondary.equals(displayed.secondary))) {
            displayed = candidate;
        }
        lastIndex = found;
        lastDisplayTime = time;
        return displayed;
    }

    @Nullable
    synchronized Snapshot generatedSnapshot(long time, long mediaEnd, CaptionDisplayPlan.Fit fit) {
        if (!active || time >= mediaEnd) return null;
        if (plannedFit == fit && plannedVersion == displayVersion && plannedMediaEnd == mediaEnd
                && time >= plannedFrom && time < plannedUntil) return planned;

        planned = generatedAt(time, time, mediaEnd, fit, false, false);
        plannedFit = fit;
        plannedVersion = displayVersion;
        plannedMediaEnd = mediaEnd;
        plannedFrom = time;
        plannedUntil = planned == null ? time : planned.refreshAt;
        return planned;
    }

    long nextSourceStart(long time) {
        int next = floorCue(time) + 1;
        return next == source.size() ? Long.MAX_VALUE : source.get(next).start;
    }

    synchronized long renderTime(long sample) {
        return Math.max(sample, renderedThrough);
    }

    synchronized int presentationEpoch() {
        return presentationEpoch;
    }

    synchronized void advancePresentation(long sample) {
        renderedThrough = renderTime(sample);
    }

    synchronized void resetPresentation(long sample) {
        shownPrimary = shownSecondary = null;
        renderedThrough = sample;
        presentationEpoch++;
    }

    /** Native template lookup may see the committed plan, but it never takes ownership of text. */
    @Nullable
    synchronized Snapshot previewGenerated(long time, long mediaEnd, CaptionDisplayPlan.Fit fit) {
        return generatedAt(renderTime(time), time, mediaEnd, fit, true, false);
    }

    @Nullable
    synchronized Snapshot presentGenerated(long time, int epoch, long mediaEnd, CaptionDisplayPlan.Fit fit) {
        if (epoch != presentationEpoch) return null;
        advancePresentation(time);
        return generatedAt(renderedThrough, time, mediaEnd, fit, true, true);
    }

    @Nullable
    private Snapshot generatedAt(long time, long authoredTime, long mediaEnd, CaptionDisplayPlan.Fit fit,
                                 boolean presentation, boolean commit) {
        if (!active || time >= mediaEnd) return null;
        int index = floorCue(time);
        if (index < 0) return null;

        CaptionDisplayPlan.Cue first = translatePrimary
                ? primaryGenerated ? displayCue(index, time, primaryLanguage, PRIMARY_SLOT, fit, presentation, commit)
                        : authoredCue(authoredTime)
                : null;
        CaptionDisplayPlan.Cue second = translateSecondary && secondaryLanguage != null
                ? secondaryGenerated ? displayCue(index, time, secondaryLanguage, SECONDARY_SLOT, fit,
                        presentation, commit) : authoredCue(authoredTime)
                : null;
        long sourceStart = source.get(index).start;
        long firstKey = first == null ? sourceStart : first.start();
        long secondKey = second == null ? sourceStart : second.start();
        long firstEnd = first == null || first.end() <= (primaryGenerated ? time : authoredTime) ? -1 : first.end();
        long secondEnd = second == null || second.end() <= (secondaryGenerated ? time : authoredTime)
                ? -1 : second.end();
        long end = Math.min(mediaEnd, Math.min(firstEnd > time ? firstEnd : mediaEnd,
                secondEnd > time ? secondEnd : mediaEnd));

        long next = index + 1 < source.size() ? source.get(index + 1).start : Long.MAX_VALUE;
        long natural = source.get(index).naturalEnd;
        long refresh = Math.min(Math.min(end, next), natural > time ? natural : Long.MAX_VALUE);
        return firstEnd < 0 && secondEnd < 0 ? null
                : new Snapshot(Math.min(firstKey, secondKey), end, firstKey, secondKey, refresh,
                        firstEnd < 0 ? "" : first.text(), secondEnd < 0 ? "" : second.text(),
                        (first == null || first.complete()) && (second == null || second.complete()));
    }

    @Nullable
    private CaptionDisplayPlan.Cue authoredCue(long time) {
        int index = indexOfCue(time);
        if (index < 0) return null;
        StableCaptionBlockPolicy.Block cue = source.get(index);
        return new CaptionDisplayPlan.Cue(cue.start, cue.end, cue.text, true, index);
    }

    private CaptionDisplayPlan.Cue displayCue(int index, long time, String language, int slot,
                                             CaptionDisplayPlan.Fit fit, boolean presentation, boolean commit) {
        StableCaptionBlockPolicy.Block current = source.get(index);

        CaptionDisplayPlan.Cue shown = !presentation ? null : slot == PRIMARY_SLOT ? shownPrimary : shownSecondary;
        int firstUncommitted = shown == null ? 0 : shown.last() + 1;
        if (shown != null && (index < firstUncommitted || time < shown.end())) return shown;

        if (presentation && displayOutput(index, slot) == null) {
            if (shown != null && index == firstUncommitted && current.joinsPrevious) {
                long hold = Math.min(shown.end() + StableCaptionBlockPolicy.MAX_TAIL_MS,
                        Math.min(current.displayEnd, shown.start() + StableCaptionBlockPolicy.MAX_DISPLAY_MS));
                if (time < hold) return new CaptionDisplayPlan.Cue(shown.start(), hold, shown.text(), false,
                        shown.last());
            }
            return new CaptionDisplayPlan.Cue(current.start, current.displayEnd, "", false, index);
        }

        CaptionDisplayPlan.Cue candidate = new CaptionDisplayPlan(source, i -> displayOutput(i, slot),
                language, fit, firstUncommitted).at(index, time);
        if (commit && time < candidate.end() && !candidate.text().isEmpty()) {
            if (slot == PRIMARY_SLOT) shownPrimary = candidate;
            else shownSecondary = candidate;
        }
        return candidate;
    }

    boolean authoredPrimary() {
        return !primaryGenerated && primaryLanguage.equalsIgnoreCase(sourceLanguage);
    }

    boolean authoredSecondary() {
        return !secondaryGenerated && sourceLanguage.equalsIgnoreCase(secondaryLanguage);
    }

    @Nullable
    private String displayOutput(int index, int slot) {
        StableCaptionBlockPolicy.Block cue = source.get(index);
        String language = slot == PRIMARY_SLOT ? primaryLanguage : secondaryLanguage;
        if (sourceLanguage.equalsIgnoreCase(language)) return cue.text;

        String[] output = ready.get(index);
        String value = output == null ? null : output[slot];
        if (value == null) value = translator.cached(sourceLanguage, language, translationText(cue));
        if (slot == PRIMARY_SLOT && (FAILED_OUTPUT.equals(value) || value == null && attempts[index] >= MAX_ATTEMPTS))
            return cue.text;
        return value;
    }

    /**
     * @return The text of a cue as the translator reads it. The line breaks that the creator wrote are only a
     * layout, so a translation is made from the sentence on one line.
     */
    private static String translationText(StableCaptionBlockPolicy.Block cue) {
        return cue.text.indexOf('\n') < 0 ? cue.text : cue.text.replace('\n', ' ');
    }

    private int indexOfCue(long time) {
        int index = floorCue(time);
        return index >= 0 && time < source.get(index).end ? index : -1;
    }

    private int floorCue(long time) {
        int low = 0, high = source.size() - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            if (source.get(mid).start > time) high = mid - 1;
            else low = mid + 1;
        }
        return high;
    }
}
