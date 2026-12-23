// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.web.previews;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.Test;

public class OpenGraphTest {
    private static final String PAGE = "https://www.example.org/news/story.html";

    @Test
    public void readsTheOpenGraphImage() {
        String html = "<html><head><title>x</title>"
                + "<meta name=\"twitter:image\" content=\"https://cdn.example.org/twitter.jpg\">"
                + "<meta property=\"og:image\" content=\"https://cdn.example.org/og.jpg\" />"
                + "<meta property=\"og:image\" content=\"https://cdn.example.org/second.jpg\" />"
                + "</head><body></body></html>";
        assertEquals("https://cdn.example.org/og.jpg", OpenGraph.imageIn(html, PAGE));
    }

    @Test
    public void fallsBackToSecureUrlThenTwitter() {
        assertEquals("https://cdn.example.org/s.jpg", OpenGraph.imageIn(
                "<meta property='og:image:secure_url' content='https://cdn.example.org/s.jpg'>"
                        + "<meta name=twitter:image content=https://cdn.example.org/t.jpg>", PAGE));
        assertEquals("https://cdn.example.org/t.jpg", OpenGraph.imageIn(
                "<META NAME=twitter:image CONTENT=https://cdn.example.org/t.jpg>", PAGE));
        // Empty tags don't count.
        assertEquals("https://cdn.example.org/t.jpg", OpenGraph.imageIn(
                "<meta property=\"og:image\" content=\"\"><meta name=\"twitter:image\" content=\"https://cdn.example.org/t.jpg\">", PAGE));
        assertNull(OpenGraph.imageIn("<meta property=\"og:title\" content=\"x\">", PAGE));
    }

    @Test(timeout = 2000)
    public void readsAHostilePageInLinearTime() {
        String unclosed = "<meta ".repeat(43_690);
        assertNull(OpenGraph.imageIn(unclosed, PAGE));
        // One far '>' must not make each "<meta" read to it.
        assertNull(OpenGraph.imageIn("<meta a=1 ".repeat(26_000) + ">", PAGE));
        assertNull(OpenGraph.imageIn("<a ".repeat(80_000) + ">", PAGE));
        // Nor may one tag's attributes: a long name, unclosed quotes.
        assertNull(OpenGraph.imageIn("<meta " + "a".repeat(250_000) + ">", PAGE));
        assertNull(OpenGraph.imageIn("<meta " + "a=\"".repeat(80_000) + ">", PAGE));
        // Lowercasing "İ" makes two characters: indexes must come from the page itself.
        assertEquals("https://x.org/a.png", OpenGraph.imageIn(
                "<title>İİİİ</title><META property=\"og:image\" content=\"https://x.org/a.png\">", PAGE));
        assertNull(OpenGraph.imageIn("<metadata property=\"og:image\" content=\"https://x.org/a.png\">", PAGE));
        assertEquals("https://x.org/a.png", OpenGraph.imageIn(
                "<meta>".repeat(40_000) + "<meta/property=\"og:image\" content=\"https://x.org/a.png\">", PAGE));
    }

    @Test
    public void readsAttributes() {
        java.util.Map<String, String> attributes = OpenGraph.attributes(
                " property = 'og:image' CONTENT=https://x.org/a.png data-x name=\"a b\" content=second /");
        assertEquals("og:image", attributes.get("property"));
        assertEquals("https://x.org/a.png", attributes.get("content"));
        assertEquals("", attributes.get("data-x"));
        assertEquals("a b", attributes.get("name"));
    }

    @Test
    public void readsAttributesInAnyOrder() {
        assertEquals("https://cdn.example.org/a.png", OpenGraph.imageIn(
                "<meta\n  content=\"https://cdn.example.org/a.png\"\n  property=\"og:image\"\n>", PAGE));
    }

