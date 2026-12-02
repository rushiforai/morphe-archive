/*
 * Copyright (C) 2026 lavinhoque33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.youtube.sponsorblock.ui;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.content.pm.PackageInfo;
import android.widget.RelativeLayout;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.sponsorblock.SponsorBlockSettings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class NewSegmentAlignmentTest {

    private static final long DRAGGED_POSITION = 0x3e8000003e000000L;

    @Before
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.versionName = "21.45.90";
        info.applicationInfo = app.getApplicationInfo();
        shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
    }

    @After
    public void tearDown() {
        Settings.SB_NEW_SEGMENT_ALIGNMENT.resetToDefault();
        Settings.SB_NEW_SEGMENT_PANEL_POSITION.resetToDefault();
    }

    /**
     * The layout of the patch is aligned to the right, like the controls were before the side was a setting.
     */
    private static RelativeLayout.LayoutParams layoutAlignedToRight() {
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                RelativeLayout.LayoutParams.WRAP_CONTENT, RelativeLayout.LayoutParams.WRAP_CONTENT);
        params.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        params.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        return params;
    }

    @Test
    public void leftReplacesTheRightRuleAndKeepsTheOthers() {
        RelativeLayout.LayoutParams params = layoutAlignedToRight();

        NewSegmentAlignment.LEFT.applyTo(params);

        assertEquals(RelativeLayout.TRUE, params.getRule(RelativeLayout.ALIGN_PARENT_LEFT));
        assertEquals(0, params.getRule(RelativeLayout.ALIGN_PARENT_RIGHT));
        assertEquals(RelativeLayout.TRUE, params.getRule(RelativeLayout.ALIGN_PARENT_BOTTOM));
    }

    @Test
    public void switchingBackToTheRightDropsTheLeftRule() {
        RelativeLayout.LayoutParams params = layoutAlignedToRight();
        NewSegmentAlignment.LEFT.applyTo(params);

        NewSegmentAlignment.RIGHT.applyTo(params);

        assertEquals(0, params.getRule(RelativeLayout.ALIGN_PARENT_LEFT));
        assertEquals(RelativeLayout.TRUE, params.getRule(RelativeLayout.ALIGN_PARENT_RIGHT));
    }

    @Test
    public void aNewSideMovesThePanelBackToItsDefaultPosition() {
        Settings.SB_NEW_SEGMENT_PANEL_POSITION.save(DRAGGED_POSITION);

        SponsorBlockSettings.saveNewSegmentAlignment(NewSegmentAlignment.LEFT);

        assertEquals(NewSegmentAlignment.LEFT, Settings.SB_NEW_SEGMENT_ALIGNMENT.get());
        assertEquals(0L, (long) Settings.SB_NEW_SEGMENT_PANEL_POSITION.get());
    }

    @Test
    public void theSameSideKeepsTheDraggedPosition() {
        SponsorBlockSettings.saveNewSegmentAlignment(NewSegmentAlignment.LEFT);
        Settings.SB_NEW_SEGMENT_PANEL_POSITION.save(DRAGGED_POSITION);

        SponsorBlockSettings.saveNewSegmentAlignment(NewSegmentAlignment.LEFT);

        assertEquals(DRAGGED_POSITION, (long) Settings.SB_NEW_SEGMENT_PANEL_POSITION.get());
    }
}
