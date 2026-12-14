/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.videoplayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.player.OpenVideosFullscreenHookPatch;
import app.morphe.extension.youtube.patches.shorts.ShortsPatch;
import app.morphe.extension.youtube.patches.shorts.ShortsPatch.ShortsPlayerType;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        instrumentedPackages = "app.morphe.extension.youtube.videoplayer.VideoEffectFlyoutButtonTest")
public class VideoEffectFlyoutButtonTest {
    private static final String SHORT_ID = "0YKt2GzgHSo";

    @Before
    public void bindApp() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.39.525";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
    }

    @Test
    public void reloadingTheReelTargetsTheSameShortRatherThanWatchMetadata() {
        var uri = VideoEffectFlyoutButton.reloadUri(SHORT_ID, "unrelated-playlist", 7, true);

        assertEquals("https://www.youtube.com/shorts/" + SHORT_ID, uri.toString());
        assertNull(uri.getQuery());
    }

    @Test
    public void shortOpenedInTheRegularPlayerKeepsItsWatchRouteAndPlaybackPosition() {
        var uri = VideoEffectFlyoutButton.reloadUri(SHORT_ID, "PL_at_watch", 17, false);

        assertEquals("/watch", uri.getPath());
        assertEquals(SHORT_ID, uri.getQueryParameter("v"));
        assertEquals("PL_at_watch", uri.getQueryParameter("list"));
        assertEquals("17", uri.getQueryParameter("t"));
    }

    @Test
    public void onlyTheReopenedReelBypassesTheRegularPlayerPreference() {
        Settings.SHORTS_PLAYER_TYPE.save(ShortsPlayerType.REGULAR_PLAYER);
        ShortsPatch.keepEffectsReloadInShorts(SHORT_ID);

        try {
            assertTrue(ShortsPatch.openShortInRegularPlayer("unrelatedID"));
            assertFalse(ShortsPatch.openShortInRegularPlayer(SHORT_ID));
            assertTrue(ShortsPatch.openShortInRegularPlayer(SHORT_ID));
        } finally {
            Settings.SHORTS_PLAYER_TYPE.resetToDefault();
            OpenVideosFullscreenHookPatch.setOpenNextVideoFullscreen(null);
        }
    }
}
