package app.hushmessenger.extension;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.os.Looper;
import android.view.View;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
@LooperMode(LooperMode.Mode.PAUSED)
public class LinkPlayerTest {
    private Activity activity;
    private FakeJar jar;
    private final LinkPlayerSheet.Jar realJar = LinkPlayerSheet.jar;
    private final LinkPlayerSheet.Lookup realLookup = LinkPlayerSheet.lookup;
    private final java.util.concurrent.Executor realLookups = LinkPlayerSheet.lookups;
    /** What the share link lookup was handed, and what it answers. No test reaches the network. */
    private final java.util.List<Uri> lookedAt = new java.util.ArrayList<>();
    private String shareAnswer;

    @Before public void reset() {
        lookedAt.clear();
        shareAnswer = null;
        LinkPlayerSheet.lookup = (share, agent) -> {
            lookedAt.add(share);
            return shareAnswer;
        };
        LinkPlayerSheet.lookups = Runnable::run;
        Context context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(context);
        activity = Robolectric.buildActivity(Activity.class).setup().get();
        jar = new FakeJar();
        LinkPlayerSheet.jar = jar;
    }

    /** The browser's jar as far as the window can tell: setting a cookie already expired deletes it. */
    static final class FakeJar implements LinkPlayerSheet.Jar {
        final java.util.Map<String, java.util.Set<String>> cookies = new java.util.HashMap<>();
        final java.util.List<String> expired = new java.util.ArrayList<>();
        final java.util.List<String> storageDeleted = new java.util.ArrayList<>();

        void set(String site, String name) {
            cookies.computeIfAbsent(site, any -> new java.util.LinkedHashSet<>()).add(name);
        }

        @Override public java.util.Set<String> cookieNames(String site) {
            return new java.util.LinkedHashSet<>(cookies.getOrDefault(site, java.util.Collections.emptySet()));
        }

        @Override public void expire(String site, String name) {
            expired.add(site + " " + name);
            java.util.Set<String> names = cookies.get(site);
            if (names != null) names.remove(name);
        }

        @Override public void deleteStorage(String site) {
            storageDeleted.add(site);
        }
    }

    @After public void restore() {
        LinkPlayerSheet showing = LinkPlayerSheet.showing;
        if (showing != null) showing.close();
        LinkPlayerSheet.jar = realJar;
        LinkPlayerSheet.lookup = realLookup;
        LinkPlayerSheet.lookups = realLookups;
        LinkPlayerSheet.forgetCheck();
    }

    private static void on(boolean play) {
        Settings.preferences.edit().putBoolean(LinkPlayer.KEY, play).commit();
    }

    private static LinkPlayer.Embed embed(String link) {
        return LinkPlayer.embedFor(Uri.parse(link));
    }

    // ---- which links are a video page ----

    @Test public void everyShapeOfAYouTubeVideoLinkIsOne() {
        String[] links = {
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            "https://m.youtube.com/watch?v=dQw4w9WgXcQ&t=30s",
            "https://youtu.be/dQw4w9WgXcQ",
            "https://youtu.be/dQw4w9WgXcQ?si=abc",
            "https://www.youtube.com/shorts/dQw4w9WgXcQ",
            "https://www.youtube.com/live/dQw4w9WgXcQ",
            "https://music.youtube.com/watch?v=dQw4w9WgXcQ",
        };
        for (String link : links) {
            LinkPlayer.Embed found = embed(link);
            assertNotNull(link, found);
            assertEquals(link, LinkPlayer.YOUTUBE, found.platform);
            assertTrue(link, found.page.startsWith(LinkPlayer.YOUTUBE_HOST + "/embed/dQw4w9WgXcQ?"));
            assertTrue(link, found.fallbackPage.startsWith(LinkPlayer.YOUTUBE_FALLBACK_HOST + "/embed/dQw4w9WgXcQ?"));
            assertTrue(link, found.ownControls);
        }
    }

    @Test public void theOtherThreePlatformsGetTheirOwnEmbed() {
        LinkPlayer.Embed tiktok = embed("https://www.tiktok.com/@someone/video/7312345678901234567");
        assertEquals(LinkPlayer.TIKTOK, tiktok.platform);
        // #330: TikTok's documented Embed Player, which starts by itself and says when it can't play the video.
        assertEquals("https://www.tiktok.com/player/v1/7312345678901234567?autoplay=1&rel=0", tiktok.page);
        assertFalse(tiktok.ownControls);
        assertTrue("TikTok's player tells only the page around it what went wrong", tiktok.framed);
        assertNull("Only YouTube has a second host to try", tiktok.fallbackPage);

        assertEquals("https://www.instagram.com/reel/Cx1y2z3A4b5/embed/", embed("https://www.instagram.com/reel/Cx1y2z3A4b5/").page);
        assertEquals("https://www.instagram.com/reel/Cx1y2z3A4b5/embed/", embed("https://www.instagram.com/reels/Cx1y2z3A4b5/").page);
        assertEquals("https://www.instagram.com/p/Cx1y2z3A4b5/embed/", embed("https://instagram.com/p/Cx1y2z3A4b5/?igsh=xyz").page);
        assertEquals(LinkPlayer.INSTAGRAM, embed("https://www.instagram.com/tv/Cx1y2z3A4b5/").platform);

        // #246: the links Messenger's own preview cards carry, read off a phone. TikTok's number is in base 36 behind
        // an "e", and Instagram puts the account in front of the reel.
        assertEquals("https://www.tiktok.com/player/v1/6718335390845095173?autoplay=1&rel=0",
            embed("https://www.tiktok.com/@scout2015/video/e1f1jf4uutrchx").page);
        assertEquals("https://www.instagram.com/reel/fA9uwTtkSN/embed/",
            embed("https://www.instagram.com/diegoquinteiro/reel/fA9uwTtkSN/").page);
        assertEquals("https://www.instagram.com/p/Cx1y2z3A4b5/embed/", embed("https://www.instagram.com/someone/p/Cx1y2z3A4b5/").page);

        LinkPlayer.Embed watch = embed("https://www.facebook.com/watch?v=1234567890");
        assertEquals(LinkPlayer.FACEBOOK, watch.platform);
        assertTrue(watch.page.startsWith("https://www.facebook.com/plugins/video.php?href="));
        assertTrue(watch.page.endsWith("&show_text=false&autoplay=true"));
        assertTrue("#246: Facebook's plays in a frame, the way YouTube's does", watch.framed);
        assertFalse(watch.ownControls);
        assertFalse(embed("https://www.instagram.com/reel/Cx1y2z3A4b5/").framed);
        assertTrue(embed("https://youtu.be/dQw4w9WgXcQ").framed);
        assertNotNull(embed("https://www.facebook.com/reel/1234567890"));
        assertNotNull(embed("https://www.facebook.com/somepage/videos/1234567890"));
        assertNotNull(embed("https://www.facebook.com/share/v/aBcDeFg123/"));
    }

