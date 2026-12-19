package app.template.extension.flashscore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class OneLinkCleanerTest {

    /** The article address as the 26.12.1 share builds it, and the same without the utm parameters. */
    private static final String URL =
            "https://www.flashscore.com/r/?t=4&id=Ab12Cd34&utm_source=fsapp&utm_medium=share_news";
    private static final String CLEAN_URL = "https://www.flashscore.com/r/?t=4&id=Ab12Cd34";

    /** The app link: deep_link_value is the article id. */
    private static final String ONE_LINK = "https://flashscore.onelink.me/BvSv/bkkc4ae9?deep_link_value=Ab12Cd34"
            + "&deep_link_sub1=fsnews_article&af_sub1=A";

    // The resource strings of the two experiment variants (TRANS_* in 26.12.1).
    private static final String INTRO_A = "\uD83D\uDC49 Take a look at this story on Flashscore:";
    private static final String LINE_A =
            "Read the full story and get the Flashscore app for the latest news, scores, results and updates:";
    private static final String INTRO_B =
            "\uD83D\uDC49 Read this story on Flashscore and get the app for the latest news, scores, results and updates:";
    private static final String LINE_B = "\uD83D\uDCF2 Get the Flashscore app:";

    /** The variant A/B share text exactly as the app concatenates it. */
    private static String variant(String intro, String url, String line, String oneLink) {
        return intro + "\n" + url + "\n\n" + line + "\n" + oneLink;
    }

    @Test
    public void variantTextsLoseTheAppLinkItsLineAndTheUtmParameters() {
        assertEquals(INTRO_A + "\n" + CLEAN_URL, OneLinkCleaner.clean(variant(INTRO_A, URL, LINE_A, ONE_LINK)));
        assertEquals(INTRO_B + "\n" + CLEAN_URL, OneLinkCleaner.clean(variant(INTRO_B, URL, LINE_B, ONE_LINK)));
        // A link that is already clean: only the app link and its line go.
        assertEquals(INTRO_A + "\n" + CLEAN_URL, OneLinkCleaner.clean(variant(INTRO_A, CLEAN_URL, LINE_A, ONE_LINK)));
        // Upper-case OneLink host, trailing whitespace after it.
        String upper = variant(INTRO_B, URL, LINE_B, ONE_LINK.replace("flashscore.onelink.me", "FlashScore.OneLink.ME")) + " \n";
        assertEquals(INTRO_B + "\n" + CLEAN_URL, OneLinkCleaner.clean(upper));
        // A line whose only link is the OneLink exists for it; the line before stays when it carries a link.
        assertEquals(INTRO_A + "\n" + CLEAN_URL,
                OneLinkCleaner.clean(INTRO_A + "\n" + URL + "\nGet the app: " + ONE_LINK));
    }

    @Test
    public void plainUrlTextLosesOnlyTheUtmParameters() {
        assertEquals(CLEAN_URL, OneLinkCleaner.clean(URL));
        assertEquals("https://www.flashscore.com/r/?t=4&id=Ab12Cd34&lang=en",
                OneLinkCleaner.clean("https://www.flashscore.com/r/?utm_source=fsapp&t=4&id=Ab12Cd34&utm_campaign=x&lang=en"));
        // Only utm parameters: the query goes; a fragment stays.
        assertEquals("https://www.flashscore.co.uk/news/a/#top",
                OneLinkCleaner.clean("https://www.flashscore.co.uk/news/a/?utm_source=x&utm_medium=y#top"));
        // A name that merely contains utm stays.
        String notUtm = "https://www.flashscore.com/r/?t=4&id=Ab12&xutm_source=1&utm=2";
        assertSame(notUtm, OneLinkCleaner.clean(notUtm));
    }

    @Test
    public void keepsEncodingAndAmpersandsInsideValues() {
        assertEquals("https://m.flashscore.com/r/?t=4&id=a%26b&q=x%3Dy",
                OneLinkCleaner.clean("https://m.flashscore.com/r/?t=4&id=a%26b&utm_source=c%26d&q=x%3Dy"));
        // Empty segments and an '=' inside a value are kept as they are.
        assertEquals("https://www.flashscore.com/r/?t=4&&id=a=b",
                OneLinkCleaner.clean("https://www.flashscore.com/r/?t=4&&id=a=b&utm_medium=share_news"));
    }

    @Test
    public void keepsTrailingPunctuationAndSurroundingText() {
        assertEquals("Read this: " + CLEAN_URL + ".", OneLinkCleaner.clean("Read this: " + URL + "."));
        assertEquals("(" + CLEAN_URL + ")!", OneLinkCleaner.clean("(" + URL + ")!"));
        assertEquals("Story:" + CLEAN_URL + "\nmore", OneLinkCleaner.clean("Story:" + URL + "\nmore"));
    }

    @Test
    public void matchesTheFlashscoreHostInAnyCase() {
        assertEquals("HTTPS://WWW.FLASHSCORE.COM/r/?t=4&id=Ab12",
                OneLinkCleaner.clean("HTTPS://WWW.FLASHSCORE.COM/r/?t=4&id=Ab12&UTM_SOURCE=fsapp"));
        assertEquals("https://Flashscore.com.au/r/?t=4&id=Ab12",
                OneLinkCleaner.clean("https://Flashscore.com.au/r/?t=4&id=Ab12&utm_medium=share_news"));
    }

    @Test
    public void leavesOtherLinksAlone() {
        String other = "https://example.com/r/?t=4&utm_source=fsapp";
        assertSame(other, OneLinkCleaner.clean(other));
        String lookalike = "https://notflashscore.com/r/?utm_source=x https://flashscore.evil.com/?utm_source=x";
        assertSame(lookalike, OneLinkCleaner.clean(lookalike));
        String otherOneLink = "Get it:\nhttps://other.onelink.me/BvSv/x?deep_link_value=1";
        assertSame(otherOneLink, OneLinkCleaner.clean(otherOneLink));
        // A Flashscore address nested in another link's query is not a link of its own.
        String nested = "https://example.com/?u=" + URL;
        assertSame(nested, OneLinkCleaner.clean(nested));
        String plain = "No links here.";
        assertSame(plain, OneLinkCleaner.clean(plain));
        assertNull(OneLinkCleaner.clean(null));
        assertEquals("", OneLinkCleaner.clean(""));
    }

    @Test
    public void leavesUnexpectedTextUnchanged() {
        // A malformed escape or a non-ASCII character in the query: the address stays as it is.
        String badEscape = "https://www.flashscore.com/r/?t=4&id=Ab12&utm_source=x%G1";
        assertSame(badEscape, OneLinkCleaner.clean(badEscape));
        String nonAscii = "https://www.flashscore.com/r/?t=4&id=\u00e9&utm_source=x";
        assertSame(nonAscii, OneLinkCleaner.clean(nonAscii));
        // A host with a port or user info is not a plain Flashscore host.
        String port = "https://www.flashscore.com:8443/r/?t=4&utm_source=x";
        assertSame(port, OneLinkCleaner.clean(port));
        // A OneLink sharing its line with another link.
        String shared = INTRO_A + "\n" + URL + " " + ONE_LINK;
        assertSame(shared, OneLinkCleaner.clean(shared));
        // A OneLink glued to a word or nested in another link.
        String glued = INTRO_A + "\n" + URL + "\n\n" + LINE_A + "\nabc" + ONE_LINK;
        assertSame(glued, OneLinkCleaner.clean(glued));
        String nestedOneLink = "https://example.com/?u=" + ONE_LINK;
        assertSame(nestedOneLink, OneLinkCleaner.clean(nestedOneLink));
        // Nothing would be left.
        String onlyAppLink = LINE_B + "\n" + ONE_LINK;
        assertSame(onlyAppLink, OneLinkCleaner.clean(onlyAppLink));
    }
}
