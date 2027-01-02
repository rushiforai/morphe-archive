package dev.electroundead.gboardvoice.tts;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.morphe.extension.swiftkey.mods.tts.SileroNative;
import dev.electroundead.gboardvoice.VoiceModelManager;
import dev.electroundead.gboardvoice.VoiceSettings;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Built-in offline Silero TTS v5 Russian engine (RuVoice-equivalent voices: Xenia, Baya, Kseniya,
 * Aidar, Eugene at 48 kHz) running natively on the already-bundled {@code libonnxruntime.so}
 * via {@code libsilero_ort_jni.so} (~110 KB compressed). Replaces the 87.9 MB {@code istft_48k.onnx}
 * with a native mixed-radix RealISTFT, cutting the shared 5-voice model pack download to ~96 MB.
 */
public final class SileroTtsEngine {
    private static final String TAG = "GboardSileroTts";
    public static final int SAMPLE_RATE = 48000;
    public static final int PACK_APPROX_MB = 96;
    private static final String SUBDIR_NAME = "tts";
    private static final String PACK_DIR_NAME = "silero_v5_ru";
    private static final int MAX_CHUNK_CHARS = 180;
    private static final int FADE_SAMPLES = 240; // 5 ms at 48 kHz
    private static final int SENTENCE_GAP_SAMPLES = 5760; // 120 ms at 48 kHz
    private static final int PARAGRAPH_GAP_SAMPLES = 11520; // 240 ms at 48 kHz
    private static final int TAIL_SILENCE_SAMPLES = 12000; // 250 ms drain pad at 48 kHz
    private static final int PREFETCH_QUEUE_CAPACITY = 3;

    public static final String RELEASE_BASE =
            "https://github.com/some1-in-here/silero-tts-onnx/releases/download/v0.5.0/";
    public static final String DATA_BASE =
            "https://raw.githubusercontent.com/some1-in-here/silero-tts-onnx/master/silero_onnx/data/";

    static final class PackFile {
        final String fileName;
        final String url;
        final long minBytes;
        final boolean required;

        PackFile(String fileName, String url, long minBytes, boolean required) {
            this.fileName = fileName;
            this.url = url;
            this.minBytes = minBytes;
            this.required = required;
        }
    }

    static final List<PackFile> PACK_FILES = Collections.unmodifiableList(Arrays.asList(
            new PackFile("acoustic_v5_ru.onnx", RELEASE_BASE + "acoustic_v5_ru.onnx", 10_000_000L, true),
            new PackFile("vocoder_v5_ru.onnx", RELEASE_BASE + "vocoder_v5_ru.onnx", 20_000_000L, true),
            new PackFile("ngram_core.onnx", RELEASE_BASE + "ngram_core.onnx", 1_000_000L, false),
            new PackFile("ngrams.json", DATA_BASE + "ngrams.json", 100_000L, false),
            new PackFile("exceptions.json", DATA_BASE + "exceptions.json", 50_000L, false)
    ));

    public static final class Speaker {
        public final String id;
        public final long speakerIndex;
        public final String nameRu;
        public final String nameEn;

        Speaker(String id, long speakerIndex, String nameRu, String nameEn) {
            this.id = id;
            this.speakerIndex = speakerIndex;
            this.nameRu = nameRu;
            this.nameEn = nameEn;
        }

        public String displayName() {
            return TtsI18n.tr(nameRu, nameEn, nameEn);
        }
    }

    public static final List<Speaker> SPEAKERS = Collections.unmodifiableList(Arrays.asList(
            new Speaker("silero_xenia", 4L, "Ксения (Xenia · жен.)", "Xenia (female)"),
            new Speaker("silero_baya", 1L, "Бая (Baya · жен.)", "Baya (female)"),
            new Speaker("silero_kseniya", 2L, "Ксения 2 (Kseniya · жен.)", "Kseniya (female)"),
            new Speaker("silero_aidar", 0L, "Айдар (Aidar · муж.)", "Aidar (male)"),
            new Speaker("silero_eugene", 3L, "Евгений (Eugene · муж.)", "Eugene (male)")
    ));

    private static final class MainHandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    private static Handler mainHandler() {
        return MainHandlerHolder.INSTANCE;
    }
    private static final ExecutorService SYNTH_EXEC = Executors.newSingleThreadExecutor();
    private static final ExecutorService PLAY_EXEC = Executors.newSingleThreadExecutor();
    private static final ExecutorService DL_EXEC = Executors.newSingleThreadExecutor();

