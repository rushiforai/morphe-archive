package dev.electroundead.gboardvoice;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import org.junit.Test;
import static org.junit.Assert.*;

public class SharedFolderLookupTest {
    private static void writeBytes(File f, int size) throws Exception {
        File p = f.getParentFile();
        if (p != null) p.mkdirs();
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write(new byte[size]);
        }
    }

    @Test
    public void findsModelExactAndCaseInsensitiveAcrossCandidateDirs() throws Exception {
        File root = Files.createTempDirectory("gigaam-shared-test").toFile();
        try {
            File modelsSub = new File(root, "models");
            File lowerModel = new File(modelsSub, "gigaam-dev-q8_0.gguf");
            writeBytes(lowerModel, 256);

            File[] dirs = {root, new File(root, "gigaam-dev"), modelsSub};
            File found = VoiceModelManager.findFileInDirs(dirs, VoiceModelManager.FILE_DEFAULT, 100);
            assertNotNull("Expected case-insensitive match in models subdir", found);
            assertEquals(lowerModel.getCanonicalPath(), found.getCanonicalPath());

            // Undersized file must be rejected.
            assertNull(VoiceModelManager.findFileInDirs(dirs, VoiceModelManager.FILE_DEFAULT, 1024));
        } finally {
            deleteRec(root);
        }
    }

    @Test
    public void findsTinyAsrFilesInBothSubdirAndSharedRoot() throws Exception {
        File gigaRoot = Files.createTempDirectory("gigaam-tiny-test").toFile();
        try {
            File tinySub = new File(gigaRoot, "tinyasr");
            File rootTzf = new File(gigaRoot, "en-ru-uk.tzf");
            File rootVad = new File(gigaRoot, "Silero_VAD.ONNX");
            writeBytes(rootTzf, 512);
            writeBytes(rootVad, 512);

            File[] dirs = {tinySub, gigaRoot, new File(gigaRoot, "models")};
            assertEquals(
                    rootTzf.getCanonicalPath(),
                    VoiceModelManager.findFileInDirs(dirs, "en-ru-uk.tzf", 100).getCanonicalPath());
            assertEquals(
                    rootVad.getCanonicalPath(),
                    VoiceModelManager.findFileInDirs(dirs, TinyAsrModelManager.VAD_FILE_NAME, 100).getCanonicalPath());
        } finally {
            deleteRec(gigaRoot);
        }
    }

    @Test
    public void findsAnyYdicInSharedFolder() throws Exception {
        File gigaRoot = Files.createTempDirectory("gigaam-ydic-test").toFile();
        try {
            File customYdic = new File(gigaRoot, "custom_ru.ydic");
            writeBytes(customYdic, 128);

            File[] dirs = {gigaRoot, new File(gigaRoot, "yandex_dict")};
            File found = VoiceModelManager.findFirstByExtensionInDirs(dirs, ".ydic", 33L);
            assertNotNull(found);
            assertEquals(customYdic.getCanonicalPath(), found.getCanonicalPath());
        } finally {
            deleteRec(gigaRoot);
        }
    }

    private static void deleteRec(File f) {
        if (f == null || !f.exists()) return;
        File[] children = f.listFiles();
        if (children != null) {
            for (File c : children) deleteRec(c);
        }
        f.delete();
    }
}
