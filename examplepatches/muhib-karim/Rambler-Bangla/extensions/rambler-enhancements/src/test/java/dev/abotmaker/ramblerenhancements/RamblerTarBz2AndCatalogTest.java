package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import android.content.Context;

import org.itadaki.bzip2.BZip2OutputStream;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests {@link RamblerTarBz2Extractor} streaming USTAR extraction / security boundaries and
 * {@link RamblerOfflineModelCatalog} pack integrity / RAM fit / routing contracts.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerTarBz2AndCatalogTest {
    @Rule
    public final TemporaryFolder tmp = new TemporaryFolder();

    private Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        RamblerDirectAsrModelManager.deletePack(ctx, RamblerOfflineModelCatalog.PACK_SHOBDO_EAR);
        RamblerDirectAsrModelManager.deletePack(ctx, RamblerOfflineModelCatalog.PACK_WHISPER_TINY);
    }

    @After
    public void tearDown() {
        RamblerDirectAsrModelManager.deletePack(ctx, RamblerOfflineModelCatalog.PACK_SHOBDO_EAR);
        RamblerDirectAsrModelManager.deletePack(ctx, RamblerOfflineModelCatalog.PACK_WHISPER_TINY);
    }

    @Test
    public void tarBz2ExtractorFiltersMembersStripsTopDirAndEnforcesSecurity() throws Exception {
        File archive = tmp.newFile("model-pack.tar.bz2");
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("sherpa-model/model.int8.onnx", "INT8-ONNX-DATA".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-model/model.onnx", "UNUSED-FP32-WEIGHTS".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-model/tokens.txt", "0 <blk>\n1 ক\n".getBytes(StandardCharsets.UTF_8));
        entries.put("sherpa-model/test_wavs/sample.wav", new byte[128]);
        writeTarBz2(archive, entries);

        assertTrue(RamblerTarBz2Extractor.isBzip2File(archive));
        File plain = tmp.newFile("not-bz2.txt");
        try (FileOutputStream fos = new FileOutputStream(plain)) {
            fos.write("hello".getBytes(StandardCharsets.UTF_8));
        }
        assertFalse(RamblerTarBz2Extractor.isBzip2File(plain));
        assertFalse(RamblerTarBz2Extractor.isBzip2File(null));

        File dest = tmp.newFolder("extracted");
        Set<String> allowed = new HashSet<>(Arrays.asList("model.int8.onnx", "tokens.txt"));
        RamblerTarBz2Extractor.extract(archive, dest, allowed, true, 1024L * 1024L);

        File onnx = new File(dest, "model.int8.onnx");
        File tokens = new File(dest, "tokens.txt");
        assertTrue(onnx.isFile());
        assertTrue(tokens.isFile());
        assertArrayEquals("INT8-ONNX-DATA".getBytes(StandardCharsets.UTF_8), readBytes(onnx));
        assertArrayEquals("0 <blk>\n1 ক\n".getBytes(StandardCharsets.UTF_8), readBytes(tokens));
        assertFalse(new File(dest, "model.onnx").exists());
        assertFalse(new File(dest, "test_wavs/sample.wav").exists());

        File tinyLimitDest = tmp.newFolder("limit-fail");
        try {
            RamblerTarBz2Extractor.extract(archive, tinyLimitDest, allowed, true, 8L);
            fail("Expected maxExtractedBytes overflow error");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("exceeds maximum extracted size"));
        }

        File traversalArchive = tmp.newFile("traversal.tar.bz2");
        Map<String, byte[]> evil = new LinkedHashMap<>();
        evil.put("../escaped.txt", "BAD".getBytes(StandardCharsets.UTF_8));
        writeTarBz2(traversalArchive, evil);
        File travDest = tmp.newFolder("trav-target");
        try {
            RamblerTarBz2Extractor.extract(traversalArchive, travDest, null, false, 1024L);
            fail("Expected path traversal rejection");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("Blocked path traversal"));
        }
        assertFalse(new File(travDest.getParentFile(), "escaped.txt").exists());
    }

    @Test
    public void tarBz2ExtractorAbortsOnCancelFlagAndEmitsProgress() throws Exception {
        File archive = tmp.newFile("cancel-pack.tar.bz2");
        Map<String, byte[]> entries = new LinkedHashMap<>();
        byte[] payload = new byte[160 * 1024];
        Arrays.fill(payload, (byte) 0x42);
        entries.put("pack/model.int8.onnx", payload);
        entries.put("pack/tokens.txt", "0 <blk>\n".getBytes(StandardCharsets.UTF_8));
        writeTarBz2(archive, entries);

        File okDest = tmp.newFolder("ok-progress");
        AtomicInteger progressEvents = new AtomicInteger(0);
        RamblerTarBz2Extractor.extract(
                archive, okDest, null, true, 1024L * 1024L, new AtomicBoolean(false),
                (extractedBytes, entryName) -> progressEvents.incrementAndGet());
        assertTrue(progressEvents.get() >= 1);
        assertTrue(new File(okDest, "model.int8.onnx").isFile());

        File cancelDest = tmp.newFolder("cancel-target");
        AtomicBoolean cancelFlag = new AtomicBoolean(false);
        try {
            RamblerTarBz2Extractor.extract(
                    archive, cancelDest, null, true, 1024L * 1024L, cancelFlag,
                    (extractedBytes, entryName) -> cancelFlag.set(true));
            fail("Expected extraction to abort when cancelFlag becomes true");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("Cancelled"));
        }
    }

    @Test
    public void catalogPacksHaveValidAllowlistedUrlsSha256RamFitAndRouting() throws Exception {
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> packs =
                RamblerOfflineModelCatalog.getOfflineVoicePacks();
        assertEquals(8, packs.size());

        List<RamblerDirectAsrModelManager.ModelPackDescriptor> visiblePacks =
                RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks();
        assertEquals(6, visiblePacks.size());
        assertEquals(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR, visiblePacks.get(0).id);
        assertEquals(RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN, visiblePacks.get(1).id);
        assertEquals(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST, visiblePacks.get(2).id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_TINY, visiblePacks.get(3).id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_BASE, visiblePacks.get(4).id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL, visiblePacks.get(5).id);

        assertTrue(RamblerOfflineModelCatalog.isAutoManagedPack(RamblerOfflineModelCatalog.PACK_SILERO_VAD));
        assertFalse(RamblerOfflineModelCatalog.isAutoManagedPack(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR));
        assertFalse(RamblerOfflineModelCatalog.isAutoManagedPack(RamblerOfflineModelCatalog.PACK_WHISPER_TINY));
        assertNull(RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_SHOBDO_SENSE));

        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : packs) {
            assertTrue("Invalid pack id: " + p.id, RamblerDirectAsrModelManager.isValidPackId(p.id));
            assertNotNull("findPackById missing " + p.id, RamblerDirectAsrModelManager.findPackById(p.id));
            assertTrue("Blocked URL: " + p.downloadUrl,
                    RamblerDirectAsrModelManager.isAllowedDownloadUrl(p.downloadUrl));
            assertTrue("Invalid SHA-256 on " + p.id, RamblerDirectAsrModelManager.isValidSha256(p.sha256));
            assertTrue("Expected positive size on " + p.id, p.sizeBytes > 0L);
            assertFalse("requiredFiles empty on " + p.id, p.requiredFiles.isEmpty());
            if (p.files != null) {
                for (RamblerDirectAsrModelManager.PackFileSpec f : p.files) {
                    assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(f.downloadUrl));
                    assertTrue(RamblerDirectAsrModelManager.isValidSha256(f.sha256));
                    assertTrue(f.sizeBytes > 0L);
                }
            }
            assertTrue(RamblerOfflineModelCatalog.fitsDeviceRam(p, 0L));
            if (p.minRamMb > 1) {
                assertFalse(RamblerOfflineModelCatalog.fitsDeviceRam(p, p.minRamMb - 1L));
                assertTrue(RamblerOfflineModelCatalog.fitsDeviceRam(p, p.minRamMb));
            }
        }

        assertEquals(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR,
                RamblerOfflineModelCatalog.recommendedPackFor(HexOfflineSettings.ENGINE_AUTO, "bn").id);
        assertEquals(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST,
                RamblerOfflineModelCatalog.recommendedPackFor(HexOfflineSettings.ENGINE_AUTO, "en").id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_TINY,
                RamblerOfflineModelCatalog.recommendedPackFor(HexOfflineSettings.ENGINE_AUTO, "ja").id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_TINY,
                RamblerOfflineModelCatalog.recommendedPackFor(HexOfflineSettings.ENGINE_AUTO, "ar").id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_TINY,
                RamblerOfflineModelCatalog.recommendedPackFor(HexOfflineSettings.ENGINE_WHISPER_TINY, "bn").id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_BASE,
                RamblerOfflineModelCatalog.recommendedPackFor(HexOfflineSettings.ENGINE_WHISPER_BASE, "bn").id);
        assertEquals(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST,
                RamblerOfflineModelCatalog.recommendedPackFor(HexOfflineSettings.ENGINE_PARAKEET_TDT, "en").id);
        assertEquals(HexOfflineSettings.ENGINE_AUTO,
                HexOfflineSettings.normalizeEngine(HexOfflineSettings.ENGINE_PARAKEET_TDT));
        assertEquals(HexOfflineSettings.ENGINE_AUTO,
                HexOfflineSettings.normalizeEngine(HexOfflineSettings.ENGINE_SENSEVOICE));
        assertEquals(HexOfflineSettings.ENGINE_WHISPER_TINY,
                HexOfflineSettings.normalizeEngine(HexOfflineSettings.ENGINE_WHISPER_BASE));

        assertNull(RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "bn"));

        RamblerDirectAsrModelManager.ModelPackDescriptor shobdo =
                RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR);
        assertNotNull(shobdo);
        File shobdoDir = RamblerDirectAsrModelManager.getPackDir(ctx, shobdo.id);
        assertTrue(shobdoDir.exists() || shobdoDir.mkdirs());
        for (String rel : shobdo.requiredFiles) {
            File out = new File(shobdoDir, rel);
            try (FileOutputStream fos = new FileOutputStream(out)) {
                fos.write("stub".getBytes(StandardCharsets.UTF_8));
            }
        }
        RamblerDirectAsrModelManager.ModelPackDescriptor resolved =
                RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "bn");
        assertNotNull(resolved);
        assertEquals(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR, resolved.id);
    }

    private static void writeTarBz2(File out, Map<String, byte[]> entries) throws IOException {
        ByteArrayOutputStream tar = new ByteArrayOutputStream();
        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            byte[] payload = e.getValue();
            byte[] hdr = new byte[512];
            byte[] nameBytes = e.getKey().getBytes(StandardCharsets.UTF_8);
            System.arraycopy(nameBytes, 0, hdr, 0, Math.min(nameBytes.length, 100));
            putAscii(hdr, 100, "0000644\0");
            putAscii(hdr, 108, "0000000\0");
            putAscii(hdr, 116, "0000000\0");
            putAscii(hdr, 124, String.format(Locale.ROOT, "%011o\0", payload.length));
            putAscii(hdr, 136, "00000000000\0");
            Arrays.fill(hdr, 148, 156, (byte) ' ');
            hdr[156] = '0';
            putAscii(hdr, 257, "ustar\0");
            putAscii(hdr, 263, "00");
            int sum = 0;
            for (byte b : hdr) sum += (b & 0xFF);
            putAscii(hdr, 148, String.format(Locale.ROOT, "%06o\0 ", sum));
            tar.write(hdr);
            tar.write(payload);
            int pad = (512 - (payload.length % 512)) % 512;
            if (pad > 0) tar.write(new byte[pad]);
        }
        tar.write(new byte[1024]);
        try (BZip2OutputStream bz = new BZip2OutputStream(new FileOutputStream(out))) {
            bz.write(tar.toByteArray());
            bz.finish();
        }
    }

    private static void putAscii(byte[] dst, int off, String s) {
        byte[] b = s.getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(b, 0, dst, off, b.length);
    }

    private static byte[] readBytes(File f) throws IOException {
        byte[] buf = new byte[(int) f.length()];
        try (FileInputStream fis = new FileInputStream(f)) {
            int off = 0;
            while (off < buf.length) {
                int r = fis.read(buf, off, buf.length - off);
                if (r < 0) break;
                off += r;
            }
        }
        return buf;
    }
}