    private static final Object ENGINE_LOCK = new Object();
    private static long nativeHandle = 0L;
    private static String loadedDirPath;
    private static SileroRuTextProcessor textProcessor;

    private static final AtomicBoolean speaking = new AtomicBoolean(false);
    private static final AtomicInteger sessionSeq = new AtomicInteger(0);
    private static volatile AudioTrack activeTrack;
    private static volatile Context lastAppCtx;
    private static volatile List<String> lastChunks;
    private static volatile int lastChunkIndex = 0;
    private static volatile SherpaTtsEngine.PlaybackCallbacks lastCallbacks;

    private static final AtomicBoolean downloading = new AtomicBoolean(false);
    private static final AtomicBoolean downloadCancelRequested = new AtomicBoolean(false);

    private SileroTtsEngine() {}

    public static Speaker findSpeaker(String id) {
        if (id != null) {
            for (Speaker s : SPEAKERS) {
                if (s.id.equals(id)) return s;
            }
        }
        return SPEAKERS.get(0);
    }

    public static Speaker resolveActiveSpeaker(Context ctx) {
        return findSpeaker(VoiceSettings.getTtsSileroSpeakerId(ctx));
    }

    public static File getPackDir(Context ctx) {
        File primary = resolvePrimaryDir(ctx);
        if (isDirValid(primary)) return primary;
        File shared = getSharedDir();
        if (shared != null && isDirValid(shared)) return shared;
        File gboardShared = getGboardSharedDir();
        if (gboardShared != null && isDirValid(gboardShared)) return gboardShared;
        File app = getAppDir(ctx);
        if (app != null && isDirValid(app)) return app;
        return primary;
    }

    private static File resolvePrimaryDir(Context ctx) {
        if (ctx != null && VoiceSettings.isUseSharedFolder(ctx) && VoiceModelManager.hasAllFilesAccess()) {
            File shared = getSharedDir();
            if (shared != null && isDirValid(shared)) return shared;
            File gboardShared = getGboardSharedDir();
            if (gboardShared != null) return gboardShared;
            if (shared != null) return shared;
        }
        File app = getAppDir(ctx);
        if (app != null) return app;
        File fallback = getGboardSharedDir();
        if (fallback == null) fallback = getSharedDir();
        return fallback != null ? fallback : new File("/tmp/gboard_silero_tts");
    }

    private static File getGboardSharedDir() {
        try {
            File root = VoiceModelManager.getSharedDir();
            if (root != null) return new File(new File(root, SUBDIR_NAME), PACK_DIR_NAME);
        } catch (Throwable ignored) {}
        return null;
    }

    private static File getSharedDir() {
        try {
            File dl = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (dl != null) return new File(new File(new File(dl, "GigaAM"), SUBDIR_NAME), PACK_DIR_NAME);
        } catch (Throwable ignored) {}
        return null;
    }

    private static File getAppDir(Context ctx) {
        if (ctx == null) return null;
        File base = ctx.getExternalFilesDir(null);
        if (base == null) base = ctx.getFilesDir();
        return base != null ? new File(new File(base, SUBDIR_NAME), PACK_DIR_NAME) : null;
    }

    public static boolean isInstalled(Context ctx) {
        return isDirValid(getPackDir(ctx));
    }

    private static boolean isDirValid(File dir) {
        if (dir == null || !dir.isDirectory()) return false;
        for (PackFile pf : PACK_FILES) {
            if (!pf.required) continue;
            File f = new File(dir, pf.fileName);
            if (!f.isFile() || f.length() < pf.minBytes) return false;
        }
        return true;
    }

    public static boolean isDownloading() {
        return downloading.get();
    }

    public static void cancelDownload() {
        downloadCancelRequested.set(true);
    }

    public static boolean isSpeaking() {
        return speaking.get();
    }

    public static boolean deletePack(Context ctx) {
        releaseNative();
        boolean any = false;
        File shared = getSharedDir();
        if (shared != null && shared.exists()) any |= deleteRecursive(shared);
        File app = getAppDir(ctx);
        if (app != null && app.exists()) any |= deleteRecursive(app);
        return any;
    }

    private static boolean deleteRecursive(File f) {
        if (f == null || !f.exists()) return false;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        return f.delete();
    }

