/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketWave16ApexEngineTest.java
// Java / JUnit 4 / Unit tests for Locket Wave 16 Apex Studio & WebApp-Killer suite

package app.zaxor.extension.locket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.Locale;
import org.junit.Test;

public class LocketWave16ApexEngineTest {

    @Test
    public void portraitGlowHandlesNullAndZeroIntensitySafely() {
        assertNull(LocketWave16ApexEngine.applyPortraitSkinGlow(null));
        assertNull(LocketWave16ApexEngine.applyPortraitSkinGlowWithIntensity(null, 65));
        assertEquals(8, LocketWave16ApexEngine.getPresetCount());
    }

    @Test
    public void wave16FeaturesHaveMetadataAndVietnameseI18nCoverage() {
        LocketPatchFeature[] w16 = {
                LocketPatchFeature.PORTRAIT_SKIN_GLOW,
                LocketPatchFeature.GRADIENT_CAPTION_STUDIO,
                LocketPatchFeature.SEND_CIRCLES_PRESETS,
                LocketPatchFeature.SMART_CAPTION_CHIPS,
                LocketPatchFeature.ON_THIS_DAY_MEMORIES
        };
        Locale prev = Locale.getDefault();
        Locale.setDefault(new Locale("vi", "VN"));
        try {
            for (LocketPatchFeature f : w16) {
                assertNotNull(f.id);
                assertFalse(f.id.trim().isEmpty());
                assertNotNull(f.prefKey);
                assertFalse(f.prefKey.trim().isEmpty());
                String viTitle = LocketI18n.featureTitle(f);
                String viSub = LocketI18n.featureSubtitle(f);
                assertFalse("Missing VI title for " + f, viTitle.equals(f.title));
                assertFalse("Missing VI subtitle for " + f, viSub.equals(f.subtitle));
            }
        } finally {
            Locale.setDefault(prev);
        }
    }
}