    @Test
    public void unescapesAndResolvesAgainstThePage() {
        assertEquals("https://cdn.example.org/i.jpg?w=1200&h=630", OpenGraph.imageIn(
                "<meta property=\"og:image\" content=\"https://cdn.example.org/i.jpg?w=1200&amp;h=630\">", PAGE));
        assertEquals("https://www.example.org/img/card.png", OpenGraph.imageIn(
                "<meta property=\"og:image\" content=\"/img/card.png\">", PAGE));
        assertEquals("https://www.example.org/news/card.png", OpenGraph.imageIn(
                "<meta property=\"og:image\" content=\"card.png\">", PAGE));
        assertEquals("https://cdn.example.org/card.png", OpenGraph.imageIn(
                "<meta property=\"og:image\" content=\"//cdn.example.org/card.png\">", PAGE));
        // "://" in a path names no host there.
        assertEquals("https://www.example.org/cdn/w=1200/https://[2606:4700::1111]/card.jpg", OpenGraph.imageIn(
                "<meta property=\"og:image\" content=\"/cdn/w=1200/https://[2606:4700::1111]/card.jpg\">", PAGE).replace("%5B", "[").replace("%5D", "]"));
        assertEquals("https://[2606:4700::1111]/card.png", OpenGraph.imageIn(
                "<meta property=\"og:image\" content=\"//[2606:4700::1111]/card.png\">", PAGE));
        assertEquals("https://cdn.example.org/a%20b.png", OpenGraph.imageIn(
                "<meta property=\"og:image\" content=\"https://cdn.example.org/a b.png\">", PAGE));
        assertEquals("https://cdn.example.org/&#x/", OpenGraph.unescape("https://cdn.example.org/&#x/"));
        // Pages and images OkHttp loads though URI would refuse them: a '|' in a query, an underscore in a host.
        assertEquals("https://cdn.example.org/card.jpg", OpenGraph.imageIn(
                "<meta property=\"og:image\" content=\"https://cdn.example.org/card.jpg\">", "https://example.org/story?utm=a|b"));
        assertEquals("https://sub_domain.example.org/card.jpg", OpenGraph.imageIn(
                "<meta property=\"og:image\" content=\"/card.jpg\">", "https://sub_domain.example.org/story"));
        assertEquals("a/b'c", OpenGraph.unescape("a&#x2F;b&#39;c"));
    }

    @Test
    public void makesHttpImagesHttpsAndRefusesOtherSchemes() {
        assertEquals("https://cdn.example.org/a.png", OpenGraph.absolute("http://cdn.example.org/a.png", PAGE));
        assertNull(OpenGraph.absolute("data:image/png;base64,AAAA", PAGE));
        assertNull(OpenGraph.absolute("javascript:alert(1)", PAGE));
        assertNull(OpenGraph.absolute("ftp://cdn.example.org/a.png", PAGE));
        assertNull(OpenGraph.absolute("https://user:pass@cdn.example.org/a.png", PAGE));
    }

    @Test
    public void handlesOnlyHttpsLinks() {
        assertTrue(OpenGraph.handles("https://github.com/torvalds/linux"));
        assertFalse(OpenGraph.handles("http://example.org/"));
        assertFalse(OpenGraph.handles("imgur-album-x"));
        assertFalse(OpenGraph.handles("https://user@example.org/"));
        assertTrue(OpenGraph.handles("https://sub_domain.example.org/a?b=c|d"));
        assertTrue(OpenGraph.handles("https://example.org/media/card[1].jpg?filter[id]=1"));
        assertTrue(OpenGraph.handles("https://example.org/100%-real#s1#s2"));
        assertTrue(OpenGraph.handles("https://[2606:4700::1111]/"));
    }

    @Test
    public void acceptsOnlyWebPages() {
        assertTrue(OpenGraph.isHtml("text/html"));
        assertTrue(OpenGraph.isHtml("Text/HTML; charset=UTF-8"));
        assertTrue(OpenGraph.isHtml("application/xhtml+xml"));
        assertFalse(OpenGraph.isHtml("application/json"));
        assertFalse(OpenGraph.isHtml("image/png"));
        assertFalse(OpenGraph.isHtml(null));
    }

