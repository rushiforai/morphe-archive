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
import android.content.Context;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Exclusive KazeXor Safe Category-Scoped Zalo Media &amp; Temp Cache Sweeper.
 *
 * <p>Scans strictly disposable cache directories ({@code cacheDir} &amp; {@code externalCacheDir})
 * categorized into Image Thumbnails, Sticker/GIF Cache, Temp Video Previews, and WebView/Disk Cache.
 * Hard-blocks symlinks, SQLite databases, SharedPreferences, local AES-256 vaults, and saved user media.</p>
 */
public final class ZaloSmartCacheSweeper {
    private ZaloSmartCacheSweeper() { }

    public static final class CacheScanReport {
        public final long thumbBytes;
        public final long stickerBytes;
        public final long videoTempBytes;
        public final long otherCacheBytes;
        public final int fileCount;

        public CacheScanReport(long thumbBytes, long stickerBytes, long videoTempBytes,
                long otherCacheBytes, int fileCount) {
            this.thumbBytes = thumbBytes;
            this.stickerBytes = stickerBytes;
            this.videoTempBytes = videoTempBytes;
            this.otherCacheBytes = otherCacheBytes;
            this.fileCount = fileCount;
        }

        public long totalBytes() {
            return thumbBytes + stickerBytes + videoTempBytes + otherCacheBytes;
        }
    }

    /** Hard safety deny-list: NEVER touches databases, prefs, keystores, backups, or local KXV vault. */
    public static boolean isProtectedPath(String path) {
        if (path == null || path.trim().isEmpty()) return true;
        String lower = path.toLowerCase(Locale.ROOT).replace('\\', '/');
        return lower.contains("/databases/")
            || lower.contains("/shared_prefs/")
            || lower.contains("zalo_local_kxv_vault")
            || lower.contains("keystore")
            || lower.contains("/backup/")
            || lower.endsWith(".db")
            || lower.endsWith(".db-wal")
            || lower.endsWith(".db-shm")
            || lower.endsWith(".sqlite")
            || lower.endsWith(".kxv")
            || lower.endsWith(".jks");
    }

    /** Pure recursive scanner bounded to explicit root directories (never follows symlinks). */
    public static CacheScanReport scanRoots(List<File> roots) {
        long[] stats = new long[5]; // [0]=thumb, [1]=sticker, [2]=video, [3]=other, [4]=count
        if (roots != null) {
            for (File root : roots) {
                if (root == null || !root.exists() || !root.isDirectory()) continue;
                String rootCanon = safeCanonical(root);
                if (rootCanon == null) continue;
                walkScan(root, rootCanon, stats, 0);
            }
        }
        return new CacheScanReport(stats[0], stats[1], stats[2], stats[3], (int) stats[4]);
    }

    /** Deletes only disposable files inside {@code roots}, skipping protected paths &amp; symlinks. */
    public static long sweepRoots(List<File> roots) {
        long reclaimed = 0L;
        if (roots == null) return 0L;
        for (File root : roots) {
            if (root == null || !root.exists() || !root.isDirectory()) continue;
            String rootCanon = safeCanonical(root);
            if (rootCanon == null) continue;
            reclaimed += walkDelete(root, rootCanon, 0);
        }
        return reclaimed;
    }

