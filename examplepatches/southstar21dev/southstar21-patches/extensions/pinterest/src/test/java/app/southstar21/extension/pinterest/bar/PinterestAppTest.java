package app.southstar21.extension.pinterest.bar;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.MenuPreferences;
import app.southstar21.extension.shared.bar.Setting;

public class PinterestAppTest {
    @Before
    public void preferences() {
        MenuPreferences.install();
    }

    @Test
    public void everySettingIsInTheBuildAndWorks() {
        for (Setting setting : BarSettings.behavior()) {
            assertTrue(setting.key, PinterestApp.MENU.has(setting));
            assertNull(setting.key, PinterestApp.MENU.withoutEffect(null, setting));
        }
    }

    @Test
    public void theDockedBarHasNothingToShrink() {
        BarSettings.pickStyle(true, true);
        BarSettings.EXPRESSIVE_BAR.set(3);
        assertNotNull(PinterestApp.MENU.withoutEffect(null, BarSettings.SHRINK_ON_SCROLL));
        assertNull(PinterestApp.MENU.withoutEffect(null, BarSettings.HAPTICS));
        // Hide does take it away.
        BarSettings.SCROLL_ACTION.set(1);
        assertNull(PinterestApp.MENU.withoutEffect(null, BarSettings.SHRINK_ON_SCROLL));
    }

    @Test
    public void withoutTheFloatingBarScrollingIsPinterests() {
        assertTrue(BarSettings.SHRINK_ON_SCROLL.get());
        assertFalse(PinterestNavBar.scrollIsOurs());
    }
}
