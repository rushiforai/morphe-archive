package app.ayham.extension.music.features;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.json.JSONObject;
import org.junit.Test;

import java.nio.ByteBuffer;

public class VideoCanvasTest {
    /** 100 markers over [dur] s, flat at 0.2 with a bump at [peakAt]. */
    private static double[] curve(double dur, double peakAt) {
        int n = 100;
        double step = dur / n;
        double[] h = new double[n * 3];
        for (int i = 0; i < n; i++) {
            double t = i * step;
            h[i * 3] = t;
            h[i * 3 + 1] = step;
            h[i * 3 + 2] = Math.abs(t - peakAt) < 15 ? 1 - Math.abs(t - peakAt) / 30 : 0.2;
        }
        return h;
    }

    @Test
    public void thePartStartsWhereTheMostReplayedRiseStarts() {
        double s = VideoCanvas.partStart(curve(200, 120), 200);
        assertEquals(true, s > 95 && s < 122);
    }

    @Test
    public void aBumpOnlyInTheLast30SecondsIsNoPart() {
        assertEquals(-1, VideoCanvas.partStart(curve(200, 190), 200), 1e-9);
    }

    @Test
    public void withoutACurveThereIsNoPart() {
        // no curve, no part (the clip then takes the storyboard's choice)
        assertEquals(-1, VideoCanvas.partStart(null, 200), 1e-9);
    }

    @Test
    public void aStoppedLookupIsNotAnAnswer() throws Exception {
        // a song without a title is refused before anything is asked online
        boolean[] none = {false};
        assertEquals(null, VideoCanvas.clip("a", "", "Artist", 0, null, 720, none, 0, false, null, () -> true));
        assertEquals(false, none[0]);
        assertEquals(null, VideoCanvas.clip("a", "", "Artist", 0, null, 720, none, 0, false, null, () -> false));
        assertEquals(true, none[0]);
    }

    private static String pick(String title, String artist, String videoTitle, String channel) {
        java.util.List<String[]> v = new java.util.ArrayList<>();
        v.add(new String[]{"v1", videoTitle, channel, "0"});
        String[] got = VideoCanvas.pick(title, VideoCanvas.artists(artist), 0, v);
        return got == null ? null : got[0];
    }

    @Test
    public void theArtistsOwnMusicVideoMatches() {
        assertEquals("v1", pick("Midnight Sun", "Zara Larsson", "Midnight Sun", "Zara Larsson"));
        assertEquals("v1", pick("Midnight Sun", "Zara Larsson", "Zara Larsson - Midnight Sun (Official Music Video)", "ZaraLarssonVEVO"));
        assertEquals(null, pick("Midnight Sun", "Zara Larsson", "Zara Larsson - Midnight Sun (Lyrics)", "Ghosts We Carry"));
        assertEquals(null, pick("Midnight Sun", "Zara Larsson", "Midnight Sun (Lyric Video)", "Zara Larsson"));
        assertEquals(null, pick("Midnight Sun", "Zara Larsson", "Midnight Sun (Zara Larsson cover) in the Live Lounge", "BBCRadio1VEVO"));
        assertEquals(null, pick("Midnight Sun", "Zara Larsson", "Stateside + Zara Larsson", "PinkPantheress"));
        assertEquals(2, VideoCanvas.artists("Taylor Swift & Ed Sheeran").length);
    }

    @Test
    public void lengthsAreReadFromTheResult() {
        assertEquals(225, VideoCanvas.lengthOf("3:45"));
        assertEquals(3723, VideoCanvas.lengthOf("1:02:03"));
        assertEquals(0, VideoCanvas.lengthOf("12M views"));
    }

    @Test
    public void sidxGivesTheFragmentsCoveringThePart() {
        ByteBuffer b = ByteBuffer.allocate(32 + 3 * 12);
        b.putInt(32 + 3 * 12).putInt(0x73696478).putInt(0).putInt(1).putInt(1000).putInt(0).putInt(0).putShort((short) 0).putShort((short) 3);
        for (int i = 0; i < 3; i++) b.putInt(100 * (i + 1)).putInt(5000).putInt(0x90000000);
        VideoCanvas.Sidx s = VideoCanvas.Sidx.parse(b.array(), 0);
        // fragments: 0-5 s (100 B), 5-10 s (200 B), 10-15 s (300 B), from byte 1000
        assertArrayEquals(new long[]{1100, 1299, 5_000_000}, s.range(6, 3, 1000));
        assertArrayEquals(new long[]{1100, 1599, 5_000_000}, s.range(6, 8, 1000));
    }

    /** YouTube with visitor ids id1, id2, ... handed out in turn; an answer names the id it was asked with. */
    private static final class FakeVision implements VideoCanvas.Vision {
        int handedOut;
        boolean down;
        final java.util.List<String> players = new java.util.ArrayList<>();

