package oto.tests;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLDecoder;
import java.net.URLStreamHandler;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import oto.album.TracklistTests;
import oto.audiotools.AudioToolsTests;
import oto.lastfm.DeliveryQueue;
import oto.lastfm.LastFmClient;
import oto.lastfm.Listening;
import oto.lastfm.ScrobblePrefsTests;
import oto.lyrics.LyricsTests;
import oto.online.OnlineTrackTests;
import oto.queue.GenreOrder;
import oto.queue.QueueOrder;
import oto.queue.QueueSections;
import oto.sources.CatalogLinks;

public final class PatchTests {
    private static int assertions;
    private static final long SHUFFLE = QueueOrder.SHUFFLE;
    private static final long MANUAL = QueueOrder.MANUAL_ENTRY;
    private static final long START = 1_800_000_000_000L;
    private static final Listening.Track TRACK = new Listening.Track("Björk & friends", "A+B", "Album", "Artista", 60_000);

    public static void main(String[] args) throws Exception {
        priorityQueue();
        genrePlayback();
        queueReorder();
        queueRemoval();
        upcomingPick();
        upcomingPickWithEarlier();
        promoteUpcomingThrough();
        queueSections();
        rewindQueue();
        listening();
        lastFm();
        mobileLogin();
        trackSources();
        assertions += ScrobblePrefsTests.run();
        assertions += TracklistTests.run();
        assertions += OnlineTrackTests.run();
        assertions += LyricsTests.run();
        assertions += AudioToolsTests.run();
        System.out.println("PASS: " + assertions + " checks (queue, Last.fm, album tracklists, track sources, lyrics, audio tools)");
    }

    private static void promoteUpcomingThrough() {
        long current = SHUFFLE | 1, manual = MANUAL | 2;
        long first = SHUFFLE | 3, selected = SHUFFLE | 4, remaining = SHUFFLE | 5;
        List<Long> playing = List.of(current, manual, first, selected, remaining);
        eq(2, QueueOrder.promotionTarget(playing, Long::longValue, 0, first));
        eq(3, QueueOrder.promotionTarget(playing, Long::longValue, 0, selected));
        eq(-1, QueueOrder.promotionTarget(playing, Long::longValue, 0, manual));
        eq(-1, QueueOrder.promotionTarget(playing, Long::longValue, 0, current));
        eq(-1, QueueOrder.promotionTarget(playing, Long::longValue, 0, SHUFFLE | 99));
        eq(-1, QueueOrder.promotionTarget(playing, Long::longValue, -1, selected));

        List<Long> promoted = new ArrayList<>(playing);
        QueueOrder.promoteUpcoming(promoted, 2, 3, true, item -> item | MANUAL);
        eq(List.of(current, manual, first | MANUAL, selected | MANUAL, remaining), promoted);
        eq(3, QueueOrder.queueEnd(promoted, Long::longValue, 0));
        eq(1, QueueOrder.next(promoted, Long::longValue, 0, "NONE", false));
        eq(2, QueueOrder.next(promoted, Long::longValue, 1, "NONE", false));
        eq(-1, QueueOrder.promotionTarget(promoted, Long::longValue, 0, selected));
        eq(4, QueueOrder.promotionTarget(promoted, Long::longValue, 0, remaining));

        List<Long> single = new ArrayList<>(playing);
        QueueOrder.promoteUpcoming(single, 2, 3, false, item -> item | MANUAL);
        eq(List.of(current, manual, selected | MANUAL, first, remaining), single);
        eq(2, QueueOrder.queueEnd(single, Long::longValue, 0));
        eq(2, QueueOrder.next(single, Long::longValue, 1, "NONE", false));
        QueueOrder.promoteUpcoming(single, 3, 3, false, item -> item | MANUAL);
        eq(List.of(current, manual, selected | MANUAL, first | MANUAL, remaining), single);
    }

