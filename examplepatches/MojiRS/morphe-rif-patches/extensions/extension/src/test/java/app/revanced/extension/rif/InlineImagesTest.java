package app.revanced.extension.rif;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** JVM tests for the pure URL and text helpers in {@link InlineImages}. */
public class InlineImagesTest {

    // attempts(): http:// must be tried as https:// first. imgur answers plain http with a 301 to
    // https and HttpURLConnection never follows http -> https, so trying http first fails.
    @Test
    public void httpIsTriedAsHttpsFirst() {
        assertArrayEquals(
                new String[]{"https://i.imgur.com/a.json", "http://i.imgur.com/a.json"},
                InlineImages.attempts("http://i.imgur.com/a.json"));
    }

    @Test
    public void httpSchemeIsCaseInsensitive() {
        assertArrayEquals(
                new String[]{"https://example.com/x", "HTTP://example.com/x"},
                InlineImages.attempts("HTTP://example.com/x"));
    }

    @Test
    public void httpsIsTriedTwiceUnchanged() {
        assertArrayEquals(
                new String[]{"https://example.com/x", "https://example.com/x"},
                InlineImages.attempts("https://example.com/x"));
    }

    @Test
    public void directImageByExtensionIgnoringQueryAndFragment() {
        assertTrue(InlineImages.isDirectImage("https://example.com/a.JPG"));
        assertTrue(InlineImages.isDirectImage("https://example.com/a.png?width=100"));
        assertTrue(InlineImages.isDirectImage("https://example.com/a.webp#frag"));
        assertFalse(InlineImages.isDirectImage("https://example.com/a.html?x=a.png"));
        assertFalse(InlineImages.isDirectImage("https://example.com/page"));
        assertFalse(InlineImages.isDirectImage(null));
    }

    @Test
    public void redditImageHostsAreDirect() {
        assertTrue(InlineImages.isDirectImage("https://i.redd.it/abc123"));
        assertTrue(InlineImages.isDirectImage("https://preview.redd.it/abc123?x=1"));
        assertFalse(InlineImages.isDirectImage("https://v.redd.it/abc123"));
    }

    @Test
    public void giphyPageLinkGivesMediaUrl() {
        assertEquals("https://media.giphy.com/media/XyZ123/giphy.webp",
                InlineImages.giphyImageUrl("https://giphy.com/gifs/funny-cat-XyZ123?x=1"));
        assertEquals("https://media.giphy.com/media/XyZ123/giphy.webp",
                InlineImages.giphyImageUrl("https://giphy.com/gifs/XyZ123"));
    }

    @Test
    public void giphyMediaLinkGivesMediaUrl() {
        assertEquals("https://media.giphy.com/media/XyZ123/giphy.webp",
                InlineImages.giphyImageUrl("https://media2.giphy.com/media/XyZ123/giphy.gif"));
    }

    @Test
    public void nonGiphyOrBadIdIsNull() {
        assertNull(InlineImages.giphyImageUrl("https://example.com/gifs/abc"));
        assertNull(InlineImages.giphyImageUrl("https://giphy.com/gifs/"));
        assertNull(InlineImages.giphyImageUrl("https://giphy.com/gifs/bad_id!"));
    }

    @Test
    public void imgflipPagesAreResolvedButTemplatesAreNot() {
        assertTrue(InlineImages.isResolvableHost("https://imgflip.com/i/7ope63"));
        assertTrue(InlineImages.isResolvableHost("https://www.imgflip.com/i/7ope63"));
        assertTrue(InlineImages.isResolvableHost("https://imgflip.com/gif/b250fo"));
        assertFalse(InlineImages.isResolvableHost("https://imgflip.com/meme/Drake-Hotline-Bling"));
        assertFalse(InlineImages.isResolvableHost("https://imgflip.com/memegenerator"));
    }

    @Test
    public void htmlEntitiesInUrlsAreDecoded() {
        assertEquals("https://x/a?b=1&c=2/3", InlineImages.decodeHtmlEntities("https://x/a?b=1&amp;c=2&#x2F;3"));
        assertNull(InlineImages.decodeHtmlEntities(null));
    }

