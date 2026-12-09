package app.zaxor.extension.instagram;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class InstagramWaveVHelpersTest {

    @Before
    public void setUp() {
        InstagramSettings.resetForTests();
        InstagramLogger.resetForTest();
        InstagramSettings.markApplied(InstagramPatchFeature.HIDE_PROFILE_FOLLOWER_COUNTS.id);
        InstagramSettings.markApplied(InstagramPatchFeature.HIDE_REELS_FOLLOW_BUTTON.id);
        InstagramSettings.setMasterPaused(false);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_PROFILE_FOLLOWER_COUNTS, false);
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_REELS_FOLLOW_BUTTON, false);
    }

    @After
    public void tearDown() {
        InstagramSettings.setMasterPaused(false);
    }

    @Test
    public void hideProfileFollowerCountsRespectsToggleAndMasterPause() {
        assertFalse(InstagramWaveVHelpers.shouldHideProfileFollowerCounts());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_PROFILE_FOLLOWER_COUNTS, true);
        assertTrue(InstagramWaveVHelpers.shouldHideProfileFollowerCounts());
        InstagramSettings.setMasterPaused(true);
        assertFalse(InstagramWaveVHelpers.shouldHideProfileFollowerCounts());
    }

    @Test
    public void hideReelsFollowButtonRespectsToggleAndMasterPause() {
        assertFalse(InstagramWaveVHelpers.shouldHideReelsFollowButton());
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_REELS_FOLLOW_BUTTON, true);
        assertTrue(InstagramWaveVHelpers.shouldHideReelsFollowButton());
        InstagramSettings.setMasterPaused(true);
        assertFalse(InstagramWaveVHelpers.shouldHideReelsFollowButton());
    }

    @Test
    public void profileFollowerCountResourceNamesMatchExpectedAnchors() {
        assertTrue(InstagramWaveVHelpers.isProfileFollowerCountViewName("row_profile_header_textview_followers_count"));
        assertTrue(InstagramWaveVHelpers.isProfileFollowerCountViewName("profile_header_following_stacked_familiar"));
        assertFalse(InstagramWaveVHelpers.isProfileFollowerCountViewName("profile_header_bio_text"));
        assertFalse(InstagramWaveVHelpers.shouldHideProfileFollowerCountView("row_profile_header_textview_followers_count"));
        InstagramSettings.setFeatureEnabled(InstagramPatchFeature.HIDE_PROFILE_FOLLOWER_COUNTS, true);
        assertTrue(InstagramWaveVHelpers.shouldHideProfileFollowerCountView("row_profile_header_textview_followers_count"));
        assertFalse(InstagramWaveVHelpers.shouldHideProfileFollowerCountView("profile_header_bio_text"));
        InstagramWaveVHelpers.applyProfileFollowerCountsVisibility(null);
    }
}
