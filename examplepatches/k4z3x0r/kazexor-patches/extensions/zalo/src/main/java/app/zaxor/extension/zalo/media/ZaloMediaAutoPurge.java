/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.media;

import android.content.Context;

import java.io.File;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Age-based media &amp; cache auto-purge engine that reclaims stale cache/media files while strictly
 * protecting encrypted {@code .kxv} vaults, {@code .nomedia}, databases, and {@code zaxor_logs}.
 */
public final class ZaloMediaAutoPurge {
    private static final long DAY_MS = 86_400_000L;

    private ZaloMediaAutoPurge() { }

    public static final class PurgeReport {
        public final int filesMatched;
        public final int filesDeleted;
        public final long bytesReclaimed;

        public PurgeReport(int filesMatched, int filesDeleted, long bytesReclaimed) {
            this.filesMatched = filesMatched;
            this.filesDeleted = filesDeleted;
            this.bytesReclaimed = bytesReclaimed;
        }
    }

    public static boolean isProtectedFile(File file) {
        if (file == null) return true;
        String name = file.getName();
        if (name.endsWith(".kxv") || name.endsWith(".db") || name.endsWith(".db-wal")
                || name.endsWith(".db-shm") || ".nomedia".equals(name)) {
            return true;
        }
        String path = file.getAbsolutePath().replace('\\', '/');
        return path.contains("/zaxor_kxv")
            || path.contains("/zaxor_logs")
            || path.contains("/shared_prefs")
            || path.contains("/databases");
    }

    public static PurgeReport scanOrPurge(File rootDir, int retentionDays, long nowEpochMs, boolean dryRun) {
        if (rootDir == null || !rootDir.isDirectory() || retentionDays < 1) {
            return new PurgeReport(0, 0, 0L);
        }
        long cutoffMs = nowEpochMs - (retentionDays * DAY_MS);
        int[] stats = new int[2];
        long[] bytes = new long[1];
        walk(rootDir, cutoffMs, dryRun, stats, bytes);
        return new PurgeReport(stats[0], stats[1], bytes[0]);
    }

    private static void walk(File dir, long cutoffMs, boolean dryRun, int[] stats, long[] bytes) {
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File f : children) {
            if (isProtectedFile(f)) continue;
            if (f.isDirectory()) {
                walk(f, cutoffMs, dryRun, stats, bytes);
            } else if (f.isFile() && f.lastModified() > 0L && f.lastModified() <= cutoffMs) {
                long len = f.length();
                stats[0]++;
                if (dryRun) {
                    bytes[0] += len;
                } else if (f.delete()) {
                    stats[1]++;
                    bytes[0] += len;
                }
            }
        }
    }

    public static boolean isEnabled(Context context) {
        return context != null
            && !ZaxorPrefs.isMasterPaused(context)
            && ZaxorPrefs.bool(context, ZaxorPrefs.MEDIA_AUTO_PURGE_ENABLED, false);
    }

    public static int getRetentionDays(Context context) {
        if (context == null) return 30;
        int days = ZaxorPrefs.of(context).getInt(ZaxorPrefs.MEDIA_AUTO_PURGE_DAYS, 30);
        return Math.max(7, Math.min(365, days));
    }
}
