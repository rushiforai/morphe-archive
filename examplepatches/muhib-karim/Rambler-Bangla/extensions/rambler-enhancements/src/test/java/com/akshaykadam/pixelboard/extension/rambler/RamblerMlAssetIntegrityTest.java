package com.akshaykadam.pixelboard.extension.rambler;

import static org.junit.Assert.*;

import org.junit.Test;

import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.zip.GZIPInputStream;

public final class RamblerMlAssetIntegrityTest {
    private static final String MANIFEST_REL = "tests/fixtures/rambler_ml_manifest.json";
    private static final String ASSET_DIR_REL = "extensions/rambler-enhancements/src/main/resources/rambler_ml";
    private static final String JAVA_PKG = "com.akshaykadam.pixelboard.extension.rambler.";

    @SuppressWarnings("unchecked")
    @Test
    public void everyShippedMlAssetMatchesPinnedSha256ManifestAndJavaConstants() throws Exception {
        File repoRoot = findRepoRoot(); assertNotNull(repoRoot);
        File manifestFile = new File(repoRoot, MANIFEST_REL); assertTrue(manifestFile.isFile());
        String rawJson = new String(Files.readAllBytes(manifestFile.toPath()), StandardCharsets.UTF_8);
        Map<String, Object> root = (Map<String, Object>) new MiniJsonParser(rawJson).parseValue();
        List<Object> assets = (List<Object>) root.get("assets");
        assertEquals(11, assets.size());

        Set<String> manifested = new LinkedHashSet<>();
        for (Object item : assets) {
            Map<String, Object> e = (Map<String, Object>) item;
            String name = (String) e.get("asset_name"), clsName = (String) e.get("java_class"),
                    af = (String) e.get("java_asset_field"), sf = (String) e.get("java_sha256_field"),
                    gzSha = (String) e.get("gz_sha256"), rawSha = (String) e.get("raw_sha256");
            long gzBytes = ((Number) e.get("gz_bytes")).longValue(), rawBytes = ((Number) e.get("raw_bytes")).longValue();
            manifested.add(name);

            Class<?> cls = Class.forName(JAVA_PKG + clsName);
            Field f1 = cls.getDeclaredField(af); f1.setAccessible(true); assertEquals(name, f1.get(null));
            Field f2 = cls.getDeclaredField(sf); f2.setAccessible(true); assertEquals(gzSha, f2.get(null));
            assertEquals(gzBytes, countStreamBytes(GboardRamblerPayloadCodec.openAssetStream(name)));
            assertEquals(gzSha, GboardRamblerPayloadCodec.sha256AssetHex(name));
            try (GZIPInputStream gis = GboardRamblerPayloadCodec.openGzipAsset(name, 16384)) { assertEquals(rawBytes, countStreamBytes(gis)); }
            assertEquals(rawSha, GboardRamblerPayloadCodec.sha256GunzipAssetHex(name));
        }

        File assetDir = new File(repoRoot, ASSET_DIR_REL); assertTrue(assetDir.isDirectory());
        File[] disk = assetDir.listFiles(); assertNotNull(disk);
        Set<String> onDisk = new LinkedHashSet<>();
        for (File f : disk) if (f.isFile()) onDisk.add(f.getName());
        assertEquals(manifested, onDisk);
    }

