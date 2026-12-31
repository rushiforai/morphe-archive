/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Portions derived from https://github.com/SysAdminDoc/HushMessenger (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerMediaHelpers.java
// Java / Android API 26+ / KazeXor Media Quality, ISO-BMFF/xHE-AAC Remux & Dynamic Notes Engine

package app.zaxor.extension.messenger;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ExifInterface;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.text.InputFilter;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Runtime helpers for Messenger Media Quality, xHE-AAC Video Fix, Chat-Head Video, and Longer Notes.
 */
@SuppressWarnings("unused")
public final class MessengerMediaHelpers {
    /** Safe ceiling below Meta's 20 MB photo attachment limit (leaves room for E2EE framing). */
    static final long PHOTO_MAX_BYTES = 19_500_000L;
    /** Maximum source photo file read before smart anti-drop re-encode (64 MB for 48MP/RAW/PNG). */
    private static final long PHOTO_SOURCE_READ_CAP_BYTES = 64_000_000L;
    /** Safe ceiling below Meta's 25 MiB video limit so E2EE encryption overhead never triggers drop. */
    static final long VIDEO_MAX_BYTES = 24_500_000L;
    private static final double MIN_PHOTO_TARGET = 512.0;
    private static final int ULTRA_HD_MIN_RESOLUTION = 4096;
    private static final int ULTRA_HD_MAX_RESOLUTION = 8192;
    private static final int ULTRA_HD_JPEG_QUALITY = 98;
    private static final int[] ANTI_DROP_JPEG_QUALITIES = new int[]{98, 95, 92, 88, 82};
    private static final String NATIVE_UIT_TRANSCODER = "ENABLE_UIT_TRANSCODING";

