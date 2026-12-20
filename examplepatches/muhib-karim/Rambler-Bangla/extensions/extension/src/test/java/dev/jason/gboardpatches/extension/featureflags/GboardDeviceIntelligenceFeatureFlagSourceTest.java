package dev.jason.gboardpatches.extension.featureflags;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardDeviceIntelligenceFeatureFlagSourceTest {
    @Test public void runtimeMapsEnableDeviceIntelligenceToDedicatedFeatureMarker() throws Exception {
        String runtimeSource = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/" + "featureflags/GboardFeatureFlagsRuntime.java")), StandardCharsets.UTF_8);
        String availabilitySource = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesFeatureAvailability.java")), StandardCharsets.UTF_8);
        assertContainsAll(runtimeSource, "FLAG_DEVICE_INTELLIGENCE", "\"enable_device_intelligence\"", "FEATURE_DEVICE_INTELLIGENCE");
        assertContainsAll(availabilitySource, "FEATURE_DEVICE_INTELLIGENCE", "dev.jason.gboardpatches.feature.device_intelligence");
    }
}
