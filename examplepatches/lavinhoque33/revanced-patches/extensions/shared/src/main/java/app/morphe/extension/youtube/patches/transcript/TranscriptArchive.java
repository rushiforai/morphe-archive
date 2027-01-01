/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.transcript;

import static app.morphe.extension.youtube.patches.AutoTranslateCaptionsPatch.getLanguageKey;

import androidx.annotation.Nullable;

import org.json.JSONException;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import app.morphe.extension.shared.translation.TextTranslator.TranslationHttpException;
import app.morphe.extension.shared.utils.DownloadsFolder;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTranscriptRequest.RateLimited;
import app.morphe.extension.youtube.patches.utils.requests.PlaylistTranscriptRequest.Video;

/** Streams one file per occurrence, including repeats. Source failures never mask an archive write failure. */
final class TranscriptArchive {
    record File(String language, String text) {}
    record Result(int saved, int skipped, int failed, int notAttempted, boolean rateLimited) {}

    @FunctionalInterface
    interface Loader {
        @Nullable File load(String id) throws Exception;
    }

    private TranscriptArchive() {}

    static String safeName(String name) {
        String clean = DownloadsFolder.sanitizeFileName(name.replaceAll("[\\p{Cc}\\p{Cf}]", " "));
        // Bound UTF-8 size without splitting supplementary characters.
        return truncate(clean, 52);
    }

    private static String truncate(String text, int count) {
        return text.length() <= count || text.codePointCount(0, text.length()) <= count
                ? text : text.substring(0, text.offsetByCodePoints(0, count));
    }

    @Nullable
    static TranscriptSource choose(List<TranscriptSource> sources, @Nullable TranscriptSource preferred,
                                   Locale locale) {
        if (sources.isEmpty()) return null;
        if (preferred == null) return sources.get(0);

        String language = getLanguageKey(preferred.translated() ? locale.toLanguageTag()
                : preferred.track().languageCode());
        TranscriptSource match = null;
        for (TranscriptSource source : sources) {
            if (source.translated() || !language.equals(getLanguageKey(source.track().languageCode()))) continue;
            if (preferred.translated() || source.track().equals(preferred.track())
                    || source.track().name().equals(preferred.track().name())) return source;
            if (match == null || source.track().automatic() == preferred.track().automatic()) match = source;
        }
        if (match != null) return match;
        if (preferred.translated()) return new TranscriptSource(sources.get(0).track(), true);
        return sources.get(0);
    }

    static Result write(OutputStream output, List<Video> videos, TranscriptFormat format, Loader loader,
                        Runnable check, BiConsumer<Integer, Integer> progress) throws Exception {
        int saved = 0;
        int failures = 0;
        try (var zip = new ZipOutputStream(new BufferedOutputStream(output))) {
            for (int i = 0; i < videos.size(); i++) {
                check.run();
                Video video = videos.get(i);
                File file = null;
                if (!video.id().isEmpty()) {
                    try {
                        file = loader.load(video.id());
                    } catch (TranslationHttpException | IOException | JSONException ex) {
                        if (ex instanceof RateLimited
                                || ex instanceof TranslationHttpException http && http.statusCode == 429) {
                            check.run();
                            return new Result(saved, i - saved - failures, failures + 1,
                                    videos.size() - i - 1, true);
                        }
                        failures++;
                    }
                }
                check.run();
                if (file != null && !file.text().isEmpty()) {
                    String name = String.format(Locale.ROOT, "%04d - %s [%s].%s", i + 1,
                            safeName(video.title()), truncate(safeName(file.language()), 8), format.extension);
                    zip.putNextEntry(new ZipEntry(name));
                    zip.write(file.text().getBytes(StandardCharsets.UTF_8));
                    zip.closeEntry();
                    saved++;
                }
                progress.accept(i + 1, saved);
            }
        }
        return new Result(saved, videos.size() - saved - failures, failures, 0, false);
    }
}