        @Override
        public JSONObject post(String endpoint, JSONObject body, String visitor) throws Exception {
            if (endpoint.equals("visitor_id")) {
                return new JSONObject().put("responseContext", new JSONObject().put("visitorData", "id" + ++handedOut));
            }
            if (down) throw new java.io.IOException("timeout");
            players.add(visitor);
            return new JSONObject().put("id", visitor);
        }
    }

    private interface WithYouTube {
        void run(FakeVision y) throws Exception;
    }

    private static void withYouTube(WithYouTube t) throws Exception {
        VideoCanvas.Vision real = VideoCanvas.vision;
        FakeVision y = new FakeVision();
        VideoCanvas.vision = y;
        VideoCanvas.resetVisitor();
        try {
            t.run(y);
        } finally {
            VideoCanvas.vision = real;
            VideoCanvas.resetVisitor();
        }
    }

    /** A part whose links are refused for the ids in [bad]; gives the number of the id that worked. */
    private static VideoCanvas.Part refusedFor(String... bad) {
        return p -> {
            String id = p.getString("id");
            if (java.util.Arrays.asList(bad).contains(id)) throw new AudioStream.Refused("HTTP 403");
            return Integer.parseInt(id.substring(2));
        };
    }

    @Test
    public void aRefusedVisitorIdIsReplacedAndTheNewOneKept() throws Exception {
        withYouTube(y -> {
            assertEquals(2, new VideoCanvas.Links("a").fetch(refusedFor("id1")), 0);
            // the next song asks with the id that worked
            assertEquals(2, new VideoCanvas.Links("b").fetch(refusedFor("id1")), 0);
            assertEquals(java.util.Arrays.asList("id1", "id2", "id2"), y.players);
        });
    }

    @Test
    public void threeVisitorIdsAtMostForAVideo() throws Exception {
        withYouTube(y -> {
            VideoCanvas.Links l = new VideoCanvas.Links("a");
            assertThrows(AudioStream.Refused.class, () -> l.fetch(refusedFor("id1", "id2", "id3")));
            assertEquals(java.util.Arrays.asList("id1", "id2", "id3"), y.players);
            // the last refused id is not left for the next song
            new VideoCanvas.Links("b");
            assertEquals("id4", y.players.get(3));
        });
    }

    @Test
    public void anotherErrorKeepsTheVisitorId() throws Exception {
        withYouTube(y -> {
            VideoCanvas.Links l = new VideoCanvas.Links("a");
            assertThrows(java.io.IOException.class, () -> l.fetch(p -> {
                throw new java.io.IOException("HTTP 404");
            }));
            new VideoCanvas.Links("b");
            assertEquals(java.util.Arrays.asList("id1", "id1"), y.players);
        });
    }

    @Test
    public void aNewerIdOfAnotherThreadIsNotDropped() throws Exception {
        withYouTube(y -> {
            VideoCanvas.Links a = new VideoCanvas.Links("a"), b = new VideoCanvas.Links("b"); // both with id1
            assertEquals(2, a.fetch(refusedFor("id1")), 0);
            assertEquals(2, b.fetch(refusedFor("id1")), 0);
            assertEquals(2, y.handedOut);
        });
    }

    @Test
    public void aLostRequestKeepsTheNewId() throws Exception {
        withYouTube(y -> {
            VideoCanvas.Links l = new VideoCanvas.Links("a");
            y.down = true;
            assertThrows(java.io.IOException.class, () -> l.fetch(refusedFor("id1")));
            y.down = false;
            // the old links are refused again, and id2, never refused, is the one asked with
            assertEquals(2, l.fetch(refusedFor("id1")), 0);
            assertEquals(2, y.handedOut);
        });
    }

    @Test
    public void only403IsARefusal() throws Exception {
        assertEquals(AudioStream.Refused.class, errorFor("403 Forbidden").getClass());
        assertEquals(java.io.IOException.class, errorFor("404 Not Found").getClass());
        assertEquals(java.io.IOException.class, errorFor("503 Service Unavailable").getClass());
    }

    /** What a part's request throws when the server answers [status]. */
    private static Exception errorFor(String status) throws Exception {
        try (java.net.ServerSocket s = new java.net.ServerSocket(0, 1, java.net.InetAddress.getByName("127.0.0.1"))) {
            Thread t = new Thread(() -> {
                try (java.net.Socket c = s.accept()) {
                    java.io.BufferedReader r = new java.io.BufferedReader(new java.io.InputStreamReader(c.getInputStream()));
                    for (String line; (line = r.readLine()) != null && !line.isEmpty(); ) ;
                    c.getOutputStream().write(("HTTP/1.1 " + status + "\r\nContent-Length: 0\r\nConnection: close\r\n\r\n").getBytes("US-ASCII"));
                } catch (java.io.IOException ignored) {
                }
            });
            t.setDaemon(true);
            t.start();
            return assertThrows(Exception.class, () -> VideoCanvas.get("http://127.0.0.1:" + s.getLocalPort() + "/v?a=1", 0, 9, new java.io.ByteArrayOutputStream(), 100));
        }
    }
}
