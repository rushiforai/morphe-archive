/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosMicroGMddBridge.java
// Java / Android API 26+ / Clean-room MicroG-RE Phenotype MDD manifest & compiled-in default fallback bridge

package app.zaxor.extension.photos;

import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Clean-room MicroG-RE compatibility bridge for Google Photos' on-demand MDD model manifests.
 *
 * <p>On non-root MicroG-RE installs, MicroG's Heterodyne sync client omits device-RAM/GPU-targeted
 * Phenotype flags (such as {@code portrait_segmenter}, {@code portrait_preprocessed_image},
 * {@code buttercup}, {@code sky_preprocessed3_image}, and {@code landscape_preprocessed2_image})
 * from flag {@code 3015}, causing on-demand features like Portrait blur to display {@code (0 MB)}
 * and loop on Install.
 *
 * <p>This bridge stores zero proprietary URLs or binaries: it captures the target APK's own
 * compiled-in {@code DataFileGroup} defaults directly from the host app's flag registry during
 * static initialization, and fills in missing universal CPU/GPU model groups only when MicroG-RE's
 * live Phenotype response omits them (live server flags always take precedence).
 */
@SuppressWarnings("unused")
public final class PhotosMicroGMddBridge {

    static final String MANIFEST_FLAG_KEY = "3015";
    private static final String PHOTOS_PHENOTYPE_PKG = "com.google.android.apps.photos";

    private static final ConcurrentHashMap<String, String> COMPILED_DEFAULTS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> COMPILED_GROUP_NAMES = new ConcurrentHashMap<>();

    private PhotosMicroGMddBridge() {
    }

