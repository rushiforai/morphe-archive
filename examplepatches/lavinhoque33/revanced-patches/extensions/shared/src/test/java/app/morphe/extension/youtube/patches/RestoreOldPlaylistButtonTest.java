/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class RestoreOldPlaylistButtonTest {
    @Before
    public void setUp() throws ReflectiveOperationException {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.45.90";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);

        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, app);
    }

    @Test
    public void settingIsOffAndNeedsARestartByDefault() {
        assertFalse(Settings.RESTORE_OLD_PLAYLIST_BUTTON.defaultValue);
        assertTrue(Settings.RESTORE_OLD_PLAYLIST_BUTTON.rebootApp);
    }

    @Test
    public void offKeepsWhatTheAppDecides() {
        assertTrue(PlaylistPatch.useRoundButton(true, false));
        assertFalse(PlaylistPatch.useRoundButton(false, false));
    }

    @Test
    public void onForcesTheOldButtonAndNeverTheRoundOneForAccountsThatDoNotHaveIt() {
        assertFalse(PlaylistPatch.useRoundButton(true, true));
        assertFalse(PlaylistPatch.useRoundButton(false, true));
    }
}
