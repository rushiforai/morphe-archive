package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.net.Uri;

import android.content.Intent;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ShortLinkActivityTest {
    private static Uri maps(String s) { return ShortLinkActivity.mapsAddress(Uri.parse(s)); }

    @Test public void shortLinksAreRecognised() {
        assertTrue(ShortLinkActivity.isShortLink(Uri.parse("https://maps.app.goo.gl/abc?g_st=il")));
        assertFalse(ShortLinkActivity.isShortLink(Uri.parse("https://maps.app.goo.gl.evil.com/abc")));
        assertFalse(ShortLinkActivity.isShortLink(Uri.parse("mailto:a@maps.app.goo.gl")));
        assertFalse(ShortLinkActivity.isShortLink(null));
        assertTrue(ShortLinkActivity.isShortLink(Uri.parse("https://goo.gl/maps/abc")));
        assertFalse(ShortLinkActivity.isShortLink(Uri.parse("https://goo.gl/abc")));
        assertFalse(ShortLinkActivity.isShortLink(Uri.parse("https://goo.gl/mapsabc")));
    }

    @Test public void mapsPagesPass() {
        for (String s : new String[] {"https://maps.google.com/?zra=1", "https://www.google.com/maps/place/Taipei",
                "https://www.google.com.tw/maps?q=1,2", "https://google.com/maps"}) {
            assertEquals(Uri.parse(s), maps(s));
        }
    }

    @Test public void consentPageLeadsOn() {
        assertEquals(Uri.parse("https://www.google.com/maps/place/x"),
                maps("https://consent.google.com/ml?continue=https%3A%2F%2Fwww.google.com%2Fmaps%2Fplace%2Fx"));
        assertNull(maps("https://consent.google.com/ml?continue=https%3A%2F%2Fevil.com%2Fmaps"));
    }

    @Test public void othersAreRefused() {
        for (String s : new String[] {"https://www.google.com/search?q=maps", "https://google.com.evil.io/maps",
                "http://www.google.com/maps", "intent://maps.app.goo.gl/x#Intent;end", "https://www.google.com/mapsevil",
                "https://www.google.xyz/maps", "https://maps.google.top/"}) {
            assertNull(s, maps(s));
        }
    }

    private static String shared(String text) {
        Uri found = ShortLinkActivity.sharedAddress(text);
        return found == null ? null : found.toString();
    }

    @Test public void addressIsFoundInSharedText() {
        String[][] cases = {
                {"https://maps.app.goo.gl/AbC123", "https://maps.app.goo.gl/AbC123"},
                {"台北101\nhttps://maps.app.goo.gl/AbC123?g_st=ac", "https://maps.app.goo.gl/AbC123?g_st=ac"},
                {"在這裡https://maps.app.goo.gl/AbC123謝謝", "https://maps.app.goo.gl/AbC123"},
                {"在這裡 https://maps.app.goo.gl/AbC123。謝謝", "https://maps.app.goo.gl/AbC123"},
                {"Here (https://maps.app.goo.gl/AbC123).", "https://maps.app.goo.gl/AbC123"},
                {"old: http://goo.gl/maps/xyz", "https://goo.gl/maps/xyz"},
                {"HTTPS://Maps.App.Goo.GL/AbC123", "https://Maps.App.Goo.GL/AbC123"},
                {"https://www.google.com/maps/place/Taipei+101/@25.03,121.56,17z/data=!3m1!4b1", "https://www.google.com/maps/place/Taipei+101/@25.03,121.56,17z/data=!3m1!4b1"},
                {"https://www.google.com/maps/place/台北101/@25.03,121.56,17z", "https://www.google.com/maps/place/台北101/@25.03,121.56,17z"},
                {"https://www.google.com/maps/place/Bar_(Taipei)", "https://www.google.com/maps/place/Bar_(Taipei)"},
                {"see http://www.google.com.tw/maps?q=25.03,121.56, ok", "https://www.google.com.tw/maps?q=25.03,121.56"},
                {"https://google.co.jp/maps/dir/a/b", "https://google.co.jp/maps/dir/a/b"},
                {"https://maps.google.com/?q=1,2", "https://maps.google.com/?q=1,2"},
                {"https://maps.google.de/maps?q=1,2", "https://maps.google.de/maps?q=1,2"},
                // The first that is one.
                {"https://example.com/x https://maps.app.goo.gl/a https://maps.app.goo.gl/b", "https://maps.app.goo.gl/a"},
        };
        for (String[] c : cases) assertEquals(c[1], shared(c[0]));
    }

    @Test public void lookAlikesInSharedTextAreRefused() {
        for (String s : new String[] {null, "", "台北101", "maps.app.goo.gl/AbC123", "https://maps.app.goo.gl", "https://maps.app.goo.gl/",
                "https://google.com.evil.tld/maps/place/x", "https://www.google.com.evil.tld/maps", "https://maps.app.goo.gl.evil.tld/a",
                "https://evilmaps.app.goo.gl/a", "https://evilgoogle.com/maps", "https://www-google.com/maps", "https://www.google.xyz/maps",
                "https://www.google.com@evil.tld/maps", "https://evil@www.google.com/maps", "https://evil.tld:x@www.google.com/maps",
                "https://www.google.com:8443/maps", "https://evil.tld\\@www.google.com/maps", "https://www.google.com\\.evil.tld/maps",
                "https://evil.tld/https://www.google.com/maps", "https://evil.tld/?u=https://maps.app.goo.gl/a", "https://evil.tld/#https://maps.app.goo.gl/a",
                "https://www.google.com/search?q=maps", "https://www.google.com/url?q=https://evil.tld", "https://www.google.com/mapsevil",
                "https://www.google.com/", "https://www.google.com/maps/../url?q=https://evil.tld", "https://www.google.com/maps/%2e%2e/url?q=x",
                "https://maps.google.com/url?q=https://evil.tld", "https://consent.google.com/ml?continue=https%3A%2F%2Fwww.google.com%2Fmaps",
                "https://www.gооgle.com/maps", "https://goo.gl/abc", "https://goo.gl/mapsabc",
                "x+https://maps.app.goo.gl/a", "intent://maps.app.goo.gl/x#Intent;end", "nothttps://maps.app.goo.gl/a",
                "file:///maps.app.goo.gl/a", "ftp://www.google.com/maps"}) {
            assertNull(s, shared(s));
        }
    }

    private static Intent startedBy(Intent sent) {
        ShortLinkActivity activity = Robolectric.buildActivity(ShortLinkActivity.class, sent).create().get();
        assertTrue(activity.isFinishing());
        return Shadows.shadowOf(activity).getNextStartedActivity();
    }

    @Test public void aSharedPlaceGoesToMapsOnly() {
        Intent sent = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, "台北101 https://www.google.com/maps/place/x");
        Intent started = startedBy(sent);
        assertEquals("com.google.android.maps.MapsActivity", started.getComponent().getClassName());
        assertEquals(Uri.parse("https://www.google.com/maps/place/x"), started.getData());
        assertNull(ShadowToast.getLatestToast());
    }

    @Test @Config(qualifiers = "zh-rTW") public void withoutAnAddressItSaysSo() {
        // What the sender puts beside the text does not count either.
        assertNull(startedBy(new Intent(Intent.ACTION_SEND, Uri.parse("https://maps.app.goo.gl/a")).putExtra(Intent.EXTRA_TEXT, "https://evil.tld/")));
        assertEquals("分享的內容裡沒有 Google 地圖的網址", ShadowToast.getTextOfLatestToast());
    }

    @Test @Config(qualifiers = "en-rUS") public void inEnglishToo() {
        assertNull(startedBy(new Intent(Intent.ACTION_SEND)));
        assertEquals("No Google Maps address in what was shared", ShadowToast.getTextOfLatestToast());
    }
}