    /**
     * Observer invoked by the structurally-instrumented compiled-in model registry {@code <clinit>}
     * inside the host Google Photos APK.
     */
    public static void registerCompiledFlagDefault(String flagId, String base64Payload) {
        if (!isValidNumericFlagId(flagId) || base64Payload == null || base64Payload.length() < 24) {
            return;
        }
        try {
            byte[] decoded = decodeBase64Flexible(base64Payload);
            if (decoded == null || decoded.length < 16) return;
            String groupName = extractProtobufField1String(decoded);
            if (!isValidGroupIdentifier(groupName)) return;
            if (!containsAscii(decoded, "https://")) return;
            COMPILED_DEFAULTS.put(flagId, base64Payload);
            COMPILED_GROUP_NAMES.put(flagId, groupName);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Augments a freshly loaded Phenotype provider flag map for {@code com.google.android.apps.photos}
     * with missing universal compiled-in MDD model manifests while never overwriting live server values.
     */
    public static Map<String, String> augmentPhenotypeFlagMap(Uri uri, Map<String, String> original) {
        if (!PhotosSettings.isApplied(PhotosPatchFeature.GMSCORE_SUPPORT) || uri == null) {
            return original;
        }
        String authority = uri.getAuthority();
        String lastSeg = uri.getLastPathSegment();
        if (!isPhotosPhenotypeUri(authority, lastSeg)) {
            return original;
        }
        if (COMPILED_DEFAULTS.isEmpty()) {
            return original;
        }
        try {
            Map<String, String> merged = augmentFlagMapCore(original, COMPILED_DEFAULTS, COMPILED_GROUP_NAMES);
            if (merged != original) {
                PhotosHooks.recordHit("microg_mdd_manifest_augmented");
            }
            return merged;
        } catch (Throwable e) {
            PhotosLogger.warn("MicroG MDD manifest augmentation skipped", e);
            return original;
        }
    }

    static boolean isPhotosPhenotypeUri(String authority, String lastPathSegment) {
        if (authority == null || lastPathSegment == null) return false;
        if (!authority.endsWith(".gms.phenotype")) return false;
        return PHOTOS_PHENOTYPE_PKG.equals(lastPathSegment)
                || lastPathSegment.startsWith(PHOTOS_PHENOTYPE_PKG + "#");
    }

    /**
     * Filters out Pixel Tensor-TPU-exclusive model variants ({@code _g1.._g9}, {@code _p21.._p29},
     * {@code _pixel6}, {@code _pixel8}, etc.) while keeping universal CPU/GPU on-device models.
     */
    static boolean isUniversalModelGroup(String groupName) {
        if (!isValidGroupIdentifier(groupName)) return false;
        String lower = groupName.toLowerCase(Locale.ROOT);
        int idx = lower.indexOf("_pixel");
        if (idx >= 0 && idx + 6 < lower.length() && isAsciiDigit(lower.charAt(idx + 6))) {
            return false;
        }
        int len = lower.length();
        // Reject Tensor generation suffixes like _g1, _g2, _g3, _g5, _g6
        if (len >= 3 && lower.charAt(len - 3) == '_' && lower.charAt(len - 2) == 'g'
                && isAsciiDigit(lower.charAt(len - 1))) {
            return false;
        }
        // Reject Pixel year-code suffixes like _p21, _p22, _p23
        if (len >= 4 && lower.charAt(len - 4) == '_' && lower.charAt(len - 3) == 'p'
                && isAsciiDigit(lower.charAt(len - 2)) && isAsciiDigit(lower.charAt(len - 1))) {
            return false;
        }
        return true;
    }

    /**
     * Pure JVM-testable core merger: preserves every live server flag from {@code original},
     * injects missing universal compiled-in model flags, and appends their flag IDs to {@code 3015}.
     */
    static Map<String, String> augmentFlagMapCore(
            Map<String, String> original,
            Map<String, String> compiledDefaults,
            Map<String, String> compiledGroupNames
    ) {
        if (compiledDefaults == null || compiledDefaults.isEmpty()) {
            return original;
        }
        Map<String, String> safeOrig = original != null ? original : Collections.emptyMap();
        byte[] existingManifestBytes = new byte[0];
        String existingManifestB64 = safeOrig.get(MANIFEST_FLAG_KEY);
        if (existingManifestB64 != null && !existingManifestB64.isEmpty()) {
            byte[] decoded = decodeBase64Flexible(existingManifestB64);
            if (decoded != null) {
                existingManifestBytes = decoded;
            }
        }
        Set<String> manifestIds = parseManifestFlagIds(existingManifestBytes);

        List<String> sortedFlagIds = new ArrayList<>(compiledDefaults.keySet());
        Collections.sort(sortedFlagIds);

        List<String> addedManifestIds = new ArrayList<>();
        Map<String, String> addedFlagEntries = new HashMap<>();

        for (String flagId : sortedFlagIds) {
            String groupName = compiledGroupNames != null ? compiledGroupNames.get(flagId) : null;
            if (!isUniversalModelGroup(groupName)) {
                continue;
            }
            String liveVal = safeOrig.get(flagId);
            boolean hasLiveVal = liveVal != null && !liveVal.isEmpty();
            if (!hasLiveVal) {
                String compiledVal = compiledDefaults.get(flagId);
                if (compiledVal != null && !compiledVal.isEmpty()) {
                    addedFlagEntries.put(flagId, compiledVal);
                }
            }
            if (!manifestIds.contains(flagId) && (hasLiveVal || addedFlagEntries.containsKey(flagId))) {
                addedManifestIds.add(flagId);
            }
        }

        if (addedFlagEntries.isEmpty() && addedManifestIds.isEmpty()) {
            return original;
        }

        Map<String, String> augmented = new HashMap<>(safeOrig.size() + addedFlagEntries.size() + 2);
        augmented.putAll(safeOrig);
        augmented.putAll(addedFlagEntries);
        if (!addedManifestIds.isEmpty()) {
            byte[] mergedManifest = appendManifestFlagIds(existingManifestBytes, addedManifestIds);
            augmented.put(MANIFEST_FLAG_KEY, Base64.getEncoder().withoutPadding().encodeToString(mergedManifest));
        }
        return augmented;
    }

    static byte[] decodeBase64Flexible(String raw) {
        if (raw == null) return null;
        StringBuilder clean = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (Character.isWhitespace(c)) continue;
            if (c == '-') clean.append('+');
            else if (c == '_') clean.append('/');
            else clean.append(c);
        }
        if (clean.length() == 0) return new byte[0];
        int rem = clean.length() & 3;
        if (rem == 2) clean.append("==");
        else if (rem == 3) clean.append('=');
        else if (rem == 1) return null;
        try {
            return Base64.getDecoder().decode(clean.toString());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    static String extractProtobufField1String(byte[] data) {
        if (data == null || data.length == 0) return null;
        int pos = 0;
        int len = data.length;
        while (pos < len) {
            long tag = readVarint(data, pos);
            if (tag < 0) return null;
            pos = advanceVarint(data, pos);
            int fieldNum = (int) (tag >>> 3);
            int wireType = (int) (tag & 7L);
            if (fieldNum == 1 && wireType == 2) {
                long strLenLong = readVarint(data, pos);
                if (strLenLong < 0) return null;
                pos = advanceVarint(data, pos);
                int strLen = (int) strLenLong;
                if (strLen < 0 || pos + strLen > len) return null;
                return new String(data, pos, strLen, StandardCharsets.UTF_8);
            }
            pos = skipProtobufField(data, pos, wireType);
            if (pos < 0) return null;
        }
        return null;
    }

    static Set<String> parseManifestFlagIds(byte[] manifestBytes) {
        Set<String> ids = new LinkedHashSet<>();
        if (manifestBytes == null || manifestBytes.length == 0) return ids;
        int pos = 0;
        int len = manifestBytes.length;
        while (pos < len) {
            long tag = readVarint(manifestBytes, pos);
            if (tag < 0) break;
            pos = advanceVarint(manifestBytes, pos);
            int fieldNum = (int) (tag >>> 3);
            int wireType = (int) (tag & 7L);
            if (fieldNum == 1 && wireType == 2) {
                long msgLenLong = readVarint(manifestBytes, pos);
                if (msgLenLong < 0) break;
                pos = advanceVarint(manifestBytes, pos);
                int msgLen = (int) msgLenLong;
                if (msgLen < 0 || pos + msgLen > len) break;
                byte[] entry = new byte[msgLen];
                System.arraycopy(manifestBytes, pos, entry, 0, msgLen);
                String flagId = extractProtobufField1String(entry);
                if (flagId != null && !flagId.isEmpty()) {
                    ids.add(flagId);
                }
                pos += msgLen;
            } else {
                pos = skipProtobufField(manifestBytes, pos, wireType);
                if (pos < 0) break;
            }
        }
        return ids;
    }

    static byte[] appendManifestFlagIds(byte[] existingBytes, List<String> extraFlagIds) {
        ByteArrayOutputStream out = new ByteArrayOutputStream(
                (existingBytes != null ? existingBytes.length : 0) + (extraFlagIds != null ? extraFlagIds.size() * 14 : 0));
        if (existingBytes != null && existingBytes.length > 0) {
            out.write(existingBytes, 0, existingBytes.length);
        }
        if (extraFlagIds != null) {
            for (String flagId : extraFlagIds) {
                if (flagId == null || flagId.isEmpty()) continue;
                byte[] utf8 = flagId.getBytes(StandardCharsets.UTF_8);
                int innerLen = 1 + varintSize(utf8.length) + utf8.length;
                out.write(0x0A); // outer field 1, length-delimited
                writeVarint(out, innerLen);
                out.write(0x0A); // inner field 1 (flag name), length-delimited
                writeVarint(out, utf8.length);
                out.write(utf8, 0, utf8.length);
            }
        }
        return out.toByteArray();
    }

    private static long readVarint(byte[] data, int pos) {
        long result = 0L;
        int shift = 0;
        while (pos < data.length && shift < 64) {
            int b = data[pos++] & 0xFF;
            result |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) {
                return result;
            }
            shift += 7;
        }
        return -1L;
    }

    private static int advanceVarint(byte[] data, int pos) {
        int count = 0;
        while (pos < data.length && count < 10) {
            int b = data[pos++] & 0xFF;
            count++;
            if ((b & 0x80) == 0) {
                return pos;
            }
        }
        return data.length + 1;
    }

    private static int skipProtobufField(byte[] data, int pos, int wireType) {
        switch (wireType) {
            case 0:
                return advanceVarint(data, pos);
            case 1:
                return pos + 8 <= data.length ? pos + 8 : -1;
            case 2:
                long l = readVarint(data, pos);
                if (l < 0) return -1;
                pos = advanceVarint(data, pos);
                return pos + (int) l <= data.length ? pos + (int) l : -1;
            case 5:
                return pos + 4 <= data.length ? pos + 4 : -1;
            default:
                return -1;
        }
    }

    private static int varintSize(int value) {
        int v = value;
        int size = 1;
        while ((v & ~0x7F) != 0) {
            v >>>= 7;
            size++;
        }
        return size;
    }

    private static void writeVarint(ByteArrayOutputStream out, int value) {
        int v = value;
        while ((v & ~0x7F) != 0) {
            out.write((v & 0x7F) | 0x80);
            v >>>= 7;
        }
        out.write(v & 0x7F);
    }

    private static boolean isValidNumericFlagId(String flagId) {
        if (flagId == null || flagId.length() < 3 || flagId.length() > 10) return false;
        for (int i = 0; i < flagId.length(); i++) {
            if (!isAsciiDigit(flagId.charAt(i))) return false;
        }
        return true;
    }

    private static boolean isValidGroupIdentifier(String s) {
        if (s == null || s.length() < 2 || s.length() > 64) return false;
        char first = s.charAt(0);
        if (first < 'a' || first > 'z') return false;
        for (int i = 1; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || isAsciiDigit(c) || c == '_';
            if (!ok) return false;
        }
        return true;
    }

    private static boolean isAsciiDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean containsAscii(byte[] haystack, String needle) {
        byte[] n = needle.getBytes(StandardCharsets.US_ASCII);
        if (n.length == 0 || haystack.length < n.length) return false;
        outer:
        for (int i = 0; i <= haystack.length - n.length; i++) {
            for (int j = 0; j < n.length; j++) {
                if (haystack[i + j] != n[j]) continue outer;
            }
            return true;
        }
        return false;
    }
}
