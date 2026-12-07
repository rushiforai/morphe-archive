/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** The bundled ClearURLs list (#142), read and applied the way the add-on applies it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class ClearUrlsTest {
    @Test public void theBundledListReadsWholeWithEveryPattern() {
        ClearUrls.Rules rules = ClearUrls.rules();
        assertEquals("patterns the list's regex engine refused", 0, rules.refused);
        assertEquals(ClearUrlsData.PROVIDERS, rules.providers.size());
        assertEquals("the list the NOTICE and ledger name", "7c30a16c37c13526bd43eead3135459e79975585", ClearUrlsData.COMMIT);
        assertTrue(rules.providers.stream().anyMatch(provider -> provider.name.equals("globalRules")));
    }

    @Test public void searchAndSocialRedirectsLeadToTheirAddress() {
        assertEquals("a Google result's tag is decoded once, as the browser does",
                "https://example.com/page?id=1",
                ClearUrls.target("https://www.google.com/url?q=https://example.com/page%3Fid%3D1&sa=D&usg=AOvVaw"));
        assertEquals("https://example.com/a?b=1",
                ClearUrls.target("https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%2Fa%3Fb%3D1&h=AT0xyz"));
        assertEquals("https://example.com/watch",
                ClearUrls.target("https://www.youtube.com/redirect?event=video_description&q=https%3A%2F%2Fexample.com%2Fwatch"));
        assertEquals("a value encoded twice is decoded until it's an address", "https://example.com/b",
                ClearUrls.target("https://www.youtube.com/redirect?q=https%253A%252F%252Fexample.com%252Fb"));
    }

    @Test public void onlyAWebAddressCountsAsWhereARedirectGoes() {
        assertNull(ClearUrls.target("https://example.com/a?q=https://other.example/b"));
        assertNull(ClearUrls.target("https://www.youtube.com/redirect?q=javascript%3Aalert(1)"));
        assertNull(ClearUrls.target("https://www.youtube.com/redirect?q=intent%3A%2F%2Fx"));
        assertNull("a link's own text is not a redirect", ClearUrls.target("https://www.google.com/search?q=cats"));
        StringBuilder longest = new StringBuilder("https://www.google.com/url?q=https://example.com/");
        while (longest.length() <= ClearUrls.LONGEST) longest.append('a');
        assertNull("a link past the limit isn't read", ClearUrls.target(longest.toString()));
    }

    @Test public void aSitesOwnTagsAndRawPartsGoAndEverythingElseStays() {
        assertEquals("https://www.amazon.com/Some-Item/dp/B000123",
                ClearUrls.clean("https://www.amazon.com/Some-Item/dp/B000123/ref=sr_1_1?crid=2X&keywords=lamp&qid=1700&sr=8-1&th=1"));
        assertEquals("https://www.youtube.com/watch?v=abc&t=42",
                ClearUrls.clean("https://www.youtube.com/watch?v=abc&si=XYZ&t=42&feature=share"));
        assertEquals("https://www.facebook.com/somepage?id=5",
                ClearUrls.clean("https://www.facebook.com/somepage?__tn__=K-R&id=5&mibextid=abc"));
    }

    @Test public void globalTagsGoFromAnySiteAndOtherTagsKeepTheirBytesAndOrder() {
        assertEquals("https://example.com/p%2Fa?id=7&b=a%20b#frag",
                ClearUrls.clean("https://example.com/p%2Fa?id=7&utm_source=x&b=a%20b&fbclid=y#frag"));
        assertEquals("the question mark goes with the last tag", "https://example.com/a#f",
                ClearUrls.clean("https://example.com/a?utm_source=x&gclid=1#f"));
        assertEquals("case doesn't hide a tag", "https://example.com/a?id=1",
                ClearUrls.clean("https://example.com/a?UTM_Source=x&id=1"));
        assertEquals("a tag the list writes encoded", "https://example.com/a?id=1",
                ClearUrls.clean("https://example.com/a?%3Futm_source=x&id=1"));
        assertNull("nothing to remove", ClearUrls.clean("https://example.com/a?id=7&q=utm_source"));
        assertNull(ClearUrls.clean("https://example.com/a"));
    }

    @Test public void aSiteTheListExemptsKeepsItsTags() {
        assertNull("Google sign-in", ClearUrls.clean("https://accounts.google.com/signin/oauth/x?ved=1&utm_source=y"));
        assertNull("GitHub", ClearUrls.clean("https://github.com/a/b?utm_source=x"));
        assertNull("Facebook's share dialog", ClearUrls.clean("https://www.facebook.com/dialog/share?app_id=1&eid=2"));
    }

    @Test public void onlyWebAddressesWithinTheLimitAreCleaned() {
        assertNull(ClearUrls.clean("ftp://example.com/a?utm_source=x"));
        assertNull(ClearUrls.clean("https://example.com/a b?utm_source=x"));
        assertNull(ClearUrls.clean(null));
        StringBuilder longest = new StringBuilder("https://example.com/?utm_source=x&id=");
        while (longest.length() <= ClearUrls.LONGEST) longest.append('a');
        assertNull(ClearUrls.clean(longest.toString()));
    }

    @Test public void aListThatCantBeReadGivesNoRulesAndABadPatternIsSkippedAlone() {
        ClearUrls.Rules none = ClearUrls.read("not json");
        assertTrue(none.providers.isEmpty());
        assertEquals(1, none.refused);
        ClearUrls.Rules some = ClearUrls.read("{\"providers\":{\"x\":{\"urlPattern\":\"^https?:\\\\/\\\\/x\\\\.example\","
                + "\"rules\":[\"(\",\"tag\"]},\"y\":{\"urlPattern\":\"(\"}}}");
        assertEquals("the provider with a working address stays", 1, some.providers.size());
        assertEquals(1, some.providers.get(0).tags.size());
        assertEquals("both broken patterns are counted", 2, some.refused);
    }
}