    @Test
    public void gifMarkerLinkTextIsHideable() {
        assertTrue(InlineImages.isHideableLinkText(" [GIF] "));
        assertFalse(InlineImages.isHideableLinkText("gif"));
        assertFalse(InlineImages.isHideableLinkText(null));
    }

    @Test
    public void bareLinkTextMatchesSchemeAndHostInAnyCase() {
        String url = "https://i.redd.it/7veumlohiw1i1.png";
        assertTrue(InlineImages.isBareLinkText(url, url));
        // rif's linkifier lowercases the scheme a phone keyboard capitalised.
        assertTrue(InlineImages.isBareLinkText("Https://i.redd.it/7veumlohiw1i1.png", url));
        assertTrue(InlineImages.isBareLinkText("HTTPS://I.REDD.IT/7veumlohiw1i1.png", url));
        assertTrue(InlineImages.isBareLinkText("Https://imgur.com", "https://imgur.com"));
        // The path is case-sensitive; other text is not the URL.
        assertFalse(InlineImages.isBareLinkText("https://i.redd.it/7VEUMLOHIW1I1.png", url));
        assertFalse(InlineImages.isBareLinkText("https://i.redd.it/7veumlohiw1i1.pn", url));
        assertFalse(InlineImages.isBareLinkText("my pic", url));
        assertFalse(InlineImages.isBareLinkText("i.redd.it/7veumlohiw1i1.png", url));
        assertFalse(InlineImages.isBareLinkText(null, url));
    }

    // fitSize(): screen 1000 x 2000, comment width 1000, no fixed height cap.
    private static int[] fit(int w, int h, int widthPct, int heightPct, boolean scale) {
        return InlineImages.fitSize(w, h, 1000, 2000, widthPct, heightPct, scale);
    }

    @Test
    public void noLimitsKeepsOldSizing() {
        assertArrayEquals(new int[]{1000, 500}, fit(400, 200, 0, 0, true));
        assertArrayEquals(new int[]{400, 200}, fit(400, 200, 0, 0, false));
        // Tall images fill the width, however tall (I-72).
        assertArrayEquals(new int[]{1000, 4000}, fit(1000, 4000, 0, 0, true));
        assertArrayEquals(new int[]{1000, 25000}, fit(1000, 25000, 0, 0, true));
        assertArrayEquals(new int[]{600, 2890}, fit(600, 2890, 0, 0, false));
    }

    @Test
    public void widthLimitScalesToTheCappedWidth() {
        assertArrayEquals(new int[]{500, 250}, fit(400, 200, 50, 0, true));
        assertArrayEquals(new int[]{400, 200}, fit(400, 200, 50, 0, false));
        assertArrayEquals(new int[]{500, 250}, fit(1600, 800, 50, 0, false));
    }

    @Test
    public void heightLimitIsAPercentOfScreenHeight() {
        // A tall screenshot at full width would be 2000 tall; 25% of 2000 = 500.
        assertArrayEquals(new int[]{250, 500}, fit(900, 1800, 0, 25, true));
    }

    @Test
    public void bothLimitsTheTighterWins() {
        // Wide image: the width limit binds (500 x 250 is under 1000 tall).
        assertArrayEquals(new int[]{500, 250}, fit(1600, 800, 50, 50, true));
        // Tall image: 500 wide would be 1000 tall, so the 30% height cap (600) binds.
        assertArrayEquals(new int[]{300, 600}, fit(900, 1800, 50, 30, true));
    }

    @Test
    public void heightLimitCapsTallImages() {
        // 100% of a 2000 screen.
        assertArrayEquals(new int[]{500, 2000}, fit(1000, 4000, 0, 100, true));
        assertArrayEquals(new int[]{80, 2000}, fit(600, 15000, 0, 100, true));
        // Not tall enough to reach it: untouched.
        assertArrayEquals(new int[]{1000, 1500}, fit(1000, 1500, 0, 100, true));
    }