    private static void trackSources() {
        eq(true, CatalogLinks.matches("Déjà Vu", "Beyoncé", 240000, "Deja Vu", "Beyonce", 239000));
        eq(false, CatalogLinks.matches("Déjà Vu", "Beyoncé", 240000, "Déjà Vu (Live)", "Beyoncé", 240000));
        eq(false, CatalogLinks.matches("Déjà Vu", "Beyoncé", 240000, "Déjà Vu", "Beyoncé", 248000));
        eq(false, CatalogLinks.matches("Déjà Vu", "Beyoncé", 240000, "Déjà Vu", "Olivia Rodrigo", 240000));
        String path = "/track/3OHfY25tqY28d16oZczHc8";
        eq("https://open.spotify.com" + path, CatalogLinks.spotifyTrack("https://open.spotify.com/intl-it" + path + "?si=demo"));
        eq("https://open.spotify.com" + path, CatalogLinks.spotifyTrack("https://open.spotify.com" + path + "/"));
        eq("https://open.spotify.com" + path, CatalogLinks.spotifyTrack("spotify:track:3OHfY25tqY28d16oZczHc8"));
        eq("", CatalogLinks.spotifyTrack("spotify:album:3OHfY25tqY28d16oZczHc8"));
        eq("", CatalogLinks.spotifyTrack("spotify:track:3OHfY25tqY28d16oZczHc8?extra"));
        eq("", CatalogLinks.spotifyTrack("https://open.spotify.com.example.org" + path));
        eq("", CatalogLinks.spotifyTrack("https://open.spotify.com@other.example" + path));
        eq("https://music.youtube.com/watch?v=dQw4w9WgXcQ",
                CatalogLinks.youtubeMusicTrack("https://www.youtube.com/watch?list=demo&v=dQw4w9WgXcQ"));
        eq("https://music.youtube.com/watch?v=dQw4w9WgXcQ",
                CatalogLinks.youtubeMusicTrack("https://youtu.be/dQw4w9WgXcQ?t=5"));
        eq("", CatalogLinks.youtubeMusicTrack("https://music.youtube.com/watch?v=wrong"));
        eq("https://canvaz.scdn.co/upload/video/example.cnvs.mp4",
                CatalogLinks.canvasVideo("https://canvaz.scdn.co/upload/video/example.cnvs.mp4"));
        eq("", CatalogLinks.canvasVideo("https://canvaz.scdn.co.example.org/example.mp4"));
        eq("", CatalogLinks.canvasVideo("http://canvaz.scdn.co/example.mp4"));
    }

    private static void genrePlayback() {
        Map<Long, List<String>> genres = Map.of(1L, List.of(" Rock ", "Soul"), 2L, List.of("jazz"),
                3L, List.of("rock"), 4L, List.of("Funk", "SOUL"), 5L, List.of(), 6L, List.of("<unknown>"));
        ArrayList<Long> songs = new ArrayList<>(List.of(2L, 3L, 5L, 1L, 4L, 6L));
        GenreOrder.arrange(songs, 3, genres::get, new Random(2));
        eq(1L, songs.get(0));
        eq(Set.of(3L, 4L), Set.copyOf(songs.subList(1, 3)));
        eq(Set.of(2L, 5L, 6L), Set.copyOf(songs.subList(3, 6)));
        songs.replaceAll(song -> song | SHUFFLE);
        int next = QueueOrder.next(songs, Long::longValue, 0, "NONE", false);
        eq(1, next);
        eq(QueueSections.MANUAL, QueueSections.forTimeline(songs, Long::longValue, next).before(songs.get(0)));
        eq(0, QueueSections.forTimeline(songs, Long::longValue, next).before(songs.get(next)));
        eq(QueueSections.UPCOMING, QueueSections.forTimeline(songs, Long::longValue, next).before(songs.get(next + 1)));

        ArrayList<Long> unknown = new ArrayList<>(List.of(2L, 3L, 5L, 4L, 6L));
        GenreOrder.arrange(unknown, 4, genres::get, new Random(2));
        eq(6L, unknown.get(0));
        eq(Set.of(2L, 3L, 4L, 5L), Set.copyOf(unknown.subList(1, 5)));
        ArrayList<Long> single = new ArrayList<>(List.of(1L));
        GenreOrder.arrange(single, 0, genres::get, new Random(2));
        eq(List.of(1L), single);
    }