    @Test
    public void readsUpToTheEndOfTheHead() throws IOException {
        String head = "<html><head><meta property=\"og:image\" content=\"x\"></HEAD>";
        byte[] page = (head + "<body>" + "x".repeat(100_000) + "</body>").getBytes(StandardCharsets.UTF_8);
        byte[] read = OpenGraph.readHead(new TrickleStream(page, 7), 256 * 1024, Long.MAX_VALUE);
        assertTrue(new String(read, StandardCharsets.UTF_8).contains("</HEAD"));
        assertTrue(read.length < head.length() + 7);
        // A page without a head end stops at the limit.
        byte[] endless = "y".repeat(5000).getBytes(StandardCharsets.UTF_8);
        assertEquals(1000, OpenGraph.readHead(new ByteArrayInputStream(endless), 1000, Long.MAX_VALUE).length);
        byte[] small = "<p>tiny".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(small, OpenGraph.readHead(new ByteArrayInputStream(small), 1000, Long.MAX_VALUE));
    }

    @Test
    public void readsHeadsLargerThanItsFirstBuffer() throws IOException {
        // The end of the head falls across the first buffer's end, then past the next one's.
        for (int length : new int[] {32 * 1024 - 3, 100_000}) {
            byte[] page = ("x".repeat(length) + "</head>" + "y".repeat(200_000)).getBytes(StandardCharsets.UTF_8);
            byte[] read = OpenGraph.readHead(new TrickleStream(page, 1000), OpenGraph.MAX_HEAD_BYTES, Long.MAX_VALUE);
            assertTrue(read.length >= length + 6 && read.length < length + 6 + 1000);
            assertArrayEquals(Arrays.copyOf(page, read.length), read);
        }
        byte[] endless = "y".repeat(300_000).getBytes(StandardCharsets.UTF_8);
        for (int limit : new int[] {OpenGraph.MAX_HEAD_BYTES, 40_000}) {
            byte[] read = OpenGraph.readHead(new ByteArrayInputStream(endless), limit, Long.MAX_VALUE);
            assertArrayEquals(Arrays.copyOf(endless, limit), read);
        }
    }

    @Test
    public void givesUpOnASlowPageAndRemembersIt() throws IOException {
        try {
            OpenGraph.readHead(new ByteArrayInputStream(new byte[10]), 1000, System.currentTimeMillis() - 1);
        } catch (Refused expected) {
            return;
        }
        throw new AssertionError("Expected a slow page to be an answer");
    }

    @Test
    public void failsPagesWithoutAnImage() throws IOException {
        OpenGraph.Pages json = link -> new OpenGraph.Page(link, "application/json", new byte[0]);
        OpenGraph.Pages bare = link -> new OpenGraph.Page(link, "text/html", "<title>x</title>".getBytes(StandardCharsets.UTF_8));
        for (OpenGraph.Pages pages : new OpenGraph.Pages[] {json, bare}) {
            try {
                OpenGraph.image("https://example.org/", pages);
            } catch (IllegalStateException expected) {
                continue;
            }
            throw new AssertionError("Expected no image");
        }
    }

    @Test
    public void resolvesAgainstThePageAfterRedirects() throws IOException {
        OpenGraph.Pages redirected = link -> new OpenGraph.Page("https://www.example.org/final/",
                "text/html", "<meta property=\"og:image\" content=\"card.png\">".getBytes(StandardCharsets.UTF_8));
        assertEquals("https://www.example.org/final/card.png", OpenGraph.image("https://example.org/", redirected));
    }

    /** Gives at most a few bytes per read, as a network stream may. */
    private static final class TrickleStream extends InputStream {
        private final byte[] bytes;
        private final int step;
        private int at;

        TrickleStream(byte[] bytes, int step) {
            this.bytes = bytes;
            this.step = step;
        }

        @Override
        public int read() {
            return at < bytes.length ? bytes[at++] : -1;
        }

        @Override
        public int read(byte[] buffer, int offset, int length) {
            if (at >= bytes.length) return -1;
            int count = Math.min(Math.min(length, step), bytes.length - at);
            System.arraycopy(bytes, at, buffer, offset, count);
            at += count;
            return count;
        }
    }
}
