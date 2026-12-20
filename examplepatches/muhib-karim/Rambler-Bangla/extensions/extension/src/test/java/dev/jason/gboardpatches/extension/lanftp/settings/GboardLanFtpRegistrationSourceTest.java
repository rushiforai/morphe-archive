package dev.jason.gboardpatches.extension.lanftp.settings;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardLanFtpRegistrationSourceTest {
    @Test public void featureIsRegisteredUnderClipboardAndSharing() throws Exception {
        String registry = read("src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesSettingsFeatureRegistry.java");
        String ftp = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/settings/GboardLanFtpSettingsFeature.java");
        assertTrue(registry.contains("new GboardLanFtpSettingsFeature(context)")); assertTrue(ftp.contains("ROOT_SECTION_CLIPBOARD_SHARING"));
    }
    @Test public void markerRegistryOrderAndDynamicProviderAuthorityAreDeclared() throws Exception {
        String availability = read("src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesFeatureAvailability.java");
        String registry = read("src/main/java/dev/jason/gboardpatches/extension/" + "settings/GboardPatchesSettingsFeatureRegistry.java");
        String provider = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpStatusProvider.java");
        assertTrue(availability.contains("dev.jason.gboardpatches.feature.lan_ftp_server"));
        int clipboard = registry.indexOf("new GboardClipboardSettingsFeature()"); int ftp = registry.indexOf("new GboardLanFtpSettingsFeature(context)");
        assertTrue(clipboard >= 0); assertTrue(clipboard < ftp);
        assertContainsAll(provider, "AUTHORITY_SUFFIX = \".lan_ftp_status\"", "context.getPackageName() + AUTHORITY_SUFFIX");
        assertFalse(provider.contains("BuildConfig.APPLICATION_ID"));
    }
    @Test public void transferSpeedCrossesThePrivateProcessStatusCodec() throws Exception {
        String codec = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpSessionBundleCodec.java");
        assertContainsAll(codec, "item.putLong(BYTES_PER_SECOND, session.bytesPerSecond())", "item.getLong(BYTES_PER_SECOND, 0L)");
    }
    @Test public void stalledTransferSchedulesARefreshThatExpiresTheDisplayedSpeed() throws Exception {
        String service = read("src/main/java/dev/jason/gboardpatches/extension/" + "lanftp/android/LanFtpService.java");
        assertContainsAll(service, "TRANSFER_SPEED_EXPIRY_REFRESH_MS = 2_100L", "mainHandler.removeCallbacks(transferSpeedExpiryRefresh)");
        assertContainsAll(service, "mainHandler.postDelayed(\n" + "                transferSpeedExpiryRefresh, " + "TRANSFER_SPEED_EXPIRY_REFRESH_MS)");
    }
    private static String read(String path) throws Exception {
        return new String(Files.readAllBytes(Path.of(path)), StandardCharsets.UTF_8).replace("\r\n", "\n");
    }
}
