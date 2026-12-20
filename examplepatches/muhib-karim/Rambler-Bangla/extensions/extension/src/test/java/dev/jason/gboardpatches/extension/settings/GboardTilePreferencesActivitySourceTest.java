package dev.jason.gboardpatches.extension.settings;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardTilePreferencesActivitySourceTest {
    @Test public void genericTilePreferencesActivityDispatchesFromServiceMetadata() throws Exception {
        String activitySource = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/settings/" + "GboardTilePreferencesActivity.java")), StandardCharsets.UTF_8);
        assertContainsAll(activitySource, "extends Activity", "Intent.EXTRA_COMPONENT_NAME", "getServiceInfo(", "META_DATA_NAVIGATION_PATH");
        assertContainsAll(activitySource, "EXTRA_NAVIGATION_PATH", "startActivity(", "finish();");
        assertContainsNone(activitySource, "WebClipboard", "LanFtp");
    }
}
