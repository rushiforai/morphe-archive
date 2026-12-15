/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/4149
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavinhoque33, 2026-12-11
 * Modified by lavin33, 2026-12-04
 */
package app.morphe.extension.youtube.patches;

import android.graphics.text.LineBreaker;
import android.os.Build;
import android.text.Layout;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.View;

import android.annotation.SuppressLint;
import androidx.annotation.Nullable;

import org.w3c.dom.Document;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CancellationException;
import java.util.function.BiFunction;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.VideoInformation;
import app.morphe.extension.youtube.shared.VideoState;

/**
 * Native source timing and paint, with complete immutable text between block boundaries.
 * Does nothing unless stable caption blocks or a secondary caption language are enabled.
 */
@SuppressWarnings("unused")
public final class StableCaptionBlocks {
    private static final ThreadLocal<State> parsing = new ThreadLocal<>();
    private static final Object FIXED_PARAGRAPH = new Object();
    private static final Object AUTHORED_PARAGRAPH = new Object();
    private static final String GENERATED_CARRIER = "\u2060"; // Non-empty to the player, but has no visible glyph.
    private static final float MIN_GENERATED_TEXT_SCALE = .8f;

    /**
     * Block rendering is supported on Android 10 and later. Both settings require a restart.
     */
    private static final boolean ENABLED = isPatchIncluded()
            && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
            && (Settings.STABLE_CAPTION_BLOCKS.get()
            || AutoTranslateCaptionsPatch.translationLanguage(Settings.SECONDARY_CAPTION_LANGUAGE.get()) != null);

    /**
     * Number of block plans kept, for the inner, outer portrait and outer landscape displays.
     * Plans are kept across recreating the native views.
     */
    private static final int MAX_READY_PLANS = 3;

    private StableCaptionBlocks() {}

    private static boolean isPatchIncluded() {
        return false; // Modified during patching.
    }

    static boolean isEnabled() {
        return ENABLED;
    }

    public interface Timeline {
        // Methods are added during patching.
        List<?> patch_getOriginalCaptions(long time);

        @Nullable
        State patch_getBlockState();

        void patch_setBlockState(State state);

        Timeline patch_mergeWith(Timeline other);

        List<Long> patch_getCaptionEventTimes();
    }

    public interface Cue {
        int patch_getCaptionId();

        boolean patch_isCaptionVisible();

        // Methods are added during patching.
        CharSequence patch_getOriginalCaptionVisible();

        CharSequence patch_getOriginalCaptionFull();

        Frame patch_getBlockFrame();

        Object patch_copyBlockFrame(Frame frame);
    }

    public interface Window {
        // Methods are added during patching.
        Object patch_getCaptionCue();

        Object patch_getCaptionMeasureRow();

        int patch_getCaptionBackgroundColor();

        List<CharSequence> patch_getFullCaptionLines();

        List<CharSequence> patch_getVisibleCaptionLines();

        void patch_setCaptionMeasuredSize(int width, int height);
    }

    public interface Row {
        // Methods are added during patching.
        void patch_setCaptionText(CharSequence text);

        StaticLayout patch_getCaptionLayout();
    }

    public static final class Frame {
        final State state;
        final long time, key;
        final boolean nativeStyle;
        private final int language;
        private final int presentationEpoch;
        private final boolean generated;

        Frame(State state, long time, long key) {
            this(state, time, key, -1, false);
        }

        Frame(State state, long time, long key, int language, boolean nativeStyle) {
            this.state = state;
            this.time = time;
            this.key = key;
            this.language = language;
            this.nativeStyle = nativeStyle;
            CaptionSession session = state.translation;
            generated = !nativeStyle && session != null && session.generated;
            presentationEpoch = generated ? session.presentationEpoch() : 0;
        }

        /** Capture stays active in native mode so the bilingual toggle can reuse this timeline. */
        public boolean usesBlockLayout() {
            return !nativeStyle && StableCaptionBlocks.usesBlockLayout(state);
        }

        /** Injection point: native styled windows need a separate id for each language. */
        public int captionId(int original) {
            if (state.nativePair == null) return generated ? -2 : original;
            return nativeStyle ? (int) key : language == 1 ? -1 : -2;
        }

