package oto.lyrics;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class LyricsOrder {
    enum Source {
        APPLE("Apple Music", true),
        LRC_RED("lrc.red", true),
        ZARZ("Zarz-LRC", true),
        LYRICS_PLUS("LyricsPlus", true),
        LRCLIB("LRCLIB", false),
        NETEASE("NetEase", true),
        MUSIXMATCH("Musixmatch", true),
        QQ("QQ Music", true),
        SPOTIFY("Spotify", false),
        DEEZER("Deezer", true),
        YOUTUBE("YouTube", false),
        KUGOU("KuGou", false),
        GENIUS("Genius", false),
        BETTER("BetterLyrics", true);

        final String label;
        final boolean wordTiming;

        Source(String label, boolean wordTiming) {
            this.label = label;
            this.wordTiming = wordTiming;
        }
    }

    static final String DEFAULT = "APPLE,LRC_RED,ZARZ,LYRICS_PLUS,LRCLIB";

    private LyricsOrder() {}

    static List<Source> read(String raw) {
        Set<Source> order = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            try {
                order.add(Source.valueOf(part));
            } catch (IllegalArgumentException ignored) {
                // Preferences can outlive a provider.
            }
        }
        return new ArrayList<>(order);
    }

    static String write(List<Source> sources) {
        List<String> names = new ArrayList<>();
        for (Source source : sources) names.add(source.name());
        return String.join(",", names);
    }
}
