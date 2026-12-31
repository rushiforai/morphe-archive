package io.github.sabopura.violatv.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** The requests React Native's fetch and Retrofit send: refused for Twitch's ad server while on. */
public class AdServerTest {
    private static final String AD = "https://edge.ads.twitch.tv/ads?mafs=CgQSAggE&ulang=ja";
    private static final String GQL = "https://gql.twitch.tv/gql";

    @Before
    @After
    public void reset() {
        Switches.resetFlags();
        Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS);
    }

    @Test
    public void aVideoAdRequestForAChannelYouSupportIsSent() {
        SupportTest.support("CohhCarnage");
        String ad = "https://edge.ads.twitch.tv/ads?aid=x&chan=cohhcarnage&chanid=1&vtype=live";
        assertEquals(ad, sent(ad));
        assertFalse(refused(described(ad)));
        assertFalse("the channel last in the address", refused(described("https://edge.ads.twitch.tv/ads?aid=x&vtype=live&chan=cohhcarnage")));
        assertTrue(refused(described("https://edge.ads.twitch.tv/ads?chan=someone_else&vtype=live")));
        assertTrue("a video's ads: only live streams are supported", refused(described("https://edge.ads.twitch.tv/ads?chan=cohhcarnage&vtype=archive")));
        assertTrue("no kind of video named", refused(described("https://edge.ads.twitch.tv/ads?chan=cohhcarnage")));
        assertTrue("an empty channel", refused(described("https://edge.ads.twitch.tv/ads?chan=&vtype=live")));
        assertTrue("the feeds' ads name no channel", refused(described("https://edge.ads.twitch.tv/ads/feeds?dur=30")));
    }

    @Test
    public void anAdRequestsParametersAreReadFromItsQuery() {
        assertEquals("cohhcarnage", AdServer.parameter("https://edge.ads.twitch.tv/ads?aid=1&chan=cohhcarnage&chanid=2", "chan"));
        assertEquals("cohhcarnage", AdServer.parameter("https://edge.ads.twitch.tv/ads?chan=cohhcarnage, headers=[]}", "chan"));
        assertEquals("cohhcarnage", AdServer.parameter("https://edge.ads.twitch.tv/ads?chan=cohh%63arnage#top", "chan"));
        assertEquals("live", AdServer.parameter("https://edge.ads.twitch.tv/ads?chan=a&vtype=live", "vtype"));
        assertNull(AdServer.parameter("https://edge.ads.twitch.tv/ads?chanid=2", "chan"));
        assertNull(AdServer.parameter("https://edge.ads.twitch.tv/ads", "chan"));
        assertNull("a broken escape", AdServer.parameter("https://edge.ads.twitch.tv/ads?chan=%zz", "chan"));
    }

    /** The URL the hook passes on to the request builder. */
    private static String sent(String url) {
        List<String> given = new ArrayList<>();
        try (MockedStatic<AdServer> server = mockStatic(AdServer.class, CALLS_REAL_METHODS)) {
            server.when(() -> AdServer.setUrl(any(), anyString())).thenAnswer(call -> given.add(call.getArgument(1)));
            AdServer.url(new Object(), url);
        }
        assertEquals(1, given.size());
        return given.get(0);
    }

    @Test
    public void onAnAdRequestGetsARefusedUrl() {
        assertEquals(AdServer.REFUSED, sent(AD));
    }

    @Test
    public void onOtherRequestsAreSentAsTheyWere() {
        assertEquals(GQL, sent(GQL));
        assertEquals("https://assets.twitch.tv/rn/config/manifest.json", sent("https://assets.twitch.tv/rn/config/manifest.json"));
    }

    @Test
    public void offAdRequestsAreSentAsTheyWere() {
        Switches.defaultsWithOff(Features.ADS_AD_SERVER);
        assertEquals(AD, sent(AD));
    }

    @Test
    public void aFailureSendsTheRequestAsItWas() {
        Switches.truncateAt(Features.ADS_AD_SERVER);
        assertEquals(AD, sent(AD));
        assertTrue(Guard.failed(Features.ADS_AD_SERVER));
    }

    /** OkHttp's description of a request to [url], as its Request.toString writes it. */
    private static String described(String url) {
        return "Request{method=GET, url=" + url + ", headers=[Client-ID:x]}";
    }

    /** Whether Retrofit's send fails for a call whose request [request] describes. */
    private static boolean refused(Object request) {
        Object call = new Object();
        try (MockedStatic<AdServer> server = mockStatic(AdServer.class, CALLS_REAL_METHODS)) {
            server.when(() -> AdServer.requestOf(any())).thenReturn(request);
            assertSame(call, AdServer.send(call));
            return false;
        } catch (IOException refusal) {
            assertEquals(AdServer.REFUSED_MESSAGE, refusal.getMessage());
            return true;
        }
    }

    @Test
    public void retrofitOnAnAdRequestFails() {
        assertTrue(refused(described(AD)));
        assertTrue(refused(described("https://edge.ads.twitch.tv/")));
    }

    @Test
    public void retrofitOnOtherRequestsAreSent() {
        assertFalse(refused(described(GQL)));
        assertFalse(refused(described("https://api.twitch.tv/helix/x?next=https://edge.ads.twitch.tv/")));
        assertFalse(refused("Request{method=GET}"));
        assertFalse(refused(null));
    }

    @Test
    public void retrofitOffAdRequestsAreSent() {
        Switches.defaultsWithOff(Features.ADS_AD_SERVER);
        assertFalse(refused(described(AD)));
    }

    @Test
    public void retrofitAFailureSendsTheRequest() {
        Switches.truncateAt(Features.ADS_AD_SERVER);
        assertFalse(refused(described(AD)));
        assertTrue(Guard.failed(Features.ADS_AD_SERVER));
    }

    @Test
    public void onlyTheAdServerHostCounts() {
        assertTrue(AdServer.isAdServer("https://EDGE.ads.twitch.tv:443/ads"));
        assertTrue(AdServer.isAdServer("https://edge.ads.twitch.tv/2018-01-01/vod-ads?aid=1"));
        assertTrue(AdServer.isAdServer("https://user@edge.ads.twitch.tv"));
        assertTrue(AdServer.isAdServer("http://edge.ads.twitch.tv?x=1"));
        assertTrue(AdServer.isAdServer("https://amazon-adsystem.com/api3/generate_did"));
        assertTrue(AdServer.isAdServer("https://vaes.amazon-adsystem.com/2018-01-01/3p/ads"));
        assertTrue(AdServer.isAdServer("https://s.amazon-adsystem.com./api3/update_dev_info"));
        assertTrue(AdServer.isAdServer("https://aax-us-east.amazon-adsystem.com/x/getad"));
        assertTrue(AdServer.isAdServer("https://VAES.AMAZON-ADSYSTEM.COM.:443/ads"));
        assertFalse(AdServer.isAdServer("https://.../ads"));
        assertFalse(AdServer.isAdServer("https://evil-amazon-adsystem.com/ads"));
        assertFalse(AdServer.isAdServer("https://amazon-adsystem.com.example.com/ads"));
        assertFalse(AdServer.isAdServer("https://gql.twitch.tv/gql?next=https://edge.ads.twitch.tv/"));
        assertFalse(AdServer.isAdServer("https://edge.ads.twitch.tv.example.com/"));
        assertFalse(AdServer.isAdServer("https://notedge.ads.twitch.tv/"));
        assertFalse(AdServer.isAdServer("edge.ads.twitch.tv/ads"));
        assertFalse(AdServer.isAdServer(null));
        // VOD & Amazon ad system requests are refused through both React Native fetch and Retrofit (and honor Support & switch off).
        assertEquals(AdServer.REFUSED, sent("https://vaes.amazon-adsystem.com/ads"));
        assertTrue(refused(described("https://s.amazon-adsystem.com/api3/generate_did")));
        assertTrue(refused(described("https://edge.ads.twitch.tv/2018-01-01/vod-ads?aid=1")));
        SupportTest.support("CohhCarnage");
        assertFalse(refused(described("https://vaes.amazon-adsystem.com/ads?chan=cohhcarnage&vtype=live")));
        assertTrue(refused(described("https://vaes.amazon-adsystem.com/ads?chan=cohhcarnage&vtype=archive")));
        assertTrue(refused(described("https://vaes.amazon-adsystem.com/ads")));
        Switches.defaultsWithOff(Features.ADS_AD_SERVER);
        assertEquals("https://vaes.amazon-adsystem.com/ads", sent("https://vaes.amazon-adsystem.com/ads"));
    }

    @Test
    public void onlyNativeLiveAdRequestsForTheSupportedChannelPass() throws Exception {
        SupportTest.support("CohhCarnage");
        String endpoint = "https://edge.ads.twitch.tv/2018-01-01/ads?aid=x&pj=";
        String live = java.net.URLEncoder.encode("{\"chan\":\"cohhcarnage\",\"vod_type\":\"live\",\"adunit\":\"android_csai\"}", "UTF-8");
        assertFalse(refused(described(endpoint + live)));
        assertTrue(refused(described(endpoint + live.replace("cohhcarnage", "other"))));
        assertTrue(refused(described(endpoint + live.replace("live", "archive"))));
        assertTrue(refused(described(endpoint + live.replace("android_csai", "display"))));
        assertTrue(refused(described(endpoint.replace("/ads?", "/vod-ads?") + live)));
        assertTrue(refused(described(endpoint + "%7Bbad")));
        assertTrue(refused(described(endpoint + live.replace("cohhcarnage", "1"))));
        String bounded = live + "+".repeat(16 * 1024 - java.net.URLDecoder.decode(live, "UTF-8").length());
        assertFalse(refused(described(endpoint + bounded)));
        assertTrue(refused(described(endpoint + bounded + "+")));
        assertFalse(Guard.failed(Features.ADS_AD_SERVER));
    }
}
