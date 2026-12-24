/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.settings.preference;

import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.ALWAYS_REPEAT;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.COPY_VIDEO_URL;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.MUTE_VOLUME;
import static app.morphe.extension.youtube.patches.overlaybutton.OverlayButton.SPEED_DIALOG;
import static org.junit.Assert.assertEquals;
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
import java.util.List;

import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.overlaybutton.OverlayButton;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class OverlayButtonOrderPreferenceTest {
    private static final List<OverlayButton> BUILD = List.of(SPEED_DIALOG, COPY_VIDEO_URL, MUTE_VOLUME, ALWAYS_REPEAT);

    @Before
    public void setUp() throws Exception {
        var context = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = context.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = context.getApplicationInfo();
        Shadows.shadowOf(context.getPackageManager()).installPackage(packageInfo);

        Field contextField = Utils.class.getDeclaredField("context");
        contextField.setAccessible(true);
        contextField.set(null, context);
        Settings.OVERLAY_BUTTONS_ORDER.save("");
    }

    private static boolean hasStoredOrder() {
        return Setting.preferences.preferences.contains(Settings.OVERLAY_BUTTONS_ORDER.key);
    }

    @Test
    public void startsFromTheDefaultOrderAndSavingItLeavesTheKeyAbsent() {
        var pending = new OverlayButtonOrderPreference.PendingOrder(BUILD);
        assertEquals(BUILD, pending.buttons);

        assertFalse(pending.save());
        assertEquals("", Settings.OVERLAY_BUTTONS_ORDER.get());
        assertFalse(hasStoredOrder());
    }

    @Test
    public void oldBottomOrderSurvivesMovingTheLastTopButtonAndReset() {
        Settings.OVERLAY_BUTTONS_ORDER.save("mute_volume,speed_dialog");
        var build = List.of(OverlayButton.RELOAD, SPEED_DIALOG, MUTE_VOLUME);
        var pending = new OverlayButtonOrderPreference.PendingOrder(build);
        assertEquals(1, pending.topCount);
        assertEquals(List.of(OverlayButton.RELOAD, MUTE_VOLUME, SPEED_DIALOG), pending.buttons);
        assertTrue(pending.move(OverlayButton.RELOAD, 2));
        assertTrue(pending.save());
        var reopened = new OverlayButtonOrderPreference.PendingOrder(build);
        assertEquals(0, reopened.topCount);
        assertTrue(reopened.move(SPEED_DIALOG, 0));
        assertEquals(List.of(SPEED_DIALOG, OverlayButton.RELOAD, MUTE_VOLUME), reopened.buttons);
        assertEquals(1, reopened.topCount);
        reopened.reset();
        assertTrue(reopened.save());
        assertFalse(hasStoredOrder());
    }

    @Test
    public void bothHeadersAcceptDropsWhenEitherRowIsEmpty() {
        var pending = new OverlayButtonOrderPreference.PendingOrder(BUILD);
        for (var button : BUILD) assertTrue(pending.move(button, 0));
        assertEquals(BUILD.size(), pending.topCount);
        assertTrue(pending.move(COPY_VIDEO_URL, pending.topCount + 1));
        assertEquals(COPY_VIDEO_URL, pending.buttons.get(pending.topCount));
        assertTrue(pending.move(MUTE_VOLUME, pending.buttons.size() + 1));
        assertEquals(MUTE_VOLUME, pending.buttons.get(pending.buttons.size() - 1));
        assertTrue(pending.move(MUTE_VOLUME, pending.topCount + 1));
        assertEquals(MUTE_VOLUME, pending.buttons.get(pending.topCount));
        assertEquals(BUILD.size() - 2, pending.topCount);
    }
    @Test
    public void savesAnEditedOrderAndReopensWithIt() {
        var pending = new OverlayButtonOrderPreference.PendingOrder(BUILD);
        pending.buttons.remove(MUTE_VOLUME);
        pending.buttons.add(0, MUTE_VOLUME);
        pending.buttons.remove(COPY_VIDEO_URL);
        pending.buttons.add(COPY_VIDEO_URL);

        assertTrue(pending.save());
        assertEquals("mute_volume,speed_dialog,always_repeat,copy_video_url", Settings.OVERLAY_BUTTONS_ORDER.get());
        assertEquals(pending.buttons, new OverlayButtonOrderPreference.PendingOrder(BUILD).buttons);
    }

    @Test
    public void resetRestoresTheDefaultOrderAndRemovesTheSetting() {
        Settings.OVERLAY_BUTTONS_ORDER.save("always_repeat,mute_volume");
        var pending = new OverlayButtonOrderPreference.PendingOrder(BUILD);
        assertEquals(List.of(ALWAYS_REPEAT, MUTE_VOLUME, SPEED_DIALOG, COPY_VIDEO_URL), pending.buttons);

        pending.reset();
        assertEquals(BUILD, pending.buttons);
        assertTrue(pending.save());
        assertEquals("", Settings.OVERLAY_BUTTONS_ORDER.get());
        assertFalse(hasStoredOrder());
    }

    @Test
    public void buttonsOfAnotherBuildAreDroppedWhenTheOrderIsSaved() {
        Settings.OVERLAY_BUTTONS_ORDER.save("ghost_play,future_button,mute_volume");
        var pending = new OverlayButtonOrderPreference.PendingOrder(BUILD);
        assertEquals(List.of(MUTE_VOLUME, SPEED_DIALOG, COPY_VIDEO_URL, ALWAYS_REPEAT), pending.buttons);

        assertTrue(pending.save());
        assertEquals("mute_volume,speed_dialog,copy_video_url,always_repeat", Settings.OVERLAY_BUTTONS_ORDER.get());
    }
}
