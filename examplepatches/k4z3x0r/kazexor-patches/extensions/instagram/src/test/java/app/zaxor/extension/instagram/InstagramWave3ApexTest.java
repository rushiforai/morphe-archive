/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.instagram;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class InstagramWave3ApexTest {

    @Before
    public void setUp() {
        InstagramSettings.clearTestState();
        InstagramPrivacyAndDmEngine.clearTestState();
        InstagramMediaAndPlaybackEngine.clearTestState();
        InstagramFeedAndUiApexEngine.clearTestState();
    }

    @After
    public void tearDown() {
        InstagramSettings.clearTestState();
        InstagramPrivacyAndDmEngine.clearTestState();
        InstagramMediaAndPlaybackEngine.clearTestState();
        InstagramFeedAndUiApexEngine.clearTestState();
    }

    private void enable(InstagramPatchFeature f) {
        InstagramSettings.markApplied(f.id);
        InstagramSettings.setFeatureEnabled(f, true);
    }

    @Test
    public void testWatchHistoryAndStealthActiveStatusBlocking() {
        enable(InstagramPatchFeature.WATCH_FEED_HISTORY_BLOCKER);
        enable(InstagramPatchFeature.STEALTH_ACTIVE_STATUS);
        assertTrue(InstagramHooks.shouldBlockRequestPath("https://i.instagram.com/api/v1/clips/write_seen_state/"));
        assertTrue(InstagramHooks.shouldBlockRequestPath("https://i.instagram.com/api/v1/presence/get_presence/"));
        assertFalse(InstagramHooks.shouldBlockRequestPath("https://i.instagram.com/api/v1/live/12345/video_chunk/"));
    }

    @Test
    public void testManualPostReplyReadReceiptLifecycle() {
        enable(InstagramPatchFeature.MANUAL_POST_REPLY_SEEN);
        String url = "https://i.instagram.com/api/v1/direct_v2/threads/thread_abc/items/1/seen/";
        assertTrue(InstagramHooks.shouldBlockRequestPath(url));
        InstagramPrivacyAndDmEngine.markThreadReplied("thread_abc");
        assertFalse(InstagramHooks.shouldBlockRequestPath(url));
    }

    @Test
    public void testGhostModeActionLockBlocksAccidentalLikes() {
        enable(InstagramPatchFeature.GHOST_STORY_VIEWER);
        enable(InstagramPatchFeature.GHOST_MODE_ACTION_LOCK);
        assertTrue(InstagramHooks.shouldBlockRequestPath("https://i.instagram.com/api/v1/media/12345/like/"));
    }

    @Test
    public void testDmMacrosBookmarksAndAntiPhishing() {
        enable(InstagramPatchFeature.DM_MACROS_AND_BOOKMARKS);
        InstagramPrivacyAndDmEngine.registerMacro("/bank", "Vietcombank 0123456789");
        assertEquals("Vietcombank 0123456789", InstagramPrivacyAndDmEngine.expandMacros("/bank"));
        InstagramPrivacyAndDmEngine.bookmarkMessage("Work", "Meet at 9AM");
        assertEquals(1, InstagramPrivacyAndDmEngine.getBookmarks().size());
        assertTrue(InstagramPrivacyAndDmEngine.isSuspiciousDmLink("https://bit.ly/free-badge"));
        assertTrue(InstagramPrivacyAndDmEngine.isSuspiciousDmLink("https://meta-verify-help.com/login"));
        assertFalse(InstagramPrivacyAndDmEngine.isSuspiciousDmLink("https://www.instagram.com/p/abc123/"));
    }

    @Test
    public void testSmartMediaNamingAndReelsQuotaLock() {
        enable(InstagramPatchFeature.REELS_SCROLL_LOCK_QUOTA);
        String fn = InstagramMediaAndPlaybackEngine.formatSmartMediaFilename("k4z3x0r", "reel", "9981", "mp4", 1734134400000L);
        assertTrue(fn.startsWith("@k4z3x0r_"));
        assertTrue(fn.endsWith("_reel_9981.mp4"));

        InstagramMediaAndPlaybackEngine.setReelsQuotaLimit(2);
        assertFalse(InstagramMediaAndPlaybackEngine.recordReelAndCheckLock());
        assertFalse(InstagramMediaAndPlaybackEngine.recordReelAndCheckLock());
        assertTrue(InstagramMediaAndPlaybackEngine.recordReelAndCheckLock());
    }

    @Test
    public void testJpegExifStripperRemovesApp1Segment() {
        // Minimal synthetic JPEG: SOI + APP1 (len 6, "Exif") + SOS + EOI
        byte[] jpeg = new byte[]{
            (byte) 0xFF, (byte) 0xD8,
            (byte) 0xFF, (byte) 0xE1, 0x00, 0x06, 'E', 'x', 'i', 'f',
            (byte) 0xFF, (byte) 0xDA, 0x01, 0x02,
            (byte) 0xFF, (byte) 0xD9
        };
        byte[] stripped = InstagramMediaAndPlaybackEngine.stripJpegExifSegments(jpeg);
        byte[] expected = new byte[]{
            (byte) 0xFF, (byte) 0xD8,
            (byte) 0xFF, (byte) 0xDA, 0x01, 0x02,
            (byte) 0xFF, (byte) 0xD9
        };
        assertArrayEquals(expected, stripped);
    }

    @Test
    public void testKeywordShieldPassiveUnfollowerAndCustomShareDomain() {
        enable(InstagramPatchFeature.KEYWORD_BOT_COMMENT_FILTER);
        InstagramFeedAndUiApexEngine.setBlockedKeywords(Arrays.asList("spoiler", "promo"));
        assertTrue(InstagramFeedAndUiApexEngine.shouldFilterContentText("Big movie SPOILER alert!"));
        assertTrue(InstagramFeedAndUiApexEngine.shouldFilterContentText("Check my bio for free followers"));
        assertFalse(InstagramFeedAndUiApexEngine.shouldFilterContentText("Great sunset photo today"));

        List<String> unfollowers = InstagramFeedAndUiApexEngine.computePassiveUnfollowers(
                Arrays.asList("alice", "bob", "charlie"),
                Arrays.asList("alice", "charlie"));
        assertEquals(Arrays.asList("bob"), unfollowers);

        enable(InstagramPatchFeature.EXTERNAL_BROWSER_SHARE_DOMAIN);
        InstagramFeedAndUiApexEngine.setCustomShareDomain("vxinstagram.com");
        assertEquals(
                "https://vxinstagram.com/reel/XYZ/",
                InstagramHooks.sanitizeShareUrl("https://www.instagram.com/reel/XYZ/?igsh=abc123"));
    }
}