    private static void priorityQueue() {
        long a = SHUFFLE | 1, b = SHUFFLE | 2, c = SHUFFLE | 3, d = SHUFFLE | 4;
        long x = MANUAL | 5, y = MANUAL | 6, z = MANUAL | 7;
        ArrayList<Long> playing = new ArrayList<>(List.of(a, b, c, d));
        long preload = playing.get(1);
        add(playing, 0, -1, x, y);
        eq(List.of(a, x, y, b, c, d), playing);
        eq(1, next(playing, 0, "NONE", true));
        eq(2, next(playing, 1, "NONE", true));
        eq(b, preload);
        eq(false, Objects.equals(preload, playing.get(1)));
        add(playing, 2, -1, z);
        eq(List.of(a, x, y, z, b, c, d), playing);
        eq(3, next(playing, 2, "NONE", false));
        eq(4, next(playing, 3, "NONE", false));
        eq(b, playing.get(4));
        add(playing, 0, 1, MANUAL | 8);
        eq(MANUAL | 8, playing.get(1));
        playing.add(2, playing.remove(4));
        playing.remove(x);
        eq(List.of(a, MANUAL | 8, z, y, b, c, d), playing);
        eq(d, playing.get(playing.size() - 1));
        eq(c, playing.get(playing.size() - 2));
        eq(playing.size() - 1, next(playing, playing.size() - 1, "NONE", false));
        eq(0, next(playing, playing.size() - 1, "ALL", false));
        eq(-1, next(playing, 0, "THIS", false));
        eq(1, next(playing, 0, "THIS", true));
        playing.set(1, playing.get(1) | QueueOrder.PLAYED);
        playing.set(2, playing.get(2) | QueueOrder.PLAYED);
        playing.set(3, playing.get(3) | QueueOrder.PLAYED);
        eq(4, next(playing, 0, "ALL", false));
        eq(4, next(playing, 3, "NONE", false));
        eq(0, next(playing, 6, "ALL", false));
        eq(false, QueueOrder.pending(-1));
        eq(false, QueueOrder.scoped(-1));
        eq(42L, QueueOrder.storeTrackId(42L, 3L));
        eq(-5L, QueueOrder.storeTrackId(-5L, y));
        long tagged = QueueOrder.storeTrackId(42L, y);
        eq(42L, QueueOrder.restoreTrackId(tagged));
        eq(MANUAL | 9, QueueOrder.restoreOccurrenceId(tagged, 9));
        eq(MANUAL | 10, QueueOrder.restoreOccurrenceId(tagged, 10));
        eq(MANUAL | QueueOrder.PLAYED | 10,
                QueueOrder.restoreOccurrenceId(QueueOrder.storeTrackId(42L, y | QueueOrder.PLAYED), 10));
        eq(y, QueueOrder.coverOccurrenceId(y | QueueOrder.PLAYED | QueueOrder.HISTORY_END));
        eq(SHUFFLE | 11, QueueOrder.coverOccurrenceId(SHUFFLE | 11 | QueueOrder.HISTORY_END));
        eq(-1L, QueueOrder.coverOccurrenceId(-1L));
        eq(SHUFFLE | 11, QueueOrder.restoreOccurrenceId(QueueOrder.storeTrackId(42L, a), 11));
    }

    private static int next(List<Long> playing, int position, String repeat, boolean manual) {
        return QueueOrder.next(playing, Long::longValue, position, repeat, manual);
    }

    private static void queueReorder() {
        long a = SHUFFLE | 1, b = MANUAL | QueueOrder.PLAYED | 2, c = SHUFFLE | 3;
        long x = MANUAL | 4, y = MANUAL | 5, d = SHUFFLE | 6, e = SHUFFLE | 7;
        ArrayList<Long> playing = new ArrayList<>(List.of(a, b, c, x, y, d, e));
        int current = 2;

        eq(true, QueueOrder.canReorder(playing, Long::longValue, current, 0, 0));
        eq(true, QueueOrder.canReorder(playing, Long::longValue, current, 0, 1));
        playing.add(1, playing.remove(0));
        eq(c, playing.get(current));
        eq(a, playing.get(current - 1));

        eq(true, QueueOrder.canReorder(playing, Long::longValue, current, 3, 3));
        eq(true, QueueOrder.canReorder(playing, Long::longValue, current, 4, 3));
        playing.add(3, playing.remove(4));
        eq(y, playing.get(next(playing, current, "NONE", true)));
        eq(QueueSections.MANUAL, QueueSections.forTimeline(playing, Long::longValue, current).before(b));
        eq(QueueSections.UPCOMING, QueueSections.forTimeline(playing, Long::longValue, current).before(d));

        eq(true, QueueOrder.canReorder(playing, Long::longValue, current, 2, 2));
        eq(true, QueueOrder.canReorder(playing, Long::longValue, current, 1, 2));
        eq(true, QueueOrder.canReorder(playing, Long::longValue, current, 1, 3));
        eq(true, QueueOrder.canReorder(playing, Long::longValue, current, 3, 1));
        eq(false, QueueOrder.canReorder(playing, Long::longValue, current, 4, 5));
        eq(true, QueueOrder.canReorder(playing, Long::longValue, current, 5, 6));
        eq(false, QueueOrder.canReorder(playing, Long::longValue, current, -1, 1));
        eq(false, QueueOrder.canReorder(playing, Long::longValue, current, 4, 7));

        int boundary = QueueOrder.queueEnd(playing, Long::longValue, current);
        eq(4, boundary);
        eq(-1, QueueOrder.queueEndSource(boundary, 5, 6));
        int boundarySource = QueueOrder.queueEndSource(boundary, current, 4);
        eq(current, boundarySource);
        playing.set(boundarySource, playing.get(boundarySource) | QueueOrder.HISTORY_END);
        playing.add(4, playing.remove(current));
        current = 4;
        eq(c, playing.get(current) & ~QueueOrder.HISTORY_END);
        eq(y, playing.get(next(playing, current, "NONE", true)));
        playing.add(5, playing.remove(6));
        eq(QueueSections.UPCOMING, QueueSections.forTimeline(playing, Long::longValue, current).before(e));
    }

