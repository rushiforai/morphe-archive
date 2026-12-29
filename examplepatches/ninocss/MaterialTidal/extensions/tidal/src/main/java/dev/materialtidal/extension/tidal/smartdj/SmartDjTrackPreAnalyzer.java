package dev.materialtidal.extension.tidal.smartdj;

import android.content.Context;
import android.media.MediaCodec;
import android.media.MediaDataSource;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.os.SystemClock;
import android.util.Base64;
import android.util.Log;
import android.util.LruCache;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Background windowed pre-analyzer for Smart DJ AutoMix.
 *
 * <p>Fetches a lightweight LOW (96 kbps AAC MP4) stream using TIDAL's OAuth credentials
 * (completely independent of {@code WaveformSeekbarPatch}), decodes ONLY the intro (~22 s)
 * and outro (~22 s) windows into float stereo arrays, runs {@link SmartDjAudioAnalyzer},
 * and caches compact binary profiles in RAM + disk ({@code mt_smartdj_profiles_v1}).
 *
 * <p>When Stage 3 Mode 2 ({@code STEM_MODE_LOCAL_AI}) is configured with a reachable local
 * HTTP stem-separation server, optionally enriches vocal-presence metadata for the transition
 * window and gracefully falls back to real-time DSP vocal isolation on any error/timeout.
 */
final class SmartDjTrackPreAnalyzer {

    private static final String TAG = "MaterialTidalSmartDJ";
    private static final String CACHE_DIR_NAME = "mt_smartdj_profiles_v1";
    private static final int MAX_DISK_CACHE_FILES = 500;
    private static final int MAX_DOWNLOAD_BYTES = 16 * 1024 * 1024;
    private static final long MAX_DECODE_WALL_MS = 10_000L;
    private static final long WINDOW_DURATION_US = 22_000_000L; // 22 s intro & outro windows
    private static final int TARGET_ANALYSIS_MAX_SAMPLES = 22050 * 24; // cap @ ~24s

