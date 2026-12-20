/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.history;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import me.toidicakhia.extension.locket.debug.LocketLogger;

/**
 * Shared public-gallery media saver supporting configurable {@code Pictures/...}, {@code DCIM/...},
 * and {@code Movies/...} relative paths, API 29+ {@link MediaStore} {@code IS_PENDING} transactions
 * (with automatic Android Q video directory remapping and API 30+ fallback), and API 27–28
 * synchronized atomic {@code .part} writes.
 */
public final class LocketGallerySaver {

    public static final String DEFAULT_BASE_DIR = "Pictures/Locket";

    private static final String MEDIASTORE_COL_RELATIVE_PATH = "relative_path";
    private static final String MEDIASTORE_COL_IS_PENDING = "is_pending";
    private static final String MEDIASTORE_COL_DATE_TAKEN = "datetaken";
    private static final int IO_BUFFER_BYTES = 16 * 1024;
    private static final int MAX_SEGMENT_LEN = 48;
    private static final int MAX_BASE_SEGMENTS = 5;
    private static final int MAX_SAVE_SEGMENTS = 7;
    private static final int MAX_FILENAME_LEN = 128;
    private static final Object LEGACY_FILE_LOCK = new Object();
    private static final AtomicInteger PART_SEQ = new AtomicInteger(0);

    public interface StreamCopier {
        boolean copy(OutputStream out) throws IOException;
    }

    private LocketGallerySaver() {
    }

    /**
     * Normalizes a user-configured base directory and optional subfolder into a safe Android
     * {@code MediaStore} relative path rooted strictly under {@code Pictures/} or {@code DCIM/}.
     *
     * <p>Examples:
     * <ul>
     *   <li>{@code ("Pictures/image", "Lmao")} -> {@code "Pictures/image/Lmao"}</li>
     *   <li>{@code ("DCIM/Locket", "Lmao")} -> {@code "DCIM/Locket/Lmao"}</li>
     *   <li>{@code ("image", "Lmao")} -> {@code "Pictures/image/Lmao"}</li>
     *   <li>{@code ("../etc/passwd", "Safe/Name")} -> {@code "Pictures/Locket/Safe_Name"}</li>
     *   <li>{@code ("", "VIP")} -> {@code "Pictures/Locket/VIP"}</li>
     * </ul>
     */
    public static String normalizeRelativeDir(String rawBaseDir, String optionalSubfolder) {
        String base = normalizeBaseDir(rawBaseDir);
        String sub = sanitizeSingleSegment(optionalSubfolder);
        if (sub.isEmpty()) {
            return base;
        }
        return base + "/" + sub;
    }

    /**
     * Normalizes a base directory alone (without a trailing subfolder). Always rooted under
     * {@code Pictures/...}, {@code DCIM/...}, or {@code Movies/...}, defaulting to
     * {@value #DEFAULT_BASE_DIR} when blank or containing path traversal ({@code ..} or leading
     * slash).
     */
    public static String normalizeBaseDir(String rawBaseDir) {
        return normalizeDirInternal(rawBaseDir, MAX_BASE_SEGMENTS);
    }

    /**
     * Normalizes a full relative save directory (base directory + optional subfolder), preserving
     * up to {@value #MAX_SAVE_SEGMENTS} total segments so a 6-segment base directory plus a friend
     * subfolder is never truncated on save.
     */
    static String normalizeSaveDir(String rawRelativeDir) {
        return normalizeDirInternal(rawRelativeDir, MAX_SAVE_SEGMENTS);
    }

