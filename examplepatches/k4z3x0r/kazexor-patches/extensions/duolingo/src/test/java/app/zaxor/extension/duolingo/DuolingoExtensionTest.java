/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/duolingo/src/test/java/app/zaxor/extension/duolingo/DuolingoExtensionTest.java

package app.zaxor.extension.duolingo;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DuolingoExtensionTest {

    @Before
    public void setUp() {
        DuolingoSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(DuolingoSettings.isFloatingPillEnabled());
        assertFalse(DuolingoSettings.isApplied(DuolingoPatchFeature.TELEMETRY_SHIELD));
        assertFalse(DuolingoSettings.isActive(DuolingoPatchFeature.TELEMETRY_SHIELD));
        DuolingoSettings.markApplied(DuolingoPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(DuolingoSettings.isApplied(DuolingoPatchFeature.TELEMETRY_SHIELD));
        assertTrue(DuolingoSettings.isActive(DuolingoPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void studyStudioClampsScriptMagnifierGainAndEnforcesSection22() {
        assertEquals(100, DuolingoStudyStudio.clampScriptScalePercent(80));
        assertEquals(135, DuolingoStudyStudio.clampScriptScalePercent(135));
        assertEquals(145, DuolingoStudyStudio.clampScriptScalePercent(190));

        assertEquals(300, DuolingoStudyStudio.clampGainMb(100));
        assertEquals(600, DuolingoStudyStudio.clampGainMb(600));
        assertEquals(800, DuolingoStudyStudio.clampGainMb(1200));
        assertEquals("\u23F1 20:00", DuolingoStudyStudio.formatPomodoroClock(1200));
        assertTrue(DuolingoStudyStudio.isStudySessionActivityClass("com.duolingo.session.SessionActivity"));
        assertFalse(DuolingoStudyStudio.isStudySessionActivityClass("com.duolingo.home.HomeActivity"));

        assertFalse(DuolingoHooks.resolveInputModeToggle(true, false));
        DuolingoSettings.markApplied(DuolingoPatchFeature.AUTO_FOCUS_KEYBOARD_STUDY.id);
        assertFalse("AUTO_FOCUS_KEYBOARD_STUDY must default OFF until user enables it",
                DuolingoHooks.resolveInputModeToggle(true, false));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = DuolingoLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(DuolingoLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(DuolingoLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }

    @Test
    public void newCleanRoomHooksRespectDefaultOffAndActiveState() {
        assertEquals(45, DuolingoHooks.resolveRampUpRemainingSeconds(45));
        assertFalse(DuolingoHooks.shouldBlockDynamicAppIcon());
        assertFalse(DuolingoHooks.shouldBlockScreenshotDetection());

        DuolingoSettings.markApplied(DuolingoPatchFeature.UNLIMITED_RAMPUP_TIME.id);
        assertEquals(45, DuolingoHooks.resolveRampUpRemainingSeconds(45));
        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.UNLIMITED_RAMPUP_TIME, true);
        assertEquals(999, DuolingoHooks.resolveRampUpRemainingSeconds(45));
        assertEquals(1200, DuolingoHooks.resolveRampUpRemainingSeconds(1200));

        DuolingoSettings.markApplied(DuolingoPatchFeature.DISABLE_DYNAMIC_APP_ICON.id);
        assertFalse(DuolingoHooks.shouldBlockDynamicAppIcon());
        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.DISABLE_DYNAMIC_APP_ICON, true);
        assertTrue(DuolingoHooks.shouldBlockDynamicAppIcon());

        DuolingoSettings.markApplied(DuolingoPatchFeature.PREVENT_SCREENSHOT_DETECTION.id);
        assertFalse(DuolingoHooks.shouldBlockScreenshotDetection());
        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.PREVENT_SCREENSHOT_DETECTION, true);
        assertTrue(DuolingoHooks.shouldBlockScreenshotDetection());

        DuolingoSettings.markApplied(DuolingoPatchFeature.REMOVE_LEAGUES.id);
        assertFalse(DuolingoRuntime.shouldFilterText("Diamond League Leaderboard"));
        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.REMOVE_LEAGUES, true);
        assertTrue(DuolingoRuntime.shouldFilterText("Diamond League Leaderboard"));

        DuolingoSettings.markApplied(DuolingoPatchFeature.HIDE_VIDEO_CALL_QUESTS.id);
        assertFalse(DuolingoRuntime.shouldFilterText("Complete a Video Call with Lily"));
        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.HIDE_VIDEO_CALL_QUESTS, true);
        assertTrue(DuolingoRuntime.shouldFilterText("Complete a Video Call with Lily"));

        assertFalse(DuolingoHooks.shouldDisableLoginIntegrity());
        DuolingoSettings.markApplied(DuolingoPatchFeature.DISABLE_LOGIN_INTEGRITY.id);
        assertFalse(DuolingoHooks.shouldDisableLoginIntegrity());
        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.DISABLE_LOGIN_INTEGRITY, true);
        assertTrue(DuolingoHooks.shouldDisableLoginIntegrity());

        assertFalse(DuolingoHooks.shouldUnlockSuperMax());
        assertFalse(DuolingoHooks.shouldDisableRiveProgressBar());
        assertEquals(650L, DuolingoHooks.resolveSessionEndDelayMs(650L));

        DuolingoSettings.markApplied(DuolingoPatchFeature.UNLOCK_SUPER_MAX.id);
        assertFalse(DuolingoHooks.shouldUnlockSuperMax());
        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.UNLOCK_SUPER_MAX, true);
        assertTrue(DuolingoHooks.shouldUnlockSuperMax());

        DuolingoSettings.markApplied(DuolingoPatchFeature.DISABLE_RIVE_PROGRESS_BAR.id);
        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.DISABLE_RIVE_PROGRESS_BAR, true);
        assertTrue(DuolingoHooks.shouldDisableRiveProgressBar());

        DuolingoSettings.markApplied(DuolingoPatchFeature.INSTANT_LESSON_END_BUTTONS.id);
        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.INSTANT_LESSON_END_BUTTONS, true);
        assertEquals(0L, DuolingoHooks.resolveSessionEndDelayMs(650L));
    }

    @Test
    public void hiddenFeatureSwitchesDefaultOffAndGateProperly() {
        assertFalse(DuolingoHiddenLab.isAnyHiddenLabFeatureApplied());
        assertFalse(DuolingoHooks.resolveDuoWorldShowHomeFab(false));
        assertFalse(DuolingoHooks.resolvePathShowLevelDebugNames(false));
        assertFalse(DuolingoHooks.resolveStoriesKeepContinueEnabled(false));
        assertFalse(DuolingoHooks.resolveAvatarSuitsTreatPartnerEarned(false));
        assertTrue(DuolingoHooks.resolveDuoWorldShowHomeFab(true));

        DuolingoPatchFeature[] hiddenFeatures = new DuolingoPatchFeature[]{
                DuolingoPatchFeature.HIDDEN_LAB_HUB,
                DuolingoPatchFeature.DUOWORLD_3D_FAB,
                DuolingoPatchFeature.PATH_LEVEL_DEBUG_NAMES,
                DuolingoPatchFeature.STORIES_KEEP_CONTINUE,
                DuolingoPatchFeature.FOCUS_MODE_APP_BLOCKER,
                DuolingoPatchFeature.STREAK_ALARM_CLOCK,
                DuolingoPatchFeature.CHESS_HIDDEN_MODES,
                DuolingoPatchFeature.MATH_CALCULATOR_SANDBOX,
                DuolingoPatchFeature.MUSIC_SANDBOXES_SUITE,
                DuolingoPatchFeature.EXPERIMENT_FLAGS_LAB,
                DuolingoPatchFeature.SHARD_EVENTS_AVATAR_LAB,
                DuolingoPatchFeature.CUSTOM_LAUNCHER_ICON_PICKER
        };
        for (DuolingoPatchFeature f : hiddenFeatures) {
            assertFalse("Hidden feature must default OFF: " + f.id, f.defaultEnabled);
            DuolingoSettings.markApplied(f.id);
            assertTrue(DuolingoSettings.isApplied(f));
            assertFalse("Must stay inactive until user enables: " + f.id, DuolingoSettings.isActive(f));
        }

        assertTrue(DuolingoHiddenLab.isAnyHiddenLabFeatureApplied());
        assertEquals("DuoWorldUnityActivity", DuolingoHiddenLab.simpleName(DuolingoHiddenLab.ACT_DUOWORLD_UNITY));
        assertEquals(DuolingoHiddenLab.LAUNCHER_ALIAS_CLASSES.length, DuolingoHiddenLab.LAUNCHER_ALIAS_LABELS.length);

        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.DUOWORLD_3D_FAB, true);
        assertTrue(DuolingoHooks.resolveDuoWorldShowHomeFab(false));

        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.PATH_LEVEL_DEBUG_NAMES, true);
        assertTrue(DuolingoHooks.resolvePathShowLevelDebugNames(false));

        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.STORIES_KEEP_CONTINUE, true);
        assertTrue(DuolingoHooks.resolveStoriesKeepContinueEnabled(false));

        DuolingoSettings.setFeatureEnabled(DuolingoPatchFeature.SHARD_EVENTS_AVATAR_LAB, true);
        assertTrue(DuolingoHooks.resolveAvatarSuitsTreatPartnerEarned(false));

        assertFalse(DuolingoHooks.isManualIconSwapInProgress());
        DuolingoHooks.setManualIconSwapInProgress(true);
        assertTrue(DuolingoHooks.isManualIconSwapInProgress());
        DuolingoHooks.setManualIconSwapInProgress(false);
        assertFalse(DuolingoHooks.isManualIconSwapInProgress());
    }
}
