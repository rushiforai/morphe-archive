/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6700
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.music.patches.lyrics;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import app.morphe.extension.music.patches.downloads.StreamDownloads;
import app.morphe.extension.music.patches.lyrics.requests.LyricsProvider;
import app.morphe.extension.music.patches.lyrics.requests.LyricsRequests;
import app.morphe.extension.music.patches.lyrics.romanizers.LyricsLanguageDetector;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Keeps {@link DownloadedLyricsStore} in step with the stream copies. A song that gets a copy gets its lyrics: the
 * ones the cache already holds, with their translation and section labels, or else the ones the providers find.
 * A song that loses its copy loses them. Lyrics shown for a downloaded song are saved for it too.
 */
public final class DownloadLyricsSync {

    /** Providers are asked one song at a time; a list of songs waits this long between two of them. */
    private static final long DELAY_BETWEEN_REQUESTS_MS = 300L;

    private static final String TRANSLATION_SOURCE_FOLLOW = "follow";
    /** An AI model costs its user a request per song, so a download never asks one. */
    private static final Set<String> DOWNLOAD_TRANSLATORS = Set.of(AiProviders.GOOGLE, AiProviders.DEEPL);

    private static final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "DownloadLyricsSync");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });

    /** Held by every write and by the clear, so a running task cannot write a file back after the clear. */
    private static final Object STORE_LOCK = new Object();
    /** The copies whose lyrics wait or are being looked for, with the clear generation each was queued in. */
    private static final Map<String, Integer> pending = new ConcurrentHashMap<>();
    /** The pending copies that were removed meanwhile: their task ends without saving. */
    private static final Set<String> removedWhilePending = Collections.newSetFromMap(new ConcurrentHashMap<>());
    /** Counts the stores and removals of each copy, so a removal that a newer download overtook does nothing. */
    private static final Map<String, Integer> changes = new ConcurrentHashMap<>();
    private static final AtomicInteger clearGeneration = new AtomicInteger();
    private static final AtomicInteger queuedTotal = new AtomicInteger();
    private static final AtomicInteger processedCount = new AtomicInteger();
    private static final AtomicInteger savedCount = new AtomicInteger();

    private DownloadLyricsSync() {
    }

    /**
     * @return Whether the lyrics of downloaded songs are saved and used. While off they are neither written nor
     *         read; the ones of a deleted copy are still removed.
     */
    public static boolean isEnabled() {
        return Settings.LYRICS_ENABLED.get() && Settings.LYRICS_AUTO_FETCH_DOWNLOADS.get();
    }

    /** Called when a finished download stores the stream copy of a song. Returns at once. */
    public static void onCopyStored(@Nullable String copyId, @Nullable String title, @Nullable String artist,
                                    long durationMs) {
        if (!isEnabled() || copyId == null || copyId.isEmpty()) {
            return;
        }
        TrackInfo track = buildTrackInfo(title, artist, (int) (durationMs / 1000));
        if (track.title().isEmpty() || track.artist().isEmpty()) {
            return;
        }

        changes.merge(copyId, 1, Integer::sum);
        removedWhilePending.remove(copyId);

        int generation = clearGeneration.get();
        if (!claim(copyId, generation)) {
            return;
        }
        queuedTotal.incrementAndGet();
        executor.submit(() -> runTask(copyId, track, generation));
    }

    /** Called when the stream copy of a song is deleted. Returns at once. */
    public static void onCopyRemoved(@Nullable String copyId) {
        if (copyId == null || copyId.isEmpty()) {
            return;
        }
        int change = changes.merge(copyId, 1, Integer::sum);
        // Only the task itself leaves the pending map, so the progress never resets while it still runs.
        if (pending.containsKey(copyId)) {
            removedWhilePending.add(copyId);
        }

        executor.submit(() -> {
            if (changes.getOrDefault(copyId, 0) != change) {
                return;
            }
            synchronized (STORE_LOCK) {
                DownloadedLyricsStore.delete(copyId);
            }
            removedWhilePending.remove(copyId);
        });
    }

    /** Called by the orphan cleanup of the stream copies with the ids of every copy that exists. */
    public static void retainOnly(Set<String> copyIds, long copyIdsReadAt) {
        synchronized (STORE_LOCK) {
            DownloadedLyricsStore.retainOnly(copyIds, copyIdsReadAt);
        }
    }

    /**
     * Deletes every saved lyric and cancels what is still queued.
     *
     * @return How many bytes were freed.
     */
    public static long clearDownloaded() {
        long freed;
        synchronized (STORE_LOCK) {
            clearGeneration.incrementAndGet();
            freed = DownloadedLyricsStore.clear();
        }
        synchronized (DownloadLyricsSync.class) {
            savedCount.set(0);
            queuedTotal.set(0);
            processedCount.set(0);
        }
        DownloadLyricsNotification.cancel();
        return freed;
    }

    /** The lyrics saved for the copy that plays for {@code videoId}, or null. A worker thread only. */
    @Nullable
    public static Lyrics saved(@Nullable String videoId) {
        return DownloadedLyricsStore.load(copyIdFor(videoId));
    }

    /**
     * The lyrics shown for {@code videoId} become the ones of its copy: a copy without lyrics gets them, and a
     * copy whose lyrics the user replaced with another candidate keeps the candidate. A worker thread only.
     */
    public static void keepShown(@Nullable String videoId, @Nullable Lyrics raw) {
        if (raw == null || raw == Lyrics.NOT_FOUND || raw.isEmpty()) {
            return;
        }
        String copyId = copyIdFor(videoId);
        if (copyId == null) {
            return;
        }

        synchronized (STORE_LOCK) {
            if (!DownloadedLyricsStore.contains(copyId)) {
                DownloadedLyricsStore.save(copyId, raw);
            } else if (!DownloadedLyricsStore.matchesContent(copyId, raw)) {
                DownloadedLyricsStore.replace(copyId, raw);
            }
        }
    }

    /**
     * A downloaded song without saved lyrics gets the lyric the user last landed on for it. Makes no request.
     * A worker thread only.
     */
    public static void keepRemembered(@Nullable String videoId, TrackInfo track) {
        String copyId = copyIdFor(videoId);
        if (copyId == null || DownloadedLyricsStore.contains(copyId)) {
            return;
        }
        LyricsPreference preference = LyricsCache.getPreference(videoId, track);
        Lyrics preferred = preference == null ? null : preference.preferred();
        if (preferred == null || preferred == Lyrics.NOT_FOUND || preferred.isEmpty()) {
            return;
        }

        synchronized (STORE_LOCK) {
            if (!DownloadedLyricsStore.contains(copyId)) {
                DownloadedLyricsStore.save(copyId, preferred);
            }
        }
    }

    /** A translation shown for {@code videoId} is saved with the lyrics of its copy when it is theirs. */
    public static void keepTranslation(@Nullable String videoId, String language, List<String> sourceLines,
                                       List<String> translated) {
        String copyId = copyIdFor(videoId);
        if (copyId == null) {
            return;
        }
        synchronized (STORE_LOCK) {
            if (DownloadedLyricsStore.matchesLines(copyId, sourceLines)) {
                DownloadedLyricsStore.saveTranslation(copyId, language, translated);
            }
        }
    }

    /** Section labels found for {@code videoId} are saved with the lyrics of its copy when they are theirs. */
    public static void keepSections(@Nullable String videoId, List<String> sourceLines, List<String> sections) {
        String copyId = copyIdFor(videoId);
        if (copyId == null) {
            return;
        }
        synchronized (STORE_LOCK) {
            if (DownloadedLyricsStore.matchesLines(copyId, sourceLines)) {
                DownloadedLyricsStore.saveSections(copyId, sections);
            }
        }
    }

    /** The section labels saved for the copy that plays for {@code videoId}, when they fit the line count. */
    @Nullable
    public static List<String> savedSections(@Nullable String videoId, int lineCount) {
        return DownloadedLyricsStore.loadSections(copyIdFor(videoId), lineCount);
    }

    /** The id of the copy that plays for the video, or null: the feature is off or the video has no copy. */
    @Nullable
    private static String copyIdFor(@Nullable String videoId) {
        if (videoId == null || videoId.isEmpty() || !isEnabled()) {
            return null;
        }
        try {
            return StreamDownloads.copyIdOf(videoId);
        } catch (Exception ex) {
            Logger.printDebug(() -> "Could not find the stream copy of " + videoId, ex);
            return null;
        }
    }

    /** Builds the track as {@link LyricsManager} does for the one that plays, so both ask with the same terms. */
    static TrackInfo buildTrackInfo(@Nullable String rawTitle, @Nullable String rawArtist, int durationSeconds) {
        String[] parsed = MetadataCleaner.parseCleanTitleAndArtist(rawTitle, rawArtist);
        return new TrackInfo(parsed[1], parsed[0], "", durationSeconds);
    }

    /** A newer clear generation takes over a copy that an older one left pending. */
    private static boolean claim(String copyId, int generation) {
        while (true) {
            Integer existing = pending.putIfAbsent(copyId, generation);
            if (existing == null) {
                return true;
            }
            if (existing == generation) {
                return false;
            }
            if (pending.replace(copyId, existing, generation)) {
                return true;
            }
        }
    }

    private static boolean isStale(String copyId, int generation) {
        return clearGeneration.get() != generation || pending.getOrDefault(copyId, -1) != generation
                || removedWhilePending.contains(copyId);
    }

    private static boolean saveIfCurrent(String copyId, int generation, Runnable write) {
        synchronized (STORE_LOCK) {
            if (isStale(copyId, generation)) {
                return false;
            }
            write.run();
            return true;
        }
    }

    private static void runTask(String copyId, TrackInfo track, int generation) {
        boolean saved = false;
        boolean cancelled = false;
        try {
            if (isStale(copyId, generation)) {
                cancelled = true;
                return;
            }
            if (!isEnabled()) {
                return;
            }

            DownloadLyricsNotification.showProgress(processedCount.get(), queuedTotal.get());
            boolean askedProviders = fetchAndSave(copyId, track, generation);
            if (isStale(copyId, generation)) {
                cancelled = true;
                return;
            }

            saved = DownloadedLyricsStore.contains(copyId);
            if (askedProviders) {
                Thread.sleep(DELAY_BETWEEN_REQUESTS_MS);
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        } catch (Exception ex) {
            Logger.printException(() -> "Could not save the lyrics of the downloaded song " + copyId, ex);
        } finally {
            finishTask(copyId, generation, saved, cancelled);
        }
    }

    private static void finishTask(String copyId, int generation, boolean saved, boolean cancelled) {
        if (saved) {
            savedCount.incrementAndGet();
        }
        pending.remove(copyId, generation);

        if (!cancelled) {
            int done = processedCount.incrementAndGet();
            if (!finishSession()) {
                DownloadLyricsNotification.showProgress(done, queuedTotal.get());
            }
            return;
        }

        // A clear has already reset the counters of its generation.
        boolean counted = clearGeneration.get() == generation;
        if (counted) {
            queuedTotal.updateAndGet(total -> Math.max(0, total - 1));
        }
        if (!finishSession() && counted) {
            DownloadLyricsNotification.showProgress(processedCount.get(), queuedTotal.get());
        }
    }

    /** Once nothing is pending the notification reports the result and the counters start over. */
    private static boolean finishSession() {
        int saved;
        int total;
        synchronized (DownloadLyricsSync.class) {
            if (!pending.isEmpty()) {
                return false;
            }
            saved = savedCount.getAndSet(0);
            total = queuedTotal.getAndSet(0);
            processedCount.set(0);
        }
        DownloadLyricsNotification.showComplete(saved, total);
        return true;
    }

    /**
     * Saves the lyrics of the copy, from the cache when it has them and from the providers otherwise, then its
     * translation when that is asked for.
     *
     * @return Whether a provider was asked.
     */
    private static boolean fetchAndSave(String copyId, TrackInfo track, int generation) {
        Lyrics saved = DownloadedLyricsStore.load(copyId);
        boolean askedProviders = false;
        if (saved == null) {
            List<LyricsProvider> providers = LyricsProviders.providersInOrder(Settings.LYRICS_SOURCE.get());
            boolean wantWordSync = Settings.LYRICS_WORD_SYNC.get();
            saved = promoteFromCache(copyId, track, providers, wantWordSync, generation);

            if (saved == null && !isStale(copyId, generation)) {
                if (!Utils.isNetworkConnected()) {
                    Logger.printDebug(() -> "No cached lyrics and no network for the downloaded song " + copyId);
                    return false;
                }
                saved = fetchFromProviders(copyId, track, providers, wantWordSync, generation);
                askedProviders = true;
            }
        }
        if (saved == null || isStale(copyId, generation)) {
            return askedProviders;
        }

        if (Settings.LYRICS_AUTO_TRANSLATE_DOWNLOADS.get() && saveTranslation(copyId, track, saved, generation)) {
            askedProviders = true;
        }
        return askedProviders;
    }

    @Nullable
    private static Lyrics promoteFromCache(String copyId, TrackInfo track, List<LyricsProvider> providers,
                                           boolean wantWordSync, int generation) {
        LyricsPreference preference = LyricsCache.getPreference(copyId, track);
        Lyrics preferred = preference == null ? null : preference.preferred();
        if (preferred != null && preferred != Lyrics.NOT_FOUND && !preferred.isEmpty()) {
            if (!saveIfCurrent(copyId, generation, () -> DownloadedLyricsStore.save(copyId, preferred))) {
                return null;
            }
            promoteDerived(copyId, track, preferred, generation);
            Logger.printDebug(() -> "Downloaded lyrics of " + copyId + ": the remembered ones");
            return preferred;
        }

        List<String> providerNames = new ArrayList<>(providers.size());
        for (LyricsProvider provider : providers) {
            providerNames.add(provider.name());
        }
        LyricsCache.CachedEntry cached = LyricsCache.findBestCached(track, copyId, providerNames, wantWordSync);
        if (cached == null) {
            return null;
        }

        Lyrics lyrics = cached.lyrics();
        if (!saveIfCurrent(copyId, generation, () -> {
            DownloadedLyricsStore.save(copyId, lyrics);
            DownloadedLyricsStore.promoteSidecars(copyId, LyricsCache.sidecarsOf(cached.cacheKey()));
        })) {
            return null;
        }
        promoteDerived(copyId, track, lyrics, generation);
        Logger.printDebug(() -> "Downloaded lyrics of " + copyId + ": cached from " + cached.providerName());
        return lyrics;
    }

    @Nullable
    private static Lyrics fetchFromProviders(String copyId, TrackInfo track, List<LyricsProvider> allProviders,
                                             boolean wantWordSync, int generation) {
        // The providers keyed by a video id answer for the track that plays, which is not this one.
        List<LyricsProvider> providers = LyricsProviders.searchableProviders(allProviders);
        Lyrics fallback = null;
        Lyrics blindFallback = null;

        for (LyricsProvider provider : providers) {
            if (isStale(copyId, generation) || Thread.currentThread().isInterrupted()) {
                return null;
            }
            // Terms the user typed for the track that plays must not answer for another one.
            if (LyricsRequests.isCustomMatchMode()) {
                return null;
            }

            try {
                LyricsProvider.FetchResult result = provider.fetchBySearch(track);
                Lyrics lyrics = result == null ? null : result.lyrics();
                if (!LyricsMatch.isValidLyrics(lyrics, track)) {
                    continue;
                }
                // An answer that names no song cannot be checked against this one: it is the last resort.
                if (result.isBlind()) {
                    if (blindFallback == null) {
                        blindFallback = lyrics;
                    }
                    continue;
                }
                if (!result.isHighMatch(track)) {
                    Logger.printDebug(() -> "Downloaded lyrics of " + copyId + ": " + provider.name()
                            + " answered for another song (" + result.sourceArtist() + " - "
                            + result.sourceTitle() + ")");
                    continue;
                }

                if (!wantWordSync || LyricsRequests.syncRank(lyrics) == 2) {
                    if (!saveIfCurrent(copyId, generation, () -> DownloadedLyricsStore.save(copyId, lyrics))) {
                        return null;
                    }
                    Logger.printDebug(() -> "Downloaded lyrics of " + copyId + ": from " + provider.name());
                    return lyrics;
                }
                if (fallback == null) {
                    fallback = lyrics;
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return null;
            } catch (Exception ex) {
                Logger.printDebug(() -> "Downloaded lyrics of " + copyId + ": " + provider.name() + " failed", ex);
            }
        }

        Lyrics chosen = fallback != null ? fallback : blindFallback;
        if (chosen != null && saveIfCurrent(copyId, generation, () -> DownloadedLyricsStore.save(copyId, chosen))) {
            return chosen;
        }
        return null;
    }

    /** Saves the translation and section labels the cache already holds for the lyrics. Makes no request. */
    private static void promoteDerived(String copyId, TrackInfo track, Lyrics lyrics, int generation) {
        List<String> sourceLines = texts(lyrics);
        String source = lyrics.providerName();

        String language = LyricsRequests.translationLanguage();
        if (!hasTranslation(lyrics, language, sourceLines.size())) {
            List<String> translation = LyricsCache.findCachedTranslation(track, source, language, sourceLines);
            if (translation != null) {
                saveIfCurrent(copyId, generation,
                        () -> DownloadedLyricsStore.saveTranslation(copyId, language, translation));
            }
        }

        List<String> sections = LyricsCache.getSectionAI(track, source, sourceLines);
        if (sections != null) {
            saveIfCurrent(copyId, generation, () -> DownloadedLyricsStore.saveSections(copyId, sections));
        }
    }

    /**
     * Saves a translation of the lyrics into the user's language when they have none: the cached one, or else the
     * answer of the first translator that gives one.
     *
     * @return Whether a translator was asked.
     */
    private static boolean saveTranslation(String copyId, TrackInfo track, Lyrics lyrics, int generation) {
        String language = LyricsRequests.translationLanguage();
        List<String> sourceLines = texts(lyrics);
        if (sourceLines.isEmpty() || hasTranslation(lyrics, language, sourceLines.size())
                || !LyricsLanguageDetector.needsTranslation(lyrics.lines(), language)) {
            return false;
        }

        String source = lyrics.providerName();
        List<String> cached = LyricsCache.findCachedTranslation(track, source, language, sourceLines);
        if (cached != null) {
            saveIfCurrent(copyId, generation, () -> DownloadedLyricsStore.saveTranslation(copyId, language, cached));
            return false;
        }
        if (!Utils.isNetworkConnected()) {
            return false;
        }

        boolean asked = false;
        for (String translator : downloadTranslators()) {
            if (isStale(copyId, generation) || Thread.currentThread().isInterrupted()) {
                return asked;
            }
            asked = true;

            try {
                List<String> translated = LyricsTranslator.translateForDownload(translator, track, source,
                        language, sourceLines);
                if (translated != null && translated.size() == sourceLines.size()) {
                    saveIfCurrent(copyId, generation,
                            () -> DownloadedLyricsStore.saveTranslation(copyId, language, translated));
                    return true;
                }
            } catch (Exception ex) {
                Logger.printDebug(() -> "Downloaded lyrics of " + copyId + ": " + translator + " failed", ex);
            }
        }
        return asked;
    }

    /** The translators a download may ask: the chosen one, or the enabled ones in the user's own order. */
    static List<String> downloadTranslators() {
        String chosen = Settings.LYRICS_DOWNLOAD_TRANSLATION_SOURCE.get();
        if (!chosen.isEmpty() && !TRANSLATION_SOURCE_FOLLOW.equals(chosen)) {
            return DOWNLOAD_TRANSLATORS.contains(chosen) ? List.of(chosen) : List.of();
        }

        List<String> allowed = new ArrayList<>();
        for (String translator : AiProviders.enabledProviders(Settings.LYRICS_TRANSLATION_PROVIDERS.get(),
                AiProviders.TRANSLATION_ORDER)) {
            if (DOWNLOAD_TRANSLATORS.contains(translator)) {
                allowed.add(translator);
            }
        }
        return allowed;
    }

    /** Whether the lyrics carry a translation into the language, with text and a line for every lyric line. */
    static boolean hasTranslation(Lyrics lyrics, String language, int lineCount) {
        Map<String, List<LyricsLine>> byLanguage = lyrics.translations();
        if (byLanguage == null) {
            return false;
        }

        String wantedLanguage = LyricsRequests.primarySubtag(language);
        String wantedScript = LyricsRequests.resolvedScript(language);
        for (Map.Entry<String, List<LyricsLine>> entry : byLanguage.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(LyricsMerge.BACKGROUND_TRACK_PREFIX)
                    || !LyricsRequests.primarySubtag(key).equals(wantedLanguage)
                    || !LyricsRequests.resolvedScript(key).equals(wantedScript)) {
                continue;
            }
            List<LyricsLine> lines = entry.getValue();
            if (lines != null && lines.size() == lineCount && LyricsMerge.hasText(lines)) {
                return true;
            }
        }
        return false;
    }

    private static List<String> texts(Lyrics lyrics) {
        List<String> texts = new ArrayList<>(lyrics.lines().size());
        for (LyricsLine line : lyrics.lines()) {
            texts.add(line.text());
        }
        return texts;
    }
}