    private static String normalizeDirInternal(String rawDir, int maxTotalSegments) {
        if (rawDir == null) {
            return DEFAULT_BASE_DIR;
        }
        String trimmed = stripControlChars(rawDir).trim();
        if (trimmed.isEmpty()) {
            return DEFAULT_BASE_DIR;
        }
        // Reject leading slashes or explicit traversal attempts outright.
        if (trimmed.startsWith("/") || trimmed.startsWith("\\")) {
            return DEFAULT_BASE_DIR;
        }
        String unified = trimmed.replace('\\', '/');
        String[] rawParts = unified.split("/");
        List<String> cleanSegments = new ArrayList<>();
        for (String rawPart : rawParts) {
            String p = rawPart.trim();
            if (p.isEmpty()) {
                continue;
            }
            if (".".equals(p) || "..".equals(p) || p.contains("..")) {
                return DEFAULT_BASE_DIR;
            }
            String safe = sanitizePathPiece(p);
            if (safe.isEmpty()) {
                continue;
            }
            cleanSegments.add(safe);
        }
        if (cleanSegments.isEmpty()) {
            return DEFAULT_BASE_DIR;
        }

        String firstLower = cleanSegments.get(0).toLowerCase(Locale.US);
        String root;
        int startIndex;
        if ("pictures".equals(firstLower)) {
            root = "Pictures";
            startIndex = 1;
        } else if ("dcim".equals(firstLower)) {
            root = "DCIM";
            startIndex = 1;
        } else if ("movies".equals(firstLower)) {
            root = "Movies";
            startIndex = 1;
        } else {
            root = "Pictures";
            startIndex = 0;
        }

        if (startIndex >= cleanSegments.size()) {
            // Bare "Pictures", "DCIM", or "Movies" without subfolder -> keep tidy under Locket.
            return root + "/Locket";
        }
        int maxSubSegments = Math.max(1, maxTotalSegments - 1);
        int endIndex = Math.min(cleanSegments.size(), startIndex + maxSubSegments);
        StringBuilder sb = new StringBuilder(root);
        for (int i = startIndex; i < endIndex; i++) {
            sb.append('/').append(cleanSegments.get(i));
        }
        return sb.toString();
    }

    /**
     * Pure-JVM helper resolving the primary MediaStore relative directory for a video upload.
     *
     * <p>On Android 10 (API 29), {@link MediaStore.Video.Media} rejects {@code Pictures/...}
     * relative paths with {@link IllegalArgumentException}, so {@code Pictures/<sub...>} is
     * remapped to {@code Movies/<sub...>}. On API 30+, {@code normalizedDir} is attempted first
     * with automatic fallback in {@link #saveViaMediaStoreApi29}.
     */
    public static String resolveVideoMediaStoreRelativeDir(String normalizedDir, int sdkInt) {
        String dir = (normalizedDir == null || normalizedDir.trim().isEmpty())
                ? DEFAULT_BASE_DIR
                : normalizedDir.trim();
        if (sdkInt <= 29) {
            if (dir.startsWith("Pictures/")) {
                return "Movies/" + dir.substring("Pictures/".length());
            }
            if ("Pictures".equals(dir)) {
                return "Movies/Locket";
            }
        }
        return dir;
    }

    /**
     * Defensively sanitizes a target filename so path separators ({@code /}, {@code \}),
     * traversal sequences ({@code ..}), or control characters cannot escape the target directory.
     */
    public static String sanitizeFileName(String rawFileName) {
        if (rawFileName == null) {
            return "locket_media";
        }
        String cleaned = stripControlChars(rawFileName).trim();
        if (cleaned.isEmpty()) {
            return "locket_media";
        }
        while (cleaned.contains("..")) {
            cleaned = cleaned.replace("..", "_");
        }
        StringBuilder sb = new StringBuilder(Math.min(MAX_FILENAME_LEN, cleaned.length()));
        boolean lastUnderscore = false;
        for (int i = 0; i < cleaned.length(); i++) {
            char c = cleaned.charAt(i);
            if (isIllegalPathChar(c)) {
                if (sb.length() > 0 && !lastUnderscore) {
                    sb.append('_');
                    lastUnderscore = true;
                }
            } else {
                sb.append(c);
                lastUnderscore = (c == '_');
            }
        }
        int start = 0;
        int end = sb.length();
        while (start < end && (sb.charAt(start) == '.' || sb.charAt(start) == ' ' || sb.charAt(start) == '_')) {
            start++;
        }
        while (end > start && (sb.charAt(end - 1) == '.' || sb.charAt(end - 1) == ' ')) {
            end--;
        }
        String result = sb.substring(start, end);
        if (result.length() > MAX_FILENAME_LEN) {
            int dot = result.lastIndexOf('.');
            String ext = (dot > 0 && result.length() - dot <= 10) ? result.substring(dot) : "";
            int stemLimit = Math.max(1, MAX_FILENAME_LEN - ext.length());
            String stem = result.substring(0, Math.min(stemLimit, result.length()));
            if (!stem.isEmpty() && Character.isHighSurrogate(stem.charAt(stem.length() - 1))) {
                stem = stem.substring(0, stem.length() - 1);
            }
            result = stem + ext;
        }
        if (result.isEmpty() || ".".equals(result) || "..".equals(result)) {
            return "locket_media";
        }
        return result;
    }

