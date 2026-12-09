package app.hushmessenger.extension;

import android.net.Uri;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Reading which video a Facebook share link stands for (#330), against answers the test writes. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class FacebookShareTest {
    private static final String AGENT = "Mozilla/5.0 (Linux; Android 14; wv) AppleWebKit/537.36 Chrome/131.0 Mobile Safari/537.36";
    private static final String SHARE = "https://www.facebook.com/share/v/aBcDeFg123/";

    /** One answer from Facebook: a status, where a redirect points, and the page. */
    private static final class Answer {
        final int code;
        final String location;
        final String page;

        Answer(int code, String location, String page) {
            this.code = code;
            this.location = location;
            this.page = page;
        }
    }

    /** A connection that answers from [answers] and keeps what it was asked. */
    private final class Fake extends HttpURLConnection {
        final Map<String, String> sent = new HashMap<>();
        boolean disconnected;

        Fake(URL url) {
            super(url);
        }

        private Answer answer() throws IOException {
            Answer answer = answers.get(url.toString());
            if (answer == null) throw new IOException("nothing at " + url);
            return answer;
        }

        @Override public void setRequestProperty(String key, String value) {
            sent.put(key, value);
        }

        @Override public int getResponseCode() throws IOException {
            return answer().code;
        }

        @Override public String getHeaderField(String name) {
            try {
                return "Location".equalsIgnoreCase(name) ? answer().location : null;
            } catch (IOException none) {
                return null;
            }
        }

        @Override public InputStream getInputStream() throws IOException {
            return new ByteArrayInputStream(answer().page.getBytes(StandardCharsets.UTF_8));
        }

        @Override public void disconnect() {
            disconnected = true;
        }

        @Override public boolean usingProxy() {
            return false;
        }

        @Override public void connect() {}
    }

    private final Map<String, Answer> answers = new HashMap<>();
    private final List<Fake> opened = new ArrayList<>();
    private final FacebookShare.Opener realOpener = FacebookShare.opener;
    private java.net.CookieHandler realCookies;

    @Before public void fake() {
        realCookies = java.net.CookieHandler.getDefault();
        java.net.CookieHandler.setDefault(null);
        FacebookShare.opener = url -> {
            Fake connection = new Fake(url);
            opened.add(connection);
            return connection;
        };
    }

    @After public void restore() {
        FacebookShare.opener = realOpener;
        java.net.CookieHandler.setDefault(realCookies);
    }

    private static String page(String head) {
        return "<!DOCTYPE html><html><head><meta charset=\"utf-8\" />" + head + "</head><body>a video</body></html>";
    }

    private static String address(String share) {
        return FacebookShare.address(Uri.parse(share), AGENT);
    }

    @Test public void theShareLinksPageNamesItsVideo() {
        answers.put(SHARE, new Answer(200, null,
            page("<link rel=\"canonical\" href=\"https://www.facebook.com/reel/1234567890123/\" />")));
        assertEquals("https://www.facebook.com/reel/1234567890123/", address(SHARE));
        assertEquals("One look", 1, opened.size());
        Fake asked = opened.get(0);
        assertTrue(asked.disconnected);
        assertFalse("Redirects are followed by hand, so only Facebook's are", asked.getInstanceFollowRedirects());
        assertFalse(asked.getUseCaches());
        assertEquals("The frame's own browser name", AGENT, asked.sent.get("User-Agent"));
        // Facebook answers a share link fetched without these with its error page.
        assertEquals("navigate", asked.sent.get("Sec-Fetch-Mode"));
        assertEquals("document", asked.sent.get("Sec-Fetch-Dest"));
        assertEquals("none", asked.sent.get("Sec-Fetch-Site"));
        assertEquals("1", asked.sent.get("Upgrade-Insecure-Requests"));
        for (String header : asked.sent.keySet()) assertFalse("No cookie is sent", header.equalsIgnoreCase("Cookie"));
        assertTrue(asked.getConnectTimeout() > 0);
        assertTrue(asked.getReadTimeout() > 0);
    }

    @Test public void theLinkIsAskedForOnFacebooksOwnHostWithNothingFromTheChatAddedToIt() {
        answers.put(SHARE, new Answer(200, null,
            page("<link rel=\"canonical\" href=\"https://www.facebook.com/watch/?v=1234567890123\" />")));
        assertEquals("https://www.facebook.com/watch/?v=1234567890123",
            address("https://m.facebook.com/share/v/aBcDeFg123/?mibextid=wwXIfr&rdid=someone"));
        assertEquals(SHARE, opened.get(0).getURL().toString());
    }

    @Test public void aRedirectOnFacebookIsFollowedAndOneOffItIsNot() {
        String mobile = "https://m.facebook.com/watch/?v=1234567890123&rdid=x";
        answers.put(SHARE, new Answer(302, mobile, ""));
        answers.put(mobile, new Answer(200, null,
            page("<meta property=\"og:url\" content=\"https://www.facebook.com/watch/?v=1234567890123&amp;ref=sharing\" />")));
        assertEquals("https://www.facebook.com/watch/?v=1234567890123&ref=sharing", address(SHARE));
        assertEquals(2, opened.size());

        opened.clear();
        answers.put(SHARE, new Answer(302, "https://example.com/elsewhere", ""));
        assertNull(address(SHARE));
        assertEquals("Nothing off Facebook is opened", 1, opened.size());

        opened.clear();
        answers.put(SHARE, new Answer(301, "http://www.facebook.com/reel/1234567890123/", ""));
        assertNull("Nor Facebook without https", address(SHARE));
        assertEquals(1, opened.size());

        opened.clear();
        answers.put(SHARE, new Answer(302, null, ""));
        assertNull(address(SHARE));
    }

    @Test public void aShareLinkThatKeepsRedirectingIsGivenUpOn() {
        answers.put(SHARE, new Answer(302, SHARE, ""));
        assertNull(address(SHARE));
        assertEquals(FacebookShare.MAX_HOPS + 1, opened.size());
    }

    @Test public void anErrorPageOrNoAnswerNamesNothing() {
        answers.put(SHARE, new Answer(400, null, page("<title>Error Facebook</title>")));
        assertNull(address(SHARE));
        answers.clear();
        assertNull("A connection that fails names nothing", address(SHARE));
        answers.put(SHARE, new Answer(200, null, page("<title>Content not found</title>")));
        assertNull("A page with no canonical address names nothing", address(SHARE));
    }

    @Test public void onlyAShareCodeIsEverLookedAt() {
        for (String link : new String[] {
            "https://www.facebook.com/watch?v=1234567890",
            "https://www.facebook.com/reel/1234567890",
            "https://www.facebook.com/share/p/aBcDeFg123/",
            "https://www.facebook.com/someone",
            "https://example.com/share/v/aBcDeFg123/",
        }) assertNull(link, address(link));
        assertNull(FacebookShare.address(null, AGENT));
        assertTrue("Nothing was opened for any of them", opened.isEmpty());
    }

    @Test public void withACookieJarSetForTheWholeAppNothingIsOpened() {
        // A jar set for every connection in the process would send Facebook the cookies in it, so nothing goes out.
        java.net.CookieHandler.setDefault(new java.net.CookieManager());
        answers.put(SHARE, new Answer(200, null,
            page("<link rel=\"canonical\" href=\"https://www.facebook.com/reel/1234567890123/\" />")));
        assertNull(address(SHARE));
        assertTrue(opened.isEmpty());
    }

    @Test public void theCanonicalAddressIsReadAndOnlyFacebooksOwnIsKept() {
        assertEquals("https://www.facebook.com/somepage/videos/a-title/1234567890123/", FacebookShare.canonical(
            page("<link rel=\"canonical\" href=\"https://www.facebook.com/somepage/videos/a-title/1234567890123/\" />")));
        assertEquals("Attribute escapes are undone", "https://www.facebook.com/watch/?v=1&ref=x", FacebookShare.canonical(
            page("<link rel=\"canonical\" href=\"https://www.facebook.com/watch/?v=1&amp;ref=x\" />")));
        assertEquals("A canonical off Facebook falls back to og:url", "https://www.facebook.com/reel/1234567890123/",
            FacebookShare.canonical(page("<link rel=\"canonical\" href=\"https://example.com/x\" />"
                + "<meta property=\"og:url\" content=\"https://www.facebook.com/reel/1234567890123/\" />")));
        assertNull(FacebookShare.canonical(page("<link rel=\"canonical\" href=\"http://www.facebook.com/reel/1/\" />")));
        assertNull(FacebookShare.canonical(page("<link rel=\"canonical\" href=\"https://notfacebook.com/reel/1/\" />")));
        assertNull(FacebookShare.canonical(page("<title>no address</title>")));
        assertNull(FacebookShare.canonical(null));
    }
}
