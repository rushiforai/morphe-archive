package app.template.extension.phaseai.wildlife;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.SettingStore;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;

public class WildlifeHooksTest {
    private static class FakeStore implements SettingStore {
        private final Map<String, Boolean> booleans = new HashMap<>();
        private final Map<String, String> strings = new HashMap<>();

        @Override public boolean getBoolean(String key, boolean fallback) {
            Boolean value = booleans.get(key);
            return value == null ? fallback : value;
        }
        @Override public void putBoolean(String key, boolean value) { booleans.put(key, value); }
        @Override public String getString(String key, String fallback) {
            String value = strings.get(key);
            return value == null ? fallback : value;
        }
        @Override public void putString(String key, String value) { strings.put(key, value); }
        @Override public void clear() { booleans.clear(); strings.clear(); }
        @Override public void putAll(Map<String, Boolean> booleanValues, Map<String, String> stringValues) {}
        @Override public void remove(String key) {}
        @Override public Set<String> keys() { return Collections.emptySet(); }
    }

    @Before
    public void setUp() {
        PhaseAiSettings.init(new FakeStore());
        PhaseAiSettings.reset();
        WildlifeSettingsStatus.setInstalledForTests("telemetry", false);
        WildlifeSettingsStatus.setInstalledForTests("compatibility", false);
        WildlifeSettingsStatus.setInstalledForTests("eligibilityUi", false);
    }

    @Test
    public void telemetryGateRequiresSelectedPatchSavedSwitchAndUnpaused() {
        assertFalse(WildlifeHooks.telemetryDisabled());
        WildlifeSettingsStatus.setInstalledForTests("telemetry", true);
        assertTrue(WildlifeHooks.telemetryDisabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
        assertFalse(WildlifeHooks.telemetryDisabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(WildlifeHooks.telemetryDisabled());
        PhaseAiSettings.setPaused(false);
        assertTrue(WildlifeHooks.telemetryDisabled());
    }

    @Test
    public void noopFutureImplementsTheAppTaskInterfaceAndIsAlreadyDone() throws Exception {
        Object future = WildlifeHooks.noopFuture();
        assertNotNull(future);
        Class<?> jpo = Class.forName("jpo");
        assertTrue(jpo.isInstance(future));
        assertTrue((Boolean) jpo.getMethod("isDone").invoke(future));
        assertFalse((Boolean) jpo.getMethod("isCancelled").invoke(future));
        assertTrue((Boolean) jpo.getMethod("cancel", boolean.class).invoke(future, true));
        assertNull(jpo.getMethod("get").invoke(future));
        jpo.getMethod("c", Runnable.class, java.util.concurrent.Executor.class)
                .invoke(future, (Runnable) () -> { throw new AssertionError("noop task ran callback"); },
                        (java.util.concurrent.Executor) Runnable::run);
        assertTrue(future.toString().contains("MorpheNoopFuture"));
    }

    @Test
    public void telemetrySubSwitchesSplitFamiliesAndHonorPauseAndMaster() {
        WildlifeSettingsStatus.setInstalledForTests("telemetry", true);
        assertTrue(WildlifeHooks.telemetryCobaltDisabled());
        assertTrue(WildlifeHooks.telemetryWestworldDisabled());
        assertTrue(WildlifeHooks.telemetryPrimesDisabled());
        assertTrue(WildlifeHooks.telemetryOneGoogleDisabled());
        assertTrue(WildlifeHooks.telemetryClearcutDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.WILDLIFE_TELEMETRY_COBALT, false);
        assertFalse(WildlifeHooks.telemetryCobaltDisabled());
        assertTrue(WildlifeHooks.telemetryWestworldDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.WILDLIFE_TELEMETRY_COBALT, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
        assertFalse(WildlifeHooks.telemetryCobaltDisabled());
        assertFalse(WildlifeHooks.telemetryWestworldDisabled());
        assertFalse(WildlifeHooks.telemetryPrimesDisabled());
        assertFalse(WildlifeHooks.telemetryOneGoogleDisabled());
        assertFalse(WildlifeHooks.telemetryClearcutDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(WildlifeHooks.telemetryCobaltDisabled());
        assertFalse(WildlifeHooks.telemetryClearcutDisabled());
    }

    @Test
    public void compatibilityGatesRequireSelectedPatchSavedSwitchAndUnpaused() {
        assertFalse(WildlifeHooks.mobileNetworkAllowed());
        assertFalse(WildlifeHooks.widerIpEnabled());
        assertFalse(WildlifeHooks.telemetryCobaltDisabled());

        WildlifeSettingsStatus.setInstalledForTests("compatibility", true);
        assertTrue(WildlifeHooks.mobileNetworkAllowed());
        assertFalse(WildlifeHooks.telemetryCobaltDisabled());
        assertFalse(WildlifeHooks.widerIpEnabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.WILDLIFE_MOBILE_NETWORK, false);
        assertFalse(WildlifeHooks.mobileNetworkAllowed());
        PhaseAiSettings.setBoolean(PhaseAiSettings.WILDLIFE_WIDER_IP, true);
        assertTrue(WildlifeHooks.widerIpEnabled());
        PhaseAiSettings.setPaused(true);
        assertFalse(WildlifeHooks.widerIpEnabled());
    }

    @Test
    public void eligibilityUiGateRequiresSelectedPatchAndSavedSwitch() {
        assertFalse(WildlifeHooks.eligibilityUiOverride());
        WildlifeSettingsStatus.setInstalledForTests("eligibilityUi", true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.WILDLIFE_ELIGIBILITY_UI, true);
        assertTrue(WildlifeHooks.eligibilityUiOverride());
        PhaseAiSettings.setBoolean(PhaseAiSettings.WILDLIFE_ELIGIBILITY_UI, false);
        assertFalse(WildlifeHooks.eligibilityUiOverride());
        PhaseAiSettings.setBoolean(PhaseAiSettings.WILDLIFE_ELIGIBILITY_UI, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(WildlifeHooks.eligibilityUiOverride());
    }

    @Test
    public void compatibilityFallbacksReturnSafeObjectsOnlyWhenEnabled() {
        assertNull(WildlifeHooks.advancedVpnAlwaysOnFallback());
        assertNull(WildlifeHooks.advancedVpnQueryFallbackTask());
        assertFalse(WildlifeHooks.openSystemVpnSettingsFallback(null, null));
        assertFalse(WildlifeHooks.telemetryCobaltDisabled());

        WildlifeSettingsStatus.setInstalledForTests("compatibility", true);
        assertNotNull(WildlifeHooks.advancedVpnAlwaysOnFallback());
        assertTrue(WildlifeHooks.mobileNetworkAllowed());
        assertFalse(WildlifeHooks.openSystemVpnSettingsFallback(null, null));

        PhaseAiSettings.setBoolean(PhaseAiSettings.WILDLIFE_FALLBACK_SETTINGS, false);
        assertNull(WildlifeHooks.advancedVpnAlwaysOnFallback());
        assertNull(WildlifeHooks.advancedVpnQueryFallbackTask());
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownStatusNameRejected() {
        WildlifeSettingsStatus.setInstalledForTests("unknown", true);
    }
}
