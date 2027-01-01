package app.mcpengu.extension.sbrextensions;


import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

import org.json.JSONObject;

/**
 * Packs an unpacked extension (directory or zip) into a CRX3 container Samsung's native
 * `LaunchInstallCrx` accepts, using a freshly generated RSA-2048 key per extension so
 * the extension id is stable and derived exactly like Samsung's own bundled CRXs.
 *
 * CRX3 layout (verified against Samsung's assets/webtrans.crx):
 *   magic "Cr24" | version u32 = 3 | header_len u32 | header | zip archive
 *   header = protobuf CrxFileHeader {
 *     repeated AsymmetricKeyProof sha2_with_rsa = 2;        // tag 0x12, twice
 *     SignedData signed_header_data = 10000;
 *   }
 *   AsymmetricKeyProof = { bytes public_key = 1; bytes signature = 2; }
 *   SignedData = { bytes sha256 = 1; }                      // sha256(SPKI)[0:16]
 *   extension id = hex(sha256(SPKI))[0:32] with 0-f -> a-p.
 */
final class CrxBuilder {
    static final String ALPHABET = "abcdefghijklmnop";
    private static final int RSA_KEY_BITS = 2048;
    private static final int MAX_CRX_HEADER_BYTES = 1024 * 1024;
    private static final int MAX_ZIP_ENTRIES = 10_000;
    private static final long MAX_ZIP_UNCOMPRESSED_BYTES = 128L * 1024 * 1024;
    static final int MAX_MANIFEST_BYTES = 2 * 1024 * 1024;
    private static final java.util.regex.Pattern MSG_PATTERN =
            java.util.regex.Pattern.compile("__MSG_([A-Za-z0-9_@]+)__");

    private CrxBuilder() { }

