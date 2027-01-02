package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.zip.GZIPOutputStream;

/** Only the exact file that was asked for may end up as a language on the phone. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, manifest = Config.NONE)
public class RamblerTinyAsrModelsTest {
    private static final byte[] OLD = {1, 2, 3};

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();
    private final byte[] model = new byte[200_000];
    private byte[] packed;
    private String sha256;
    private File file;

    @Before
    public void setUp() throws Exception {
        new Random(1).nextBytes(model);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(out)) {
            gzip.write(model);
        }
        packed = out.toByteArray();
        StringBuilder hex = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(packed)) {
            hex.append(String.format("%02x", b));
        }
        sha256 = hex.toString();
        file = new File(folder.getRoot(), "en.tzf");
        Files.write(file.toPath(), OLD);
    }

    @Test
    public void theExpectedFileReplacesTheOldOne() throws Exception {
        List<Long> progress = new ArrayList<>();
        RamblerTinyAsrModels.unpackVerified(new ByteArrayInputStream(packed),
                packed.length, sha256, file, progress::add);
        assertArrayEquals(model, Files.readAllBytes(file.toPath()));
        assertOnlyTheModelIsLeft();
        assertEquals(packed.length, (long) progress.get(progress.size() - 1));
    }

    @Test
    public void anyOtherFileIsRefused() throws Exception {
        for (int at : new int[] {0, 4, 100_000, packed.length - 1}) {
            byte[] changed = packed.clone();
            changed[at] ^= 1;
            assertRefused(changed, RamblerTinyAsrModels.UnexpectedAnswerException.class);
        }
        assertRefused(Arrays.copyOf(packed, packed.length + 1),
                RamblerTinyAsrModels.UnexpectedAnswerException.class);
        assertRefused("<html>Sign in to the Wi-Fi</html>".getBytes("UTF-8"),
                RamblerTinyAsrModels.UnexpectedAnswerException.class);
        // The connection was lost, which is worth another try.
        assertRefused(Arrays.copyOf(packed, packed.length / 2), IOException.class);
        assertRefused(new byte[0], IOException.class);
    }

    @Test
    public void stoppingKeepsTheOldFile() throws Exception {
        assertThrows(IOException.class, () -> RamblerTinyAsrModels.unpackVerified(
                new ByteArrayInputStream(packed), packed.length, sha256, file, bytesRead -> {
                    throw new IOException("stopped");
                }));
        assertArrayEquals(OLD, Files.readAllBytes(file.toPath()));
        assertOnlyTheModelIsLeft();
    }

    @Test
    public void everyDownloadHasItsOwnChecksumOfOneFixedVersion() {
        assertTrue(RamblerTinyAsrModels.BASE_DOWNLOAD_URL,
                RamblerTinyAsrModels.BASE_DOWNLOAD_URL.matches(".*/resolve/[0-9a-f]{40}/models/"));
        List<RamblerTinyAsrModels.ModelPack> packs = new ArrayList<>(RamblerTinyAsrModels.CATALOG);
        packs.add(RamblerTinyAsrModels.LANGUAGE_CHECK);
        packs.add(RamblerTinyAsrModels.PARAGRAPHS);
        Set<String> checksums = new HashSet<>();
        checksums.add(RamblerTinyAsrModels.VAD_SHA256);
        for (RamblerTinyAsrModels.ModelPack pack : packs) {
            assertTrue(pack.id, pack.sha256.matches("[0-9a-f]{64}"));
            assertTrue(pack.id, checksums.add(pack.sha256));
            assertTrue(pack.id, pack.approxDownloadMb >= 1 && pack.approxDownloadMb <= 40);
        }
        assertTrue(RamblerTinyAsrModels.VAD_SHA256.matches("[0-9a-f]{64}"));
    }

    private void assertRefused(byte[] answer, Class<? extends IOException> error)
            throws Exception {
        assertThrows(error, () -> RamblerTinyAsrModels.unpackVerified(
                new ByteArrayInputStream(answer), packed.length, sha256, file, bytesRead -> { }));
        assertArrayEquals(OLD, Files.readAllBytes(file.toPath()));
        assertOnlyTheModelIsLeft();
    }

    private void assertOnlyTheModelIsLeft() {
        assertArrayEquals(new String[] {"en.tzf"}, folder.getRoot().list());
    }
}
