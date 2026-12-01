/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-11-30.
 */
package app.morphe.extension.music.patches.navigation;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class NavigationIconTypeTest {
    private enum Icon {
        TAB_HOME, TAB_SAMPLES, SEARCH, TAB_MUSIC_PREMIUM, SETTINGS
    }

    private enum IconWithoutSettings {
        TAB_MUSIC_PREMIUM, SEARCH
    }

    @Before
    public void setUp() {
        var context = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = context.getPackageName();
        packageInfo.versionName = "9.15.51";
        packageInfo.applicationInfo = context.getApplicationInfo();
        Shadows.shadowOf(context.getPackageManager()).installPackage(packageInfo);
        Utils.setContext(context);
        Settings.REPLACE_NAVIGATION_SAMPLES_BUTTON.resetToDefault();
        Settings.REPLACE_NAVIGATION_UPGRADE_BUTTON.resetToDefault();
    }

    @Test
    public void iconTypesStayStockWhileNothingIsReplaced() {
        for (Icon icon : Icon.values()) {
            assertSame(icon.name(), icon, NavigationPatch.replaceNavigationIconType(icon));
        }
    }

    @Test
    public void replacedSamplesDrawsAsSearchAndNothingElseChanges() {
        Settings.REPLACE_NAVIGATION_SAMPLES_BUTTON.save(true);

        assertSame(Icon.SEARCH, NavigationPatch.replaceNavigationIconType(Icon.TAB_SAMPLES));
        assertSame(Icon.TAB_HOME, NavigationPatch.replaceNavigationIconType(Icon.TAB_HOME));
        assertSame(Icon.SEARCH, NavigationPatch.replaceNavigationIconType(Icon.SEARCH));
        assertSame(Icon.TAB_MUSIC_PREMIUM, NavigationPatch.replaceNavigationIconType(Icon.TAB_MUSIC_PREMIUM));
    }

    @Test
    public void replacedUpgradeDrawsAsSettingsAndNothingElseChanges() {
        Settings.REPLACE_NAVIGATION_UPGRADE_BUTTON.save(true);

        assertSame(Icon.SETTINGS, NavigationPatch.replaceNavigationIconType(Icon.TAB_MUSIC_PREMIUM));
        assertSame(Icon.TAB_SAMPLES, NavigationPatch.replaceNavigationIconType(Icon.TAB_SAMPLES));
    }

    @Test
    public void bothReplacementsApplyTogether() {
        Settings.REPLACE_NAVIGATION_SAMPLES_BUTTON.save(true);
        Settings.REPLACE_NAVIGATION_UPGRADE_BUTTON.save(true);

        assertSame(Icon.SEARCH, NavigationPatch.replaceNavigationIconType(Icon.TAB_SAMPLES));
        assertSame(Icon.SETTINGS, NavigationPatch.replaceNavigationIconType(Icon.TAB_MUSIC_PREMIUM));
    }

    @Test
    public void iconTypeWithoutTheReplacementConstantIsLeftAlone() {
        Settings.REPLACE_NAVIGATION_UPGRADE_BUTTON.save(true);

        assertSame(IconWithoutSettings.TAB_MUSIC_PREMIUM,
                NavigationPatch.replaceNavigationIconType(IconWithoutSettings.TAB_MUSIC_PREMIUM));
    }

    @Test
    public void nullIconTypeStaysNull() {
        Settings.REPLACE_NAVIGATION_SAMPLES_BUTTON.save(true);

        assertNull(NavigationPatch.replaceNavigationIconType(null));
    }
}
