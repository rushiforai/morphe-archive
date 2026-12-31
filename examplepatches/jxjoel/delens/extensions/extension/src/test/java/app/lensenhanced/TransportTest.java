package app.lensenhanced;

import static org.junit.Assert.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.cert.Certificate;
import java.util.*;
import javax.net.ssl.HttpsURLConnection;
import org.junit.*;

public class TransportTest {
    private static final String JSON = "{\"cbir_id\":\"1234567/abcde123\",\"sizes\":{\"orig\":{\"path\":\"https://avatars.mds.yandex.net/get-images-cbir/1234567/abcde123/orig\"}}}";
    private static final byte[] SAMPLE = {1, 2, 3};
    private CookieHandler previous;
    @Before public void isolate() { previous = CookieHandler.getDefault(); CookieHandler.setDefault(null); }
    @After public void restore() { CookieHandler.setDefault(previous); }

    static final class Fake extends HttpsURLConnection {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        boolean closed;
        int status = 200;
        String location;
        byte[] response = JSON.getBytes(StandardCharsets.UTF_8);
        Fake(URL url) { super(url); }
        public int getResponseCode() { return status; }
        public OutputStream getOutputStream() { return bytes; }
        public InputStream getInputStream() { return new ByteArrayInputStream(response); }
        public String getHeaderField(String name) { return "Location".equalsIgnoreCase(name) ? location : null; }
        public void disconnect() { closed = true; }
        public boolean usingProxy() { return false; }
        public void connect() {}
        public String getCipherSuite() { return null; }
        public Certificate[] getLocalCertificates() { return null; }
        public Certificate[] getServerCertificates() { return null; }
    }

    @Test public void fixedDestinationNoFallback() throws Exception {
        List<Fake> calls = new ArrayList<>();
        Upload job = new Upload(url -> { Fake f = new Fake(url); calls.add(f); return f; });
        String result = job.send(Choice.YANDEX, SAMPLE);
        assertEquals(1, calls.size());
        Fake f = calls.get(0);
        assertEquals("https://yandex.com/images-apphost/image-download?cbird=111&images_avatars_size=preview&images_avatars_namespace=images-cbir", f.getURL().toString());
        assertArrayEquals(SAMPLE, f.bytes.toByteArray());
        assertEquals("image/jpeg", f.getRequestProperty("Content-Type"));
        assertNull(f.getRequestProperty("Cookie"));
        assertFalse(f.getInstanceFollowRedirects());
        assertFalse(f.getUseCaches());
        assertTrue(f.closed && f.getConnectTimeout() > 0 && f.getReadTimeout() > 0);
        assertEquals("yandex.com", new URI(result).getHost());
        assertTrue(result.contains("cbir_id=1234567%2Fabcde123"));
    }
    @Test public void invalidResultsFailClosed() {
        for (String payload : new String[]{"{}", "not json", JSON.replace("yandex.net", "yandex.net.evil"),
                JSON.replace("https:", "http:"), JSON.replace("abcde123", "abcde&x")}) {
            assertThrows(Exception.class, () -> Providers.forChoice(Choice.YANDEX).result(200, null, payload.getBytes()));
        }
    }
    @Test public void neverFollowRedirectOrRetryFailure() {
        for (int status : new int[]{301,302,307,308,400,401,403,429,500,503}) {
            List<Fake> calls = new ArrayList<>();
            Upload job = new Upload(url -> { Fake f = new Fake(url); f.status = status; calls.add(f); return f; });
            assertThrows(IOException.class, () -> job.send(Choice.YANDEX, SAMPLE));
            assertEquals(1, calls.size());
            assertTrue(calls.get(0).closed);
        }
    }
    @Test public void bingRejectsOriginAndPathChanges() throws Exception {
        Providers p = Providers.forChoice(Choice.BING);
        assertEquals("https://www.bing.com/images/search?view=detailv2&insightsToken=example&iss=sbiupload", p.result(302, "/images/search?view=detailv2&insightsToken=example&iss=sbiupload", SAMPLE));
        for (String link : new String[]{"https://google.com/images/search?q=1","//www.bing.com.evil/images/search?q=1",
                "http://www.bing.com/images/search?q=1", "https://bad@www.bing.com/images/search?q=1",
                "https://www.bing.com:44/images/search?q=1","/redirect?q=1", "file:/images/search?q=1"}) {
            assertThrows(Exception.class, () -> p.result(302, link, SAMPLE));
        }
    }
    @Test public void bingRejectsForeignLocationsEvenWithAValidToken() {
        Providers bing = Providers.forChoice(Choice.BING);
        for (String origin : new String[]{"https://example.org","//www.bing.com.example.org",
                "http://www.bing.com","https://www.bing.com:444","https://x@www.bing.com"}) {
            assertThrows(Exception.class, () -> bing.result(302,
                    origin + "/images/search?insightsToken=fixture",SAMPLE));
        }
        String path = "/images/search?insightsToken=fixture";
        for (int code : new int[]{200,301,307,308,400,500})
            assertThrows(IOException.class, () -> bing.result(code,path,SAMPLE));
        assertThrows(IOException.class, () -> bing.result(302,path+"#fragment",SAMPLE));
    }

