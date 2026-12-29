package app.template.extension.phaseai.sider;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import app.template.extension.phaseai.PhaseAiSettings;
import app.template.extension.phaseai.SettingStore;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.Before;
import org.junit.Test;

public class SiderHooksTest {
    private final FakeStore store = new FakeStore();

    @Before
    public void setUp() {
        PhaseAiSettings.init(store);
        PhaseAiSettings.reset();
        for (String status : new String[]{"telemetry", "firebaseAnalytics", "awsAnalytics", "push", "promotions"}) {
            SiderSettingsStatus.setInstalledForTests(status, false);
        }
    }

    @Test
    public void promotionsModeReadsStringOnceAndHonorsPause() {
        assertFalse(SiderHooks.promotionsSuppressed());
        SiderSettingsStatus.setInstalledForTests("promotions", true);

        assertTrue(SiderHooks.promotionsSuppressed()); // AUTO default
        PhaseAiSettings.setString(PhaseAiSettings.PROMOTIONS_MODE, "ON");
        assertTrue(SiderHooks.promotionsSuppressed());
        PhaseAiSettings.setString(PhaseAiSettings.PROMOTIONS_MODE, "AUTO");
        assertTrue(SiderHooks.promotionsSuppressed());
        PhaseAiSettings.setString(PhaseAiSettings.PROMOTIONS_MODE, "OFF");
        assertFalse(SiderHooks.promotionsSuppressed());
        PhaseAiSettings.setString(PhaseAiSettings.PROMOTIONS_MODE, "ON");
        PhaseAiSettings.setPaused(true);
        assertFalse(SiderHooks.promotionsSuppressed());
    }

    @Test
    public void onlyProfileSettingsTabsMatchTheFabRoute() {
        assertTrue(SiderHooks.isSettingsRouteName("a8d"));
        assertTrue(SiderHooks.isSettingsRouteName("h5d"));
        assertFalse(SiderHooks.isSettingsRouteName("home"));
        SiderHooks.onTab(null);
        assertFalse(SiderHooks.settingsRouteVisible());
    }

    @Test
    public void analyticsAndTrackerGatesRequireStatus() {
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, true);
        assertFalse(SiderHooks.telemetryDisabled());
        assertFalse(SiderHooks.awsAnalyticsDisabled());
        assertFalse(SiderHooks.firebaseAnalyticsDisabled());
        assertFalse(SiderHooks.pushDisabled());

        SiderSettingsStatus.setInstalledForTests("telemetry", true);
        SiderSettingsStatus.setInstalledForTests("awsAnalytics", true);
        SiderSettingsStatus.setInstalledForTests("firebaseAnalytics", true);
        SiderSettingsStatus.setInstalledForTests("push", true);
        assertTrue(SiderHooks.telemetryDisabled());
        assertTrue(SiderHooks.awsAnalyticsDisabled());
        assertTrue(SiderHooks.firebaseAnalyticsDisabled());
        assertTrue(SiderHooks.pushDisabled());
        PhaseAiSettings.setBoolean(PhaseAiSettings.TELEMETRY, false);
        assertFalse(SiderHooks.telemetryDisabled());
    }

    private static final class FakeStore implements SettingStore {
        private final Map<String, Boolean> booleans = new HashMap<>();
        private final Map<String, String> strings = new HashMap<>();

        @Override public boolean getBoolean(String key, boolean fallback) {
            return booleans.getOrDefault(key, fallback);
        }

        @Override public String getString(String key, String fallback) {
            return strings.getOrDefault(key, fallback);
        }

        @Override public void putBoolean(String key, boolean value) {
            booleans.put(key, value);
        }

        @Override public void putString(String key, String value) {
            strings.put(key, value);
        }

        @Override public void putAll(Map<String, Boolean> booleanValues, Map<String, String> stringValues) {
            booleans.putAll(booleanValues);
            strings.putAll(stringValues);
        }

        @Override public void remove(String key) {
            booleans.remove(key);
            strings.remove(key);
        }

        @Override public Set<String> keys() {
            Set<String> keys = new HashSet<>(booleans.keySet());
            keys.addAll(strings.keySet());
            return keys;
        }

        @Override public void clear() {
            booleans.clear();
            strings.clear();
        }
    }
}
