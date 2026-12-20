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
package me.toidicakhia.extension.locket.captions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketCustomCaptionsDialogTest {

    @Test
    void validateCaptionFieldsRejectsPipeAndSemicolonDelimiters() {
        assertTrue(LocketCustomCaptionsDialog.containsForbiddenDelimiter("Hello|world"));
        assertTrue(LocketCustomCaptionsDialog.containsForbiddenDelimiter("Hello;world"));
        assertFalse(LocketCustomCaptionsDialog.containsForbiddenDelimiter("Coffee date"));

        String pipeErr = LocketCustomCaptionsDialog.validateCaptionFields("\u2728", "Coffee | Tea");
        assertNotNull(pipeErr);
        assertTrue(pipeErr.contains("|") && pipeErr.contains(";"));

        String semiErr = LocketCustomCaptionsDialog.validateCaptionFields("\u2728", "Coffee; Tea");
        assertNotNull(semiErr);

        String emojiErr = LocketCustomCaptionsDialog.validateCaptionFields("a|b", "Coffee");
        assertNotNull(emojiErr);

        String emptyErr = LocketCustomCaptionsDialog.validateCaptionFields("\u2728", "   ");
        assertNotNull(emptyErr);

        assertNull(LocketCustomCaptionsDialog.validateCaptionFields("\u2728", "Coffee date"));
        assertNull(LocketCustomCaptionsDialog.validateCaptionFields("", "Text only"));
    }

    @Test
    void hasUnsavedCaptionInputDetectsDirtyOrEditingState() {
        assertFalse(LocketCustomCaptionsDialog.hasUnsavedCaptionInput(-1, ""));
        assertFalse(LocketCustomCaptionsDialog.hasUnsavedCaptionInput(-1, "   "));
        assertTrue(LocketCustomCaptionsDialog.hasUnsavedCaptionInput(-1, "Draft caption"));
        assertTrue(LocketCustomCaptionsDialog.hasUnsavedCaptionInput(0, ""));
    }

    @Test
    void hsvAnchorColorsExposeReadableNamesAndHexCodes() {
        for (int i = 0; i < LocketHsvColorPickerView.ANCHOR_COLORS.length; i++) {
            String desc = LocketHsvColorPickerView.describeAnchorColor(i);
            assertFalse(desc.isEmpty(), "Anchor color " + i + " must have a label");
            assertTrue(desc.contains("#"), "Anchor color " + i + " must include hex code: " + desc);
            assertEquals(i, LocketHsvColorPickerView.findMatchingAnchorIndex(
                    LocketHsvColorPickerView.ANCHOR_COLORS[i]));
        }
        assertEquals(-1, LocketHsvColorPickerView.findMatchingAnchorIndex(0xFF123456));
    }

    @Test
    void hsvSteppersWrapHueAndClampUnitValue() {
        assertEquals(15f, LocketHsvColorPickerView.stepHue(0f, true), 0.01f);
        assertEquals(345f, LocketHsvColorPickerView.stepHue(0f, false), 0.01f);
        assertEquals(5f, LocketHsvColorPickerView.stepHue(350f, true), 0.01f);

        assertEquals(0.6f, LocketHsvColorPickerView.stepUnitValue(0.5f, true), 0.001f);
        assertEquals(0.4f, LocketHsvColorPickerView.stepUnitValue(0.5f, false), 0.001f);
        assertEquals(1.0f, LocketHsvColorPickerView.stepUnitValue(0.95f, true), 0.001f);
        assertEquals(0.0f, LocketHsvColorPickerView.stepUnitValue(0.05f, false), 0.001f);
    }

    @Test
    void swipeDismissRestoresAndPromptsOnUnsavedEditsAndDismissesDirectlyWhenClean() {
        assertEquals(
                LocketCustomCaptionsDialog.SWIPE_ACTION_DISMISS_DIRECT,
                LocketCustomCaptionsDialog.resolveSwipeDismissAction(-1, ""));
        assertEquals(
                LocketCustomCaptionsDialog.SWIPE_ACTION_DISMISS_DIRECT,
                LocketCustomCaptionsDialog.resolveSwipeDismissAction(-1, "   "));
        assertEquals(
                LocketCustomCaptionsDialog.SWIPE_ACTION_RESTORE_AND_PROMPT,
                LocketCustomCaptionsDialog.resolveSwipeDismissAction(-1, "Unsaved caption"));
        assertEquals(
                LocketCustomCaptionsDialog.SWIPE_ACTION_RESTORE_AND_PROMPT,
                LocketCustomCaptionsDialog.resolveSwipeDismissAction(2, ""));
    }

    @Test
    void validationBorderColorResetsWhenFieldHighlightClears() {
        int errorColor = LocketCustomCaptionsDialog.resolveInputBorderColor(true);
        int normalColor = LocketCustomCaptionsDialog.resolveInputBorderColor(false);
        assertTrue(errorColor != normalColor, "Error and normal input border colors must differ");
    }
}
