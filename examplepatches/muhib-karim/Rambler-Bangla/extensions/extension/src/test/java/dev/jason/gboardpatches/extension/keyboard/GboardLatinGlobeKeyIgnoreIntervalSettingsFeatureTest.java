package dev.jason.gboardpatches.extension.keyboard;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import org.junit.*;
import java.lang.reflect.Method;
import java.util.List;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
public final class GboardLatinGlobeKeyIgnoreIntervalSettingsFeatureTest {
    @Test public void intervalPreviewUsesPatchedAssetVideos() throws Exception {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardLatinGlobeKeyIgnoreIntervalSettings.ensureDefaults(preferences);
        TestHost host = new TestHost(preferences);
        GboardPatchesSettingsContract.Screen screen = new GboardLatinGlobeKeyIgnoreIntervalSettingsFeature(null).buildScreen(host);
        GboardPatchesSettingsContract.SelectorRow intervalRow = null;
        for (GboardPatchesSettingsContract.Row row : screen.getRows()) {
            if (row instanceof GboardPatchesSettingsContract.SelectorRow selectorRow && "Ignore delay".contentEquals(selectorRow.getTitle())) {
                intervalRow = selectorRow; break;
            }
        }
        assertNotNull("Missing ignore delay row", intervalRow); GboardPatchesSettingsContract.PreviewSpec previewSpec = intervalRow.getPreviewSpec();
        assertNotNull("Missing interval preview", previewSpec); List<GboardPatchesSettingsContract.PreviewMedia> mediaItems = previewSpec.getMediaItems();
        assertEquals(2, mediaItems.size());
        assertEquals("settings-previews/keyboard/gboard_latin_globe_key_ignore_interval_default.mp4", assetPath(mediaItems.get(0)));
        assertEquals("settings-previews/keyboard/gboard_latin_globe_key_ignore_interval_patched.mp4", assetPath(mediaItems.get(1)));
    }
    private static String assetPath(GboardPatchesSettingsContract.PreviewMedia previewMedia) throws Exception {
        Method method = previewMedia.getClass().getMethod("getAssetPath"); Object value = method.invoke(previewMedia);
        return value == null ? null : value.toString();
    }
}
