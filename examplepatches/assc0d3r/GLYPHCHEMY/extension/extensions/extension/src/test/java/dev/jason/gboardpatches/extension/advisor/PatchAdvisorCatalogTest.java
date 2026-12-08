package dev.jason.gboardpatches.extension.advisor;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;

public final class PatchAdvisorCatalogTest {
    @Test
    public void ruleIdsAreUniqueAndResourcesAreSet() {
        Set<String> ids = new HashSet<String>();
        for (PatchAdvisorRule rule : PatchAdvisorCatalog.rules()) {
            assertTrue(rule.getId(), ids.add(rule.getId()));
            assertTrue(rule.getTitleRes() != 0);
            assertTrue(rule.getDetailRes() != 0);
            assertFalse(rule.getInvolvedMarkers().isEmpty());
            assertNotNull(rule.getKind());
            assertNotNull(rule.getSeverity());
        }
    }

    @Test
    public void reportContainsNoPreferenceValuesOrUserContent() {
        Map<String, Object> prefs = new LinkedHashMap<String, Object>();
        prefs.put(GboardFrostedGlassSettings.PREF_KEY_ENABLED, true);
        prefs.put(GboardFrostedGlassSettings.PREF_KEY_TRANSPARENCY_MODE,
                GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM);
        prefs.put(GboardFrostedGlassSettings.PREF_KEY_CUSTOM_OPACITY, 99);
        prefs.put("secret_user_value", "private text that must never be exported");
        GboardPatchAdvisorSnapshot snapshot = new GboardPatchAdvisorSnapshot(
                new LinkedHashSet<String>(java.util.Arrays.asList(
                        GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS,
                        GboardPatchesFeatureAvailability.FEATURE_AMOLED_DARK)),
                prefs, 33, true, false, false);
        List<PatchAdvisorFinding> findings = PatchAdvisorEvaluator.evaluate(
                snapshot, Collections.<String>emptySet(), true);

        String report = GboardPatchAdvisorReportExporter.render(
                "com.google.android.inputmethod.latin",
                "18.8.1",
                188010000L,
                "1.0.66",
                snapshot,
                findings);

        assertTrue(report.contains("conflict.frosted_glass_amoled"));
        assertFalse(report.contains("private text"));
        assertFalse(report.contains("pref_frosted_glass_custom_opacity"));
        assertFalse(report.contains("99"));
    }
}
