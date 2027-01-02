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

import app.morphe.extension.swiftkey.mods.tts.EspeakPhonemizer;
import dev.electroundead.gboardvoice.VoiceModelManager;
import dev.electroundead.gboardvoice.VoiceSettings;

import com.k2fsa.sherpa.onnx.GeneratedAudio;
import com.k2fsa.sherpa.onnx.GenerationConfig;
import com.k2fsa.sherpa.onnx.OfflineTts;
import com.k2fsa.sherpa.onnx.OfflineTtsConfig;
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig;
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig;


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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Built-in offline neural TTS engine powered by the already-bundled {@code libsherpa-onnx-jni.so}
 * (+0 MB native APK overhead). Downloads compact FP16 Piper/VITS voice models on demand from
 * official {@code k2-fsa/sherpa-onnx} GitHub Releases and synthesizes speech locally with zero
 * third-party TTS apps required.
 */
public final class SherpaTtsEngine {
    private static final String TAG = "GboardSherpaTts";
    public static final String RELEASE_BASE_URL =
            "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/";
    private static final String SUBDIR_NAME = "tts";

    public static final class VoiceModel {
        public final String id;
        public final String nameRu;
        public final String nameEn;
        public final String lang;
        public final int approxMb;
        public final String archiveName;
        public final int defaultSpeakerId;

        VoiceModel(String id, String nameRu, String nameEn, String lang,
                   int approxMb, String archiveName, int defaultSpeakerId) {
            this.id = id;
            this.nameRu = nameRu;
            this.nameEn = nameEn;
            this.lang = lang;
            this.approxMb = approxMb;
            this.archiveName = archiveName;
            this.defaultSpeakerId = defaultSpeakerId;
        }

        public String displayName() {
            return TtsI18n.tr(nameRu, nameEn, nameEn);
        }

        public String downloadUrl() {
            return RELEASE_BASE_URL + archiveName;
        }
    }

    public static final List<VoiceModel> CATALOG = Collections.unmodifiableList(Arrays.asList(
            new VoiceModel("ru_irina", "Ирина (RU · жен.)", "Irina (RU · female)", "ru", 20,
                    "vits-piper-ru_RU-irina-medium-int8.tar.bz2", 0),
            new VoiceModel("ru_dmitri", "Дмитрий (RU · муж.)", "Dmitri (RU · male)", "ru", 20,
                    "vits-piper-ru_RU-dmitri-medium-int8.tar.bz2", 0),
            new VoiceModel("ru_ruslan", "Руслан (RU · муж.)", "Ruslan (RU · male)", "ru", 20,
                    "vits-piper-ru_RU-ruslan-medium-int8.tar.bz2", 0),
            new VoiceModel("ru_denis", "Денис (RU · муж.)", "Denis (RU · male)", "ru", 20,
                    "vits-piper-ru_RU-denis-medium-int8.tar.bz2", 0),
            new VoiceModel("uk_multi", "Украинский · 3 голоса (UK)", "Ukrainian · 3 voices (UK)", "uk", 21,
                    "vits-piper-uk_UA-ukrainian_tts-medium-int8.tar.bz2", 0),
            new VoiceModel("en_lessac", "Lessac (EN · жен.)", "Lessac (EN · female)", "en", 19,
                    "vits-piper-en_US-lessac-medium-int8.tar.bz2", 0),
            new VoiceModel("en_amy", "Amy (EN · жен.)", "Amy (EN · female)", "en", 20,
                    "vits-piper-en_US-amy-medium-int8.tar.bz2", 0)
    ));

    public interface DownloadListener {
        void onProgress(String statusText);
        void onFinished(boolean success, String message);
    }

    public interface PlaybackCallbacks {
        void onChunkProgress(int currentOneBased, int totalChunks);
        void onFinished();
        void onError(String message);
    }

    public interface PcmChunkSink {
        /** Receives a chunk of 16-bit signed LE PCM bytes. Return {@code false} to abort. */
        boolean onPcmBytes(int sampleRate, byte[] pcm16Le, int length);
    }

    private static final class MainHandlerHolder {
        static final Handler INSTANCE = new Handler(Looper.getMainLooper());
    }

    private static Handler mainHandler() {
        return MainHandlerHolder.INSTANCE;
    }
    private static final ExecutorService SYNTH_EXEC = Executors.newSingleThreadExecutor();
    private static final ExecutorService DL_EXEC = Executors.newSingleThreadExecutor();

    private static final Object MODEL_LOCK = new Object();
    private static OfflineTts cachedTts;
    private static String cachedVoiceId;
    private static String cachedModelPath;
    private static String cachedEspeakDataDir;

