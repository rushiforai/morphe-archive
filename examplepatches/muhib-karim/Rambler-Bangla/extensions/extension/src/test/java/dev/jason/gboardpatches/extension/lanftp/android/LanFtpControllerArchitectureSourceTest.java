package dev.jason.gboardpatches.extension.lanftp.android;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpControllerArchitectureSourceTest {
    @Test public void settingsTileAndNotificationUseOnlyTheControllerSeam() throws Exception {
        String settings = read("lanftp/settings/GboardLanFtpSettingsFeature.java"); String tile = read("lanftp/android/LanFtpTileService.java");
        String notification = read("lanftp/android/LanFtpNotificationController.java");
        for (String caller : new String[]{
            settings, tile, notification
        }) {
            assertTrue(caller.contains("LanFtpServerController")); assertFalse(caller.contains("LanFtpPreferences"));
            assertFalse(caller.contains("LanFtpStatusProvider")); assertFalse(caller.contains("LanFtpServiceCommand"));
            assertFalse(caller.contains("LanFtpEngine"));
        }
        assertContainsAll(settings, "settings.withControlPort(value)", "controller.applyConfig(");
    }
    private static String read(String relativePath) throws Exception {
        return new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/").resolve(relativePath)), StandardCharsets.UTF_8);
    }
}