    @Test public void aLinkThatIsNotAVideoPageIsLeftAlone() {
        String[] links = {
            // The same hosts, on a page that isn't one video.
            "https://www.youtube.com/@someone",
            "https://www.youtube.com/playlist?list=PLabcdefghijklmnop",
            "https://www.youtube.com/watch?v=tooshort",
            "https://www.tiktok.com/@someone",
            "https://www.instagram.com/someone/",
            "https://www.instagram.com/stories/someone/1234567890/",
            "https://www.instagram.com/someone/reels/",
            "https://www.instagram.com/someone/tagged/Cx1y2z3A4b5/",
            "https://www.tiktok.com/@someone/video/ezzzzzzzzzzzzz",
            "https://www.tiktok.com/@someone/video/e0000",
            "https://www.tiktok.com/@someone/video/eabc",
            "https://www.facebook.com/someone",
            "https://www.facebook.com/stories/1234567890/",
            // The shortened ones, which only the server can resolve.
            "https://vm.tiktok.com/ZMabc123/",
            "https://vt.tiktok.com/ZSabc123/",
            "https://fb.watch/aBcDeFg123/",
            // Somewhere else entirely, and a link that isn't the web at all.
            "https://example.com/watch?v=dQw4w9WgXcQ",
            "https://notyoutube.com/watch?v=dQw4w9WgXcQ",
            "mailto:someone@example.com",
            "fb-messenger://user/1234",
        };
        for (String link : links) assertNull(link, embed(link));
        assertNull(LinkPlayer.embedFor(null));
    }

    @Test public void aFacebookShareLinkIsLookedUpFirstAndTheOthersAreNot() {
        // #330: the Facebook app shares /share/v/ and /share/r/ codes, and Facebook's frame answers those with
        // "Video Unavailable", so the window reads which video the code stands for before it loads anything.
        for (String share : new String[] {
            "https://www.facebook.com/share/v/aBcDeFg123/",
            "https://www.facebook.com/share/r/1AbCdEfGh/",
            "https://m.facebook.com/share/v/aBcDeFg123/?mibextid=wwXIfr",
        }) {
            LinkPlayer.Embed found = embed(share);
            assertNotNull(share, found);
            assertTrue(share, found.lookup);
            assertEquals(share, LinkPlayer.FACEBOOK, found.platform);
        }
        for (String video : new String[] {
            "https://www.facebook.com/watch?v=1234567890",
            "https://www.facebook.com/reel/1234567890",
            "https://www.facebook.com/somepage/videos/1234567890",
            "https://www.tiktok.com/@someone/video/7312345678901234567",
            "https://youtu.be/dQw4w9WgXcQ",
        }) assertFalse(video, embed(video).lookup);
        assertNull("A share link to something other than a video or reel is left alone",
            embed("https://www.facebook.com/share/p/aBcDeFg123/"));
    }

    @Test public void aFacebookVideoAddressWithItsTitleInItIsOneToo() {
        // #330: the address a share link's page names often has the video's title between /videos/ and its number.
        LinkPlayer.Embed titled = embed("https://www.facebook.com/somepage/videos/a-song-cover-by-a-family-band/1234567890123456/");
        assertNotNull(titled);
        assertTrue(titled.page.contains(Uri.encode("https://www.facebook.com/somepage/videos/a-song-cover-by-a-family-band/1234567890123456/")));
        assertNull("A title with no number after it isn't a video", embed("https://www.facebook.com/somepage/videos/a-title/"));
        assertNull(embed("https://www.facebook.com/somepage/videos/a-title/not-a-number/"));
    }

    @Test public void onlyAFacebookVideoAddressAShareLinkNamesGoesInTheFrame() {
        String[] videos = {
            "https://www.facebook.com/reel/1234567890123/",
            "https://www.facebook.com/watch/?v=1234567890123",
            "https://m.facebook.com/somepage/videos/1234567890123/",
            "https://www.facebook.com/somepage/videos/a-title/1234567890123/",
        };
        for (String video : videos) {
            LinkPlayer.Embed found = LinkPlayer.facebookVideo(video);
            assertNotNull(video, found);
            assertFalse(video, found.lookup);
            assertTrue(video, found.framed);
            assertEquals(video, embed(video).page, found.page);
        }
        String[] others = {
            null,
            "",
            "https://www.facebook.com/61576380613400/posts/a-title/122193044216879353/",
            "https://www.facebook.com/photo/?fbid=1234567890",
            "https://www.facebook.com/somepage",
            "https://www.facebook.com/share/v/aBcDeFg123/",
            "http://www.facebook.com/reel/1234567890123/",
            "https://notfacebook.com/reel/1234567890123/",
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
        };
        for (String other : others) assertNull(String.valueOf(other), LinkPlayer.facebookVideo(other));
    }

    @Test public void aHostIsReadWithoutThePartThatOnlySaysWhichSizeOfTheSiteItIs() {
        assertEquals("youtube.com", LinkPlayer.host(Uri.parse("https://M.YouTube.com/watch?v=dQw4w9WgXcQ")));
        assertEquals("youtube.com", LinkPlayer.host(Uri.parse("https://web.youtube.com/")));
        assertEquals("", LinkPlayer.host(Uri.parse("mailto:someone@example.com")));
    }

    // ---- the switch in front of it ----

    /** The links a TikTok and an Instagram preview card hand over when tapped (#246). */
    private static final String[] CARD_LINKS = {
        "https://www.tiktok.com/@someone/video/7312345678901234567", "https://www.instagram.com/reel/Cx1y2z3A4b5/"};

    @Test public void theSwitchOffLeavesEveryLinkToMessenger() {
        on(false);
        assertFalse(Settings.playVideoLink(activity, Uri.parse("https://youtu.be/dQw4w9WgXcQ")));
        for (String link : CARD_LINKS) assertFalse(link, Settings.playVideoLink(activity, Uri.parse(link)));
        assertNull(LinkPlayerSheet.showing);
    }

    @Test public void aTikTokOrInstagramCardsLinkIsTakenWithTheSwitchOn() {
        for (String link : CARD_LINKS) {
            LinkPlayerSheet sheet = open(link);
            assertSame(link, sheet, LinkPlayerSheet.showing);
        }
    }

    @Test public void pausedOrInSafeModeNoLinkIsTaken() {
        on(true);
        Settings.preferences.edit().putBoolean("paused", true).commit();
        assertFalse(Settings.playVideoLink(activity, Uri.parse("https://youtu.be/dQw4w9WgXcQ")));
        Settings.preferences.edit().putBoolean("paused", false).putBoolean("safe_mode", true).commit();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(RuntimeEnvironment.getApplication());
        assertTrue(CrashGuard.isSafeMode());
        assertFalse(Settings.playVideoLink(activity, Uri.parse("https://youtu.be/dQw4w9WgXcQ")));
        assertNull(LinkPlayerSheet.showing);
    }

    @Test public void withTheSwitchOnOnlyAVideoPageIsTaken() {
        on(true);
        assertFalse(Settings.playVideoLink(activity, Uri.parse("https://example.com/")));
        assertNull(LinkPlayerSheet.showing);
        assertTrue(Settings.playVideoLink(activity, Uri.parse("https://youtu.be/dQw4w9WgXcQ")));
        assertNotNull(LinkPlayerSheet.showing);
    }

    @Test public void withNoScreenToHangAWindowOnTheLinkFallsThrough() {
        on(true);
        assertFalse(Settings.playVideoLink(null, Uri.parse("https://youtu.be/dQw4w9WgXcQ")));
        assertNull(LinkPlayerSheet.showing);
    }

