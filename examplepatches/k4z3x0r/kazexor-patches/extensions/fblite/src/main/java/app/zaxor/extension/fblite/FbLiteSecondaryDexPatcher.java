/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteSecondaryDexPatcher.java
// Java / Android API 26+ / On-device DCL-safe same-length DEX string-pool micro-patcher for Superpack secondary DEXes

package app.zaxor.extension.fblite;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.Adler32;

import app.zaxor.aurora.AuroraHookHealth;

/**
 * Performs reversible, same-length UTF-8 string-pool micro-patches on Facebook Lite's unpacked
 * Superpack secondary DEX files ({@code <dataDir>/dex/prog-*.dex}) before ART loads them in
 * {@code attachBaseContext()}, recomputing the standard DEX SHA-1 and Adler32 header checksums
 * and restoring Android 14+ DCL read-only permissions ({@code setReadOnly()}).
 */
public final class FbLiteSecondaryDexPatcher {

    private static final class TokenRule {
        final FbLitePatchFeature feature;
        final byte[] stockBytes;
        final byte[] patchedBytes;

        TokenRule(FbLitePatchFeature feature, String stock, String patched) {
            if (stock.length() != patched.length()) {
                throw new IllegalArgumentException("Token lengths must match: " + stock);
            }
            this.feature = feature;
            this.stockBytes = stock.getBytes(StandardCharsets.UTF_8);
            this.patchedBytes = patched.getBytes(StandardCharsets.UTF_8);
        }
    }

    private static final List<TokenRule> RULES = new ArrayList<>();