    public static void downloadPack(Context ctx, SherpaTtsEngine.DownloadListener listener) {
        if (ctx == null) return;
        if (!downloading.compareAndSet(false, true)) return;
        downloadCancelRequested.set(false);
        final Context appCtx = ctx.getApplicationContext();

        DL_EXEC.execute(() -> {
            try {
                File targetDir = resolvePrimaryDir(appCtx);
                if (!targetDir.exists() && !targetDir.mkdirs()) {
                    File appDir = getAppDir(appCtx);
                    if (appDir != null && (appDir.exists() || appDir.mkdirs())) {
                        targetDir = appDir;
                    } else {
                        throw new IOException("Cannot create folder: " + targetDir);
                    }
                }

                int totalFiles = PACK_FILES.size();
                for (int idx = 0; idx < totalFiles; idx++) {
                    if (downloadCancelRequested.get()) {
                        postDownloadFinished(listener, false, TtsI18n.tr("Загрузка отменена", "Download cancelled", "Descarga cancelada"));
                        return;
                    }
                    PackFile pf = PACK_FILES.get(idx);
                    File dest = new File(targetDir, pf.fileName);
                    if (dest.isFile() && dest.length() >= pf.minBytes) {
                        continue;
                    }
                    File part = new File(targetDir, pf.fileName + ".part");
                    final int fileNum = idx + 1;
                    postDownloadProgress(listener, TtsI18n.tr(
                            "RuVoice (" + fileNum + "/" + totalFiles + "): " + pf.fileName + "…",
                            "RuVoice (" + fileNum + "/" + totalFiles + "): " + pf.fileName + "…",
                            "RuVoice (" + fileNum + "/" + totalFiles + "): " + pf.fileName + "…"));
                    try {
                        downloadSingleFile(pf.url, part, (got, total) -> {
                            String pct = total > 0
                                    ? ((int) (got * 100L / total)) + "%"
                                    : (got / (1024 * 1024)) + " МБ";
                            postDownloadProgress(listener,
                                    "RuVoice (" + fileNum + "/" + totalFiles + ") · " + pf.fileName + " · " + pct);
                        });
                        if (downloadCancelRequested.get()) {
                            part.delete();
                            postDownloadFinished(listener, false, TtsI18n.tr("Загрузка отменена", "Download cancelled", "Descarga cancelada"));
                            return;
                        }
                        if (part.length() < pf.minBytes) {
                            part.delete();
                            throw new IOException("Incomplete file: " + pf.fileName);
                        }
                        if (dest.exists()) dest.delete();
                        if (!part.renameTo(dest)) {
                            throw new IOException("Failed to rename " + pf.fileName);
                        }
                    } catch (IOException e) {
                        part.delete();
                        if (pf.required) throw e;
                        Log.w(TAG, "Optional file failed (" + pf.fileName + "), continuing", e);
                    }
                }

                if (!isDirValid(targetDir)) {
                    throw new IOException("Required Silero v5 files missing after download");
                }

                releaseNative();
                VoiceSettings.setTtsEngine(appCtx, TtsBridge.ENGINE_BUILTIN_SILERO);

                postDownloadFinished(listener, true, TtsI18n.tr(
                        "RuVoice (Silero v5 · 48 кГц) готов — доступны все 5 голосов",
                        "RuVoice (Silero v5 · 48 kHz) ready — all 5 voices unlocked",
                        "RuVoice (Silero v5 · 48 kHz) listo — 5 voces disponibles"));
            } catch (Throwable t) {
                Log.e(TAG, "Silero v5 pack download failed", t);
                postDownloadFinished(listener, false, TtsI18n.tr(
                        "Ошибка загрузки: " + t.getMessage(),
                        "Download error: " + t.getMessage(),
                        "Error de descarga: " + t.getMessage()));
            } finally {
                downloading.set(false);
            }
        });
    }

    private interface ByteProgress {
        void onBytes(long received, long total);
    }

