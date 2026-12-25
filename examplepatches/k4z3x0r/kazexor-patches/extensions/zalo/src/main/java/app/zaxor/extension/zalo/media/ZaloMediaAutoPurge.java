/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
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
        String name = file.getName().toLowerCase(java.util.Locale.ROOT);
        if (name.endsWith(".sqlite") || name.endsWith(".db-journal") || name.endsWith(".kxv") || name.endsWith(".db") || name.endsWith(".db-wal")
                || name.endsWith(".db-shm") || ".nomedia".equals(name)) {
            return true;
        }
        String path = file.getAbsolutePath().replace('\\', '/');
        return path.contains("/zaxor_kxv")
            || path.contains("/zaxor_logs")
            || path.contains("/shared_prefs")
            || path.contains("/databases");
    }

    public static final class Preview {
        private final java.util.List<Candidate> files = new java.util.ArrayList<>();
        private long bytes;
        private boolean consumed;

        public PurgeReport report() { return new PurgeReport(files.size(), 0, bytes); }

        public synchronized PurgeReport deleteApproved() {
            int count = 0;
            long reclaimed = 0;
            if (!consumed) {
                consumed = true;
                for (Candidate candidate : files) {
                    File file = candidate.file;
                    if (safe(file) && file.isFile() && file.lastModified() == candidate.modified
                            && file.length() == candidate.size && file.delete()) {
                        count++;
                        reclaimed += candidate.size;
                    }
                }
            }
            return new PurgeReport(files.size(), count, reclaimed);
        }
    }

    private static final class Candidate {
        final File file;
        final long size, modified;
        Candidate(File file) {
            this.file = file;
            size = file.length();
            modified = file.lastModified();
        }
    }

    private static boolean safe(File file) {
        try {
            return file != null && !isProtectedFile(file) && !java.nio.file.Files.isSymbolicLink(file.toPath())
                && file.getAbsoluteFile().equals(file.getCanonicalFile());
        } catch (java.io.IOException | SecurityException ignored) { return false; }
    }

    public static Preview preview(File root, int days, long now) {
        Preview plan = new Preview();
        if (days > 0 && now > days * DAY_MS && safe(root) && root.isDirectory())
            walk(root, now - days * DAY_MS, plan, 0);
        return plan;
    }

    public static PurgeReport scanOrPurge(File rootDir, int retentionDays, long nowEpochMs, boolean dryRun) {
        Preview plan = preview(rootDir, retentionDays, nowEpochMs);
        return dryRun ? plan.report() : plan.deleteApproved();
    }

    private static void walk(File dir, long cutoff, Preview plan, int depth) {
        if (depth > 32) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File file : children) {
            if (plan.files.size() >= 10000) return;
            if (!safe(file)) continue;
            if (file.isDirectory()) walk(file, cutoff, plan, depth + 1);
            else if (file.isFile()) {
                Candidate candidate = new Candidate(file);
                if (candidate.modified <= 0 || candidate.modified > cutoff) continue;
                plan.files.add(candidate);
                plan.bytes += candidate.size;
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
