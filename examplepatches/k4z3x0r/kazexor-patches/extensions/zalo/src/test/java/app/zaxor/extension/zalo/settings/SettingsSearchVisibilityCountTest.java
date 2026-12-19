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

    @Test
    public void smartFilterChipsWorkWhenAccordionRowsAreCollapsed() {
        Context ctx = RuntimeEnvironment.getApplication();
        android.app.Dialog dialog = new android.app.Dialog(ctx);
        LinearLayout screen = new LinearLayout(ctx);
        screen.setOrientation(LinearLayout.VERTICAL);
        android.widget.ScrollView scroll = new android.widget.ScrollView(ctx);
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        screen.addView(scroll);
        dialog.setContentView(screen);

        // Add one section heading + two switch rows (1 ON, 1 OFF) that start accordion-collapsed (#311)
        LinearLayout heading = new LinearLayout(ctx);
        heading.setTag(app.zaxor.extension.zalo.ui.ZaloUi.GROUP_HEADING_TAG);
        android.widget.TextView hTv = new android.widget.TextView(ctx);
        hTv.setText("Privacy");
        heading.addView(hTv);
        list.addView(heading);

        LinearLayout rowOn = new LinearLayout(ctx);
        android.widget.TextView tOn = new android.widget.TextView(ctx);
        tOn.setText("Anti-Recall");
        Switch swOn = new Switch(ctx);
        swOn.setChecked(true);
        rowOn.addView(tOn);
        rowOn.addView(swOn);
        rowOn.setTag(SettingsSearch.ACCORDION_COLLAPSED_KEY, Boolean.TRUE);
        rowOn.setVisibility(View.GONE);
        list.addView(rowOn);

        LinearLayout rowOff = new LinearLayout(ctx);
        android.widget.TextView tOff = new android.widget.TextView(ctx);
        tOff.setText("Ghost Mode");
        Switch swOff = new Switch(ctx);
        swOff.setChecked(false);
        rowOff.addView(tOff);
        rowOff.addView(swOff);
        rowOff.setTag(SettingsSearch.ACCORDION_COLLAPSED_KEY, Boolean.TRUE);
        rowOff.setVisibility(View.GONE);
        list.addView(rowOff);

        assertTrue(SettingsSearch.isNaturallyVisible(rowOn));
        assertTrue(SettingsSearch.isNaturallyVisible(rowOff));

        Runnable[] refreshHook = new Runnable[1];
        SettingsSearch.attach(dialog, list, ctx, true, true, null, refreshHook);

        // Find the smart filter chips (Tất cả / Đang bật / Đang tắt) inside barWrap (index 0 of screen)
        android.view.ViewGroup barWrap = (android.view.ViewGroup) screen.getChildAt(0);
        android.widget.TextView activeChip = findTextContaining(barWrap, "(1)");
        assertTrue("Active filter chip with live count (1) must be rendered even when accordion collapsed",
            activeChip != null);
        activeChip.performClick();

        // After tapping Active chip, the ON row must be revealed and the OFF row must remain hidden (#311)
        assertEquals(View.VISIBLE, rowOn.getVisibility());
        assertEquals(View.GONE, rowOff.getVisibility());

        // Tapping All chip restores the collapsed accordion baseline cleanly
        android.widget.TextView allChip = findTextContaining(barWrap, "(2)");
        assertTrue("All filter chip with live count (2) must be rendered", allChip != null);
        allChip.performClick();
        assertEquals(View.GONE, rowOn.getVisibility());
        assertEquals(View.GONE, rowOff.getVisibility());
    }

    private static android.widget.TextView findTextContaining(View root, String needle) {
        if (root instanceof android.widget.TextView) {
            CharSequence cs = ((android.widget.TextView) root).getText();
            if (cs != null && cs.toString().contains(needle)) {
                return (android.widget.TextView) root;
            }
        }
        if (root instanceof android.view.ViewGroup) {
            android.view.ViewGroup vg = (android.view.ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                android.widget.TextView found = findTextContaining(vg.getChildAt(i), needle);
                if (found != null) return found;
            }
        }
        return null;
    }
}
