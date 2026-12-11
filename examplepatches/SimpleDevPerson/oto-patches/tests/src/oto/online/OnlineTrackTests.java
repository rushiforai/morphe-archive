package oto.online;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;

public final class OnlineTrackTests {
    private OnlineTrackTests() {}

    public static int run() throws Exception {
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
        return 8 + streamResolution();
    }

    private static int streamResolution() throws Exception {
        ArrayDeque<Runnable> jobs = new ArrayDeque<>();
        AtomicLong time = new AtomicLong();
        AtomicLong lookups = new AtomicLong();
        StreamResolver resolver = new StreamResolver(jobs::add, video -> {
            long attempt = lookups.incrementAndGet();
            if (video.equals("retry") && attempt == 5) throw new IOException("Timeout");
            return List.of(video + ":" + attempt);
        }, time::get, 100, 1);
        resolver.warm("track");
        Future<List<String>> playing = resolver.request("track");
        check(playing == resolver.request("track") && jobs.size() == 1, "Riproduzione e precaricamento condivisi");
        jobs.remove().run();
        check(playing.get().equals(List.of("track:1")), "Sorgente risolta");
        check(resolver.resolve("track").equals(playing.get()) && jobs.isEmpty(), "Sorgente riutilizzata");
        time.set(100);
        Future<List<String>> expired = resolver.request("track");
        jobs.remove().run();
        check(expired.get().equals(List.of("track:2")), "Scadenza della sorgente");
        resolver.invalidate("track");
        Future<List<String>> refreshed = resolver.request("track");
        jobs.remove().run();
        check(refreshed.get().equals(List.of("track:3")), "Invalidazione della sorgente");
        resolver.warm("other");
        jobs.remove().run();
        Future<List<String>> failed = resolver.request("retry");
        jobs.remove().run();
        try {
            failed.get();
            throw new AssertionError("Errore di rete propagato al player");
        } catch (ExecutionException expected) {
            check(expected.getCause() instanceof IOException, "Causa di rete preservata");
        }
        Future<List<String>> retried = resolver.request("retry");
        jobs.remove().run();
        check(retried.get().equals(List.of("retry:6")), "Nuovo tentativo dopo un errore");
        check(!resolver.request("track").isDone(), "Cache limitata");
        return 8;
    }

    private static void check(boolean passed, String label) {
        if (!passed) throw new AssertionError(label);
    }
}
