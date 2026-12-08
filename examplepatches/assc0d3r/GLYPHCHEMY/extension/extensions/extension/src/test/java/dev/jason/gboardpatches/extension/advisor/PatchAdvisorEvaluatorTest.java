package dev.jason.gboardpatches.extension.advisor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.atmention.AtMentionStore;
import dev.jason.gboardpatches.extension.cursortrackpad.GboardCursorTrackpadSettings;
import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettings;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeySettings;

public final class PatchAdvisorEvaluatorTest {
    private static final String AT_MENTION = GboardPatchAdvisorSnapshot.FEATURE_AT_MENTION;

    @Test
    public void cleanConfigurationHasNoFindings() {
        List<PatchAdvisorFinding> findings = evaluate(snapshot(
                markers(GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS),
                prefs()));
        assertTrue(findings.isEmpty());
    }

    @Test
    public void swiftKeyWithAtMentionMarkerDisabledOffersQuickFix() {
        Map<String, Object> prefs = prefs();
        prefs.put(GboardSwiftKeySettings.PREF_KEY_ENABLED, true);
        prefs.put(AtMentionStore.PREF_KEY_ENABLED, false);

        List<PatchAdvisorFinding> findings = evaluate(snapshot(
                markers(
                        GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE,
                        AT_MENTION),
                prefs));

        assertEquals(1, findings.size());
        PatchAdvisorFinding finding = findings.get(0);
        assertEquals("missing.swiftkey_at_mention", finding.getRule().getId());
        assertTrue(finding.isQuickFixAvailable());
        assertFalse(finding.isRepatchRequired());
    }

    @Test
    public void swiftKeyWithoutAtMentionPatchRequiresRepatch() {
        Map<String, Object> prefs = prefs();
        prefs.put(GboardSwiftKeySettings.PREF_KEY_ENABLED, true);

        List<PatchAdvisorFinding> findings = evaluate(snapshot(
                markers(GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE),
                prefs));

        assertEquals(1, findings.size());
        PatchAdvisorFinding finding = findings.get(0);
        assertFalse(finding.isQuickFixAvailable());
        assertTrue(finding.isRepatchRequired());
    }

