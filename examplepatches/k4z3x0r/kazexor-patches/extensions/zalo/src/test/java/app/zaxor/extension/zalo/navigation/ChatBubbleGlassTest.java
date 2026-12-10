package app.zaxor.extension.zalo.navigation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

public class ChatBubbleGlassTest {
    @Test
    public void resolvesDistinctTranslucentColorsForOutgoingAndIncomingAcrossThemes() {
        int darkOut = ChatBubbleGlass.resolveBubbleFillColor(true, true);
        int darkIn = ChatBubbleGlass.resolveBubbleFillColor(false, true);
        int lightOut = ChatBubbleGlass.resolveBubbleFillColor(true, false);
        int lightIn = ChatBubbleGlass.resolveBubbleFillColor(false, false);

        assertNotEquals(darkOut, darkIn);
        assertNotEquals(lightOut, lightIn);
        // Must remain translucent (alpha between 0x50 and 0xB0) so wallpaper shows through softly.
        for (int c : new int[] { darkOut, darkIn, lightOut, lightIn }) {
            int alpha = (c >>> 24) & 0xFF;
            assertTrue("Expected translucent alpha, got " + alpha, alpha >= 0x50 && alpha <= 0xB0);
        }
        assertTrue(((ChatBubbleGlass.resolveBubbleRimColor(true, false) >>> 24) & 0xFF) > 0x80);
        assertTrue(((ChatBubbleGlass.resolveBubbleRimColor(false, true) >>> 24) & 0xFF) >= 0x30);
    }

    @Test
    public void classifiesOutgoingBoundsAndRejectsTinyOrFullWidthDrawables() {
        int rowW = 1000;
        assertTrue(ChatBubbleGlass.isOutgoingBounds(400, 960, rowW));
        assertFalse(ChatBubbleGlass.isOutgoingBounds(40, 520, rowW));
        assertFalse(ChatBubbleGlass.isOutgoingBounds(100, 200, 0));

        assertTrue(ChatBubbleGlass.isEligibleBubbleSize(480, 120, rowW, 132, 84));
        assertFalse("Too narrow icon must be skipped", ChatBubbleGlass.isEligibleBubbleSize(80, 120, rowW, 132, 84));
        assertFalse("Too short badge must be skipped", ChatBubbleGlass.isEligibleBubbleSize(200, 40, rowW, 132, 84));
        assertFalse("Full-row highlight (>92%) must be skipped", ChatBubbleGlass.isEligibleBubbleSize(960, 140, rowW, 132, 84));
    }

    @Test
    public void newEcosystemGlassAndLunarKeysArePortableInBackup() {
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.LIQUID_GLASS_DOCK_STRETCH));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.CHAT_BUBBLE_GLASS));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.LIQUID_GLASS_STATUS_BAR));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.VIETNAMESE_LUNAR_CALENDAR));
        assertEquals(1.06f, DockGlassStretch.PRESSED_SCALE_X, 0.001f);
        assertEquals(1.24f, DockGlassStretch.PRESSED_SCALE_Y, 0.001f);
    }
}