    private static final Object PLAY_LOCK = new Object();
    private static final AtomicInteger playGeneration = new AtomicInteger(0);
    private static final AtomicBoolean speakingFlag = new AtomicBoolean(false);
    private static volatile AudioTrack activeTrack;
    private static volatile List<String> lastChunks = Collections.emptyList();
    private static volatile int lastChunkIndex = 0;
    private static volatile PlaybackCallbacks lastCallbacks;
    private static volatile Context lastContext;

    private static final AtomicBoolean downloadingFlag = new AtomicBoolean(false);
    private static final AtomicBoolean downloadCancelFlag = new AtomicBoolean(false);
    private static volatile String activeDownloadVoiceId = "";

    private SherpaTtsEngine() {}

    public static VoiceModel findModel(String voiceId) {
        if (voiceId != null) {
            for (VoiceModel m : CATALOG) {
                if (m.id.equals(voiceId)) return m;
            }
        }
        return CATALOG.get(0);
    }

    public static boolean isDownloading() {
        return downloadingFlag.get();
    }

    public static String activeDownloadVoiceId() {
        return activeDownloadVoiceId;
    }

    public static void cancelDownload() {
        downloadCancelFlag.set(true);
    }

    /** Preferred writable directory for downloading a voice model (respects GigaAM shared folder). */
    public static File getTargetVoiceDir(Context context, String voiceId) {
        File base = null;
        try {
            if (VoiceSettings.isUseSharedFolder(context) && VoiceModelManager.hasAllFilesAccess()) {
                File root = VoiceModelManager.getSharedDir();
                base = root != null
                        ? new File(root, SUBDIR_NAME)
                        : new File(Environment.getExternalStorageDirectory(), "Download/GigaAM/" + SUBDIR_NAME);
            }
        } catch (Throwable ignored) {
        }
        if (base == null && context != null) {
            File ext = context.getExternalFilesDir(null);
            base = new File(ext != null ? ext : context.getFilesDir(), "gigaam_" + SUBDIR_NAME);
        }
        return new File(base, voiceId);
    }

    /** Locates an already-installed voice model directory across shared and app-private storage. */
    public static File findInstalledVoiceDir(Context context, String voiceId) {
        if (voiceId == null || voiceId.isEmpty()) return null;
        List<File> candidates = new ArrayList<>();
        try {
            File gboardShared = new File(VoiceModelManager.getSharedDir(), SUBDIR_NAME + "/" + voiceId);
            File swiftKeyShared = new File(Environment.getExternalStorageDirectory(),
                    "Download/GigaAM/" + SUBDIR_NAME + "/" + voiceId);
            if (context != null && VoiceSettings.isUseSharedFolder(context)) {
                candidates.add(gboardShared);
                candidates.add(swiftKeyShared);
            }
            if (context != null) {
                File ext = context.getExternalFilesDir(null);
                if (ext != null) candidates.add(new File(ext, "gigaam_" + SUBDIR_NAME + "/" + voiceId));
                candidates.add(new File(context.getFilesDir(), "gigaam_" + SUBDIR_NAME + "/" + voiceId));
            }
            if (!candidates.contains(gboardShared)) candidates.add(gboardShared);
            if (!candidates.contains(swiftKeyShared)) candidates.add(swiftKeyShared);
        } catch (Throwable ignored) {
        }
        for (File dir : candidates) {
            if (isValidVoiceDir(dir)) return dir;
        }
        return null;
    }

    static boolean isValidVoiceDir(File dir) {
        if (dir == null || !dir.isDirectory()) return false;
        File tokens = new File(dir, "tokens.txt");
        if (!tokens.isFile() || tokens.length() == 0) return false;
        return findOnnxFile(dir) != null;
    }

