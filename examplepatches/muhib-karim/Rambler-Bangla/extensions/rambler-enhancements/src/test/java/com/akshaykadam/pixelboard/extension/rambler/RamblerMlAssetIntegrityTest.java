package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.GZIPInputStream;

/**
 * Deterministic SHA-256 integrity verification for every shipped {@code rambler_ml/*.bin.gz}
 * asset, its pinned Java {@code *Data} constant, and Direct-Boot {@code mmap} cache binding.
 */
public final class RamblerMlAssetIntegrityTest {

    private static final String MANIFEST_REL_PATH = "tests/fixtures/rambler_ml_manifest.json";
    private static final String ASSET_DIR_REL_PATH =
            "extensions/rambler-enhancements/src/main/resources/rambler_ml";
    private static final String JAVA_PKG =
            "com.akshaykadam.pixelboard.extension.rambler.";

    @SuppressWarnings("unchecked")
    @Test
    public void everyShippedMlAssetMatchesPinnedSha256ManifestAndJavaConstants() throws Exception {
        File repoRoot = findRepoRoot();
        assertNotNull("Could not locate repo root containing " + MANIFEST_REL_PATH, repoRoot);
        File manifestFile = new File(repoRoot, MANIFEST_REL_PATH);
        assertTrue("Missing ML manifest: " + manifestFile, manifestFile.isFile());

        String rawJson = new String(Files.readAllBytes(manifestFile.toPath()), StandardCharsets.UTF_8);
        Map<String, Object> root = (Map<String, Object>) new MiniJsonParser(rawJson).parseValue();
        List<Object> assets = (List<Object>) root.get("assets");
        assertEquals("Expected 9 rambler_ml assets in manifest", 9, assets.size());

        Set<String> manifestedNames = new LinkedHashSet<>();
        for (Object item : assets) {
            Map<String, Object> entry = (Map<String, Object>) item;
            String assetName = (String) entry.get("asset_name");
            String javaClass = (String) entry.get("java_class");
            String javaAssetField = (String) entry.get("java_asset_field");
            String javaShaField = (String) entry.get("java_sha256_field");
            long expectedGzBytes = ((Number) entry.get("gz_bytes")).longValue();
            String expectedGzSha = (String) entry.get("gz_sha256");
            long expectedRawBytes = ((Number) entry.get("raw_bytes")).longValue();
            String expectedRawSha = (String) entry.get("raw_sha256");

            manifestedNames.add(assetName);

            // 1. Verify Java *Data class declares matching asset name & SHA-256 constant
            Class<?> cls = Class.forName(JAVA_PKG + javaClass);
            Field nameField = cls.getDeclaredField(javaAssetField);
            nameField.setAccessible(true);
            assertEquals(javaClass + "." + javaAssetField, assetName, nameField.get(null));

            Field shaField = cls.getDeclaredField(javaShaField);
            shaField.setAccessible(true);
            assertEquals(javaClass + "." + javaShaField, expectedGzSha, shaField.get(null));

            // 2. Verify compressed asset stream bytes & SHA-256
            long actualGzBytes = countStreamBytes(GboardRamblerPayloadCodec.openAssetStream(assetName));
            assertEquals("gz_bytes mismatch for " + assetName, expectedGzBytes, actualGzBytes);
            String actualGzSha = GboardRamblerPayloadCodec.sha256AssetHex(assetName);
            assertEquals("gz_sha256 mismatch for " + assetName, expectedGzSha, actualGzSha);

            // 3. Verify decompressed payload bytes & SHA-256
            long actualRawBytes;
            try (GZIPInputStream gis = GboardRamblerPayloadCodec.openGzipAsset(assetName, 16384)) {
                actualRawBytes = countStreamBytes(gis);
            }
            assertEquals("raw_bytes mismatch for " + assetName, expectedRawBytes, actualRawBytes);
            String actualRawSha = GboardRamblerPayloadCodec.sha256GunzipAssetHex(assetName);
            assertEquals("raw_sha256 mismatch for " + assetName, expectedRawSha, actualRawSha);
        }

        // 4. Verify no unmanifested .bin.gz files exist in rambler_ml/
        File assetDir = new File(repoRoot, ASSET_DIR_REL_PATH);
        assertTrue("Missing asset directory: " + assetDir, assetDir.isDirectory());
        File[] diskFiles = assetDir.listFiles();
        assertNotNull(diskFiles);
        Set<String> onDisk = new LinkedHashSet<>();
        for (File f : diskFiles) {
            if (f.isFile()) {
                onDisk.add(f.getName());
            }
        }
        assertEquals("Disk files in rambler_ml/ must match manifest 1:1", manifestedNames, onDisk);
    }

