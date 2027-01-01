package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.Context;

import org.itadaki.bzip2.BZip2OutputStream;
import org.junit.*;
import org.junit.rules.TemporaryFolder;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.atomic.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerTarBz2AndCatalogTest {
    @Rule public final TemporaryFolder tmp = new TemporaryFolder();
    private Context ctx;

    @Before public void setUp() { ctx = RuntimeEnvironment.getApplication(); delPacks(); }
    @After public void tearDown() { delPacks(); }

    private void delPacks() {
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
        File plain = tmp.newFile("not-bz2.txt"); RamblerTestFixtures.writeUtf8(plain, "hello");
        assertFalse(RamblerTarBz2Extractor.isBzip2File(plain)); assertFalse(RamblerTarBz2Extractor.isBzip2File(null));

        File dest = tmp.newFolder("extracted");
        Set<String> allowed = new HashSet<>(Arrays.asList("model.int8.onnx", "tokens.txt"));
        RamblerTarBz2Extractor.extract(archive, dest, allowed, true, 1024L * 1024L);
        File onnx = new File(dest, "model.int8.onnx"), tokens = new File(dest, "tokens.txt");
        assertTrue(onnx.isFile() && tokens.isFile());
        assertArrayEquals("INT8-ONNX-DATA".getBytes(StandardCharsets.UTF_8), Files.readAllBytes(onnx.toPath()));
        assertArrayEquals("0 <blk>\n1 ক\n".getBytes(StandardCharsets.UTF_8), Files.readAllBytes(tokens.toPath()));
        assertFalse(new File(dest, "model.onnx").exists() || new File(dest, "test_wavs/sample.wav").exists());

        File tiny = tmp.newFolder("limit-fail");
        try { RamblerTarBz2Extractor.extract(archive, tiny, allowed, true, 8L); fail(); }
        catch (IOException expected) { assertTrue(expected.getMessage().contains("exceeds maximum extracted size")); }

        File trav = tmp.newFile("traversal.tar.bz2");
        writeTarBz2(trav, Collections.singletonMap("../escaped.txt", "BAD".getBytes(StandardCharsets.UTF_8)));
        File travDest = tmp.newFolder("trav-target");
        try { RamblerTarBz2Extractor.extract(trav, travDest, null, false, 1024L); fail(); }
        catch (IOException expected) { assertTrue(expected.getMessage().contains("Blocked path traversal")); }
        assertFalse(new File(travDest.getParentFile(), "escaped.txt").exists());
    }

    @Test
    public void tarBz2ExtractorAbortsOnCancelFlagAndEmitsProgress() throws Exception {
        File archive = tmp.newFile("cancel-pack.tar.bz2");
        byte[] payload = new byte[160 * 1024]; Arrays.fill(payload, (byte) 0x42);
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("pack/model.int8.onnx", payload);
        entries.put("pack/tokens.txt", "0 <blk>\n".getBytes(StandardCharsets.UTF_8));
        writeTarBz2(archive, entries);

        File okDest = tmp.newFolder("ok-progress"); AtomicInteger prog = new AtomicInteger();
        RamblerTarBz2Extractor.extract(archive, okDest, null, true, 1024L * 1024L, new AtomicBoolean(false), (b, n) -> prog.incrementAndGet());
        assertTrue(prog.get() >= 1 && new File(okDest, "model.int8.onnx").isFile());

        File cancelDest = tmp.newFolder("cancel-target"); AtomicBoolean cf = new AtomicBoolean(false);
        try { RamblerTarBz2Extractor.extract(archive, cancelDest, null, true, 1024L * 1024L, cf, (b, n) -> cf.set(true)); fail(); }
        catch (IOException expected) { assertTrue(expected.getMessage().contains("Cancelled")); }
    }

    @Test
    public void catalogPacksHaveValidAllowlistedUrlsSha256RamFitAndRouting() throws Exception {
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> packs = RamblerOfflineModelCatalog.getOfflineVoicePacks();
        assertEquals(11, packs.size());
        List<RamblerDirectAsrModelManager.ModelPackDescriptor> visible = RamblerOfflineModelCatalog.getVisibleOfflineVoicePacks();
        assertEquals(3, visible.size());
        String[] visIds = {RamblerOfflineModelCatalog.PACK_TINYASR_BN,
                RamblerOfflineModelCatalog.PACK_PARAKEET_FAST, RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL};
        for (int i = 0; i < visIds.length; i++) assertEquals(visIds[i], visible.get(i).id);

        assertTrue(RamblerOfflineModelCatalog.isAutoManagedPack(RamblerOfflineModelCatalog.PACK_SILERO_VAD));
        assertTrue(RamblerOfflineModelCatalog.isAutoManagedPack(RamblerOfflineModelCatalog.PACK_TINYASR_VAD));
        assertFalse(RamblerOfflineModelCatalog.isAutoManagedPack(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR)
                || RamblerOfflineModelCatalog.isAutoManagedPack(RamblerOfflineModelCatalog.PACK_WHISPER_TINY));
        assertNull(RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_SHOBDO_SENSE));

        for (RamblerDirectAsrModelManager.ModelPackDescriptor p : packs) {
            assertTrue(RamblerDirectAsrModelManager.isValidPackId(p.id) && RamblerDirectAsrModelManager.findPackById(p.id) != null);
            assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(p.downloadUrl) && RamblerDirectAsrModelManager.isValidSha256(p.sha256)
                    && p.sizeBytes > 0L && !p.requiredFiles.isEmpty());
            if (p.files != null) for (RamblerDirectAsrModelManager.PackFileSpec f : p.files)
                assertTrue(RamblerDirectAsrModelManager.isAllowedDownloadUrl(f.downloadUrl) && RamblerDirectAsrModelManager.isValidSha256(f.sha256) && f.sizeBytes > 0L);
            assertTrue(RamblerOfflineModelCatalog.fitsDeviceRam(p, 0L));
            if (p.minRamMb > 1) { assertFalse(RamblerOfflineModelCatalog.fitsDeviceRam(p, p.minRamMb - 1L)); assertTrue(RamblerOfflineModelCatalog.fitsDeviceRam(p, p.minRamMb)); }
        }

        for (String[] r : new String[][]{
                {HexOfflineSettings.ENGINE_AUTO, "bn", RamblerOfflineModelCatalog.PACK_TINYASR_BN},
                {HexOfflineSettings.ENGINE_TINYASR_BN, "bn", RamblerOfflineModelCatalog.PACK_TINYASR_BN},
                {HexOfflineSettings.ENGINE_AUTO, "en", RamblerOfflineModelCatalog.PACK_PARAKEET_FAST},
                {HexOfflineSettings.ENGINE_AUTO, "auto", RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL},
                {HexOfflineSettings.ENGINE_AUTO, "ja", RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL},
                {HexOfflineSettings.ENGINE_AUTO, "ar", RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL},
                {HexOfflineSettings.ENGINE_WHISPER_TINY, "bn", RamblerOfflineModelCatalog.PACK_HEX_WHISPER_TINY},
                {HexOfflineSettings.ENGINE_WHISPER_BASE, "bn", RamblerOfflineModelCatalog.PACK_HEX_WHISPER_BASE},
                {HexOfflineSettings.ENGINE_PARAKEET_TDT, "en", RamblerOfflineModelCatalog.PACK_PARAKEET_FAST}
        }) assertEquals(r[2], RamblerOfflineModelCatalog.recommendedPackFor(r[0], r[1]).id);

        for (String[] n : new String[][]{
                {HexOfflineSettings.ENGINE_PARAKEET_TDT, HexOfflineSettings.ENGINE_PARAKEET_TDT},
                {RamblerOfflineModelCatalog.PACK_PARAKEET_FAST, HexOfflineSettings.ENGINE_PARAKEET_TDT},
                {HexOfflineSettings.ENGINE_TINYASR_BN, HexOfflineSettings.ENGINE_TINYASR_BN},
                {RamblerOfflineModelCatalog.PACK_TINYASR_BN, HexOfflineSettings.ENGINE_TINYASR_BN},
                {HexOfflineSettings.ENGINE_ZIPFORMER_BN, HexOfflineSettings.ENGINE_ZIPFORMER_BN},
                {RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN_V2, HexOfflineSettings.ENGINE_ZIPFORMER_BN},
                {RamblerOfflineModelCatalog.PACK_ZIPFORMER_BN, HexOfflineSettings.ENGINE_ZIPFORMER_BN},
                {HexOfflineSettings.ENGINE_SENSEVOICE, HexOfflineSettings.ENGINE_AUTO},
                {HexOfflineSettings.ENGINE_WHISPER_TINY, HexOfflineSettings.ENGINE_HEX_WHISPER_TINY},
                {HexOfflineSettings.ENGINE_WHISPER_BASE, HexOfflineSettings.ENGINE_HEX_WHISPER_BASE},
                {HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL, HexOfflineSettings.ENGINE_HEX_WHISPER_SMALL}
        }) assertEquals(n[1], HexOfflineSettings.normalizeEngine(n[0]));

        assertNull(RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "bn"));
        RamblerDirectAsrModelManager.ModelPackDescriptor shobdo = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR);
        assertNotNull(shobdo);
        File shobdoDir = RamblerDirectAsrModelManager.getPackDir(ctx, shobdo.id); assertTrue(shobdoDir.exists() || shobdoDir.mkdirs());
        for (String rel : shobdo.requiredFiles) RamblerTestFixtures.writeUtf8(new File(shobdoDir, rel), "stub");
        RamblerDirectAsrModelManager.ModelPackDescriptor res = RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "bn");
        assertNotNull(res); assertEquals(RamblerOfflineModelCatalog.PACK_SHOBDO_EAR, res.id);
        // Strict no-cross-language fallback: Bangla-only pack must never run for English/Spanish dictation.
        assertNull(RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "en"));
        assertNull(RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "es"));
        RamblerDirectAsrModelManager.ModelPackDescriptor parakeet = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST);
        File pDir = RamblerDirectAsrModelManager.getPackDir(ctx, parakeet.id); assertTrue(pDir.exists() || pDir.mkdirs());
        for (String rel : parakeet.requiredFiles) RamblerTestFixtures.writeUtf8(new File(pDir, rel), "stub");
        RamblerDirectAsrModelManager.deletePack(ctx, RamblerOfflineModelCatalog.PACK_SHOBDO_EAR);
        assertNull(RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "bn"));
        assertEquals(RamblerOfflineModelCatalog.PACK_PARAKEET_FAST, RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "en").id);
        RamblerDirectAsrModelManager.deletePack(ctx, RamblerOfflineModelCatalog.PACK_PARAKEET_FAST);
        // Whisper Small serves English, Spanish, and Bangla fallback when dedicated packs are absent under ENGINE_AUTO.
        RamblerDirectAsrModelManager.ModelPackDescriptor wSmall = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL);
        assertNotNull(wSmall);
        File wDir = RamblerDirectAsrModelManager.getPackDir(ctx, wSmall.id); assertTrue(wDir.exists() || wDir.mkdirs());
        for (String rel : wSmall.requiredFiles) RamblerTestFixtures.writeUtf8(new File(wDir, rel), "stub");
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL, RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "en").id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL, RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "es").id);
        assertEquals(RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL, RamblerOfflineModelCatalog.resolveInstalledPackFor(ctx, HexOfflineSettings.ENGINE_AUTO, "bn").id);
        RamblerDirectAsrModelManager.deletePack(ctx, RamblerOfflineModelCatalog.PACK_HEX_WHISPER_SMALL);
    }

    private static void writeTarBz2(File out, Map<String, byte[]> entries) throws IOException {
        ByteArrayOutputStream tar = new ByteArrayOutputStream();
        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            byte[] pl = e.getValue(), hdr = new byte[512], nb = e.getKey().getBytes(StandardCharsets.UTF_8);
            System.arraycopy(nb, 0, hdr, 0, Math.min(nb.length, 100));
            putAscii(hdr, 100, "0000644\0"); putAscii(hdr, 108, "0000000\0"); putAscii(hdr, 116, "0000000\0");
            putAscii(hdr, 124, String.format(Locale.ROOT, "%011o\0", pl.length)); putAscii(hdr, 136, "00000000000\0");
            Arrays.fill(hdr, 148, 156, (byte) ' '); hdr[156] = '0'; putAscii(hdr, 257, "ustar\0"); putAscii(hdr, 263, "00");
            int sum = 0; for (byte b : hdr) sum += (b & 0xFF);
            putAscii(hdr, 148, String.format(Locale.ROOT, "%06o\0 ", sum));
            tar.write(hdr); tar.write(pl);
            int pad = (512 - (pl.length % 512)) % 512; if (pad > 0) tar.write(new byte[pad]);
        }
        tar.write(new byte[1024]);
        try (BZip2OutputStream bz = new BZip2OutputStream(new FileOutputStream(out))) { bz.write(tar.toByteArray()); bz.finish(); }
    }

    private static void putAscii(byte[] dst, int off, String s) { byte[] b = s.getBytes(StandardCharsets.US_ASCII); System.arraycopy(b, 0, dst, off, b.length); }
}