    @Test
    public void budgetKeepsSmallImagesAsTheyAre() {
        assertArrayEquals(new int[]{885, 5222}, InlineImages.budgetSize(885, 5222, 6_000_000L));
        assertArrayEquals(new int[]{2000, 3000}, InlineImages.budgetSize(2000, 3000, 6_000_000L));
    }

    @Test
    public void budgetScalesBothDimensionsDown() {
        int[] s = InlineImages.budgetSize(1017, 25000, 6_000_000L);
        assertTrue((long) s[0] * s[1] <= 6_000_000L);
        assertTrue((long) s[0] * s[1] > 5_800_000L);
        // Aspect ratio kept (within a pixel of rounding).
        assertTrue(Math.abs(s[1] - s[0] * 25000.0 / 1017) < 30);
        int[] t = InlineImages.budgetSize(8000, 6000, 6_000_000L);
        assertTrue((long) t[0] * t[1] <= 6_000_000L);
        assertEquals(4, Math.round(t[0] * 3f / t[1]));
        // Degenerate sliver stays legal.
        int[] u = InlineImages.budgetSize(1, 20_000_000, 6_000_000L);
        assertTrue((long) u[0] * u[1] <= 6_000_000L && u[0] >= 1 && u[1] >= 1);
    }

    @Test
    public void stripEdgesSplitTallImagesEvenly() {
        assertArrayEquals(new int[]{0, 2048}, InlineImages.stripEdges(2048, 2048));
        assertArrayEquals(new int[]{0, 100}, InlineImages.stripEdges(100, 2048));
        // 885 x 5222: three strips of about 1741 rows.
        int[] e = InlineImages.stripEdges(5222, 2048);
        assertEquals(4, e.length);
        assertEquals(0, e[0]);
        assertEquals(5222, e[3]);
        for (int i = 0; i < 3; i++) {
            int h = e[i + 1] - e[i];
            assertTrue(h > 0 && h <= 2048);
        }
        // Just over one strip: two, not a 2048 and a 1-row sliver.
        int[] f = InlineImages.stripEdges(2049, 2048);
        assertEquals(3, f.length);
        assertEquals(1024, f[1]);
        int[] g = InlineImages.stripEdges(6_000_000 / 1017 + 1, 2048);
        for (int i = 0; i + 1 < g.length; i++) assertTrue(g[i + 1] - g[i] <= 2048);
    }

    @Test
    public void sourceRowsMapStripEdgesWithoutGaps() {
        // Same size: identity. Halved: doubled. The ends map to the ends.
        assertEquals(1741, InlineImages.sourceRow(1741, 5222, 5222));
        assertEquals(200, InlineImages.sourceRow(100, 1000, 500));
        assertEquals(0, InlineImages.sourceRow(0, 25000, 5900));
        assertEquals(25000, InlineImages.sourceRow(5900, 25000, 5900));
        // Monotonic.
        int prev = -1;
        for (int r = 0; r <= 5900; r += 7) {
            int y = InlineImages.sourceRow(r, 25000, 5900);
            assertTrue(y >= prev);
            prev = y;
        }
    }

    @Test
    public void lineBreakAfterMediaOnlyWhenTextFollowsOnTheSameLine() {
        // Text right after the media: break. End of the body, or a newline already: none.
        assertTrue(InlineImages.needsBreakAt("see \uFFFC for more", 5));
        assertFalse(InlineImages.needsBreakAt("see \uFFFC", 5));
        assertFalse(InlineImages.needsBreakAt("see \uFFFC\n\nnext", 5));
        assertFalse(InlineImages.needsBreakAt("x", 7));
        // rif's render task appends one space to every body: spaces alone don't need a break.
        assertFalse(InlineImages.needsBreakAt("see \uFFFC ", 5));
        assertFalse(InlineImages.needsBreakAt("see \uFFFC \nnext", 5));
        assertTrue(InlineImages.needsBreakAt("see \uFFFC more", 5));
    }
}
