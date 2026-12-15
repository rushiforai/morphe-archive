/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Environment;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.chat.ZaloEliteChatGuards;
import app.zaxor.extension.zalo.settings.ZaloI18n;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Clean-Room Zalo Media Elite Tools:
 * <ol>
 *   <li><b>Voice Skip-Silence &amp; On-Device Transcript Helper</b>: RMS energy-frame silence
 *       trimmer for 16-bit PCM voice audio + Voice-to-Text preference toggle.</li>
 *   <li><b>Per-Chat Storage Radar &amp; Whitelist Selective Purge</b>: ranks local chat cache
 *       folders by size, detects SHA-256 duplicates, respects whitelisted VIP folders, and
 *       strictly protects Zalo databases &amp; preferences.</li>
 *   <li><b>Auto-Keep VIP Media Sentinel</b>: mirrors incoming VIP documents &amp; original media
 *       into {@code Downloads/ZaloKeep/<Chat>/} before Zalo server expiration deletes them.</li>
 *   <li><b>Smart Receipt Renamer</b>: formats saved receipt/invoice filenames as
 *       {@code YYYY-MM-DD_<Contact>_<Amount>.<ext>} using VN currency parsing.</li>
 * </ol>
 */
public final class ZaloMediaEliteTools {

    private static final long MAX_VIP_FILE_BYTES = 100L * 1024L * 1024L;
    private static final Pattern RECEIPT_AMOUNT = Pattern.compile(
        "(?i)\\b(\\d+(?:[.,]\\d{1,3})*)\\s*(k|tr|trieu|nghin|ngan|vnd|d)\\b");

    private ZaloMediaEliteTools() { }

    // -------------------------------------------------------------------------
    // 1. Voice Skip-Silence (16-bit PCM Energy Frame Trimmer)
    // -------------------------------------------------------------------------

    public static boolean isVoiceSkipSilenceEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        return ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.VOICE_SKIP_SILENCE_ENABLED, false);
    }

    /**
     * Strips sustained silence segments from 16-bit mono PCM samples while keeping natural pauses.
     *
     * @param pcm16           16-bit signed PCM samples
     * @param sampleRateHz    e.g. 16000 or 44100
     * @param silenceThresholdRms RMS amplitude threshold (e.g. 400.0)
     * @param keepLeadingSilentFrames number of 20ms silent frames to retain for natural cadence
     */
    public static short[] stripSilencePcm16(short[] pcm16, int sampleRateHz,
            double silenceThresholdRms, int keepLeadingSilentFrames) {
        if (pcm16 == null || pcm16.length == 0 || sampleRateHz <= 0) return new short[0];
        int frameLen = Math.max(1, sampleRateHz / 50); // 20ms frame
        int maxKeep = Math.max(0, keepLeadingSilentFrames);
        short[] out = new short[pcm16.length];
        int outPos = 0;
        int silentRun = 0;

        for (int off = 0; off < pcm16.length; off += frameLen) {
            int len = Math.min(frameLen, pcm16.length - off);
            double sumSq = 0.0;
            for (int i = 0; i < len; i++) {
                double s = pcm16[off + i];
                sumSq += s * s;
            }
            double rms = Math.sqrt(sumSq / len);
            if (rms < silenceThresholdRms) {
                silentRun++;
                if (silentRun <= maxKeep) {
                    System.arraycopy(pcm16, off, out, outPos, len);
                    outPos += len;
                }
            } else {
                silentRun = 0;
                System.arraycopy(pcm16, off, out, outPos, len);
                outPos += len;
            }
        }
        short[] trimmed = new short[outPos];
        System.arraycopy(out, 0, trimmed, 0, outPos);
        return trimmed;
    }

    // -------------------------------------------------------------------------
    // 2. Per-Chat Storage Radar & Whitelist Selective Purge
    // -------------------------------------------------------------------------

    public static final class FolderUsage {
        public final String name;
        public final File directory;
        public final long totalBytes;
        public final int fileCount;
        public final int duplicateCount;
        public final boolean whitelisted;

        public FolderUsage(String name, File directory, long totalBytes,
                int fileCount, int duplicateCount, boolean whitelisted) {
            this.name = name;
            this.directory = directory;
            this.totalBytes = totalBytes;
            this.fileCount = fileCount;
            this.duplicateCount = duplicateCount;
            this.whitelisted = whitelisted;
        }
    }

    public static Set<String> loadStorageWhitelist(Context context) {
        Set<String> out = new HashSet<>();
        if (context == null) return out;
        String raw = ZaxorPrefs.of(context).getString(ZaxorPrefs.STORAGE_RADAR_WHITELIST_CSV, "");
        if (raw == null) return out;
        for (String p : raw.split(",")) {
            String t = ZaloEliteChatGuards.foldVietnamese(p).trim();
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    /** Scans subdirectories under a cache root, ranking largest first and counting SHA-256 duplicates. */
    public static List<FolderUsage> scanStorageRadar(File rootDir, Set<String> whitelistFolded) {
        List<FolderUsage> out = new ArrayList<>();
        if (rootDir == null || !rootDir.exists() || !rootDir.isDirectory()) return out;
        File[] children = rootDir.listFiles();
        if (children == null) return out;

        for (File child : children) {
            if (child == null || !child.isDirectory()) continue;
            if (ZaloSmartCacheSweeper.isProtectedPath(child.getAbsolutePath())) continue;
            long[] stats = new long[3]; // [0]=bytes, [1]=files, [2]=duplicates
            Map<String, Boolean> seenHashes = new HashMap<>();
            walkFolderStats(child, stats, seenHashes, 0);
            String folded = ZaloEliteChatGuards.foldVietnamese(child.getName());
            boolean isWl = whitelistFolded != null && whitelistFolded.contains(folded);
            out.add(new FolderUsage(child.getName(), child, stats[0], (int) stats[1], (int) stats[2], isWl));
        }
        Collections.sort(out, new Comparator<FolderUsage>() {
            @Override
            public int compare(FolderUsage a, FolderUsage b) {
                return Long.compare(b.totalBytes, a.totalBytes);
            }
        });
        return out;
    }

    /** Purges files older than {@code minAgeDays} in non-whitelisted folders, skipping protected files. */
    public static long purgeNonWhitelistedOldMedia(List<FolderUsage> folders, int minAgeDays, long nowMs) {
        if (folders == null || minAgeDays < 0) return 0L;
        long cutoffMs = nowMs - (minAgeDays * 86_400_000L);
        long freed = 0L;
        for (FolderUsage fu : folders) {
            if (fu == null || fu.whitelisted || fu.directory == null) continue;
            freed += deleteOldFilesRecursive(fu.directory, cutoffMs, 0);
        }
        return freed;
    }

    private static void walkFolderStats(File dir, long[] stats, Map<String, Boolean> seenHashes, int depth) {
        if (depth > 6 || dir == null || !dir.isDirectory()) return;
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f == null || ZaloSmartCacheSweeper.isProtectedPath(f.getAbsolutePath())) continue;
            if (f.isDirectory()) {
                walkFolderStats(f, stats, seenHashes, depth + 1);
            } else if (f.isFile()) {
                long len = f.length();
                stats[0] += len;
                stats[1] += 1;
                if (len > 0 && len <= 16L * 1024L * 1024L) {
                    String h = quickSha256(f);
                    if (h != null && seenHashes.put(h, Boolean.TRUE) != null) {
                        stats[2] += 1;
                    }
                }
            }
        }
    }

    private static long deleteOldFilesRecursive(File dir, long cutoffMs, int depth) {
        if (depth > 6 || dir == null || !dir.isDirectory()) return 0L;
        File[] files = dir.listFiles();
        if (files == null) return 0L;
        long freed = 0L;
        for (File f : files) {
            if (f == null || ZaloSmartCacheSweeper.isProtectedPath(f.getAbsolutePath())) continue;
            if (f.isDirectory()) {
                freed += deleteOldFilesRecursive(f, cutoffMs, depth + 1);
            } else if (f.isFile() && f.lastModified() <= cutoffMs) {
                long len = f.length();
                if (f.delete()) freed += len;
            }
        }
        return freed;
    }

    // -------------------------------------------------------------------------
    // 3. Auto-Keep VIP Media Sentinel (Anti-Expiration Mirror)
    // -------------------------------------------------------------------------

    public static boolean isVipAutoKeepEnabled(Context context) {
        if (context == null || ZaxorPrefs.isMasterPaused(context)) return false;
        return ZaxorPrefs.of(context).getBoolean(ZaxorPrefs.AUTO_KEEP_VIP_MEDIA_ENABLED, false);
    }

    public static Set<String> loadVipKeepChats(Context context) {
        Set<String> out = new HashSet<>();
        if (context == null) return out;
        String raw = ZaxorPrefs.of(context).getString(ZaxorPrefs.AUTO_KEEP_VIP_CHATS_CSV, "");
        if (raw == null) return out;
        for (String p : raw.split(",")) {
            String t = ZaloEliteChatGuards.foldVietnamese(p).trim();
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    /** Copies a VIP chat file into a persistent destination folder if not already mirrored. */
    public static File mirrorVipMediaIfEligible(File sourceFile, String chatName,
            Set<String> vipFoldedNames, File keepRootDir, boolean wifiOnly, boolean isOnWifi) {
        if (sourceFile == null || !sourceFile.isFile() || keepRootDir == null) return null;
        if (wifiOnly && !isOnWifi) return null;
        if (sourceFile.length() <= 0 || sourceFile.length() > MAX_VIP_FILE_BYTES) return null;
        String foldedChat = ZaloEliteChatGuards.foldVietnamese(chatName);
        if (vipFoldedNames == null || !vipFoldedNames.contains(foldedChat)) return null;

        String safeChat = sanitizePathSegment(chatName, "VIP");
        String safeFile = sanitizePathSegment(sourceFile.getName(), "media.bin");
        File chatDir = new File(keepRootDir, safeChat);
        if (!chatDir.exists() && !chatDir.mkdirs()) return null;
        File dest = new File(chatDir, safeFile);
        if (dest.exists() && dest.length() == sourceFile.length()) return dest;

        try (FileInputStream in = new FileInputStream(sourceFile);
             FileOutputStream out = new FileOutputStream(dest)) {
            byte[] buf = new byte[16_384];
            int r;
            while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
            return dest;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // 4. Smart Receipt Renamer & PDF Target-MB Size Helper
    // -------------------------------------------------------------------------

    /**
     * Generates a structured receipt filename: {@code YYYY-MM-DD_<Contact>_<Amount>.<ext>}.
     */
    public static String buildSmartReceiptFileName(String contactName, String ocrOrCaptionText,
            String originalExt, long timestampMs) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String date = fmt.format(new Date(timestampMs > 0 ? timestampMs : System.currentTimeMillis()));
        String contact = sanitizePathSegment(contactName, "Zalo");
        if (contact.length() > 24) contact = contact.substring(0, 24);

        String amountTag = extractCompactAmountTag(ocrOrCaptionText);
        String ext = (originalExt == null ? "jpg" : originalExt.replaceAll("[^A-Za-z0-9]", "")).toLowerCase(Locale.US);
        if (ext.isEmpty()) ext = "jpg";

        if (!amountTag.isEmpty()) {
            return date + "_" + contact + "_" + amountTag + "." + ext;
        }
        return date + "_" + contact + "." + ext;
    }

    public static String extractCompactAmountTag(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "";
        String folded = ZaloEliteChatGuards.foldVietnamese(raw);
        Matcher m = RECEIPT_AMOUNT.matcher(folded);
        if (!m.find()) return "";
        String num = m.group(1).replace(".", "").replace(',', '.');
        String unit = m.group(2).toLowerCase(Locale.US);
        if ("nghin".equals(unit) || "ngan".equals(unit)) unit = "k";
        else if ("trieu".equals(unit)) unit = "tr";
        else if ("vnd".equals(unit) || "d".equals(unit)) unit = "d";
        return num.replaceAll("[^0-9.]", "") + unit;
    }

    /** Computes JPEG quality (35..95) and max side (900..1600) to fit a multi-page PDF under targetMb. */
    public static int computePdfMaxSideForTargetMb(int pageCount, int targetMb) {
        if (targetMb <= 0 || pageCount <= 0) return 1600;
        long bytesPerPage = (targetMb * 1024L * 1024L) / Math.max(1, pageCount);
        if (bytesPerPage < 180_000L) return 960;
        if (bytesPerPage < 350_000L) return 1200;
        if (bytesPerPage < 650_000L) return 1400;
        return 1600;
    }

    // -------------------------------------------------------------------------
    // Interactive Aurora Studio
    // -------------------------------------------------------------------------

    public static void openMediaEliteStudio(Activity activity, boolean darkMode) {
        if (activity == null) return;
        boolean vi = "vi".equals(ZaloI18n.effectiveLang(activity));
        boolean skipSilence = isVoiceSkipSilenceEnabled(activity);
        boolean vipKeep = isVipAutoKeepEnabled(activity);

        String[] items = new String[] {
            (skipSilence ? "[ON] " : "[OFF] ") + (vi ? "Cắt đoạn im lặng khi nghe Voice (Skip Silence)" : "Voice Skip-Silence Trimmer"),
            (vipKeep ? "[ON] " : "[OFF] ") + (vi ? "Tự động lưu giữ file nhóm VIP (Chống hết hạn)" : "Auto-Keep VIP Media Sentinel"),
            vi ? "Cấu hình danh sách nhóm VIP cần giữ file" : "Configure VIP Auto-Keep Chats",
            vi ? "Radar dung lượng từng thư mục & Whitelist" : "Per-Chat Storage Radar & Whitelist",
            vi ? "Đặt tên thông minh hóa đơn / biên lai (Test)" : "Smart Receipt Renamer Preview"
        };

        new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
            .setTitle(vi ? "Xưởng Media & Lưu Trữ Tinh Hoa" : "Media & Storage Elite Studio")
            .setItems(items, (d, which) -> {
                if (which == 0) {
                    ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.VOICE_SKIP_SILENCE_ENABLED, !skipSilence).apply();
                    Toast.makeText(activity, !skipSilence
                        ? (vi ? "Đã bật Cắt khoảng lặng Voice" : "Voice Skip-Silence ON")
                        : (vi ? "Đã tắt Cắt khoảng lặng Voice" : "Voice Skip-Silence OFF"), Toast.LENGTH_SHORT).show();
                } else if (which == 1) {
                    ZaxorPrefs.of(activity).edit().putBoolean(ZaxorPrefs.AUTO_KEEP_VIP_MEDIA_ENABLED, !vipKeep).apply();
                    Toast.makeText(activity, !vipKeep
                        ? (vi ? "Đã bật Tự lưu giữ file nhóm VIP" : "VIP Auto-Keep ON")
                        : (vi ? "Đã tắt Tự lưu giữ file nhóm VIP" : "VIP Auto-Keep OFF"), Toast.LENGTH_SHORT).show();
                } else if (which == 2) {
                    EditText et = new EditText(activity);
                    et.setText(ZaxorPrefs.of(activity).getString(ZaxorPrefs.AUTO_KEEP_VIP_CHATS_CSV, ""));
                    et.setHint(vi ? "VD: Gia dinh, Sep, Ke toan" : "e.g. Family, Boss, Accounting");
                    ZaloUi.styleDialogEditText(et, activity, darkMode);
                    new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
                        .setTitle(vi ? "Nhóm VIP Chống Hết Hạn File (CSV)" : "VIP Auto-Keep Chats (CSV)")
                        .setView(et)
                        .setPositiveButton(vi ? "Lưu" : "Save", (dd, ww) -> {
                            ZaxorPrefs.of(activity).edit().putString(ZaxorPrefs.AUTO_KEEP_VIP_CHATS_CSV, et.getText().toString().trim()).apply();
                            Toast.makeText(activity, vi ? "Đã lưu danh sách nhóm VIP" : "Saved VIP list", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                        .show();
                } else if (which == 3) {
                    showStorageRadarDialog(activity, darkMode, vi);
                } else if (which == 4) {
                    String sample = buildSmartReceiptFileName("Nguyen Van A", "CK thanh toan 1.500k", "jpg", System.currentTimeMillis());
                    Toast.makeText(activity, "Mẫu tên chuẩn: " + sample, Toast.LENGTH_LONG).show();
                }
            })
            .setNegativeButton(vi ? "Đóng" : "Close", null)
            .show();
    }

    private static void showStorageRadarDialog(Activity activity, boolean darkMode, boolean vi) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Toast.makeText(activity, vi ? "Đang quét Radar dung lượng cache..." : "Scanning cache storage radar...", Toast.LENGTH_SHORT).show();
        final File cacheDir = activity.getCacheDir();
        final Set<String> whitelist = loadStorageWhitelist(activity);
        Thread t = new Thread(() -> {
            final List<FolderUsage> list = scanStorageRadar(cacheDir, whitelist);
            final StringBuilder sb = new StringBuilder();
            if (list.isEmpty()) {
                sb.append(vi ? "Thư mục cache đang rất gọn gàng." : "Cache directories are clean.");
            } else {
                for (int i = 0; i < Math.min(20, list.size()); i++) {
                    FolderUsage fu = list.get(i);
                    sb.append(i + 1).append(". ").append(fu.name)
                        .append(fu.whitelisted ? " [VIP]" : "")
                        .append(" — ").append(ZaloSmartCacheSweeper.formatSize(fu.totalBytes))
                        .append(" (").append(fu.fileCount).append(" files, ").append(fu.duplicateCount).append(" dup)\n");
                }
            }
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                ScrollView sv = new ScrollView(activity);
                TextView tv = ZaloUi.text(activity, sb.toString().trim(), darkMode);
                tv.setPadding(36, 24, 36, 24);
                sv.addView(tv);
                new AlertDialog.Builder(activity, ZaloUi.dialogTheme(darkMode))
                    .setTitle(vi ? "Radar Dung Lượng Cache Zalo" : "Zalo Cache Storage Radar")
                    .setView(sv)
                    .setPositiveButton(vi ? "Dọn file cũ >30 ngày (trừ VIP)" : "Purge >30d (Skip VIP)", (d, w) -> {
                        Thread p = new Thread(() -> {
                            long freed = purgeNonWhitelistedOldMedia(list, 30, System.currentTimeMillis());
                            activity.runOnUiThread(() -> Toast.makeText(activity, (vi ? "Đã giải phóng: " : "Freed: ")
                                + ZaloSmartCacheSweeper.formatSize(freed), Toast.LENGTH_LONG).show());
                        }, "zaxor-radar-purge");
                        p.setDaemon(true);
                        p.start();
                    })
                    .setNegativeButton(vi ? "Đóng" : "Close", null)
                    .show();
            });
        }, "zaxor-radar-scan");
        t.setDaemon(true);
        t.start();
    }

    private static String sanitizePathSegment(String raw, String fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        String norm = java.text.Normalizer.normalize(raw.trim(), java.text.Normalizer.Form.NFD)
            .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
            .replace('\u0111', 'd').replace('\u0110', 'D');
        String clean = norm
            .replaceAll("[^A-Za-z0-9._-]+", "_")
            .replaceAll("^_+|_+$", "");
        if (clean.isEmpty() || ".".equals(clean) || "..".equals(clean)) return fallback;
        return clean;
    }

    private static String quickSha256(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[8192];
            int r;
            while ((r = fis.read(buf)) != -1) md.update(buf, 0, r);
            byte[] d = md.digest();
            StringBuilder sb = new StringBuilder(d.length * 2);
            for (byte b : d) sb.append(String.format(Locale.US, "%02x", b & 0xff));
            return sb.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
