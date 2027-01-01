package app.voidhack.extension.applemusic.unavailable;

import app.voidhack.extension.applemusic.shared.LibraryArtwork;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class UnavailableModels {
    private UnavailableModels() {}

    enum MatchSource {
        EQUIVALENT,
        ISRC,
        SEARCH
    }

    static final class PlaylistRef {
        final long persistentId;
        final String title;
        final int occurrences;

        PlaylistRef(long persistentId, String title, int occurrences) {
            this.persistentId = persistentId;
            this.title = title == null ? "" : title;
            this.occurrences = occurrences;
        }
    }

    static final class UnavailableTrack {
        final long persistentId;
        final long cloudId;
        final String catalogId;
        final String title;
        final String artist;
        final String album;
        final long durationSeconds;
        final int trackNumber;
        final int discNumber;
        final int likeState;
        final boolean musicVideo;
        final boolean inLibrary;
        final long albumPersistentId;
        final String artworkToken;
        final String artworkUrl;
        final List<PlaylistRef> editablePlaylists;
        final List<String> nonEditablePlaylists;

        UnavailableTrack(long persistentId, long cloudId, String catalogId, String title, String artist,
                         String album, long durationSeconds, int trackNumber, int discNumber, int likeState,
                         boolean musicVideo, boolean inLibrary, long albumPersistentId,
                         String artworkToken, String artworkUrl,
                         List<PlaylistRef> editablePlaylists, List<String> nonEditablePlaylists) {
            this.persistentId = persistentId;
            this.cloudId = cloudId;
            this.catalogId = catalogId == null ? "" : catalogId;
            this.title = title == null ? "" : title;
            this.artist = artist == null ? "" : artist;
            this.album = album == null ? "" : album;
            this.durationSeconds = Math.max(0L, durationSeconds);
            this.trackNumber = Math.max(0, trackNumber);
            this.discNumber = Math.max(0, discNumber);
            this.likeState = likeState;
            this.musicVideo = musicVideo;
            this.inLibrary = inLibrary;
            this.albumPersistentId = albumPersistentId;
            this.artworkToken = artworkToken == null ? "" : artworkToken;
            this.artworkUrl = artworkUrl == null ? "" : artworkUrl;
            this.editablePlaylists = editablePlaylists == null ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(editablePlaylists));
            this.nonEditablePlaylists = nonEditablePlaylists == null ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(nonEditablePlaylists));
        }

        boolean isFavorited() { return likeState == 2; }

        String thumbnailUrl(int sizePx) {
            return UnavailableCatalog.normalizeArtworkUrl(artworkUrl, sizePx);
        }

        String contentArtworkUri(String packageName) {
            return contentArtworkUri(packageName, persistentId, albumPersistentId, musicVideo, artworkToken);
        }

        static String contentArtworkUri(String packageName, long persistentId, long albumPersistentId,
                                        boolean musicVideo, String artworkToken) {
            return LibraryArtwork.contentArtworkUri(packageName, persistentId, albumPersistentId, musicVideo, artworkToken);
        }

        String searchText() {
            StringBuilder out = new StringBuilder();
            out.append(title).append('\n').append(artist).append('\n').append(album).append('\n').append(catalogId);
            for (PlaylistRef ref : editablePlaylists) out.append('\n').append(ref.title);
            for (String name : nonEditablePlaylists) out.append('\n').append(name);
            return out.toString();
        }
    }

    static final class ReplacementOption {
        final String catalogId;
        final String title;
        final String artist;
        final String album;
        final String isrc;
        final long durationMs;
        final String releaseDate;
        final int trackNumber;
        final int discNumber;
        final String artworkUrl;
        final String previewUrl;
        final boolean musicVideo;
        final MatchSource source;
        final boolean alreadyInLibrary;
        final int score;

        ReplacementOption(String catalogId, String title, String artist, String album, String isrc,
                          long durationMs, String releaseDate, int trackNumber, int discNumber,
                          String artworkUrl, String previewUrl, boolean musicVideo, MatchSource source,
                          boolean alreadyInLibrary, int score) {
            this.catalogId = catalogId == null ? "" : catalogId;
            this.title = title == null ? "" : title;
            this.artist = artist == null ? "" : artist;
            this.album = album == null ? "" : album;
            this.isrc = isrc == null ? "" : isrc;
            this.durationMs = Math.max(0L, durationMs);
            this.releaseDate = releaseDate == null ? "" : releaseDate;
            this.trackNumber = Math.max(0, trackNumber);
            this.discNumber = Math.max(0, discNumber);
            this.artworkUrl = artworkUrl == null ? "" : artworkUrl;
            this.previewUrl = previewUrl == null ? "" : previewUrl;
            this.musicVideo = musicVideo;
            this.source = source;
            this.alreadyInLibrary = alreadyInLibrary;
            this.score = score;
        }

        ReplacementOption withSourceAndLibrary(MatchSource nextSource, boolean inLibrary, int nextScore) {
            return new ReplacementOption(catalogId, title, artist, album, isrc, durationMs, releaseDate,
                    trackNumber, discNumber, artworkUrl, previewUrl, musicVideo, nextSource, inLibrary, nextScore);
        }

        boolean hasPreview() { return !previewUrl.isEmpty(); }

        long durationSeconds() {
            return durationMs <= 0L ? 0L : Math.round(durationMs / 1000.0);
        }

        String releaseYear() {
            return releaseDate.length() >= 4 && releaseDate.substring(0, 4).matches("[0-9]{4}")
                    ? releaseDate.substring(0, 4) : "";
        }

        String thumbnailUrl(int sizePx) {
            return UnavailableCatalog.normalizeArtworkUrl(artworkUrl, sizePx);
        }

        String searchText() {
            return title + "\n" + artist + "\n" + album + "\n" + catalogId + "\n" + isrc;
        }
    }

    static final class Candidate {
        final UnavailableTrack track;
        final List<ReplacementOption> options;
        final boolean pending;

        Candidate(UnavailableTrack track, List<ReplacementOption> options, boolean pending) {
            this.pending = pending;
            this.track = track;
            this.options = pending || options == null ? Collections.emptyList()
                    : Collections.unmodifiableList(new ArrayList<>(options));
        }

        boolean hasOptions() { return !options.isEmpty(); }

        ReplacementOption selectedOption(String chosenId) {
            if (options.isEmpty()) return null;
            if (chosenId != null && !chosenId.isEmpty()) {
                for (ReplacementOption option : options) {
                    if (option.catalogId.equals(chosenId)) return option;
                }
            }
            return options.get(0);
        }

        String searchText() {
            StringBuilder out = new StringBuilder(track.searchText());
            for (ReplacementOption option : options) {
                out.append('\n').append(option.searchText());
            }
            return out.toString();
        }
    }

    static final class Selection {
        final UnavailableTrack track;
        final ReplacementOption replacement;

        Selection(UnavailableTrack track, ReplacementOption replacement) {
            this.track = track;
            this.replacement = replacement;
        }
    }

    enum PauseReason { NONE, RATE_LIMITED, CANCELLED }

    static final class Lookups {
        final Map<String, List<ReplacementOption>> equivalentsByCatalogId = new LinkedHashMap<>();
        final Map<String, List<ReplacementOption>> isrcByCode = new LinkedHashMap<>();
    }

    /** Owned by the serial worker. Map absence means pending, an empty list means checked. */
    static final class ScanCheckpoint {
        final int rawLibraryTrackCount, playlistsScanned;
        String storefront, language;
        final List<UnavailableTrack> unavailableTracks;
        final Set<String> availableCatalogIds;
        final Lookups songs = new Lookups(), videos = new Lookups();
        final Set<Long> titleOnlyPendingPids = new LinkedHashSet<>();
        final Map<Long, List<ReplacementOption>> searchByPid = new LinkedHashMap<>();

        ScanCheckpoint(int rawLibraryTrackCount, int playlistsScanned, String storefront, String language,
                       List<UnavailableTrack> tracks, Set<String> availableCatalogIds) {
            this.rawLibraryTrackCount = rawLibraryTrackCount;
            this.playlistsScanned = playlistsScanned;
            this.storefront = storefront;
            this.language = language;
            this.unavailableTracks = new ArrayList<>(tracks);
            this.availableCatalogIds = new LinkedHashSet<>(availableCatalogIds);
        }

        Lookups lookups(UnavailableTrack track) { return track.musicVideo ? videos : songs; }

        void reconcile(RepairSummary summary) {
            unavailableTracks.removeIf(track -> summary.repairedPids.contains(track.persistentId));
            titleOnlyPendingPids.removeAll(summary.repairedPids);
            searchByPid.keySet().removeAll(summary.repairedPids);
            availableCatalogIds.addAll(summary.availableReplacementIds);
        }
    }

    static final class ScanResult {
        final List<Candidate> candidates;
        final int totalLibrarySongs;
        final int totalPlaylistsScanned;
        final int matchedCount;
        final int unmatchedCount;
        final int pendingCount;
        final PauseReason pauseReason;
        final ScanCheckpoint checkpoint;
        final long retryAfterMs;
        final String storefront;
        final String language;

        ScanResult(List<Candidate> candidates, ScanCheckpoint checkpoint, PauseReason reason, long retryAfterMs) {
            this.candidates = Collections.unmodifiableList(new ArrayList<>(candidates));
            totalLibrarySongs = checkpoint.rawLibraryTrackCount;
            totalPlaylistsScanned = checkpoint.playlistsScanned;
            int matched = 0, pending = 0;
            for (Candidate candidate : candidates) {
                if (candidate.pending) pending++;
                else if (candidate.hasOptions()) matched++;
            }
            matchedCount = matched;
            pendingCount = pending;
            unmatchedCount = candidates.size() - matched - pending;
            storefront = checkpoint.storefront;
            language = checkpoint.language;
            pauseReason = pending == 0 ? PauseReason.NONE : reason;
            this.checkpoint = pending == 0 ? null : checkpoint;
            this.retryAfterMs = retryAfterMs;
        }

        int unavailableCount() { return candidates.size(); }
    }

    static final class RepairSummary {
        final int repaired;
        final Set<Long> repairedPids;
        final Set<String> availableReplacementIds;
        final int reusedFromLibrary;
        final int playlistsUpdated;
        final int favoritesRestored;
        final int originalsRemoved;
        final int failed;
        final int notProcessed;
        final String lastError;

        RepairSummary(Set<Long> repairedPids, Set<String> availableReplacementIds,
                      int reusedFromLibrary, int playlistsUpdated, int favoritesRestored,
                      int originalsRemoved, int failed, int notProcessed, String lastError) {
            this.repairedPids = Collections.unmodifiableSet(new LinkedHashSet<>(repairedPids));
            this.availableReplacementIds = Collections.unmodifiableSet(new LinkedHashSet<>(availableReplacementIds));
            this.repaired = repairedPids.size();
            this.reusedFromLibrary = reusedFromLibrary;
            this.playlistsUpdated = playlistsUpdated;
            this.favoritesRestored = favoritesRestored;
            this.originalsRemoved = originalsRemoved;
            this.failed = failed;
            this.notProcessed = notProcessed;
            this.lastError = lastError == null ? "" : lastError;
        }
    }

    static String formatDuration(long seconds) {
        if (seconds <= 0L) return "—";
        long mins = seconds / 60L;
        long secs = seconds % 60L;
        return String.format(Locale.ROOT, "%d:%02d", mins, secs);
    }

    static String formatDurationComparison(long originalSeconds, long replacementMs) {
        long replSeconds = replacementMs <= 0L ? 0L : Math.round(replacementMs / 1000.0);
        if (originalSeconds <= 0L && replSeconds <= 0L) return "—";
        String left = formatDuration(originalSeconds);
        String right = formatDuration(replSeconds);
        if (originalSeconds <= 0L || replSeconds <= 0L) return left + " → " + right;
        long diff = replSeconds - originalSeconds;
        if (diff == 0L) return left + " → " + right;
        String sign = diff > 0L ? "+" : "";
        return left + " → " + right + " (" + sign + diff + "s)";
    }
}
