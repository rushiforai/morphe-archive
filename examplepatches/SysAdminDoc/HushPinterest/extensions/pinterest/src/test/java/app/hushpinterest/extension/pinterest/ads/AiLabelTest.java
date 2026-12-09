/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/** #48: what a pin page's AI label says, from the text Pinterest hands out. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class AiLabelTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();
    private static final String PINTEREST = "AI modified";

    @After public void restore() {
        PauseForTests.resume();
        AiPins.LABEL.resetToDefault();
        Settings.AI_LABEL_FIRST.resetToDefault();
        HookStatus.clear();
    }

    @Test public void theLabelComesWithThePinOnlyOnceTheSwitchIsOn() {
        assertFalse("Show the AI label right away starts off", Settings.AI_LABEL_FIRST.savedValue());
        assertFalse(AiPins.labelFirst());
        Settings.AI_LABEL_FIRST.save(true);
        assertTrue(AiPins.labelFirst());
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains(FamilyNames.HIDE_AI_PINS));
    }

    @Test public void pausedTheLabelWaitsForThePinsOwnRequest() {
        Settings.AI_LABEL_FIRST.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertFalse(AiPins.labelFirst());
    }

    @Test public void pinterestsLabelStaysUntilAChoiceIsMade() {
        assertEquals(PINTEREST, AiPins.label(PINTEREST));
        assertFalse("Hide AI-labeled pins stays off", Settings.HIDE_AI_PINS.savedValue());
    }

    @Test public void theShortChoiceSaysJustAi() {
        AiPins.LABEL.save(AiPins.SHORT);
        assertEquals("AI", AiPins.label(PINTEREST));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("AI label shortened"));
    }

    @Test public void noLabelHandsBackNothing() {
        AiPins.LABEL.save(AiPins.NONE);
        assertNull(AiPins.label(PINTEREST));
        String report = String.join("\n", HookStatus.report());
        assertTrue(report, report.contains("AI label left off"));
    }

    @Test public void aPinWithoutALabelGetsNone() {
        AiPins.LABEL.save(AiPins.SHORT);
        assertNull("no label isn't turned into one", AiPins.label(null));
        assertEquals("", AiPins.label(""));
        assertEquals("  ", AiPins.label("  "));
    }

    @Test public void pausedPinterestsLabelComesBack() {
        AiPins.LABEL.save(AiPins.NONE);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertEquals(PINTEREST, AiPins.label(PINTEREST));
    }
}
