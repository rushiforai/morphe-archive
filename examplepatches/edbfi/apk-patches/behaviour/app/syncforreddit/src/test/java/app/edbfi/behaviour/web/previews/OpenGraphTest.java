// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.web.previews;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class OpenGraphTest {
    @Test
    public void readsTheOpenGraphImageFirst() {
        String html = "<html><head><title>x</title>"
                + "<meta name=\"twitter:image\" content=\"https://cdn.example.org/twitter.jpg\">"
                + "<meta property=\"og:image\" content=\"https://cdn.example.org/og.jpg\" />"
                + "<meta property=\"og:image\" content=\"https://cdn.example.org/second.jpg\" />"
                + "</head><body></body></html>";
        assertEquals(List.of("https://cdn.example.org/og.jpg", "https://cdn.example.org/twitter.jpg"), OpenGraph.images(html));
    }

    @Test
    public void fallsBackToSecureUrlThenTwitter() {
        assertEquals(List.of("https://cdn.example.org/s.jpg", "https://cdn.example.org/t.jpg"), OpenGraph.images(
                "<meta property='og:image:secure_url' content='https://cdn.example.org/s.jpg'>"
                        + "<meta name=twitter:image content=https://cdn.example.org/t.jpg>"));
        assertEquals(List.of("https://cdn.example.org/t.jpg"), OpenGraph.images(
                "<META NAME=twitter:image CONTENT=https://cdn.example.org/t.jpg>"));
        // Empty tags don't count.
        assertEquals(List.of("https://cdn.example.org/t.jpg"), OpenGraph.images(
                "<meta property=\"og:image\" content=\"\"><meta name=\"twitter:image\" content=\"https://cdn.example.org/t.jpg\">"));
        assertEquals(Collections.emptyList(), OpenGraph.images("<meta property=\"og:title\" content=\"x\">"));
    }

    @Test(timeout = 2000)
    public void readsAHostilePageInLinearTime() {
        String unclosed = "<meta ".repeat(43_690);
        assertEquals(Collections.emptyList(), OpenGraph.images(unclosed));
        // One far '>' must not make each "<meta" read to it.
        assertEquals(Collections.emptyList(), OpenGraph.images("<meta a=1 ".repeat(26_000) + ">"));
        assertEquals(Collections.emptyList(), OpenGraph.images("<a ".repeat(80_000) + ">"));
        // Nor may one tag's attributes: a long name, unclosed quotes.
        assertEquals(Collections.emptyList(), OpenGraph.images("<meta " + "a".repeat(250_000) + ">"));
        assertEquals(Collections.emptyList(), OpenGraph.images("<meta " + "a=\"".repeat(80_000) + ">"));
        // Lowercasing "İ" makes two characters: indexes must come from the page itself.
        assertEquals(List.of("https://x.org/a.png"), OpenGraph.images(
                "<title>İİİİ</title><META property=\"og:image\" content=\"https://x.org/a.png\">"));
        assertEquals(Collections.emptyList(), OpenGraph.images("<metadata property=\"og:image\" content=\"https://x.org/a.png\">"));
        assertEquals(List.of("https://x.org/a.png"), OpenGraph.images(
                "<meta>".repeat(40_000) + "<meta/property=\"og:image\" content=\"https://x.org/a.png\">"));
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
        assertEquals(List.of("https://cdn.example.org/a.png"), OpenGraph.images(
                "<meta\n  content=\"https://cdn.example.org/a.png\"\n  property=\"og:image\"\n>"));
    }

    @Test
    public void unescapesTheImage() {
        assertEquals(List.of("https://cdn.example.org/i.jpg?w=1200&h=630"), OpenGraph.images(
                "<meta property=\"og:image\" content=\"https://cdn.example.org/i.jpg?w=1200&amp;h=630\">"));
        assertEquals("https://cdn.example.org/&#x/", OpenGraph.unescape("https://cdn.example.org/&#x/"));
        assertEquals("a/b'c", OpenGraph.unescape("a&#x2F;b&#39;c"));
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
            OpenGraph.readHead(new ByteArrayInputStream(new byte[10]), 1000, -1);
        } catch (Refused expected) {
            return;
        }
        throw new AssertionError("Expected a slow page to be an answer");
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
