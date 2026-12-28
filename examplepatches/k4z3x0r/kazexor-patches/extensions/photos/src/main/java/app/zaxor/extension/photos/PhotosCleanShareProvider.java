/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosCleanShareProvider.java
// Java / Android API 26+ / read-only ContentProvider & Auto-EXIF/GPS Share Pipeline (zero FileProvider XML bloat)

package app.zaxor.extension.photos;

import android.content.ClipData;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

/** Read-only, token-addressed copies. The chooser never receives the source capability. */
@SuppressWarnings("unused")
public final class PhotosCleanShareProvider extends ContentProvider {

    public static final String AUTHORITY_SUFFIX = ".zaxor.cleanshare";
    public static final String CACHE_SUBDIR = "zaxor_clean_share_v2";
    public static final int MAX_BATCH_SHARE_ITEMS = 50;
    private static final long CACHE_TTL_MS = 15L * 60L * 1000L;
    private static final int MAX_CACHED_FILES = 60;
    // Copies are made one after another, so the last item of a full batch waits for all the others.
    private static final int WAIT_SECONDS = 180;
    private static final Pattern VALID_TOKEN_RE = Pattern.compile("^[a-f0-9]{16,32}\\.(jpg|heic|mp4)$");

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

    private static final java.util.concurrent.ThreadPoolExecutor WORK = new java.util.concurrent.ThreadPoolExecutor(
            1, 1, 30, java.util.concurrent.TimeUnit.SECONDS, new java.util.concurrent.ArrayBlockingQueue<>(MAX_BATCH_SHARE_ITEMS));
    private static final java.util.concurrent.ConcurrentMap<String, java.util.concurrent.FutureTask<File>> PENDING =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static String token(String extension) {
        return java.util.UUID.randomUUID().toString().replace("-", "") + extension;
    }

    private static boolean isVideoToken(String name) {
        return name != null && name.endsWith(".mp4");
    }

    /** One type for the whole share: a mixed batch must not be offered only to photo apps. */
    static String shareType(int videos, int total) {
        return videos == 0 ? "image/jpeg" : videos == total ? "video/mp4" : "*/*";
    }

    private static Uri owned(Context ctx, String token) {
        return new Uri.Builder().scheme("content").authority(authority(ctx)).appendPath(token).build();
    }

    private static Uri schedule(Context ctx, Uri source, boolean compact) {
        if (source == null || !"content".equals(source.getScheme())) throw new IllegalArgumentException();
        if (isOwnedCleanShareUri(ctx, source)) {
            if (!isValidFileToken(source.getLastPathSegment())) throw new IllegalArgumentException();
            return owned(ctx, source.getLastPathSegment());
        }
        String type = ctx.getContentResolver().getType(source);
        String name = token(type != null && type.startsWith("video/") ? ".mp4" : ".jpg");
        java.util.concurrent.FutureTask<File> task = new java.util.concurrent.FutureTask<>(
                () -> render(ctx, source, null, name, compact));
        PENDING.put(name, task);
        try {
            WORK.execute(() -> {
                try { task.run(); } finally { PENDING.remove(name, task); }
            });
        } catch (RuntimeException rejected) {
            PENDING.remove(name, task);
            throw rejected;
        }
        return owned(ctx, name);
    }

