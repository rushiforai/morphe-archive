/*
 * Original photo/video passthrough and xHE-AAC remux concepts adapted from HushMessenger (GPL-3.0).
 * See NOTICE and docs/messenger/THIRD_PARTY_NOTICES.md.
 */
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
    private static final long PHOTO_MAX_BYTES = 20_000_000L;
    private static final long VIDEO_MAX_BYTES = 25_000_000L;
    private static final double MIN_PHOTO_TARGET = 1024.0;
    private static final String NATIVE_UIT_TRANSCODER = "ENABLE_UIT_TRANSCODING";

    private static final ExecutorService PHOTO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorMessenger-Media");
        t.setDaemon(true);
        return t;
    });

    private MessengerMediaHelpers() {}

    // ── Original Photo Quality ──────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    public static void transcodeConfig(Map<?, ?> config) {
        if (config == null) return;
        try {
            if (!MessengerSettings.isActive(MessengerPatchFeature.ORIGINAL_PHOTO_QUALITY)) return;
            ((Map<Object, Object>) config).put(NATIVE_UIT_TRANSCODER, Boolean.FALSE);
        } catch (Throwable t) {
            MessengerLogger.w("transcodeConfig override skipped: " + t.getMessage());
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
        if (maxW < MIN_PHOTO_TARGET && maxH < MIN_PHOTO_TARGET) return null;
        try {
            File src = resolveLocalFile(url);
            if (src == null || !isPassableJpeg(src)) return null;
            return MessengerWaveVHelpers.scrubJpegBytesIfEnabled(readBoundedBytes(src, PHOTO_MAX_BYTES));
        } catch (Throwable t) {
            MessengerLogger.w("Original photo sync fallback: " + t.getMessage());
            return null;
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
        if (maxW < MIN_PHOTO_TARGET && maxH < MIN_PHOTO_TARGET) return false;
        try {
            File src = resolveLocalFile(url);
            if (src == null || !isPassableJpeg(src)) return false;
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
                copyBoundedFile(src, copy, PHOTO_MAX_BYTES);
                MessengerWaveVHelpers.scrubJpegFileIfEnabled(copy);
            } catch (Throwable copyErr) {
                //noinspection ResultOfMethodCallIgnored
                copy.delete();
                throw copyErr;
            }

            final int w = dims[0];
            final int h = dims[1];
            final long len = copy.length();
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

    // ── Original Video Passthrough ──────────────────────────────────────────

    /**
     * Adjusts DefaultMediaTranscoder's video size vs bitrate-limit comparison.
     * Returning -1 tells Messenger to pass through the original video without re-encoding,
     * strictly honoring Messenger's 25 MB upload limit.
     */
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

    // ── Longer Notes Character Limit ────────────────────────────────────────

    public static int raiseNoteLimit(InputFilter filter, int stockLimit) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.WRITE_LONGER_NOTES)) {
            return stockLimit;
        }
        int target = MessengerSettings.getNoteCharLimit();
        if (target <= stockLimit) return stockLimit;
        if (filter instanceof InputFilter.LengthFilter) {
            try {
                Field maxField = InputFilter.LengthFilter.class.getDeclaredField("mMax");
                maxField.setAccessible(true);
                maxField.setInt(filter, target);
            } catch (Throwable t) {
                MessengerLogger.w("LengthFilter.mMax update skipped: " + t.getMessage());
            }
        }
        return target;
    }
}
