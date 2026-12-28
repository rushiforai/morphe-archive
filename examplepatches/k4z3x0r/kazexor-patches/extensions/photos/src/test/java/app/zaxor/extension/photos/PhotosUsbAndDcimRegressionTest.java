package app.zaxor.extension.photos;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashSet;

import static org.junit.Assert.*;

public class PhotosUsbAndDcimRegressionTest {

    @Before
    public void setUp() {
        PhotosSettings.resetForTesting(new PhotosExtensionLogicTest.InMemoryPrefs());
        for (PhotosPatchFeature f : PhotosPatchFeature.values()) {
            PhotosSettings.markApplied(f.id);
        }
    }

    @Test
    public void usbScanNeverTouchesNoMediaOrSaf() throws IOException {
        // The bridge is Activity UI, so guard the wiring at source level.
        String src = new String(Files.readAllBytes(Paths.get(
                "src/main/java/app/zaxor/extension/photos/PhotosExternalVolumeBridge.java")), StandardCharsets.UTF_8);
        assertFalse(src.contains("launchSafPickNoMediaTree"));
        assertFalse(src.contains("DocumentsContract"));
    }

    @Test
    public void usbScanListsOnlyRemovableVolumes() {
        assertEquals(Arrays.asList("1a2b-3c4d"), PhotosExternalVolumeBridge.removableVolumeNames(
                new LinkedHashSet<>(Arrays.asList("external_primary", "external", "internal", "1a2b-3c4d"))));
    }

    @Test
    public void accurateClassificationKeepsRealCameraAsCamera() {
        PhotosSettings.setFeatureToggledOn(PhotosPatchFeature.FIX_DCIM_CLASSIFICATION, true);
        assertEquals(1, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Camera/IMG_1.jpg"));
        assertEquals(0, PhotosHooks.cameraFolderDecision("/storage/emulated/0/DCIM/Screenshots/a.png"));
        assertEquals(1, PhotosHooks.cameraFolderDecision(
                "/storage/0000000000000000000000000000CAFEF00D2019/Camera/PXL_1.jpg"));
        assertEquals(0, PhotosHooks.cameraFolderDecision(
                "/storage/0000000000000000000000000000CAFEF00D2019/CameraRaw/PXL_1.dng"));
    }
}