    /** Derives the Samsung/Chromium extension id from an SPKI public key. */
    static String idForPublicKey(byte[] spki) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(spki);
            StringBuilder sb = new StringBuilder(32);
            for (int i = 0; i < 16; i++) {
                sb.append(ALPHABET.charAt((hash[i] & 0xF0) >> 4));
                sb.append(ALPHABET.charAt(hash[i] & 0x0F));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    /** Reads the SPKI public key from a CRX3 file, or null when the file is not CRX3. */
    static byte[] crx3PublicKey(File crx) {
        try (FileInputStream in = new FileInputStream(crx)) {
            byte[] head = new byte[12];
            byte[] got = readFully(in, head);
            if (got == null || got.length != 12) return null;
            if (head[0] != 'C' || head[1] != 'r' || head[2] != '2' || head[3] != '4') return null;
            if (u32(head, 4) != 3) return null;
            int len = u32(head, 8);
            if (len <= 0 || len > MAX_CRX_HEADER_BYTES) return null;
            byte[] hdr = new byte[len];
            if (readFully(in, hdr).length != len) return null;
            byte[] developerKey = developerKey(hdr);
            return developerKey != null ? developerKey : spkiFromHeader(hdr);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Reads and cryptographically verifies the CRX3 developer signature over
     * {@code "CRX3 SignedData\0" + LE32(signedData.length) + signedData + zip}.
     * Returns the verified SPKI public key, or null when malformed, truncated, or forged.
     */
    static byte[] verifyCrx3PublicKey(File crx) {
        try (FileInputStream in = new FileInputStream(crx)) {
            byte[] head = new byte[12];
            byte[] got = readFully(in, head);
            if (got == null || got.length != 12) return null;
            if (head[0] != 'C' || head[1] != 'r' || head[2] != '2' || head[3] != '4') return null;
            if (u32(head, 4) != 3) return null;
            int len = u32(head, 8);
            if (len <= 0 || len > MAX_CRX_HEADER_BYTES) return null;
            byte[] hdr = new byte[len];
            if (readFully(in, hdr).length != len) return null;

            byte[] signedData = null;
            java.util.List<byte[]> rsaProofs = new java.util.ArrayList<>();
            java.util.List<byte[]> ecProofs = new java.util.ArrayList<>();
            int[] pos = {0};
            while (pos[0] < hdr.length) {
                long tag = varint(hdr, pos);
                int field = (int) (tag >>> 3);
                int wire = (int) (tag & 7);
                if (wire != 2) {
                    if (wire == 0) varint(hdr, pos);
                    else if (wire == 1) pos[0] += 8;
                    else if (wire == 5) pos[0] += 4;
                    else return null;
                    continue;
                }
                long rawFlen = varint(hdr, pos);
                if (rawFlen < 0 || rawFlen > hdr.length - pos[0]) return null;
                int flen = (int) rawFlen;
                byte[] value = java.util.Arrays.copyOfRange(hdr, pos[0], pos[0] + flen);
                pos[0] += flen;
                if (field == 10000) signedData = value;
                else if (field == 2) rsaProofs.add(value);
                else if (field == 3) ecProofs.add(value);
            }
            if (signedData == null) return null;
            byte[] crxId = lengthDelimited(signedData, 1);
            if (crxId == null || crxId.length != 16) return null;

            byte[] matchedKey = null;
            byte[] matchedSig = null;
            String keyAlg = null;
            String sigAlg = null;
            MessageDigest sha = MessageDigest.getInstance("SHA-256");

            for (byte[] proof : rsaProofs) {
                byte[] k = lengthDelimited(proof, 1);
                byte[] s = lengthDelimited(proof, 2);
                if (k == null || s == null) continue;
                if (java.util.Arrays.equals(java.util.Arrays.copyOf(sha.digest(k), 16), crxId)) {
                    matchedKey = k;
                    matchedSig = s;
                    keyAlg = "RSA";
                    sigAlg = "SHA256withRSA";
                    break;
                }
            }
            if (matchedKey == null) {
                for (byte[] proof : ecProofs) {
                    byte[] k = lengthDelimited(proof, 1);
                    byte[] s = lengthDelimited(proof, 2);
                    if (k == null || s == null) continue;
                    if (java.util.Arrays.equals(java.util.Arrays.copyOf(sha.digest(k), 16), crxId)) {
                        matchedKey = k;
                        matchedSig = s;
                        keyAlg = "EC";
                        sigAlg = "SHA256withECDSA";
                        break;
                    }
                }
            }
            if (matchedKey == null) return null;

            PublicKey pub = KeyFactory.getInstance(keyAlg)
                    .generatePublic(new X509EncodedKeySpec(matchedKey));
            Signature verifier = Signature.getInstance(sigAlg);
            verifier.initVerify(pub);
            verifier.update("CRX3 SignedData\0".getBytes(StandardCharsets.US_ASCII));
            int slen = signedData.length;
            verifier.update(new byte[]{
                    (byte) slen, (byte) (slen >>> 8), (byte) (slen >>> 16), (byte) (slen >>> 24)
            });
            verifier.update(signedData);
            byte[] buf = new byte[65536];
            long zipBytes = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                zipBytes += n;
                if (zipBytes > MAX_ZIP_UNCOMPRESSED_BYTES) return null;
                verifier.update(buf, 0, n);
            }
            if (zipBytes <= 0) return null;
            return verifier.verify(matchedSig) ? matchedKey : null;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * The key that defines the extension id, from a CRX3 header (crx3.proto).
     *
     * Web Store CRXs carry two RSA proofs, the developer's and Google's publisher proof,
     * so "the first SPKI in the header" may be Google's key and yield a wrong id. Chromium
     * takes the id from {@code signed_header_data.crx_id} (field 10000 -> SignedData
     * field 1) and accepts the proof whose SHA-256 prefix equals it; this does the same.
     * Returns null when the header has no signed data or no matching RSA proof.
     */
    private static byte[] developerKey(byte[] hdr) {
        try {
            byte[] crxId = null;
            java.util.List<byte[]> keys = new java.util.ArrayList<>();
            int[] pos = {0};
            while (pos[0] < hdr.length) {
                long tag = varint(hdr, pos);
                int field = (int) (tag >>> 3);
                int wire = (int) (tag & 7);
                if (wire != 2) {
                    if (wire == 0) varint(hdr, pos);
                    else if (wire == 1) pos[0] += 8;
                    else if (wire == 5) pos[0] += 4;
                    else return null;
                    continue;
                }
                long rawLen = varint(hdr, pos);
                if (rawLen < 0 || rawLen > hdr.length - pos[0]) return null;
                int len = (int) rawLen;
                byte[] value = java.util.Arrays.copyOfRange(hdr, pos[0], pos[0] + len);
                pos[0] += len;
                if (field == 10000) {
                    crxId = lengthDelimited(value, 1);
                } else if (field == 2) {
                    byte[] key = lengthDelimited(value, 1);
                    if (key != null) keys.add(key);
                }
            }
            if (crxId == null || crxId.length != 16) return null;
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            for (byte[] key : keys) {
                byte[] hash = sha.digest(key);
                if (java.util.Arrays.equals(java.util.Arrays.copyOf(hash, 16), crxId)) return key;
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    /** The first length-delimited value of {@code field} in a protobuf message, or null. */
    private static byte[] lengthDelimited(byte[] msg, int field) {
        int[] pos = {0};
        while (pos[0] < msg.length) {
            long tag = varint(msg, pos);
            int wire = (int) (tag & 7);
            if (wire == 0) {
                varint(msg, pos);
            } else if (wire == 2) {
                long rawLen = varint(msg, pos);
                if (rawLen < 0 || rawLen > msg.length - pos[0]) return null;
                int len = (int) rawLen;
                if ((int) (tag >>> 3) == field) {
                    return java.util.Arrays.copyOfRange(msg, pos[0], pos[0] + len);
                }
                pos[0] += len;
            } else if (wire == 1) {
                pos[0] += 8;
            } else if (wire == 5) {
                pos[0] += 4;
            } else {
                return null;
            }
        }
        return null;
    }

    private static long varint(byte[] b, int[] pos) {
        long result = 0;
        for (int shift = 0; shift < 64 && pos[0] < b.length; shift += 7) {
            int x = b[pos[0]++] & 0xFF;
            result |= (long) (x & 0x7F) << shift;
            if ((x & 0x80) == 0) return result;
        }
        throw new IllegalArgumentException("bad varint");
    }

    /**
     * Reads manifest.json out of a CRX3 file, or null when it cannot be parsed.
     *
     * The zip must be addressed after the CRX header: the header holds random RSA material,
     * which can contain a local-file-header signature and make a whole-file ZipInputStream
     * read garbage.
     */
    static JSONObject manifest(File crx) {
        if (crx == null || !crx.isFile()) return null;
        Map<String, byte[]> entries = readZipEntries(crx, name -> {
            String norm = name.startsWith("./") ? name.substring(2) : name;
            return "manifest.json".equals(norm)
                    || (norm.startsWith("_locales/") && norm.endsWith("/messages.json"));
        }, MAX_MANIFEST_BYTES * 4L);
        return manifest(entries);
    }

    /** {@link #manifest(File)} for a zip already read with {@link #readZipAfterCrxHeader}. */
    static JSONObject manifest(Map<String, byte[]> zip) {
        if (zip == null) return null;
        byte[] manifestBytes = entryFor(zip, "manifest.json");
        if (manifestBytes == null || manifestBytes.length > MAX_MANIFEST_BYTES) return null;
        try {
            JSONObject manifest = new JSONObject(new String(manifestBytes, StandardCharsets.UTF_8));
            resolveMessages(manifest, zip);
            return manifest;
        } catch (Exception e) {
            return null;
        }
    }

    interface EntryFilter {
        boolean accept(String entryName);
    }

    static Map<String, byte[]> readZipEntries(File crx, EntryFilter filter, long maxSelectedBytes) {
        try (FileInputStream in = new FileInputStream(crx)) {
            byte[] head = new byte[12];
            if (readFully(in, head).length != 12) return null;
            boolean crx3 = head[0] == 'C' && head[1] == 'r' && head[2] == '2'
                    && head[3] == '4' && u32(head, 4) == 3;
            int hdrLen = crx3 ? u32(head, 8) : 0;
            if (crx3 && (hdrLen <= 0 || hdrLen > MAX_CRX_HEADER_BYTES)) return null;
            in.getChannel().position(crx3 ? 12L + hdrLen : 0L);
            Map<String, byte[]> entries = new HashMap<>();
            try (java.util.zip.ZipInputStream zis =
                         new java.util.zip.ZipInputStream(new java.io.BufferedInputStream(in, 32768))) {
                java.util.zip.ZipEntry entry;
                byte[] buffer = new byte[16384];
                long selectedBytes = 0;
                int count = 0;
                while ((entry = zis.getNextEntry()) != null) {
                    if (entry.isDirectory()) continue;
                    String name = entry.getName();
                    if (!isSafeZipEntryName(name)) return null;
                    if (++count > MAX_ZIP_ENTRIES) return null;
                    if (filter != null && !filter.accept(name)) continue;
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    int read;
                    while ((read = zis.read(buffer)) > 0) {
                        selectedBytes += read;
                        if (selectedBytes > maxSelectedBytes) return null;
                        out.write(buffer, 0, read);
                    }
                    entries.put(name, out.toByteArray());
                }
            }
            return entries;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Streams the zip payload that follows a CRX3 header into a name->bytes map.
     * The header holds random RSA material, which can contain a local-file-header
     * signature and make a whole-file ZipInputStream read garbage, so the stream
     * must start after the header.
     */
    static Map<String, byte[]> readZipAfterCrxHeader(File crx) {
        return readZipEntries(crx, null, MAX_ZIP_UNCOMPRESSED_BYTES);
    }

    private static boolean isSafeZipEntryName(String name) {
        if (name == null || name.isEmpty() || name.startsWith("/") || name.contains("\\")
                || name.indexOf('\0') >= 0) {
            return false;
        }
        for (String seg : name.split("/", -1)) {
            if ("..".equals(seg)) return false;
        }
        return true;
    }

    /**
     * The plain zip payload of a CRX3 file (everything after the header, repacked so it
     * can be fed to the build path like an ordinary zip), or null when it cannot be read
     * or holds no root manifest.
     */
    static byte[] zipPayload(File crx) {
        Map<String, byte[]> entries = readZipAfterCrxHeader(crx);
        if (entries == null || entryFor(entries, "manifest.json") == null) return null;
        try {
            return repack(entries);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Replaces {@code __MSG_key__} placeholders in the manifest's name and description
     * with the packaged default locale's messages, so the manager shows "Violentmonkey"
     * instead of the raw key. Placeholders without a message stay untouched.
     */
    private static void resolveMessages(JSONObject manifest, Map<String, byte[]> zip) {
        String locale = manifest.optString("default_locale", "");
        if (locale.isEmpty()) return;
        byte[] messagesBytes = entryFor(zip, "_locales/" + locale + "/messages.json");
        if (messagesBytes == null) return;
        JSONObject messages;
        try {
            messages = new JSONObject(new String(messagesBytes, StandardCharsets.UTF_8));
        } catch (Exception e) {
            return;
        }
        for (String field : new String[]{"name", "description"}) {
            String value = manifest.optString(field, null);
            if (value == null || !value.contains("__MSG_")) continue;
            java.util.regex.Matcher m = MSG_PATTERN.matcher(value);
            StringBuffer sb = new StringBuffer();
            while (m.find()) {
                String message = messages.optJSONObject(m.group(1)) != null
                        ? messages.optJSONObject(m.group(1)).optString("message", null) : null;
                m.appendReplacement(sb,
                        message == null ? m.group(0) : java.util.regex.Matcher.quoteReplacement(message));
            }
            m.appendTail(sb);
            try {
                manifest.put(field, sb.toString());
            } catch (Exception ignored) {
            }
        }
    }

    /** Finds the 294-byte RSA-2048 SPKI DER inside a CRX3 header. */
    private static byte[] spkiFromHeader(byte[] hdr) {
        int[] probe = {0x30, 0x82, 0x01, 0x22, 0x30, 0x0D};
        for (int i = 0; i + probe.length <= hdr.length; i++) {
            boolean match = true;
            for (int k = 0; k < probe.length; k++) {
                if ((hdr[i + k] & 0xFF) != probe[k]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                int len = Math.min(294, hdr.length - i);
                byte[] out = new byte[len];
                System.arraycopy(hdr, i, out, 0, len);
                return out;
            }
        }
        return null;
    }

    private static int u32(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16) | ((b[off + 3] & 0xFF) << 24);
    }

    /**
     * Builds a CRX3 file at {@code out} from the unpacked extension at {@code source}
     * (directory or zip file), returning the extension id. The RSA key pair is persisted
     * next to the CRX so rebuilds (updates) keep the same id.
     */
    static String build(File source, File keyDir, File out) throws Exception {
        return build(source, keyDir, out, out.getName());
    }

    /**
     * Builds a CRX3 file at {@code out}. {@code keyName} names the persisted RSA key so the
     * extension id is stable across re-imports even when {@code out} is a temp file.
     */
    static String build(File source, File keyDir, File out, String keyName) throws Exception {
        KeyPair pair = loadOrGenerate(keyDir, keyName);
        byte[] spki = pair.getPublic().getEncoded();
        Map<String, byte[]> entries = loadEntriesFromSource(source);
        applyUboShimInPlace(entries);
        applyOptionsShimInPlace(entries);
        applyTabsShimInPlace(entries);
        byte[] zip = repack(entries);
        // SignedData field: { crx_id(1) = sha256(SPKI)[0:16] }
        byte[] sha = MessageDigest.getInstance("SHA-256").digest(spki);
        byte[] signedData = new byte[18];
        signedData[0] = 0x0A;
        signedData[1] = 0x10;
        System.arraycopy(sha, 0, signedData, 2, 16);

        // Per crx3.proto, every proof signs:
        //   "CRX3 SignedData\0" + LE32(len(signed_header_data)) + signed_header_data + archive
        byte[] prefix = "CRX3 SignedData\0".getBytes(StandardCharsets.UTF_8);
        Signature sig = Signature.getInstance("SHA256withRSA");
        sig.initSign(pair.getPrivate());
        sig.update(prefix);
        sig.update(new byte[]{(byte) signedData.length, 0, 0, 0});
        sig.update(signedData);
        sig.update(zip);
        byte[] signature = sig.sign();

        byte[] header = buildHeader(spki, signature, signedData);

        try (java.io.BufferedOutputStream fos = new java.io.BufferedOutputStream(new FileOutputStream(out), 32768)) {
            fos.write(new byte[]{'C', 'r', '2', '4'});
            writeU32(fos, 3);
            writeU32(fos, header.length);
            fos.write(header);
            fos.write(zip);
        }
        return idForPublicKey(spki);
    }

    private static byte[] buildHeader(byte[] spki, byte[] signature, byte[] signedData) throws Exception {
        // AsymmetricKeyProof { public_key(1) = SPKI, signature(2) = sig }
        ByteArrayOutputStream proof = new ByteArrayOutputStream();
        proof.write(0x0A);
        writeVarint(proof, spki.length);
        proof.write(spki, 0, spki.length);
        proof.write(0x12);
        writeVarint(proof, signature.length);
        proof.write(signature, 0, signature.length);
        byte[] proofBytes = proof.toByteArray();


        // CrxFileHeader: AsymmetricKeyProof in field 1 AND field 2 (as in Samsung's own webtrans.crx),
        // signed_header_data = field 10000.
        ByteArrayOutputStream hdr = new ByteArrayOutputStream();
        for (int i = 1; i <= 2; i++) {
            int tag = (i << 3) | 2;
            writeVarint(hdr, tag);
            writeVarint(hdr, proofBytes.length);
            hdr.write(proofBytes, 0, proofBytes.length);
        }
        // field 10000, wire 2 -> tag varint 0x82 0xF0 0x04
        writeVarint(hdr, (10000 << 3) | 2);
        writeVarint(hdr, signedData.length);
        hdr.write(signedData, 0, signedData.length);
        return hdr.toByteArray();
    }

    private static void writeVarint(ByteArrayOutputStream out, int value) {
        while ((value & 0xFFFFFF80) != 0) {
            out.write((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        out.write(value);
    }

    private static void writeU32(java.io.OutputStream fos, int v) throws Exception {
        fos.write(v & 0xFF);
        fos.write((v >> 8) & 0xFF);
        fos.write((v >> 16) & 0xFF);
        fos.write((v >> 24) & 0xFF);
    }

    /** File name of the injected compatibility shim inside the packed extension. */
    private static final String SHIM_FILE = "sbx-compat.js";
    /** File name of the injected tabs shim when a background.page HTML is used. */
    private static final String TABS_SHIM_FILE = "sbx-tabs-shim.js";

    /** Marks the storage.managed shim so an archive is never shimmed twice. */
    private static final String MANAGED_SHIM_MARKER = "sbx-managed-shim";
    /** Marks the chrome.privacy stub in the same injected block. */
    private static final String PRIVACY_SHIM_MARKER = "sbx-privacy-shim";
    /** Marks the chrome.tabs shim (query is a silent no-op in SIX). */
    private static final String TABS_SHIM_MARKER = "sbx-tabs-shim";
    private static final String WEBEXT_FILE = "js/webext.js";

    /**
     * Injects a compatibility shim into packed extensions whose popup cannot open the
     * extension's own options page.
     *
     * Samsung's SIX runtime is built from a Chromium with Android extension support, where
     * {@code runtime.openOptionsPage()} is compiled out; the call fails with "Could not
     * create an options page" and any UI that relies on it (uBlock Origin Lite's dashboard
     * gear, for one) is dead. The shim re-implements it on top of {@code chrome.tabs.create},
     * which the runtime does implement.
     *
     * Only extensions that declare both an action popup and an options page are touched, and
     * only the popup HTML is rewritten - the smallest change that makes the gear work without
     * disturbing extension logic or its CSP.
     */
    private static void applyOptionsShimInPlace(Map<String, byte[]> entries) {
        try {
            byte[] manifestBytes = entryFor(entries, "manifest.json");
            if (manifestBytes == null || manifestBytes.length > MAX_MANIFEST_BYTES) return;
            JSONObject manifest = new JSONObject(new String(manifestBytes, StandardCharsets.UTF_8));

            String popup = null;
            JSONObject action = manifest.optJSONObject("action");
            if (action == null) action = manifest.optJSONObject("browser_action");
            if (action != null) popup = action.optString("default_popup", null);

            String optionsPage = manifest.optString("options_page", null);
            if (optionsPage == null || optionsPage.isEmpty()) {
                JSONObject optionsUi = manifest.optJSONObject("options_ui");
                if (optionsUi != null) optionsPage = optionsUi.optString("page", null);
            }
            if (popup == null || popup.isEmpty() || optionsPage == null || optionsPage.isEmpty()) {
                return;
            }
            // A page served from a subdirectory cannot be reached by the root-relative URL
            // the shim builds; leave those alone rather than injecting a broken link.
            if (popup.contains("/") || popup.contains("\\")) return;

            String popupKey = entries.containsKey(popup) ? popup
                    : (entries.containsKey("./" + popup) ? "./" + popup : null);
            if (popupKey == null) return;
            byte[] popupBytes = entries.get(popupKey);
            if (popupBytes == null) return;
            String html = new String(popupBytes, StandardCharsets.UTF_8);

            // Classic scripts execute before deferred module scripts, so the shim is in
            // place no matter how the popup loads its own code.
            int headIdx = html.indexOf("<head");
            int headEnd = headIdx >= 0 ? html.indexOf(">", headIdx) : -1;
            int insertAt = headEnd >= 0 ? headEnd + 1 : html.indexOf("<script");
            if (insertAt < 0) return;
            String tag = "<script src=\"/" + SHIM_FILE + "\"></script>";
            if (html.contains(tag)) return;

            entries.put(popupKey, (html.substring(0, insertAt) + tag + html.substring(insertAt))
                    .getBytes(StandardCharsets.UTF_8));
            entries.put(SHIM_FILE, buildShim(optionsPage).getBytes(StandardCharsets.UTF_8));
        } catch (Throwable ignored) {
            // Never block an install over a cosmetic compatibility shim.
        }
    }

    /**
     * Rewrites uBlock Origin's {@code js/webext.js} at install time with the compatibility
     * shims Samsung's SIX runtime needs. Two defects are covered, both of which stop uBO
     * before it can ever block a request:
     *
     * <ol>
     * <li>{@code chrome.storage.managed} is declared but its backing store is never wired
     * up, so a correctly formed {@code get()} never invokes its callback and uBO's startup
     * adminSettings read hangs forever. The wrapper races the native call with a 1s timer
     * that settles the read to an empty dict - the same result a browser with no managed
     * storage configured would produce.</li>
     * <li>Every {@code chrome.privacy.*} method is declared but unimplemented in the
     * browser process: the IPC it sends is an unknown extension message type, which makes
     * the browser kill the extension renderer ("Terminating extension renderer for bad IPC
     * message, reason 8" / "Bad extension message types.ChromeSetting.set"). uBO calls
     * {@code vAPI.browserSettings.set()} unconditionally during startup, so the background
     * page dies ~130 ms after launch and SIX reloads it every 3 s forever. The stub
     * replaces get/set/clear with callback-resolving no-ops and reports an empty
     * {@code onChange}.</li>
     * <li>{@code chrome.tabs.query} is a silent no-op in SIX: it resolves with an empty
     * array in every call shape (callback and promise) while
     * {@code windows.getAll({populate:true})} and {@code tabs.get(n)} list real tabs.
     * uBO's popup falls back to {@code tabId = ''} (messaging.js
     * {@code popupDataFromRequest}) and {@code tabs.executeScript('')} then throws
     * "No matching signature" on every popup poll; start.js's tab-to-pageStore binding
     * and broadcast.js are silently dead too. {@code query} is rebuilt on top of
     * {@code windows.getAll({populate:true})} (active/currentWindow/lastFocusedWindow/
     * windowId/url-pattern filtering, fragment-stripped match as Chrome does), and the
     * tabId-first functions ({@code get/executeScript/insertCSS/removeCSS/sendMessage/
     * update/reload}) coerce string tabIds - the empty string becomes {@code undefined}
     * (current tab), matching Chrome's optional-tabId signature.</li>
     * </ol>
     *
     * The intercepted file is uBO's classic-script {@code webext.js}, loaded before any
     * of its vAPI code aliases the chrome namespaces, so prepending the wrapper there
     * covers every call path ({@code promisifyNoFail(chrome.storage.managed, 'get')}
     * included, since that wrapper resolves through the callback we fire). Only archives
     * whose manifest name starts with "uBlock" and that contain the file are touched; the
     * user's extension zip itself stays pristine.
     */
    private static void applyUboShimInPlace(Map<String, byte[]> entries) {
        try {
            byte[] manifestBytes = entryFor(entries, "manifest.json");
            if (manifestBytes == null || manifestBytes.length > MAX_MANIFEST_BYTES) return;
            JSONObject manifest = new JSONObject(new String(manifestBytes, StandardCharsets.UTF_8));
            resolveMessages(manifest, entries);
            if (!manifest.optString("name", "").startsWith("uBlock")) return;

            byte[] webextBytes = entryFor(entries, WEBEXT_FILE);
            if (webextBytes == null) return;
            for (String key : new String[]{WEBEXT_FILE, "./" + WEBEXT_FILE}) {
                byte[] bytes = entries.get(key);
                if (bytes == null) continue;
                String content = new String(bytes, StandardCharsets.UTF_8);
                if (content.contains(MANAGED_SHIM_MARKER)) return;
                entries.put(key, (buildUboShim() + content)
                        .getBytes(StandardCharsets.UTF_8));
            }

            // uBO's assets.json declares the Peter Lowe list's local fallback as
            // "assets/thirdparties/pgl.yoyo.org/as/serverlist.txt", but upstream packages
            // the file without the .txt suffix ("…/as/serverlist") - an upstream filename
            // mismatch, older than this patch. When the remote fetch fails (SIX's
            // background fetch does not honour host permissions like Chrome's), uBO tries
            // the .txt alias first and logs its ERR_FILE_NOT_FOUND on the Errors page
            // before the real file loads. Copy the file under the declared alias so the
            // fallback chain is silent.
            byte[] serverlist = entryFor(entries, "assets/thirdparties/pgl.yoyo.org/as/serverlist");
            if (serverlist != null
                    && !entries.containsKey("assets/thirdparties/pgl.yoyo.org/as/serverlist.txt")) {
                entries.put("assets/thirdparties/pgl.yoyo.org/as/serverlist.txt", serverlist);
            }
        } catch (Throwable ignored) {
            // Never block an install over a compatibility shim.
        }
    }

    /** Reads all file entries of a zip archive into a name -> bytes map, order preserved. */
    private static Map<String, byte[]> readEntries(byte[] zip) throws Exception {
        Map<String, byte[]> entries = new LinkedHashMap<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zip))) {
            ZipEntry e;
            byte[] buf = new byte[65536];
            long totalBytes = 0;
            while ((e = zis.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                String name = e.getName();
                if (!isSafeZipEntryName(name)) {
                    throw new IllegalStateException("unsafe zip entry: " + name);
                }
                if (entries.size() >= MAX_ZIP_ENTRIES) {
                    throw new IllegalStateException("too many zip entries");
                }
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                int n;
                while ((n = zis.read(buf)) > 0) {
                    totalBytes += n;
                    if (totalBytes > MAX_ZIP_UNCOMPRESSED_BYTES) {
                        throw new IllegalStateException("zip payload exceeds size limit");
                    }
                    bos.write(buf, 0, n);
                }
                entries.put(name, bos.toByteArray());
            }
        }
        return entries;
    }

    private static byte[] repack(Map<String, byte[]> entries) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(bos)) {
            for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
                zos.putNextEntry(new ZipEntry(entry.getKey()));
                zos.write(entry.getValue());
                zos.closeEntry();
            }
        }
        return bos.toByteArray();
    }

    /**
     * Looks a zip entry up by name, tolerating archives that prefix entries with a "./".
     */
    static byte[] entryFor(Map<String, byte[]> entries, String name) {
        byte[] direct = entries.get(name);
        if (direct != null) return direct;
        return entries.get("./" + name);
    }

    private static String buildShim(String optionsPage) {
        return String.join("\n",
                "(function(){",
                "  var rt = (self.browser && self.browser.runtime) || (self.chrome && self.chrome.runtime);",
                "  if ( !rt ) { return; }",
                "  var url = null;",
                "  function openOptionsPage(cb) {",
                "    if ( url === null ) { url = rt.getURL(" + JSONObject.quote("/" + optionsPage) + "); }",
                "    var tabs = (self.browser && self.browser.tabs) || (self.chrome && self.chrome.tabs);",
                "    var result;",
                "    if ( tabs && typeof tabs.create === 'function' ) {",
                "      try { result = tabs.create({ url: url }); } catch (e) { result = undefined; }",
                "    }",
                "    if ( result && typeof result.then === 'function' ) {",
                "      result = result.catch(function(){ try { self.open(url, '_blank'); } catch (e) {} });",
                "    } else if ( result === undefined ) {",
                "      try { self.open(url, '_blank'); } catch (e) {}",
                "    }",
                "    if ( typeof cb === 'function' ) {",
                "      if ( result && typeof result.then === 'function' ) { result.then(cb, cb); } else { cb(); }",
                "    }",
                "    return result;",
                "  }",
                "  try {",
                "    Object.defineProperty(rt, 'openOptionsPage', {",
                "      value: openOptionsPage, configurable: true, writable: true });",
                "  } catch (e) {",
                "    try { rt.openOptionsPage = openOptionsPage; } catch (e2) {}",
                "  }",
                "})();",
                "");
    }

    /**
     * Marker-checkable install-time shims prepended to uBO's {@code js/webext.js}:
     * a {@code chrome.privacy} stub (every native call kills the renderer) and a
     * {@code chrome.storage.managed.get} wrapper (the native call never settles),
     * followed by {@link #buildTabsShim()} (chrome.tabs repairs, shared with the
     * generic {@link #applyTabsShim} path).
     */
    private static String buildUboShim() {
        return String.join("\n",
                "/* " + MANAGED_SHIM_MARKER + " + " + PRIVACY_SHIM_MARKER + ": Samsung's SIX"
                        + " runtime misdeclares two APIs uBO relies on at startup.",
                "   1. chrome.privacy.* is declared but unimplemented: each call sends an",
                "      unknown IPC message and the browser kills the extension renderer",
                "      (\"bad IPC message, reason 8\" / \"Bad extension message types.",
                "      ChromeSetting.set\"). uBO calls browserSettings.set() right after",
                "      its user settings load, so the background page dies ~130ms in and",
                "      SIX reloads it every 3s forever. Stubbed to callback-resolving",
                "      no-ops that report the setting as not controllable.",
                "   2. chrome.storage.managed.get() never invokes its callback, hanging",
                "      uBO's adminSettings read; raced against a 1s timer resolving {}.",
                "   Followed by the sbx-tabs-shim block (see buildTabsShim).",
                "   Injected by the browser patch at install time; the user's extension",
                "   zip stays pristine. */",
                "(function() {",
                "    if ( typeof chrome === 'undefined' || !(chrome instanceof Object) ) { return; }",
                "    const makeEvent = function() {",
                "        const noop = function() {};",
                "        return { addListener: noop, removeListener: noop, hasListener: () => false };",
                "    };",
                "    const stubSetting = function(entry) {",
                "        if ( !(entry instanceof Object) ) { return; }",
                "        if ( entry.__sbxPrivacyShim === true ) { return; }",
                "        const onDone = function(args) {",
                "            const cb = args.length && (args[args.length - 1] instanceof Function)",
                "                ? args[args.length - 1] : null;",
                "            if ( cb === null ) { return; }",
                "            try { cb({ value: undefined, levelOfControl: 'not_controllable' }); }",
                "            catch (ex) {}",
                "        };",
                "        const onVoid = function(args) {",
                "            const cb = args.length && (args[args.length - 1] instanceof Function)",
                "                ? args[args.length - 1] : null;",
                "            if ( cb !== null ) { try { cb(); } catch (ex) {} }",
                "        };",
                "        const define = function(name, fn) {",
                "            try {",
                "                Object.defineProperty(entry, name,",
                "                    { value: fn, configurable: true, writable: true });",
                "            } catch (ex) {",
                "                try { entry[name] = fn; } catch (ex2) {}",
                "            }",
                "        };",
                "        define('get', function(...args) { onDone(args); });",
                "        define('set', function(...args) { onVoid(args); });",
                "        define('clear', function(...args) { onVoid(args); });",
                "        define('onChange', makeEvent());",
                "        define('__sbxPrivacyShim', true);",
                "    };",
                "    if ( chrome.privacy instanceof Object ) {",
                "        for ( const category of Object.keys(chrome.privacy) ) {",
                "            const ns = chrome.privacy[category];",
                "            if ( !(ns instanceof Object) ) { continue; }",
                "            for ( const key of Object.keys(ns) ) {",
                "                if ( key === 'onChange' ) { continue; }",
                "                stubSetting(ns[key]);",
                "            }",
                "        }",
                "    }",
                "    if ( !(chrome.storage instanceof Object) ) { return; }",
                "    const mgmt = chrome.storage.managed;",
                "    if ( !(mgmt instanceof Object) ) { return; }",
                "    if ( (mgmt.get instanceof Function) === false ) { return; }",
                "    if ( mgmt.__sbxManagedShim === true ) { return; }",
                "    const wrapGet = function(...args) {",
                "        let cb = null;",
                "        if ( args.length && (args[args.length - 1] instanceof Function) ) {",
                "            cb = args.pop();",
                "        }",
                "        const settle = value => {",
                "            if ( cb !== null ) { try { cb(value); } catch (ex) {} }",
                "            return value instanceof Object ? value : {};",
                "        };",
                "        return new Promise(resolve => {",
                "            let done = false;",
                "            const timer = setTimeout(() => {",
                "                if ( done ) { return; }",
                "                done = true;",
                "                resolve(settle({}));",
                "            }, 1000);",
                "            try {",
                "                mgmt.__sbxOrigGet.apply(mgmt, [...args, function(...cbArgs) {",
                "                    void chrome.runtime.lastError;",
                "                    if ( done ) { return; }",
                "                    done = true;",
                "                    clearTimeout(timer);",
                "                    resolve(settle(cbArgs[0] instanceof Object ? cbArgs[0] : {}));",
                "                }]);",
                "            } catch (ex) {",
                "                if ( done ) { return; }",
                "                done = true;",
                "                clearTimeout(timer);",
                "                resolve(settle({}));",
                "            }",
                "        });",
                "    };",
                "    try {",
                "        Object.defineProperty(mgmt, '__sbxOrigGet',",
                "            { value: mgmt.get, configurable: true, writable: true });",
                "        Object.defineProperty(mgmt, 'get',",
                "            { value: wrapGet, configurable: true, writable: true });",
                "        Object.defineProperty(mgmt, '__sbxManagedShim',",
                "            { value: true, configurable: true, writable: true });",
                "    } catch (ex) {",
                "        try { mgmt.get = wrapGet; } catch (ex2) {}",
                "    }",
                "})();",
                "") + buildTabsShim();
    }
    /**
     * Marker-checkable chrome.tabs repair shim, injected into every packed extension
     * (uBO through {@link #buildUboShim()}, everything else through
     * {@link #applyTabsShim}).
     *
     * <p>SIX's {@code chrome.tabs.query} is a silent no-op: it resolves with an empty
     * array in every call shape (callback and promise) while
     * {@code windows.getAll({populate:true})} and {@code tabs.get(n)} list real tabs.
     * Extensions that enumerate tabs (uBO's start.js tab binding, broadcast.js,
     * Violentmonkey's tab registry) then hold stale or empty-string tab ids, which
     * produces "No matching signature" TypeErrors from {@code tabs.executeScript('')}
     * and "Unchecked runtime.lastError: No tab with id: N" from later calls.</p>
     *
     * <p>The shim rebuilds {@code query} on top of {@code windows.getAll({populate:true})}
     * (active/currentWindow/lastFocusedWindow/windowId/url-pattern/title/status/index/
     * pinned/discarded filtering; url patterns match against the fragment-stripped URL,
     * as Chrome documents), coerces string tabIds for the tabId-first functions (an
     * empty string becomes {@code undefined}, the current tab), and consumes
     * {@code chrome.runtime.lastError} in every wrapped callback so stale-tab calls
     * (tab closed between query and use) no longer log as "Unchecked
     * runtime.lastError". The consumption is synchronous within the original callback
     * invocation, so extension code that reads {@code chrome.runtime.lastError}
     * itself still sees it.</p>
     */
    private static String buildTabsShim() {
        return String.join("\n",
                "/* " + TABS_SHIM_MARKER + " */",
                "(function() {",
                "    if ( typeof chrome === 'undefined' || !(chrome instanceof Object) ) { return; }",
                "    const tabsNs = chrome.tabs;",
                "    if ( !(tabsNs instanceof Object) || typeof tabsNs.query !== 'function' ) { return; }",
                "    if ( tabsNs.__sbxTabsShim === true ) { return; }",
                "    if ( (chrome.windows instanceof Object) === false ) { return; }",
                "    const WIN = chrome.windows;",
                "    const WIC = typeof WIN.WINDOW_ID_CURRENT === 'number' ? WIN.WINDOW_ID_CURRENT : -2;",
                "    const call = function(fn, ...args) {",
                "        return new Promise(resolve => {",
                "            try { fn.call(WIN, ...args, r => resolve(r)); } catch (ex) { resolve(null); }",
                "        });",
                "    };",
                "    const escapeRe = function(s) {",
                "        return s.replace(/[{}.*+?^$()|[\\]\\\\]/g, '\\\\$&');",
                "    };",
                "    const reCache = new Map();",
                "    const patternToRegExp = function(pattern) {",
                "        if ( pattern === '<all_urls>' ) { return /^.+$/; }",
                "        if ( reCache.has(pattern) ) { return reCache.get(pattern); }",
                "        const pos = pattern.indexOf('://');",
                "        if ( pos === -1 ) { return null; }",
                "        const scheme = pattern.slice(0, pos);",
                "        const rest = pattern.slice(pos + 3);",
                "        const slash = rest.indexOf('/');",
                "        const host = slash === -1 ? rest : rest.slice(0, slash);",
                "        const path = slash === -1 ? '/' : rest.slice(slash);",
                "        const schemeRe = escapeRe(scheme).replace(/\\\\\\*/g, '.*');",
                "        const hostRe = host === '*' ? '[^\\\\/]*' : escapeRe(host).replace(/\\\\\\*/g, '[^\\\\/]*');",
                "        let pathRe = escapeRe(path).replace(/\\\\\\*/g, '.*');",
                "        if ( path === '/' ) { pathRe = '(\\\\/[^#]*)?'; }",
                "        let compiled = null;",
                "        try { compiled = new RegExp('^' + schemeRe + ':\\\\/\\\\/' + hostRe + pathRe + '$'); }",
                "        catch (ex) { compiled = null; }",
                "        if ( reCache.size >= 64 ) { reCache.clear(); }",
                "        reCache.set(pattern, compiled);",
                "        return compiled;",
                "    };",
                "    const urlMatcher = function(patterns) {",
                "        const list = Array.isArray(patterns) ? patterns : [ patterns ];",
                "        const all = list.some(p => p === '<all_urls>');",
                "        const res = list.filter(p => typeof p === 'string' && p !== '<all_urls>')",
                "            .map(patternToRegExp).filter(re => re !== null);",
                "        return function(url) {",
                "            if ( typeof url !== 'string' || url === '' ) { return false; }",
                "            if ( all ) { return true; }",
                "            const base = url.split('#')[0];",
                "            for ( const re of res ) { if ( re.test(base) ) { return true; } }",
                "            return false;",
                "        };",
                "    };",
                "    const getAllTabs = function() {",
                "        return call(WIN.getAll, { populate: true }).then(wins => {",
                "            const out = [];",
                "            if ( Array.isArray(wins) ) {",
                "                for ( const win of wins ) {",
                "                    if ( Array.isArray(win.tabs) ) { out.push(...win.tabs); }",
                "                }",
                "            }",
                "            return out;",
                "        });",
                "    };",
                "    const pickWindows = function(q) {",
                "        if ( typeof q.windowId === 'number' ) {",
                "            if ( q.windowId === WIC ) {",
                "                return call(WIN.getCurrent).then(w => w instanceof Object ? [ w.id ] : null);",
                "            }",
                "            return Promise.resolve([ q.windowId ]);",
                "        }",
                "        if ( q.currentWindow === true ) {",
                "            return call(WIN.getCurrent).then(w => w instanceof Object ? [ w.id ] : null);",
                "        }",
                "        if ( q.lastFocusedWindow === true ) {",
                "            return call(WIN.getLastFocused).then(w => w instanceof Object ? [ w.id ] : null);",
                "        }",
                "        return Promise.resolve(null);",
                "    };",
                "    const buildResult = async function(q) {",
                "        const [all, wids] = await Promise.all([getAllTabs(), pickWindows(q)]);",
                "        const checkActive = q.active === true;",
                "        const checkHighlighted = q.highlighted === true;",
                "        const hasDiscarded = typeof q.discarded === 'boolean';",
                "        const wantDiscarded = q.discarded === true;",
                "        const hasStatus = typeof q.status === 'string';",
                "        const hasTitle = typeof q.title === 'string';",
                "        const hasIndex = typeof q.index === 'number';",
                "        const hasPinned = typeof q.pinned === 'boolean';",
                "        const wantPinned = q.pinned === true;",
                "        const matchesUrl = q.url !== undefined ? urlMatcher(q.url) : null;",
                "        const out = [];",
                "        for ( const t of all ) {",
                "            if ( wids !== null && !wids.includes(t.windowId) ) { continue; }",
                "            if ( checkActive && t.active !== true ) { continue; }",
                "            if ( checkHighlighted && t.highlighted !== true ) { continue; }",
                "            if ( hasDiscarded && (t.discarded === true) !== wantDiscarded ) { continue; }",
                "            if ( hasStatus && t.status !== q.status ) { continue; }",
                "            if ( hasTitle && t.title !== q.title ) { continue; }",
                "            if ( hasIndex && t.index !== q.index ) { continue; }",
                "            if ( hasPinned && (t.pinned === true) !== wantPinned ) { continue; }",
                "            if ( matchesUrl !== null && !matchesUrl(t.url) ) { continue; }",
                "            out.push(t);",
                "        }",
                "        return out;",
                "    };",
                "    const shimQuery = function(...args) {",
                "        const queryInfo = args.length > 0 && args[0] instanceof Object ? args[0] : {};",
                "        let cb = null;",
                "        if ( args.length > 0 && args[args.length - 1] instanceof Function ) {",
                "            cb = args.pop();",
                "        }",
                "        const deliver = result => {",
                "            if ( cb !== null ) { try { cb(result); } catch (ex) {} }",
                "            return result;",
                "        };",
                "        return buildResult(queryInfo).then(deliver, ( ) => deliver([]));",
                "    };",
                "    const normalizeTabId = function(args) {",
                "        if ( args.length === 0 ) { return; }",
                "        const first = args[0];",
                "        if ( typeof first === 'number' && Number.isInteger(first) ) { return; }",
                "        if ( typeof first === 'string' ) {",
                "            if ( first === '' ) { args[0] = undefined; return; }",
                "            const n = parseInt(first, 10);",
                "            if ( Number.isNaN(n) === false ) { args[0] = n; }",
                "        }",
                "    };",
                "    const wrapTabIdFn = function(fnName) {",
                "        const fn = tabsNs[fnName];",
                "        if ( typeof fn !== 'function' ) { return; }",
                "        const wrapped = function(...args) {",
                "            normalizeTabId(args);",
                "            const hasCb = args.length > 0 && args[args.length - 1] instanceof Function;",
                "            if ( hasCb ) {",
                "                const origCb = args[args.length - 1];",
                "                args[args.length - 1] = function(...cbArgs) {",
                "                    const rt = chrome.runtime;",
                "                    if ( rt instanceof Object ) { void rt.lastError; }",
                "                    return origCb.apply(this, cbArgs);",
                "                };",
                "                return fn.apply(tabsNs, args);",
                "            }",
                "            const out = fn.apply(tabsNs, args);",
                "            if ( out instanceof Object && typeof out.then === 'function' ) {",
                "                try { out.then(undefined, function() {}); } catch (ex) {}",
                "            }",
                "            return out;",
                "        };",
                "        try {",
                "            Object.defineProperty(tabsNs, fnName,",
                "                { value: wrapped, configurable: true, writable: true });",
                "        } catch (ex) {",
                "            try { tabsNs[fnName] = wrapped; } catch (ex2) {}",
                "        }",
                "    };",
                "    for ( const name of [ 'get', 'executeScript', 'insertCSS', 'removeCSS', 'sendMessage', 'update', 'reload', 'move', 'connect', 'duplicate', 'discard', 'getZoom', 'setZoom', 'remove', 'highlight' ] ) {",
                "        wrapTabIdFn(name);",
                "    }",
                "    try {",
                "        Object.defineProperty(tabsNs, 'query',",
                "            { value: shimQuery, configurable: true, writable: true });",
                "        Object.defineProperty(tabsNs, '__sbxTabsShim',",
                "            { value: true, configurable: true });",
                "    } catch (ex) {",
                "        try { tabsNs.query = shimQuery; tabsNs.__sbxTabsShim = true; } catch (ex2) {}",
                "    }",
                "})();",
                "");
    }

    /**
     * Injects {@link #buildTabsShim()} into a packed extension's background entry
     * points. Applies to every extension with a background page or service worker,
     * not just uBO: any extension that enumerates tabs hits the same SIX
     * {@code chrome.tabs.query} no-op. The shim block is idempotent
     * ({@code __sbxTabsShim} marker) and skipped when already present.
     *
     * <p>Entry selection: MV2 {@code background.page} / {@code background.scripts}
     * (first entry injected is enough - classic scripts share one global scope and
     * the shim runs before the extension's own code), MV3
     * {@code background.service_worker} (the SW global scope likewise). When the
     * manifest names no background at all the zip is returned untouched.</p>
     */
    private static void applyTabsShimInPlace(Map<String, byte[]> entries) {
        try {
            byte[] manifestBytes = entryFor(entries, "manifest.json");
            if (manifestBytes == null || manifestBytes.length > MAX_MANIFEST_BYTES) return;
            JSONObject manifest = new JSONObject(new String(manifestBytes, StandardCharsets.UTF_8));

            String marker = buildTabsShim();
            boolean injectedHtml = false;
            for (String file : backgroundEntries(manifest)) {
                byte[] bytes = entryFor(entries, file);
                if (bytes == null) continue;
                String content = new String(bytes, StandardCharsets.UTF_8);
                String lower = file.toLowerCase(java.util.Locale.ROOT);
                if (lower.endsWith(".html") || lower.endsWith(".htm")) {
                    if (content.contains(TABS_SHIM_FILE)) continue;
                    int headIdx = content.indexOf("<head");
                    int headEnd = headIdx >= 0 ? content.indexOf(">", headIdx) : -1;
                    int insertAt = headEnd >= 0 ? headEnd + 1 : content.indexOf("<script");
                    if (insertAt < 0) insertAt = 0;
                    String tag = "<script src=\"/" + TABS_SHIM_FILE + "\"></script>";
                    String updated = content.substring(0, insertAt) + tag
                            + content.substring(insertAt);
                    for (String key : new String[]{file, "./" + file}) {
                        if (entries.containsKey(key)) {
                            entries.put(key, updated.getBytes(StandardCharsets.UTF_8));
                            injectedHtml = true;
                            break;
                        }
                    }
                    continue;
                }
                if (content.contains("sbx-tabs-shim")) continue;
                for (String key : new String[]{file, "./" + file}) {
                    if (entries.containsKey(key)) {
                        entries.put(key, (marker + content).getBytes(StandardCharsets.UTF_8));
                        break;
                    }
                }
            }
            if (injectedHtml && !entries.containsKey(TABS_SHIM_FILE)) {
                entries.put(TABS_SHIM_FILE, marker.getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
            // Never block an install over a compatibility shim.
        }
    }

    /**
     * Lists the background entry files of a manifest in injection order: MV2 page
     * first (it loads before scripts in the generated page), then MV2 scripts in
     * declared order (first one is enough but injecting into all is harmless - the
     * marker check makes re-entry a no-op), then the MV3 service worker.
     */
    private static java.util.List<String> backgroundEntries(JSONObject manifest) {
        java.util.List<String> out = new java.util.ArrayList<>();
        JSONObject bg = manifest.optJSONObject("background");
        if (bg == null) return out;
        String page = bg.optString("page", null);
        if (page != null && !page.isEmpty()) out.add(page);
        org.json.JSONArray scripts = bg.optJSONArray("scripts");
        if (scripts != null) {
            for (int i = 0; i < scripts.length(); i++) {
                String s = scripts.optString(i, null);
                if (s != null && !s.isEmpty()) out.add(s);
            }
        }
        String worker = bg.optString("service_worker", null);
        if (worker != null && !worker.isEmpty()) out.add(worker);
        return out;
    }

    private static Map<String, byte[]> loadEntriesFromSource(File source) throws Exception {
        if (source.isFile()) {
            long fileLen = source.length();
            if (fileLen > MAX_ZIP_UNCOMPRESSED_BYTES) {
                throw new IllegalStateException("source zip exceeds size limit");
            }
            Map<String, byte[]> entries = new LinkedHashMap<>();
            try (ZipInputStream zis = new ZipInputStream(
                    new java.io.BufferedInputStream(new FileInputStream(source), 32768))) {
                ZipEntry e;
                byte[] buf = new byte[32768];
                long totalBytes = 0;
                while ((e = zis.getNextEntry()) != null) {
                    if (e.isDirectory()) continue;
                    String name = e.getName();
                    if (!isSafeZipEntryName(name)) {
                        throw new IllegalStateException("unsafe zip entry: " + name);
                    }
                    if (entries.size() >= MAX_ZIP_ENTRIES) {
                        throw new IllegalStateException("too many zip entries");
                    }
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    int n;
                    while ((n = zis.read(buf)) > 0) {
                        totalBytes += n;
                        if (totalBytes > MAX_ZIP_UNCOMPRESSED_BYTES) {
                            throw new IllegalStateException("zip payload exceeds size limit");
                        }
                        if (fileLen > 0 && totalBytes > 1024L * 1024L && totalBytes > fileLen * 100L) {
                            throw new IllegalStateException("zip compression ratio exceeds limit");
                        }
                        bos.write(buf, 0, n);
                    }
                    entries.put(name, bos.toByteArray());
                }
            }
            String prefix = wrapperPrefix(entries.keySet());
            if (prefix != null) {
                Map<String, byte[]> stripped = new LinkedHashMap<>(entries.size());
                for (Map.Entry<String, byte[]> en : entries.entrySet()) {
                    stripped.put(en.getKey().substring(prefix.length()), en.getValue());
                }
                entries = stripped;
            }
            if (entryFor(entries, "manifest.json") == null) {
                throw new IllegalArgumentException("zip has no manifest.json");
            }
            return entries;
        }
        Map<String, byte[]> entries = new LinkedHashMap<>();
        long[] totalBytes = {0L};
        collectDirEntries(source, "", entries, totalBytes);
        if (entryFor(entries, "manifest.json") == null) {
            throw new IllegalArgumentException("directory has no manifest.json");
        }
        return entries;
    }

    private static void collectDirEntries(
            File dir, String prefix, Map<String, byte[]> entries, long[] totalBytes) throws Exception {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            String name = prefix + f.getName();
            if (f.isDirectory()) {
                collectDirEntries(f, name + "/", entries, totalBytes);
            } else {
                if (entries.size() >= MAX_ZIP_ENTRIES) {
                    throw new IllegalStateException("too many zip entries");
                }
                long len = f.length();
                totalBytes[0] += len;
                if (totalBytes[0] > MAX_ZIP_UNCOMPRESSED_BYTES) {
                    throw new IllegalStateException("extension exceeds size limit");
                }
                try (FileInputStream in = new FileInputStream(f)) {
                    entries.put(name, readAll(in));
                }
            }
        }
    }

    /**
     * Flattens an archive whose entries all live under one top-level folder (the
     * "Download uBlock" zip shape: everything under {@code uBlock0.chromium/}, no root
     * {@code manifest.json}). Chromium's unpacker requires the manifest at the archive
     * root - such a zip fails natively with IDS_EXTENSION_PACKAGE_UNZIP_ERROR - and our
     * own manifest reader could not parse it either (the registry entry showed the id
     * prefix as the name and "?" as the version). The common prefix is stripped only when
     * EVERY entry shares exactly one top-level folder AND that folder holds the manifest;
     * anything else (a genuine root layout, or an archive mixing root files with a folder)
     * is returned unchanged.
     */
    static byte[] stripWrapperFolder(byte[] zip) throws Exception {
        Map<String, byte[]> entries = readEntries(zip);
        String prefix = wrapperPrefix(entries.keySet());
        if (prefix == null) return zip;
        Map<String, byte[]> stripped = new LinkedHashMap<>();
        for (Map.Entry<String, byte[]> e : entries.entrySet()) {
            stripped.put(e.getKey().substring(prefix.length()), e.getValue());
        }
        return repack(stripped);
    }

    /**
     * The one top-level folder all entries share ({@code "uBlock0.chromium/"}), when the
     * archive has one and it contains {@code manifest.json}; otherwise null.
     */
    private static String wrapperPrefix(Set<String> names) {
        String prefix = null;
        for (String n : names) {
            int slash = n.indexOf('/');
            if (slash < 0) return null;               // a root-level file: no wrapper
            String p = n.substring(0, slash + 1);
            if (prefix == null) prefix = p;
            else if (!prefix.equals(p)) return null;  // several top-level entries
        }
        if (prefix == null || !names.contains(prefix + "manifest.json")) return null;
        return prefix;
    }

    private static void addDir(File dir, String prefix, ZipOutputStream zos) throws Exception {
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            String name = prefix + f.getName();
            if (f.isDirectory()) {
                zos.putNextEntry(new ZipEntry(name + "/"));
                zos.closeEntry();
                addDir(f, name + "/", zos);
            } else {
                zos.putNextEntry(new ZipEntry(name));
                try (FileInputStream in = new FileInputStream(f)) {
                    byte[] buf = new byte[65536];
                    int n;
                    while ((n = in.read(buf)) > 0) zos.write(buf, 0, n);
                }
                zos.closeEntry();
            }
        }
    }

    private static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[65536];
        int n;
        while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        in.close();
        return bos.toByteArray();
    }

    static byte[] readFully(InputStream in, byte[] buf) throws Exception {
        int off = 0;
        while (off < buf.length) {
            int n = in.read(buf, off, buf.length - off);
            if (n < 0) break;
            off += n;
        }
        return off == buf.length ? buf : java.util.Arrays.copyOf(buf, off);
    }

    /** The extension id a stored key file signs as, or null when it cannot be read. */
    static String idForKeyFile(File keyFile) {
        try {
            String first = new String(readAll(new FileInputStream(keyFile)),
                    StandardCharsets.UTF_8).split("\n")[0];
            return idForPublicKey(java.util.Base64.getDecoder().decode(first.trim()));
        } catch (Exception e) {
            return null;
        }
    }

    private static KeyPair loadOrGenerate(File keyDir, String base) throws Exception {
        File keyFile = new File(keyDir, base + ".key");
        if (keyFile.isFile()) {
            try {
                String[] parts = new String(readAll(new FileInputStream(keyFile)),
                        StandardCharsets.UTF_8).split("\n");
                KeyFactory kf = KeyFactory.getInstance("RSA");
                PublicKey pub = kf.generatePublic(new X509EncodedKeySpec(java.util.Base64.getDecoder().decode(parts[0])));
                PrivateKey priv = kf.generatePrivate(new PKCS8EncodedKeySpec(java.util.Base64.getDecoder().decode(parts[1])));
                return new KeyPair(pub, priv);
            } catch (Exception ignored) {
            }
        }
        KeyPairGenerator gen = KeyPairGenerator.getInstance("RSA");
        gen.initialize(RSA_KEY_BITS, new SecureRandom());
        KeyPair pair = gen.generateKeyPair();
        //noinspection ResultOfMethodCallIgnored
        keyDir.mkdirs();
        try (FileOutputStream fos = new FileOutputStream(keyFile)) {
            fos.write(java.util.Base64.getEncoder().encodeToString(pair.getPublic().getEncoded())
                    .getBytes(StandardCharsets.UTF_8));
            fos.write('\n');
            fos.write(java.util.Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded())
                    .getBytes(StandardCharsets.UTF_8));
        }
        return pair;
    }
}
