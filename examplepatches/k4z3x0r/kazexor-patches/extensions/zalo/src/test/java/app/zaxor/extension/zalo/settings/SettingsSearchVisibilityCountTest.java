/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class SettingsSearchVisibilityCountTest {

    @Test
    public void excludesNaturallyGoneSubSwitchesButKeepsSearchHiddenActiveSwitches() {
        Context ctx = RuntimeEnvironment.getApplication();
        LinearLayout root = new LinearLayout(ctx);

        // Visible active switch -> counted
        Switch visibleOn = new Switch(ctx);
        visibleOn.setChecked(true);
        root.addView(visibleOn);

        // Naturally hidden View.GONE child container of an OFF parent -> NOT counted
        LinearLayout goneSub = new LinearLayout(ctx);
        goneSub.setVisibility(View.GONE);
        Switch hiddenSubOn = new Switch(ctx);
        hiddenSubOn.setChecked(true);
        goneSub.addView(hiddenSubOn);
        root.addView(goneSub);
        assertFalse(SettingsSearch.isNaturallyVisible(goneSub));

        // Row temporarily hidden ONLY by SettingsSearch query/filter -> STILL counted in Hero
        LinearLayout searchFilteredRow = new LinearLayout(ctx);
        Switch filteredOn = new Switch(ctx);
        filteredOn.setChecked(true);
        searchFilteredRow.addView(filteredOn);
        searchFilteredRow.setTag(0x7E4E5A11, Boolean.TRUE);
        searchFilteredRow.setVisibility(View.GONE);
        root.addView(searchFilteredRow);
        assertTrue(SettingsSearch.isNaturallyVisible(searchFilteredRow));

        assertEquals(2, ZaxorSettingsPage.countActiveSwitches(root));
    }
}
