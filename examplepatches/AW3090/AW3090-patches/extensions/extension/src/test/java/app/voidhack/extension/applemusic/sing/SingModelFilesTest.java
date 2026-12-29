package app.voidhack.extension.applemusic.sing;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class SingModelFilesTest {
    @Rule public TemporaryFolder storage = new TemporaryFolder();

    @Test
    public void missingModelAndUnavailableStorageRequireSetup() {
        assertFalse(SingModelFiles.hasInstalledModel(null));
        assertFalse(SingModelFiles.hasInstalledModel(storage.getRoot()));
    }

    @Test
    public void onlyTheCompleteFileAtTheExistingInstallPathSkipsSetup() throws IOException {
        File directory = storage.newFolder("voidhack-sing");
        File model = new File(directory, "UVR_MDXNET_1_9703.onnx");
        try (RandomAccessFile file = new RandomAccessFile(model, "rw")) {
            file.setLength(29_704_435L);
            assertFalse(SingModelFiles.hasInstalledModel(storage.getRoot()));
            file.setLength(29_704_436L);
            assertTrue(SingModelFiles.hasInstalledModel(storage.getRoot()));
            file.setLength(29_704_437L);
            assertFalse(SingModelFiles.hasInstalledModel(storage.getRoot()));
        }
    }

    @Test
    public void directoryAtModelPathRequiresSetup() throws IOException {
        storage.newFolder("voidhack-sing", "UVR_MDXNET_1_9703.onnx");
        assertFalse(SingModelFiles.hasInstalledModel(storage.getRoot()));
    }
}
