package app.southstar21.extension.shared.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BarSettingsTest {
    private final TestPreferences.TestApp app = new TestPreferences.TestApp('R', "Reddit");
    private TestPreferences prefs;

    @Before
    public void setUp() {
        prefs = TestPreferences.install(app);
    }

    @After
    public void tearDown() {
        TestPreferences.uninstall();
    }

    @Test
    public void theFirstStartHasLiquidGlass() {
        assertTrue(BarSettings.ON.get());
        assertEquals(BarMenu.GLASS, BarMenu.style());
        assertFalse(BarStyle.get().solid);
        assertEquals(ExpressiveLayout.NONE, BarStyle.get().expressive);
    }

    @Test
    public void everyStyleCanBePickedFromEveryOther() {
        for (int from = 0; from < 3; from++) {
            for (int to = 0; to < 3; to++) {
                BarMenu.pick(from);
                BarMenu.pick(to);
                assertEquals(to, BarMenu.style());
                BarStyle now = BarStyle.get();
                assertEquals(to != BarMenu.GLASS, now.solid);
                assertEquals(to == BarMenu.EXPRESSIVE, now.expressive != ExpressiveLayout.NONE);
            }
        }
    }

    @Test
    public void aChangeIsHeardAndReadAtOnce() {
        BarStyle before = BarStyle.get();
        int[] heard = {0};
        Runnable watcher = () -> heard[0]++;
        BarStyle.watch(watcher);
        BarStyle.HEIGHT.set(80);
        assertEquals(1, heard[0]);
        assertEquals(80, BarStyle.get().heightDp);
        assertTrue(BarStyle.get().version != before.version);
        BarStyle.unwatch(watcher);
        BarStyle.HEIGHT.set(50);
        assertEquals(1, heard[0]);
    }

    @Test
    public void valuesOutOfRangeAreKeptInIt() {
        prefs.putRaw(BarStyle.HEIGHT.key, 9000);
        prefs.putRaw(BarSettings.EXPRESSIVE_BAR.key, 77);
        BarMenu.pick(BarMenu.EXPRESSIVE);
        assertEquals(1, BarStyle.get().expressive);
        BarMenu.pick(BarMenu.GLASS);
        assertEquals(84, BarStyle.get().heightDp);
    }

    @Test
    public void yieldingGlassIsSolidOnTheLiveBarOnly() {
        app.yields = true;
        BarKit.refresh();
        assertTrue(BarStyle.get().solid);
        assertFalse(GarageKind.GLASS.style(GarageKind.GLASS.stored()).solid);
        assertEquals(BarMenu.GLASS, BarMenu.style());
        assertNotNull(GarageKind.GLASS.note());
        app.yields = false;
        BarKit.refresh();
        assertFalse(BarStyle.get().solid);
    }

    @Test
    public void everySettingIsListedOnceWithAKeyOfItsOwn() {
        List<Setting> all = BarSettings.all();
        Set<String> keys = new HashSet<>();
        for (Setting setting : all) assertTrue(setting.key, keys.add(setting.key));
        for (Setting setting : BarSettings.solidLook()) assertTrue(setting.key, keys.contains(setting.key));
        for (GarageKind kind : new GarageKind[]{GarageKind.SOLID, GarageKind.GLASS, GarageKind.EXPRESSIVE}) {
            for (GarageItem.Category c : kind.categories()) {
                for (GarageItem item : c.items) {
                    assertTrue(item.setting.key, kind.settings().contains(item.setting));
                }
                assertNotNull(c.icon, c.icon);
            }
        }
    }

    /** Every setting of a look can be reached in its garage. */
    @Test
    public void theGaragesLeaveNothingOut() {
        for (GarageKind kind : new GarageKind[]{GarageKind.SOLID, GarageKind.GLASS, GarageKind.EXPRESSIVE}) {
            Set<Setting> shown = new HashSet<>();
            for (GarageItem.Category c : kind.categories()) {
                for (GarageItem item : c.items) shown.add(item.setting);
            }
            for (Setting setting : kind.settings()) assertTrue(setting.key, shown.contains(setting));
        }
    }

    @Test
    public void aLookStoredAndReadAgainIsTheSame() {
        for (GarageKind kind : new GarageKind[]{GarageKind.SOLID, GarageKind.GLASS, GarageKind.EXPRESSIVE}) {
            for (String name : kind.looks().keySet()) {
                Map<String, Integer> look = kind.look(name);
                kind.store(look);
                assertEquals(0, kind.changes(look, kind.stored()));
                assertEquals(name, kind.lookMatching(kind.stored()));
                assertEquals(name, kind.nameOf(kind.stored()));
            }
        }
    }

    @Test
    public void anUntouchedBarIsTheFirstLook() {
        GarageKind glass = GarageKind.GLASS;
        assertTrue(BarSettings.SOUTHSTAR21_STYLE.get());
        assertEquals("southstar21", glass.looks().keySet().iterator().next());
        assertEquals("southstar21", glass.nameOf(glass.stored()));
        // The other looks keep the press, iOS is the one with its own.
        for (String name : glass.looks().keySet()) {
            assertEquals(name, name.equals("iOS") ? 0 : 1, (int) glass.look(name).get(BarSettings.SOUTHSTAR21_STYLE.key));
        }
    }

    @Test
    public void whatAppliesNowIsWhatTheMenuSays() {
        assertTrue(BarStyle.SHRUNK_SIZE.appliesWhen == null || BarSettings.behavior().contains(BarStyle.SHRUNK_SIZE));
        BarSettings.behavior();
        assertTrue(BarStyle.SHRUNK_SIZE.appliesWhen.getAsBoolean());
        BarSettings.SCROLL_ACTION.set(BarSettings.SCROLL_HIDE);
        assertFalse(BarStyle.SHRUNK_SIZE.appliesWhen.getAsBoolean());
    }

    @Test
    public void everyStyleButTheDockedBarHasTheFrostedEdge() {
        for (int style : new int[]{BarMenu.SOLID, BarMenu.GLASS, BarMenu.EXPRESSIVE}) {
            BarMenu.pick(style);
            assertTrue(BarStyle.get().frostedEdge);
            assertFalse(BarStyle.get().edgeOnly);
        }
        BarSettings.EXPRESSIVE_BAR.set(ExpressiveLayout.DOCKED - 1);
        assertFalse(BarStyle.get().frostedEdge);
        assertFalse(BarSettings.FROSTED_EDGE.appliesWhen.getAsBoolean());
        BarMenu.pick(BarMenu.GLASS);
        BarSettings.EDGE_ONLY.set(true);
        assertTrue(BarStyle.get().edgeOnly);
        BarSettings.FROSTED_EDGE.set(false);
        assertFalse(BarStyle.get().frostedEdge);
        BarSettings.FROSTED_EDGE.set(true);
        // Another patch's glass has the bottom of the screen then.
        app.yields = true;
        BarKit.refresh();
        assertFalse(BarStyle.get().frostedEdge);
    }

    @Test
    public void readyMadeLooksLeaveTheScreenEdgeAlone() {
        BarSettings.FROSTED_EDGE.set(false);
        assertEquals("As it comes", GarageKind.SOLID.nameOf(GarageKind.SOLID.stored()));
        for (GarageKind kind : new GarageKind[]{GarageKind.GLASS, GarageKind.EXPRESSIVE}) {
            for (String name : kind.looks().keySet()) {
                kind.store(kind.look(name));
                assertFalse(name, BarSettings.FROSTED_EDGE.get());
                assertEquals(name, kind.nameOf(kind.stored()));
            }
        }
    }

    @Test
    public void badgesStayShort() {
        assertEquals("", BarTab.badgeText(BarTab.DOT));
        assertEquals("", BarTab.badgeText(0));
        assertEquals("7", BarTab.badgeText(7));
        assertEquals("99", BarTab.badgeText(99));
        assertEquals("99+", BarTab.badgeText(100));
    }
}
