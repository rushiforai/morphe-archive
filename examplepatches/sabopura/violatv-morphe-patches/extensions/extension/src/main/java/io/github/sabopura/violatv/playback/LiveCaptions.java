package io.github.sabopura.violatv.playback;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioTrack;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

import io.github.sabopura.violatv.ads.StreamAds;
import io.github.sabopura.violatv.chat.Translators;
import io.github.sabopura.violatv.core.ByIdentity;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.ScreenDialogs;
import io.github.sabopura.violatv.core.Settings;

/**
 * Live captions, translation, and "Transcribe last 30s" recap built directly into ViolaTV.
 * Supports on-device Cohere Transcribe 2.0 Nano (in an isolated :asr process with Silero VAD v6.2)
 * as well as Deepgram Nova-3 and OpenAI cloud speech recognition, paired with ViolaTV's existing
 * [Translators] backends and a 2-tier rolling [CaptionLayer].
 *
 * Automatically pauses ASR when the screen turns off or the window is hidden, and applies a built-in
 * zero-toggle Thermal Guard on Android 10+. When switched off, only the renderer's identity and
 * audio session are retained weakly for enabling captions during playback (gate G6).
 */
public final class LiveCaptions {
    private static final int FEATURE = Features.PLAYBACK_LIVE_CAPTIONS;
    static final String STYLE_BOTH = "both", STYLE_TRANSLATED = "translated", STYLE_ORIGINAL = "original";
    static final String SVC_DEVICE = "device";
    static final int MAX_CACHE = 200;
    static final long MIN_BACKOFF_MS = 5_000L;
    static final long MAX_BACKOFF_MS = 120_000L;

    static final int THERMAL_MODERATE = 2;
    static final int THERMAL_SEVERE = 3;
    static final int THERMAL_CRITICAL = 4;

    interface TranslationBackend {
        Translators.Answer translate(Context context, String text, String from, String target, String service, String key) throws IOException;
    }

    static final class AudioSpec {
        final int sessionId;
        int sampleRate;
        int channels;
        WeakReference<AudioTrack> pending;

        AudioSpec(AudioTrack track, int sessionId) {
            this.sessionId = sessionId;
            if (on()) readFormat(track);
            else pending = new WeakReference<>(track);
        }

        void readFormat(AudioTrack track) {
            sampleRate = track.getSampleRate();
            channels = track.getChannelCount();
            pending = null;
        }
    }

