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
 * zero-toggle Thermal Guard on Android 10+. When switched off (the default), hooks exit immediately
 * with a single volatile read and nothing is bound, started, drawn, or sent (gate G6).
 */
public final class LiveCaptions {
    private static final int FEATURE = Features.PLAYBACK_LIVE_CAPTIONS;
    static final String STYLE_BOTH = "both", STYLE_TRANSLATED = "translated", STYLE_ORIGINAL = "original";
    static final String SVC_GOOGLE = "google", SVC_DEVICE = "device", SVC_DEEPL = "deepl", SVC_MYMEMORY = "mymemory";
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
        final int sampleRate;
        final int channels;
        final int sessionId;

        AudioSpec(int sampleRate, int channels, int sessionId) {
            this.sampleRate = sampleRate;
            this.channels = channels;
            this.sessionId = sessionId;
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
    private static volatile int lastThreads = 4;
    private static volatile String lastApiKey = "";
    private static volatile String lastLang = "";
    private static volatile boolean lastClean = true;
    private static volatile boolean lastPartials = false;
    private static volatile long lastSeq;
    static volatile long retryAfter;
    static volatile long backoffMs = MIN_BACKOFF_MS;

    static final Executor OWN = pool();
    static Executor worker = OWN;
    static Consumer<Runnable> main = work -> new Handler(Looper.getMainLooper()).post(work);
    static LongSupplier clock = SystemClock::elapsedRealtime;
    static TranslationBackend backend = LiveCaptions::callProvider;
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
        sessionTranslationOverride = 0;
    }

    // ---- AudioTrackRenderer hooks ----

    public static int onTrackSession(Object renderer, AudioTrack track) {
        int sid = 0;
        boolean called = false;
        try {
            sid = track.getAudioSessionId();
            called = true;
            if (on() && renderer != null) {
                int rate = track.getSampleRate();
                int ch = track.getChannelCount();
                if (rate > 0 && ch > 0) {
                    RENDERER_SPECS.put(renderer, new AudioSpec(rate, ch, sid));
                }
            }
        } catch (Throwable error) {
            if (!called) throw error;
            Guard.failed(FEATURE, error);
            shutdown();
        }
        return sid;
    }

