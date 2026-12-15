package oto.lastfm;

import java.util.Objects;

public final class ScrobblePrefsTests {
    private ScrobblePrefsTests() {}

    public static int run() {
        eq(true, ScrobbleOptions.DEFAULT.nowPlaying);
        LastFm.Account unlinked = new LastFm.Account("key", "secret", "", "", false);
        eq(true, unlinked.withSession("Listener", "session").enabled);
        LastFm.Account disabled = new LastFm.Account("key", "secret", "Listener", "old-session", false);
        eq(false, disabled.withSession("listener", "new-session").enabled);
        eq(true, disabled.withSession("OtherListener", "other-session").enabled);
        ScrobbleOptions options = new ScrobbleOptions(45, 80, 90, true, true, true,
                "(?i)\\s*\\(explicit\\)", true, true);
        Listening.Track source = new Listening.Track("Upload channel", "Artist - Song (Explicit) [Official Video]",
                "Album (2011 Remaster)", null, 100_000);
        Listening.Track cleaned = options.metadata(source);
        eq("Artist", cleaned.artist);
        eq("Song", cleaned.title);
        eq("Album", cleaned.album);
        eq("Artist - Song (Explicit) [Official Video]", source.title);
        eq(80_000L, options.threshold(100_000));
        eq(240_000L, options.threshold(600_000));
        eq(30_000L, new ScrobbleOptions(0, 1, 1, false, false, false, "", false, false).threshold(60_000));

        Listening listening = new Listening();
        listening.start(new Listening.Track("Artist", "Short", null, null, 44_999));
        eq(null, listening.sample(0, 1_000_000, 0, true, options));
        eq(null, listening.sample(45_000, 1_045_000, 45_000, true, options));
        listening.start(cleaned);
        eq(null, listening.sample(0, 1_000_000, 0, true, options));
        eq(null, listening.sample(79_999, 1_079_999, 79_999, true, options));
        eq(1000L, listening.sample(80_000, 1_080_000, 80_000, true, options).timestamp);
        return 16;
    }

    private static void eq(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError("Unexpected scrobble preference result: " + actual);
    }
}