        boolean secondaryNativeCaption() {
            return state.nativePair != null && language == 1;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Frame f && f.state == state && f.key == key
                    && f.language == language && f.nativeStyle == nativeStyle
                    && f.presentationEpoch == presentationEpoch;
        }

        @Override
        public int hashCode() {
            int hash = 31 * System.identityHashCode(state) + Long.hashCode(key);
            hash = 31 * hash + language;
            hash = 31 * hash + Boolean.hashCode(nativeStyle);
            return 31 * hash + presentationEpoch;
        }
    }

    static boolean usesBlockLayout(State state) {
        CaptionSession session = state.translation;
        return CaptionTracks.dualCaptionEnabled()
                || (state.automatic || session != null && session.nativeTranslated) && Settings.STABLE_CAPTION_BLOCKS.get()
                // Preserve the primary while the native translated track is being selected.
                || (session != null && !session.primaryLanguage.equals(session.sourceLanguage));
    }

    public static final class State {
        final boolean automatic;
        @Nullable NativeCaptionPair nativePair;
        boolean nativeSource;
        @Nullable
        volatile StableCaptionBlockPolicy policy;
        @Nullable
        volatile CaptionSession translation;
        @Nullable
        CaptionTracks.Captured captured;
        private final Map<View, Cache> caches = new WeakHashMap<>();
        volatile long refreshSourceAt = Long.MAX_VALUE;
        @Nullable CaptionDisplayPlan.Fit measuredFit;
        private final List<Cache> ready = new ArrayList<>();

        State(boolean automatic) {
            this.automatic = automatic;
        }

        @Nullable
        CaptionSession generatedSession() {
            CaptionSession session = translation;
            return session != null && session.generated && session.isActive() ? session : null;
        }
    }

    private static final class Cache {
        final int width;
        final TextPaint paint;
        final StableCaptionBlockPolicy policy;
        final CaptionDisplayPlan.Fit displayFit;
        volatile List<StableCaptionBlockPolicy.Block> blocks;
        volatile boolean cancelled;
        StableCaptionBlockPolicy.Block last;
        CharSequence text;
        List<CharSequence> nativeFull, nativeVisible;

        Cache(int width, TextPaint paint, State state) {
            this.policy = state.policy;
            this.width = width;
            this.paint = new TextPaint();
            this.paint.set(paint);
            float available = Math.max(1, width - DualCaptionOverlay.horizontalPadding());
            displayFit = (text, compact) -> CaptionLineBreaker.fitsTwoLines(text, available, this.paint::measureText);
        }

        boolean matches(StaticLayout probe) {
            return width == probe.getWidth() && paint.equalsForTextMeasurement(probe.getPaint());
        }

        boolean matches(Cache other) {
            return width == other.width && paint.equalsForTextMeasurement(other.paint);
        }

        StaticLayout layout(String text) {
            if (cancelled) throw new CancellationException();
            return blockLayout(text, paint, width).setIncludePad(true).build();
        }
    }

    /**
     * Called before a caption track is parsed.
     */
    static void setAutomaticTrack(boolean automatic) {
        if (!ENABLED) return;
        parsing.remove();
        if (CaptionTracks.observing() || automatic) {
            parsing.set(new State(automatic));
        }
    }

    static boolean isCapturing() {
        return parsing.get() != null;
    }

    static void capture(@Nullable Document document) {
        try {
            State state = parsing.get();
            if (state != null && state.automatic) {
                state.policy = StableCaptionBlockPolicy.parse(document);
            }
            CaptionTracks.observe(document, state);
        } catch (Exception ex) {
            // A caption file that cannot be captured uses the native captions.
            Logger.printException(() -> "capture failure", ex);
        }
    }

    static void refreshTranslation(State state, CaptionSession session) {
        if (state.translation != session || !session.isActive()) return;
        requestLayout(state);
    }

    static void requestLayout(State state) {
        for (View view : new ArrayList<>(state.caches.keySet())) {
            if (view != null) view.requestLayout();
        }
    }