    @Test public void offTheMainThreadTheLinkFallsThrough() throws Exception {
        on(true);
        AtomicBoolean played = new AtomicBoolean(true);
        Thread other = new Thread(() -> played.set(Settings.playVideoLink(activity, Uri.parse("https://youtu.be/dQw4w9WgXcQ"))));
        other.start();
        other.join();
        assertFalse(played.get());
        assertNull(LinkPlayerSheet.showing);
    }

    // ---- the window itself ----

    private LinkPlayerSheet open(String link) {
        on(true);
        assertTrue(Settings.playVideoLink(activity, Uri.parse(link)));
        LinkPlayerSheet sheet = LinkPlayerSheet.showing;
        assertNotNull(sheet);
        return sheet;
    }

    /** A frame that counts how often it's asked where the video is, in a window the test can send out of sight. */
    static final class CountedFrame extends android.webkit.WebView {
        int asked;
        int window = View.VISIBLE;

        CountedFrame(Context context) {
            super(context);
        }

        @Override public void evaluateJavascript(String script, android.webkit.ValueCallback<String> answer) {
            if ("hushStatus()".equals(script)) asked++;
            super.evaluateJavascript(script, answer);
        }

        /** The window state a phone reports, set by the test: a test's dialog window isn't put on a screen. */
        @Override public int getWindowVisibility() {
            return window;
        }

        int realWindow() {
            return super.getWindowVisibility();
        }
    }

    /** Left open behind other apps, the window stops asking the frame twice a second (#320). */
    @Test public void aWindowOutOfSightStopsAskingWhereTheVideoIsUntilItsBack() {
        LinkPlayerSheet.frames = CountedFrame::new;
        try {
            LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
            CountedFrame frame = (CountedFrame) sheet.frame;
            idleMs(LinkPlayerSheet.POLL_MS * 4);
            assertTrue("it asks while it shows: " + frame.asked + " (shown " + frame.isShown() + ", test window "
                + frame.realWindow() + ")", frame.asked >= 3);
            frame.window = View.GONE;
            idleMs(LinkPlayerSheet.POLL_MS);
            frame.asked = 0;
            idleMs(LinkPlayerSheet.POLL_MS * 20);
            assertEquals("out of sight it asks nothing", 0, frame.asked);
            frame.window = View.VISIBLE;
            // Android lays the window out again as it comes back, and that pass draws.
            frame.requestLayout();
            idleMs(LinkPlayerSheet.POLL_MS * 2);
            assertTrue("it asks again once the window is back", frame.asked > 0);
            sheet.close();
            frame.asked = 0;
            idleMs(LinkPlayerSheet.POLL_MS * 4);
            assertEquals(0, frame.asked);
        } finally {
            LinkPlayerSheet.frames = android.webkit.WebView::new;
        }
    }

    /** The jar is Messenger's too, so closing takes back only the cookies the frame added, and opening takes nothing. */
    @Test public void closingTakesBackOnlyTheCookiesTheFrameAdded() {
        jar.set(LinkPlayer.YOUTUBE_HOST, "PREF");
        jar.set("https://www.messenger.com", "xs");
        LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
        assertTrue("#191: Invisible buttons lists its buttons with HushMessenger's own", InvisibleButtons.isOwn(sheet.root));
        assertTrue(jar.expired.isEmpty());
        assertTrue(jar.storageDeleted.isEmpty());
        // What the embed sets while it plays.
        jar.set(LinkPlayer.YOUTUBE_HOST, "VISITOR_INFO1_LIVE");
        sheet.close();
        assertEquals(java.util.List.of(LinkPlayer.YOUTUBE_HOST + " VISITOR_INFO1_LIVE"), jar.expired);
        assertEquals(java.util.Set.of("PREF"), jar.cookieNames(LinkPlayer.YOUTUBE_HOST));
        assertEquals(java.util.Set.of("xs"), jar.cookieNames("https://www.messenger.com"));
        assertEquals(java.util.List.of(LinkPlayer.YOUTUBE_HOST), jar.storageDeleted);
        assertNull(LinkPlayerSheet.showing);
    }

    @Test public void theSecondTryOnTheOrdinaryHostIsTakenBackTooWithoutItsOwnCookies() {
        jar.set(LinkPlayer.YOUTUBE_FALLBACK_HOST, "SID");
        LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
        sheet.loadFailed();
        assertTrue(sheet.onFallback);
        jar.set(LinkPlayer.YOUTUBE_FALLBACK_HOST, "YSC");
        sheet.close();
        assertEquals(java.util.List.of(LinkPlayer.YOUTUBE_FALLBACK_HOST + " YSC"), jar.expired);
        assertEquals("A sign-in YouTube already had stays", java.util.Set.of("SID"), jar.cookieNames(LinkPlayer.YOUTUBE_FALLBACK_HOST));
        assertEquals(java.util.Set.of(LinkPlayer.YOUTUBE_HOST, LinkPlayer.YOUTUBE_FALLBACK_HOST), new java.util.HashSet<>(jar.storageDeleted));
    }

    /** Messenger's own pages sign in and store things on Facebook's and Instagram's sites, and all of that stays. */
    @Test public void onMetasSitesOnlyTheFramesOwnCookiesGo() {
        jar.set("https://www.facebook.com", "c_user");
        jar.set("https://www.instagram.com", "sessionid");
        LinkPlayerSheet facebook = open("https://www.facebook.com/watch?v=1234567890");
        jar.set("https://www.facebook.com", "datr");
        facebook.close();
        LinkPlayerSheet instagram = open("https://www.instagram.com/reel/Cx1y2z3A4b5/");
        jar.set("https://www.instagram.com", "csrftoken");
        instagram.close();
        assertEquals(java.util.List.of("https://www.facebook.com datr", "https://www.instagram.com csrftoken"), jar.expired);
        assertEquals(java.util.Set.of("c_user"), jar.cookieNames("https://www.facebook.com"));
        assertEquals(java.util.Set.of("sessionid"), jar.cookieNames("https://www.instagram.com"));
        assertTrue("Their page storage is Messenger's too", jar.storageDeleted.isEmpty());
    }

    /** With Android's own jar, a window opened and closed leaves every other site's cookies in place. */
    @Test public void theRealJarKeepsMessengersOwnCookies() {
        LinkPlayerSheet.jar = new LinkPlayerSheet.BrowserJar();
        android.webkit.CookieManager browser = android.webkit.CookieManager.getInstance();
        browser.setCookie("https://www.messenger.com", "xs=1");
        browser.setCookie("https://www.facebook.com", "c_user=2");
        browser.setCookie(LinkPlayer.YOUTUBE_HOST, "PREF=3");
        browser.setCookie(LinkPlayer.YOUTUBE_HOST, "OTHER=4");
        assertEquals(java.util.Set.of("PREF", "OTHER"), LinkPlayerSheet.jar.cookieNames(LinkPlayer.YOUTUBE_HOST));
        open("https://youtu.be/dQw4w9WgXcQ").close();
        open("https://www.facebook.com/watch?v=1234567890").close();
        open("https://www.tiktok.com/@someone/video/7312345678901234567").close();
        assertTrue(browser.getCookie("https://www.messenger.com").contains("xs=1"));
        assertTrue(browser.getCookie("https://www.facebook.com").contains("c_user=2"));
        assertTrue(browser.getCookie(LinkPlayer.YOUTUBE_HOST).contains("PREF=3"));
    }