    @Test
    public void opaqueFrostedGlassWithAmoledIsHighConflictWithQuickFix() {
        Map<String, Object> prefs = prefs();
        prefs.put(GboardFrostedGlassSettings.PREF_KEY_ENABLED, true);
        prefs.put(GboardFrostedGlassSettings.PREF_KEY_TRANSPARENCY_MODE,
                GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        prefs.put(GboardFrostedGlassSettings.PREF_KEY_CUSTOM_OPACITY, 95);

        List<PatchAdvisorFinding> findings = evaluate(snapshot(
                markers(
                        GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS,
                        GboardPatchesFeatureAvailability.FEATURE_AMOLED_DARK),
                prefs));

        assertEquals(1, findings.size());
        PatchAdvisorFinding finding = findings.get(0);
        assertEquals(PatchAdvisorRule.Severity.HIGH, finding.getRule().getSeverity());
        assertEquals(PatchAdvisorRule.Kind.CONFLICT, finding.getRule().getKind());
        assertTrue(finding.isQuickFixAvailable());
    }

    @Test
    public void frostedGlassWithoutBlurSupportIsFlagged() {
        Map<String, Object> prefs = prefs();
        prefs.put(GboardFrostedGlassSettings.PREF_KEY_ENABLED, true);

        GboardPatchAdvisorSnapshot snapshot = new GboardPatchAdvisorSnapshot(
                markers(GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS),
                prefs, 30, false, false, false);

        List<PatchAdvisorFinding> findings = PatchAdvisorEvaluator.evaluate(
                snapshot, Collections.<String>emptySet(), false);

        assertEquals(1, findings.size());
        assertEquals("env.frosted_glass_blur_unavailable", findings.get(0).getRule().getId());
    }

    @Test
    public void spacebarCursorAndLanguageSwipeOverlap() {
        Map<String, Object> prefs = prefs();
        prefs.put(GboardCursorTrackpadSettings.PREF_KEY_ENABLED, true);
        prefs.put("pref_spacebar_language_swipe_enabled", true);

        List<PatchAdvisorFinding> findings = evaluate(snapshot(
                markers(
                        GboardPatchesFeatureAvailability.FEATURE_CURSOR_TRACKPAD,
                        GboardPatchesFeatureAvailability.FEATURE_SAMSUNG_SPACEBAR_GESTURES),
                prefs));

        assertEquals(1, findings.size());
        assertEquals("overlap.spacebar_cursor_vs_language", findings.get(0).getRule().getId());
    }

    @Test
    public void keyEffectsAndCustomSoundsRecommendPairing() {
        Map<String, Object> prefs = prefs();
        prefs.put(GboardKeyEffectsSettings.PREF_EFFECTS_MASTER_ENABLED, true);
        prefs.put(GboardKeyEffectsSettings.PREF_CUSTOM_SOUND_ENABLED, false);

        List<PatchAdvisorFinding> findings = evaluate(snapshot(
                markers(
                        GboardPatchesFeatureAvailability.FEATURE_KEY_PRESS_EFFECTS,
                        GboardPatchesFeatureAvailability.FEATURE_CUSTOM_KEY_SOUNDS),
                prefs));

        assertEquals(1, findings.size());
        assertEquals(PatchAdvisorRule.Kind.SYNERGY, findings.get(0).getRule().getKind());
    }

    @Test
    public void highSeveritySortsBeforeMediumAndLow() {
        Map<String, Object> prefs = prefs();
        prefs.put(GboardSwiftKeySettings.PREF_KEY_ENABLED, true);
        prefs.put(GboardFrostedGlassSettings.PREF_KEY_ENABLED, true);
        prefs.put(GboardFrostedGlassSettings.PREF_KEY_TRANSPARENCY_MODE,
                GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        prefs.put(GboardFrostedGlassSettings.PREF_KEY_CUSTOM_OPACITY, 100);
        prefs.put(GboardLongPressQuickActionsSettings.PREF_KEY_ENABLED, true);
        prefs.put(GboardKeyEffectsSettings.PREF_EFFECTS_MASTER_ENABLED, true);

        List<PatchAdvisorFinding> findings = evaluate(snapshot(
                markers(
                        GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE,
                        GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS,
                        GboardPatchesFeatureAvailability.FEATURE_AMOLED_DARK,
                        GboardPatchesFeatureAvailability.FEATURE_LONG_PRESS_QUICK_ACTIONS,
                        GboardPatchesFeatureAvailability.FEATURE_CUSTOM_SYMBOLS,
                        GboardPatchesFeatureAvailability.FEATURE_KEY_PRESS_EFFECTS,
                        GboardPatchesFeatureAvailability.FEATURE_CUSTOM_KEY_SOUNDS),
                prefs));

        assertEquals(PatchAdvisorRule.Severity.HIGH, findings.get(0).getRule().getSeverity());
        assertEquals(PatchAdvisorRule.Severity.MEDIUM, findings.get(1).getRule().getSeverity());
        assertEquals(PatchAdvisorRule.Severity.LOW,
                findings.get(findings.size() - 1).getRule().getSeverity());
    }

    @Test
    public void dismissedRulesAreSuppressedUntilRequested() {
        Map<String, Object> prefs = prefs();
        prefs.put(GboardSwiftKeySettings.PREF_KEY_ENABLED, true);
        prefs.put(AtMentionStore.PREF_KEY_ENABLED, false);
        GboardPatchAdvisorSnapshot snapshot = snapshot(
                markers(
                        GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE,
                        AT_MENTION),
                prefs);
        Set<String> dismissed = new LinkedHashSet<String>(
                Collections.singletonList("missing.swiftkey_at_mention"));

        assertTrue(PatchAdvisorEvaluator.evaluate(snapshot, dismissed, false).isEmpty());
        List<PatchAdvisorFinding> visible =
                PatchAdvisorEvaluator.evaluate(snapshot, dismissed, true);
        assertEquals(1, visible.size());
        assertTrue(visible.get(0).isDismissed());
    }

    private static List<PatchAdvisorFinding> evaluate(GboardPatchAdvisorSnapshot snapshot) {
        return PatchAdvisorEvaluator.evaluate(
                snapshot, Collections.<String>emptySet(), false);
    }

    private static GboardPatchAdvisorSnapshot snapshot(Set<String> markers,
            Map<String, Object> prefs) {
        return new GboardPatchAdvisorSnapshot(markers, prefs, 33, true, false, false);
    }

    private static Map<String, Object> prefs() {
        return new LinkedHashMap<String, Object>();
    }

    private static Set<String> markers(String... markers) {
        return new LinkedHashSet<String>(Arrays.asList(markers));
    }
}
