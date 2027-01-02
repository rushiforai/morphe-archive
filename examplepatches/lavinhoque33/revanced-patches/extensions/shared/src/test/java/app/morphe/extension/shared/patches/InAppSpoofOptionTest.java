/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.settings.BaseSettings;
import app.morphe.extension.youtube.testing.YouTubeTestApp;

/** One test, in its own sandbox, because it starts before any class has received the app context. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34,
        instrumentedPackages = "app.morphe.extension.shared.patches.InAppSpoofOptionTest")
@SuppressWarnings("deprecation")
public class InAppSpoofOptionTest {

    @Test
    public void optionsStayStockUntilSettingsCanBeReadAndSwitchedOn() throws Exception {
        PackageManager packageManager = RuntimeEnvironment.getApplication().getPackageManager();
        String app = RuntimeEnvironment.getApplication().getPackageName();

        // Before the context hook.
        assertFalse(SpoofWifiOption.isEnabled());
        shadowOf(packageManager).setInstallSourceInfo(app, "sideloader", "file.manager");
        assertEquals("file.manager", InstallerPackageNameOption.getInstallingPackageName(
                packageManager.getInstallSourceInfo(app)));

        YouTubeTestApp.install();
        shadowOf(packageManager).setInstallSourceInfo(app, "sideloader", "file.manager");
        packageManager.setInstallerPackageName(app, "file.manager");
        var source = packageManager.getInstallSourceInfo(app);

        // Both switches are off by default.
        assertEquals("file.manager", InstallerPackageNameOption.getInstallerPackageName(packageManager, app));
        assertEquals("file.manager", InstallerPackageNameOption.getInstallingPackageName(source));
        assertEquals("sideloader", InstallerPackageNameOption.getInitiatingPackageName(source));
        assertEquals(source.getPackageSource(), InstallerPackageNameOption.getPackageSource(source));

        BaseSettings.SPOOF_INSTALLER.save(true);
        assertEquals("com.android.vending",
                InstallerPackageNameOption.getInstallerPackageName(packageManager, app));
        assertEquals("com.android.vending", InstallerPackageNameOption.getInstallingPackageName(source));
        assertEquals("com.android.vending", InstallerPackageNameOption.getInitiatingPackageName(source));
        assertEquals(PackageInstaller.PACKAGE_SOURCE_STORE, InstallerPackageNameOption.getPackageSource(source));

        // The Wi-Fi switch is read once with a context; a later change waits for the restart,
        // so callbacks are unregistered the way they were registered.
        BaseSettings.SPOOF_WIFI.save(true);
        assertTrue(SpoofWifiOption.isEnabled());
        BaseSettings.SPOOF_WIFI.save(false);
        assertTrue(SpoofWifiOption.isEnabled());
    }
}
