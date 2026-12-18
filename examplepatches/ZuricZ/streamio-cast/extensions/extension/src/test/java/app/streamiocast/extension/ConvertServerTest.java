package app.streamiocast.extension;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class ConvertServerTest {
    private ConvertServer server;
    private int port;
    private File log;

    @Before
    public void start() throws IOException {
        log = File.createTempFile("convert", ".log");
        // echo stands in for ffmpeg: the "stream" is the arguments it was given.
        server = new ConvertServer("/bin/echo", log, () -> "secret");
        port = server.start(0);
    }

    @After
    public void stop() {
        server.stop();
        //noinspection ResultOfMethodCallIgnored
        log.delete();
    }

    private String[] get(String path, String range) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL("http://127.0.0.1:" + port + path).openConnection();
        if (range != null) c.setRequestProperty("Range", range);
        int code = c.getResponseCode();
        InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
        String body = in == null ? "" : new String(in.readAllBytes(), StandardCharsets.UTF_8);
        return new String[]{String.valueOf(code), body, String.valueOf(c.getContentType())};
    }

    private static String enc(String s) {
        return java.net.URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    @Test
    public void argumentsCopyTheVideoAndMakeStereoAac() {
        List<String> args = ConvertServer.arguments("ff", "http://h/a.mkv", 12.5);
        String line = String.join(" ", args);
        assertTrue(line, line.contains("-ss 12.500 -i http://h/a.mkv"));
        assertTrue(line, line.contains("-map 0:v:0 -map 0:a:0 -c:v copy -c:a aac -ac 2"));
        assertTrue(line, line.endsWith("-f matroska pipe:1"));
        assertTrue(!String.join(" ", ConvertServer.arguments("ff", "http://h/a.mkv", 0)).contains("-ss"));
        // The keyframe lookup seeks the same way, so it finds where the conversion starts.
        String probe = String.join(" ", ConvertServer.keyframeArguments("ff", "http://h/a.mkv", 12.5));
        assertTrue(probe, probe.contains("-ss 12.500 -i http://h/a.mkv -map 0:v:0 -c copy -frames:v 1"));
    }

    @Test
    public void readsThePacketTimeFromFfmpeg() {
        assertEquals(Double.valueOf(1014), ConvertServer.packetTime("demuxer+ffmpeg -> ist_index:0:0 type:video "
                + "pkt_pts:1014000 pkt_pts_time:1014 pkt_dts:1014000 pkt_dts_time:1014 duration:41"));
        assertNull(ConvertServer.packetTime("demuxer+ffmpeg -> ist_index:0:1 type:audio pkt_pts_time:1016.027 x"));
        assertNull(ConvertServer.packetTime("muxer <- type:video pkt_pts_time:3 x"));
        assertNull(ConvertServer.packetTime("Input #0, matroska,webm, from 'x':"));
    }

    @Test
    public void parsesQueries() {
        assertEquals("http://h/a?b=1&c=2", ConvertServer.parseQuery("u=" + enc("http://h/a?b=1&c=2") + "&t=1").get("u"));
        assertEquals("", ConvertServer.parseQuery("x").get("x"));
    }

    @Test
    public void answersPing() throws IOException {
        assertEquals("ok", get("/ping", null)[1]);
        assertEquals("404", get("/other", null)[0]);
    }

    @Test
    public void needsTheKeyAndAnHttpSource() throws IOException {
        String u = "&u=" + enc("http://h/a.mkv");
        assertEquals("403", get("/convert?t=0" + u, null)[0]);
        assertEquals("403", get("/convert?k=wrong&t=0" + u, null)[0]);
        assertEquals("400", get("/convert?k=secret&u=" + enc("file:///sdcard/x"), null)[0]);
        assertEquals("400", get("/convert?k=secret&t=abc" + u, null)[0]);
        assertEquals("416", get("/convert?k=secret" + u, "bytes=100-")[0]);
    }

    @Test
    public void streamsWhatFfmpegWrites() throws IOException {
        String[] response = get("/convert?k=secret&t=5&u=" + enc("http://h/a.mkv"), "bytes=0-");
        assertEquals("200", response[0]);
        assertEquals("video/x-matroska", response[2]);
        assertTrue(response[1], response[1].contains("-ss 5.000 -i http://h/a.mkv"));
        assertTrue(response[1], response[1].contains("pipe:1"));
    }

    @Test
    public void startAtZeroNeedsNoLookup() throws IOException {
        assertEquals("0.000", get("/start?k=secret&t=0&u=" + enc("http://h/a.mkv"), null)[1]);
        // echo prints no packet times: the converter cannot tell.
        assertEquals("502", get("/start?k=secret&t=5&u=" + enc("http://h/a.mkv"), null)[0]);
    }

    @Test
    public void shiftsSubtitlesEarlierAndKeepsThemInOrder() {
        String vtt = "WEBVTT\n\n0\n00:00:01.000 --> 00:00:02.000\nBefore\n\n"
                + "1\n00:16:53.500 --> 00:16:55.000\nAcross\n\n"
                + "2\n01:00:00.250 --> 01:00:02,000 line:90%\nLater\nSecond line\n\n";
        assertEquals("WEBVTT\n\n1\n00:00:00.000 --> 00:00:01.000\nAcross\n\n"
                + "2\n00:43:06.250 --> 00:43:08.000 line:90%\nLater\nSecond line\n\n",
                ConvertServer.shiftVtt(vtt, 1_014_000));
        assertEquals(vtt.replace("01:00:02,000", "01:00:02.000"), ConvertServer.shiftVtt(vtt, 0));
    }

    @Test
    public void subtitlesOnlyFromStremiosServer() throws IOException {
        assertEquals("403", get("/subtitles?shift=5&u=" + enc("http://127.0.0.1:11470/subtitles.vtt?from=x"), null)[0]);
        assertEquals("400", get("/subtitles?k=secret&shift=5&u=" + enc("http://evil/x.vtt"), null)[0]);
        assertEquals("400", get("/subtitles?k=secret&shift=x&u=" + enc("http://127.0.0.1:11470/subtitles.vtt"), null)[0]);
    }

    @Test
    public void logsOnlyHosts() {
        String source = "https://real-debrid.example/d/TOKEN123/movie.mkv";
        assertEquals("Error opening input file <real-debrid.example>.",
                ConvertServer.redact("Error opening input file " + source + ".", source));
        assertEquals("[http @ 0x1] HTTP error 403 from https://cdn.example/…",
                ConvertServer.redact("[http @ 0x1] HTTP error 403 from https://user:pw@cdn.example/x/TOKEN?a=1", source));
    }

    @Test
    public void reconnectsToTheSource() {
        String line = String.join(" ", ConvertServer.arguments("ff", "http://h/a.mkv", 0));
        assertTrue(line, line.contains("-reconnect 1 -reconnect_streamed 1 -reconnect_on_network_error 1"));
        assertTrue(line, line.indexOf("-reconnect") < line.indexOf("-i "));
        String probe = String.join(" ", ConvertServer.keyframeArguments("ff", "http://h/a.mkv", 3));
        assertTrue(probe, probe.contains("-copyts -start_at_zero -ss 3.000"));
    }
}