    /**
     * Injection point.
     * Called at the end of the caption timeline constructor.
     */
    @Nullable
    public static State takeState() {
        if (!ENABLED) return null;
        State state = parsing.get();
        parsing.remove();
        return state != null && state.policy != null ? state : null;
    }

    /** Native player stages recreate cues, but retain their styled full-text sequence. */
    public static CharSequence carryFrame(@Nullable CharSequence text, @Nullable Frame frame) {
        //noinspection SizeReplaceableByIsEmpty
        if (frame == null) return text;
        if (!frame.generated && (text == null || text.length() == 0)) return text;
        SpannableStringBuilder copy = new SpannableStringBuilder(frame.generated ? GENERATED_CARRIER : text);
        for (Frame previous : copy.getSpans(0, copy.length(), Frame.class))
            copy.removeSpan(previous);
        copy.setSpan(frame, 0, copy.length(), Spanned.SPAN_INCLUSIVE_INCLUSIVE);
        return copy;
    }

    @Nullable
    public static Frame frameOf(@Nullable CharSequence text) {
        //noinspection SizeReplaceableByIsEmpty
        if (!(text instanceof Spanned spanned) || text.length() == 0) return null;
        Frame[] frames = spanned.getSpans(0, text.length(), Frame.class);
        return frames.length == 1 ? frames[0] : null;
    }

    /**
     * Injection point.
     * Called instead of the caption sampler, if the timeline has a block state.
     */
    public static List<?> present(Timeline timeline, long time) {
        List<?> original = timeline.patch_getOriginalCaptions(time);
        State state = timeline.patch_getBlockState();
        boolean generated = state != null && state.generatedSession() != null;
        try {
            if (state != null && state.nativePair != null) {
                if (!CaptionTracks.isCurrentNativePair(state.nativePair)) return Collections.emptyList();
                if (state.translation != null && !state.translation.isActive()) CaptionTracks.restoreTranslation(state);
                demand(state, time);
                return state.nativePair.at(time, state);
            }
            if (state == null || state.nativeSource && !usesBlockLayout(state)) return original;
            if (state.translation != null && !state.translation.isActive()
                    && !CaptionTracks.restoreTranslation(state)) return Collections.emptyList();
            generated = state.generatedSession() != null;
            if (generated) return usesBlockLayout(state) ? presentGenerated(timeline, state, original, time) : original;

            final boolean uploaded = CaptionTracks.hasUploadedTracks();
            if (original != null && original.size() > 1 && !uploaded && !state.nativeSource) return original;
            Frame frame = new Frame(state, time, Long.MIN_VALUE);
            boolean blocks = frame.usesBlockLayout();
            if (blocks) demand(state, time);
            if (uploaded || state.nativeSource && (state.translation == null || !state.translation.generated)) {
                if (state.nativeSource && state.policy.templateTime(time) < 0) return Collections.emptyList();
                // The merged timeline has the cues of all languages, and the overlay shows the text.
                // Keep one visible cue as the window of the overlay.
                if (original == null) return Collections.emptyList();
                for (Object candidate : original) {
                    if (!(candidate instanceof Cue cue)) continue;
                    CharSequence text = cue.patch_getOriginalCaptionVisible();
                    if (text != null && text.length() > 0) {
                        Object copy = cue.patch_copyBlockFrame(new Frame(state, time, time));
                        return copy == null ? original : Collections.singletonList(copy);
                    }
                }
                return Collections.emptyList();
            }
            long template = blocks ? templateTime(state, time) : time;
            if (template < 0) return Collections.emptyList();

            List<?> source = original;
            //noinspection SizeReplaceableByIsEmpty
            if (blocks && (source == null || source.isEmpty()
                    || source.size() == 1 && source.get(0) instanceof Cue c && !hasVisibleText(c))) {
                source = timeline.patch_getOriginalCaptions(template);
            }
            if (source == null) return original;
            Cue cue = null;
            for (Object item : source) {
                if (item instanceof Cue candidate && (!blocks || hasVisibleText(candidate))) {
                    cue = candidate;
                    break;
                }
            }
            if (cue == null) return original;

            Object copy = cue.patch_copyBlockFrame(blocks ? new Frame(state, time, template) : frame);
            return copy == null ? original : Collections.singletonList(copy);
        } catch (Exception ex) {
            Logger.printException(() -> "present failure", ex);
            return generated ? Collections.emptyList() : original;
        }
    }