    @Test public void cancellationAndNonUploadChoicesNeverConnect() {
        Upload job = new Upload(url -> { throw new AssertionError(); });
        for (Choice c : new Choice[]{Choice.GOOGLE, Choice.SCAN, Choice.TINEYE, Choice.ASK})
            assertThrows(IllegalArgumentException.class, () -> job.send(c, SAMPLE));
        job.cancel();
        assertThrows(InterruptedIOException.class, () -> job.send(Choice.YANDEX, SAMPLE));
    }
    @Test public void cancelledDuringOpenWritesZeroBytes() {
        Fake[] connection = new Fake[1];
        Upload[] job = new Upload[1];
        job[0] = new Upload(url -> { job[0].cancel(); return connection[0] = new Fake(url); });
        assertThrows(InterruptedIOException.class, () -> job[0].send(Choice.YANDEX, SAMPLE));
        assertEquals(0, connection[0].bytes.size());
        assertTrue(connection[0].closed);
    }
    @Test public void timeoutAndNetworkDenial() {
        for (IOException issue : new IOException[]{new SocketTimeoutException(), new UnknownHostException()}) {
            List<String> hosts = new ArrayList<>();
            Upload job = new Upload(url -> { hosts.add(url.getHost()); throw issue; });
            assertSame(issue, assertThrows(IOException.class, () -> job.send(Choice.YANDEX, SAMPLE)));
            assertEquals(Collections.singletonList("yandex.com"), hosts);
        }
        Upload denied = new Upload(url -> { throw new SecurityException(); });
        assertThrows(SecurityException.class, () -> denied.send(Choice.YANDEX, SAMPLE));
    }
    @Test public void disallowCookiesAndLimitResponse() {
        CookieHandler.setDefault(new CookieManager());
        Upload job = new Upload(url -> { throw new AssertionError(); });
        assertThrows(IOException.class, () -> job.send(Choice.YANDEX, SAMPLE));
        assertThrows(IOException.class, () -> Upload.readBounded(new ByteArrayInputStream(SAMPLE), 2));
    }
    @Test public void choicesAreRestrictedByPatches() {
        List<Choice> all = Choice.available(k -> !k.equals("strict") && !k.equals("offline"));
        assertEquals(Arrays.asList(Choice.ASK, Choice.YANDEX, Choice.BING, Choice.GOOGLE, Choice.TINEYE), all);
        assertFalse(Choice.available(k -> k.equals("yandex")).contains(Choice.GOOGLE));
        List<Choice> strict = Choice.available(k -> !k.equals("offline"));
        assertEquals(Choice.GOOGLE, Choice.restore(strict, "GOOGLE"));
        assertFalse(Choice.available(k -> k.equals("strict") || k.equals("yandex")).contains(Choice.GOOGLE));
        assertEquals(Choice.ASK, Choice.restore(strict, "INVALID"));
        assertEquals(Choice.BING, Choice.restore(strict, "BING"));
        assertEquals(Arrays.asList(Choice.ASK, Choice.SCAN), Choice.available(k -> true));
    }
}