    @Test
    public void mmapBinaryCacheInvalidatesOnSchemaMismatchAndLoadsCleanly() throws Exception {
        File tmpDir = Files.createTempDirectory("rambler_asset_integrity_cache").toFile();
        try {
            GboardRamblerPayloadCodec.testCacheDirOverride = tmpDir;
            int lexCount = GboardRamblerBanglaLexicon.loadBlockingForTesting();
            int lmCount = GboardRamblerBanglaLM.loadBlockingForTesting();
            assertEquals(GboardRamblerBanglaLexiconData.VALID_COUNT, lexCount);
            assertEquals(GboardRamblerBanglaLMData.VOCAB_COUNT, lmCount);

            File cacheDir = GboardRamblerPayloadCodec.resolveUnlockedCacheDir();
            assertNotNull(cacheDir);
            final int magic = 0x52425348;
            assertTrue(GboardRamblerPayloadCodec.writeBinaryCacheAtomic(
                    cacheDir, "schema_pin.bin", magic, 1,
                    GboardRamblerBanglaLMData.ASSET_SHA256.hashCode(),
                    (ch, buf) -> GboardRamblerPayloadCodec.writeAlignedByteArray(ch, buf, new byte[] {7, 8})));

            File pinned = new File(cacheDir, "schema_pin.bin");
            assertNotNull(GboardRamblerPayloadCodec.mapCacheFileReadOnly(
                    pinned, magic, 1, GboardRamblerBanglaLMData.ASSET_SHA256.hashCode()));
            try {
                GboardRamblerPayloadCodec.mapCacheFileReadOnly(
                        pinned, magic, 1, GboardRamblerBanglaLMData.ASSET_SHA256.hashCode() ^ 0x1);
                org.junit.Assert.fail("Expected IOException when SHA-256 schema hash changes");
            } catch (IOException expected) {
                // Expected fail-closed behavior
            }
        } finally {
            GboardRamblerPayloadCodec.testCacheDirOverride = null;
            deleteTree(tmpDir);
        }
    }

    private static long countStreamBytes(InputStream in) throws IOException {
        long total = 0L;
        byte[] buf = new byte[16384];
        try (InputStream s = in) {
            int n;
            while ((n = s.read(buf)) >= 0) {
                total += n;
            }
        }
        return total;
    }

    private static void deleteTree(File target) {
        if (target == null || !target.exists()) return;
        File[] children = target.listFiles();
        if (children != null) {
            for (File c : children) deleteTree(c);
        }
        target.delete();
    }

    private static File findRepoRoot() {
        File dir = new File(".").getAbsoluteFile();
        for (int i = 0; i < 8 && dir != null; i++) {
            if (new File(dir, MANIFEST_REL_PATH).isFile()) {
                return dir;
            }
            dir = dir.getParentFile();
        }
        return null;
    }

    private static final class MiniJsonParser {
        private final String s;
        private int pos;

        MiniJsonParser(String s) {
            this.s = s;
        }

        Object parseValue() {
            skipWs();
            if (pos >= s.length()) throw new IllegalArgumentException("Unexpected end of JSON");
            char c = s.charAt(pos);
            if (c == '{') return parseObject();
            if (c == '[') return parseArray();
            if (c == '"') return parseString();
            if (c == 't') { pos += 4; return Boolean.TRUE; }
            if (c == 'f') { pos += 5; return Boolean.FALSE; }
            if (c == 'n') { pos += 4; return null; }
            int start = pos;
            while (pos < s.length()) {
                char ch = s.charAt(pos);
                if ((ch >= '0' && ch <= '9') || ch == '-' || ch == '+' || ch == '.' || ch == 'e' || ch == 'E') {
                    pos++;
                } else {
                    break;
                }
            }
            String num = s.substring(start, pos);
            return (num.indexOf('.') >= 0 || num.indexOf('e') >= 0 || num.indexOf('E') >= 0)
                    ? Double.valueOf(num) : Long.valueOf(num);
        }

        private Map<String, Object> parseObject() {
            pos++;
            Map<String, Object> map = new LinkedHashMap<>();
            skipWs();
            if (pos < s.length() && s.charAt(pos) == '}') {
                pos++;
                return map;
            }
            while (true) {
                skipWs();
                String key = parseString();
                skipWs();
                if (s.charAt(pos) != ':') throw new IllegalArgumentException("Expected ':'");
                pos++;
                map.put(key, parseValue());
                skipWs();
                char c = s.charAt(pos++);
                if (c == '}') return map;
                if (c != ',') throw new IllegalArgumentException("Expected ',' or '}'");
            }
        }

        private List<Object> parseArray() {
            pos++;
            List<Object> list = new ArrayList<>();
            skipWs();
            if (pos < s.length() && s.charAt(pos) == ']') {
                pos++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWs();
                char c = s.charAt(pos++);
                if (c == ']') return list;
                if (c != ',') throw new IllegalArgumentException("Expected ',' or ']'");
            }
        }

        private String parseString() {
            if (s.charAt(pos++) != '"') throw new IllegalArgumentException("Expected '\"'");
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c == '\\') {
                    char esc = s.charAt(pos++);
                    if (esc == '"' || esc == '\\' || esc == '/') sb.append(esc);
                    else if (esc == 'n') sb.append('\n');
                    else if (esc == 'r') sb.append('\r');
                    else if (esc == 't') sb.append('\t');
                    else if (esc == 'b') sb.append('\b');
                    else if (esc == 'f') sb.append('\f');
                    else if (esc == 'u') {
                        sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Unterminated string");
        }

        private void skipWs() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
        }
    }
}
