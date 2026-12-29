package app.voidhack.extension.applemusic.library;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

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
            if (packageName == null || packageName.isEmpty()) return "";
            long targetPid;
            int contentType;
            if (musicVideo) {
                targetPid = persistentId;
                contentType = 2;
            } else if (albumPersistentId != 0L) {
                targetPid = albumPersistentId;
                contentType = 3;
            } else if (persistentId != 0L) {
                targetPid = persistentId;
                contentType = 1;
            } else {
                return "";
            }
            StringBuilder uri = new StringBuilder();
            uri.append("content://").append(UnavailableCatalog.artworkAuthority(packageName)).append("/library/")
                    .append(contentType).append('/').append(targetPid);
            boolean hasQuery = false;
            if (!artworkToken.isEmpty()) {
                uri.append("?token=").append(encodeUriComponent(artworkToken));
                hasQuery = true;
            }
            if (persistentId != 0L && persistentId != targetPid) {
                uri.append(hasQuery ? '&' : '?').append("trackPid=").append(persistentId);
            }
            return uri.toString();
        }

        private static String encodeUriComponent(String value) {
            try {
                return java.net.URLEncoder.encode(value, "UTF-8");
            } catch (Exception ignored) {
                return value;
            }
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

        Candidate(UnavailableTrack track, List<ReplacementOption> options) {
            this.track = track;
            this.options = options == null ? Collections.emptyList()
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

    static final class ScanResult {
        final List<Candidate> candidates;
        final int totalLibrarySongs;
        final int totalPlaylistsScanned;
        final int matchedCount;
        final int unmatchedCount;
        final String storefront;
        final String language;

        ScanResult(List<Candidate> candidates, int totalLibrarySongs, int totalPlaylistsScanned,
                   String storefront, String language) {
            this.candidates = Collections.unmodifiableList(new ArrayList<>(candidates));
            this.totalLibrarySongs = totalLibrarySongs;
            this.totalPlaylistsScanned = totalPlaylistsScanned;
            int matched = 0;
            for (Candidate candidate : candidates) {
                if (candidate.hasOptions()) matched++;
            }
            this.matchedCount = matched;
            this.unmatchedCount = candidates.size() - matched;
            this.storefront = storefront == null ? "" : storefront;
            this.language = language == null ? "" : language;
        }

        int unavailableCount() { return candidates.size(); }
    }

    static final class RepairSummary {
        final int repaired;
        final int reusedFromLibrary;
        final int playlistsUpdated;
        final int favoritesRestored;
        final int originalsRemoved;
        final int failed;
        final int notProcessed;
        final String lastError;

        RepairSummary(int repaired, int reusedFromLibrary, int playlistsUpdated, int favoritesRestored,
                      int originalsRemoved, int failed, int notProcessed, String lastError) {
            this.repaired = repaired;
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
