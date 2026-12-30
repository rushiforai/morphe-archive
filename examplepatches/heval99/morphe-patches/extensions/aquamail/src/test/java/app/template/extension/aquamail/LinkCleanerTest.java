package app.template.extension.aquamail;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LinkCleanerTest {
    @Test
    public void removesMarketingAndClickIds() {
        assertEquals("https://example.com/a?id=7",
                LinkCleaner.cleanUrl("https://example.com/a?utm_source=x&id=7&gclid=abc&fbclid=1&utm_medium=m"));
        assertEquals("https://example.com/a",
                LinkCleaner.cleanUrl("https://example.com/a?utm_source=news&utm_campaign=dec&msclkid=1"));
        assertEquals("http://shop.example/p?sku=1",
                LinkCleaner.cleanUrl("http://shop.example/p?mc_cid=c&sku=1&mc_eid=e&_hsenc=h&_hsmi=m"));
        assertEquals("https://example.com/",
                LinkCleaner.cleanUrl("https://example.com/?yclid=1&oly_anon_id=a&oly_enc_id=b&vero_id=v&rb_clickid=r&s_cid=s&igshid=i&dclid=d&gbraid=g&wbraid=w"));
        // Keys are matched case-insensitively and after percent-decoding.
        assertEquals("https://example.com/a?x=1", LinkCleaner.cleanUrl("https://example.com/a?UTM_Source=x&x=1&%66bclid=2"));
    }

    @Test
    public void keepsOtherParametersOrderAndFragment() {
        assertEquals("https://example.com/path/to?b=2&a=1&c=#section",
                LinkCleaner.cleanUrl("https://example.com/path/to?b=2&utm_source=x&a=1&fbclid=y&c=#section"));
        assertEquals("https://example.com/a#frag", LinkCleaner.cleanUrl("https://example.com/a?utm_term=1#frag"));
        // A fragment that looks like a query is not touched.
        assertEquals("https://example.com/a#x?utm_source=1", LinkCleaner.cleanUrl("https://example.com/a?gclid=1#x?utm_source=1"));
        // "si" only goes on YouTube and Spotify links.
        assertEquals("https://youtu.be/abc", LinkCleaner.cleanUrl("https://youtu.be/abc?si=xyz"));
        assertEquals("https://example.com/?si=1", LinkCleaner.cleanUrl("https://example.com/?si=1"));
    }

    @Test
    public void returnsTheSameInstanceWhenNothingChanges() {
        String url = "https://www.youtube.com/watch?v=abc&t=42s&list=PL1";
        assertSame(url, LinkCleaner.cleanUrl(url));
        String plain = "https://example.com/a";
        assertSame(plain, LinkCleaner.cleanUrl(plain));
        String empty = "https://example.com/a?";
        assertSame(empty, LinkCleaner.cleanUrl(empty));
    }

    @Test
    public void unwrapsOutlookSafeLinks() {
        assertEquals("https://example.com/offer?id=5#top",
                LinkCleaner.cleanUrl("https://eur01.safelinks.protection.outlook.com/?url=https%3A%2F%2Fexample.com%2Foffer%3Fid%3D5%26utm_source%3Dmail%23top"
                        + "&data=05%7C01%7C&sdata=abc%3D&reserved=0"));
        assertEquals("http://example.org/",
                LinkCleaner.cleanUrl("https://NAM12.SafeLinks.Protection.Outlook.com/?url=http%3A%2F%2Fexample.org%2F&data=1"));
        // A wrapper whose target is not http(s) stays as it is.
        String notHttp = "https://eur01.safelinks.protection.outlook.com/?url=javascript%3Aalert(1)&data=1";
        assertSame(notHttp, LinkCleaner.cleanUrl(notHttp));
        // Only the real Safe Links host is unwrapped.
        String lookalike = "https://safelinks.protection.outlook.com.evil.example/?url=https%3A%2F%2Fexample.com%2F";
        assertSame(lookalike, LinkCleaner.cleanUrl(lookalike));
    }

    @Test
    public void unwrapsGoogleRedirects() {
        assertEquals("https://example.com/page?a=1",
                LinkCleaner.cleanUrl("https://www.google.com/url?q=https://example.com/page?a%3D1%26utm_medium%3Demail&sa=D&source=editors&ust=1&usg=AOv"));
        assertEquals("https://example.com/x",
                LinkCleaner.cleanUrl("https://www.google.co.uk/url?sa=t&url=https%3A%2F%2Fexample.com%2Fx%3Fgclid%3D9&usg=1"));
        assertEquals("https://example.com/y",
                LinkCleaner.cleanUrl("https://google.de/url?q=https%3A%2F%2Fexample.com%2Fy"));
        // Other Google pages are only cleaned, not unwrapped.
        assertEquals("https://www.google.com/search?q=https://example.com",
                LinkCleaner.cleanUrl("https://www.google.com/search?q=https://example.com&utm_source=x"));
        // A Google redirect inside Safe Links is unwrapped twice.
        assertEquals("https://example.com/z",
                LinkCleaner.cleanUrl("https://eur02.safelinks.protection.outlook.com/?url=https%3A%2F%2Fwww.google.com%2Furl%3Fq%3Dhttps%253A%252F%252Fexample.com%252Fz%253Futm_source%253Dx&data=0"));
    }

    @Test
    public void leavesOtherSchemesAlone() {
        String mailto = "mailto:someone@example.com?subject=Hi&utm_source=x";
        assertSame(mailto, LinkCleaner.cleanUrl(mailto));
        String tel = "tel:+4512345678";
        assertSame(tel, LinkCleaner.cleanUrl(tel));
        String ftp = "ftp://example.com/file?utm_source=x";
        assertSame(ftp, LinkCleaner.cleanUrl(ftp));
        String intent = "intent://scan/#Intent;scheme=zxing;end";
        assertSame(intent, LinkCleaner.cleanUrl(intent));
    }

    @Test
    public void neverFailsOnMalformedInput() {
        assertNull(LinkCleaner.cleanUrl(null));
        assertEquals("", LinkCleaner.cleanUrl(""));
        assertSame("http", LinkCleaner.cleanUrl("http"));
        String noHost = "https://";
        assertSame(noHost, LinkCleaner.cleanUrl(noHost));
        String badEscapes = "https://example.com/a?x=%zz&%&=&&utm_source=%";
        assertEquals("https://example.com/a?x=%zz&%&=", LinkCleaner.cleanUrl(badEscapes));
        String spaces = "https://www.google.com/url?q=https%3A%2F%2Fexa mple.com";
        assertSame(spaces, LinkCleaner.cleanUrl(spaces));
        String unicode = "https://example.com/caf\u00e9?q=\ud83d\ude00&utm_source=x";
        assertEquals("https://example.com/caf\u00e9?q=\ud83d\ude00", LinkCleaner.cleanUrl(unicode));
    }

    @Test
    public void cleansCopiedAndSharedLinks() {
        assertEquals("https://example.com/a?id=7", LinkCleaner.cleanText("https://example.com/a?utm_source=x&id=7&gclid=abc"));
        assertEquals("https://example.com/offer",
                LinkCleaner.cleanText("https://eur01.safelinks.protection.outlook.com/?url=https%3A%2F%2Fexample.com%2Foffer&data=05"));
        String clean = "https://example.com/a?id=7";
        assertSame(clean, LinkCleaner.cleanText(clean));
    }

    @Test
    public void leavesCopiedAndSharedTextAlone() {
        assertNull(LinkCleaner.cleanText(null));
        for (String text : new String[] {
                "", "someone@example.com", "Someone <someone@example.com>", "+45 12 34 56 78", "mailto:someone@example.com?utm_source=x",
                "Read more", "example.com/a?utm_source=x", "See https://example.com/a?utm_source=x",
                // A link with more text behind it: the text must not go with the parameter.
                "https://example.com/a?utm_source=x and the rest of the sentence",
                "https://example.com/a?utm_source=x\nhttps://example.com/b?utm_source=y",
                "https://example.com/a?utm_source=x\u00a0(offer)",
        }) {
            assertSame(text, LinkCleaner.cleanText(text));
        }
    }

    @Test
    public void trackingParamList() {
        assertTrue(LinkCleaner.isTrackingParam("utm_anything", false));
        assertTrue(LinkCleaner.isTrackingParam(" FBCLID ", false));
        assertFalse(LinkCleaner.isTrackingParam("id", false));
        assertFalse(LinkCleaner.isTrackingParam(null, false));
        assertFalse(LinkCleaner.isTrackingParam("si", false));
    }
}
