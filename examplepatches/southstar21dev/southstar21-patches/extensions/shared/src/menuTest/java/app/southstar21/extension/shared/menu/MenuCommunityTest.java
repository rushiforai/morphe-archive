package app.southstar21.extension.shared.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.southstar21.extension.shared.bar.BarMenu;
import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.MenuPreferences;
import app.southstar21.extension.shared.community.CommunityApp;

public class MenuCommunityTest {
    private final MenuApp app = new MenuApp(MenuPreferences.appWithout(BarSettings.HAPTICS.key), "1.0");

    @Before
    public void preferences() {
        MenuPreferences.install();
    }

    private Map<String, String> settings() {
        List<CommunityApp.Subject> subjects = new MenuCommunity(app, "reddit").subjects();
        assertEquals(1, subjects.size());
        assertEquals("Navigation bar", subjects.get(0).title);
        Map<String, String> rows = new HashMap<>();
        for (String[] row : subjects.get(0).settings()) assertNull(row[0], rows.put(row[0], row[1]));
        return rows;
    }

    @Test
    public void aReportSaysTheStyleAndWhatThisBuildHas() {
        Map<String, String> rows = settings();
        assertEquals(BarMenu.STYLES[BarMenu.style()], rows.get("Style"));
        assertTrue(rows.containsKey(BarSettings.SHRINK_ON_SCROLL.title));
        assertFalse(rows.containsKey(BarSettings.HAPTICS.title));
    }

    @Test
    public void aGarageCountsOnlyWhileItsStyleIsOn() {
        BarMenu.pick(BarMenu.GLASS);
        int glass = settings().size();
        BarMenu.pick(BarMenu.EXPRESSIVE);
        Map<String, String> expressive = settings();
        assertEquals("Material 3 Expressive", expressive.get("Style"));
        assertTrue(glass > 5);
        assertTrue(expressive.size() > 5);
    }

    @Test
    public void whatOtherPatchesItLooksFor() {
        MenuCommunity community = new MenuCommunity(app, "x").looksFor("Piko", c -> null);
        assertEquals(0, community.otherSets(null).size());
        assertEquals("Like Piko. Nothing about other patches is sent.", community.noOtherSets());
        assertEquals(1, new MenuCommunity(app, "x").looksFor("Piko", c -> Collections.emptyList()).otherSets(null).size());
        assertEquals(0, new MenuCommunity(app, "pinterest").otherSets(null).size());
    }
}
