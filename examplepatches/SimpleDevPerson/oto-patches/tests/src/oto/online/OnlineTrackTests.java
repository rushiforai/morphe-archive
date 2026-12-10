package oto.online;

import java.net.URI;

public final class OnlineTrackTests {
    private OnlineTrackTests() {}

    public static int run() {
        long id = OnlineTrack.stableId("dQw4w9WgXcQ");
        check(id < -1, "ID distinto dalla raccolta e dal brano vuoto");
        check(id == OnlineTrack.stableId("dQw4w9WgXcQ"), "ID stabile");
        check(id != OnlineTrack.stableId("M7lc1UVf-VE"), "ID distinti");
        String thumb = "https://yt3.googleusercontent.com/cover=w120-h120-l90-rj";
        String cover = "https://yt3.googleusercontent.com/cover=w768-h768-l90-rj";
        check(OnlineArtwork.fullSize(URI.create(thumb)).equals(cover), "Copertina quadrata in risoluzione maggiore");
        check(OnlineArtwork.fullSize(URI.create(cover)).equals(cover), "Copertina HD preservata");
        String video = "https://i.ytimg.com/vi/id/hqdefault.jpg";
        check(OnlineArtwork.fullSize(URI.create(video)).equals(video), "Miniatura video preservata");
        String landscape = "https://lh3.googleusercontent.com/cover=w120-h68-l90-rj";
        check(OnlineArtwork.fullSize(URI.create(landscape)).equals(landscape), "Proporzioni originali preservate");
        String signed = thumb + "?token=abc";
        check(OnlineArtwork.fullSize(URI.create(signed)).equals(signed), "URL con query preservato");
        return 8;
    }

    private static void check(boolean passed, String label) {
        if (!passed) throw new AssertionError(label);
    }
}