    private static final LruCache<String, SmartDjTrackProfile> MEMORY_CACHE = new LruCache<>(128);
    private static final Set<String> IN_FLIGHT = new HashSet<>();
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MaterialTidal-SmartDJ");
        t.setPriority(Thread.MIN_PRIORITY + 1);
        t.setDaemon(true);
        return t;
    });

    private SmartDjTrackPreAnalyzer() {
    }

    static SmartDjTrackProfile getCachedProfile(Context context, String trackId) {
        if (trackId == null || trackId.trim().isEmpty()) {
            return null;
        }
        String cleanId = trackId.trim();
        synchronized (MEMORY_CACHE) {
            SmartDjTrackProfile hit = MEMORY_CACHE.get(cleanId);
            if (hit != null) {
                return hit;
            }
        }
        if (context != null) {
            SmartDjTrackProfile disk = readDiskCache(context, cleanId);
            if (disk != null) {
                synchronized (MEMORY_CACHE) {
                    MEMORY_CACHE.put(cleanId, disk);
                }
                return disk;
            }
        }
        return null;
    }

    static void requestPreAnalysis(Context context, String trackId) {
        if (context == null || trackId == null || trackId.trim().isEmpty()) {
            return;
        }
        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        final String cleanId = trackId.trim();

        final boolean needBeatKey = SmartDjConfig.isBeatKeyEngineEnabled();
        final boolean needSilence = SmartDjConfig.isSilenceTrimEnabled();
        final int stemMode = SmartDjConfig.getStemIsolationMode();
        if (!needBeatKey && !needSilence && stemMode != SmartDjConfig.STEM_MODE_LOCAL_AI) {
            return;
        }

        SmartDjTrackProfile memHit;
        synchronized (MEMORY_CACHE) {
            memHit = MEMORY_CACHE.get(cleanId);
        }
        if (memHit != null && (!needBeatKey || memHit.bpmConfidence > 0f || memHit.keyConfidence > 0f)) {
            return;
        }

        synchronized (IN_FLIGHT) {
            if (IN_FLIGHT.contains(cleanId)) {
                return;
            }
            IN_FLIGHT.add(cleanId);
        }

        EXECUTOR.execute(() -> {
            try {
                SmartDjTrackProfile diskHit = readDiskCache(appCtx, cleanId);
                if (diskHit != null && (!needBeatKey || diskHit.bpmConfidence > 0f || diskHit.keyConfidence > 0f)) {
                    synchronized (MEMORY_CACHE) {
                        MEMORY_CACHE.put(cleanId, diskHit);
                    }
                    return;
                }

                String[] auth = SmartDjTidalBridge.fetchAuthSnapshot();
                if (auth == null || auth.length < 1 || auth[0] == null || auth[0].isEmpty()) {
                    return;
                }
                String streamUrl = resolveStreamUrl(cleanId, auth);
                if (streamUrl == null || streamUrl.isEmpty()) {
                    return;
                }

                byte[] audioBytes = downloadBounded(streamUrl);
                if (audioBytes == null || audioBytes.length < 4096) {
                    return;
                }

                SmartDjTrackProfile profile = analyzeAudioBytes(cleanId, audioBytes, needBeatKey);
                if (profile == null) {
                    return;
                }

                if (stemMode == SmartDjConfig.STEM_MODE_LOCAL_AI) {
                    String serverUrl = SmartDjConfig.getLocalStemServerUrl();
                    if (!serverUrl.isEmpty()) {
                        profile = tryEnrichWithLocalAiStems(serverUrl, profile);
                    }
                }

                synchronized (MEMORY_CACHE) {
                    MEMORY_CACHE.put(cleanId, profile);
                }
                writeDiskCache(appCtx, cleanId, profile);
            } catch (Throwable t) {
                Log.d(TAG, "SmartDJ pre-analysis skipped: " + t.getMessage());
            } finally {
                synchronized (IN_FLIGHT) {
                    IN_FLIGHT.remove(cleanId);
                }
            }
        });
    }

    private static SmartDjTrackProfile analyzeAudioBytes(String trackId, byte[] audioBytes, boolean enableBeatKey) {
        long startWall = SystemClock.uptimeMillis();
        long durationUs = queryDurationUs(audioBytes);
        long totalDurationMs = durationUs > 0L ? (durationUs / 1000L) : 0L;

        DecodedWindow introPcm = decodeWindow(audioBytes, 0L, WINDOW_DURATION_US, startWall);
        if (introPcm == null || introPcm.length == 0) {
            return null;
        }
        SmartDjAudioAnalyzer.WindowResult introRes = SmartDjAudioAnalyzer.analyzeIntroWindow(
                introPcm.left, introPcm.right, introPcm.sampleRate, enableBeatKey
        );

        long outroStartUs = 0L;
        if (durationUs > WINDOW_DURATION_US + 2_000_000L) {
            outroStartUs = durationUs - WINDOW_DURATION_US;
        }
        DecodedWindow outroPcm = outroStartUs > 0L
                ? decodeWindow(audioBytes, outroStartUs, durationUs, startWall)
                : introPcm;
        if (outroPcm == null || outroPcm.length == 0) {
            outroPcm = introPcm;
        }
        SmartDjAudioAnalyzer.WindowResult outroRes = SmartDjAudioAnalyzer.analyzeOutroWindow(
                outroPcm.left, outroPcm.right, outroPcm.sampleRate, outroStartUs / 1000L, enableBeatKey
        );

        return SmartDjAudioAnalyzer.combineTrackProfile(trackId, totalDurationMs, introRes, outroRes);
    }

    private static long queryDurationUs(byte[] audioBytes) {
        MediaExtractor extractor = null;
        try {
            extractor = new MediaExtractor();
            extractor.setDataSource(new ByteArrayMediaDataSource(audioBytes));
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat fmt = extractor.getTrackFormat(i);
                String mime = fmt.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/")) {
                    return fmt.containsKey(MediaFormat.KEY_DURATION) ? fmt.getLong(MediaFormat.KEY_DURATION) : 0L;
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (extractor != null) {
                try {
                    extractor.release();
                } catch (Throwable ignored) {
                }
            }
        }
        return 0L;
    }

    private static final class DecodedWindow {
        final float[] left;
        final float[] right;
        final int length;
        final int sampleRate;

        DecodedWindow(float[] left, float[] right, int length, int sampleRate) {
            this.left = left;
            this.right = right;
            this.length = length;
            this.sampleRate = sampleRate;
        }
    }

    private static DecodedWindow decodeWindow(byte[] audioBytes, long startUs, long endUs, long startWallMs) {
        MediaExtractor extractor = null;
        MediaCodec codec = null;
        try {
            extractor = new MediaExtractor();
            extractor.setDataSource(new ByteArrayMediaDataSource(audioBytes));
            int trackIndex = -1;
            MediaFormat format = null;
            for (int i = 0; i < extractor.getTrackCount(); i++) {
                MediaFormat fmt = extractor.getTrackFormat(i);
                String mime = fmt.getString(MediaFormat.KEY_MIME);
                if (mime != null && mime.startsWith("audio/")) {
                    trackIndex = i;
                    format = fmt;
                    break;
                }
            }
            if (trackIndex < 0 || format == null) {
                return null;
            }
            extractor.selectTrack(trackIndex);
            if (startUs > 0L) {
                extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC);
            }

            String mime = format.getString(MediaFormat.KEY_MIME);
            if (mime == null) {
                return null;
            }
            int sampleRate = format.containsKey(MediaFormat.KEY_SAMPLE_RATE)
                    ? format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    : 44100;
            int channels = format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)
                    ? format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    : 2;

            // Downsample by 2 for 44.1/48 kHz to halve RAM & double analysis speed (Nyquist >= 11 kHz!)
            int decim = sampleRate >= 40000 ? 2 : 1;
            int outRate = sampleRate / decim;

            float[] outL = new float[Math.min(TARGET_ANALYSIS_MAX_SAMPLES, outRate * 24)];
            float[] outR = new float[outL.length];
            int outPos = 0;
            int decimCounter = 0;

            codec = MediaCodec.createDecoderByType(mime);
            codec.configure(format, null, null, 0);
            codec.start();

            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean sawInputEos = false;
            boolean sawOutputEos = false;

            while (!sawOutputEos && outPos < outL.length) {
                if (SystemClock.uptimeMillis() - startWallMs > MAX_DECODE_WALL_MS) {
                    break;
                }
                if (!sawInputEos) {
                    int inIdx = codec.dequeueInputBuffer(8000L);
                    if (inIdx >= 0) {
                        ByteBuffer inBuf = codec.getInputBuffer(inIdx);
                        if (inBuf != null) {
                            int sampleSize = extractor.readSampleData(inBuf, 0);
                            long sampleTime = extractor.getSampleTime();
                            if (sampleSize < 0 || (endUs > 0L && sampleTime > endUs + 500_000L)) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                                sawInputEos = true;
                            } else {
                                codec.queueInputBuffer(inIdx, 0, sampleSize, Math.max(0L, sampleTime), 0);
                                extractor.advance();
                            }
                        }
                    }
                }

                int outIdx = codec.dequeueOutputBuffer(info, 8000L);
                if (outIdx >= 0) {
                    ByteBuffer outBuf = codec.getOutputBuffer(outIdx);
                    if (outBuf != null && info.size > 0 && info.presentationTimeUs >= startUs) {
                        outBuf.position(info.offset);
                        outBuf.limit(info.offset + info.size);
                        outBuf.order(ByteOrder.LITTLE_ENDIAN);
                        int frameBytes = channels * 2;
                        int frames = info.size / Math.max(2, frameBytes);
                        for (int f = 0; f < frames && outPos < outL.length; f++) {
                            int off = info.offset + f * frameBytes;
                            short sL = outBuf.getShort(off);
                            short sR = channels >= 2 ? outBuf.getShort(off + 2) : sL;
                            decimCounter++;
                            if (decimCounter >= decim) {
                                decimCounter = 0;
                                outL[outPos] = sL / 32768.0f;
                                outR[outPos] = sR / 32768.0f;
                                outPos++;
                            }
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false);
                    if ((info.flags & MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        sawOutputEos = true;
                    }
                } else if (outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    MediaFormat outFmt = codec.getOutputFormat();
                    if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                        channels = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
                    }
                }
            }

            if (outPos < outRate / 2) {
                return null;
            }
            return new DecodedWindow(
                    Arrays.copyOf(outL, outPos),
                    Arrays.copyOf(outR, outPos),
                    outPos,
                    outRate
            );
        } catch (Throwable t) {
            return null;
        } finally {
            if (codec != null) {
                try {
                    codec.stop();
                } catch (Throwable ignored) {
                }
                try {
                    codec.release();
                } catch (Throwable ignored) {
                }
            }
            if (extractor != null) {
                try {
                    extractor.release();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /**
     * Optional Stage 3 Mode 2 hook: queries a user-configured local HTDemucs/stem HTTP endpoint
     * with a short timeout. Silently returns {@code base} on any failure so playback falls back
     * seamlessly to Mode 1 DSP vocal isolation.
     */
    private static SmartDjTrackProfile tryEnrichWithLocalAiStems(String serverUrl, SmartDjTrackProfile base) {
        if (serverUrl == null || (!serverUrl.startsWith("http://") && !serverUrl.startsWith("https://"))) {
            return base;
        }
        HttpURLConnection conn = null;
        try {
            String endpoint = serverUrl.endsWith("/") ? serverUrl + "analyze" : serverUrl + "/analyze";
            conn = (HttpURLConnection) new URL(endpoint).openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(1800);
            conn.setReadTimeout(4000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            JSONObject req = new JSONObject();
            req.put("trackId", base.trackId);
            req.put("windowSeconds", 18);
            byte[] payload = req.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload);
            }
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return base;
            }
            String body = readUtf8(conn.getInputStream(), 64 * 1024);
            JSONObject resp = new JSONObject(body);
            float outVocal = (float) resp.optDouble("outroVocalPresence", base.outroVocalPresence);
            float inVocal = (float) resp.optDouble("introVocalPresence", base.introVocalPresence);
            return base.withAiStems(outVocal, inVocal);
        } catch (Throwable ignored) {
            return base;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static String resolveStreamUrl(String trackId, String[] auth) {
        String[] qualities = new String[]{"LOW", "HIGH"};
        String accessToken = auth[0];
        String clientToken = auth.length > 1 ? auth[1] : null;
        String countryCode = (auth.length > 2 && auth[2] != null && !auth[2].isEmpty()) ? auth[2] : "US";

        for (String quality : qualities) {
            HttpURLConnection conn = null;
            try {
                String urlStr = "https://api.tidal.com/v1/tracks/"
                        + URLEncoder.encode(trackId, "UTF-8")
                        + "/playbackinfopostpaywall?audioquality=" + quality
                        + "&playbackmode=STREAM&assetpresentation=FULL&countryCode="
                        + URLEncoder.encode(countryCode, "UTF-8");
                conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setRequestProperty("Authorization", "Bearer " + accessToken);
                if (clientToken != null && !clientToken.isEmpty()) {
                    conn.setRequestProperty("X-Tidal-Token", clientToken);
                }
                conn.setRequestProperty("Accept", "application/json");
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    continue;
                }
                String body = readUtf8(conn.getInputStream(), 256 * 1024);
                JSONObject json = new JSONObject(body);
                String mime = json.optString("manifestMimeType", "");
                String b64 = json.optString("manifest", "");
                if (!mime.contains("bts") || b64.isEmpty()) {
                    continue;
                }
                String decodedManifest = new String(Base64.decode(b64, Base64.DEFAULT), StandardCharsets.UTF_8);
                JSONObject manifestJson = new JSONObject(decodedManifest);
                JSONArray urls = manifestJson.optJSONArray("urls");
                if (urls != null && urls.length() > 0) {
                    String candidate = urls.optString(0, "");
                    if (candidate.startsWith("http")) {
                        return candidate;
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                if (conn != null) {
                    conn.disconnect();
                }
            }
        }
        return null;
    }

    private static byte[] downloadBounded(String streamUrl) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(streamUrl).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(6000);
            conn.setReadTimeout(8000);
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                return null;
            }
            int contentLen = conn.getContentLength();
            if (contentLen > MAX_DOWNLOAD_BYTES) {
                return null;
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream(
                    contentLen > 0 ? Math.min(contentLen, MAX_DOWNLOAD_BYTES) : 512 * 1024
            );
            byte[] buf = new byte[16384];
            try (InputStream is = conn.getInputStream()) {
                int read;
                int total = 0;
                while ((read = is.read(buf)) != -1) {
                    total += read;
                    if (total > MAX_DOWNLOAD_BYTES) {
                        return null;
                    }
                    baos.write(buf, 0, read);
                }
            }
            return baos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static String readUtf8(InputStream is, int maxBytes) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int read;
        int total = 0;
        try (InputStream in = is) {
            while ((read = in.read(buf)) != -1) {
                total += read;
                if (total > maxBytes) {
                    break;
                }
                baos.write(buf, 0, read);
            }
        }
        return new String(baos.toByteArray(), StandardCharsets.UTF_8);
    }

    private static File getCacheFile(Context ctx, String trackId) {
        File dir = new File(ctx.getCacheDir(), CACHE_DIR_NAME);
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        String safeName = trackId.replaceAll("[^a-zA-Z0-9_-]", "_");
        return new File(dir, safeName + ".mtdj");
    }

    private static SmartDjTrackProfile readDiskCache(Context ctx, String trackId) {
        try {
            File file = getCacheFile(ctx, trackId);
            if (!file.isFile() || file.length() > 8192) {
                return null;
            }
            byte[] data = new byte[(int) file.length()];
            try (FileInputStream fis = new FileInputStream(file)) {
                int off = 0;
                while (off < data.length) {
                    int n = fis.read(data, off, data.length - off);
                    if (n < 0) break;
                    off += n;
                }
            }
            return SmartDjTrackProfile.fromBytes(data);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void writeDiskCache(Context ctx, String trackId, SmartDjTrackProfile profile) {
        try {
            byte[] bytes = profile.toBytes();
            if (bytes.length == 0) {
                return;
            }
            File file = getCacheFile(ctx, trackId);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(bytes);
            }
            pruneDiskCache(file.getParentFile());
        } catch (Throwable ignored) {
        }
    }

    private static void pruneDiskCache(File dir) {
        if (dir == null) return;
        File[] files = dir.listFiles();
        if (files == null || files.length <= MAX_DISK_CACHE_FILES) {
            return;
        }
        Arrays.sort(files, (a, b) -> Long.compare(a.lastModified(), b.lastModified()));
        int toDelete = files.length - MAX_DISK_CACHE_FILES;
        for (int i = 0; i < toDelete; i++) {
            //noinspection ResultOfMethodCallIgnored
            files[i].delete();
        }
    }

    private static final class ByteArrayMediaDataSource extends MediaDataSource {
        private final byte[] data;

        ByteArrayMediaDataSource(byte[] data) {
            this.data = data;
        }

        @Override
        public int readAt(long position, byte[] buffer, int offset, int size) {
            if (position >= data.length) {
                return -1;
            }
            int avail = (int) Math.min(size, data.length - position);
            System.arraycopy(data, (int) position, buffer, offset, avail);
            return avail;
        }

        @Override
        public long getSize() {
            return data.length;
        }

        @Override
        public void close() {
        }
    }
}
