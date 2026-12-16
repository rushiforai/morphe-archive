/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-15.
 */
package app.morphe.extension.youtube.videoplayer;

import static org.junit.Assert.assertEquals;

import android.content.ContextWrapper;
import android.content.pm.PackageInfo;
import android.content.res.Resources;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.videoplayer.TopActionIconStyleTest")
public class TopActionIconStyleTest {
    private static final String DELAY = "morphe_video_delay_button";
    private static final String QUEUE = "morphe_add_to_queue_button";
    private static final String THIN_QUEUE = "yt_outline_list_add_black_24";
    private static final String BOLD_QUEUE = "yt_outline_experimental_playlist_add_vd_theme_24";
    private static final int THIN_DELAY_ID = 0x7f080001;
    private static final int BOLD_DELAY_ID = 0x7f080002;

    @Test
    public void automaticUsesTheLegacyTopRowOnlyWhileThatLayoutIsActive() {
        installResources("21.29.50");
        Settings.PLAYER_ICON_STYLE.save(PlayerIcons.Style.AUTO);

        assertTopActions(BOLD_DELAY_ID, BOLD_QUEUE);

        Settings.RESTORE_OLD_PLAYER_BUTTONS.save(true);
        assertTopActions(THIN_DELAY_ID, THIN_QUEUE);
        Settings.RESTORE_OLD_PLAYER_BUTTONS.resetToDefault();

        Settings.SPOOF_APP_VERSION_TARGET.save("20.05.46");
        Settings.SPOOF_APP_VERSION.save(true);
        assertTopActions(THIN_DELAY_ID, THIN_QUEUE);
        Settings.SPOOF_APP_VERSION.resetToDefault();
        Settings.SPOOF_APP_VERSION_TARGET.resetToDefault();
    }

    @Test
    @Config(instrumentedPackages = "topactionstyle.fixture.explicit")
    public void explicitBoldStillOverridesTheLegacyTopRow() {
        installResources("21.29.50");
        Settings.RESTORE_OLD_PLAYER_BUTTONS.save(true);
        Settings.PLAYER_ICON_STYLE.save(PlayerIcons.Style.BOLD);

        assertTopActions(BOLD_DELAY_ID, BOLD_QUEUE);

        Settings.PLAYER_ICON_STYLE.resetToDefault();
        Settings.RESTORE_OLD_PLAYER_BUTTONS.resetToDefault();
    }

    private static void assertTopActions(int delayId, String queueName) {
        assertEquals(delayId, PlayerIcons.topActionId(DELAY));
        assertEquals(queueName, PlayerIcons.topActionName(QUEUE, THIN_QUEUE, BOLD_QUEUE));
    }

    private static void installResources(String appVersion) {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = appVersion;
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);

        var base = app.getResources();
        var resources = new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
            @Override
            public int getIdentifier(String name, String type, String packageName) {
                if ("drawable".equals(type)) {
                    if (DELAY.equals(name)) return THIN_DELAY_ID;
                    if ((DELAY + "_bold").equals(name)) return BOLD_DELAY_ID;
                }
                return super.getIdentifier(name, type, packageName);
            }
        };
        Utils.setContext(new ContextWrapper(app) {
            @Override
            public Resources getResources() {
                return resources;
            }
        });
    }
}