    static {
        // 1. Tier-2 Ghost Chat Anti-Seen & Anti-Typing (MSYS protocol actions)
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_GHOST_SEEN,
                "msg.action.msyslite.MarkThreadAsRead",
                "msg.action.msyslite.MarkThreadAsRea_"
        ));
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_GHOST_SEEN,
                "FBLiteBusinessChatDisclosureSeenQuery",
                "FBLiteBusinessChatDisclosureSeenQuer_"
        ));
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_GHOST_SEEN,
                "msg.action.msyslite.SendTypingIndication",
                "msg.action.msyslite.SendTypingIndicatio_"
        ));
        // 3. Tier-2 Protocol Reels & Feed Ad Shield
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_PROTOCOL_ADS,
                "bk.action.fblite.ads.ReportReelsClientVpvScrollPosition",
                "bk.action.fblite.ads.ReportReelsClientVpvScrollPositio_"
        ));
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_PROTOCOL_ADS,
                "bk.action.fblite.ads.OpenNativeWatchAndBrowse",
                "bk.action.fblite.ads.OpenNativeWatchAndBrows_"
        ));
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_PROTOCOL_ADS,
                "bk.action.fblite.ads.OpenUrlWithLaunchSource",
                "bk.action.fblite.ads.OpenUrlWithLaunchSourc_"
        ));
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_PROTOCOL_ADS,
                "FB_FEED_ADS_DELIVERY",
                "FB_FEED_ADS_DELIVER_"
        ));
        // 4. Tier-2 C2PA GenAI Watermark Stripper
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_C2PA_STRIPPER,
                "com.meta.genai.c2pa.ProvenanceSignerFactory",
                "com.meta.genai.c2pa.ProvenanceSignerFactor_"
        ));
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_C2PA_STRIPPER,
                "com.meta.genai.c2pa.C2paJni",
                "com.meta.genai.c2pa.C2paJn_"
        ));
        // 5. Tier-2 Protocol PYMK & Auto-EB Upsell Blocker
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_PROTOCOL_PYMK,
                "FBLitePYMKQuery",
                "FBLitePYMKQuer_"
        ));
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_PROTOCOL_PYMK,
                "FBLiteEncryptedBackupsAutoEBUpsellQuery",
                "FBLiteEncryptedBackupsAutoEBUpsellQuer_"
        ));
        // 6. Tier-2 Protocol Meta AI Consent Blocker
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_PROTOCOL_META_AI,
                "FBLiteGenAINuxConsentStatusQuery",
                "FBLiteGenAINuxConsentStatusQuer_"
        ));
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_PROTOCOL_META_AI,
                "FBLiteGenAIWriteConsentMutation",
                "FBLiteGenAIWriteConsentMutatio_"
        ));
        // 7. Tier-2 Protocol Anti-Unsend Shield (MSYS GlobalMessageDelete — paired with Recalled Message Vault)
        RULES.add(new TokenRule(
                FbLitePatchFeature.RECALLED_MESSAGE_VAULT,
                "msg.action.msyslite.GlobalMessageDelete",
                "msg.action.msyslite.GlobalMessageDelet_"
        ));
        // 8. Tier-2 Protocol Impression & Link Metadata Telemetry Shield
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_IMPRESSION_TELEMETRY,
                "FBLiteSafetyNoticeImpressionReportMutation",
                "FBLiteSafetyNoticeImpressionReportMutatio_"
        ));
        RULES.add(new TokenRule(
                FbLitePatchFeature.TIER2_IMPRESSION_TELEMETRY,
                "UpdateSharedLinkMetaDataMutation",
                "UpdateSharedLinkMetaDataMutatio_"
        ));
    }

    private FbLiteSecondaryDexPatcher() {}

    /** Runs in attachBaseContext before SecondaryDexLoader maps prog-*.dex into ART. */
    public static int syncSecondaryDexes(Context ctx) {
        if (ctx == null) return 0;
        try {
            File dexDir = new File(ctx.getApplicationInfo().dataDir, "dex");
            if (!dexDir.isDirectory()) return 0;
            File[] files = dexDir.listFiles((dir, name) -> name != null && name.startsWith("prog-") && name.endsWith(".dex"));
            if (files == null || files.length == 0) return 0;

            int totalPatchedFiles = 0;
            for (File dexFile : files) {
                if (dexFile.length() < 112 || dexFile.length() > 32 * 1024 * 1024) continue;
                if (patchSingleDexFile(dexFile)) {
                    totalPatchedFiles++;
                }
            }
            if (totalPatchedFiles > 0) {
                purgeOatCache(new File(dexDir, "oat"));
                AuroraHookHealth.recordHookHit("fblite.tier2_secondary_dex_patch");
            }
            return totalPatchedFiles;
        } catch (Throwable t) {
            AuroraHookHealth.recordCrashGuarded("fblite.tier2_secondary_dex_patch", t);
            return 0;
        }
    }

    private static boolean patchSingleDexFile(File dexFile) throws Exception {
        byte[] data = readAllBytes(dexFile);
        if (!isValidDexMagic(data)) return false;

        boolean modified = applyRulesInMemory(data);
        if (!modified) return false;

        recomputeDexChecksums(data);

        // Android 14+ DCL safety: make writable, write atomically, restore read-only 0400.
        dexFile.setWritable(true, true);
        try (FileOutputStream fos = new FileOutputStream(dexFile, false)) {
            fos.write(data);
            fos.getFD().sync();
        } finally {
            dexFile.setReadOnly();
        }
        return true;
    }

    /** Pure in-memory transformation (unit-testable on JVM without Android runtime). */
    public static boolean applyRulesInMemory(byte[] dexBytes) {
        if (!isValidDexMagic(dexBytes)) return false;
        boolean changed = false;
        for (TokenRule rule : RULES) {
            boolean active = FbLiteSettings.isFeatureActive(rule.feature);
            byte[] from = active ? rule.stockBytes : rule.patchedBytes;
            byte[] to = active ? rule.patchedBytes : rule.stockBytes;
            if (replaceAllSameLength(dexBytes, from, to) > 0) {
                changed = true;
            }
        }
        return changed;
    }

    public static boolean isValidDexMagic(byte[] data) {
        return data != null
                && data.length >= 112
                && data[0] == 'd'
                && data[1] == 'e'
                && data[2] == 'x'
                && data[3] == '\n'
                && data[7] == 0;
    }

    public static int replaceAllSameLength(byte[] haystack, byte[] needle, byte[] replacement) {
        if (haystack == null || needle == null || replacement == null) return 0;
        int nLen = needle.length;
        if (nLen == 0 || nLen != replacement.length || haystack.length < nLen) return 0;
        int count = 0;
        int limit = haystack.length - nLen;
        byte first = needle[0];
        for (int i = 32; i <= limit; i++) {
            if (haystack[i] != first) continue;
            boolean match = true;
            for (int j = 1; j < nLen; j++) {
                if (haystack[i + j] != needle[j]) {
                    match = false;
                    break;
                }
            }
            if (match) {
                System.arraycopy(replacement, 0, haystack, i, nLen);
                count++;
                i += nLen - 1;
            }
        }
        return count;
    }

    /** Recomputes standard DEX SHA-1 (bytes 12..31) and Adler32 (bytes 8..11). */
    public static void recomputeDexChecksums(byte[] dexBytes) throws Exception {
        MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
        sha1.update(dexBytes, 32, dexBytes.length - 32);
        byte[] digest = sha1.digest();
        System.arraycopy(digest, 0, dexBytes, 12, 20);

        Adler32 adler = new Adler32();
        adler.update(dexBytes, 12, dexBytes.length - 12);
        long val = adler.getValue();
        dexBytes[8] = (byte) (val & 0xFF);
        dexBytes[9] = (byte) ((val >>> 8) & 0xFF);
        dexBytes[10] = (byte) ((val >>> 16) & 0xFF);
        dexBytes[11] = (byte) ((val >>> 24) & 0xFF);
    }

    private static byte[] readAllBytes(File file) throws Exception {
        int len = (int) file.length();
        byte[] buf = new byte[len];
        try (FileInputStream fis = new FileInputStream(file)) {
            int off = 0;
            while (off < len) {
                int r = fis.read(buf, off, len - off);
                if (r < 0) break;
                off += r;
            }
        }
        return buf;
    }

    private static void purgeOatCache(File dir) {
        if (dir == null || !dir.exists()) return;
        if (dir.isDirectory()) {
            File[] kids = dir.listFiles();
            if (kids != null) {
                for (File k : kids) purgeOatCache(k);
            }
        }
        try {
            //noinspection ResultOfMethodCallIgnored
            dir.delete();
        } catch (Throwable ignored) {
        }
    }
}
