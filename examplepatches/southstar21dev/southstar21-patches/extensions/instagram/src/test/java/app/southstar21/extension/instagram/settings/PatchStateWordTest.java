package app.southstar21.extension.instagram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.After;
import org.junit.Test;

import app.southstar21.extension.instagram.ui.LineIcons;

public class PatchStateWordTest {
    private static BooleanSetting flag(String key) {
        return new BooleanSetting(key, "Flag " + key, null, false, false);
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    @Test
    public void onWithNothingPickedSaysSo() {
        TestPreferences.install();
        BooleanSetting a = flag("t_a"), b = flag("t_b");
        PatchSettings patch = new PatchSettings("t", "Test", "A test.", () -> true, new SettingsGroup("Parts", a, b));
        assertEquals("Nothing picked", patch.stateWord());
        b.set(true);
        assertEquals("On", patch.stateWord());
        patch.enabled.set(false);
        assertEquals("Off", patch.stateWord());
    }

    @Test
    public void aPatchWithOtherSettingsJustSaysOn() {
        TestPreferences.install();
        IntSetting size = new IntSetting("t_size", "Size", null, false, 0, 10, "", () -> 5);
        PatchSettings patch = new PatchSettings("t2", "Test", "A test.", () -> true, new SettingsGroup("Parts", flag("t_c"), size));
        assertEquals("On", patch.stateWord());
    }

    @Test
    public void headerTextIsNotAnAd() {
        assertNotEquals("megaphone", LineIcons.forSetting(new StringSetting("t_h", "Header text", null, "x", 10)));
        assertEquals("megaphone", LineIcons.forSetting(new BooleanSetting("t_x", "Hide ad cards", null, false, false)));
        assertEquals("palette", LineIcons.forSetting(new BooleanSetting("look_style", "Style", null, false, false)));
    }
}
