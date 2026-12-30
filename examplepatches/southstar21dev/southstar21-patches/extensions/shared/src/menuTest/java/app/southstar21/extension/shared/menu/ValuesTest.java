package app.southstar21.extension.shared.menu;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.southstar21.extension.shared.bar.BarSettings;
import app.southstar21.extension.shared.bar.BooleanSetting;
import app.southstar21.extension.shared.bar.ChoiceSetting;
import app.southstar21.extension.shared.bar.IntSetting;
import app.southstar21.extension.shared.bar.MenuPreferences;
import app.southstar21.extension.shared.bar.Setting;

public class ValuesTest {
    @Before
    public void preferences() {
        MenuPreferences.install();
    }

    /** Another value than the one it has, of its own type. */
    private static Object other(Setting s) {
        if (s instanceof BooleanSetting) return !((BooleanSetting) s).get();
        if (s instanceof IntSetting) {
            IntSetting n = (IntSetting) s;
            return n.get() == n.max ? n.min : n.max;
        }
        return ((ChoiceSetting) s).get() == 0 ? 1 : 0;
    }

    @Test
    public void everySettingOfTheBarCanBeReadChangedAndPutBack() {
        for (Setting s : BarSettings.all()) {
            Object before = Values.get(s), next = other(s);
            assertEquals(s.key, Values.text(s), Values.defaultText(s));
            Values.set(s, next);
            assertEquals(s.key, next, Values.get(s));
            assertTrue(s.key, s.isChanged());
            Values.set(s, before);
            assertFalse(s.key, s.isChanged());
        }
    }

    @Test
    public void aResetCanBeUndone() {
        List<Setting> all = BarSettings.all();
        BooleanSetting on = BarSettings.ON;
        on.set(!on.getDefault());
        Map<Setting, Object> changed = Values.changed(all.contains(on) ? all : Arrays.asList((Setting) on));
        assertEquals(1, changed.size());
        on.reset();
        assertEquals(on.getDefault(), on.get());
        for (Map.Entry<Setting, Object> one : changed.entrySet()) Values.set(one.getKey(), one.getValue());
        assertEquals(!on.getDefault(), on.get());
    }

    @Test
    public void aSettingInTheListTwiceCountsOnce() {
        assertEquals(1, Values.once(Arrays.asList((Setting) BarSettings.ON, BarSettings.ON)).size());
    }

    @Test
    public void everySettingHasAnIconAndTheMenuNamesThemApart() {
        Set<String> keys = new HashSet<>();
        for (Setting s : Values.once(BarSettings.all())) {
            assertTrue(s.key, MenuIcons.knows(MenuIcons.of(s)));
            assertTrue(s.key, keys.add(s.key));
        }
    }
}
