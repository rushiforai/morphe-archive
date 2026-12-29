package app.morphe.extension.swiftkey.mods.settings;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class FlowSensitivityTest {
    @Test
    public void settingScalesThresholdAndCanReturnToStock() {
        var preferences = ModSettings.preferences(RuntimeEnvironment.getApplication());
        try {
            assertEquals(100f, ModSettings.flowThreshold(100f), 0f);
            preferences.edit().putBoolean(ModSettings.FLOW_HIGH_SENSITIVITY, true).apply();
            assertEquals(70f, ModSettings.flowThreshold(100f), 0.001f);
            preferences.edit().remove(ModSettings.FLOW_HIGH_SENSITIVITY).apply();
            assertEquals(100f, ModSettings.flowThreshold(100f), 0f);
        } finally {
            preferences.edit().remove(ModSettings.FLOW_HIGH_SENSITIVITY).apply();
        }
    }
}
