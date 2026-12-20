package dev.jason.gboardpatches.extension.settings;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.*;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardPatchesSettingsActivityToggleSourceTest {
    @Test public void toggleRowsHidePlatformTrueFalseLabels() throws Exception {
        String source = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardPatchesSettingsActivity.java")), StandardCharsets.UTF_8);
        String method = extractMethod(source, "private View createToggleRow("); assertTrue(method.contains("switchView.setShowText(false);"));
    }
}
