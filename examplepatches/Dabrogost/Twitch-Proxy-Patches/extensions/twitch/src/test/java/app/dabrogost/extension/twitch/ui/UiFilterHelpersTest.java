package app.dabrogost.extension.twitch.ui;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UiFilterHelpersTest {
    @Test
    public void matchesReactNativePlayerOverlayTestIdsByFlag() {
        // Cast button testIDs
        assertTrue(UiFilterHelpers.shouldHideRnTestId("player-controls-cast", true, false, false));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("skyline-controls-overlay-cast", true, false, false));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("player-controls-cast", false, true, true));

        // Share button testIDs
        assertTrue(UiFilterHelpers.shouldHideRnTestId("player-controls-share", false, true, false));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("skyline-controls-overlay-share", false, true, false));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("player-controls-share", true, false, true));

        // Create Clip button testIDs
        assertTrue(UiFilterHelpers.shouldHideRnTestId("theatre-clip-button", false, false, true));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("player-controls-clips", false, false, true));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("theatre-clip-button-overlay-region", false, false, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("theatre-clip-button", true, true, false));

        // Unrelated controls must never be hidden
        assertFalse(UiFilterHelpers.shouldHideRnTestId("player-controls-settings", true, true, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("player-controls-mute", true, true, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("player-controls-rotate", true, true, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("", true, true, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId(null, true, true, true));

        // Home Recaps shelf testIDs
        assertTrue(UiFilterHelpers.shouldHideRnTestId("feed-recaps-shelf-absorb", false, false, false, true));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("feed-recaps-shelf", false, false, false, true));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("feed-recaps-shelf-ftue", false, false, false, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("feed-recaps-shelf", true, true, true, false));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("profile-recaps-shelf", false, false, false, true));

        // Hype Train chat testIDs
        assertTrue(UiFilterHelpers.shouldHideRnTestId("skyline-hype-train", false, false, false, false, true));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("hype-train-overlay", false, false, false, false, true));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("hype-train-callout", false, false, false, false, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("skyline-hype-train", true, true, true, true, false));

        // React Native chat header Gift / Subscribe / Upgrade controls (keeping Follow intact)
        assertTrue(UiFilterHelpers.shouldHideRnTestId("gift-button", false, false, false, false, false, true, false));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("subscribe-button", false, false, false, false, false, true, false));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("upgrade-sub-button", false, false, false, false, false, true, false));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("column-chat-overlay-gift", false, false, false, false, false, true, false));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("column-chat-overlay-subscribe", false, false, false, false, false, true, false));
        assertTrue(UiFilterHelpers.shouldHideRnTestId("column-chat-overlay-upgrade", false, false, false, false, false, true, false));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("follow-button", false, false, false, false, false, true, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("column-chat-overlay-follow", false, false, false, false, false, true, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("subscribe-button", true, true, true, true, true, false, true));

        // React Native chat composer Bits button (keeping Points, Emote Picker, and Settings intact)
        assertTrue(UiFilterHelpers.shouldHideRnTestId("chat-tray-button-bits", false, false, false, false, false, false, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("chat-tray-button-bits", true, true, true, true, true, true, false));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("chat-tray-button-emote", true, true, true, true, true, true, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("chat-tray-button-points", true, true, true, true, true, true, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("chat-tray-button-settings", true, true, true, true, true, true, true));

        // React Native Profile page Try Ad-Free banner button (keeping Stream Manager & Analytics intact)
        assertTrue(UiFilterHelpers.shouldHideRnTestId("channel-profile-turbo-button", false, false, false, false, false, false, false, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("channel-profile-turbo-button", true, true, true, true, true, true, true, false));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("channel-profile-stream-manager-button", true, true, true, true, true, true, true, true));
        assertFalse(UiFilterHelpers.shouldHideRnTestId("channel-profile-analytics-button", true, true, true, true, true, true, true, true));
    }
}
