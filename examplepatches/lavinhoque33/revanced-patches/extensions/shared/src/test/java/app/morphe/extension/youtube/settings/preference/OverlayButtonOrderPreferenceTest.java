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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;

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
import app.morphe.extension.youtube.shared.ScrollableOverlayButtonsContainer;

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
        assertTrue(pending.move(OverlayButton.RELOAD, false, MUTE_VOLUME));
        assertTrue(pending.save());
        var reopened = new OverlayButtonOrderPreference.PendingOrder(build);
        assertEquals(0, reopened.topCount);
        assertTrue(reopened.move(SPEED_DIALOG, true, null));
        assertEquals(List.of(SPEED_DIALOG, OverlayButton.RELOAD, MUTE_VOLUME), reopened.buttons);
        assertEquals(1, reopened.topCount);
        reopened.reset();
        assertTrue(reopened.save());
        assertFalse(hasStoredOrder());
    }

    @Test
    public void bothRowsAcceptDropsWhenEmpty() {
        var pending = new OverlayButtonOrderPreference.PendingOrder(BUILD);
        for (var button : BUILD) assertTrue(pending.move(button, true, null));
        assertEquals(BUILD.size(), pending.topCount);
        assertTrue(pending.move(COPY_VIDEO_URL, false, null));
        assertEquals(COPY_VIDEO_URL, pending.buttons.get(pending.topCount));
        assertTrue(pending.move(MUTE_VOLUME, false, null));
        assertEquals(MUTE_VOLUME, pending.buttons.get(pending.buttons.size() - 1));
        assertTrue(pending.move(MUTE_VOLUME, false, COPY_VIDEO_URL));
        assertEquals(MUTE_VOLUME, pending.buttons.get(pending.topCount));
        assertEquals(BUILD.size() - 2, pending.topCount);
    }

    @Test
    public void movingEnabledButtonsPreservesDisabledAssignmentsAndExcludesAbsentButtons() {
        Settings.OVERLAY_BUTTONS_ORDER.save("reload,copy_video_url|mute_volume,speed_dialog,ghost_play");
        Settings.RELOAD_VIDEO.save(true);
        Settings.OVERLAY_BUTTON_COPY_VIDEO_URL.save(false);
        Settings.OVERLAY_BUTTON_MUTE_VOLUME.save(true);
        Settings.OVERLAY_BUTTON_SPEED_DIALOG.save(true);
        var build = List.of(OverlayButton.RELOAD, SPEED_DIALOG, COPY_VIDEO_URL, MUTE_VOLUME);
        var pending = new OverlayButtonOrderPreference.PendingOrder(build);
        assertEquals(List.of(OverlayButton.RELOAD), pending.visible(true));
        assertEquals(List.of(MUTE_VOLUME, SPEED_DIALOG), pending.visible(false));
        assertTrue(pending.move(SPEED_DIALOG, true, OverlayButton.RELOAD));
        assertTrue(pending.save());
        Settings.OVERLAY_BUTTON_COPY_VIDEO_URL.save(true);
        var reopened = new OverlayButtonOrderPreference.PendingOrder(build);
        assertEquals(List.of(SPEED_DIALOG, OverlayButton.RELOAD, COPY_VIDEO_URL), reopened.visible(true));
        assertEquals(List.of(MUTE_VOLUME), reopened.visible(false));
    }

    @Test
    public void previewShowsOnlyEnabledActionsAndStagesTapAndAccessibleReordering() {
        Settings.OVERLAY_BUTTON_SPEED_DIALOG.save(true);
        Settings.OVERLAY_BUTTON_COPY_VIDEO_URL.save(false);
        Settings.OVERLAY_BUTTON_MUTE_VOLUME.save(true);
        Settings.OVERLAY_BUTTON_ALWAYS_REPEAT.save(false);
        var pending = new OverlayButtonOrderPreference.PendingOrder(BUILD);
        var context = RuntimeEnvironment.getApplication();
        var preview = new OverlayButtonOrderPreference.Preview(context, pending, false);
        assertNull(preview.findViewWithTag(COPY_VIDEO_URL));
        View mute = preview.findViewWithTag(MUTE_VOLUME);
        assertTrue(mute.performAccessibilityAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD, null));
        assertEquals(List.of(MUTE_VOLUME, SPEED_DIALOG), pending.visible(false));
        assertTrue(preview.findViewWithTag(SPEED_DIALOG).performClick());
        assertEquals(List.of(SPEED_DIALOG), pending.visible(true));
        assertEquals(List.of(MUTE_VOLUME), pending.visible(false));
        assertFalse(hasStoredOrder());

        var legacy = new OverlayButtonOrderPreference.Preview(context, pending, true);
        assertFalse(legacy.findViewWithTag(MUTE_VOLUME).performClick());
        assertFalse(legacy.findViewWithTag(MUTE_VOLUME).isLongClickable());
    }

    @Test
    public void disabledFeatureHidesItsEnabledChildInPreview() {
        Settings.SB_ENABLED.save(false);
        Settings.SB_VOTING_BUTTON.save(true);
        var pending = new OverlayButtonOrderPreference.PendingOrder(List.of(OverlayButton.SB_VOTE));
        assertTrue(pending.visible(true).isEmpty());
        Settings.SB_ENABLED.save(true);
        assertEquals(List.of(OverlayButton.SB_VOTE), pending.visible(true));
    }

    @Test
    public void topLimitCountsOccupiedSlotsAndRotationRestoresZeroWidthWithoutReinflating() {
        Settings.OVERLAY_BUTTONS_TOP_MAX_PORTRAIT.save(0);
        Settings.OVERLAY_BUTTONS_TOP_MAX_LANDSCAPE.save(2);
        Settings.OVERLAY_BUTTONS_MAX_LANDSCAPE.save(1);
        RuntimeEnvironment.setQualifiers("+port");
        var context = RuntimeEnvironment.getApplication();
        var scroll = new ScrollableOverlayButtonsContainer(context);
        scroll.setTopRow(true);
        var row = new LinearLayout(context);
        scroll.addView(row);
        for (int width : new int[]{44, 56, 48, 48}) row.addView(new View(context), width, 48);
        row.getChildAt(1).setVisibility(View.GONE);
        var first = (LinearLayout.LayoutParams) row.getChildAt(0).getLayoutParams();
        first.rightMargin = 4;
        measure(scroll, 480);
        assertEquals(0, scroll.getMeasuredWidth());
        assertEquals(View.VISIBLE, scroll.getVisibility());

        RuntimeEnvironment.setQualifiers("+land");
        scroll.dispatchConfigurationChanged(context.getResources().getConfiguration());
        measure(scroll, 480);
        assertEquals(96, scroll.getMeasuredWidth());
        assertTrue(scroll.canScrollHorizontally(1));
        measure(scroll, 160);
        assertEquals(48, scroll.getMeasuredWidth());
        scroll.setTopRow(false);
        measure(scroll, 480);
        assertEquals(48, scroll.getMeasuredWidth());
        assertTrue(scroll.canScrollHorizontally(1));
    }

    private static void measure(View view, int width) {
        view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(48, View.MeasureSpec.EXACTLY));
        view.layout(0, 0, view.getMeasuredWidth(), view.getMeasuredHeight());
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
