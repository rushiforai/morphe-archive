/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6567
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import androidx.annotation.Nullable;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;

import app.morphe.extension.shared.requests.Requester;
import app.morphe.extension.shared.translation.TextTranslator;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.transcript.CaptionTrackRequest.Line;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTransport;

/**
 * Loads the transcripts of a video. Everything must be called off the main thread.
 */
final class TranscriptLoader {

    /**
     * @param sources All transcripts of the video.
     * @param source  The loaded transcript.
     */
    record SearchTranscript(List<TranscriptSource> sources, TranscriptSource source, TranscriptSearchIndex index) {
    }

    private record CachedSources(List<TranscriptSource> sources, long loadedTime) {
    }

    private static final int CACHE_SIZE = 3;

    /**
     * The urls of the sources expire after a few hours.
     */
    private static final long SOURCES_CACHE_MILLISECONDS = 60 * 60 * 1000;

    private static final int MAXIMUM_TRANSLATION_BATCH_CHARACTERS = TextTranslator.MAXIMUM_BATCH_CHARACTERS;

    private static final Map<String, CachedSources> sourcesCache =
            Collections.synchronizedMap(Utils.createSizeRestrictedMap(CACHE_SIZE));

    /**
     * Key is the video id and the label of the source, because the url of a source expires.
     */
    private static final Map<String, TranscriptSearchIndex> indexCache =
            Collections.synchronizedMap(Utils.createSizeRestrictedMap(CACHE_SIZE));

    private TranscriptLoader() {
    }

    /**
     * @return The transcripts of the video, starting with the one the transcript panel opens with.
     *         Empty if the video has none.
     */
    static List<TranscriptSource> loadSources(String videoId) throws IOException, JSONException {
        CachedSources cached = sourcesCache.get(videoId);
        if (cached != null && System.currentTimeMillis() - cached.loadedTime < SOURCES_CACHE_MILLISECONDS) {
            return cached.sources;
        }

        var appLocale = Requester.getAppLocale();
        List<TranscriptSource> sources = CaptionTrackRequest.fetchCaptions(videoId, appLocale).sources(appLocale);
        // Automatic captions can be added to a new video later.
        if (!sources.isEmpty()) {
            sourcesCache.put(videoId, new CachedSources(sources, System.currentTimeMillis()));
        }
        return sources;
    }

    static List<Line> loadLines(TranscriptSource source) throws Exception {
        return loadLines(source, null);
    }

    static List<Line> loadLines(TranscriptSource source, @Nullable PlaylistTransport transport) throws Exception {
        return CaptionTrackRequest.parseLines(loadEvents(source, () -> true, transport));
    }

    /**
     * @param sourceLabel Label of the source to load, or null for the default source.
     * @param isCurrent   If the transcript is still needed.
     * @return The transcript, or null if the video has none.
     */
    @Nullable
    static SearchTranscript loadForSearch(String videoId, @Nullable String sourceLabel,
                                          BooleanSupplier isCurrent) throws Exception {
        List<TranscriptSource> sources = loadSources(videoId);
        if (sources.isEmpty()) {
            return null;
        }

        TranscriptSource source = sources.get(0);
        for (TranscriptSource candidate : sources) {
            if (candidate.label().equals(sourceLabel)) {
                source = candidate;
                break;
            }
        }

        String key = videoId + '|' + source.label();
        TranscriptSearchIndex index = indexCache.get(key);
        if (index == null) {
            index = TranscriptSearchIndex.parse(loadEvents(source, isCurrent, null));
            if (!index.isEmpty()) {
                indexCache.put(key, index);
            }
        }
        return new SearchTranscript(sources, source, index);
    }

    private static JSONArray loadEvents(TranscriptSource source, BooleanSupplier isCurrent,
                                        @Nullable PlaylistTransport transport) throws Exception {
        JSONArray events = CaptionTrackRequest.fetchEvents(source.track(), transport);
        return source.translated()
                ? translate(CaptionTrackRequest.parseLines(events), isCurrent, transport)
                : events;
    }

    /**
     * Not translated by YouTube, which rejects translation requests without the cookies of a browser.
     *
     * @return The lines as caption events with the text in the language of the app. They have no word
     *         times, because the word order can differ.
     */
    private static JSONArray translate(List<Line> lines, BooleanSupplier isCurrent,
                                       @Nullable PlaylistTransport transport) throws Exception {
        List<String> texts = new ArrayList<>(lines.size());
        for (Line line : lines) {
            texts.add(line.text().replaceAll("\\s+", " "));
        }

        String target = TextTranslator.resolveLanguage(TextTranslator.DEVICE_LANGUAGE);
        List<String> translated = new ArrayList<>(texts.size());
        for (List<String> batch : TextTranslator.splitByCharacterBudget(
                texts, MAXIMUM_TRANSLATION_BATCH_CHARACTERS)) {
            translateBatch(batch, target, translated, isCurrent, transport);
        }

        JSONArray events = new JSONArray();
        for (int i = 0, size = lines.size(); i < size; i++) {
            Line line = lines.get(i);
            events.put(new JSONObject()
                    .put("tStartMs", line.startMs())
                    .put("dDurationMs", line.durationMs())
                    .put("segs", new JSONArray().put(new JSONObject().put("utf8", translated.get(i)))));
        }
        return events;
    }

    /**
     * The translation can merge lines. Smaller batches are then translated until the lines match.
     */
    private static void translateBatch(List<String> texts, String target, List<String> translated,
                                       BooleanSupplier isCurrent, @Nullable PlaylistTransport transport)
            throws Exception {
        if (!isCurrent.getAsBoolean()) throw new CancellationException();
        List<String> result = TextTranslator.translate(texts, target, transport);
        if (result.size() == texts.size()) {
            translated.addAll(result);
        } else if (texts.size() == 1) {
            translated.add(String.join(" ", result));
        } else {
            final int middle = texts.size() / 2;
            translateBatch(texts.subList(0, middle), target, translated, isCurrent, transport);
            translateBatch(texts.subList(middle, texts.size()), target, translated, isCurrent, transport);
        }
    }
}
