package dev.jason.gboardpatches.extension.lanftp.android;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpPasswordRevisionSourceTest {
    @Test public void revisionCrossesEveryProcessAndControllerBoundary() throws Exception {
        String preferences = read("lanftp/config/LanFtpPreferences.java"); String command = read("lanftp/android/LanFtpServiceCommand.java");
        String service = read("lanftp/android/LanFtpService.java"); String status = read("lanftp/android/LanFtpRuntimeStatus.java");
        String provider = read("lanftp/android/LanFtpStatusProvider.java"); String controller = read("lanftp/android/LanFtpServerController.java");
        assertTrue(preferences.contains("PREF_KEY_PASSWORD_REVISION")); assertTrue(command.contains("EXTRA_PASSWORD_REVISION"));
        assertTrue(service.contains("activePasswordRevision = command.passwordRevision()")); assertTrue(status.contains("passwordRevision"));
        assertTrue(provider.contains("KEY_PASSWORD_REVISION")); assertTrue(controller.contains("KEY_PASSWORD_REVISION"));
    }
    private static String read(String relativePath) throws Exception {
        return new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/").resolve(relativePath)), StandardCharsets.UTF_8);
    }
}