    /**
     * Sanitizes a single directory segment (such as a friend display name or custom nickname) so
     * it cannot introduce path separators, traversal dots, control characters, or illegal
     * filesystem characters.
     */
    public static String sanitizeSingleSegment(String raw) {
        if (raw == null) {
            return "";
        }
        String noCtrl = stripControlChars(raw).trim();
        if (noCtrl.isEmpty()) {
            return "";
        }
        // Replace traversal runs and illegal filesystem/path chars with '_'.
        String replaced = noCtrl.replace("..", "_");
        StringBuilder sb = new StringBuilder(Math.min(MAX_SEGMENT_LEN, replaced.length()));
        boolean lastUnderscore = false;
        for (int i = 0; i < replaced.length() && sb.length() < MAX_SEGMENT_LEN; i++) {
            char c = replaced.charAt(i);
            if (isIllegalPathChar(c)) {
                if (sb.length() > 0 && !lastUnderscore) {
                    sb.append('_');
                    lastUnderscore = true;
                }
            } else {
                sb.append(c);
                lastUnderscore = (c == '_');
            }
        }
        // Trim leading/trailing dots, spaces, and underscores so segments like "../" or "foo." stay valid.
        int start = 0;
        int end = sb.length();
        while (start < end && isEdgeTrimChar(sb.charAt(start))) {
            start++;
        }
        while (end > start && isEdgeTrimChar(sb.charAt(end - 1))) {
            end--;
        }
        if (end > start && Character.isHighSurrogate(sb.charAt(end - 1))) {
            end--;
        }
        String result = sb.substring(start, end);
        if (result.isEmpty() || ".".equals(result) || "..".equals(result)) {
            return "";
        }
        return result;
    }

    private static String sanitizePathPiece(String raw) {
        StringBuilder sb = new StringBuilder(Math.min(MAX_SEGMENT_LEN, raw.length()));
        boolean lastUnderscore = false;
        for (int i = 0; i < raw.length() && sb.length() < MAX_SEGMENT_LEN; i++) {
            char c = raw.charAt(i);
            if (isIllegalPathChar(c)) {
                if (sb.length() > 0 && !lastUnderscore) {
                    sb.append('_');
                    lastUnderscore = true;
                }
            } else {
                sb.append(c);
                lastUnderscore = (c == '_');
            }
        }
        int start = 0;
        int end = sb.length();
        while (start < end && isEdgeTrimChar(sb.charAt(start))) {
            start++;
        }
        while (end > start && isEdgeTrimChar(sb.charAt(end - 1))) {
            end--;
        }
        if (end > start && Character.isHighSurrogate(sb.charAt(end - 1))) {
            end--;
        }
        return sb.substring(start, end);
    }

    private static String stripControlChars(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x20 && c != 0x7F) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static boolean isIllegalPathChar(char c) {
        return c == '/' || c == '\\' || c == ':' || c == '*' || c == '?'
                || c == '"' || c == '<' || c == '>' || c == '|'
                || c < 0x20 || c == 0x7F;
    }

    private static boolean isEdgeTrimChar(char c) {
        return c == '.' || c == '_' || c == ' ';
    }

    /**
     * Saves an {@link InputStream} into the normalized relative directory (e.g.
     * {@code "Pictures/image/Lmao"} or {@code "DCIM/Locket/Bookmarks"}).
     */
    public static boolean saveStreamToRelativePath(
            Context context,
            InputStream in,
            String relativePath,
            String fileName,
            String mimeType,
            boolean isVideo,
            long timestampMs,
            long maxBytes,
            String logTag
    ) throws IOException {
        return saveStreamToRelativePath(
                context, in, relativePath, fileName, mimeType, isVideo, timestampMs,
                maxBytes, false, true, null, logTag
        );
    }