    private static void upcomingPick() {
        long a = SHUFFLE | 1, b = SHUFFLE | 2, c = SHUFFLE | 3, d = SHUFFLE | 4;
        ArrayList<Long> playing = new ArrayList<>(List.of(a, b, c, d));
        eq(1, QueueOrder.upcomingPickPosition(playing, Long::longValue, 0, 3));
        eq(List.of(a, b, c, d), playing);
        int current = QueueOrder.promoteUpcomingPick(playing, Long::longValue, 0, 3);
        eq(1, current);
        eq(List.of(a, d, b, c), playing);
        eq(b, playing.get(next(playing, current, "NONE", false)));
        QueueSections sections = QueueSections.forTimeline(playing, Long::longValue, current);
        eq(QueueSections.MANUAL, sections.before(a));
        eq(0, sections.before(d));
        eq(QueueSections.UPCOMING, sections.before(b));

        long x = MANUAL | 5, y = MANUAL | 6;
        playing = new ArrayList<>(List.of(a, x, y, b, c, d));
        current = QueueOrder.promoteUpcomingPick(playing, Long::longValue, 0, 4);
        eq(1, current);
        eq(List.of(a, c, x, y, b, d), playing);
        eq(x, playing.get(next(playing, current, "NONE", true)));
        eq(3, QueueOrder.upcomingPickPosition(playing, Long::longValue, current, 3));
        eq(2, QueueOrder.upcomingPickPosition(playing, Long::longValue, current, 2));
        eq(0, QueueOrder.upcomingPickPosition(playing, Long::longValue, current, 0));
        eq(-1, QueueOrder.upcomingPickPosition(playing, Long::longValue, current, -1));
        eq(6, QueueOrder.upcomingPickPosition(playing, Long::longValue, current, 6));
        eq(List.of(a, c, x, y, b, d), playing);
    }

    private static void upcomingPickWithEarlier() {
        long a = SHUFFLE | 1, b = SHUFFLE | 2, c = SHUFFLE | 3, d = SHUFFLE | 4;
        long manual = MANUAL | 5;
        long selected = c | QueueOrder.HISTORY_END;
        List<Long> playing = List.of(a, manual, b, selected, d);
        QueueSections sections = QueueSections.forTimeline(playing, Long::longValue, 3);
        eq(QueueSections.MANUAL, sections.before(a));
        eq(0, sections.before(b));
        eq(0, sections.before(selected));
        eq(QueueSections.UPCOMING, sections.before(d));
        eq(manual, playing.get(next(playing, 3, "NONE", false)));
        eq(QueueSections.UPCOMING, QueueSections.forTimeline(playing, Long::longValue, 2).before(d));
    }

    private static void queueSections() {
        long a = SHUFFLE | 1, b = SHUFFLE | 2, c = SHUFFLE | 3;
        long x = MANUAL | 4, y = MANUAL | 5;
        QueueSections sections = QueueSections.forTimeline(List.of(a, b, c), Long::longValue, 0);
        eq(QueueSections.MANUAL, sections.before(a));
        eq(QueueSections.UPCOMING, sections.before(b));
        eq(0, sections.before(c));

        sections = QueueSections.forTimeline(List.of(a, x, y, b, c), Long::longValue, 0);
        eq(QueueSections.MANUAL, sections.before(a));
        eq(0, sections.before(x));
        eq(0, sections.before(y));
        eq(QueueSections.UPCOMING, sections.before(b));
        eq(0, sections.after(c));

        long playedX = x | QueueOrder.PLAYED;
        long playedY = y | QueueOrder.PLAYED;
        eq(sections, QueueSections.forTimeline(List.of(a, playedX, y, b, c), Long::longValue, 1));
        eq(sections, QueueSections.forTimeline(List.of(a, playedX, playedY, b, c), Long::longValue, 2));
        eq(sections, QueueSections.forTimeline(List.of(a, playedX, playedY, b, c), Long::longValue, 0));

        sections = QueueSections.forTimeline(List.of(a, playedX, playedY, b, c), Long::longValue, 3);
        eq(QueueSections.MANUAL, sections.before(a));
        eq(0, sections.before(b));
        eq(QueueSections.UPCOMING, sections.before(c));

        sections = QueueSections.forTimeline(List.of(a, playedX, y), Long::longValue, 1);
        eq(QueueSections.MANUAL, sections.before(a));
        eq(0, sections.before(y));
        eq(QueueSections.UPCOMING_EMPTY, sections.after(y));
        eq(0, sections.before(playedX));

        sections = QueueSections.forTimeline(List.of(a, b, c), Long::longValue, 2);
        eq(QueueSections.MANUAL, sections.before(a));
        eq(0, sections.before(c));
        eq(QueueSections.UPCOMING_EMPTY, sections.after(c));
        eq(0, sections.after(-1));

        sections = QueueSections.forTimeline(List.of(a, b), Long::longValue, -1);
        eq(QueueSections.MANUAL_EMPTY | QueueSections.UPCOMING, sections.before(a));
    }