    static File findOnnxFile(File dir) {
        if (dir == null || !dir.isDirectory()) return null;
        File[] files = dir.listFiles();
        if (files == null) return null;
        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".onnx") && f.length() > 1024L) {
                return f;
            }
        }
        return null;
    }

    public static boolean isVoiceInstalled(Context context, String voiceId) {
        return findInstalledVoiceDir(context, voiceId) != null;
    }

    public static List<VoiceModel> listInstalledModels(Context context) {
        List<VoiceModel> out = new ArrayList<>();
        for (VoiceModel m : CATALOG) {
            if (isVoiceInstalled(context, m.id)) out.add(m);
        }
        return out;
    }

    public static boolean hasAnyInstalledVoice(Context context) {
        return !listInstalledModels(context).isEmpty();
    }

    /** Resolves the configured built-in voice if installed, otherwise falls back to any installed voice. */
    public static VoiceModel resolveActiveVoice(Context context) {
        String prefId = VoiceSettings.getTtsBuiltinVoiceId(context);
        if (isVoiceInstalled(context, prefId)) {
            return findModel(prefId);
        }
        List<VoiceModel> installed = listInstalledModels(context);
        return installed.isEmpty() ? null : installed.get(0);
    }

    public static boolean deleteVoice(Context context, String voiceId) {
        if (voiceId != null && voiceId.equals(cachedVoiceId)) {
            stop();
            SYNTH_EXEC.execute(() -> {
                synchronized (MODEL_LOCK) {
                    if (voiceId.equals(cachedVoiceId)) {
                        releaseCachedModelLocked();
                    }
                }
            });
        }
        boolean deletedAny = false;
        List<File> dirs = new ArrayList<>();
        try {
            dirs.add(new File(Environment.getExternalStorageDirectory(),
                    "Download/GigaAM/" + SUBDIR_NAME + "/" + voiceId));
        } catch (Throwable ignored) {
        }
        if (context != null) {
            File ext = context.getExternalFilesDir(null);
            if (ext != null) dirs.add(new File(ext, "gigaam_" + SUBDIR_NAME + "/" + voiceId));
            dirs.add(new File(context.getFilesDir(), "gigaam_" + SUBDIR_NAME + "/" + voiceId));
        }
        for (File d : dirs) {
            if (d.exists()) {
                deleteRecursive(d);
                deletedAny = true;
            }
        }
        return deletedAny;
    }

    /** Downloads and extracts the requested voice model archive from GitHub Releases asynchronously. */
    public static void downloadVoice(Context context, VoiceModel model, DownloadListener listener) {
        if (context == null || model == null) return;
        if (!downloadingFlag.compareAndSet(false, true)) {
            if (listener != null) {
                mainHandler().post(() -> listener.onFinished(false, TtsI18n.tr(
                        "Уже идёт скачивание другого голоса",
                        "Another voice download is already in progress",
                        "Ya se está descargando otra voz")));
            }
            return;
        }
        downloadCancelFlag.set(false);
        activeDownloadVoiceId = model.id;
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;

        DL_EXEC.execute(() -> {
            File targetDir = getTargetVoiceDir(appCtx, model.id);
            File stageDir = new File(targetDir.getParentFile(), model.id + ".staging");
            File tmpArchive = new File(appCtx.getCacheDir(), model.id + ".tar.bz2.part");
            try {
                if (targetDir.getParentFile() != null) targetDir.getParentFile().mkdirs();
                deleteRecursive(stageDir);
                if (tmpArchive.exists()) tmpArchive.delete();

                postProgress(listener, TtsI18n.tr(
                        "Подключение к GitHub (" + model.displayName() + ")…",
                        "Connecting to GitHub (" + model.displayName() + ")…",
                        "Conectando a GitHub (" + model.displayName() + ")…"));

                downloadFileWithRedirects(model.downloadUrl(), tmpArchive, (doneBytes, totalBytes) -> {
                    long mbDone = doneBytes / (1024L * 1024L);
                    String msg;
                    if (totalBytes > 0) {
                        long mbTot = Math.max(1L, totalBytes / (1024L * 1024L));
                        int pct = (int) Math.min(100L, (doneBytes * 100L) / totalBytes);
                        msg = TtsI18n.tr("Скачивание " + model.displayName() + ": " + mbDone + " / " + mbTot + " МБ (" + pct + "%)",
                                "Downloading " + model.displayName() + ": " + mbDone + " / " + mbTot + " MB (" + pct + "%)",
                                "Descargando " + model.displayName() + ": " + mbDone + " / " + mbTot + " MB (" + pct + "%)");
                    } else {
                        msg = TtsI18n.tr("Скачивание " + model.displayName() + ": " + mbDone + " МБ…",
                                "Downloading " + model.displayName() + ": " + mbDone + " MB…",
                                "Descargando " + model.displayName() + ": " + mbDone + " MB…");
                    }
                    postProgress(listener, msg);
                });

                postProgress(listener, TtsI18n.tr(
                        "Распаковка модели " + model.displayName() + "…",
                        "Extracting " + model.displayName() + "…",
                        "Extrayendo " + model.displayName() + "…"));

                TarBz2Extractor.extract(tmpArchive, stageDir, true, downloadCancelFlag::get);
                if (!isValidVoiceDir(stageDir)) {
                    throw new IOException("Extracted archive missing .onnx or tokens.txt");
                }

                synchronized (MODEL_LOCK) {
                    if (model.id.equals(cachedVoiceId)) {
                        releaseCachedModelLocked();
                    }
                }
                deleteRecursive(targetDir);
                if (!stageDir.renameTo(targetDir)) {
                    copyRecursive(stageDir, targetDir);
                    deleteRecursive(stageDir);
                }

                // Auto-select this voice and activate built-in Sherpa engine
                VoiceSettings.setTtsBuiltinVoiceId(appCtx, model.id);
                VoiceSettings.setTtsEngine(appCtx, TtsBridge.ENGINE_BUILTIN_SHERPA);

                postFinish(listener, true, TtsI18n.tr(
                        "Голос " + model.displayName() + " установлен!",
                        "Voice " + model.displayName() + " installed!",
                        "¡Voz " + model.displayName() + " instalada!"));
            } catch (Throwable t) {
                Log.e(TAG, "Failed downloading voice " + model.id, t);
                deleteRecursive(stageDir);
                String err = downloadCancelFlag.get()
                        ? TtsI18n.tr("Скачивание отменено", "Download cancelled", "Descarga cancelada")
                        : TtsI18n.tr("Ошибка загрузки: " + t.getMessage(),
                                "Download error: " + t.getMessage(),
                                "Error de descarga: " + t.getMessage());
                postFinish(listener, false, err);
            } finally {
                if (tmpArchive.exists()) tmpArchive.delete();
                downloadingFlag.set(false);
                activeDownloadVoiceId = "";
            }
        });
    }

    private interface ByteProgress {
        void onBytes(long done, long total);
    }

    private static void downloadFileWithRedirects(String urlStr, File dest, ByteProgress cb) throws IOException {
        String current = urlStr;
        for (int hops = 0; hops < 6; hops++) {
            HttpURLConnection conn = (HttpURLConnection) new URL(current).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(20000);
            conn.setReadTimeout(30000);
            conn.setRequestProperty("User-Agent", "Gboard-ASR/1.0");
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_MOVED_PERM
                    || code == HttpURLConnection.HTTP_MOVED_TEMP
                    || code == 307 || code == 308 || code == HttpURLConnection.HTTP_SEE_OTHER) {
                String loc = conn.getHeaderField("Location");
                conn.disconnect();
                if (loc == null || loc.isEmpty()) throw new IOException("Empty redirect");
                current = loc;
                continue;
            }
            if (code < 200 || code >= 300) {
                conn.disconnect();
                throw new IOException("HTTP " + code);
            }
            long total = conn.getContentLengthLong();
            long done = 0L;
            long lastNotify = 0L;
            byte[] buf = new byte[32768];
            try (InputStream in = conn.getInputStream();
                 BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(dest), 32768)) {
                int r;
                while ((r = in.read(buf)) >= 0) {
                    if (downloadCancelFlag.get()) throw new IOException("Cancelled");
                    out.write(buf, 0, r);
                    done += r;
                    long now = System.currentTimeMillis();
                    if (cb != null && now - lastNotify >= 250L) {
                        lastNotify = now;
                        cb.onBytes(done, total);
                    }
                }
                if (cb != null) cb.onBytes(done, total);
            } finally {
                conn.disconnect();
            }
            return;
        }
        throw new IOException("Too many redirects");
    }

    public static boolean isSpeaking() {
        return speakingFlag.get();
    }

    /** Speaks pre-split chunks sequentially via {@link AudioTrack} with instant Stop support. */
    public static boolean speakChunks(Context context, List<String> chunks, int startIndex, PlaybackCallbacks callbacks) {
        if (context == null || chunks == null || chunks.isEmpty()) return false;
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final VoiceModel voice = resolveActiveVoice(appCtx);
        if (voice == null) {
            if (callbacks != null) {
                mainHandler().post(() -> callbacks.onError(TtsI18n.tr(
                        "Скачайте встроенный голос в Настройки модов → Озвучка текста",
                        "Download a built-in voice in Mod Settings → Text-to-Speech",
                        "Descarga una voz integrada en Ajustes → Texto a voz")));
            }
            return false;
        }

        final int gen = playGeneration.incrementAndGet();
        stopActiveTrackOnly();
        speakingFlag.set(true);
        lastContext = appCtx;
        lastChunks = new ArrayList<>(chunks);
        lastChunkIndex = Math.max(0, Math.min(startIndex, chunks.size() - 1));
        lastCallbacks = callbacks;

        final int total = chunks.size();
        SYNTH_EXEC.execute(() -> {
            AudioTrack track = null;
            AudioManager audioManager = null;
            AudioFocusRequest focusRequest = null;
            try {
                OfflineTts tts = ensureModelLoaded(appCtx, voice);
                if (tts == null || playGeneration.get() != gen) {
                    return;
                }
                int sr = tts.sampleRate();
                if (sr <= 0) sr = 22050;
                int minBuf = AudioTrack.getMinBufferSize(
                        sr, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
                int bufBytes = Math.max(minBuf * 2, sr * 2 / 2); // >= 500ms buffer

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
                                            && playGeneration.get() == gen) {
                                        TtsBridge.stop();
                                    }
                                })
                                .build();
                        audioManager.requestAudioFocus(focusRequest);
                    }
                } catch (Throwable ignored) {
                }

                track = new AudioTrack.Builder()
                        .setAudioAttributes(attrs)
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sr)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(bufBytes)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build();

                synchronized (PLAY_LOCK) {
                    if (playGeneration.get() != gen) {
                        track.release();
                        return;
                    }
                    activeTrack = track;
                }
                track.play();
                final AudioTrack playTrack = track;

                for (int i = lastChunkIndex; i < total; i++) {
                    if (playGeneration.get() != gen) break;
                    lastChunkIndex = i;
                    final int chunkOneBased = i + 1;
                    if (callbacks != null) {
                        mainHandler().post(() -> callbacks.onChunkProgress(chunkOneBased, total));
                    }
                    float speed = VoiceSettings.getTtsSpeechRate(appCtx);
                    String chunkText = chunks.get(i);
                    if (chunkText == null || chunkText.trim().isEmpty()) continue;

                    // Synthesize sentence-by-sentence via generateWithConfig (avoids JNI Function1
                    // invoke([F)Ljava/lang/Integer; erasure crash on Java lambdas) while streaming
                    // each sentence immediately into AudioTrack with instant Stop support.
                    List<GenerationConfig> sentenceCfgs = buildSentenceConfigs(tts, voice, chunkText, speed);
                    if (sentenceCfgs != null && !sentenceCfgs.isEmpty()) {
                        for (GenerationConfig scfg : sentenceCfgs) {
                            if (playGeneration.get() != gen) break;
                            GeneratedAudio audio = tts.generateWithConfig("", scfg);
                            if (playGeneration.get() != gen) break;
                            writeAudioToTrack(playTrack, audio, gen);
                        }
                    } else {
                        GeneratedAudio audio = tts.generate(chunkText, voice.defaultSpeakerId, speed);
                        if (playGeneration.get() == gen) {
                            writeAudioToTrack(playTrack, audio, gen);
                        }
                    }
                }
                if (playGeneration.get() == gen) {
                    // Pad brief trailing silence so the final word drains before AudioTrack.release()
                    try {
                        short[] tail = new short[Math.max(2205, sr / 4)];
                        playTrack.write(tail, 0, tail.length);
                    } catch (Throwable ignored) {
                    }
                }
            } catch (Throwable t) {
                Log.e(TAG, "Built-in Sherpa TTS playback error", t);
                if (playGeneration.get() == gen && callbacks != null) {
                    mainHandler().post(() -> callbacks.onError(TtsI18n.tr(
                            "Ошибка офлайн-озвучки: " + t.getMessage(),
                            "Offline TTS error: " + t.getMessage(),
                            "Error de TTS sin conexión: " + t.getMessage())));
                }
            } finally {
                if (track != null) {
                    synchronized (PLAY_LOCK) {
                        if (activeTrack == track) activeTrack = null;
                    }
                    try {
                        track.stop();
                    } catch (Throwable ignored) {
                    }
                    try {
                        track.release();
                    } catch (Throwable ignored) {
                    }
                }
                if (audioManager != null && focusRequest != null && Build.VERSION.SDK_INT >= 26) {
                    try {
                        audioManager.abandonAudioFocusRequest(focusRequest);
                    } catch (Throwable ignored) {
                    }
                }
                if (playGeneration.get() == gen) {
                    speakingFlag.set(false);
                    if (callbacks != null) {
                        mainHandler().post(callbacks::onFinished);
                    }
                }
            }
        });
        return true;
    }

    /** Restarts active built-in playback from the current chunk (used on live speed toggle). */
    public static boolean restartFromCurrentChunk() {
        if (!speakingFlag.get() || lastContext == null || lastChunks.isEmpty()) return false;
        return speakChunks(lastContext, lastChunks, lastChunkIndex, lastCallbacks);
    }

    /** Immediately stops any active built-in synthesis & audio playback. */
    public static void stop() {
        playGeneration.incrementAndGet();
        speakingFlag.set(false);
        stopActiveTrackOnly();
    }

    /** Synthesizes chunks into 16-bit mono WAV files for {@link TtsAudioExporter}. */
    public static void exportChunksToM4aAsync(Context context, List<String> chunks, Runnable onDoneToastError) {
        if (context == null || chunks == null || chunks.isEmpty()) return;
        final Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final VoiceModel voice = resolveActiveVoice(appCtx);
        if (voice == null) {
            if (onDoneToastError != null) mainHandler().post(onDoneToastError);
            return;
        }
        SYNTH_EXEC.execute(() -> {
            List<File> wavFiles = new ArrayList<>();
            try {
                OfflineTts tts = ensureModelLoaded(appCtx, voice);
                if (tts == null) throw new IOException("Model failed to load");
                float speed = VoiceSettings.getTtsSpeechRate(appCtx);
                File tmpDir = new File(appCtx.getCacheDir(), "sherpa_tts_export");
                tmpDir.mkdirs();
                for (int i = 0; i < chunks.size(); i++) {
                    GenerationConfig genCfg = buildGenerationConfig(tts, voice, chunks.get(i), speed);
                    GeneratedAudio audio = genCfg != null
                            ? tts.generateWithConfig("", genCfg)
                            : tts.generate(chunks.get(i), voice.defaultSpeakerId, speed);
                    if (audio == null || audio.getSamples() == null || audio.getSamples().length == 0) continue;
                    File wav = new File(tmpDir, "part_" + System.currentTimeMillis() + "_" + i + ".wav");
                    writePcm16Wav(wav, audio.getSamples(), audio.getSampleRate());
                    wavFiles.add(wav);
                }
                if (wavFiles.isEmpty()) throw new IOException("No audio generated");

                File exportDir = TtsAudioProvider.getExportDir(appCtx);
                File outM4a = new File(exportDir, "gboard_tts_" + System.currentTimeMillis() + ".m4a");
                boolean ok = TtsAudioExporter.encodeWavsToM4a(wavFiles, outM4a);
                final File finalFile = ok ? outM4a : wavFiles.get(0);
                mainHandler().post(() -> TtsAudioExporter.shareAudioFile(appCtx, finalFile));
            } catch (Throwable t) {
                Log.e(TAG, "Built-in TTS export failed", t);
                if (onDoneToastError != null) mainHandler().post(onDoneToastError);
            } finally {
                for (File f : wavFiles) {
                    if (f != null && f.exists()) f.delete();
                }
            }
        });
    }

    /** Synchronous streaming synthesis helper used by {@link TtsSystemService}. */
    static boolean synthesizeForSystemService(
            Context context, String text, float speed, AtomicBoolean cancelled, PcmChunkSink sink) {
        if (context == null || text == null || text.trim().isEmpty() || sink == null) return false;
        VoiceModel voice = resolveActiveVoice(context);
        if (voice == null) return false;
        try {
            OfflineTts tts = ensureModelLoaded(context, voice);
            if (tts == null) return false;
            final int sr = tts.sampleRate() > 0 ? tts.sampleRate() : 22050;
            float clampedSpeed = Math.max(0.5f, Math.min(2.0f, speed));
            List<GenerationConfig> sentenceCfgs = buildSentenceConfigs(tts, voice, text, clampedSpeed);
            if (sentenceCfgs != null && !sentenceCfgs.isEmpty()) {
                for (GenerationConfig scfg : sentenceCfgs) {
                    if (cancelled.get()) return false;
                    GeneratedAudio audio = tts.generateWithConfig("", scfg);
                    if (cancelled.get()) return false;
                    if (audio != null && audio.getSamples() != null && audio.getSamples().length > 0) {
                        byte[] pcmBytes = floatToPcm16LeBytes(audio.getSamples());
                        if (!sink.onPcmBytes(sr, pcmBytes, pcmBytes.length)) {
                            return false;
                        }
                    }
                }
            } else {
                GeneratedAudio audio = tts.generate(text, voice.defaultSpeakerId, clampedSpeed);
                if (!cancelled.get() && audio != null && audio.getSamples() != null && audio.getSamples().length > 0) {
                    byte[] pcmBytes = floatToPcm16LeBytes(audio.getSamples());
                    if (!sink.onPcmBytes(sr, pcmBytes, pcmBytes.length)) {
                        return false;
                    }
                }
            }
            return !cancelled.get();
        } catch (Throwable t) {
            Log.e(TAG, "System TTS synthesis failed", t);
            return false;
        }
    }

    public static void shutdown() {
        stop();
        synchronized (MODEL_LOCK) {
            releaseCachedModelLocked();
        }
    }

    static String resolveEspeakVoice(OfflineTts tts, VoiceModel voice) {
        if (tts != null) {
            try {
                String modelLang = tts.lang();
                if (modelLang != null && !modelLang.trim().isEmpty()) {
                    return modelLang.trim();
                }
            } catch (Throwable ignored) {
            }
        }
        if (voice != null) {
            if ("ru".equals(voice.lang)) return "ru";
            if ("uk".equals(voice.lang)) return "uk";
        }
        return "en-us";
    }

    private static void writeAudioToTrack(AudioTrack track, GeneratedAudio audio, int gen) {
        if (track == null || audio == null) return;
        float[] samples = audio.getSamples();
        if (samples == null || samples.length == 0) return;
        short[] pcm = floatToPcm16(samples);
        int off = 0;
        while (off < pcm.length && playGeneration.get() == gen) {
            int n = Math.min(2205, pcm.length - off);
            try {
                int written = track.write(pcm, off, n);
                if (written <= 0) break;
                off += written;
            } catch (Throwable ignored) {
                break;
            }
        }
    }

    private static List<GenerationConfig> buildSentenceConfigs(
            OfflineTts tts, VoiceModel voice, String text, float speed) {
        String espeakDir = cachedEspeakDataDir;
        if (espeakDir == null || espeakDir.isEmpty()) return null;
        String espeakVoice = resolveEspeakVoice(tts, voice);
        int[][] codepoints = EspeakPhonemizer.phonemizeToCodepoints(espeakDir, espeakVoice, text);
        if (codepoints == null || codepoints.length == 0) return null;
        float clampedSpeed = Math.max(0.5f, Math.min(2.5f, speed));
        int sid = voice != null ? voice.defaultSpeakerId : 0;
        List<GenerationConfig> list = new ArrayList<>(codepoints.length);
        for (int[] sent : codepoints) {
            if (sent == null || sent.length == 0) continue;
            GenerationConfig cfg = new GenerationConfig();
            cfg.setSid(sid);
            cfg.setSpeed(clampedSpeed);
            cfg.setSilenceScale(0.2f);
            cfg.setPhonemeCodepoints(new int[][]{sent});
            list.add(cfg);
        }
        return list.isEmpty() ? null : list;
    }

    private static GenerationConfig buildGenerationConfig(
            OfflineTts tts, VoiceModel voice, String text, float speed) {
        String espeakDir = cachedEspeakDataDir;
        if (espeakDir == null || espeakDir.isEmpty()) return null;
        String espeakVoice = resolveEspeakVoice(tts, voice);
        int[][] codepoints = EspeakPhonemizer.phonemizeToCodepoints(espeakDir, espeakVoice, text);
        if (codepoints == null || codepoints.length == 0) return null;
        GenerationConfig cfg = new GenerationConfig();
        cfg.setSid(voice != null ? voice.defaultSpeakerId : 0);
        cfg.setSpeed(Math.max(0.5f, Math.min(2.5f, speed)));
        cfg.setSilenceScale(0.2f);
        cfg.setPhonemeCodepoints(codepoints);
        return cfg;
    }

    private static OfflineTts ensureModelLoaded(Context context, VoiceModel voice) {
        File dir = findInstalledVoiceDir(context, voice.id);
        if (dir == null) return null;
        File onnx = findOnnxFile(dir);
        File tokens = new File(dir, "tokens.txt");
        if (onnx == null || !tokens.isFile()) return null;
        File dataDir = new File(dir, "espeak-ng-data");
        String dataDirPath = dataDir.isDirectory() ? dataDir.getAbsolutePath() : "";

        synchronized (MODEL_LOCK) {
            if (cachedTts != null
                    && voice.id.equals(cachedVoiceId)
                    && onnx.getAbsolutePath().equals(cachedModelPath)) {
                return cachedTts;
            }
            releaseCachedModelLocked();

            OfflineTtsVitsModelConfig vits = new OfflineTtsVitsModelConfig();
            vits.setModel(onnx.getAbsolutePath());
            vits.setTokens(tokens.getAbsolutePath());
            vits.setDataDir("");
            vits.setLexicon("");
            vits.setDictDir("");
            vits.setNoiseScale(0.667f);
            vits.setNoiseScaleW(0.8f);
            vits.setLengthScale(1.0f);

            OfflineTtsModelConfig modelCfg = new OfflineTtsModelConfig();
            modelCfg.setVits(vits);
            modelCfg.setNumThreads(Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2)));
            modelCfg.setDebug(false);
            modelCfg.setProvider("cpu");

            OfflineTtsConfig cfg = new OfflineTtsConfig();
            cfg.setModel(modelCfg);
            cfg.setMaxNumSentences(1);
            cfg.setSilenceScale(0.2f);

            try {
                cachedTts = new OfflineTts(null, cfg);
            } catch (Throwable t) {
                String msg = t.getMessage() != null ? t.getMessage() : "";
                if (msg.contains("float16")) {
                    // Clean up legacy FP16 Piper model incompatible with ORT 1.28+ so user can re-download INT8
                    deleteRecursive(dir);
                    throw new RuntimeException(TtsI18n.tr(
                            "Старая FP16-модель несовместима — нажмите «Скачать» ещё раз (~20 МБ)",
                            "Legacy FP16 voice model is incompatible — tap Download again (~20 MB)",
                            "Modelo FP16 antiguo incompatible — pulsa Descargar de nuevo (~20 MB)"), t);
                }
                throw t;
            }
            cachedVoiceId = voice.id;
            cachedModelPath = onnx.getAbsolutePath();
            cachedEspeakDataDir = dataDirPath;
            return cachedTts;
        }
    }

    private static void releaseCachedModelLocked() {
        if (cachedTts != null) {
            try {
                cachedTts.release();
            } catch (Throwable ignored) {
            }
            cachedTts = null;
            cachedVoiceId = null;
            cachedModelPath = null;
            cachedEspeakDataDir = null;
        }
    }

    private static void stopActiveTrackOnly() {
        AudioTrack t;
        synchronized (PLAY_LOCK) {
            t = activeTrack;
        }
        if (t != null) {
            try {
                t.pause();
                t.flush();
            } catch (Throwable ignored) {
            }
        }
    }

    static short[] floatToPcm16(float[] samples) {
        short[] out = new short[samples.length];
        for (int i = 0; i < samples.length; i++) {
            float v = Math.max(-1.0f, Math.min(1.0f, samples[i]));
            out[i] = (short) Math.round(v * 32767f);
        }
        return out;
    }

    static byte[] floatToPcm16LeBytes(float[] samples) {
        byte[] out = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {
            float v = Math.max(-1.0f, Math.min(1.0f, samples[i]));
            int s = Math.round(v * 32767f);
            out[i * 2] = (byte) (s & 0xFF);
            out[i * 2 + 1] = (byte) ((s >> 8) & 0xFF);
        }
        return out;
    }

    static void writePcm16Wav(File file, float[] samples, int sampleRate) throws IOException {
        byte[] pcm = floatToPcm16LeBytes(samples);
        int dataLen = pcm.length;
        int sr = sampleRate > 0 ? sampleRate : 22050;
        int byteRate = sr * 2;
        byte[] hdr = new byte[44];
        hdr[0] = 'R'; hdr[1] = 'I'; hdr[2] = 'F'; hdr[3] = 'F';
        putLeInt(hdr, 4, 36 + dataLen);
        hdr[8] = 'W'; hdr[9] = 'A'; hdr[10] = 'V'; hdr[11] = 'E';
        hdr[12] = 'f'; hdr[13] = 'm'; hdr[14] = 't'; hdr[15] = ' ';
        putLeInt(hdr, 16, 16);
        putLeShort(hdr, 20, 1); // PCM
        putLeShort(hdr, 22, 1); // mono
        putLeInt(hdr, 24, sr);
        putLeInt(hdr, 28, byteRate);
        putLeShort(hdr, 32, 2); // blockAlign
        putLeShort(hdr, 34, 16); // bitsPerSample
        hdr[36] = 'd'; hdr[37] = 'a'; hdr[38] = 't'; hdr[39] = 'a';
        putLeInt(hdr, 40, dataLen);
        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(file), 32768)) {
            bos.write(hdr);
            bos.write(pcm);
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

    private static void postProgress(DownloadListener l, String text) {
        if (l != null) mainHandler().post(() -> l.onProgress(text));
    }

    private static void postFinish(DownloadListener l, boolean ok, String msg) {
        if (l != null) mainHandler().post(() -> l.onFinished(ok, msg));
    }

    private static void deleteRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        f.delete();
    }

    private static void copyRecursive(File src, File dst) throws IOException {
        if (src.isDirectory()) {
            if (!dst.exists() && !dst.mkdirs()) throw new IOException("mkdir failed: " + dst);
            File[] children = src.listFiles();
            if (children != null) {
                for (File c : children) copyRecursive(c, new File(dst, c.getName()));
            }
        } else {
            byte[] buf = new byte[16384];
            try (InputStream in = new java.io.FileInputStream(src);
                 BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(dst), 16384)) {
                int r;
                while ((r = in.read(buf)) >= 0) out.write(buf, 0, r);
            }
        }
    }
}
