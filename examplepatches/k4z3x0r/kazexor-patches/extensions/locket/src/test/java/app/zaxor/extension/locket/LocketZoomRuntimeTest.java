/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LocketZoomRuntimeTest {
    private static final LocketPatchFeature FEATURE = LocketPatchFeature.ZOOM_TAP_STOPS;

    @Before
    @After
    public void resetPreferences() {
        LocketSettings.resetAllForTests();
    }

    @Test
    public void selectedPatchDefaultsOffAndPauseRestoresStock() {
        assertFalse(LocketSettings.hasLiveControl(FEATURE));
        LocketSettings.setEnabled(FEATURE, true);
        assertEquals(1f, LocketZoomRuntime.select(1f, 1f, 4f, 1f), 0f);
        LocketSettings.setEnabled(FEATURE, false);
        LocketSettings.markApplied(FEATURE.id);
        assertTrue(LocketSettings.hasLiveControl(FEATURE));
        assertFalse(LocketSettings.isActive(FEATURE));
        assertEquals(1f, LocketZoomRuntime.select(1f, 1f, 4f, 1f), 0f);
        LocketSettings.setEnabled(FEATURE, true);
        LocketSettings.setZoomStops("1,2.5,4");
        assertEquals(2.5f, LocketZoomRuntime.select(1f, 1f, 4f, 1f), 0f);
        LocketSettings.setMasterPaused(true);
        assertEquals(1f, LocketZoomRuntime.select(1f, 1f, 4f, 1f), 0f);
        assertEquals("Original", LocketZoomRuntime.actionLabel("Original", 1f, 2.5f));
    }

    @Test
    public void neverAssumesTheInactiveLensHasTheActiveLensRange() {
        List<Float> stops = List.of(.5f, .8f, 1f, 2f, 3f);
        assertEquals(.5f, LocketZoomRuntime.selectFromModel(stops, 1f, .5f, 3f, 3f), 0f);
        assertEquals(1f, LocketZoomRuntime.selectFromModel(stops, 1f, .5f, 1.2f, .5f), 0f);
        assertEquals(1f, LocketZoomRuntime.selectFromModel(stops, .5f, .5f, 1.2f, .8f), 0f);
        assertEquals(1f, LocketZoomRuntime.selectFromModel(stops, 1f, Float.NaN, 3f, 1f), 0f);
    }

    @Test
    public void cachedMainMaximumDoesNotEnableUnverifiedUltraWideStops() {
        List<Float> stops = List.of(.5f, .65f, .8f, .95f, 1f, 2f, 3f);
        assertEquals(1f, LocketZoomRuntime.selectFromModel(stops, 1f, .5f, 8f, .65f), 0f);
        assertEquals(1f, LocketZoomRuntime.selectFromModel(stops, 1f, .5f, 8f, .8f), 0f);
        assertEquals(.5f, LocketZoomRuntime.selectFromModel(stops, 1f, .5f, 8f, 3f), 0f);
        assertEquals(.65f, LocketZoomRuntime.selectFromModel(stops, 1f, .5f, .9f, .5f), 0f);
    }

    @Test
    public void editorRejectsAmbiguousOrOutOfRangeRatios() {
        assertTrue(LocketZoomRuntime.validEditorInput("0.5, 1, 2.125,10"));
        assertFalse(LocketZoomRuntime.validEditorInput("0.5, 1.0, 1"));
        assertFalse(LocketZoomRuntime.validEditorInput("1,"));
        assertFalse(LocketZoomRuntime.validEditorInput("1,10.001"));
        assertFalse(LocketZoomRuntime.validEditorInput("1,1e1"));
        assertFalse(LocketZoomRuntime.validEditorInput("1,.499"));
    }

    @Test
    public void singleLensButtonRequiresAUsableDifferentTargetWhenStockHidesIt() {
        assertEquals(0, LocketZoomRuntime.eligibility(1f, 1f, 4f, 1f));
        assertEquals(1, LocketZoomRuntime.eligibility(Float.NaN, 1f, 4f, 1f));
        LocketSettings.markApplied(FEATURE.id);
        LocketSettings.setEnabled(FEATURE, true);
        LocketSettings.setZoomStops("2,3");
        assertEquals(-1, LocketZoomRuntime.eligibility(1f, 1f, 4f, 1f));
        assertEquals(0, LocketZoomRuntime.eligibility(1f, 1f, 1.5f, 1f));
        assertEquals(0, LocketZoomRuntime.eligibility(1f, 1f, 4f, Float.NaN));
        LocketSettings.setZoomStops("2");
        assertEquals(0, LocketZoomRuntime.eligibility(1f, 1f, 4f, 2f));
        assertEquals(-1, LocketZoomRuntime.eligibility(1f, .5f, 4f, 2f));
        LocketSettings.setMasterPaused(true);
        assertEquals(0, LocketZoomRuntime.eligibility(1f, 1f, 4f, 1f));
    }

    @Test
    public void malformedStoredStopsKeepStockInsteadOfActivatingDefaultStops() {
        LocketSettings.markApplied(FEATURE.id);
        LocketSettings.setEnabled(FEATURE, true);
        LocketSettings.setZoomStops("1,3");
        assertEquals(3f, LocketZoomRuntime.select(1f, 1f, 4f, 1f), 0f);
        LocketSettings.setString("lk_kx_zoom_stops", "bad,3");
        assertEquals(1f, LocketZoomRuntime.select(1f, 1f, 4f, 1f), 0f);
        assertEquals(0, LocketZoomRuntime.eligibility(1f, 1f, 4f, 1f));
        assertFalse(LocketSettings.exportProfileJson().contains("\"zoom_stops\""));
        LocketSettings.setZoomStops("1X,2.5x");
        assertEquals(2.5f, LocketZoomRuntime.select(1f, 1f, 4f, 1f), 0f);
    }

    @Test
    public void invalidZoomProfileIsRejectedBeforeOtherPreferencesChange() {
        LocketSettings.setZoomStops("1,2");
        assertFalse(LocketSettings.importProfileJson("{\"floating_pill\":true,\"zoom_stops\":\"1,,2\"}"));
        assertFalse(LocketSettings.isFloatingPillEnabled());
        assertEquals("1,2", LocketSettings.getZoomStops());
        assertTrue(LocketSettings.importProfileJson("{\"zoom_stops\":\"0.5x,1,3x\"}"));
        assertEquals("0.5x,1,3x", LocketSettings.getZoomStops());
    }
}
