package dev.electroundead.gboardvoice.tts;

import app.morphe.extension.swiftkey.mods.tts.EspeakPhonemizer;

import org.itadaki.bzip2.BZip2OutputStream;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class SherpaTtsEngineTest {

    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    @Test
    public void catalogContainsValidUniqueRussianUkrainianAndEnglishVoices() {
        assertTrue(SherpaTtsEngine.CATALOG.size() >= 7);
        Set<String> ids = new HashSet<>();
        boolean hasRu = false, hasUk = false, hasEn = false;
        for (SherpaTtsEngine.VoiceModel vm : SherpaTtsEngine.CATALOG) {
            assertTrue("Duplicate voice id: " + vm.id, ids.add(vm.id));
            assertTrue(vm.downloadUrl().startsWith("https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/"));
            assertTrue(vm.downloadUrl().endsWith(".tar.bz2"));
            assertTrue(vm.approxMb >= 10);
            if ("ru".equals(vm.lang)) hasRu = true;
            if ("uk".equals(vm.lang)) hasUk = true;
            if ("en".equals(vm.lang)) hasEn = true;
        }
        assertTrue(hasRu && hasUk && hasEn);
    }

    @Test
    public void tarBz2ExtractorStripsTopDirAndValidatesModelDirectory() throws Exception {
        File archive = tmp.newFile("voice-test.tar.bz2");
        byte[] dummyOnnx = new byte[2048];
        for (int i = 0; i < dummyOnnx.length; i++) dummyOnnx[i] = (byte) (i & 0xFF);
        byte[] tokens = "a 0\nb 1\n".getBytes(StandardCharsets.UTF_8);
        byte[] espeakFile = "phon".getBytes(StandardCharsets.UTF_8);

        ByteArrayOutputStream tarBytes = new ByteArrayOutputStream();
        writeTarEntry(tarBytes, "vits-piper-ru_RU-irina-medium-fp16/ru_RU-irina-medium.onnx", dummyOnnx);
        writeTarEntry(tarBytes, "vits-piper-ru_RU-irina-medium-fp16/tokens.txt", tokens);
        writeTarEntry(tarBytes, "vits-piper-ru_RU-irina-medium-fp16/espeak-ng-data/ru_dict", espeakFile);
        tarBytes.write(new byte[1024]); // tar EOF marker

        try (FileOutputStream fos = new FileOutputStream(archive);
             BZip2OutputStream bzOut = new BZip2OutputStream(fos)) {
            bzOut.write(tarBytes.toByteArray());
        }

        File dest = tmp.newFolder("extracted");
        int count = TarBz2Extractor.extract(archive, dest, true, () -> false);
        assertEquals(3, count);
        assertTrue(SherpaTtsEngine.isValidVoiceDir(dest));
        assertNotNull(SherpaTtsEngine.findOnnxFile(dest));
        assertEquals("ru_RU-irina-medium.onnx", SherpaTtsEngine.findOnnxFile(dest).getName());
        assertTrue(new File(dest, "espeak-ng-data/ru_dict").isFile());
    }

    @Test
    public void writePcm16WavProducesValidHeaderForTtsAudioExporter() throws Exception {
        File wav = tmp.newFile("sample.wav");
        float[] samples = new float[]{0.0f, 0.5f, -0.5f, 1.0f, -1.0f, 1.5f, -1.5f};
        SherpaTtsEngine.writePcm16Wav(wav, samples, 22050);

        byte[] raw = Files.readAllBytes(wav.toPath());
        assertEquals(44 + samples.length * 2, raw.length);
        TtsAudioExporter.WavHeader hdr = TtsAudioExporter.parseWavHeader(raw);
        assertNotNull("WAV header must parse cleanly for M4A export", hdr);
        assertEquals(22050, hdr.sampleRate);
        assertEquals(1, hdr.channels);
        assertEquals(16, hdr.bitsPerSample);
        assertEquals(samples.length * 2, hdr.dataSize);
    }

    @Test
    public void builtinEngineModeNormalizesAndResolvesNullExternalPackage() {
        assertEquals(TtsBridge.ENGINE_BUILTIN_SHERPA,
                TtsBridge.normalizeEngineMode(TtsBridge.ENGINE_BUILTIN_SHERPA));
        assertEquals(TtsBridge.ENGINE_BUILTIN_SILERO,
                TtsBridge.normalizeEngineMode(TtsBridge.ENGINE_BUILTIN_SILERO));
        assertNull(TtsBridge.resolveTargetEnginePackage(TtsBridge.ENGINE_BUILTIN_SHERPA, true));
        assertNull(TtsBridge.resolveTargetEnginePackage(TtsBridge.ENGINE_BUILTIN_SILERO, true));
    }

    @Test
    public void espeakPhonemizerNormalizesToNfdCodepointsAndSkipsBlanks() {
        int[][] cps = EspeakPhonemizer.sentencesToNfdCodepoints(new String[]{"  ", "p\u02B2r\u02B2i\u02C8v\u02B2et.", "\u00E7"});
        assertNotNull(cps);
        assertEquals(2, cps.length);
        assertTrue(cps[0].length > 5);
        // 'ç' (U+00E7) must decompose under NFD into 'c' (U+0063) + combining cedilla (U+0327)
        assertEquals(2, cps[1].length);
        assertEquals('c', cps[1][0]);
        assertEquals(0x0327, cps[1][1]);
        assertNull(EspeakPhonemizer.sentencesToNfdCodepoints(new String[]{"", "   "}));
    }

    private static void writeTarEntry(ByteArrayOutputStream out, String path, byte[] data) throws Exception {
        byte[] hdr = new byte[512];
        byte[] nameBytes = path.getBytes(StandardCharsets.UTF_8);
        System.arraycopy(nameBytes, 0, hdr, 0, Math.min(nameBytes.length, 100));
        writeOctal(hdr, 100, 8, 0644);
        writeOctal(hdr, 108, 8, 0);
        writeOctal(hdr, 116, 8, 0);
        writeOctal(hdr, 124, 12, data.length);
        writeOctal(hdr, 136, 12, System.currentTimeMillis() / 1000L);
        for (int i = 148; i < 156; i++) hdr[i] = ' ';
        hdr[156] = '0';
        byte[] magic = "ustar\0".getBytes(StandardCharsets.US_ASCII);
        System.arraycopy(magic, 0, hdr, 257, magic.length);
        hdr[263] = '0';
        hdr[264] = '0';
        long sum = 0;
        for (byte b : hdr) sum += (b & 0xFF);
        writeOctal(hdr, 148, 8, sum);
        out.write(hdr);
        out.write(data);
        int rem = data.length % 512;
        if (rem != 0) out.write(new byte[512 - rem]);
    }

    private static void writeOctal(byte[] buf, int off, int len, long value) {
        String s = Long.toOctalString(value);
        int start = off + len - 1 - s.length();
        for (int i = off; i < off + len - 1; i++) buf[i] = '0';
        for (int i = 0; i < s.length(); i++) buf[start + i] = (byte) s.charAt(i);
        buf[off + len - 1] = 0;
    }
}
