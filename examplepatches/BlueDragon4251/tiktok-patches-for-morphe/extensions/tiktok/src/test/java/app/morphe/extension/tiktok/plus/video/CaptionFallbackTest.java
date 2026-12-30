package app.morphe.extension.tiktok.plus.video;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;

import static org.junit.Assert.*;

public class CaptionFallbackTest {
    private static final String PRIMARY = "https://a.tiktokcdn.com/path%2Ftrack?u=1&sig=a%2Bb%3D&u=2";
    private static final String SECOND = "https://b.tiktokcdn-eu.com/track?b=1%3D&b=2";
    private static final String VTT = "WEBVTT\n\n00:01.000 --> 00:02.000\nA local test\n";

    private static class Post {
        final Object video = this, captionModel = this;
        final List<?> captionList = Arrays.asList(this);
        final String languageCode = "en";
        String url = PRIMARY;
        final List<String> urlList = Arrays.asList("https://example.org/bad", PRIMARY, SECOND,
                "https://unused.tiktokcdn.com/track");
    }

    /** Test responses are detached from any real socket or URL handler. */
    private static class Response extends HttpsURLConnection {
        final byte[] bytes;
        final int status;
        boolean closed;
        Response(URI uri, int status, String body) throws IOException {
            super(uri.toURL());
            this.status = status;
            this.bytes = body.getBytes(StandardCharsets.UTF_8);
        }
        @Override public int getResponseCode() { return status; }
        @Override public int getContentLength() { return bytes.length; }
        @Override public InputStream getInputStream() { return new ByteArrayInputStream(bytes); }
        @Override public void disconnect() { closed = true; }
        @Override public void connect() { throw new AssertionError("Unexpected connection"); }
        @Override public boolean usingProxy() { return false; }
        @Override public String getCipherSuite() { return ""; }
        @Override public Certificate[] getLocalCertificates() { return null; }
        @Override public Certificate[] getServerCertificates() { return null; }
    }

    @Test public void expiredOrEmptyTrackUsesOneDistinctApprovedAlternateVerbatim() throws Exception {
        for (int status : new int[]{403, 404, 410, 204, 200}) {
            List<Response> calls = new ArrayList<>();
            CaptionTrack track = CaptionTrack.tracks(new Post()).get(0);
            Transcript transcript = track.load(uri -> {
                Response response = calls.isEmpty() ? new Response(uri, status, "WEBVTT\n")
                        : new Response(uri, 200, VTT);
                calls.add(response);
                return response;
            });
            assertEquals(2, calls.size());
            assertEquals(PRIMARY, calls.get(0).getURL().toString());
            assertEquals(SECOND, calls.get(1).getURL().toString());
            assertEquals(1000L, transcript.find("local").get(0).start);
            for (Response call : calls) {
                assertTrue(call.closed);
                assertFalse(call.getInstanceFollowRedirects());
                assertFalse(call.getUseCaches());
            }
        }
    }

    @Test public void fallbackStopsAfterTwoUrlsEvenWithoutPrimaryField() throws Exception {
        Post post = new Post();
        post.url = null;
        CaptionTrack track = CaptionTrack.tracks(post).get(0);
        List<String> attempted = new ArrayList<>();
        Transcript result = track.load(uri -> {
            attempted.add(uri.toString());
            return new Response(uri, 404, "");
        });
        assertTrue(result.empty());
        assertEquals(Arrays.asList(PRIMARY, SECOND), attempted);
    }

    @Test public void successRedirectAndRateLimitNeverTriggerAdditionalRequests() throws Exception {
        CaptionTrack track = CaptionTrack.tracks(new Post()).get(0);
        for (int status : new int[]{200, 302, 429}) {
            List<String> attempted = new ArrayList<>();
            try {
                Transcript result = track.load(uri -> {
                    attempted.add(uri.toString());
                    return new Response(uri, status, VTT);
                });
                assertEquals(200, status);
                assertFalse(result.empty());
            } catch (IOException refusal) {
                assertNotEquals(200, status);
                assertFalse(refusal.getMessage().contains("sig="));
            }
            assertEquals(Arrays.asList(PRIMARY), attempted);
        }
    }

    @Test public void byteBudgetIsSharedByBothUrls() throws Exception {
        CaptionTrack track = CaptionTrack.tracks(new Post()).get(0);
        List<String> attempted = new ArrayList<>();
        try {
            track.load(uri -> {
                attempted.add(uri.toString());
                return new Response(uri, 200, attempted.size() == 1
                        ? "WEBVTT\n" : new String(new char[1_048_575]));
            });
            fail("The alternate exceeded the remaining budget");
        } catch (IOException expected) {
            assertEquals(Arrays.asList(PRIMARY, SECOND), attempted);
        }
    }
}
