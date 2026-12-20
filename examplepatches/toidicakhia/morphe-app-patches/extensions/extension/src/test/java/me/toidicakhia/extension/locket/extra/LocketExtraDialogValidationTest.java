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
package me.toidicakhia.extension.locket.extra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Arrays;

import me.toidicakhia.extension.locket.LocketFonts;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.ui.LocketOptionPickerDialog;

import org.junit.jupiter.api.Test;

class LocketExtraDialogValidationTest {

    @Test
    void zoomTapStopsValidationAlignsWithOptionPickerBoundsAndSpecHook() {
        assertNull(LocketExtraDialog.validateZoomTapStopsInput("0.5 1 2 3 5"));
        assertNull(LocketExtraDialog.validateZoomTapStopsInput("0.5x, 1x, 2X, 10"));
        assertEquals(
                Arrays.asList(0.5f, 1.0f, 2.0f, 10.0f),
                LocketSettings.parseZoomTapStops(
                        LocketExtraDialog.normalizeZoomTapStopsInput("0.5x, 1x, 2X, 10"))
        );
        assertEquals("", LocketExtraDialog.normalizeZoomTapStopsInput(null));

        // Duplicates don't exceed unique count of 8
        assertNull(LocketExtraDialog.validateZoomTapStopsInput("1 1 2 2 3"));

        // Fewer than 2 distinct stops, > 8 stops, out of 0.5..10.0 bounds, or malformed rejected
        assertNotNull(LocketExtraDialog.validateZoomTapStopsInput(""));
        assertNotNull(LocketExtraDialog.validateZoomTapStopsInput("1"));
        assertNotNull(LocketExtraDialog.validateZoomTapStopsInput("0.5 1 1.5 2 2.5 3 4 5 6"));
        assertNotNull(LocketExtraDialog.validateZoomTapStopsInput("0 1 2"));
        assertNotNull(LocketExtraDialog.validateZoomTapStopsInput("0.4 1"));
        assertNotNull(LocketExtraDialog.validateZoomTapStopsInput("1 10.5"));
        assertNotNull(LocketExtraDialog.validateZoomTapStopsInput("1 abc 2"));
        assertNotNull(LocketExtraDialog.validateZoomTapStopsInput("x"));
        assertNotNull(LocketExtraDialog.validateZoomTapStopsInput(",,,"));

        // Pre-dismiss Spec validator hook runs before save/dismiss
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Zoom")
                .kind(LocketOptionPickerDialog.InputKind.ZOOM_STOPS)
                .validator(LocketExtraDialog::validateZoomTapStopsInput)
                .build();
        assertNull(LocketOptionPickerDialog.validateForSpec(spec, "0.5, 1, 2, 3"));
        assertNotNull(LocketOptionPickerDialog.validateForSpec(spec, "0.4, 1"));
        assertNotNull(LocketOptionPickerDialog.validateForSpec(spec, "1"));
    }

    @Test
    void customQuickReactionsValidationEnforcesCountAndTokenLengthPreDismiss() {
        assertNull(LocketExtraDialog.validateCustomQuickReactionsInput(
                "\uD83D\uDC9B \uD83D\uDD25 \uD83D\uDE02 \uD83D\uDC4D"));

        // 20 emoji tokens allowed
        String twentyEmojis =
                "\uD83D\uDE00 \uD83D\uDE01 \uD83D\uDE02 \uD83E\uDD23 \uD83D\uDE03 "
                        + "\uD83D\uDE04 \uD83D\uDE05 \uD83D\uDE06 \uD83D\uDE09 \uD83D\uDE0A "
                        + "\uD83D\uDE0B \uD83D\uDE0E \uD83D\uDE0D \uD83D\uDE18 \uD83E\uDD70 "
                        + "\uD83D\uDE17 \uD83D\uDE19 \uD83D\uDE1A \uD83D\uDE42 \uD83E\uDD17";
        assertNull(LocketExtraDialog.validateCustomQuickReactionsInput(twentyEmojis));

        // 21 tokens rejected
        assertNotNull(LocketExtraDialog.validateCustomQuickReactionsInput(twentyEmojis + " \uD83D\uDD25"));

        // Empty or punctuation-only rejected by live picker
        assertNotNull(LocketExtraDialog.validateCustomQuickReactionsInput(""));
        assertNotNull(LocketExtraDialog.validateCustomQuickReactionsInput("   "));
        assertNotNull(LocketExtraDialog.validateCustomQuickReactionsInput(",,,"));

        // Custom Spec validator catches extra constraint before dismiss
        LocketOptionPickerDialog.Spec spec = new LocketOptionPickerDialog.Spec.Builder("Reactions")
                .kind(LocketOptionPickerDialog.InputKind.EMOJI_TEXT)
                .range(1, 20)
                .validator(raw -> raw.contains("bad") ? "Custom rejected" : LocketExtraDialog.validateCustomQuickReactionsInput(raw))
                .build();
        assertNull(LocketOptionPickerDialog.validateForSpec(spec, "\u2764\uFE0F \uD83D\uDD25"));
        assertEquals("Custom rejected", LocketOptionPickerDialog.validateForSpec(spec, "bad"));
    }

    @Test
    void liveUiFormattersAndFontDisplayNamesMatchLiveRows() {
        assertEquals("No overrides \u2014 stock values",
                LocketExtraDialog.formatOverridesDescription(0));
        assertEquals("1 override active", LocketExtraDialog.formatOverridesDescription(1));
        assertEquals("3 overrides active", LocketExtraDialog.formatOverridesDescription(3));

        assertEquals("No saved drafts yet.",
                LocketExtraDialog.formatSavedDraftsDescription(0, 20));
        assertEquals("1 of 20 drafts saved.",
                LocketExtraDialog.formatSavedDraftsDescription(1, 20));
        assertEquals("2 of 20 drafts saved.",
                LocketExtraDialog.formatSavedDraftsDescription(2, 20));

        assertEquals("Proxima Soft (Default)", LocketExtraDialog.fontDisplayName(""));
        assertEquals("Proxima Soft (Default)", LocketExtraDialog.fontDisplayName(null));
        assertEquals("Proxima Soft (Default)", LocketExtraDialog.fontDisplayName(LocketFonts.FAMILY_DEFAULT));
        assertEquals("Imported custom font", LocketExtraDialog.fontDisplayName(LocketFonts.FAMILY_CUSTOM_FILE));
        assertEquals("Sans serif", LocketExtraDialog.fontDisplayName("sans-serif"));
        assertEquals("Condensed", LocketExtraDialog.fontDisplayName("sans-serif-condensed"));
        assertEquals("Light", LocketExtraDialog.fontDisplayName("sans-serif-light"));
        assertEquals("Medium", LocketExtraDialog.fontDisplayName("sans-serif-medium"));
        assertEquals("Monospace", LocketExtraDialog.fontDisplayName("monospace"));
        assertEquals("Serif", LocketExtraDialog.fontDisplayName("serif"));
        assertEquals("Cursive", LocketExtraDialog.fontDisplayName("cursive"));
        assertEquals("Proxima Soft (Default)", LocketExtraDialog.fontDisplayName("unknown-family"));
    }
}