    private static List<?> presentGenerated(Timeline timeline, State state, List<?> original, long time) {
        demand(state, time);
        long template = templateTime(state, time);
        if (template < 0) return Collections.emptyList();

        Cue source = visibleCue(original);
        if (source == null && template != time) source = visibleCue(timeline.patch_getOriginalCaptions(template));
        if (source == null) return Collections.emptyList();

        // Multiple scheduled source windows are only templates. Never return them directly to the player.
        Object copy = source.patch_copyBlockFrame(new Frame(state, time, time));
        return copy == null ? Collections.emptyList() : Collections.singletonList(copy);
    }

    @Nullable
    private static Cue visibleCue(@Nullable List<?> cues) {
        if (cues != null) {
            for (Object item : cues) {
                if (item instanceof Cue cue && hasVisibleText(cue)) return cue;
            }
        }
        return null;
    }

    static boolean hasVisibleText(Cue cue) {
        if (!cue.patch_isCaptionVisible()) return false;
        CharSequence text = cue.patch_getOriginalCaptionVisible();
        return text != null && text.length() > 0;
    }

    private static void demand(State state, long sampleTime) {
        CaptionSession session = state.translation;
        if (session == null || !Utils.isCurrentlyOnMainThread()) return;
        long sourceTime = session.generated ? session.renderTime(sampleTime)
                : CaptionTimingPatch.sourceTime(VideoInformation.getVideoTime(), state.automatic);
        session.demand(sourceTime >= 0 ? sourceTime : sampleTime, VideoInformation.getPlaybackSpeed());
    }

    static long templateTime(State state, long time) {
        CaptionSession session = state.translation;
        if (session != null && session.generated) {
            CaptionDisplayPlan.Fit fit = state.measuredFit;
            long end = mediaEnd(state.automatic);
            CaptionSession.Snapshot cue = fit != null && Utils.isCurrentlyOnMainThread()
                    ? session.previewGenerated(time, end, fit)
                    : session.generatedSnapshot(time, end, CaptionDisplayPlan.FALLBACK_FIT);
            if (cue == null) return -1;
            long nativeTime = state.policy.templateTime(time);
            return nativeTime >= 0 ? nativeTime : cue.start;
        }
        return state.policy.templateTime(time);
    }

    private static long mediaEnd(boolean automatic) {
        long duration = VideoInformation.getVideoLength();
        return duration > 0 ? CaptionTimingPatch.sourceTime(duration, automatic) : Long.MAX_VALUE;
    }

    /**
     * Player subclasses may recreate cue placement; only marked ASR blocks use default center
     * placement.
     */
    public static List<?> centerBlocks(@Nullable List<?> original) {
        if (!ENABLED || original == null || original.size() != 1
                || !(original.get(0) instanceof Cue cue)) {
            return original;
        }
        try {
            Frame frame = cue.patch_getBlockFrame();
            if (frame == null || !frame.usesBlockLayout()) return original;
            Object copy = cue.patch_copyBlockFrame(frame);
            return copy == null || copy == cue ? original : Collections.singletonList(copy);
        } catch (Exception ex) {
            Logger.printException(() -> "centerBlocks failure", ex);
            return original;
        }
    }