    private static final ExecutorService PHOTO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorMessenger-Media");
        t.setDaemon(true);
        return t;
    });

    private MessengerMediaHelpers() {}

    // ── Original Photo Quality & Ultra-HD Anti-Drop Engine ──────────────────

    @SuppressWarnings("unchecked")
    public static void transcodeConfig(Map<?, ?> config) {
        if (config == null) return;
        try {
            if (!MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY)) return;
            Map<Object, Object> m = (Map<Object, Object>) config;
            m.put(NATIVE_UIT_TRANSCODER, Boolean.FALSE);
            m.put("ENABLE_UIT_V2", Boolean.FALSE);
            m.put("UIT_TRANSCODE_ENABLE_JARVIS", Boolean.FALSE);
            m.put("ENABLE_RANDOMIZED_COMPRESSION_QUALITY", Boolean.FALSE);
            m.put("ENABLE_FALLBACK_TO_JAVA_TRANSCODER", Boolean.TRUE);
            m.put("MAX_COMPRESSION_QUALITY", Integer.valueOf(100));
            m.put("MAX_HD_COMPRESSION_QUALITY", Integer.valueOf(100));
            m.put("MIN_COMPRESSION_QUALITY", Integer.valueOf(96));
            m.put("MAX_HIGH_RES_IMAGE_SIZE", Integer.valueOf(ULTRA_HD_MAX_RESOLUTION));
            m.put("PASSTHROUGH_THRESHOLD_KB", Integer.valueOf(19_500));
        } catch (Throwable t) {
            MessengerLogger.w("transcodeConfig override skipped: " + t.getMessage());
        }
    }

    /** Raises Meta's PhotoQuality resolution floor to at least 4K (4096px) when Ultra-HD is enabled. */
    public static int photoQualityFloor(int stockResolution) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY)) {
            return stockResolution;
        }
        return Math.max(stockResolution, ULTRA_HD_MIN_RESOLUTION);
    }

    /** Raises Java transcoder JPEG quality to 98 when Ultra-HD photo upload is enabled. */
    public static int imageTranscodeQuality(int stockQuality) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY)) {
            return stockQuality;
        }
        return Math.max(stockQuality, ULTRA_HD_JPEG_QUALITY);
    }

    /**
     * Lifts Meta's per-image {@code TARGET_IMAGE_SIZE_LIMIT} (which otherwise caps non-HD uploads
     * at 2048px/2400px -> e.g. 1220x2712 downscaled to 1080x2401) and forces {@code IS_HD = true}
     * inside {@code DefaultMediaTranscoder}'s image extra-config parser, while keeping small
     * preview thumbnails untouched.
     */
    @SuppressWarnings("unchecked")
    public static void boostPhotoTranscodeExtras(Map<?, ?> extras) {
        if (extras == null || !MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY)) {
            return;
        }
        try {
            if (Boolean.TRUE.equals(extras.get("IS_PREVIEW"))) return;
            Map<Object, Object> m = (Map<Object, Object>) extras;
            m.put("IS_HD", Boolean.TRUE);
            m.put("TARGET_IMAGE_SIZE_LIMIT", String.valueOf(ULTRA_HD_MAX_RESOLUTION));
        } catch (Throwable t) {
            MessengerLogger.w("boostPhotoTranscodeExtras skipped: " + t.getMessage());
        }
    }

    public static double decodeWidth(String url, double maxW, double maxH) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY)) return maxW;
        if (maxW < MIN_PHOTO_TARGET && maxH < MIN_PHOTO_TARGET) return maxW;
        int[] dims = probeJpegDimensions(url);
        return (dims != null && dims[0] > maxW) ? dims[0] : maxW;
    }

    public static double decodeHeight(String url, double maxW, double maxH) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY)) return maxH;
        if (maxW < MIN_PHOTO_TARGET && maxH < MIN_PHOTO_TARGET) return maxH;
        int[] dims = probeJpegDimensions(url);
        return (dims != null && dims[1] > maxH) ? dims[1] : maxH;
    }

    public static Bitmap decodeFile(String path) {
        if (path == null) return null;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, opts);
            int sample = 1;
            long pixels = (long) Math.max(1, opts.outWidth) * (long) Math.max(1, opts.outHeight);
            while ((pixels * 4L) / ((long) sample * sample) > (128L << 20) && sample < 32) {
                sample <<= 1;
            }
            opts.inJustDecodeBounds = false;
            opts.inSampleSize = sample;
            return BitmapFactory.decodeFile(path, opts);
        } catch (Throwable t) {
            MessengerLogger.e("decodeFile fallback", t);
            return BitmapFactory.decodeFile(path);
        }
    }

    public static byte[] syncPhoto(String url, double maxW, double maxH, String options, Map<?, ?> extras) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY)) return null;
        if (extras != null && Boolean.TRUE.equals(extras.get("IS_PREVIEW"))) return null;
        if (maxW < MIN_PHOTO_TARGET && maxH < MIN_PHOTO_TARGET) return null;
        boostPhotoTranscodeExtras(extras);
        File tempContent = null;
        try {
            File src = resolveLocalFile(url);
            if (src == null && url != null && url.startsWith("content://")) {
                tempContent = copyContentUriToTempPhoto(url);
                src = tempContent;
            }
            if (src == null) return null;
            if (isPassableJpeg(src)) {
                byte[] bytes = MessengerWaveVHelpers.scrubJpegBytesIfEnabled(readBoundedBytes(src, PHOTO_MAX_BYTES));
                bytes = MessengerWave12Helpers.applyWatermarkBytesIfEnabled(bytes);
                MessengerLogger.i("UltraHD syncPhoto lossless JPEG bytes=" + (bytes != null ? bytes.length : 0));
                return bytes;
            }
            // Non-JPEG (PNG screenshot, WebP, HEIC/HEIF) or oversized >19.5MB JPEG:
            // Preserve full resolution (up to 8K) and smart-encode with anti-drop quality ladder.
            byte[] ultraHd = encodeUltraHdAntiDropJpeg(src);
            if (ultraHd != null && ultraHd.length > 0) {
                byte[] out = MessengerWaveVHelpers.scrubJpegBytesIfEnabled(ultraHd);
                out = MessengerWave12Helpers.applyWatermarkBytesIfEnabled(out);
                MessengerLogger.i("UltraHD syncPhoto encoded bytes=" + (out != null ? out.length : 0));
                return out;
            }
            return null;
        } catch (Throwable t) {
            MessengerLogger.w("Original photo sync fallback: " + t.getMessage());
            return null;
        } finally {
            if (tempContent != null) {
                //noinspection ResultOfMethodCallIgnored
                tempContent.delete();
            }
        }
    }

    public static boolean asyncPhoto(
            String url,
            double maxW,
            double maxH,
            String options,
            Map<?, ?> extras,
            Object callback
    ) {
        if (callback == null || !MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY)) {
            return false;
        }
        if (extras != null && Boolean.TRUE.equals(extras.get("IS_PREVIEW"))) return false;
        if (maxW < MIN_PHOTO_TARGET && maxH < MIN_PHOTO_TARGET) return false;
        boostPhotoTranscodeExtras(extras);
        File tempContent = null;
        try {
            File src = resolveLocalFile(url);
            if (src == null && url != null && url.startsWith("content://")) {
                tempContent = copyContentUriToTempPhoto(url);
                src = tempContent;
            }
            if (src == null) return false;
            int[] dims = probeJpegDimensions(src.getAbsolutePath());
            if (dims == null) return false;
            Method success = findSuccessCallback(callback.getClass());
            if (success == null) return false;

            File cacheDir = MessengerSettings.getAppContext() != null
                    ? MessengerSettings.getAppContext().getCacheDir()
                    : src.getParentFile();
            if (cacheDir == null) return false;
            final File copy = File.createTempFile("zaxor_photo_", ".jpg", cacheDir);
            try {
                if (isPassableJpeg(src)) {
                    copyBoundedFile(src, copy, PHOTO_MAX_BYTES);
                    MessengerWaveVHelpers.scrubJpegFileIfEnabled(copy);
                    MessengerWave12Helpers.applyWatermarkFileIfEnabled(copy);
                } else {
                    byte[] ultraHd = encodeUltraHdAntiDropJpeg(src);
                    if (ultraHd == null || ultraHd.length == 0) {
                        //noinspection ResultOfMethodCallIgnored
                        copy.delete();
                        return false;
                    }
                    ultraHd = MessengerWave12Helpers.applyWatermarkBytesIfEnabled(
                            MessengerWaveVHelpers.scrubJpegBytesIfEnabled(ultraHd));
                    try (FileOutputStream fos = new FileOutputStream(copy)) {
                        fos.write(ultraHd);
                        fos.flush();
                    }
                }
            } catch (Throwable copyErr) {
                //noinspection ResultOfMethodCallIgnored
                copy.delete();
                throw copyErr;
            }

            final int w = dims[0];
            final int h = dims[1];
            final long len = copy.length();
            MessengerLogger.i("UltraHD asyncPhoto ready " + w + "x" + h + " bytes=" + len);
            PHOTO_EXEC.execute(() -> {
                try {
                    invokePhotoSuccess(callback, success, Uri.fromFile(copy).toString(), w, h, len);
                } catch (Throwable err) {
                    MessengerLogger.e("Original photo async callback error", err);
                    //noinspection ResultOfMethodCallIgnored
                    copy.delete();
                }
            });
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("Original photo async fallback: " + t.getMessage());
            return false;
        } finally {
            if (tempContent != null) {
                //noinspection ResultOfMethodCallIgnored
                tempContent.delete();
            }
        }
    }

    private static File copyContentUriToTempPhoto(String contentUri) {
        Context ctx = MessengerSettings.getAppContext();
        if (ctx == null || contentUri == null) return null;
        File out = null;
        try (InputStream is = ctx.getContentResolver().openInputStream(Uri.parse(contentUri))) {
            if (is == null) return null;
            out = File.createTempFile("zaxor_src_photo_", ".bin", ctx.getCacheDir());
            try (FileOutputStream fos = new FileOutputStream(out)) {
                byte[] buf = new byte[16384];
                long total = 0L;
                int n;
                while ((n = is.read(buf)) != -1) {
                    total += n;
                    if (total > PHOTO_SOURCE_READ_CAP_BYTES) {
                        throw new IOException("Source photo exceeds 64 MB safety cap");
                    }
                    fos.write(buf, 0, n);
                }
            }
            return out;
        } catch (Throwable ignored) {
            if (out != null) {
                //noinspection ResultOfMethodCallIgnored
                out.delete();
            }
            return null;
        }
    }

    /**
     * Decodes any supported photo (PNG, WebP, HEIC/HEIF, or oversized JPEG >19.5 MB) at full
     * native resolution (capped safely at 8K / 128 MB RAM) and encodes to Ultra-HD JPEG using
     * an anti-drop quality ladder (98 -> 95 -> 92 -> 88 -> 82) so uploads stay crisp AND never
     * exceed Meta's attachment ceiling.
     */
    private static byte[] encodeUltraHdAntiDropJpeg(File src) {
        if (src == null || !src.isFile() || src.length() < 64L || src.length() > PHOTO_SOURCE_READ_CAP_BYTES) {
            return null;
        }
        Bitmap bmp = null;
        Bitmap oriented = null;
        try {
            bmp = decodeFile(src.getAbsolutePath());
            if (bmp == null || bmp.getWidth() <= 0 || bmp.getHeight() <= 0) return null;
            oriented = applyExifOrientationIfNeeded(bmp, src.getAbsolutePath());
            Bitmap target = oriented != null ? oriented : bmp;
            for (int q : ANTI_DROP_JPEG_QUALITIES) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream(Math.min((int) src.length(), 2 * 1024 * 1024));
                if (target.compress(Bitmap.CompressFormat.JPEG, q, baos)) {
                    byte[] out = baos.toByteArray();
                    if (out.length > 0 && out.length <= PHOTO_MAX_BYTES) {
                        return out;
                    }
                }
            }
            return null;
        } catch (Throwable t) {
            MessengerLogger.w("encodeUltraHdAntiDropJpeg fallback: " + t.getMessage());
            return null;
        } finally {
            if (oriented != null && oriented != bmp) {
                try { oriented.recycle(); } catch (Throwable ignored) {}
            }
            if (bmp != null) {
                try { bmp.recycle(); } catch (Throwable ignored) {}
            }
        }
    }

    private static Bitmap applyExifOrientationIfNeeded(Bitmap bmp, String path) {
        try {
            ExifInterface exif = new ExifInterface(path);
            int orient = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            android.graphics.Matrix m = new android.graphics.Matrix();
            switch (orient) {
                case ExifInterface.ORIENTATION_ROTATE_90: m.postRotate(90f); break;
                case ExifInterface.ORIENTATION_ROTATE_180: m.postRotate(180f); break;
                case ExifInterface.ORIENTATION_ROTATE_270: m.postRotate(270f); break;
                case ExifInterface.ORIENTATION_FLIP_HORIZONTAL: m.postScale(-1f, 1f); break;
                case ExifInterface.ORIENTATION_FLIP_VERTICAL: m.postScale(1f, -1f); break;
                case ExifInterface.ORIENTATION_TRANSPOSE: m.postRotate(90f); m.postScale(-1f, 1f); break;
                case ExifInterface.ORIENTATION_TRANSVERSE: m.postRotate(270f); m.postScale(-1f, 1f); break;
                default: return bmp;
            }
            return Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
        } catch (Throwable ignored) {
            return bmp;
        }
    }

    private static File resolveLocalFile(String url) {
        if (url == null || url.isEmpty()) return null;
        String path = url;
        if (url.startsWith("file://")) {
            Uri u = Uri.parse(url);
            path = u.getPath();
        }
        if (path == null || path.isEmpty()) return null;
        File f = new File(path);
        return (f.isFile() && f.canRead()) ? f : null;
    }

    private static boolean isPassableJpeg(File f) {
        long len = f.length();
        if (len < 128L || len > PHOTO_MAX_BYTES) return false;
        try (FileInputStream fis = new FileInputStream(f)) {
            int b0 = fis.read();
            int b1 = fis.read();
            return b0 == 0xFF && b1 == 0xD8;
        } catch (IOException ignored) {
            return false;
        }
    }

    private static int[] probeJpegDimensions(String url) {
        File f = resolveLocalFile(url);
        if (f == null) return null;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(f.getAbsolutePath(), opts);
        if (opts.outWidth <= 0 || opts.outHeight <= 0) return null;
        int w = opts.outWidth;
        int h = opts.outHeight;
        try {
            ExifInterface exif = new ExifInterface(f.getAbsolutePath());
            int orient = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
            if (orient == ExifInterface.ORIENTATION_ROTATE_90
                    || orient == ExifInterface.ORIENTATION_ROTATE_270
                    || orient == ExifInterface.ORIENTATION_TRANSPOSE
                    || orient == ExifInterface.ORIENTATION_TRANSVERSE) {
                int tmp = w;
                w = h;
                h = tmp;
            }
        } catch (Throwable ignored) {}
        return new int[]{w, h};
    }

    private static byte[] readBoundedBytes(File f, long maxBytes) throws IOException {
        if (f.length() > maxBytes) throw new IOException("Exceeds cap");
        try (FileInputStream fis = new FileInputStream(f);
             ByteArrayOutputStream baos = new ByteArrayOutputStream((int) f.length())) {
            byte[] buf = new byte[8192];
            long total = 0;
            int n;
            while ((n = fis.read(buf)) != -1) {
                total += n;
                if (total > maxBytes) throw new IOException("Exceeds cap");
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        }
    }

    private static void copyBoundedFile(File src, File dst, long maxBytes) throws IOException {
        try (FileInputStream fis = new FileInputStream(src);
             FileOutputStream fos = new FileOutputStream(dst)) {
            byte[] buf = new byte[16384];
            long total = 0;
            int n;
            while ((n = fis.read(buf)) != -1) {
                total += n;
                if (total > maxBytes) throw new IOException("Exceeds cap");
                fos.write(buf, 0, n);
            }
        }
    }

    private static Method findSuccessCallback(Class<?> cls) {
        for (Method m : cls.getMethods()) {
            if ("success".equals(m.getName())) return m;
        }
        return null;
    }

    private static void invokePhotoSuccess(Object cb, Method m, String uri, int w, int h, long size) throws Exception {
        Class<?>[] p = m.getParameterTypes();
        Object[] args = new Object[p.length];
        int strIdx = 0;
        int numIdx = 0;
        for (int i = 0; i < p.length; i++) {
            Class<?> t = p[i];
            if (t == String.class) {
                args[i] = (strIdx++ == 0) ? uri : "image/jpeg";
            } else if (t == double.class || t == Double.class) {
                int idx = numIdx++;
                args[i] = (idx == 0 || idx == 2) ? (double) w : (idx == 1 || idx == 3) ? (double) h : (double) size;
            } else if (t == long.class || t == Long.class) {
                args[i] = size;
            } else if (t == int.class || t == Integer.class) {
                args[i] = (numIdx++ % 2 == 0) ? w : h;
            } else if (t == boolean.class || t == Boolean.class) {
                args[i] = Boolean.FALSE;
            } else {
                args[i] = null;
            }
        }
        m.invoke(cb, args);
    }

    // ── Original Video Passthrough & Anti-Drop HD Booster ───────────────────

    /**
     * Enhances {@code DefaultMediaTranscoder}'s video extras map before transcoding begins:
     * <ol>
     *   <li>Always forces {@code IS_HD = true} so even oversized videos (&gt;24.5 MB) that must
     *       be re-encoded to stay under Meta's upload limit use the highest HD profile instead of
     *       dropping to blurry 480p/720p SD.</li>
     *   <li>Clears {@code forceTranscode} when no {@code VideoEdits} (trim/overlay) are present
     *       and the source MP4 is safely within the 24.5 MB zero-reencode passthrough ceiling.</li>
     * </ol>
     */
    @SuppressWarnings("unchecked")
    public static void boostVideoTranscodeExtras(Map<?, ?> extras, Object videoEdits, String sourceUrl) {
        if (extras == null || !MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_VIDEO_PASSTHROUGH)) {
            return;
        }
        try {
            Map<Object, Object> m = (Map<Object, Object>) extras;
            m.put("IS_HD", Boolean.TRUE);
            if (videoEdits == null && sourceUrl != null) {
                File src = resolveLocalFile(sourceUrl);
                if (src != null && src.length() > 0L && src.length() <= VIDEO_MAX_BYTES) {
                    m.put("forceTranscode", Boolean.FALSE);
                }
            }
        } catch (Throwable t) {
            MessengerLogger.w("boostVideoTranscodeExtras skipped: " + t.getMessage());
        }
    }

    /**
     * Adjusts DefaultMediaTranscoder's video size vs bitrate-limit comparison.
     * Returning -1 tells Messenger to pass through the original video without re-encoding,
     * strictly honoring a 24.5 MB anti-drop ceiling (leaving headroom for E2EE framing).
     */
    // The compare result and the size sit in unrelated registers, so the host passes them one at a time.
    private static final ThreadLocal<Integer> STOCK_COMPARE = new ThreadLocal<>();

    public static void rememberCompare(int stockCompareResult) {
        STOCK_COMPARE.set(stockCompareResult);
    }

    public static int videoPassthrough(long videoBytes) {
        Integer stock = STOCK_COMPARE.get();
        return videoPassthrough(stock == null ? 0 : stock, videoBytes);
    }

    public static int videoPassthrough(int stockCompareResult, long videoBytes) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_VIDEO_PASSTHROUGH)) {
            return stockCompareResult;
        }
        if (videoBytes > 0L && videoBytes <= VIDEO_MAX_BYTES) {
            return -1;
        }
        return stockCompareResult;
    }

    // ── xHE-AAC & Samsung Screen Recording (sefd) Video Fix ─────────────────

    private static final int MP4_FTYP = 0x66747970; // 'ftyp'
    private static final int MP4_SEFD = 0x73656664; // 'sefd' (Samsung screen recorder tag)
    private static final int MP4_FREE = 0x66726565; // 'free'

    public static void fixSharedVideoFile(File file) {
        if (file == null || !file.isFile()) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.FIX_XHE_AUDIO_VIDEO)) return;
        try {
            if (hasXheAacAudio(file.getAbsolutePath())) {
                File fixed = remuxAudioToAacLc(file);
                if (fixed != null && fixed.isFile() && fixed.length() > 0) {
                    if (!fixed.renameTo(file)) {
                        copyBoundedFile(fixed, file, VIDEO_MAX_BYTES * 4L);
                        //noinspection ResultOfMethodCallIgnored
                        fixed.delete();
                    }
                    MessengerLogger.i("Fixed xHE-AAC audio in shared video: " + file.getName());
                    return;
                }
            }
            if (patchSamsungSefdInPlace(file)) {
                MessengerLogger.i("Neutralized Samsung sefd MP4 tag in shared video: " + file.getName());
            }
        } catch (Throwable t) {
            MessengerLogger.w("fixSharedVideoFile skipped: " + t.getMessage());
        }
    }

    public static String fixTranscodeSource(String sourcePath) {
        if (sourcePath == null || sourcePath.isEmpty()) return sourcePath;
        if (!MessengerSettings.isActive(MessengerPatchFeature.FIX_XHE_AUDIO_VIDEO)) return sourcePath;
        File src = null;
        boolean tempCopiedFromContent = false;
        boolean keepTemp = false;
        try {
            src = resolveLocalFile(sourcePath);
            if (src == null && sourcePath.startsWith("content://")) {
                src = copyContentUriToTemp(sourcePath);
                tempCopiedFromContent = (src != null);
            }
            if (src == null) return sourcePath;

            if (hasXheAacAudio(src.getAbsolutePath())) {
                File fixed = remuxAudioToAacLc(src);
                if (fixed != null && fixed.isFile() && fixed.length() > 0) {
                    MessengerLogger.i("Transcoded xHE-AAC audio to AAC-LC for video send: " + fixed.getName());
                    return sourcePath.startsWith("file://") ? Uri.fromFile(fixed).toString() : fixed.getAbsolutePath();
                }
            }

            if (hasSamsungSefdBox(src)) {
                File copy = tempCopiedFromContent ? src : copyFileToCache(src);
                if (copy != null && patchSamsungSefdInPlace(copy)) {
                    if (copy == src) keepTemp = true;
                    MessengerLogger.i("Neutralized Samsung sefd MP4 tag for video send: " + copy.getName());
                    return sourcePath.startsWith("file://") ? Uri.fromFile(copy).toString() : copy.getAbsolutePath();
                }
                if (copy != null && copy != src) {
                    //noinspection ResultOfMethodCallIgnored
                    copy.delete();
                }
            }
        } catch (Throwable t) {
            MessengerLogger.w("fixTranscodeSource fallback: " + t.getMessage());
        } finally {
            if (tempCopiedFromContent && !keepTemp && src != null) {
                //noinspection ResultOfMethodCallIgnored
                src.delete();
            }
        }
        return sourcePath;
    }

    static boolean hasSamsungSefdBox(File file) {
        if (file == null || !file.isFile() || file.length() < 16L) return false;
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            return walkTopLevelBoxes(raf, false);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean patchSamsungSefdInPlace(File file) {
        if (file == null || !file.isFile() || file.length() < 16L) return false;
        try (RandomAccessFile raf = new RandomAccessFile(file, "rw")) {
            return walkTopLevelBoxes(raf, true);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Walks top-level ISO-BMFF (MP4) boxes safely (32-bit and 64-bit extended sizes, bounded to 4,096 boxes).
     * When {@code patch} is true, renames any top-level {@code sefd} FourCC to {@code free} in-place (0 offset shift).
     */
    private static boolean walkTopLevelBoxes(RandomAccessFile raf, boolean patch) throws IOException {
        long fileLen = raf.length();
        long pos = 0L;
        boolean found = false;
        for (int count = 0; count < 4096 && pos >= 0L && fileLen >= 8L && pos <= fileLen - 8L; count++) {
            raf.seek(pos);
            long size = raf.readInt() & 0xFFFFFFFFL;
            int type = raf.readInt();
            if (count == 0 && type != MP4_FTYP) return false;
            long headerLen = 8L;
            if (size == 1L) {
                if (fileLen - pos < 16L) break;
                size = raf.readLong();
                headerLen = 16L;
            } else if (size == 0L) {
                size = fileLen - pos;
            }
            if (size < headerLen || size > fileLen - pos) break;
            if (type == MP4_SEFD) {
                found = true;
                if (patch) {
                    raf.seek(pos + 4L);
                    raf.writeInt(MP4_FREE);
                } else {
                    return true;
                }
            }
            pos += size;
        }
        return found;
    }

    private static File copyFileToCache(File src) {
        Context ctx = MessengerSettings.getAppContext();
        File dir = ctx != null ? ctx.getCacheDir() : src.getParentFile();
        if (dir == null) return null;
        File dst = null;
        try {
            dst = File.createTempFile("zaxor_sefd_", ".mp4", dir);
            copyBoundedFile(src, dst, VIDEO_MAX_BYTES * 8L);
            return dst;
        } catch (Throwable t) {
            if (dst != null) {
                //noinspection ResultOfMethodCallIgnored
                dst.delete();
            }
            return null;
        }
    }

    private static File copyContentUriToTemp(String uriStr) {
        Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) return null;
        File dst = null;
        try (InputStream is = ctx.getContentResolver().openInputStream(Uri.parse(uriStr))) {
            if (is == null) return null;
            dst = File.createTempFile("zaxor_vid_", ".mp4", ctx.getCacheDir());
            try (FileOutputStream fos = new FileOutputStream(dst)) {
                byte[] buf = new byte[16384];
                long total = 0L;
                long cap = VIDEO_MAX_BYTES * 8L;
                int n;
                while ((n = is.read(buf)) != -1) {
                    total += n;
                    if (total > cap) throw new IOException("Video exceeds cap");
                    fos.write(buf, 0, n);
                }
            }
            return dst;
        } catch (Throwable t) {
            if (dst != null) {
                //noinspection ResultOfMethodCallIgnored
                dst.delete();
            }
            return null;
        }
    }

    static boolean hasXheAacAudio(String path) {
        MediaExtractor ex = new MediaExtractor();
        try {
            ex.setDataSource(path);
            for (int i = 0; i < ex.getTrackCount(); i++) {
                MediaFormat fmt = ex.getTrackFormat(i);
                String mime = fmt.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/mp4a")) {
                    int profile = fmt.containsKey(MediaFormat.KEY_AAC_PROFILE)
                            ? fmt.getInteger(MediaFormat.KEY_AAC_PROFILE)
                            : -1;
                    // AACObjectXHE = 42
                    if (profile == 42) return true;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            try { ex.release(); } catch (Throwable ignored) {}
        }
        return false;
    }

    private static File remuxAudioToAacLc(File src) {
        Context ctx = MessengerSettings.getAppContext();
        File dir = ctx != null ? ctx.getCacheDir() : src.getParentFile();
        if (dir == null) return null;
        File outFile;
        try {
            outFile = File.createTempFile("zaxor_aaclc_", ".mp4", dir);
        } catch (IOException e) {
            return null;
        }
        MediaExtractor videoEx = new MediaExtractor();
        MediaExtractor audioEx = new MediaExtractor();
        MediaCodec decoder = null;
        MediaCodec encoder = null;
        MediaMuxer muxer = null;
        try {
            videoEx.setDataSource(src.getAbsolutePath());
            audioEx.setDataSource(src.getAbsolutePath());
            int vTrack = -1;
            int aTrack = -1;
            MediaFormat vFmt = null;
            MediaFormat aFmt = null;
            for (int i = 0; i < videoEx.getTrackCount(); i++) {
                MediaFormat f = videoEx.getTrackFormat(i);
                String mime = f.getString(MediaFormat.KEY_MIME);
                if (mime == null) continue;
                if (vTrack < 0 && mime.startsWith("video/")) { vTrack = i; vFmt = f; }
                if (aTrack < 0 && mime.startsWith("audio/")) { aTrack = i; aFmt = f; }
            }
            if (vTrack < 0 || aTrack < 0 || aFmt == null) {
                //noinspection ResultOfMethodCallIgnored
                outFile.delete();
                return null;
            }
            int containerSampleRate = aFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE) ? aFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) : 44100;
            int containerChannels = aFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT) ? aFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : 2;

            decoder = MediaCodec.createDecoderByType(aFmt.getString(MediaFormat.KEY_MIME));
            decoder.configure(aFmt, null, null, 0);
            decoder.start();

            muxer = new MediaMuxer(outFile.getAbsolutePath(), MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            if (vFmt != null && vFmt.containsKey(MediaFormat.KEY_ROTATION)) {
                muxer.setOrientationHint(vFmt.getInteger(MediaFormat.KEY_ROTATION));
            }
            int muxVideoTrack = muxer.addTrack(vFmt);
            int[] muxAudioTrack = new int[]{-1};
            boolean[] muxerStarted = new boolean[]{false};

            audioEx.selectTrack(aTrack);
            MediaCodec.BufferInfo decInfo = new MediaCodec.BufferInfo();
            MediaCodec.BufferInfo encInfo = new MediaCodec.BufferInfo();
            boolean inDone = false;
            boolean decDone = false;
            boolean eosSentToEncoder = false;
            boolean encDone = false;
            int guard = 0;

            while (!encDone && guard++ < 80_000) {
                if (!inDone) {
                    int idx = decoder.dequeueInputBuffer(5000);
                    if (idx >= 0) {
                        ByteBuffer buf = decoder.getInputBuffer(idx);
                        int size = buf != null ? audioEx.readSampleData(buf, 0) : -1;
                        if (size < 0) {
                            decoder.queueInputBuffer(idx, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inDone = true;
                        } else {
                            decoder.queueInputBuffer(idx, 0, size, audioEx.getSampleTime(), 0);
                            audioEx.advance();
                        }
                    }
                }
                if (!decDone) {
                    int outIdx = decoder.dequeueOutputBuffer(decInfo, 5000);
                    if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        if (encoder == null) {
                            MediaFormat decOutFmt = decoder.getOutputFormat();
                            int sr = decOutFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)
                                    ? decOutFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE) : containerSampleRate;
                            int ch = decOutFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)
                                    ? decOutFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT) : containerChannels;
                            encoder = createAacLcEncoder(sr, ch);
                        }
                    } else if (outIdx >= 0) {
                        if (encoder == null) {
                            encoder = createAacLcEncoder(containerSampleRate, containerChannels);
                        }
                        ByteBuffer pcm = decoder.getOutputBuffer(outIdx);
                        boolean isEos = (decInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0;
                        if (pcm != null && decInfo.size > 0) {
                            pcm.position(decInfo.offset);
                            pcm.limit(decInfo.offset + decInfo.size);
                            int chunkSpin = 0;
                            while (pcm.hasRemaining() && chunkSpin++ < 400) {
                                int encInIdx = encoder.dequeueInputBuffer(5000);
                                if (encInIdx >= 0) {
                                    ByteBuffer encIn = encoder.getInputBuffer(encInIdx);
                                    if (encIn != null) {
                                        encIn.clear();
                                        int toCopy = Math.min(encIn.remaining(), pcm.remaining());
                                        int savedLimit = pcm.limit();
                                        pcm.limit(pcm.position() + toCopy);
                                        encIn.put(pcm);
                                        pcm.limit(savedLimit);
                                        int flags = (isEos && !pcm.hasRemaining())
                                                ? MediaCodec.BUFFER_FLAG_END_OF_STREAM : 0;
                                        encoder.queueInputBuffer(encInIdx, 0, toCopy, decInfo.presentationTimeUs, flags);
                                        if (flags != 0) eosSentToEncoder = true;
                                    }
                                }
                                if (drainEncoder(encoder, encInfo, muxer, muxAudioTrack, muxerStarted)) {
                                    encDone = true;
                                    break;
                                }
                            }
                        }
                        if (isEos && !eosSentToEncoder && !encDone) {
                            int eosSpin = 0;
                            while (!eosSentToEncoder && !encDone && eosSpin++ < 400) {
                                int encInIdx = encoder.dequeueInputBuffer(5000);
                                if (encInIdx >= 0) {
                                    encoder.queueInputBuffer(encInIdx, 0, 0, decInfo.presentationTimeUs, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                                    eosSentToEncoder = true;
                                }
                                if (drainEncoder(encoder, encInfo, muxer, muxAudioTrack, muxerStarted)) {
                                    encDone = true;
                                }
                            }
                        }
                        decoder.releaseOutputBuffer(outIdx, false);
                        if (isEos) decDone = true;
                    }
                }
                if (encoder != null && !encDone) {
                    if (drainEncoder(encoder, encInfo, muxer, muxAudioTrack, muxerStarted)) {
                        encDone = true;
                    }
                }
            }

            if (muxerStarted[0]) {
                videoEx.selectTrack(vTrack);
                ByteBuffer vBuf = ByteBuffer.allocate(512 * 1024);
                MediaCodec.BufferInfo vInfo = new MediaCodec.BufferInfo();
                while (true) {
                    int n = videoEx.readSampleData(vBuf, 0);
                    if (n < 0) break;
                    vInfo.offset = 0;
                    vInfo.size = n;
                    vInfo.presentationTimeUs = videoEx.getSampleTime();
                    vInfo.flags = (videoEx.getSampleFlags() & MediaExtractor.SAMPLE_FLAG_SYNC) != 0
                            ? MediaCodec.BUFFER_FLAG_KEY_FRAME : 0;
                    muxer.writeSampleData(muxVideoTrack, vBuf, vInfo);
                    videoEx.advance();
                }
                muxer.stop();
                return outFile;
            }
        } catch (Throwable ignored) {
        } finally {
            try { videoEx.release(); } catch (Throwable ignored) {}
            try { audioEx.release(); } catch (Throwable ignored) {}
            if (decoder != null) try { decoder.stop(); decoder.release(); } catch (Throwable ignored) {}
            if (encoder != null) try { encoder.stop(); encoder.release(); } catch (Throwable ignored) {}
            if (muxer != null) try { muxer.release(); } catch (Throwable ignored) {}
        }
        //noinspection ResultOfMethodCallIgnored
        outFile.delete();
        return null;
    }

    private static MediaCodec createAacLcEncoder(int sampleRate, int channels) throws IOException {
        MediaFormat encFmt = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, channels);
        encFmt.setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC);
        encFmt.setInteger(MediaFormat.KEY_BIT_RATE, 128_000);
        MediaCodec enc = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC);
        enc.configure(encFmt, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);
        enc.start();
        return enc;
    }

    private static boolean drainEncoder(
            MediaCodec encoder,
            MediaCodec.BufferInfo encInfo,
            MediaMuxer muxer,
            int[] muxAudioTrack,
            boolean[] muxerStarted
    ) {
        while (true) {
            int encOut = encoder.dequeueOutputBuffer(encInfo, 0);
            if (encOut == MediaCodec.INFO_TRY_AGAIN_LATER) {
                return false;
            } else if (encOut == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                if (!muxerStarted[0]) {
                    muxAudioTrack[0] = muxer.addTrack(encoder.getOutputFormat());
                    muxer.start();
                    muxerStarted[0] = true;
                }
            } else if (encOut >= 0) {
                ByteBuffer aac = encoder.getOutputBuffer(encOut);
                if (muxerStarted[0] && aac != null && encInfo.size > 0
                        && (encInfo.flags & MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                    aac.position(encInfo.offset);
                    aac.limit(encInfo.offset + encInfo.size);
                    muxer.writeSampleData(muxAudioTrack[0], aac, encInfo);
                }
                encoder.releaseOutputBuffer(encOut, false);
                if ((encInfo.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                    return true;
                }
            }
        }
    }

    // ── Chat Head Video TextureView Fix ─────────────────────────────────────

    public static boolean useTextureView(Context ctx, boolean stockValue) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.FIX_CHAT_HEAD_VIDEO)) {
            return stockValue;
        }
        return true;
    }

    public static boolean useGrootTextureView() {
        return MessengerSettings.isActive(MessengerPatchFeature.FIX_CHAT_HEAD_VIDEO);
    }

    // ── Longer Notes Character Limit (Public-API Dynamic InputFilter, Issue #59) ─

    /**
     * Wraps Messenger's stock 60-character {@link InputFilter} with a public-API dynamic length
     * filter (zero hidden-API reflection on {@code LengthFilter.mMax}) so raising the Notes limit
     * up to 500 characters works reliably across Android 8–18 / ColorOS / HyperOS and responds live.
     */
    public static InputFilter wrapNoteInputFilter(final InputFilter stockFilter, final int stockLimit) {
        return new InputFilter() {
            @Override
            public CharSequence filter(
                    CharSequence source,
                    int start,
                    int end,
                    android.text.Spanned dest,
                    int dstart,
                    int dend
            ) {
                if (!MessengerSettings.isActive(MessengerPatchFeature.WRITE_LONGER_NOTES)) {
                    return stockFilter != null
                            ? stockFilter.filter(source, start, end, dest, dstart, dend)
                            : null;
                }
                int target = MessengerSettings.getNoteCharLimit();
                if (target <= stockLimit) {
                    return stockFilter != null
                            ? stockFilter.filter(source, start, end, dest, dstart, dend)
                            : null;
                }
                int destLen = dest != null ? dest.length() : 0;
                int keep = target - (destLen - (dend - dstart));
                if (keep <= 0) {
                    return "";
                } else if (keep >= end - start) {
                    return null; // keep original
                } else {
                    keep += start;
                    if (Character.isHighSurrogate(source.charAt(keep - 1))) {
                        --keep;
                        if (keep == start) {
                            return "";
                        }
                    }
                    return source.subSequence(start, keep);
                }
            }
        };
    }

    public static int raiseNoteLimit(InputFilter filter, int stockLimit) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.WRITE_LONGER_NOTES)) {
            return stockLimit;
        }
        int target = MessengerSettings.getNoteCharLimit();
        return Math.max(stockLimit, target);
    }
}
