/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.content.Context;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;

/**
 * Data-only, integrity-verified offline/external language pack manager for Aurora X0R.
 *
 * <p>Stores and loads versioned JSON / GZIP-JSON translation packs inside the host app's private
 * {@code files/aurora_l10n/packs/} directory without requiring root, system modifications, or
 * executable code loading. Supports SHA-256 verification and automatic rollback to {@code .bak}.
 */
public final class AuroraLanguagePackManager {
    private static final String DIR_NAME = "aurora_l10n";
    private static final String PACKS_DIR = "packs";
    private static final int MAX_PACK_BYTES = 512 * 1024; // 512 KB cap per data-only pack

    private static final ConcurrentHashMap<String, String[]> RUNTIME_PACKS = new ConcurrentHashMap<>();
    private static volatile File packsRoot;

    private AuroraLanguagePackManager() { }

    public static void init(Context context) {
        if (context == null) return;
        try {
            File base = context.getApplicationContext().getFilesDir();
            if (base == null) return;
            File dir = new File(new File(base, DIR_NAME), PACKS_DIR);
            if (!dir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                dir.mkdirs();
            }
            packsRoot = dir;
        } catch (Throwable ignored) { }
    }

    /** Returns an installed override value for (bcp47, keyId), or null if none installed. */
    public static String getOverride(String bcp47, int keyId) {
        if (bcp47 == null || keyId < 0 || keyId >= AuroraGlobalStrings.KEY_COUNT) return null;
        String norm = normalizeTag(bcp47);
        String[] table = RUNTIME_PACKS.get(norm);
        if (table == null && packsRoot != null) {
            table = loadPackFromDisk(norm);
            if (table != null) {
                RUNTIME_PACKS.put(norm, table);
            }
        }
        if (table != null && keyId < table.length) {
            String val = table[keyId];
            if (val != null && !val.isEmpty()) return val;
        }
        return null;
    }

    /**
     * Installs a data-only JSON language pack after verifying optional SHA-256 digest and
     * validating UTF-8 / placeholder safety. Preserves previous pack as {@code .bak} for rollback.
     */
    public static boolean installPack(Context context, String bcp47, byte[] rawJsonOrGz, String expectedSha256Hex) {
        if (bcp47 == null || rawJsonOrGz == null || rawJsonOrGz.length == 0 || rawJsonOrGz.length > MAX_PACK_BYTES) {
            return false;
        }
        if (context != null && packsRoot == null) init(context);
        if (expectedSha256Hex != null && !expectedSha256Hex.trim().isEmpty()) {
            String actual = sha256Hex(rawJsonOrGz);
            if (!expectedSha256Hex.trim().equalsIgnoreCase(actual)) {
                return false;
            }
        }
        try {
            String jsonText = decodeUtf8OrGzip(rawJsonOrGz);
            Map<String, String> parsed = parseValidatedCatalog(jsonText);
            if (parsed.isEmpty()) return false;

            String norm = normalizeTag(bcp47);
            String[] table = mapToKeyTable(parsed);
            RUNTIME_PACKS.put(norm, table);

            if (packsRoot != null) {
                File target = new File(packsRoot, safeFilename(norm) + ".json");
                File backup = new File(packsRoot, safeFilename(norm) + ".json.bak");
                if (target.exists()) {
                    //noinspection ResultOfMethodCallIgnored
                    target.renameTo(backup);
                }
                try (FileOutputStream fos = new FileOutputStream(target)) {
                    fos.write(jsonText.getBytes(StandardCharsets.UTF_8));
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Rolls back an installed language pack to its previous {@code .bak} version if present. */
    public static boolean rollbackPack(String bcp47) {
        if (bcp47 == null || packsRoot == null) return false;
        String norm = normalizeTag(bcp47);
        File target = new File(packsRoot, safeFilename(norm) + ".json");
        File backup = new File(packsRoot, safeFilename(norm) + ".json.bak");
        if (!backup.isFile()) return false;
        if (target.exists()) {
            //noinspection ResultOfMethodCallIgnored
            target.delete();
        }
        boolean ok = backup.renameTo(target);
        RUNTIME_PACKS.remove(norm);
        return ok;
    }

    /** Registers an in-memory pack (useful for unit tests and dynamic bundles). */
    public static void registerInMemoryPack(String bcp47, Map<String, String> entries) {
        if (bcp47 == null || entries == null || entries.isEmpty()) return;
        RUNTIME_PACKS.put(normalizeTag(bcp47), mapToKeyTable(entries));
    }

    public static void clearInMemoryPacks() {
        RUNTIME_PACKS.clear();
    }

    private static String[] loadPackFromDisk(String norm) {
        if (packsRoot == null) return null;
        File f = new File(packsRoot, safeFilename(norm) + ".json");
        if (!f.isFile() || f.length() > MAX_PACK_BYTES) return null;
        try (FileInputStream fis = new FileInputStream(f)) {
            byte[] buf = new byte[(int) f.length()];
            int read = 0;
            while (read < buf.length) {
                int r = fis.read(buf, read, buf.length - read);
                if (r < 0) break;
                read += r;
            }
            String text = new String(buf, 0, read, StandardCharsets.UTF_8);
            Map<String, String> parsed = parseValidatedCatalog(text);
            return parsed.isEmpty() ? null : mapToKeyTable(parsed);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Map<String, String> parseValidatedCatalog(String jsonText) {
        if (jsonText == null || jsonText.trim().isEmpty()) return Collections.emptyMap();
        try {
            JSONObject obj = new JSONObject(jsonText);
            HashMap<String, String> out = new HashMap<>();
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                Object v = obj.opt(k);
                if (v instanceof String) {
                    String s = ((String) v).trim();
                    if (!s.isEmpty() && !containsControlChars(s)) {
                        out.put(k, s);
                    }
                }
            }
            return out;
        } catch (Throwable ignored) {
            return Collections.emptyMap();
        }
    }

    private static String[] mapToKeyTable(Map<String, String> entries) {
        String[] table = new String[AuroraGlobalStrings.KEY_COUNT];
        for (Map.Entry<String, String> e : entries.entrySet()) {
            int idx = AuroraGlobalStrings.keyIndex(e.getKey());
            if (idx >= 0 && idx < table.length) {
                table[idx] = e.getValue();
            }
        }
        return table;
    }

    private static boolean containsControlChars(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\r' && c != '\t') return true;
        }
        return false;
    }

    private static final int MAX_DECOMPRESSED_CHARS = 512 * 1024;

    private static String decodeUtf8OrGzip(byte[] raw) throws Exception {
        if (raw.length >= 2 && (raw[0] == (byte) 0x1F) && (raw[1] == (byte) 0x8B)) {
            try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(raw));
                 BufferedReader br = new BufferedReader(new InputStreamReader(gis, StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                char[] buf = new char[4096];
                int n;
                while ((n = br.read(buf)) != -1) {
                    if (sb.length() + n > MAX_DECOMPRESSED_CHARS) {
                        throw new IllegalStateException("Decompressed language pack exceeds safety limit");
                    }
                    sb.append(buf, 0, n);
                }
                return sb.toString();
            }
        }
        return new String(raw, StandardCharsets.UTF_8);
    }

    private static String sha256Hex(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format(Locale.ROOT, "%02x", b & 0xFF));
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String normalizeTag(String tag) {
        return tag.trim().replace('_', '-').toLowerCase(Locale.ROOT);
    }

    private static String safeFilename(String norm) {
        return norm.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