    /**
     * Called before native window measurement, after its font/typeface/style have been configured.
     */
    public static void prepare(View view, int widthSpec) {
        if (!ENABLED) return;
        try {
            DualCaptionOverlay.begin(view);
            if (!(view instanceof Window window)
                    || !(window.patch_getCaptionCue() instanceof Cue cue)) return;
            Frame frame = cue.patch_getBlockFrame();
            if (frame == null || frame.nativeStyle) return;
            Cache cache = frame.state.caches.get(view);
            List<CharSequence> full = window.patch_getFullCaptionLines(),
                    visible = window.patch_getVisibleCaptionLines();
            List<CharSequence> nativeFull, nativeVisible;
            if (marked(full) || marked(visible)) {
                if (cache == null || cache.nativeFull == null) return;
                nativeFull = cache.nativeFull;
                nativeVisible = cache.nativeVisible;
                full.clear();
                full.addAll(nativeFull);
                visible.clear();
                visible.addAll(nativeVisible);
            } else {
                nativeFull = new ArrayList<>(full);
                nativeVisible = new ArrayList<>(visible);
            }
            Object nativeRow = window.patch_getCaptionMeasureRow();
            if (!(nativeRow instanceof Row row) || !(nativeRow instanceof View measure)) return;
            int width =
                    View.MeasureSpec.getSize(widthSpec)
                            - view.getPaddingLeft()
                            - view.getPaddingRight();
            if (width <= 0) return;
            // EXACTLY discovers native legacy/new padding semantics without guessing row fields.
            row.patch_setCaptionText(frame.generated ? GENERATED_CARRIER : "M");
            measure.measure(
                    View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            StaticLayout probe = row.patch_getCaptionLayout();
            if (probe == null || probe.getWidth() <= 0) return;
            if (cache == null
                    || cache.policy != frame.state.policy
                    || !cache.matches(probe)) {
                if (cache != null) cache.cancelled = true;
                cache = new Cache(probe.getWidth(), probe.getPaint(), frame.state);
                frame.state.caches.put(view, cache);
                frame.state.measuredFit = cache.displayFit;
                // A session does not use a measured plan.
                if (frame.usesBlockLayout() && frame.state.translation == null)
                    planBlocks(view, frame.state, cache);
            }
            cache.nativeFull = nativeFull;
            cache.nativeVisible = nativeVisible;
            if (!frame.usesBlockLayout()) return;
            if (frame.state.translation != null) {
                renderTranslation(view, frame, cache, full, visible);
                return;
            }
            StableCaptionBlockPolicy.Block block =
                    cache.blocks == null
                            ? null
                            : StableCaptionBlockPolicy.at(cache.blocks, frame.time);
            if (block == null || !block.fits) return;
            if (cache.last != block) {
                SpannableStringBuilder text = new SpannableStringBuilder(block.text);
                text.setSpan(FIXED_PARAGRAPH, 0, text.length(), Spanned.SPAN_INCLUSIVE_INCLUSIVE);
                cache.text = text;
                cache.last = block;
            }
            full.clear();
            full.add(cache.text);
            visible.clear();
            visible.add(cache.text);
        } catch (Exception ex) {
            Logger.printException(() -> "prepare failure", ex);
        }
    }

    /**
     * Uses a matching plan if one exists, otherwise measures the plan in the background.
     */
    private static void planBlocks(View view, State state, Cache cache) {
        for (Cache previous : state.ready) {
            if (previous.policy == cache.policy && previous.matches(cache)) {
                state.ready.remove(previous);
                state.ready.add(0, previous);
                cache.blocks = previous.blocks;
                return;
            }
        }

        WeakReference<View> redraw = new WeakReference<>(view);
        StableCaptionBlockPolicy policy = cache.policy;
        Utils.runOnBackgroundThread(() -> {
            try {
                cache.blocks = policy.plan(text -> cache.layout(text).getLineCount() <= 2);
            } catch (CancellationException ex) {
                Logger.printDebug(() -> "Plan cancelled");
                cache.blocks = List.of();
            } catch (Exception ex) {
                Logger.printException(() -> "plan failure", ex);
                cache.blocks = List.of();
            }

            Utils.runOnMainThread(() -> {
                if (cache.cancelled || state.policy != policy) return;

                if (!cache.blocks.isEmpty()) {
                    state.ready.removeIf(cache::matches);
                    state.ready.add(0, cache);
                    if (state.ready.size() > MAX_READY_PLANS) state.ready.remove(MAX_READY_PLANS);
                }
                View target = redraw.get();
                if (target != null) target.requestLayout();
            });
        });
    }

    private static void renderTranslation(View view, Frame frame, Cache cache,
                                          List<CharSequence> full, List<CharSequence> visible) {
        CaptionSession session = frame.state.translation;
        demand(frame.state, frame.time);

        CaptionSession.Snapshot cue;
        if (session.generated) {
            State state = frame.state;
            cue = session.presentGenerated(frame.time, frame.presentationEpoch, mediaEnd(state.automatic),
                    cache.displayFit);
            if (frame.presentationEpoch == session.presentationEpoch()) {
                state.refreshSourceAt = cue == null ? session.nextSourceStart(session.renderTime(frame.time))
                        : cue.refreshAt;
                CaptionTracks.onGeneratedWindow(state, session);
            }
        } else {
            long time = CaptionTimingPatch.sourceTime(VideoInformation.getVideoTime(), frame.state.automatic);
            boolean paused = VideoState.getCurrent() == VideoState.PAUSED;
            cue = session.snapshot(time >= 0 ? time : session.playbackTime(), paused);
        }

        boolean authoredFirst = session.authoredPrimary();
        boolean authoredSecond = session.authoredSecondary();
        if (frame.state.nativePair != null) {
            if (cue == null) {
                replace(full, visible, "");
                return;
            }
            UploadedCaptionPair.Frame fallback = frame.state.nativePair.fallback(cue);
            DualCaptionOverlay.show(view, fallback.primary(), fallback.secondary(), cache.paint, cache.width,
                    session, fallback.firstKey(), fallback.secondKey(), cue.complete,
                    frame.state.nativePair.tracks.first() == null, frame.state.nativePair.tracks.second() == null,
                    authoredFirst, authoredSecond);
            replaceTranslation(full, visible, session, fallback.primary(), fallback.secondary(), authoredFirst);
            return;
        }
        UploadedCaptionPair.Frame uploaded = CaptionTracks.uploadedFrame(frame.time, cue);
        if (uploaded != null) {
            DualCaptionOverlay.show(view, uploaded.primary(), uploaded.secondary(), cache.paint, cache.width,
                    session, uploaded.firstKey(), uploaded.secondKey(), true, true, true,
                    uploaded.firstAuthored() || authoredFirst, uploaded.secondAuthored() || authoredSecond);
            replaceTranslation(full, visible, session, uploaded.primary(), uploaded.secondary(),
                    uploaded.firstAuthored() || authoredFirst);
            return;
        }
        if (cue == null) {
            replace(full, visible, "");
            return;
        }
        if (session.generated || session.secondaryLanguage != null) {
            DualCaptionOverlay.show(view, cue.primary, cue.secondary, cache.paint, cache.width,
                    session, cue.firstKey, cue.secondKey, cue.complete, true, session.secondaryLanguage != null,
                    authoredFirst, authoredSecond);
        }
        replaceTranslation(full, visible, session, cue.primary, cue.secondary, authoredFirst);
    }

    private static void replaceTranslation(List<CharSequence> full, List<CharSequence> visible,
                                           CaptionSession session, String first, String second, boolean authored) {
        String text = session.generated ? first.isEmpty() && second.isEmpty() ? "" : GENERATED_CARRIER : first;
        replace(full, visible, text, authored || session.generated);
    }

    private static void replace(List<CharSequence> full, List<CharSequence> visible, String text) {
        replace(full, visible, text, false);
    }

    private static void replace(List<CharSequence> full, List<CharSequence> visible, String text, boolean authored) {
        SpannableStringBuilder marked = new SpannableStringBuilder(text);
        marked.setSpan(authored ? AUTHORED_PARAGRAPH : FIXED_PARAGRAPH, 0, marked.length(),
                Spanned.SPAN_INCLUSIVE_INCLUSIVE);
        full.clear();
        full.add(marked);
        visible.clear();
        visible.add(marked);
    }

    @SuppressLint("InlinedApi")
    private static StaticLayout.Builder blockLayout(CharSequence text, TextPaint paint, int width) {
        return StaticLayout.Builder.obtain(text, 0, text.length(), paint, width)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setBreakStrategy(LineBreaker.BREAK_STRATEGY_BALANCED)
                .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE);
    }