    private static void add(ArrayList<Long> playing, int position, int requested, Long... songs) {
        playing.addAll(QueueOrder.insert(playing, Long::longValue, position, requested), List.of(songs));
    }

    private static void queueRemoval() {
        long a = SHUFFLE | 1, b = SHUFFLE | 2, c = SHUFFLE | 3, d = SHUFFLE | 4;
        long manual = MANUAL | 5;
        List<Long> playing = new ArrayList<>(List.of(a, b, c | QueueOrder.HISTORY_END, manual, d));

        eq(-1, QueueOrder.replacementHistoryEnd(playing, Long::longValue, 0, 4));
        eq(-1, QueueOrder.replacementHistoryEnd(playing, Long::longValue, 0, 3));
        eq(-1, QueueOrder.replacementHistoryEnd(playing, Long::longValue, 1, 2));
        int boundary = QueueOrder.replacementHistoryEnd(playing, Long::longValue, 0, 2);
        eq(1, boundary);
        playing.set(boundary, playing.get(boundary) | QueueOrder.HISTORY_END);
        playing.remove(2);
        QueueSections sections = QueueSections.forTimeline(playing, Long::longValue, 0);
        eq(0, sections.before(playing.get(1)));
        eq(QueueSections.UPCOMING, sections.before(d));
        eq(2, QueueOrder.next(playing, Long::longValue, 0, "NONE", false));
    }

    private static void rewindQueue() {
        long a = SHUFFLE | 1, b = SHUFFLE | 2, c = SHUFFLE | 3, d = SHUFFLE | 4;
        long x = MANUAL | 5, y = MANUAL | 6;
        long markedC = c | QueueOrder.HISTORY_END;
        List<Long> playing = List.of(a, b, markedC, x, d);
        QueueSections sections = QueueSections.forTimeline(playing, Long::longValue, 0);
        eq(QueueSections.MANUAL, sections.before(a));
        eq(0, sections.before(b));
        eq(0, sections.before(markedC));
        eq(0, sections.before(x));
        eq(QueueSections.UPCOMING, sections.before(d));
        eq(2, QueueOrder.upcomingPickPosition(playing, Long::longValue, 0, 2));
        eq(1, QueueOrder.upcomingPickPosition(playing, Long::longValue, 0, 4));
        eq(3, next(playing, 0, "NONE", true));
        ArrayList<Long> extended = new ArrayList<>(playing);
        add(extended, 0, -1, y);
        eq(List.of(a, b, markedC, x, y, d), extended);
        eq(1, next(List.of(a, b, markedC, d), 0, "NONE", false));
        eq(QueueSections.UPCOMING, QueueSections.forTimeline(List.of(a, b, c, d), Long::longValue, 0).before(b));
        long stored = QueueOrder.storeTrackId(42L, markedC);
        eq(42L, QueueOrder.restoreTrackId(stored));
        eq(SHUFFLE | QueueOrder.HISTORY_END | 23, QueueOrder.restoreOccurrenceId(stored, 23));
        eq(false, QueueOrder.consumed(markedC));
    }

