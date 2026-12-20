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
package me.toidicakhia.extension.locket.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LocketUiKitTest {

    @Test
    void darkPaletteMeetsWcagAaContrastRatios() {
        assertEquals(LocketTheme.COLOR_GOLD, LocketUiKit.COLOR_ACCENT);
        assertTrue(LocketUiKit.contrastRatio(LocketUiKit.COLOR_TEXT_PRIMARY, LocketUiKit.COLOR_CARD) >= 15.0);
        assertTrue(LocketUiKit.contrastRatio(LocketUiKit.COLOR_TEXT_PRIMARY, LocketUiKit.COLOR_CARD_ELEVATED) >= 12.0);
        assertTrue(LocketUiKit.contrastRatio(LocketUiKit.COLOR_TEXT_SECONDARY, LocketUiKit.COLOR_CARD) >= 4.5);
        assertTrue(LocketUiKit.contrastRatio(LocketUiKit.COLOR_TEXT_SECONDARY, LocketUiKit.COLOR_CARD_ELEVATED) >= 4.5);
        assertTrue(LocketUiKit.contrastRatio(LocketUiKit.COLOR_TEXT_TERTIARY, LocketUiKit.COLOR_CARD) >= 4.5);
        assertTrue(LocketUiKit.contrastRatio(LocketUiKit.COLOR_ACCENT, LocketUiKit.COLOR_CARD) >= 4.5);
        assertTrue(LocketUiKit.contrastRatio(LocketUiKit.COLOR_ACCENT_TEXT, LocketUiKit.COLOR_ACCENT) >= 7.0);

        // Destructive CTA text on dark danger tint over card & surface must meet WCAG AA (>= 4.5:1)
        int dangerBgOnCard = LocketUiKit.compositeOver(
                LocketUiKit.COLOR_DANGER_TINT, LocketUiKit.COLOR_CARD);
        int dangerBgOnSurface = LocketUiKit.compositeOver(
                LocketUiKit.COLOR_DANGER_TINT, LocketUiKit.COLOR_SURFACE);
        assertTrue(LocketUiKit.contrastRatio(LocketUiKit.COLOR_DANGER, dangerBgOnCard) >= 4.5,
                "COLOR_DANGER on tinted card must meet WCAG AA >= 4.5:1");
        assertTrue(LocketUiKit.contrastRatio(LocketUiKit.COLOR_DANGER, dangerBgOnSurface) >= 5.2,
                "COLOR_DANGER on tinted surface must meet >= 5.2:1");

        // Unchecked switch thumb against track over card must meet WCAG AA non-text (>= 3.0:1)
        int switchTrackOnCard = LocketUiKit.compositeOver(
                LocketUiKit.COLOR_SWITCH_OFF_TRACK, LocketUiKit.COLOR_CARD);
        assertTrue(LocketUiKit.contrastRatio(LocketUiKit.COLOR_SWITCH_OFF_THUMB, switchTrackOnCard) >= 3.0,
                "Unchecked switch thumb vs track must meet >= 3.0:1");
    }

    @Test
    void modalAndSheetWidthCapsRespectPhoneAndTabletBreakpoints() {
        // 360dp phone at 3x density (1080px): 86% = 929px < 480dp (1440px)
        assertEquals(929, LocketUiKit.computeModalWidthPx(1080, 3f));
        assertEquals(1080, LocketUiKit.computeSheetMaxWidthPx(1080, 3f));

        // 800dp tablet at 2x density (1600px): modal capped at 480dp (960px), sheet at 640dp (1280px)
        assertEquals(960, LocketUiKit.computeModalWidthPx(1600, 2f));
        assertEquals(1280, LocketUiKit.computeSheetMaxWidthPx(1600, 2f));
    }

    @Test
    void clipboardToastSuppressedOnApi33AndAbove() {
        assertTrue(LocketUiKit.shouldShowClipboardToast(26));
        assertTrue(LocketUiKit.shouldShowClipboardToast(32));
        assertFalse(LocketUiKit.shouldShowClipboardToast(33));
        assertFalse(LocketUiKit.shouldShowClipboardToast(35));
    }

    @Test
    void truncateForClipboardCapsOversizedPayloadsAt64KiB() {
        assertEquals("", LocketUiKit.truncateForClipboard(null));
        assertEquals("short text", LocketUiKit.truncateForClipboard("short text"));
        StringBuilder oversized = new StringBuilder();
        for (int i = 0; i < 4000; i++) {
            oversized.append("log-line-").append(i).append(": sample payload text\n");
        }
        String truncated = LocketUiKit.truncateForClipboard(oversized.toString());
        assertTrue(truncated.length() <= LocketUiKit.MAX_CLIPBOARD_CHARS,
                "Truncated clipboard payload must fit within 64 KiB cap");
        assertTrue(truncated.contains("truncated"));
        assertTrue(truncated.endsWith("log-line-3999: sample payload text\n"));
    }

    @Test
    void bottomSheetSwipeDismissThresholdsBehavePredictably() {
        // Distance threshold met even at zero velocity
        assertTrue(LocketBottomSheetChrome.shouldDismissForDrag(240f, 240f, 0f, 1800f, 72f));
        // Short drag with slow velocity snaps back
        assertFalse(LocketBottomSheetChrome.shouldDismissForDrag(120f, 240f, 300f, 1800f, 72f));
        // Fast downward fling past minimum drag distance dismisses
        assertTrue(LocketBottomSheetChrome.shouldDismissForDrag(80f, 240f, 2000f, 1800f, 72f));
        // Fast fling without enough downward distance does not dismiss accidentally
        assertFalse(LocketBottomSheetChrome.shouldDismissForDrag(30f, 240f, 2500f, 1800f, 72f));
    }
}
