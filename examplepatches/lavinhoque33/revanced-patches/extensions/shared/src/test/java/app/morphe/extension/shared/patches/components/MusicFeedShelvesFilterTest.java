/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-11-30.
 */
package app.morphe.extension.shared.patches.components;

import static org.junit.Assert.*;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import app.morphe.extension.music.patches.components.LayoutComponentsFilter;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.settings.BooleanSetting;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class MusicFeedShelvesFilterTest {
    private static final BooleanSetting[] FEED_SHELF_SETTINGS = {
            Settings.HIDE_HORIZONTAL_SHELVES,
            Settings.HIDE_LIST_SHELVES,
            Settings.HIDE_NEW_FROM_SHELF
    };

    @Before
    public void setUp() throws Exception {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "9.40.51";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, application);

        for (BooleanSetting setting : FEED_SHELF_SETTINGS) {
            setting.save(false);
        }
    }

    private static StringFilterGroup group(BooleanSetting setting) {
        Filter filter = new LayoutComponentsFilter();
        return filter.pathCallbacks.stream()
                .filter(group -> group.setting == setting)
                .findFirst().orElseThrow();
    }

    private static void assertOptInTargetsOnly(BooleanSetting setting, String identifier, String... nearNames) {
        String shelfPath = "root|" + identifier + ".eml-fe|0123456789abcdef|CellType|child.eml-js|";
        assertFalse(group(setting).check(shelfPath).isFiltered());

        setting.save(true);
        StringFilterGroup enabled = group(setting);
        assertTrue(enabled.check(shelfPath).isFiltered());
        assertTrue(enabled.check(identifier + ".eml-fe|0123456789abcdef|").isFiltered());

        for (String nearName : nearNames) {
            assertFalse(nearName, enabled.check("root|" + nearName + "|").isFiltered());
        }
    }

    @Test
    public void shelvesAreVisibleByDefault() {
        for (BooleanSetting setting : FEED_SHELF_SETTINGS) {
            assertFalse(setting.key, setting.get());
        }
    }

    @Test
    public void horizontalShelvesOptInTargetsOnlyHorizontalShelf() {
        assertOptInTargetsOnly(
                Settings.HIDE_HORIZONTAL_SHELVES,
                "music_horizontal_shelf",
                "horizontal_shelf.eml-fe|",
                "music_horizontal_action_card.eml-fe|",
                "music_grid_item_carousel.eml-fe|"
        );
    }

    @Test
    public void listShelvesOptInTargetsOnlyListItemCarousel() {
        assertOptInTargetsOnly(
                Settings.HIDE_LIST_SHELVES,
                "music_list_item_carousel",
                "music_list_item_carousel_ghost_state",
                "music_list_item.eml-fe|",
                "music_responsive_list_item.eml-fe|"
        );
    }

    @Test
    public void newFromShelfOptInTargetsOnlyActionCardShelf() {
        assertOptInTargetsOnly(
                Settings.HIDE_NEW_FROM_SHELF,
                "music_action_card_shelf",
                "music_action_card.eml-fe|",
                "action_card_shelf.eml-fe|",
                "music_container_card_shelf.eml-fe|"
        );
    }

    @Test
    public void everyShelfSettingHasItsOwnPathGroup() {
        Filter filter = new LayoutComponentsFilter();
        for (BooleanSetting setting : FEED_SHELF_SETTINGS) {
            long groups = filter.pathCallbacks.stream().filter(group -> group.setting == setting).count();
            assertEquals(setting.key, 1, groups);
        }
        assertTrue(filter.identifierCallbacks.stream()
                .noneMatch(callback -> callback.setting == Settings.HIDE_HORIZONTAL_SHELVES
                        || callback.setting == Settings.HIDE_LIST_SHELVES
                        || callback.setting == Settings.HIDE_NEW_FROM_SHELF));
    }
}
