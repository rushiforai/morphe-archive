/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11
 */

package app.morphe.extension.youtube.testing;

import android.app.Application;
import android.content.pm.PackageInfo;

import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;

import app.morphe.extension.shared.utils.Utils;

/** Gives a Robolectric test the app context and version that the YouTube settings read when they load. */
public final class YouTubeTestApp {

    private YouTubeTestApp() {
    }

    public static void install() {
        Application app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.45.90";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
    }
}