    private static void listening() {
        Listening listening = new Listening();
        listening.start(new Listening.Track("Artist", "Short", "Album", null, 30_000));
        eq(null, sample(listening, 0, 0, true));
        eq(null, sample(listening, 25_000, 25_000, true));
        listening.start(TRACK);
        eq(null, sample(listening, 0, 0, true));
        eq(null, sample(listening, 10_000, 10_000, false));
        eq(null, sample(listening, 55_000, 10_000, false));
        eq(null, sample(listening, 56_000, 10_000, true));
        listening.discontinuity();
        eq(null, sample(listening, 56_010, 38_000, true));
        eq(null, sample(listening, 76_009, 57_999, true));
        Listening.Play first = sample(listening, 76_010, 58_000, true);
        eq(START / 1000, first.timestamp);
        eq(null, sample(listening, 77_000, 59_000, true));
        listening.start(TRACK);
        eq(null, sample(listening, 78_000, 0, true));
        eq(START / 1000 + 78, sample(listening, 108_000, 30_000, true).timestamp);
        listening.start(new Listening.Track("Artist", "Long", null, null, 700_000));
        sample(listening, 0, 0, true);
        eq(null, sample(listening, 239_999, 239_999, true));
        eq(START / 1000, sample(listening, 240_000, 240_000, true).timestamp);
        listening.start(TRACK);
        sample(listening, 0, 10_000, true);
        eq(null, sample(listening, 500, 48_000, true));
        eq(null, sample(listening, 10_500, 58_000, true));
    }

    private static Listening.Play sample(Listening listening, long now, long position, boolean playing) {
        return listening.sample(now, START + now, position, playing);
    }

