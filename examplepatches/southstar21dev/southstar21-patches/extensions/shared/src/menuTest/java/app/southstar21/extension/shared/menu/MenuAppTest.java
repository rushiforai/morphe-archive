package app.southstar21.extension.shared.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;

import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.BooleanSetting;
import app.southstar21.extension.shared.bar.MenuPreferences;
import app.southstar21.extension.shared.bar.Setting;

public class MenuAppTest {
    private final BooleanSetting mine = new BooleanSetting("mine", "Mine", "Does something.", false, false)
            .caution("Careful.", () -> true);

    @Before
    public void preferences() {
        MenuPreferences.install();
    }

    @Test
    public void anAppHasEverythingUntilItSaysOtherwise() {
        MenuApp app = new MenuApp(MenuPreferences.appWithout("nothing"), "1.0");
        assertTrue(app.shows(BarSettings.HAPTICS));
        assertNull(app.warning(null, BarSettings.HAPTICS));
        assertEquals("v1.0", app.version);
    }

    @Test
    public void whatTheBarOrTheBuildDoesNotHaveIsLeftOut() {
        MenuApp app = new MenuApp(MenuPreferences.appWithout(BarSettings.HAPTICS.key), "1.0") {
            @Override
            public boolean has(Setting setting) {
                return setting != mine;
            }
        };
        assertFalse(app.shows(BarSettings.HAPTICS));
        assertFalse(app.shows(mine));
        assertTrue(app.shows(BarSettings.ON));
    }

    @Test
    public void havingNoEffectIsSaidBeforeTheSettingsOwnCaution() {
        boolean[] theirs = {true};
        MenuApp app = new MenuApp(MenuPreferences.appWithout("nothing"), "1.0") {
            @Override
            public String withoutEffect(Context context, Setting setting) {
                return theirs[0] && setting == mine ? "Theirs does it already." : null;
            }
        };
        assertEquals("Theirs does it already.", app.warning(null, mine));
        theirs[0] = false;
        assertEquals("Careful.", app.warning(null, mine));
    }
}
