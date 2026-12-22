/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.extension.pinedrama.blockauthor;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * The block controls come with Block author button. Show author region brings the current video
 * hooks along by itself, so without this gate a switch left on from another build, or restored
 * from a backup, put a block button on the feed of a build that has no row to turn it off.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class BlockControlsGateTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private boolean blockAuthor;
    private boolean feedFilter;
    private boolean feedMute;

    @Before public void save() {
        blockAuthor = SettingsStatus.blockAuthorEnabled;
        feedFilter = SettingsStatus.feedFilterEnabled;
        feedMute = SettingsStatus.feedMuteEnabled;
    }

    @After public void restore() {
        SettingsStatus.blockAuthorEnabled = blockAuthor;
        SettingsStatus.feedFilterEnabled = feedFilter;
        SettingsStatus.feedMuteEnabled = feedMute;
        Settings.BLOCK_AUTHOR_BUTTON.resetToDefault();
        Settings.LOCAL_HIDE_BUTTON.resetToDefault();
        Settings.BLOCK_SOUND_BUTTON.resetToDefault();
        Settings.FEED_MUTE_BUTTON.resetToDefault();
    }

    @Test public void switchesLeftOnDrawNothingWithoutThePatch() {
        SettingsStatus.blockAuthorEnabled = false;
        SettingsStatus.feedFilterEnabled = true;
        Settings.BLOCK_AUTHOR_BUTTON.save(true);
        Settings.LOCAL_HIDE_BUTTON.save(true);
        Settings.BLOCK_SOUND_BUTTON.save(true);
        SettingsStatus.feedMuteEnabled = true;
        Settings.FEED_MUTE_BUTTON.save(true);
        assertFalse(BlockAuthorOverlay.blockControlsWanted());
    }

    @Test public void withThePatchEachSwitchBringsTheControls() {
        SettingsStatus.blockAuthorEnabled = true;
        SettingsStatus.feedFilterEnabled = false;
        assertFalse("every switch starts off", BlockAuthorOverlay.blockControlsWanted());
        Settings.BLOCK_AUTHOR_BUTTON.save(true);
        assertTrue(BlockAuthorOverlay.blockControlsWanted());

        Settings.BLOCK_AUTHOR_BUTTON.save(false);
        Settings.LOCAL_HIDE_BUTTON.save(true);
        assertFalse("the hide button acts through the feed filter", BlockAuthorOverlay.blockControlsWanted());
        SettingsStatus.feedFilterEnabled = true;
        assertTrue(BlockAuthorOverlay.blockControlsWanted());

        Settings.LOCAL_HIDE_BUTTON.save(false);
        Settings.BLOCK_SOUND_BUTTON.save(true);
        assertTrue(BlockAuthorOverlay.blockControlsWanted());
    }

    /** The Not interested button is one of the block controls, and only its patch brings it. */
    @Test public void theNotInterestedButtonBringsTheControlsOnlyWithItsPatch() {
        boolean notInterested = SettingsStatus.notInterestedEnabled;
        try {
            SettingsStatus.blockAuthorEnabled = true;
            SettingsStatus.feedFilterEnabled = false;
            SettingsStatus.notInterestedEnabled = false;
            Settings.NOT_INTERESTED_BUTTON.save(true);
            assertFalse("a Not interested switch left on drew controls with no Not interested button patch",
                    BlockAuthorOverlay.blockControlsWanted());
            SettingsStatus.notInterestedEnabled = true;
            assertTrue("the Not interested button alone brought no controls", BlockAuthorOverlay.blockControlsWanted());
        } finally {
            SettingsStatus.notInterestedEnabled = notInterested;
            Settings.NOT_INTERESTED_BUTTON.resetToDefault();
        }
    }

    /** Mute feed videos' button is one of the block controls, and only that patch brings it. */
    @Test public void theMuteButtonBringsTheControlsOnlyWithMuteFeedVideos() {
        SettingsStatus.blockAuthorEnabled = true;
        SettingsStatus.feedFilterEnabled = false;
        SettingsStatus.feedMuteEnabled = false;
        Settings.FEED_MUTE_BUTTON.save(true);
        assertFalse("a mute button switch left on drew controls with no Mute feed videos",
                BlockAuthorOverlay.blockControlsWanted());
        SettingsStatus.feedMuteEnabled = true;
        assertTrue(BlockAuthorOverlay.blockControlsWanted());
    }
}