    @Test public void theFrameKeepsNothingAndTalksToNoOneButTheEmbed() {
        LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
        android.webkit.WebSettings settings = sheet.frame.getSettings();
        // #246: TikTok's embed shows only "Server error" with no page storage. The jar empties it with the cookies.
        assertTrue(settings.getDomStorageEnabled());
        assertFalse(settings.getAllowFileAccess());
        assertFalse(settings.getAllowContentAccess());
        assertEquals(android.webkit.WebSettings.LOAD_NO_CACHE, settings.getCacheMode());
        assertTrue("The embeds are scripts", settings.getJavaScriptEnabled());
    }

    @Test public void theButtonsFadeWhileItPlaysAndStayUpWhenItDoesNot() {
        LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
        sheet.onStatus("\"" + LinkPlayerSheet.PLAYING + "\\u0001Never Gonna Give You Up\"");
        assertEquals(LinkPlayerSheet.PLAYING, sheet.state);
        assertTrue("Playing, the buttons get out of the way", sheet.fadeWaiting);
        assertEquals("Never Gonna Give You Up", sheet.videoTitle);
        assertEquals("Never Gonna Give You Up", sheet.title.getText().toString());

        sheet.onStatus("\"" + LinkPlayerSheet.PAUSED + "\\u0001Never Gonna Give You Up\"");
        assertFalse("Paused, the buttons are the point", sheet.fadeWaiting);
        assertEquals(View.VISIBLE, sheet.buttons.getVisibility());

        sheet.onStatus("\"" + LinkPlayerSheet.ENDED + "\\u0001Never Gonna Give You Up\"");
        assertFalse("Finished, Play again stays on screen", sheet.fadeWaiting);
    }

