package oto.lastfm;

import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

final class ScrobbleOptions {
    static final ScrobbleOptions DEFAULT = new ScrobbleOptions(30, 50, 240, false, false, false, "", false, false);
    private static final Pattern SUFFIX = Pattern.compile(
            "(?i)\\s*(?:[-–]\\s*|[\\[(])(?:official (?:music )?video|official audio|lyric(?:s| video)?|"
                    + "(?:\\d{4} )?remaster(?:ed)?(?: \\d{4})?|live(?: at [^\\])]+)?)[\\])]?\\s*$");

    final int minimumSeconds;
    final int delayPercent;
    final int delaySeconds;
    final boolean nowPlaying;
    final boolean syncFavorites;
    final boolean cleanup;
    final String regex;
    final boolean parseTitle;
    final boolean fillAlbum;
    private final Pattern custom;

    ScrobbleOptions(int minimumSeconds, int delayPercent, int delaySeconds, boolean nowPlaying,
                    boolean syncFavorites, boolean cleanup, String regex, boolean parseTitle, boolean fillAlbum) {
        this.minimumSeconds = Math.max(30, Math.min(3600, minimumSeconds));
        this.delayPercent = Math.max(1, Math.min(100, delayPercent));
        this.delaySeconds = Math.max(1, Math.min(3600, delaySeconds));
        this.nowPlaying = nowPlaying;
        this.syncFavorites = syncFavorites;
        this.cleanup = cleanup;
        this.regex = regex;
        this.parseTitle = parseTitle;
        this.fillAlbum = fillAlbum;
        Pattern pattern = null;
        if (!regex.isEmpty()) {
            try {
                pattern = Pattern.compile(regex);
            } catch (PatternSyntaxException ignored) {
                // A stale invalid expression must not prevent playback or opening the settings.
            }
        }
        custom = pattern;
    }

    long threshold(long duration) {
        long standard = Math.min((duration + 1) / 2, 240_000);
        long configured = Math.min((duration * delayPercent + 99) / 100, delaySeconds * 1000L);
        return Math.max(standard, configured);
    }

    Listening.Track metadata(Listening.Track track) {
        String title = clean(track.title);
        String artist = clean(track.artist);
        if (parseTitle && title != null) {
            int split = title.indexOf(" - ");
            if (split > 0 && split + 3 < title.length()) {
                artist = clean(title.substring(0, split));
                title = clean(title.substring(split + 3));
            }
        }
        return new Listening.Track(artist, title, clean(track.album), clean(track.albumArtist), track.duration);
    }

    private String clean(String value) {
        if (value == null) return null;
        String text = value.trim();
        if (cleanup && text.length() <= 512) text = SUFFIX.matcher(text).replaceFirst("").trim();
        if (custom != null && text.length() <= 512) {
            try {
                text = custom.matcher(new BoundedText(text)).replaceAll("").trim();
            } catch (IllegalStateException | StackOverflowError ignored) {
                // Retain the preceding result if a custom pattern takes excessive work.
            }
        }
        return text.isEmpty() ? value : text;
    }

    private static final class BoundedText implements CharSequence {
        private final String value;
        private int remaining = 20_000;

        BoundedText(String value) { this.value = value; }
        @Override public int length() { return value.length(); }
        @Override public char charAt(int index) {
            if (--remaining < 0) throw new IllegalStateException("Regular expression exceeded work limit");
            return value.charAt(index);
        }
        @Override public CharSequence subSequence(int start, int end) { return value.subSequence(start, end); }
        @Override public String toString() { return value; }
    }
}