    private static void lastFm() throws Exception {
        AtomicInteger posts = new AtomicInteger();
        AtomicReference<Throwable> serverError = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/2.0/", exchange -> {
            try {
                reply(exchange, posts);
            } catch (Throwable error) {
                serverError.set(error);
                respond(exchange, 500, "<lfm status=\"failed\"><error code=\"16\"/></lfm>");
            } finally {
                exchange.close();
            }
        });
        server.start();
        Path file = Files.createTempFile("oto-outbox", ".bin");
        try {
            LastFmClient client = new LastFmClient(new URL("http://127.0.0.1:" + server.getAddress().getPort() + "/2.0/"),
                    "fake-key", "fake-secret");
            eq("token-test", client.token());
            LastFmClient.Session session = client.session("token-test");
            eq("test-user", session.name);
            eq("test-session", session.key);
            client.nowPlaying(session.key, TRACK);
            client.favorite(session.key, TRACK, true);
            client.favorite(session.key, TRACK, false);
            Listening.Track info = client.fillAlbum(new Listening.Track(TRACK.artist, TRACK.title, "", null, TRACK.duration));
            eq("Album trovato", info.album);
            eq("Artista album", info.albumArtist);
            LastFmClient.Statistics stats = client.statistics("test-user", LastFmClient.Period.MONTH);
            eq(3_000_000_001L, stats.total);
            eq(2, stats.tracks.size());
            eq("A+B", stats.tracks.get(0).name);
            eq("Björk & friends", stats.tracks.get(0).artist);
            eq(12L, stats.tracks.get(0).plays);
            eq("Z", stats.tracks.get(1).name);
            eq("Björk & friends", stats.artists.get(0).name);
            eq("", stats.artists.get(0).artist);
            eq(0, stats.albums.size());
            eq("Album", client.statistics("other-user", LastFmClient.Period.ALL_TIME).albums.get(0).name);
            LastFmClient.Statistics week = client.statistics("test-user", LastFmClient.Period.WEEK);
            eq(0, week.tracks.size());
            try {
                client.statistics("missing-user", LastFmClient.Period.WEEK);
                throw new AssertionError("Expected missing profile to fail");
            } catch (LastFmClient.ApiError error) {
                eq(6, error.code);
                eq(false, error.requiresPro());
            }
            try {
                client.statistics("pro-required", LastFmClient.Period.WEEK);
                throw new AssertionError("Expected restricted Last.fm statistics to fail");
            } catch (LastFmClient.ApiError error) {
                eq(33, error.code);
                eq(true, error.requiresPro());
            }
            Listening.Play play = new Listening.Play(TRACK, START / 1000);
            FileStore store = new FileStore(file);
            store.write(new DeliveryQueue.Entry("1", "account-a", play));
            eq(DeliveryQueue.Result.SENT, new DeliveryQueue(store).sendFirst("account-b", candidate ->
                    client.scrobble(session.key, candidate)));
            eq(0, posts.get());
            eq(DeliveryQueue.Result.RETRY, new DeliveryQueue(store).sendFirst("account-a",
                    candidate -> client.scrobble(session.key, candidate)));
            store = new FileStore(file);
            eq("A+B", store.first("account-a").play.track.title);
            eq(DeliveryQueue.Result.RETRY, new DeliveryQueue(store).sendFirst("account-a",
                    candidate -> client.scrobble(session.key, candidate)));
            eq(DeliveryQueue.Result.REAUTHENTICATE, new DeliveryQueue(store).sendFirst("account-a",
                    candidate -> client.scrobble(session.key, candidate)));
            eq(START / 1000, store.first("account-a").play.timestamp);
            eq(DeliveryQueue.Result.SENT, new DeliveryQueue(store).sendFirst("account-a",
                    candidate -> client.scrobble(session.key, candidate)));
            eq(null, new FileStore(file).first("account-a"));
            store.write(new DeliveryQueue.Entry("2", "account-a", play));
            eq(DeliveryQueue.Result.DISCARDED, new DeliveryQueue(store).sendFirst("account-a",
                    candidate -> client.scrobble(session.key, candidate)));
            eq(null, store.first("account-a"));
            eq(5, posts.get());
            eq(null, serverError.get());
        } finally {
            server.stop(0);
            Files.deleteIfExists(file);
        }
    }

    private static void mobileLogin() throws Exception {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        AtomicReference<String> requestMethod = new AtomicReference<>();
        URL endpoint = new URL(null, "https://lastfm.invalid/2.0/", new URLStreamHandler() {
            @Override protected URLConnection openConnection(URL url) {
                return new HttpURLConnection(url) {
                    @Override public void connect() {}
                    @Override public void disconnect() {}
                    @Override public boolean usingProxy() { return false; }
                    @Override public OutputStream getOutputStream() {
                        requestMethod.set(getRequestMethod());
                        return body;
                    }
                    @Override public int getResponseCode() { return 200; }
                    @Override public InputStream getInputStream() {
                        String session = "<lfm status=\"ok\"><session><name>test-user</name><key>test-session</key></session></lfm>";
                        return new ByteArrayInputStream(session.getBytes(StandardCharsets.UTF_8));
                    }
                };
            }
        });
        LastFmClient client = new LastFmClient(endpoint, "fake-key", "fake-secret");
        LastFmClient.Session session = client.mobileSession("test@example.invalid", "p@ss +&é");
        eq("POST", requestMethod.get());
        Map<String, String> fields = fields(body.toString(StandardCharsets.UTF_8));
        String signature = fields.remove("api_sig");
        eq(Map.of("method", "auth.getMobileSession", "api_key", "fake-key",
                "username", "test@example.invalid", "password", "p@ss +&é"), fields);
        eq(LastFmClient.signature(fields, "fake-secret"), signature);
        eq("test-user", session.name);
        eq("test-session", session.key);
        try {
            new LastFmClient(new URL("http://lastfm.invalid/2.0/"), "fake-key", "fake-secret")
                    .mobileSession("test-user", "fake-password");
            throw new AssertionError("Expected HTTP mobile login to be rejected");
        } catch (IOException error) {
            eq("Last.fm mobile login requires HTTPS", error.getMessage());
        }
    }

    private static void reply(HttpExchange exchange, AtomicInteger posts) throws IOException {
        boolean post = "POST".equals(exchange.getRequestMethod());
        String encoded = post ? new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)
                : exchange.getRequestURI().getRawQuery();
        Map<String, String> fields = fields(encoded);
        String signature = fields.remove("api_sig");
        String method = fields.get("method");
        if (method.startsWith("user.")) {
            if (post || signature != null || fields.containsKey("sk") || !"fake-key".equals(fields.get("api_key"))) {
                throw new AssertionError("Expected unsigned Last.fm profile request");
            }
            String user = fields.get("user");
            if ("user.getInfo".equals(method)) {
                if ("missing-user".equals(user)) {
                    respond(exchange, 404, "<lfm status=\"failed\"><error code=\"6\"/></lfm>");
                } else if ("pro-required".equals(user)) {
                    respond(exchange, 403, "<lfm status=\"failed\"><error code=\"33\">Pro Required</error></lfm>");
                } else {
                    respond(exchange, 200, "<lfm status=\"ok\"><user><name>Test</name><playcount>3000000001</playcount></user></lfm>");
                }
                return;
            }
            String period = fields.get("period");
            if (!"5".equals(fields.get("limit")) || !("test-user".equals(user) && ("1month".equals(period) || "7day".equals(period))
                    || "other-user".equals(user) && "overall".equals(period))) {
                throw new AssertionError("Expected correct Last.fm username and ranking period");
            }
            String ranking;
            switch (method) {
                case "user.getTopTracks":
                    ranking = "7day".equals(period) ? "<toptracks/>" : "<toptracks>"
                            + "<track><name>A+B</name><playcount>12</playcount><artist><name>Björk &amp; friends</name></artist></track>"
                            + "<track><artist><name>Band</name></artist><name>Z</name><playcount>3</playcount></track></toptracks>";
                    break;
                case "user.getTopArtists":
                    ranking = "<topartists><artist><name>Björk &amp; friends</name><playcount>19</playcount></artist></topartists>";
                    break;
                case "user.getTopAlbums":
                    ranking = "overall".equals(period) ? "<topalbums><album><name>Album</name><playcount>42</playcount>"
                            + "<artist><name>Band</name></artist></album></topalbums>" : "<topalbums/>";
                    break;
                default: throw new AssertionError("Unexpected statistics method");
            }
            respond(exchange, 200, "<lfm status=\"ok\">" + ranking + "</lfm>");
            return;
        }
        if (!LastFmClient.signature(fields, "fake-secret").equals(signature)) throw new AssertionError("Invalid API signature");
        if ("auth.getToken".equals(method)) {
            if (post) throw new AssertionError("Expected GET");
            respond(exchange, 200, "<lfm status=\"ok\"><token>token-test</token></lfm>");
        } else if ("auth.getSession".equals(method)) {
            if (post || !"token-test".equals(fields.get("token"))) throw new AssertionError("Token exchange");
            respond(exchange, 200, "<lfm status=\"ok\"><session><name>test-user</name><key>test-session</key></session></lfm>");
        } else if ("track.updateNowPlaying".equals(method) || "track.love".equals(method) || "track.unlove".equals(method)) {
            if (!post || !"test-session".equals(fields.get("sk")) || !"A+B".equals(fields.get("track"))
                    || fields.containsKey("timestamp")) throw new AssertionError("Now Playing or favorite payload");
            respond(exchange, 200, "<lfm status=\"ok\"/>");
        } else if ("track.getInfo".equals(method)) {
            if (post || !"A+B".equals(fields.get("track")) || fields.containsKey("sk")) throw new AssertionError("Album lookup payload");
            respond(exchange, 200, "<lfm status=\"ok\"><track><album><artist>Artista album</artist><title>Album trovato</title></album></track></lfm>");
        } else {
            if (!post || !"track.scrobble".equals(method) || !"test-session".equals(fields.get("sk"))
                    || !"Björk & friends".equals(fields.get("artist")) || !"A+B".equals(fields.get("track"))
                    || !Long.toString(START / 1000).equals(fields.get("timestamp"))) throw new AssertionError("Scrobble payload");
            switch (posts.incrementAndGet()) {
                case 1: respond(exchange, 503, ""); break;
                case 2: respond(exchange, 200, "<lfm status=\"failed\"><error code=\"16\"/></lfm>"); break;
                case 3: respond(exchange, 403, "<lfm status=\"failed\"><error code=\"9\"/></lfm>"); break;
                case 4: respond(exchange, 200, "<lfm status=\"ok\"><scrobbles accepted=\"1\" ignored=\"0\"/></lfm>"); break;
                default: respond(exchange, 200, "<lfm status=\"ok\"><scrobbles accepted=\"0\" ignored=\"1\"/></lfm>");
            }
        }
    }

    private static Map<String, String> fields(String encoded) {
        Map<String, String> fields = new TreeMap<>();
        for (String part : encoded.split("&")) {
            String[] pair = part.split("=", 2);
            fields.put(pair[0], URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
        }
        return fields;
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, response.length);
        exchange.getResponseBody().write(response);
    }

    private static final class FileStore implements DeliveryQueue.Store {
        private final Path file;

        FileStore(Path file) { this.file = file; }

        void write(DeliveryQueue.Entry entry) throws IOException {
            try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(file))) {
                out.writeUTF(entry.id);
                out.writeUTF(entry.account);
                out.writeUTF(entry.play.track.artist);
                out.writeUTF(entry.play.track.title);
                out.writeUTF(entry.play.track.album);
                out.writeUTF(entry.play.track.albumArtist);
                out.writeLong(entry.play.track.duration);
                out.writeLong(entry.play.timestamp);
            }
        }

        @Override public DeliveryQueue.Entry first(String account) {
            try {
                if (Files.size(file) == 0) return null;
                try (DataInputStream in = new DataInputStream(Files.newInputStream(file))) {
                    String id = in.readUTF();
                    String savedAccount = in.readUTF();
                    if (!account.equals(savedAccount)) return null;
                    Listening.Track track = new Listening.Track(in.readUTF(), in.readUTF(), in.readUTF(), in.readUTF(), in.readLong());
                    return new DeliveryQueue.Entry(id, account, new Listening.Play(track, in.readLong()));
                }
            } catch (IOException error) {
                throw new AssertionError(error);
            }
        }

        @Override public void remove(String id) {
            try {
                Files.write(file, new byte[0]);
            } catch (IOException error) {
                throw new AssertionError(error);
            }
        }
    }

    private static void eq(Object expected, Object actual) {
        assertions++;
        if (!Objects.equals(expected, actual)) throw new AssertionError("Expected " + expected + ", got " + actual);
    }
}
