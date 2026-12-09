// extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutDraftManager.java
// Java / Android API 26+ / Symlink-safe draft metadata inspector, cache cleaner (Projects/ protected), .nomedia, StatFs guard & ZIP backup

package app.zaxor.extension.capcut;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@SuppressWarnings("unused")
public final class CapCutDraftManager {
    private static final ExecutorService BG_TRIM_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "CapCutAutoTrim");
        t.setDaemon(true);
        return t;
    });
    private static volatile long lastAutoTrimMs = 0L;
    private static final int MAX_EXPORT_PROJECTS = 100;
    private static final long MAX_JSON_ENTRY_BYTES = 2_000_000L;
    private static final long MAX_ZIP_TOTAL_BYTES = 20L * 1024L * 1024L;
    private static final AtomicBoolean SNAPSHOT_IN_FLIGHT = new AtomicBoolean(false);

    private CapCutDraftManager() { }

    public static final class DraftSummary {
        public final String name;
        public final long sizeBytes;
        public final int fileCount;
        public final boolean hasDraftJson;

        public DraftSummary(String name, long sizeBytes, int fileCount, boolean hasDraftJson) {
            this.name = name;
            this.sizeBytes = sizeBytes;
            this.fileCount = fileCount;
            this.hasDraftJson = hasDraftJson;
        }
    }

    public static final class StorageReport {
        public final long freeBytes;
        public final long cacheBytes;
        public final long draftsBytes;
        public final int draftCount;

        public StorageReport(long freeBytes, long cacheBytes, long draftsBytes, int draftCount) {
            this.freeBytes = freeBytes;
            this.cacheBytes = cacheBytes;
            this.draftsBytes = draftsBytes;
            this.draftCount = draftCount;
        }
    }

    /** Returns true when a path is strictly protected user-project content and must NEVER be deleted by cache cleaning. */
    public static boolean isProtectedDraftPath(File f) {
        if (f == null) return true;
        String resolved;
        try {
            resolved = f.toPath().toRealPath(LinkOption.NOFOLLOW_LINKS).toString();
        } catch (Throwable ignored) {
            resolved = f.getAbsolutePath();
        }
        String lower = resolved.replace('\\', '/').toLowerCase(Locale.ROOT);
        return lower.contains("/projects/") || lower.endsWith("/projects")
                || lower.contains("/drafts/") || lower.endsWith("/drafts")
                || lower.contains("draft_content.json") || lower.contains("draft_meta_info.json");
    }

    private static Path resolveSafeRoot(File dir) {
        if (dir == null) return null;
        try {
            Path p = dir.toPath();
            if (!Files.exists(p, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(p) || !Files.isDirectory(p, LinkOption.NOFOLLOW_LINKS)) {
                return null;
            }
            return p.toRealPath(LinkOption.NOFOLLOW_LINKS);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static String sanitizeZipSegment(String raw) {
        if (raw == null || raw.isEmpty()) return "project";
        String cleaned = raw.replaceAll("[^A-Za-z0-9._-]", "_");
        if (".".equals(cleaned) || "..".equals(cleaned) || cleaned.isEmpty()) return "project";
        return cleaned.length() > 64 ? cleaned.substring(0, 64) : cleaned;
    }

    /** Symlink-safe check (never follows symbolic links out of sandbox; API 24-25 safe fallback). */
    public static boolean isSymbolicLinkSafe(File f) {
        if (f == null) return false;
        try {
            if (Build.VERSION.SDK_INT >= 26 || Build.VERSION.SDK_INT == 0) {
                return Api26NioSymlink.isSymlinkOrMissing(f);
            }
            if (!f.exists()) return true;
            File parent = f.getParentFile();
            File canon = parent == null ? f : new File(parent.getCanonicalFile(), f.getName());
            return !canon.getCanonicalFile().equals(canon.getAbsoluteFile());
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static final class Api26NioSymlink {
        static boolean isSymlinkOrMissing(File f) {
            java.nio.file.Path p = f.toPath();
            return java.nio.file.Files.isSymbolicLink(p)
                    || !java.nio.file.Files.exists(p, java.nio.file.LinkOption.NOFOLLOW_LINKS);
        }
    }

    /** Scans local CapCut Projects directory safely (read-only, bounded depth). */
    public static List<DraftSummary> scanLocalDrafts(Context ctx) {
        List<DraftSummary> out = new ArrayList<>();
        if (ctx == null) return out;
        List<File> candidates = new ArrayList<>();
        try {
            File ext = ctx.getExternalFilesDir(null);
            if (ext != null) {
                candidates.add(new File(ext, "Projects"));
                candidates.add(new File(ext, "CapCut/Projects"));
            }
            File internal = ctx.getFilesDir();
            if (internal != null) {
                candidates.add(new File(internal, "Projects"));
            }
        } catch (Throwable ignored) { }

        for (File projectsDir : candidates) {
            if (!projectsDir.isDirectory() || isSymbolicLinkSafe(projectsDir)) continue;
            File[] children = projectsDir.listFiles();
            if (children == null) continue;
            for (File child : children) {
                if (out.size() >= 100) break;
                if (child == null || !child.isDirectory() || isSymbolicLinkSafe(child)) continue;
                long[] stats = measureDirSafe(child, 0);
                boolean hasJson = new File(child, "draft_meta_info.json").isFile()
                        || new File(child, "draft_content.json").isFile();
                out.add(new DraftSummary(child.getName(), stats[0], (int) stats[1], hasJson));
            }
        }
        return out;
    }

    public static StorageReport inspectStorage(Context ctx) {
        long free = queryFreeStorageBytes(ctx);
        long cache = 0L;
        if (ctx != null) {
            try {
                if (ctx.getCacheDir() != null) cache += measureDirSafe(ctx.getCacheDir(), 0)[0];
                File extCache = ctx.getExternalCacheDir();
                if (extCache != null) cache += measureDirSafe(extCache, 0)[0];
            } catch (Throwable ignored) { }
        }
        List<DraftSummary> drafts = scanLocalDrafts(ctx);
        long draftsBytes = 0L;
        for (DraftSummary d : drafts) draftsBytes += d.sizeBytes;
        return new StorageReport(free, cache, draftsBytes, drafts.size());
    }

    public static long queryFreeStorageBytes(Context ctx) {
        try {
            File dir = (ctx != null && ctx.getFilesDir() != null) ? ctx.getFilesDir() : Environment.getDataDirectory();
            StatFs sf = new StatFs(dir.getAbsolutePath());
            return sf.getAvailableBytes();
        } catch (Throwable ignored) {
            return -1L;
        }
    }

    public static boolean isLowStorageForExport(Context ctx) {
        if (!CapCutSettings.isFeatureActive(CapCutPatchFeature.PRE_EXPORT_STORAGE_GUARD)) return false;
        long free = queryFreeStorageBytes(ctx);
        if (free < 0L) return false;
        long minBytes = CapCutSettings.getStorageMinMb() * 1024L * 1024L;
        boolean low = free < minBytes;
        if (low) CapCutLogger.recordHit("pre_export_storage_guard");
        return low;
    }

    /** Clears temporary cache directories safely while strictly skipping symlinks and any protected Projects/ paths. */
    public static long clearSafeCaches(Context ctx) {
        if (ctx == null) return 0L;
        long freed = 0L;
        List<File> targets = new ArrayList<>();
        try {
            if (ctx.getCacheDir() != null) targets.add(ctx.getCacheDir());
            if (ctx.getExternalCacheDir() != null) targets.add(ctx.getExternalCacheDir());
        } catch (Throwable ignored) { }
        for (File dir : targets) {
            Path realRoot = resolveSafeRoot(dir);
            if (realRoot != null) {
                freed += deleteChildrenSafe(realRoot, realRoot, 0);
            }
        }
        CapCutLogger.recordHit("granular_storage_cleaner");
        return freed;
    }

    /** Automatically trims temp caches on background exit when exceeding threshold (strictly protecting Projects/). */
    public static void maybeAutoTrimCacheInBackground(Context ctx) {
        if (ctx == null || !CapCutSettings.isFeatureActive(CapCutPatchFeature.AUTO_TRIM_CACHE_ON_BG)) return;
        long now = SystemClock.elapsedRealtime();
        if (lastAutoTrimMs > 0L && now - lastAutoTrimMs < 300_000L) return; // at most once per 5 minutes
        lastAutoTrimMs = now;
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        BG_TRIM_EXEC.execute(() -> {
            try {
                long cacheBytes = 0L;
                if (appCtx.getCacheDir() != null) cacheBytes += measureDirSafe(appCtx.getCacheDir(), 0)[0];
                File extCache = appCtx.getExternalCacheDir();
                if (extCache != null) cacheBytes += measureDirSafe(extCache, 0)[0];
                long threshold = CapCutSettings.getAutoTrimThresholdMb() * 1024L * 1024L;
                if (cacheBytes >= threshold) {
                    clearSafeCaches(appCtx);
                    CapCutLogger.recordHit(CapCutPatchFeature.AUTO_TRIM_CACHE_ON_BG.id);
                }
            } catch (Throwable ignored) { }
        });
    }

    /** Returns drafts ordered with pinned projects first when PINNED_PROJECTS_LEDGER is active. */
    public static List<DraftSummary> sortDraftsPinnedFirst(List<DraftSummary> raw) {
        if (raw == null || raw.isEmpty()) return raw;
        if (!CapCutSettings.isFeatureActive(CapCutPatchFeature.PINNED_PROJECTS_LEDGER)) return raw;
        Set<String> pinned = CapCutSettings.getPinnedDrafts();
        if (pinned.isEmpty()) return raw;
        List<DraftSummary> out = new ArrayList<>(raw.size());
        for (DraftSummary d : raw) {
            if (pinned.contains(d.name)) out.add(d);
        }
        for (DraftSummary d : raw) {
            if (!pinned.contains(d.name)) out.add(d);
        }
        return out;
    }

    /** Ensures .nomedia markers exist inside external temp cache directories so Gallery stays clean. */
    public static void ensureNoMediaGuards(Context ctx) {
        if (ctx == null || !CapCutSettings.isFeatureActive(CapCutPatchFeature.NOMEDIA_CACHE_GUARD)) return;
        try {
            Path realRoot = resolveSafeRoot(ctx.getExternalCacheDir());
            if (realRoot != null) {
                Path nm = realRoot.resolve(".nomedia");
                if (!Files.exists(nm, LinkOption.NOFOLLOW_LINKS)) {
                    Files.createFile(nm);
                    CapCutLogger.recordHit("nomedia_cache_guard");
                }
            }
        } catch (Throwable ignored) { }
    }

    /** Exports local draft metadata JSON files + CapCut Notes Vault into a timestamped private ZIP backup. */
    public static File exportDraftMetadataBackupZip(Context ctx) {
        if (ctx == null) return null;
        File tempZip = null;
        try {
            File docs = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
            File outDir = docs != null ? new File(docs, "CapCutX0RBackups") : new File(ctx.getCacheDir(), "capcut_backups");
            if (!outDir.isDirectory() && !outDir.mkdirs()) return null;
            Path realOutDir = resolveSafeRoot(outDir);
            if (realOutDir == null) return null;
            String ts = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            tempZip = File.createTempFile("capcut_x0r_tmp_", ".zip", realOutDir.toFile());
            Path finalZipPath = realOutDir.resolve("capcut_x0r_drafts_meta_" + ts + ".zip");
            long totalWritten = 0L;
            try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(tempZip))) {
                // Include Notes Vault JSON
                byte[] notesBytes = CapCutNotesVault.exportJson().getBytes(StandardCharsets.UTF_8);
                zos.putNextEntry(new ZipEntry("project_notes_vault.json"));
                zos.write(notesBytes);
                zos.closeEntry();
                totalWritten += notesBytes.length;

                // Include draft metadata summary + bounded metadata json files (< 2 MB each, <= 20 MB total, <= 100 projects)
                StringBuilder index = new StringBuilder();
                List<DraftSummary> drafts = scanLocalDrafts(ctx);
                for (DraftSummary d : drafts) {
                    index.append(d.name).append(" | ")
                            .append(formatBytes(d.sizeBytes)).append(" | files=")
                            .append(d.fileCount).append('\n');
                }
                byte[] indexBytes = index.toString().getBytes(StandardCharsets.UTF_8);
                zos.putNextEntry(new ZipEntry("drafts_index.txt"));
                zos.write(indexBytes);
                zos.closeEntry();
                totalWritten += indexBytes.length;

                File ext = ctx.getExternalFilesDir(null);
                File proj = ext != null ? new File(ext, "Projects") : null;
                Path realProj = resolveSafeRoot(proj);
                if (realProj != null) {
                    File[] dirs = realProj.toFile().listFiles();
                    if (dirs != null) {
                        int exportedCount = 0;
                        java.util.HashSet<String> usedNames = new java.util.HashSet<>();
                        for (File d : dirs) {
                            if (exportedCount >= MAX_EXPORT_PROJECTS || totalWritten >= MAX_ZIP_TOTAL_BYTES) break;
                            Path realDir = resolveSafeRoot(d);
                            if (realDir == null || !realDir.startsWith(realProj)) continue;
                            exportedCount++;
                            String safeDir = sanitizeZipSegment(d.getName());
                            String entryDir = safeDir;
                            int suffix = 1;
                            while (!usedNames.add(entryDir)) {
                                entryDir = safeDir + "_" + (suffix++);
                            }
                            for (String fn : new String[] { "draft_meta_info.json", "draft_content.json" }) {
                                if (totalWritten >= MAX_ZIP_TOTAL_BYTES) break;
                                Path jfPath = realDir.resolve(fn);
                                if (!Files.exists(jfPath, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(jfPath)
                                        || !Files.isRegularFile(jfPath, LinkOption.NOFOLLOW_LINKS)) continue;
                                Path realJf = jfPath.toRealPath(LinkOption.NOFOLLOW_LINKS);
                                if (!realJf.startsWith(realDir)) continue;
                                if (Files.size(realJf) > MAX_JSON_ENTRY_BYTES) continue;
                                zos.putNextEntry(new ZipEntry("projects/" + entryDir + "/" + fn));
                                long entryWritten = 0L;
                                try (FileInputStream fis = new FileInputStream(realJf.toFile())) {
                                    byte[] buf = new byte[8192];
                                    int n;
                                    while ((n = fis.read(buf)) > 0) {
                                        long allowed = Math.min(MAX_JSON_ENTRY_BYTES - entryWritten, MAX_ZIP_TOTAL_BYTES - totalWritten);
                                        if (allowed <= 0L) break;
                                        int chunk = (int) Math.min(n, allowed);
                                        zos.write(buf, 0, chunk);
                                        entryWritten += chunk;
                                        totalWritten += chunk;
                                    }
                                }
                                zos.closeEntry();
                            }
                        }
                    }
                }
                zos.finish();
            }
            Files.move(tempZip.toPath(), finalZipPath, StandardCopyOption.REPLACE_EXISTING);
            tempZip = null;
            CapCutLogger.recordHit("safe_draft_backup_export");
            return finalZipPath.toFile();
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (tempZip != null) {
                //noinspection ResultOfMethodCallIgnored
                tempZip.delete();
            }
        }
    }

    private static long[] measureDirSafe(File dir, int depth) {
        if (dir == null || depth > 5 || isSymbolicLinkSafe(dir)) return new long[] { 0L, 0L };
        long bytes = 0L;
        long count = 0L;
        File[] list = dir.listFiles();
        if (list == null) return new long[] { 0L, 0L };
        for (File f : list) {
            if (f == null || isSymbolicLinkSafe(f)) continue;
            if (f.isFile()) {
                bytes += f.length();
                count++;
            } else if (f.isDirectory()) {
                long[] sub = measureDirSafe(f, depth + 1);
                bytes += sub[0];
                count += sub[1];
            }
        }
        return new long[] { bytes, count };
    }

    private static long deleteChildrenSafe(Path canonicalRoot, Path dir, int depth) {
        if (canonicalRoot == null || dir == null || depth > 5) return 0L;
        try {
            Path realDir = dir.toRealPath(LinkOption.NOFOLLOW_LINKS);
            if (!realDir.startsWith(canonicalRoot) || isProtectedDraftPath(realDir.toFile())) return 0L;
            long freed = 0L;
            File[] list = realDir.toFile().listFiles();
            if (list == null) return 0L;
            for (File f : list) {
                if (f == null || ".nomedia".equals(f.getName())) continue;
                Path childPath = f.toPath();
                if (Files.isSymbolicLink(childPath) || !Files.exists(childPath, LinkOption.NOFOLLOW_LINKS)) continue;
                Path realChild = childPath.toRealPath(LinkOption.NOFOLLOW_LINKS);
                if (!realChild.startsWith(canonicalRoot) || isProtectedDraftPath(realChild.toFile())) continue;
                if (Files.isDirectory(realChild, LinkOption.NOFOLLOW_LINKS)) {
                    freed += deleteChildrenSafe(canonicalRoot, realChild, depth + 1);
                    Files.deleteIfExists(realChild);
                } else if (Files.isRegularFile(realChild, LinkOption.NOFOLLOW_LINKS)) {
                    long len = Files.size(realChild);
                    if (Files.deleteIfExists(realChild)) freed += len;
                }
            }
            return freed;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static String formatBytes(long bytes) {
        if (bytes < 0L) return "N/A";
        if (bytes < 1024L) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb);
        return String.format(Locale.US, "%.2f GB", mb / 1024.0);
    }

    public static final class DraftHealthReport {
        public final int totalDrafts;
        public final int healthyDrafts;
        public final int missingMetaCount;
        public final int emptyDraftCount;

        public DraftHealthReport(int totalDrafts, int healthyDrafts, int missingMetaCount, int emptyDraftCount) {
            this.totalDrafts = totalDrafts;
            this.healthyDrafts = healthyDrafts;
            this.missingMetaCount = missingMetaCount;
            this.emptyDraftCount = emptyDraftCount;
        }
    }

    public static DraftHealthReport evaluateDraftHealth(List<DraftSummary> drafts) {
        if (drafts == null || drafts.isEmpty()) {
            return new DraftHealthReport(0, 0, 0, 0);
        }
        int healthy = 0;
        int missingMeta = 0;
        int empty = 0;
        for (DraftSummary d : drafts) {
            if (d == null) continue;
            if (d.sizeBytes <= 0L || d.fileCount <= 0) {
                empty++;
            } else if (!d.hasDraftJson) {
                missingMeta++;
            } else {
                healthy++;
            }
        }
        CapCutLogger.recordHit("draft_health_verifier");
        return new DraftHealthReport(drafts.size(), healthy, missingMeta, empty);
    }

    public static String formatStorageBreakdown(StorageReport st, List<DraftSummary> drafts) {
        if (st == null) return "";
        long tracked = Math.max(1L, st.draftsBytes + st.cacheBytes);
        int draftPct = Math.round((st.draftsBytes * 100f) / tracked);
        int cachePct = 100 - draftPct;
        StringBuilder sb = new StringBuilder();
        sb.append("Drafts: ").append(formatBytes(st.draftsBytes)).append(" (").append(draftPct).append("%)\n");
        sb.append("Cache: ").append(formatBytes(st.cacheBytes)).append(" (").append(cachePct).append("%)\n");
        sb.append("Free: ").append(formatBytes(st.freeBytes)).append('\n');
        if (drafts != null && !drafts.isEmpty()) {
            List<DraftSummary> sorted = new ArrayList<>(drafts);
            sorted.sort((a, b) -> Long.compare(b.sizeBytes, a.sizeBytes));
            sb.append("Largest: ").append(sorted.get(0).name)
                    .append(" (").append(formatBytes(sorted.get(0).sizeBytes)).append(")");
        }
        CapCutLogger.recordHit("project_storage_breakdown");
        return sb.toString();
    }

    public static File maybeAutoSnapshotDrafts(Context ctx) {
        if (ctx == null || !CapCutSettings.isFeatureActive(CapCutPatchFeature.AUTO_SNAPSHOT_DRAFTS)) return null;
        if (!SNAPSHOT_IN_FLIGHT.compareAndSet(false, true)) return null;
        try {
            long now = System.currentTimeMillis();
            long last = CapCutSettings.getLong(CapCutSettings.KEY_LAST_SNAPSHOT_MS, 0L);
            if (now - last < 30L * 60_000L) return null;
            File zip = exportDraftMetadataBackupZip(ctx);
            if (zip != null) {
                CapCutSettings.putLong(CapCutSettings.KEY_LAST_SNAPSHOT_MS, now);
                CapCutLogger.recordHit("auto_snapshot_drafts");
                pruneOldSnapshots(zip.getParentFile(), 5);
            }
            return zip;
        } finally {
            SNAPSHOT_IN_FLIGHT.set(false);
        }
    }

    private static void pruneOldSnapshots(File dir, int maxKeep) {
        Path realRoot = resolveSafeRoot(dir);
        if (realRoot == null) return;
        File[] files = realRoot.toFile().listFiles((d, name) -> name != null && name.startsWith("capcut_x0r_drafts_meta_") && name.endsWith(".zip"));
        if (files == null || files.length <= maxKeep) return;
        java.util.Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        for (int i = maxKeep; i < files.length; i++) {
            try {
                Path fp = files[i].toPath();
                if (Files.isSymbolicLink(fp)) continue;
                Path realFp = fp.toRealPath(LinkOption.NOFOLLOW_LINKS);
                if (realFp.startsWith(realRoot) && Files.isRegularFile(realFp, LinkOption.NOFOLLOW_LINKS)) {
                    Files.deleteIfExists(realFp);
                }
            } catch (Throwable ignored) { }
        }
    }
}
