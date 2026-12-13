/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AuroraV6LayoutSafetyTest {

    @Test
    public void concentricCornerMathPreventsPinchedCorners() {
        assertEquals(14, AuroraGeometry.concentricRadiusDp(22, 8));
        assertEquals(12, AuroraGeometry.concentricRadiusDp(28, 16));
        assertEquals(8, AuroraGeometry.concentricRadiusDp(12, 10)); // clamped floor 8dp
        assertEquals(AuroraGeometry.PILL_RADIUS_DP, AuroraGeometry.concentricRadiusDp(999, 12));
    }

    @Test
    public void responsiveBreakpointCollapsesToSingleColumnOnNarrowOrLargeFont() {
        assertFalse(AuroraGeometry.shouldUseSingleColumn(412, 1.0f));
        assertFalse(AuroraGeometry.shouldUseSingleColumn(360, 1.15f));
        assertTrue(AuroraGeometry.shouldUseSingleColumn(320, 1.0f));
        assertTrue(AuroraGeometry.shouldUseSingleColumn(412, 1.30f));
        assertTrue(AuroraGeometry.shouldUseSingleColumn(360, 1.25f));
    }

    @Test
    public void tallDiacriticDetectionProtectsVietnameseThaiAndArabic() {
        assertTrue(AuroraTextSafety.needsTallDiacriticPadding("Trung tâm cài đặt Instagram X0R"));
        assertTrue(AuroraTextSafety.needsTallDiacriticPadding("Đè chữ tiếng Việt ấ ệ ộ ử"));
        assertTrue(AuroraTextSafety.needsTallDiacriticPadding("แอปเด้งปิดตัวเอง"));
        assertTrue(AuroraTextSafety.needsTallDiacriticPadding("الإعدادات"));
        assertFalse(AuroraTextSafety.needsTallDiacriticPadding("120Hz"));
        assertFalse(AuroraTextSafety.needsTallDiacriticPadding("X0R v6.0"));
    }
}
