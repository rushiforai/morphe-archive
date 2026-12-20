package dev.jason.gboardpatches.extension.lanftp.settings;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import android.content.Context;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
/** Exercises the same controller-backed render path used by the patched settings activity. */
@RunWith(RobolectricTestRunner.class) public final class GboardLanFtpSettingsRuntimeTest {
    @Test public void controllerBackedPageDoesNotFallBackToFtpSettingsUnavailable() {
        Context context = RuntimeEnvironment.getApplication(); GboardLanFtpSettingsFeature feature = new GboardLanFtpSettingsFeature(context);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(new TestHost(context));
        assertTrue(screen.getStatusBlocks().stream().noneMatch(block -> "FTP settings unavailable".contentEquals(block.getTitle()) || "無法使用 FTP 設定".contentEquals(block.getTitle())));
        assertTrue(screen.getRows().stream().anyMatch(row -> "Enabled".contentEquals(row.getTitle()) || "啟用".contentEquals(row.getTitle())));
    }
}