    private static boolean marked(List<CharSequence> lines) {
        for (CharSequence text : lines)
            if (text instanceof Spanned spans
                    && (spans.getSpanStart(FIXED_PARAGRAPH) >= 0 || spans.getSpanStart(AUTHORED_PARAGRAPH) >= 0))
                return true;
        return false;
    }

    /** Preserve the native constructor for every unmarked caption, including prepared tracks. */
    @SuppressWarnings("deprecation")
    public static StaticLayout createLayout(
            CharSequence text,
            TextPaint paint,
            int width,
            Layout.Alignment alignment,
            float spacingMult,
            float spacingAdd,
            boolean includePad) {
        if (ENABLED
                && text instanceof Spanned spans && spans.getSpanStart(FIXED_PARAGRAPH) >= 0) {
            return generatedLayout(text, paint, width, (lines, sized) -> blockLayout(lines, sized, width)
                    .setLineSpacing(spacingAdd, spacingMult)
                    .setIncludePad(includePad)
                    .build());
        }
        return new StaticLayout(text, paint, width, alignment, spacingMult, spacingAdd, includePad);
    }

    /**
     * Uses legal word boundaries rather than Android's emergency character break. Fit two lines if possible
     * without dropping below 80% of the configured size; otherwise use more lines at that minimum.
     */
    static StaticLayout generatedLayout(CharSequence text, TextPaint paint, int width,
                                        BiFunction<CharSequence, TextPaint, StaticLayout> build) {
        float original = paint.getTextSize();
        if (width <= 0 || original <= 0) return build.apply(text, paint);

        boolean bidi = CaptionLineBreaker.needsBidirectionalLayout(text);
        StaticLayout natural = twoLineLayout(text, paint, width, bidi, build);
        if (natural != null) return natural;

        float minimum = original * MIN_GENERATED_TEXT_SCALE;
        TextPaint resized = new TextPaint(paint);
        resized.setTextSize(minimum);
        StaticLayout atMinimum = twoLineLayout(text, resized, width, bidi, build);
        if (atMinimum == null) {
            List<CaptionLineBreaker.Break> breaks = CaptionLineBreaker.overflow(text, width,
                    (value, start, end) -> Layout.getDesiredWidth(value, start, end, resized));
            CharSequence lines = withBreaks(text, breaks);
            float widestLine = Layout.getDesiredWidth(lines, resized);
            if (widestLine > width) {
                // Leave space for rounded glyph advances in the native layout.
                resized.setTextScaleX(resized.getTextScaleX() * width * .98f / widestLine);
            }
            return build.apply(lines, resized);
        }

        float lower = minimum, upper = original;
        CaptionLineBreaker.Measurer measure = resized::measureText;
        for (int i = 0; i < 6; i++) {
            float size = (lower + upper) / 2;
            resized.setTextSize(size);
            if (CaptionLineBreaker.fitsTwoLines(text, width * .995f, measure)) lower = size;
            else upper = size;
        }

        resized.setTextSize(lower);
        StaticLayout fitted = twoLineLayout(text, resized, width, bidi, build);
        if (fitted != null) return fitted;

        resized.setTextSize(minimum);
        return atMinimum;
    }

    @Nullable
    private static StaticLayout twoLineLayout(CharSequence text, TextPaint paint, int width, boolean bidi,
                                               BiFunction<CharSequence, TextPaint, StaticLayout> build) {
        if (bidi || paint.measureText(text, 0, text.length()) <= width) {
            StaticLayout layout = build.apply(text, paint);
            return layout.getLineCount() <= 2 ? layout : null;
        }

        List<CaptionLineBreaker.Break> breaks = CaptionLineBreaker.plan(text, width, paint::measureText);
        if (breaks.size() != 1) return null;
        StaticLayout layout = build.apply(withBreaks(text, breaks), paint);
        return layout.getLineCount() == 2 ? layout : null;
    }

    /** Keeps the spans of the text; only the whitespace at the breaks is replaced. */
    private static CharSequence withBreaks(CharSequence text, List<CaptionLineBreaker.Break> breaks) {
        if (breaks.isEmpty()) return text;
        SpannableStringBuilder broken = new SpannableStringBuilder(text);
        for (int i = breaks.size() - 1; i >= 0; i--) {
            CaptionLineBreaker.Break lineBreak = breaks.get(i);
            broken.replace(lineBreak.start(), lineBreak.end(), "\n");
        }
        return broken;
    }
}