    static final Map<String, Translators.Answer> CACHE = Collections.synchronizedMap(
            new LinkedHashMap<String, Translators.Answer>(32, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Translators.Answer> eldest) {
                    return size() > MAX_CACHE;
                }
            });

    private static final ByIdentity<AudioSpec> RENDERER_SPECS = new ByIdentity<>();
    private static final PcmResampler RESAMPLER = new PcmResampler();
    static final AtomicInteger generation = new AtomicInteger();

    static final String PREFS = "violatv_captions";
    static final String KEY_MENU_OFF = "menu_off";

    static int sdk = Build.VERSION.SDK_INT;
    static volatile boolean active;
    static volatile int activeSessionId;
    static volatile boolean menuOff;
    static volatile boolean menuOffLoaded;
    static volatile int sessionTranslationOverride;
    static volatile boolean thermalPaused;
    static volatile boolean thermalThrottled;

    static volatile CaptionLayer layer;
    static volatile AsrClient client;
    private static volatile String lastAsrService = "";
    private static volatile String lastModelKey = "";
    private static volatile long lastModelModified;
    private static volatile boolean recognitionFailed;
    private static volatile int lastThreads = 4;
    private static volatile String lastApiKey = "";
    private static volatile String lastLang = "";
    private static volatile boolean lastClean = true;
    private static volatile boolean lastPartials = false;
    private static volatile long lastSeq;
    private static volatile long displayedSeq;
    private static volatile boolean recapPending;
    private static volatile WeakReference<AlertDialog> recapDialog = new WeakReference<>(null);
    static volatile long retryAfter;
    static volatile long backoffMs = MIN_BACKOFF_MS;

    static final Executor OWN = pool();
    static Executor worker = OWN;
    static Consumer<Runnable> main = work -> new Handler(Looper.getMainLooper()).post(work);
    static LongSupplier clock = SystemClock::elapsedRealtime;
    static TranslationBackend backend = Translators::caption;
    static Predicate<Context> online = ctx -> ctx == null || Retry.online(ctx);
    static BiFunction<Context, String, String[]> detector = Translators::detect;
    static Supplier<String> phoneLang = Translators::phoneLanguage;
    static Predicate<Context> screenInteractive = LiveCaptions::isScreenInteractive;
    static ToIntFunction<Context> thermalStatus = LiveCaptions::readThermalStatus;

    private LiveCaptions() {
    }

    private static Executor pool() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(1, 1, 30L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(8), work -> {
            Thread thread = new Thread(work, "ViolaTV captions-translate");
            thread.setDaemon(true);
            return thread;
        });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    public static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    static boolean isViewerWatching(View shown) {
        return shown != null
                && shown.isAttachedToWindow()
                && shown.getWindowVisibility() == View.VISIBLE
                && shown.isShown()
                && screenInteractive.test(shown.getContext());
    }

    static boolean isScreenInteractive(Context context) {
        if (context == null) return false;
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return pm == null || pm.isInteractive();
    }

    @TargetApi(Build.VERSION_CODES.Q)
    static int readThermalStatus(Context context) {
        if (context == null || sdk < Build.VERSION_CODES.Q) return 0;
        PowerManager pm = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        return pm == null ? 0 : pm.getCurrentThermalStatus();
    }

    static boolean isMenuOff(Context context) {
        if (!menuOffLoaded && context != null) {
            SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            if (sp != null) {
                menuOff = sp.getBoolean(KEY_MENU_OFF, false);
                menuOffLoaded = true;
            }
        }
        int override = ChannelMemory.captionsOverride(context);
        if (override != ChannelMemory.UNSET) return override == ChannelMemory.OFF;
        return menuOff;
    }

    static void setMenuOff(Context context, boolean off) {
        menuOff = off;
        menuOffLoaded = true;
        if (context == null) return;
        SharedPreferences sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (sp != null) sp.edit().putBoolean(KEY_MENU_OFF, off).apply();
    }

    static boolean menuOffNow() {
        View shown = OnScreen.view();
        return isMenuOff(shown == null ? null : shown.getContext());
    }

    static boolean captionsActive() {
        return on() && !menuOffNow();
    }

    /** Called when the viewer explicitly turns Live captions on in ViolaTV Settings. */
    public static void resumeFromSettings(Context context) {
        setMenuOff(context, false);
        recognitionFailed = false;
        sessionTranslationOverride = 0;
    }

    // ---- AudioTrackRenderer hooks ----

    public static int onTrackSession(Object renderer, AudioTrack track) {
        int sid = 0;
        boolean called = false;
        try {
            sid = track.getAudioSessionId();
            called = true;
            if (renderer != null) RENDERER_SPECS.put(renderer, new AudioSpec(track, sid));
        } catch (Throwable error) {
            if (!called) throw error;
            Guard.failed(FEATURE, error);
            left();
        }
        return sid;
    }

    private static boolean owns(AudioSpec spec) {
        if (spec == null || spec.sessionId <= 0) return false;
        // A gap between two views is not permission to transcribe an unrelated preloading player.
        return resolveTargetSessionId() == spec.sessionId;
    }

    public static boolean onRender(Object renderer, ByteBuffer buffer, int size, long timeUs) {
        try {
            if (!active || !on()) return false;
            int gen = generation.get();
            if (renderer == null || buffer == null || size <= 0) return false;
            if (StreamAds.covering() && StreamAds.covering(OnScreen.media(OnScreen.presenter()))) return false;
            AudioSpec spec = RENDERER_SPECS.get(renderer);
            if (!owns(spec)) return false;
            if (spec.pending != null) {
                AudioTrack track = spec.pending.get();
                if (track == null) return false;
                spec.readFormat(track);
            }
            synchronized (RESAMPLER) {
                AsrClient c = client;
                if (!active || gen != generation.get() || c == null || !c.isSessionOpen()) return false;
                byte[] pcm16k = RESAMPLER.resample(buffer, size, spec.sampleRate, spec.channels);
                if (pcm16k != null) c.offerPcm(pcm16k);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            left();
        }
        return false;
    }

    public static boolean onFlush(Object renderer) {
        try {
            if (!active || !on() || !owns(RENDERER_SPECS.get(renderer))) return false;
            resetStream();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            left();
        }
        return false;
    }

    public static boolean onRelease(Object renderer) {
        try {
            AudioSpec spec = RENDERER_SPECS.get(renderer);
            RENDERER_SPECS.remove(renderer);
            if (active && on() && owns(spec)) {
                activeSessionId = 0;
                resetStream();
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            left();
        }
        return false;
    }

    static int resolveTargetSessionId() {
        Object presenter = OnScreen.presenter();
        if (presenter == null) return -1;
        int sid = activeSessionId;
        if (sid > 0) return sid;
        Object media = OnScreen.media(presenter);
        if (media != null) {
            int resolved = sessionOfPlayer(media);
            if (resolved > 0) {
                activeSessionId = resolved;
                return resolved;
            }
        }
        return -1;
    }

    // ---- OnScreen player lifecycle ----

    static void attached(View player, ViewGroup theatre) {
        try {
            if (Guard.failed(FEATURE)) return;
            syncStreamKey(OnScreen.presenter(), player);
            activeSessionId = 0;
            resolveTargetSessionId();
            CaptionLayer old = layer;
            layer = new CaptionLayer(player, theatre);
            if (old != null) old.leave();
            thermalPaused = false;
            thermalThrottled = false;
            if (on() && !isMenuOff(player.getContext()) && isViewerWatching(player)) ensureStarted(player.getContext());
            else pauseSession();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            left();
        }
    }

    private static void syncStreamKey(Object presenter, View player) {
        if (CaptionHistorySheet.onStreamAttached(streamHistoryKey(presenter, player), clock.getAsLong())) {
            activeSessionId = 0;
            if (active) pauseSession();
            CACHE.clear();
        }
    }

    private static String streamHistoryKey(Object presenter, View player) {
        if (presenter != null) {
            if (PlayerEvents.applied(Features.PLAYBACK_CHANNEL_MEMORY)) {
                String video = ChannelMemory.videoId(presenter);
                if (video != null && !video.isEmpty()) return "vod:" + video;
                String ch = ChannelMemory.channelOf(presenter);
                if (ch != null) return "ch:" + ch;
            }
            return "pr:" + System.identityHashCode(presenter);
        }
        return "vw:" + System.identityHashCode(player);
    }

    static void tick(Object presenter, View shown) {
        try {
            if (shown != null && on()) syncStreamKey(presenter, shown);
            if (shown == null || !on() || isMenuOff(shown.getContext()) || !isViewerWatching(shown)) {
                pauseSession();
                return;
            }
            Object media = OnScreen.media(presenter);
            activeSessionId = media == null ? 0 : sessionOfPlayer(media);
            ensureStarted(shown.getContext());
            CaptionLayer l = layer;
            if (l != null) l.refreshLook();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            left();
        }
    }

    private static int resetRecognition() {
        synchronized (RESAMPLER) {
            int gen = generation.incrementAndGet();
            CaptionHistorySheet.cancelPending();
            lastSeq = 0;
            displayedSeq = 0;
            recapPending = false;
            RESAMPLER.reset();
            return gen;
        }
    }

    private static void resetStream() {
        int gen = resetRecognition();
        AsrClient c = client;
        if (c != null && c.isSessionOpen()) {
            if (recognitionFailed) c.stopSession();
            else c.resetStream(gen);
        }
    }

    static void clearCaptionBuffers() {
        resetStream();
        CACHE.clear();
        clearDisplay();
    }

    private static void clearDisplay() {
        dismissRecap();
        CaptionLayer l = layer;
        if (l != null) l.clearText();
    }

    private static void pauseSession() {
        if (active || client != null && client.isSessionOpen()) stopRecognition();
        thermalThrottled = false;
        clearDisplay();
    }

    private static void stopRecognition() {
        active = false;
        AsrClient c = client;
        if (c != null) c.stopSession();
        resetRecognition();
    }

    static void left() {
        active = false;
        activeSessionId = 0;
        lastAsrService = "";
        lastApiKey = "";
        recognitionFailed = false;
        sessionTranslationOverride = 0;
        thermalPaused = false;
        thermalThrottled = false;
        AsrClient c = client;
        client = null;
        resetRecognition();
        CACHE.clear();
        AlertDialog old = recapDialog.get();
        recapDialog.clear();
        CaptionLayer l = layer;
        layer = null;
        // A renderer hook may fail on MediaSink.audio. Release only the views of this session.
        try {
            if (c != null) c.release();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        try {
            CaptionHistorySheet.clear();
            if (old != null || l != null) main.accept(() -> {
                try {
                    if (old != null) old.dismiss();
                    if (l != null) l.leave();
                } catch (Throwable error) {
                    Guard.failed(FEATURE, error);
                }
            });
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private static void ensureStarted(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        String svc = asrService();
        String lang = speechLanguage();
        boolean clean = cleanStyle();
        int thermal = thermalStatus.applyAsInt(app);

        if (AsrClient.SVC_LOCAL.equals(svc)) {
            if (thermal >= THERMAL_CRITICAL) {
                if (!thermalPaused) {
                    thermalPaused = true;
                    pauseSession();
                    CaptionLayer l = layer;
                    if (l != null) {
                        l.showHint(Notice.text(
                                "Paused captions to let phone cool down",
                                "本体の発熱を抑えるため自動字幕を一時停止しました"));
                    }
                }
                return;
            }
            if (thermalPaused) {
                if (thermal > THERMAL_MODERATE) return;
                thermalPaused = false;
            }
            if (thermal >= THERMAL_SEVERE) {
                thermalThrottled = true;
            } else if (thermal < THERMAL_MODERATE) {
                thermalThrottled = false;
            }
        } else {
            thermalPaused = false;
            thermalThrottled = false;
        }

        boolean partials = thermal < THERMAL_MODERATE && emitPartials();

        AsrClient c = client;
        if (c == null) {
            c = new AsrClient(generation, LISTENER);
            client = c;
        }

        if (AsrClient.SVC_LOCAL.equals(svc)) {
            File modelFile = AsrModels.resolveActive(app, preferredModelId());
            int threads = thermalThrottled ? Math.min(2, threadCount()) : threadCount();
            lastApiKey = "";
            if (modelFile == null) {
                if (active || c.isSessionOpen()) pauseSession();
                CaptionLayer l = layer;
                if (l != null && !lastAsrService.equals("missing_model")) {
                    lastAsrService = "missing_model";
                    l.showHint(Notice.text(
                            "Download speech model in ViolaTV Settings",
                            "ViolaTV の設定から音声認識モデルをダウンロードしてください"));
                }
                return;
            }
            String modelKey = modelFile.getAbsolutePath();
            boolean needRestart = !AsrClient.SVC_LOCAL.equals(lastAsrService)
                    || !modelKey.equals(lastModelKey)
                    || recognitionFailed && modelFile.lastModified() != lastModelModified
                    || threads != lastThreads;
            if (recognitionFailed && !needRestart) return;
            AsrModels.ensureVadAsync(app);
            if (needRestart || !c.isConnected() || !c.isSessionOpen()) {
                active = false;
                resetRecognition();
                recognitionFailed = false;
                lastAsrService = AsrClient.SVC_LOCAL;
                lastModelKey = modelKey;
                lastModelModified = modelFile.lastModified();
                lastThreads = threads;
                lastLang = lang;
                lastClean = clean;
                lastPartials = partials;
                if (needRestart || !c.isConnected()) c.bindLocal(app);
                if (c.isConnected()) {
                    active = c.startLocalSession(modelFile, threads, lang, clean, partials);
                }
            } else if (!lang.equals(lastLang) || clean != lastClean || partials != lastPartials) {
                if (!lang.equals(lastLang)) {
                    c.resetStream(resetRecognition());
                }
                lastLang = lang;
                lastClean = clean;
                lastPartials = partials;
                c.updateConfig(lang, clean, partials);
            }
        } else {
            String key = AsrClient.SVC_DEEPGRAM.equals(svc) ? deepgramKey() : openAiKey();
            if (key.isEmpty()) {
                if (active || c.isSessionOpen()) pauseSession();
                lastApiKey = "";
                CaptionLayer l = layer;
                if (l != null && !lastAsrService.equals("missing_key:" + svc)) {
                    lastAsrService = "missing_key:" + svc;
                    l.showHint(Notice.text(
                            "Enter your API key in ViolaTV Settings",
                            "ViolaTV の設定で API キーを入力してください"));
                }
                return;
            }
            boolean changed = !svc.equals(lastAsrService) || !key.equals(lastApiKey);
            if (recognitionFailed && !changed) return;
            if (changed || !c.isSessionOpen()) {
                active = false;
                resetRecognition();
                recognitionFailed = false;
                lastAsrService = svc;
                lastApiKey = key;
                lastLang = lang;
                active = c.startCloud(svc, key, lang);
            } else if (!lang.equals(lastLang)) {
                resetRecognition();
                lastLang = lang;
                c.updateConfig(lang, clean, partials);
            }
        }
    }

    static final AsrClient.Listener LISTENER = new AsrClient.Listener() {
        @Override
        public void onConnected() {
            main.accept(() -> {
                if (!on() || menuOffNow()) return;
                View shown = OnScreen.view();
                if (shown != null && !isViewerWatching(shown)) return;
                CaptionLayer l = layer;
                if (l != null) ensureStarted(l.appContext());
            });
        }

        @Override
        public void onDisconnected() {
            active = false;
            resetRecognition();
        }

        @Override
        public void onStateChanged(int gen, int state, String detail) {
            if (terminal(state)) {
                // A seek or a history clear can retire the queued notice before the main thread sees it.
                synchronized (RESAMPLER) {
                    if (generation.get() != gen) return;
                    recognitionFailed = true;
                    active = false;
                }
            }
            main.accept(() -> {
                if (generation.get() == gen) handleStateChanged(state, detail);
            });
        }

        @Override
        public void onCaption(int gen, String text, boolean isFinal, long seq) {
            if (active) handleCaption(gen, text, isFinal, seq);
        }

        @Override
        public void onRecapResult(int gen, String text, long durationMs, String error) {
            if (active && recapPending) handleRecap(gen, text, durationMs, error);
        }
    };

    private static boolean terminal(int state) {
        return state == LocalAsrService.STATE_ERROR || state == LocalAsrService.STATE_NO_MODEL;
    }

    static void handleStateChanged(int state, String detail) {
        if (terminal(state)) {
            stopRecognition();
            clearDisplay();
        }
        CaptionLayer l = layer;
        if (l == null || !on() || menuOffNow()) return;
        if (state == LocalAsrService.STATE_NO_MODEL) {
            l.showHint(Notice.text(
                    "Download speech model in ViolaTV Settings",
                    "ViolaTV の設定から音声認識モデルをダウンロードしてください"));
        } else if (state == LocalAsrService.STATE_LOADING) {
            l.showHint(Notice.text("Loading speech model…", "音声認識モデルを読み込み中…"));
        } else if (state == LocalAsrService.STATE_ERROR) {
            if ("API_KEY_MISSING".equals(detail) || "AUTH_ERROR".equals(detail)) {
                l.showHint(Notice.text(
                        "Check your speech API key in Settings",
                        "設定の音声認識 API キーを確認してください"));
            } else {
                l.showHint(Notice.text("Speech recognition error", "音声認識でエラーが起きました"));
            }
        }
    }

    static void handleCaption(int gen, String text, boolean isFinal, long seq) {
        CaptionLayer l = layer;
        if (l == null || !captionsActive() || text == null || text.trim().isEmpty()) return;
        String original = text.trim();
        String style = displayStyle();
        if (!isFinal && !STYLE_ORIGINAL.equals(style)) return;
        CaptionHistorySheet.Entry slot;
        synchronized (RESAMPLER) {
            if (gen != generation.get() || seq < lastSeq) return;
            lastSeq = seq;
            slot = isFinal ? CaptionHistorySheet.reserve(clock.getAsLong()) : null;
        }
        if (!isFinal) {
            main.accept(() -> {
                if (gen == generation.get() && seq == lastSeq && captionsActive() && layer != null) {
                    displayedSeq = seq;
                    layer.showProvisional(original);
                }
            });
            return;
        }

        translate(l.appContext(), original, style, gen, translated -> {
            if (!captionsActive()) return;
            String primary = translated == null ? original : translated;
            String secondary = translated != null && STYLE_BOTH.equals(style) ? original : "";
            if (CaptionHistorySheet.record(slot, primary, secondary) && seq >= displayedSeq && layer != null) {
                displayedSeq = seq;
                layer.pushFinal(primary, secondary);
            }
        });
    }

    private static void translate(Context app, String original, String style, int gen, Consumer<String> display) {
        Consumer<Translators.Answer> deliver = answer -> main.accept(() -> {
            if (gen != generation.get()) return;
            boolean translated = answer != null && answer.state == Translators.DONE
                    && answer.text != null && !answer.text.isEmpty();
            display.accept(translated ? answer.text : null);
        });
        if (STYLE_ORIGINAL.equals(style)) {
            deliver.accept(null);
            return;
        }
        String target = targetLanguage();
        String service = translationService();
        String[] detected = detector.apply(app, original);
        String from = detected == null ? null : detected[0];
        if (from != null && languagesMatch(from, target)) {
            deliver.accept(null);
            return;
        }
        String key = service + ':' + from + ':' + target + ':' + original;
        Translators.Answer cached = CACHE.get(key);
        if (cached != null || clock.getAsLong() < retryAfter || (!SVC_DEVICE.equals(service) && !online.test(app))) {
            deliver.accept(cached);
            return;
        }

        String apiKey = deepLKey();
        try {
            worker.execute(() -> {
                if (generation.get() != gen) return;
                Translators.Answer answer = on() ? translateOnce(app, original, from, target, service, apiKey, key, gen) : null;
                if (generation.get() == gen) deliver.accept(answer);
            });
        } catch (RejectedExecutionException full) {
            deliver.accept(null);
        }
    }

    private static Translators.Answer translateOnce(Context app, String text, String from, String target,
                                                    String service, String apiKey, String cacheKey, int gen) {
        Translators.Answer cached = CACHE.get(cacheKey);
        if (cached != null) return cached;
        try {
            Translators.Answer ans = backend.translate(app, text, from, target, service, apiKey);
            if (ans != null && (ans.state == Translators.DONE || ans.state == Translators.SAME)) {
                synchronized (CACHE) {
                    if (generation.get() != gen) return null;
                    backoffMs = MIN_BACKOFF_MS;
                    CACHE.put(cacheKey, ans);
                }
            } else if (ans != null && (ans.state == Translators.OUT || ans.state == Translators.BAD_KEY)) {
                tripBackoff(gen);
            }
            return ans;
        } catch (Throwable unavailable) {
            // A device translation service can die mid-request. Keep the recognized words.
            tripBackoff(gen);
            return null;
        }
    }

    private static void tripBackoff(int gen) {
        if (gen != generation.get()) return;
        retryAfter = clock.getAsLong() + backoffMs;
        backoffMs = Math.min(MAX_BACKOFF_MS, backoffMs * 2L);
    }

    // ---- Player gear menu rows & 30s recap dialog ----

    static String menuToggleLabel() {
        return menuOffNow()
                ? Notice.text("Live captions: Off", "自動字幕：オフ")
                : Notice.text("Live captions: On", "自動字幕：オン");
    }

    static void toggleFromMenu() {
        try {
            View shown = OnScreen.view();
            if (shown == null) return;
            Context ctx = shown.getContext();
            boolean nextOff = !isMenuOff(ctx);
            if (!ChannelMemory.rememberCaptions(ctx, !nextOff)) {
                setMenuOff(ctx, nextOff);
            }
            if (nextOff) {
                thermalPaused = false;
                pauseSession();
            } else {
                recognitionFailed = false;
                if (isViewerWatching(shown)) ensureStarted(ctx);
            }
            PlayerMenu.refresh();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            left();
        }
    }

    static void toggleTranslationFromMenu() {
        try {
            View shown = OnScreen.view();
            if (shown == null) return;
            Context ctx = shown.getContext();
            boolean nextOn = !isTranslating(ctx);
            if (!ChannelMemory.rememberTranslation(ctx, nextOn)) {
                sessionTranslationOverride = nextOn ? ChannelMemory.ON : ChannelMemory.OFF;
            }
            if (on() && !isMenuOff(ctx) && isViewerWatching(shown)) {
                ensureStarted(ctx);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            left();
        }
    }

    static String menuHistoryLabel() {
        return Notice.text("Caption history", "字幕の履歴");
    }

    static String modeSummary(Context context) {
        String svc = asrService();
        String engine = AsrClient.SVC_DEEPGRAM.equals(svc) ? "Deepgram"
                : AsrClient.SVC_OPENAI.equals(svc) ? "OpenAI"
                : Notice.text("On-device", "端末内");
        String rawLang = speechLanguage();
        String spoken = "auto".equals(rawLang)
                ? Notice.text("Auto", "自動")
                : rawLang.toUpperCase(Locale.ROOT);
        if (!isTranslating(context)) return engine + " · " + spoken;
        return engine + " · " + spoken + " → " + targetLanguage().toUpperCase(Locale.ROOT);
    }

    static String menuRecapLabel() {
        return Notice.text("Transcribe last 30s", "直前 30 秒を文字起こし");
    }

    static void requestRecapFromMenu() {
        try {
            View shown = OnScreen.view();
            if (shown == null || !captionsActive() || recapPending) return;
            Context ctx = shown.getContext();
            AsrClient c = client;
            if (c == null || !c.isSessionOpen()) {
                Notice.show(ctx, "Captions are not active yet", "まだ音声を受け取っていません");
                return;
            }
            recapPending = true;
            if (c.requestRecap30s()) {
                Notice.show(ctx, "Transcribing last 30s…", "直前 30 秒を文字起こし中…");
            } else {
                recapPending = false;
                Notice.show(ctx, "Could not start 30s recap", "文字起こしを開始できませんでした");
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            left();
        }
    }

    static void handleRecap(int gen, String text, long durationMs, String error) {
        if (gen != generation.get()) return;
        if (text == null || text.trim().isEmpty()) {
            main.accept(() -> {
                if (gen != generation.get()) return;
                recapPending = false;
                View shown = OnScreen.view();
                if (shown == null || !captionsActive()) return;
                Context ctx = shown.getContext();
                if ("NO_AUDIO".equals(error)) {
                    Notice.show(ctx, "No recent audio buffered yet", "まだ直前の音声が溜まっていません");
                } else if ("HTTP_401".equals(error) || "HTTP_403".equals(error) || "AUTH_ERROR".equals(error)) {
                    Notice.show(ctx, "Check your speech API key in Settings", "設定の音声認識 API キーを確認してください");
                } else if ("HTTP_429".equals(error)) {
                    Notice.show(ctx, "Speech API limit reached. Try again later.", "音声認識の利用上限に達しました。しばらくしてからお試しください");
                } else if ("NETWORK".equals(error)) {
                    Notice.show(ctx, "Could not connect to the speech service", "音声認識サービスに接続できませんでした");
                } else if (error == null || error.isEmpty()) {
                    Notice.show(ctx, "No speech detected in the last 30s", "直前 30 秒に話し声が見つかりませんでした");
                } else {
                    Notice.show(ctx, "Could not transcribe the last 30s", "直前 30 秒の文字起こしに失敗しました");
                }
            });
            return;
        }
        String original = text.trim();
        View shown = OnScreen.view();
        Context app = shown == null ? null : shown.getContext().getApplicationContext();
        translate(app, original, displayStyle(), gen, translated -> {
            recapPending = false;
            if (captionsActive()) showRecapDialog(original, translated, durationMs);
        });
    }

    private static void dismissRecap() {
        AlertDialog previous = recapDialog.get();
        recapDialog.clear();
        if (previous != null) previous.dismiss();
    }

    static void showRecapDialog(String original, String translated, long durationMs) {
        View shown = OnScreen.view();
        if (shown == null) return;
        Activity activity = Landscape.activityOf(shown.getContext());
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        dismissRecap();
        int sec = Math.max(1, Math.round(durationMs / 1000f));
        String title = Notice.text("Last " + sec + "s transcript", "直前 " + sec + " 秒の文字起こし");
        String body = translated != null && !translated.isEmpty()
                ? translated + "\n\n" + original
                : original;
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(body)
                .setPositiveButton(Notice.text("Copy", "コピー"), (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("ViolaTV transcript", body));
                    Notice.show(activity, "Copied", "コピーしました");
                })
                .setNegativeButton(Notice.text("Close", "閉じる"), null)
                .create();
        dialog.show();
        ScreenDialogs.keep(dialog, FEATURE);
        recapDialog = new WeakReference<>(dialog);
    }

    // ---- Settings screen status & in-settings model manager ----

    public static void status(Context context, boolean japanese, TextView out, TextView actionButton) {
        String svc = asrService();
        if (!AsrClient.SVC_LOCAL.equals(svc)) {
            String key = AsrClient.SVC_DEEPGRAM.equals(svc) ? deepgramKey() : openAiKey();
            if (actionButton != null) actionButton.setVisibility(View.GONE);
            if (key.isEmpty()) {
                out.setText(japanese
                        ? (AsrClient.SVC_DEEPGRAM.equals(svc)
                            ? "Deepgram の API キーを入力してください（クレカ不要で $200 無料枠あり）。"
                            : "OpenAI の API キーを入力してください。")
                        : (AsrClient.SVC_DEEPGRAM.equals(svc)
                            ? "Enter your Deepgram API key ($200 free credit available without a card)."
                            : "Enter your OpenAI API key."));
            } else {
                out.setText(japanese
                        ? (AsrClient.SVC_DEEPGRAM.equals(svc)
                            ? "準備完了：Deepgram Nova-3（リアルタイム認識・キー設定済み）"
                            : "準備完了：OpenAI gpt-4o-mini-transcribe（キー設定済み）")
                        : (AsrClient.SVC_DEEPGRAM.equals(svc)
                            ? "Ready: Deepgram Nova-3 (real-time streaming, API key set)"
                            : "Ready: OpenAI gpt-4o-mini-transcribe (API key set)"));
            }
            out.setOnClickListener(null);
            return;
        }

        AsrModels.Spec spec = AsrModels.spec(preferredModelId());
        AsrModels.Spec available = AsrModels.available(context, spec.id);
        String ready = available == null ? "" : (japanese
                ? "字幕に使用：" + available.displayName + "（" + AsrModels.formatMiB(available.sizeBytes) + "）"
                : "Captions use " + available.displayName + " (" + AsrModels.formatMiB(available.sizeBytes) + " on device)");
        String vadDownload = japanese ? "音声区間検出（VAD）をダウンロード中…" : "Downloading voice activity detection (VAD)…";
        if (AsrModels.isDownloading()) {
            int pct = AsrModels.progressPercent();
            String msg;
            boolean stopping = AsrModels.cancelling();
            if (stopping) {
                msg = japanese ? "ダウンロードを中止しています…" : "Cancelling download…";
            } else if (AsrModels.downloadingVad()) {
                msg = vadDownload;
            } else if (AsrModels.isVerifying()) {
                msg = japanese ? "SHA-256 検証中…" : "Verifying SHA-256…";
            } else {
                String got = AsrModels.formatMiB(AsrModels.downloadedBytes());
                String tot = AsrModels.formatMiB(AsrModels.totalBytes());
                msg = japanese
                        ? "モデルをダウンロード中：" + pct + "%（" + got + " / " + tot + "）"
                        : "Downloading model: " + pct + "% (" + got + " / " + tot + ")";
            }
            out.setText(available == null ? msg : ready + "\n" + msg);
            if (actionButton != null) {
                actionButton.setVisibility(stopping ? View.GONE : View.VISIBLE);
                actionButton.setText(japanese ? "ダウンロードを中止" : "Cancel download");
                actionButton.setOnClickListener(v -> AsrModels.cancelDownload());
            }
            return;
        }

        String err = AsrModels.lastError();
        if (available != null) {
            String vad;
            if (AsrModels.isInstalled(context, AsrModels.VAD)) {
                vad = japanese ? "音声区間検出（VAD）は端末に保存済み" : "Voice activity detection (VAD) saved on device";
            } else {
                vad = AsrModels.downloadingVad() ? vadDownload : (japanese
                        ? "音声区間検出（VAD）は未取得" : "Voice activity detection (VAD) not downloaded");
            }
            ready += "\n" + vad;
        }
        if (available == spec) {
            out.setText(ready);
            if (actionButton != null) {
                actionButton.setVisibility(View.VISIBLE);
                actionButton.setText(japanese ? "モデルを削除" : "Delete model");
                actionButton.setOnClickListener(v -> {
                    AsrModels.deleteModel(context, spec);
                    status(context, japanese, out, actionButton);
                });
            }
        } else {
            String sizeText = AsrModels.formatMiB(spec.sizeBytes);
            String base = japanese
                    ? "モデル未取得：" + spec.displayName + "（" + sizeText + "）"
                    : "Model not downloaded: " + spec.displayName + " (" + sizeText + ")";
            if (available != null) base = ready + "\n" + base;
            else base += japanese ? "。初回のみダウンロードが必要です。" : ". One-time download required.";
            if (!err.isEmpty()) {
                base = base + (japanese ? "\n前回のエラー：" : "\nLast error: ") + err;
            }
            out.setText(base);
            if (actionButton != null) {
                actionButton.setVisibility(View.VISIBLE);
                actionButton.setText(japanese ? "モデルをダウンロード（" + sizeText + "）" : "Download model (" + sizeText + ")");
                actionButton.setOnClickListener(v -> AsrModels.startDownload(context, spec));
            }
        }
    }

    // ---- Settings helpers ----

    static String asrService() {
        return Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE);
    }

    static String preferredModelId() {
        return Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_MODEL);
    }

    static int threadCount() {
        String raw = Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THREADS);
        if ("2".equals(raw)) return 2;
        if ("6".equals(raw)) return 6;
        return 4;
    }

    static String speechLanguage() {
        return Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE);
    }

    static boolean isTranslating(Context context) {
        int ch = ChannelMemory.translationOverride(context);
        if (ch != ChannelMemory.UNSET) return ch == ChannelMemory.ON;
        if (sessionTranslationOverride != ChannelMemory.UNSET) return sessionTranslationOverride == ChannelMemory.ON;
        return !STYLE_ORIGINAL.equals(Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE));
    }

    static String displayStyle() {
        View shown = OnScreen.view();
        Context ctx = shown == null ? null : shown.getContext();
        String base = Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE);
        if (!isTranslating(ctx)) return STYLE_ORIGINAL;
        return STYLE_TRANSLATED.equals(base) ? STYLE_TRANSLATED : STYLE_BOTH;
    }

    static boolean emitPartials() {
        return STYLE_ORIGINAL.equals(displayStyle());
    }

    static String translationService() {
        return Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_SERVICE);
    }

    static boolean cleanStyle() {
        return !"verbatim".equals(Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_CLEAN));
    }

    static String targetLanguage() {
        String picked = Settings.choice(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE);
        return "device".equals(picked) ? phoneLang.get() : picked;
    }

    static String deepgramKey() {
        String[] keys = Settings.words(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY);
        return keys.length > 0 ? keys[0] : "";
    }

    static String openAiKey() {
        String[] keys = Settings.words(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY);
        return keys.length > 0 ? keys[0] : "";
    }

    static String deepLKey() {
        String key = Translators.sharedDeepLKey(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY);
        return key == null ? "" : key;
    }

    static boolean languagesMatch(String from, String target) {
        if (from == null || target == null) return false;
        String a = from.toLowerCase(Locale.ROOT);
        String b = target.toLowerCase(Locale.ROOT);
        if (a.equals(b)) return true;
        int da = a.indexOf('-');
        int db = b.indexOf('-');
        String ba = da > 0 ? a.substring(0, da) : a;
        String bb = db > 0 ? b.substring(0, db) : b;
        return ba.equals(bb);
    }

    /** Bridge to Amazon IVS Player.getAudioSessionId(). Replaced at patch time by Playback.kt. */
    static int sessionOfPlayer(Object player) {
        return 0;
    }
}
