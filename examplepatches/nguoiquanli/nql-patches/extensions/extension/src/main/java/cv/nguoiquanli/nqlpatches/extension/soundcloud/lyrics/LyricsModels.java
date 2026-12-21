package cv.nguoiquanli.nqlpatches.extension.soundcloud.lyrics;

import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class LyricsModels {

    public static final class Line {
        public final long timeMs;
        public final String text;

        public Line(long timeMs, String text) {
            this.timeMs = timeMs;
            this.text = text == null ? "" : text;
        }
    }

    public enum Source {
        LRCLIB("LRCLIB"),
        LYRICALLY("Lyrically"),
        MANUAL("Custom"),
        CACHE("Cache");

        public final String label;

        Source(String label) {
            this.label = label;
        }
    }

    public static final class LyricsData {
        public final List<Line> syncedLines;
        public final String plainLyrics;
        public final String matchedTitle;
        public final String matchedArtist;
        public final String sourceLabel;
        public final boolean notFound;
        public final long originalDurationMs;

        public LyricsData(
                List<Line> syncedLines,
                String plainLyrics,
                String matchedTitle,
                String matchedArtist,
                String sourceLabel) {
            this(syncedLines, plainLyrics, matchedTitle, matchedArtist, sourceLabel, false, 0L);
        }

        public LyricsData(
                List<Line> syncedLines,
                String plainLyrics,
                String matchedTitle,
                String matchedArtist,
                String sourceLabel,
                long originalDurationMs) {
            this(syncedLines, plainLyrics, matchedTitle, matchedArtist, sourceLabel, false, originalDurationMs);
        }

        public LyricsData(
                List<Line> syncedLines,
                String plainLyrics,
                String matchedTitle,
                String matchedArtist,
                String sourceLabel,
                boolean notFound,
                long originalDurationMs) {
            this.syncedLines = syncedLines == null ? Collections.emptyList() : Collections.unmodifiableList(syncedLines);
            this.plainLyrics = plainLyrics == null ? "" : plainLyrics;
            this.matchedTitle = matchedTitle == null ? "" : matchedTitle;
            this.matchedArtist = matchedArtist == null ? "" : matchedArtist;
            this.sourceLabel = sourceLabel == null ? "" : sourceLabel;
            this.notFound = notFound;
            this.originalDurationMs = originalDurationMs;
        }

        public static LyricsData notFoundMarker(String title, String artist) {
            return new LyricsData(Collections.emptyList(), "", title, artist, "", true, 0L);
        }

        public boolean isSynced() {
            return !notFound && !syncedLines.isEmpty();
        }

        public boolean hasContent() {
            return !notFound && (!syncedLines.isEmpty() || !plainLyrics.trim().isEmpty());
        }

        public String toEditableText() {
            if (!syncedLines.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < syncedLines.size(); i++) {
                    if (i > 0) sb.append('\n');
                    Line ln = syncedLines.get(i);
                    long ms = Math.max(0L, ln.timeMs);
                    long mins = ms / 60_000L;
                    long secs = (ms % 60_000L) / 1000L;
                    long cs = (ms % 1000L) / 10L;
                    sb.append(String.format(Locale.US, "[%02d:%02d.%02d] %s", mins, secs, cs, ln.text));
                }
                return sb.toString();
            }
            return plainLyrics;
        }
    }

    public static final class TrackInfo {
        public final String urn;
        public final String title;
        public final String artist;
        public final long durationMs;

        public TrackInfo(String urn, String title, String artist, long durationMs) {
            this.urn = urn == null ? "" : urn;
            this.title = title == null ? "" : title;
            this.artist = artist == null ? "" : artist;
            this.durationMs = durationMs;
        }

        public boolean isValid() {
            return !title.trim().isEmpty();
        }
    }

    private LyricsModels() {}
}