    public static boolean onRender(Object renderer, ByteBuffer buffer, int size, long timeUs) {
        try {
            if (!active || !on()) return false;
            if (renderer == null || buffer == null || size <= 0) return false;
            if (StreamAds.covering()) return false;
            AudioSpec spec = RENDERER_SPECS.get(renderer);
            int targetSession = resolveTargetSessionId();
            if (targetSession < 0 || (targetSession > 0 && spec != null && spec.sessionId > 0 && spec.sessionId != targetSession)) {
                return false;
            }
            int rate = spec != null ? spec.sampleRate : 48_000;
            int ch = spec != null ? spec.channels : 2;
            byte[] pcm16k;
            synchronized (RESAMPLER) {
                pcm16k = RESAMPLER.resample(buffer, size, rate, ch);
            }
            AsrClient c = client;
            if (pcm16k != null && c != null && c.isSessionOpen()) {
                c.offerPcm(pcm16k);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            shutdown();
        }
        return false;
    }

    public static boolean onFlush(Object renderer) {
        try {
            if (!active || !on()) return false;
            synchronized (RESAMPLER) {
                RESAMPLER.reset();
            }
            AsrClient c = client;
            if (c != null && c.isSessionOpen()) c.resetStream();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            shutdown();
        }
        return false;
    }

    public static boolean onRelease(Object renderer) {
        try {
            if (!active || !on()) return false;
            if (renderer != null) {
                RENDERER_SPECS.put(renderer, null);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            shutdown();
        }
        return false;
    }

    static int resolveTargetSessionId() {
        int sid = activeSessionId;
        if (sid > 0) return sid;
        Object presenter = OnScreen.presenter();
        if (presenter == null) return 0;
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
            activeSessionId = 0;
            resolveTargetSessionId();
            syncStreamKey(OnScreen.presenter(), player);
            CaptionLayer old = layer;
            layer = new CaptionLayer(player, theatre);
            if (old != null) old.leave();
            lastSeq = 0;
            thermalPaused = false;
            thermalThrottled = false;
            generation.incrementAndGet();
            if (on() && !isMenuOff(player.getContext()) && isViewerWatching(player)) ensureStarted(player.getContext());
            else pauseSession();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            shutdown();
        }
    }

    static void resetSessionTranslationOverride() {
        sessionTranslationOverride = ChannelMemory.UNSET;
    }

    private static void syncStreamKey(Object presenter, View player) {
        CaptionHistorySheet.onStreamAttached(streamHistoryKey(presenter, player), clock.getAsLong());
    }

    private static String streamHistoryKey(Object presenter, View player) {
        if (presenter != null) {
            if (PlayerEvents.applied(Features.PLAYBACK_CHANNEL_MEMORY)) {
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
            if (media != null) {
                int sid = sessionOfPlayer(media);
                if (sid > 0) activeSessionId = sid;
            }
            ensureStarted(shown.getContext());
            CaptionLayer l = layer;
            if (l != null) l.refreshLook();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            shutdown();
        }
    }

    static void left() {
        try {
            shutdown();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    private static void pauseSession() {
        boolean wasOpen = active || (client != null && client.isSessionOpen());
        active = false;
        thermalThrottled = false;
        if (wasOpen) {
            generation.incrementAndGet();
            synchronized (RESAMPLER) {
                RESAMPLER.reset();
            }
            AsrClient c = client;
            if (c != null) c.stopSession();
        }
        CaptionLayer l = layer;
        if (l != null) l.clearText();
    }

    static void shutdown() {
        active = false;
        activeSessionId = 0;
        lastSeq = 0;
        lastAsrService = "";
        sessionTranslationOverride = 0;
        thermalPaused = false;
        thermalThrottled = false;
        generation.incrementAndGet();
        CaptionHistorySheet.clear();
        synchronized (RESAMPLER) {
            RESAMPLER.reset();
        }
        AsrClient c = client;
        client = null;
        if (c != null) c.release();
        CaptionLayer l = layer;
        layer = null;
        if (l != null) l.leave();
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
            c = new AsrClient(LISTENER);
            client = c;
        }

        if (AsrClient.SVC_LOCAL.equals(svc)) {
            File modelFile = AsrModels.resolveActive(app, preferredModelId());
            int threads = thermalThrottled ? Math.min(2, threadCount()) : threadCount();
            if (modelFile == null) {
                active = false;
                CaptionLayer l = layer;
                if (l != null && !lastAsrService.equals("missing_model")) {
                    lastAsrService = "missing_model";
                    l.showHint(Notice.text(
                            "Download speech model in ViolaTV Settings",
                            "ViolaTV の設定から音声認識モデルをダウンロードしてください"));
                }
                return;
            }
            AsrModels.ensureVadAsync(app);
            String modelKey = modelFile.getAbsolutePath();
            boolean needRestart = !AsrClient.SVC_LOCAL.equals(lastAsrService)
                    || !modelKey.equals(lastModelKey)
                    || threads != lastThreads;
            if (needRestart || !c.isConnected()) {
                lastAsrService = AsrClient.SVC_LOCAL;
                lastModelKey = modelKey;
                lastThreads = threads;
                lastLang = lang;
                lastClean = clean;
                lastPartials = partials;
                c.bindLocal(app);
                if (c.isConnected()) {
                    startLocalSession(c, modelFile, threads, lang, clean, partials);
                }
            } else if (!c.isSessionOpen()) {
                lastLang = lang;
                lastClean = clean;
                lastPartials = partials;
                startLocalSession(c, modelFile, threads, lang, clean, partials);
            } else if (!lang.equals(lastLang) || clean != lastClean || partials != lastPartials) {
                lastLang = lang;
                lastClean = clean;
                lastPartials = partials;
                c.updateConfig(lang, clean, partials);
            }
        } else {
            String key = AsrClient.SVC_DEEPGRAM.equals(svc) ? deepgramKey() : openAiKey();
            if (key.isEmpty()) {
                active = false;
                CaptionLayer l = layer;
                if (l != null && !lastAsrService.equals("missing_key:" + svc)) {
                    lastAsrService = "missing_key:" + svc;
                    l.showHint(Notice.text(
                            "Enter your API key in ViolaTV Settings",
                            "ViolaTV の設定で API キーを入力してください"));
                }
                return;
            }
            boolean needRestart = !svc.equals(lastAsrService) || !key.equals(lastApiKey) || !c.isSessionOpen();
            if (needRestart) {
                lastAsrService = svc;
                lastApiKey = key;
                lastLang = lang;
                if (c.startCloud(svc, key, lang)) {
                    active = true;
                }
            } else if (!lang.equals(lastLang)) {
                lastLang = lang;
                c.updateConfig(lang, clean, partials);
            }
        }
    }

    private static void startLocalSession(AsrClient c, File modelFile, int threads,
                                          String lang, boolean clean, boolean partials) {
        if (c.startLocalSession(modelFile, threads, lang, clean, partials)) {
            active = true;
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
        }

        @Override
        public void onStateChanged(int state, String detail) {
            main.accept(() -> handleStateChanged(state, detail));
        }

        @Override
        public void onCaption(String text, boolean isFinal, long seq) {
            handleCaption(text, isFinal, seq);
        }

        @Override
        public void onRecapResult(String text, long durationMs, String error) {
            handleRecap(text, durationMs, error);
        }
    };

    static void handleStateChanged(int state, String detail) {
        CaptionLayer l = layer;
        if (l == null || !on() || menuOffNow()) return;
        if (state == LocalAsrService.STATE_NO_MODEL) {
            active = false;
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

    static void handleCaption(String text, boolean isFinal, long seq) {
        if (!on() || menuOffNow() || text == null || text.trim().isEmpty()) return;
        String trimmed = text.trim();
        if (seq < lastSeq) return;
        lastSeq = seq;
        CaptionLayer l = layer;
        if (l == null) return;

        String style = displayStyle();
        if (STYLE_ORIGINAL.equals(style)) {
            if (isFinal) {
                main.accept(() -> commitFinal(trimmed, ""));
            } else {
                main.accept(() -> showProvisionalOnLayer(trimmed));
            }
            return;
        }

        // Translation modes: never thrash or translate provisional partials; roll cleanly on final utterances only.
        if (!isFinal) return;

        Context app = l.appContext();
        String target = targetLanguage();
        String service = translationService();
        String[] detected = detector.apply(app, trimmed);
        String from = detected == null ? null : detected[0];
        if (from != null && languagesMatch(from, target)) {
            main.accept(() -> commitFinal(trimmed, ""));
            return;
        }

        String key = service + ':' + target + ':' + trimmed;
        Translators.Answer cached = CACHE.get(key);
        if (cached != null) {
            deliverFinalCaption(trimmed, cached, style);
            return;
        }

        if (clock.getAsLong() < retryAfter || (!SVC_DEVICE.equals(service) && !online.test(app))) {
            main.accept(() -> commitFinal(trimmed, ""));
            return;
        }

        String apiKey = deepLKey();
        int gen = generation.get();
        try {
            worker.execute(() -> {
                if (generation.get() != gen || !on()) return;
                Translators.Answer answer = translateOnce(app, trimmed, from, target, service, apiKey, key);
                if (generation.get() != gen) return;
                deliverFinalCaption(trimmed, answer, style);
            });
        } catch (RejectedExecutionException full) {
            main.accept(() -> commitFinal(trimmed, ""));
        }
    }

    private static void deliverFinalCaption(String original, Translators.Answer answer, String style) {
        if (answer != null && answer.state == Translators.DONE && answer.text != null && !answer.text.isEmpty()) {
            if (STYLE_TRANSLATED.equals(style)) {
                main.accept(() -> commitFinal(answer.text, ""));
            } else {
                main.accept(() -> commitFinal(answer.text, original));
            }
        } else {
            main.accept(() -> commitFinal(original, ""));
        }
    }

    private static void commitFinal(String primary, String secondary) {
        if (!on() || menuOffNow()) return;
        CaptionHistorySheet.record(primary, secondary, clock.getAsLong());
        CaptionLayer l = layer;
        if (l != null) {
            l.pushFinal(primary, secondary);
        }
    }

    private static void showProvisionalOnLayer(String primary) {
        CaptionLayer l = layer;
        if (l != null && on() && !menuOffNow()) {
            l.showProvisional(primary);
        }
    }

    private static Translators.Answer translateOnce(Context app, String text, String from, String target,
                                                    String service, String apiKey, String cacheKey) {
        Translators.Answer cached = CACHE.get(cacheKey);
        if (cached != null) return cached;
        try {
            Translators.Answer ans = backend.translate(app, text, from, target, service, apiKey);
            if (ans != null && (ans.state == Translators.DONE || ans.state == Translators.SAME)) {
                backoffMs = MIN_BACKOFF_MS;
                CACHE.put(cacheKey, ans);
            } else if (ans != null && (ans.state == Translators.OUT || ans.state == Translators.BAD_KEY)) {
                tripBackoff();
            }
            return ans;
        } catch (IOException network) {
            tripBackoff();
            return null;
        }
    }

    private static void tripBackoff() {
        retryAfter = clock.getAsLong() + backoffMs;
        backoffMs = Math.min(MAX_BACKOFF_MS, backoffMs * 2L);
    }

    static Translators.Answer callProvider(Context app, String text, String from, String target, String service, String key) throws IOException {
        if (SVC_DEVICE.equals(service)) {
            if (from == null) return new Translators.Answer(Translators.UNAVAILABLE, null, null);
            return Translators.onPhone(app, text, from, target);
        }
        if (SVC_DEEPL.equals(service)) return Translators.deepL(text, target, key);
        if (SVC_MYMEMORY.equals(service)) return Translators.myMemory(text, from, target);
        return Translators.google(text, target);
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
            } else if (isViewerWatching(shown)) {
                ensureStarted(ctx);
            }
            PlayerMenu.refresh();
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            shutdown();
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
            shutdown();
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

    static boolean recapShown() {
        return on() && !menuOffNow();
    }

    static void requestRecapFromMenu() {
        try {
            View shown = OnScreen.view();
            if (shown == null) return;
            Context ctx = shown.getContext();
            AsrClient c = client;
            if (c == null || !c.isSessionOpen()) {
                Notice.show(ctx, "Captions are not active yet", "まだ音声を受け取っていません");
                return;
            }
            if (c.requestRecap30s()) {
                Notice.show(ctx, "Transcribing last 30s…", "直前 30 秒を文字起こし中…");
            } else {
                Notice.show(ctx, "Could not start 30s recap", "文字起こしを開始できませんでした");
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            shutdown();
        }
    }

    static void handleRecap(String text, long durationMs, String error) {
        if (text == null || text.trim().isEmpty()) {
            main.accept(() -> {
                View shown = OnScreen.view();
                if (shown == null) return;
                String msgEn = "NO_AUDIO".equals(error) ? "No recent audio buffered yet" : "No speech detected in the last 30s";
                String msgJa = "NO_AUDIO".equals(error) ? "まだ直前の音声が溜まっていません" : "直前 30 秒に話し声が見つかりませんでした";
                Notice.show(shown.getContext(), msgEn, msgJa);
            });
            return;
        }
        String original = text.trim();
        String style = displayStyle();
        if (STYLE_ORIGINAL.equals(style)) {
            main.accept(() -> showRecapDialog(original, null, durationMs));
            return;
        }
        View shown = OnScreen.view();
        Context app = shown == null ? null : shown.getContext().getApplicationContext();
        String target = targetLanguage();
        String service = translationService();
        String[] detected = detector.apply(app, original);
        String from = detected == null ? null : detected[0];
        if (from != null && languagesMatch(from, target)) {
            main.accept(() -> showRecapDialog(original, null, durationMs));
            return;
        }
        String apiKey = deepLKey();
        String key = service + ':' + target + ':' + original;
        try {
            worker.execute(() -> {
                Translators.Answer ans = translateOnce(app, original, from, target, service, apiKey, key);
                String translated = (ans != null && ans.state == Translators.DONE) ? ans.text : null;
                main.accept(() -> showRecapDialog(original, translated, durationMs));
            });
        } catch (RejectedExecutionException full) {
            main.accept(() -> showRecapDialog(original, null, durationMs));
        }
    }

    static void showRecapDialog(String original, String translated, long durationMs) {
        View shown = OnScreen.view();
        if (shown == null) return;
        Activity activity = Landscape.activityOf(shown.getContext());
        if (activity == null || activity.isFinishing()) return;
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
        boolean installed = AsrModels.isInstalled(context, spec);
        if (AsrModels.isDownloading()) {
            int pct = AsrModels.progressPercent();
            String msg;
            if (AsrModels.isVerifying()) {
                msg = japanese ? "SHA-256 検証中…" : "Verifying SHA-256…";
            } else {
                String got = AsrModels.formatMiB(AsrModels.downloadedBytes());
                String tot = AsrModels.formatMiB(AsrModels.totalBytes());
                msg = japanese
                        ? "モデルをダウンロード中：" + pct + "%（" + got + " / " + tot + "）"
                        : "Downloading model: " + pct + "% (" + got + " / " + tot + ")";
            }
            out.setText(msg);
            if (actionButton != null) {
                actionButton.setVisibility(View.VISIBLE);
                actionButton.setText(japanese ? "ダウンロードを中止" : "Cancel download");
                actionButton.setOnClickListener(v -> AsrModels.cancelDownload());
            }
            return;
        }

        String err = AsrModels.lastError();
        if (installed) {
            out.setText(japanese
                    ? "準備完了：" + spec.displayName + "（" + AsrModels.formatMiB(spec.sizeBytes) + "・端末内保存済み）"
                    : "Ready: " + spec.displayName + " (" + AsrModels.formatMiB(spec.sizeBytes) + " on device)");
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
                    ? "モデル未取得：" + spec.displayName + "（" + sizeText + "）。初回のみダウンロードが必要です。"
                    : "Model not downloaded: " + spec.displayName + " (" + sizeText + "). One-time download required.";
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