    @Test
    public void mmapBinaryCacheInvalidatesOnSchemaMismatchAndLoadsCleanly() throws Exception {
        File tmpDir = Files.createTempDirectory("rambler_asset_integrity_cache").toFile();
        try {
            GboardRamblerPayloadCodec.testCacheDirOverride = tmpDir;
            assertEquals(GboardRamblerBanglaLexiconData.VALID_COUNT, GboardRamblerBanglaLexicon.loadBlockingForTesting());
            assertEquals(GboardRamblerBanglaLMData.VOCAB_COUNT, GboardRamblerBanglaLM.loadBlockingForTesting());

            File cacheDir = GboardRamblerPayloadCodec.resolveUnlockedCacheDir(); assertNotNull(cacheDir);
            int magic = 0x52425348, hash = GboardRamblerBanglaLMData.ASSET_SHA256.hashCode();
            assertTrue(GboardRamblerPayloadCodec.writeBinaryCacheAtomic(cacheDir, "schema_pin.bin", magic, 1, hash,
                    (ch, buf) -> GboardRamblerPayloadCodec.writeAlignedByteArray(ch, buf, new byte[]{7, 8})));
            File pinned = new File(cacheDir, "schema_pin.bin");
            assertNotNull(GboardRamblerPayloadCodec.mapCacheFileReadOnly(pinned, magic, 1, hash));
            try { GboardRamblerPayloadCodec.mapCacheFileReadOnly(pinned, magic, 1, hash ^ 1); fail(); } catch (IOException expected) {}
        } finally { GboardRamblerPayloadCodec.testCacheDirOverride = null; deleteTree(tmpDir); }
    }

    private static long countStreamBytes(InputStream in) throws IOException {
        long tot = 0L; byte[] buf = new byte[16384];
        try (InputStream s = in) { for (int n; (n = s.read(buf)) >= 0; ) tot += n; }
        return tot;
    }
    private static void deleteTree(File t) {
        if (t == null || !t.exists()) return;
        File[] ch = t.listFiles(); if (ch != null) for (File c : ch) deleteTree(c);
        t.delete();
    }
    private static File findRepoRoot() {
        for (File d = new File(".").getAbsoluteFile(); d != null; d = d.getParentFile())
            if (new File(d, MANIFEST_REL).isFile()) return d;
        return null;
    }

    private static final class MiniJsonParser {
        private final String s; private int pos;
        MiniJsonParser(String s) { this.s = s; }
        Object parseValue() {
            ws(); if (pos >= s.length()) throw new IllegalArgumentException();
            char c = s.charAt(pos);
            if (c == '{') return parseObj(); if (c == '[') return parseArr(); if (c == '"') return parseStr();
            if (c == 't') { pos += 4; return Boolean.TRUE; } if (c == 'f') { pos += 5; return Boolean.FALSE; } if (c == 'n') { pos += 4; return null; }
            int st = pos;
            while (pos < s.length() && ("0123456789-+.eE".indexOf(s.charAt(pos)) >= 0)) pos++;
            String num = s.substring(st, pos);
            return (num.indexOf('.') >= 0 || num.indexOf('e') >= 0 || num.indexOf('E') >= 0) ? Double.valueOf(num) : Long.valueOf(num);
        }
        private Map<String, Object> parseObj() {
            pos++; Map<String, Object> m = new LinkedHashMap<>(); ws();
            if (pos < s.length() && s.charAt(pos) == '}') { pos++; return m; }
            while (true) {
                ws(); String k = parseStr(); ws(); if (s.charAt(pos++) != ':') throw new IllegalArgumentException();
                m.put(k, parseValue()); ws(); char c = s.charAt(pos++);
                if (c == '}') return m; if (c != ',') throw new IllegalArgumentException();
            }
        }
        private List<Object> parseArr() {
            pos++; List<Object> l = new ArrayList<>(); ws();
            if (pos < s.length() && s.charAt(pos) == ']') { pos++; return l; }
            while (true) {
                l.add(parseValue()); ws(); char c = s.charAt(pos++);
                if (c == ']') return l; if (c != ',') throw new IllegalArgumentException();
            }
        }
        private String parseStr() {
            if (s.charAt(pos++) != '"') throw new IllegalArgumentException();
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++); if (c == '"') return sb.toString();
                if (c == '\\') {
                    char e = s.charAt(pos++);
                    if (e == '"' || e == '\\' || e == '/') sb.append(e);
                    else if (e == 'n') sb.append('\n'); else if (e == 'r') sb.append('\r'); else if (e == 't') sb.append('\t');
                    else if (e == 'b') sb.append('\b'); else if (e == 'f') sb.append('\f');
                    else if (e == 'u') { sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16)); pos += 4; }
                } else sb.append(c);
            }
            throw new IllegalArgumentException();
        }
        private void ws() { while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++; }
    }
}
