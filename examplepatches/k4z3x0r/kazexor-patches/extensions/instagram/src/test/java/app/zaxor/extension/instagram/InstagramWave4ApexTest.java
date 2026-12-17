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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class InstagramWave4ApexTest {

    @Before
    public void setUp() {
        InstagramSettings.clearTestState();
        InstagramSystemAndChatEngine.clearTestState();
        InstagramProfileAndMediaApexEngine.clearTestState();
        InstagramDeclutterAndLayoutEngine.clearTestState();
    }

    @After
    public void tearDown() {
        InstagramSettings.clearTestState();
        InstagramSystemAndChatEngine.clearTestState();
        InstagramProfileAndMediaApexEngine.clearTestState();
        InstagramDeclutterAndLayoutEngine.clearTestState();
    }

    private void enable(InstagramPatchFeature f) {
        InstagramSettings.markApplied(f.id);
        InstagramSettings.setFeatureEnabled(f, true);
    }

    @Test
    public void testArSlimmerMicrogGpsAndChatTools() {
        enable(InstagramPatchFeature.AR_EFFECTS_ASSET_SLIMMER);
        enable(InstagramPatchFeature.MICROG_SIGNATURE_TRUST_BRIDGE);
        assertTrue(InstagramHooks.shouldBlockRequestPath("https://i.instagram.com/api/v1/spark_ar/effect_assets/"));
        assertTrue(InstagramHooks.shouldBlockRequestPath("https://i.instagram.com/api/v1/attestation/verify/"));

        InstagramSystemAndChatEngine.setSpoofLocation(10.7769, 106.7009, "Ho Chi Minh City");
        assertEquals(10.7769, InstagramSystemAndChatEngine.getSpoofedLatitude(), 0.0001);
        assertEquals("Ho Chi Minh City", InstagramSystemAndChatEngine.getSpoofedLabel());

        InstagramSystemAndChatEngine.storeChatPreview("t1", "Hello preview");
        assertEquals("Hello preview", InstagramSystemAndChatEngine.getChatPreview("t1"));
        InstagramSystemAndChatEngine.saveDmScrollOffset("t1", 420);
        assertEquals(420, InstagramSystemAndChatEngine.getDmScrollOffset("t1"));
        assertTrue(InstagramSystemAndChatEngine.formatCallRecordingFilename("alice", 1734134400000L).startsWith("IGCall_alice_"));
    }

    @Test
    public void testProfileReelsSorterCommentSearchVp9AndStoryPriority() {
        List<InstagramProfileAndMediaApexEngine.ReelMetricItem> reels = Arrays.asList(
                new InstagramProfileAndMediaApexEngine.ReelMetricItem("r1", 500, 20, 1000L),
                new InstagramProfileAndMediaApexEngine.ReelMetricItem("r2", 9000, 10, 2000L),
                new InstagramProfileAndMediaApexEngine.ReelMetricItem("r3", 1200, 800, 3000L));
        assertEquals("r2", InstagramProfileAndMediaApexEngine.sortProfileReels(reels, "views").get(0).id);
        assertEquals("r3", InstagramProfileAndMediaApexEngine.sortProfileReels(reels, "likes").get(0).id);

        List<String> found = InstagramProfileAndMediaApexEngine.searchComments(
                Arrays.asList("Nice shot!", "What camera lens is this?", "Love it"), "camera");
        assertEquals(1, found.size());

        enable(InstagramPatchFeature.VP9_CODEC_QUALITY_LOCK);
        assertTrue(InstagramProfileAndMediaApexEngine.shouldPreferVp9OverAv1());

        enable(InstagramPatchFeature.STORY_PRIORITY_ZOOM_PLAYBACK);
        InstagramProfileAndMediaApexEngine.pinVipStoryAccount("bestie", true);
        List<String> ordered = InstagramProfileAndMediaApexEngine.reorderStoriesByVipPriority(
                Arrays.asList("random1", "random2", "bestie"));
        assertEquals(Arrays.asList("bestie", "random1", "random2"), ordered);
    }

    @Test
    public void testGranularSurfaceAndButtonDeclutter() {
        enable(InstagramPatchFeature.GRANULAR_SURFACE_HIDER);
        enable(InstagramPatchFeature.GRANULAR_BUTTON_SETTINGS_HIDER);
        InstagramDeclutterAndLayoutEngine.setSurfaceHidden("stories_tray", true);
        InstagramDeclutterAndLayoutEngine.setButtonHidden("repost_btn", true);
        assertTrue(InstagramDeclutterAndLayoutEngine.isSurfaceHidden("stories_tray"));
        assertFalse(InstagramDeclutterAndLayoutEngine.isSurfaceHidden("home_feed"));
        assertTrue(InstagramDeclutterAndLayoutEngine.isButtonHidden("repost_btn"));
        assertFalse(InstagramDeclutterAndLayoutEngine.isButtonHidden("like_btn"));

        // Verify real Instagram 458.0.0.58.163 resource-name declutter mapping
        assertTrue(InstagramLiveGestureEngine.shouldHideResourceEntry("reel_tray"));
        assertTrue(InstagramLiveGestureEngine.shouldHideResourceEntry("row_feed_button_repost"));
        assertFalse(InstagramLiveGestureEngine.shouldHideResourceEntry("row_feed_button_like"));

        enable(InstagramPatchFeature.CHAT_ONLY_MINIMALIST);
        assertTrue(InstagramLiveGestureEngine.shouldHideResourceEntry("feed_tab"));
        assertTrue(InstagramLiveGestureEngine.shouldHideResourceEntry("clips_tab"));
        assertFalse(InstagramLiveGestureEngine.shouldHideResourceEntry("direct_tab"));

        enable(InstagramPatchFeature.META_AI_PURGE);
        assertTrue(InstagramLiveGestureEngine.shouldHideResourceEntry("direct_ai_agents_entry_point"));

        assertEquals("459.0", InstagramLiveGestureEngine.resolveHudVersionLabel(null));
        assertEquals("stories_tray", InstagramDeclutterAndLayoutEngine.serializeSetToCsv(
                Arrays.asList(" stories_tray ")));

        enable(InstagramPatchFeature.SAVE_INSTANTS_TO_GALLERY);
        String instantCdn = "https://scontent.cdninstagram.com/v/t51.2885-15/instant_photo_1080.jpg";
        assertEquals(instantCdn, InstagramHooks.filterTigonUrl(instantCdn));
        assertTrue(InstagramPowerSuite.getCapturedMediaUrlsSnapshot().contains(instantCdn));
    }
}
