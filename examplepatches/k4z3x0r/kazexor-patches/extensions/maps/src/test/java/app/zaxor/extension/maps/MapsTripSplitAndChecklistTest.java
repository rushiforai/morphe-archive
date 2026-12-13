/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 32, manifest = Config.NONE)
public class MapsTripSplitAndChecklistTest {
    private Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        MapsTripSplitAndChecklist.resetChecklist(ctx);
    }

    @Test
    public void computeSplitCalculatesFuelTollsAndPerPersonAccurately() {
        // 100 km * 7.5 L/100km * 22,000 VND = 165,000 VND + 35,000 toll + 20,000 parking = 220,000 / 4 = 55,000
        MapsTripSplitAndChecklist.SplitBreakdown b = MapsTripSplitAndChecklist.computeSplit(
                100.0, 75, 22000, 35000.0, 20000.0, 4, "VND");
        assertEquals(165000.0, b.energyCost, 0.01);
        assertEquals(220000.0, b.totalCost, 0.01);
        assertEquals(4, b.riders);
        assertEquals(55000.0, b.perPersonCost, 0.01);
        String receiptVi = MapsTripSplitAndChecklist.formatReceipt(true, b, false);
        assertTrue(receiptVi.contains("220,000 đ"));
        assertTrue(receiptVi.contains("55,000 đ / người"));
    }

    @Test
    public void computeSplitClampsInvalidInputsSafely() {
        MapsTripSplitAndChecklist.SplitBreakdown b = MapsTripSplitAndChecklist.computeSplit(
                Double.NaN, -5, -100, -50.0, Double.POSITIVE_INFINITY, 0, "usd");
        assertEquals(0.0, b.distanceKm, 0.001);
        assertEquals(0.0, b.totalCost, 0.001);
        assertEquals(1, b.riders);
        assertEquals("USD", b.currency);
    }

    @Test
    public void checklistBitmaskPersistsAndResetsCleanly() {
        assertEquals(0, MapsTripSplitAndChecklist.countChecked(ctx));
        MapsTripSplitAndChecklist.setChecklistItem(ctx, 0, true);
        MapsTripSplitAndChecklist.setChecklistItem(ctx, 3, true);
        MapsTripSplitAndChecklist.setChecklistItem(ctx, 5, true);
        assertEquals(3, MapsTripSplitAndChecklist.countChecked(ctx));

        MapsTripSplitAndChecklist.setChecklistItem(ctx, 3, false);
        assertEquals(2, MapsTripSplitAndChecklist.countChecked(ctx));

        MapsTripSplitAndChecklist.resetChecklist(ctx);
        assertEquals(0, MapsTripSplitAndChecklist.countChecked(ctx));
    }
}
