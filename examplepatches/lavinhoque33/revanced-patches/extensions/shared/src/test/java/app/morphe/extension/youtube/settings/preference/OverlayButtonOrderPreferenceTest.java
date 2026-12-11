/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-10.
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
