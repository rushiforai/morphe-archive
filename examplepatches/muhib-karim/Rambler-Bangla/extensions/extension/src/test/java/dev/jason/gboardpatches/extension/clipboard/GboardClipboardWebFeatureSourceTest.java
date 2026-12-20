package dev.jason.gboardpatches.extension.clipboard;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardClipboardWebFeatureSourceTest {
    @Test public void featureAvailabilityExposesDedicatedWebClipboardMarkerAndOrGate() throws Exception {
        String availabilitySource = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesFeatureAvailability.java")), StandardCharsets.UTF_8);
        assertContainsAll(availabilitySource, "FEATURE_WEB_CLIPBOARD", "public static boolean hasAnyFeature");
    }
    @Test public void clipboardRootFeatureUsesFamilyOrGateAndWebClipboardSubpage() throws Exception {
        String clipboardFeatureSource = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/clipboard/settings/" + "GboardClipboardSettingsFeature.java")), StandardCharsets.UTF_8);
        assertContainsAll(clipboardFeatureSource, "FEATURE_CLIPBOARD_ENHANCEMENTS", "FEATURE_WEB_CLIPBOARD", "hasAnyFeature(");
        assertContainsAll(clipboardFeatureSource, "GboardWebClipboardSettingsFeature");
        assertContainsAll(clipboardFeatureSource, "GboardPatchesSettingsContract.openFeature(host, webClipboardFeature)");
        assertFalse("Web Clipboard rows should stay behind a dedicated subpage entry", clipboardFeatureSource.contains("rows.addAll(webClipboardFeature.buildScreen("));
    }
    @Test public void settingsRegistryKeepsSingleClipboardRootEntry() throws Exception {
        String registrySource = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsFeatureRegistry.java")), StandardCharsets.UTF_8);
        assertTrue(registrySource.contains("new GboardClipboardSettingsFeature()"));
        assertFalse("Web Clipboard should not be registered as a second root feature", registrySource.contains("new GboardWebClipboardSettingsFeature()"));
    }
}
