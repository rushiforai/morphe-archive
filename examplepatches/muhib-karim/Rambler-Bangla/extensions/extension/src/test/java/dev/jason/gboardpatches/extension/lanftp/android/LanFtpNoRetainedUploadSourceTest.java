package dev.jason.gboardpatches.extension.lanftp.android;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpNoRetainedUploadSourceTest {
    @Test public void retainedUploadScanningAndManagementAreAbsent() throws Exception {
        Path main = Path.of("src/main/java/dev/jason/gboardpatches/extension/lanftp");
        assertFalse(Files.exists(main.resolve("android/LanFtpPartialCleanup.java")));
        assertFalse(Files.exists(main.resolve("android/LanFtpRetainedPartialStatusCache.java")));
        assertFalse(Files.exists(main.resolve("android/LanFtpStorageGate.java")));
        assertFalse(Files.exists(main.resolve("runtime/fs/LanFtpRetainedPartialSummary.java")));
        assertFalse(Files.exists(main.resolve("runtime/fs/LanFtpTraversalSession.java")));
        assertFalse(Files.exists(main.resolve("runtime/fs/LanFtpTraversalListing.java")));
        String service = new String(Files.readAllBytes(main.resolve("android/LanFtpService.java")), StandardCharsets.UTF_8);
        String provider = new String(Files.readAllBytes(main.resolve("android/LanFtpStatusProvider.java")), StandardCharsets.UTF_8);
        String settings = new String(Files.readAllBytes(main.resolve("settings/GboardLanFtpSettingsFeature.java")), StandardCharsets.UTF_8);
        String serviceCommand = new String(Files.readAllBytes(main.resolve("android/LanFtpServiceCommand.java")), StandardCharsets.UTF_8);
        String documentStore = new String(Files.readAllBytes(main.resolve("runtime/fs/LanFtpDocumentStore.java")), StandardCharsets.UTF_8);
        assertContainsNone(service, "retainedPartial", "cleanupAllPartials"); assertContainsNone(provider, "CLEAR_PARTIAL", "RETAINED_PARTIAL");
        assertContainsNone(settings, "Retained partial uploads", "clearRetainedPartials");
        assertContainsNone(serviceCommand, "metadataAuthKey", "credentialGeneration"); assertFalse(documentStore.contains("openTraversal"));
    }
}
