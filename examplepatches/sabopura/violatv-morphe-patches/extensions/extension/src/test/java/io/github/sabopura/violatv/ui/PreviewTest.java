package io.github.sabopura.violatv.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.graphics.PixelFormat;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;

/** The previews of Home and the player follow their switches and checks; the stand-in emote draws. */
public class PreviewTest {
    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void theViewerCountIsShortAsTwitchWritesItOrInFull() {
        assertEquals("1.2万人が視聴中", HomePreview.viewers(false, true));
        assertEquals("12,345人が視聴中", HomePreview.viewers(true, true));
        assertEquals("12.3K viewers", HomePreview.viewers(false, false));
        assertEquals("12,345 viewers", HomePreview.viewers(true, false));
    }

    @Test
    public void aPartIsHiddenOnlyWhileItsSwitchIsOnAndItIsTicked() {
        assertFalse(HomePreview.hidden(Features.CHECK_INTERFACE_NAV_BAR_CREATE));
        Switches.set(Features.INTERFACE_NAV_BAR, true);
        assertTrue(HomePreview.hidden(Features.CHECK_INTERFACE_NAV_BAR_CREATE));
        assertFalse(HomePreview.hidden(Features.CHECK_INTERFACE_NAV_BAR_LABELS));
        assertFalse(PlayerPreview.hidden(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        Switches.set(Features.PLAYBACK_HIDE_BUTTONS, true);
        assertTrue(PlayerPreview.hidden(Features.CHECK_PLAYBACK_HIDE_BUTTONS_CLIP));
        assertFalse(PlayerPreview.hidden(Features.CHECK_PLAYBACK_HIDE_BUTTONS_SHARE));
        assertFalse("the settings button never goes", PlayerPreview.hidden(PlayerPreview.CHECKS[0]));
    }

    @Test
    public void theStandInEmoteTakesAlphaAndFilters() {
        // Its drawing runs on a device, in the chat's preview: android.jar's stubs give a drawable no bounds.
        ChatPreview.Face face = new ChatPreview.Face();
        face.setAlpha(128);
        face.setColorFilter(null);
        assertEquals(PixelFormat.TRANSLUCENT, face.getOpacity());
    }
}