    private static void idleMs(long ms) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms));
    }

    /**
     * Plays until the fade timer fires and hands the fade to the buttons' animator, then stops before its first frame.
     * Robolectric runs a whole fade inside the idle that fires it, so the timer's runnable is run by hand here.
     */
    private LinkPlayerSheet fadeUnderWay() {
        LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
        sheet.onStatus("\"" + LinkPlayerSheet.PLAYING + "\"");
        idleMs(LinkPlayerSheet.FADE_MS - 1);
        assertTrue("The fade is waiting", sheet.fadeWaiting);
        sheet.fade.run();
        assertFalse("The fade has started", sheet.fadeWaiting);
        assertEquals(1f, sheet.buttons.getAlpha(), 0f);
        return sheet;
    }

    /** #246: a tap while the buttons fade out brings them back for good, so Pause stays in reach. */
    @Test public void aTapWhileTheButtonsFadeBringsThemBackForGood() {
        LinkPlayerSheet sheet = fadeUnderWay();
        sheet.showButtons();
        idleMs(LinkPlayerSheet.FADE_ANIMATION_MS * 2);
        assertEquals("Tapped, the buttons stay up", View.VISIBLE, sheet.buttons.getVisibility());
        assertEquals(1f, sheet.buttons.getAlpha(), 0f);
        assertTrue("And they fade again later", sheet.fadeWaiting);
    }

    /** #246: pausing while the buttons fade out leaves them up. */
    @Test public void pausingWhileTheButtonsFadeLeavesThemUp() {
        LinkPlayerSheet sheet = fadeUnderWay();
        sheet.onStatus("\"" + LinkPlayerSheet.PAUSED + "\"");
        idleMs(LinkPlayerSheet.FADE_MS + LinkPlayerSheet.FADE_ANIMATION_MS * 2);
        assertEquals("Paused, the buttons stay up", View.VISIBLE, sheet.buttons.getVisibility());
        assertEquals(1f, sheet.buttons.getAlpha(), 0f);
    }

    @Test public void anAnswerTheFrameCouldNotGiveChangesNothing() {
        LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
        int before = sheet.state;
        for (String answer : new String[] {null, "null", "\"\"", "\"not a state\"", "\"\\u0001a title\""}) {
            sheet.onStatus(answer);
            assertEquals(String.valueOf(answer), before, sheet.state);
        }
    }

    @Test public void fullScreenDoesNotStartTheVideoOver() {
        LinkPlayerSheet sheet = open("https://www.tiktok.com/@someone/video/7312345678901234567");
        assertEquals(1, sheet.loads);
        sheet.setFullScreen(true);
        assertTrue(sheet.fullScreen);
        assertEquals("The page stays put", 1, sheet.loads);
        assertEquals(View.GONE, sheet.title.getVisibility());
        sheet.setFullScreen(false);
        assertFalse(sheet.fullScreen);
        assertEquals(1, sheet.loads);
        assertEquals(View.VISIBLE, sheet.title.getVisibility());
    }

    @Test public void aFrameThatWontLoadTriesTheOtherHostOnceThenHandsTheLinkOn() {
        LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
        sheet.loadFailed();
        assertTrue("The privacy host can be blocked on the phone itself", sheet.onFallback);
        assertEquals(2, sheet.loads);
        assertNotNull(LinkPlayerSheet.showing);
        sheet.loadFailed();
        assertNull("A second failure gives the link back rather than leaving a blank window", LinkPlayerSheet.showing);
    }

    @Test public void aPlatformWithNoSecondHostHandsTheLinkOnAtOnce() {
        LinkPlayerSheet sheet = open("https://www.instagram.com/reel/Cx1y2z3A4b5/");
        sheet.loadFailed();
        assertNull(LinkPlayerSheet.showing);
    }

    /** A failed load the way the frame reports it, through the client the window gave it. */
    private static void fails(LinkPlayerSheet sheet, android.webkit.WebView frame, String url, boolean mainFrame) {
        android.webkit.WebResourceRequest request = new android.webkit.WebResourceRequest() {
            @Override public Uri getUrl() {
                return Uri.parse(url);
            }

            @Override public boolean isForMainFrame() {
                return mainFrame;
            }

            @Override public boolean isRedirect() {
                return false;
            }

            @Override public boolean hasGesture() {
                return false;
            }

            @Override public String getMethod() {
                return "GET";
            }

            @Override public java.util.Map<String, String> getRequestHeaders() {
                return java.util.Collections.emptyMap();
            }
        };
        frame.getWebViewClient().onReceivedError(frame, request, null);
    }

    @Test public void somethingThePageFetchesFailingLeavesTheVideoUp() {
        LinkPlayerSheet sheet = open("https://www.instagram.com/reel/Cx1y2z3A4b5/");
        android.webkit.WebView frame = sheet.frame;
        // #246: Instagram's embed went straight to the browser. Its own logging and stream calls fail now and then.
        fails(sheet, frame, "https://www.instagram.com/api/graphql", false);
        fails(sheet, frame, "https://www.instagram.com/reel/Cx1y2z3A4b5/embed/", false);
        fails(sheet, frame, "https://scontent.cdninstagram.com/v/t50/clip.mp4", false);
        assertSame("Only the page itself failing gives the link back", sheet, LinkPlayerSheet.showing);
        assertFalse(sheet.closed);
        fails(sheet, frame, "https://www.instagram.com/reel/Cx1y2z3A4b5/embed/", true);
        assertNull(LinkPlayerSheet.showing);
    }

    @Test public void onYouTubeOnlyTheEmbedFrameFailingMovesItToTheOtherHost() {
        LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
        android.webkit.WebView frame = sheet.frame;
        fails(sheet, frame, "https://www.youtube-nocookie.com/embed/establish_zw?x=1", false);
        fails(sheet, frame, "https://www.youtube-nocookie.com/youtubei/v1/log_event?alt=json", false);
        assertFalse("The player's own calls failing isn't the host being blocked", sheet.onFallback);
        assertEquals(1, sheet.loads);
        fails(sheet, frame, "https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ?enablejsapi=1&playsinline=1", false);
        assertTrue(sheet.onFallback);
        assertEquals(2, sheet.loads);
        fails(sheet, frame, "https://www.youtube.com/embed/establish_zw", false);
        fails(sheet, frame, "https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ", false);
        assertSame("Neither a call on the ordinary host nor the old frame going is the new frame failing", sheet,
            LinkPlayerSheet.showing);
        fails(sheet, frame, "https://www.youtube.com/embed/dQw4w9WgXcQ?enablejsapi=1", false);
        assertNull(LinkPlayerSheet.showing);
    }

    @Test public void facebookAndTikTokPlayInAFrameOnHushsOwnPageAndInstagramIsThePage() {
        // #246: as the page itself, Facebook's video played with sound over a black box on a phone where YouTube's,
        // in a frame on Hush's page, showed. Now Facebook's goes the same way.
        LinkPlayerSheet facebook = open("https://www.facebook.com/watch?v=1234567890");
        org.robolectric.shadows.ShadowWebView.LoadDataWithBaseURL wrapped = shadowOf(facebook.frame).getLastLoadDataWithBaseURL();
        assertNotNull("Facebook's embed goes in a page of Hush's own", wrapped);
        assertNull("and isn't loaded as the page itself", shadowOf(facebook.frame).getLastLoadedUrl());
        assertEquals("https://www.facebook.com", wrapped.baseUrl);
        assertEquals(LinkPlayerSheet.frameDocument(embed("https://www.facebook.com/watch?v=1234567890").page), wrapped.data);
        assertTrue(wrapped.data.contains("<iframe "));
        assertTrue(wrapped.data.contains("plugins/video.php?href="));
        assertFalse("The frame's page fetches no script", wrapped.data.contains("<script src"));
        // #246: the picture sat high with a strip under it, so the page fits Facebook's video box to the player once the
        // frame loads and again every half second.
        assertTrue(wrapped.data.contains("addEventListener('load',hushFit);setInterval(hushFit,500);"));
        assertTrue(wrapped.data.contains("e.style.setProperty('height','100vh','important')"));

        // #330: TikTok's player says what went wrong only to the page around it.
        LinkPlayerSheet tiktok = open("https://www.tiktok.com/@someone/video/7312345678901234567");
        org.robolectric.shadows.ShadowWebView.LoadDataWithBaseURL player = shadowOf(tiktok.frame).getLastLoadDataWithBaseURL();
        assertNotNull("TikTok's player goes in a page of Hush's own", player);
        assertNull(shadowOf(tiktok.frame).getLastLoadedUrl());
        assertEquals("https://www.tiktok.com", player.baseUrl);
        assertEquals(LinkPlayerSheet.tiktokDocument(embed("https://www.tiktok.com/@someone/video/7312345678901234567").page),
            player.data);
        assertTrue(player.data.contains("src='https://www.tiktok.com/player/v1/7312345678901234567?autoplay=1&amp;rel=0'"));
        assertFalse("Facebook's box fitting stays off TikTok's page", player.data.contains("hushFit"));

        LinkPlayerSheet instagram = open("https://www.instagram.com/reel/Cx1y2z3A4b5/");
        assertEquals("https://www.instagram.com/reel/Cx1y2z3A4b5/embed/", shadowOf(instagram.frame).getLastLoadedUrl());
        assertNull(shadowOf(instagram.frame).getLastLoadDataWithBaseURL());
    }

    @Test public void tiktoksPageReadsOnlyTikTokPlayerMessagesAndCannotBeEndedEarly() {
        String document = LinkPlayerSheet.tiktokDocument("https://www.tiktok.com/player/v1/1'onload&x=1");
        assertFalse("A quote mark stays inside the address", document.contains("1'onload"));
        assertTrue(document.contains("1&#39;onload&amp;x=1"));
        assertFalse("The page fetches no script", document.contains("<script src"));
        assertTrue("Only TikTok's own site is listened to", document.contains("if(e.origin!=='https://www.tiktok.com')return;"));
        assertTrue("and only its player's messages", document.contains("d['x-tiktok-player']!==true"));
        assertTrue(document.contains("if(d.type==='onPlayerError'){hushError="));
        assertTrue(document.contains("function hushGone(){return hushError?true:null;}"));
        assertTrue(document.contains("function hushVideo()"));
    }

    @Test public void aTikTokVideoItsPlayerWontPlayGoesOnToTheApp() {
        // #330: some TikTok links came up dark or as a card saying to watch on TikTok. Those are videos TikTok won't
        // play off its own site, and its player says so, so the link goes on to the TikTok app.
        String shared = "https://www.tiktok.com/@someone/video/7312345678901234567";
        LinkPlayerSheet tiktok = open(shared);
        idle(LinkPlayerSheet.WATCH_MS + 100);
        assertEquals("hushGone()", shadowOf(tiktok.frame).getLastEvaluatedJavascript());
        tiktok.onFrameAnswer("null");
        assertSame("A player that hasn't said anything is left to play", tiktok, LinkPlayerSheet.showing);
        assertNull(shadowOf(activity).getNextStartedActivity());
        tiktok.onVideoCheck("\"state 1, error 1001\"");
        assertEquals("TikTok: state 1, error 1001", LinkPlayerSheet.reportLine());
        tiktok.onFrameAnswer("true");
        assertNull(LinkPlayerSheet.showing);
        android.content.Intent opened = shadowOf(activity).getNextStartedActivity();
        assertNotNull(opened);
        assertEquals(Uri.parse(shared), opened.getData());
    }

    /** A frame that keeps every script it's asked to run. */
    static final class RecordingFrame extends android.webkit.WebView {
        final java.util.List<String> scripts = new java.util.ArrayList<>();

        RecordingFrame(Context context) {
            super(context);
        }

        @Override public void evaluateJavascript(String script, android.webkit.ValueCallback<String> answer) {
            scripts.add(script);
            super.evaluateJavascript(script, answer);
        }

        int played() {
            return java.util.Collections.frequency(scripts, LinkPlayerSheet.INSTAGRAM_PLAY);
        }
    }

    @Test public void anInstagramVideoStartsWithoutATap() {
        // #330: Instagram's embed showed the video's first picture, and a tap there opened the Instagram app.
        LinkPlayerSheet.frames = RecordingFrame::new;
        try {
            LinkPlayerSheet instagram = open("https://www.instagram.com/reel/Cx1y2z3A4b5/");
            RecordingFrame frame = (RecordingFrame) instagram.frame;
            int before = frame.played();
            android.webkit.WebViewClient client = frame.getWebViewClient();
            client.onPageFinished(frame, "https://www.instagram.com/reel/Cx1y2z3A4b5/embed/");
            assertEquals("Started once the embed's page is in", before + 1, frame.played());
            client.onPageFinished(frame, "about:blank");
            client.onPageFinished(frame, "https://example.com/");
            client.onPageFinished(frame, null);
            assertEquals("Nothing is run on a page that isn't Instagram's", before + 1, frame.played());
            assertTrue(LinkPlayerSheet.INSTAGRAM_PLAY.contains("document.querySelector('video')"));
            assertTrue(LinkPlayerSheet.INSTAGRAM_PLAY.contains(".play()"));

            LinkPlayerSheet tiktok = open("https://www.tiktok.com/@someone/video/7312345678901234567");
            RecordingFrame other = (RecordingFrame) tiktok.frame;
            other.getWebViewClient().onPageFinished(other, "https://www.tiktok.com/player/v1/7312345678901234567");
            assertEquals("The other embeds start themselves", 0, other.played());
            tiktok.close();
            other.getWebViewClient().onPageFinished(other, "https://www.instagram.com/reel/Cx1y2z3A4b5/embed/");
            assertEquals(0, other.played());
        } finally {
            LinkPlayerSheet.frames = android.webkit.WebView::new;
        }
    }

    // ---- Facebook share links (#330) ----

    @Test public void aFacebookShareLinkPlaysTheVideoItsPageNames() {
        String shared = "https://www.facebook.com/share/v/aBcDeFg123/";
        String video = "https://www.facebook.com/somepage/videos/a-title/1234567890123/";
        shareAnswer = video;
        LinkPlayerSheet facebook = open(shared);
        assertEquals("The share link is read once", java.util.Collections.singletonList(Uri.parse(shared)), lookedAt);
        assertEquals("Nothing goes in the frame until the answer is back on the main thread", 0, facebook.loads);
        assertNull(shadowOf(facebook.frame).getLastLoadDataWithBaseURL());
        assertNotNull("The window and its Open in Facebook button are up meanwhile", facebook.buttons);
        idle(10);
        assertEquals(1, facebook.loads);
        org.robolectric.shadows.ShadowWebView.LoadDataWithBaseURL wrapped = shadowOf(facebook.frame).getLastLoadDataWithBaseURL();
        assertNotNull(wrapped);
        assertEquals("https://www.facebook.com", wrapped.baseUrl);
        assertEquals(LinkPlayerSheet.frameDocument(LinkPlayer.facebookVideo(video).page), wrapped.data);
        assertFalse("The frame gets the video's own address, not the share code", wrapped.data.contains("aBcDeFg123"));
        // From there it's watched like any Facebook frame.
        idle(LinkPlayerSheet.WATCH_MS + 100);
        assertEquals("hushGone()", shadowOf(facebook.frame).getLastEvaluatedJavascript());
        assertTrue(facebook.isThePage(Uri.parse("https://www.facebook.com/plugins/video.php?href=x"), false));
        assertSame(facebook, LinkPlayerSheet.showing);
    }

    @Test public void aShareLinkThatDoesntNameAVideoGoesOnToTheApp() {
        String shared = "https://www.facebook.com/share/r/1AbCdEfGh/";
        String[] answers = {null, "https://www.facebook.com/61576380613400/posts/a-title/122193044216879353/",
            "https://www.facebook.com/share/r/1AbCdEfGh/"};
        for (String answer : answers) {
            shareAnswer = answer;
            LinkPlayerSheet facebook = open(shared);
            idle(10);
            assertNull(String.valueOf(answer), LinkPlayerSheet.showing);
            assertTrue(facebook.closed);
            assertEquals("Nothing went in the frame", 0, facebook.loads);
            android.content.Intent opened = shadowOf(activity).getNextStartedActivity();
            assertNotNull(String.valueOf(answer), opened);
            assertEquals(Uri.parse(shared), opened.getData());
        }
    }

    @Test public void aShareLinkLookupThatFailsGoesOnToTheAppWithoutTakingMessengerDown() {
        LinkPlayerSheet.lookup = (share, agent) -> {
            throw new IllegalStateException("no network");
        };
        String shared = "https://www.facebook.com/share/v/aBcDeFg123/";
        LinkPlayerSheet facebook = open(shared);
        idle(10);
        assertTrue(facebook.closed);
        android.content.Intent opened = shadowOf(activity).getNextStartedActivity();
        assertNotNull(opened);
        assertEquals(Uri.parse(shared), opened.getData());
    }

    @Test public void aShareLinkAnsweredAfterTheWindowClosedChangesNothing() {
        java.util.List<Runnable> waiting = new java.util.ArrayList<>();
        LinkPlayerSheet.lookups = waiting::add;
        shareAnswer = "https://www.facebook.com/reel/1234567890123/";
        LinkPlayerSheet facebook = open("https://www.facebook.com/share/v/aBcDeFg123/");
        assertEquals("The lookup runs off the main thread", 1, waiting.size());
        assertTrue("and hasn't been made yet", lookedAt.isEmpty());
        facebook.close();
        waiting.get(0).run();
        idle(10);
        assertEquals(0, facebook.loads);
        assertNull(shadowOf(activity).getNextStartedActivity());
        assertNull(LinkPlayerSheet.showing);
    }

    @Test public void theLinkInTheFramesAddressCannotEndItEarly() {
        String page = "https://www.facebook.com/plugins/video.php?href=https%3A%2F%2Fwww.facebook.com%2Fwatch%3Fv%3D1'onload&x=1";
        String document = LinkPlayerSheet.frameDocument(page);
        assertFalse("A quote mark in the shared link stays inside the address", document.contains("1'onload"));
        assertTrue(document.contains("1&#39;onload&amp;x=1"));
    }

    @Test public void onFacebookOnlyTheEmbedFrameFailingHandsTheLinkOn() {
        LinkPlayerSheet sheet = open("https://www.facebook.com/somepage/videos/1234567890");
        android.webkit.WebView frame = sheet.frame;
        fails(sheet, frame, "https://www.facebook.com/ajax/bz?__a=1", false);
        fails(sheet, frame, "https://video-mia5-2.xx.fbcdn.net/o1/v/t2/f2/m412/clip.mp4", false);
        assertSame("The player's own calls failing leaves the video up", sheet, LinkPlayerSheet.showing);
        fails(sheet, frame, "https://www.facebook.com/plugins/video.php?href=x", false);
        assertNull("The embed frame itself failing gives the link back", LinkPlayerSheet.showing);
    }

    @Test public void aFramedEmbedsVideoIsReadOnceForTheProblemReport() {
        // #246: Facebook's video was a black box with sound on one phone and fine on another, so the report says how it
        // went: frames decoded and not drawn, or none decoded.
        LinkPlayerSheet facebook = open("https://www.facebook.com/watch?v=1234567890");
        idle(LinkPlayerSheet.CHECK_MS - 500);
        assertNotEquals("Read only once the video has had time to start", "hushVideo()",
            shadowOf(facebook.frame).getLastEvaluatedJavascript());
        idle(1000);
        assertEquals("hushVideo()", shadowOf(facebook.frame).getLastEvaluatedJavascript());
        assertTrue(LinkPlayerSheet.frameDocument("https://www.facebook.com/plugins/video.php?href=x").contains("function hushVideo()"));

        assertEquals("", LinkPlayerSheet.reportLine());
        facebook.onVideoCheck("null");
        assertEquals("A frame that answered nothing leaves no line", "", LinkPlayerSheet.reportLine());
        facebook.onVideoCheck("\"400x225, 3 s in, ready 4, 80 frames, 0 dropped\"");
        assertEquals("Facebook: 400x225, 3 s in, ready 4, 80 frames, 0 dropped", LinkPlayerSheet.reportLine());
        facebook.onVideoCheck("\"<b>a chat's words?</b>\\n" + new String(new char[200]).replace((char) 0, (char) 120) + "\"");
        assertFalse("Only letters, digits, spaces, commas and dots are kept", LinkPlayerSheet.reportLine().matches(".*[^0-9A-Za-z ,.:].*"));
        assertEquals(80, LinkPlayerSheet.reportLine().length());

        LinkPlayerSheet instagram = open("https://www.instagram.com/reel/Cx1y2z3A4b5/");
        idle(LinkPlayerSheet.CHECK_MS + 500);
        assertNotEquals("An embed that is the page itself is never read", "hushVideo()",
            shadowOf(instagram.frame).getLastEvaluatedJavascript());
    }

    @Test public void aFacebookVideoItsFrameWontShowGoesOnToTheApp() {
        // #269: a video Facebook won't show in a frame comes up as "Video Unavailable" with no player in the page.
        String shared = "https://www.facebook.com/watch?v=1234567890";
        LinkPlayerSheet facebook = open(shared);
        assertTrue(LinkPlayerSheet.frameDocument("https://www.facebook.com/plugins/video.php?href=x").contains("function hushGone()"));
        idle(LinkPlayerSheet.WATCH_MS + 100);
        assertEquals("Asked as soon as the page can have loaded", "hushGone()", shadowOf(facebook.frame).getLastEvaluatedJavascript());
        facebook.onFrameAnswer("null");
        assertSame("A page still loading is left to load", facebook, LinkPlayerSheet.showing);
        assertNull(shadowOf(activity).getNextStartedActivity());
        facebook.onFrameAnswer("true");
        assertNull("No player in the page closes the window", LinkPlayerSheet.showing);
        android.content.Intent opened = shadowOf(activity).getNextStartedActivity();
        assertNotNull("and the link goes on to the app", opened);
        assertEquals(Uri.parse(shared), opened.getData());
        assertNull("With no Facebook app on the phone, Android picks", opened.getComponent());
    }

    @Test public void aLinkHandedOnOpensInItsSitesAppEvenWhenThatAppIsPatched() {
        // #269: a re-signed Facebook isn't the site's verified app, so a plain link went to the browser's login page.
        String shared = "https://www.facebook.com/reel/1234567890";
        // A link leaves the window as one a browser would hand on, so it reaches only screens that take those.
        android.content.Intent asked = new android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(shared))
            .addCategory(android.content.Intent.CATEGORY_BROWSABLE).setPackage("com.facebook.katana");
        android.content.pm.PackageManager packages = activity.getPackageManager();
        for (String name : new String[] {"com.facebook.deeplinking.aliasactivity.CatchAllUriAliasActivity", "com.facebook.katana.IntentUriHandler"}) {
            android.content.pm.ResolveInfo screen = new android.content.pm.ResolveInfo();
            screen.activityInfo = new android.content.pm.ActivityInfo();
            screen.activityInfo.packageName = "com.facebook.katana";
            screen.activityInfo.name = name;
            shadowOf(packages).addResolveInfoForIntent(asked, screen);
        }
        LinkPlayerSheet facebook = open(shared);
        idle(LinkPlayerSheet.WATCH_MS + 100);
        facebook.onFrameAnswer("true");
        android.content.Intent opened = shadowOf(activity).getNextStartedActivity();
        assertNotNull(opened);
        assertEquals(Uri.parse(shared), opened.getData());
        assertEquals("Its first screen is named, so Android doesn't ask which of the two",
            new android.content.ComponentName("com.facebook.katana", "com.facebook.deeplinking.aliasactivity.CatchAllUriAliasActivity"),
            opened.getComponent());
        assertTrue((opened.getFlags() & android.content.Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
    }

    @Test public void eachSiteNamesItsOwnApps() {
        assertEquals(java.util.Arrays.asList("com.facebook.katana"), LinkPlayer.appsFor(Uri.parse("https://m.facebook.com/watch?v=1")));
        assertEquals(java.util.Arrays.asList("com.facebook.katana"), LinkPlayer.appsFor(Uri.parse("https://fb.watch/abc/")));
        assertEquals(java.util.Arrays.asList("com.instagram.android"), LinkPlayer.appsFor(Uri.parse("https://www.instagram.com/reel/Cx1/")));
        assertEquals(java.util.Arrays.asList("com.zhiliaoapp.musically", "com.ss.android.ugc.trill"),
            LinkPlayer.appsFor(Uri.parse("https://vm.tiktok.com/ZM1/")));
        assertEquals(java.util.Arrays.asList("com.google.android.youtube"), LinkPlayer.appsFor(Uri.parse("https://youtu.be/dQw4w9WgXcQ")));
        assertTrue("Anywhere else is left to Android", LinkPlayer.appsFor(Uri.parse("https://example.com/video")).isEmpty());
        assertTrue(LinkPlayer.appsFor(Uri.parse("https://notfacebook.com/x")).isEmpty());
    }

    @Test public void aFacebookFrameWithAVideoIsLeftToPlay() {
        LinkPlayerSheet facebook = open("https://www.facebook.com/watch?v=1234567890");
        idle(LinkPlayerSheet.WATCH_MS + 100);
        facebook.onFrameAnswer("false");
        idle(LinkPlayerSheet.CHECK_MS);
        assertSame(facebook, LinkPlayerSheet.showing);
        assertNull(shadowOf(activity).getNextStartedActivity());
        assertEquals("Once it has a video it's only read for the report", "hushVideo()",
            shadowOf(facebook.frame).getLastEvaluatedJavascript());
        // An answer after the window closed changes nothing.
        facebook.close();
        facebook.onFrameAnswer("true");
        assertNull(shadowOf(activity).getNextStartedActivity());
    }

    @Test public void aFrameThatNeverSaysStopsBeingAskedOnceTheVideoIsRead() {
        LinkPlayerSheet facebook = open("https://www.facebook.com/watch?v=1234567890");
        for (int i = 0; i < 20; i++) {
            idle(LinkPlayerSheet.WATCH_MS);
            facebook.onFrameAnswer("null");
        }
        assertEquals((int) (LinkPlayerSheet.CHECK_MS / LinkPlayerSheet.WATCH_MS), facebook.watches);
        assertSame(facebook, LinkPlayerSheet.showing);
    }

    private static void idle(long millis) {
        org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(millis));
    }

    /** A finger down and up on [view], the way the screen sends it. Answers whether the view kept the tap. */
    private static boolean tap(View view) {
        long now = android.os.SystemClock.uptimeMillis();
        android.view.MotionEvent down = android.view.MotionEvent.obtain(now, now, android.view.MotionEvent.ACTION_DOWN, 10, 10, 0);
        android.view.MotionEvent up = android.view.MotionEvent.obtain(now, now + 60, android.view.MotionEvent.ACTION_UP, 10, 10, 0);
        boolean kept = view.dispatchTouchEvent(down);
        kept &= view.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
        return kept;
    }

    @Test public void aTapOnTheVideoBringsTheButtonsBackOnceTheyHaveFaded() {
        LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
        sheet.onStatus("\"" + LinkPlayerSheet.PLAYING + "\\u0001Me at the zoo\"");
        idle(LinkPlayerSheet.FADE_MS + LinkPlayerSheet.FADE_ANIMATION_MS + 200);
        assertEquals("Playing, the buttons get out of the way", View.INVISIBLE, sheet.buttons.getVisibility());
        // #246: with them gone the frame took every tap, so nothing could pause the video.
        assertTrue("YouTube plays through Hush's buttons, so its frame doesn't get the tap", tap(sheet.frame));
        assertEquals(View.VISIBLE, sheet.buttons.getVisibility());
        assertEquals(1f, sheet.buttons.getAlpha(), 0f);
    }

    @Test public void overTheOtherEmbedsOnlyHushsOwnButtonsTakeATap() {
        LinkPlayerSheet sheet = open("https://www.tiktok.com/@someone/video/7312345678901234567");
        assertFalse("The rest of the video goes to the embed's own buttons", sheet.buttons.isClickable());
        idle(LinkPlayerSheet.FADE_MS + LinkPlayerSheet.FADE_ANIMATION_MS + 200);
        assertEquals(View.INVISIBLE, sheet.buttons.getVisibility());
        tap(sheet.frame);
        assertEquals("A tap on the video brings Open and full screen back", View.VISIBLE, sheet.buttons.getVisibility());
    }

    @Test public void asecondTapReplacesTheWindowRatherThanStackingOne() {
        LinkPlayerSheet first = open("https://youtu.be/dQw4w9WgXcQ");
        LinkPlayerSheet second = open("https://www.tiktok.com/@someone/video/7312345678901234567");
        assertNotSame(first, second);
        assertTrue(first.closed);
        assertSame(second, LinkPlayerSheet.showing);
    }

    @Test public void whatThePlayerLoadsForItselfIsNotATapGoingSomewhere() {
        LinkPlayerSheet sheet = open("https://youtu.be/dQw4w9WgXcQ");
        assertTrue(sheet.onEmbedHost(Uri.parse("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ")));
        assertFalse(sheet.onEmbedHost(Uri.parse("https://www.youtube.com/watch?v=dQw4w9WgXcQ")));
        assertFalse(sheet.onEmbedHost(Uri.parse("https://example.com/")));
        // Once the privacy host has failed, the ordinary one is the player and the privacy one is somewhere else.
        sheet.loadFailed();
        assertTrue(sheet.onEmbedHost(Uri.parse("https://www.youtube.com/embed/dQw4w9WgXcQ")));
    }

    @Test public void onlyAWebAddressLeavesTheWindow() {
        String shared = "https://youtu.be/dQw4w9WgXcQ";
        LinkPlayerSheet sheet = open(shared);
        String[] refused = {"javascript:alert(1)", "JavaScript:alert(1)", "intent://x#Intent;package=com.example;end",
            "file:///sdcard/page.html", "content://com.facebook.orca.hush.settings/all", "data:text/html,hi", "market://details?id=x"};
        for (String address : refused) {
            sheet.handOff(Uri.parse(address));
            assertNull(address, shadowOf(activity).getNextStartedActivity());
            assertSame(address + " leaves the video playing", sheet, LinkPlayerSheet.showing);
            assertFalse(sheet.closed);
        }
        // The route a page's own move takes: refused, and the frame doesn't follow it either.
        android.webkit.WebViewClient client = shadowOf(sheet.frame).getWebViewClient();
        assertTrue(client.shouldOverrideUrlLoading(sheet.frame, mainFrameRequest("intent://x#Intent;package=com.example;end")));
        assertNull(shadowOf(activity).getNextStartedActivity());
        assertSame(sheet, LinkPlayerSheet.showing);

        for (String address : new String[] {"HTTPS://www.youtube.com/watch?v=dQw4w9WgXcQ", "http://example.com/video"}) {
            LinkPlayerSheet player = open(shared);
            player.handOff(Uri.parse(address));
            android.content.Intent opened = shadowOf(activity).getNextStartedActivity();
            assertNotNull(address, opened);
            assertEquals(Uri.parse(address), opened.getData());
            assertEquals(android.content.Intent.ACTION_VIEW, opened.getAction());
            assertTrue(address, opened.hasCategory(android.content.Intent.CATEGORY_BROWSABLE));
            assertTrue(player.closed);
        }
    }

    private static android.webkit.WebResourceRequest mainFrameRequest(String address) {
        return new android.webkit.WebResourceRequest() {
            @Override public Uri getUrl() { return Uri.parse(address); }
            @Override public boolean isForMainFrame() { return true; }
            @Override public boolean isRedirect() { return false; }
            @Override public boolean hasGesture() { return true; }
            @Override public String getMethod() { return "GET"; }
            @Override public java.util.Map<String, String> getRequestHeaders() { return java.util.Collections.emptyMap(); }
        };
    }

    @Test public void theYouTubeWrapperEscapesItsAddressAndTalksOnlyToYouTube() {
        String document = LinkPlayerSheet.youtubeDocument(LinkPlayer.YOUTUBE_HOST + "/embed/x?a=1'onload='alert(1)&b=<script>");
        assertFalse("A quote mark stays inside the address", document.contains("'onload='"));
        assertTrue(document.contains("/embed/x?a=1&#39;onload=&#39;alert(1)&amp;b=&lt;script&gt;'"));
        assertFalse("No message goes to just any site", document.contains("'*'"));
        assertTrue(document.contains("o='" + LinkPlayer.YOUTUBE_HOST + "'"));
        assertTrue("Only the frame's own site is heard", document.contains("if(e.origin!==o||e.source!==f.contentWindow)return;"));
        assertTrue(document.contains("}),o);"));
        String fallback = LinkPlayerSheet.youtubeDocument(embed("https://youtu.be/dQw4w9WgXcQ").fallbackPage);
        assertTrue(fallback.contains("o='" + LinkPlayer.YOUTUBE_FALLBACK_HOST + "'"));
        assertEquals(LinkPlayer.YOUTUBE_HOST, LinkPlayerSheet.youtubeOrigin(LinkPlayer.YOUTUBE_HOST + "/embed/x"));
        assertEquals("Only the ordinary host's own pages count as it", LinkPlayer.YOUTUBE_HOST,
            LinkPlayerSheet.youtubeOrigin(LinkPlayer.YOUTUBE_FALLBACK_HOST + ".example.com/embed/x"));
    }

    @Test public void theYouTubeWrapperDrivesTheEmbedWithoutLoadingAnyoneElsesScript() {
        String page = LinkPlayerSheet.youtubeDocument(embed("https://youtu.be/dQw4w9WgXcQ").page);
        assertFalse("No script of YouTube's is fetched", page.contains("iframe_api"));
        assertTrue(page.contains("postMessage"));
        assertTrue(page.contains("hushStatus"));
        assertTrue(page.contains("playVideo"));
        assertTrue(page.contains("pauseVideo"));
    }
}
