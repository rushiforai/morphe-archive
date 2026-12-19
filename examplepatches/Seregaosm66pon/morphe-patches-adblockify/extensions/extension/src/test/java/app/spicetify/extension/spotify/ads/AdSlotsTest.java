package app.spicetify.extension.spotify.ads;

import app.spicetify.extension.spotify.settings.PatchSettings;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class AdSlotsTest {
    @Before
    public void initialize() {
        var app = RuntimeEnvironment.getApplication();
        app.getSharedPreferences("spicetify_patch_settings", android.content.Context.MODE_PRIVATE).edit().clear().commit();
        app.deleteSharedPreferences("spicetify_patch_settings");
        PatchSettings.initialize(app);
    }

    @Test
    public void suppressesRequestsThatShowOrPrepareAnAd() {
        assertTrue(AdSlots.suppress("preroll", "now"));
        assertTrue(AdSlots.suppress("app-open", "fetch"));
        assertTrue(AdSlots.suppress("marquee", "fetch"));
    }

    @Test
    public void letsSpotifyClearSlots() {
        assertFalse(AdSlots.suppress("preroll", "clear"));
        assertFalse(AdSlots.suppress("app-open", "clear_all"));
    }

    @Test
    public void leavesEveryOtherSlotAlone() {
        assertFalse(AdSlots.suppress("home-above-the-fold", "fetch"));
        assertFalse(AdSlots.suppress("stream", "now"));
        assertFalse(AdSlots.suppress("podcast-show-page", "fetch"));
        assertFalse(AdSlots.suppress("active-play-limit", "fetch"));
        assertFalse(AdSlots.suppress("repeat-play", "now"));
        assertFalse(AdSlots.suppress("on-demand-cap-reached", "fetch"));
    }

    @Test
    public void runsSpotifyUnchangedForMissingValues() {
        assertFalse(AdSlots.suppress(null, "fetch"));
        assertFalse(AdSlots.suppress("", "fetch"));
        assertFalse(AdSlots.suppress("preroll", null));
        assertFalse(AdSlots.suppress("preroll", ""));
    }

    @Test
    public void followsTheSettingWithoutARestart() {
        assertTrue(PatchSettings.blockAdSlotsEnabled());
        PatchSettings.setBlockAdSlotsEnabled(false);
        assertFalse(AdSlots.suppress("preroll", "fetch"));
        PatchSettings.setBlockAdSlotsEnabled(true);
        assertTrue(AdSlots.suppress("preroll", "fetch"));
    }

    @Test
    public void alwaysOnVersionIgnoresTheSetting() {
        PatchSettings.setBlockAdSlotsEnabled(false);
        assertTrue(AdSlots.suppressAlways("preroll", "now"));
        assertFalse(AdSlots.suppressAlways("preroll", "clear"));
        assertFalse(AdSlots.suppressAlways("home-above-the-fold", "fetch"));
        assertFalse(AdSlots.suppressAlways(null, "fetch"));
    }
}
