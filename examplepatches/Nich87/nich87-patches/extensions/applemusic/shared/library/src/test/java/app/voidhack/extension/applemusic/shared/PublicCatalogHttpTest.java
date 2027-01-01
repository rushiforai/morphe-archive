package app.voidhack.extension.applemusic.shared;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLStreamHandler;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class PublicCatalogHttpTest {
    private static final String LOOKUP = "https://itunes.apple.com/lookup?country=jp&id=1";
    private static final String SEARCH = "https://itunes.apple.com/search?term=Artist";
    private static final String CHART = "https://itunes.apple.com/jp/rss/topsongs/limit=25/genre=27/json";

    @Test public void limitsSearchAndLookupAcrossClientsAndSharesRetryAfterWithCharts() throws Exception {
        PublicCatalogHttp lookup = new PublicCatalogHttp("");
        PublicCatalogHttp recommendations = new PublicCatalogHttp("test");
        URL oversized = response(LOOKUP, 200, new byte[1024 * 1024 + 1]);
        URL unavailable = response(SEARCH, 503, null);
        long started = TimeUnit.NANOSECONDS.toMillis(System.nanoTime());
        assertEquals("Response too large", assertThrows(IOException.class, () -> lookup.get(oversized)).getMessage());
        assertEquals("itunes.apple.com HTTP 503",
                assertThrows(IOException.class, () -> recommendations.get(unavailable)).getMessage());
        assertTrue(TimeUnit.NANOSECONDS.toMillis(System.nanoTime()) - started >= 3100);
        for (String address : new String[]{LOOKUP, SEARCH, CHART}) {
            URL blocked = response(address, 200, null);
            assertEquals("Service rate limited",
                    assertThrows(IOException.class, () -> new PublicCatalogHttp("").get(blocked)).getMessage());
        }
    }

    private static URL response(String address, int status, byte[] data) throws IOException {
        return new URL(null, address, new URLStreamHandler() {
            @Override protected HttpURLConnection openConnection(URL url) {
                return new HttpURLConnection(url) {
                    @Override public void connect() { throw new AssertionError("Unexpected network access"); }
                    @Override public void disconnect() {}
                    @Override public boolean usingProxy() { return false; }

                    @Override public int getResponseCode() {
                        assertFalse(getInstanceFollowRedirects());
                        assertFalse(getUseCaches());
                        assertNull(getRequestProperty("Authorization"));
                        assertEquals("application/json", getRequestProperty("Accept"));
                        assertTrue(getRequestProperty("User-Agent").startsWith("Nich87Patches/"));
                        return status;
                    }

                    @Override public int getHeaderFieldInt(String name, int fallback) {
                        assertEquals("Retry-After", name);
                        return 60;
                    }

                    @Override public InputStream getInputStream() {
                        return new ByteArrayInputStream(data);
                    }
                };
            }
        });
    }
}