    @SuppressWarnings("deprecation")
    public static boolean scrubShareIntentStreams(Context ctx, Intent intent) {
        if (intent == null) return false;
        boolean multi = Intent.ACTION_SEND_MULTIPLE.equals(intent.getAction());
        if (!multi && !Intent.ACTION_SEND.equals(intent.getAction())) return false;
        try {
            ClipData clip = intent.getClipData();
            boolean streams = intent.hasExtra(Intent.EXTRA_STREAM);
            if (!streams && intent.getData() == null && "text/plain".equals(intent.getType())) {
                boolean textOnly = true;
                for (int i = 0; clip != null && i < clip.getItemCount(); i++) {
                    if (clip.getItemAt(i).getUri() != null || clip.getItemAt(i).getIntent() != null) textOnly = false;
                }
                if (textOnly) { intent.setClipData(null); return false; }
            }
            ArrayList<Uri> originals = new ArrayList<>();
            if (streams && multi) {
                ArrayList<Uri> items = intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
                if (items == null || items.size() > MAX_BATCH_SHARE_ITEMS) throw new IllegalArgumentException();
                originals = items;
            }
            else if (streams) originals.add((Uri) intent.getParcelableExtra(Intent.EXTRA_STREAM));
            else if (clip != null) {
                for (int i = 0; i < clip.getItemCount() && i <= MAX_BATCH_SHARE_ITEMS; i++) {
                    originals.add(clip.getItemAt(i).getUri());
                }
            } else originals.add(intent.getData());
            clearPayload(intent);
            if (ctx == null || originals.isEmpty() || originals.size() > MAX_BATCH_SHARE_ITEMS
                    || (!multi && originals.size() != 1)) return false;
            boolean compact = PhotosSettings.isFeatureActive(PhotosPatchFeature.QUICK_SHARE_PROFILES)
                    && "compact_2mb".equals(PhotosSettings.getQuickShareProfile());
            ArrayList<Uri> copies = new ArrayList<>();
            int videos = 0;
            for (Uri source : originals) {
                Uri copy = schedule(ctx, source, compact);
                if (isVideoToken(copy.getLastPathSegment())) videos++;
                copies.add(copy);
            }
            ClipData clean = ClipData.newRawUri("Photo", copies.get(0));
            for (int i = 1; i < copies.size(); i++) clean.addItem(new ClipData.Item(copies.get(i)));
            if (multi) intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, copies);
            else intent.putExtra(Intent.EXTRA_STREAM, copies.get(0));
            intent.setType(shareType(videos, copies.size()));
            intent.setClipData(clean);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            PhotosHooks.recordHit(multi ? "auto_scrub_exif_share_batch" : "auto_scrub_exif_share");
            return true;
        } catch (RuntimeException failure) {
            clearPayload(intent);
            return false;
        }
    }

    private static void clearPayload(Intent intent) {
        intent.replaceExtras((android.os.Bundle) null);
        intent.setClipData(null);
        intent.setDataAndType(null, null);
        intent.setSelector(null);
        intent.setFlags(intent.getFlags() & ~(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                | Intent.FLAG_GRANT_PREFIX_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION));
    }

    public static Uri scrubUriToCleanProvider(Context ctx, Uri source) {
        if (ctx == null || source == null || !"content".equals(source.getScheme()) || isOwnedCleanShareUri(ctx, source)) return null;
        String name = token(".jpg");
        return render(ctx, source, null, name, false) == null ? null : owned(ctx, name);
    }

    public static Uri publishCleanJpegBytes(Context ctx, byte[] bytes) {
        if (ctx == null || bytes == null) return null;
        String name = token(".jpg");
        return render(ctx, null, bytes, name, false) == null ? null : owned(ctx, name);
    }

    private static File render(Context ctx, Uri source, byte[] bytes, String name, boolean compact) {
        File dir = resolveSafeCacheDir(ctx, true);
        if (dir == null) return null;
        pruneStaleCacheFiles(dir, System.currentTimeMillis());
        File tmp = new File(dir, name + ".tmp"), target = new File(dir, name);
        try {
            if (isVideoToken(name)) {
                // Remuxing copies only the audio and video samples, so location, device tags and trailers stay behind.
                try (ParcelFileDescriptor in = ctx.getContentResolver().openFileDescriptor(source, "r")) {
                    if (in == null || !PhotosLosslessVideoEngine.remuxMp4Lossless(in.getFileDescriptor(),
                            tmp.getPath(), 0L, -1L, PhotosLosslessVideoEngine.KEEP_ROTATION)) return null;
                }
                return tmp.length() > 0 && tmp.renameTo(target) ? target : null;
            }
            try (java.io.BufferedInputStream in = new java.io.BufferedInputStream(bytes == null
                    ? ctx.getContentResolver().openInputStream(source) : new java.io.ByteArrayInputStream(bytes), 65536);
                 java.io.BufferedOutputStream out = new java.io.BufferedOutputStream(new FileOutputStream(tmp), 65536)) {
                in.mark(4);
                boolean jpeg = in.read() == 255 && in.read() == 216;
                in.reset();
                if (jpeg && !compact) PhotosExifScrubber.streamPrivateJpeg(in, out);
                else {
                    File encoded = new File(dir, name + ".encoded.tmp");
                    try {
                        try (FileOutputStream jpegOut = new FileOutputStream(encoded)) {
                            transcode(in, jpegOut, compact);
                        }
                        try (java.io.BufferedInputStream still = new java.io.BufferedInputStream(new java.io.FileInputStream(encoded))) {
                            PhotosExifScrubber.streamPrivateJpeg(still, out);
                        }
                    } finally { encoded.delete(); }
                }
            }
            if (tmp.length() == 0 || (compact && tmp.length() >= 2000000) || !tmp.renameTo(target)) return null;
            return target;
        } catch (Exception | OutOfMemoryError unavailable) {
            return null;
        } finally {
            tmp.delete();
        }
    }

    // Decode a single still from supported containers. Never copy container boxes, profiles or trailers.
    private static void transcode(InputStream in, java.io.OutputStream out, boolean compact) throws Exception {
        android.graphics.BitmapFactory.Options opts = new android.graphics.BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        in.mark(1024 * 1024);
        android.graphics.BitmapFactory.decodeStream(in, null, opts);
        in.reset();
        if (opts.outWidth <= 0 || opts.outHeight <= 0 || !PhotosExifScrubber.supportedStill(opts.outMimeType)) {
            throw new java.io.IOException("Unsupported image");
        }
        opts.inJustDecodeBounds = false;
        opts.inSampleSize = 1;
        int edge = compact ? 1280 : 3072;
        while (Math.max(opts.outWidth, opts.outHeight) / opts.inSampleSize > edge) opts.inSampleSize *= 2;
        opts.inPreferredColorSpace = android.graphics.ColorSpace.get(android.graphics.ColorSpace.Named.SRGB);
        android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeStream(in, null, opts);
        if (bitmap == null) throw new java.io.IOException("Decode failed");
        try {
            if (!bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, compact ? 82 : 95, out)) {
                throw new java.io.IOException("Encode failed");
            }
        } finally { bitmap.recycle(); }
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
                        if (age <= CACHE_TTL_MS && child.getFileName().toString().endsWith(".tmp")) continue;
                        if (age > CACHE_TTL_MS) {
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
        java.util.concurrent.FutureTask<File> task = PENDING.get(token);
        if (task != null) {
            if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) throw new FileNotFoundException("Pending");
            try {
                if (task.get(WAIT_SECONDS, java.util.concurrent.TimeUnit.SECONDS) == null) throw new FileNotFoundException();
            } catch (Exception failure) { throw new FileNotFoundException("Clean copy unavailable"); }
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
            if (attrs.isSymbolicLink() || !attrs.isRegularFile() || System.currentTimeMillis() - attrs.lastModifiedTime().toMillis() > CACHE_TTL_MS) {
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
        String name = uri != null ? uri.getLastPathSegment() : null;
        if (isVideoToken(name)) return "video/mp4";
        return name != null && name.endsWith(".heic") ? "image/heic" : "image/jpeg";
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
