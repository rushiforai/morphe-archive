package app.template.extension.phaseai.copilot;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.SettingStore;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

import org.junit.Before;
import org.junit.Test;

public class CopilotHooksTest {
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
        CopilotSettingsStatus.setInstalledForTests("telemetry", false);
        CopilotSettingsStatus.setInstalledForTests("updatePrompts", false);
        CopilotSettingsStatus.setInstalledForTests("developerTools", false);
        CopilotSettingsStatus.setInstalledForTests("googleSignIn", false);
        CopilotSettingsStatus.setInstalledForTests("skipOnboarding", false);
        CopilotSettingsStatus.setInstalledForTests("hideUpsells", false);
    }

    @Test
    public void telemetryGateRequiresSelectedPatchSavedSwitchAndUnpaused() {
        assertFalse(CopilotHooks.telemetryDisabled());
        CopilotSettingsStatus.setInstalledForTests("telemetry", true);
        assertTrue(CopilotHooks.telemetryDisabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
        assertFalse(CopilotHooks.telemetryDisabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(CopilotHooks.telemetryDisabled());
        PhaseAiSettings.setPaused(false);
        assertTrue(CopilotHooks.telemetryDisabled());
    }

    @Test
    public void developerSettingsGateIsControlledByPatchStatusAndSavedSwitch() {
        assertTrue(CopilotHooks.developerSettingsBlocked());
        CopilotSettingsStatus.setInstalledForTests("developerTools", true);
        assertTrue(CopilotHooks.developerSettingsBlocked());
        PhaseAiSettings.setBoolean(PhaseAiSettings.COPILOT_DEV_SETTINGS, true);
        assertFalse(CopilotHooks.developerSettingsBlocked());
        PhaseAiSettings.setPaused(true);
        assertTrue(CopilotHooks.developerSettingsBlocked());
    }

    @Test
    public void googleSignInHookOnlyHandlesGoogleTokenRequestsWhenSelected() {
        FakeRequest request = new FakeRequest(
                java.util.Collections.singletonList(new googleidFakeOption()));
        assertFalse(CopilotHooks.shouldHandleGoogleSignIn(request));
        CopilotSettingsStatus.setInstalledForTests("googleSignIn", true);
        assertTrue(CopilotHooks.shouldHandleGoogleSignIn(request));
        PhaseAiSettings.setBoolean(PhaseAiSettings.COPILOT_GOOGLE_MICROG_SIGNIN, false);
        assertFalse(CopilotHooks.shouldHandleGoogleSignIn(request));
        PhaseAiSettings.setBoolean(PhaseAiSettings.COPILOT_GOOGLE_MICROG_SIGNIN, true);
        assertFalse(CopilotHooks.shouldHandleGoogleSignIn(new Object()));
    }

    @Test
    public void onboardingAndUpsellGatesRequireSelectedPatchAndSavedSwitch() {
        assertFalse(CopilotHooks.skipOnboarding());
        assertFalse(CopilotHooks.upsellsHidden());
        CopilotSettingsStatus.setInstalledForTests("skipOnboarding", true);
        CopilotSettingsStatus.setInstalledForTests("hideUpsells", true);
        assertFalse(CopilotHooks.skipOnboarding());
        assertFalse(CopilotHooks.upsellsHidden());
        PhaseAiSettings.setBoolean(PhaseAiSettings.COPILOT_SKIP_ONBOARDING, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.COPILOT_HIDE_UPSELLS, true);
        assertTrue(CopilotHooks.skipOnboarding());
        assertTrue(CopilotHooks.upsellsHidden());
        PhaseAiSettings.setPaused(true);
        assertFalse(CopilotHooks.skipOnboarding());
        assertFalse(CopilotHooks.upsellsHidden());
    }

    private static final class FakeRequest {
        @SuppressWarnings("unused")
        private final java.util.List<Object> options;
        FakeRequest(java.util.List<Object> options) { this.options = options; }
    }

    private static final class googleidFakeOption {}

    @Test
    public void telemetrySubSwitchesSplitFamiliesAndHonorMasterAndPause() {
        CopilotSettingsStatus.setInstalledForTests("telemetry", true);
        assertTrue(CopilotHooks.telemetryUcsDisabled());
        assertTrue(CopilotHooks.telemetryDiagnosticsDisabled());
        assertTrue(CopilotHooks.telemetryAriaDisabled());
        assertTrue(CopilotHooks.telemetryAppCenterDisabled());
        assertTrue(CopilotHooks.telemetrySentryDisabled());
        assertTrue(CopilotHooks.telemetrySingularDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.COPILOT_TELEMETRY_DIAGNOSTICS, false);
        assertFalse(CopilotHooks.telemetryDiagnosticsDisabled());
        assertTrue(CopilotHooks.telemetryUcsDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.COPILOT_TELEMETRY_DIAGNOSTICS, true);
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
        assertFalse(CopilotHooks.telemetryUcsDisabled());
        assertFalse(CopilotHooks.telemetrySingularDisabled());

        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(CopilotHooks.telemetryAriaDisabled());
        assertFalse(CopilotHooks.telemetryAppCenterDisabled());
    }

    @Test
    public void updatePromptGateRequiresSelectedPatchSavedSwitchAndUnpaused() {
        assertFalse(CopilotHooks.updatePromptsDisabled());
        CopilotSettingsStatus.setInstalledForTests("updatePrompts", true);
        assertTrue(CopilotHooks.updatePromptsDisabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.COPILOT_UPDATE_PROMPTS, false);
        assertFalse(CopilotHooks.updatePromptsDisabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.COPILOT_UPDATE_PROMPTS, true);
        PhaseAiSettings.setPaused(true);
        assertFalse(CopilotHooks.updatePromptsDisabled());
    }
}