    private static void downloadSingleFile(String urlStr, File dest, ByteProgress cb) throws IOException {
        HttpURLConnection conn = openRedirectConnection(urlStr, 6);
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IOException("HTTP " + code);
            }
            long total = conn.getContentLengthLong();
            long got = 0L;
            long lastEmit = 0L;
            try (InputStream in = conn.getInputStream();
                 BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(dest), 65536)) {
                byte[] buf = new byte[32768];
                int r;
                while ((r = in.read(buf)) >= 0) {
                    if (downloadCancelRequested.get()) return;
                    out.write(buf, 0, r);
                    got += r;
                    long now = System.currentTimeMillis();
                    if (now - lastEmit >= 200L) {
                        lastEmit = now;
                        cb.onBytes(got, total);
                    }
                }
                out.flush();
            }
            cb.onBytes(got, total);
        } finally {
            conn.disconnect();
        }
    }

    private static HttpURLConnection openRedirectConnection(String urlStr, int maxRedirects) throws IOException {
        String current = urlStr;
        for (int i = 0; i < maxRedirects; i++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(15000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "GboardASR-TTS/1.0");
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_SEE_OTHER
                    || code == 307 || code == 308) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) throw new IOException("Empty redirect");
                current = new URL(new URL(current), loc).toString();
                continue;
            }
            return conn;
        }
        throw new IOException("Too many redirects");
    }

    private static void postDownloadProgress(SherpaTtsEngine.DownloadListener l, String msg) {
        if (l == null) return;
        mainHandler().post(() -> l.onProgress(msg));
    }

    private static void postDownloadFinished(SherpaTtsEngine.DownloadListener l, boolean ok, String msg) {
        if (l == null) return;
        mainHandler().post(() -> l.onFinished(ok, msg));
    }

    private static boolean ensureEngineLoaded(Context ctx) {
        if (!SileroNative.ensureLoaded()) return false;
        File dir = getPackDir(ctx);
        if (!isDirValid(dir)) return false;
        String path = dir.getAbsolutePath();
        synchronized (ENGINE_LOCK) {
            if (nativeHandle != 0L && path.equals(loadedDirPath)) {
                return true;
            }
            releaseNativeLocked();
            File acoustic = new File(dir, "acoustic_v5_ru.onnx");
            File vocoder = new File(dir, "vocoder_v5_ru.onnx");
            File ngram = new File(dir, "ngram_core.onnx");
            String ngramPath = (ngram.isFile() && ngram.length() > 100_000L) ? ngram.getAbsolutePath() : "";
            int threads = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));
            long h = SileroNative.nativeCreate(
                    acoustic.getAbsolutePath(),
                    vocoder.getAbsolutePath(),
                    ngramPath,
                    threads);
            if (h == 0L) {
                Log.e(TAG, "SileroNative.nativeCreate failed for " + path);
                return false;
            }
            nativeHandle = h;
            loadedDirPath = path;
            try {
                textProcessor = SileroRuTextProcessor.loadFromDir(dir);
            } catch (Throwable t) {
                Log.w(TAG, "Failed to load Silero text dicts, continuing with fallback normalizer", t);
                textProcessor = new SileroRuTextProcessor(null, null);
            }
            return true;
        }
    }

    public static void releaseNative() {
        synchronized (ENGINE_LOCK) {
            releaseNativeLocked();
        }
    }

    private static void releaseNativeLocked() {
        if (nativeHandle != 0L) {
            try {
                SileroNative.nativeDestroy(nativeHandle);
            } catch (Throwable ignored) {}
            nativeHandle = 0L;
        }
        loadedDirPath = null;
        textProcessor = null;
    }

    private static short[] synthesizeSentenceLocked(String rawSentence, long speakerIndex, float speed) {
        if (nativeHandle == 0L || rawSentence == null) return null;
        String norm = SileroRuTextProcessor.normalizeRussian(rawSentence);
        if (norm.isEmpty()) return null;
        norm = SileroRuTextProcessor.ensureTerminalPunctuation(norm);

        SileroRuTextProcessor proc = textProcessor;
        String stressed = norm;
        if (proc != null) {
            final long h = nativeHandle;
            stressed = proc.applyStress(norm, (ind, off) -> SileroNative.nativePredictNgram(h, ind, off));
        }
        long[] ids = SileroRuTextProcessor.tokenizeToIds(stressed);
        if (ids.length <= 2) return null;
        short[] pcm = SileroNative.nativeSynthesize(nativeHandle, ids, speakerIndex, speed);
        if (pcm != null && pcm.length > 0) {
            applyEdgeFade(pcm, FADE_SAMPLES);
        }
        return pcm;
    }

    /** Applies a short linear fade-in/fade-out at chunk boundaries to eliminate clicks/pops. */
    static void applyEdgeFade(short[] pcm, int fadeSamples) {
        if (pcm == null || pcm.length == 0 || fadeSamples <= 0) return;
        int n = Math.min(fadeSamples, pcm.length / 4);
        if (n <= 1) return;
        for (int i = 0; i < n; i++) {
            float gain = (float) i / (float) n;
            pcm[i] = (short) Math.round(pcm[i] * gain);
            int tailIdx = pcm.length - 1 - i;
            pcm[tailIdx] = (short) Math.round(pcm[tailIdx] * gain);
        }
    }

    private static List<SileroRuTextProcessor.SentenceUnit> rechunkForSileroUnits(List<String> inputChunks) {
        List<SileroRuTextProcessor.SentenceUnit> out = new ArrayList<>();
        if (inputChunks == null) return out;
        for (String chunk : inputChunks) {
            if (chunk == null) continue;
            String trimmed = chunk.trim();
            if (trimmed.isEmpty()) continue;
            out.addAll(SileroRuTextProcessor.splitIntoSentences(trimmed, MAX_CHUNK_CHARS));
        }
        return out;
    }

    private static final class PreparedChunk {
        final int index;
        final short[] pcm;
        final boolean paragraphEnd;
        final boolean eof;
        final String error;

        PreparedChunk(int index, short[] pcm, boolean paragraphEnd, boolean eof, String error) {
            this.index = index;
            this.pcm = pcm;
            this.paragraphEnd = paragraphEnd;
            this.eof = eof;
            this.error = error;
        }
    }

    public static boolean speakChunks(
            Context ctx,
            List<String> chunks,
            int startIndex,
            SherpaTtsEngine.PlaybackCallbacks callbacks) {
        if (ctx == null || chunks == null || chunks.isEmpty()) return false;
        if (!isInstalled(ctx)) return false;

        final Context appCtx = ctx.getApplicationContext();
        final List<SileroRuTextProcessor.SentenceUnit> units = rechunkForSileroUnits(chunks);
        if (units.isEmpty()) return false;

        final List<String> plainChunks = new ArrayList<>(units.size());
        for (SileroRuTextProcessor.SentenceUnit u : units) plainChunks.add(u.text);

        final int seq = sessionSeq.incrementAndGet();
        stopActiveTrackOnly();

        lastAppCtx = appCtx;
        lastChunks = plainChunks;
        lastChunkIndex = Math.max(0, Math.min(startIndex, units.size() - 1));
        lastCallbacks = callbacks;
        speaking.set(true);

        final int startIdx = lastChunkIndex;
        final int total = units.size();
        final ArrayBlockingQueue<PreparedChunk> queue = new ArrayBlockingQueue<>(PREFETCH_QUEUE_CAPACITY);

        // Producer: synthesizes upcoming sentences ahead of playback into a bounded queue so
        // AudioTrack never underruns between chunks.
        SYNTH_EXEC.execute(() -> {
            try {
                if (sessionSeq.get() != seq) return;
                if (!ensureEngineLoaded(appCtx)) {
                    offerUntilCancelled(queue, new PreparedChunk(-1, null, false, true, TtsI18n.tr(
                            "Не удалось запустить RuVoice (Silero v5)",
                            "Failed to initialize RuVoice (Silero v5)",
                            "Error al iniciar RuVoice (Silero v5)")), seq);
                    return;
                }
                Speaker spk = resolveActiveSpeaker(appCtx);
                float speed = Math.max(0.5f, Math.min(2.5f, VoiceSettings.getTtsSpeechRate(appCtx)));
                for (int i = startIdx; i < total; i++) {
                    if (sessionSeq.get() != seq) return;
                    SileroRuTextProcessor.SentenceUnit unit = units.get(i);
                    long t0 = System.nanoTime();
                    short[] pcm;
                    synchronized (ENGINE_LOCK) {
                        if (sessionSeq.get() != seq) return;
                        pcm = synthesizeSentenceLocked(unit.text, spk.speakerIndex, speed);
                    }
                    if (sessionSeq.get() != seq) return;
                    if (pcm == null || pcm.length == 0) continue;
                    long synthMs = (System.nanoTime() - t0) / 1_000_000L;
                    long audioMs = (pcm.length * 1000L) / SAMPLE_RATE;
                    Log.i(TAG, "synth " + (i + 1) + "/" + total
                            + " chars=" + unit.text.length()
                            + " synthMs=" + synthMs
                            + " audioMs=" + audioMs);
                    if (!offerUntilCancelled(queue, new PreparedChunk(i, pcm, unit.paragraphEnd, false, null), seq)) {
                        return;
                    }
                }
                offerUntilCancelled(queue, new PreparedChunk(total, null, false, true, null), seq);
            } catch (Throwable t) {
                Log.e(TAG, "Silero producer failed", t);
                offerUntilCancelled(queue, new PreparedChunk(-1, null, false, true, t.getMessage()), seq);
            }
        });

        // Consumer: streams prefetched PCM smoothly into a 1-second AudioTrack buffer with natural
        // inter-sentence pauses and full tail drainage before release.
        PLAY_EXEC.execute(() -> {
            AudioTrack track = null;
            AudioManager audioManager = null;
            AudioFocusRequest focusRequest = null;
            try {
                if (sessionSeq.get() != seq) return;
                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build();
                try {
                    audioManager = (AudioManager) appCtx.getSystemService(Context.AUDIO_SERVICE);
                    if (audioManager != null && Build.VERSION.SDK_INT >= 26) {
                        focusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                                .setAudioAttributes(attrs)
                                .setOnAudioFocusChangeListener(focusChange -> {
                                    if ((focusChange == AudioManager.AUDIOFOCUS_LOSS
                                            || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT)
                                            && sessionSeq.get() == seq) {
                                        TtsBridge.stop();
                                    }
                                })
                                .build();
                        audioManager.requestAudioFocus(focusRequest);
                    }
                } catch (Throwable ignored) {}

                int minBuf = AudioTrack.getMinBufferSize(
                        SAMPLE_RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
                int bufBytes = Math.max(minBuf * 3, SAMPLE_RATE * 2); // >= 1.0 sec buffer
                track = new AudioTrack.Builder()
                        .setAudioAttributes(attrs)
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(SAMPLE_RATE)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(bufBytes)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build();
                activeTrack = track;
                boolean started = false;
                long totalFramesWritten = 0L;
                final short[] silenceBuf = new short[4800];

                while (sessionSeq.get() == seq) {
                    PreparedChunk item = queue.poll(50L, TimeUnit.MILLISECONDS);
                    if (item == null) continue;
                    if (item.eof) {
                        if (item.error != null) {
                            speaking.set(false);
                            if (callbacks != null) mainHandler().post(() -> callbacks.onError(item.error));
                            return;
                        }
                        break;
                    }

                    lastChunkIndex = item.index;
                    final int curOneBased = item.index + 1;
                    if (callbacks != null) mainHandler().post(() -> callbacks.onChunkProgress(curOneBased, total));

                    if (!started) {
                        track.play();
                        started = true;
                    }
                    totalFramesWritten += writePcmFully(track, item.pcm, seq);
                    if (sessionSeq.get() != seq) return;

                    // Natural pause between sentences / paragraphs (scaled gently with speed)
                    if (item.index < total - 1) {
                        float rate = Math.max(0.5f, Math.min(2.5f, VoiceSettings.getTtsSpeechRate(appCtx)));
                        int baseGap = item.paragraphEnd ? PARAGRAPH_GAP_SAMPLES : SENTENCE_GAP_SAMPLES;
                        int gapSamples = Math.max(2400, Math.round(baseGap / Math.min(1.6f, rate)));
                        totalFramesWritten += writeSilenceSamples(track, silenceBuf, gapSamples, seq);
                    }
                }

                if (sessionSeq.get() == seq && started) {
                    // Pad & wait for AudioTrack to finish playing buffered tail so the last word is never cut off
                    totalFramesWritten += writeSilenceSamples(track, silenceBuf, TAIL_SILENCE_SAMPLES, seq);
                    long drainDeadline = System.currentTimeMillis() + 1800L;
                    while (sessionSeq.get() == seq && System.currentTimeMillis() < drainDeadline) {
                        long played = track.getPlaybackHeadPosition() & 0xFFFFFFFFL;
                        if (played >= totalFramesWritten - 1200L) break;
                        Thread.sleep(25L);
                    }
                    try { track.stop(); } catch (Throwable ignored) {}
                    speaking.set(false);
                    if (callbacks != null) mainHandler().post(callbacks::onFinished);
                } else if (sessionSeq.get() == seq) {
                    speaking.set(false);
                    if (callbacks != null) mainHandler().post(callbacks::onFinished);
                }
            } catch (Throwable t) {
                Log.e(TAG, "Silero playback failed", t);
                if (sessionSeq.get() == seq) {
                    speaking.set(false);
                    if (callbacks != null) mainHandler().post(() -> callbacks.onError(t.getMessage()));
                }
            } finally {
                if (track != null) {
                    if (activeTrack == track) activeTrack = null;
                    try { track.release(); } catch (Throwable ignored) {}
                }
                if (audioManager != null && focusRequest != null && Build.VERSION.SDK_INT >= 26) {
                    try { audioManager.abandonAudioFocusRequest(focusRequest); } catch (Throwable ignored) {}
                }
                if (sessionSeq.get() == seq) {
                    speaking.set(false);
                }
            }
        });
        return true;
    }

    private static boolean offerUntilCancelled(
            ArrayBlockingQueue<PreparedChunk> queue, PreparedChunk item, int seq) {
        while (sessionSeq.get() == seq) {
            try {
                if (queue.offer(item, 50L, TimeUnit.MILLISECONDS)) return true;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return false;
    }

    private static long writePcmFully(AudioTrack track, short[] pcm, int seq) {
        if (pcm == null || pcm.length == 0) return 0L;
        int off = 0;
        long total = 0L;
        while (off < pcm.length && sessionSeq.get() == seq) {
            int n = Math.min(4800, pcm.length - off);
            int written = track.write(pcm, off, n);
            if (written <= 0) break;
            off += written;
            total += written;
        }
        return total;
    }

    private static long writeSilenceSamples(AudioTrack track, short[] silenceBuf, int samples, int seq) {
        int remaining = samples;
        long total = 0L;
        while (remaining > 0 && sessionSeq.get() == seq) {
            int n = Math.min(silenceBuf.length, remaining);
            int written = track.write(silenceBuf, 0, n);
            if (written <= 0) break;
            remaining -= written;
            total += written;
        }
        return total;
    }

    public static void restartFromCurrentChunk() {
        if (!speaking.get()) return;
        Context ctx = lastAppCtx;
        List<String> chunks = lastChunks;
        int idx = lastChunkIndex;
        SherpaTtsEngine.PlaybackCallbacks cb = lastCallbacks;
        if (ctx != null && chunks != null && !chunks.isEmpty()) {
            speakChunks(ctx, chunks, idx, cb);
        }
    }

    public static void stop() {
        sessionSeq.incrementAndGet();
        speaking.set(false);
        stopActiveTrackOnly();
    }

    public static void shutdown() {
        stop();
        releaseNative();
    }

    private static void stopActiveTrackOnly() {
        AudioTrack t = activeTrack;
        activeTrack = null;
        if (t != null) {
            try { t.pause(); } catch (Throwable ignored) {}
            try { t.flush(); } catch (Throwable ignored) {}
            try { t.stop(); } catch (Throwable ignored) {}
        }
    }

    public static boolean synthesizeForSystemService(
            Context ctx,
            String text,
            float speed,
            AtomicBoolean cancelled,
            SherpaTtsEngine.PcmChunkSink sink) {
        if (ctx == null || text == null || text.trim().isEmpty() || sink == null) return false;
        if (!ensureEngineLoaded(ctx.getApplicationContext())) return false;
        Speaker spk = resolveActiveSpeaker(ctx);
        List<SileroRuTextProcessor.SentenceUnit> units =
                SileroRuTextProcessor.splitIntoSentences(text, MAX_CHUNK_CHARS);
        if (units.isEmpty()) return false;

        boolean producedAny = false;
        for (SileroRuTextProcessor.SentenceUnit unit : units) {
            if (cancelled != null && cancelled.get()) return producedAny;
            short[] pcm;
            synchronized (ENGINE_LOCK) {
                if (cancelled != null && cancelled.get()) return producedAny;
                pcm = synthesizeSentenceLocked(unit.text, spk.speakerIndex, speed);
            }
            if (pcm == null || pcm.length == 0) continue;
            byte[] bytes = shortsToPcm16Le(pcm);
            producedAny = true;
            if (!sink.onPcmBytes(SAMPLE_RATE, bytes, bytes.length)) {
                return producedAny;
            }
        }
        return producedAny;
    }

    public static void exportChunksToM4aAsync(Context ctx, List<String> chunks, Runnable onDoneToastError) {
        if (ctx == null || chunks == null || chunks.isEmpty()) return;
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final List<SileroRuTextProcessor.SentenceUnit> units = rechunkForSileroUnits(chunks);
        final float speed = Math.max(0.5f, Math.min(2.5f, VoiceSettings.getTtsSpeechRate(appCtx)));
        final Speaker spk = resolveActiveSpeaker(appCtx);

        SYNTH_EXEC.execute(() -> {
            List<File> wavFiles = new ArrayList<>();
            try {
                if (!ensureEngineLoaded(appCtx)) {
                    throw new IOException("Silero v5 model failed to load");
                }
                File tmpDir = new File(appCtx.getCacheDir(), "silero_tts_export");
                tmpDir.mkdirs();
                for (int i = 0; i < units.size(); i++) {
                    short[] pcm;
                    synchronized (ENGINE_LOCK) {
                        pcm = synthesizeSentenceLocked(units.get(i).text, spk.speakerIndex, speed);
                    }
                    if (pcm == null || pcm.length == 0) continue;
                    File wav = new File(tmpDir, "part_" + System.currentTimeMillis() + "_" + i + ".wav");
                    writePcm16ShortsWav(wav, pcm, SAMPLE_RATE);
                    wavFiles.add(wav);
                }
                if (wavFiles.isEmpty()) throw new IOException("No audio generated");

                File exportDir = TtsAudioProvider.getExportDir(appCtx);
                File outM4a = new File(exportDir, "gboard_ruvoice_" + System.currentTimeMillis() + ".m4a");
                boolean ok = TtsAudioExporter.encodeWavsToM4a(wavFiles, outM4a);
                final File finalFile = ok ? outM4a : wavFiles.get(0);
                mainHandler().post(() -> TtsAudioExporter.shareAudioFile(appCtx, finalFile));
            } catch (Throwable t) {
                Log.e(TAG, "Silero exportChunksToM4aAsync failed", t);
                if (onDoneToastError != null) mainHandler().post(onDoneToastError);
            } finally {
                for (File f : wavFiles) {
                    if (f != null && f.exists()) f.delete();
                }
            }
        });
    }

    static void writePcm16ShortsWav(File file, short[] pcm, int sampleRate) throws IOException {
        byte[] bytes = shortsToPcm16Le(pcm);
        int dataLen = bytes.length;
        int sr = sampleRate > 0 ? sampleRate : SAMPLE_RATE;
        byte[] hdr = new byte[44];
        hdr[0] = 'R'; hdr[1] = 'I'; hdr[2] = 'F'; hdr[3] = 'F';
        putLeInt(hdr, 4, 36 + dataLen);
        hdr[8] = 'W'; hdr[9] = 'A'; hdr[10] = 'V'; hdr[11] = 'E';
        hdr[12] = 'f'; hdr[13] = 'm'; hdr[14] = 't'; hdr[15] = ' ';
        putLeInt(hdr, 16, 16);
        putLeShort(hdr, 20, 1);
        putLeShort(hdr, 22, 1);
        putLeInt(hdr, 24, sr);
        putLeInt(hdr, 28, sr * 2);
        putLeShort(hdr, 32, 2);
        putLeShort(hdr, 34, 16);
        hdr[36] = 'd'; hdr[37] = 'a'; hdr[38] = 't'; hdr[39] = 'a';
        putLeInt(hdr, 40, dataLen);
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(file), 32768)) {
            bos.write(hdr);
            bos.write(bytes);
        }
    }

    private static void putLeInt(byte[] b, int off, int val) {
        b[off] = (byte) (val & 0xFF);
        b[off + 1] = (byte) ((val >> 8) & 0xFF);
        b[off + 2] = (byte) ((val >> 16) & 0xFF);
        b[off + 3] = (byte) ((val >> 24) & 0xFF);
    }

    private static void putLeShort(byte[] b, int off, int val) {
        b[off] = (byte) (val & 0xFF);
        b[off + 1] = (byte) ((val >> 8) & 0xFF);
    }

    private static byte[] shortsToPcm16Le(short[] pcm) {
        byte[] out = new byte[pcm.length * 2];
        for (int i = 0; i < pcm.length; i++) {
            short v = pcm[i];
            out[i * 2] = (byte) (v & 0xFF);
            out[i * 2 + 1] = (byte) ((v >>> 8) & 0xFF);
        }
        return out;
    }
}
