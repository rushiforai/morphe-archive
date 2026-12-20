package dev.jason.gboardpatches.extension.lanftp.android;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class LanFtpAllFilesAccessSourceTest {
    @Test public void permissionsAreCheckedAtStartupWithoutPeriodicRuntimeRevalidation() throws Exception {
        String access = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpAllFilesAccess.java");
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        String controller = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpServerController.java");
        assertContainsAll(access, "Build.VERSION.SDK_INT < Build.VERSION_CODES.R", "return false;", "Environment.isExternalStorageManager()");
        assertContainsAll(service, "!LanFtpAllFilesAccess.isGranted(appContext)", "!LanFtpAllFilesAccess.isGranted(this)");
        assertContainsNone(service, "SHARED_STORAGE_ACCESS_CHECK_INTERVAL_MS", "nextRootAccessCheckIntervalMs()", "scheduleImmediateRootAccessCheck()");
        assertContainsNone(service, "hasCurrentRootAccess()");
        assertContainsAll(service, "mainHandler.postDelayed(idleCheck, IDLE_TIMEOUT_CHECK_INTERVAL_MS)", "mainHandler.removeCallbacks(idleCheck);");
        assertContainsAll(controller, "boolean localNetworkAccess = runtime.active || hasLocalNetworkAccess();");
        assertContainsAll(controller, "boolean allFilesAccess = runtime.active || hasAllFilesAccess();");
    }
    private static String read(String path) throws Exception { return new String(Files.readAllBytes(Path.of(path)), StandardCharsets.UTF_8); }
}
