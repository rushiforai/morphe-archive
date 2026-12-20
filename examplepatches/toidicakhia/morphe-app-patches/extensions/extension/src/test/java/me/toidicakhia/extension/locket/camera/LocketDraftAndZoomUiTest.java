/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import me.toidicakhia.extension.locket.ui.LocketUiKit;

class LocketDraftAndZoomUiTest {

    @Test
    void draftEmptyStateHintReflectsSettingsState() {
        String disabledHint = LocketDraftDialog.resolveEmptyStateHint(false, true);
        assertTrue(disabledHint.contains("OFF"), "Disabled drafts should explain feature is OFF");

        String hiddenPillHint = LocketDraftDialog.resolveEmptyStateHint(true, false);
        assertTrue(hiddenPillHint.contains("DRAFT pill"), "Hidden pill should explain pill is OFF");

        String readyHint = LocketDraftDialog.resolveEmptyStateHint(true, true);
        assertTrue(readyHint.contains("Tap DRAFT"), "Enabled state should guide user to DRAFT pill");
    }

    @Test
    void zoomPillBackgroundMeetsWcagAaOverBrightWhiteScene() {
        double contrastOverWhite = LocketUiKit.contrastRatio(
                0xFFFFFFFF,
                LocketUiKit.compositeOver(LocketZoomPicker.PILL_BG_COLOR, 0xFFFFFFFF));
        assertTrue(contrastOverWhite >= 4.5d,
                "Zoom pill white text over 0x99000000 on white must meet 4.5:1 AA, was " + contrastOverWhite);
    }

    @Test
    void zoomContentDescriptionIncludesActiveZoomRatio() {
        assertEquals("Zoom 2x", LocketZoomPicker.formatContentDescription("2x"));
        assertEquals("Zoom 0.5x", LocketZoomPicker.formatContentDescription("0.5x"));
        assertEquals("Zoom", LocketZoomPicker.formatContentDescription(""));
    }
}