    private static void walkScan(File dir, String rootCanon, long[] stats, int depth) {
        if (depth > 8) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File f : children) {
            if (isSymlinkOrEscapes(f, rootCanon)) continue;
            String path = f.getAbsolutePath();
            if (isProtectedPath(path)) continue;
            if (f.isDirectory()) {
                walkScan(f, rootCanon, stats, depth + 1);
            } else if (f.isFile()) {
                long len = Math.max(0L, f.length());
                stats[4]++;
                String lower = path.toLowerCase(Locale.ROOT);
                if (lower.contains("sticker") || lower.contains("gif") || lower.contains("emoticon")) {
                    stats[1] += len;
                } else if (lower.contains("video") || lower.endsWith(".mp4") || lower.endsWith(".ts") || lower.contains("exo")) {
                    stats[2] += len;
                } else if (lower.contains("thumb") || lower.contains("image") || lower.contains("glide") || lower.contains("fresco")) {
                    stats[0] += len;
                } else {
                    stats[3] += len;
                }
            }
        }
    }

    private static long walkDelete(File dir, String rootCanon, int depth) {
        if (depth > 8) return 0L;
        long bytes = 0L;
        File[] children = dir.listFiles();
        if (children == null) return 0L;
        for (File f : children) {
            if (isSymlinkOrEscapes(f, rootCanon)) continue;
            String path = f.getAbsolutePath();
            if (isProtectedPath(path)) continue;
            if (f.isDirectory()) {
                bytes += walkDelete(f, rootCanon, depth + 1);
                File[] rem = f.listFiles();
                if (rem != null && rem.length == 0) {
                    f.delete();
                }
            } else if (f.isFile()) {
                long len = Math.max(0L, f.length());
                if (f.delete()) {
                    bytes += len;
                }
            }
        }
        return bytes;
    }

    private static boolean isSymlinkOrEscapes(File f, String rootCanon) {
        String canon = safeCanonical(f);
        if (canon == null) return true;
        if (!canon.startsWith(rootCanon)) return true;
        try {
            File parent = f.getParentFile();
            if (parent != null) {
                File direct = new File(parent.getCanonicalFile(), f.getName());
                if (!direct.getCanonicalPath().equals(direct.getAbsolutePath())) return true;
            }
        } catch (IOException e) {
            return true;
        }
        return false;
    }

    private static String safeCanonical(File f) {
        try {
            return f.getCanonicalPath();
        } catch (IOException e) {
            return null;
        }
    }

    public static String formatSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L) return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
        return String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    private static List<File> collectCacheRoots(Context ctx) {
        List<File> roots = new ArrayList<>();
        if (ctx == null) return roots;
        if (ctx.getCacheDir() != null) roots.add(ctx.getCacheDir());
        File ext = ctx.getExternalCacheDir();
        if (ext != null) roots.add(ext);
        return roots;
    }

    /** Opens the Aurora v5.0 Safe Media &amp; Temp Cache Sweeper Glass Sheet asynchronously (0% ANR). */
    public static void openStudio(Activity activity, boolean darkMode) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = ZaloEnv.isVietnamese(Patch.BUG_LOG, activity);
        final List<File> roots = collectCacheRoots(activity);
        Toast.makeText(activity, vi ? "Đang quét bộ đệm tạm Zalo..." : "Scanning Zalo temp cache...", Toast.LENGTH_SHORT).show();
        Thread t = new Thread(() -> {
            final CacheScanReport r = scanRoots(roots);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                int score = r.totalBytes() < 20L * 1024 * 1024 ? 100 : (r.totalBytes() < 150L * 1024 * 1024 ? 80 : 55);
                String body = score + "/100\n"
                    + "\u2022 " + (vi ? "Tổng rác tạm an toàn: " : "Total Safe Reclaimable Cache: ")
                    + formatSize(r.totalBytes()) + " (" + r.fileCount + " files)\n"
                    + "\u2022 " + (vi ? "Ảnh thu nhỏ (Thumbnails): " : "Image Thumbnails: ") + formatSize(r.thumbBytes) + "\n"
                    + "\u2022 " + (vi ? "Bộ đệm Sticker / GIF: " : "Sticker / GIF Cache: ") + formatSize(r.stickerBytes) + "\n"
                    + "\u2022 " + (vi ? "Video xem trước tạm: " : "Temp Video Previews: ") + formatSize(r.videoTempBytes) + "\n"
                    + "\u2022 " + (vi ? "WebView & Bộ đệm khác: " : "WebView & Misc Cache: ") + formatSize(r.otherCacheBytes) + "\n"
                    + "\u2022 " + (vi ? "Bảo vệ tuyệt đối: " : "Protected Untouched: ")
                    + (vi ? "Tin nhắn, DB, Két sắt .kxv & Ảnh đã lưu" : "Chats, DBs, .kxv Vault & Saved Media");

                AuroraComponents.showGlassMessageModal(activity, ZaloUi.brandSpec(activity),
                    vi ? "Dọn Rác Cache Zalo Thông Minh" : "Smart Zalo Cache Sweeper",
                    vi ? "Chỉ quét thư mục đệm tạm • Khóa chống symlink & DB"
                        : "Cache-only scan • Symlink & database safe",
                    body, false,
                    r.totalBytes() > 0 ? (vi ? "Dọn sạch " + formatSize(r.totalBytes()) : "Clean " + formatSize(r.totalBytes())) : null,
                    r.totalBytes() > 0 ? () -> {
                        Thread cleaner = new Thread(() -> {
                            long freed = sweepRoots(roots);
                            activity.runOnUiThread(() -> Toast.makeText(activity,
                                vi ? ("Đã giải phóng an toàn " + formatSize(freed) + " rác tạm!")
                                    : ("Safely freed " + formatSize(freed) + " of temp cache!"),
                                Toast.LENGTH_LONG).show());
                        }, "zaxor-cache-sweeper");
                        cleaner.setDaemon(true);
                        cleaner.start();
                    } : null,
                    vi ? "Đóng" : "Close", null, null, null);
            });
        }, "zaxor-cache-scanner");
        t.setDaemon(true);
        t.start();
    }
}