    public static boolean saveStreamToRelativePath(
            Context context,
            InputStream in,
            String relativePath,
            String fileName,
            String mimeType,
            boolean isVideo,
            long timestampMs,
            long maxBytes,
            boolean requireLegacyStoragePermission,
            boolean resolveUniqueOnLegacy,
            StreamCopier customCopier,
            String logTag
    ) throws IOException {
        if (context == null || (in == null && customCopier == null)) {
            return false;
        }
        String normalizedDir = normalizeSaveDir(relativePath);
        String safeFileName = sanitizeFileName(fileName);
        if (Build.VERSION.SDK_INT >= 29) {
            return saveViaMediaStoreApi29(
                    context, in, normalizedDir, safeFileName, mimeType, isVideo, timestampMs,
                    maxBytes, customCopier, logTag
            );
        }
        return saveViaLegacyPublicDir(
                context, in, normalizedDir, safeFileName, mimeType, timestampMs, maxBytes,
                requireLegacyStoragePermission, resolveUniqueOnLegacy, customCopier, logTag
        );
    }

    private static boolean saveViaMediaStoreApi29(
            Context context,
            InputStream in,
            String normalizedRelativeDir,
            String fileName,
            String mimeType,
            boolean isVideo,
            long timestampMs,
            long maxBytes,
            StreamCopier customCopier,
            String logTag
    ) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri collection = isVideo
                ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        List<String> candidateDirs = new ArrayList<>(3);
        if (isVideo) {
            String primaryDir = resolveVideoMediaStoreRelativeDir(normalizedRelativeDir, Build.VERSION.SDK_INT);
            candidateDirs.add(primaryDir);
            if (primaryDir.startsWith("Pictures/")) {
                String sub = primaryDir.substring("Pictures/".length());
                candidateDirs.add("Movies/" + sub);
                candidateDirs.add("DCIM/" + sub);
            } else if (primaryDir.startsWith("Movies/")) {
                String sub = primaryDir.substring("Movies/".length());
                candidateDirs.add("DCIM/" + sub);
            }
        } else {
            candidateDirs.add(normalizedRelativeDir);
            if (normalizedRelativeDir.startsWith("Movies/")) {
                String sub = normalizedRelativeDir.substring("Movies/".length());
                candidateDirs.add("Pictures/" + sub);
                candidateDirs.add("DCIM/" + sub);
            }
        }

