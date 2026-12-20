package dev.jason.gboardpatches.extension.lanftp.android;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import org.junit.*;
import static org.junit.Assert.*;
public final class LanFtpRuntimeEventArchitectureSourceTest {
    @Test public void runtimeUsesVisibleOnlyCrossProcessEventsWithoutFixedPolling() throws Exception {
        Path main = Path.of("src/main/java/dev/jason/gboardpatches/extension");
        String publisher = read(main.resolve("lanftp/android/LanFtpRuntimeEventPublisher.java"));
        String observer = read(main.resolve("lanftp/android/LanFtpRuntimeObserver.java"));
        String service = read(main.resolve("lanftp/android/LanFtpService.java"));
        String feature = read(main.resolve("lanftp/settings/GboardLanFtpSettingsFeature.java"));
        String contract = read(main.resolve("settings/GboardPatchesSettingsContract.java"));
        String activity = read(main.resolve("settings/GboardPatchesSettingsActivity.java")); assertContainsAll(publisher, "notifyChange(", "progressUri(");
        assertContainsAll(observer, "registerContentObserver(", "unregisterContentObserver(", "handler.removeCallbacks(");
        assertContainsAll(observer, "PROGRESS_REFRESH_MIN_INTERVAL_MS = 1_000L");
        assertContainsAll(service, "LanFtpRuntimeStatus.stopping()", "publishRunningStateLocked(true)", "publishRunningStateLocked(false)");
        assertContainsAll(feature, "public void onVisible(", "public void onHidden(", "LanFtpRuntimeObserver");
        assertContainsNone(feature, "STATUS_REFRESH_INTERVAL_MS", "RefreshPolicy.liveStatusOnly(");
        assertContainsAll(contract, "default void onVisible(FeatureHost host)", "default void onHidden(FeatureHost host)");
        assertTrue(activity.contains("syncVisibleFeatureLifecycle()")); assertFalse(activity.contains("requestVisibleFeatureRefresh("));
    }
    private static String read(Path path) throws Exception { return new String(Files.readAllBytes(path), StandardCharsets.UTF_8).replace("\r\n", "\n"); }
}
