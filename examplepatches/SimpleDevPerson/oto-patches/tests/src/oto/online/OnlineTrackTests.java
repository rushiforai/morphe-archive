package oto.online;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;
import oto.catalog.OnlineSource;
import oto.queue.QueueOrder;

public final class OnlineTrackTests {
    private OnlineTrackTests() {}

    public static int run() throws Exception {
        long id = OnlineTrack.stableId("dQw4w9WgXcQ");
        check(OnlineTrack.hasOnlineId(id) && !OnlineTrack.hasOnlineId(42L), "ID persistibile riservato ai brani online");
        long stored = QueueOrder.storeTrackId(id, QueueOrder.MANUAL_ENTRY | QueueOrder.PLAYED | 5);
        check(OnlineTrack.baseId(stored) == id && QueueOrder.restoreTrackId(stored) == id, "ID online preservato nella coda prioritaria");
        check(QueueOrder.restoreOccurrenceId(stored, 7) == (QueueOrder.MANUAL_ENTRY | QueueOrder.PLAYED | 7),
                "Stato della voce manuale ripristinato");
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
        String path = "content://com.piyush.music.patched.oto.online.audio/dQw4w9WgXcQ.m4a";
        check("dQw4w9WgXcQ".equals(OnlineSource.videoId(path)), "Sorgente YouTube riproducibile dalla coda");
        check(OnlineSource.videoId("content://media/external/audio/media/9") == null, "Brano locale riconosciuto");
        check(OnlineSource.videoId(path + "/other") == null && OnlineSource.videoId(path + "?other=1") == null, "URI alterati rifiutati");
        List<Integer> tracks = new java.util.ArrayList<>(List.of(1, 2, 3, 4));
        QueueOrder.moveSelectedFirst(tracks, 2);
        check(tracks.equals(List.of(3, 1, 2, 4)), "Risultati rimanenti ordinati dopo il brano scelto");
        check(new AudioStreamInfo("", 129_600, 128, 44_100).label().equals("M4A  ·  130 kb/s  ·  44.1 kHz"),
                "Bitrate dello stream e frequenza effettivi");
        check(new AudioStreamInfo("", 0, 128, 0).label().equals("M4A  ·  128 kb/s"), "Bitrate medio senza frequenza");
        check(new AudioStreamInfo("", -1, -1, 48_000).label().equals("M4A  ·  48 kHz"), "Solo la frequenza disponibile");
        check(new AudioStreamInfo("", -1, -1, -1).label().equals("M4A"), "Nessun separatore o valore fittizio");
        return 18 + streamResolution();
    }

    private static int streamResolution() throws Exception {
        ArrayDeque<Runnable> jobs = new ArrayDeque<>();
        AtomicLong time = new AtomicLong();
        AtomicLong lookups = new AtomicLong();
        StreamResolver<String> resolver = new StreamResolver<>(jobs::add, video -> {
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