        long effectiveTs = timestampMs > 0L ? timestampMs : System.currentTimeMillis();
        long epochSec = Math.max(1L, effectiveTs / 1000L);
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        values.put(MediaStore.MediaColumns.DATE_ADDED, epochSec);
        values.put(MediaStore.MediaColumns.DATE_MODIFIED, epochSec);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MEDIASTORE_COL_DATE_TAKEN, effectiveTs);
            values.put(MEDIASTORE_COL_IS_PENDING, 1);
        }

        Uri destUri = null;
        String attemptedDir = candidateDirs.get(0);
        for (int i = 0; i < candidateDirs.size(); i++) {
            attemptedDir = candidateDirs.get(i);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MEDIASTORE_COL_RELATIVE_PATH, attemptedDir);
            }
            try {
                destUri = resolver.insert(collection, values);
                if (destUri != null) {
                    break;
                }
            } catch (IllegalArgumentException ex) {
                if (i == candidateDirs.size() - 1) {
                    logWarn(logTag, "MediaStore insert rejected for " + fileName + " in " + attemptedDir + ": " + ex.getMessage());
                    return false;
                }
                logWarn(logTag, "MediaStore rejected " + attemptedDir + ", retrying fallback");
            }
        }
        if (destUri == null) {
            logWarn(logTag, "MediaStore insert returned null for " + fileName + " in " + attemptedDir);
            return false;
        }
        boolean committed = false;
        try {
            boolean copied;
            try (OutputStream out = resolver.openOutputStream(destUri)) {
                if (out == null) {
                    return false;
                }
                copied = customCopier != null
                        ? customCopier.copy(out)
                        : copyBoundedNonEmpty(in, out, maxBytes, false);
                out.flush();
            }
            if (!copied) {
                return false;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues done = new ContentValues();
                done.put(MEDIASTORE_COL_IS_PENDING, 0);
                resolver.update(destUri, done, null, null);
            }
            committed = true;
            return true;
        } finally {
            if (!committed) {
                try {
                    resolver.delete(destUri, null, null);
                } catch (RuntimeException ignored) {
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean saveViaLegacyPublicDir(
            Context context,
            InputStream in,
            String normalizedRelativeDir,
            String fileName,
            String mimeType,
            long timestampMs,
            long maxBytes,
            boolean requireLegacyStoragePermission,
            boolean resolveUniqueOnLegacy,
            StreamCopier customCopier,
            String logTag
    ) throws IOException {
        if (requireLegacyStoragePermission
                && context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            logWarn(logTag, "WRITE_EXTERNAL_STORAGE not granted on API " + Build.VERSION.SDK_INT);
            return false;
        }
        int slash = normalizedRelativeDir.indexOf('/');
        String rootName = slash > 0 ? normalizedRelativeDir.substring(0, slash) : normalizedRelativeDir;
        String subPath = slash > 0 ? normalizedRelativeDir.substring(slash + 1) : "";
        String envRoot;
        if ("DCIM".equalsIgnoreCase(rootName)) {
            envRoot = Environment.DIRECTORY_DCIM;
        } else if ("Movies".equalsIgnoreCase(rootName)) {
            envRoot = Environment.DIRECTORY_MOVIES;
        } else {
            envRoot = Environment.DIRECTORY_PICTURES;
        }
        File publicRoot = Environment.getExternalStoragePublicDirectory(envRoot);
        File targetDir = subPath.isEmpty() ? publicRoot : new File(publicRoot, subPath);
        if (!targetDir.exists() && !targetDir.mkdirs() && !targetDir.isDirectory()) {
            return false;
        }
        File partFile = new File(
                targetDir,
                fileName + ".part." + Thread.currentThread().getId() + "." + PART_SEQ.incrementAndGet()
        );
        boolean committed = false;
        try {
            boolean copied;
            try (FileOutputStream fos = new FileOutputStream(partFile, false)) {
                copied = customCopier != null
                        ? customCopier.copy(fos)
                        : copyBoundedNonEmpty(in, fos, maxBytes, false);
                fos.flush();
                fos.getFD().sync();
            }
            if (!copied) {
                return false;
            }
            File finalFile;
            synchronized (LEGACY_FILE_LOCK) {
                finalFile = resolveUniqueOnLegacy
                        ? resolveUniqueFile(targetDir, fileName)
                        : new File(targetDir, fileName);
                if (!partFile.renameTo(finalFile)) {
                    if (finalFile.exists() && !finalFile.delete()) {
                        return false;
                    }
                    if (!partFile.renameTo(finalFile)) {
                        return false;
                    }
                }
            }
            committed = true;
            if (timestampMs > 0L) {
                //noinspection ResultOfMethodCallIgnored
                finalFile.setLastModified(timestampMs);
            }
            MediaScannerConnection.scanFile(
                    context,
                    new String[]{finalFile.getAbsolutePath()},
                    new String[]{mimeType},
                    null
            );
            return true;
        } finally {
            if (!committed && partFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                partFile.delete();
            }
        }
    }

    public static boolean copyBoundedNonEmpty(
            InputStream in,
            OutputStream out,
            long maxBytes,
            boolean throwOnOverflow
    ) throws IOException {
        byte[] buf = new byte[IO_BUFFER_BYTES];
        long total = 0L;
        int n;
        while ((n = in.read(buf)) >= 0) {
            if (n > 0) {
                total += n;
                if (maxBytes > 0L && total > maxBytes) {
                    if (throwOnOverflow) {
                        throw new IOException("Media exceeded " + maxBytes + " byte safety limit");
                    }
                    return false;
                }
                out.write(buf, 0, n);
            }
        }
        if (total <= 0L) {
            if (throwOnOverflow) {
                throw new IOException("Media stream was empty (0 bytes)");
            }
            return false;
        }
        return true;
    }

    private static File resolveUniqueFile(File dir, String desiredName) {
        File candidate = new File(dir, desiredName);
        if (!candidate.exists()) {
            return candidate;
        }
        int dot = desiredName.lastIndexOf('.');
        String stem = dot > 0 ? desiredName.substring(0, dot) : desiredName;
        String ext = dot > 0 ? desiredName.substring(dot) : "";
        for (int n = 1; n <= 999; n++) {
            File alt = new File(dir, stem + "_" + n + ext);
            if (!alt.exists()) {
                return alt;
            }
        }
        return candidate;
    }

    private static void logWarn(String tag, String msg) {
        if (tag == null || tag.isEmpty()) {
            return;
        }
        try {
            LocketLogger.w(tag, msg);
        } catch (Throwable ignored) {
        }
    }
}
