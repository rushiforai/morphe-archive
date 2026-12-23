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
        assertTrue("LinkSheet's Instagram rules", rules.providers.stream().anyMatch(provider -> provider.name.equals("instagram (LinkSheet)")));
        assertEquals("the LinkSheet commit they name", "771adb4d48491726488c80c2a8c50b71bb95b9cf", ClearUrlsData.LINKSHEET_COMMIT);
    }

    /** Instagram's share tag under every name it has had, LinkSheet's rules for the newest two (#142). */
    @Test public void anInstagramLinkLosesItsShareTagWhateverItsName() {
        String reel = "https://www.instagram.com/reel/DRk3vQ_jXyz/";
        String post = "https://www.instagram.com/p/C9aBcDeFgHi/";
        String[][] shared = {
                {reel + "?igsh=MzRlODBiNWFlZA==", reel},
                {reel + "?igshid=NTc4MTIwNjQ2YQ%3D%3D", reel},
                {reel + "?igsi=MWQ1ZGUxMzBkMA==", reel},
                // The newest ones take a new four-letter name each time, so only the value gives them away.
                {reel + "?wqzk=MXR4dTI4ZHBjMXg3cQ==", reel},
                {post + "?hbfu=MzRlODBiNWFlZA%3D%3D", post},
                {post + "?hbfu=MzRlODBiNWFlZDk", null},
                {post + "?hbfu=MzRlODBiNWFlZDkx", post},
                {post + "?hbfu=MzRlODBiNWFlZDkxMjM", post},
                {post + "?hbfu=MzRlODBiNWFlZDkxMjM=", post},
                // The photo it opens at stays, on either side of the tag.
                {post + "?img_index=3&hbfu=MzRlODBiNWFlZA==", post + "?img_index=3"},
                {post + "?hbfu=MzRlODBiNWFlZA==&img_index=3", post + "?img_index=3"},
                {post + "?hbfu=MzRlODBiNWFlZA==&img_index=3&wqzk=MXR4dTI4ZHBjMXg3cQ==#c", post + "?img_index=3#c"},
                {post + "?hbfu=MzRlODBiNWFlZA==&wqzk=MXR4dTI4ZHBjMXg3cQ==", post},
                {post + "?hbfu=MzRlODBiNWFlZA==&wqzk=MXR4dTI4ZHBjMXg3cQ==&img_index=3", post + "?img_index=3"},
                {"https://www.instagram.com/stories/natgeo/3512345678901234567/?utm_source=ig_story_item_share&igsh=MzRlODBiNWFlZA==",
                        "https://www.instagram.com/stories/natgeo/3512345678901234567/"},
                {"https://www.instagram.com/stories/natgeo/3512345678901234567/?utm_source=ig_story_item_share&kjdw=MzRlODBiNWFlZA==",
                        "https://www.instagram.com/stories/natgeo/3512345678901234567/"},
                {"https://www.instagram.com/natgeo?igsh=MWQ1ZGUxMzBkMA==&utm_source=qr", "https://www.instagram.com/natgeo"},
                {"https://instagram.com/natgeo?tfmp=MWQ1ZGUxMzBkMA==", "https://instagram.com/natgeo"},
        };
        for (String[] link : shared) assertEquals(link[0], link[1], ClearUrls.clean(link[0]));
    }

    @Test public void anInstagramLinksOwnTagsAndOtherSitesStay() {
        String[] kept = {
                "https://www.instagram.com/p/C9aBcDeFgHi/?img_index=3",
                "https://www.instagram.com/p/C9aBcDeFgHi/media/?size=l",
                // Not a share tag's shape: too long, too short, a longer name, capitals, or an address.
                "https://www.instagram.com/p/C9aBcDeFgHi/?code=AQBx7Zk2f9QmL1p0sVt3Yw8uEr6Hj4Nc",
                "https://www.instagram.com/p/C9aBcDeFgHi/?hbfu=MzRlODBi",
                "https://www.instagram.com/stories/highlights/1790/?story_media_id=3512345678901234",
                "https://www.instagram.com/p/C9aBcDeFgHi/?HBFU=MzRlODBiNWFlZA==",
                "https://www.instagram.com/accounts/login/?next=%2Fp%2FC9aBcDeFgHi%2F",
                "https://example.com/p/C9aBcDeFgHi/?hbfu=MzRlODBiNWFlZA==",
        };
        for (String link : kept) assertNull(link, ClearUrls.clean(link));
    }

    @Test public void anInstagramRedirectLeadsToItsAddress() {
        assertEquals("https://example.com/shop?id=4&utm_source=ig",
                ClearUrls.target("https://l.instagram.com/?u=https%3A%2F%2Fexample.com%2Fshop%3Fid%3D4%26utm_source%3Dig&e=AT1hZk3XyQ"));
        assertEquals("https://example.com/shop?id=4", ClearUrls.clean("https://example.com/shop?id=4&utm_source=ig"));
        assertNull("a reel only opens itself", ClearUrls.target("https://www.instagram.com/reel/DRk3vQ_jXyz/?wqzk=MXR4dTI4ZHBjMXg3cQ=="));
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
