/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosCleanShareProvider.java
// Java / Android API 26+ / Clean-room read-only ContentProvider & Auto-EXIF/GPS Share Pipeline (zero FileProvider XML bloat)

package app.zaxor.extension.photos;

import android.content.ClipData;
import android.content.ContentProvider;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Clean-room KazeXor read-only {@link ContentProvider} and automatic lossless EXIF/GPS share
 * scrubber for Google Photos.
 *
 * <p>Intercepts outgoing {@code ACTION_SEND} / {@code ACTION_SEND_MULTIPLE} share intents carrying
 * JPEG {@code content://} URIs, losslessly strips EXIF/GPS/XMP/IPTC/Motion-trailer segments via
 * {@link PhotosExifScrubber} (preserving Orientation {@code 0x0112} and ICC color profiles), writes
 * the cleaned copy into a symlink-safe TTL cache under {@code cacheDir/zaxor_clean_share}, and
 * serves it read-only with explicit {@link Intent#FLAG_GRANT_READ_URI_PERMISSION}.
 */
@SuppressWarnings("unused")
public final class PhotosCleanShareProvider extends ContentProvider {

    public static final String AUTHORITY_SUFFIX = ".zaxor.cleanshare";
    public static final String CACHE_SUBDIR = "zaxor_clean_share";
    public static final int MAX_AUTO_SCRUB_BYTES = 16 * 1024 * 1024; // 16 MiB fast share cap
    public static final int MAX_BATCH_SHARE_ITEMS = 10;
    private static final long CACHE_TTL_MS = 15L * 60L * 1000L;
    private static final int MAX_CACHED_FILES = 24;
    private static final Pattern VALID_TOKEN_RE = Pattern.compile("^[a-f0-9]{16,32}\\.jpg$");

    private static final String[] DEFAULT_PROJECTION = {
            OpenableColumns.DISPLAY_NAME,
            OpenableColumns.SIZE
    };

    public static String authority(Context ctx) {
        String pkg = ctx != null ? ctx.getPackageName() : "com.google.android.apps.photos";
        return pkg + AUTHORITY_SUFFIX;
    }

    public static boolean isValidFileToken(String name) {
        return name != null && VALID_TOKEN_RE.matcher(name).matches();
    }

    public static boolean isOwnedCleanShareUri(Context ctx, Uri uri) {
        if (ctx == null || uri == null) return false;
        return "content".equalsIgnoreCase(uri.getScheme())
                && authority(ctx).equals(uri.getAuthority());
    }

    /**
     * Automatically scrubs EXIF/GPS metadata from outgoing JPEG {@code EXTRA_STREAM} URIs on an
     * {@code ACTION_SEND} or {@code ACTION_SEND_MULTIPLE} intent. Fails closed by preserving the
     * original URI on non-JPEG files, oversized payloads, or any I/O error.
     */
    public static boolean scrubShareIntentStreams(Context ctx, Intent intent) {
        if (ctx == null || intent == null) return false;
        if (!PhotosSettings.isFeatureActive(PhotosPatchFeature.AUTO_SCRUB_EXIF_ON_SHARE)) {
            return false;
        }
        String action = intent.getAction();
        if (!Intent.ACTION_SEND.equals(action) && !Intent.ACTION_SEND_MULTIPLE.equals(action)) {
            return false;
        }
        String mime = intent.getType();
        if (mime != null && !mime.isEmpty()) {
            String lowerMime = mime.toLowerCase(Locale.ROOT);
            if (!lowerMime.startsWith("image/") && !"*/*".equals(lowerMime)) {
                return false;
            }
            if (lowerMime.equals("image/png") || lowerMime.equals("image/gif") || lowerMime.equals("image/webp")) {
                return false;
            }
        }

        try {
            if (Intent.ACTION_SEND.equals(action)) {
                Uri orig = readSingleStreamUri(intent);
                if (orig == null || isOwnedCleanShareUri(ctx, orig)) return false;
                Uri scrubbed = scrubUriToCleanProvider(ctx, orig);
                if (scrubbed == null) return false;
                intent.putExtra(Intent.EXTRA_STREAM, scrubbed);
                intent.setClipData(ClipData.newRawUri("Photos Aurora Clean Photo", scrubbed));
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                PhotosHooks.recordHit("auto_scrub_exif_share");
                return true;
            }

            ArrayList<Uri> uris = readMultiStreamUris(intent);
            if (uris == null || uris.isEmpty() || uris.size() > MAX_BATCH_SHARE_ITEMS) {
                return false;
            }
            ArrayList<Uri> updated = new ArrayList<>(uris.size());
            boolean changed = false;
            for (Uri orig : uris) {
                if (orig == null || isOwnedCleanShareUri(ctx, orig)) {
                    updated.add(orig);
                    continue;
                }
                Uri scrubbed = scrubUriToCleanProvider(ctx, orig);
                if (scrubbed != null) {
                    updated.add(scrubbed);
                    changed = true;
                } else {
                    updated.add(orig);
                }
            }
            if (!changed) return false;
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, updated);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ClipData clip = null;
            for (Uri u : updated) {
                if (u == null) continue;
                if (clip == null) {
                    clip = ClipData.newRawUri("Photos Aurora Clean Photos", u);
                } else {
                    clip.addItem(new ClipData.Item(u));
                }
            }
            if (clip != null) {
                intent.setClipData(clip);
            }
            PhotosHooks.recordHit("auto_scrub_exif_share_batch");
            return true;
        } catch (Throwable e) {
            PhotosLogger.warn("Auto-scrub EXIF share skipped", e);
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    private static Uri readSingleStreamUri(Intent intent) {
        try {
            Object raw = intent.getParcelableExtra(Intent.EXTRA_STREAM);
            return raw instanceof Uri ? (Uri) raw : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @SuppressWarnings("deprecation")
    private static ArrayList<Uri> readMultiStreamUris(Intent intent) {
        try {
            return intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Reads a JPEG URI bounded to {@link #MAX_AUTO_SCRUB_BYTES}, scrubs metadata via
     * {@link PhotosExifScrubber}, writes to the owned cache directory, and returns its content URI.
     * Returns {@code null} if not JPEG, already clean, oversized, or unreadable.
     */
    public static Uri scrubUriToCleanProvider(Context ctx, Uri sourceUri) {
        if (ctx == null || sourceUri == null) return null;
        String scheme = sourceUri.getScheme();
        if (!"content".equalsIgnoreCase(scheme)) return null;

        ContentResolver cr = ctx.getContentResolver();
        if (cr == null) return null;

        String resolvedType = null;
        try {
            resolvedType = cr.getType(sourceUri);
        } catch (Throwable ignored) {
        }
        if (resolvedType != null && !resolvedType.isEmpty()) {
            String lower = resolvedType.toLowerCase(Locale.ROOT);
            if (!lower.contains("jpeg") && !lower.contains("jpg") && !lower.equals("application/octet-stream")) {
                return null;
            }
        }

        byte[] raw = readBoundedJpegBytes(cr, sourceUri, MAX_AUTO_SCRUB_BYTES);
        if (raw == null) return null;

        PhotosExifScrubber.ScrubResult res = PhotosExifScrubber.inspectAndScrub(raw);
        if (res == null || res.report == null || !res.report.validJpeg || res.cleanedBytes == null) {
            return null;
        }
        if (res.report.strippedSegments == 0 && !res.report.hasGpsTag && !res.report.hasExif
                && !res.report.hasXmp && !res.report.hasIptc && !res.report.hasPostEoiTrailer) {
            return null; // already clean — zero unnecessary disk write
        }

        File outFile = writeCleanBytesToCache(ctx, res.cleanedBytes);
        if (outFile == null) return null;

        return new Uri.Builder()
                .scheme("content")
                .authority(authority(ctx))
                .appendPath(outFile.getName())
                .build();
    }

    private static byte[] readBoundedJpegBytes(ContentResolver cr, Uri uri, int maxBytes) {
        try (InputStream in = cr.openInputStream(uri)) {
            if (in == null) return null;
            byte[] head = new byte[2];
            int hRead = 0;
            while (hRead < 2) {
                int r = in.read(head, hRead, 2 - hRead);
                if (r <= 0) return null;
                hRead += r;
            }
            // Fast 2-byte JPEG SOI magic check so PNG/WebP/video returns immediately
            if ((head[0] & 0xFF) != 0xFF || (head[1] & 0xFF) != 0xD8) {
                return null;
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream(32768);
            bos.write(head, 0, 2);
            byte[] buf = new byte[16384];
            int total = 2;
            int n;
            while ((n = in.read(buf)) != -1) {
                if (n == 0) continue;
                total += n;
                if (total > maxBytes) return null;
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Publishes freshly rendered EXIF-clean JPEG bytes into the owned read-only CleanShare cache
     * and returns its shareable {@code content://} URI (Clone-compatible).
     */
    public static Uri publishCleanJpegBytes(Context ctx, byte[] cleanJpegBytes) {
        if (ctx == null || cleanJpegBytes == null || cleanJpegBytes.length < 4) return null;
        File outFile = writeCleanBytesToCache(ctx, cleanJpegBytes);
        if (outFile == null) return null;
        PhotosHooks.recordHit("clean_share_bytes_published");
        return new Uri.Builder()
                .scheme("content")
                .authority(authority(ctx))
                .appendPath(outFile.getName())
                .build();
    }

    static File writeCleanBytesToCache(Context ctx, byte[] cleanBytes) {
        if (ctx == null || cleanBytes == null || cleanBytes.length < 4) return null;
        File dir = resolveSafeCacheDir(ctx, true);
        if (dir == null) return null;
        pruneStaleCacheFiles(dir, System.currentTimeMillis());

        String token = computeShortSha256(cleanBytes) + ".jpg";
        if (!isValidFileToken(token)) return null;
        File target = new File(dir, token);
        File tmp = new File(dir, token + ".tmp");
        try {
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(cleanBytes);
                fos.flush();
            }
            if (!tmp.renameTo(target)) {
                try (FileOutputStream fos = new FileOutputStream(target)) {
                    fos.write(cleanBytes);
                    fos.flush();
                }
                tmp.delete();
            }
            target.setLastModified(System.currentTimeMillis());
            return target;
        } catch (Throwable e) {
            tmp.delete();
            PhotosLogger.warn("Clean share cache write failed", e);
            return null;
        }
    }

    private static String computeShortSha256(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data);
            char[] hex = "0123456789abcdef".toCharArray();
            char[] out = new char[24];
            for (int i = 0; i < 12; i++) {
                int v = digest[i] & 0xFF;
                out[i * 2] = hex[v >>> 4];
                out[i * 2 + 1] = hex[v & 0x0F];
            }
            return new String(out);
        } catch (Throwable ignored) {
            return String.format(Locale.US, "%016x", System.nanoTime());
        }
    }

    static File resolveSafeCacheDir(Context ctx, boolean create) {
        if (ctx == null) return null;
        File base = ctx.getCacheDir();
        if (base == null) return null;
        try {
            Path basePath = base.toPath();
            BasicFileAttributes baseAttrs = Files.readAttributes(
                    basePath, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (baseAttrs.isSymbolicLink() || !baseAttrs.isDirectory()) return null;
            Path realBase = basePath.toRealPath(LinkOption.NOFOLLOW_LINKS);

            File sub = new File(realBase.toFile(), CACHE_SUBDIR);
            if (create && !sub.exists()) {
                sub.mkdirs();
            }
            if (!sub.isDirectory()) return null;
            Path subPath = sub.toPath();
            BasicFileAttributes subAttrs = Files.readAttributes(
                    subPath, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (subAttrs.isSymbolicLink() || !subAttrs.isDirectory()) return null;
            Path realSub = subPath.toRealPath(LinkOption.NOFOLLOW_LINKS);
            if (!realSub.startsWith(realBase)) return null;
            return realSub.toFile();
        } catch (Throwable ignored) {
            return null;
        }
    }

    static void pruneStaleCacheFiles(File dir, long nowMs) {
        if (dir == null || !dir.isDirectory()) return;
        try {
            Path realRoot = dir.toPath().toRealPath(LinkOption.NOFOLLOW_LINKS);
            List<Path> remaining = new ArrayList<>();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(realRoot)) {
                for (Path child : stream) {
                    try {
                        BasicFileAttributes attrs = Files.readAttributes(
                                child, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                        if (attrs.isSymbolicLink() || !attrs.isRegularFile()) continue;
                        Path realChild = child.toRealPath(LinkOption.NOFOLLOW_LINKS);
                        if (!realChild.startsWith(realRoot)) continue;
                        long age = nowMs - attrs.lastModifiedTime().toMillis();
                        if (age > CACHE_TTL_MS || child.getFileName().toString().endsWith(".tmp")) {
                            Files.deleteIfExists(realChild);
                        } else {
                            remaining.add(realChild);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (remaining.size() > MAX_CACHED_FILES) {
                Collections.sort(remaining, new Comparator<Path>() {
                    @Override
                    public int compare(Path a, Path b) {
                        return Long.compare(a.toFile().lastModified(), b.toFile().lastModified());
                    }
                });
                int toDrop = remaining.size() - MAX_CACHED_FILES;
                for (int i = 0; i < toDrop; i++) {
                    try {
                        Files.deleteIfExists(remaining.get(i));
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private File resolveServedFile(Uri uri) throws FileNotFoundException {
        Context ctx = getContext();
        if (ctx == null || uri == null) {
            throw new FileNotFoundException("CleanShareProvider context unavailable");
        }
        String token = uri.getLastPathSegment();
        if (!isValidFileToken(token)) {
            throw new FileNotFoundException("Invalid clean-share token");
        }
        File dir = resolveSafeCacheDir(ctx, false);
        if (dir == null) {
            throw new FileNotFoundException("Clean-share cache unavailable");
        }
        try {
            Path realRoot = dir.toPath().toRealPath(LinkOption.NOFOLLOW_LINKS);
            Path candidate = realRoot.resolve(token);
            BasicFileAttributes attrs = Files.readAttributes(
                    candidate, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            if (attrs.isSymbolicLink() || !attrs.isRegularFile()) {
                throw new FileNotFoundException("Not a regular clean-share file");
            }
            Path realFile = candidate.toRealPath(LinkOption.NOFOLLOW_LINKS);
            if (!realFile.startsWith(realRoot)) {
                throw new FileNotFoundException("Path containment violation");
            }
            return realFile.toFile();
        } catch (FileNotFoundException e) {
            throw e;
        } catch (Throwable e) {
            throw new FileNotFoundException("Clean-share file unavailable");
        }
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        try {
            File file = resolveServedFile(uri);
            String[] cols = (projection != null && projection.length > 0) ? projection : DEFAULT_PROJECTION;
            String[] outCols = new String[cols.length];
            Object[] values = new Object[cols.length];
            int count = 0;
            for (String col : cols) {
                if (OpenableColumns.DISPLAY_NAME.equals(col)) {
                    outCols[count] = OpenableColumns.DISPLAY_NAME;
                    values[count++] = "clean_" + file.getName();
                } else if (OpenableColumns.SIZE.equals(col)) {
                    outCols[count] = OpenableColumns.SIZE;
                    values[count++] = file.length();
                }
            }
            String[] finalCols = new String[count];
            Object[] finalVals = new Object[count];
            System.arraycopy(outCols, 0, finalCols, 0, count);
            System.arraycopy(values, 0, finalVals, 0, count);
            MatrixCursor cursor = new MatrixCursor(finalCols, 1);
            cursor.addRow(finalVals);
            return cursor;
        } catch (Throwable ignored) {
            return new MatrixCursor(DEFAULT_PROJECTION, 0);
        }
    }

    @Override
    public String getType(Uri uri) {
        return "image/jpeg";
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (mode != null && !"r".equals(mode)) {
            throw new SecurityException("PhotosCleanShareProvider is strictly read-only");
        }
        File file = resolveServedFile(uri);
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("Read-only provider");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only provider");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only provider");
    }
}
