package dev.jason.gboardpatches.extension.advancedvoice;
import org.junit.*;
import static org.junit.Assert.*;
public final class GboardS3AirplaneModePolicyTest {
    @Test public void overridesOnlyInAirplaneModeWithAUsableNetwork() {
        for (String usable : new String[] {
            "METERED", "NON_METERED", "PROXIED"
        }) { assertTrue(usable, GboardS3AirplaneModePolicy.shouldOverride(false, true, usable)); }
        for (String unusable : new String[] {
            "UNKNOWN", "NO_CONNECTION", "CONNECTION_UNKNOWN", "", "OTHER", null
        }) { assertFalse(String.valueOf(unusable), GboardS3AirplaneModePolicy.shouldOverride(false, true, unusable)); }
        assertFalse("not in airplane mode", GboardS3AirplaneModePolicy.shouldOverride(false, false, "NON_METERED"));
        assertFalse("stock already allowed S3", GboardS3AirplaneModePolicy.shouldOverride(true, true, "NON_METERED"));
    }
}
